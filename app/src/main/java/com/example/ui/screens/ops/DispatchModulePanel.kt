package com.example.ui.screens.ops

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.export.ExternalCommsHelper
import com.example.ui.components.FrioCarnesInputField
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.BannerTone
import com.example.ui.viewmodel.FrioCarnesUiState
import com.example.ui.viewmodel.FrioCarnesViewModel

@Composable
fun DispatchModulePanel(
    state: FrioCarnesUiState,
    strings: AppStrings,
    viewModel: FrioCarnesViewModel
) {
    val context = LocalContext.current
    var direction by remember { mutableStateOf("SALIDA") }
    var driverSearch by remember { mutableStateOf("") }
    var driverName by remember { mutableStateOf("") }
    var driverCedula by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var guiaSada by remember { mutableStateOf("") }
    var guiaCesta by remember { mutableStateOf("") }
    var basketCount by remember { mutableStateOf("") }
    var weightKg by remember { mutableStateOf("") }
    var sealNumber by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var helperName by remember { mutableStateOf("") }
    var fleetBrand by remember { mutableStateOf("PORCINA") }
    var notes by remember { mutableStateOf("") }

    var activePhotoSlot by remember { mutableStateOf("FRONT") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var photoFront by remember { mutableStateOf("") }
    var photoSide by remember { mutableStateOf("") }
    var photoRear by remember { mutableStateOf("") }
    var photoSeal by remember { mutableStateOf("") }
    var photoDoc by remember { mutableStateOf("") }

    fun assignPhoto(slot: String, uriStr: String) {
        when (slot) {
            "FRONT" -> photoFront = uriStr
            "SIDE" -> photoSide = uriStr
            "REAR" -> photoRear = uriStr
            "SEAL" -> photoSeal = uriStr
            "DOC" -> photoDoc = uriStr
        }
        viewModel.showBanner("GRÁFICA CAPTURADA ($slot)", "Evidencia vinculada al despacho.", BannerTone.SUCCESS)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) assignPhoto(activePhotoSlot, uri.toString())
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let { assignPhoto(activePhotoSlot, it.toString()) }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = ExternalCommsHelper.createTempImageUri(context, activePhotoSlot)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            viewModel.showBanner("PERMISO CÁMARA", "Permiso denegado. Puede usar el selector de galería sin permisos.", BannerTone.WARNING)
        }
    }

    fun launchCamera(slot: String) {
        activePhotoSlot = slot
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            val uri = ExternalCommsHelper.createTempImageUri(context, slot)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchGallery(slot: String) {
        activePhotoSlot = slot
        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Driver Quick Search Directory
        SectionCard(
            title = "DIRECTORIO DE CHOFERES (AUTOCOMPLETADO GARITA)",
            accentColor = CryoCyan,
            badge = "${state.drivers.size} CHOFERES"
        ) {
            OutlinedTextField(
                value = driverSearch,
                onValueChange = { driverSearch = it },
                label = { Text(strings.searchDriversHint, style = MaterialTheme.typography.labelSmall) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar chofer") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("driver_search_input")
            )

            val filtered = state.drivers.filter {
                driverSearch.isBlank() ||
                    it.fullName.contains(driverSearch, ignoreCase = true) ||
                    it.cedula.contains(driverSearch, ignoreCase = true) ||
                    it.assignedPlate.contains(driverSearch, ignoreCase = true) ||
                    it.phone.contains(driverSearch, ignoreCase = true)
            }.take(4)

            filtered.forEach { d ->
                Surface(
                    color = ObsidianBg,
                    border = BorderStroke(1.dp, SubtleBorder),
                    shape = RoundedCornerShape(10.dp),
                    onClick = {
                        driverName = d.fullName
                        driverCedula = d.cedula
                        plate = d.assignedPlate
                        helperName = d.defaultHelper
                        fleetBrand = d.fleetBrand
                        viewModel.showBanner("CHOFER CARGADO", "${d.fullName} — Placa ${d.assignedPlate}", BannerTone.INFO)
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${d.fullName} (${d.fleetBrand})", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            Text("C.I.: ${d.cedula} • Placa: ${d.assignedPlate} • Tel: ${d.phone}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        }
                        Row {
                            IconButton(onClick = { ExternalCommsHelper.dialPhone(context, d.phone) }) {
                                Icon(Icons.Default.Call, contentDescription = "Llamar chofer", tint = CryoCyan, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = {
                                ExternalCommsHelper.openWhatsApp(context, d.phone, "Frío Carnes Garita: Confirmando unidad ${d.assignedPlate}.")
                            }) {
                                Icon(Icons.Default.Chat, contentDescription = "WhatsApp chofer", tint = EmeraldValid, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Dispatch & Transport Form (Omega 2 / Omega 3 / Alfa 1)
        SectionCard(
            title = "DESPACHO Y TRANSPORTE (GARITA / OMEGA 2 & 3)",
            accentColor = LinceGold,
            badge = state.activeGate.labelEs
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("SALIDA", "INGRESO").forEach { dir ->
                    val selected = direction == dir
                    FilterChip(
                        selected = selected,
                        onClick = { direction = dir },
                        label = { Text(dir, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    )
                }
                listOf("PORCINA", "FRÍO CARNES", "TERCERO").forEach { brand ->
                    FilterChip(
                        selected = fleetBrand == brand,
                        onClick = { fleetBrand = brand },
                        label = { Text(brand, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(driverName, { driverName = it }, "Chofer", "Nombre completo", modifier = Modifier.weight(1.3f))
                FrioCarnesInputField(driverCedula, { driverCedula = it }, "C.I.", "V-16.432.890", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(plate, { plate = it }, "Placa", "A45BC8D", modifier = Modifier.weight(1f))
                FrioCarnesInputField(sealNumber, { sealNumber = it }, "Precinto", "PR-99214", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(guiaSada, { guiaSada = it }, "Guía SADA", "SADA-AR-884120", modifier = Modifier.weight(1f))
                FrioCarnesInputField(guiaCesta, { guiaCesta = it }, "Guía / Cód. Cesta", "GC-004912", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(basketCount, { basketCount = it }, "Cant. Cestas", "140", modifier = Modifier.weight(1f))
                FrioCarnesInputField(weightKg, { weightKg = it }, "Peso (KG)", "2850", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(destination, { destination = it }, "Destino / Ruta", "Valencia / Caracas", modifier = Modifier.weight(1.2f))
                FrioCarnesInputField(helperName, { helperName = it }, "Ayudante", "Nombre ayudante", modifier = Modifier.weight(1f))
            }
            FrioCarnesInputField(notes, { notes = it }, "Notas y Observaciones Omega 2/3", "Condición de cava, temperatura y sellos", singleLine = false)

            Text("GRÁFICAS OBLIGATORIAS OMEGA 2 (CÁMARA O PHOTO PICKER)", style = MaterialTheme.typography.labelSmall, color = CryoCyan)
            val slots = listOf(
                Triple("FRONT", "Frontal", photoFront),
                Triple("SIDE", "Lateral", photoSide),
                Triple("REAR", "Trasera", photoRear),
                Triple("SEAL", "Precinto", photoSeal),
                Triple("DOC", "Guías SADA", photoDoc)
            )
            slots.forEach { (slot, label, uri) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        StatusPill(
                            text = if (uri.isNotBlank()) "LISTO" else "PENDIENTE",
                            color = if (uri.isNotBlank()) EmeraldValid else TextMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { launchCamera(slot) }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Cámara $label", tint = CryoCyan)
                        }
                        IconButton(onClick = { launchGallery(slot) }) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Galería $label", tint = LinceGold)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (driverName.isBlank() || plate.isBlank() || guiaSada.isBlank()) {
                        viewModel.showBanner("CAMPOS OBLIGATORIOS", "Chofer, Placa y Guía SADA son obligatorios.", BannerTone.DANGER)
                        return@Button
                    }
                    viewModel.submitDispatch(
                        direction = direction,
                        driverName = driverName,
                        driverCedula = driverCedula,
                        plate = plate,
                        guiaSada = guiaSada,
                        guiaCesta = guiaCesta,
                        basketCount = basketCount.toIntOrNull() ?: 0,
                        weightKg = weightKg.toDoubleOrNull() ?: 0.0,
                        sealNumber = sealNumber,
                        destination = destination,
                        helperName = helperName,
                        fleetBrand = fleetBrand,
                        notes = notes,
                        photoFront = photoFront,
                        photoSide = photoSide,
                        photoRear = photoRear,
                        photoSeal = photoSeal,
                        photoDoc = photoDoc
                    )
                    guiaSada = ""
                    guiaCesta = ""
                    sealNumber = ""
                    notes = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = CryoCyan, contentColor = ObsidianBg),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_dispatch_button")
            ) {
                Text("REGISTRAR Y ENVIAR A VALIDACIÓN LINCE 1 + 2", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
