package info.firozansari.cleanarchitecture.core.data.repository.contract

import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.domain.repository.PreferencesRepository
import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * Shared contract test suite verifying behavioral parity between in-memory fakes and Room-backed [UserRepository]
 * implementations.
 */
abstract class UserRepositoryContractTest {
    protected abstract fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): UserRepository

    private fun runContractTest(block: suspend TestScope.(UserRepository) -> Unit) = runTest {
        val repo = createRepository(dispatcher = StandardTestDispatcherCompat(this), scope = backgroundScope)
        block(repo)
    }

    @Test
    fun `starts empty and returns null for unknown user id`() = runContractTest { repo ->
        assertThat(repo.observeUsers().first()).isEmpty()
        assertThat(repo.observeUserById(MISSING_ID).first()).isNull()
    }

    @Test
    fun `upsertUser inserts and updates while preserving id`() = runContractTest { repo ->
        val insertedResult = repo.upsertUser(TestFixtures.amina.copy(id = 0L))
        assertThat(insertedResult).isInstanceOf(AppResult.Success::class.java)
        val id = insertedResult.getOrNull()!!

        val created = repo.observeUserById(id).first()
        assertThat(created?.fullName).isEqualTo(TestFixtures.amina.fullName)

        val updatedResult = repo.upsertUser(created!!.copy(fullName = "Amina Updated"))
        assertThat(updatedResult).isEqualTo(AppResult.Success(id))

        val allUsers = repo.observeUsers().first()
        assertThat(allUsers).hasSize(1)
        assertThat(allUsers.single().fullName).isEqualTo("Amina Updated")
    }

    @Test
    fun `setFavorite toggles flag and reports NotFound for missing user`() = runContractTest { repo ->
        val id = repo.upsertUser(TestFixtures.marcus.copy(id = 0L, isFavorite = false)).getOrNull()!!

        assertThat(repo.setFavorite(id, isFavorite = true)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.observeUserById(id).first()?.isFavorite).isTrue()

        val missing = repo.setFavorite(MISSING_ID, isFavorite = true)
        assertThat(missing.errorOrNull()).isInstanceOf(AppError.NotFound::class.java)
    }

    @Test
    fun `deleteUser removes user and reports NotFound when absent`() = runContractTest { repo ->
        val id = repo.upsertUser(TestFixtures.sofia.copy(id = 0L)).getOrNull()!!

        assertThat(repo.deleteUser(id)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.observeUsers().first()).isEmpty()

        val missing = repo.deleteUser(id)
        assertThat(missing.errorOrNull()).isInstanceOf(AppError.NotFound::class.java)
    }

    @Test
    fun `resetSampleData populates non-empty workspace users`() = runContractTest { repo ->
        repo.upsertUser(TestFixtures.amina.copy(id = 0L))

        assertThat(repo.resetSampleData()).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.observeUsers().first()).isNotEmpty()
    }

    private companion object {
        const val MISSING_ID = 999L
    }
}

/**
 * Shared contract test suite verifying behavioral parity between in-memory fakes and Room-backed [TaskRepository]
 * implementations.
 */
