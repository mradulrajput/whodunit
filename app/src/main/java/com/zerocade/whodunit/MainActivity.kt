package com.zerocade.whodunit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import com.zerocade.whodunit.ui.AppScreen
import com.zerocade.whodunit.ui.WhodunitViewModel
import com.zerocade.whodunit.ui.components.ExplanationWalkthroughDialog
import com.zerocade.whodunit.ui.components.HowToPlayDialog
import com.zerocade.whodunit.ui.components.SettingsDialog
import com.zerocade.whodunit.ui.screens.CaseSelectScreen
import com.zerocade.whodunit.ui.screens.GameScreen
import com.zerocade.whodunit.ui.screens.HomeScreen
import com.zerocade.whodunit.ui.theme.WhodunitColors
import com.zerocade.whodunit.ui.theme.WhodunitTheme

class MainActivity : ComponentActivity() {
    private val viewModel: WhodunitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lightBarColor = WhodunitColors.BgDark.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(lightBarColor, lightBarColor),
            navigationBarStyle = SystemBarStyle.light(lightBarColor, lightBarColor)
        )

        setContent {
            val state by viewModel.uiState.collectAsState()
            val playGamesState by viewModel.playGamesState.collectAsState()
            val hintAdState by viewModel.hintAdState.collectAsState()
            val placeAdState by viewModel.placeAdState.collectAsState()

            LaunchedEffect(Unit) {
                viewModel.checkPlayGamesAuth(this@MainActivity)
            }

            BackHandler(enabled = state.screen != AppScreen.HOME) {
                when (state.screen) {
                    AppScreen.PLAY -> viewModel.openCaseSelect()
                    AppScreen.CASE_SELECT -> viewModel.openHome()
                    AppScreen.HOME -> Unit
                }
            }

            WhodunitTheme {
                Surface(
                    color = WhodunitColors.BgDark,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                    ) {
                        AnimatedContent(
                            targetState = state.screen,
                            transitionSpec = {
                                (fadeIn() + slideInHorizontally { it / 8 }) togetherWith
                                    (fadeOut() + slideOutHorizontally { -it / 8 })
                            },
                            label = "screenNav"
                        ) { screen ->
                            when (screen) {
                                AppScreen.HOME -> {
                                    HomeScreen(
                                        progress = state.progress,
                                        onStartSolving = { viewModel.openCaseSelect() },
                                        onOpenSettings = { viewModel.setSettingsVisible(true) },
                                        onShowRules = { viewModel.setHowToPlayVisible(true) }
                                    )
                                }

                                AppScreen.CASE_SELECT -> {
                                    CaseSelectScreen(
                                        allCases = state.allCases,
                                        progress = state.progress,
                                        onSelectCase = { id -> viewModel.openCase(id) },
                                        onBack = { viewModel.openHome() }
                                    )
                                }

                                AppScreen.PLAY -> {
                                    GameScreen(
                                        state = state,
                                        hintAdState = hintAdState,
                                        placeAdState = placeAdState,
                                        onBack = { viewModel.openCaseSelect() },
                                        onOpenCases = { viewModel.openCaseSelect() },
                                        onShowHowToPlay = { viewModel.setHowToPlayVisible(true) },
                                        onSelectPerson = { viewModel.selectPerson(it) },
                                        onTapCell = { viewModel.tapCell(it) },
                                        onToggleMarkMode = { viewModel.toggleMarkMode() },
                                        onUndo = { viewModel.undo() },
                                        onClearBoard = { viewModel.clearBoard() },
                                        onSubmit = { viewModel.submit(this@MainActivity) },
                                        onUseHint = { viewModel.requestHint() },
                                        onUsePlacePerson = { viewModel.requestPlacePerson() },
                                        onDismissNotice = { viewModel.dismissNotice() },
                                        onOpenExplanation = { viewModel.setExplanationSheetVisible(true) },
                                        onNextCase = { viewModel.goToNextCaseWithTransition() },
                                        onCompleteTransition = { viewModel.completeCaseTransition() },
                                        onDismissOutOfHints = { viewModel.dismissOutOfHintsDialog() },
                                        onDismissOutOfPlace = { viewModel.dismissOutOfPlaceDialog() },
                                        onWatchAdForHints = { viewModel.watchAdForHints(this@MainActivity) },
                                        onWatchAdForPlace = { viewModel.watchAdForPlacePerson(this@MainActivity) }
                                    )
                                }
                            }
                        }

                        if (state.showHowToPlay) {
                            HowToPlayDialog(onDismiss = { viewModel.setHowToPlayVisible(false) })
                        }

                        if (state.showSettings) {
                            SettingsDialog(
                                progress = state.progress,
                                playGamesState = playGamesState,
                                hintAdState = hintAdState,
                                placeAdState = placeAdState,
                                onToggleHaptics = { viewModel.toggleHaptics(it) },
                                onPlayGamesAction = {
                                    if (playGamesState.isSignedIn) {
                                        viewModel.syncPlayGames(this@MainActivity)
                                    } else {
                                        viewModel.signInPlayGames(this@MainActivity)
                                    }
                                },
                                onWatchAdHints = { viewModel.watchAdForHints(this@MainActivity) },
                                onWatchAdPlace = { viewModel.watchAdForPlacePerson(this@MainActivity) },
                                onDismiss = { viewModel.setSettingsVisible(false) }
                            )
                        }

                        if (state.showExplanationSheet && state.activeCase != null) {
                            ExplanationWalkthroughDialog(
                                puzzle = state.activeCase!!,
                                avatars = state.avatars,
                                onDismiss = { viewModel.setExplanationSheetVisible(false) }
                            )
                        }
                    }
                }
            }
        }
    }
}
