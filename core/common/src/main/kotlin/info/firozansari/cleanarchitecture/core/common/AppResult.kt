package info.firozansari.cleanarchitecture.core.common

import kotlinx.coroutines.CancellationException

/** Explicit result wrapper representing either a successful value or a typed [AppError]. */
public sealed interface AppResult<out T> {
    /** Operation succeeded with [data]. */
    public data class Success<out T>(public val data: T) : AppResult<T>

    /** Operation failed with a domain-level [error]. */
    public data class Failure(public val error: AppError) : AppResult<Nothing>

    /** Returns the wrapped value if [Success], or `null` otherwise. */
    public fun getOrNull(): T? =
        when (this) {
            is Success -> data
            is Failure -> null
        }

    /** Returns the wrapped [AppError] if [Failure], or `null` otherwise. */
    public fun errorOrNull(): AppError? =
        when (this) {
            is Success -> null
            is Failure -> error
        }
}

/** Transforms the value when [AppResult.Success], preserving [AppResult.Failure] unchanged. */
public inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> =
    when (this) {
        is AppResult.Success -> AppResult.Success(transform(data))
        is AppResult.Failure -> this
    }

/** Chains another [AppResult]-returning computation when [AppResult.Success]. */
public inline fun <T, R> AppResult<T>.flatMap(transform: (T) -> AppResult<R>): AppResult<R> =
    when (this) {
        is AppResult.Success -> transform(data)
        is AppResult.Failure -> this
    }

/** Invokes [action] when this result is [AppResult.Success] and returns `this`. */
public inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) {
        action(data)
    }
    return this
}

/** Invokes [action] when this result is [AppResult.Failure] and returns `this`. */
public inline fun <T> AppResult<T>.onFailure(action: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Failure) {
        action(error)
    }
    return this
}

/**
 * Executes [block] and converts non-cancellation exceptions into [AppResult.Failure].
 *
 * [CancellationException] is always rethrown to preserve structured concurrency.
 */
@Suppress("TooGenericExceptionCaught")
public inline fun <T> runAppCatching(
    errorMapper: (Throwable) -> AppError = { throwable ->
        AppError.Unexpected(
            message = throwable.message ?: "An unexpected error occurred.",
            cause = throwable,
        )
    },
    block: () -> T,
): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        AppResult.Failure(errorMapper(throwable))
    }
