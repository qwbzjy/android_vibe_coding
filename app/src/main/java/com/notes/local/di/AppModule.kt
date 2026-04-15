package com.notes.local.di

import com.notes.local.core.datastore.SettingsDataStore
import com.notes.local.core.database.MemoDatabase
import com.notes.local.core.database.dao.NoteDao
import com.notes.local.core.database.dao.TagDao
import com.notes.local.data.repository.NoteRepository
import com.notes.local.data.repository.NoteRepositoryImpl
import com.notes.local.data.repository.TagRepository
import com.notes.local.data.repository.TagRepositoryImpl
import com.notes.local.domain.usecase.*
import com.notes.local.feature.detail.DetailViewModel
import com.notes.local.feature.editor.EditorViewModel
import com.notes.local.feature.home.HomeViewModel
import com.notes.local.feature.review.DailyReviewViewModel
import com.notes.local.feature.settings.SettingsViewModel
import com.notes.local.feature.tags.TagManagerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * 应用级依赖注入模块
 */
val appModule = module {
    // Database
    single { MemoDatabase.getInstance(androidContext()) }
    
    // DAOs
    single<NoteDao> { get<MemoDatabase>().noteDao() }
    single<TagDao> { get<MemoDatabase>().tagDao() }
    
    // DataStore
    single { SettingsDataStore(androidContext()) }
    
    // Repositories
    single<NoteRepository> { NoteRepositoryImpl(get(), get()) }
    single<TagRepository> { TagRepositoryImpl(get()) }
    
    // UseCases
    factory { GetAllNotesUseCase(get()) }
    factory { GetNoteByIdUseCase(get()) }
    factory { SaveNoteUseCase(get()) }
    factory { DeleteNoteUseCase(get()) }
    factory { GetDailyReviewNotesUseCase(get()) }
    factory { MarkNoteAsReviewedUseCase(get()) }
    factory { ClearAllDataUseCase(get()) }
    factory { GetAllTagsUseCase(get()) }
    factory { DeleteTagUseCase(get()) }
    factory { ExportNotesUseCase(get(), androidContext()) }
    factory { ImportNotesUseCase(get(), androidContext()) }
    
    // ViewModels
    viewModel { HomeViewModel(get(), get(), get(), get()) }
    viewModel { EditorViewModel(get(), get(), get()) }
    viewModel { DetailViewModel(get(), get()) }
    viewModel { TagManagerViewModel(get(), get(), get()) }
    viewModel { DailyReviewViewModel(get(), get()) }
    viewModel { SettingsViewModel(get(), get(), get(), get()) }
}
