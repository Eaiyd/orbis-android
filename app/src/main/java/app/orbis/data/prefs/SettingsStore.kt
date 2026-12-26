package app.orbis.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.orbis.domain.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "orbis_settings")

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val dynamicColorKey = booleanPreferencesKey("dynamic_color")
    private val autoSaveKey = booleanPreferencesKey("auto_save_media")
    private val activeProfileKey = stringPreferencesKey("active_profile_id")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        runCatching { ThemeMode.valueOf(prefs[themeKey] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }
    val dynamicColor: Flow<Boolean> = context.dataStore.data.map { it[dynamicColorKey] ?: true }
    val autoSaveMedia: Flow<Boolean> = context.dataStore.data.map { it[autoSaveKey] ?: false }
    val activeProfileId: Flow<String?> = context.dataStore.data.map { it[activeProfileKey] }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }
    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[dynamicColorKey] = enabled }
    }
    suspend fun setAutoSaveMedia(enabled: Boolean) {
        context.dataStore.edit { it[autoSaveKey] = enabled }
    }
    suspend fun setActiveProfileId(id: String?) {
        context.dataStore.edit {
            if (id == null) it.remove(activeProfileKey) else it[activeProfileKey] = id
        }
    }
    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
