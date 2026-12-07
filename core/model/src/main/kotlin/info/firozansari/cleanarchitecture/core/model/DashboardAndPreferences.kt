package info.firozansari.cleanarchitecture.core.model

/**
 * Cross-domain summary model powering the workspace Dashboard.
 */
data class DashboardSummary(
    val totalUsers: Int,
    val favoriteUsersCount: Int,
    val totalTasks: Int,
    val todoCount: Int,
    val inProgressCount: Int,
    val doneCount: Int,
    val completionPercent: Int,
    val highPriorityOpenTasks: List<TaskWithAssignee>,
    val favoriteUsers: List<User>,
)

/**
 * User-selectable application appearance mode.
 */
enum class ThemeMode(
    val displayName: String,
) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark"),
}

/**
 * Persisted user preferences.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val compactTaskCards: Boolean = false,
)
