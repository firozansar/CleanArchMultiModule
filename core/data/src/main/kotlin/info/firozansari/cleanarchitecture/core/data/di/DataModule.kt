package info.firozansari.cleanarchitecture.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import info.firozansari.cleanarchitecture.core.common.DefaultDispatcherProvider
import info.firozansari.cleanarchitecture.core.common.DispatcherProvider
import info.firozansari.cleanarchitecture.core.common.SystemTimeProvider
import info.firozansari.cleanarchitecture.core.common.TimeProvider
import info.firozansari.cleanarchitecture.core.data.repository.DataStorePreferencesRepository
import info.firozansari.cleanarchitecture.core.data.repository.OfflineFirstTaskRepository
import info.firozansari.cleanarchitecture.core.data.repository.OfflineFirstUserRepository
import info.firozansari.cleanarchitecture.core.domain.repository.PreferencesRepository
import info.firozansari.cleanarchitecture.core.domain.repository.TaskRepository
import info.firozansari.cleanarchitecture.core.domain.repository.UserRepository
import javax.inject.Singleton

/**
 * Hilt bindings connecting pure domain interfaces to data-layer implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataBindingsModule {
    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: OfflineFirstUserRepository): UserRepository

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: OfflineFirstTaskRepository): TaskRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: DataStorePreferencesRepository): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindDispatcherProvider(impl: DefaultDispatcherProvider): DispatcherProvider

    @Binds
    @Singleton
    abstract fun bindTimeProvider(impl: SystemTimeProvider): TimeProvider
}

/**
 * Hilt provider module for Preferences DataStore.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object DataStoreModule {
    private const val PREFERENCES_FILE_NAME = "clean_arch_preferences"

    @Provides
    @Singleton
    fun providePreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile(PREFERENCES_FILE_NAME) },
        )
}
