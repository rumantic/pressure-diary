package ru.sitebill.pressurediary.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import ru.sitebill.pressurediary.analytics.Analytics
import ru.sitebill.pressurediary.ui.components.PdBottomNavBar
import ru.sitebill.pressurediary.ui.components.PdNavDestination
import ru.sitebill.pressurediary.ui.navigation.Routes
import ru.sitebill.pressurediary.ui.screens.diary.DiaryScreen
import ru.sitebill.pressurediary.ui.screens.entry.EntryDetailScreen
import ru.sitebill.pressurediary.ui.screens.export.ExportScreen
import ru.sitebill.pressurediary.ui.screens.export.PdfPreviewScreen
import ru.sitebill.pressurediary.ui.screens.home.HomeScreen
import ru.sitebill.pressurediary.ui.screens.measurement.MeasurementStep1Screen
import ru.sitebill.pressurediary.ui.screens.measurement.MeasurementStep2Screen
import ru.sitebill.pressurediary.ui.screens.measurement.MeasurementStep3Screen
import ru.sitebill.pressurediary.ui.screens.measurement.MeasurementStep4Screen
import ru.sitebill.pressurediary.ui.screens.measurement.MeasurementSavedScreen
import ru.sitebill.pressurediary.ui.screens.settings.SettingsScreen
import ru.sitebill.pressurediary.ui.screens.stats.StatsScreen

private val TAB_ROUTES = setOf(Routes.HOME, Routes.DIARY, Routes.STATS, Routes.SETTINGS)

@Composable
fun PressureDiaryApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in TAB_ROUTES

    LaunchedEffect(currentRoute) {
        currentRoute?.let { Analytics.trackScreen(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                val selected = when (currentRoute) {
                    Routes.DIARY -> PdNavDestination.Diary
                    Routes.STATS -> PdNavDestination.Stats
                    Routes.SETTINGS -> PdNavDestination.Settings
                    else -> PdNavDestination.Home
                }
                PdBottomNavBar(
                    selected = selected,
                    onSelect = { destination -> navigateToTab(navController, destination) },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onStartMeasurement = {
                        navController.navigate(Routes.measurementGraph(origin = Routes.ORIGIN_HOME))
                    },
                    onOpenEntry = { entryId ->
                        navController.navigate(Routes.entryDetail(entryId, Routes.ORIGIN_HOME))
                    },
                )
            }

            composable(Routes.DIARY) {
                DiaryScreen(
                    onAddMeasurement = {
                        navController.navigate(Routes.measurementGraph(origin = Routes.ORIGIN_DIARY))
                    },
                    onOpenEntry = { entryId ->
                        navController.navigate(Routes.entryDetail(entryId, Routes.ORIGIN_DIARY))
                    },
                )
            }

            composable(Routes.STATS) {
                StatsScreen(
                    onOpenExport = { navController.navigate(Routes.EXPORT) },
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen()
            }

            composable(
                route = Routes.ENTRY_DETAIL_PATTERN,
                arguments = listOf(
                    navArgument("entryId") { type = NavType.LongType },
                    navArgument("origin") { type = NavType.StringType; defaultValue = Routes.ORIGIN_HOME },
                ),
            ) { backStack ->
                val entryId = backStack.arguments?.getLong("entryId") ?: Routes.NO_ENTRY_ID
                EntryDetailScreen(
                    entryId = entryId,
                    onBack = { navController.popBackStack() },
                    onEdit = {
                        val origin = backStack.arguments?.getString("origin") ?: Routes.ORIGIN_HOME
                        navController.navigate(Routes.measurementGraph(origin = origin, entryId = entryId))
                    },
                    onDeleted = { navController.popBackStack() },
                )
            }

            navigation(
                startDestination = Routes.STEP_1,
                route = Routes.MEASUREMENT_GRAPH_PATTERN,
            ) {
                composable(Routes.STEP_1) { backStack ->
                    MeasurementStep1Screen(
                        parentEntry = remember(navController, backStack) {
                            navController.getBackStackEntry(Routes.MEASUREMENT_GRAPH_PATTERN)
                        },
                        onNext = { navController.navigate(Routes.STEP_2) },
                        onExit = { navController.popBackStack(Routes.MEASUREMENT_GRAPH_PATTERN, true) },
                    )
                }
                composable(Routes.STEP_2) { backStack ->
                    MeasurementStep2Screen(
                        parentEntry = remember(navController, backStack) {
                            navController.getBackStackEntry(Routes.MEASUREMENT_GRAPH_PATTERN)
                        },
                        onNext = { navController.navigate(Routes.STEP_3) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.STEP_3) { backStack ->
                    MeasurementStep3Screen(
                        parentEntry = remember(navController, backStack) {
                            navController.getBackStackEntry(Routes.MEASUREMENT_GRAPH_PATTERN)
                        },
                        onNext = { navController.navigate(Routes.STEP_4) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.STEP_4) { backStack ->
                    MeasurementStep4Screen(
                        parentEntry = remember(navController, backStack) {
                            navController.getBackStackEntry(Routes.MEASUREMENT_GRAPH_PATTERN)
                        },
                        onSaved = {
                            navController.navigate(Routes.SAVED) {
                                popUpTo(Routes.STEP_1) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.SAVED) { backStack ->
                    MeasurementSavedScreen(
                        parentEntry = remember(navController, backStack) {
                            navController.getBackStackEntry(Routes.MEASUREMENT_GRAPH_PATTERN)
                        },
                        onAddAnother = {
                            navController.navigate(Routes.STEP_1) {
                                popUpTo(Routes.SAVED) { inclusive = true }
                            }
                        },
                        onDone = {
                            val origin = navController.getBackStackEntry(Routes.MEASUREMENT_GRAPH_PATTERN)
                                .arguments?.getString("origin") ?: Routes.ORIGIN_HOME
                            val originRoute = if (origin == Routes.ORIGIN_DIARY) Routes.DIARY else Routes.HOME
                            navController.popBackStack(originRoute, inclusive = false)
                        },
                    )
                }
            }

            composable(Routes.EXPORT) {
                ExportScreen(
                    onBack = { navController.popBackStack() },
                    onGeneratePdf = { navController.navigate(Routes.PDF_PREVIEW) },
                )
            }
            composable(Routes.PDF_PREVIEW) {
                PdfPreviewScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun navigateToTab(navController: NavHostController, destination: PdNavDestination) {
    val route = when (destination) {
        PdNavDestination.Home -> Routes.HOME
        PdNavDestination.Diary -> Routes.DIARY
        PdNavDestination.Stats -> Routes.STATS
        PdNavDestination.Settings -> Routes.SETTINGS
    }
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
