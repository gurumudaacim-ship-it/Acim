package com.example.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatters {
    private val indonesiaLocale = Locale("in", "ID")

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun daysAgoIso(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun daysAheadIso(daysAhead: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysAhead)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun currentMonthPrefix(): String {
        return SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    }

    fun currentMonthLabel(): String {
        return SimpleDateFormat("MMMM yyyy", indonesiaLocale).format(Date())
            .replaceFirstChar { it.titlecase(indonesiaLocale) }
    }

    fun formatIsoDate(isoDate: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(isoDate) ?: return isoDate
            SimpleDateFormat("dd MMM yyyy", indonesiaLocale).format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatFullDayDate(isoDate: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(isoDate) ?: return isoDate
            SimpleDateFormat("EEEE, dd MMMM yyyy", indonesiaLocale).format(date)
                .replaceFirstChar { it.titlecase(indonesiaLocale) }
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatTimestamp(timestamp: Long): String {
        return SimpleDateFormat("dd MMM • HH:mm 'WIB'", indonesiaLocale).format(Date(timestamp))
    }

    fun formatClock(timestamp: Long): String {
        return SimpleDateFormat("HH:mm:ss 'WIB'", indonesiaLocale).format(Date(timestamp))
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val df = DecimalFormat("#,##0.#")
        return when {
            bytes >= 1_073_741_824L -> "${df.format(bytes / 1_073_741_824.0)} GB"
            bytes >= 1_048_576L -> "${df.format(bytes / 1_048_576.0)} MB"
            bytes >= 1_024L -> "${df.format(bytes / 1_024.0)} KB"
            else -> "$bytes B"
        }
    }

    fun isValidIsoDate(input: String): Boolean {
        return try {
            val regex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
            if (!regex.matches(input)) return false
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.isLenient = false
            sdf.parse(input) != null
        } catch (_: Exception) {
            false
        }
    }

    const val DRIVE_RESUMABLE_CONFIG_SNIPPET = """// Google Drive API v3 - Resumable Upload Config (E PRAMUKA SMPI Atsanawiyah)
// Endpoint Inisialisasi Sesi:
// POST https://www.googleapis.com/upload/drive/v3/files?uploadType=resumable
// Headers:
//   Authorization: Bearer <OAUTH2_ACCESS_TOKEN>
//   Content-Type: application/json; charset=UTF-8
//   X-Upload-Content-Type: <MIME_TYPE_FILE>
//   X-Upload-Content-Length: <UKURAN_BYTE_FILE>
//
// Body Metadata:
{
  "name": "DOK_EPRAMUKA_{REGU}_{NAMA}_{TIMESTAMP}.mp4",
  "parents": ["<FOLDER_ID_GOOGLE_DRIVE_GUDEP_26110_26112>"],
  "description": "Dokumentasi kegiatan Pramuka Penggalang SMPI Atsanawiyah Cikadu"
}
//
// Pengiriman Chunk (kelipatan 256 KB, direkomendasikan 5 MB):
// PUT <LOCATION_HEADER_DARI_RESPONS_AWAL>
// Content-Range: bytes <START>-<END>/<TOTAL>
//
// Integrasi Google Sheets / Firebase:
// - Gunakan Apps Script Web App URL untuk sinkronisasi otomatis ke Sheet Presensi
// - Struktur tabel: students, attendance, materials, activities, documentations, activity_logs"""
}
