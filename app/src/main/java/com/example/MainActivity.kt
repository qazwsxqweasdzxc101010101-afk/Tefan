package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.ClassQuestViewModel
import com.example.ui.screens.CharacterSelectScreen
import com.example.ui.screens.ClassroomExploreScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ClassQuestApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val Destinations = listOf(
    NavDestination(
        tab = AppTab.CHARACTERS,
        labelRes = R.string.nav_characters,
        selectedIcon = Icons.Rounded.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_characters",
    ),
    NavDestination(
        tab = AppTab.CLASSROOM,
        labelRes = R.string.nav_classroom,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_classroom",
    ),
    NavDestination(
        tab = AppTab.QUIZ,
        labelRes = R.string.nav_quiz,
        selectedIcon = Icons.Rounded.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_quiz",
    ),
)

@Composable
fun ClassQuestApp(
    viewModel: ClassQuestViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Pressing back on secondary tabs returns to the Character Selection / Welcome screen
    BackHandler(enabled = state.currentTab != AppTab.CHARACTERS) {
        viewModel.selectTab(AppTab.CHARACTERS)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        Destinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    ScreenHost(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    )
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            Destinations.forEach { dest ->
                                val selected = state.currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    ScreenHost(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenHost(
    state: com.example.ui.ClassQuestUiState,
    viewModel: ClassQuestViewModel,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = state.currentTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = modifier,
        label = "tab_content",
    ) { tab ->
        when (tab) {
            AppTab.CHARACTERS -> CharacterSelectScreen(
                members = state.members,
                selectedMember = state.selectedMember,
                exploredCount = state.exploredHotspotIds.size,
                totalHotspots = state.hotspots.size,
                highScore = state.highScore,
                onSelectMember = viewModel::selectMember,
                onGoToClassroom = { viewModel.selectTab(AppTab.CLASSROOM) },
                onGoToQuiz = { viewModel.selectTab(AppTab.QUIZ) },
            )

            AppTab.CLASSROOM -> ClassroomExploreScreen(
                selectedMember = state.selectedMember,
                members = state.members,
                hotspots = state.hotspots,
                activeHotspot = state.activeHotspot,
                exploredIds = state.exploredHotspotIds,
                onTapHotspot = viewModel::tapHotspot,
                onSelectMember = viewModel::selectMember,
                onStartQuiz = { viewModel.startQuiz(state.selectedQuizSubject) },
            )

            AppTab.QUIZ -> QuizScreen(
                phase = state.quizPhase,
                selectedSubject = state.selectedQuizSubject,
                selectedMember = state.selectedMember,
                highScore = state.highScore,
                totalGamesPlayed = state.totalGamesPlayed,
                onSelectSubject = viewModel::selectQuizSubject,
                onStartQuiz = viewModel::startQuiz,
                onSubmitAnswer = viewModel::submitAnswer,
                onNextQuestion = viewModel::nextQuestionOrFinish,
                onReturnToLobby = viewModel::returnToQuizLobby,
                onGoToClassroom = { viewModel.selectTab(AppTab.CLASSROOM) },
                onChangeCharacter = { viewModel.selectTab(AppTab.CHARACTERS) },
            )
        }
    }
}
