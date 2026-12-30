package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.export.ExternalCommsHelper
import com.example.ui.components.FrioCarnesInputField
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.BannerTone
import com.example.ui.viewmodel.FrioCarnesUiState
import com.example.ui.viewmodel.FrioCarnesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AuditAiScreen(
    state: FrioCarnesUiState,
    strings: AppStrings,
    viewModel: FrioCarnesViewModel
) {
    val context = LocalContext.current
    var incidentLocation by remember { mutableStateOf("Portón 1 / Carga Cárnico") }
    var incidentDetail by remember { mutableStateOf("") }
    var incidentPhotoUri by remember { mutableStateOf("") }

    var aiQuery by remember { mutableStateOf("") }
    var showKeyConfig by remember { mutableStateOf(false) }
    var customApiKeyInput by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            incidentPhotoUri = uri.toString()
            viewModel.showBanner("FOTO ADJUNTADA", "Evidencia lista para novedad.", BannerTone.SUCCESS)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Rapid Incident Reporter (PCP / Lince / Segumax) with WhatsApp Escalation
        item {
            SectionCard(
                title = strings.rapidIncidentTitle,
                accentColor = CrimsonAlert,
                badge = "ENLACE INMEDIATO"
            ) {
                FrioCarnesInputField(incidentLocation, { incidentLocation = it }, "Zona / Portón / Puesto", "Portón 1 / Cárnicos / Despacho")
                FrioCarnesInputField(incidentDetail, { incidentDetail = it }, "Descripción de la Novedad", "Detalle inmediato para Lince 1 y Lince 2", singleLine = false)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Adjuntar foto novedad", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (incidentPhotoUri.isBlank()) "FOTO" else "FOTO OK", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = {
                            if (incidentDetail.isBlank()) {
                                viewModel.showBanner("DESCRIPCIÓN VACÍA", "Escriba la novedad antes de enviar.", BannerTone.DANGER)
                                return@Button
                            }
                            viewModel.logRapidIncident(incidentLocation, incidentDetail, incidentPhotoUri)
                            incidentDetail = ""
                            incidentPhotoUri = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = TextPrimary),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("submit_incident_button")
                    ) {
                        Icon(Icons.Default.ReportProblem, contentDescription = "Registrar novedad", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("REGISTRAR", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            ExternalCommsHelper.openWhatsApp(
                                context,
                                null,
                                "ALERTA FRÍO CARNES [$incidentLocation]: ${incidentDetail.ifBlank { "Solicitud de verificación Lince 1/2" }}"
                            )
                        },
                        border = BorderStroke(1.dp, EmeraldValid),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldValid),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = "Escalar WhatsApp", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WA", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // 2. Gemini AI Loss Control & Predictive Diagnostics (with Keystore-encrypted API Key panel)
        item {
            SectionCard(
                title = strings.aiAssistantTitle,
                accentColor = CryoCyan,
                badge = if (state.hasCustomGeminiKey) "KEY PROPIA CIFRADA" else "CERT-PINNED"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auditoría predictiva de despachos SADA, flota PORCINA y red Tailscale.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showKeyConfig = !showKeyConfig }) {
                        Icon(Icons.Default.Key, contentDescription = "Configurar Gemini API Key", tint = LinceGold)
                    }
                }

                if (showKeyConfig) {
                    OutlinedTextField(
                        value = customApiKeyInput,
                        onValueChange = { customApiKeyInput = it },
                        label = { Text("Mi API Key Gemini (Se cifra en Android Keystore)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.saveCustomGeminiKey(customApiKeyInput)
                                customApiKeyInput = ""
                                showKeyConfig = false
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("CIFRAR Y GUARDAR", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.saveCustomGeminiKey("")
                                showKeyConfig = false
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("USAR DEFAULT", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                val quickPrompts = listOf(
                    "Analiza riesgos de pérdida en despachos SADA y cestas pendientes de Lince 1/2.",
                    "Evalúa estado de la flota de 10 camiones y unidades en taller/fuera.",
                    "Predice posibles fallas en sincronización Local-First Tailscale o CECOM."
                )
                quickPrompts.forEach { p ->
                    Surface(
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, SubtleBorder),
                        shape = RoundedCornerShape(8.dp),
                        onClick = { aiQuery = p },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.CenterStart) {
                            Text(p, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }

                FrioCarnesInputField(aiQuery, { aiQuery = it }, "Consulta para Gemini AI", "Escriba análisis o diagnóstico...", singleLine = false)

                Button(
                    onClick = { viewModel.runAiAnalysis(aiQuery) },
                    enabled = !state.isAiLoading && aiQuery.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CryoCyan, contentColor = ObsidianBg),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("run_ai_diagnostics_button")
                ) {
                    if (state.isAiLoading) {
                        CircularProgressIndicator(color = ObsidianBg, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Default.Psychology, contentDescription = "Ejecutar IA", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("EJECUTAR ANÁLISIS GEMINI", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (state.aiResponse.isNotBlank()) {
                    Surface(
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, EmeraldValid.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.aiResponse,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // 3. Immutable SHA-256 Audit Trail
        item {
            SectionCard(
                title = strings.auditTrailTitle,
                accentColor = EmeraldValid,
                badge = "${state.auditLogs.size} REGISTROS"
            ) {
                Text(
                    text = "Cada evento encadena su hash SHA-256 con el registro anterior para integridad forense.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }

        items(state.auditLogs.take(40), key = { it.id }) { log ->
            val fmt = remember(log.timestamp) {
                SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp))
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfacePanel),
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${log.moduleName} • ${log.action}", style = MaterialTheme.typography.labelSmall, color = CryoCyan)
                        Text(fmt, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Text("${log.actorName} (${log.actorRole}): ${log.detail}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("SHA256: ${log.entryHash.take(20)}...", style = MaterialTheme.typography.labelSmall, color = EmeraldValid)
                        StatusPill(log.syncStatus, if (log.syncStatus == "SYNCED") EmeraldValid else LinceGold)
                    }
                }
            }
        }
    }
}
