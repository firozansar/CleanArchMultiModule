package info.firozansari.cleanarchitecture.feature.tasks

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.domain.usecase.DeleteTaskUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveTasksUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUserPreferencesUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUsersUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.SaveTaskUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateTaskStatusUseCase
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.UserPreferences
import info.firozansari.cleanarchitecture.core.testing.FakePreferencesRepository
import info.firozansari.cleanarchitecture.core.testing.FakeTaskRepository
import info.firozansari.cleanarchitecture.core.testing.FakeTimeProvider
import info.firozansari.cleanarchitecture.core.testing.FakeUserRepository
import info.firozansari.cleanarchitecture.core.testing.MainDispatcherRule
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class TaskListViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        taskRepo: FakeTaskRepository = FakeTaskRepository(TestFixtures.sampleTasks),
        userRepo: FakeUserRepository = FakeUserRepository(TestFixtures.sampleUsers),
        prefsRepo: FakePreferencesRepository =
            FakePreferencesRepository(
                UserPreferences(compactTaskCards = true),
            ),
    ): TaskListViewModel =
        TaskListViewModel(
            observeTasks = ObserveTasksUseCase(taskRepo, userRepo),
            observeUsers = ObserveUsersUseCase(userRepo),
            observeUserPreferences = ObserveUserPreferencesUseCase(prefsRepo),
            saveTask = SaveTaskUseCase(taskRepo, FakeTimeProvider()),
            updateTaskStatus = UpdateTaskStatusUseCase(taskRepo, FakeTimeProvider()),
            deleteTask = DeleteTaskUseCase(taskRepo),
        )

    @Test
    fun `loads tasks, assignees, preferences, and supports filtering`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertThat(viewModel.state.value.isLoading).isFalse()
        assertThat(viewModel.state.value.tasks).hasSize(3)
        assertThat(viewModel.state.value.availableAssignees).hasSize(3)
        assertThat(viewModel.state.value.compactCards).isTrue()

        viewModel.onIntent(TaskListContract.Intent.StatusFilterSelected(TaskStatus.TODO))
        advanceUntilIdle()
        assertThat(viewModel.state.value.tasks.map { it.task }).containsExactly(TestFixtures.highPriorityTodo)

        viewModel.onIntent(TaskListContract.Intent.PriorityFilterSelected(TaskPriority.LOW))
        advanceUntilIdle()
        assertThat(viewModel.state.value.tasks).isEmpty()
    }

    @Test
    fun `create and edit task flows validate and persist changes`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(TaskListContract.Intent.OpenCreateTaskDialog)
        viewModel.onIntent(TaskListContract.Intent.EditorTitleChanged("No"))
        viewModel.onIntent(TaskListContract.Intent.SaveTask)
        advanceUntilIdle()
        assertThat(viewModel.state.value.editor?.validationError).isNotNull()

        viewModel.effects.test {
            viewModel.onIntent(TaskListContract.Intent.EditorTitleChanged("Ship v2 release"))
            viewModel.onIntent(TaskListContract.Intent.EditorDescriptionChanged("Publish release notes"))
            viewModel.onIntent(TaskListContract.Intent.EditorPriorityChanged(TaskPriority.HIGH))
            viewModel.onIntent(TaskListContract.Intent.EditorAssigneeChanged(TestFixtures.amina.id))
            viewModel.onIntent(TaskListContract.Intent.SaveTask)

            assertThat(awaitItem()).isEqualTo(TaskListContract.Effect.ShowMessage("Task created."))
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(viewModel.state.value.tasks.map { it.task.title }).contains("Ship v2 release")
    }

    @Test
    fun `deleting task emits Undo effect and undoing restores task`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val target = TestFixtures.doneLow
        viewModel.effects.test {
            viewModel.onIntent(TaskListContract.Intent.DeleteTask(target))
            assertThat(awaitItem()).isEqualTo(TaskListContract.Effect.ShowUndoDelete(target))

            assertThat(viewModel.state.value.tasks.map { it.task.id }).doesNotContain(target.id)

            viewModel.onIntent(TaskListContract.Intent.UndoDeleteTask(target))
            assertThat(awaitItem()).isEqualTo(TaskListContract.Effect.ShowMessage("Task restored."))
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(viewModel.state.value.tasks.map { it.task.title }).contains(target.title)
    }
}
