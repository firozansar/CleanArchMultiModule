package info.firozansari.cleanarchitecture.feature.users.detail

import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.UserDetail
import info.firozansari.cleanarchitecture.core.mvi.UiEffect
import info.firozansari.cleanarchitecture.core.mvi.UiIntent
import info.firozansari.cleanarchitecture.core.mvi.UiState

/**
 * MVI contract for the User Detail screen.
 */
object UserDetailContract {
    /** Immutable state rendered by [UserDetailScreen]. */
    data class State(
        val isLoading: Boolean = true,
        val detail: UserDetail? = null,
        val showDeleteDialog: Boolean = false,
        val notFound: Boolean = false,
    ) : UiState

    /** User interactions dispatched from [UserDetailScreen]. */
    sealed interface Intent : UiIntent {
        data object BackClicked : Intent

        data object ToggleFavorite : Intent

        data class CycleTaskStatus(
            val taskId: Long,
            val currentStatus: TaskStatus,
        ) : Intent

        data object RequestDelete : Intent

        data object DismissDeleteDialog : Intent

        data object ConfirmDelete : Intent
    }

    /** One-off side effects emitted by [UserDetailViewModel]. */
    sealed interface Effect : UiEffect {
        data object NavigateBack : Effect

        data class ShowMessage(
            val message: String,
        ) : Effect
    }
}
