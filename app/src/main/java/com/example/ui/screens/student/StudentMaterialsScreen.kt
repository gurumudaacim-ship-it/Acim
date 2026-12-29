package com.example.ui.screens.student

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ApprovalStatus
import com.example.data.DocumentationEntity
import com.example.data.MaterialCategories
import com.example.data.MaterialEntity
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GlassCard
import com.example.ui.components.ScoutImage
import com.example.ui.components.StatusPill
import com.example.ui.screens.outlinedFieldColors
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.DoneBlueSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.MaroonSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import com.example.ui.theme.ScoutBrownSoft
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentMaterialsScreen(
    materials: List<MaterialEntity>,
    documentations: List<DocumentationEntity>,
    onToggleComplete: (MaterialEntity) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var activeMaterial by remember { mutableStateOf<MaterialEntity?>(null) }

    val filtered = remember(materials, selectedCategory, searchQuery) {
        materials.filter { m ->
            val matchCat = selectedCategory == "Semua" || m.category.equals(selectedCategory, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                m.title.contains(searchQuery, ignoreCase = true) ||
                m.summary.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }
    val approvedGallery = remember(documentations) {
        documentations.filter { it.approvalStatus == ApprovalStatus.APPROVED }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Materi & Galeri", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                Text(
                    "Pelajari PBB, Tali-Temali, Sandi, Semaphore, dan SKU/SKK Penggalang.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari materi latihan...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaroonPrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Bersihkan pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = outlinedFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("materials_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MaterialCategories.ALL) { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaroonPrimary,
                            selectedLabelColor = PureWhite
                        ),
                        modifier = Modifier.testTag("chip_cat_${cat.lowercase()}")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Filled.MenuBook,
                    title = "Materi tidak ditemukan",
                    message = "Coba ubah kategori filter atau kata kunci pencarian."
                )
            }
        } else {
            items(filtered, key = { it.id }) { mat ->
                MaterialListCard(
                    material = mat,
                    onClick = { activeMaterial = mat }
                )
            }
        }

        if (approvedGallery.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(18.dp))
                    Text("Galeri Dokumentasi Disetujui (${approvedGallery.size})", style = MaterialTheme.typography.titleMedium, color = InkDark)
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(approvedGallery, key = { it.id }) { doc ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, DoneBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.width(220.dp)
                        ) {
                            Column {
                                ScoutImage(
                                    source = doc.localUri,
                                    contentDescription = doc.caption.ifBlank { doc.fileName },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(118.dp)
                                )
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(doc.fileName, style = MaterialTheme.typography.labelLarge, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${doc.studentName} • Regu ${doc.studentRegu}", style = MaterialTheme.typography.bodySmall, color = InkMuted, maxLines = 1)
                                    if (doc.caption.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(doc.caption, style = MaterialTheme.typography.bodySmall, color = InkDark, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeMaterial?.let { current ->
        val latest = materials.find { it.id == current.id } ?: current
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeMaterial = null },
            sheetState = sheetState,
            containerColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScoutImage(
                    source = when {
                        latest.resourceUri.startsWith("drawable:") -> latest.resourceUri
                        latest.category == "PBB" -> "drawable:img_materi_pbb"
                        latest.category == "Tali-Temali" -> "drawable:img_materi_talitemali"
                        else -> "drawable:img_materi_sandi"
                    },
                    contentDescription = latest.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(18.dp))
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(latest.category, MaroonSoft, MaroonPrimary)
                    StatusPill(latest.type, ScoutBrownSoft, ScoutBrown, icon = materialTypeIcon(latest.type))
                    if (latest.isCompleted) {
                        StatusPill("Selesai", DoneBlueSoft, DoneBlue, icon = Icons.Filled.CheckCircle)
                    }
                }

                Text(latest.title, style = MaterialTheme.typography.headlineSmall, color = InkDark)
                Text(latest.summary, style = MaterialTheme.typography.bodyMedium, color = InkMuted)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldSoft.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ScoutBrown.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = latest.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkDark,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (latest.type == "Video" || latest.resourceUri.startsWith("http")) {
                        Button(
                            onClick = {
                                val target = if (latest.resourceUri.startsWith("http")) latest.resourceUri
                                else "https://www.youtube.com/results?search_query=${Uri.encode(latest.title)}"
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                                }.onFailure {
                                    onShowMessage("Tidak dapat membuka tautan video.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.cd_play_video), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Putar Video")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                val docName = latest.fileName.ifBlank { "${latest.title}.pdf" }
                                onShowMessage("Dokumen \"$docName\" disiapkan untuk diunduh (lokal demo).")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = stringResource(R.string.cd_download_doc), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Unduh")
                        }
                    }

                    Button(
                        onClick = { onToggleComplete(latest) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (latest.isCompleted) DoneBlue else ScoutBrown
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("toggle_material_done_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (latest.isCompleted) "Selesai ✓" else "Tandai Selesai")
                    }
                }
            }
        }
    }
}

@Composable
fun MaterialListCard(
    material: MaterialEntity,
    onClick: () -> Unit,
    trailingActions: (@Composable () -> Unit)? = null
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        borderColor = if (material.isCompleted) DoneBlue.copy(alpha = 0.45f) else CreamBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                ScoutImage(
                    source = when {
                        material.resourceUri.startsWith("drawable:") -> material.resourceUri
                        material.category == "PBB" -> "drawable:img_materi_pbb"
                        material.category == "Tali-Temali" -> "drawable:img_materi_talitemali"
                        else -> "drawable:img_materi_sandi"
                    },
                    contentDescription = material.title,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(material.category, MaroonSoft, MaroonPrimary)
                    if (material.isCompleted) {
                        StatusPill("Selesai", DoneBlueSoft, DoneBlue, icon = Icons.Filled.CheckCircle)
                    }
                }
                Text(
                    text = material.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = material.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(materialTypeIcon(material.type), contentDescription = null, tint = ScoutBrown, modifier = Modifier.size(13.dp))
                    Text(
                        text = "${material.type} • ${Formatters.formatTimestamp(material.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailingActions != null) {
            Spacer(Modifier.height(8.dp))
            trailingActions()
        }
    }
}

fun materialTypeIcon(type: String): ImageVector = when (type) {
    "Foto" -> Icons.Filled.Image
    "Dokumen" -> Icons.Filled.Description
    "Video" -> Icons.Filled.Videocam
    else -> Icons.Filled.Article
}
