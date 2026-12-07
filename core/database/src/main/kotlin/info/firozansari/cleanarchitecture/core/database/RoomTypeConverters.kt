package info.firozansari.cleanarchitecture.core.database

import androidx.room.TypeConverter
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.UserRole

/**
 * Room [TypeConverter]s persisting strongly-typed domain enums as readable names.
 */
class RoomTypeConverters {
    @TypeConverter
    fun fromUserRole(role: UserRole): String = role.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = UserRole.entries.firstOrNull { it.name == value }
        ?: UserRole.ENGINEERING

    @TypeConverter
    fun fromTaskStatus(status: TaskStatus): String = status.name

    @TypeConverter
    fun toTaskStatus(value: String): TaskStatus = TaskStatus.entries.firstOrNull { it.name == value }
        ?: TaskStatus.TODO

    @TypeConverter
    fun fromTaskPriority(priority: TaskPriority): String = priority.name

    @TypeConverter
    fun toTaskPriority(value: String): TaskPriority = TaskPriority.entries.firstOrNull { it.name == value }
        ?: TaskPriority.MEDIUM
}
