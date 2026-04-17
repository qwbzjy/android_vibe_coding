package com.notes.local.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.local.core.common.FileUtils
import com.notes.local.core.common.TagUtils
import com.notes.local.domain.usecase.DeleteNoteUseCase
import com.notes.local.domain.usecase.GetAllNotesUseCase
import com.notes.local.domain.usecase.GetAllTagsUseCase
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
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val getAllTagsUseCase: GetAllTagsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
        loadTags()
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
     * 加载所有标签
     */
    private fun loadTags() {
        viewModelScope.launch {
            getAllTagsUseCase().collect { tags ->
                _uiState.update { it.copy(availableTags = tags) }
            }
        }
    }

    /**
     * 处理 UI 事件
     */
    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnInputTextChanged -> {
                _uiState.update {
                    it.copy(
                        inputText = event.textFieldValue.text,
                        inputTextCursorPosition = event.textFieldValue.selection.end
                    )
                }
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
            // 标签选择相关
            is HomeUiEvent.OnTagSelectorToggle -> {
                _uiState.update { it.copy(showTagSelector = !it.showTagSelector) }
            }
            is HomeUiEvent.OnTagSelected -> {
                insertTagAtCursor(event.tagName)
            }
            is HomeUiEvent.OnDismissTagSelector -> {
                _uiState.update { it.copy(showTagSelector = false) }
            }
            else -> {
                // 导航事件由 UI 层处理
            }
        }
    }
    
    /**
     * 在输入框中插入标签
     */
    private fun insertTagAtCursor(tagName: String) {
        val currentText = _uiState.value.inputText

        // 找到最后一个 # 的位置
        val lastHashIndex = currentText.lastIndexOf('#')

        val newText: String
        val newCursorPos: Int

        if (lastHashIndex >= 0) {
            // 删除 # 及其后面的内容（如果有部分输入的标签名），然后插入完整标签
            val beforeHash = currentText.substring(0, lastHashIndex)
            newText = "$beforeHash#$tagName "
            newCursorPos = newText.length
        } else {
            // 没有找到 #，在末尾添加标签
            newText = "$currentText #$tagName "
            newCursorPos = newText.length
        }

        _uiState.update {
            it.copy(
                inputText = newText,
                inputTextCursorPosition = newCursorPos,
                showTagSelector = false
            )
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
                // 保存成功后重新加载标签（确保新创建的标签立即可见）
                loadTags()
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
