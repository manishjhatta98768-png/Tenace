package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DoubtSessionEntity::class,
        DoubtMessageEntity::class,
        PracticeAttemptEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TenAceDatabase : RoomDatabase() {
    abstract fun tenAceDao(): TenAceDao

    companion object {
        @Volatile
        private var INSTANCE: TenAceDatabase? = null

        fun getInstance(context: Context): TenAceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TenAceDatabase::class.java,
                    "tenace_study_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
