package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AdhkarEntity::class], version = 1, exportSchema = false)
abstract class AdhkarDatabase : RoomDatabase() {
    abstract fun adhkarDao(): AdhkarDao

    companion object {
        @Volatile
        private var INSTANCE: AdhkarDatabase? = null

        fun getInstance(context: Context): AdhkarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AdhkarDatabase::class.java,
                    "daily_adhkar.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
