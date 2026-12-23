package info.firozansari.cleanarchitecture.feature.users.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import info.firozansari.cleanarchitecture.core.common.onFailure
import info.firozansari.cleanarchitecture.core.common.onSuccess
import info.firozansari.cleanarchitecture.core.domain.usecase.DeleteUserUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUserDetailUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ToggleUserFavoriteUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateTaskStatusUseCase
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.mvi.MviViewModel
import info.firozansari.cleanarchitecture.feature.users.navigation.UserDetailRoute
import javax.inject.Inject
import kotlinx.coroutines.launch

/** MVI ViewModel managing a single team member's profile and assigned tasks. */
@HiltViewModel
class UserDetailViewModel
@Inject
constructor(
    savedStateHandle: SavedStateHandle,
    private val observeUserDetail: ObserveUserDetailUseCase,
    private val toggleUserFavorite: ToggleUserFavoriteUseCase,
    private val deleteUser: DeleteUserUseCase,
    private val updateTaskStatus: UpdateTaskStatusUseCase,
) :
    MviViewModel<UserDetailContract.State, UserDetailContract.Intent, UserDetailContract.Effect>(
        initialState = UserDetailContract.State(),
    ) {
    private val userId: Long =
        savedStateHandle.get<Long>(ARG_USER_ID) ?: savedStateHandle.toRoute<UserDetailRoute>().userId

    companion object {
        internal const val ARG_USER_ID = "userId"
    }

    init {
        viewModelScope.launch {
            observeUserDetail(userId).collect { detail ->
                updateState {
                    copy(
                        isLoading = false,
                        detail = detail,
                        notFound = detail == null,
                    )
                }
            }
        }
    }

    override fun onIntent(intent: UserDetailContract.Intent) {
        when (intent) {
            UserDetailContract.Intent.BackClicked -> emitEffect(UserDetailContract.Effect.NavigateBack)
            UserDetailContract.Intent.ToggleFavorite -> toggleFavorite()
            is UserDetailContract.Intent.CycleTaskStatus -> cycleStatus(intent.taskId, intent.currentStatus)
            UserDetailContract.Intent.RequestDelete -> updateState { copy(showDeleteDialog = true) }
            UserDetailContract.Intent.DismissDeleteDialog -> updateState { copy(showDeleteDialog = false) }
            UserDetailContract.Intent.ConfirmDelete -> confirmDelete()
        }
    }

    private fun toggleFavorite() {
        val currentUser = currentState.detail?.user ?: return
        viewModelScope.launch {
            toggleUserFavorite(
                    userId = currentUser.id,
                    isFavorite = !currentUser.isFavorite,
                )
                .onFailure { error ->
                    emitEffect(UserDetailContract.Effect.ShowMessage(error.message))
                }
        }
    }

    private fun cycleStatus(taskId: Long, currentStatus: TaskStatus) {
        viewModelScope.launch {
            val nextStatus = currentStatus.next()
            updateTaskStatus(taskId = taskId, newStatus = nextStatus)
                .onSuccess {
                    emitEffect(UserDetailContract.Effect.ShowMessage("Task moved to ${nextStatus.displayName}"))
                }
                .onFailure { error ->
                    emitEffect(UserDetailContract.Effect.ShowMessage(error.message))
                }
        }
    }

    private fun confirmDelete() {
        val targetId = currentState.detail?.user?.id ?: return
        viewModelScope.launch {
            updateState { copy(showDeleteDialog = false) }
            deleteUser(targetId)
                .onSuccess {
                    emitEffect(UserDetailContract.Effect.NavigateBack)
                }
                .onFailure { error ->
                    emitEffect(UserDetailContract.Effect.ShowMessage(error.message))
                }
        }
    }
}
