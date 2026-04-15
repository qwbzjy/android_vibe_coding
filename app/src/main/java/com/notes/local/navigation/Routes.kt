package com.notes.local.navigation

/**
 * 导航路由常量
 */
object Routes {
    const val HOME = "home"
    const val EDITOR = "editor"
    const val DETAIL = "detail"
    const val TAGS = "tags"
    const val REVIEW = "review"
    const val SETTINGS = "settings"
    
    const val EDITOR_DEFAULT_NOTE_ID = 0L
    
    /**
     * 带参数的路由
     */
    fun editorWithNoteId(noteId: Long): String {
        return "editor/$noteId"
    }
    
    fun detailWithNoteId(noteId: Long): String {
        return "detail/$noteId"
    }
}
