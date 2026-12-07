package info.firozansari.cleanarchitecture.feature.users.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import info.firozansari.cleanarchitecture.feature.users.detail.UserDetailRouteScreen
import info.firozansari.cleanarchitecture.feature.users.list.UserListRouteScreen
import kotlinx.serialization.Serializable

/** Type-safe navigation destination for the Team Directory tab. */
@Serializable
data object UserListRoute

/** Type-safe navigation destination for viewing a specific team member's profile. */
@Serializable
data class UserDetailRoute(
    val userId: Long,
)

/** Navigates to [UserDetailRoute] for [userId]. */
fun NavController.navigateToUserDetail(userId: Long) {
    navigate(UserDetailRoute(userId = userId))
}

/** Registers both Team Directory list and detail screens in the app NavGraph. */
fun NavGraphBuilder.usersFeatureGraph(
    onNavigateToUserDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
) {
    composable<UserListRoute> {
        UserListRouteScreen(onNavigateToUserDetail = onNavigateToUserDetail)
    }
    composable<UserDetailRoute> {
        UserDetailRouteScreen(onNavigateBack = onNavigateBack)
    }
}
