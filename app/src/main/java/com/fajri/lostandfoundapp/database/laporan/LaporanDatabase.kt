package com.fajri.lostandfoundapp.database.laporan

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LaporanEntity::class],
    version = 6, // ⬅️ DARI 3/4/5 → JADI 6!
    exportSchema = false
)
abstract class LaporanDatabase : RoomDatabase() {

    abstract fun laporanDao(): LaporanDao

    companion object {
        @Volatile
        private var INSTANCE: LaporanDatabase? = null

        fun getInstance(context: Context): LaporanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LaporanDatabase::class.java,
                    "laporan_database"
                )
                    .fallbackToDestructiveMigration() // ⬅️ INI WAJIB!
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}