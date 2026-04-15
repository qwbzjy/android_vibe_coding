package com.notes.local.domain.model

/**
 * 标签 UI 展示模型
 */
data class TagModel(
    val name: String,
    val noteCount: Int,
    val createTime: Long
)
