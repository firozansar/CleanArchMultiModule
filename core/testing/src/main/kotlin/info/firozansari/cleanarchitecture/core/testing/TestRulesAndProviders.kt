package info.firozansari.cleanarchitecture.core.testing

import info.firozansari.cleanarchitecture.core.common.DispatcherProvider
import info.firozansari.cleanarchitecture.core.common.TimeProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * JUnit4 rule installing a [TestDispatcher] as [Dispatchers.Main] for deterministic ViewModel tests.
 */
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

/**
 * Deterministic [DispatcherProvider] routing all dispatchers to a single [TestDispatcher].
 */
class TestDispatcherProvider(
    private val testDispatcher: TestDispatcher = StandardTestDispatcher(),
) : DispatcherProvider {
    override val io: CoroutineDispatcher = testDispatcher
    override val default: CoroutineDispatcher = testDispatcher
    override val main: CoroutineDispatcher = testDispatcher
}

/**
 * Controllable [TimeProvider] for deterministic timestamp assertions in unit tests.
 */
class FakeTimeProvider(
    var currentTimeMillis: Long = DEFAULT_TIMESTAMP,
) : TimeProvider {
    override fun nowEpochMillis(): Long = currentTimeMillis

    companion object {
        const val DEFAULT_TIMESTAMP = 1_750_000_000_000L
    }
}
