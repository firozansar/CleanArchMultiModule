package info.firozansari.cleanarchitecture.core.domain.repository

import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import kotlinx.coroutines.flow.Flow

/**
 * Domain boundary for reading and mutating workspace tasks.
 */
public interface TaskRepository {
    /** Emits all workspace tasks whenever local persistence changes. */
    public fun observeTasks(): Flow<List<Task>>

    /** Emits all tasks currently assigned to [userId]. */
    public fun observeTasksByAssignee(userId: Long): Flow<List<Task>>

    /** Emits a single task by [taskId], or `null` if it does not exist. */
    public fun observeTaskById(taskId: Long): Flow<Task?>

    /** Inserts a new [task] or updates an existing one, returning the persisted identifier. */
    public suspend fun upsertTask(task: Task): AppResult<Long>

    /** Updates the workflow [status] and modification timestamp for [taskId]. */
    public suspend fun updateTaskStatus(taskId: Long, status: TaskStatus, updatedAtEpochMillis: Long): AppResult<Unit>

    /** Permanently deletes the task identified by [taskId]. */
    public suspend fun deleteTask(taskId: Long): AppResult<Unit>
}
