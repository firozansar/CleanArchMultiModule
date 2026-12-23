package info.firozansari.cleanarchitecture.core.database

import androidx.room.withTransaction
import info.firozansari.cleanarchitecture.core.common.TimeProvider
import info.firozansari.cleanarchitecture.core.database.entity.TaskEntity
import info.firozansari.cleanarchitecture.core.database.entity.UserEntity
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.UserRole
import javax.inject.Inject
import javax.inject.Singleton

/** Populates [CleanArchDatabase] with realistic showcase team members and tasks. */
@Singleton
class SampleDataSeeder
@Inject
constructor(
    private val database: CleanArchDatabase,
    private val timeProvider: TimeProvider,
) {
    /** Seeds sample data only when the `users` table is currently empty. */
    suspend fun seedIfEmpty() {
        database.withTransaction {
            if (database.userDao().count() == 0) {
                insertSampleRecords()
            }
        }
    }

    /** Clears all tables and inserts a fresh set of sample records atomically. */
    suspend fun resetAndSeed() {
        database.withTransaction {
            database.taskDao().deleteAll()
            database.userDao().deleteAll()
            insertSampleRecords()
        }
    }

    private suspend fun insertSampleRecords() {
        val now = timeProvider.nowEpochMillis()
        val userIds = database.userDao().upsertAll(buildSampleUsers(now))
        database.taskDao().upsertAll(buildSampleTasks(now, userIds))
    }

    private fun buildSampleUsers(now: Long): List<UserEntity> =
        listOf(
            UserEntity(
                fullName = "Amina Patel",
                email = "amina.patel@cleanarch.dev",
                role = UserRole.ENGINEERING,
                bio = "Staff Android engineer focusing on modular build performance and Compose UI.",
                isFavorite = true,
                createdAtEpochMillis = now - FOUR_DAYS_MS,
            ),
            UserEntity(
                fullName = "Marcus Chen",
                email = "marcus.chen@cleanarch.dev",
                role = UserRole.DESIGN,
                bio = "Design systems lead crafting Material 3 tokens and accessible components.",
                isFavorite = true,
                createdAtEpochMillis = now - THREE_DAYS_MS,
            ),
            UserEntity(
                fullName = "Sofia Rodriguez",
                email = "sofia.rodriguez@cleanarch.dev",
                role = UserRole.PRODUCT,
                bio = "Product manager coordinating quarterly roadmap and mobile analytics.",
                isFavorite = false,
                createdAtEpochMillis = now - TWO_DAYS_MS,
            ),
            UserEntity(
                fullName = "Liam O'Connor",
                email = "liam.oconnor@cleanarch.dev",
                role = UserRole.QA,
                bio = "Quality engineer maintaining deterministic UI test suites and CI gates.",
                isFavorite = false,
                createdAtEpochMillis = now - ONE_DAY_MS,
            ),
            UserEntity(
                fullName = "Nadia Al-Mansoor",
                email = "nadia.almansoor@cleanarch.dev",
                role = UserRole.OPERATIONS,
                bio = "Release & DevOps engineer overseeing Play Console rollouts and metrics.",
                isFavorite = true,
                createdAtEpochMillis = now - HALF_DAY_MS,
            ),
        )

    private fun buildSampleTasks(now: Long, userIds: List<Long>): List<TaskEntity> {
        val aminaId = userIds.getOrNull(0)
        val marcusId = userIds.getOrNull(1)
        val sofiaId = userIds.getOrNull(2)
        val liamId = userIds.getOrNull(3)
        val nadiaId = userIds.getOrNull(4)

        return listOf(
            TaskEntity(
                title = "Audit Compose recomposition hotspots",
                description = "Profile TaskListScreen with Layout Inspector and stabilize state models.",
                status = TaskStatus.IN_PROGRESS,
                priority = TaskPriority.HIGH,
                assigneeId = aminaId,
                createdAtEpochMillis = now - THREE_DAYS_MS,
                updatedAtEpochMillis = now - TWO_HOURS_MS,
            ),
            TaskEntity(
                title = "Finalize Material 3 dark mode contrast",
                description = "Verify WCAG AA contrast ratios across cards, status chips, and banners.",
                status = TaskStatus.TODO,
                priority = TaskPriority.HIGH,
                assigneeId = marcusId,
                createdAtEpochMillis = now - TWO_DAYS_MS,
                updatedAtEpochMillis = now - ONE_HOUR_MS,
            ),
            TaskEntity(
                title = "Add Room schema migration verification test",
                description = "Ensure exported schema JSON stays verified across database upgrades.",
                status = TaskStatus.IN_PROGRESS,
                priority = TaskPriority.HIGH,
                assigneeId = liamId,
                createdAtEpochMillis = now - TWO_DAYS_MS,
                updatedAtEpochMillis = now - THREE_HOURS_MS,
            ),
            TaskEntity(
                title = "Publish Q3 mobile architecture RFC",
                description = "Document module boundary rules and MVI contract conventions for onboarding.",
                status = TaskStatus.DONE,
                priority = TaskPriority.MEDIUM,
                assigneeId = sofiaId,
                createdAtEpochMillis = now - FOUR_DAYS_MS,
                updatedAtEpochMillis = now - ONE_DAY_MS,
            ),
            TaskEntity(
                title = "Configure CI Detekt & Kover quality gate",
                description = "Upload SARIF static analysis reports and enforce 70%+ domain coverage.",
                status = TaskStatus.DONE,
                priority = TaskPriority.HIGH,
                assigneeId = nadiaId,
                createdAtEpochMillis = now - THREE_DAYS_MS,
                updatedAtEpochMillis = now - HALF_DAY_MS,
            ),
            TaskEntity(
                title = "Review onboarding empty state copy",
                description = "Refine guidance text when filters return zero matching items.",
                status = TaskStatus.TODO,
                priority = TaskPriority.LOW,
                assigneeId = sofiaId,
                createdAtEpochMillis = now - ONE_DAY_MS,
                updatedAtEpochMillis = now - SIX_HOURS_MS,
            ),
            TaskEntity(
                title = "Benchmark KSP incremental build speed",
                description = "Measure clean vs incremental builds across Hilt and Room modules.",
                status = TaskStatus.TODO,
                priority = TaskPriority.MEDIUM,
                assigneeId = null,
                createdAtEpochMillis = now - ONE_DAY_MS,
                updatedAtEpochMillis = now - FOUR_HOURS_MS,
            ),
        )
    }

    private companion object {
        const val ONE_HOUR_MS = 3_600_000L
        const val TWO_HOURS_MS = 7_200_000L
        const val THREE_HOURS_MS = 10_800_000L
        const val FOUR_HOURS_MS = 14_400_000L
        const val SIX_HOURS_MS = 21_600_000L
        const val HALF_DAY_MS = 43_200_000L
        const val ONE_DAY_MS = 86_400_000L
        const val TWO_DAYS_MS = 172_800_000L
        const val THREE_DAYS_MS = 259_200_000L
        const val FOUR_DAYS_MS = 345_600_000L
    }
}
