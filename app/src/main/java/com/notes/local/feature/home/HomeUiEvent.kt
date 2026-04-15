package com.notes.local.feature.home

/**
 * 首页 UI 事件
 */
sealed class HomeUiEvent {
    data class OnInputTextChanged(val text: String) : HomeUiEvent()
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
}
