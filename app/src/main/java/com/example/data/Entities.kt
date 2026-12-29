package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val birthDate: String, // YYYY-MM-DD
    val regu: String,
    val rank: String, // Ramu, Rakit, Terap
    val gender: String // Putra, Putri
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val studentRegu: String,
    val studentGender: String,
    val date: String, // YYYY-MM-DD
    val status: String, // Hadir, Izin, Sakit
    val timestamp: Long,
    val note: String = "",
    val syncStatus: String = SyncStatus.SYNCED,
    val verifiedByAdmin: Boolean = false
)

@Entity(tableName = "materials")
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // PBB, Tali-Temali, Sandi, Semaphore, SKU/SKK
    val type: String, // Teks, Foto, Dokumen, Video
    val summary: String,
    val content: String,
    val resourceUri: String = "",
    val fileName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val date: String, // YYYY-MM-DD
    val time: String,
    val location: String,
    val category: String, // Latihan Mingguan, Perkemahan, Pelantikan, Lomba
    val description: String,
    val isDone: Boolean = false
)

@Entity(tableName = "documentations")
data class DocumentationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val studentRegu: String,
    val activityTitle: String,
    val mediaType: String, // Foto, Video
    val fileName: String,
    val fileSizeBytes: Long,
    val localUri: String,
    val caption: String,
    val timestamp: Long,
    val approvalStatus: String = ApprovalStatus.PENDING,
    val syncStatus: String = SyncStatus.SYNCED
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorName: String,
    val actorRole: String, // Siswa, Admin
    val action: String,
    val detail: String,
    val timestamp: Long,
    val syncStatus: String = SyncStatus.SYNCED
)

object SyncStatus {
    const val SYNCED = "Tersinkron"
    const val PENDING = "Menunggu Sinkronisasi"
}

object ApprovalStatus {
    const val APPROVED = "Disetujui"
    const val PENDING = "Menunggu"
}

object AttendanceStatus {
    const val HADIR = "Hadir"
    const val IZIN = "Izin"
    const val SAKIT = "Sakit"
}

object ScoutRanks {
    val ALL = listOf("Ramu", "Rakit", "Terap")
}

object MaterialCategories {
    val ALL = listOf("Semua", "PBB", "Tali-Temali", "Sandi", "Semaphore", "SKU/SKK")
    val FORM = listOf("PBB", "Tali-Temali", "Sandi", "Semaphore", "SKU/SKK")
}

object MaterialTypes {
    val ALL = listOf("Teks", "Foto", "Dokumen", "Video")
}

object ActivityCategories {
    val ALL = listOf("Latihan Mingguan", "Perkemahan", "Pelantikan", "Lomba")
}
