package com.notes.local.domain.usecase

import com.notes.local.data.repository.TagRepository
import com.notes.local.domain.model.TagModel
import com.notes.local.domain.mapper.toModel
import com.notes.local.domain.mapper.toModelList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 获取所有标签
 */
class GetAllTagsUseCase(private val repository: TagRepository) {
    operator fun invoke(): Flow<List<TagModel>> {
        return repository.getAllTags().map { entities ->
            entities.toModelList()
        }
    }
}

/**
 * 删除标签
 */
class DeleteTagUseCase(private val repository: TagRepository) {
    suspend operator fun invoke(tag: TagModel) {
        repository.deleteTag(
            com.notes.local.core.database.entity.TagEntity(
                name = tag.name,
                noteCount = tag.noteCount,
                createTime = tag.createTime
            )
        )
    }
}
