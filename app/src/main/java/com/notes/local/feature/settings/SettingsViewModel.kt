package com.notes.local.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.local.core.datastore.SettingsDataStore
import com.notes.local.domain.usecase.ClearAllDataUseCase
import com.notes.local.domain.usecase.ExportNotesUseCase
import com.notes.local.domain.usecase.ImportNotesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 设置页 ViewModel
 */
class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore,
    private val exportNotesUseCase: ExportNotesUseCase,
    private val importNotesUseCase: ImportNotesUseCase,
    private val clearAllDataUseCase: ClearAllDataUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    /**
     * 导出笔记
     */
    fun exportNotes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            try {
                val result = exportNotesUseCase.export()
                result.onSuccess { filePath ->
                    settingsDataStore.updateLastExportTime(System.currentTimeMillis())
                    _uiState.update { 
                        it.copy(
                            isExporting = false,
                            exportSuccess = true,
                            exportFilePath = filePath
                        ) 
                    }
                }.onFailure { e ->
                    _uiState.update { 
                        it.copy(
                            isExporting = false,
                            errorMessage = "导出失败：${e.message}"
                        ) 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isExporting = false,
                        errorMessage = "导出失败：${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * 导入笔记
     */
    fun importNotes(zipFilePath: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true) }
            try {
                val result = importNotesUseCase.import(zipFilePath)
                result.onSuccess {
                    _uiState.update { 
                        it.copy(
                            isImporting = false,
                            importSuccess = true
                        ) 
                    }
                }.onFailure { e ->
                    _uiState.update { 
                        it.copy(
                            isImporting = false,
                            errorMessage = "导入失败：${e.message}"
                        ) 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isImporting = false,
                        errorMessage = "导入失败：${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * 清空数据
     */
    fun clearAllData() {
        // 立即关闭确认对话框
        _uiState.update { it.copy(showClearConfirm = false) }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isClearing = true) }
            try {
                clearAllDataUseCase()
                _uiState.update {
                    it.copy(
                        isClearing = false,
                        clearSuccess = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isClearing = false,
                        errorMessage = "清空失败：${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * 显示清空确认对话框
     */
    fun showClearConfirm() {
        _uiState.update { it.copy(showClearConfirm = true) }
    }
    
    /**
     * 隐藏清空确认对话框
     */
    fun hideClearConfirm() {
        _uiState.update { it.copy(showClearConfirm = false) }
    }
    
    /**
     * 清除状态
     */
    fun dismissMessages() {
        _uiState.update { 
            it.copy(
                exportSuccess = false,
                importSuccess = false,
                clearSuccess = false,
                errorMessage = null,
                showClearConfirm = false
            ) 
        }
    }
}
