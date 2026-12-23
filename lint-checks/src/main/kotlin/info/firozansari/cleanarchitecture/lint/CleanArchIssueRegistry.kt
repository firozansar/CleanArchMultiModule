package info.firozansari.cleanarchitecture.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API
import com.android.tools.lint.detector.api.Issue

/** Registry exporting custom Clean Architecture Lint checks via `lintPublish`. */
class CleanArchIssueRegistry : IssueRegistry() {
    override val issues: List<Issue> =
        listOf(
            HardcodedDispatcherDetector.ISSUE,
            RawAndroidLogDetector.ISSUE,
        )

    override val api: Int = CURRENT_API

    override val vendor: Vendor =
        Vendor(
            vendorName = "CleanArchMultiModule",
            identifier = "info.firozansari.cleanarchitecture",
        )
}
