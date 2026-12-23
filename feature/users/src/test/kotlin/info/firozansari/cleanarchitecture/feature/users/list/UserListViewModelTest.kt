package info.firozansari.cleanarchitecture.feature.users.list

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.domain.usecase.ObserveUsersUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.SaveUserUseCase
import info.firozansari.cleanarchitecture.core.domain.usecase.ToggleUserFavoriteUseCase
import info.firozansari.cleanarchitecture.core.model.UserRole
import info.firozansari.cleanarchitecture.core.testing.FakeTimeProvider
import info.firozansari.cleanarchitecture.core.testing.FakeUserRepository
import info.firozansari.cleanarchitecture.core.testing.MainDispatcherRule
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class UserListViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        userRepo: FakeUserRepository = FakeUserRepository(TestFixtures.sampleUsers),
    ): UserListViewModel =
        UserListViewModel(
            observeUsers = ObserveUsersUseCase(userRepo),
            saveUser = SaveUserUseCase(userRepo, FakeTimeProvider()),
            toggleUserFavorite = ToggleUserFavoriteUseCase(userRepo),
        )

    @Test
    fun `filtering by role, query, and favorites narrows displayed users`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertThat(viewModel.state.value.users).hasSize(3)

        viewModel.onIntent(UserListContract.Intent.RoleFilterSelected(UserRole.DESIGN))
        advanceUntilIdle()
        assertThat(viewModel.state.value.users).containsExactly(TestFixtures.marcus)

        // Selecting the same role again clears the filter
        viewModel.onIntent(UserListContract.Intent.RoleFilterSelected(UserRole.DESIGN))
        advanceUntilIdle()
        assertThat(viewModel.state.value.users).hasSize(3)

        viewModel.onIntent(UserListContract.Intent.ToggleFavoritesOnly)
        advanceUntilIdle()
        assertThat(viewModel.state.value.users).containsExactly(TestFixtures.amina, TestFixtures.sofia).inOrder()

        viewModel.onIntent(UserListContract.Intent.SearchQueryChanged("amina"))
        advanceUntilIdle()
        assertThat(viewModel.state.value.users).containsExactly(TestFixtures.amina)
    }

    @Test
    fun `creating user validates input and persists valid entry`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(UserListContract.Intent.OpenAddUserDialog)
        viewModel.onIntent(UserListContract.Intent.EditorNameChanged("J"))
        viewModel.onIntent(UserListContract.Intent.EditorEmailChanged("bad"))
        viewModel.onIntent(UserListContract.Intent.SaveNewUser)
        advanceUntilIdle()

        assertThat(viewModel.state.value.editor?.validationError).isNotNull()

        viewModel.effects.test {
            viewModel.onIntent(UserListContract.Intent.EditorNameChanged("Jordan Lee"))
            viewModel.onIntent(UserListContract.Intent.EditorEmailChanged("jordan@cleanarch.dev"))
            viewModel.onIntent(UserListContract.Intent.EditorRoleChanged(UserRole.OPERATIONS))
            viewModel.onIntent(UserListContract.Intent.EditorBioChanged("Release lead"))
            viewModel.onIntent(UserListContract.Intent.SaveNewUser)

            assertThat(awaitItem())
                .isEqualTo(
                    UserListContract.Effect.ShowMessage("Jordan Lee added to team."),
                )
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(viewModel.state.value.editor).isNull()
        assertThat(viewModel.state.value.users.map { it.fullName }).contains("Jordan Lee")
    }

    @Test
    fun `clicking user emits navigation effect`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(UserListContract.Intent.UserClicked(TestFixtures.amina.id))
            assertThat(awaitItem())
                .isEqualTo(
                    UserListContract.Effect.NavigateToUserDetail(TestFixtures.amina.id),
                )
            cancelAndIgnoreRemainingEvents()
        }
    }
}
