package com.notes.local.domain.usecase

import com.notes.local.data.repository.NoteRepository
import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.mapper.toModel

/**
 * 获取笔记详情
 */
class GetNoteByIdUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(id: Long): NoteModel? {
        return repository.getNoteById(id)?.toModel()
    }
}

/**
 * 保存笔记（新增或更新）
 */
class SaveNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(noteId: Long, content: String, imagePaths: List<String>): Long {
        return if (noteId == 0L) {
            // 新增模式
            repository.insertNote(content, imagePaths)
        } else {
            // 编辑模式
            val existingNote = repository.getNoteById(noteId)
            if (existingNote != null) {
                val tags = com.notes.local.core.common.TagUtils.extractTags(content)
                val pureContent = com.notes.local.core.common.TagUtils.removeTags(content)
                
                val updatedNote = existingNote.copy(
                    content = pureContent,
                    tagList = tags,
                    imagePathList = imagePaths
                )
                repository.updateNote(updatedNote)
                noteId
            } else {
                throw IllegalArgumentException("笔记不存在: $noteId")
            }
        }
    }
}

/**
 * 删除笔记
 */
class DeleteNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(note: NoteModel) {
        repository.deleteNote(
            com.notes.local.core.database.entity.NoteEntity(
                id = note.id,
                content = note.content,
                createTime = note.createTime,
                updateTime = note.updateTime,
                tagList = note.tagList,
                imagePathList = note.imagePathList,
                isReviewed = note.isReviewed
            )
        )
    }
}

/**
 * 获取每日回顾笔记
 */
class GetDailyReviewNotesUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(limit: Int = 3): List<NoteModel> {
        return repository.getRandomUnreviewedNotes(limit).map { it.toModel() }
    }
}

/**
 * 标记笔记为已读
 */
class MarkNoteAsReviewedUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(id: Long) {
        repository.markAsReviewed(id)
    }
}

/**
 * 清空所有数据
 */
class ClearAllDataUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke() {
        repository.deleteAllNotes()
    }
}
