package info.firozansari.cleanarchitecture.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression

/**
 * Flags direct `android.util.Log` calls so production code uses structured logging or typed `AppError` handling instead
 * of raw logcat writes.
 */
class RawAndroidLogDetector : Detector(), SourceCodeScanner {
    override fun getApplicableMethodNames(): List<String> = LOG_METHODS

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        if (!context.evaluator.isMemberInClass(method, "android.util.Log")) return
        context.report(
            issue = ISSUE,
            scope = node,
            location = context.getCallLocation(node, includeReceiver = true, includeArguments = false),
            message = "Avoid direct `android.util.Log.${method.name}` calls in application modules.",
        )
    }

    companion object {
        private val LOG_METHODS = listOf("v", "d", "i", "w", "e", "wtf")

        val ISSUE: Issue =
            Issue.create(
                id = "RawAndroidLog",
                briefDescription = "Avoid direct android.util.Log calls",
                explanation =
                    "Direct `android.util.Log` calls bypass structured logging and error reporting. " +
                        "Prefer surfacing typed `AppError` values or routing logs through a dedicated logger.",
                category = Category.CORRECTNESS,
                priority = 5,
                severity = Severity.WARNING,
                implementation =
                    Implementation(
                        RawAndroidLogDetector::class.java,
                        Scope.JAVA_FILE_SCOPE,
                    ),
            )
    }
}
