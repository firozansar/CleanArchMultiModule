package info.firozansari.cleanarchitecture.core.common

import kotlinx.coroutines.CancellationException

/**
 * Explicit result wrapper representing either a successful value or a typed [AppError].
 */
sealed interface AppResult<out T> {
    /** Operation succeeded with [data]. */
    data class Success<out T>(
        val data: T,
    ) : AppResult<T>

    /** Operation failed with a domain-level [error]. */
    data class Failure(
        val error: AppError,
    ) : AppResult<Nothing>

    /** Returns the wrapped value if [Success], or `null` otherwise. */
    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Failure -> null
    }

    /** Returns the wrapped [AppError] if [Failure], or `null` otherwise. */
    fun errorOrNull(): AppError? = when (this) {
        is Success -> null
        is Failure -> error
    }

    /** Transforms the value when [Success], preserving [Failure] unchanged. */
    inline fun <R> map(transform: (T) -> R): AppResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Failure -> this
    }

    /** Chains another [AppResult]-returning computation when [Success]. */
    inline fun <R> flatMap(transform: (T) -> AppResult<R>): AppResult<R> = when (this) {
        is Success -> transform(data)
        is Failure -> this
    }

    /** Invokes [action] when this result is [Success] and returns `this`. */
    inline fun onSuccess(action: (T) -> Unit): AppResult<T> {
        if (this is Success) {
            action(data)
        }
        return this
    }

    /** Invokes [action] when this result is [Failure] and returns `this`. */
    inline fun onFailure(action: (AppError) -> Unit): AppResult<T> {
        if (this is Failure) {
            action(error)
        }
        return this
    }
}

/**
 * Executes [block] and converts non-cancellation exceptions into [AppResult.Failure].
 *
 * [CancellationException] is always rethrown to preserve structured concurrency.
 */
@Suppress("TooGenericExceptionCaught")
inline fun <T> runAppCatching(
    errorMapper: (Throwable) -> AppError = { throwable ->
        AppError.Unexpected(
            message = throwable.message ?: "An unexpected error occurred.",
            cause = throwable,
        )
    },
    block: () -> T,
): AppResult<T> = try {
    AppResult.Success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (throwable: Throwable) {
    AppResult.Failure(errorMapper(throwable))
}
