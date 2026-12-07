package info.firozansari.cleanarchitecture.feature.dashboard.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import info.firozansari.cleanarchitecture.feature.dashboard.DashboardRouteScreen
import kotlinx.serialization.Serializable

/** Type-safe navigation destination for the Dashboard tab. */
@Serializable
data object DashboardRoute

/** Registers the Dashboard destination inside the application navigation graph. */
fun NavGraphBuilder.dashboardScreen(
    onNavigateToTasks: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToUserDetail: (Long) -> Unit,
) {
    composable<DashboardRoute> {
        DashboardRouteScreen(
            onNavigateToTasks = onNavigateToTasks,
            onNavigateToUsers = onNavigateToUsers,
            onNavigateToUserDetail = onNavigateToUserDetail,
        )
    }
}
