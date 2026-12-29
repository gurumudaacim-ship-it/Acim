package com.example.ui.screens.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceEntity
import com.example.data.AttendanceStatus
import com.example.data.StudentEntity
import com.example.ui.components.AttendanceStatusPill
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SyncStatusBadge
import com.example.ui.screens.outlinedFieldColors
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.DoneBlueSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.PermitAmber
import com.example.ui.theme.PermitAmberSoft
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SickRed
import com.example.ui.theme.SickRedSoft
import com.example.util.Formatters

@Composable
fun StudentAttendanceScreen(
    student: StudentEntity,
    myAttendances: List<AttendanceEntity>,
    isOffline: Boolean,
    onCheckIn: (status: String, note: String) -> Unit
) {
    val todayIso = Formatters.todayIso()
    val todayRecord = myAttendances.find { it.date == todayIso }
    var note by remember { mutableStateOf(todayRecord?.note ?: "") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Absensi Mandiri",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkDark
                        )
                        Text(
                            text = Formatters.formatFullDayDate(todayIso),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaroonPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (todayRecord != null) {
                        AttendanceStatusPill(todayRecord.status)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Jadwal Latihan: Latihan Rutin Mingguan (14.30 – 16.30 WIB) • ${student.fullName} (Regu ${student.regu})",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )

                if (isOffline) {
                    Spacer(Modifier.height(8.dp))
                    StatusPill(
                        text = "Offline: tersimpan di antrean lokal",
                        containerColor = PermitAmberSoft,
                        contentColor = PermitAmber,
                        icon = Icons.Filled.AccessTime
                    )
                }

                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Keterangan / Catatan (Opsional)") },
                    placeholder = { Text("Misal: Hadir tepat waktu / izin acara keluarga") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = outlinedFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attendance_note_input")
                )

                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (todayRecord != null) "Ubah status kehadiran hari ini (1-klik):" else "Pilih status kehadiran (1-klik):",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkDark
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OneClickAttendanceButton(
                        label = "Hadir",
                        icon = Icons.Filled.CheckCircle,
                        color = PresentGreen,
                        selected = todayRecord?.status == AttendanceStatus.HADIR,
                        onClick = { onCheckIn(AttendanceStatus.HADIR, note) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_checkin_hadir")
                    )
                    OneClickAttendanceButton(
                        label = "Izin",
                        icon = Icons.Filled.EventBusy,
                        color = PermitAmber,
                        selected = todayRecord?.status == AttendanceStatus.IZIN,
                        onClick = { onCheckIn(AttendanceStatus.IZIN, note) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_checkin_izin")
                    )
                    OneClickAttendanceButton(
                        label = "Sakit",
                        icon = Icons.Filled.LocalHospital,
                        color = SickRed,
                        selected = todayRecord?.status == AttendanceStatus.SAKIT,
                        onClick = { onCheckIn(AttendanceStatus.SAKIT, note) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_checkin_sakit")
                    )
                }

                if (todayRecord != null) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PresentGreenSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Tercatat: ${todayRecord.status}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PresentGreen
                                )
                                Text(
                                    text = Formatters.formatTimestamp(todayRecord.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted
                                )
                            }
                            SyncStatusBadge(todayRecord.syncStatus)
                        }
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.History, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(20.dp))
                Text(
                    text = "Riwayat Absensi Pribadi (${myAttendances.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDark
                )
            }
        }

        if (myAttendances.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Filled.History,
                    title = "Belum ada riwayat",
                    message = "Ketuk tombol Hadir, Izin, atau Sakit di atas untuk mulai mencatat kehadiran."
                )
            }
        } else {
            items(myAttendances, key = { it.id }) { item ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Formatters.formatFullDayDate(item.date),
                                style = MaterialTheme.typography.titleSmall,
                                color = InkDark
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = Formatters.formatTimestamp(item.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                        AttendanceStatusPill(item.status)
                    }
                    if (item.note.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(item.note, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SyncStatusBadge(item.syncStatus)
                        if (item.verifiedByAdmin) {
                            StatusPill(
                                text = "Terverifikasi",
                                containerColor = DoneBlueSoft,
                                contentColor = DoneBlue,
                                icon = Icons.Filled.Verified
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OneClickAttendanceButton(
    label: String,
    icon: ImageVector,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) color else color.copy(alpha = 0.12f),
            contentColor = if (selected) PureWhite else color
        ),
        border = if (selected) null else BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 14.dp),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}
