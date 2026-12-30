package com.example.data.repository

import android.content.Context
import com.example.data.AIService
import com.example.data.local.*
import com.example.data.network.TailscaleMeshNodeService
import com.example.data.security.KeystoreCryptoManager
import com.example.domain.model.FrioCarnesRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class FrioCarnesRepository(
    private val context: Context,
    private val db: FrioCarnesDatabase
) {
    val personnelFlow: Flow<List<PersonnelEntity>> = db.personnelDao().observeAll()
    val driversFlow: Flow<List<DriverEntity>> = db.driverDao().observeAll()
    val fleetFlow: Flow<List<FleetTruckEntity>> = db.fleetTruckDao().observeAll()
    val dispatchesFlow: Flow<List<DispatchRecordEntity>> = db.dispatchDao().observeAll()
    val materialExitsFlow: Flow<List<MaterialExitEntity>> = db.materialExitDao().observeAll()
    val supplyReceiptsFlow: Flow<List<SupplyReceiptEntity>> = db.supplyReceiptDao().observeAll()
    val humanHealthFlow: Flow<List<HumanHealthRecordEntity>> = db.humanHealthDao().observeAll()
    val camerasFlow: Flow<List<CameraNodeEntity>> = db.cameraNodeDao().observeAll()
    val auditLogsFlow: Flow<List<AuditLogEntity>> = db.auditLogDao().observeAll()

    suspend fun initialize() = withContext(Dispatchers.IO) {
        DatabaseSeeder.seedIfEmpty(db)
        TailscaleMeshNodeService.loadConfig(context)
    }

    suspend fun appendAudit(
        actorName: String,
        actorRole: String,
        moduleName: String,
        action: String,
        detail: String,
        evidenceUri: String = ""
    ) = withContext(Dispatchers.IO) {
        val lastHash = db.auditLogDao().getLastEntry()?.entryHash
            ?: "0000000000000000000000000000000000000000000000000000000000000000"
        val ts = System.currentTimeMillis()
        val entryHash = KeystoreCryptoManager.sha256("$actorName|$actorRole|$moduleName|$action|$detail|$ts|$lastHash")
        db.auditLogDao().insert(
            AuditLogEntity(
                actorName = actorName,
                actorRole = actorRole,
                moduleName = moduleName,
                action = action,
                detail = detail,
                evidenceUri = evidenceUri,
                previousHash = lastHash,
                entryHash = entryHash,
                timestamp = ts
            )
        )
    }

    suspend fun updatePersonnelName(id: Int, newName: String, actorName: String, actorRole: String) {
        db.personnelDao().updateName(id, newName.trim())
        appendAudit(actorName, actorRole, "CONFIG_PERSONAL", "ACTUALIZAR NOMBRE", "Personal ID $id renombrado a '$newName'")
    }

    suspend fun updateFleetTruckStatus(id: Int, status: String, note: String, actorName: String, actorRole: String) {
        db.fleetTruckDao().updateStatus(id, status, note.trim())
        appendAudit(actorName, actorRole, "FLOTA", "CAMBIO ESTADO CAMIÓN", "Unidad ID $id -> $status ($note)")
    }

    suspend fun insertDriver(driver: DriverEntity, actorName: String, actorRole: String) {
        db.driverDao().insert(driver)
        appendAudit(actorName, actorRole, "CHOFERES", "ALTA CHOFER", "${driver.fullName} (${driver.cedula}) - ${driver.assignedPlate}")
    }

    suspend fun insertDispatch(record: DispatchRecordEntity, actorName: String, actorRole: String) {
        val hash = KeystoreCryptoManager.sha256("${record.plate}|${record.guiaSada}|${record.guiaCesta}|${record.createdAt}")
        db.dispatchDao().insert(record.copy(recordHash = hash, validationState = "BLOQUEADO_SIN_LINCE"))
        appendAudit(
            actorName,
            actorRole,
            "DESPACHO_GARITA",
            "REGISTRO DESPACHO/INGRESO",
            "Placa ${record.plate} | SADA ${record.guiaSada} | Cestas ${record.basketCount} | Estado: BLOQUEADO hasta validación Lince 1 + Lince 2",
            record.photoFrontUri.ifBlank { record.photoSealUri }
        )
    }

    /**
     * Strict Dual-Lince Rule:
     * Notifications & clearances remain LOCKED unless BOTH Lince 1 and Lince 2 validate.
     * PCP can pre-validate (VALIDADO_PCP), but final release requires validadoLince1 && validadoLince2.
     */
    suspend fun validateDispatch(
        record: DispatchRecordEntity,
        role: FrioCarnesRole,
        actorName: String,
        approve: Boolean
    ): String {
        val updated = if (!approve) {
            record.copy(validationState = "RECHAZADO", syncStatus = "QUEUED_TAILSCALE")
        } else {
            val l1 = record.validadoLince1 || role == FrioCarnesRole.LINCE_1
            val l2 = record.validadoLince2 || role == FrioCarnesRole.LINCE_2
            val pcp = record.validadoPcp || role.canValidatePcp
            val nextState = when {
                l1 && l2 -> "APROBADO_FINAL"
                l1 || l2 -> "PARCIAL_LINCE"
                pcp -> "VALIDADO_PCP"
                else -> "BLOQUEADO_SIN_LINCE"
            }
            record.copy(
                validadoPcp = pcp,
                validadoLince1 = l1,
                validadoLince2 = l2,
                validationState = nextState,
                syncStatus = "QUEUED_TAILSCALE"
            )
        }
        db.dispatchDao().update(updated)
        appendAudit(
            actorName,
            role.name,
            "VALIDACIÓN_DESPACHO",
            if (approve) "DICTAMEN ${updated.validationState}" else "RECHAZO",
            "Placa ${record.plate} SADA ${record.guiaSada} -> L1=${updated.validadoLince1}, L2=${updated.validadoLince2}, PCP=${updated.validadoPcp}"
        )
        return updated.validationState
    }

    suspend fun insertMaterialExit(item: MaterialExitEntity, actorName: String, actorRole: String) {
        val hash = KeystoreCryptoManager.sha256("${item.exitType}|${item.serialDescription}|${item.createdAt}")
        db.materialExitDao().insert(item.copy(recordHash = hash, validationState = "BLOQUEADO_SIN_LINCE"))
        appendAudit(actorName, actorRole, "MATERIALES_PCP", "SOLICITUD SALIDA MATERIAL", "${item.exitType}: ${item.serialDescription}")
    }

    suspend fun validateMaterialExit(
        item: MaterialExitEntity,
        role: FrioCarnesRole,
        actorName: String,
        approve: Boolean
    ): String {
        val updated = if (!approve) {
            item.copy(validationState = "RECHAZADO", syncStatus = "QUEUED_TAILSCALE")
        } else {
            val l1 = item.validadoLince1 || role == FrioCarnesRole.LINCE_1
            val l2 = item.validadoLince2 || role == FrioCarnesRole.LINCE_2
            val pcp = item.validadoPcp || role.canValidatePcp
            val nextState = when {
                l1 && l2 -> "APROBADO_FINAL"
                l1 || l2 -> "PARCIAL_LINCE"
                pcp -> "VALIDADO_PCP"
                else -> "BLOQUEADO_SIN_LINCE"
            }
            item.copy(
                validadoPcp = pcp,
                validadoLince1 = l1,
                validadoLince2 = l2,
                validationState = nextState,
                syncStatus = "QUEUED_TAILSCALE"
            )
        }
        db.materialExitDao().update(updated)
        appendAudit(
            actorName,
            role.name,
            "VALIDACIÓN_MATERIAL",
            "DICTAMEN ${updated.validationState}",
            "${item.serialDescription} -> L1=${updated.validadoLince1}, L2=${updated.validadoLince2}"
        )
        return updated.validationState
    }

    suspend fun insertSupplyReceipt(receipt: SupplyReceiptEntity, actorName: String, actorRole: String) {
        val hash = KeystoreCryptoManager.sha256("${receipt.providerRif}|${receipt.invoiceNumber}|${receipt.totalAmount}")
        db.supplyReceiptDao().insert(receipt.copy(recordHash = hash))
        appendAudit(actorName, actorRole, "INSUMOS_MN01", "RECEPCIÓN FACTURA ${receipt.invoiceNumber}", "${receipt.providerName} (${receipt.warehouseCode}) Total: ${receipt.totalAmount}")
    }

    suspend fun updateReceiptReconciliation(id: Int, status: String, actorName: String, actorRole: String) {
        db.supplyReceiptDao().updateReconciliation(id, status)
        appendAudit(actorName, actorRole, "INSUMOS_MN01", "CONCILIACIÓN COMPRAS", "Recepción ID $id -> $status")
    }

    suspend fun insertHumanHealthRecord(record: HumanHealthRecordEntity, actorName: String, actorRole: String) {
        val hash = KeystoreCryptoManager.sha256("${record.recordType}|${record.workerCedula}|${record.createdAt}")
        db.humanHealthDao().insert(record.copy(recordHash = hash))
        appendAudit(actorName, actorRole, "GGHH_SSL_MEDICO", record.recordType, "${record.workerName} (${record.department}) - ${record.catalogReason}", record.attachmentUri)
    }

    suspend fun signHumanHealthByGghh(record: HumanHealthRecordEntity, actorName: String, actorRole: String) {
        db.humanHealthDao().update(record.copy(signedGghh = true, syncStatus = "QUEUED_TAILSCALE"))
        appendAudit(actorName, actorRole, "GGHH_SSL_MEDICO", "FIRMA GGHH", "${record.workerName} aprobado por Gestión Humana")
    }

    suspend fun updateCameraNode(camera: CameraNodeEntity, actorName: String, actorRole: String) {
        db.cameraNodeDao().update(camera.copy(updatedAt = System.currentTimeMillis()))
        appendAudit(actorName, actorRole, "CECOM_CCTV", "ACTUALIZAR CÁMARA", "${camera.cameraCode} -> ${camera.streamUrl}")
    }

    suspend fun syncPendingViaTailscale(actorName: String, actorRole: String): Result<String> {
        val unsyncedDispatches = db.dispatchDao().getUnsynced()
        val unsyncedMaterials = db.materialExitDao().getUnsynced()
        val unsyncedAudits = db.auditLogDao().getUnsynced()

        val payload = JSONObject().apply {
            put("sender", actorName)
            put("role", actorRole)
            put("companyRif", "J-30788196-8")
            put("timestamp", System.currentTimeMillis())
            put("dispatches", JSONArray().apply {
                unsyncedDispatches.forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id)
                        put("plate", d.plate)
                        put("guiaSada", d.guiaSada)
                        put("state", d.validationState)
                        put("hash", d.recordHash)
                    })
                }
            })
            put("materialExits", JSONArray().apply {
                unsyncedMaterials.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("serial", m.serialDescription)
                        put("state", m.validationState)
                        put("hash", m.recordHash)
                    })
                }
            })
            put("auditCount", unsyncedAudits.size)
        }

        val result = TailscaleMeshNodeService.pushSyncBundle(context, payload)
        if (result.isSuccess) {
            if (unsyncedDispatches.isNotEmpty()) db.dispatchDao().markSynced(unsyncedDispatches.map { it.id })
            if (unsyncedMaterials.isNotEmpty()) db.materialExitDao().markSynced(unsyncedMaterials.map { it.id })
            if (unsyncedAudits.isNotEmpty()) db.auditLogDao().markSynced(unsyncedAudits.map { it.id })
            appendAudit(actorName, actorRole, "RED_TAILSCALE", "SINCRONIZACIÓN MESH OK", "Enviados ${unsyncedDispatches.size} despachos, ${unsyncedMaterials.size} salidas, ${unsyncedAudits.size} logs")
        }
        return result
    }

    suspend fun runAiDiagnostics(
        operationalSnapshot: String,
        recentLogs: List<String>,
        query: String
    ): String {
        return AIService.getDiagnostics(context, operationalSnapshot, recentLogs, query)
    }
}
