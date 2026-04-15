package com.notes.local.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 标签实体类
 */
@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey
    val name: String,
    val noteCount: Int = 0,
    val createTime: Long = System.currentTimeMillis()
)
