package com.notes.local.data.repository

import com.notes.local.core.database.dao.NoteDao
import com.notes.local.core.database.dao.TagDao
import com.notes.local.core.database.entity.NoteEntity
import com.notes.local.core.database.entity.TagEntity
import com.notes.local.core.common.TagUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 笔记数据仓库实现
 */
class NoteRepositoryImpl(
    private val noteDao: NoteDao,
    private val tagDao: TagDao
) : NoteRepository {
    
    override fun getAllNotes(): Flow<List<NoteEntity>> {
        return noteDao.getAllNotes()
    }
    
    override suspend fun getAllNotesSync(): List<NoteEntity> {
        return withContext(Dispatchers.IO) {
            noteDao.getAllNotesSync()
        }
    }
    
    override suspend fun getNoteById(id: Long): NoteEntity? {
        return withContext(Dispatchers.IO) {
            noteDao.getNoteById(id)
        }
    }
    
    override suspend fun getRandomUnreviewedNotes(limit: Int): List<NoteEntity> {
        return withContext(Dispatchers.IO) {
            noteDao.getRandomUnreviewedNotes(limit)
        }
    }
    
    override fun getNotesByTag(tag: String): Flow<List<NoteEntity>> {
        return noteDao.getNotesByTag(tag)
    }
    
    override suspend fun insertNote(content: String, imagePaths: List<String>): Long {
        return withContext(Dispatchers.IO) {
            // 提取标签
            val tags = TagUtils.extractTags(content)
            val pureContent = TagUtils.removeTags(content)

            val note = NoteEntity(
                content = pureContent,
                tagList = tags,
                imagePathList = imagePaths,
                createTime = System.currentTimeMillis(),
                updateTime = System.currentTimeMillis()
            )

            val noteId = noteDao.insertNote(note)

            // 更新标签
            tags.forEach { tagName ->
                val existingTag = tagDao.getTagByName(tagName)
                if (existingTag != null) {
                    tagDao.updateTagNoteCount(tagName, existingTag.noteCount + 1)
                } else {
                    tagDao.insertTag(TagEntity(name = tagName, noteCount = 1))
                }
            }

            noteId
        }
    }

    override suspend fun insertNoteWithTags(note: NoteEntity): Long {
        return withContext(Dispatchers.IO) {
            val noteId = noteDao.insertNote(note.copy(
                createTime = if (note.createTime == 0L) System.currentTimeMillis() else note.createTime,
                updateTime = if (note.updateTime == 0L) System.currentTimeMillis() else note.updateTime
            ))

            // 更新标签计数
            note.tagList.forEach { tagName ->
                val existingTag = tagDao.getTagByName(tagName)
                if (existingTag != null) {
                    tagDao.updateTagNoteCount(tagName, existingTag.noteCount + 1)
                } else {
                    tagDao.insertTag(TagEntity(name = tagName, noteCount = 1))
                }
            }

            noteId
        }
    }
    
    override suspend fun updateNote(note: NoteEntity) {
        withContext(Dispatchers.IO) {
            noteDao.updateNote(note.copy(updateTime = System.currentTimeMillis()))
        }
    }
    
    override suspend fun deleteNote(note: NoteEntity) {
        withContext(Dispatchers.IO) {
            noteDao.deleteNote(note)
            // 更新标签计数
            note.tagList.forEach { tagName ->
                val tag = tagDao.getTagByName(tagName)
                if (tag != null && tag.noteCount > 1) {
                    tagDao.updateTagNoteCount(tagName, tag.noteCount - 1)
                }
            }
        }
    }
    
    override suspend fun deleteAllNotes() {
        withContext(Dispatchers.IO) {
            noteDao.deleteAllNotes()
            tagDao.deleteAllTags()
        }
    }
    
    override suspend fun markAsReviewed(id: Long) {
        withContext(Dispatchers.IO) {
            noteDao.markAsReviewed(id)
        }
    }
    
    override fun getNoteCount(): Flow<Int> {
        return noteDao.getNoteCount()
    }
}
