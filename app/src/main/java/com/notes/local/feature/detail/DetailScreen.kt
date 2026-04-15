package com.notes.local.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.notes.local.core.common.DateUtils
import com.notes.local.core.designsystem.MemoColor
import com.notes.local.core.designsystem.MemoRadius
import com.notes.local.core.ui.ClickableImageItem
import com.notes.local.core.ui.EmptyState
import com.notes.local.core.ui.ImagePreviewDialog
import com.notes.local.core.ui.LoadingIndicator
import com.notes.local.core.ui.TagChip
import org.koin.androidx.compose.koinViewModel

/**
 * 笔记详情页
 */
@Composable
fun DetailScreen(
    noteId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToEditor: (Long) -> Unit,
    viewModel: DetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(noteId) {
        viewModel.loadNote(noteId)
    }
    
    // 删除后返回
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onNavigateBack()
        }
    }
    
    Scaffold(
        topBar = {
            DetailTopBar(
                onNavigateBack = onNavigateBack,
                onEdit = { onNavigateToEditor(noteId) },
                onDelete = { viewModel.deleteNote() }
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
                uiState.note == null -> EmptyState(
                    title = "笔记不存在",
                    description = "该笔记可能已被删除"
                )
                else -> {
                    val note = uiState.note
                    if (note != null) {
                        DetailContent(note = note)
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
                    contentColor = MemoColor.OnPrimary
                ) {
                    Text(message)
                }
            }
        }
    }
}

/**
 * 顶部栏
 */
@Composable
private fun DetailTopBar(
    onNavigateBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    TopAppBar(
        title = { 
            Text(
                text = "笔记详情",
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
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "编辑",
                    tint = MemoColor.Primary
                )
            }
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = MemoColor.Error
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MemoColor.Background
        )
    )
    
    // 删除确认对话框
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确认删除") },
            text = { Text("删除后将无法恢复，确定要删除这条笔记吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("删除", color = MemoColor.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

/**
 * 笔记详情内容
 */
@Composable
private fun DetailContent(note: com.notes.local.domain.model.NoteModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 合并卡片：时间 + 内容 + 标签 + 图片
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MemoColor.Surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // 时间信息
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "创建时间",
                        style = MaterialTheme.typography.labelMedium,
                        color = MemoColor.TextSecondary
                    )
                    Text(
                        text = DateUtils.formatTimestamp(note.createTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MemoColor.OnSurface
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "更新时间",
                        style = MaterialTheme.typography.labelMedium,
                        color = MemoColor.TextSecondary
                    )
                    Text(
                        text = DateUtils.formatTimestamp(note.updateTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MemoColor.OnSurface
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = MemoColor.Divider)
                Spacer(modifier = Modifier.height(16.dp))
                
                // 笔记内容
                Text(
                    text = "内容",
                    style = MaterialTheme.typography.labelMedium,
                    color = MemoColor.TextSecondary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MemoColor.OnSurface
                )
                
                // 标签
                if (note.tagList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = MemoColor.Divider)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "标签",
                        style = MaterialTheme.typography.labelMedium,
                        color = MemoColor.TextSecondary
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        note.tagList.forEach { tag ->
                            TagChip(tag = tag)
                        }
                    }
                }
                
                // 图片
                if (note.imagePathList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = MemoColor.Divider)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "图片 (${note.imagePathList.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MemoColor.TextSecondary
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // 使用可点击放大的图片组件
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 600.dp)
                    ) {
                        items(note.imagePathList) { path ->
                            ClickableImageItem(
                                imagePath = path,
                                onRemove = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(MemoRadius.Small))
                                    .background(MemoColor.Background)
                                    .border(
                                        width = 1.dp,
                                        color = MemoColor.Divider,
                                        shape = RoundedCornerShape(MemoRadius.Small)
                                    )
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}
