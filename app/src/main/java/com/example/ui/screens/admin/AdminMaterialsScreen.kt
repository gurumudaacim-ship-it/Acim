package com.example.ui.screens.admin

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MaterialCategories
import com.example.data.MaterialEntity
import com.example.data.MaterialTypes
import com.example.ui.components.EmptyStateBox
import com.example.ui.screens.outlinedFieldColors
import com.example.ui.screens.student.MaterialListCard
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import com.example.ui.theme.SickRed

@Composable
fun AdminMaterialsScreen(
    materials: List<MaterialEntity>,
    onSaveMaterial: (MaterialEntity) -> Unit,
    onDeleteMaterial: (MaterialEntity) -> Unit
) {
    var filterCat by remember { mutableStateOf("Semua") }
    var editingMaterial by remember { mutableStateOf<MaterialEntity?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }

    val filtered = remember(materials, filterCat) {
        materials.filter { filterCat == "Semua" || it.category == filterCat }
    }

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
                    Text("Kelola Materi", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                    Text("Tambah teks, foto, dokumen, atau link video YouTube/Drive.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                Button(
                    onClick = {
                        editingMaterial = null
                        showFormDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_material_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MaterialCategories.ALL) { cat ->
                    FilterChip(
                        selected = cat == filterCat,
                        onClick = { filterCat = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ScoutBrown,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Filled.MenuBook,
                    title = "Belum ada materi",
                    message = "Ketuk tombol Tambah untuk membuat materi baru."
                )
            }
        } else {
            items(filtered, key = { it.id }) { mat ->
                MaterialListCard(
                    material = mat,
                    onClick = {
                        editingMaterial = mat
                        showFormDialog = true
                    },
                    trailingActions = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    editingMaterial = mat
                                    showFormDialog = true
                                }
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.cd_edit), tint = DoneBlue)
                            }
                            IconButton(onClick = { onDeleteMaterial(mat) }) {
                                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete), tint = SickRed)
                            }
                        }
                    }
                )
            }
        }
    }

    if (showFormDialog) {
        MaterialFormDialog(
            initial = editingMaterial,
            onDismiss = { showFormDialog = false },
            onSave = { item ->
                onSaveMaterial(item)
                showFormDialog = false
            }
        )
    }
}

@Composable
private fun MaterialFormDialog(
    initial: MaterialEntity?,
    onDismiss: () -> Unit,
    onSave: (MaterialEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "PBB") }
    var type by remember { mutableStateOf(initial?.type ?: "Teks") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var resourceUri by remember { mutableStateOf(initial?.resourceUri ?: "") }
    var fileName by remember { mutableStateOf(initial?.fileName ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) "Tambah Materi Baru" else "Edit Materi", color = InkDark) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Materi") },
                    singleLine = true,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Kategori", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MaterialCategories.FORM) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Text("Jenis Media", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MaterialTypes.ALL) { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t) }
                        )
                    }
                }
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Ringkasan Singkat") },
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Isi Materi / Panduan") },
                    minLines = 3,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = resourceUri,
                    onValueChange = { resourceUri = it },
                    label = { Text("Link YouTube / Drive (Opsional)") },
                    singleLine = true,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text("Nama File (PDF/DOCX/MP4)") },
                    singleLine = true,
                    colors = outlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val defaultImg = when (category) {
                        "PBB" -> "drawable:img_materi_pbb"
                        "Tali-Temali" -> "drawable:img_materi_talitemali"
                        else -> "drawable:img_materi_sandi"
                    }
                    onSave(
                        MaterialEntity(
                            id = initial?.id ?: 0L,
                            title = title.trim().ifBlank { "Materi Baru $category" },
                            category = category,
                            type = type,
                            summary = summary.trim().ifBlank { "Ringkasan materi $category untuk Penggalang." },
                            content = content.trim().ifBlank { "Silakan pelajari poin penting materi $category bersama Pembina." },
                            resourceUri = resourceUri.trim().ifBlank { defaultImg },
                            fileName = fileName.trim().ifBlank { "${category}_SMPI_Cikadu.pdf" },
                            createdAt = initial?.createdAt ?: System.currentTimeMillis(),
                            isCompleted = initial?.isCompleted ?: false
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
}
