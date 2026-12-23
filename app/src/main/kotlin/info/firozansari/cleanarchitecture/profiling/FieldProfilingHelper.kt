package info.firozansari.cleanarchitecture.profiling

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.ProfilingManager
import android.os.ProfilingResult
import java.util.concurrent.Executor

/**
 * Lightweight wrapper around Android 15+ (API 35) [ProfilingManager] for on-demand field captures (system trace / stack
 * sampling / heap dump).
 *
 * Safe no-op on API levels below 35.
 */
object FieldProfilingHelper {
    /**
     * Requests a bounded system trace capture when running on API 35+.
     *
     * @param context Application or Activity context.
     * @param tag Human-readable tag attached to the capture request.
     * @param executor Executor on which [onResult] is invoked.
     * @param onResult Callback receiving the capture outcome (or error code).
     */
    fun captureSystemTrace(
        context: Context,
        tag: String = "cleanarch_field_trace",
        executor: Executor? = null,
        onResult: (ProfilingResult) -> Unit = {},
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return

        val profilingManager = context.getSystemService(ProfilingManager::class.java) ?: return
        profilingManager.requestProfiling(
            ProfilingManager.PROFILING_TYPE_SYSTEM_TRACE,
            Bundle(),
            tag,
            null,
            executor ?: context.mainExecutor,
            onResult,
        )
    }
}
