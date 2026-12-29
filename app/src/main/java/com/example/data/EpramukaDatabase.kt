package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentEntity::class,
        AttendanceEntity::class,
        MaterialEntity::class,
        ActivityEntity::class,
        DocumentationEntity::class,
        ActivityLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EpramukaDatabase : RoomDatabase() {
    abstract fun dao(): EpramukaDao

    companion object {
        @Volatile
        private var INSTANCE: EpramukaDatabase? = null

        fun getInstance(context: Context): EpramukaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EpramukaDatabase::class.java,
                    "epramuka_cikadu.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
