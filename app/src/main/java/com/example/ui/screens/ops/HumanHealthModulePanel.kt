package com.example.ui.screens.ops

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.FrioCarnesInputField
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.ui.viewmodel.BannerTone
import com.example.ui.viewmodel.FrioCarnesUiState
import com.example.ui.viewmodel.FrioCarnesViewModel

@Composable
fun HumanHealthModulePanel(
    state: FrioCarnesUiState,
    viewModel: FrioCarnesViewModel
) {
    var recordType by remember { mutableStateOf("PERMISO_LABORAL") }
    var workerName by remember { mutableStateOf("") }
    var workerCedula by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("Producción / Cárnicos") }
    var timeFrom by remember { mutableStateOf("08:00") }
    var timeTo by remember { mutableStateOf("12:00") }
    var returnDate by remember { mutableStateOf("") }
    var catalogReason by remember { mutableStateOf("Cita Médica / Control") }
    var diagnosisOrDetail by remember { mutableStateOf("") }
    var attachmentUri by remember { mutableStateOf("") }
    var signedSupervisor by remember { mutableStateOf(false) }
    var signedWorker by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            attachmentUri = uri.toString()
            viewModel.showBanner("SOPORTE ADJUNTADO", "Justificativo médico/RRHH vinculado.", BannerTone.SUCCESS)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(
            title = "GESTIÓN HUMANA, PERMISOS Y SERVICIO MÉDICO (SSL)",
            accentColor = CryoCyan,
            badge = "EXT. 140-144"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("PERMISO_LABORAL", "REPOSO_MEDICO", "INCIDENTE_LABORAL").forEach { type ->
                    FilterChip(
                        selected = recordType == type,
                        onClick = { recordType = type },
                        label = { Text(type.replace("_", " "), style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(workerName, { workerName = it }, "Trabajador", "Nombre y Apellido", modifier = Modifier.weight(1.3f))
                FrioCarnesInputField(workerCedula, { workerCedula = it }, "C.I.", "V-23.410.552", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(department, { department = it }, "Departamento", "Cárnicos / Empaque", modifier = Modifier.weight(1.4f))
                FrioCarnesInputField(age, { age = it }, "Edad", "30", modifier = Modifier.weight(0.6f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(timeFrom, { timeFrom = it }, "Desde (Hora/Fecha)", "08:00", modifier = Modifier.weight(1f))
                FrioCarnesInputField(timeTo, { timeTo = it }, "Hasta (Hora/Fecha)", "12:00", modifier = Modifier.weight(1f))
            }
            if (recordType != "PERMISO_LABORAL") {
                FrioCarnesInputField(returnDate, { returnDate = it }, "Fecha de Reintegro", "dd/mm/aaaa")
            }
            FrioCarnesInputField(catalogReason, { catalogReason = it }, "Motivo Catalogado", "Cita Médica / Personal / Accidente")
            FrioCarnesInputField(
                diagnosisOrDetail,
                { diagnosisOrDetail = it },
                if (recordType == "PERMISO_LABORAL") "Explicación Obligatoria" else "Diagnóstico / Detalle SSL",
                "Describa motivo o diagnóstico médico",
                singleLine = false
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = "Adjuntar soporte")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (attachmentUri.isBlank()) "ADJUNTAR JUSTIFICATIVO / SELLO" else "SOPORTE ADJUNTO OK",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = signedSupervisor,
                    onClick = { signedSupervisor = !signedSupervisor },
                    label = { Text("Firma Sup. Inmediato", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = signedWorker,
                    onClick = { signedWorker = !signedWorker },
                    label = { Text("Firma Trabajador", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                )
            }

            Button(
                onClick = {
                    if (workerName.isBlank() || diagnosisOrDetail.isBlank()) {
                        viewModel.showBanner("EXPEDIENTE INCOMPLETO", "Nombre del trabajador y explicación/diagnóstico son obligatorios.", BannerTone.DANGER)
                        return@Button
                    }
                    viewModel.submitHumanHealthRecord(
                        recordType, workerName, workerCedula, age.toIntOrNull() ?: 0,
                        department, timeFrom, timeTo, returnDate, catalogReason,
                        diagnosisOrDetail, attachmentUri, signedSupervisor, signedWorker
                    )
                    workerName = ""
                    workerCedula = ""
                    diagnosisOrDetail = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = CryoCyan, contentColor = ObsidianBg),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_human_health_button")
            ) {
                Text("GUARDAR EXPEDIENTE GGHH / SSL", style = MaterialTheme.typography.labelMedium)
            }
        }

        SectionCard(title = "EXPEDIENTES RECIENTES DE PERSONAL Y SSL", accentColor = LinceGold) {
            state.humanHealthRecords.forEach { rec ->
                Surface(
                    color = ObsidianBg,
                    border = BorderStroke(1.dp, SubtleBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${rec.workerName} (${rec.department})", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            StatusPill(rec.recordType, CryoCyan)
                        }
                        Text("${rec.catalogReason} | ${rec.timeFrom} - ${rec.timeTo}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusPill("SUP: ${if (rec.signedSupervisor) "OK" else "PEND"}", if (rec.signedSupervisor) EmeraldValid else TextMuted)
                            StatusPill("GGHH: ${if (rec.signedGghh) "OK" else "PEND"}", if (rec.signedGghh) EmeraldValid else LinceGold)
                            if (!rec.signedGghh) {
                                TextButton(onClick = { viewModel.approveHumanHealthGghh(rec) }) {
                                    Text("FIRMAR GGHH", style = MaterialTheme.typography.labelSmall, color = EmeraldValid)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
