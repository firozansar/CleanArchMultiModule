package info.firozansari.cleanarchitecture

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import info.firozansari.cleanarchitecture.core.designsystem.component.MetricCard
import info.firozansari.cleanarchitecture.core.designsystem.theme.CleanArchTheme
import org.junit.Rule
import org.junit.Test

class CleanArchUiSmokeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun metricCardDisplaysTitleValueAndSubtitle() {
        composeRule.setContent {
            CleanArchTheme {
                MetricCard(
                    title = "Completion",
                    value = "80%",
                    subtitle = "4 of 5 done",
                )
            }
        }

        composeRule.onNodeWithText("Completion").assertIsDisplayed()
        composeRule.onNodeWithText("80%").assertIsDisplayed()
        composeRule.onNodeWithText("4 of 5 done").assertIsDisplayed()
    }
}
