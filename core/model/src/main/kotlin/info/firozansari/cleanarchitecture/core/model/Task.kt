package info.firozansari.cleanarchitecture.core.model

/**
 * Lifecycle status of a workspace [Task].
 */
enum class TaskStatus(
    val displayName: String,
) {
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    DONE("Done"),
    ;

    /** Advances the status in a deterministic workflow cycle. */
    fun next(): TaskStatus = when (this) {
        TODO -> IN_PROGRESS
        IN_PROGRESS -> DONE
        DONE -> TODO
    }
}

/**
 * Relative urgency level of a workspace [Task].
 */
enum class TaskPriority(
    val displayName: String,
    val sortWeight: Int,
) {
    HIGH("High", sortWeight = 3),
    MEDIUM("Medium", sortWeight = 2),
    LOW("Low", sortWeight = 1),
}

/**
 * Core domain entity representing an actionable work item.
 */
data class Task(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val assigneeId: Long? = null,
    val createdAtEpochMillis: Long = 0L,
    val updatedAtEpochMillis: Long = 0L,
)

/**
 * Aggregated read model pairing a [Task] with its optional assigned [User].
 */
data class TaskWithAssignee(
    val task: Task,
    val assignee: User?,
)

/**
 * Aggregated read model pairing a [User] with all [Task]s assigned to them.
 */
data class UserDetail(
    val user: User,
    val assignedTasks: List<Task>,
)
