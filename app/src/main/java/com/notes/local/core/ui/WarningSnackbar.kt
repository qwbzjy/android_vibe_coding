package com.notes.local.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.notes.local.core.designsystem.MemoColor

/**
 * 警告提示 SnackBar
 */
@Composable
fun WarningSnackbar(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Snackbar(
        modifier = modifier.padding(16.dp),
        containerColor = MemoColor.Warning,
        contentColor = MemoColor.OnPrimary,
        action = {
            TextButton(onClick = onDismiss) {
                Text("知道了", color = MemoColor.OnPrimary)
            }
        }
    ) {
        Text(message)
    }
}
