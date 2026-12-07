package info.firozansari.cleanarchitecture.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import info.firozansari.cleanarchitecture.core.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the `users` table.
 */
@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY is_favorite DESC, full_name ASC")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeById(userId: Long): Flow<UserEntity?>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(entity: UserEntity): Long

    @Upsert
    suspend fun upsertAll(entities: List<UserEntity>): List<Long>

    @Query("UPDATE users SET is_favorite = :isFavorite WHERE id = :userId")
    suspend fun setFavorite(
        userId: Long,
        isFavorite: Boolean,
    ): Int

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteById(userId: Long): Int

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}
