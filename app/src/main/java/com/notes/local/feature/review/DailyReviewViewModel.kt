package com.notes.local.feature.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.usecase.GetDailyReviewNotesUseCase
import com.notes.local.domain.usecase.MarkNoteAsReviewedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 每日回顾页 ViewModel
 */
class DailyReviewViewModel(
    private val getDailyReviewNotesUseCase: GetDailyReviewNotesUseCase,
    private val markNoteAsReviewedUseCase: MarkNoteAsReviewedUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DailyReviewUiState())
    val uiState: StateFlow<DailyReviewUiState> = _uiState.asStateFlow()
    
    init {
        loadReviewNotes()
    }
    
    /**
     * 加载回顾笔记
     */
    private fun loadReviewNotes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val notes = getDailyReviewNotesUseCase(3)
                _uiState.update {
                    it.copy(
                        notes = notes,
                        isLoading = false,
                        currentIndex = if (notes.isNotEmpty()) 0 else -1
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "加载失败：${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * 标记为已读
     */
    fun markAsReviewed(noteId: Long) {
        viewModelScope.launch {
            try {
                markNoteAsReviewedUseCase(noteId)
                
                // 从列表中移除
                val currentNotes = _uiState.value.notes
                val updatedNotes = currentNotes.map { note ->
                    if (note.id == noteId) note.copy(isReviewed = true) else note
                }
                
                // 更新索引
                val newIndex = if (updatedNotes.isEmpty()) {
                    -1
                } else {
                    _uiState.value.currentIndex.coerceAtMost(updatedNotes.size - 1)
                }
                
                _uiState.update {
                    it.copy(
                        notes = updatedNotes,
                        currentIndex = newIndex,
                        isReviewComplete = updatedNotes.all { n -> n.isReviewed }
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "操作失败：${e.message}")
                }
            }
        }
    }
    
    /**
     * 一键标记所有笔记为已读
     */
    fun markAllAsReviewed() {
        viewModelScope.launch {
            try {
                val currentNotes = _uiState.value.notes
                val unreviewedNotes = currentNotes.filter { !it.isReviewed }
                
                // 批量标记
                unreviewedNotes.forEach { note ->
                    markNoteAsReviewedUseCase(note.id)
                }
                
                // 更新状态
                val updatedNotes = currentNotes.map { note ->
                    note.copy(isReviewed = true)
                }
                
                _uiState.update {
                    it.copy(
                        notes = updatedNotes,
                        isReviewComplete = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "操作失败：${e.message}")
                }
            }
        }
    }
    
    /**
     * 清除错误状态
     */
    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
