package com.notes.local.core.database.dao

import androidx.room.*
import com.notes.local.core.database.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

/**
 * 笔记数据访问对象
 */
@Dao
interface NoteDao {
    
    @Query("SELECT * FROM notes ORDER BY updateTime DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>
    
    @Query("SELECT * FROM notes ORDER BY updateTime DESC")
    suspend fun getAllNotesSync(): List<NoteEntity>
    
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteEntity?
    
    @Query("SELECT * FROM notes WHERE isReviewed = 0 ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomUnreviewedNotes(limit: Int = 3): List<NoteEntity>
    
    @Query("SELECT * FROM notes WHERE tagList LIKE '%' || :tag || '%' ORDER BY updateTime DESC")
    fun getNotesByTag(tag: String): Flow<List<NoteEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long
    
    @Update
    suspend fun updateNote(note: NoteEntity)
    
    @Delete
    suspend fun deleteNote(note: NoteEntity)
    
    @Query("DELETE FROM notes")
    suspend fun deleteAllNotes()
    
    @Query("UPDATE notes SET isReviewed = 1 WHERE id = :id")
    suspend fun markAsReviewed(id: Long)
    
    @Query("SELECT COUNT(*) FROM notes")
    fun getNoteCount(): Flow<Int>
}
