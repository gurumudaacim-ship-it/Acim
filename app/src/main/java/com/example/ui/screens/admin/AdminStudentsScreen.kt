package com.example.ui.screens.admin

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceEntity
import com.example.data.AttendanceStatus
import com.example.data.ScoutRanks
import com.example.data.StudentEntity
import com.example.ui.components.AttendanceStatusPill
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GlassCard
import com.example.ui.components.RankBadge
import com.example.ui.components.ScoutDatePickerDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.SyncStatusBadge
import com.example.ui.screens.outlinedFieldColors
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.DoneBlueSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.PermitAmber
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import com.example.ui.theme.SickRed
import com.example.util.Formatters

@Composable
fun AdminStudentsScreen(
    students: List<StudentEntity>,
    attendances: List<AttendanceEntity>,
    onSaveStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onManualAttendance: (StudentEntity, String, String, String) -> Unit,
    onToggleVerifyAttendance: (AttendanceEntity) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Data Siswa, 1 = Presensi Manual
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showStudentDialog by remember { mutableStateOf(false) }
    var manualTarget by remember { mutableStateOf<StudentEntity?>(null) }
    val todayIso = Formatters.todayIso()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Siswa & Presensi", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                    Text("Kelola anggota Penggalang & verifikasi absensi manual.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                if (subTab == 0) {
                    Button(
                        onClick = {
                            editingStudent = null
                            showStudentDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_student_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Siswa")
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("Data Siswa (${students.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ScoutBrown, selectedLabelColor = PureWhite)
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("Presensi Hari Ini") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaroonPrimary, selectedLabelColor = PureWhite)
                )
            }
        }

        if (subTab == 0) {
            if (students.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Filled.Groups,
                        title = "Belum ada data siswa",
                        message = "Tambahkan anggota Pramuka Penggalang terlebih dahulu."
                    )
                }
            } else {
                items(students, key = { it.id }) { s ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(s.fullName, style = MaterialTheme.typography.titleMedium, color = InkDark)
                                Text(
                                    "Lahir: ${Formatters.formatIsoDate(s.birthDate)} (${s.birthDate})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    RankBadge(s.rank)
                                    StatusPill("Regu ${s.regu} • ${s.gender}", DoneBlueSoft, DoneBlue)
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        editingStudent = s
                                        showStudentDialog = true
                                    }
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.cd_edit), tint = DoneBlue)
                                }
                                IconButton(onClick = { onDeleteStudent(s) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete), tint = SickRed)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { manualTarget = s },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Input Presensi Manual (${s.regu})", color = ScoutBrown)
                        }
                    }
                }
            }
        } else {
            items(students, key = { "att_${it.id}" }) { s ->
                val todayRec = attendances.find { it.studentId == s.id && it.date == todayIso }
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.fullName, style = MaterialTheme.typography.titleSmall, color = InkDark)
                            Text("Regu ${s.regu} • ${s.gender} • ${s.rank}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        if (todayRec != null) {
                            AttendanceStatusPill(todayRec.status)
                        } else {
                            StatusPill("Belum Absen", SurfaceMuted, InkMuted)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            AttendanceStatus.HADIR to PresentGreen,
                            AttendanceStatus.IZIN to PermitAmber,
                            AttendanceStatus.SAKIT to SickRed
                        ).forEach { (st, color) ->
                            val isCurrent = todayRec?.status == st
                            Button(
                                onClick = { onManualAttendance(s, st, todayIso, "Diinput/verifikasi oleh Pembina") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCurrent) color else color.copy(alpha = 0.14f),
                                    contentColor = if (isCurrent) PureWhite else color
                                ),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(st, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                    if (todayRec != null) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SyncStatusBadge(todayRec.syncStatus)
                            TextButton(onClick = { onToggleVerifyAttendance(todayRec) }) {
                                Icon(
                                    Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = if (todayRec.verifiedByAdmin) DoneBlue else InkMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (todayRec.verifiedByAdmin) "Terverifikasi" else "Verifikasi",
                                    color = if (todayRec.verifiedByAdmin) DoneBlue else InkMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStudentDialog) {
        StudentFormDialog(
            initial = editingStudent,
            onDismiss = { showStudentDialog = false },
            onSave = {
                onSaveStudent(it)
                showStudentDialog = false
            }
        )
    }

    manualTarget?.let { student ->
        var note by remember { mutableStateOf("Tidak membawa HP") }
        AlertDialog(
            onDismissRequest = { manualTarget = null },
            containerColor = PureWhite,
            title = { Text("Presensi Manual: ${student.fullName}", color = InkDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tanggal: ${Formatters.formatFullDayDate(todayIso)}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan") },
                        colors = outlinedFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            AttendanceStatus.HADIR to PresentGreen,
                            AttendanceStatus.IZIN to PermitAmber,
                            AttendanceStatus.SAKIT to SickRed
                        ).forEach { (st, color) ->
                            Button(
                                onClick = {
                                    onManualAttendance(student, st, todayIso, note)
                                    manualTarget = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = color),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                            ) { Text(st, style = MaterialTheme.typography.labelMedium) }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { manualTarget = null }) { Text("Tutup", color = InkMuted) }
            }
        )
    }
}

private val SurfaceMuted = androidx.compose.ui.graphics.Color(0xFFECE6DC)

@Composable
private fun StudentFormDialog(
    initial: StudentEntity?,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.fullName ?: "") }
    var birthDate by remember { mutableStateOf(initial?.birthDate ?: "2012-06-15") }
    var regu by remember { mutableStateOf(initial?.regu ?: "Elang") }
    var rank by remember { mutableStateOf(initial?.rank ?: "Ramu") }
    var gender by remember { mutableStateOf(initial?.gender ?: "Putra") }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) "Tambah Siswa Baru" else "Edit Data Siswa", color = InkDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Lahir") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = "Pilih tanggal")
                        }
                    },
                    colors = outlinedFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                )
                OutlinedTextField(
                    value = regu,
                    onValueChange = { regu = it },
                    label = { Text("Regu") },
                    singleLine = true,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Tingkatan Penggalang", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScoutRanks.ALL.forEach { r ->
                        FilterChip(selected = rank == r, onClick = { rank = r }, label = { Text(r) })
                    }
                }
                Text("Jenis Kelamin", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Putra", "Putri").forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            StudentEntity(
                                id = initial?.id ?: 0L,
                                fullName = name.trim(),
                                birthDate = birthDate,
                                regu = regu.trim().ifBlank { "Elang" },
                                rank = rank,
                                gender = gender
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary)
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = InkMuted) }
        }
    )

    if (showDatePicker) {
        ScoutDatePickerDialog(
            initialIsoDate = birthDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                birthDate = it
                showDatePicker = false
            }
        )
    }
}
