package info.firozansari.cleanarchitecture.core.data.mapper

import info.firozansari.cleanarchitecture.core.database.entity.TaskEntity
import info.firozansari.cleanarchitecture.core.database.entity.UserEntity
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.User

/** Maps a Room [UserEntity] to a pure domain [User]. */
fun UserEntity.toDomain(): User =
    User(
        id = id,
        fullName = fullName,
        email = email,
        role = role,
        bio = bio,
        isFavorite = isFavorite,
        createdAtEpochMillis = createdAtEpochMillis,
    )

/** Maps a pure domain [User] to a Room [UserEntity]. */
fun User.toEntity(): UserEntity =
    UserEntity(
        id = id,
        fullName = fullName,
        email = email,
        role = role,
        bio = bio,
        isFavorite = isFavorite,
        createdAtEpochMillis = createdAtEpochMillis,
    )

/** Maps a Room [TaskEntity] to a pure domain [Task]. */
fun TaskEntity.toDomain(): Task =
    Task(
        id = id,
        title = title,
        description = description,
        status = status,
        priority = priority,
        assigneeId = assigneeId,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )

/** Maps a pure domain [Task] to a Room [TaskEntity]. */
fun Task.toEntity(): TaskEntity =
    TaskEntity(
        id = id,
        title = title,
        description = description,
        status = status,
        priority = priority,
        assigneeId = assigneeId,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )
