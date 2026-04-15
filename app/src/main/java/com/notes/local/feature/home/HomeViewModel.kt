package com.notes.local.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.local.core.common.FileUtils
import com.notes.local.domain.usecase.DeleteNoteUseCase
import com.notes.local.domain.usecase.GetAllNotesUseCase
import com.notes.local.domain.usecase.SaveNoteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 首页 ViewModel
 */
class HomeViewModel(
    private val getAllNotesUseCase: GetAllNotesUseCase,
    private val saveNoteUseCase: SaveNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    /**
     * 加载笔记列表
     */
    private fun loadNotes() {
        viewModelScope.launch {
            getAllNotesUseCase().collect { notes ->
                _uiState.update { it.copy(notes = notes, isLoading = false) }
            }
        }
    }

    /**
     * 处理 UI 事件
     */
    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnInputTextChanged -> {
                _uiState.update { it.copy(inputText = event.text) }
            }
            is HomeUiEvent.OnSaveNote -> {
                saveNote()
            }
            is HomeUiEvent.OnNoteClick -> {
                // 由 UI 层处理导航
            }
            is HomeUiEvent.OnDeleteNote -> {
                deleteNote(event.noteId)
            }
            is HomeUiEvent.OnToggleQuickInput -> {
                _uiState.update { it.copy(isQuickInputExpanded = !it.isQuickInputExpanded) }
            }
            is HomeUiEvent.OnImageSelected -> {
                addImage(event.imagePath)
            }
            is HomeUiEvent.OnImageRemoved -> {
                removeImage(event.imagePath)
            }
            is HomeUiEvent.DismissImageLimitWarning -> {
                _uiState.update { it.copy(showImageLimitWarning = false) }
            }
            else -> {
                // 导航事件由 UI 层处理
            }
        }
    }

    /**
     * 保存笔记
     */
    private fun saveNote() {
        val content = _uiState.value.inputText.trim()
        if (content.isBlank()) {
            return
        }

        viewModelScope.launch {
            try {
                saveNoteUseCase(0L, content, _uiState.value.imagePaths)
                // 清除输入和图片（但不删除文件，因为图片已保存到数据库）
                _uiState.update {
                    it.copy(
                        inputText = "",
                        imagePaths = emptyList()
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 删除笔记
     */
    private fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            try {
                val note = _uiState.value.notes.find { it.id == noteId }
                note?.let { deleteNoteUseCase(it) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 添加图片
     */
    private fun addImage(imagePath: String) {
        val currentState = _uiState.value
        if (currentState.imagePaths.size >= 6) {
            _uiState.update { it.copy(showImageLimitWarning = true) }
            return
        }
        
        if (!currentState.imagePaths.contains(imagePath)) {
            _uiState.update { 
                it.copy(imagePaths = it.imagePaths + imagePath) 
            }
        }
    }

    /**
     * 移除图片
     */
    private fun removeImage(imagePath: String) {
        FileUtils.deleteImageFile(imagePath)
        _uiState.update { 
            it.copy(imagePaths = it.imagePaths - imagePath) 
        }
    }
}
