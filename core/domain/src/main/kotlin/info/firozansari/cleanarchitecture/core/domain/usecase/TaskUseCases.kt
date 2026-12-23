package info.firozansari.cleanarchitecture.core.domain.usecase

import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.common.TimeProvider
import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.TaskWithAssignee
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Filter criteria applied by [ObserveTasksUseCase]. */
public data class TaskFilter(
    public val query: String = "",
    public val status: TaskStatus? = null,
    public val priority: TaskPriority? = null,
    public val assigneeId: Long? = null,
)

/**
 * Observes tasks enriched with their assigned [info.firozansari.cleanarchitecture.core.model.User], applying
 * [TaskFilter] and ordering active, higher-priority tasks first.
 */
public class ObserveTasksUseCase
@Inject
constructor(
    private val taskRepository: TaskRepository,
    private val userRepository: UserRepository,
) {
    public operator fun invoke(filter: TaskFilter = TaskFilter()): Flow<List<TaskWithAssignee>> =
        combine(
            taskRepository.observeTasks(),
            userRepository.observeUsers(),
        ) { tasks, users ->
            val usersById = users.associateBy { it.id }
            val normalizedQuery = filter.query.trim().lowercase()

            tasks
                .filter { task ->
                    val matchesQuery =
                        normalizedQuery.isEmpty() ||
                            task.title.lowercase().contains(normalizedQuery) ||
                            task.description.lowercase().contains(normalizedQuery)
                    val matchesStatus = filter.status == null || task.status == filter.status
                    val matchesPriority = filter.priority == null || task.priority == filter.priority
                    val matchesAssignee = filter.assigneeId == null || task.assigneeId == filter.assigneeId
                    matchesQuery && matchesStatus && matchesPriority && matchesAssignee
                }
                .sortedWith(
                    compareBy<Task> { it.status == TaskStatus.DONE }
                        .thenBy { it.status.ordinal }
                        .thenByDescending { it.priority.sortWeight }
                        .thenByDescending { it.updatedAtEpochMillis },
                )
                .map { task ->
                    TaskWithAssignee(
                        task = task,
                        assignee = task.assigneeId?.let(usersById::get),
                    )
                }
        }
}

/** Validates and persists a new or edited [Task], updating audit timestamps automatically. */
public class SaveTaskUseCase
@Inject
constructor(
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
) {
    public suspend operator fun invoke(task: Task): AppResult<Long> {
        val trimmedTitle = task.title.trim()
        if (trimmedTitle.length < MIN_TITLE_LENGTH) {
            return AppResult.Failure(
                AppError.Validation("Task title must be at least $MIN_TITLE_LENGTH characters."),
            )
        }

        val now = timeProvider.nowEpochMillis()
        val sanitizedTask =
            task.copy(
                title = trimmedTitle,
                description = task.description.trim(),
                createdAtEpochMillis = if (task.createdAtEpochMillis == 0L) now else task.createdAtEpochMillis,
                updatedAtEpochMillis = now,
            )
        return taskRepository.upsertTask(sanitizedTask)
    }

    private companion object {
        const val MIN_TITLE_LENGTH = 3
    }
}

/** Transitions a task to a new [TaskStatus] and stamps the update time. */
public class UpdateTaskStatusUseCase
@Inject
constructor(
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider,
) {
    public suspend operator fun invoke(taskId: Long, newStatus: TaskStatus): AppResult<Unit> =
        taskRepository.updateTaskStatus(
            taskId = taskId,
            status = newStatus,
            updatedAtEpochMillis = timeProvider.nowEpochMillis(),
        )
}

/** Deletes a task by [taskId]. */
public class DeleteTaskUseCase @Inject constructor(private val taskRepository: TaskRepository) {
    public suspend operator fun invoke(taskId: Long): AppResult<Unit> = taskRepository.deleteTask(taskId)
}
