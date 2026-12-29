package com.example.data

import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow

class EpramukaRepository(private val dao: EpramukaDao) {

    val students: Flow<List<StudentEntity>> = dao.observeStudents()
    val attendances: Flow<List<AttendanceEntity>> = dao.observeAttendance()
    val materials: Flow<List<MaterialEntity>> = dao.observeMaterials()
    val activities: Flow<List<ActivityEntity>> = dao.observeActivities()
    val documentations: Flow<List<DocumentationEntity>> = dao.observeDocumentations()
    val logs: Flow<List<ActivityLogEntity>> = dao.observeLogs()

    suspend fun ensureSeeded() {
        if (dao.countStudents() > 0) return
        SeedData.initialStudents.forEach { dao.insertStudent(it) }
        val insertedStudents = mutableListOf<StudentEntity>()
        // Retrieve IDs using findStudentLogin
        for (s in SeedData.initialStudents) {
            dao.findStudentLogin(s.fullName, s.birthDate)?.let { insertedStudents += it }
        }
        dao.insertAttendances(SeedData.buildInitialAttendances(insertedStudents))
        dao.insertMaterials(SeedData.initialMaterials())
        dao.insertActivities(SeedData.initialActivities())
        dao.insertDocumentations(SeedData.initialDocumentations(insertedStudents))
        dao.insertLogs(SeedData.initialLogs())
    }

    suspend fun loginStudent(fullName: String, birthDate: String): StudentEntity? {
        return dao.findStudentLogin(fullName, birthDate)
    }

    suspend fun getStudentById(id: Long): StudentEntity? = dao.getStudentById(id)

    suspend fun saveStudent(student: StudentEntity, isOffline: Boolean) {
        val syncStatus = if (isOffline) SyncStatus.PENDING else SyncStatus.SYNCED
        val isNew = student.id == 0L
        if (isNew) {
            dao.insertStudent(student)
        } else {
            dao.updateStudent(student)
        }
        dao.insertLog(
            ActivityLogEntity(
                actorName = "Kak Pembina",
                actorRole = "Admin",
                action = if (isNew) "Tambah Siswa" else "Edit Siswa",
                detail = "${student.fullName} • Regu ${student.regu} (${student.rank})",
                timestamp = System.currentTimeMillis(),
                syncStatus = syncStatus
            )
        )
    }

