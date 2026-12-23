package info.firozansari.cleanarchitecture.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import info.firozansari.cleanarchitecture.core.database.dao.TaskDao
import info.firozansari.cleanarchitecture.core.database.dao.UserDao
import info.firozansari.cleanarchitecture.core.database.entity.TaskEntity
import info.firozansari.cleanarchitecture.core.database.entity.UserEntity

/**
 * Primary Room database serving as the offline-first single source of truth.
 *
 * Schema JSON files are exported to `core/database/schemas/` via the Room Gradle plugin to support verified schema
 * migrations.
 */
@Database(
    entities =
        [
            UserEntity::class,
            TaskEntity::class,
        ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(RoomTypeConverters::class)
abstract class CleanArchDatabase : RoomDatabase() {
    /** Provides access to [UserEntity] queries and mutations. */
    abstract fun userDao(): UserDao

    /** Provides access to [TaskEntity] queries and mutations. */
    abstract fun taskDao(): TaskDao

    companion object {
        /** Persistent database filename on device storage. */
        const val DATABASE_NAME = "clean_arch_workspace.db"
    }
}
