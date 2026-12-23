package info.firozansari.cleanarchitecture.core.model

/**
 * Cross-domain summary model powering the workspace Dashboard.
 */
public data class DashboardSummary(
    public val totalUsers: Int,
    public val favoriteUsersCount: Int,
    public val totalTasks: Int,
    public val todoCount: Int,
    public val inProgressCount: Int,
    public val doneCount: Int,
    public val completionPercent: Int,
    public val highPriorityOpenTasks: List<TaskWithAssignee>,
    public val favoriteUsers: List<User>,
)

/**
 * User-selectable application appearance mode.
 */
public enum class ThemeMode(public val displayName: String) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark"),
}

/**
 * Persisted user preferences.
 */
public data class UserPreferences(
    public val themeMode: ThemeMode = ThemeMode.SYSTEM,
    public val compactTaskCards: Boolean = false,
)
