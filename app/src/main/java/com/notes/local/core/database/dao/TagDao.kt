package com.notes.local.core.database.dao

import androidx.room.*
import com.notes.local.core.database.entity.TagEntity
import kotlinx.coroutines.flow.Flow

/**
 * 标签数据访问对象
 */
@Dao
interface TagDao {
    
    @Query("SELECT * FROM tags ORDER BY createTime DESC")
    fun getAllTags(): Flow<List<TagEntity>>
    
    @Query("SELECT * FROM tags WHERE name = :name")
    suspend fun getTagByName(name: String): TagEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: TagEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTags(tags: List<TagEntity>)
    
    @Delete
    suspend fun deleteTag(tag: TagEntity)
    
    @Query("DELETE FROM tags")
    suspend fun deleteAllTags()
    
    @Query("UPDATE tags SET noteCount = :count WHERE name = :name")
    suspend fun updateTagNoteCount(name: String, count: Int)
}
