package info.firozansari.cleanarchitecture.core.common

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Abstraction over [CoroutineDispatcher]s to ensure deterministic, testable concurrency.
 */
public interface DispatcherProvider {
    /** Dispatcher optimized for blocking disk or network I/O. */
    public val io: CoroutineDispatcher

    /** Dispatcher optimized for CPU-intensive computation. */
    public val default: CoroutineDispatcher

    /** Dispatcher confined to the main UI thread. */
    public val main: CoroutineDispatcher
}

/**
 * Default production implementation backed by standard Kotlin [Dispatchers].
 */
@Singleton
public class DefaultDispatcherProvider @Inject constructor() : DispatcherProvider {
    override val io: CoroutineDispatcher = Dispatchers.IO
    override val default: CoroutineDispatcher = Dispatchers.Default
    override val main: CoroutineDispatcher = Dispatchers.Main
}

/**
 * Abstraction over wall-clock time so domain logic and unit tests remain deterministic.
 */
public interface TimeProvider {
    /** Returns the current UTC timestamp in epoch milliseconds. */
    public fun nowEpochMillis(): Long
}

/**
 * Production [TimeProvider] delegating to [System.currentTimeMillis].
 */
@Singleton
public class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun nowEpochMillis(): Long = System.currentTimeMillis()
}
