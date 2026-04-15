package com.notes.local.core.designsystem

import androidx.compose.ui.graphics.Color

/**
 * 颜色规范（flomo 绿色主题）
 */
object MemoColor {
    // 主色 - flomo绿
    val Primary = Color(0xFF2E7D61)
    val PrimaryVariant = Color(0xFF256B52)
    val OnPrimary = Color.White
    
    // 背景色
    val Background = Color(0xFFF5F5F0)  // 柔和米白
    val Surface = Color.White           // 卡片/输入框背景
    val OnBackground = Color(0xFF1A1A1A)  // 文字主色
    val OnSurface = Color(0xFF1A1A1A)
    
    // 辅助色
    val TextSecondary = Color(0xFF757575)  // 次要文字
    val Divider = Color(0xFFE0E0E0)        // 分割线
    val TagBackground = Color(0xFFE8F5E9)  // 标签浅绿背景
    val TagText = Color(0xFF2E7D61)        // 标签文字
    
    // 状态色
    val Error = Color(0xFFF44336)      // 错误/删除/警告
    val Success = Color(0xFF4CAF50)    // 成功提示
    val Warning = Color(0xFFFF9800)    // 警告
    
    // 其他
    val Overlay = Color(0x80000000)    // 遮罩层
    val Placeholder = Color(0xFFBDBDBD)  // 占位符
}
