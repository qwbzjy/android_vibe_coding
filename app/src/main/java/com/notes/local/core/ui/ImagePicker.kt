package com.notes.local.core.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.notes.local.core.common.FileUtils

/**
 * 图片选择器
 * 返回本地文件路径列表
 */
@Composable
fun rememberImagePicker(
    maxImages: Int = 9,
    onImagesSelected: (List<String>) -> Unit
): ImagePickerState {
    val context = LocalContext.current
    val selectedPaths = remember { mutableStateListOf<String>() }
    
    val pickMultipleImages = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxImages)
    ) { uris: List<Uri> ->
        val paths = mutableListOf<String>()
        uris.forEach { uri ->
            if (FileUtils.isImageUri(context, uri)) {
                val savedPath = FileUtils.saveImageFromUri(context, uri)
                savedPath?.let { paths.add(it) }
            }
        }
        
        if (paths.isNotEmpty()) {
            selectedPaths.addAll(paths)
            onImagesSelected(selectedPaths.toList())
        }
    }
    
    return remember {
        ImagePickerState(
            selectedPaths = selectedPaths,
            pickImages = { pickMultipleImages.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            removeImage = { path ->
                selectedPaths.remove(path)
                FileUtils.deleteImageFile(path)
                onImagesSelected(selectedPaths.toList())
            },
            clearAll = {
                selectedPaths.forEach { FileUtils.deleteImageFile(it) }
                selectedPaths.clear()
                onImagesSelected(emptyList())
            }
        )
    }
}

/**
 * 图片选择器状态
 */
class ImagePickerState(
    val selectedPaths: MutableList<String>,
    val pickImages: () -> Unit,
    val removeImage: (String) -> Unit,
    val clearAll: () -> Unit
)
