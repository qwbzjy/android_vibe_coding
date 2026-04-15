package com.notes.local.feature.tags

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.notes.local.core.common.DateUtils
import com.notes.local.core.designsystem.MemoColor
import com.notes.local.core.designsystem.MemoRadius
import com.notes.local.core.ui.EmptyState
import com.notes.local.core.ui.LoadingIndicator
import com.notes.local.core.ui.TagChip
import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.model.TagModel
import org.koin.androidx.compose.koinViewModel

/**
 * 标签管理页
 */
@Composable
fun TagManagerScreen(
    onNavigateBack: () -> Unit,
    onNavigateToNoteDetail: (Long) -> Unit,
    viewModel: TagManagerViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTag by remember { mutableStateOf<TagModel?>(null) }

    // 当选择标签时，加载对应笔记
    LaunchedEffect(selectedTag) {
        selectedTag?.let { tag ->
            viewModel.loadNotesByTag(tag.name)
        }
    }

    Scaffold(
        topBar = {
            TagTopBar(
                onNavigateBack = onNavigateBack,
                selectedTag = selectedTag,
                onClearSelection = { selectedTag = null }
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
                selectedTag != null -> {
                    val notes = uiState.notesByTag[selectedTag!!.name] ?: emptyList()
                    if (notes.isEmpty()) {
                        EmptyState(
                            title = "该标签下还没有笔记",
                            description = "在笔记中添加 #${selectedTag!!.name} 标签"
                        )
                    } else {
                        TagNotesList(
                            notes = notes,
                            onNoteClick = onNavigateToNoteDetail
                        )
                    }
                }
                uiState.tags.isEmpty() -> EmptyState(
                    icon = Icons.Default.LocalOffer,
                    title = "还没有标签",
                    description = "在笔记中添加 #标签 来组织你的笔记"
                )
                else -> TagList(
                    tags = uiState.tags,
                    onTagClick = { selectedTag = it },
                    onDeleteTag = { viewModel.deleteTag(it) }
                )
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
private fun TagTopBar(
    onNavigateBack: () -> Unit,
    selectedTag: TagModel?,
    onClearSelection: () -> Unit
) {
    TopAppBar(
        title = { 
            Text(
                text = if (selectedTag != null) "#${selectedTag.name}" else "标签管理",
                style = MaterialTheme.typography.titleMedium,
                color = MemoColor.Primary
            ) 
        },
        navigationIcon = {
            IconButton(onClick = if (selectedTag != null) onClearSelection else onNavigateBack) {
                Icon(
                    imageVector = if (selectedTag != null) 
                        Icons.AutoMirrored.Filled.ArrowBack 
                    else 
                        Icons.AutoMirrored.Filled.ArrowBack,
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
 * 标签列表
 */
@Composable
private fun TagList(
    tags: List<TagModel>,
    onTagClick: (TagModel) -> Unit,
    onDeleteTag: (TagModel) -> Unit
) {
    var tagToDelete by remember { mutableStateOf<TagModel?>(null) }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tags, key = { it.name }) { tag ->
            TagItem(
                tag = tag,
                onClick = { onTagClick(tag) },
                onDelete = { tagToDelete = tag }
            )
        }
    }
    
    // 删除确认对话框
    tagToDelete?.let { tag ->
        AlertDialog(
            onDismissRequest = { tagToDelete = null },
            title = { Text("确认删除") },
            text = { Text("确定要删除标签「#${tag.name}」吗？这不会影响已关联的笔记。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTag(tag)
                        tagToDelete = null
                    }
                ) {
                    Text("删除", color = MemoColor.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { tagToDelete = null }) {
                    Text("取消")
                }
            }
        )
    }
}

/**
 * 标签项
 */
@Composable
private fun TagItem(
    tag: TagModel,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MemoColor.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 标签图标
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MemoColor.TagBackground
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = MemoColor.TagText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                // 标签信息
                Column {
                    Text(
                        text = "#${tag.name}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MemoColor.OnSurface
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "${tag.noteCount} 条笔记",
                        style = MaterialTheme.typography.labelSmall,
                        color = MemoColor.TextSecondary
                    )
                }
            }
            
            // 删除按钮
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除标签",
                    tint = MemoColor.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * 标签下笔记列表
 */
@Composable
private fun TagNotesList(
    notes: List<NoteModel>,
    onNoteClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(notes, key = { it.id }) { note ->
            NoteCard(
                note = note,
                onClick = { onNoteClick(note.id) }
            )
        }
    }
}

/**
 * 笔记卡片（标签页用）
 */
@Composable
private fun NoteCard(
    note: NoteModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MemoColor.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 内容
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MemoColor.OnSurface,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 图片缩略图
            if (note.imagePathList.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(note.imagePathList.take(6)) { path ->
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(MemoRadius.Small))
                                .background(MemoColor.Background)
                        ) {
                            AsyncImage(
                                model = path,
                                contentDescription = "笔记图片",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // 时间
            Text(
                text = DateUtils.formatRelativeTime(note.updateTime),
                style = MaterialTheme.typography.labelSmall,
                color = MemoColor.TextSecondary
            )
        }
    }
}
