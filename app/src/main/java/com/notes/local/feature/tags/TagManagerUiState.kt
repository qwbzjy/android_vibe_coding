package com.notes.local.feature.tags

import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.model.TagModel

/**
 * 标签管理页 UI 状态
 */
data class TagManagerUiState(
    val tags: List<TagModel> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val showDeleteConfirm: Boolean = false,
    val tagToDelete: TagModel? = null,
    val notesByTag: Map<String, List<NoteModel>> = emptyMap()
)
