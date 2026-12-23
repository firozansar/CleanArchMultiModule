package info.firozansari.cleanarchitecture.core.data.repository.contract

import info.firozansari.cleanarchitecture.core.domain.repository.PreferencesRepository
import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.testing.FakePreferencesRepository
import info.firozansari.cleanarchitecture.core.testing.FakeTaskRepository
import info.firozansari.cleanarchitecture.core.testing.FakeUserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestDispatcher

/** Runs [UserRepositoryContractTest] against the in-memory [FakeUserRepository]. */
class FakeUserRepositoryContractTest : UserRepositoryContractTest() {
    override fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): UserRepository =
        FakeUserRepository()
}

/** Runs [TaskRepositoryContractTest] against the in-memory [FakeTaskRepository]. */
class FakeTaskRepositoryContractTest : TaskRepositoryContractTest() {
    override fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): TaskRepository =
        FakeTaskRepository()
}

/** Runs [PreferencesRepositoryContractTest] against the in-memory [FakePreferencesRepository]. */
class FakePreferencesRepositoryContractTest : PreferencesRepositoryContractTest() {
    override fun createRepository(dispatcher: TestDispatcher, scope: CoroutineScope): PreferencesRepository =
        FakePreferencesRepository()
}
