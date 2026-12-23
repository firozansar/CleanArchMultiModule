package info.firozansari.cleanarchitecture.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.testing.FakeTaskRepository
import info.firozansari.cleanarchitecture.core.testing.FakeTimeProvider
import info.firozansari.cleanarchitecture.core.testing.FakeUserRepository
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class TaskUseCasesTest {

    @Test
    fun `ObserveTasksUseCase enriches assignees, filters, and orders open tasks before done`() = runTest {
        val taskRepo = FakeTaskRepository(TestFixtures.sampleTasks)
        val userRepo = FakeUserRepository(TestFixtures.sampleUsers)
        val useCase = ObserveTasksUseCase(taskRepo, userRepo)

        val all = useCase().first()
        assertThat(all.map { it.task.id })
            .containsExactly(
                TestFixtures.highPriorityTodo.id,
                TestFixtures.inProgressMedium.id,
                TestFixtures.doneLow.id,
            )
            .inOrder()
        assertThat(all.first().assignee).isEqualTo(TestFixtures.amina)

        val filtered =
            useCase(
                    TaskFilter(
                        query = "contrast",
                        status = TaskStatus.IN_PROGRESS,
                        priority = TaskPriority.MEDIUM,
                        assigneeId = TestFixtures.marcus.id,
                    ),
                )
                .first()
        assertThat(filtered).hasSize(1)
        assertThat(filtered.single().task).isEqualTo(TestFixtures.inProgressMedium)
    }

    @Test
    fun `SaveTaskUseCase rejects short titles and stamps timestamps on valid tasks`() = runTest {
        val taskRepo = FakeTaskRepository()
        val time = FakeTimeProvider(currentTimeMillis = 50_000L)
        val useCase = SaveTaskUseCase(taskRepo, time)

        val invalid = useCase(Task(title = "Hi"))
        assertThat(invalid.errorOrNull()).isInstanceOf(AppError.Validation::class.java)

        val valid =
            useCase(
                Task(
                    title = "  Add Kover checks  ",
                    description = "  Enforce 70% threshold  ",
                ),
            )
        assertThat(valid).isInstanceOf(AppResult.Success::class.java)
        val persisted = taskRepo.observeTasks().first().single()
        assertThat(persisted.title).isEqualTo("Add Kover checks")
        assertThat(persisted.description).isEqualTo("Enforce 70% threshold")
        assertThat(persisted.createdAtEpochMillis).isEqualTo(50_000L)
        assertThat(persisted.updatedAtEpochMillis).isEqualTo(50_000L)
    }

    @Test
    fun `UpdateTaskStatusUseCase and DeleteTaskUseCase mutate task repository`() = runTest {
        val taskRepo = FakeTaskRepository(TestFixtures.sampleTasks)
        val time = FakeTimeProvider(currentTimeMillis = 77_000L)
        val updateStatus = UpdateTaskStatusUseCase(taskRepo, time)
        val deleteTask = DeleteTaskUseCase(taskRepo)

        val updateResult = updateStatus(TestFixtures.highPriorityTodo.id, TaskStatus.DONE)
        assertThat(updateResult).isEqualTo(AppResult.Success(Unit))
        val updated = taskRepo.observeTaskById(TestFixtures.highPriorityTodo.id).first()
        assertThat(updated?.status).isEqualTo(TaskStatus.DONE)
        assertThat(updated?.updatedAtEpochMillis).isEqualTo(77_000L)

        assertThat(deleteTask(TestFixtures.highPriorityTodo.id)).isEqualTo(AppResult.Success(Unit))
        assertThat(taskRepo.observeTaskById(TestFixtures.highPriorityTodo.id).first()).isNull()
    }
}
