package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.Woman
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ActivityLogEntity
import com.example.data.AttendanceEntity
import com.example.data.AttendanceStatus
import com.example.data.DocumentationEntity
import com.example.data.StudentEntity
import com.example.ui.AdminTab
import com.example.ui.StudentAttendanceStats
import com.example.ui.components.GlassCard
import com.example.ui.components.PangkalanLogo
import com.example.ui.components.StatusPill
import com.example.ui.components.SyncStatusBadge
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.DoneBlueSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonDark
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.MaroonSoft
import com.example.ui.theme.PermitAmber
import com.example.ui.theme.PermitAmberSoft
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import com.example.ui.theme.ScoutBrownLight
import com.example.util.Formatters

@Composable
fun AdminDashboardScreen(
    students: List<StudentEntity>,
    attendances: List<AttendanceEntity>,
    documentations: List<DocumentationEntity>,
    logs: List<ActivityLogEntity>,
    topStudents: List<StudentAttendanceStats>,
    pendingDocsCount: Int,
    onNavigateTab: (AdminTab) -> Unit,
    onShowMessage: (String) -> Unit
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val todayIso = Formatters.todayIso()
    val todayAttendances = attendances.filter { it.date == todayIso && it.status == AttendanceStatus.HADIR }
    val hadirPutra = todayAttendances.count { it.studentGender == "Putra" }
    val hadirPutri = todayAttendances.count { it.studentGender == "Putri" }
    val totalPutra = students.count { it.gender == "Putra" }
    val totalPutri = students.count { it.gender == "Putri" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Admin Header Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ScoutBrown, MaroonDark, MaroonPrimary)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PangkalanLogo(size = 52.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dashboard Pembina", style = MaterialTheme.typography.headlineSmall, color = PureWhite)
                            Text("SMPI Atsanawiyah Cikadu • Gudep 26.110–26.112", style = MaterialTheme.typography.bodySmall, color = GoldAccent)
                            Text(Formatters.formatFullDayDate(todayIso), style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }

        // KPI Grid 2x2
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    title = "Total Siswa",
                    value = students.size.toString(),
                    subtitle = "$totalPutra Pa • $totalPutri Pi",
                    icon = Icons.Filled.Groups,
                    container = PureWhite,
                    accent = ScoutBrown,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Menunggu Galeri",
                    value = pendingDocsCount.toString(),
                    subtitle = "Dari ${documentations.size} file",
                    icon = Icons.Filled.CloudUpload,
                    container = if (pendingDocsCount > 0) PermitAmberSoft else DoneBlueSoft,
                    accent = if (pendingDocsCount > 0) PermitAmber else DoneBlue,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    title = "Hadir Putra",
                    value = hadirPutra.toString(),
                    subtitle = "Hari ini (dari $totalPutra)",
                    icon = Icons.Filled.Man,
                    container = PresentGreenSoft,
                    accent = PresentGreen,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Hadir Putri",
                    value = hadirPutri.toString(),
                    subtitle = "Hari ini (dari $totalPutri)",
                    icon = Icons.Filled.Woman,
                    container = MaroonSoft,
                    accent = MaroonPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Top 1-2-3 Kehadiran Penggalang
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldDark, modifier = Modifier.size(22.dp))
                        Text("Top 1–2–3 Kehadiran", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    }
                    StatusPill("Penggalang Teladan", GoldSoft, GoldDark)
                }
                Spacer(Modifier.height(12.dp))
                topStudents.forEachIndexed { index, stat ->
                    val medalColor = when (index) {
                        0 -> GoldAccent
                        1 -> Color(0xFFB0BEC5)
                        else -> Color(0xFFBC8A5F)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(medalColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stat.student.fullName, style = MaterialTheme.typography.titleSmall, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${stat.percentage}%", style = MaterialTheme.typography.labelLarge, color = PresentGreen)
                            }
                            Text(
                                "Regu ${stat.student.regu} • ${stat.student.rank} • ${stat.hadirCount}/${stat.totalSessions} sesi",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { stat.percentage / 100f },
                                color = if (index == 0) GoldAccent else PresentGreen,
                                trackColor = ScoutBrownLight.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(99.dp))
                            )
                        }
                    }
                }
            }
        }

        // Google Drive Resumable Config Export
        item {
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(Formatters.DRIVE_RESUMABLE_CONFIG_SNIPPET))
                    onShowMessage("Konfigurasi Resumable Upload Google Drive disalin!")
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldAccent),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = GoldSoft.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_copy_drive_config")
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = ScoutBrown, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Salin Pengaturan Resumable Upload Google Drive",
                    style = MaterialTheme.typography.labelMedium,
                    color = ScoutBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Log Aktivitas Terbaru
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(20.dp))
                    Text("Log Aktivitas Terbaru (${logs.size})", style = MaterialTheme.typography.titleMedium, color = InkDark)
                }
                if (pendingDocsCount > 0) {
                    Surface(
                        onClick = { onNavigateTab(AdminTab.ACTIVITIES) },
                        shape = RoundedCornerShape(999.dp),
                        color = MaroonSoft,
                        modifier = Modifier.testTag("admin_review_gallery_shortcut")
                    ) {
                        Text(
                            text = "Tinjau Galeri",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaroonPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        items(logs.take(12), key = { it.id }) { log ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${log.action} • ${log.actorName}", style = MaterialTheme.typography.titleSmall, color = InkDark)
                        Text(log.detail, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        Spacer(Modifier.height(4.dp))
                        Text(Formatters.formatTimestamp(log.timestamp), style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(
                        text = log.actorRole,
                        containerColor = if (log.actorRole == "Admin") DoneBlueSoft else GoldSoft,
                        contentColor = if (log.actorRole == "Admin") DoneBlue else GoldDark
                    )
                }
                Spacer(Modifier.height(6.dp))
                SyncStatusBadge(log.syncStatus)
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    container: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        containerColor = container,
        borderColor = accent.copy(alpha = 0.22f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = InkMuted, maxLines = 1)
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkMuted, maxLines = 1)
    }
}
