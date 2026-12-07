package info.firozansari.cleanarchitecture.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import info.firozansari.cleanarchitecture.core.database.entity.TaskEntity
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the `tasks` table.
 */
@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY updated_at_epoch_millis DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE assignee_id = :userId ORDER BY updated_at_epoch_millis DESC")
    fun observeByAssignee(userId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    fun observeById(taskId: Long): Flow<TaskEntity?>

    @Upsert
    suspend fun upsert(entity: TaskEntity): Long

    @Upsert
    suspend fun upsertAll(entities: List<TaskEntity>): List<Long>

    @Query(
        "UPDATE tasks SET status = :status, updated_at_epoch_millis = :updatedAtEpochMillis WHERE id = :taskId",
    )
    suspend fun updateStatus(
        taskId: Long,
        status: TaskStatus,
        updatedAtEpochMillis: Long,
    ): Int

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteById(taskId: Long): Int

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()
}
