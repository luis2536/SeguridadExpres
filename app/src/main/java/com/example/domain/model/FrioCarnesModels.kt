package com.example.domain.model

enum class AppLanguage(val code: String, val label: String) {
    ES_LA("es-LA", "ES-LA"),
    EN("en", "EN")
}

enum class FrioCarnesRole(
    val displayName: String,
    val shortBadge: String,
    val division: String,
    val isPrincipalNode: Boolean = false,
    val canValidateLince1: Boolean = false,
    val canValidateLince2: Boolean = false,
    val canValidatePcp: Boolean = false
) {
    LINCE_1("Lince 1 — Gerencia Seguridad", "LINCE 1", "Gerencia Frío Carnes", isPrincipalNode = true, canValidateLince1 = true),
    LINCE_2("Lince 2 — Subgerencia Seguridad", "LINCE 2", "Gerencia Frío Carnes", canValidateLince2 = true),
    PCP_CARNICO("PCP Cárnico", "PCP CAR", "PCP Interno Frío Carnes", canValidatePcp = true),
    PCP_DESPACHO("PCP Despacho", "PCP DES", "PCP Interno Frío Carnes", canValidatePcp = true),
    PCP_RECORRIDA("PCP Recorrida", "PCP REC", "PCP Interno Frío Carnes", canValidatePcp = true),
    SEGUMAX_ALFA_1("Alfa 1 — Puerta Principal", "ALFA 1", "Segumax (Jefe Grupo)"),
    SEGUMAX_AUXILIAR("Auxiliar — Garita", "AUXILIAR", "Segumax"),
    SEGUMAX_MOTORISTA("Motorista — Recorrida", "MOTORISTA", "Segumax"),
    SEGUMAX_OMEGA_2("Omega 2 — Control Camiones", "OMEGA 2", "Segumax"),
    SEGUMAX_OMEGA_3("Omega 3 — Carga/Descarga Cárnico", "OMEGA 3", "Segumax"),
    DESPACHO_ALMACEN("Despacho / Facturación / Almacén", "ALMACÉN", "Frío Carnes"),
    MANTENIMIENTO_COMPRAS("Mantenimiento / Compras", "MANT/COMP", "Frío Carnes"),
    GGHH_SSL_MEDICO("GGHH / SSL / Servicio Médico", "GGHH/SSL", "Frío Carnes"),
    AUDITORIA_DIRECCION("Auditoría / Dirección", "AUDITORÍA", "Frío Carnes");

    val isSecurityCommand: Boolean
        get() = this == LINCE_1 || this == LINCE_2

    val isSegumaxOrGarita: Boolean
        get() = this == SEGUMAX_ALFA_1 || this == SEGUMAX_AUXILIAR ||
            this == SEGUMAX_MOTORISTA || this == SEGUMAX_OMEGA_2 || this == SEGUMAX_OMEGA_3

    val canEditSystemConfig: Boolean
        get() = this == LINCE_1 || this == LINCE_2

    val canExportReports: Boolean
        get() = this == LINCE_1 || this == LINCE_2 || this == AUDITORIA_DIRECCION || this == DESPACHO_ALMACEN
}

enum class GateId(val labelEs: String, val labelEn: String, val vehicleRule: String, val isOperational: Boolean) {
    PORTON_1_PESADO("Portón 1 — Pesado", "Gate 1 — Heavy", "Camiones / Cava / Cargas", true),
    PORTON_2_LIVIANO("Portón 2 — Liviano", "Gate 2 — Light", "Vehículos livianos / Visitas", true),
    PORTON_3_CERRADO("Portón 3 — Cerrado", "Gate 3 — Locked", "CERRADO PERMANENTE", false),
    PUERTA_PEATONAL("Puerta Peatonal", "Pedestrian Gate", "Personal / Contratistas", true)
}

enum class ValidationState(val labelEs: String, val labelEn: String) {
    BLOQUEADO_SIN_LINCE("BLOQUEADO (Requiere Lince 1 + 2)", "LOCKED (Needs Lince 1 + 2)"),
    VALIDADO_PCP("PCP OK — Esperando Lince 1/2", "PCP OK — Awaiting Lince 1/2"),
    PARCIAL_LINCE("Validación Parcial (Falta Lince 1/2)", "Partial Lince (Needs Dual)"),
    APROBADO_FINAL("APROBADO (Lince 1 + Lince 2)", "APPROVED (Lince 1 + Lince 2)"),
    RECHAZADO("RECHAZADO", "REJECTED")
}

enum class FleetStatus(val labelEs: String, val labelEn: String) {
    EN_PLANTA("En Planta", "In Plant"),
    PERNOCTA_FUERA("Pernocta Fuera", "Overnight Outside"),
    EN_TALLER("En Taller", "In Workshop"),
    EN_CARGA("En Zona Carga", "Loading Bay"),
    EN_RUTA("En Ruta", "On Route")
}

data class InternalExtension(
    val department: String,
    val extensionRange: String,
    val primaryDial: String,
    val escalationRole: String,
    val notes: String
)
