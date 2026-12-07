package info.firozansari.cleanarchitecture.feature.tasks

import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.TaskWithAssignee
import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.mvi.UiEffect
import info.firozansari.cleanarchitecture.core.mvi.UiIntent
import info.firozansari.cleanarchitecture.core.mvi.UiState

/**
 * Editable form state for creating or updating a workspace [Task].
 */
data class TaskEditorState(
    val editingTaskId: Long = 0L,
    val title: String = "",
    val description: String = "",
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val assigneeId: Long? = null,
    val createdAtEpochMillis: Long = 0L,
    val validationError: String? = null,
    val isSaving: Boolean = false,
) {
    /** Returns `true` when editing an existing persisted task. */
    val isEditing: Boolean
        get() = editingTaskId != 0L
}

/**
 * MVI contract for the Tasks feature.
 */
object TaskListContract {
    /** Immutable state rendered by [TaskListScreen]. */
    data class State(
        val isLoading: Boolean = true,
        val tasks: List<TaskWithAssignee> = emptyList(),
        val availableAssignees: List<User> = emptyList(),
        val query: String = "",
        val selectedStatus: TaskStatus? = null,
        val selectedPriority: TaskPriority? = null,
        val compactCards: Boolean = false,
        val editor: TaskEditorState? = null,
        val errorMessage: String? = null,
    ) : UiState

    /** User interactions dispatched from [TaskListScreen]. */
    sealed interface Intent : UiIntent {
        data class SearchQueryChanged(
            val query: String,
        ) : Intent

        data class StatusFilterSelected(
            val status: TaskStatus?,
        ) : Intent

        data class PriorityFilterSelected(
            val priority: TaskPriority?,
        ) : Intent

        data class CycleTaskStatus(
            val taskId: Long,
            val currentStatus: TaskStatus,
        ) : Intent

        data class DeleteTask(
            val task: Task,
        ) : Intent

        data class UndoDeleteTask(
            val task: Task,
        ) : Intent

        data class AssigneeClicked(
            val userId: Long,
        ) : Intent

        data object OpenCreateTaskDialog : Intent

        data class OpenEditTaskDialog(
            val task: Task,
        ) : Intent

        data object DismissTaskDialog : Intent

        data class EditorTitleChanged(
            val value: String,
        ) : Intent

        data class EditorDescriptionChanged(
            val value: String,
        ) : Intent

        data class EditorStatusChanged(
            val status: TaskStatus,
        ) : Intent

        data class EditorPriorityChanged(
            val priority: TaskPriority,
        ) : Intent

        data class EditorAssigneeChanged(
            val assigneeId: Long?,
        ) : Intent

        data object SaveTask : Intent
    }

    /** One-off side effects emitted by [TaskListViewModel]. */
    sealed interface Effect : UiEffect {
        data class NavigateToUserDetail(
            val userId: Long,
        ) : Effect

        data class ShowUndoDelete(
            val deletedTask: Task,
        ) : Effect

        data class ShowMessage(
            val message: String,
        ) : Effect
    }
}
