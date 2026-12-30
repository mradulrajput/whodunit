package com.zerocade.whodunit

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import android.view.View
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import com.zerocade.whodunit.data.CaseProgress
import com.zerocade.whodunit.data.CaseRepository
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.data.SolvedRecord
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.engine.WhodunitEngine
import com.zerocade.whodunit.services.RewardedAdState
import com.zerocade.whodunit.ui.AppScreen
import com.zerocade.whodunit.ui.GamePlayUiState
import com.zerocade.whodunit.ui.screens.CaseSelectScreen
import com.zerocade.whodunit.ui.screens.GameScreen
import com.zerocade.whodunit.ui.screens.HomeScreen
import com.zerocade.whodunit.ui.theme.VenueThemeResolver
import com.zerocade.whodunit.ui.theme.WhodunitColors
import com.zerocade.whodunit.ui.theme.WhodunitTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlayStoreScreenshotCaptureTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var currentRootView: View? = null

    private fun saveCaptured(dirName: String, fileName: String) {
        composeRule.waitForIdle()
        var capturedBmp: Bitmap? = null
        composeRule.runOnUiThread {
            val view = currentRootView ?: error("Root view not attached")
            val w = view.width.coerceAtLeast(1)
            val h = view.height.coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bmp)
            view.draw(canvas)
            capturedBmp = bmp
        }
        val bmp = capturedBmp!!
        val cwd = File(System.getProperty("user.dir") ?: ".")
        val repoRoot = if (cwd.name == "app") cwd.parentFile else cwd
        val outDir = File(repoRoot, "play-store-assets/screenshots/$dirName").also { it.mkdirs() }
        val file = File(outDir, fileName)
        file.outputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        println("CAPTURED: ${file.absolutePath} -> ${bmp.width}x${bmp.height}")
    }

    @Composable
    private fun DeviceFrameChrome(
        chromeColor: Color,
        content: @Composable () -> Unit
    ) {
        currentRootView = LocalView.current
        WhodunitTheme {
            Surface(
                color = chromeColor,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Android system status bar matching MainActivity edge-to-edge styling
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "9:41",
                            color = WhodunitColors.Ink.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SignalCellularAlt,
                                contentDescription = null,
                                tint = WhodunitColors.Ink.copy(alpha = 0.88f),
                                modifier = Modifier.size(14.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = WhodunitColors.Ink.copy(alpha = 0.88f),
                                modifier = Modifier.size(14.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.BatteryFull,
                                contentDescription = null,
                                tint = WhodunitColors.Ink.copy(alpha = 0.88f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        content()
                    }

                    // Android gesture navigation handle pill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(108.dp)
                                .height(4.dp)
                                .background(
                                    color = WhodunitColors.Ink.copy(alpha = 0.42f),
                                    shape = RoundedCornerShape(99.dp)
                                )
                        )
                    }
                }
            }
        }
    }

    private fun sampleProgress(cases: List<PuzzleCase>): PlayerProgressState {
        val solved = mapOf(
            1 to SolvedRecord(won = true, guess = cases[0].solution.toList(), hintsUsed = 0),
            2 to SolvedRecord(won = true, guess = cases[1].solution.toList(), hintsUsed = 1),
            3 to SolvedRecord(won = true, guess = cases[2].solution.toList(), hintsUsed = 0),
            4 to SolvedRecord(won = true, guess = cases[3].solution.toList(), hintsUsed = 0)
        )
        val inProg = mapOf(
            5 to CaseProgress(
                pos = List(cases[4].peopleCount) { idx -> if (idx < 2) cases[4].solution[idx] else null },
                marks = setOf(2, 8, 15)
            )
        )
        return PlayerProgressState(
            solvedCases = solved,
            inProgress = inProg,
            unlockedCount = 12,
            hintsRemaining = 5,
            placeRemaining = 2,
            hasSeenTutorial = true,
            streak = 4,
            bestStreak = 4,
            lastCaseId = 5
        )
    }

    private fun activeGameUiState(puzzle: PuzzleCase, progress: PlayerProgressState, solved: Boolean): GamePlayUiState {
        val pos: List<Int?> = if (solved) {
            puzzle.solution.toList()
        } else {
            List(puzzle.peopleCount) { i ->
                if (i == 0 || i == 2) puzzle.solution[i] else null
            }
        }
        val marks: Set<Int> = if (solved) {
            emptySet()
        } else {
            buildSet {
                for (cell in 0 until puzzle.rows * puzzle.cols) {
                    if (puzzle.room[cell] >= 0 && puzzle.obj[cell] == null && cell % 7 == 2 && cell !in pos) {
                        add(cell)
                    }
                }
            }
        }
        return GamePlayUiState(
            screen = AppScreen.PLAY,
            progress = progress,
            activeCase = puzzle,
            avatars = WhodunitEngine.makeAvatars(puzzle),
            pos = pos,
            marks = marks,
            selectedPerson = 1,
            markMode = false,
            armedSubmit = false,
            hintedPeople = emptySet(),
            highlightedCells = emptySet(),
            showTutorialSlides = false
        )
    }

    @Composable
    private fun RenderRealGameScreen(state: GamePlayUiState) {
        val puzzle = state.activeCase!!
        val theme = VenueThemeResolver.resolve(puzzle)
        DeviceFrameChrome(chromeColor = theme.bgTop) {
            GameScreen(
                state = state,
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

    // ---------------- PHONE (1080 x 2160 at 400dpi -> 432dp x 864dp) ----------------

    @Test
    @Config(sdk = [34], qualifiers = "w432dp-h864dp-400dpi")
    fun capturePhoneScreenshots() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val cases = CaseRepository.loadAll(ctx)
        val prog = sampleProgress(cases)
        val activeState = activeGameUiState(cases[0], prog.copy(solvedCases = emptyMap()), solved = false)
        val solvedState = activeGameUiState(cases[1], prog, solved = true)

        var step by mutableIntStateOf(0)
        composeRule.setContent {
            when (step) {
                0 -> DeviceFrameChrome(chromeColor = WhodunitColors.BgDark) {
                    HomeScreen(
                        progress = prog,
                        onStartSolving = {},
                        onOpenSettings = {},
                        onShowRules = {}
                    )
                }
                1 -> DeviceFrameChrome(chromeColor = WhodunitColors.BgDark) {
                    CaseSelectScreen(
                        allCases = cases,
                        progress = prog,
                        onSelectCase = {},
                        onBack = {}
                    )
                }
                2 -> RenderRealGameScreen(activeState)
                else -> RenderRealGameScreen(solvedState)
            }
        }

        saveCaptured("phone", "01-landing.png")
        step = 1
        saveCaptured("phone", "02-cases-grid.png")
        step = 2
        saveCaptured("phone", "03-case-board.png")
        step = 3
        saveCaptured("phone", "04-case-solved.png")
    }

    // ---------------- 7-INCH TABLET (1920 x 1200 at xhdpi -> 960dp x 600dp) ----------------

    @Test
    @Config(sdk = [34], qualifiers = "w960dp-h600dp-xhdpi")
    fun captureTablet7Screenshots() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val cases = CaseRepository.loadAll(ctx)
        val prog = sampleProgress(cases)
        val activeState = activeGameUiState(cases[0], prog.copy(solvedCases = emptyMap()), solved = false)

        var step by mutableIntStateOf(0)
        composeRule.setContent {
            when (step) {
                0 -> RenderRealGameScreen(activeState)
                else -> DeviceFrameChrome(chromeColor = WhodunitColors.BgDark) {
                    CaseSelectScreen(
                        allCases = cases,
                        progress = prog,
                        onSelectCase = {},
                        onBack = {}
                    )
                }
            }
        }

        saveCaptured("tablet-7", "01-tablet7-two-pane.png")
        step = 1
        saveCaptured("tablet-7", "02-tablet7-cases-grid.png")
    }

    // ---------------- 10-INCH TABLET (2560 x 1600 at xhdpi -> 1280dp x 800dp) ----------------

    @Test
    @Config(sdk = [34], qualifiers = "w1280dp-h800dp-xhdpi")
    fun captureTablet10Screenshots() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val cases = CaseRepository.loadAll(ctx)
        val prog = sampleProgress(cases)
        val activeState = activeGameUiState(cases[2], prog.copy(solvedCases = emptyMap()), solved = false)

        var step by mutableIntStateOf(0)
        composeRule.setContent {
            when (step) {
                0 -> RenderRealGameScreen(activeState)
                else -> DeviceFrameChrome(chromeColor = WhodunitColors.BgDark) {
                    CaseSelectScreen(
                        allCases = cases,
                        progress = prog,
                        onSelectCase = {},
                        onBack = {}
                    )
                }
            }
        }

        saveCaptured("tablet-10", "01-tablet10-two-pane.png")
        step = 1
        saveCaptured("tablet-10", "02-tablet10-cases-grid.png")
    }
}
