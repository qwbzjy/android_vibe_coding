package com.notes.local.data.repository

import com.notes.local.core.database.dao.TagDao
import com.notes.local.core.database.entity.TagEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 标签数据仓库实现
 */
class TagRepositoryImpl(
    private val tagDao: TagDao
) : TagRepository {
    
    override fun getAllTags(): Flow<List<TagEntity>> {
        return tagDao.getAllTags()
    }
    
    override suspend fun getTagByName(name: String): TagEntity? {
        return withContext(Dispatchers.IO) {
            tagDao.getTagByName(name)
        }
    }
    
    override suspend fun deleteTag(tag: TagEntity) {
        withContext(Dispatchers.IO) {
            tagDao.deleteTag(tag)
        }
    }
    
    override suspend fun deleteAllTags() {
        withContext(Dispatchers.IO) {
            tagDao.deleteAllTags()
        }
    }
}
