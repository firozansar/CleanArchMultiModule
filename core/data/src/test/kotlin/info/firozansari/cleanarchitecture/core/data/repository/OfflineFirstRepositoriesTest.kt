package info.firozansari.cleanarchitecture.core.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.database.dao.TaskDao
import info.firozansari.cleanarchitecture.core.database.entity.TaskEntity
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.core.testing.TestDispatcherProvider
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class OfflineFirstRepositoriesTest {
    @get:Rule val tempFolder = TemporaryFolder()

    @Test
    fun `OfflineFirstTaskRepository supports CRUD and reports NotFound for missing rows`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val fakeDao = InMemoryTaskDao()
        val repo =
            OfflineFirstTaskRepository(
                taskDao = fakeDao,
                dispatchers = TestDispatcherProvider(testDispatcher),
            )

        val inserted = repo.upsertTask(TestFixtures.highPriorityTodo.copy(id = 0L))
        assertThat(inserted).isInstanceOf(AppResult.Success::class.java)
        val id = inserted.getOrNull()!!

        assertThat(repo.observeTasks().first()).hasSize(1)
        assertThat(repo.observeTaskById(id).first()?.title).isEqualTo(TestFixtures.highPriorityTodo.title)

        assertThat(repo.updateTaskStatus(id, TaskStatus.DONE, 99_000L)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.observeTaskById(id).first()?.status).isEqualTo(TaskStatus.DONE)

        val missingUpdate = repo.updateTaskStatus(999L, TaskStatus.DONE, 100_000L)
        assertThat(missingUpdate.errorOrNull()).isInstanceOf(AppError.NotFound::class.java)

        assertThat(repo.deleteTask(id)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.observeTasks().first()).isEmpty()

        val missingDelete = repo.deleteTask(id)
        assertThat(missingDelete.errorOrNull()).isInstanceOf(AppError.NotFound::class.java)
    }

    @Test
    fun `DataStorePreferencesRepository persists theme mode and compact layout flag`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val dataStore =
            PreferenceDataStoreFactory.create(
                scope = backgroundScope,
                produceFile = { tempFolder.newFile("test_prefs.preferences_pb") },
            )
        val repo =
            DataStorePreferencesRepository(
                dataStore = dataStore,
                dispatchers = TestDispatcherProvider(testDispatcher),
            )

        val initial = repo.observePreferences().first()
        assertThat(initial.themeMode).isEqualTo(ThemeMode.SYSTEM)
        assertThat(initial.compactTaskCards).isFalse()

        assertThat(repo.setThemeMode(ThemeMode.DARK)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.setCompactTaskCards(true)).isEqualTo(AppResult.Success(Unit))

        val updated = repo.observePreferences().first()
        assertThat(updated.themeMode).isEqualTo(ThemeMode.DARK)
        assertThat(updated.compactTaskCards).isTrue()
    }
}

private class InMemoryTaskDao : TaskDao {
    private val items = MutableStateFlow<List<TaskEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<TaskEntity>> = items

    override fun observeByAssignee(userId: Long): Flow<List<TaskEntity>> = items.map { list ->
        list.filter { it.assigneeId == userId }
    }

    override fun observeById(taskId: Long): Flow<TaskEntity?> = items.map { list ->
        list.firstOrNull { it.id == taskId }
    }

    override suspend fun upsert(entity: TaskEntity): Long {
        val existing = items.value.any { it.id == entity.id && entity.id != 0L }
        val assignedId = if (entity.id == 0L) nextId++ else entity.id
        items.update { list -> list.filterNot { it.id == assignedId } + entity.copy(id = assignedId) }
        return if (existing) -1L else assignedId
    }

    override suspend fun upsertAll(entities: List<TaskEntity>): List<Long> = entities.map { upsert(it) }

    override suspend fun updateStatus(taskId: Long, status: TaskStatus, updatedAtEpochMillis: Long): Int {
        val exists = items.value.any { it.id == taskId }
        if (!exists) return 0
        items.update { list ->
            list.map {
                if (it.id == taskId) {
                    it.copy(status = status, updatedAtEpochMillis = updatedAtEpochMillis)
                } else {
                    it
                }
            }
        }
        return 1
    }

    override suspend fun deleteById(taskId: Long): Int {
        val before = items.value.size
        items.update { list -> list.filterNot { it.id == taskId } }
        return before - items.value.size
    }

    override suspend fun deleteAll() {
        items.value = emptyList()
    }
}
