package com.example.ui.screens.ops

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun MaterialsExitModulePanel(
    state: FrioCarnesUiState,
    viewModel: FrioCarnesViewModel
) {
    var exitType by remember { mutableStateOf("GARANTIA") }
    var providerOrTech by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var serialDescription by remember { mutableStateOf("") }
    var conditionNote by remember { mutableStateOf("") }
    var requesterApproval by remember { mutableStateOf("Jefe Mantenimiento") }
    var authEmailRef by remember { mutableStateOf("") }
    var controlSeal by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(
            title = "SALIDA DE MATERIALES, GARANTÍAS Y PCP",
            accentColor = PorcinaPurple,
            badge = "VALIDACIÓN LINCE 1+2"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("INTERNA", "TERCERO", "GARANTIA", "REPARACION").forEach { t ->
                    FilterChip(
                        selected = exitType == t,
                        onClick = { exitType = t },
                        label = { Text(t, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(providerOrTech, { providerOrTech = it }, "Técnico / Proveedor", "Nombre responsable", modifier = Modifier.weight(1f))
                FrioCarnesInputField(companyName, { companyName = it }, "Empresa", "Contratista / Taller", modifier = Modifier.weight(1f))
            }
            FrioCarnesInputField(serialDescription, { serialDescription = it }, "Serial / Descripción del Equipo", "Ej. Compresor SN-TK88421")
            FrioCarnesInputField(conditionNote, { conditionNote = it }, "Condición / Motivo", "Garantía, calibración o reparación", singleLine = false)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(requesterApproval, { requesterApproval = it }, "Visto Bueno Jefe", "Mantenimiento", modifier = Modifier.weight(1f))
                FrioCarnesInputField(controlSeal, { controlSeal = it }, "Sello PCP", "PCP-MANT-019", modifier = Modifier.weight(1f))
            }
            FrioCarnesInputField(authEmailRef, { authEmailRef = it }, "Ref. Correo / PDF Autorización", "correo@friocarnes.com / Nro. Oficio")

            Button(
                onClick = {
                    if (serialDescription.isBlank() || providerOrTech.isBlank()) {
                        viewModel.showBanner("DATOS INCOMPLETOS", "Indique serial/descripción y técnico responsable.", BannerTone.DANGER)
                        return@Button
                    }
                    viewModel.submitMaterialExit(
                        exitType, providerOrTech, companyName, serialDescription,
                        conditionNote, requesterApproval, authEmailRef, controlSeal
                    )
                    serialDescription = ""
                    conditionNote = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = PorcinaPurple, contentColor = TextPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_material_exit_button")
            ) {
                Text("REGISTRAR SALIDA DE MATERIAL", style = MaterialTheme.typography.labelMedium)
            }
        }

        SectionCard(title = "HISTORIAL DE SALIDAS Y GARANTÍAS", accentColor = CryoCyan) {
            state.materialExits.forEach { m ->
                Surface(
                    color = ObsidianBg,
                    border = BorderStroke(1.dp, SubtleBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("[${m.exitType}] ${m.serialDescription}", style = MaterialTheme.typography.bodyLarge, color = TextPrimary, modifier = Modifier.weight(1f))
                            StatusPill(m.validationState, if (m.validationState == "APROBADO_FINAL") EmeraldValid else LinceGold)
                        }
                        Text("Resp: ${m.providerOrTech} (${m.companyName}) | VB: ${m.requesterApproval}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun SupplyReceiptModulePanel(
    state: FrioCarnesUiState,
    viewModel: FrioCarnesViewModel
) {
    var providerName by remember { mutableStateOf("") }
    var providerRif by remember { mutableStateOf("") }
    var invoiceNumber by remember { mutableStateOf("") }
    var issueDate by remember { mutableStateOf("29/12/2026") }
    var dueDate by remember { mutableStateOf("13/01/2027") }
    var warehouseCode by remember { mutableStateOf("MN01") }
    var itemCode by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("MTS") }
    var unitCost by remember { mutableStateOf("") }

    val qtyVal = quantity.toDoubleOrNull() ?: 0.0
    val costVal = unitCost.toDoubleOrNull() ?: 0.0
    val totalIva = qtyVal * costVal * 1.16

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(
            title = "RECEPCIÓN DE INSUMOS Y MATERIA PRIMA (ALMACÉN MN01)",
            accentColor = EmeraldValid,
            badge = "IVA 16% AUTO"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(providerName, { providerName = it }, "Proveedor", "Nombre fiscal", modifier = Modifier.weight(1.3f))
                FrioCarnesInputField(providerRif, { providerRif = it }, "RIF / NIT", "J-31204589-2", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(invoiceNumber, { invoiceNumber = it }, "Nro. Factura", "FAC-004822", modifier = Modifier.weight(1f))
                FrioCarnesInputField(warehouseCode, { warehouseCode = it }, "Almacén", "MN01", modifier = Modifier.weight(0.7f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(issueDate, { issueDate = it }, "Emisión", "dd/mm/aaaa", modifier = Modifier.weight(1f))
                FrioCarnesInputField(dueDate, { dueDate = it }, "Vencimiento", "dd/mm/aaaa", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(itemCode, { itemCode = it }, "Código", "EMP-45", modifier = Modifier.weight(0.8f))
                FrioCarnesInputField(description, { description = it }, "Descripción Insumo", "Tripa / Especias / Empaque", modifier = Modifier.weight(1.4f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FrioCarnesInputField(quantity, { quantity = it }, "Cantidad", "1200", modifier = Modifier.weight(1f))
                FrioCarnesInputField(unit, { unit = it }, "Unidad", "MTS / KG", modifier = Modifier.weight(0.8f))
                FrioCarnesInputField(unitCost, { unitCost = it }, "Costo Unit.", "1.45", modifier = Modifier.weight(1f))
            }

            Text(
                text = "TOTAL ESTIMADO + IVA (16%): ${"%.2f".format(totalIva)}",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldValid
            )

            Button(
                onClick = {
                    if (providerName.isBlank() || invoiceNumber.isBlank() || description.isBlank()) {
                        viewModel.showBanner("CAMPOS REQUERIDOS", "Proveedor, Nro. Factura y Descripción son obligatorios.", BannerTone.DANGER)
                        return@Button
                    }
                    viewModel.submitSupplyReceipt(
                        providerName, providerRif, invoiceNumber, issueDate, dueDate,
                        warehouseCode, itemCode, description, qtyVal, unit, costVal
                    )
                    invoiceNumber = ""
                    description = ""
                    quantity = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldValid, contentColor = ObsidianBg),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_receipt_button")
            ) {
                Text("REGISTRAR RECEPCIÓN EN ALMACÉN", style = MaterialTheme.typography.labelMedium)
            }
        }

        SectionCard(title = "CONCILIACIÓN COMPRAS / FACTURACIÓN", accentColor = CryoCyan) {
            state.supplyReceipts.forEach { r ->
                Surface(
                    color = ObsidianBg,
                    border = BorderStroke(1.dp, SubtleBorder),
                    shape = RoundedCornerShape(10.dp),
                    onClick = { viewModel.toggleReceiptReconciliation(r) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${r.invoiceNumber} • ${r.providerName}", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            Text("Alm: ${r.warehouseCode} | ${r.quantity} ${r.unit} | Total c/IVA: ${"%.2f".format(r.totalAmount)}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        }
                        StatusPill(
                            text = r.reconciliationStatus,
                            color = if (r.reconciliationStatus == "CONCILIADO_COMPRAS") EmeraldValid else LinceGold
                        )
                    }
                }
            }
        }
    }
}
