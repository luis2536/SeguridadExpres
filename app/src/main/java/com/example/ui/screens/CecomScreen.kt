package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.export.ExternalCommsHelper
import com.example.data.local.CameraNodeEntity
import com.example.data.local.ExtensionDirectoryData
import com.example.data.local.PersonnelEntity
import com.example.domain.model.FrioCarnesRole
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrioCarnesUiState
import com.example.ui.viewmodel.FrioCarnesViewModel

@Composable
fun CecomScreen(
    state: FrioCarnesUiState,
    strings: AppStrings,
    viewModel: FrioCarnesViewModel
) {
    val context = LocalContext.current
    var directoryQuery by remember { mutableStateOf("") }
    var hostInput by remember(state.tailscaleState.targetPrincipalHost) {
        mutableStateOf(state.tailscaleState.targetPrincipalHost)
    }
    var tokenInput by remember { mutableStateOf("") }
    var editingCamera by remember { mutableStateOf<CameraNodeEntity?>(null) }
    var editingPerson by remember { mutableStateOf<PersonnelEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Tailscale Principal Node & Mesh Sync
        item {
            SectionCard(
                title = strings.tailscaleMeshTitle,
                accentColor = EmeraldValid,
                badge = if (state.tailscaleState.isPrincipalServerRunning) "NODO ACTIVO" else "LOCAL-FIRST"
            ) {
                Text(
                    text = "IP Local/Tailscale: ${state.tailscaleState.localBindIp}:8765 • ${state.tailscaleState.lastSyncMessage}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Recibidos: ${state.tailscaleState.packetsReceived} | Enviados: ${state.tailscaleState.packetsSent}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CryoCyan
                )

                if (state.activeRole == FrioCarnesRole.LINCE_1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.startPrincipalTailscaleServer() },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldValid, contentColor = ObsidianBg),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("ACTIVAR NODO LINCE 1", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { viewModel.stopPrincipalTailscaleServer() },
                            border = BorderStroke(1.dp, CrimsonAlert),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("DETENER NODO", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = hostInput,
                        onValueChange = { hostInput = it },
                        label = { Text("IP Tailscale Lince 1 (ej. 100.64.0.10:8765)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("Token Mesh Cifrado (Keystore)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.configureTailscaleTarget(hostInput, tokenInput) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("GUARDAR NODO", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { viewModel.syncViaTailscale() },
                            colors = ButtonDefaults.buttonColors(containerColor = CryoCyan, contentColor = ObsidianBg),
                            modifier = Modifier.weight(1.2f).height(48.dp).testTag("sync_tailscale_button")
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = "Sync Tailscale", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.syncTailscaleBtn, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // 2. CECOM CCTV IP Cameras
        item {
            SectionCard(
                title = strings.cecomCctvTitle,
                accentColor = CryoCyan,
                badge = "${state.cameras.count { it.isOnline }}/${state.cameras.size} ONLINE"
            ) {
                state.cameras.forEach { cam ->
                    Surface(
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, SubtleBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${cam.cameraCode} • ${cam.name}", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                }
                                Text(cam.streamUrl, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                            }
                            Row {
                                if (state.activeRole.canEditSystemConfig) {
                                    IconButton(onClick = { editingCamera = cam }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar URL cámara", tint = LinceGold)
                                    }
                                }
                                IconButton(onClick = { ExternalCommsHelper.openCameraStream(context, cam.streamUrl) }) {
                                    Icon(Icons.Default.Videocam, contentDescription = "Abrir stream ${cam.cameraCode}", tint = CryoCyan)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Configurable Command & Personnel Roster (Lince 1 / Lince 2 can rename Lince 2, PCPs, Segumax)
        if (state.activeRole.canEditSystemConfig) {
            item {
                SectionCard(
                    title = strings.personnelConfigTitle,
                    accentColor = LinceGold,
                    badge = "LINCE 1/2"
                ) {
                    state.personnel.take(10).forEach { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${p.codeName} (${p.organization})", style = MaterialTheme.typography.labelSmall, color = LinceGold)
                                Text(p.fullName, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            }
                            IconButton(onClick = { editingPerson = p }) {
                                Icon(Icons.Default.Edit, contentDescription = "Configurar nombre ${p.codeName}", tint = CryoCyan)
                            }
                        }
                    }
                }
            }
        }

        // 4. Offline Internal Extension Directory (100 - 175)
        item {
            SectionCard(
                title = strings.directoryTitle,
                accentColor = CryoCyan,
                badge = "OFFLINE 100%"
            ) {
                OutlinedTextField(
                    value = directoryQuery,
                    onValueChange = { directoryQuery = it },
                    label = { Text("Buscar departamento o extensión...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar extensión") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("directory_search_input")
                )

                val filtered = ExtensionDirectoryData.extensions.filter {
                    directoryQuery.isBlank() ||
                        it.department.contains(directoryQuery, ignoreCase = true) ||
                        it.extensionRange.contains(directoryQuery, ignoreCase = true) ||
                        it.escalationRole.contains(directoryQuery, ignoreCase = true)
                }

                filtered.forEach { ext ->
                    Surface(
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, SubtleBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatusPill("EXT ${ext.extensionRange}", CryoCyan)
                                    Text(ext.department, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                }
                                Text("${ext.escalationRole} — ${ext.notes}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                            }
                            Row {
                                IconButton(onClick = { ExternalCommsHelper.dialPhone(context, ext.primaryDial) }) {
                                    Icon(Icons.Default.Call, contentDescription = "Llamar ${ext.department}", tint = CryoCyan)
                                }
                                IconButton(onClick = {
                                    ExternalCommsHelper.openWhatsApp(context, null, "Frío Carnes Escalamiento -> ${ext.department} (Ext. ${ext.extensionRange}): ")
                                }) {
                                    Icon(Icons.Default.Chat, contentDescription = "WhatsApp ${ext.department}", tint = EmeraldValid)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingCamera?.let { cam ->
        var url by remember(cam) { mutableStateOf(cam.streamUrl) }
        AlertDialog(
            onDismissRequest = { editingCamera = null },
            containerColor = SurfacePanel,
            title = { Text("Configurar ${cam.cameraCode}", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL RTSP / HTTP") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateCameraUrl(cam, url)
                    editingCamera = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editingCamera = null }) { Text("Cancelar") }
            }
        )
    }

    editingPerson?.let { person ->
        var name by remember(person) { mutableStateOf(person.fullName) }
        AlertDialog(
            onDismissRequest = { editingPerson = null },
            containerColor = SurfacePanel,
            title = { Text("Asignar Titular: ${person.codeName}", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre completo") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updatePersonnelName(person.id, name)
                    editingPerson = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editingPerson = null }) { Text("Cancelar") }
            }
        )
    }
}
