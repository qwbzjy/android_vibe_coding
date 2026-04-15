package com.notes.local.domain.mapper

import com.notes.local.core.database.entity.NoteEntity
import com.notes.local.core.database.entity.TagEntity
import com.notes.local.domain.model.NoteModel
import com.notes.local.domain.model.TagModel

/**
 * 笔记 Entity <-> Model 转换
 */
fun NoteEntity.toModel(): NoteModel {
    return NoteModel(
        id = id,
        content = content,
        createTime = createTime,
        updateTime = updateTime,
        tagList = tagList,
        imagePathList = imagePathList,
        isReviewed = isReviewed
    )
}

@JvmName("noteToModelList")
fun List<NoteEntity>.toModelList(): List<NoteModel> {
    return map { it.toModel() }
}

/**
 * 标签 Entity <-> Model 转换
 */
fun TagEntity.toModel(): TagModel {
    return TagModel(
        name = name,
        noteCount = noteCount,
        createTime = createTime
    )
}

@JvmName("tagToModelList")
fun List<TagEntity>.toModelList(): List<TagModel> {
    return map { it.toModel() }
}
