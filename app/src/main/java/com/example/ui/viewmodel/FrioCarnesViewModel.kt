package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AIService
import com.example.data.export.ReportExporter
import com.example.data.local.*
import com.example.data.network.TailscaleMeshNodeService
import com.example.data.network.TailscaleNodeState
import com.example.data.repository.FrioCarnesRepository
import com.example.data.security.BiometricAuthHelper
import com.example.data.security.BiometricCheckStatus
import com.example.domain.model.AppLanguage
import com.example.domain.model.FrioCarnesRole
import com.example.domain.model.GateId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class BannerTone { SUCCESS, WARNING, DANGER, INFO }

data class StatusBanner(
    val title: String,
    val message: String,
    val tone: BannerTone
)

data class FrioCarnesUiState(
    val isAuthenticated: Boolean = false,
    val selectedPersonnel: PersonnelEntity? = null,
    val activeRole: FrioCarnesRole = FrioCarnesRole.SEGUMAX_ALFA_1,
    val activeGate: GateId = GateId.PORTON_1_PESADO,
    val language: AppLanguage = AppLanguage.ES_LA,
    val biometricReady: Boolean = false,
    val personnel: List<PersonnelEntity> = emptyList(),
    val drivers: List<DriverEntity> = emptyList(),
    val fleet: List<FleetTruckEntity> = emptyList(),
    val dispatches: List<DispatchRecordEntity> = emptyList(),
    val materialExits: List<MaterialExitEntity> = emptyList(),
    val supplyReceipts: List<SupplyReceiptEntity> = emptyList(),
    val humanHealthRecords: List<HumanHealthRecordEntity> = emptyList(),
    val cameras: List<CameraNodeEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val tailscaleState: TailscaleNodeState = TailscaleNodeState(),
    val aiResponse: String = "",
    val isAiLoading: Boolean = false,
    val hasCustomGeminiKey: Boolean = false,
    val banner: StatusBanner? = null
)

class FrioCarnesViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FrioCarnesDatabase.getDatabase(application)
    private val repo = FrioCarnesRepository(application, db)

    private val _session = MutableStateFlow(SessionState())
    private val _aiState = MutableStateFlow(AiSessionState())
    private val _banner = MutableStateFlow<StatusBanner?>(null)

    private data class SessionState(
        val isAuthenticated: Boolean = false,
        val selectedPersonnel: PersonnelEntity? = null,
        val activeRole: FrioCarnesRole = FrioCarnesRole.SEGUMAX_ALFA_1,
        val activeGate: GateId = GateId.PORTON_1_PESADO,
        val language: AppLanguage = AppLanguage.ES_LA,
        val biometricReady: Boolean = false,
        val hasCustomGeminiKey: Boolean = false
    )

    private data class AiSessionState(
        val response: String = "",
        val isLoading: Boolean = false
    )

    val uiState: StateFlow<FrioCarnesUiState> = combine(
        _session,
        repo.personnelFlow,
        repo.driversFlow,
        repo.fleetFlow,
        repo.dispatchesFlow,
        repo.materialExitsFlow,
        repo.supplyReceiptsFlow,
        repo.humanHealthFlow,
        repo.camerasFlow,
        repo.auditLogsFlow,
        TailscaleMeshNodeService.nodeState,
        _aiState,
        _banner
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val session = values[0] as SessionState
        @Suppress("UNCHECKED_CAST")
        val personnel = values[1] as List<PersonnelEntity>
        @Suppress("UNCHECKED_CAST")
        val drivers = values[2] as List<DriverEntity>
        @Suppress("UNCHECKED_CAST")
        val fleet = values[3] as List<FleetTruckEntity>
        @Suppress("UNCHECKED_CAST")
        val dispatches = values[4] as List<DispatchRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val materials = values[5] as List<MaterialExitEntity>
        @Suppress("UNCHECKED_CAST")
        val receipts = values[6] as List<SupplyReceiptEntity>
        @Suppress("UNCHECKED_CAST")
        val humanHealth = values[7] as List<HumanHealthRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val cameras = values[8] as List<CameraNodeEntity>
        @Suppress("UNCHECKED_CAST")
        val audits = values[9] as List<AuditLogEntity>
        val tailscale = values[10] as TailscaleNodeState
        val ai = values[11] as AiSessionState
        val banner = values[12] as StatusBanner?

        FrioCarnesUiState(
            isAuthenticated = session.isAuthenticated,
            selectedPersonnel = session.selectedPersonnel ?: personnel.firstOrNull(),
            activeRole = session.activeRole,
            activeGate = session.activeGate,
            language = session.language,
            biometricReady = session.biometricReady,
            personnel = personnel,
            drivers = drivers,
            fleet = fleet,
            dispatches = dispatches,
            materialExits = materials,
            supplyReceipts = receipts,
            humanHealthRecords = humanHealth,
            cameras = cameras,
            auditLogs = audits,
            tailscaleState = tailscale,
            aiResponse = ai.response,
            isAiLoading = ai.isLoading,
            hasCustomGeminiKey = session.hasCustomGeminiKey,
            banner = banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FrioCarnesUiState()
    )

    init {
        viewModelScope.launch {
            repo.initialize()
            val ctx = getApplication<Application>()
            val bioReady = BiometricAuthHelper.checkAvailability(ctx) == BiometricCheckStatus.Ready
            val hasCustomKey = AIService.hasCustomApiKey(ctx)
            _session.update { it.copy(biometricReady = bioReady, hasCustomGeminiKey = hasCustomKey) }
        }
    }

    fun selectLanguage(language: AppLanguage) {
        _session.update { it.copy(language = language) }
    }

    fun selectGate(gate: GateId) {
        if (!gate.isOperational) {
            showBanner("PORTÓN 3 CERRADO", "Este portón permanece cerrado. Solo monitoreo CECOM permitido.", BannerTone.WARNING)
            return
        }
        _session.update { it.copy(activeGate = gate) }
    }

    fun selectPersonnelCandidate(person: PersonnelEntity) {
        val role = runCatching { FrioCarnesRole.valueOf(person.roleKey) }
            .getOrDefault(FrioCarnesRole.SEGUMAX_ALFA_1)
        _session.update { it.copy(selectedPersonnel = person, activeRole = role) }
    }

    fun completeAuthentication(person: PersonnelEntity) {
        val role = runCatching { FrioCarnesRole.valueOf(person.roleKey) }
            .getOrDefault(FrioCarnesRole.SEGUMAX_ALFA_1)
        _session.update {
            it.copy(
                isAuthenticated = true,
                selectedPersonnel = person,
                activeRole = role
            )
        }
        viewModelScope.launch {
            repo.appendAudit(
                actorName = person.fullName,
                actorRole = role.name,
                moduleName = "ACCESO_BIOMÉTRICO",
                action = "INICIO DE TURNO",
                detail = "Puesto ${person.codeName} autenticado en ${_session.value.activeGate.labelEs}."
            )
            if (role == FrioCarnesRole.LINCE_1) {
                startPrincipalTailscaleServer()
            }
        }
        showBanner(
            "ACCESO AUTORIZADO",
            "${person.fullName} (${role.shortBadge}) activo.",
            BannerTone.SUCCESS
        )
    }

    fun logout() {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Operador"
        val role = uiState.value.activeRole.name
        TailscaleMeshNodeService.stopPrincipalNodeServer()
        _session.update { it.copy(isAuthenticated = false) }
        viewModelScope.launch {
            repo.appendAudit(actor, role, "ACCESO", "CIERRE DE TURNO", "Sesión cerrada de forma segura.")
        }
    }

    fun showBanner(title: String, message: String, tone: BannerTone) {
        _banner.value = StatusBanner(title, message, tone)
        viewModelScope.launch {
            delay(3800)
            if (_banner.value?.title == title && _banner.value?.message == message) {
                _banner.value = null
            }
        }
    }

    fun dismissBanner() {
        _banner.value = null
    }

    fun updatePersonnelName(id: Int, newName: String) {
        if (!uiState.value.activeRole.canEditSystemConfig) {
            showBanner("ACCESO DENEGADO", "Solo Lince 1 o Lince 2 pueden modificar mandos.", BannerTone.DANGER)
            return
        }
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Lince"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            repo.updatePersonnelName(id, newName, actor, role)
            showBanner("PERSONAL ACTUALIZADO", "Nuevo titular guardado: $newName", BannerTone.SUCCESS)
        }
    }

    fun updateFleetStatus(id: Int, status: String, note: String) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Operador"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            repo.updateFleetTruckStatus(id, status, note, actor, role)
            showBanner("FLOTA ACTUALIZADA", "Unidad actualizada a $status", BannerTone.INFO)
        }
    }

    fun addDriver(name: String, cedula: String, phone: String, plate: String, brand: String, helper: String) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Garita"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            repo.insertDriver(
                DriverEntity(
                    fullName = name.trim(),
                    cedula = cedula.trim(),
                    phone = phone.trim(),
                    assignedPlate = plate.trim().uppercase(),
                    fleetBrand = brand.trim().uppercase(),
                    defaultHelper = helper.trim()
                ),
                actor,
                role
            )
            showBanner("CHOFER REGISTRADO", "$name agregado al padrón local.", BannerTone.SUCCESS)
        }
    }

    fun submitDispatch(
        direction: String,
        driverName: String,
        driverCedula: String,
        plate: String,
        guiaSada: String,
        guiaCesta: String,
        basketCount: Int,
        weightKg: Double,
        sealNumber: String,
        destination: String,
        helperName: String,
        fleetBrand: String,
        notes: String,
        photoFront: String,
        photoSide: String,
        photoRear: String,
        photoSeal: String,
        photoDoc: String
    ) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Omega 2"
        val role = uiState.value.activeRole.name
        val now = Date()
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(now)
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)

        viewModelScope.launch {
            repo.insertDispatch(
                DispatchRecordEntity(
                    dateStr = dateStr,
                    timeStr = timeStr,
                    gateId = uiState.value.activeGate.name,
                    direction = direction,
                    driverName = driverName.trim(),
                    driverCedula = driverCedula.trim(),
                    plate = plate.trim().uppercase(),
                    guiaSada = guiaSada.trim().uppercase(),
                    guiaCesta = guiaCesta.trim().uppercase(),
                    basketCount = basketCount,
                    weightKg = weightKg,
                    sealNumber = sealNumber.trim().uppercase(),
                    destination = destination.trim(),
                    helperName = helperName.trim(),
                    fleetBrand = fleetBrand.trim().uppercase(),
                    notes = notes.trim(),
                    photoFrontUri = photoFront,
                    photoSideUri = photoSide,
                    photoRearUri = photoRear,
                    photoSealUri = photoSeal,
                    photoDocUri = photoDoc,
                    createdBy = "$actor (${uiState.value.activeRole.shortBadge})",
                    recordHash = ""
                ),
                actor,
                role
            )
            showBanner(
                "REGISTRADO (EN ESPERA LINCE 1+2)",
                "Placa $plate bloqueada hasta validación dual de Lince 1 y Lince 2.",
                BannerTone.WARNING
            )
        }
    }

    fun validateDispatch(record: DispatchRecordEntity, approve: Boolean) {
        val role = uiState.value.activeRole
        val actor = uiState.value.selectedPersonnel?.fullName ?: role.shortBadge
        if (!role.isSecurityCommand && !role.canValidatePcp) {
            showBanner(
                "VALIDACIÓN BLOQUEADA",
                "Solo Lince 1, Lince 2 o PCP pueden dictaminar. Nadie más asume liberación.",
                BannerTone.DANGER
            )
            return
        }
        viewModelScope.launch {
            val newState = repo.validateDispatch(record, role, actor, approve)
            val tone = when (newState) {
                "APROBADO_FINAL" -> BannerTone.SUCCESS
                "RECHAZADO" -> BannerTone.DANGER
                else -> BannerTone.WARNING
            }
            showBanner("DICTAMEN: $newState", "Placa ${record.plate} actualizada.", tone)
        }
    }

    fun submitMaterialExit(
        exitType: String,
        providerOrTech: String,
        companyName: String,
        serialDescription: String,
        conditionNote: String,
        requesterApproval: String,
        authEmailRef: String,
        controlSeal: String
    ) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Operador"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            repo.insertMaterialExit(
                MaterialExitEntity(
                    exitType = exitType,
                    providerOrTech = providerOrTech.trim(),
                    companyName = companyName.trim(),
                    serialDescription = serialDescription.trim(),
                    conditionNote = conditionNote.trim(),
                    requesterApproval = requesterApproval.trim(),
                    authEmailRef = authEmailRef.trim(),
                    controlSeal = controlSeal.trim(),
                    createdBy = actor,
                    recordHash = ""
                ),
                actor,
                role
            )
            showBanner("SALIDA MATERIAL REGISTRADA", "Bloqueada hasta validación de PCP + Lince 1 y Lince 2.", BannerTone.WARNING)
        }
    }

    fun validateMaterialExit(item: MaterialExitEntity, approve: Boolean) {
        val role = uiState.value.activeRole
        val actor = uiState.value.selectedPersonnel?.fullName ?: role.shortBadge
        if (!role.isSecurityCommand && !role.canValidatePcp) {
            showBanner("BLOQUEO ZERO-TRUST", "Solo Lince 1, Lince 2 o PCP pueden validar salidas de material.", BannerTone.DANGER)
            return
        }
        viewModelScope.launch {
            val state = repo.validateMaterialExit(item, role, actor, approve)
            showBanner("MATERIAL: $state", item.serialDescription, if (state == "APROBADO_FINAL") BannerTone.SUCCESS else BannerTone.INFO)
        }
    }

    fun submitSupplyReceipt(
        providerName: String,
        providerRif: String,
        invoiceNumber: String,
        issueDate: String,
        dueDate: String,
        warehouseCode: String,
        itemCode: String,
        description: String,
        quantity: Double,
        unit: String,
        unitCost: Double
    ) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Almacén"
        val role = uiState.value.activeRole.name
        val subtotal = quantity * unitCost
        val totalWithIva = subtotal * 1.16
        viewModelScope.launch {
            repo.insertSupplyReceipt(
                SupplyReceiptEntity(
                    providerName = providerName.trim(),
                    providerRif = providerRif.trim().uppercase(),
                    invoiceNumber = invoiceNumber.trim().uppercase(),
                    issueDate = issueDate.trim(),
                    dueDate = dueDate.trim(),
                    warehouseCode = warehouseCode.trim().uppercase().ifBlank { "MN01" },
                    itemCode = itemCode.trim().uppercase(),
                    description = description.trim(),
                    quantity = quantity,
                    unit = unit.trim().uppercase().ifBlank { "MTS" },
                    unitCost = unitCost,
                    ivaPercent = 16.0,
                    totalAmount = totalWithIva,
                    createdBy = actor,
                    recordHash = ""
                ),
                actor,
                role
            )
            showBanner("RECEPCIÓN MN01 REGISTRADA", "Factura $invoiceNumber cargada (IVA 16% incluido).", BannerTone.SUCCESS)
        }
    }

    fun toggleReceiptReconciliation(receipt: SupplyReceiptEntity) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Compras"
        val role = uiState.value.activeRole.name
        val next = if (receipt.reconciliationStatus == "CONCILIADO_COMPRAS") "PENDIENTE_COMPRAS" else "CONCILIADO_COMPRAS"
        viewModelScope.launch {
            repo.updateReceiptReconciliation(receipt.id, next, actor, role)
            showBanner("CONCILIACIÓN", "Factura ${receipt.invoiceNumber} -> $next", BannerTone.INFO)
        }
    }

    fun submitHumanHealthRecord(
        recordType: String,
        workerName: String,
        workerCedula: String,
        age: Int,
        department: String,
        timeFrom: String,
        timeTo: String,
        returnDate: String,
        catalogReason: String,
        diagnosisOrDetail: String,
        attachmentUri: String,
        signedSupervisor: Boolean,
        signedWorker: Boolean
    ) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "GGHH"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            repo.insertHumanHealthRecord(
                HumanHealthRecordEntity(
                    recordType = recordType,
                    workerName = workerName.trim(),
                    workerCedula = workerCedula.trim(),
                    age = age,
                    department = department.trim(),
                    timeFrom = timeFrom.trim(),
                    timeTo = timeTo.trim(),
                    returnDate = returnDate.trim(),
                    catalogReason = catalogReason.trim(),
                    diagnosisOrDetail = diagnosisOrDetail.trim(),
                    attachmentUri = attachmentUri,
                    signedSupervisor = signedSupervisor,
                    signedWorker = signedWorker,
                    signedGghh = uiState.value.activeRole == FrioCarnesRole.GGHH_SSL_MEDICO,
                    createdBy = actor,
                    recordHash = ""
                ),
                actor,
                role
            )
            showBanner("EXPEDIENTE GGHH/SSL GUARDADO", "$recordType para $workerName registrado.", BannerTone.SUCCESS)
        }
    }

    fun approveHumanHealthGghh(record: HumanHealthRecordEntity) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "GGHH"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            repo.signHumanHealthByGghh(record, actor, role)
            showBanner("FIRMA GGHH REGISTRADA", "${record.workerName} aprobado.", BannerTone.SUCCESS)
        }
    }

    fun updateCameraUrl(camera: CameraNodeEntity, newUrl: String) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "CECOM"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            repo.updateCameraNode(camera.copy(streamUrl = newUrl.trim()), actor, role)
            showBanner("CÁMARA ACTUALIZADA", "${camera.cameraCode} enlazada.", BannerTone.SUCCESS)
        }
    }

    fun logRapidIncident(location: String, description: String, evidenceUri: String) {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Oficial"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            repo.appendAudit(actor, role, "NOVEDAD_INMEDIATA", location, description, evidenceUri)
            showBanner("NOVEDAD REGISTRADA", "$location reportada en bitácora SHA-256.", BannerTone.WARNING)
        }
    }

    fun startPrincipalTailscaleServer() {
        val ctx = getApplication<Application>()
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Juana Rabanales"
        TailscaleMeshNodeService.startPrincipalNodeServer(ctx) { payload ->
            viewModelScope.launch {
                repo.appendAudit(
                    actorName = "TAILSCALE_PEER",
                    actorRole = "NODO_REMOTO",
                    moduleName = "SINCRONIZACIÓN",
                    action = "PAQUETE RECIBIDO EN LINCE 1",
                    detail = payload.take(180)
                )
            }
        }
    }

    fun stopPrincipalTailscaleServer() {
        TailscaleMeshNodeService.stopPrincipalNodeServer()
    }

    fun configureTailscaleTarget(hostPort: String, token: String) {
        val ctx = getApplication<Application>()
        TailscaleMeshNodeService.updateTargetHost(ctx, hostPort, token)
        showBanner("TAILSCALE CONFIGURADO", "Nodo Principal destino: $hostPort", BannerTone.INFO)
    }

    fun syncViaTailscale() {
        val actor = uiState.value.selectedPersonnel?.fullName ?: "Nodo"
        val role = uiState.value.activeRole.name
        viewModelScope.launch {
            val res = repo.syncPendingViaTailscale(actor, role)
            if (res.isSuccess) {
                showBanner("SINCRONIZACIÓN TAILSCALE OK", res.getOrNull().orEmpty(), BannerTone.SUCCESS)
            } else {
                showBanner("COLA LOCAL-FIRST", res.exceptionOrNull()?.message ?: "Sin enlace", BannerTone.WARNING)
            }
        }
    }

    fun saveCustomGeminiKey(key: String) {
        val ctx = getApplication<Application>()
        AIService.saveCustomApiKey(ctx, key)
        _session.update { it.copy(hasCustomGeminiKey = AIService.hasCustomApiKey(ctx)) }
        showBanner(
            "KEYSTORE ACTUALIZADO",
            if (key.isBlank()) "Clave personalizada eliminada." else "API Key Gemini cifrada en Android Keystore.",
            BannerTone.SUCCESS
        )
    }

    fun runAiAnalysis(query: String) {
        if (query.isBlank()) return
        val current = uiState.value
        val snapshot = buildString {
            appendLine("Flota: ${current.fleet.count { it.status == "EN_PLANTA" }} en planta, ${current.fleet.count { it.status == "PERNOCTA_FUERA" }} fuera, ${current.fleet.count { it.status == "EN_TALLER" }} en taller.")
            appendLine("Despachos pendientes Lince 1+2: ${current.dispatches.count { it.validationState != "APROBADO_FINAL" && it.validationState != "RECHAZADO" }}.")
            appendLine("Salidas material pendientes: ${current.materialExits.count { it.validationState != "APROBADO_FINAL" && it.validationState != "RECHAZADO" }}.")
            appendLine("Cámaras CECOM online: ${current.cameras.count { it.isOnline }}/${current.cameras.size}.")
            appendLine("Red Tailscale: ${current.tailscaleState.lastSyncMessage}")
        }
        val logs = current.auditLogs.take(15).map { "[${it.moduleName}] ${it.actorName}: ${it.action} - ${it.detail}" }
        _aiState.value = AiSessionState(response = "", isLoading = true)
        viewModelScope.launch {
            val result = repo.runAiDiagnostics(snapshot, logs, query)
            _aiState.value = AiSessionState(response = result, isLoading = false)
            repo.appendAudit(
                current.selectedPersonnel?.fullName ?: "Operador",
                current.activeRole.name,
                "GEMINI_AI",
                "DIAGNÓSTICO",
                query.take(100)
            )
        }
    }

    fun exportAndSharePdf(context: Context) {
        val current = uiState.value
        viewModelScope.launch {
            val res = ReportExporter.generateCorporatePdf(
                context = context,
                operatorName = current.selectedPersonnel?.fullName ?: "Juana Rabanales",
                roleLabel = current.activeRole.displayName,
                fleet = current.fleet,
                dispatches = current.dispatches,
                materialExits = current.materialExits,
                receipts = current.supplyReceipts,
                auditLogs = current.auditLogs
            )
            repo.appendAudit(
                current.selectedPersonnel?.fullName ?: "Sistema",
                current.activeRole.name,
                "EXPORTACIÓN_PDF",
                "PDF EMPRESARIAL",
                "Archivo ${res.file.name} | SHA-256: ${res.sha256.take(16)}..."
            )
            showBanner("PDF GENERADO", "${res.file.name} listo para compartir.", BannerTone.SUCCESS)
            ReportExporter.shareFile(context, res.uri, "application/pdf", "Compartir Reporte PDF Frío Carnes")
        }
    }

    fun exportAndShareCsv(context: Context) {
        val current = uiState.value
        viewModelScope.launch {
            val res = ReportExporter.generateCsvReport(context, current.dispatches, current.auditLogs)
            repo.appendAudit(
                current.selectedPersonnel?.fullName ?: "Sistema",
                current.activeRole.name,
                "EXPORTACIÓN_CSV",
                "CSV AUDITORÍA",
                "Archivo ${res.file.name} | SHA-256: ${res.sha256.take(16)}..."
            )
            showBanner("CSV EXPORTADO", "${res.file.name} generado.", BannerTone.SUCCESS)
            ReportExporter.shareFile(context, res.uri, "text/csv", "Compartir CSV Frío Carnes")
        }
    }
}
