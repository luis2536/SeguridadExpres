package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PersonnelEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.BannerTone
import com.example.ui.viewmodel.StatusBanner

@Composable
fun FloatingStatusBanner(
    banner: StatusBanner?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
        modifier = modifier
    ) {
        if (banner != null) {
            val accent = when (banner.tone) {
                BannerTone.SUCCESS -> EmeraldValid
                BannerTone.WARNING -> LinceGold
                BannerTone.DANGER -> CrimsonAlert
                BannerTone.INFO -> CryoCyan
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfacePanel),
                border = BorderStroke(1.dp, accent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .shadow(16.dp, RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismiss)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = when (banner.tone) {
                            BannerTone.SUCCESS -> Icons.Default.CheckCircle
                            BannerTone.WARNING, BannerTone.DANGER -> Icons.Default.Warning
                            BannerTone.INFO -> Icons.Default.Info
                        },
                        contentDescription = banner.title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Text(
                            text = banner.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionCard(
    title: String,
    accentColor: Color = CryoCyan,
    badge: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfacePanel),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    modifier = Modifier.weight(1f)
                )
                if (badge != null) {
                    StatusPill(text = badge, color = accentColor)
                }
            }
            content()
        }
    }
}

@Composable
fun FrioCarnesInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder, color = TextMuted.copy(alpha = 0.5f), fontSize = 12.sp) }
        } else null,
        singleLine = singleLine,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CryoCyan,
            unfocusedBorderColor = SubtleBorder,
            focusedContainerColor = ObsidianBg,
            unfocusedContainerColor = ObsidianBg,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = CryoCyan,
            unfocusedLabelColor = TextMuted,
            cursorColor = CryoCyan
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun PlantPerimeterRadarCanvas(
    personnel: List<PersonnelEntity>,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "plantRadar")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "sweepAngle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianBg)
            .border(1.dp, SubtleBorder, RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val maxR = minOf(w, h) * 0.44f
            val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

            // Isometric 3D-style perimeter floor grid
            for (i in 1..4) {
                val x = (w / 5f) * i
                drawLine(CryoCyan.copy(alpha = 0.08f), Offset(x, 0f), Offset(x, h), strokeWidth = 1f, pathEffect = dash)
            }
            for (j in 1..3) {
                val y = (h / 4f) * j
                drawLine(CryoCyan.copy(alpha = 0.08f), Offset(0f, y), Offset(w, y), strokeWidth = 1f, pathEffect = dash)
            }

            // Concentric security rings
            listOf(1f, 0.66f, 0.34f).forEachIndexed { idx, factor ->
                drawCircle(
                    color = CryoCyan.copy(alpha = 0.14f + idx * 0.04f),
                    radius = maxR * factor,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.3f)
                )
            }

            // Radar sweep wedge
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to CryoCyan.copy(alpha = 0.34f),
                    0.35f to CryoCyan.copy(alpha = 0.04f),
                    1.0f to Color.Transparent,
                    center = Offset(cx, cy)
                ),
                startAngle = sweepAngle,
                sweepAngle = 68f,
                useCenter = true,
                topLeft = Offset(cx - maxR, cy - maxR),
                size = Size(maxR * 2, maxR * 2)
            )

            // Gate markers (P1 Pesado, P2 Liviano, P3 Cerrado, Peatonal)
            drawCircle(EmeraldValid, radius = 6f, center = Offset(w * 0.14f, h * 0.25f))
            drawCircle(CryoCyan, radius = 6f, center = Offset(w * 0.24f, h * 0.20f))
            drawCircle(CrimsonAlert, radius = 6f, center = Offset(w * 0.86f, h * 0.82f))

            // Active personnel positions
            personnel.filter { it.isActive && (it.mapX != 50f || it.mapY != 50f || it.roleKey == "LINCE_1") }
                .forEach { person ->
                    val px = (person.mapX / 100f) * w
                    val py = (person.mapY / 100f) * h
                    val dotColor = when {
                        person.roleKey.startsWith("LINCE") -> LinceGold
                        person.roleKey.startsWith("PCP") -> PorcinaPurple
                        else -> CryoCyan
                    }
                    drawCircle(dotColor, radius = 4.5f, center = Offset(px, py))
                    drawCircle(
                        color = dotColor.copy(alpha = 0.45f),
                        radius = 10f * pulse,
                        center = Offset(px, py),
                        style = Stroke(width = 1.4f)
                    )
                }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusPill(text = "P1 PESADO / P2 LIVIANO", color = EmeraldValid)
            StatusPill(text = "P3 CERRADO", color = CrimsonAlert)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(ObsidianBg.copy(alpha = 0.82f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "SANTA CRUZ, ARAGUA • NODO LINCE 1",
                style = MaterialTheme.typography.labelSmall,
                color = CryoCyan
            )
            Text(
                text = "DORADO: LINCE | MORADO: PCP | CIAN: SEGUMAX",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
