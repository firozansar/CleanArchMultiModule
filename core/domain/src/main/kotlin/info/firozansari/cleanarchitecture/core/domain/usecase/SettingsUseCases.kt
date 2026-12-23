package info.firozansari.cleanarchitecture.core.domain.usecase

import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.domain.repository.PreferencesRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.model.UserPreferences
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/**
 * Observes persisted [UserPreferences].
 */
public class ObserveUserPreferencesUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    public operator fun invoke(): Flow<UserPreferences> = preferencesRepository.observePreferences()
}

/**
 * Updates the persisted [ThemeMode] preference.
 */
public class UpdateThemeModeUseCase @Inject constructor(private val preferencesRepository: PreferencesRepository) {
    public suspend operator fun invoke(themeMode: ThemeMode): AppResult<Unit> =
        preferencesRepository.setThemeMode(themeMode)
}

/**
 * Updates whether task cards are rendered in compact density.
 */
public class UpdateCompactModeUseCase @Inject constructor(private val preferencesRepository: PreferencesRepository) {
    public suspend operator fun invoke(enabled: Boolean): AppResult<Unit> =
        preferencesRepository.setCompactTaskCards(enabled)
}

/**
 * Resets local database tables back to the built-in showcase sample dataset.
 */
public class ResetSampleDataUseCase @Inject constructor(private val userRepository: UserRepository) {
    public suspend operator fun invoke(): AppResult<Unit> = userRepository.resetSampleData()
}
