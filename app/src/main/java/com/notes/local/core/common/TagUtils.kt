package com.notes.local.core.common

/**
 * 标签处理工具类
 */
object TagUtils {
    
    private val TAG_PATTERN = Regex("#([^\\s#]+)")
    
    /**
     * 从内容中提取标签
     */
    fun extractTags(content: String): List<String> {
        return TAG_PATTERN.findAll(content)
            .map { it.groupValues[1] }
            .distinct()
            .filter { it.isNotBlank() }
            .toList()
    }
    
    /**
     * 移除内容中的标签，返回纯文本内容
     */
    fun removeTags(content: String): String {
        return TAG_PATTERN.replace(content, "").trim()
    }
    
    /**
     * 格式化标签显示
     */
    fun formatTag(tag: String): String {
        return if (tag.startsWith("#")) tag else "#$tag"
    }
    
    /**
     * 验证标签格式
     */
    fun isValidTag(tag: String): Boolean {
        return tag.isNotBlank() && tag.length <= 20 && !tag.contains("#")
    }
}
