package info.firozansari.cleanarchitecture.core.model

/**
 * Functional role of a team member within the workspace.
 */
enum class UserRole(
    val displayName: String,
) {
    ENGINEERING("Engineering"),
    DESIGN("Design"),
    PRODUCT("Product"),
    QA("Quality Assurance"),
    OPERATIONS("Operations"),
}

/**
 * Core domain entity representing a team member.
 */
data class User(
    val id: Long = 0L,
    val fullName: String,
    val email: String,
    val role: UserRole,
    val bio: String = "",
    val isFavorite: Boolean = false,
    val createdAtEpochMillis: Long = 0L,
) {
    /** Two-letter initials derived from [fullName] for avatar placeholders. */
    val initials: String
        get() = fullName
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString(separator = "") { part -> part.first().uppercaseChar().toString() }
            .ifEmpty { "?" }
}
