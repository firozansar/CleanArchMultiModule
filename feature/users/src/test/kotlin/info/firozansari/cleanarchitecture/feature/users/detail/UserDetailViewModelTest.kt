package info.firozansari.cleanarchitecture.feature.users.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.domain.usecase.DeleteUserUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUserDetailUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ToggleUserFavoriteUseCase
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

class UserDetailViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        userId: Long = TestFixtures.amina.id,
        userRepo: FakeUserRepository = FakeUserRepository(TestFixtures.sampleUsers),
        taskRepo: FakeTaskRepository = FakeTaskRepository(TestFixtures.sampleTasks),
    ): UserDetailViewModel =
        UserDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf(UserDetailViewModel.ARG_USER_ID to userId)),
            observeUserDetail = ObserveUserDetailUseCase(userRepo, taskRepo),
            toggleUserFavorite = ToggleUserFavoriteUseCase(userRepo),
            deleteUser = DeleteUserUseCase(userRepo),
            updateTaskStatus = UpdateTaskStatusUseCase(taskRepo, FakeTimeProvider()),
        )

    @Test
    fun `loads user profile with assigned tasks and toggles favorite`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.notFound).isFalse()
        assertThat(state.detail?.user).isEqualTo(TestFixtures.amina)
        assertThat(state.detail?.assignedTasks).hasSize(2)

        viewModel.onIntent(UserDetailContract.Intent.ToggleFavorite)
        advanceUntilIdle()
        assertThat(viewModel.state.value.detail?.user?.isFavorite).isFalse()
    }

    @Test
    fun `cycling assigned task status emits confirmation message`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(
                UserDetailContract.Intent.CycleTaskStatus(
                    taskId = TestFixtures.highPriorityTodo.id,
                    currentStatus = TaskStatus.TODO,
                ),
            )
            assertThat(awaitItem())
                .isEqualTo(
                    UserDetailContract.Effect.ShowMessage("Task moved to In Progress"),
                )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `confirming delete removes user and emits NavigateBack effect`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(UserDetailContract.Intent.RequestDelete)
        assertThat(viewModel.state.value.showDeleteDialog).isTrue()

        viewModel.effects.test {
            viewModel.onIntent(UserDetailContract.Intent.ConfirmDelete)
            assertThat(awaitItem()).isEqualTo(UserDetailContract.Effect.NavigateBack)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `missing user sets notFound flag`() = runTest {
        val viewModel = createViewModel(userId = 999L)
        advanceUntilIdle()

        assertThat(viewModel.state.value.isLoading).isFalse()
        assertThat(viewModel.state.value.notFound).isTrue()
        assertThat(viewModel.state.value.detail).isNull()
    }
}
