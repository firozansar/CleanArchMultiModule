package info.firozansari.cleanarchitecture.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import info.firozansari.cleanarchitecture.core.model.UserRole

/**
 * Room table backing [info.firozansari.cleanarchitecture.core.model.User].
 */
@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["is_favorite"]),
    ],
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "full_name")
    val fullName: String,
    val email: String,
    val role: UserRole,
    val bio: String,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,
)
