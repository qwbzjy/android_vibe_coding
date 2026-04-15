package com.notes.local.feature.detail

import com.notes.local.domain.model.NoteModel

/**
 * 详情页 UI 状态
 */
data class DetailUiState(
    val note: NoteModel? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleted: Boolean = false,
    val showDeleteConfirm: Boolean = false
)
