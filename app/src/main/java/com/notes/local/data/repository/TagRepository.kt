package com.notes.local.data.repository

import com.notes.local.core.database.entity.TagEntity
import kotlinx.coroutines.flow.Flow

/**
 * 标签数据仓库接口
 */
interface TagRepository {
    fun getAllTags(): Flow<List<TagEntity>>
    suspend fun getTagByName(name: String): TagEntity?
    suspend fun deleteTag(tag: TagEntity)
    suspend fun deleteAllTags()
}
