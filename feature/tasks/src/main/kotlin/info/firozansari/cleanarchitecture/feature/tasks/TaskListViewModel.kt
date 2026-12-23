package info.firozansari.cleanarchitecture.feature.tasks

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import info.firozansari.cleanarchitecture.core.common.onFailure
import info.firozansari.cleanarchitecture.core.common.onSuccess
import info.firozansari.cleanarchitecture.core.domain.usecase.DeleteTaskUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveTasksUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUserPreferencesUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUsersUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.SaveTaskUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.TaskFilter
import info.firozansari.cleanarchitecture.core.domain.usecase.UpdateTaskStatusUseCase
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.mvi.MviViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** MVI ViewModel managing task filtering, CRUD operations, status transitions, and undo deletion. */
@HiltViewModel
class TaskListViewModel
@Inject
constructor(
    private val observeTasks: ObserveTasksUseCase,
    private val observeUsers: ObserveUsersUseCase,
    private val observeUserPreferences: ObserveUserPreferencesUseCase,
    private val saveTask: SaveTaskUseCase,
    private val updateTaskStatus: UpdateTaskStatusUseCase,
    private val deleteTask: DeleteTaskUseCase,
) :
    MviViewModel<TaskListContract.State, TaskListContract.Intent, TaskListContract.Effect>(
        initialState = TaskListContract.State(),
    ) {
    private val filterFlow = MutableStateFlow(TaskFilter())

    init {
        observeTaskStream()
        observeAssigneeStream()
        observePreferenceStream()
    }

    override fun onIntent(intent: TaskListContract.Intent) {
        when (intent) {
            is TaskListContract.Intent.SearchQueryChanged -> updateSearchQuery(intent.query)
            is TaskListContract.Intent.StatusFilterSelected -> toggleStatusFilter(intent.status)
            is TaskListContract.Intent.PriorityFilterSelected -> togglePriorityFilter(intent.priority)
            is TaskListContract.Intent.CycleTaskStatus -> cycleStatus(intent.taskId, intent.currentStatus)
            is TaskListContract.Intent.DeleteTask -> removeTask(intent.task)
            is TaskListContract.Intent.UndoDeleteTask -> restoreTask(intent.task)
            is TaskListContract.Intent.AssigneeClicked ->
                emitEffect(
                    TaskListContract.Effect.NavigateToUserDetail(intent.userId),
                )
            else -> handleEditorIntent(intent)
        }
    }

    private fun handleEditorIntent(intent: TaskListContract.Intent) {
        when (intent) {
            TaskListContract.Intent.OpenCreateTaskDialog -> updateState { copy(editor = TaskEditorState()) }
            is TaskListContract.Intent.OpenEditTaskDialog -> openEditDialog(intent.task)
            TaskListContract.Intent.DismissTaskDialog -> updateState { copy(editor = null) }
            is TaskListContract.Intent.EditorTitleChanged ->
                updateEditor {
                    copy(title = intent.value, validationError = null)
                }
            is TaskListContract.Intent.EditorDescriptionChanged -> updateEditor { copy(description = intent.value) }
            is TaskListContract.Intent.EditorStatusChanged -> updateEditor { copy(status = intent.status) }
            is TaskListContract.Intent.EditorPriorityChanged -> updateEditor { copy(priority = intent.priority) }
            is TaskListContract.Intent.EditorAssigneeChanged -> updateEditor { copy(assigneeId = intent.assigneeId) }
            TaskListContract.Intent.SaveTask -> persistTask()
            else -> Unit
        }
    }

    private fun updateSearchQuery(query: String) {
        updateState { copy(query = query) }
        filterFlow.update { it.copy(query = query) }
    }

    private fun toggleStatusFilter(status: TaskStatus?) {
        val nextStatus = if (currentState.selectedStatus == status) null else status
        updateState { copy(selectedStatus = nextStatus) }
        filterFlow.update { it.copy(status = nextStatus) }
    }

    private fun togglePriorityFilter(priority: TaskPriority?) {
        val nextPriority = if (currentState.selectedPriority == priority) null else priority
        updateState { copy(selectedPriority = nextPriority) }
        filterFlow.update { it.copy(priority = nextPriority) }
    }

    private fun observeTaskStream() {
        viewModelScope.launch {
            filterFlow
                .flatMapLatest { filter -> observeTasks(filter) }
                .catch { throwable ->
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load tasks.",
                        )
                    }
                }
                .collect { tasks ->
                    updateState {
                        copy(
                            isLoading = false,
                            tasks = tasks,
                            errorMessage = null,
                        )
                    }
                }
        }
    }

    private fun observeAssigneeStream() {
        viewModelScope.launch {
            observeUsers().collect { users ->
                updateState { copy(availableAssignees = users) }
            }
        }
    }

    private fun observePreferenceStream() {
        viewModelScope.launch {
            observeUserPreferences().collect { prefs ->
                updateState { copy(compactCards = prefs.compactTaskCards) }
            }
        }
    }

    private fun openEditDialog(task: Task) {
        updateState {
            copy(
                editor =
                    TaskEditorState(
                        editingTaskId = task.id,
                        title = task.title,
                        description = task.description,
                        status = task.status,
                        priority = task.priority,
                        assigneeId = task.assigneeId,
                        createdAtEpochMillis = task.createdAtEpochMillis,
                    ),
            )
        }
    }

    private fun updateEditor(transform: TaskEditorState.() -> TaskEditorState) {
        updateState { copy(editor = editor?.transform()) }
    }

    private fun cycleStatus(taskId: Long, currentStatus: TaskStatus) {
        viewModelScope.launch {
            val nextStatus = currentStatus.next()
            updateTaskStatus(taskId = taskId, newStatus = nextStatus)
                .onSuccess {
                    emitEffect(TaskListContract.Effect.ShowMessage("Moved to ${nextStatus.displayName}"))
                }
                .onFailure { error ->
                    emitEffect(TaskListContract.Effect.ShowMessage(error.message))
                }
        }
    }

    private fun removeTask(task: Task) {
        viewModelScope.launch {
            deleteTask(task.id)
                .onSuccess {
                    emitEffect(TaskListContract.Effect.ShowUndoDelete(deletedTask = task))
                }
                .onFailure { error ->
                    emitEffect(TaskListContract.Effect.ShowMessage(error.message))
                }
        }
    }

    private fun restoreTask(task: Task) {
        viewModelScope.launch {
            saveTask(task.copy(id = 0L))
                .onSuccess {
                    emitEffect(TaskListContract.Effect.ShowMessage("Task restored."))
                }
                .onFailure { error ->
                    emitEffect(TaskListContract.Effect.ShowMessage(error.message))
                }
        }
    }

    private fun persistTask() {
        val form = currentState.editor ?: return
        viewModelScope.launch {
            updateEditor { copy(isSaving = true, validationError = null) }
            val result =
                saveTask(
                    Task(
                        id = form.editingTaskId,
                        title = form.title,
                        description = form.description,
                        status = form.status,
                        priority = form.priority,
                        assigneeId = form.assigneeId,
                        createdAtEpochMillis = form.createdAtEpochMillis,
                    ),
                )
            result
                .onSuccess {
                    val label = if (form.isEditing) "Task updated." else "Task created."
                    updateState { copy(editor = null) }
                    emitEffect(TaskListContract.Effect.ShowMessage(label))
                }
                .onFailure { error ->
                    updateEditor { copy(isSaving = false, validationError = error.message) }
                }
        }
    }
}
