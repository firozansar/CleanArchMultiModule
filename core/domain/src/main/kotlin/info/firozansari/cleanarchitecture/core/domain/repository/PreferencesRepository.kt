package info.firozansari.cleanarchitecture.core.domain.repository

import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Domain boundary for persisted application preferences.
 */
interface PreferencesRepository {
    /** Emits the latest [UserPreferences] whenever a setting changes. */
    fun observePreferences(): Flow<UserPreferences>

    /** Persists the selected [themeMode]. */
    suspend fun setThemeMode(themeMode: ThemeMode): AppResult<Unit>

    /** Persists whether task cards should use compact spacing. */
    suspend fun setCompactTaskCards(enabled: Boolean): AppResult<Unit>
}
