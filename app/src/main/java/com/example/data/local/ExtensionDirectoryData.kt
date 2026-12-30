package com.example.data.local

import com.example.domain.model.InternalExtension

object ExtensionDirectoryData {
    val extensions: List<InternalExtension> = listOf(
        InternalExtension("Dirección General", "100", "100", "Dirección / Lince 1", "Escalamiento estratégico y aprobaciones ejecutivas"),
        InternalExtension("Finanzas / Tesorería", "102 - 103", "102", "Finanzas", "Pagos a proveedores, retenciones y conciliación bancaria"),
        InternalExtension("Seguridad / Garita (Alfa 1 / Lince)", "110 - 111", "110", "Lince 1 / Alfa 1", "Control Portón 1, Portón 2, Peatonal y novedades 24/7"),
        InternalExtension("Compras", "120 - 123", "120", "Compras", "Órdenes de compra, recepción de insumos y proveedores"),
        InternalExtension("Sistemas / TI", "131 - 133", "131", "Sistemas", "Soporte red Tailscale, cámaras IP CECOM y terminales"),
        InternalExtension("GGHH / Gestión Humana", "140 - 142", "140", "GGHH", "Permisos laborales, nómina, ingresos y reposos"),
        InternalExtension("SSL (Seguridad y Salud Laboral)", "143", "143", "SSL", "Incidentes laborales, dotación EPP y prevención"),
        InternalExtension("Servicio Médico / Enfermería", "144", "144", "Servicio Médico", "Atención primaria, validación de reposos y diagnósticos"),
        InternalExtension("Mantenimiento / Repuestos", "150 - 152", "150", "Mantenimiento", "Salida de equipos a reparación/garantía y calderas/frío"),
        InternalExtension("Facturación / Despacho", "160", "160", "PCP Despacho / Omega 2", "Guías SADA, control de cestas y salida de cavas"),
        InternalExtension("Ventas", "161", "161", "Ventas", "Pedidos comerciales y rutas de distribución"),
        InternalExtension("Insumos (Almacén MN01)", "162", "162", "Almacén", "Recepción de materia prima, tripas, empaques y etiquetas"),
        InternalExtension("Cárnicos", "170", "170", "PCP Cárnico / Omega 3", "Zona de carga y descarga de materia prima cárnica"),
        InternalExtension("Control de Calidad", "171", "171", "Calidad", "Verificación cadena de frío, lotes y certificados"),
        InternalExtension("Producción", "172 - 173", "172", "Producción", "Líneas de cocidos, ahumados y embutidos"),
        InternalExtension("Auditoría Interna", "174 - 175", "174", "Auditoría", "Control de pérdidas, bitácoras inmutables y arqueos")
    )
}
