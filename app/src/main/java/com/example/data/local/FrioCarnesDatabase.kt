package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.security.KeystoreCryptoManager

@Database(
    entities = [
        PersonnelEntity::class,
        DriverEntity::class,
        FleetTruckEntity::class,
        DispatchRecordEntity::class,
        MaterialExitEntity::class,
        SupplyReceiptEntity::class,
        HumanHealthRecordEntity::class,
        CameraNodeEntity::class,
        AuditLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FrioCarnesDatabase : RoomDatabase() {
    abstract fun personnelDao(): PersonnelDao
    abstract fun driverDao(): DriverDao
    abstract fun fleetTruckDao(): FleetTruckDao
    abstract fun dispatchDao(): DispatchDao
    abstract fun materialExitDao(): MaterialExitDao
    abstract fun supplyReceiptDao(): SupplyReceiptDao
    abstract fun humanHealthDao(): HumanHealthDao
    abstract fun cameraNodeDao(): CameraNodeDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: FrioCarnesDatabase? = null

        fun getDatabase(context: Context): FrioCarnesDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FrioCarnesDatabase::class.java,
                    "frio_carnes_core_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object DatabaseSeeder {
    suspend fun seedIfEmpty(db: FrioCarnesDatabase) {
        if (db.personnelDao().count() == 0) {
            db.personnelDao().insertAll(
                listOf(
                    PersonnelEntity(codeName = "LINCE 1", fullName = "Juana Rabanales", roleKey = "LINCE_1", organization = "FRIO_CARNES", assignedGate = "NODO PRINCIPAL CECOM", shift = "GERENCIA 24/7", phone = "+584120000110", mapX = 50f, mapY = 30f),
                    PersonnelEntity(codeName = "LINCE 2", fullName = "Lince 2 (Por Configurar)", roleKey = "LINCE_2", organization = "FRIO_CARNES", assignedGate = "SUBGERENCIA SEGURIDAD", shift = "DIURNO / MIXTO", phone = "+584120000111", mapX = 58f, mapY = 34f),
                    PersonnelEntity(codeName = "PCP CÁRNICO", fullName = "PCP Cárnico (Por Configurar)", roleKey = "PCP_CARNICO", organization = "FRIO_CARNES", assignedGate = "ZONA CÁRNICOS", shift = "DIURNO", mapX = 28f, mapY = 62f),
                    PersonnelEntity(codeName = "PCP DESPACHO", fullName = "PCP Despacho (Por Configurar)", roleKey = "PCP_DESPACHO", organization = "FRIO_CARNES", assignedGate = "ANDÉN DESPACHO", shift = "DIURNO", mapX = 72f, mapY = 58f),
                    PersonnelEntity(codeName = "PCP RECORRIDA", fullName = "PCP Recorrida (Por Configurar)", roleKey = "PCP_RECORRIDA", organization = "FRIO_CARNES", assignedGate = "PERÍMETRO GENERAL", shift = "DIURNO", mapX = 42f, mapY = 74f),
                    PersonnelEntity(codeName = "ALFA 1", fullName = "Jefe Grupo Segumax (Alfa 1)", roleKey = "SEGUMAX_ALFA_1", organization = "SEGUMAX", assignedGate = "PORTÓN 1 Y PORTÓN 2", shift = "DIURNO (7 OFICIALES)", mapX = 20f, mapY = 25f),
                    PersonnelEntity(codeName = "AUXILIAR GARITA", fullName = "Oficial Auxiliar Segumax", roleKey = "SEGUMAX_AUXILIAR", organization = "SEGUMAX", assignedGate = "PUERTA PEATONAL / LIBRO", shift = "DIURNO", mapX = 24f, mapY = 30f),
                    PersonnelEntity(codeName = "MOTORISTA", fullName = "Motorista Recorrida Segumax", roleKey = "SEGUMAX_MOTORISTA", organization = "SEGUMAX", assignedGate = "RONDA EXTERNA / ENLACE", shift = "DIURNO", mapX = 82f, mapY = 28f),
                    PersonnelEntity(codeName = "OMEGA 2", fullName = "Oficial Omega 2 Segumax", roleKey = "SEGUMAX_OMEGA_2", organization = "SEGUMAX", assignedGate = "SALIDA CAMIONES / GRÁFICAS", shift = "DIURNO", mapX = 76f, mapY = 70f),
                    PersonnelEntity(codeName = "OMEGA 3", fullName = "Oficial Omega 3 Segumax", roleKey = "SEGUMAX_OMEGA_3", organization = "SEGUMAX", assignedGate = "CARGA / DESCARGA CÁRNICO", shift = "DIURNO", mapX = 34f, mapY = 70f),
                    PersonnelEntity(codeName = "AUXILIAR 2 (P6)", fullName = "Oficial Control Peatonal Segumax", roleKey = "SEGUMAX_AUXILIAR", organization = "SEGUMAX", assignedGate = "PUERTA PEATONAL", shift = "DIURNO", mapX = 16f, mapY = 48f),
                    PersonnelEntity(codeName = "AUXILIAR 3 (P7)", fullName = "Oficial Resguardo Portón 3 Segumax", roleKey = "SEGUMAX_AUXILIAR", organization = "SEGUMAX", assignedGate = "PORTÓN 3 (CERRADO)", shift = "DIURNO", mapX = 86f, mapY = 82f),
                    PersonnelEntity(codeName = "ALMACÉN / DESPACHO", fullName = "Coordinación Despacho MN01", roleKey = "DESPACHO_ALMACEN", organization = "FRIO_CARNES", assignedGate = "FACTURACIÓN / MN01", shift = "OPERATIVO"),
                    PersonnelEntity(codeName = "MANT. / COMPRAS", fullName = "Supervisión Mantenimiento", roleKey = "MANTENIMIENTO_COMPRAS", organization = "FRIO_CARNES", assignedGate = "TALLER / COMPRAS", shift = "OPERATIVO"),
                    PersonnelEntity(codeName = "GGHH / SSL / MÉDICO", fullName = "Gestión Humana y Servicio Médico", roleKey = "GGHH_SSL_MEDICO", organization = "FRIO_CARNES", assignedGate = "ENFERMERÍA / RRHH", shift = "OPERATIVO"),
                    PersonnelEntity(codeName = "AUDITORÍA / DIR.", fullName = "Auditoría Interna Frío Carnes", roleKey = "AUDITORIA_DIRECCION", organization = "FRIO_CARNES", assignedGate = "DIRECCIÓN EXT. 100", shift = "EJECUTIVO")
                )
            )
        }

        if (db.driverDao().count() == 0) {
            db.driverDao().insertAll(
                listOf(
                    DriverEntity(fullName = "Carlos Alberto Méndez", cedula = "V-16.432.890", phone = "0414-4521098", assignedPlate = "A45BC8D", fleetBrand = "PORCINA", defaultHelper = "Luis R. Rojas"),
                    DriverEntity(fullName = "José Gregorio Paredes", cedula = "V-19.205.311", phone = "0412-8874321", assignedPlate = "A88FG2K", fleetBrand = "FRÍO CARNES", defaultHelper = "Miguel A. Torres"),
                    DriverEntity(fullName = "Rafael Enrique Silva", cedula = "V-14.990.124", phone = "0424-3190445", assignedPlate = "A12HJ9M", fleetBrand = "PORCINA", defaultHelper = "Pedro J. Medina"),
                    DriverEntity(fullName = "Héctor Daniel Bolívar", cedula = "V-21.114.678", phone = "0416-7731209", assignedPlate = "A77KL4P", fleetBrand = "FRÍO CARNES", defaultHelper = "Andrés E. Vargas")
                )
            )
        }

        // Exact 10 company trucks: 7 En Planta, 2 Pernoctan Fuera, 1 En Taller
        if (db.fleetTruckDao().count() == 0) {
            db.fleetTruckDao().insertAll(
                listOf(
                    FleetTruckEntity(unitCode = "FC-01", plate = "A45BC8D", brand = "PORCINA / NPR", truckType = "Cava Refrigerada", driverName = "Carlos Méndez", status = "EN_PLANTA", locationNote = "Andén Carga 1"),
                    FleetTruckEntity(unitCode = "FC-02", plate = "A88FG2K", brand = "FRÍO CARNES / FVR", truckType = "Cava Refrigerada", driverName = "José Paredes", status = "EN_PLANTA", locationNote = "Estacionamiento Interno"),
                    FleetTruckEntity(unitCode = "FC-03", plate = "A12HJ9M", brand = "PORCINA / NQR", truckType = "Cava Refrigerada", driverName = "Rafael Silva", status = "EN_PLANTA", locationNote = "Andén Cárnico 2"),
                    FleetTruckEntity(unitCode = "FC-04", plate = "A77KL4P", brand = "FRÍO CARNES / NPR", truckType = "Cava Refrigerada", driverName = "Héctor Bolívar", status = "EN_PLANTA", locationNote = "Patio Portón 1"),
                    FleetTruckEntity(unitCode = "FC-05", plate = "A31MN5R", brand = "PORCINA / FTR", truckType = "Cava Pesada", driverName = "Manuel Duarte", status = "EN_PLANTA", locationNote = "Estacionamiento Interno"),
                    FleetTruckEntity(unitCode = "FC-06", plate = "A64OP1T", brand = "FRÍO CARNES / NPR", truckType = "Cava Refrigerada", driverName = "Víctor Peña", status = "EN_PLANTA", locationNote = "Zona Cestas"),
                    FleetTruckEntity(unitCode = "FC-07", plate = "A92QR6V", brand = "FRÍO CARNES / NKR", truckType = "Distribución Local", driverName = "Óscar Zambrano", status = "EN_PLANTA", locationNote = "Patio Central"),
                    FleetTruckEntity(unitCode = "FC-08", plate = "A53ST7W", brand = "PORCINA / FVR", truckType = "Cava Ruta", driverName = "Darwin Cedeño", status = "PERNOCTA_FUERA", locationNote = "Ruta Valencia / Centro"),
                    FleetTruckEntity(unitCode = "FC-09", plate = "A19UV3X", brand = "FRÍO CARNES / NPR", truckType = "Cava Ruta", driverName = "Wilmer León", status = "PERNOCTA_FUERA", locationNote = "Ruta Caracas / Guarenas"),
                    FleetTruckEntity(unitCode = "FC-10", plate = "A07WX9Z", brand = "FRÍO CARNES / NQR", truckType = "Cava Refrigerada", driverName = "Sin Asignar", status = "EN_TALLER", locationNote = "Taller Mecánico Externo (Frenos/Thermo)")
                )
            )
        }

        if (db.cameraNodeDao().count() == 0) {
            db.cameraNodeDao().insertAll(
                listOf(
                    CameraNodeEntity(cameraCode = "CAM-01", name = "Portón 1 (Vehículo Pesado)", zone = "Portón 1", streamUrl = "rtsp://100.64.0.10:554/cam1", isOnline = true),
                    CameraNodeEntity(cameraCode = "CAM-02", name = "Portón 2 (Vehículo Liviano)", zone = "Portón 2", streamUrl = "rtsp://100.64.0.10:554/cam2", isOnline = true),
                    CameraNodeEntity(cameraCode = "CAM-03", name = "Portón 3 (Cerrado Perimetral)", zone = "Portón 3", streamUrl = "rtsp://100.64.0.10:554/cam3", isOnline = true),
                    CameraNodeEntity(cameraCode = "CAM-04", name = "Puerta Peatonal / Garita Alfa 1", zone = "Garita Principal", streamUrl = "rtsp://100.64.0.10:554/cam4", isOnline = true),
                    CameraNodeEntity(cameraCode = "CAM-05", name = "Zona Carga/Descarga Cárnico", zone = "Omega 3 / Cárnicos", streamUrl = "rtsp://100.64.0.10:554/cam5", isOnline = true),
                    CameraNodeEntity(cameraCode = "CAM-06", name = "Andén Despacho & Cestas", zone = "Omega 2 / Despacho", streamUrl = "rtsp://100.64.0.10:554/cam6", isOnline = true)
                )
            )
        }

        if (db.dispatchDao().count() == 0) {
            val h1 = KeystoreCryptoManager.sha256("A45BC8D|SADA-2026-8841|FC-01")
            db.dispatchDao().insertAll(
                listOf(
                    DispatchRecordEntity(
                        dateStr = "Hoy",
                        timeStr = "06:45",
                        gateId = "PORTON_1_PESADO",
                        direction = "SALIDA",
                        driverName = "Carlos Alberto Méndez",
                        driverCedula = "V-16.432.890",
                        plate = "A45BC8D",
                        guiaSada = "SADA-AR-884120",
                        guiaCesta = "GC-004912",
                        basketCount = 140,
                        weightKg = 2850.0,
                        sealNumber = "PR-99214",
                        destination = "Centro Distribución Valencia / Mayoristas",
                        helperName = "Luis R. Rojas",
                        fleetBrand = "PORCINA",
                        notes = "Carga de jamón cocido, bologna y chuleta ahumada verificada por Omega 2.",
                        validadoPcp = true,
                        validadoLince1 = false,
                        validadoLince2 = false,
                        validationState = "VALIDADO_PCP",
                        createdBy = "Omega 2 Segumax",
                        recordHash = h1
                    )
                )
            )
        }

        if (db.materialExitDao().count() == 0) {
            db.materialExitDao().insertAll(
                listOf(
                    MaterialExitEntity(
                        exitType = "GARANTIA",
                        providerOrTech = "Tec. J. Villalobos / RefriAragua C.A.",
                        companyName = "RefriAragua Servicios",
                        serialDescription = "Compresor ThermoKing SN-TK88421 (Unidad FC-10)",
                        conditionNote = "Salida para evaluación técnica y garantía de bobina.",
                        requesterApproval = "Jefe Mantenimiento (Ext. 150)",
                        authEmailRef = "autorizacion-mant-0419@friocarnes.com",
                        controlSeal = "PCP-MANT-018",
                        validadoPcp = true,
                        validadoLince1 = false,
                        validadoLince2 = false,
                        validationState = "VALIDADO_PCP",
                        createdBy = "Mantenimiento",
                        recordHash = KeystoreCryptoManager.sha256("SN-TK88421|GARANTIA")
                    )
                )
            )
        }

        if (db.supplyReceiptDao().count() == 0) {
            db.supplyReceiptDao().insertAll(
                listOf(
                    SupplyReceiptEntity(
                        providerName = "Empaques Industriales Aragua, C.A.",
                        providerRif = "J-31204589-2",
                        invoiceNumber = "FAC-004821",
                        issueDate = "29/12/2026",
                        dueDate = "13/01/2027",
                        warehouseCode = "MN01",
                        itemCode = "EMP-TRIP-45",
                        description = "Tripa fibrosa calibre 45mm embutidos cocidos",
                        quantity = 1200.0,
                        unit = "MTS",
                        unitCost = 1.45,
                        ivaPercent = 16.0,
                        totalAmount = 2018.40,
                        reconciliationStatus = "PENDIENTE_COMPRAS",
                        createdBy = "Almacén MN01",
                        recordHash = KeystoreCryptoManager.sha256("FAC-004821|MN01|1200.0")
                    )
                )
            )
        }

        if (db.humanHealthDao().count() == 0) {
            db.humanHealthDao().insertAll(
                listOf(
                    HumanHealthRecordEntity(
                        recordType = "PERMISO_LABORAL",
                        workerName = "Mariana Rodríguez",
                        workerCedula = "V-23.410.552",
                        age = 29,
                        department = "Empaque y Cárnicos",
                        timeFrom = "13:00",
                        timeTo = "16:30",
                        returnDate = "Mismo día",
                        catalogReason = "Cita Médica / Control",
                        diagnosisOrDetail = "Control odontológico con justificativo adjunto.",
                        signedSupervisor = true,
                        signedWorker = true,
                        signedGghh = false,
                        createdBy = "GGHH Ext. 140",
                        recordHash = KeystoreCryptoManager.sha256("V-23.410.552|PERMISO")
                    )
                )
            )
        }

        if (db.auditLogDao().getLastEntry() == null) {
            val genesisPrev = "0000000000000000000000000000000000000000000000000000000000000000"
            val payload = "SYSTEM|LINCE_1|INICIALIZACION|Núcleo Local-First Embutidos Frío Carnes RIF J-30788196-8 inicializado|$genesisPrev"
            db.auditLogDao().insert(
                AuditLogEntity(
                    actorName = "Juana Rabanales",
                    actorRole = "LINCE_1",
                    moduleName = "SISTEMA",
                    action = "INICIALIZACIÓN ZERO-TRUST",
                    detail = "Base de datos local cifrada y cadena SHA-256 iniciada para Santa Cruz, Aragua.",
                    previousHash = genesisPrev,
                    entryHash = KeystoreCryptoManager.sha256(payload)
                )
            )
        }
    }
}
