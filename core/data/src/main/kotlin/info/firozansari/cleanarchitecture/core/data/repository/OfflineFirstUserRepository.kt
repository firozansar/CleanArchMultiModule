package info.firozansari.cleanarchitecture.core.data.repository

import info.firozansari.cleanarchitecture.core.common.AppError
import info.firozansari.cleanarchitecture.core.common.AppResult
import info.firozansari.cleanarchitecture.core.common.DispatcherProvider
import info.firozansari.cleanarchitecture.core.common.runAppCatching
import info.firozansari.cleanarchitecture.core.data.mapper.toDomain
import info.firozansari.cleanarchitecture.core.data.mapper.toEntity
import info.firozansari.cleanarchitecture.core.database.SampleDataSeeder
import info.firozansari.cleanarchitecture.core.database.dao.UserDao
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import info.firozansari.cleanarchitecture.core.model.User
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Offline-first [UserRepository] backed by Room [UserDao]. */
@Singleton
internal class OfflineFirstUserRepository
@Inject
constructor(
    private val userDao: UserDao,
    private val sampleDataSeeder: SampleDataSeeder,
    private val dispatchers: DispatcherProvider,
) : UserRepository {

    override fun observeUsers(): Flow<List<User>> =
        userDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeUserById(userId: Long): Flow<User?> =
        userDao.observeById(userId).map { entity -> entity?.toDomain() }

    override suspend fun upsertUser(user: User): AppResult<Long> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to save team member.",
                        cause = throwable,
                    )
                },
            ) {
                val resultId = userDao.upsert(user.toEntity())
                if (resultId == UPDATE_RESULT_SENTINEL) user.id else resultId
            }
        }

    override suspend fun setFavorite(userId: Long, isFavorite: Boolean): AppResult<Unit> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to update favorite status.",
                        cause = throwable,
                    )
                },
            ) {
                val rowsUpdated = userDao.setFavorite(userId = userId, isFavorite = isFavorite)
                if (rowsUpdated == 0) {
                    return@withContext AppResult.Failure(AppError.NotFound(entity = "User", id = userId))
                }
            }
        }

    override suspend fun deleteUser(userId: Long): AppResult<Unit> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to delete team member.",
                        cause = throwable,
                    )
                },
            ) {
                val rowsDeleted = userDao.deleteById(userId)
                if (rowsDeleted == 0) {
                    return@withContext AppResult.Failure(AppError.NotFound(entity = "User", id = userId))
                }
            }
        }

    override suspend fun resetSampleData(): AppResult<Unit> =
        withContext(dispatchers.io) {
            runAppCatching(
                errorMapper = { throwable ->
                    AppError.Storage(
                        message = throwable.message ?: "Unable to reset sample data.",
                        cause = throwable,
                    )
                },
            ) {
                sampleDataSeeder.resetAndSeed()
            }
        }

    private companion object {
        /** Room returns `-1` when `@Upsert` updates an existing row instead of inserting. */
        const val UPDATE_RESULT_SENTINEL = -1L
    }
}
