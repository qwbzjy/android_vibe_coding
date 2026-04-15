package com.notes.local.feature.editor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.notes.local.core.common.FileUtils
import com.notes.local.core.common.TagUtils
import com.notes.local.core.designsystem.MemoColor
import com.notes.local.core.designsystem.MemoRadius
import com.notes.local.core.ui.LoadingIndicator
import com.notes.local.core.ui.TagChip
import com.notes.local.core.ui.ClickableImageItem
import com.notes.local.core.ui.WarningSnackbar
import org.koin.androidx.compose.koinViewModel

/**
 * 笔记编辑页
 */
@Composable
fun EditorScreen(
    noteId: Long = 0L,
    onNavigateBack: () -> Unit,
    viewModel: EditorViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // 初始化：如果是编辑模式，加载笔记
    LaunchedEffect(noteId) {
        if (noteId != 0L) {
            viewModel.loadNote(noteId)
        }
    }
    
    // 图片选择器
    val pickMultipleImages = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(9)
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            val savedPath = FileUtils.saveImageFromUri(context, uri)
            savedPath?.let { viewModel.onEvent(EditorUiEvent.OnImageSelected(it)) }
        }
    }
    
    // 监听添加图片事件
    LaunchedEffect(uiState.showImageLimitWarning) {
        // 警告已由 UI 状态处理
    }
    
    // 保存成功后返回
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            onNavigateBack()
        }
    }
    
    Scaffold(
        topBar = { 
            EditorTopBar(
                isEditMode = noteId != 0L,
                onNavigateBack = onNavigateBack,
                onSave = { viewModel.onEvent(EditorUiEvent.OnSaveNote) },
                canSave = uiState.canSave
            ) 
        },
        bottomBar = { 
            EditorBottomBar(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onAddImage = { pickMultipleImages.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
            ) 
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MemoColor.Background)
        ) {
            when {
                uiState.isLoading -> LoadingIndicator()
                else -> EditorContent(
                    uiState = uiState,
                    onContentChange = { viewModel.onEvent(EditorUiEvent.OnContentChanged(it)) },
                    onRemoveImage = { viewModel.onEvent(EditorUiEvent.OnImageRemoved(it)) }
                )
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
                        TextButton(onClick = { viewModel.onEvent(EditorUiEvent.DismissError) }) {
                            Text("关闭", color = MemoColor.OnPrimary)
                        }
                    }
                ) {
                    Text(message)
                }
            }
            
            // 图片限制警告
            if (uiState.showImageLimitWarning) {
                WarningSnackbar(
                    message = "最多只能添加9张图片",
                    onDismiss = { viewModel.onEvent(EditorUiEvent.DismissImageLimitWarning) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 80.dp)
                )
            }
        }
    }
}

/**
 * 顶部栏
 */
@Composable
private fun EditorTopBar(
    isEditMode: Boolean,
    onNavigateBack: () -> Unit,
    onSave: () -> Unit,
    canSave: Boolean
) {
    TopAppBar(
        title = { 
            Text(
                text = if (isEditMode) "编辑笔记" else "新增笔记",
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
        actions = {
            TextButton(
                onClick = onSave,
                enabled = canSave
            ) {
                Text(
                    text = "保存",
                    color = if (canSave) MemoColor.Primary else MemoColor.TextSecondary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MemoColor.Background
        )
    )
}

/**
 * 编辑内容
 */
@Composable
private fun EditorContent(
    uiState: EditorUiState,
    onContentChange: (String) -> Unit,
    onRemoveImage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        // 内容输入框
        OutlinedTextField(
            value = uiState.content,
            onValueChange = onContentChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 200.dp),
            placeholder = { 
                Text(
                    text = "记录想法… 使用 #标签 来组织笔记",
                    color = MemoColor.Placeholder
                ) 
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MemoColor.Surface,
                unfocusedContainerColor = MemoColor.Surface,
                focusedBorderColor = MemoColor.Primary,
                unfocusedBorderColor = MemoColor.Divider
            ),
            maxLines = Int.MAX_VALUE
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 标签预览
        val tags = TagUtils.extractTags(uiState.content)
        if (tags.isNotEmpty()) {
            Text(
                text = "标签",
                style = MaterialTheme.typography.labelLarge,
                color = MemoColor.TextSecondary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tags.forEach { tag ->
                    TagChip(tag = tag)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        // 图片预览
        if (uiState.imagePaths.isNotEmpty()) {
            Text(
                text = "图片 (${uiState.imagePaths.size}/9)",
                style = MaterialTheme.typography.labelLarge,
                color = MemoColor.TextSecondary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 400.dp)
            ) {
                items(uiState.imagePaths) { path ->
                    ClickableImageItem(
                        imagePath = path,
                        onRemove = { onRemoveImage(path) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(MemoRadius.Small))
                            .background(MemoColor.Surface)
                            .border(
                                width = 1.dp,
                                color = MemoColor.Divider,
                                shape = RoundedCornerShape(MemoRadius.Small)
                            )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        Spacer(modifier = Modifier.height(80.dp))
    }
}

/**
 * 底部栏
 */
@Composable
private fun EditorBottomBar(
    uiState: EditorUiState,
    onEvent: (EditorUiEvent) -> Unit,
    onAddImage: () -> Unit
) {
    Surface(
        tonalElevation = 4.dp,
        color = MemoColor.Surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${uiState.content.length} 字",
                style = MaterialTheme.typography.labelSmall,
                color = MemoColor.TextSecondary
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 添加图片按钮
                IconButton(
                    onClick = {
                        if (uiState.canAddMoreImages) {
                            onAddImage()
                        }
                    },
                    enabled = uiState.canAddMoreImages,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "添加图片",
                        tint = if (uiState.canAddMoreImages) 
                            MemoColor.Primary 
                        else 
                            MemoColor.TextSecondary
                    )
                }
            }
        }
    }
}
