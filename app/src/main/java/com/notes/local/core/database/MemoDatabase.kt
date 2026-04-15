package com.notes.local.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.notes.local.core.database.converter.Converters
import com.notes.local.core.database.dao.NoteDao
import com.notes.local.core.database.dao.TagDao
import com.notes.local.core.database.entity.NoteEntity
import com.notes.local.core.database.entity.TagEntity

/**
 * Room 数据库
 */
@Database(
    entities = [NoteEntity::class, TagEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class MemoDatabase : RoomDatabase() {
    
    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao
    
    companion object {
        private const val DATABASE_NAME = "memo_database"
        
        @Volatile
        private var INSTANCE: MemoDatabase? = null
        
        fun getInstance(context: Context): MemoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MemoDatabase::class.java,
                    DATABASE_NAME
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
