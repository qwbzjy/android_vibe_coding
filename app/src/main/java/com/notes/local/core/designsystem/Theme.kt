package com.notes.local.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * 浅色主题配色方案
 */
val LightColorScheme = lightColorScheme(
    primary = MemoColor.Primary,
    onPrimary = MemoColor.OnPrimary,
    primaryContainer = MemoColor.PrimaryVariant,
    background = MemoColor.Background,
    onBackground = MemoColor.OnBackground,
    surface = MemoColor.Surface,
    onSurface = MemoColor.OnSurface,
    surfaceVariant = MemoColor.Background,
    error = MemoColor.Error,
    onError = MemoColor.OnPrimary
)

/**
 * 应用主题
 */
@Composable
fun MemoAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = MemoTypography,
        shapes = MemoShapes,
        content = content
    )
}
