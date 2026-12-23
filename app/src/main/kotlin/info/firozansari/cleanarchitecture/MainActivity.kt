package info.firozansari.cleanarchitecture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import info.firozansari.cleanarchitecture.core.designsystem.theme.CleanArchTheme
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUserPreferencesUseCase
import info.firozansari.cleanarchitecture.core.model.ThemeMode
import info.firozansari.cleanarchitecture.navigation.CleanArchAppShell
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Activity-scoped ViewModel exposing the user's selected [ThemeMode]. */
@HiltViewModel
class MainActivityViewModel @Inject constructor(observeUserPreferences: ObserveUserPreferencesUseCase) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> =
        observeUserPreferences()
            .map { it.themeMode }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = ThemeMode.SYSTEM,
            )

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** Single-activity host for the Jetpack Compose navigation graph. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainActivityViewModel = hiltViewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

            CleanArchTheme(themeMode = themeMode) {
                CleanArchAppShell()
            }
        }
    }
}