abstract class TaskRepositoryContractTest {
    protected abstract fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): TaskRepository

    private fun runContractTest(block: suspend TestScope.(TaskRepository) -> Unit) = runTest {
        val repo = createRepository(dispatcher = StandardTestDispatcherCompat(this), scope = backgroundScope)
        block(repo)
    }

    @Test
    fun `starts empty and returns null for unknown task id`() = runContractTest { repo ->
        assertThat(repo.observeTasks().first()).isEmpty()
        assertThat(repo.observeTaskById(MISSING_ID).first()).isNull()
    }

    @Test
    fun `upsertTask inserts and updates while preserving id`() = runContractTest { repo ->
        val inserted = repo.upsertTask(TestFixtures.highPriorityTodo.copy(id = 0L, assigneeId = null))
        assertThat(inserted).isInstanceOf(AppResult.Success::class.java)
        val id = inserted.getOrNull()!!

        val created = repo.observeTaskById(id).first()
        assertThat(created?.title).isEqualTo(TestFixtures.highPriorityTodo.title)

        val updated = repo.upsertTask(created!!.copy(title = "Refactored task title"))
        assertThat(updated).isEqualTo(AppResult.Success(id))

        val tasks = repo.observeTasks().first()
        assertThat(tasks).hasSize(1)
        assertThat(tasks.single().title).isEqualTo("Refactored task title")
    }

    @Test
    fun `observeTasksByAssignee returns only matching tasks`() = runContractTest { repo ->
        repo.upsertTask(TestFixtures.highPriorityTodo.copy(id = 0L, assigneeId = null))
        repo.upsertTask(TestFixtures.inProgressMedium.copy(id = 0L, assigneeId = null))

        assertThat(repo.observeTasksByAssignee(MISSING_ID).first()).isEmpty()
        assertThat(repo.observeTasks().first()).hasSize(2)
    }

    @Test
    fun `updateTaskStatus updates status and timestamp and reports NotFound`() = runContractTest { repo ->
        val id = repo.upsertTask(TestFixtures.highPriorityTodo.copy(id = 0L, assigneeId = null)).getOrNull()!!

        val result = repo.updateTaskStatus(id, TaskStatus.DONE, updatedAtEpochMillis = UPDATED_TIME)
        assertThat(result).isEqualTo(AppResult.Success(Unit))

        val updated = repo.observeTaskById(id).first()
        assertThat(updated?.status).isEqualTo(TaskStatus.DONE)
        assertThat(updated?.updatedAtEpochMillis).isEqualTo(UPDATED_TIME)

        val missing = repo.updateTaskStatus(MISSING_ID, TaskStatus.DONE, updatedAtEpochMillis = UPDATED_TIME)
        assertThat(missing.errorOrNull()).isInstanceOf(AppError.NotFound::class.java)
    }

    @Test
    fun `deleteTask removes task and reports NotFound when absent`() = runContractTest { repo ->
        val id = repo.upsertTask(TestFixtures.doneLow.copy(id = 0L, assigneeId = null)).getOrNull()!!

        assertThat(repo.deleteTask(id)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.observeTasks().first()).isEmpty()

        val missing = repo.deleteTask(id)
        assertThat(missing.errorOrNull()).isInstanceOf(AppError.NotFound::class.java)
    }

    private companion object {
        const val MISSING_ID = 999L
        const val UPDATED_TIME = 123_456L
    }
}

/**
 * Shared contract test suite verifying behavioral parity between [FakePreferencesRepository] and
 * [DataStorePreferencesRepository].
 */
abstract class PreferencesRepositoryContractTest {
    protected abstract fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): PreferencesRepository

    private fun runContractTest(block: suspend TestScope.(PreferencesRepository) -> Unit) = runTest {
        val repo = createRepository(dispatcher = StandardTestDispatcherCompat(this), scope = backgroundScope)
        block(repo)
    }

    @Test
    fun `emits default preferences initially`() = runContractTest { repo ->
        val initial = repo.observePreferences().first()
        assertThat(initial.themeMode).isEqualTo(ThemeMode.SYSTEM)
        assertThat(initial.compactTaskCards).isFalse()
    }

    @Test
    fun `setThemeMode persists change without overwriting compactTaskCards`() = runContractTest { repo ->
        assertThat(repo.setCompactTaskCards(true)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.setThemeMode(ThemeMode.DARK)).isEqualTo(AppResult.Success(Unit))

        val prefs = repo.observePreferences().first()
        assertThat(prefs.themeMode).isEqualTo(ThemeMode.DARK)
        assertThat(prefs.compactTaskCards).isTrue()
    }

    @Test
    fun `setCompactTaskCards persists change without overwriting themeMode`() = runContractTest { repo ->
        assertThat(repo.setThemeMode(ThemeMode.LIGHT)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.setCompactTaskCards(true)).isEqualTo(AppResult.Success(Unit))

        val prefs = repo.observePreferences().first()
        assertThat(prefs.themeMode).isEqualTo(ThemeMode.LIGHT)
        assertThat(prefs.compactTaskCards).isTrue()
    }
}

private fun StandardTestDispatcherCompat(scope: TestScope): TestDispatcher =
    kotlinx.coroutines.test.StandardTestDispatcher(scope.testScheduler)
