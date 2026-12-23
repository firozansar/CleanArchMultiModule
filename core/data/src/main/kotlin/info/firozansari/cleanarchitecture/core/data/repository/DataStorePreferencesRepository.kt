package info.firozansari.cleanarchitecture.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.common.DispatcherProvider
import info.firozansari.cleanarchitecture.core.common.runAppCatching
import info.firozansari.cleanarchitecture.core.domain.repository.PreferencesRepository
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.model.UserPreferences
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** [PreferencesRepository] implementation backed by Jetpack Preferences DataStore. */
@Singleton
internal class DataStorePreferencesRepository
@Inject
constructor(
    private val dataStore: DataStore<Preferences>,
    private val dispatchers: DispatcherProvider,
) : PreferencesRepository {

    override fun observePreferences(): Flow<UserPreferences> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { prefs ->
                val themeName = prefs[KEY_THEME_MODE]
                val themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM
                val compactTaskCards = prefs[KEY_COMPACT_TASK_CARDS] ?: false
                UserPreferences(
                    themeMode = themeMode,
                    compactTaskCards = compactTaskCards,
                )
            }

    override suspend fun setThemeMode(themeMode: ThemeMode): AppResult<Unit> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to save theme preference.",
                        cause = throwable,
                    )
                },
            ) {
                dataStore.edit { prefs ->
                    prefs[KEY_THEME_MODE] = themeMode.name
                }
                Unit
            }
        }

    override suspend fun setCompactTaskCards(enabled: Boolean): AppResult<Unit> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to save layout preference.",
                        cause = throwable,
                    )
                },
            ) {
                dataStore.edit { prefs ->
                    prefs[KEY_COMPACT_TASK_CARDS] = enabled
                }
                Unit
            }
        }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_COMPACT_TASK_CARDS = booleanPreferencesKey("compact_task_cards")
    }
}
