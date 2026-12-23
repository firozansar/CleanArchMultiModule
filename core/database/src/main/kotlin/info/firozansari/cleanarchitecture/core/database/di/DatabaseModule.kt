package info.firozansari.cleanarchitecture.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import info.firozansari.cleanarchitecture.core.database.CleanArchDatabase
import info.firozansari.cleanarchitecture.core.database.dao.TaskDao
import info.firozansari.cleanarchitecture.core.database.dao.UserDao
import javax.inject.Singleton

/** Hilt module supplying the Room database singleton and its DAOs. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideCleanArchDatabase(@ApplicationContext context: Context): CleanArchDatabase =
        Room.databaseBuilder(
                context,
                CleanArchDatabase::class.java,
                CleanArchDatabase.DATABASE_NAME,
            )
            .build()

    @Provides fun provideUserDao(database: CleanArchDatabase): UserDao = database.userDao()

    @Provides fun provideTaskDao(database: CleanArchDatabase): TaskDao = database.taskDao()
}
