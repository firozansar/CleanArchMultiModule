package info.firozansari.cleanarchitecture.core.domain.repository

import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Domain boundary for reading and mutating workspace team members.
 */
public interface UserRepository {
    /** Emits the complete list of team members whenever local persistence changes. */
    public fun observeUsers(): Flow<List<User>>

    /** Emits a single team member by [userId], or `null` if none exists. */
    public fun observeUserById(userId: Long): Flow<User?>

    /** Inserts a new [user] or updates an existing one, returning the persisted identifier. */
    public suspend fun upsertUser(user: User): AppResult<Long>

    /** Updates the favorite flag for the user identified by [userId]. */
    public suspend fun setFavorite(userId: Long, isFavorite: Boolean): AppResult<Unit>

    /** Deletes the user identified by [userId]. Assigned tasks remain unassigned. */
    public suspend fun deleteUser(userId: Long): AppResult<Unit>

    /** Clears local tables and repopulates realistic sample data for demonstration. */
    public suspend fun resetSampleData(): AppResult<Unit>
}
