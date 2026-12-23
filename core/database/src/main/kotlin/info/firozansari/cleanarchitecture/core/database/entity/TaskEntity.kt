package info.firozansari.cleanarchitecture.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus

/**
 * Room table backing [info.firozansari.cleanarchitecture.core.model.Task].
 *
 * Uses a foreign key to [UserEntity] with [ForeignKey.SET_NULL] so deleting a team member unassigns their tasks rather
 * than cascading task deletion.
 */
@Entity(
    tableName = "tasks",
    foreignKeys =
        [
            ForeignKey(
                entity = UserEntity::class,
                parentColumns = ["id"],
                childColumns = ["assignee_id"],
                onDelete = ForeignKey.SET_NULL,
            ),
        ],
    indices =
        [
            Index(value = ["assignee_id"]),
            Index(value = ["status"]),
            Index(value = ["priority"]),
        ],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val status: TaskStatus,
    val priority: TaskPriority,
    @ColumnInfo(name = "assignee_id") val assigneeId: Long?,
    @ColumnInfo(name = "created_at_epoch_millis") val createdAtEpochMillis: Long,
    @ColumnInfo(name = "updated_at_epoch_millis") val updatedAtEpochMillis: Long,
)
