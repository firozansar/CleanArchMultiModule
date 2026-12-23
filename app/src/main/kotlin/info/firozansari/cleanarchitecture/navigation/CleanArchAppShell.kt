package info.firozansari.cleanarchitecture.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import info.firozansari.cleanarchitecture.feature.dashboard.navigation.DashboardRoute
import info.firozansari.cleanarchitecture.feature.dashboard.navigation.dashboardScreen
import info.firozansari.cleanarchitecture.feature.settings.navigation.SettingsRoute
import info.firozansari.cleanarchitecture.feature.settings.navigation.settingsScreen
import info.firozansari.cleanarchitecture.feature.tasks.navigation.TaskListRoute
import info.firozansari.cleanarchitecture.feature.tasks.navigation.tasksScreen
import info.firozansari.cleanarchitecture.feature.users.navigation.UserListRoute
import info.firozansari.cleanarchitecture.feature.users.navigation.navigateToUserDetail
import info.firozansari.cleanarchitecture.feature.users.navigation.usersFeatureGraph

private data class TopLevelDestination(val route: Any, val label: String, val icon: ImageVector)

private val TopLevelDestinations =
    listOf(
        TopLevelDestination(
            route = DashboardRoute,
            label = "Overview",
            icon = Icons.Default.Dashboard,
        ),
        TopLevelDestination(
            route = TaskListRoute,
            label = "Tasks",
            icon = Icons.Default.TaskAlt,
        ),
        TopLevelDestination(
            route = UserListRoute,
            label = "Team",
            icon = Icons.Default.People,
        ),
        TopLevelDestination(
            route = SettingsRoute,
            label = "Settings",
            icon = Icons.Default.Settings,
        ),
    )

/** Root application shell combining bottom navigation and the multi-feature [NavHost]. */
@Composable
fun CleanArchAppShell(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = TopLevelDestinations.any { destination ->
        currentDestination?.hierarchy?.any { it.hasRoute(destination.route::class) } == true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestinations.forEach { destination ->
                        val selected =
                            currentDestination?.hierarchy?.any {
                                it.hasRoute(destination.route::class)
                            } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateTopLevel(destination.route) },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                )
                            },
                            label = { Text(text = destination.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DashboardRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            dashboardScreen(
                onNavigateToTasks = { navController.navigateTopLevel(TaskListRoute) },
                onNavigateToUsers = { navController.navigateTopLevel(UserListRoute) },
                onNavigateToUserDetail = { userId -> navController.navigateToUserDetail(userId) },
            )
            tasksScreen(
                onNavigateToUserDetail = { userId -> navController.navigateToUserDetail(userId) },
            )
            usersFeatureGraph(
                onNavigateToUserDetail = { userId -> navController.navigateToUserDetail(userId) },
                onNavigateBack = { navController.popBackStack() },
            )
            settingsScreen()
        }
    }
}

private fun NavHostController.navigateTopLevel(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
