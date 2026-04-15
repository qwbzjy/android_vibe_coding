package com.notes.local.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 笔记实体类
 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String = "",
    val createTime: Long = System.currentTimeMillis(),
    val updateTime: Long = System.currentTimeMillis(),
    val tagList: List<String> = emptyList(),
    val imagePathList: List<String> = emptyList(),
    val isReviewed: Boolean = false
)
