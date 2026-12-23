package info.firozansari.cleanarchitecture.core.domain.usecase

import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.model.DashboardSummary
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.TaskWithAssignee
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Combines team and task streams into an aggregated [DashboardSummary].
 *
 * Demonstrates cross-domain orchestration in the pure Kotlin domain layer without coupling any feature module to
 * another feature module.
 */
public class ObserveDashboardSummaryUseCase
@Inject
constructor(
    private val userRepository: UserRepository,
    private val taskRepository: TaskRepository,
) {
    public operator fun invoke(): Flow<DashboardSummary> =
        combine(
            userRepository.observeUsers(),
            taskRepository.observeTasks(),
        ) { users, tasks ->
            val usersById = users.associateBy { it.id }
            val todoCount = tasks.count { it.status == TaskStatus.TODO }
            val inProgressCount = tasks.count { it.status == TaskStatus.IN_PROGRESS }
            val doneCount = tasks.count { it.status == TaskStatus.DONE }
            val completionPercent =
                if (tasks.isEmpty()) {
                    0
                } else {
                    (doneCount * PERCENT_SCALE) / tasks.size
                }

            val highPriorityOpenTasks =
                tasks
                    .filter { it.priority == TaskPriority.HIGH && it.status != TaskStatus.DONE }
                    .sortedByDescending { it.updatedAtEpochMillis }
                    .take(MAX_FOCUS_TASKS)
                    .map { task ->
                        TaskWithAssignee(
                            task = task,
                            assignee = task.assigneeId?.let(usersById::get),
                        )
                    }

            val favoriteUsers = users.filter { it.isFavorite }.sortedBy { it.fullName.lowercase() }

            DashboardSummary(
                totalUsers = users.size,
                favoriteUsersCount = favoriteUsers.size,
                totalTasks = tasks.size,
                todoCount = todoCount,
                inProgressCount = inProgressCount,
                doneCount = doneCount,
                completionPercent = completionPercent,
                highPriorityOpenTasks = highPriorityOpenTasks,
                favoriteUsers = favoriteUsers,
            )
        }

    private companion object {
        const val PERCENT_SCALE = 100
        const val MAX_FOCUS_TASKS = 5
    }
}
