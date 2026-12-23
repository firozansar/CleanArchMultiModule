package info.firozansari.cleanarchitecture.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.common.TimeProvider
import info.firozansari.cleanarchitecture.core.database.entity.TaskEntity
import info.firozansari.cleanarchitecture.core.database.entity.UserEntity
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.UserRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CleanArchDatabaseTest {
    private lateinit var database: CleanArchDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CleanArchDatabase::class.java).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `deleting a user sets assignee_id to null on assigned tasks`() = runTest {
        val userId =
            database
                .userDao()
                .upsert(
                    UserEntity(
                        fullName = "Amina Patel",
                        email = "amina@cleanarch.dev",
                        role = UserRole.ENGINEERING,
                        bio = "Lead engineer",
                        isFavorite = true,
                        createdAtEpochMillis = 1_000L,
                    ),
                )
        val taskId =
            database
                .taskDao()
                .upsert(
                    TaskEntity(
                        title = "Verify foreign key",
                        description = "SET_NULL behavior",
                        status = TaskStatus.TODO,
                        priority = TaskPriority.HIGH,
                        assigneeId = userId,
                        createdAtEpochMillis = 1_000L,
                        updatedAtEpochMillis = 1_000L,
                    ),
                )

        database.userDao().deleteById(userId)

        val remainingTask = database.taskDao().observeById(taskId).first()
        assertThat(remainingTask).isNotNull()
        assertThat(remainingTask?.assigneeId).isNull()
    }

    @Test
    fun `SampleDataSeeder seeds once when empty and resets cleanly`() = runTest {
        val fixedTime =
            object : TimeProvider {
                override fun nowEpochMillis(): Long = 1_750_000_000_000L
            }
        val seeder = SampleDataSeeder(database = database, timeProvider = fixedTime)

        seeder.seedIfEmpty()
        val initialUsers = database.userDao().observeAll().first()
        val initialTasks = database.taskDao().observeAll().first()
        assertThat(initialUsers).hasSize(5)
        assertThat(initialTasks).hasSize(7)

        // Calling seedIfEmpty again must be a no-op
        seeder.seedIfEmpty()
        assertThat(database.userDao().observeAll().first()).hasSize(5)

        // Delete a user and reset to restore original count
        database.userDao().deleteById(initialUsers.first().id)
        assertThat(database.userDao().observeAll().first()).hasSize(4)

        seeder.resetAndSeed()
        assertThat(database.userDao().observeAll().first()).hasSize(5)
        assertThat(database.taskDao().observeAll().first()).hasSize(7)
    }
}
