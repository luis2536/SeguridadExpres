package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.export.ExternalCommsHelper
import com.example.data.local.FleetTruckEntity
import com.example.domain.model.FrioCarnesRole
import com.example.ui.components.PlantPerimeterRadarCanvas
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrioCarnesUiState
import com.example.ui.viewmodel.FrioCarnesViewModel

@Composable
fun DashboardScreen(
    state: FrioCarnesUiState,
    strings: AppStrings,
    viewModel: FrioCarnesViewModel
) {
    val context = LocalContext.current
    var selectedTruckForEdit by remember { mutableStateOf<FleetTruckEntity?>(null) }

    val enPlantaCount = state.fleet.count { it.status == "EN_PLANTA" }
    val fueraCount = state.fleet.count { it.status == "PERNOCTA_FUERA" }
    val tallerCount = state.fleet.count { it.status == "EN_TALLER" }

    val pendingDispatches = state.dispatches.filter {
        it.validationState != "APROBADO_FINAL" && it.validationState != "RECHAZADO"
    }
    val pendingMaterials = state.materialExits.filter {
        it.validationState != "APROBADO_FINAL" && it.validationState != "RECHAZADO"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dual Lince Zero-Trust Enforcement Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AmberPillBg),
                border = BorderStroke(1.dp, LinceGold.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Bloqueo Dual Lince", tint = LinceGold)
                    Text(
                        text = strings.dualLinceRuleBanner,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        // KPI Summary Row + Quick Comms (WhatsApp / Dialer / PDF / CSV)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricTile("EN PLANTA", "$enPlantaCount/${state.fleet.size}", EmeraldValid, Modifier.weight(1f))
                KpiMetricTile("PERNOCTA FUERA", "$fueraCount", LinceGold, Modifier.weight(1f))
                KpiMetricTile("EN TALLER", "$tallerCount", CrimsonAlert, Modifier.weight(1f))
                KpiMetricTile("PEND. LINCE", "${pendingDispatches.size + pendingMaterials.size}", CryoCyan, Modifier.weight(1f))
            }
        }

        // Quick Operational Comms & Export Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        ExternalCommsHelper.openWhatsApp(
                            context,
                            null,
                            "FRÍO CARNES (${state.activeRole.shortBadge}): Reporte operativo desde ${state.activeGate.labelEs}. Flota Planta: $enPlantaCount, Fuera: $fueraCount, Taller: $tallerCount."
                        )
                    },
                    border = BorderStroke(1.dp, EmeraldValid),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldValid),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("whatsapp_quick_button")
                ) {
                    Icon(Icons.Default.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WHATSAPP", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = { ExternalCommsHelper.dialPhone(context, "110") },
                    border = BorderStroke(1.dp, CryoCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CryoCyan),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("call_garita_button")
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Llamar Garita", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("GARITA 110", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (state.activeRole.canExportReports) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.exportAndSharePdf(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert.copy(alpha = 0.2f), contentColor = CrimsonAlert),
                        border = BorderStroke(1.dp, CrimsonAlert),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_pdf_button")
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = "PDF", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exportPdfBtn, style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = { viewModel.exportAndShareCsv(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldValid.copy(alpha = 0.2f), contentColor = EmeraldValid),
                        border = BorderStroke(1.dp, EmeraldValid),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_csv_button")
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = "CSV", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exportCsvBtn, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // 3D Tactical Plant Radar & Personnel Positions
        item {
            SectionCard(
                title = "RASTREO PERIMETRAL Y POSICIÓN DE OFICIALES",
                accentColor = CryoCyan,
                badge = "${state.personnel.count { it.isActive }} ACTIVOS"
            ) {
                PlantPerimeterRadarCanvas(personnel = state.personnel)
            }
        }

        // Dual Lince Validation Queue (Dispatches)
        item {
            SectionCard(
                title = strings.validationQueueTitle,
                accentColor = LinceGold,
                badge = if (state.activeRole.isSecurityCommand) "AUTORIDAD LINCE" else "SOLO LECTURA / PCP"
            ) {
                if (pendingDispatches.isEmpty() && pendingMaterials.isEmpty()) {
                    Text(
                        text = "No hay despachos ni salidas de material bloqueados pendientes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }

                pendingDispatches.forEach { d ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianBg),
                        border = BorderStroke(1.dp, SubtleBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${d.plate} • ${d.fleetBrand} (${d.direction})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                StatusPill(text = d.validationState, color = LinceGold)
                            }
                            Text(
                                text = "Chofer: ${d.driverName} (${d.driverCedula}) | SADA: ${d.guiaSada} | Cestas: ${d.basketCount} (${d.weightKg} kg) | Precinto: ${d.sealNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill("PCP: ${if (d.validadoPcp) "OK" else "PEND"}", if (d.validadoPcp) EmeraldValid else TextMuted)
                                StatusPill("LINCE 1: ${if (d.validadoLince1) "OK" else "BLOQ"}", if (d.validadoLince1) EmeraldValid else CrimsonAlert)
                                StatusPill("LINCE 2: ${if (d.validadoLince2) "OK" else "BLOQ"}", if (d.validadoLince2) EmeraldValid else CrimsonAlert)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.validateDispatch(d, approve = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldValid, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("validate_dispatch_${d.id}")
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = strings.approveBtn, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.approveBtn, style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.validateDispatch(d, approve = false) },
                                    border = BorderStroke(1.dp, CrimsonAlert),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("reject_dispatch_${d.id}")
                                ) {
                                    Text(strings.rejectBtn, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                pendingMaterials.forEach { m ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianBg),
                        border = BorderStroke(1.dp, PorcinaPurple.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "[${m.exitType}] ${m.serialDescription}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(m.validationState, LinceGold)
                            }
                            Text(
                                text = "Contratista/Prov: ${m.providerOrTech} (${m.companyName}) | Sello PCP: ${m.controlSeal}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.validateMaterialExit(m, approve = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldValid, contentColor = ObsidianBg),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(strings.approveBtn, style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.validateMaterialExit(m, approve = false) },
                                    border = BorderStroke(1.dp, CrimsonAlert),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(strings.rejectBtn, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 10-Unit Company Fleet Control
        item {
            SectionCard(
                title = strings.fleetSummaryTitle,
                accentColor = CryoCyan,
                badge = "7 PLANTA / 2 FUERA / 1 TALLER"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.fleet.forEach { truck ->
                        val statusColor = when (truck.status) {
                            "EN_PLANTA" -> EmeraldValid
                            "PERNOCTA_FUERA" -> LinceGold
                            "EN_TALLER" -> CrimsonAlert
                            else -> CryoCyan
                        }
                        Surface(
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, SubtleBorder),
                            shape = RoundedCornerShape(10.dp),
                            onClick = {
                                if (state.activeRole.isSecurityCommand || state.activeRole == FrioCarnesRole.DESPACHO_ALMACEN) {
                                    selectedTruckForEdit = truck
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${truck.unitCode} • ${truck.plate} (${truck.brand})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${truck.driverName} — ${truck.locationNote}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                }
                                StatusPill(text = truck.status, color = statusColor)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedTruckForEdit?.let { truck ->
        var note by remember(truck) { mutableStateOf(truck.locationNote) }
        AlertDialog(
            onDismissRequest = { selectedTruckForEdit = null },
            containerColor = SurfacePanel,
            title = { Text("Actualizar ${truck.unitCode} (${truck.plate})", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ubicación / Observación") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    listOf("EN_PLANTA", "PERNOCTA_FUERA", "EN_TALLER", "EN_CARGA", "EN_RUTA").forEach { st ->
                        OutlinedButton(
                            onClick = {
                                viewModel.updateFleetStatus(truck.id, st, note)
                                selectedTruckForEdit = null
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(st, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTruckForEdit = null }) { Text("Cerrar") }
            }
        )
    }
}

@Composable
private fun KpiMetricTile(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfacePanel),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = color)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}
