package info.firozansari.cleanarchitecture.core.testing

import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.domain.repository.PreferencesRepository
import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory reactive fake [UserRepository] for deterministic unit tests. */
class FakeUserRepository(initialUsers: List<User> = emptyList()) : UserRepository {
    private val usersFlow = MutableStateFlow(initialUsers)
    private var nextId: Long = (initialUsers.maxOfOrNull { it.id } ?: 0L) + 1L

    /** Optional error injected to simulate storage failures on write operations. */
    var forcedError: AppError? = null

    /** Counts how many times [resetSampleData] was called. */
    var resetCallCount: Int = 0
        private set

    override fun observeUsers(): Flow<List<User>> = usersFlow.asStateFlow()

    override fun observeUserById(userId: Long): Flow<User?> = usersFlow.map { list ->
        list.firstOrNull { it.id == userId }
    }

    override suspend fun upsertUser(user: User): AppResult<Long> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        val assignedId = if (user.id == 0L) nextId++ else user.id
        val saved = user.copy(id = assignedId)
        usersFlow.update { current ->
            val withoutExisting = current.filterNot { it.id == assignedId }
            withoutExisting + saved
        }
        return AppResult.Success(assignedId)
    }

    override suspend fun setFavorite(userId: Long, isFavorite: Boolean): AppResult<Unit> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        val exists = usersFlow.value.any { it.id == userId }
        if (!exists) return AppResult.Failure(AppError.NotFound("User", userId))
        usersFlow.update { list ->
            list.map { user ->
                if (user.id == userId) user.copy(isFavorite = isFavorite) else user
            }
        }
        return AppResult.Success(Unit)
    }

    override suspend fun deleteUser(userId: Long): AppResult<Unit> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        val exists = usersFlow.value.any { it.id == userId }
        if (!exists) return AppResult.Failure(AppError.NotFound("User", userId))
        usersFlow.update { list -> list.filterNot { it.id == userId } }
        return AppResult.Success(Unit)
    }

    override suspend fun resetSampleData(): AppResult<Unit> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        resetCallCount++
        usersFlow.value = TestFixtures.sampleUsers
        return AppResult.Success(Unit)
    }
}

/** In-memory reactive fake [TaskRepository] for deterministic unit tests. */
class FakeTaskRepository(initialTasks: List<Task> = emptyList()) : TaskRepository {
    private val tasksFlow = MutableStateFlow(initialTasks)
    private var nextId: Long = (initialTasks.maxOfOrNull { it.id } ?: 0L) + 1L

    /** Optional error injected to simulate storage failures on write operations. */
    var forcedError: AppError? = null

    override fun observeTasks(): Flow<List<Task>> = tasksFlow.asStateFlow()

    override fun observeTasksByAssignee(userId: Long): Flow<List<Task>> = tasksFlow.map { list ->
        list.filter { it.assigneeId == userId }
    }

    override fun observeTaskById(taskId: Long): Flow<Task?> = tasksFlow.map { list ->
        list.firstOrNull { it.id == taskId }
    }

    override suspend fun upsertTask(task: Task): AppResult<Long> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        val assignedId = if (task.id == 0L) nextId++ else task.id
        val saved = task.copy(id = assignedId)
        tasksFlow.update { current ->
            val withoutExisting = current.filterNot { it.id == assignedId }
            withoutExisting + saved
        }
        return AppResult.Success(assignedId)
    }

    override suspend fun updateTaskStatus(
        taskId: Long,
        status: TaskStatus,
        updatedAtEpochMillis: Long,
    ): AppResult<Unit> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        val exists = tasksFlow.value.any { it.id == taskId }
        if (!exists) return AppResult.Failure(AppError.NotFound("Task", taskId))
        tasksFlow.update { list ->
            list.map { task ->
                if (task.id == taskId) {
                    task.copy(status = status, updatedAtEpochMillis = updatedAtEpochMillis)
                } else {
                    task
                }
            }
        }
        return AppResult.Success(Unit)
    }

    override suspend fun deleteTask(taskId: Long): AppResult<Unit> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        val exists = tasksFlow.value.any { it.id == taskId }
        if (!exists) return AppResult.Failure(AppError.NotFound("Task", taskId))
        tasksFlow.update { list -> list.filterNot { it.id == taskId } }
        return AppResult.Success(Unit)
    }
}

/** In-memory reactive fake [PreferencesRepository] for deterministic unit tests. */
class FakePreferencesRepository(initialPreferences: UserPreferences = UserPreferences()) : PreferencesRepository {
    private val prefsFlow = MutableStateFlow(initialPreferences)

    /** Optional error injected to simulate preference persistence failures. */
    var forcedError: AppError? = null

    override fun observePreferences(): Flow<UserPreferences> = prefsFlow.asStateFlow()

    override suspend fun setThemeMode(themeMode: ThemeMode): AppResult<Unit> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        prefsFlow.update { it.copy(themeMode = themeMode) }
        return AppResult.Success(Unit)
    }

    override suspend fun setCompactTaskCards(enabled: Boolean): AppResult<Unit> {
        forcedError?.let {
            return AppResult.Failure(it)
        }
        prefsFlow.update { it.copy(compactTaskCards = enabled) }
        return AppResult.Success(Unit)
    }
}
