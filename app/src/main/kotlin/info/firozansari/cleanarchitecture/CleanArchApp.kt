package info.firozansari.cleanarchitecture

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import info.firozansari.cleanarchitecture.core.common.DispatcherProvider
import info.firozansari.cleanarchitecture.core.database.SampleDataSeeder
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application entry point initializing Hilt dependency injection and seeding
 * the local Room database on first launch.
 */
@HiltAndroidApp
class CleanArchApp : Application() {
    @Inject
    lateinit var sampleDataSeeder: SampleDataSeeder

    @Inject
    lateinit var dispatchers: DispatcherProvider

    private val appScope by lazy { CoroutineScope(SupervisorJob() + dispatchers.io) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            sampleDataSeeder.seedIfEmpty()
        }
    }
}
