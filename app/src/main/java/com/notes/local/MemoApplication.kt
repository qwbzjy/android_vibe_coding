package com.notes.local

import android.app.Application
import com.notes.local.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class MemoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 初始化 Koin 依赖注入
        startKoin {
            androidLogger()
            androidContext(this@MemoApplication)
            modules(appModule)
        }
    }
}
