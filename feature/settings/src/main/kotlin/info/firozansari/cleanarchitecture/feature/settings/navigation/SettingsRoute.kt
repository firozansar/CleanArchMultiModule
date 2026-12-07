package info.firozansari.cleanarchitecture.feature.settings.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import info.firozansari.cleanarchitecture.feature.settings.SettingsRouteScreen
import kotlinx.serialization.Serializable

/** Type-safe navigation destination for the Settings tab. */
@Serializable
data object SettingsRoute

/** Registers the Settings destination inside the application navigation graph. */
fun NavGraphBuilder.settingsScreen() {
    composable<SettingsRoute> {
        SettingsRouteScreen()
    }
}
