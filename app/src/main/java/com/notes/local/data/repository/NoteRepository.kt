package com.notes.local.data.repository

import com.notes.local.core.database.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

/**
 * 笔记数据仓库接口
 */
interface NoteRepository {
    fun getAllNotes(): Flow<List<NoteEntity>>
    suspend fun getAllNotesSync(): List<NoteEntity>
    suspend fun getNoteById(id: Long): NoteEntity?
    suspend fun getRandomUnreviewedNotes(limit: Int = 3): List<NoteEntity>
    fun getNotesByTag(tag: String): Flow<List<NoteEntity>>
    suspend fun insertNote(content: String, imagePaths: List<String>): Long
    suspend fun insertNoteWithTags(note: NoteEntity): Long
    suspend fun updateNote(note: NoteEntity)
    suspend fun deleteNote(note: NoteEntity)
    suspend fun deleteAllNotes()
    suspend fun markAsReviewed(id: Long)
    fun getNoteCount(): Flow<Int>
}
