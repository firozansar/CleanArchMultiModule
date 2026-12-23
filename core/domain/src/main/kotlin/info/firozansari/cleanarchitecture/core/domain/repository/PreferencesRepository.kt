package info.firozansari.cleanarchitecture.core.domain.repository

import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Domain boundary for persisted application preferences.
 */
public interface PreferencesRepository {
    /** Emits the latest [UserPreferences] whenever a setting changes. */
    public fun observePreferences(): Flow<UserPreferences>

    /** Persists the selected [themeMode]. */
    public suspend fun setThemeMode(themeMode: ThemeMode): AppResult<Unit>

    /** Persists whether task cards should use compact spacing. */
    public suspend fun setCompactTaskCards(enabled: Boolean): AppResult<Unit>
}
