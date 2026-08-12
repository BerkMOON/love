package com.berkmoon.love.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.berkmoon.love.domain.model.AppSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

@Singleton
class SettingsDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val BACKGROUND_IMAGE_PATH = stringPreferencesKey("background_image_path")
        val WIDGET_ANNIVERSARY_ID = longPreferencesKey("widget_anniversary_id")
        val ONBOARDING_SHOWN = booleanPreferencesKey("onboarding_shown")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            backgroundImagePath = prefs[Keys.BACKGROUND_IMAGE_PATH],
            widgetAnniversaryId = prefs[Keys.WIDGET_ANNIVERSARY_ID],
            onboardingShown = prefs[Keys.ONBOARDING_SHOWN] ?: false
        )
    }

    suspend fun setBackgroundPath(path: String?) {
        context.settingsDataStore.edit { prefs ->
            if (path == null) {
                prefs.remove(Keys.BACKGROUND_IMAGE_PATH)
            } else {
                prefs[Keys.BACKGROUND_IMAGE_PATH] = path
            }
        }
    }

    suspend fun setWidgetAnniversaryId(id: Long?) {
        context.settingsDataStore.edit { prefs ->
            if (id == null) {
                prefs.remove(Keys.WIDGET_ANNIVERSARY_ID)
            } else {
                prefs[Keys.WIDGET_ANNIVERSARY_ID] = id
            }
        }
    }

    suspend fun setOnboardingShown(shown: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_SHOWN] = shown
        }
    }
}
