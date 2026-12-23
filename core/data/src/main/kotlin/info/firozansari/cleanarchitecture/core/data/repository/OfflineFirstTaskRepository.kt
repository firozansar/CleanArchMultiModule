package info.firozansari.cleanarchitecture.core.data.repository

import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.common.DispatcherProvider
import info.firozansari.cleanarchitecture.core.common.runAppCatching
import info.firozansari.cleanarchitecture.core.data.mapper.toDomain
import info.firozansari.cleanarchitecture.core.data.mapper.toEntity
import info.firozansari.cleanarchitecture.core.database.dao.TaskDao
import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Offline-first [TaskRepository] backed by Room [TaskDao]. */
@Singleton
internal class OfflineFirstTaskRepository
@Inject
constructor(
    private val taskDao: TaskDao,
    private val dispatchers: DispatcherProvider,
) : TaskRepository {

    override fun observeTasks(): Flow<List<Task>> =
        taskDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeTasksByAssignee(userId: Long): Flow<List<Task>> =
        taskDao.observeByAssignee(userId).map { entities -> entities.map { it.toDomain() } }

    override fun observeTaskById(taskId: Long): Flow<Task?> =
        taskDao.observeById(taskId).map { entity -> entity?.toDomain() }

    override suspend fun upsertTask(task: Task): AppResult<Long> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to save task.",
                        cause = throwable,
                    )
                },
            ) {
                val resultId = taskDao.upsert(task.toEntity())
                if (resultId == UPDATE_RESULT_SENTINEL) task.id else resultId
            }
        }

    override suspend fun updateTaskStatus(
        taskId: Long,
        status: TaskStatus,
        updatedAtEpochMillis: Long,
    ): AppResult<Unit> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to update task status.",
                        cause = throwable,
                    )
                },
            ) {
                val rowsUpdated =
                    taskDao.updateStatus(
                        taskId = taskId,
                        status = status,
                        updatedAtEpochMillis = updatedAtEpochMillis,
                    )
                if (rowsUpdated == 0) {
                    return@withContext AppResult.Failure(AppError.NotFound(entity = "Task", id = taskId))
                }
            }
        }

    override suspend fun deleteTask(taskId: Long): AppResult<Unit> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to delete task.",
                        cause = throwable,
                    )
                },
            ) {
                val rowsDeleted = taskDao.deleteById(taskId)
                if (rowsDeleted == 0) {
                    return@withContext AppResult.Failure(AppError.NotFound(entity = "Task", id = taskId))
                }
            }
        }

    private companion object {
        const val UPDATE_RESULT_SENTINEL = -1L
    }
}
