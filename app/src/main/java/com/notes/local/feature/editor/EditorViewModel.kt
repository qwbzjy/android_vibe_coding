package com.notes.local.feature.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.usecase.DeleteNoteUseCase
import com.notes.local.domain.usecase.GetNoteByIdUseCase
import com.notes.local.domain.usecase.SaveNoteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 笔记编辑页 ViewModel
 */
class EditorViewModel(
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val saveNoteUseCase: SaveNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()
    
    /**
     * 加载笔记内容（编辑模式）
     */
    fun loadNote(noteId: Long) {
        if (noteId == 0L) {
            _uiState.update { it.copy(noteId = 0L) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val note = getNoteByIdUseCase(noteId)
                if (note != null) {
                    _uiState.update {
                        it.copy(
                            noteId = note.id,
                            content = note.content,
                            originalTags = note.tagList,  // 保存原始标签
                            imagePaths = note.imagePathList,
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
     * 处理 UI 事件
     */
    fun onEvent(event: EditorUiEvent) {
        when (event) {
            is EditorUiEvent.OnContentChanged -> {
                _uiState.update { it.copy(content = event.content) }
            }
            is EditorUiEvent.OnSaveNote -> {
                saveNote()
            }
            is EditorUiEvent.OnImageSelected -> {
                addImage(event.imagePath)
            }
            is EditorUiEvent.OnImageRemoved -> {
                removeImage(event.imagePath)
            }
            is EditorUiEvent.OnAddImage -> {
                // 由 UI 层处理图片选择
            }
            is EditorUiEvent.DismissImageLimitWarning -> {
                _uiState.update { it.copy(showImageLimitWarning = false) }
            }
            is EditorUiEvent.DismissSaveSuccess -> {
                _uiState.update { it.copy(saveSuccess = false) }
            }
            is EditorUiEvent.DismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
        }
    }
    
    /**
     * 保存笔记
     */
    private fun saveNote() {
        val content = _uiState.value.content.trim()
        if (content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "内容不能为空") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                // 从当前内容中提取标签（包括用户新添加的标签）
                val currentTags = com.notes.local.core.common.TagUtils.extractTags(content)
                // 合并原始标签和当前标签，去重
                val allTags = (_uiState.value.originalTags + currentTags).distinct()
                
                val noteId = saveNoteUseCase(_uiState.value.noteId, content, _uiState.value.imagePaths, allTags)
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveSuccess = true,
                        noteId = if (it.noteId == 0L) noteId else it.noteId
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "保存失败：${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * 添加图片
     */
    private fun addImage(imagePath: String) {
        val currentState = _uiState.value
        if (currentState.imagePaths.size >= 9) {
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
        _uiState.update { 
            it.copy(imagePaths = it.imagePaths - imagePath) 
        }
    }
}
