package info.firozansari.cleanarchitecture.feature.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import info.firozansari.cleanarchitecture.core.designsystem.component.AppSearchBar
import info.firozansari.cleanarchitecture.core.designsystem.component.EmptyStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.LoadingStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.TaskPriorityBadge
import info.firozansari.cleanarchitecture.core.designsystem.component.TaskStatusBadge
import info.firozansari.cleanarchitecture.core.designsystem.theme.CleanArchTheme
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.TaskWithAssignee
import info.firozansari.cleanarchitecture.core.model.User

/** Stateful route composable connecting [TaskListViewModel] to [TaskListScreen]. */
@Composable
fun TaskListRouteScreen(onNavigateToUserDetail: (Long) -> Unit, viewModel: TaskListViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TaskListContract.Effect.NavigateToUserDetail -> onNavigateToUserDetail(effect.userId)
                is TaskListContract.Effect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                is TaskListContract.Effect.ShowUndoDelete -> {
                    val result =
                        snackbarHostState.showSnackbar(
                            message = "Deleted \"${effect.deletedTask.title}\"",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short,
                        )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onIntent(TaskListContract.Intent.UndoDeleteTask(effect.deletedTask))
                    }
                }
            }
        }
    }

    TaskListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

/** Stateless Task Board screen composable. */
@Composable
fun TaskListScreen(
    state: TaskListContract.State,
    snackbarHostState: SnackbarHostState,
    onIntent: (TaskListContract.Intent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "Tasks") },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(TaskListContract.Intent.OpenCreateTaskDialog) },
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create task")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        ) {
            AppSearchBar(
                query = state.query,
                placeholder = "Search tasks...",
                onQueryChange = { onIntent(TaskListContract.Intent.SearchQueryChanged(it)) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            TaskFilterChips(
                selectedStatus = state.selectedStatus,
                selectedPriority = state.selectedPriority,
                onSelectStatus = { onIntent(TaskListContract.Intent.StatusFilterSelected(it)) },
                onSelectPriority = { onIntent(TaskListContract.Intent.PriorityFilterSelected(it)) },
            )

            when {
                state.isLoading -> LoadingStateView(message = "Loading tasks...")
                state.tasks.isEmpty() ->
                    EmptyStateView(
                        icon = Icons.Default.TaskAlt,
                        title = "No matching tasks",
                        description = "Clear filters or create a new task to get started.",
                        actionLabel = "Create Task",
                        onActionClick = { onIntent(TaskListContract.Intent.OpenCreateTaskDialog) },
                    )

                else ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.tasks,
                            key = { it.task.id },
                        ) { item ->
                            TaskItemCard(
                                item = item,
                                compact = state.compactCards,
                                onEdit = { onIntent(TaskListContract.Intent.OpenEditTaskDialog(item.task)) },
                                onCycleStatus = {
                                    onIntent(
                                        TaskListContract.Intent.CycleTaskStatus(
                                            taskId = item.task.id,
                                            currentStatus = item.task.status,
                                        ),
                                    )
                                },
                                onDelete = { onIntent(TaskListContract.Intent.DeleteTask(item.task)) },
                                onAssigneeClick = { userId ->
                                    onIntent(TaskListContract.Intent.AssigneeClicked(userId))
                                },
                            )
                        }
                    }
            }
        }
    }

    state.editor?.let { editor ->
        TaskEditorDialog(
            editor = editor,
            assignees = state.availableAssignees,
            onIntent = onIntent,
        )
    }
}

@Composable
private fun TaskFilterChips(
    selectedStatus: TaskStatus?,
    selectedPriority: TaskPriority?,
    onSelectStatus: (TaskStatus?) -> Unit,
    onSelectPriority: (TaskPriority?) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(TaskStatus.entries) { status ->
            FilterChip(
                selected = selectedStatus == status,
                onClick = { onSelectStatus(status) },
                label = { Text(text = status.displayName) },
            )
        }
        items(TaskPriority.entries) { priority ->
            FilterChip(
                selected = selectedPriority == priority,
                onClick = { onSelectPriority(priority) },
                label = { Text(text = "${priority.displayName} Priority") },
            )
        }
    }
}

@Composable
private fun TaskItemCard(
    item: TaskWithAssignee,
    compact: Boolean,
    onEdit: () -> Unit,
    onCycleStatus: () -> Unit,
    onDelete: () -> Unit,
    onAssigneeClick: (Long) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.task.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCycleStatus) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Advance status",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit task",
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete task",
                    )
                }
            }

            if (!compact && item.task.description.isNotBlank()) {
                Text(
                    text = item.task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskStatusBadge(status = item.task.status)
                TaskPriorityBadge(priority = item.task.priority)
                item.assignee?.let { assignee ->
                    AssistChip(
                        onClick = { onAssigneeClick(assignee.id) },
                        label = { Text(text = assignee.fullName) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    editor: TaskEditorState,
    assignees: List<User>,
    onIntent: (TaskListContract.Intent) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onIntent(TaskListContract.Intent.DismissTaskDialog) },
        title = { Text(text = if (editor.isEditing) "Edit Task" else "Create Task") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = editor.title,
                    onValueChange = { onIntent(TaskListContract.Intent.EditorTitleChanged(it)) },
                    label = { Text(text = "Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = editor.description,
                    onValueChange = { onIntent(TaskListContract.Intent.EditorDescriptionChanged(it)) },
                    label = { Text(text = "Description") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(text = "Status", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TaskStatus.entries) { status ->
                        FilterChip(
                            selected = editor.status == status,
                            onClick = { onIntent(TaskListContract.Intent.EditorStatusChanged(status)) },
                            label = { Text(text = status.displayName) },
                        )
                    }
                }
                Text(text = "Priority", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TaskPriority.entries) { priority ->
                        FilterChip(
                            selected = editor.priority == priority,
                            onClick = { onIntent(TaskListContract.Intent.EditorPriorityChanged(priority)) },
                            label = { Text(text = priority.displayName) },
                        )
                    }
                }
                Text(text = "Assignee", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = editor.assigneeId == null,
                            onClick = { onIntent(TaskListContract.Intent.EditorAssigneeChanged(null)) },
                            label = { Text(text = "Unassigned") },
                        )
                    }
                    items(assignees, key = { it.id }) { user ->
                        FilterChip(
                            selected = editor.assigneeId == user.id,
                            onClick = { onIntent(TaskListContract.Intent.EditorAssigneeChanged(user.id)) },
                            label = { Text(text = user.fullName) },
                        )
                    }
                }
                editor.validationError?.let { error ->
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onIntent(TaskListContract.Intent.SaveTask) },
                enabled = !editor.isSaving,
            ) {
                Text(text = "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = { onIntent(TaskListContract.Intent.DismissTaskDialog) }) {
                Text(text = "Cancel")
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun TaskListScreenPreview() {
    CleanArchTheme {
        TaskListScreen(
            state =
                TaskListContract.State(
                    isLoading = false,
                    tasks =
                        listOf(
                            TaskWithAssignee(
                                task =
                                    Task(
                                        id = 1L,
                                        title = "Audit Compose performance",
                                        description = "Inspect recomposition counts in Layout Inspector",
                                        status = TaskStatus.IN_PROGRESS,
                                        priority = TaskPriority.HIGH,
                                    ),
                                assignee = null,
                            ),
                        ),
                ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
