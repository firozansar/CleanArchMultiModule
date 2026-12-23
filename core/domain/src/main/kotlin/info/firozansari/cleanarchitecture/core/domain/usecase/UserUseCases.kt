package info.firozansari.cleanarchitecture.core.domain.usecase

import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.common.TimeProvider
import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.model.UserDetail
import info.firozansari.cleanarchitecture.core.model.UserRole
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * Observes team members filtered by optional search [query], [role], and [favoritesOnly].
 *
 * Results are deterministically ordered with favorite members first, then alphabetically by name.
 */
public class ObserveUsersUseCase @Inject constructor(private val userRepository: UserRepository) {
    public operator fun invoke(
        query: String = "",
        role: UserRole? = null,
        favoritesOnly: Boolean = false,
    ): Flow<List<User>> =
        userRepository.observeUsers().map { users ->
            val normalizedQuery = query.trim().lowercase()
            users
                .filter { user ->
                    val matchesQuery =
                        normalizedQuery.isEmpty() ||
                            user.fullName.lowercase().contains(normalizedQuery) ||
                            user.email.lowercase().contains(normalizedQuery) ||
                            user.bio.lowercase().contains(normalizedQuery)
                    val matchesRole = role == null || user.role == role
                    val matchesFavorite = !favoritesOnly || user.isFavorite
                    matchesQuery && matchesRole && matchesFavorite
                }
                .sortedWith(
                    compareByDescending<User> { it.isFavorite }.thenBy { it.fullName.lowercase() },
                )
        }
}

/** Observes a [UserDetail] combining a single team member with their assigned tasks. */
public class ObserveUserDetailUseCase
@Inject
constructor(
    private val userRepository: UserRepository,
    private val taskRepository: TaskRepository,
) {
    public operator fun invoke(userId: Long): Flow<UserDetail?> =
        combine(
            userRepository.observeUserById(userId),
            taskRepository.observeTasksByAssignee(userId),
        ) { user, tasks ->
            user?.let { foundUser ->
                UserDetail(
                    user = foundUser,
                    assignedTasks =
                        tasks.sortedWith(
                            compareBy<info.firozansari.cleanarchitecture.core.model.Task> { it.status.ordinal }
                                .thenByDescending { it.priority.sortWeight }
                                .thenByDescending { it.updatedAtEpochMillis },
                        ),
                )
            }
        }
}

/** Validates and persists a new or updated [User]. */
public class SaveUserUseCase
@Inject
constructor(
    private val userRepository: UserRepository,
    private val timeProvider: TimeProvider,
) {
    public suspend operator fun invoke(user: User): AppResult<Long> {
        val trimmedName = user.fullName.trim()
        val trimmedEmail = user.email.trim()
        val validationError = validate(trimmedName, trimmedEmail)
        if (validationError != null) {
            return AppResult.Failure(AppError.Validation(validationError))
        }

        val now = timeProvider.nowEpochMillis()
        val sanitizedUser =
            user.copy(
                fullName = trimmedName,
                email = trimmedEmail,
                bio = user.bio.trim(),
                createdAtEpochMillis = if (user.createdAtEpochMillis == 0L) now else user.createdAtEpochMillis,
            )
        return userRepository.upsertUser(sanitizedUser)
    }

    private fun validate(name: String, email: String): String? =
        when {
            name.length < MIN_NAME_LENGTH -> "Full name must be at least $MIN_NAME_LENGTH characters."
            !EMAIL_REGEX.matches(email) -> "Please enter a valid email address."
            else -> null
        }

    private companion object {
        const val MIN_NAME_LENGTH = 2
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

/** Toggles the favorite state for a team member. */
public class ToggleUserFavoriteUseCase @Inject constructor(private val userRepository: UserRepository) {
    public suspend operator fun invoke(userId: Long, isFavorite: Boolean): AppResult<Unit> =
        userRepository.setFavorite(userId = userId, isFavorite = isFavorite)
}

/** Permanently removes a team member from local storage. */
public class DeleteUserUseCase @Inject constructor(private val userRepository: UserRepository) {
    public suspend operator fun invoke(userId: Long): AppResult<Unit> = userRepository.deleteUser(userId)
}
