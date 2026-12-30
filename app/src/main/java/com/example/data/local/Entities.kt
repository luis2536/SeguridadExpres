package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personnel")
data class PersonnelEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val codeName: String,
    val fullName: String,
    val roleKey: String,
    val organization: String, // FRIO_CARNES or SEGUMAX
    val assignedGate: String,
    val shift: String,
    val phone: String = "",
    val mapX: Float = 50f,
    val mapY: Float = 50f,
    val isActive: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val cedula: String,
    val phone: String,
    val assignedPlate: String,
    val fleetBrand: String, // e.g. PORCINA, FRIO CARNES
    val defaultHelper: String,
    val isActive: Boolean = true
)

@Entity(tableName = "fleet_trucks")
data class FleetTruckEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val unitCode: String,
    val plate: String,
    val brand: String,
    val truckType: String,
    val driverName: String,
    val status: String, // EN_PLANTA, PERNOCTA_FUERA, EN_TALLER, EN_CARGA, EN_RUTA
    val locationNote: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dispatch_records")
data class DispatchRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateStr: String,
    val timeStr: String,
    val gateId: String,
    val direction: String, // SALIDA or INGRESO
    val driverName: String,
    val driverCedula: String,
    val plate: String,
    val guiaSada: String,
    val guiaCesta: String,
    val basketCount: Int,
    val weightKg: Double,
    val sealNumber: String,
    val destination: String,
    val helperName: String,
    val fleetBrand: String,
    val notes: String,
    val photoFrontUri: String = "",
    val photoSideUri: String = "",
    val photoRearUri: String = "",
    val photoSealUri: String = "",
    val photoDocUri: String = "",
    val validadoPcp: Boolean = false,
    val validadoLince1: Boolean = false,
    val validadoLince2: Boolean = false,
    val validationState: String = "BLOQUEADO_SIN_LINCE",
    val createdBy: String,
    val recordHash: String,
    val syncStatus: String = "LOCAL_ONLY",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "material_exits")
data class MaterialExitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exitType: String, // INTERNA, TERCERO, GARANTIA, REPARACION
    val providerOrTech: String,
    val companyName: String,
    val serialDescription: String,
    val conditionNote: String,
    val requesterApproval: String, // Mantenimiento / Jefe
    val authEmailRef: String,
    val controlSeal: String,
    val validadoPcp: Boolean = false,
    val validadoLince1: Boolean = false,
    val validadoLince2: Boolean = false,
    val validationState: String = "BLOQUEADO_SIN_LINCE",
    val createdBy: String,
    val recordHash: String,
    val syncStatus: String = "LOCAL_ONLY",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "supply_receipts")
data class SupplyReceiptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val providerName: String,
    val providerRif: String,
    val invoiceNumber: String,
    val issueDate: String,
    val dueDate: String,
    val warehouseCode: String, // e.g. MN01
    val itemCode: String,
    val description: String,
    val quantity: Double,
    val unit: String, // MTS, KG, UND
    val unitCost: Double,
    val ivaPercent: Double = 16.0,
    val totalAmount: Double,
    val reconciliationStatus: String = "PENDIENTE_COMPRAS",
    val createdBy: String,
    val recordHash: String,
    val syncStatus: String = "LOCAL_ONLY",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "human_health_records")
data class HumanHealthRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recordType: String, // PERMISO_LABORAL, REPOSO_MEDICO, INCIDENTE_LABORAL
    val workerName: String,
    val workerCedula: String,
    val age: Int,
    val department: String,
    val timeFrom: String,
    val timeTo: String,
    val returnDate: String,
    val catalogReason: String,
    val diagnosisOrDetail: String,
    val attachmentUri: String = "",
    val signedSupervisor: Boolean = false,
    val signedWorker: Boolean = false,
    val signedGghh: Boolean = false,
    val createdBy: String,
    val recordHash: String,
    val syncStatus: String = "LOCAL_ONLY",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "camera_nodes")
data class CameraNodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cameraCode: String,
    val name: String,
    val zone: String,
    val streamUrl: String,
    val isOnline: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actorName: String,
    val actorRole: String,
    val moduleName: String,
    val action: String,
    val detail: String,
    val evidenceUri: String = "",
    val previousHash: String,
    val entryHash: String,
    val syncStatus: String = "LOCAL_ONLY",
    val timestamp: Long = System.currentTimeMillis()
)
