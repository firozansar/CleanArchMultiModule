package info.firozansari.cleanarchitecture.feature.users.list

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PeopleOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import info.firozansari.cleanarchitecture.core.designsystem.component.AppSearchBar
import info.firozansari.cleanarchitecture.core.designsystem.component.EmptyStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.LoadingStateView
import info.firozansari.cleanarchitecture.core.designsystem.component.UserAvatar
import info.firozansari.cleanarchitecture.core.designsystem.theme.CleanArchTheme
import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.model.UserRole

/** Stateful route composable connecting [UserListViewModel] to [UserListScreen]. */
@Composable
fun UserListRouteScreen(onNavigateToUserDetail: (Long) -> Unit, viewModel: UserListViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is UserListContract.Effect.NavigateToUserDetail -> onNavigateToUserDetail(effect.userId)
                is UserListContract.Effect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    UserListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

/** Stateless Team Directory screen composable. */
@Composable
fun UserListScreen(
    state: UserListContract.State,
    snackbarHostState: SnackbarHostState,
    onIntent: (UserListContract.Intent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "Team Directory") },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(UserListContract.Intent.OpenAddUserDialog) },
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add team member")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        ) {
            AppSearchBar(
                query = state.query,
                placeholder = "Search by name, email, or bio",
                onQueryChange = { onIntent(UserListContract.Intent.SearchQueryChanged(it)) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            UserFilterRow(
                selectedRole = state.selectedRole,
                favoritesOnly = state.favoritesOnly,
                onToggleFavorites = { onIntent(UserListContract.Intent.ToggleFavoritesOnly) },
                onSelectRole = { onIntent(UserListContract.Intent.RoleFilterSelected(it)) },
            )

            when {
                state.isLoading -> LoadingStateView(message = "Loading team...")
                state.users.isEmpty() ->
                    EmptyStateView(
                        icon = Icons.Default.PeopleOutline,
                        title = "No matching team members",
                        description = "Adjust your filters or add a new member to the workspace.",
                        actionLabel = "Add Member",
                        onActionClick = { onIntent(UserListContract.Intent.OpenAddUserDialog) },
                    )

                else ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.users,
                            key = { it.id },
                        ) { user ->
                            UserCard(
                                user = user,
                                onClick = { onIntent(UserListContract.Intent.UserClicked(user.id)) },
                                onToggleFavorite = {
                                    onIntent(
                                        UserListContract.Intent.ToggleUserFavorite(
                                            userId = user.id,
                                            isFavorite = !user.isFavorite,
                                        ),
                                    )
                                },
                            )
                        }
                    }
            }
        }
    }

    state.editor?.let { editor ->
        AddUserDialog(
            editor = editor,
            onIntent = onIntent,
        )
    }
}

@Composable
private fun UserFilterRow(
    selectedRole: UserRole?,
    favoritesOnly: Boolean,
    onToggleFavorites: () -> Unit,
    onSelectRole: (UserRole?) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(
                selected = favoritesOnly,
                onClick = onToggleFavorites,
                label = { Text(text = "Favorites") },
            )
        }
        items(UserRole.entries) { role ->
            FilterChip(
                selected = selectedRole == role,
                onClick = { onSelectRole(role) },
                label = { Text(text = role.displayName) },
            )
        }
    }
}

@Composable
private fun UserCard(user: User, onClick: () -> Unit, onToggleFavorite: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            UserAvatar(initials = user.initials)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = user.role.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (user.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (user.isFavorite) "Remove from favorites" else "Add to favorites",
                    tint =
                        if (user.isFavorite) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
        }
    }
}

@Composable
private fun AddUserDialog(editor: UserEditorState, onIntent: (UserListContract.Intent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onIntent(UserListContract.Intent.DismissAddUserDialog) },
        title = { Text(text = "New Team Member") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = editor.fullName,
                    onValueChange = { onIntent(UserListContract.Intent.EditorNameChanged(it)) },
                    label = { Text(text = "Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = editor.email,
                    onValueChange = { onIntent(UserListContract.Intent.EditorEmailChanged(it)) },
                    label = { Text(text = "Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(text = "Role", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(UserRole.entries) { role ->
                        FilterChip(
                            selected = editor.role == role,
                            onClick = { onIntent(UserListContract.Intent.EditorRoleChanged(role)) },
                            label = { Text(text = role.displayName) },
                        )
                    }
                }
                OutlinedTextField(
                    value = editor.bio,
                    onValueChange = { onIntent(UserListContract.Intent.EditorBioChanged(it)) },
                    label = { Text(text = "Bio (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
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
                onClick = { onIntent(UserListContract.Intent.SaveNewUser) },
                enabled = !editor.isSaving,
            ) {
                Text(text = "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = { onIntent(UserListContract.Intent.DismissAddUserDialog) }) {
                Text(text = "Cancel")
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun UserListScreenPreview() {
    CleanArchTheme {
        UserListScreen(
            state =
                UserListContract.State(
                    isLoading = false,
                    users =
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
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
