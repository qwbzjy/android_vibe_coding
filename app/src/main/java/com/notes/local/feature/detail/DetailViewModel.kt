package com.notes.local.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.usecase.DeleteNoteUseCase
import com.notes.local.domain.usecase.GetNoteByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 笔记详情页 ViewModel
 */
class DetailViewModel(
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()
    
    /**
     * 加载笔记详情
     */
    fun loadNote(noteId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val note = getNoteByIdUseCase(noteId)
                if (note != null) {
                    _uiState.update {
                        it.copy(
                            note = note,
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "笔记不存在"
                        )
                    }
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
     * 删除笔记
     */
    fun deleteNote() {
        viewModelScope.launch {
            val note = _uiState.value.note ?: return@launch
            try {
                deleteNoteUseCase(note)
                _uiState.update { it.copy(isDeleted = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "删除失败：${e.message}")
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
