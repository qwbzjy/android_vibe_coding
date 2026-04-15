package com.notes.local.feature.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.notes.local.core.designsystem.MemoColor
import com.notes.local.core.ui.LoadingIndicator
import org.koin.androidx.compose.koinViewModel
import java.io.File
import java.io.FileOutputStream

/**
 * 设置页
 */
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // 文件选择器（导入）
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // 将文件复制到缓存目录
            val cacheFile = File(context.cacheDir, "import_${System.currentTimeMillis()}.zip")
            context.contentResolver.openInputStream(it)?.use { inputStream ->
                FileOutputStream(cacheFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            viewModel.importNotes(cacheFile.absolutePath)
        }
    }
    
    // 文件保存器（导出）
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri: Uri? ->
        uri?.let { targetUri ->
            val sourceFile = uiState.exportFilePath?.let { File(it) }
            sourceFile?.let {
                context.contentResolver.openOutputStream(targetUri)?.use { outputStream ->
                    it.inputStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            SettingsTopBar(onNavigateBack = onNavigateBack)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MemoColor.Background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                // 数据管理
                item {
                    SettingsSection(title = "数据管理") {
                        SettingsItem(
                            icon = Icons.Default.Upload,
                            title = "导出笔记",
                            description = "将所有笔记和图片导出为 ZIP 备份文件",
                            onClick = { 
                                viewModel.exportNotes()
                            },
                            enabled = !uiState.isExporting
                        )
                        
                        Divider(color = MemoColor.Divider, thickness = 0.5.dp)
                        
                        SettingsItem(
                            icon = Icons.Default.Download,
                            title = "导入笔记",
                            description = "从备份 ZIP 文件恢复笔记和图片",
                            onClick = { 
                                importLauncher.launch("application/zip")
                            },
                            enabled = !uiState.isImporting
                        )
                        
                        Divider(color = MemoColor.Divider, thickness = 0.5.dp)
                        
                        SettingsItem(
                            icon = Icons.Default.DeleteSweep,
                            title = "清空所有数据",
                            description = "删除所有笔记、标签和图片",
                            onClick = { viewModel.showClearConfirm() },
                            enabled = !uiState.isClearing,
                            tint = MemoColor.Error
                        )
                    }
                }
                
                // 关于
                item {
                    SettingsSection(title = "关于") {
                        SettingsItem(
                            icon = Icons.Default.Info,
                            title = "版本",
                            description = "1.0.0",
                            onClick = { }
                        )
                    }
                }
            }
            
            // 加载中
            if (uiState.isExporting || uiState.isImporting || uiState.isClearing) {
                LoadingIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MemoColor.Overlay.copy(0.5f))
                )
            }
            
            // 成功提示
            when {
                uiState.exportSuccess -> {
                    LaunchedEffect(Unit) {
                        // 触发系统保存对话框
                        uiState.exportFilePath?.let { 
                            val file = File(it)
                            exportLauncher.launch("${file.name}")
                        }
                    }
                    
                    Snackbar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                        containerColor = MemoColor.Success,
                        contentColor = MemoColor.OnPrimary
                    ) {
                        Text("导出成功，请选择保存位置")
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(3000)
                        viewModel.dismissMessages()
                    }
                }
                uiState.importSuccess -> {
                    Snackbar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                        containerColor = MemoColor.Success,
                        contentColor = MemoColor.OnPrimary
                    ) {
                        Text("导入成功")
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(2000)
                        viewModel.dismissMessages()
                    }
                }
                uiState.clearSuccess -> {
                    Snackbar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                        containerColor = MemoColor.Success,
                        contentColor = MemoColor.OnPrimary
                    ) {
                        Text("数据已清空")
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(2000)
                        viewModel.dismissMessages()
                    }
                }
            }
            
            // 错误提示
            uiState.errorMessage?.let { message ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    containerColor = MemoColor.Error,
                    contentColor = MemoColor.OnPrimary,
                    action = {
                        TextButton(onClick = { viewModel.dismissMessages() }) {
                            Text("关闭", color = MemoColor.OnPrimary)
                        }
                    }
                ) {
                    Text(message)
                }
            }
        }
    }
    
    // 清空确认对话框
    if (uiState.showClearConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.hideClearConfirm() },
            icon = { 
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MemoColor.Error
                ) 
            },
            title = { Text("确认清空") },
            text = { Text("确定要清空所有数据吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllData()
                    }
                ) {
                    Text("确认", color = MemoColor.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideClearConfirm() }) {
                    Text("取消")
                }
            }
        )
    }
}

/**
 * 顶部栏
 */
@Composable
private fun SettingsTopBar(
    onNavigateBack: () -> Unit
) {
    TopAppBar(
        title = { 
            Text(
                text = "设置",
                style = MaterialTheme.typography.titleMedium,
                color = MemoColor.Primary
            ) 
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = MemoColor.Primary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MemoColor.Background
        )
    )
}

/**
 * 设置分组
 */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MemoColor.TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MemoColor.Surface,
            tonalElevation = 2.dp
        ) {
            Column(content = content)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * 设置项
 */
@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tint: androidx.compose.ui.graphics.Color = MemoColor.Primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) tint else MemoColor.TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) MemoColor.OnSurface else MemoColor.TextSecondary
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) MemoColor.TextSecondary else MemoColor.TextSecondary.copy(alpha = 0.5f)
            )
        }
    }
}
