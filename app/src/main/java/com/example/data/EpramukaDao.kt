package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EpramukaDao {

    // Students
    @Query("SELECT * FROM students ORDER BY fullName ASC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun countStudents(): Int

    @Query("SELECT * FROM students WHERE LOWER(TRIM(fullName)) = LOWER(TRIM(:name)) AND birthDate = :birthDate LIMIT 1")
    suspend fun findStudentLogin(name: String, birthDate: String): StudentEntity?

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    suspend fun getStudentById(id: Long): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<StudentEntity>)

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    // Attendance
    @Query("SELECT * FROM attendance ORDER BY timestamp DESC")
    fun observeAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId AND date = :date LIMIT 1")
    suspend fun getAttendanceForStudentOnDate(studentId: Long, date: String): AttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(item: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendances(items: List<AttendanceEntity>)

    @Update
    suspend fun updateAttendance(item: AttendanceEntity)

    @Query("UPDATE attendance SET syncStatus = :syncedStatus WHERE syncStatus = :pendingStatus")
    suspend fun markAllAttendanceSynced(
        syncedStatus: String = SyncStatus.SYNCED,
        pendingStatus: String = SyncStatus.PENDING
    ): Int

    // Materials
    @Query("SELECT * FROM materials ORDER BY createdAt DESC")
    fun observeMaterials(): Flow<List<MaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(item: MaterialEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterials(items: List<MaterialEntity>)

    @Update
    suspend fun updateMaterial(item: MaterialEntity)

    @Delete
    suspend fun deleteMaterial(item: MaterialEntity)

    // Activities
    @Query("SELECT * FROM activities ORDER BY date ASC")
    fun observeActivities(): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(item: ActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(items: List<ActivityEntity>)

    @Update
    suspend fun updateActivity(item: ActivityEntity)

    @Delete
    suspend fun deleteActivity(item: ActivityEntity)

    // Documentation uploads
    @Query("SELECT * FROM documentations ORDER BY timestamp DESC")
    fun observeDocumentations(): Flow<List<DocumentationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocumentation(item: DocumentationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocumentations(items: List<DocumentationEntity>)

    @Update
    suspend fun updateDocumentation(item: DocumentationEntity)

    @Delete
    suspend fun deleteDocumentation(item: DocumentationEntity)

    @Query("UPDATE documentations SET syncStatus = :syncedStatus WHERE syncStatus = :pendingStatus")
    suspend fun markAllDocumentationsSynced(
        syncedStatus: String = SyncStatus.SYNCED,
        pendingStatus: String = SyncStatus.PENDING
    ): Int

    // Activity logs
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun observeLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(item: ActivityLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(items: List<ActivityLogEntity>)

    @Query("UPDATE activity_logs SET syncStatus = :syncedStatus WHERE syncStatus = :pendingStatus")
    suspend fun markAllLogsSynced(
        syncedStatus: String = SyncStatus.SYNCED,
        pendingStatus: String = SyncStatus.PENDING
    ): Int
}
