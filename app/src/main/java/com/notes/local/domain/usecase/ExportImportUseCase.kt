package com.notes.local.domain.usecase

import android.content.Context
import com.notes.local.data.repository.NoteRepository
import com.notes.local.core.common.FileUtils
import com.notes.local.core.database.entity.NoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.zip.ZipOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

/**
 * 导出所有笔记为 JSON + 图片 ZIP 文件
 */
class ExportNotesUseCase(
    private val repository: NoteRepository,
    private val context: Context
) {
    suspend fun export(): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 获取所有笔记
            val notes = repository.getAllNotesSync()
            
            // 创建导出目录
            val exportDir = FileUtils.getExportDirectory(context)
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val zipFileName = "memo_backup_$timestamp.zip"
            val zipFile = File(exportDir, zipFileName)
            
            // 创建 JSON 数组
            val notesArray = JSONArray()
            
            // 创建临时图片目录
            val tempImageDir = File(context.cacheDir, "export_images")
            tempImageDir.mkdirs()
            
            // 构建 JSON 并复制图片
            notes.forEach { note ->
                val noteJson = JSONObject()
                noteJson.put("id", note.id)
                noteJson.put("content", note.content)
                noteJson.put("createTime", note.createTime)
                noteJson.put("updateTime", note.updateTime)
                noteJson.put("isReviewed", note.isReviewed)
                
                // 标签
                val tagsArray = JSONArray()
                note.tagList.forEach { tagsArray.put(it) }
                noteJson.put("tags", tagsArray)
                
                // 图片路径
                val imagesArray = JSONArray()
                note.imagePathList.forEach { path ->
                    val sourceFile = File(path)
                    if (sourceFile.exists()) {
                        val fileName = sourceFile.name
                        val destFile = File(tempImageDir, fileName)
                        sourceFile.copyTo(destFile, overwrite = true)
                        imagesArray.put(fileName)
                    }
                }
                noteJson.put("images", imagesArray)
                
                notesArray.put(noteJson)
            }
            
            // 写入 JSON 文件
            val jsonFile = File(tempImageDir, "notes.json")
            jsonFile.writeText(notesArray.toString(2))
            
            // 压缩为 ZIP
            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                tempImageDir.listFiles()?.forEach { file ->
                    zos.putNextEntry(ZipEntry(file.name))
                    FileInputStream(file).use { fis ->
                        fis.copyTo(zos)
                    }
                    zos.closeEntry()
                }
            }
            
            // 清理临时文件
            tempImageDir.deleteRecursively()
            
            Result.success(zipFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * 从 ZIP 文件导入笔记
 */
class ImportNotesUseCase(
    private val repository: NoteRepository,
    private val context: Context
) {
    suspend fun import(zipFilePath: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val zipFile = File(zipFilePath)
            if (!zipFile.exists()) {
                return@withContext Result.failure(IllegalArgumentException("文件不存在"))
            }
            
            // 解压 ZIP 文件
            val tempDir = File(context.cacheDir, "import_${System.currentTimeMillis()}")
            tempDir.mkdirs()
            
            ZipInputStream(FileInputStream(zipFile)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val outputFile = File(tempDir, entry.name)
                    if (!entry.isDirectory) {
                        outputFile.outputStream().use { fos ->
                            zis.copyTo(fos)
                        }
                    }
                    entry = zis.nextEntry
                }
            }
            
            // 读取 JSON 文件
            val jsonFile = File(tempDir, "notes.json")
            if (!jsonFile.exists()) {
                tempDir.deleteRecursively()
                return@withContext Result.failure(IllegalArgumentException("无效的备份文件"))
            }
            
            val notesArray = JSONArray(jsonFile.readText())
            
            // 导入笔记
            for (i in 0 until notesArray.length()) {
                val noteJson = notesArray.getJSONObject(i)
                
                val content = noteJson.getString("content")
                val createTime = noteJson.getLong("createTime")
                val updateTime = noteJson.getLong("updateTime")
                val isReviewed = noteJson.getBoolean("isReviewed")
                
                // 读取标签
                val tags = mutableListOf<String>()
                val tagsArray = noteJson.getJSONArray("tags")
                for (j in 0 until tagsArray.length()) {
                    tags.add(tagsArray.getString(j))
                }
                
                // 读取图片路径
                val imagePaths = mutableListOf<String>()
                val imagesArray = noteJson.getJSONArray("images")
                for (j in 0 until imagesArray.length()) {
                    val imageName = imagesArray.getString(j)
                    val sourceFile = File(tempDir, imageName)
                    if (sourceFile.exists()) {
                        // 复制到应用图片目录
                        val destDir = FileUtils.getImagesDirectory(context)
                        val destFile = File(destDir, imageName)
                        sourceFile.copyTo(destFile, overwrite = true)
                        imagePaths.add(destFile.absolutePath)
                    }
                }
                
                // 保存笔记到数据库
                val note = NoteEntity(
                    content = content,
                    createTime = createTime,
                    updateTime = updateTime,
                    isReviewed = isReviewed,
                    tagList = tags,
                    imagePathList = imagePaths
                )
                
                // 直接插入笔记,并更新标签计数
                val noteId = repository.insertNoteWithTags(note)
            }
            
            // 清理临时文件
            tempDir.deleteRecursively()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
