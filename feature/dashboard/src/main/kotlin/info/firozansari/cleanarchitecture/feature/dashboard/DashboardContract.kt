package info.firozansari.cleanarchitecture.feature.dashboard

import info.firozansari.cleanarchitecture.core.model.DashboardSummary
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.mvi.UiEffect
import info.firozansari.cleanarchitecture.core.mvi.UiIntent
import info.firozansari.cleanarchitecture.core.mvi.UiState

/**
 * MVI contract for the workspace Dashboard feature.
 */
object DashboardContract {
    /** Immutable state rendered by [DashboardScreen]. */
    data class State(
        val isLoading: Boolean = true,
        val summary: DashboardSummary? = null,
        val errorMessage: String? = null,
    ) : UiState

    /** User interactions dispatched from [DashboardScreen]. */
    sealed interface Intent : UiIntent {
        data class CycleTaskStatus(
            val taskId: Long,
            val currentStatus: TaskStatus,
        ) : Intent

        data class UserClicked(
            val userId: Long,
        ) : Intent

        data object ViewAllTasksClicked : Intent

        data object ViewAllUsersClicked : Intent

        data object RetryClicked : Intent
    }

    /** One-off side effects handled by the Dashboard host. */
    sealed interface Effect : UiEffect {
        data object NavigateToTasks : Effect

        data object NavigateToUsers : Effect

        data class NavigateToUserDetail(
            val userId: Long,
        ) : Effect

        data class ShowMessage(
            val message: String,
        ) : Effect
    }
}
