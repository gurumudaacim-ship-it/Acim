package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SyncStatus
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.DoneBlueSoft
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonBright
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.MaroonSoft
import com.example.ui.theme.PermitAmber
import com.example.ui.theme.PermitAmberSoft
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import com.example.ui.theme.ScoutBrownSoft
import com.example.ui.theme.SickRed
import com.example.ui.theme.SickRedSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    containerColor: Color = GlassWhite,
    borderColor: Color = CreamBorder.copy(alpha = 0.85f),
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        shadowElevation = elevation,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun PangkalanLogo(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_epramuka_icon)
    } else null

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = MaroonPrimary,
        shadowElevation = 3.dp,
        border = BorderStroke(2.dp, GoldAccent.copy(alpha = 0.85f))
    ) {
        AsyncImage(
            model = R.drawable.ic_epramuka_icon,
            contentDescription = stringResource(R.string.cd_logo_pangkalan),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun ScoutImage(
    source: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val model: Any = when (source) {
        "drawable:img_pangkalan_hero" -> R.drawable.img_pangkalan_hero
        "drawable:img_materi_pbb" -> R.drawable.img_materi_pbb
        "drawable:img_materi_talitemali" -> R.drawable.img_materi_talitemali
        "drawable:img_materi_sandi" -> R.drawable.img_materi_sandi
        "" -> R.drawable.img_pangkalan_hero
        else -> source
    }
    val previewRes = if (LocalInspectionMode.current && model is Int) {
        painterResource(model)
    } else null

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewRes,
        error = if (LocalInspectionMode.current) painterResource(R.drawable.img_pangkalan_hero) else null,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun AttendanceProgressRing(
    percentage: Int,
    label: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    strokeWidth: Dp = 11.dp
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (percentage.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "ring_sweep"
    )
    val arcColor by animateColorAsState(
        targetValue = when {
            percentage >= 80 -> PresentGreen
            percentage >= 60 -> GoldAccent
            else -> MaroonBright
        },
        label = "ring_color"
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "$label $percentage persen" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = Color(0xFFEBE2D7),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(arcColor, arcColor.copy(alpha = 0.78f), arcColor)
                ),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.headlineSmall,
                color = InkDark,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RankBadge(rank: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (rank) {
        "Terap" -> MaroonSoft to MaroonPrimary
        "Rakit" -> GoldSoft to GoldDark
        else -> ScoutBrownSoft to ScoutBrown
    }
    StatusPill(
        text = "Penggalang $rank",
        containerColor = bg,
        contentColor = fg,
        icon = Icons.Filled.MilitaryTech,
        modifier = modifier
    )
}

@Composable
fun AttendanceStatusPill(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        "Hadir" -> PresentGreenSoft to PresentGreen
        "Izin" -> PermitAmberSoft to PermitAmber
        "Sakit" -> SickRedSoft to SickRed
        else -> DoneBlueSoft to DoneBlue
    }
    StatusPill(text = status, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun SyncStatusBadge(syncStatus: String, modifier: Modifier = Modifier) {
    val isPending = syncStatus == SyncStatus.PENDING
    StatusPill(
        text = if (isPending) "Menunggu Sinkronisasi" else "Tersinkron",
        containerColor = if (isPending) PermitAmberSoft else PresentGreenSoft,
        contentColor = if (isPending) PermitAmber else PresentGreen,
        icon = if (isPending) Icons.Filled.CloudSync else Icons.Filled.CloudDone,
        modifier = modifier
    )
}

@Composable
fun ConnectivityControlBar(
    isOffline: Boolean,
    pendingCount: Int,
    isSyncing: Boolean,
    onToggleOffline: () -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isOffline -> PermitAmberSoft
        pendingCount > 0 -> DoneBlueSoft
        else -> PresentGreenSoft
    }
    val fg = when {
        isOffline -> PermitAmber
        pendingCount > 0 -> DoneBlue
        else -> PresentGreen
    }
    val statusText = when {
        isSyncing -> "Menyinkronkan antrean lokal..."
        isOffline && pendingCount > 0 -> "Offline • $pendingCount menunggu sinkronisasi"
        isOffline -> "Mode Offline aktif (Antrean Lokal)"
        pendingCount > 0 -> "$pendingCount data siap disinkronkan"
        else -> "Online • Tersinkron otomatis"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = fg
                )
            } else {
                Icon(
                    imageVector = when {
                        isOffline -> Icons.Filled.CloudOff
                        pendingCount > 0 -> Icons.Filled.CloudSync
                        else -> Icons.Filled.CloudDone
                    },
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!isOffline && pendingCount > 0 && !isSyncing) {
                TextButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("sync_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sync,
                        contentDescription = stringResource(R.string.cd_sync),
                        modifier = Modifier.size(16.dp),
                        tint = fg
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Sinkron", color = fg, style = MaterialTheme.typography.labelMedium)
                }
            }
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onToggleOffline)
                    .testTag("toggle_offline_button"),
                shape = RoundedCornerShape(999.dp),
                color = if (isOffline) PermitAmber else PureWhite.copy(alpha = 0.85f)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isOffline) "Online-kan" else "Offline",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isOffline) PureWhite else ScoutBrown
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateBox(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaroonSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = InkDark)
            Spacer(Modifier.height(4.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoutDatePickerDialog(
    initialIsoDate: String? = null,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val initialMillis = initialIsoDate?.let {
        runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            sdf.parse(it)?.time
        }.getOrNull()
    }
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                        onDateSelected(sdf.format(Date(millis)))
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("Pilih", color = MaroonPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = InkMuted)
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}
