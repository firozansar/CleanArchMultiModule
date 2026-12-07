package info.firozansari.cleanarchitecture.feature.settings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import info.firozansari.cleanarchitecture.core.designsystem.theme.CleanArchTheme
import info.firozansari.cleanarchitecture.core.model.ThemeMode

/**
 * Stateful route composable connecting [SettingsViewModel] to [SettingsScreen].
 */
@Composable
fun SettingsRouteScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsContract.Effect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    SettingsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

/**
 * Stateless presentation composable for application settings.
 */
@Composable
fun SettingsScreen(
    state: SettingsContract.State,
    snackbarHostState: SnackbarHostState,
    onIntent: (SettingsContract.Intent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "Settings") },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppearanceSection(
                    selectedMode = state.themeMode,
                    onSelectMode = { onIntent(SettingsContract.Intent.SelectThemeMode(it)) },
                )
            }

            item {
                LayoutDensitySection(
                    compactEnabled = state.compactTaskCards,
                    onToggleCompact = { onIntent(SettingsContract.Intent.ToggleCompactTaskCards(it)) },
                )
            }

            item {
                WorkspaceDataSection(
                    isResetting = state.isResettingData,
                    onRequestReset = { onIntent(SettingsContract.Intent.RequestResetSampleData) },
                )
            }

            item {
                ArchitectureInfoCard()
            }
        }
    }

    if (state.showResetDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(SettingsContract.Intent.DismissResetDialog) },
            title = { Text(text = "Reset sample data?") },
            text = {
                Text(
                    text = "This clears all local team members and tasks and restores the default demo dataset.",
                )
            },
            confirmButton = {
                Button(onClick = { onIntent(SettingsContract.Intent.ConfirmResetSampleData) }) {
                    Text(text = "Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(SettingsContract.Intent.DismissResetDialog) }) {
                    Text(text = "Cancel")
                }
            },
        )
    }
}

@Composable
private fun AppearanceSection(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ThemeMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectMode(mode) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = mode == selectedMode,
                        onClick = { onSelectMode(mode) },
                    )
                    Text(
                        text = mode.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LayoutDensitySection(
    compactEnabled: Boolean,
    onToggleCompact: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Compact task cards",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Hide task descriptions in the list view for higher density.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = compactEnabled,
                onCheckedChange = onToggleCompact,
            )
        }
    }
}

@Composable
private fun WorkspaceDataSection(
    isResetting: Boolean,
    onRequestReset: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Local Room Database",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Restore the built-in showcase team members and tasks at any time.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onRequestReset,
                enabled = !isResetting,
            ) {
                Text(text = if (isResetting) "Restoring..." else "Reset Sample Data")
            }
        }
    }
}

@Composable
private fun ArchitectureInfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Clean Architecture Multi-Module Showcase",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Kotlin • Jetpack Compose • MVI • Hilt DI • Room DB • DataStore • Detekt • Ktlint • Kover",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    CleanArchTheme {
        SettingsScreen(
            state = SettingsContract.State(themeMode = ThemeMode.SYSTEM, compactTaskCards = true),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
