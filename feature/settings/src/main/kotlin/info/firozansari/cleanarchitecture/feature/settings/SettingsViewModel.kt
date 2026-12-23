package info.firozansari.cleanarchitecture.feature.settings

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import info.firozansari.cleanarchitecture.core.common.onFailure
import info.firozansari.cleanarchitecture.core.common.onSuccess
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUserPreferencesUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ResetSampleDataUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateCompactModeUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateThemeModeUseCase
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.mvi.MviViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/** MVI ViewModel managing application preferences and demo dataset resets. */
@HiltViewModel
class SettingsViewModel
@Inject
constructor(
    private val observeUserPreferences: ObserveUserPreferencesUseCase,
    private val updateThemeMode: UpdateThemeModeUseCase,
    private val updateCompactMode: UpdateCompactModeUseCase,
    private val resetSampleData: ResetSampleDataUseCase,
) :
    MviViewModel<SettingsContract.State, SettingsContract.Intent, SettingsContract.Effect>(
        initialState = SettingsContract.State(),
    ) {
    init {
        viewModelScope.launch {
            observeUserPreferences().collect { preferences ->
                updateState {
                    copy(
                        themeMode = preferences.themeMode,
                        compactTaskCards = preferences.compactTaskCards,
                    )
                }
            }
        }
    }

    override fun onIntent(intent: SettingsContract.Intent) {
        when (intent) {
            is SettingsContract.Intent.SelectThemeMode -> saveThemeMode(intent.themeMode)
            is SettingsContract.Intent.ToggleCompactTaskCards -> saveCompactMode(intent.enabled)
            SettingsContract.Intent.RequestResetSampleData -> updateState { copy(showResetDialog = true) }
            SettingsContract.Intent.DismissResetDialog -> updateState { copy(showResetDialog = false) }
            SettingsContract.Intent.ConfirmResetSampleData -> performReset()
        }
    }

    private fun saveThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            updateThemeMode(themeMode).onFailure { error ->
                emitEffect(SettingsContract.Effect.ShowMessage(error.message))
            }
        }
    }

    private fun saveCompactMode(enabled: Boolean) {
        viewModelScope.launch {
            updateCompactMode(enabled).onFailure { error ->
                emitEffect(SettingsContract.Effect.ShowMessage(error.message))
            }
        }
    }

    private fun performReset() {
        viewModelScope.launch {
            updateState { copy(showResetDialog = false, isResettingData = true) }
            resetSampleData()
                .onSuccess {
                    emitEffect(SettingsContract.Effect.ShowMessage("Sample workspace data restored."))
                }
                .onFailure { error ->
                    emitEffect(SettingsContract.Effect.ShowMessage(error.message))
                }
            updateState { copy(isResettingData = false) }
        }
    }
}
