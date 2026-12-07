package info.firozansari.cleanarchitecture.core.common

/**
 * Domain-friendly error hierarchy used across Clean Architecture layers.
 *
 * Wrapping failures in a typed hierarchy prevents low-level database or I/O exceptions
 * from leaking directly into feature presentation code.
 */
sealed interface AppError {
    /** Human-readable description suitable for logging or fallback UI messaging. */
    val message: String

    /** Indicates invalid user input or domain invariant violation. */
    data class Validation(
        override val message: String,
    ) : AppError

    /** Indicates that a requested domain entity does not exist. */
    data class NotFound(
        val entity: String,
        val id: Long,
    ) : AppError {
        override val message: String = "$entity with id=$id was not found."
    }

    /** Indicates a failure reading from or writing to local persistence. */
    data class Storage(
        override val message: String,
        val cause: Throwable? = null,
    ) : AppError

    /** Catch-all for unexpected runtime failures. */
    data class Unexpected(
        override val message: String,
        val cause: Throwable? = null,
    ) : AppError
}
