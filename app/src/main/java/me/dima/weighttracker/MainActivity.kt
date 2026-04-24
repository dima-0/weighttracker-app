package me.dima.weighttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import me.dima.weighttracker.ui.screens.AddEditScreen
import me.dima.weighttracker.ui.screens.WeightChartScreen
import me.dima.weighttracker.ui.screens.WeightHistoryScreen
import me.dima.weighttracker.ui.theme.WeightTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeightTrackerTheme {
                WeightTrackerApp()
            }
        }
    }
}

// Route definitions
private object Routes {
    const val ADD = "add"
    const val HISTORY = "history"
    const val CHART = "chart"
    const val EDIT = "edit/{entryId}"
    fun editRoute(entryId: String) = "edit/$entryId"
}

private data class BottomNavItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

@Composable
private fun WeightTrackerApp() {
    val navController = rememberNavController()
    val vm: TrackerViewModel = viewModel()

    val bottomNavItems = listOf(
        BottomNavItem(Routes.ADD, R.string.nav_add, Icons.Default.Add),
        BottomNavItem(Routes.HISTORY, R.string.nav_history, Icons.AutoMirrored.Filled.List),
        BottomNavItem(Routes.CHART, R.string.nav_chart, Icons.Default.DateRange)
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            // Hide bottom bar on edit screen
            if (currentRoute != null && !currentRoute.startsWith("edit")) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = stringResource(item.labelRes)) },
                            label = { Text(stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.ADD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.ADD) {
                AddEditScreen(
                    onSave = { entry ->
                        vm.addEntry(entry)
                        navController.navigate(Routes.HISTORY) {
                            popUpTo(Routes.ADD) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Routes.HISTORY) {
                val entries by vm.entries.collectAsState()
                WeightHistoryScreen(
                    entries = entries,
                    onEditEntry = { entryId ->
                        navController.navigate(Routes.editRoute(entryId))
                    }
                )
            }
            composable(Routes.CHART) {
                val entries by vm.entries.collectAsState()
                WeightChartScreen(entries = entries)
            }
            composable(Routes.EDIT) { backStackEntry ->
                val entryId = backStackEntry.arguments?.getString("entryId") ?: return@composable
                val existingEntry = vm.getEntryById(entryId) ?: return@composable

                AddEditScreen(
                    existingEntry = existingEntry,
                    onSave = { updated ->
                        vm.updateEntry(updated)
                        navController.popBackStack()
                    },
                    onDelete = { id ->
                        vm.deleteEntry(id)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
