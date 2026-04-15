package com.notes.local.feature.editor

/**
 * 编辑页 UI 事件
 */
sealed class EditorUiEvent {
    data class OnContentChanged(val content: String) : EditorUiEvent()
    object OnSaveNote : EditorUiEvent()
    data class OnImageSelected(val imagePath: String) : EditorUiEvent()
    data class OnImageRemoved(val imagePath: String) : EditorUiEvent()
    object OnAddImage : EditorUiEvent()
    object DismissImageLimitWarning : EditorUiEvent()
    object DismissSaveSuccess : EditorUiEvent()
    object DismissError : EditorUiEvent()
}
