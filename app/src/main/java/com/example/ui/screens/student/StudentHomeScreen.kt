package com.example.ui.screens.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntity
import com.example.data.ApprovalStatus
import com.example.data.AttendanceEntity
import com.example.data.AttendanceStatus
import com.example.data.DocumentationEntity
import com.example.data.StudentEntity
import com.example.ui.StudentAttendanceStats
import com.example.ui.StudentTab
import com.example.ui.components.AttendanceProgressRing
import com.example.ui.components.AttendanceStatusPill
import com.example.ui.components.GlassCard
import com.example.ui.components.PangkalanLogo
import com.example.ui.components.RankBadge
import com.example.ui.components.ScoutImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.DoneBlueSoft
import com.example.ui.theme.GoldAccent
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
import com.example.ui.theme.ScoutBrownSoft
import com.example.util.Formatters

@Composable
fun StudentHomeScreen(
    student: StudentEntity,
    monthStats: StudentAttendanceStats,
    myAttendances: List<AttendanceEntity>,
    upcomingActivities: List<ActivityEntity>,
    recentDocs: List<DocumentationEntity>,
    onNavigateTab: (StudentTab) -> Unit
) {
    val todayIso = Formatters.todayIso()
    val todayRecord = myAttendances.find { it.date == todayIso }
    val izinCount = myAttendances.count { it.status == AttendanceStatus.IZIN }
    val sakitCount = myAttendances.count { it.status == AttendanceStatus.SAKIT }
    val myDocsCount = recentDocs.count { it.studentId == student.id }
    val approvedGallery = recentDocs.filter { it.approvalStatus == ApprovalStatus.APPROVED }.take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Greeting Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ScoutImage(
                        source = "drawable:img_pangkalan_hero",
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaroonDark.copy(alpha = 0.92f),
                                        MaroonPrimary.copy(alpha = 0.80f),
                                        ScoutBrown.copy(alpha = 0.52f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PangkalanLogo(size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Salam Pramuka!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldAccent
                                )
                                Text(
                                    text = student.fullName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = "SMPI Atsanawiyah Cikadu • Gudep 26.110–26.112",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RankBadge(rank = student.rank)
                            StatusPill(
                                text = "Regu ${student.regu} • ${student.gender}",
                                containerColor = PureWhite.copy(alpha = 0.2f),
                                contentColor = PureWhite,
                                icon = Icons.Filled.Groups
                            )
                        }
                    }
                }
            }
        }

        // Progress Ring Kehadiran Bulan Berjalan
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AttendanceProgressRing(
                        percentage = monthStats.percentage,
                        label = "Kehadiran bulan ${Formatters.currentMonthLabel()}",
                        subtitle = "${monthStats.hadirCount}/${monthStats.totalSessions} Sesi"
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Kehadiran Bulan Ini",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark
                        )
                        Text(
                            text = Formatters.currentMonthLabel(),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                        if (todayRecord != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Hari ini:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkMuted
                                )
                                AttendanceStatusPill(todayRecord.status)
                            }
                        } else {
                            Button(
                                onClick = { onNavigateTab(StudentTab.ATTENDANCE) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("home_checkin_cta")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Absen Hari Ini", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatTile(
                        value = monthStats.hadirCount.toString(),
                        label = "Hadir",
                        bg = PresentGreenSoft,
                        fg = PresentGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        value = izinCount.toString(),
                        label = "Izin",
                        bg = PermitAmberSoft,
                        fg = PermitAmber,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        value = sakitCount.toString(),
                        label = "Sakit",
                        bg = MaroonSoft,
                        fg = MaroonPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        value = myDocsCount.toString(),
                        label = "Upload",
                        bg = DoneBlueSoft,
                        fg = DoneBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Action Shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    title = "Absensi",
                    subtitle = "1-klik hadir",
                    icon = Icons.Filled.EventAvailable,
                    accent = PresentGreen,
                    onClick = { onNavigateTab(StudentTab.ATTENDANCE) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Materi",
                    subtitle = "PBB & Sandi",
                    icon = Icons.Filled.MenuBook,
                    accent = ScoutBrown,
                    onClick = { onNavigateTab(StudentTab.MATERIALS) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Upload",
                    subtitle = "Foto/Video",
                    icon = Icons.Filled.CloudUpload,
                    accent = MaroonPrimary,
                    onClick = { onNavigateTab(StudentTab.UPLOAD) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Upcoming Activity Card
        item {
            val nextAct = upcomingActivities.firstOrNull { !it.isDone } ?: upcomingActivities.firstOrNull()
            if (nextAct != null) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateTab(StudentTab.ACTIVITIES) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (nextAct.isDone) "Selesai" else nextAct.category,
                            containerColor = if (nextAct.isDone) DoneBlueSoft else GoldSoft,
                            contentColor = if (nextAct.isDone) DoneBlue else ScoutBrown,
                            icon = Icons.Filled.CalendarMonth
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Lihat semua kegiatan",
                            tint = InkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = nextAct.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${Formatters.formatFullDayDate(nextAct.date)} • ${nextAct.time}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaroonPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = InkMuted, modifier = Modifier.size(14.dp))
                        Text(nextAct.location, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                }
            }
        }

        // Approved Gallery Strip
        if (approvedGallery.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(18.dp))
                        Text("Galeri Pangkalan Terbaru", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(approvedGallery, key = { it.id }) { doc ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, com.example.ui.theme.CreamBorder),
                            modifier = Modifier.width(200.dp)
                        ) {
                            Column {
                                ScoutImage(
                                    source = doc.localUri,
                                    contentDescription = doc.caption.ifBlank { doc.fileName },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(106.dp)
                                )
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = doc.fileName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${doc.studentName} • ${doc.studentRegu}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    value: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = fg, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 18.dp
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = InkDark)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkMuted, maxLines = 1)
    }
}
