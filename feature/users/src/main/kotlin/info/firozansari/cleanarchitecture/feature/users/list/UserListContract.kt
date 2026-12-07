package info.firozansari.cleanarchitecture.feature.users.list

import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.model.UserRole
import info.firozansari.cleanarchitecture.core.mvi.UiEffect
import info.firozansari.cleanarchitecture.core.mvi.UiIntent
import info.firozansari.cleanarchitecture.core.mvi.UiState

/**
 * Editable form state for creating a new team member.
 */
data class UserEditorState(
    val fullName: String = "",
    val email: String = "",
    val role: UserRole = UserRole.ENGINEERING,
    val bio: String = "",
    val validationError: String? = null,
    val isSaving: Boolean = false,
)

/**
 * MVI contract for the Team Directory list screen.
 */
object UserListContract {
    /** Immutable state rendered by [UserListScreen]. */
    data class State(
        val isLoading: Boolean = true,
        val users: List<User> = emptyList(),
        val query: String = "",
        val selectedRole: UserRole? = null,
        val favoritesOnly: Boolean = false,
        val editor: UserEditorState? = null,
        val errorMessage: String? = null,
    ) : UiState

    /** User interactions dispatched from [UserListScreen]. */
    sealed interface Intent : UiIntent {
        data class SearchQueryChanged(
            val query: String,
        ) : Intent

        data class RoleFilterSelected(
            val role: UserRole?,
        ) : Intent

        data object ToggleFavoritesOnly : Intent

        data class ToggleUserFavorite(
            val userId: Long,
            val isFavorite: Boolean,
        ) : Intent

        data class UserClicked(
            val userId: Long,
        ) : Intent

        data object OpenAddUserDialog : Intent

        data object DismissAddUserDialog : Intent

        data class EditorNameChanged(
            val value: String,
        ) : Intent

        data class EditorEmailChanged(
            val value: String,
        ) : Intent

        data class EditorRoleChanged(
            val role: UserRole,
        ) : Intent

        data class EditorBioChanged(
            val value: String,
        ) : Intent

        data object SaveNewUser : Intent
    }

    /** One-off side effects emitted by [UserListViewModel]. */
    sealed interface Effect : UiEffect {
        data class NavigateToUserDetail(
            val userId: Long,
        ) : Effect

        data class ShowMessage(
            val message: String,
        ) : Effect
    }
}
