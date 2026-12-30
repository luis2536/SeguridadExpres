package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PersonnelEntity
import com.example.data.security.BiometricAuthHelper
import com.example.domain.model.AppLanguage
import com.example.domain.model.GateId
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.BannerTone
import com.example.ui.viewmodel.FrioCarnesUiState
import com.example.ui.viewmodel.FrioCarnesViewModel

@Composable
fun AccessScreen(
    state: FrioCarnesUiState,
    strings: AppStrings,
    viewModel: FrioCarnesViewModel
) {
    val context = LocalContext.current
    val selected = state.selectedPersonnel ?: state.personnel.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Corporate Brand Header + Dynamic i18n Language Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(SurfacePanel, CircleShape)
                            .border(1.5.dp, CryoCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = strings.appTitle,
                            tint = CryoCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = strings.companySubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = CryoCyan,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Dynamic Language Toggle (es-LA / en)
                FilledTonalButton(
                    onClick = {
                        val next = if (state.language == AppLanguage.ES_LA) AppLanguage.EN else AppLanguage.ES_LA
                        viewModel.selectLanguage(next)
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = SurfaceElevated,
                        contentColor = CryoCyan
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("language_toggle_button")
                ) {
                    Icon(Icons.Default.Language, contentDescription = "Idioma", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(state.language.label, style = MaterialTheme.typography.labelMedium)
                }
            }

            // Gate Selection Strip
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfacePanel),
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.activeGateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GateId.entries.forEach { gate ->
                            val isSelected = state.activeGate == gate
                            val color = when {
                                !gate.isOperational -> CrimsonAlert
                                isSelected -> CryoCyan
                                else -> TextMuted
                            }
                            Surface(
                                color = if (isSelected) color.copy(alpha = 0.16f) else ObsidianBg,
                                border = BorderStroke(1.dp, color.copy(alpha = if (isSelected) 0.9f else 0.35f)),
                                shape = RoundedCornerShape(8.dp),
                                onClick = { viewModel.selectGate(gate) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("gate_chip_${gate.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                    Text(
                                        text = if (state.language == AppLanguage.ES_LA) gate.labelEs else gate.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = color,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = strings.selectRoleHeader,
                style = MaterialTheme.typography.labelMedium,
                color = LinceGold
            )

            // Personnel & Role Selector List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.personnel, key = { it.id }) { person ->
                    val isSelected = selected?.id == person.id
                    val accent = when {
                        person.roleKey == "LINCE_1" || person.roleKey == "LINCE_2" -> LinceGold
                        person.roleKey.startsWith("PCP") -> PorcinaPurple
                        person.organization == "SEGUMAX" -> CryoCyan
                        else -> EmeraldValid
                    }
                    Surface(
                        color = if (isSelected) accent.copy(alpha = 0.14f) else SurfacePanel,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accent else SubtleBorder),
                        shape = RoundedCornerShape(12.dp),
                        onClick = { viewModel.selectPersonnelCandidate(person) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("personnel_card_${person.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = person.codeName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent
                                    )
                                    StatusPill(text = person.organization, color = accent)
                                }
                                Text(
                                    text = person.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${person.assignedGate} • ${person.shift}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                            if (person.roleKey == "LINCE_1") {
                                StatusPill(text = "NODO PRINCIPAL", color = LinceGold)
                            }
                        }
                    }
                }
            }

            // Biometric Authentication Action Button
            Button(
                onClick = {
                    val target = selected ?: return@Button
                    BiometricAuthHelper.authenticate(
                        context = context,
                        title = "Autenticación ${target.codeName}",
                        subtitle = "${target.fullName} — Embutidos Frío Carnes, C.A.",
                        onSuccess = { viewModel.completeAuthentication(target) },
                        onUnavailableFallback = { viewModel.completeAuthentication(target) },
                        onError = { err -> viewModel.showBanner("BIOMETRÍA", err, BannerTone.DANGER) }
                    )
                },
                enabled = selected != null,
                colors = ButtonDefaults.buttonColors(containerColor = CryoCyan, contentColor = ObsidianBg),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("biometric_login_button")
            ) {
                Icon(
                    imageVector = if (state.biometricReady) Icons.Default.Fingerprint else Icons.Default.Lock,
                    contentDescription = "Autenticación Biométrica",
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (state.biometricReady) strings.biometricPromptBtn else strings.biometricUnavailableBtn,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
