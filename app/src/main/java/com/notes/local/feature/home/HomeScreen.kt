package com.notes.local.feature.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.notes.local.core.common.DateUtils
import com.notes.local.core.common.FileUtils
import com.notes.local.core.designsystem.MemoColor
import com.notes.local.core.designsystem.MemoRadius
import com.notes.local.core.ui.ClickableImageItem
import com.notes.local.core.ui.EmptyState
import com.notes.local.core.ui.LoadingIndicator
import com.notes.local.core.ui.TagChip
import com.notes.local.core.ui.WarningSnackbar
import com.notes.local.domain.model.NoteModel
import org.koin.androidx.compose.koinViewModel

/**
 * 首页
 */
@Composable
fun HomeScreen(
    onNavigateToEditor: (Long) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToTags: () -> Unit,
    onNavigateToReview: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // 图片选择器
    val pickMultipleImages = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            val savedPath = FileUtils.saveImageFromUri(context, uri)
            savedPath?.let { viewModel.onEvent(HomeUiEvent.OnImageSelected(it)) }
        }
    }
    
    Scaffold(
        topBar = { HomeTopBar(onNavigateToTags, onNavigateToReview, onNavigateToSettings) },
        bottomBar = {
            Box(
                modifier = Modifier
                    .imePadding()
            ) {
                QuickInputBar(
                    uiState = uiState,
                    onEvent = viewModel::onEvent,
                    onAddImage = { pickMultipleImages.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                )
            }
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
                uiState.notes.isEmpty() -> EmptyState(
                    title = "还没有笔记",
                    description = "点击底部输入框，开始记录你的第一个想法吧！"
                )
                else -> NoteList(
                    notes = uiState.notes,
                    onNoteClick = onNavigateToDetail,
                    onDeleteNote = { viewModel.onEvent(HomeUiEvent.OnDeleteNote(it)) }
                )
            }

            // 图片限制警告
            if (uiState.showImageLimitWarning) {
                WarningSnackbar(
                    message = "最多只能添加6张图片",
                    onDismiss = { viewModel.onEvent(HomeUiEvent.DismissImageLimitWarning) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 200.dp)
                )
            }
        }
    }
    
    // 监听输入文本，当以 # 结尾时自动显示标签选择器
    LaunchedEffect(uiState.inputText) {
        val text = uiState.inputText.trim()
        if (text.endsWith("#") && text.length > 1) {
            // 提取 # 后面的搜索文本
            val searchText = text.substringAfterLast("#", "").trim()
            viewModel.onEvent(HomeUiEvent.OnTagSearchTextChanged(searchText))
            if (!uiState.showTagSelector) {
                viewModel.onEvent(HomeUiEvent.OnTagSelectorToggle)
            }
        } else if (uiState.showTagSelector && !text.endsWith("#")) {
            // 如果不是以 # 结尾，隐藏标签选择器
            viewModel.onEvent(HomeUiEvent.OnDismissTagSelector)
        }
    }
}

/**
 * 顶部栏
 */
