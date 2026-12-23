package info.firozansari.cleanarchitecture

import android.app.Application
import android.os.StrictMode
import androidx.tracing.trace
import dagger.hilt.android.HiltAndroidApp
import info.firozansari.cleanarchitecture.core.common.DispatcherProvider
import info.firozansari.cleanarchitecture.core.database.SampleDataSeeder
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application entry point initializing Hilt dependency injection and seeding the local Room database on first launch.
 */
@HiltAndroidApp
class CleanArchApp : Application() {
    @Inject lateinit var sampleDataSeeder: SampleDataSeeder

    @Inject lateinit var dispatchers: DispatcherProvider

    private val appScope by lazy { CoroutineScope(SupervisorJob() + dispatchers.io) }

    override fun onCreate() {
        trace("CleanArchApp.onCreate") {
            if (BuildConfig.DEBUG) {
                enableStrictMode()
            }
            super.onCreate()
            appScope.launch {
                trace("CleanArchApp.seedIfEmpty") {
                    sampleDataSeeder.seedIfEmpty()
                }
            }
        }
    }

    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build(),
        )
    }
}
