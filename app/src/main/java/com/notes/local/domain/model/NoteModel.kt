package com.notes.local.domain.model

/**
 * 笔记 UI 展示模型
 */
data class NoteModel(
    val id: Long,
    val content: String,
    val createTime: Long,
    val updateTime: Long,
    val tagList: List<String> = emptyList(),
    val imagePathList: List<String> = emptyList(),
    val isReviewed: Boolean = false
)
