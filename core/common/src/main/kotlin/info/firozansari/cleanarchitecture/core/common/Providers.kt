package info.firozansari.cleanarchitecture.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Abstraction over [CoroutineDispatcher]s to ensure deterministic, testable concurrency.
 */
interface DispatcherProvider {
    /** Dispatcher optimized for blocking disk or network I/O. */
    val io: CoroutineDispatcher

    /** Dispatcher optimized for CPU-intensive computation. */
    val default: CoroutineDispatcher

    /** Dispatcher confined to the main UI thread. */
    val main: CoroutineDispatcher
}

/**
 * Default production implementation backed by standard Kotlin [Dispatchers].
 */
@Singleton
class DefaultDispatcherProvider @Inject constructor() : DispatcherProvider {
    override val io: CoroutineDispatcher = Dispatchers.IO
    override val default: CoroutineDispatcher = Dispatchers.Default
    override val main: CoroutineDispatcher = Dispatchers.Main
}

/**
 * Abstraction over wall-clock time so domain logic and unit tests remain deterministic.
 */
interface TimeProvider {
    /** Returns the current UTC timestamp in epoch milliseconds. */
    fun nowEpochMillis(): Long
}

/**
 * Production [TimeProvider] delegating to [System.currentTimeMillis].
 */
@Singleton
class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun nowEpochMillis(): Long = System.currentTimeMillis()
}