@Composable
private fun HomeTopBar(
    onNavigateToTags: () -> Unit,
    onNavigateToReview: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    TopAppBar(
        title = { 
            Text(
                text = "卡片笔记",
                style = MaterialTheme.typography.titleLarge,
                color = MemoColor.Primary
            ) 
        },
        actions = {
            IconButton(onClick = onNavigateToTags) {
                Icon(
                    imageVector = Icons.Default.LocalOffer,
                    contentDescription = "标签管理",
                    tint = MemoColor.Primary
                )
            }
            IconButton(onClick = onNavigateToReview) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "每日回顾",
                    tint = MemoColor.Primary
                )
            }
            IconButton(onClick = onNavigateToSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "设置",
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
 * 笔记列表
 */
@Composable
private fun NoteList(
    notes: List<NoteModel>,
    onNoteClick: (Long) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(notes, key = { it.id }) { note ->
            NoteCard(
                note = note,
                onClick = { onNoteClick(note.id) },
                onDelete = { onDeleteNote(note.id) }
            )
        }
    }
}

/**
 * 笔记卡片
 */
@Composable
private fun NoteCard(
    note: NoteModel,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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

            // 标签
            if (note.tagList.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    note.tagList.take(3).forEach { tag ->
                        TagChip(tag = tag)
                    }
                    if (note.tagList.size > 3) {
                        Text(
                            text = "+${note.tagList.size - 3}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MemoColor.TextSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // 时间和删除
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = DateUtils.formatRelativeTime(note.updateTime),
                    style = MaterialTheme.typography.labelSmall,
                    color = MemoColor.TextSecondary
                )
                
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除",
                        tint = MemoColor.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * 快速输入栏
 */
@Composable
private fun QuickInputBar(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    onAddImage: () -> Unit
) {
    Surface(
        tonalElevation = 4.dp,
        color = MemoColor.Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // 图片预览区域
            if (uiState.imagePaths.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.imagePaths) { path ->
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(MemoRadius.Small))
                                .background(MemoColor.Background)
                        ) {
                            AsyncImage(
                                model = path,
                                contentDescription = "预览图片",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            // 删除按钮
                            IconButton(
                                onClick = { onEvent(HomeUiEvent.OnImageRemoved(path)) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(20.dp)
                                    .background(MemoColor.Overlay, shape = RoundedCornerShape(MemoRadius.Small))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "删除图片",
                                    tint = MemoColor.OnPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    // 添加图片按钮（如果未达到上限）
                    if (uiState.canAddMoreImages) {
                        item {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(MemoRadius.Small))
                                    .background(MemoColor.TagBackground)
                                    .clickable { onAddImage() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "添加图片",
                                    tint = MemoColor.Primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = uiState.inputText,
                    onValueChange = { onEvent(HomeUiEvent.OnInputTextChanged(it)) },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            text = "记录想法…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MemoColor.Placeholder
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MemoColor.Surface,
                        unfocusedContainerColor = MemoColor.Surface,
                        focusedIndicatorColor = MemoColor.Primary,
                        unfocusedIndicatorColor = MemoColor.Divider
                    ),
                    maxLines = 3
                )

                // 添加图片按钮（如果没有图片显示）
                if (uiState.imagePaths.isEmpty() && uiState.canAddMoreImages) {
                    IconButton(
                        onClick = onAddImage,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "添加图片",
                            tint = MemoColor.Primary
                        )
                    }
                }
                
                // 标签选择按钮
                IconButton(
                    onClick = { onEvent(HomeUiEvent.OnTagSelectorToggle) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = "选择标签",
                        tint = if (uiState.showTagSelector) MemoColor.Primary else MemoColor.TextSecondary
                    )
                }

                IconButton(
                    onClick = { onEvent(HomeUiEvent.OnSaveNote) },
                    enabled = uiState.canSave,
                    modifier = Modifier
                        .clip(RoundedCornerShape(MemoRadius.Medium))
                        .background(
                            if (uiState.canSave)
                                MemoColor.Primary
                            else
                                MemoColor.Divider
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "保存",
                        tint = if (uiState.canSave)
                            MemoColor.OnPrimary
                        else
                            MemoColor.TextSecondary
                    )
                }
            }
            
            // 标签选择器
            if (uiState.showTagSelector) {
                TagSelector(
                    tags = uiState.filteredTags,
                    searchQuery = uiState.tagSearchText,
                    onTagSelected = { onEvent(HomeUiEvent.OnTagSelected(it)) },
                    onSearchTextChanged = { onEvent(HomeUiEvent.OnTagSearchTextChanged(it)) },
                    onDismiss = { onEvent(HomeUiEvent.OnDismissTagSelector) },
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

/**
 * 标签选择器
 */
@Composable
private fun TagSelector(
    tags: List<com.notes.local.domain.model.TagModel>,
    searchQuery: String,
    onTagSelected: (String) -> Unit,
    onSearchTextChanged: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(MemoRadius.Medium),
        color = MemoColor.Surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // 搜索框
            if (tags.isNotEmpty()) {
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchTextChanged,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "搜索标签…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MemoColor.Placeholder
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MemoColor.Background,
                        unfocusedContainerColor = MemoColor.Background,
                        focusedIndicatorColor = MemoColor.Primary,
                        unfocusedIndicatorColor = MemoColor.Divider
                    ),
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            // 标签列表
            if (tags.isEmpty()) {
                Text(
                    text = "没有找到标签",
                    style = MaterialTheme.typography.bodySmall,
                    color = MemoColor.TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 150.dp)
                ) {
                    items(tags.size) { index ->
                        val tag = tags[index]
                        TagChip(
                            tag = tag.name,
                            onClick = { onTagSelected(tag.name) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
