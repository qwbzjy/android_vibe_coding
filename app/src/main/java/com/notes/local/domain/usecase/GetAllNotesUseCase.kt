package com.notes.local.domain.usecase

import com.notes.local.data.repository.NoteRepository
import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.mapper.toModel
import com.notes.local.domain.mapper.toModelList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 获取所有笔记
 */
class GetAllNotesUseCase(private val repository: NoteRepository) {
    operator fun invoke(): Flow<List<NoteModel>> {
        return repository.getAllNotes().map { entities ->
            entities.toModelList()
        }
    }
}
