package info.firozansari.cleanarchitecture.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.testing.FakePreferencesRepository
import info.firozansari.cleanarchitecture.core.testing.FakeTaskRepository
import info.firozansari.cleanarchitecture.core.testing.FakeUserRepository
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DashboardAndSettingsUseCasesTest {

    @Test
    fun `ObserveDashboardSummaryUseCase computes counts, completion percent, and focus items`() = runTest {
        val userRepo = FakeUserRepository(TestFixtures.sampleUsers)
        val taskRepo = FakeTaskRepository(TestFixtures.sampleTasks)
        val useCase = ObserveDashboardSummaryUseCase(userRepo, taskRepo)

        val summary = useCase().first()

        assertThat(summary.totalUsers).isEqualTo(3)
        assertThat(summary.favoriteUsersCount).isEqualTo(2)
        assertThat(summary.totalTasks).isEqualTo(3)
        assertThat(summary.todoCount).isEqualTo(1)
        assertThat(summary.inProgressCount).isEqualTo(1)
        assertThat(summary.doneCount).isEqualTo(1)
        assertThat(summary.completionPercent).isEqualTo(33)
        assertThat(summary.highPriorityOpenTasks.map { it.task }).containsExactly(TestFixtures.highPriorityTodo)
        assertThat(summary.favoriteUsers).containsExactly(TestFixtures.amina, TestFixtures.sofia).inOrder()
    }

    @Test
    fun `ObserveDashboardSummaryUseCase handles empty workspace without division by zero`() = runTest {
        val useCase = ObserveDashboardSummaryUseCase(FakeUserRepository(), FakeTaskRepository())

        val summary = useCase().first()

        assertThat(summary.totalTasks).isEqualTo(0)
        assertThat(summary.completionPercent).isEqualTo(0)
        assertThat(summary.highPriorityOpenTasks).isEmpty()
    }

    @Test
    fun `settings use cases update preferences and reset sample data`() = runTest {
        val prefsRepo = FakePreferencesRepository()
        val userRepo = FakeUserRepository()

        val observePrefs = ObserveUserPreferencesUseCase(prefsRepo)
        val updateTheme = UpdateThemeModeUseCase(prefsRepo)
        val updateCompact = UpdateCompactModeUseCase(prefsRepo)
        val resetData = ResetSampleDataUseCase(userRepo)

        assertThat(updateTheme(ThemeMode.DARK)).isEqualTo(AppResult.Success(Unit))
        assertThat(updateCompact(true)).isEqualTo(AppResult.Success(Unit))
        assertThat(resetData()).isEqualTo(AppResult.Success(Unit))

        val prefs = observePrefs().first()
        assertThat(prefs.themeMode).isEqualTo(ThemeMode.DARK)
        assertThat(prefs.compactTaskCards).isTrue()
        assertThat(userRepo.resetCallCount).isEqualTo(1)
    }
}
