package info.firozansari.cleanarchitecture.feature.dashboard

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import info.firozansari.cleanarchitecture.core.designsystem.component.EmptyStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.ErrorStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.LoadingStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.MetricCard
import info.firozansari.cleanarchitecture.core.designsystem.component.SectionHeader
import info.firozansari.cleanarchitecture.core.designsystem.component.TaskPriorityBadge
import info.firozansari.cleanarchitecture.core.designsystem.component.TaskStatusBadge
import info.firozansari.cleanarchitecture.core.designsystem.component.UserAvatar
import info.firozansari.cleanarchitecture.core.designsystem.theme.CleanArchTheme
import info.firozansari.cleanarchitecture.core.model.DashboardSummary
import info.firozansari.cleanarchitecture.core.model.Task
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.TaskWithAssignee
import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.model.UserRole

/** Stateful route composable connecting [DashboardViewModel] to [DashboardScreen]. */
@Composable
fun DashboardRouteScreen(
    onNavigateToTasks: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToUserDetail: (Long) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                DashboardContract.Effect.NavigateToTasks -> onNavigateToTasks()
                DashboardContract.Effect.NavigateToUsers -> onNavigateToUsers()
                is DashboardContract.Effect.NavigateToUserDetail -> onNavigateToUserDetail(effect.userId)
                is DashboardContract.Effect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    DashboardScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

/** Stateless presentation composable for the Dashboard screen. */
@Composable
fun DashboardScreen(
    state: DashboardContract.State,
    snackbarHostState: SnackbarHostState,
    onIntent: (DashboardContract.Intent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "Workspace Overview") },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        when {
            state.isLoading ->
                LoadingStateView(
                    message = "Loading workspace metrics...",
                    modifier = Modifier.padding(innerPadding),
                )

            state.errorMessage != null ->
                ErrorStateView(
                    message = state.errorMessage,
                    onRetry = { onIntent(DashboardContract.Intent.RetryClicked) },
                    modifier = Modifier.padding(innerPadding),
                )

            state.summary != null ->
                DashboardContent(
                    summary = state.summary,
                    onIntent = onIntent,
                    modifier = Modifier.padding(innerPadding),
                )
        }
    }
}

@Composable
private fun DashboardContent(
    summary: DashboardSummary,
    onIntent: (DashboardContract.Intent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            MetricsGrid(summary = summary)
        }

        item {
            CompletionProgressCard(summary = summary)
        }

        item {
            SectionHeader(
                title = "High-Priority Focus",
                actionLabel = "All Tasks",
                onActionClick = { onIntent(DashboardContract.Intent.ViewAllTasksClicked) },
            )
        }

        if (summary.highPriorityOpenTasks.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.TaskAlt,
                    title = "All caught up",
                    description = "No open high-priority tasks right now.",
                )
            }
        } else {
            items(
                items = summary.highPriorityOpenTasks,
                key = { it.task.id },
            ) { item ->
                FocusTaskCard(
                    item = item,
                    onCycleStatus = {
                        onIntent(
                            DashboardContract.Intent.CycleTaskStatus(
                                taskId = item.task.id,
                                currentStatus = item.task.status,
                            ),
                        )
                    },
                )
            }
        }

        item {
            SectionHeader(
                title = "Favorite Team Members",
                actionLabel = "Directory",
                onActionClick = { onIntent(DashboardContract.Intent.ViewAllUsersClicked) },
            )
        }

        if (summary.favoriteUsers.isEmpty()) {
            item {
                Text(
                    text = "Star team members in the Team tab for quick access here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = summary.favoriteUsers,
                        key = { it.id },
                    ) { user ->
                        FavoriteUserChipCard(
                            user = user,
                            onClick = { onIntent(DashboardContract.Intent.UserClicked(user.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricsGrid(summary: DashboardSummary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MetricCard(
            title = "Completion",
            value = "${summary.completionPercent}%",
            subtitle = "${summary.doneCount} of ${summary.totalTasks} done",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.weight(1f),
        )
        MetricCard(
            title = "Team",
            value = summary.totalUsers.toString(),
            subtitle = "${summary.favoriteUsersCount} favorites",
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CompletionProgressCard(summary: DashboardSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Sprint Progress",
                style = MaterialTheme.typography.titleMedium,
            )
            LinearProgressIndicator(
                progress = { summary.completionPercent / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "To Do: ${summary.todoCount}",
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = "In Progress: ${summary.inProgressCount}",
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = "Done: ${summary.doneCount}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun FocusTaskCard(item: TaskWithAssignee, onCycleStatus: () -> Unit) {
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
                Text(
                    text = item.task.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TaskStatusBadge(status = item.task.status)
                    TaskPriorityBadge(priority = item.task.priority)
                }
                item.assignee?.let { assignee ->
                    Text(
                        text = "Assigned to ${assignee.fullName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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

@Composable
private fun FavoriteUserChipCard(user: User, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(160.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            UserAvatar(initials = user.initials)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = user.fullName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = user.role.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    CleanArchTheme {
        DashboardScreen(
            state =
                DashboardContract.State(
                    isLoading = false,
                    summary =
                        DashboardSummary(
                            totalUsers = 5,
                            favoriteUsersCount = 2,
                            totalTasks = 7,
                            todoCount = 3,
                            inProgressCount = 2,
                            doneCount = 2,
                            completionPercent = 28,
                            highPriorityOpenTasks =
                                listOf(
                                    TaskWithAssignee(
                                        task =
                                            Task(
                                                id = 1L,
                                                title = "Audit Compose recomposition hotspots",
                                                status = TaskStatus.IN_PROGRESS,
                                                priority = TaskPriority.HIGH,
                                            ),
                                        assignee =
                                            User(
                                                id = 1L,
                                                fullName = "Amina Patel",
                                                email = "amina@cleanarch.dev",
                                                role = UserRole.ENGINEERING,
                                                isFavorite = true,
                                            ),
                                    ),
                                ),
                            favoriteUsers =
                                listOf(
                                    User(
                                        id = 1L,
                                        fullName = "Amina Patel",
                                        email = "amina@cleanarch.dev",
                                        role = UserRole.ENGINEERING,
                                        isFavorite = true,
                                    ),
                                ),
                        ),
                ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
