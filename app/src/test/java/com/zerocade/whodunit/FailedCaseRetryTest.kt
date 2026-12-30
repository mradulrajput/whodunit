package com.zerocade.whodunit

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.zerocade.whodunit.data.CaseRepository
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.data.SolvedRecord
import com.zerocade.whodunit.engine.WhodunitEngine
import com.zerocade.whodunit.services.RewardedAdState
import com.zerocade.whodunit.ui.AppScreen
import com.zerocade.whodunit.ui.GamePlayUiState
import com.zerocade.whodunit.ui.screens.GameScreen
import com.zerocade.whodunit.ui.theme.WhodunitTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w432dp-h864dp-400dpi")
class FailedCaseRetryTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun failedCaseShowsRetryAndHidesExplanation() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val puzzle = CaseRepository.loadAll(ctx).first()
        val wrongGuess = puzzle.solution.reversed()
        val failedRecord = SolvedRecord(won = false, guess = wrongGuess, hintsUsed = 0)
        val initialProg = PlayerProgressState(
            solvedCases = mapOf(puzzle.id to failedRecord),
            hasSeenTutorial = true
        )
        var retried = false
        var uiState by mutableStateOf(
            GamePlayUiState(
                screen = AppScreen.PLAY,
                progress = initialProg,
                activeCase = puzzle,
                avatars = WhodunitEngine.makeAvatars(puzzle),
                pos = wrongGuess,
                showTutorialSlides = false
            )
        )

        composeRule.setContent {
            WhodunitTheme {
                GameScreen(
                    state = uiState,
                    hintAdState = RewardedAdState.Ready,
                    placeAdState = RewardedAdState.Ready,
                    onBack = {},
                    onOpenCases = {},
                    onShowHowToPlay = {},
                    onSelectPerson = {},
                    onTapCell = {},
                    onToggleMarkMode = {},
                    onUndo = {},
                    onClearBoard = {},
                    onSubmit = {},
                    onUseHint = {},
                    onUsePlacePerson = {},
                    onDismissNotice = {},
                    onOpenExplanation = {},
                    onRetryCase = {
                        retried = true
                        uiState = uiState.copy(
                            progress = uiState.progress.copy(solvedCases = emptyMap()),
                            pos = List(puzzle.peopleCount) { null }
                        )
                    },
                    onNextCase = {},
                    onCompleteTransition = {},
                    onDismissOutOfHints = {},
                    onDismissOutOfPlace = {},
                    onWatchAdForHints = {},
                    onWatchAdForPlace = {}
                )
            }
        }

        composeRule.onNodeWithText("The Case Went Cold").assertIsDisplayed()
        composeRule.onNodeWithText("Retry Case").assertIsDisplayed()
        assertTrue(composeRule.onAllNodes(androidx.compose.ui.test.hasText("Explanation")).fetchSemanticsNodes().isEmpty())

        // No murderer/room spoiler on failure
        val murdererName = puzzle.people[puzzle.murderer]
        assertTrue(composeRule.onAllNodes(androidx.compose.ui.test.hasText("$murdererName · murderer")).fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithText("Retry Case").performClick()
        composeRule.waitForIdle()

        assertTrue(retried)
        composeRule.onNodeWithText("Submit (0/${puzzle.peopleCount})").assertIsDisplayed()
        assertFalse(uiState.progress.solvedCases.containsKey(puzzle.id))
    }

    @Test
    fun wonCaseShowsExplanation() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val puzzle = CaseRepository.loadAll(ctx).first()
        val wonRecord = SolvedRecord(won = true, guess = puzzle.solution.toList(), hintsUsed = 0)
        val prog = PlayerProgressState(
            solvedCases = mapOf(puzzle.id to wonRecord),
            hasSeenTutorial = true
        )
        val uiState = GamePlayUiState(
            screen = AppScreen.PLAY,
            progress = prog,
            activeCase = puzzle,
            avatars = WhodunitEngine.makeAvatars(puzzle),
            pos = puzzle.solution.toList(),
            showTutorialSlides = false
        )

        composeRule.setContent {
            WhodunitTheme {
                GameScreen(
                    state = uiState,
                    hintAdState = RewardedAdState.Ready,
                    placeAdState = RewardedAdState.Ready,
                    onBack = {},
                    onOpenCases = {},
                    onShowHowToPlay = {},
                    onSelectPerson = {},
                    onTapCell = {},
                    onToggleMarkMode = {},
                    onUndo = {},
                    onClearBoard = {},
                    onSubmit = {},
                    onUseHint = {},
                    onUsePlacePerson = {},
                    onDismissNotice = {},
                    onOpenExplanation = {},
                    onRetryCase = {},
                    onNextCase = {},
                    onCompleteTransition = {},
                    onDismissOutOfHints = {},
                    onDismissOutOfPlace = {},
                    onWatchAdForHints = {},
                    onWatchAdForPlace = {}
                )
            }
        }

        composeRule.onNodeWithText("Case Closed!").assertIsDisplayed()
        composeRule.onNodeWithText("Explanation").assertIsDisplayed()
        assertTrue(composeRule.onAllNodes(androidx.compose.ui.test.hasText("Retry Case")).fetchSemanticsNodes().isEmpty())
    }
}
