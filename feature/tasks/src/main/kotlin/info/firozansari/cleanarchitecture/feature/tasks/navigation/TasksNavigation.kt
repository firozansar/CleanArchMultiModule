package info.firozansari.cleanarchitecture.feature.tasks.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import info.firozansari.cleanarchitecture.feature.tasks.TaskListRouteScreen
import kotlinx.serialization.Serializable

/** Type-safe navigation destination for the Tasks tab. */
@Serializable
data object TaskListRoute

/** Registers the Tasks destination inside the application navigation graph. */
fun NavGraphBuilder.tasksScreen(
    onNavigateToUserDetail: (Long) -> Unit,
) {
    composable<TaskListRoute> {
        TaskListRouteScreen(onNavigateToUserDetail = onNavigateToUserDetail)
    }
}
