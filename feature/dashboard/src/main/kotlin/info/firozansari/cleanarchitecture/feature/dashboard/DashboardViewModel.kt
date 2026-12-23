package info.firozansari.cleanarchitecture.feature.dashboard

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import info.firozansari.cleanarchitecture.core.common.onFailure
import info.firozansari.cleanarchitecture.core.common.onSuccess
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveDashboardSummaryUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateTaskStatusUseCase
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.mvi.MviViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/** MVI ViewModel powering [DashboardScreen]. */
@HiltViewModel
class DashboardViewModel
@Inject
constructor(
    private val observeDashboardSummary: ObserveDashboardSummaryUseCase,
    private val updateTaskStatus: UpdateTaskStatusUseCase,
) :
    MviViewModel<DashboardContract.State, DashboardContract.Intent, DashboardContract.Effect>(
        initialState = DashboardContract.State(),
    ) {
    private var observeJob: Job? = null

    init {
        startObserving()
    }

    override fun onIntent(intent: DashboardContract.Intent) {
        when (intent) {
            is DashboardContract.Intent.CycleTaskStatus ->
                cycleTaskStatus(
                    taskId = intent.taskId,
                    currentStatus = intent.currentStatus,
                )

            is DashboardContract.Intent.UserClicked ->
                emitEffect(
                    DashboardContract.Effect.NavigateToUserDetail(intent.userId),
                )

            DashboardContract.Intent.ViewAllTasksClicked ->
                emitEffect(
                    DashboardContract.Effect.NavigateToTasks,
                )

            DashboardContract.Intent.ViewAllUsersClicked ->
                emitEffect(
                    DashboardContract.Effect.NavigateToUsers,
                )

            DashboardContract.Intent.RetryClicked -> startObserving()
        }
    }

    private fun startObserving() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            updateState { copy(isLoading = true, errorMessage = null) }
            observeDashboardSummary()
                .catch { throwable ->
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Failed to load dashboard.",
                        )
                    }
                }
                .collect { summary ->
                    updateState {
                        copy(
                            isLoading = false,
                            summary = summary,
                            errorMessage = null,
                        )
                    }
                }
        }
    }

    private fun cycleTaskStatus(taskId: Long, currentStatus: TaskStatus) {
        viewModelScope.launch {
            val nextStatus = currentStatus.next()
            updateTaskStatus(taskId = taskId, newStatus = nextStatus)
                .onSuccess {
                    emitEffect(DashboardContract.Effect.ShowMessage("Moved to ${nextStatus.displayName}"))
                }
                .onFailure { error ->
                    emitEffect(DashboardContract.Effect.ShowMessage(error.message))
                }
        }
    }
}
