package com.notes.local.core.common

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

/**
 * 文件处理工具类
 */
object FileUtils {
    
    private const val IMAGES_DIR = "note_images"
    private const val EXPORT_DIR = "memo_exports"
    private const val MIME_TYPE_IMAGE = "image/"
    
    /**
     * 获取图片存储目录
     */
    fun getImagesDirectory(context: Context): File {
        val dir = File(context.filesDir, IMAGES_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 保存 Uri 图片到本地
     */
    fun saveImageFromUri(context: Context, uri: Uri): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val fileName = "${UUID.randomUUID()}.jpg"
            val imageDir = getImagesDirectory(context)
            val imageFile = File(imageDir, fileName)
            
            inputStream?.use { input ->
                FileOutputStream(imageFile).use { output ->
                    input.copyTo(output)
                }
            }
            
            imageFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 删除图片文件
     */
    fun deleteImageFile(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            if (file.exists()) file.delete() else false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * 获取导出目录
     */
    fun getExportDirectory(context: Context): File {
        val dir = File(context.filesDir, EXPORT_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 判断是否为图片 URI
     */
    fun isImageUri(context: Context, uri: Uri): Boolean {
        val mimeType = context.contentResolver.getType(uri)
        return mimeType?.startsWith(MIME_TYPE_IMAGE) == true
    }
    
    /**
     * 获取文件大小（MB）
     */
    fun getFileSizeMB(filePath: String): Double {
        return try {
            val file = File(filePath)
            file.length().toDouble() / (1024 * 1024)
        } catch (e: Exception) {
            0.0
        }
    }
}
