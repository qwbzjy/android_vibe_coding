package com.notes.local.feature.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.local.core.database.dao.NoteDao
import com.notes.local.domain.model.TagModel
import com.notes.local.domain.usecase.DeleteTagUseCase
import com.notes.local.domain.usecase.GetAllTagsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 标签管理页 ViewModel
 */
class TagManagerViewModel(
    private val getAllTagsUseCase: GetAllTagsUseCase,
    private val deleteTagUseCase: DeleteTagUseCase,
    private val noteDao: NoteDao
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TagManagerUiState())
    val uiState: StateFlow<TagManagerUiState> = _uiState.asStateFlow()
    
    init {
        loadTags()
    }
    
    /**
     * 加载标签列表
     */
    private fun loadTags() {
        viewModelScope.launch {
            getAllTagsUseCase().collect { tags ->
                _uiState.update { 
                    it.copy(
                        tags = tags,
                        isLoading = false
                    ) 
                }
            }
        }
    }
    
    /**
     * 加载标签下的笔记
     */
    fun loadNotesByTag(tagName: String) {
        viewModelScope.launch {
            try {
                noteDao.getNotesByTag(tagName).collect { notes ->
                    val currentNotesByTag = _uiState.value.notesByTag.toMutableMap()
                    currentNotesByTag[tagName] = notes.map { entity ->
                        com.notes.local.domain.model.NoteModel(
                            id = entity.id,
                            content = entity.content,
                            createTime = entity.createTime,
                            updateTime = entity.updateTime,
                            tagList = entity.tagList,
                            imagePathList = entity.imagePathList,
                            isReviewed = entity.isReviewed
                        )
                    }
                    _uiState.update {
                        it.copy(notesByTag = currentNotesByTag)
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "加载笔记失败：${e.message}")
                }
            }
        }
    }
    
    /**
     * 删除标签
     */
    fun deleteTag(tag: TagModel) {
        viewModelScope.launch {
            try {
                deleteTagUseCase(tag)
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
