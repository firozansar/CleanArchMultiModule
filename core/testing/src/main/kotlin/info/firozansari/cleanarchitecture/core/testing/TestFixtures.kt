package info.firozansari.cleanarchitecture.core.testing

import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.model.UserRole

/** Reusable immutable test fixtures shared across domain, data, and feature tests. */
object TestFixtures {
    val amina =
        User(
            id = 1L,
            fullName = "Amina Patel",
            email = "amina@cleanarch.dev",
            role = UserRole.ENGINEERING,
            bio = "Staff Android engineer",
            isFavorite = true,
            createdAtEpochMillis = 1_000L,
        )

    val marcus =
        User(
            id = 2L,
            fullName = "Marcus Chen",
            email = "marcus@cleanarch.dev",
            role = UserRole.DESIGN,
            bio = "Design systems lead",
            isFavorite = false,
            createdAtEpochMillis = 2_000L,
        )

    val sofia =
        User(
            id = 3L,
            fullName = "Sofia Rodriguez",
            email = "sofia@cleanarch.dev",
            role = UserRole.PRODUCT,
            bio = "Product manager",
            isFavorite = true,
            createdAtEpochMillis = 3_000L,
        )

    val sampleUsers: List<User> = listOf(amina, marcus, sofia)

    val highPriorityTodo =
        Task(
            id = 10L,
            title = "Audit Compose performance",
            description = "Check recomposition counts",
            status = TaskStatus.TODO,
            priority = TaskPriority.HIGH,
            assigneeId = amina.id,
            createdAtEpochMillis = 1_000L,
            updatedAtEpochMillis = 5_000L,
        )

    val inProgressMedium =
        Task(
            id = 11L,
            title = "Update dark theme tokens",
            description = "Verify AA contrast",
            status = TaskStatus.IN_PROGRESS,
            priority = TaskPriority.MEDIUM,
            assigneeId = marcus.id,
            createdAtEpochMillis = 2_000L,
            updatedAtEpochMillis = 4_000L,
        )

    val doneLow =
        Task(
            id = 12L,
            title = "Write architecture docs",
            description = "Include module graph",
            status = TaskStatus.DONE,
            priority = TaskPriority.LOW,
            assigneeId = amina.id,
            createdAtEpochMillis = 3_000L,
            updatedAtEpochMillis = 3_000L,
        )

    val sampleTasks: List<Task> = listOf(highPriorityTodo, inProgressMedium, doneLow)
}
