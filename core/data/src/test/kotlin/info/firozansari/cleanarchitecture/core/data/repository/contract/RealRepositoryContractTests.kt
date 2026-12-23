package info.firozansari.cleanarchitecture.core.data.repository.contract

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import info.firozansari.cleanarchitecture.core.data.repository.DataStorePreferencesRepository
import info.firozansari.cleanarchitecture.core.data.repository.OfflineFirstTaskRepository
import info.firozansari.cleanarchitecture.core.data.repository.OfflineFirstUserRepository
import info.firozansari.cleanarchitecture.core.database.CleanArchDatabase
import info.firozansari.cleanarchitecture.core.database.SampleDataSeeder
import info.firozansari.cleanarchitecture.core.domain.repository.PreferencesRepository
import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.testing.FakeTimeProvider
import info.firozansari.cleanarchitecture.core.testing.TestDispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestDispatcher
import org.junit.After
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Runs [UserRepositoryContractTest] against Room-backed [OfflineFirstUserRepository]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OfflineFirstUserRepositoryContractTest : UserRepositoryContractTest() {
    private lateinit var database: CleanArchDatabase

    override fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): UserRepository {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CleanArchDatabase::class.java).allowMainThreadQueries().build()
        return OfflineFirstUserRepository(
            userDao = database.userDao(),
            sampleDataSeeder = SampleDataSeeder(database = database, timeProvider = FakeTimeProvider()),
            dispatchers = TestDispatcherProvider(dispatcher),
        )
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) {
            database.close()
        }
    }
}

/** Runs [TaskRepositoryContractTest] against Room-backed [OfflineFirstTaskRepository]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OfflineFirstTaskRepositoryContractTest : TaskRepositoryContractTest() {
    private lateinit var database: CleanArchDatabase

    override fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): TaskRepository {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CleanArchDatabase::class.java).allowMainThreadQueries().build()
        return OfflineFirstTaskRepository(
            taskDao = database.taskDao(),
            dispatchers = TestDispatcherProvider(dispatcher),
        )
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) {
            database.close()
        }
    }
}

/** Runs [PreferencesRepositoryContractTest] against Jetpack [DataStorePreferencesRepository]. */
class DataStorePreferencesRepositoryContractTest : PreferencesRepositoryContractTest() {
    @get:Rule val tempFolder = TemporaryFolder()

    override fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): PreferencesRepository {
        val dataStore =
            PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { tempFolder.newFile("contract_prefs.preferences_pb") },
            )
        return DataStorePreferencesRepository(
            dataStore = dataStore,
            dispatchers = TestDispatcherProvider(dispatcher),
        )
    }
}
