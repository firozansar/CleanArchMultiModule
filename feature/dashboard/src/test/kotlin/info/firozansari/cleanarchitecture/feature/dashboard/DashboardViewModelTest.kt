package info.firozansari.cleanarchitecture.feature.dashboard

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveDashboardSummaryUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateTaskStatusUseCase
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.testing.FakeTaskRepository
import info.firozansari.cleanarchitecture.core.testing.FakeTimeProvider
import info.firozansari.cleanarchitecture.core.testing.FakeUserRepository
import info.firozansari.cleanarchitecture.core.testing.MainDispatcherRule
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class DashboardViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        userRepo: FakeUserRepository = FakeUserRepository(TestFixtures.sampleUsers),
        taskRepo: FakeTaskRepository = FakeTaskRepository(TestFixtures.sampleTasks),
    ): DashboardViewModel =
        DashboardViewModel(
            observeDashboardSummary = ObserveDashboardSummaryUseCase(userRepo, taskRepo),
            updateTaskStatus = UpdateTaskStatusUseCase(taskRepo, FakeTimeProvider()),
        )

    @Test
    fun `loads dashboard summary reactively`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.errorMessage).isNull()
        assertThat(state.summary?.totalUsers).isEqualTo(3)
        assertThat(state.summary?.totalTasks).isEqualTo(3)
        assertThat(state.summary?.completionPercent).isEqualTo(33)
    }

    @Test
    fun `cycling task status updates summary and emits snackbar effect`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(
                DashboardContract.Intent.CycleTaskStatus(
                    taskId = TestFixtures.highPriorityTodo.id,
                    currentStatus = TaskStatus.TODO,
                ),
            )
            assertThat(awaitItem())
                .isEqualTo(
                    DashboardContract.Effect.ShowMessage("Moved to In Progress"),
                )
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(viewModel.state.value.summary?.inProgressCount).isEqualTo(2)
    }

    @Test
    fun `navigation intents emit corresponding one-shot effects`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(DashboardContract.Intent.ViewAllTasksClicked)
            assertThat(awaitItem()).isEqualTo(DashboardContract.Effect.NavigateToTasks)

            viewModel.onIntent(DashboardContract.Intent.ViewAllUsersClicked)
            assertThat(awaitItem()).isEqualTo(DashboardContract.Effect.NavigateToUsers)

            viewModel.onIntent(DashboardContract.Intent.UserClicked(TestFixtures.amina.id))
            assertThat(awaitItem())
                .isEqualTo(
                    DashboardContract.Effect.NavigateToUserDetail(TestFixtures.amina.id),
                )
            cancelAndIgnoreRemainingEvents()
        }
    }
}
