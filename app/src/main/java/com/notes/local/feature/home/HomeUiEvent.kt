package com.notes.local.feature.home

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * 首页 UI 事件
 */
sealed class HomeUiEvent {
    data class OnInputTextChanged(val textFieldValue: TextFieldValue) : HomeUiEvent()
    object OnSaveNote : HomeUiEvent()
    data class OnNoteClick(val noteId: Long) : HomeUiEvent()
    data class OnDeleteNote(val noteId: Long) : HomeUiEvent()
    object OnNavigateToTags : HomeUiEvent()
    object OnNavigateToReview : HomeUiEvent()
    object OnNavigateToSettings : HomeUiEvent()
    object OnToggleQuickInput : HomeUiEvent()
    data class OnImageSelected(val imagePath: String) : HomeUiEvent()
    data class OnImageRemoved(val imagePath: String) : HomeUiEvent()
    object OnAddImage : HomeUiEvent()
    object DismissImageLimitWarning : HomeUiEvent()

    // 标签选择相关
    object OnTagSelectorToggle : HomeUiEvent()
    data class OnTagSelected(val tagName: String) : HomeUiEvent()
    object OnDismissTagSelector : HomeUiEvent()
}
