package com.notes.local.feature.settings

/**
 * 设置页 UI 状态
 */
data class SettingsUiState(
    val isExporting: Boolean = false,
    val isImporting: Boolean = false,
    val isClearing: Boolean = false,
    val exportSuccess: Boolean = false,
    val importSuccess: Boolean = false,
    val clearSuccess: Boolean = false,
    val errorMessage: String? = null,
    val showClearConfirm: Boolean = false,
    val exportFilePath: String? = null
)
