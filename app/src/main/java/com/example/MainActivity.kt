package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.PhysicsViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MistakesScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanSoftBg
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PhysFormulaTheme
import com.example.ui.theme.RoseError
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkBar = SystemBarStyle.dark(ObsidianBg.toArgb())
        enableEdgeToEdge(statusBarStyle = darkBar, navigationBarStyle = darkBar)
        setContent {
            PhysFormulaTheme {
                PhysFormulaApp()
            }
        }
    }
}

@Composable
private fun PhysFormulaApp(
    viewModel: PhysicsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mistakesCount = state.progress.mistakeIds.size

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp
        val showChrome = state.activeSession == null

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showChrome && !isExpanded) {
                    BottomNavBar(
                        activeTab = state.activeTab,
                        mistakesCount = mistakesCount,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && isExpanded) {
                    SideNavRail(
                        activeTab = state.activeTab,
                        mistakesCount = mistakesCount,
                        onSelectTab = viewModel::selectTab,
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    val activeSession = state.activeSession
                    if (activeSession != null) {
                        TrainingScreen(
                            session = activeSession,
                            streak = state.progress.currentStreak,
                            onSelectChoice = viewModel::selectChoiceOption,
                            onAddToken = viewModel::addBuilderToken,
                            onRemoveToken = viewModel::removeBuilderToken,
                            onPopToken = viewModel::popLastBuilderToken,
                            onClearTokens = viewModel::clearBuilderTokens,
                            onSubmitBuilder = viewModel::submitBuilderAnswer,
                            onToggleErrorReview = viewModel::toggleErrorReviewChecked,
                            onAdvance = viewModel::advanceToNextCard,
                            onRestart = { viewModel.startTraining(activeSession.mode) },
                            onExit = viewModel::exitTraining,
                        )
                    } else {
                        when (state.activeTab) {
                            AppTab.HOME -> HomeScreen(
                                state = state,
                                onSelectGrade = viewModel::selectGrade,
                                onSelectTopic = viewModel::selectTopic,
                                onStartMode = viewModel::startTraining,
                                onOpenMistakes = { viewModel.selectTab(AppTab.MISTAKES) },
                            )
                            AppTab.MISTAKES -> MistakesScreen(
                                mistakes = state.mistakeFormulas,
                                onStartMistakesTraining = {
                                    viewModel.startTraining(com.example.data.TrainingMode.MISTAKES)
                                },
                                onMarkResolved = viewModel::removeMistake,
                                onGoHome = { viewModel.selectTab(AppTab.HOME) },
                            )
                            AppTab.PROGRESS -> ProgressScreen(
                                progress = state.progress,
                                totalFormulasCount = state.allFormulas.size,
                                showResetDialog = state.showResetDialog,
                                onOpenResetDialog = viewModel::openResetDialog,
                                onDismissResetDialog = viewModel::dismissResetDialog,
                                onConfirmReset = viewModel::confirmResetProgress,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    activeTab: AppTab,
    mistakesCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationBar(
        containerColor = SlateSurface,
        contentColor = TextPrimary,
        tonalElevation = 0.dp,
    ) {
        val items = listOf(
            Triple(AppTab.HOME, R.string.tab_home, Icons.Rounded.Home to Icons.Outlined.Home),
            Triple(AppTab.MISTAKES, R.string.tab_mistakes, Icons.Rounded.ErrorOutline to Icons.Outlined.ErrorOutline),
            Triple(AppTab.PROGRESS, R.string.tab_progress, Icons.Rounded.BarChart to Icons.Outlined.BarChart),
        )
        items.forEach { (tab, labelRes, iconPair) ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    val icon = if (selected) iconPair.first else iconPair.second
                    if (tab == AppTab.MISTAKES && mistakesCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = RoseError, contentColor = ObsidianBg) {
                                    Text(mistakesCount.toString())
                                }
                            },
                        ) {
                            Icon(imageVector = icon, contentDescription = stringResource(labelRes))
                        }
                    } else {
                        Icon(imageVector = icon, contentDescription = stringResource(labelRes))
                    }
                },
                label = { Text(stringResource(labelRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CyanAccent,
                    selectedTextColor = CyanAccent,
                    indicatorColor = CyanSoftBg,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                ),
            )
        }
    }
}

@Composable
private fun SideNavRail(
    activeTab: AppTab,
    mistakesCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationRail(
        containerColor = SlateSurface,
        contentColor = TextPrimary,
    ) {
        val items = listOf(
            Triple(AppTab.HOME, R.string.tab_home, Icons.Rounded.Home to Icons.Outlined.Home),
            Triple(AppTab.MISTAKES, R.string.tab_mistakes, Icons.Rounded.ErrorOutline to Icons.Outlined.ErrorOutline),
            Triple(AppTab.PROGRESS, R.string.tab_progress, Icons.Rounded.BarChart to Icons.Outlined.BarChart),
        )
        items.forEach { (tab, labelRes, iconPair) ->
            val selected = tab == activeTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                icon = {
                    val icon = if (selected) iconPair.first else iconPair.second
                    if (tab == AppTab.MISTAKES && mistakesCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = RoseError, contentColor = ObsidianBg) {
                                    Text(mistakesCount.toString())
                                }
                            },
                        ) {
                            Icon(imageVector = icon, contentDescription = stringResource(labelRes))
                        }
                    } else {
                        Icon(imageVector = icon, contentDescription = stringResource(labelRes))
                    }
                },
                label = { Text(stringResource(labelRes)) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = CyanAccent,
                    selectedTextColor = CyanAccent,
                    indicatorColor = CyanSoftBg,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                ),
            )
        }
    }
}
