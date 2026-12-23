package info.firozansari.cleanarchitecture.core.model

/** Functional role of a team member within the workspace. */
public enum class UserRole(public val displayName: String) {
    ENGINEERING("Engineering"),
    DESIGN("Design"),
    PRODUCT("Product"),
    QA("Quality Assurance"),
    OPERATIONS("Operations"),
}

/** Core domain entity representing a team member. */
public data class User(
    public val id: Long = 0L,
    public val fullName: String,
    public val email: String,
    public val role: UserRole,
    public val bio: String = "",
    public val isFavorite: Boolean = false,
    public val createdAtEpochMillis: Long = 0L,
) {
    /** Two-letter initials derived from [fullName] for avatar placeholders. */
    public val initials: String
        get() =
            fullName
                .trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString(separator = "") { part -> part.first().uppercaseChar().toString() }
                .ifEmpty { "?" }
}