    suspend fun deleteStudent(student: StudentEntity) {
        dao.deleteStudent(student)
        dao.insertLog(
            ActivityLogEntity(
                actorName = "Kak Pembina",
                actorRole = "Admin",
                action = "Hapus Siswa",
                detail = "Menghapus data ${student.fullName} (${student.regu}).",
                timestamp = System.currentTimeMillis(),
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    suspend fun checkInAttendance(
        student: StudentEntity,
        status: String,
        date: String = Formatters.todayIso(),
        note: String = "Check-in mandiri",
        verifiedByAdmin: Boolean = false,
        isOffline: Boolean
    ): AttendanceEntity {
        val existing = dao.getAttendanceForStudentOnDate(student.id, date)
        val syncStatus = if (isOffline) SyncStatus.PENDING else SyncStatus.SYNCED
        val now = System.currentTimeMillis()
        val entity = AttendanceEntity(
            id = existing?.id ?: 0L,
            studentId = student.id,
            studentName = student.fullName,
            studentRegu = student.regu,
            studentGender = student.gender,
            date = date,
            status = status,
            timestamp = now,
            note = note,
            syncStatus = syncStatus,
            verifiedByAdmin = verifiedByAdmin
        )
        val newId = dao.insertAttendance(entity)
        dao.insertLog(
            ActivityLogEntity(
                actorName = if (verifiedByAdmin) "Kak Pembina" else student.fullName,
                actorRole = if (verifiedByAdmin) "Admin" else "Siswa",
                action = if (verifiedByAdmin) "Presensi Manual" else "Absensi Mandiri",
                detail = "${student.fullName} tercatat $status (${Formatters.formatIsoDate(date)}).",
                timestamp = now,
                syncStatus = syncStatus
            )
        )
        return entity.copy(id = newId)
    }

    suspend fun verifyAttendance(item: AttendanceEntity) {
        dao.updateAttendance(item.copy(verifiedByAdmin = !item.verifiedByAdmin))
    }

    suspend fun saveMaterial(item: MaterialEntity) {
        val isNew = item.id == 0L
        if (isNew) dao.insertMaterial(item) else dao.updateMaterial(item)
        dao.insertLog(
            ActivityLogEntity(
                actorName = "Kak Pembina",
                actorRole = "Admin",
                action = if (isNew) "Tambah Materi" else "Edit Materi",
                detail = "${item.title} (${item.category} • ${item.type})",
                timestamp = System.currentTimeMillis(),
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    suspend fun toggleMaterialComplete(item: MaterialEntity) {
        dao.updateMaterial(item.copy(isCompleted = !item.isCompleted))
    }

    suspend fun deleteMaterial(item: MaterialEntity) {
        dao.deleteMaterial(item)
    }

    suspend fun saveActivity(item: ActivityEntity) {
        val isNew = item.id == 0L
        if (isNew) dao.insertActivity(item) else dao.updateActivity(item)
        dao.insertLog(
            ActivityLogEntity(
                actorName = "Kak Pembina",
                actorRole = "Admin",
                action = if (isNew) "Tambah Kegiatan" else "Edit Kegiatan",
                detail = "${item.title} • ${Formatters.formatIsoDate(item.date)}",
                timestamp = System.currentTimeMillis(),
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    suspend fun toggleActivityDone(item: ActivityEntity) {
        val updated = item.copy(isDone = !item.isDone)
        dao.updateActivity(updated)
        dao.insertLog(
            ActivityLogEntity(
                actorName = "Kak Pembina",
                actorRole = "Admin",
                action = if (updated.isDone) "Kegiatan Selesai" else "Buka Kembali Kegiatan",
                detail = updated.title,
                timestamp = System.currentTimeMillis(),
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    suspend fun deleteActivity(item: ActivityEntity) {
        dao.deleteActivity(item)
    }

    suspend fun addDocumentation(
        student: StudentEntity,
        activityTitle: String,
        mediaType: String,
        fileName: String,
        fileSizeBytes: Long,
        localUri: String,
        caption: String,
        isOffline: Boolean
    ) {
        val now = System.currentTimeMillis()
        val syncStatus = if (isOffline) SyncStatus.PENDING else SyncStatus.SYNCED
        dao.insertDocumentation(
            DocumentationEntity(
                studentId = student.id,
                studentName = student.fullName,
                studentRegu = student.regu,
                activityTitle = activityTitle,
                mediaType = mediaType,
                fileName = fileName,
                fileSizeBytes = fileSizeBytes,
                localUri = localUri,
                caption = caption,
                timestamp = now,
                approvalStatus = ApprovalStatus.PENDING,
                syncStatus = syncStatus
            )
        )
        dao.insertLog(
            ActivityLogEntity(
                actorName = student.fullName,
                actorRole = "Siswa",
                action = "Unggah Dokumentasi",
                detail = "$mediaType $fileName (${Formatters.formatFileSize(fileSizeBytes)}) • ${if (isOffline) "Antrean Offline" else "Terkirim"}",
                timestamp = now,
                syncStatus = syncStatus
            )
        )
    }

    suspend fun approveDocumentation(item: DocumentationEntity) {
        val next = if (item.approvalStatus == ApprovalStatus.APPROVED) {
            ApprovalStatus.PENDING
        } else {
            ApprovalStatus.APPROVED
        }
        dao.updateDocumentation(item.copy(approvalStatus = next))
        dao.insertLog(
            ActivityLogEntity(
                actorName = "Kak Pembina",
                actorRole = "Admin",
                action = if (next == ApprovalStatus.APPROVED) "Setujui Dokumentasi" else "Batalkan Persetujuan",
                detail = "${item.fileName} dari ${item.studentName}",
                timestamp = System.currentTimeMillis(),
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    suspend fun deleteDocumentation(item: DocumentationEntity) {
        dao.deleteDocumentation(item)
    }

    suspend fun syncPendingQueue(): Int {
        val a = dao.markAllAttendanceSynced()
        val d = dao.markAllDocumentationsSynced()
        val l = dao.markAllLogsSynced()
        return a + d + l
    }
}
