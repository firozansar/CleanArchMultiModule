package info.firozansari.cleanarchitecture.core.mvi

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

class MviViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    private data class CounterState(val count: Int = 0) : UiState

    private sealed interface CounterIntent : UiIntent {
        data object Increment : CounterIntent

        data object EmitToast : CounterIntent
    }

    private sealed interface CounterEffect : UiEffect {
        data class Toast(val value: Int) : CounterEffect
    }

    private class CounterViewModel :
        MviViewModel<CounterState, CounterIntent, CounterEffect>(
            initialState = CounterState(),
        ) {
        override fun onIntent(intent: CounterIntent) {
            when (intent) {
                CounterIntent.Increment -> updateState { copy(count = count + 1) }
                CounterIntent.EmitToast -> emitEffect(CounterEffect.Toast(currentState.count))
            }
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `updateState updates StateFlow atomically and emitEffect delivers one-shot effects`() =
        runTest(testDispatcher) {
            val viewModel = CounterViewModel()

            viewModel.state.test {
                assertThat(awaitItem()).isEqualTo(CounterState(count = 0))
                viewModel.onIntent(CounterIntent.Increment)
                assertThat(awaitItem()).isEqualTo(CounterState(count = 1))
                viewModel.onIntent(CounterIntent.Increment)
                assertThat(awaitItem()).isEqualTo(CounterState(count = 2))
                cancelAndIgnoreRemainingEvents()
            }

            viewModel.effects.test {
                viewModel.onIntent(CounterIntent.EmitToast)
                assertThat(awaitItem()).isEqualTo(CounterEffect.Toast(value = 2))
                cancelAndIgnoreRemainingEvents()
            }
        }
}
