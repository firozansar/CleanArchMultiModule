package info.firozansari.cleanarchitecture.feature.settings

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUserPreferencesUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ResetSampleDataUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateCompactModeUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateThemeModeUseCase
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.testing.FakePreferencesRepository
import info.firozansari.cleanarchitecture.core.testing.FakeUserRepository
import info.firozansari.cleanarchitecture.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        prefsRepo: FakePreferencesRepository = FakePreferencesRepository(),
        userRepo: FakeUserRepository = FakeUserRepository(),
    ): SettingsViewModel =
        SettingsViewModel(
            observeUserPreferences = ObserveUserPreferencesUseCase(prefsRepo),
            updateThemeMode = UpdateThemeModeUseCase(prefsRepo),
            updateCompactMode = UpdateCompactModeUseCase(prefsRepo),
            resetSampleData = ResetSampleDataUseCase(userRepo),
        )

    @Test
    fun `selecting theme mode and compact layout updates state reactively`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(SettingsContract.Intent.SelectThemeMode(ThemeMode.DARK))
        viewModel.onIntent(SettingsContract.Intent.ToggleCompactTaskCards(true))
        advanceUntilIdle()

        assertThat(viewModel.state.value.themeMode).isEqualTo(ThemeMode.DARK)
        assertThat(viewModel.state.value.compactTaskCards).isTrue()
    }

    @Test
    fun `confirming reset sample data invokes repository and emits message`() = runTest {
        val userRepo = FakeUserRepository()
        val viewModel = createViewModel(userRepo = userRepo)
        advanceUntilIdle()

        viewModel.onIntent(SettingsContract.Intent.RequestResetSampleData)
        assertThat(viewModel.state.value.showResetDialog).isTrue()

        viewModel.effects.test {
            viewModel.onIntent(SettingsContract.Intent.ConfirmResetSampleData)
            assertThat(awaitItem())
                .isEqualTo(
                    SettingsContract.Effect.ShowMessage("Sample workspace data restored."),
                )
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(viewModel.state.value.showResetDialog).isFalse()
        assertThat(userRepo.resetCallCount).isEqualTo(1)
    }

    @Test
    fun `storage failure during reset emits error message`() = runTest {
        val userRepo =
            FakeUserRepository().apply {
                forcedError = AppError.Storage("Disk full")
            }
        val viewModel = createViewModel(userRepo = userRepo)
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(SettingsContract.Intent.ConfirmResetSampleData)
            assertThat(awaitItem()).isEqualTo(SettingsContract.Effect.ShowMessage("Disk full"))
            cancelAndIgnoreRemainingEvents()
        }
    }
}
