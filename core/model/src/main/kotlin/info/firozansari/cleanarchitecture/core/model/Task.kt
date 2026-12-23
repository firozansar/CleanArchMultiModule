package info.firozansari.cleanarchitecture.core.model

/**
 * Lifecycle status of a workspace [Task].
 */
public enum class TaskStatus(public val displayName: String) {
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    DONE("Done"),
    ;

    /** Advances the status in a deterministic workflow cycle. */
    public fun next(): TaskStatus = when (this) {
        TODO -> IN_PROGRESS
        IN_PROGRESS -> DONE
        DONE -> TODO
    }
}

/**
 * Relative urgency level of a workspace [Task].
 */
public enum class TaskPriority(public val displayName: String, public val sortWeight: Int) {
    HIGH("High", sortWeight = 3),
    MEDIUM("Medium", sortWeight = 2),
    LOW("Low", sortWeight = 1),
}

/**
 * Core domain entity representing an actionable work item.
 */
public data class Task(
    public val id: Long = 0L,
    public val title: String,
    public val description: String = "",
    public val status: TaskStatus = TaskStatus.TODO,
    public val priority: TaskPriority = TaskPriority.MEDIUM,
    public val assigneeId: Long? = null,
    public val createdAtEpochMillis: Long = 0L,
    public val updatedAtEpochMillis: Long = 0L,
)

/**
 * Aggregated read model pairing a [Task] with its optional assigned [User].
 */
public data class TaskWithAssignee(public val task: Task, public val assignee: User?)

/**
 * Aggregated read model pairing a [User] with all [Task]s assigned to them.
 */
public data class UserDetail(public val user: User, public val assignedTasks: List<Task>)
