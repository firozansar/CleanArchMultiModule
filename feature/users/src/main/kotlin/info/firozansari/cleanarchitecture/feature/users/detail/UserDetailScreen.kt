package info.firozansari.cleanarchitecture.feature.users.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import info.firozansari.cleanarchitecture.core.designsystem.component.EmptyStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.LoadingStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.SectionHeader
import info.firozansari.cleanarchitecture.core.designsystem.component.TaskPriorityBadge
import info.firozansari.cleanarchitecture.core.designsystem.component.TaskStatusBadge
import info.firozansari.cleanarchitecture.core.designsystem.component.UserAvatar
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.UserDetail

/** Stateful route composable connecting [UserDetailViewModel] to [UserDetailScreen]. */
@Composable
fun UserDetailRouteScreen(onNavigateBack: () -> Unit, viewModel: UserDetailViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                UserDetailContract.Effect.NavigateBack -> onNavigateBack()
                is UserDetailContract.Effect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    UserDetailScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

/** Stateless User Detail screen composable. */
@Composable
fun UserDetailScreen(
    state: UserDetailContract.State,
    snackbarHostState: SnackbarHostState,
    onIntent: (UserDetailContract.Intent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = state.detail?.user

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = user?.fullName ?: "Member Profile") },
                navigationIcon = {
                    IconButton(onClick = { onIntent(UserDetailContract.Intent.BackClicked) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                        )
                    }
                },
                actions = {
                    if (user != null) {
                        IconButton(onClick = { onIntent(UserDetailContract.Intent.ToggleFavorite) }) {
                            Icon(
                                imageVector = if (user.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Toggle favorite",
                            )
                        }
                        IconButton(onClick = { onIntent(UserDetailContract.Intent.RequestDelete) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete team member",
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        when {
            state.isLoading ->
                LoadingStateView(
                    message = "Loading member details...",
                    modifier = Modifier.padding(innerPadding),
                )

            state.notFound || state.detail == null ->
                EmptyStateView(
                    icon = Icons.Default.TaskAlt,
                    title = "Member not found",
                    description = "This team member may have been removed.",
                    actionLabel = "Go Back",
                    onActionClick = { onIntent(UserDetailContract.Intent.BackClicked) },
                    modifier = Modifier.padding(innerPadding),
                )

            else ->
                UserDetailContent(
                    detail = state.detail,
                    onIntent = onIntent,
                    modifier = Modifier.padding(innerPadding),
                )
        }
    }

    if (state.showDeleteDialog && user != null) {
        AlertDialog(
            onDismissRequest = { onIntent(UserDetailContract.Intent.DismissDeleteDialog) },
            title = { Text(text = "Remove ${user.fullName}?") },
            text = {
                Text(
                    text = "Their assigned tasks will remain in the workspace as unassigned.",
                )
            },
            confirmButton = {
                Button(onClick = { onIntent(UserDetailContract.Intent.ConfirmDelete) }) {
                    Text(text = "Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(UserDetailContract.Intent.DismissDeleteDialog) }) {
                    Text(text = "Cancel")
                }
            },
        )
    }
}

@Composable
private fun UserDetailContent(
    detail: UserDetail,
    onIntent: (UserDetailContract.Intent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        UserAvatar(initials = detail.user.initials, size = 56.dp)
                        Column {
                            Text(
                                text = detail.user.fullName,
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = detail.user.role.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = detail.user.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (detail.user.bio.isNotBlank()) {
                        Text(
                            text = detail.user.bio,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Assigned Tasks (${detail.assignedTasks.size})")
        }

        if (detail.assignedTasks.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.TaskAlt,
                    title = "No assigned tasks",
                    description = "Assign tasks to ${detail.user.fullName} from the Tasks tab.",
                )
            }
        } else {
            items(
                items = detail.assignedTasks,
                key = { it.id },
            ) { task ->
                AssignedTaskCard(
                    task = task,
                    onCycleStatus = {
                        onIntent(
                            UserDetailContract.Intent.CycleTaskStatus(
                                taskId = task.id,
                                currentStatus = task.status,
                            ),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun AssignedTaskCard(task: Task, onCycleStatus: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(text = task.title, style = MaterialTheme.typography.titleMedium)
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskStatusBadge(status = task.status)
                    TaskPriorityBadge(priority = task.priority)
                }
            }
            IconButton(onClick = onCycleStatus) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Advance task status",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
