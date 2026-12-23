package info.firozansari.cleanarchitecture.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.model.User
import info.firozansari.cleanarchitecture.core.model.UserRole
import info.firozansari.cleanarchitecture.core.testing.FakeTaskRepository
import info.firozansari.cleanarchitecture.core.testing.FakeTimeProvider
import info.firozansari.cleanarchitecture.core.testing.FakeUserRepository
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class UserUseCasesTest {

    @Test
    fun `ObserveUsersUseCase sorts favorites first and filters by query and role`() = runTest {
        val repo = FakeUserRepository(TestFixtures.sampleUsers)
        val useCase = ObserveUsersUseCase(repo)

        val all = useCase().first()
        assertThat(all.map { it.fullName })
            .containsExactly(
                "Amina Patel",
                "Sofia Rodriguez",
                "Marcus Chen",
            )
            .inOrder()

        val designers = useCase(role = UserRole.DESIGN).first()
        assertThat(designers).containsExactly(TestFixtures.marcus)

        val queried = useCase(query = "staff android", favoritesOnly = true).first()
        assertThat(queried).containsExactly(TestFixtures.amina)
    }

    @Test
    fun `ObserveUserDetailUseCase combines user with sorted assigned tasks`() = runTest {
        val userRepo = FakeUserRepository(TestFixtures.sampleUsers)
        val taskRepo = FakeTaskRepository(TestFixtures.sampleTasks)
        val useCase = ObserveUserDetailUseCase(userRepo, taskRepo)

        val detail = useCase(TestFixtures.amina.id).first()
        assertThat(detail).isNotNull()
        assertThat(detail?.user).isEqualTo(TestFixtures.amina)
        assertThat(detail?.assignedTasks)
            .containsExactly(
                TestFixtures.highPriorityTodo,
                TestFixtures.doneLow,
            )
            .inOrder()

        assertThat(useCase(999L).first()).isNull()
    }

    @Test
    fun `SaveUserUseCase rejects short name and invalid email`() = runTest {
        val repo = FakeUserRepository()
        val useCase = SaveUserUseCase(repo, FakeTimeProvider())

        val shortNameResult =
            useCase(
                User(fullName = "A", email = "a@cleanarch.dev", role = UserRole.ENGINEERING),
            )
        assertThat(shortNameResult).isInstanceOf(AppResult.Failure::class.java)
        assertThat(shortNameResult.errorOrNull()).isInstanceOf(AppError.Validation::class.java)

        val badEmailResult =
            useCase(
                User(fullName = "Alex Kim", email = "not-an-email", role = UserRole.ENGINEERING),
            )
        assertThat(badEmailResult).isInstanceOf(AppResult.Failure::class.java)
        assertThat(badEmailResult.errorOrNull()).isInstanceOf(AppError.Validation::class.java)
    }

    @Test
    fun `SaveUserUseCase trims input and stamps created timestamp`() = runTest {
        val repo = FakeUserRepository()
        val time = FakeTimeProvider(currentTimeMillis = 9_999L)
        val useCase = SaveUserUseCase(repo, time)

        val saved =
            useCase(
                User(
                    fullName = "  Alex Kim ",
                    email = " alex@cleanarch.dev ",
                    role = UserRole.QA,
                    bio = "  Test automation  ",
                ),
            )

        assertThat(saved).isInstanceOf(AppResult.Success::class.java)
        val stored = repo.observeUsers().first().single()
        assertThat(stored.fullName).isEqualTo("Alex Kim")
        assertThat(stored.email).isEqualTo("alex@cleanarch.dev")
        assertThat(stored.bio).isEqualTo("Test automation")
        assertThat(stored.createdAtEpochMillis).isEqualTo(9_999L)
    }

    @Test
    fun `ToggleUserFavoriteUseCase and DeleteUserUseCase update repository`() = runTest {
        val repo = FakeUserRepository(TestFixtures.sampleUsers)
        val toggle = ToggleUserFavoriteUseCase(repo)
        val delete = DeleteUserUseCase(repo)

        assertThat(toggle(TestFixtures.marcus.id, true)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.observeUserById(TestFixtures.marcus.id).first()?.isFavorite).isTrue()

        assertThat(delete(TestFixtures.marcus.id)).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.observeUserById(TestFixtures.marcus.id).first()).isNull()
    }
}
