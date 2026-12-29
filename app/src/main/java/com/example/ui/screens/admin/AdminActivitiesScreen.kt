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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityCategories
import com.example.data.ActivityEntity
import com.example.data.ApprovalStatus
import com.example.data.DocumentationEntity
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GlassCard
import com.example.ui.components.ScoutDatePickerDialog
import com.example.ui.components.ScoutImage
import com.example.ui.components.StatusPill
import com.example.ui.components.SyncStatusBadge
import com.example.ui.screens.outlinedFieldColors
import com.example.ui.screens.student.ActivityItemCard
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.PermitAmber
import com.example.ui.theme.PermitAmberSoft
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import com.example.ui.theme.SickRed
import com.example.util.Formatters

@Composable
fun AdminActivitiesScreen(
    activities: List<ActivityEntity>,
    documentations: List<DocumentationEntity>,
    onSaveActivity: (ActivityEntity) -> Unit,
    onToggleActivityDone: (ActivityEntity) -> Unit,
    onDeleteActivity: (ActivityEntity) -> Unit,
    onApproveDocumentation: (DocumentationEntity) -> Unit,
    onDeleteDocumentation: (DocumentationEntity) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Kegiatan, 1 = Moderasi Galeri
    var editingActivity by remember { mutableStateOf<ActivityEntity?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }

    val pendingDocs = documentations.count { it.approvalStatus == ApprovalStatus.PENDING }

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
                    Text("Kegiatan & Galeri", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                    Text("Tandai kegiatan selesai (biru) & setujui dokumentasi siswa.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                if (subTab == 0) {
                    Button(
                        onClick = {
                            editingActivity = null
                            showFormDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_activity_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Jadwal")
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("Jadwal (${activities.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DoneBlue, selectedLabelColor = PureWhite)
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("Galeri (${pendingDocs} Baru)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaroonPrimary, selectedLabelColor = PureWhite),
                    modifier = Modifier.testTag("admin_gallery_subtab")
                )
            }
        }

        if (subTab == 0) {
            if (activities.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Filled.CalendarMonth,
                        title = "Belum ada kegiatan",
                        message = "Tambahkan jadwal latihan mingguan atau agenda perkemahan."
                    )
                }
            } else {
                items(activities, key = { it.id }) { act ->
                    ActivityItemCard(
                        activity = act,
                        trailingActions = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { onToggleActivityDone(act) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (act.isDone) ScoutBrown else DoneBlue
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("toggle_activity_done_${act.id}")
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (act.isDone) "Buka Kembali" else "Tandai Selesai", style = MaterialTheme.typography.labelMedium)
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingActivity = act
                                            showFormDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.cd_edit), tint = DoneBlue)
                                    }
                                    IconButton(onClick = { onDeleteActivity(act) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete), tint = SickRed)
                                    }
                                }
                            }
                        }
                    )
                }
            }
        } else {
            if (documentations.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Filled.PhotoLibrary,
                        title = "Galeri kosong",
                        message = "Dokumentasi foto dan video yang diunggah siswa akan muncul di sini."
                    )
                }
            } else {
                items(documentations, key = { it.id }) { doc ->
                    val approved = doc.approvalStatus == ApprovalStatus.APPROVED
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        ScoutImage(
                            source = doc.localUri,
                            contentDescription = doc.caption.ifBlank { doc.fileName },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.fileName, style = MaterialTheme.typography.titleSmall, color = InkDark)
                                Text(
                                    "${doc.studentName} • Regu ${doc.studentRegu} • ${Formatters.formatFileSize(doc.fileSizeBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted
                                )
                            }
                            StatusPill(
                                text = doc.approvalStatus,
                                containerColor = if (approved) PresentGreenSoft else PermitAmberSoft,
                                contentColor = if (approved) PresentGreen else PermitAmber,
                                icon = if (approved) Icons.Filled.CheckCircle else Icons.Filled.HourglassTop
                            )
                        }
                        if (doc.caption.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(doc.caption, style = MaterialTheme.typography.bodySmall, color = InkDark)
                        }
                        Spacer(Modifier.height(6.dp))
                        SyncStatusBadge(doc.syncStatus)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onApproveDocumentation(doc) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (approved) ScoutBrown else PresentGreen
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("approve_doc_${doc.id}")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.cd_approve), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (approved) "Batalkan" else "Setujui", style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(onClick = { onDeleteDocumentation(doc) }) {
                                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete), tint = SickRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        ActivityFormDialog(
            initial = editingActivity,
            onDismiss = { showFormDialog = false },
            onSave = {
                onSaveActivity(it)
                showFormDialog = false
            }
        )
    }
}

@Composable
private fun ActivityFormDialog(
    initial: ActivityEntity?,
    onDismiss: () -> Unit,
    onSave: (ActivityEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: Formatters.daysAheadIso(7)) }
    var time by remember { mutableStateOf(initial?.time ?: "14.30 – 16.30 WIB") }
    var location by remember { mutableStateOf(initial?.location ?: "Lapangan SMPI Atsanawiyah Cikadu") }
    var category by remember { mutableStateOf(initial?.category ?: "Latihan Mingguan") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) "Tambah Kegiatan" else "Edit Kegiatan", color = InkDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama Kegiatan") },
                    singleLine = true,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ActivityCategories.ALL) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = date,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal") },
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
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Waktu") },
                    singleLine = true,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lokasi") },
                    singleLine = true,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Singkat") },
                    minLines = 2,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ActivityEntity(
                            id = initial?.id ?: 0L,
                            title = title.trim().ifBlank { "Latihan Mingguan Baru" },
                            date = date,
                            time = time.trim().ifBlank { "14.30 – 16.30 WIB" },
                            location = location.trim().ifBlank { "Lapangan SMPI Atsanawiyah Cikadu" },
                            category = category,
                            description = description.trim().ifBlank { "Agenda kegiatan Penggalang Gudep 26.110–26.112." },
                            isDone = initial?.isDone ?: false
                        )
                    )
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
            initialIsoDate = date,
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                date = it
                showDatePicker = false
            }
        )
    }
}
