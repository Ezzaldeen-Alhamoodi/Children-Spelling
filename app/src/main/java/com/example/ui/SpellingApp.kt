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
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.ui.components.AboutAppDialog
import com.example.ui.components.ParentMathLockDialog
import com.example.ui.screens.CustomUnitEditorScreen
import com.example.ui.screens.GeniusShopScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ParentModeScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.SubjectsHubScreen
import com.example.ui.screens.UnitDetailScreen
import com.example.ui.screens.UnitsScreen
import com.example.ui.theme.RihlatAlImlaTheme
import com.example.viewmodel.SpellingViewModel

object AppRoutes {
    const val HOME = "home"
    const val UNITS = "units"
    const val SUBJECTS = "subjects"
    const val SUBJECT_DETAIL = "subject/{subjectId}"
    const val UNIT_DETAIL = "unit/{unitId}?freeExplore={freeExplore}"
    const val PRACTICE = "practice"
    const val REVIEW = "review"
    const val PROGRESS = "progress"
    const val PARENT_MODE = "parent_mode"
    const val CUSTOM_UNIT_EDITOR = "custom_unit_editor?unitId={unitId}"
    const val PROFILE = "profile"
    const val SHOP = "shop"

    fun subjectDetail(subjectId: String): String = "subject/$subjectId"
    fun unitDetail(unitId: String, freeExplore: Boolean = false): String =
        "unit/$unitId?freeExplore=$freeExplore"
    fun customUnitEditor(unitId: String? = null): String =
        if (unitId.isNullOrBlank()) "custom_unit_editor" else "custom_unit_editor?unitId=$unitId"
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
        route = AppRoutes.SUBJECTS,
        labelRes = R.string.nav_subjects,
        selectedIcon = Icons.Rounded.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_subjects"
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
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showParentLockDialog by remember { mutableStateOf(false) }
    var showAboutAppDialog by remember { mutableStateOf(false) }
    var selectedLevelId by rememberSaveable { mutableStateOf("L01") }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusBanner()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.HOME
    LaunchedEffect(currentRoute) {
        snackbarHostState.currentSnackbarData?.dismiss()
    }
    val showTopLevelNav = currentRoute in setOf(
        AppRoutes.HOME,
        AppRoutes.UNITS,
        AppRoutes.SUBJECTS,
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

    RihlatAlImlaTheme(selectedThemeId = overview.selectedThemeId) {
        if (showParentLockDialog) {
            ParentMathLockDialog(
                onDismiss = { showParentLockDialog = false },
                onUnlocked = {
                    showParentLockDialog = false
                    viewModel.stopAudio()
                    navController.navigate(AppRoutes.PARENT_MODE) {
                        launchSingleTop = true
                    }
                }
            )
        }

        if (showAboutAppDialog) {
            AboutAppDialog(
                onDismiss = { showAboutAppDialog = false }
            )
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
                            onOpenLevel = { levelId ->
                                selectedLevelId = levelId
                                navigateTopLevel(AppRoutes.UNITS)
                            },
                            onOpenSubjectsTrack = {
                                navigateTopLevel(AppRoutes.SUBJECTS)
                            },
                            onStartCustomUnit = { unitId ->
                                viewModel.startCustomUnitPractice(unitId)
                                navController.navigate(AppRoutes.PRACTICE)
                            },
                            onViewAllLevels = {
                                navigateTopLevel(AppRoutes.UNITS)
                            },
                            onOpenParentMode = {
                                showParentLockDialog = true
                            },
                            onOpenAboutApp = {
                                showAboutAppDialog = true
                            },
                            onOpenProfile = {
                                viewModel.stopAudio()
                                navController.navigate(AppRoutes.PROFILE) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenShop = {
                                viewModel.stopAudio()
                                navController.navigate(AppRoutes.SHOP) {
                                    launchSingleTop = true
                                }
                            },
                            onToggleCelebrationAudio = {
                                viewModel.toggleCelebrationAudio()
                            }
                        )
                    }

                    composable(AppRoutes.UNITS) {
                        UnitsScreen(
                            levels = overview.levels,
                            selectedLevelId = selectedLevelId,
                            onSelectLevel = { levelId -> selectedLevelId = levelId },
                            customUnits = overview.customUnits,
                            onOpenUnit = { unitId, allowFreeExplore ->
                                navController.navigate(AppRoutes.unitDetail(unitId, allowFreeExplore))
                            },
                            onStartCustomUnit = { unitId ->
                                viewModel.startCustomUnitPractice(unitId)
                                navController.navigate(AppRoutes.PRACTICE)
                            }
                        )
                    }

                    composable(AppRoutes.SUBJECTS) {
                        SubjectsHubScreen(
                            subjects = overview.subjects,
                            onOpenSubject = { subjectId ->
                                navController.navigate(AppRoutes.subjectDetail(subjectId))
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.SUBJECT_DETAIL,
                        arguments = listOf(
                            navArgument("subjectId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val subjectId = backStackEntry.arguments?.getString("subjectId") ?: "SUB_MATH"
                        val subjectProgress = overview.findSubjectProgress(subjectId)
                            ?: overview.subjects.firstOrNull()
                        if (subjectProgress != null) {
                            SubjectDetailScreen(
                                subjectProgress = subjectProgress,
                                onBack = { navController.popBackStack() },
                                onOpenUnit = { unitId ->
                                    navController.navigate(AppRoutes.unitDetail(unitId, false))
                                }
                            )
                        }
                    }

                    composable(
                        route = AppRoutes.UNIT_DETAIL,
                        arguments = listOf(
                            navArgument("unitId") { type = NavType.StringType },
                            navArgument("freeExplore") {
                                type = NavType.BoolType
                                defaultValue = false
                            }
                        )
                    ) { backStackEntry ->
                        val unitId = backStackEntry.arguments?.getString("unitId") ?: "U01"
                        val allowFreeExplore = backStackEntry.arguments?.getBoolean("freeExplore") ?: false
                        val unitProgress = overview.findUnitProgress(unitId)
                            ?: overview.units.firstOrNull()
                        if (unitProgress != null) {
                            UnitDetailScreen(
                                unitProgress = unitProgress,
                                allowFreeExplore = allowFreeExplore,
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
                                onBack = {
                                    viewModel.closePracticeSession()
                                    navController.popBackStack()
                                },
                                onPlayNormalAudio = { viewModel.playCurrentItemAudio(slowMode = false) },
                                onPlaySlowAudio = { viewModel.playCurrentItemAudio(slowMode = true) },
                                onRetryAudio = { viewModel.retryCurrentItemAudio() },
                                onRevealAnswer = { viewModel.revealCurrentAnswer() },
                                onToggleTashkeel = { viewModel.toggleTashkeel() },
                                onSubmitSelfAssessment = { status ->
                                    viewModel.submitSelfAssessment(status)
                                },
                                onSwitchPracticeMode = { mode ->
                                    viewModel.switchPracticeMode(mode)
                                },
                                onKeyboardInputChanged = { text ->
                                    viewModel.onKeyboardInputChanged(text)
                                },
                                onCheckKeyboardAnswer = { viewModel.checkKeyboardAnswer() },
                                onRetryKeyboardItem = { viewModel.retryKeyboardCurrentItem() },
                                onContinueAfterKeyboardMatch = { viewModel.continueAfterKeyboardMatch() },
                                onAddMistakeAndContinueFromKeyboard = { viewModel.addMistakeAndContinueFromKeyboard() },
                                onPrevious = { viewModel.goToPreviousItem() },
                                onGoToNextStage = { nextUnitId, nextStageId ->
                                    viewModel.startStagePractice(nextUnitId, nextStageId)
                                },
                                celebrationAudioEnabled = overview.celebrationAudioEnabled,
                                onToggleCelebrationAudio = {
                                    viewModel.toggleCelebrationAudio()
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
                                        text = ArabicLabels.LOADING_PRACTICE,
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
                            onOpenParentMode = { showParentLockDialog = true },
                            onOpenAboutApp = { showAboutAppDialog = true },
                            onResetProgress = { viewModel.resetAllProgress() }
                        )
                    }

                    composable(AppRoutes.PARENT_MODE) {
                        ParentModeScreen(
                            overview = overview,
                            onBack = { navController.popBackStack() },
                            onPracticeWeakSkills = {
                                viewModel.startWeakSkillsPractice()
                                navController.navigate(AppRoutes.PRACTICE)
                            },
                            onPracticeSingleSkill = { skillKey ->
                                viewModel.startSkillPractice(skillKey)
                                navController.navigate(AppRoutes.PRACTICE)
                            },
                            onCreateCustomUnit = {
                                navController.navigate(AppRoutes.customUnitEditor(null))
                            },
                            onEditCustomUnit = { unitId ->
                                navController.navigate(AppRoutes.customUnitEditor(unitId))
                            },
                            onPracticeCustomUnit = { unitId ->
                                viewModel.startCustomUnitPractice(unitId)
                                navController.navigate(AppRoutes.PRACTICE)
                            },
                            onDeleteCustomUnit = { unitId ->
                                viewModel.deleteCustomUnit(unitId)
                            },
                            onRequestBackupJson = { onEncoded ->
                                viewModel.exportBackupJson(onEncoded)
                            },
                            onValidateBackupJson = { rawJson ->
                                viewModel.validateBackupJson(rawJson)
                            },
                            onConfirmRestore = { valid, mode ->
                                viewModel.restoreValidatedBackup(valid.payload, mode)
                            },
                            onStatusMessage = { msg ->
                                viewModel.showStatusMessage(msg)
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.CUSTOM_UNIT_EDITOR,
                        arguments = listOf(
                            navArgument("unitId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val unitId = backStackEntry.arguments?.getString("unitId")
                        val existingUnit = unitId?.let { id ->
                            overview.customUnits.find { it.unitId == id }
                        }
                        CustomUnitEditorScreen(
                            existingUnit = existingUnit,
                            recordingState = recordingState,
                            onBack = { navController.popBackStack() },
                            onStartRecording = { wordId -> viewModel.startVoiceRecording(wordId) },
                            onStopRecording = { viewModel.stopVoiceRecording() },
                            onCancelRecording = { viewModel.cancelVoiceRecording() },
                            onDeleteAudioFile = { path -> viewModel.deleteVoiceFile(path) },
                            onPreviewAudio = { wordId, audioPath, spokenText ->
                                viewModel.playCustomAudioPreview(wordId, audioPath, spokenText)
                            },
                            onSaveUnit = { existingId, title, drafts ->
                                viewModel.saveCustomUnit(existingId, title, drafts) {
                                    navController.popBackStack()
                                }
                            },
                            onStatusMessage = { msg -> viewModel.showStatusMessage(msg) }
                        )
                    }

                    composable(AppRoutes.PROFILE) {
                        ProfileScreen(
                            overview = overview,
                            onBack = { navController.popBackStack() },
                            onSaveStudentName = { rawName, onSaved ->
                                viewModel.saveStudentName(rawName, onSaved)
                            },
                            onOpenShop = {
                                viewModel.stopAudio()
                                navController.navigate(AppRoutes.SHOP) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.SHOP) {
                        GeniusShopScreen(
                            overview = overview,
                            onBack = { navController.popBackStack() },
                            onPurchaseItem = { itemId, onResult ->
                                viewModel.purchaseShopItem(itemId, onResult)
                            },
                            onEquipItem = { itemId, onResult ->
                                viewModel.equipShopItem(itemId, onResult)
                            }
                        )
                    }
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
