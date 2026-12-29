package com.example.ui.screens.student

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntity
import com.example.data.ApprovalStatus
import com.example.data.DocumentationEntity
import com.example.data.StudentEntity
import com.example.ui.UploadProgressState
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GlassCard
import com.example.ui.components.ScoutImage
import com.example.ui.components.StatusPill
import com.example.ui.components.SyncStatusBadge
import com.example.ui.screens.outlinedFieldColors
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.DoneBlueSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.MaroonSoft
import com.example.ui.theme.PermitAmber
import com.example.ui.theme.PermitAmberSoft
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentUploadScreen(
    student: StudentEntity,
    activities: List<ActivityEntity>,
    myUploads: List<DocumentationEntity>,
    uploadProgress: UploadProgressState,
    isOffline: Boolean,
    resolveFileMeta: (Uri) -> Pair<String, Long>,
    onStartUpload: (
        activityTitle: String,
        mediaType: String,
        fileName: String,
        fileSizeBytes: Long,
        localUri: String,
        caption: String,
        onComplete: () -> Unit
    ) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var mediaType by remember { mutableStateOf("Foto") }
    var selectedUri by remember { mutableStateOf<String?>(null) }
    var fileName by remember { mutableStateOf("") }
    var fileSize by remember { mutableLongStateOf(0L) }
    var caption by remember { mutableStateOf("") }
    var activityExpanded by remember { mutableStateOf(false) }
    val activityOptions = remember(activities) {
        activities.map { it.title }.ifEmpty { listOf("Latihan Rutin Mingguan") }
    }
    var selectedActivity by remember(activityOptions) { mutableStateOf(activityOptions.first()) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri.toString()
            val (name, size) = resolveFileMeta(uri)
            fileName = name
            fileSize = if (size > 0L) size else if (mediaType == "Video") 14_500_000L else 2_850_000L
            val mime = context.contentResolver.getType(uri).orEmpty()
            mediaType = if (mime.startsWith("video")) "Video" else "Foto"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Upload Dokumentasi", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                Text(
                    "Unggah foto atau video tugas tanpa batas ukuran di sisi aplikasi (Simulasi Resumable Chunked Upload).",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                // Activity dropdown
                ExposedDropdownMenuBox(
                    expanded = activityExpanded,
                    onExpandedChange = { activityExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedActivity,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Kegiatan / Tugas") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = activityExpanded) },
                        shape = RoundedCornerShape(14.dp),
                        colors = outlinedFieldColors(),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = activityExpanded,
                        onDismissRequest = { activityExpanded = false }
                    ) {
                        activityOptions.forEach { title ->
                            DropdownMenuItem(
                                text = { Text(title) },
                                onClick = {
                                    selectedActivity = title
                                    activityExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Media Type Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Foto" to Icons.Filled.Image, "Video" to Icons.Filled.Videocam).forEach { (type, icon) ->
                        val active = mediaType == type
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { mediaType = type },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaroonPrimary else CreamSurfaceVariant
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = if (active) PureWhite else ScoutBrown, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(type, style = MaterialTheme.typography.labelLarge, color = if (active) PureWhite else ScoutBrown)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Zero-Permission Photo Picker Preview Box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CreamSurfaceVariant,
                    border = BorderStroke(1.5.dp, if (selectedUri != null) MaroonPrimary.copy(alpha = 0.5f) else CreamBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val req = if (mediaType == "Video") {
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            } else {
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            }
                            mediaPicker.launch(req)
                        }
                        .testTag("pick_media_box")
                ) {
                    if (selectedUri != null) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ScoutImage(
                                source = selectedUri!!,
                                contentDescription = stringResource(R.string.cd_pick_media),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(fileName, style = MaterialTheme.typography.labelLarge, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "$mediaType • ${Formatters.formatFileSize(fileSize)} (Tanpa batas ukuran)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PresentGreen
                                    )
                                }
                                StatusPill("Ganti", MaroonSoft, MaroonPrimary)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = stringResource(R.string.cd_pick_media), tint = MaroonPrimary, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("Ketuk untuk pilih $mediaType dari HP", style = MaterialTheme.typography.titleSmall, color = InkDark)
                            Text("Tidak ada batas ukuran file (Chunked 5 MB)", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Keterangan / Komentar") },
                    placeholder = { Text("Ceritakan kegiatan regu yang didokumentasikan...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = outlinedFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_caption_input")
                )

                // Upload Progress Bar (Real-time Chunked Simulation)
                if (uploadProgress.isUploading) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DoneBlueSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(uploadProgress.statusLabel, style = MaterialTheme.typography.labelMedium, color = DoneBlue)
                                Text("${(uploadProgress.progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = DoneBlue, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { uploadProgress.progress },
                                color = DoneBlue,
                                trackColor = PureWhite,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(99.dp))
                            )
                            Text(
                                text = "${Formatters.formatFileSize(uploadProgress.uploadedBytes)} / ${Formatters.formatFileSize(uploadProgress.totalBytes)} • Chunk ${uploadProgress.currentChunk}/${uploadProgress.totalChunks}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        val effectiveUri = selectedUri ?: when (mediaType) {
                            "Video" -> "drawable:img_pangkalan_hero"
                            else -> "drawable:img_materi_talitemali"
                        }
                        val effectiveName = fileName.ifBlank {
                            val ext = if (mediaType == "Video") "mp4" else "jpg"
                            "DOK_${student.regu}_${System.currentTimeMillis() % 10000}.$ext"
                        }
                        val effectiveSize = if (fileSize > 0L) fileSize else {
                            if (mediaType == "Video") 28_400_000L else 3_200_000L
                        }
                        onStartUpload(
                            selectedActivity,
                            mediaType,
                            effectiveName,
                            effectiveSize,
                            effectiveUri,
                            caption.ifBlank { "Dokumentasi kegiatan oleh ${student.fullName} (Regu ${student.regu})." }
                        ) {
                            selectedUri = null
                            fileName = ""
                            fileSize = 0L
                            caption = ""
                        }
                    },
                    enabled = !uploadProgress.isUploading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_upload_button")
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isOffline) "Simpan ke Antrean Offline" else "Mulai Resumable Upload",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Copy Google Drive Resumable Upload Config Button
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(Formatters.DRIVE_RESUMABLE_CONFIG_SNIPPET))
                        onShowMessage("Pengaturan Resumable Upload Google Drive berhasil disalin!")
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GoldAccent),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = GoldSoft.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("copy_drive_config_button")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.cd_copy), tint = ScoutBrown, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Salin Pengaturan Resumable Upload Google Drive",
                        style = MaterialTheme.typography.labelMedium,
                        color = ScoutBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item {
            Text(
                text = "Riwayat Upload Saya (${myUploads.size})",
                style = MaterialTheme.typography.titleMedium,
                color = InkDark
            )
        }

        if (myUploads.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Filled.CloudUpload,
                    title = "Belum ada dokumentasi",
                    message = "Unggah foto atau video pertamamu dari formulir di atas."
                )
            }
        } else {
            items(myUploads, key = { it.id }) { doc ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ScoutImage(
                            source = doc.localUri,
                            contentDescription = doc.caption.ifBlank { doc.fileName },
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(doc.fileName, style = MaterialTheme.typography.titleSmall, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${doc.mediaType} • ${Formatters.formatFileSize(doc.fileSizeBytes)}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            if (doc.caption.isNotBlank()) {
                                Text(doc.caption, style = MaterialTheme.typography.bodySmall, color = InkMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    text = doc.approvalStatus,
                                    containerColor = if (doc.approvalStatus == ApprovalStatus.APPROVED) PresentGreenSoft else PermitAmberSoft,
                                    contentColor = if (doc.approvalStatus == ApprovalStatus.APPROVED) PresentGreen else PermitAmber,
                                    icon = if (doc.approvalStatus == ApprovalStatus.APPROVED) Icons.Filled.CheckCircle else Icons.Filled.HourglassTop
                                )
                                SyncStatusBadge(doc.syncStatus)
                            }
                        }
                    }
                }
            }
        }
    }
}
