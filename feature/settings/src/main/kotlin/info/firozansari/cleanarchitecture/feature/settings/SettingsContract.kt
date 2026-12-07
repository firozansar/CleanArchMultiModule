package info.firozansari.cleanarchitecture.feature.settings

import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.mvi.UiEffect
import info.firozansari.cleanarchitecture.core.mvi.UiIntent
import info.firozansari.cleanarchitecture.core.mvi.UiState

/**
 * MVI contract for the Settings feature.
 */
object SettingsContract {
    /** Immutable state rendered by [SettingsScreen]. */
    data class State(
        val themeMode: ThemeMode = ThemeMode.SYSTEM,
        val compactTaskCards: Boolean = false,
        val showResetDialog: Boolean = false,
        val isResettingData: Boolean = false,
    ) : UiState

    /** User intents dispatched from [SettingsScreen]. */
    sealed interface Intent : UiIntent {
        data class SelectThemeMode(
            val themeMode: ThemeMode,
        ) : Intent

        data class ToggleCompactTaskCards(
            val enabled: Boolean,
        ) : Intent

        data object RequestResetSampleData : Intent

        data object DismissResetDialog : Intent

        data object ConfirmResetSampleData : Intent
    }

    /** One-off side effects emitted by [SettingsViewModel]. */
    sealed interface Effect : UiEffect {
        data class ShowMessage(
            val message: String,
        ) : Effect
    }
}
