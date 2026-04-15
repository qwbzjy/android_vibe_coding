package com.notes.local.feature.review

import com.notes.local.domain.model.NoteModel

/**
 * 每日回顾页 UI 状态
 */
data class DailyReviewUiState(
    val notes: List<NoteModel> = emptyList(),
    val currentIndex: Int = 0,
    val isLoading: Boolean = true,
    val isReviewComplete: Boolean = false,
    val errorMessage: String? = null
) {
    val currentNote: NoteModel?
        get() = if (currentIndex >= 0 && currentIndex < notes.size) notes[currentIndex] else null
    
    val progress: String
        get() = "${currentIndex + 1}/${notes.size}"
    
    val hasMoreNotes: Boolean
        get() = currentIndex < notes.size - 1
}
