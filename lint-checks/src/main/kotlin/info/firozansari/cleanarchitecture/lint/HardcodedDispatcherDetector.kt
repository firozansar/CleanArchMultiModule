package info.firozansari.cleanarchitecture.lint

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import org.jetbrains.uast.UElement
import org.jetbrains.uast.UQualifiedReferenceExpression
import org.jetbrains.uast.USimpleNameReferenceExpression

/**
 * Flags direct references to `Dispatchers.IO`, `Dispatchers.Default`, or `Dispatchers.Main` outside
 * `DefaultDispatcherProvider`, encouraging injectable `DispatcherProvider` usage.
 */
class HardcodedDispatcherDetector : Detector(), SourceCodeScanner {
    override fun getApplicableUastTypes(): List<Class<out UElement>> = listOf(UQualifiedReferenceExpression::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler =
        object : UElementHandler() {
            override fun visitQualifiedReferenceExpression(node: UQualifiedReferenceExpression) {
                val selector = (node.selector as? USimpleNameReferenceExpression)?.identifier ?: return
                if (selector !in DISALLOWED_DISPATCHERS) return

                val fileName = context.file.name
                if (fileName == ALLOWED_PROVIDER_FILE) return

                val receiverType = node.receiver.getExpressionType()?.canonicalText
                if (receiverType == "kotlinx.coroutines.Dispatchers") {
                    context.report(
                        issue = ISSUE,
                        scope = node,
                        location = context.getLocation(node),
                        message = "Avoid hardcoded `Dispatchers.$selector`; inject `DispatcherProvider` instead.",
                    )
                }
            }
        }

    companion object {
        private const val ALLOWED_PROVIDER_FILE = "Providers.kt"
        private val DISALLOWED_DISPATCHERS = setOf("IO", "Default", "Main")

        val ISSUE: Issue =
            Issue.create(
                id = "HardcodedDispatcher",
                briefDescription = "Avoid hardcoded CoroutineDispatchers",
                explanation =
                    "Inject `DispatcherProvider` instead of referencing `Dispatchers.IO`, " +
                        "`Dispatchers.Default`, or `Dispatchers.Main` directly so coroutines stay " +
                        "deterministic and testable.",
                category = Category.CORRECTNESS,
                priority = 6,
                severity = Severity.WARNING,
                implementation =
                    Implementation(
                        HardcodedDispatcherDetector::class.java,
                        Scope.JAVA_FILE_SCOPE,
                    ),
            )
    }
}
