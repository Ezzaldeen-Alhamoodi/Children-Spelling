package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.ArabicNumberFormatter
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.UnitDetailScreen
import com.example.ui.screens.UnitsScreen
import com.example.viewmodel.SpellingViewModel

object AppRoutes {
    const val HOME = "home"
    const val UNITS = "units"
    const val UNIT_DETAIL = "unit/{unitId}"
    const val PRACTICE = "practice"
    const val REVIEW = "review"
    const val PROGRESS = "progress"

    fun unitDetail(unitId: String): String = "unit/$unitId"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = AppRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = AppRoutes.UNITS,
        labelRes = R.string.nav_units,
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_units"
    ),
    TopLevelDestination(
        route = AppRoutes.REVIEW,
        labelRes = R.string.nav_review,
        selectedIcon = Icons.Rounded.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_review"
    ),
    TopLevelDestination(
        route = AppRoutes.PROGRESS,
        labelRes = R.string.nav_progress,
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_progress"
    )
)

@Composable
fun SpellingApp(
    viewModel: SpellingViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val overview by viewModel.journeyState.collectAsStateWithLifecycle()
    val practiceSession by viewModel.practiceSession.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusBanner()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.HOME
    val showTopLevelNav = currentRoute in setOf(
        AppRoutes.HOME,
        AppRoutes.UNITS,
        AppRoutes.REVIEW,
        AppRoutes.PROGRESS
    )

    fun navigateTopLevel(route: String) {
        viewModel.stopAudio()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    NavItemIcon(
                                        destination = dest,
                                        selected = selected,
                                        reviewCount = overview.reviewEntries.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    NavItemIcon(
                                        destination = dest,
                                        selected = selected,
                                        reviewCount = overview.reviewEntries.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            overview = overview,
                            onStartOrContinueJourney = { unitId, stageId ->
                                viewModel.startStagePractice(unitId, stageId)
                                navController.navigate(AppRoutes.PRACTICE)
                            },
                            onOpenUnit = { unitId ->
                                navController.navigate(AppRoutes.unitDetail(unitId))
                            },
                            onViewAllUnits = {
                                navigateTopLevel(AppRoutes.UNITS)
                            }
                        )
                    }

                    composable(AppRoutes.UNITS) {
                        UnitsScreen(
                            units = overview.units,
                            onOpenUnit = { unitId ->
                                navController.navigate(AppRoutes.unitDetail(unitId))
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.UNIT_DETAIL,
                        arguments = listOf(navArgument("unitId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val unitId = backStackEntry.arguments?.getString("unitId") ?: "U01"
                        val unitProgress = overview.units.find { it.unit.id == unitId }
                            ?: overview.units.firstOrNull()
                        if (unitProgress != null) {
                            UnitDetailScreen(
                                unitProgress = unitProgress,
                                onBack = { navController.popBackStack() },
                                onStartStage = { stageId ->
                                    viewModel.startStagePractice(unitId, stageId)
                                    navController.navigate(AppRoutes.PRACTICE)
                                }
                            )
                        }
                    }

                    composable(AppRoutes.PRACTICE) {
                        val session = practiceSession
                        if (session != null) {
                            PracticeScreen(
                                session = session,
                                audioState = audioState,
                                reviewItemIds = overview.reviewItemIds,
                                onBack = {
                                    viewModel.closePracticeSession()
                                    navController.popBackStack()
                                },
                                onPlayAudio = { viewModel.playCurrentItemAudio() },
                                onToggleSlowMode = { viewModel.toggleSlowAudioMode() },
                                onRevealAnswer = { viewModel.revealCurrentAnswer() },
                                onToggleReview = { viewModel.toggleCurrentItemForReview() },
                                onPrevious = { viewModel.goToPreviousItem() },
                                onNextOrFinish = { viewModel.goToNextOrFinish() },
                                onGoToNextStage = { nextUnitId, nextStageId ->
                                    viewModel.startStagePractice(nextUnitId, nextStageId)
                                }
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(
                                        text = "جارٍ تجهيز التدريب…",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    OutlinedButton(onClick = { navController.popBackStack() }) {
                                        Text(text = stringResource(R.string.practice_back_description))
                                    }
                                }
                            }
                        }
                    }

                    composable(AppRoutes.REVIEW) {
                        ReviewScreen(
                            reviewEntries = overview.reviewEntries,
                            onStartReviewPractice = { filterType ->
                                viewModel.startCustomReviewPractice(filterType)
                                navController.navigate(AppRoutes.PRACTICE)
                            },
                            onListenItem = { item ->
                                viewModel.playPreviewAudio(item)
                            },
                            onMarkMastered = { itemId ->
                                viewModel.removeItemFromReview(itemId)
                            },
                            onExploreUnits = {
                                navigateTopLevel(AppRoutes.UNITS)
                            }
                        )
                    }

                    composable(AppRoutes.PROGRESS) {
                        ProgressScreen(
                            overview = overview,
                            onResetProgress = { viewModel.resetAllProgress() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItemIcon(
    destination: TopLevelDestination,
    selected: Boolean,
    reviewCount: Int
) {
    val icon = if (selected) destination.selectedIcon else destination.unselectedIcon
    if (destination.route == AppRoutes.REVIEW && reviewCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(text = ArabicNumberFormatter.format(reviewCount))
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = null)
        }
    } else {
        Icon(imageVector = icon, contentDescription = null)
    }
}
