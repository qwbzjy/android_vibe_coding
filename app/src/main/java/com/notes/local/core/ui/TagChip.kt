package com.notes.local.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.notes.local.core.designsystem.MemoColor

/**
 * 标签组件
 */
@Composable
fun TagChip(
    tag: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clickableModifier = if (onClick != null) {
        modifier
            .clickable(onClick = onClick)
    } else {
        modifier
    }
    
    Box(
        modifier = clickableModifier
            .background(
                color = MemoColor.TagBackground,
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "#$tag",
            style = MaterialTheme.typography.labelSmall,
            color = MemoColor.TagText
        )
    }
}
