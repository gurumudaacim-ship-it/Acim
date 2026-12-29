package com.example.ui

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityEntity
import com.example.data.ActivityLogEntity
import com.example.data.ApprovalStatus
import com.example.data.AttendanceEntity
import com.example.data.AttendanceStatus
import com.example.data.DocumentationEntity
import com.example.data.EpramukaDatabase
import com.example.data.EpramukaRepository
import com.example.data.MaterialEntity
import com.example.data.SavedSession
import com.example.data.SessionStore
import com.example.data.StudentEntity
import com.example.data.SyncStatus
import com.example.util.Formatters
import com.example.util.NetworkMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UserRole { NONE, STUDENT, ADMIN }

enum class StudentTab(val label: String) {
    HOME("Beranda"),
    ATTENDANCE("Absensi"),
    MATERIALS("Materi"),
    ACTIVITIES("Kegiatan"),
    UPLOAD("Upload")
}

enum class AdminTab(val label: String) {
    DASHBOARD("Dashboard"),
    MATERIALS("Materi"),
    STUDENTS("Siswa"),
    ACTIVITIES("Kegiatan")
}

data class UploadProgressState(
    val isUploading: Boolean = false,
    val progress: Float = 0f,
    val uploadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val currentChunk: Int = 0,
    val totalChunks: Int = 0,
    val fileName: String = "",
    val statusLabel: String = ""
)

data class EpramukaUiState(
    val isInitializing: Boolean = true,
    val role: UserRole = UserRole.NONE,
    val currentStudent: StudentEntity? = null,
    val studentTab: StudentTab = StudentTab.HOME,
    val adminTab: AdminTab = AdminTab.DASHBOARD,
    val students: List<StudentEntity> = emptyList(),
    val attendances: List<AttendanceEntity> = emptyList(),
    val materials: List<MaterialEntity> = emptyList(),
    val activities: List<ActivityEntity> = emptyList(),
    val documentations: List<DocumentationEntity> = emptyList(),
    val logs: List<ActivityLogEntity> = emptyList(),
    val deviceOnline: Boolean = true,
    val simulatedOffline: Boolean = false,
    val isSyncing: Boolean = false,
    val loginError: String? = null,
    val uploadProgress: UploadProgressState = UploadProgressState()
) {
    val isOffline: Boolean get() = !deviceOnline || simulatedOffline

    val pendingSyncCount: Int
        get() = attendances.count { it.syncStatus == SyncStatus.PENDING } +
            documentations.count { it.syncStatus == SyncStatus.PENDING } +
            logs.count { it.syncStatus == SyncStatus.PENDING }

    val pendingDocsCount: Int
        get() = documentations.count { it.approvalStatus == ApprovalStatus.PENDING }
}

data class StudentAttendanceStats(
    val student: StudentEntity,
    val hadirCount: Int,
    val totalSessions: Int,
    val percentage: Int
)

class EpramukaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = EpramukaDatabase.getInstance(application)
    private val repository = EpramukaRepository(database.dao())
    private val sessionStore = SessionStore(application)
    private val networkMonitor = NetworkMonitor(application)

    private val _studentTab = MutableStateFlow(StudentTab.HOME)
    private val _adminTab = MutableStateFlow(AdminTab.DASHBOARD)
    private val _loginError = MutableStateFlow<String?>(null)
    private val _isInitializing = MutableStateFlow(true)
    private val _isSyncing = MutableStateFlow(false)
    private val _uploadProgress = MutableStateFlow(UploadProgressState())
    private val _deviceOnline = MutableStateFlow(true)

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val baseDataFlow = combine(
        repository.students,
        repository.attendances,
        repository.materials,
        repository.activities,
        repository.documentations
    ) { students, attendances, materials, activities, documentations ->
        BaseSnapshot(students, attendances, materials, activities, documentations)
    }

    private val metaFlow = combine(
        sessionStore.sessionFlow,
        repository.logs,
        _deviceOnline,
        _isSyncing,
        _isInitializing
    ) { session, logs, deviceOnline, isSyncing, isInit ->
        MetaSnapshot(session, logs, deviceOnline, isSyncing, isInit)
    }

    private val uiNavFlow = combine(
        _studentTab,
        _adminTab,
        _loginError,
        _uploadProgress
    ) { sTab, aTab, loginErr, upload ->
        NavSnapshot(sTab, aTab, loginErr, upload)
    }

    val uiState: StateFlow<EpramukaUiState> = combine(
        baseDataFlow,
        metaFlow,
        uiNavFlow
    ) { base, meta, nav ->
        val role = when (meta.session.role) {
            SavedSession.ROLE_STUDENT -> UserRole.STUDENT
            SavedSession.ROLE_ADMIN -> UserRole.ADMIN
            else -> UserRole.NONE
        }
        val activeStudent = if (role == UserRole.STUDENT) {
            base.students.find { it.id == meta.session.studentId }
        } else {
            null
        }
        EpramukaUiState(
            isInitializing = meta.isInitializing,
            role = if (role == UserRole.STUDENT && activeStudent == null && !meta.isInitializing) {
                UserRole.NONE
            } else {
                role
            },
            currentStudent = activeStudent,
            studentTab = nav.studentTab,
            adminTab = nav.adminTab,
            students = base.students,
            attendances = base.attendances,
            materials = base.materials,
            activities = base.activities,
            documentations = base.documentations,
            logs = meta.logs,
            deviceOnline = meta.deviceOnline,
            simulatedOffline = meta.session.simulatedOffline,
            isSyncing = meta.isSyncing,
            loginError = nav.loginError,
            uploadProgress = nav.uploadProgress
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EpramukaUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isInitializing.value = false
        }
        viewModelScope.launch {
            networkMonitor.observeIsOnline().collect { online ->
                val wasOffline = !_deviceOnline.value
                _deviceOnline.value = online
                if (online && wasOffline && !uiState.value.simulatedOffline) {
                    syncPendingQueue(autoTriggered = true)
                }
            }
        }
    }

    fun selectStudentTab(tab: StudentTab) {
        _studentTab.value = tab
    }

    fun selectAdminTab(tab: AdminTab) {
        _adminTab.value = tab
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun loginAsStudent(fullName: String, birthDate: String) {
        val cleanName = fullName.trim()
        val cleanDate = birthDate.trim()
        if (cleanName.isEmpty() || cleanDate.isEmpty()) {
            _loginError.value = "Nama lengkap dan tanggal lahir wajib diisi."
            return
        }
        viewModelScope.launch {
            val found = repository.loginStudent(cleanName, cleanDate)
            if (found != null) {
                _loginError.value = null
                _studentTab.value = StudentTab.HOME
                sessionStore.saveStudentSession(found.id)
                _snackbarEvents.tryEmit("Selamat datang, ${found.fullName} (Regu ${found.regu})!")
            } else {
                _loginError.value = "Data tidak ditemukan. Gunakan contoh: Budi Santoso | 2012-05-14"
            }
        }
    }

    fun loginAsAdmin(username: String, password: String) {
        val user = username.trim()
        val pass = password.trim()
        if (user.equals("admin", ignoreCase = true) && pass == "pramuka2026") {
            _loginError.value = null
            _adminTab.value = AdminTab.DASHBOARD
            viewModelScope.launch {
                sessionStore.saveAdminSession()
                _snackbarEvents.tryEmit("Berhasil masuk sebagai Admin / Pembina.")
            }
        } else {
            _loginError.value = "Username atau password salah. Demo: admin / pramuka2026"
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionStore.clearSession()
            _loginError.value = null
            _studentTab.value = StudentTab.HOME
            _adminTab.value = AdminTab.DASHBOARD
        }
    }

    fun toggleSimulatedOffline() {
        val nextOffline = !uiState.value.simulatedOffline
        viewModelScope.launch {
            sessionStore.setSimulatedOffline(nextOffline)
            if (nextOffline) {
                _snackbarEvents.tryEmit("Mode Offline aktif. Absensi & upload disimpan di antrean lokal.")
            } else if (_deviceOnline.value) {
                syncPendingQueue(autoTriggered = true)
            } else {
                _snackbarEvents.tryEmit("Perangkat sedang offline.")
            }
        }
    }

    fun syncPendingQueue(autoTriggered: Boolean = false) {
        if (uiState.value.isOffline) {
            if (!autoTriggered) {
                _snackbarEvents.tryEmit("Masih offline. Matikan Mode Offline untuk menyinkronkan data.")
            }
            return
        }
        viewModelScope.launch {
            val pending = uiState.value.pendingSyncCount
            if (pending == 0) {
                if (!autoTriggered) {
                    _snackbarEvents.tryEmit("Semua data sudah tersinkronisasi.")
                }
                return@launch
            }
            _isSyncing.value = true
            delay(900L)
            val count = repository.syncPendingQueue()
            _isSyncing.value = false
            if (count > 0) {
                _snackbarEvents.tryEmit("Sinkronisasi selesai! $count data antrean kini tersinkron.")
            }
        }
    }

    // Attendance
    fun recordStudentAttendance(status: String, note: String = "") {
        val student = uiState.value.currentStudent ?: return
        val offline = uiState.value.isOffline
        viewModelScope.launch {
            repository.checkInAttendance(
                student = student,
                status = status,
                note = note.ifBlank { "Check-in mandiri (${Formatters.formatClock(System.currentTimeMillis())})" },
                verifiedByAdmin = false,
                isOffline = offline
            )
            val msg = if (offline) {
                "Absensi '$status' tersimpan lokal (Menunggu Sinkronisasi)."
            } else {
                "Absensi '$status' berhasil tercatat & tersinkron!"
            }
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun recordManualAttendance(
        student: StudentEntity,
        status: String,
        date: String,
        note: String
    ) {
        val offline = uiState.value.isOffline
        viewModelScope.launch {
            repository.checkInAttendance(
                student = student,
                status = status,
                date = date,
                note = note.ifBlank { "Diinput manual oleh Pembina" },
                verifiedByAdmin = true,
                isOffline = offline
            )
            _snackbarEvents.tryEmit("Presensi ${student.fullName} ($status) diperbarui.")
        }
    }

    fun toggleVerifyAttendance(item: AttendanceEntity) {
        viewModelScope.launch {
            repository.verifyAttendance(item)
            _snackbarEvents.tryEmit(
                if (!item.verifiedByAdmin) "Presensi ${item.studentName} diverifikasi."
                else "Verifikasi dibatalkan."
            )
        }
    }

    // Materials
    fun saveMaterial(item: MaterialEntity) {
        viewModelScope.launch {
            repository.saveMaterial(item)
            _snackbarEvents.tryEmit("Materi \"${item.title}\" berhasil disimpan.")
        }
    }

    fun toggleMaterialComplete(item: MaterialEntity) {
        viewModelScope.launch {
            repository.toggleMaterialComplete(item)
        }
    }

    fun deleteMaterial(item: MaterialEntity) {
        viewModelScope.launch {
            repository.deleteMaterial(item)
            _snackbarEvents.tryEmit("Materi \"${item.title}\" dihapus.")
        }
    }

    // Students
    fun saveStudent(student: StudentEntity) {
        val offline = uiState.value.isOffline
        viewModelScope.launch {
            repository.saveStudent(student, offline)
            _snackbarEvents.tryEmit("Data siswa ${student.fullName} tersimpan.")
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            _snackbarEvents.tryEmit("Data siswa ${student.fullName} dihapus.")
        }
    }

    // Activities
    fun saveActivity(item: ActivityEntity) {
        viewModelScope.launch {
            repository.saveActivity(item)
            _snackbarEvents.tryEmit("Kegiatan \"${item.title}\" disimpan.")
        }
    }

    fun toggleActivityDone(item: ActivityEntity) {
        viewModelScope.launch {
            repository.toggleActivityDone(item)
            _snackbarEvents.tryEmit(
                if (!item.isDone) "Kegiatan ditandai Selesai (biru)."
                else "Status kegiatan dibuka kembali."
            )
        }
    }

    fun deleteActivity(item: ActivityEntity) {
        viewModelScope.launch {
            repository.deleteActivity(item)
            _snackbarEvents.tryEmit("Kegiatan dihapus.")
        }
    }

    // Documentation & Resumable Chunked Upload Simulation
    fun startResumableUpload(
        activityTitle: String,
        mediaType: String,
        fileName: String,
        fileSizeBytes: Long,
        localUri: String,
        caption: String,
        onComplete: () -> Unit
    ) {
        val student = uiState.value.currentStudent ?: return
        if (_uploadProgress.value.isUploading) return
        val safeTotal = if (fileSizeBytes > 0L) fileSizeBytes else 2_400_000L
        val chunkSize = 5 * 1024 * 1024L // 5 MB resumable chunk
        val totalChunks = ((safeTotal + chunkSize - 1) / chunkSize).toInt().coerceIn(3, 12)
        val offline = uiState.value.isOffline

        viewModelScope.launch {
            _uploadProgress.value = UploadProgressState(
                isUploading = true,
                progress = 0.04f,
                uploadedBytes = 0L,
                totalBytes = safeTotal,
                currentChunk = 0,
                totalChunks = totalChunks,
                fileName = fileName,
                statusLabel = "Menyiapkan sesi resumable upload..."
            )
            delay(250L)
            for (chunk in 1..totalChunks) {
                val fraction = chunk.toFloat() / totalChunks.toFloat()
                val uploaded = (safeTotal * fraction).toLong()
                _uploadProgress.value = UploadProgressState(
                    isUploading = true,
                    progress = fraction,
                    uploadedBytes = uploaded,
                    totalBytes = safeTotal,
                    currentChunk = chunk,
                    totalChunks = totalChunks,
                    fileName = fileName,
                    statusLabel = if (offline) {
                        "Menyimpan chunk $chunk/$totalChunks ke antrean lokal..."
                    } else {
                        "Mengunggah chunk $chunk/$totalChunks (${(fraction * 100).toInt()}%)..."
                    }
                )
                delay(240L)
            }
            repository.addDocumentation(
                student = student,
                activityTitle = activityTitle,
                mediaType = mediaType,
                fileName = fileName,
                fileSizeBytes = safeTotal,
                localUri = localUri,
                caption = caption.trim(),
                isOffline = offline
            )
            _uploadProgress.value = UploadProgressState()
            _snackbarEvents.tryEmit(
                if (offline) {
                    "Upload disimpan offline (Menunggu Sinkronisasi)."
                } else {
                    "Dokumentasi $fileName berhasil dikirim ke Pembina!"
                }
            )
            onComplete()
        }
    }

    fun approveDocumentation(item: DocumentationEntity) {
        viewModelScope.launch {
            repository.approveDocumentation(item)
            _snackbarEvents.tryEmit(
                if (item.approvalStatus == ApprovalStatus.APPROVED) {
                    "Persetujuan dicabut."
                } else {
                    "Dokumentasi ${item.fileName} disetujui!"
                }
            )
        }
    }

    fun deleteDocumentation(item: DocumentationEntity) {
        viewModelScope.launch {
            repository.deleteDocumentation(item)
            _snackbarEvents.tryEmit("Dokumentasi dihapus.")
        }
    }

    fun resolveFileMeta(uri: Uri): Pair<String, Long> {
        var name = "dokumentasi_${System.currentTimeMillis()}"
        var size = 0L
        runCatching {
            getApplication<Application>().contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) name = cursor.getString(nameIdx)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to size
    }

    // Derived Helpers
    fun computeStudentMonthStats(student: StudentEntity): StudentAttendanceStats {
        val monthPrefix = Formatters.currentMonthPrefix()
        val monthRecords = uiState.value.attendances.filter {
            it.studentId == student.id && it.date.startsWith(monthPrefix)
        }
        val allDates = uiState.value.attendances
            .filter { it.date.startsWith(monthPrefix) }
            .map { it.date }
            .distinct()
            .size
            .coerceAtLeast(1)
        val hadir = monthRecords.count { it.status == AttendanceStatus.HADIR }
        val pct = ((hadir.toFloat() / allDates.toFloat()) * 100f).toInt().coerceIn(0, 100)
        return StudentAttendanceStats(student, hadir, allDates, pct)
    }

    fun computeTopStudents(limit: Int = 3): List<StudentAttendanceStats> {
        val allDates = uiState.value.attendances.map { it.date }.distinct().size.coerceAtLeast(1)
        return uiState.value.students.map { s ->
            val hadir = uiState.value.attendances.count {
                it.studentId == s.id && it.status == AttendanceStatus.HADIR
            }
            val pct = ((hadir.toFloat() / allDates.toFloat()) * 100f).toInt().coerceIn(0, 100)
            StudentAttendanceStats(s, hadir, allDates, pct)
        }.sortedWith(compareByDescending<StudentAttendanceStats> { it.hadirCount }.thenByDescending { it.percentage })
            .take(limit)
    }

    private data class BaseSnapshot(
        val students: List<StudentEntity>,
        val attendances: List<AttendanceEntity>,
        val materials: List<MaterialEntity>,
        val activities: List<ActivityEntity>,
        val documentations: List<DocumentationEntity>
    )

    private data class MetaSnapshot(
        val session: SavedSession,
        val logs: List<ActivityLogEntity>,
        val deviceOnline: Boolean,
        val isSyncing: Boolean,
        val isInitializing: Boolean
    )

    private data class NavSnapshot(
        val studentTab: StudentTab,
        val adminTab: AdminTab,
        val loginError: String?,
        val uploadProgress: UploadProgressState
    )
}
