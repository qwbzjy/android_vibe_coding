package com.notes.local.feature.editor

import com.notes.local.domain.model.NoteModel

/**
 * 编辑页 UI 状态
 */
data class EditorUiState(
    val noteId: Long = 0L,
    val content: String = "",
    val originalTags: List<String> = emptyList(),  // 原始标签列表
    val imagePaths: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
    val showImageLimitWarning: Boolean = false
) {
    val canSave: Boolean
        get() = content.trim().isNotBlank() && !isSaving

    val hasImages: Boolean
        get() = imagePaths.isNotEmpty()

    val canAddMoreImages: Boolean
        get() = imagePaths.size < 9
}
