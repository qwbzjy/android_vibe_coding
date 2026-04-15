package com.notes.local.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

/**
 * 配置项键值
 */
object PreferencesKeys {
    val REVIEW_ENABLED = booleanPreferencesKey("review_enabled")
    val REVIEW_TIME = stringPreferencesKey("review_time")
    val LAST_EXPORT_TIME = longPreferencesKey("last_export_time")
}

/**
 * 应用设置数据类
 */
data class AppSettings(
    val reviewEnabled: Boolean = false,
    val reviewTime: String = "20:00",
    val lastExportTime: Long = 0L
)

/**
 * 设置 DataStore 管理器
 */
class SettingsDataStore(private val context: Context) {
    
    val settingsFlow: Flow<AppSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            AppSettings(
                reviewEnabled = preferences[PreferencesKeys.REVIEW_ENABLED] ?: false,
                reviewTime = preferences[PreferencesKeys.REVIEW_TIME] ?: "20:00",
                lastExportTime = preferences[PreferencesKeys.LAST_EXPORT_TIME] ?: 0L
            )
        }
    
    suspend fun updateReviewEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.REVIEW_ENABLED] = enabled
        }
    }
    
    suspend fun updateReviewTime(time: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.REVIEW_TIME] = time
        }
    }
    
    suspend fun updateLastExportTime(time: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_EXPORT_TIME] = time
        }
    }
}
