package com.notes.local.feature.home

import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.model.TagModel

/**
 * 首页 UI 状态
 */
data class HomeUiState(
    val notes: List<NoteModel> = emptyList(),
    val isLoading: Boolean = false,
    val inputText: String = "",
    val imagePaths: List<String> = emptyList(),
    val isQuickInputExpanded: Boolean = false,
    val showImageLimitWarning: Boolean = false,
    // 标签选择相关
    val availableTags: List<TagModel> = emptyList(),
    val showTagSelector: Boolean = false,
    val tagSearchText: String = ""
) {
    val canSave: Boolean
        get() = inputText.trim().isNotBlank()

    val canAddMoreImages: Boolean
        get() = imagePaths.size < 6
    
    // 过滤后的标签列表
    val filteredTags: List<TagModel>
        get() {
            if (tagSearchText.isBlank()) return availableTags
            return availableTags.filter { 
                it.name.contains(tagSearchText, ignoreCase = true) 
            }
        }
}
