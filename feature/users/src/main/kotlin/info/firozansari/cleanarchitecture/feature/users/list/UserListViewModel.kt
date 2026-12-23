package info.firozansari.cleanarchitecture.feature.users.list

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import info.firozansari.cleanarchitecture.core.common.onFailure
import info.firozansari.cleanarchitecture.core.common.onSuccess
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUsersUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.SaveUserUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ToggleUserFavoriteUseCase
import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.model.UserRole
import info.firozansari.cleanarchitecture.core.mvi.MviViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** MVI ViewModel managing search, filtering, favorite toggling, and creation of team members. */
@HiltViewModel
class UserListViewModel
@Inject
constructor(
    private val observeUsers: ObserveUsersUseCase,
    private val saveUser: SaveUserUseCase,
    private val toggleUserFavorite: ToggleUserFavoriteUseCase,
) :
    MviViewModel<UserListContract.State, UserListContract.Intent, UserListContract.Effect>(
        initialState = UserListContract.State(),
    ) {
    private data class FilterCriteria(
        val query: String = "",
        val role: UserRole? = null,
        val favoritesOnly: Boolean = false,
    )

    private val filterCriteria = MutableStateFlow(FilterCriteria())

    init {
        viewModelScope.launch {
            filterCriteria
                .flatMapLatest { criteria ->
                    observeUsers(
                        query = criteria.query,
                        role = criteria.role,
                        favoritesOnly = criteria.favoritesOnly,
                    )
                }
                .catch { throwable ->
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load team members.",
                        )
                    }
                }
                .collect { users ->
                    updateState {
                        copy(
                            isLoading = false,
                            users = users,
                            errorMessage = null,
                        )
                    }
                }
        }
    }

    override fun onIntent(intent: UserListContract.Intent) {
        when (intent) {
            is UserListContract.Intent.SearchQueryChanged -> {
                updateState { copy(query = intent.query) }
                filterCriteria.update { it.copy(query = intent.query) }
            }

            is UserListContract.Intent.RoleFilterSelected -> {
                val nextRole = if (currentState.selectedRole == intent.role) null else intent.role
                updateState { copy(selectedRole = nextRole) }
                filterCriteria.update { it.copy(role = nextRole) }
            }

            UserListContract.Intent.ToggleFavoritesOnly -> {
                val nextValue = !currentState.favoritesOnly
                updateState { copy(favoritesOnly = nextValue) }
                filterCriteria.update { it.copy(favoritesOnly = nextValue) }
            }

            is UserListContract.Intent.ToggleUserFavorite -> toggleFavorite(intent.userId, intent.isFavorite)
            is UserListContract.Intent.UserClicked ->
                emitEffect(
                    UserListContract.Effect.NavigateToUserDetail(intent.userId),
                )

            UserListContract.Intent.OpenAddUserDialog -> updateState { copy(editor = UserEditorState()) }
            UserListContract.Intent.DismissAddUserDialog -> updateState { copy(editor = null) }
            is UserListContract.Intent.EditorNameChanged ->
                updateEditor {
                    copy(fullName = intent.value, validationError = null)
                }

            is UserListContract.Intent.EditorEmailChanged ->
                updateEditor {
                    copy(email = intent.value, validationError = null)
                }

            is UserListContract.Intent.EditorRoleChanged -> updateEditor { copy(role = intent.role) }
            is UserListContract.Intent.EditorBioChanged -> updateEditor { copy(bio = intent.value) }
            UserListContract.Intent.SaveNewUser -> persistNewUser()
        }
    }

    private fun updateEditor(transform: UserEditorState.() -> UserEditorState) {
        updateState { copy(editor = editor?.transform()) }
    }

    private fun toggleFavorite(userId: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            toggleUserFavorite(userId = userId, isFavorite = isFavorite).onFailure { error ->
                emitEffect(UserListContract.Effect.ShowMessage(error.message))
            }
        }
    }

    private fun persistNewUser() {
        val form = currentState.editor ?: return
        viewModelScope.launch {
            updateEditor { copy(isSaving = true, validationError = null) }
            val result =
                saveUser(
                    User(
                        fullName = form.fullName,
                        email = form.email,
                        role = form.role,
                        bio = form.bio,
                    ),
                )
            result
                .onSuccess {
                    updateState { copy(editor = null) }
                    emitEffect(UserListContract.Effect.ShowMessage("${form.fullName.trim()} added to team."))
                }
                .onFailure { error ->
                    updateEditor { copy(isSaving = false, validationError = error.message) }
                }
        }
    }
}
