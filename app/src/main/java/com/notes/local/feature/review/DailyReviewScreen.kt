package com.notes.local.feature.review

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.notes.local.core.common.DateUtils
import com.notes.local.core.designsystem.MemoColor
import com.notes.local.core.designsystem.MemoRadius
import com.notes.local.core.ui.ClickableImageItem
import com.notes.local.core.ui.EmptyState
import com.notes.local.core.ui.LoadingIndicator
import com.notes.local.core.ui.TagChip
import org.koin.androidx.compose.koinViewModel

/**
 * 每日回顾页
 */
@Composable
fun DailyReviewScreen(
    onNavigateBack: () -> Unit,
    viewModel: DailyReviewViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            ReviewTopBar(
                onNavigateBack = onNavigateBack,
                notes = uiState.notes,
                reviewedCount = uiState.notes.count { it.isReviewed },
                onMarkAllAsReviewed = { viewModel.markAllAsReviewed() }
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
                uiState.notes.isEmpty() -> EmptyState(
                    icon = Icons.Default.AutoAwesome,
                    title = "今日回顾完成",
                    description = "今天已经回顾了所有笔记，明天再来吧！"
                )
                else -> ReviewList(
                    notes = uiState.notes,
                    onMarkAsReviewed = { viewModel.markAsReviewed(it) }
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
private fun ReviewTopBar(
    onNavigateBack: () -> Unit,
    notes: List<com.notes.local.domain.model.NoteModel>,
    reviewedCount: Int,
    onMarkAllAsReviewed: () -> Unit
) {
    val allReviewed = notes.isNotEmpty() && notes.all { it.isReviewed }
    
    TopAppBar(
        title = { 
            Text(
                text = "每日回顾",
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
            Text(
                text = "$reviewedCount/${notes.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MemoColor.TextSecondary,
                modifier = Modifier.padding(end = 8.dp)
            )
            
            // 一键标记全部按钮
            if (!allReviewed && notes.isNotEmpty()) {
                IconButton(
                    onClick = onMarkAllAsReviewed,
                    enabled = !allReviewed
                ) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "全部标记已读",
                        tint = MemoColor.Primary
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MemoColor.Background
        )
    )
}

/**
 * 回顾笔记列表
 */
@Composable
private fun ReviewList(
    notes: List<com.notes.local.domain.model.NoteModel>,
    onMarkAsReviewed: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(notes, key = { it.id }) { note ->
            ReviewNoteCard(
                note = note,
                onMarkAsReviewed = { onMarkAsReviewed(note.id) }
            )
        }
    }
}

/**
 * 回顾笔记卡片
 */
@Composable
private fun ReviewNoteCard(
    note: com.notes.local.domain.model.NoteModel,
    onMarkAsReviewed: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MemoColor.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 时间和已读标记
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
                
                if (note.isReviewed) {
                    Surface(
                        color = MemoColor.Success.copy(alpha = 0.1f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "已读",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MemoColor.Success
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 内容
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MemoColor.OnSurface,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
            
            // 标签
            if (note.tagList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                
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
            }
            
            // 图片 - 使用可点击放大的组件
            if (note.imagePathList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(note.imagePathList.take(6)) { path ->
                        ClickableImageItem(
                            imagePath = path,
                            onRemove = null,
                            modifier = Modifier
                                .size(60.dp)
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
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 标记已读按钮
            Button(
                onClick = onMarkAsReviewed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                enabled = !note.isReviewed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (note.isReviewed) 
                        MemoColor.Divider 
                    else 
                        MemoColor.Primary
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = if (note.isReviewed) Icons.Default.CheckCircle else Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (note.isReviewed) "已标记" else "标记已读",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
