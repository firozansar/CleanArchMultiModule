package info.firozansari.cleanarchitecture.core.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Marker interface for an immutable UI state snapshot rendered by a Compose screen.
 */
public interface UiState

/**
 * Marker interface for user actions or lifecycle triggers dispatched from the UI to a ViewModel.
 */
public interface UiIntent

/**
 * Marker interface for one-off side effects (e.g., navigation, snackbars, dialogs)
 * that should be consumed exactly once by the UI.
 */
public interface UiEffect

/**
 * Base [ViewModel] implementing strict Unidirectional Data Flow (MVI).
 *
 * - UI dispatches [UiIntent]s through [onIntent].
 * - State updates are applied atomically via [updateState] and exposed through [state].
 * - Transient one-shot events are emitted via [emitEffect] and collected from [effects].
 *
 * @param S Immutable screen state implementing [UiState].
 * @param I User/system intent implementing [UiIntent].
 * @param E One-off side effect implementing [UiEffect].
 * @param initialState Starting state emitted immediately upon creation.
 */
public abstract class MviViewModel<S : UiState, I : UiIntent, E : UiEffect>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)

    /** Observable state stream rendered by the UI. */
    public val state: StateFlow<S> = _state.asStateFlow()

    private val _effects = Channel<E>(Channel.BUFFERED)

    /** Hot, buffered stream of one-off UI side effects. */
    public val effects: Flow<E> = _effects.receiveAsFlow()

    /** Convenience accessor for the latest state snapshot inside subclasses. */
    protected val currentState: S
        get() = _state.value

    /**
     * Single entry point for all user interactions and UI events.
     */
    public abstract fun onIntent(intent: I)

    /**
     * Atomically reduces the current [UiState] to a new immutable state.
     */
    protected fun updateState(reducer: S.() -> S) {
        _state.update(reducer)
    }

    /**
     * Emits a one-off [UiEffect] on [viewModelScope].
     */
    protected fun emitEffect(effect: E) {
        viewModelScope.launch {
            _effects.send(effect)
        }
    }
}
