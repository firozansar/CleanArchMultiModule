package info.firozansari.cleanarchitecture.lint

import com.android.tools.lint.checks.infrastructure.TestFiles.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import org.junit.Test

class CustomLintRulesTest {
    @Test
    fun `HardcodedDispatcher flags direct Dispatchers IO usage`() {
        lint()
            .issues(HardcodedDispatcherDetector.ISSUE)
            .allowMissingSdk()
            .files(
                kotlin(
                        """
                    package kotlinx.coroutines
                    object Dispatchers {
                        val IO: Any = Any()
                        val Default: Any = Any()
                        val Main: Any = Any()
                    }
                    """,
                    )
                    .indented(),
                kotlin(
                        """
                    package com.example
                    import kotlinx.coroutines.Dispatchers
                    class BadRepository {
                        fun dispatcher() = Dispatchers.IO
                    }
                    """,
                    )
                    .indented(),
            )
            .run()
            .expectWarningCount(1)
            .expectContains("HardcodedDispatcher")
    }

    @Test
    fun `HardcodedDispatcher allows usage inside Providers kt`() {
        lint()
            .issues(HardcodedDispatcherDetector.ISSUE)
            .allowMissingSdk()
            .files(
                kotlin(
                        """
                    package kotlinx.coroutines
                    object Dispatchers {
                        val IO: Any = Any()
                    }
                    """,
                    )
                    .indented(),
                kotlin(
                        "src/com/example/Providers.kt",
                        """
                    package com.example
                    import kotlinx.coroutines.Dispatchers
                    class DefaultDispatcherProvider {
                        val io = Dispatchers.IO
                    }
                    """,
                    )
                    .indented(),
            )
            .run()
            .expectClean()
    }

    @Test
    fun `RawAndroidLog flags direct android util Log calls`() {
        lint()
            .issues(RawAndroidLogDetector.ISSUE)
            .allowMissingSdk()
            .files(
                kotlin(
                        """
                    package android.util
                    object Log {
                        fun d(tag: String, msg: String): Int = 0
                    }
                    """,
                    )
                    .indented(),
                kotlin(
                        """
                    package com.example
                    import android.util.Log
                    class BadViewModel {
                        fun log() {
                            Log.d("Tag", "hello")
                        }
                    }
                    """,
                    )
                    .indented(),
            )
            .run()
            .expectWarningCount(1)
            .expectContains("RawAndroidLog")
    }
}
