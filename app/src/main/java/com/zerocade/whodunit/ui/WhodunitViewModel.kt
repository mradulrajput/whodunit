package com.zerocade.whodunit.ui

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.zerocade.whodunit.data.CaseProgress
import com.zerocade.whodunit.data.CaseRepository
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.data.ProgressStore
import com.zerocade.whodunit.data.SolvedRecord
import com.zerocade.whodunit.engine.AvatarStyle
import com.zerocade.whodunit.engine.ClueEval
import com.zerocade.whodunit.engine.HintSuggestion
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.engine.WhodunitEngine
import com.zerocade.whodunit.services.PlayGamesSyncManager
import com.zerocade.whodunit.services.PlayGamesUiState
import com.zerocade.whodunit.services.RewardedAdManager
import com.zerocade.whodunit.services.RewardedAdState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max

enum class AppScreen {
    HOME,
    CASE_SELECT,
    PLAY
}

data class BoardSnapshot(
    val pos: List<Int?>,
    val marks: Set<Int>
)

data class GamePlayUiState(
    val screen: AppScreen = AppScreen.HOME,
    val allCases: List<PuzzleCase> = emptyList(),
    val progress: PlayerProgressState = PlayerProgressState(),
    val activeCase: PuzzleCase? = null,
    val avatars: List<AvatarStyle> = emptyList(),
    val pos: List<Int?> = emptyList(),
    val marks: Set<Int> = emptySet(),
    val selectedPerson: Int = 0,
    val markMode: Boolean = false,
    val armedSubmit: Boolean = false,
    val lastPlacedPerson: Int? = null,
    val hintedPeople: Set<Int> = emptySet(),
    val activeHint: HintSuggestion? = null,
    val hintsUsedInCase: Int = 0,
    val statusMessage: String = "",
    val showHowToPlay: Boolean = false,
    val showExplanationSheet: Boolean = false,
    val showOutOfHintsDialog: Boolean = false,
    val canUndo: Boolean = false,
    val caseTransitionBanner: PuzzleCase? = null
)

class WhodunitViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ProgressStore(application)
    val playGamesManager = PlayGamesSyncManager(application)
    val rewardedAdManager = RewardedAdManager(application)

    private val allCases: List<PuzzleCase> = CaseRepository.loadAll(application)
    private val history = ArrayDeque<BoardSnapshot>()

    private val _uiState = MutableStateFlow(
        GamePlayUiState(
            allCases = allCases,
            progress = store.load()
        )
    )
    val uiState: StateFlow<GamePlayUiState> = _uiState.asStateFlow()
    val playGamesState: StateFlow<PlayGamesUiState> = playGamesManager.state
    val adState: StateFlow<RewardedAdState> = rewardedAdManager.adState

    init {
        rewardedAdManager.preload()
    }

    fun openHome() {
        _uiState.value = _uiState.value.copy(
            screen = AppScreen.HOME,
            armedSubmit = false
        )
    }

    fun openCaseSelect() {
        _uiState.value = _uiState.value.copy(
            screen = AppScreen.CASE_SELECT,
            armedSubmit = false
        )
    }

    fun openCase(caseId: Int) {
        val current = _uiState.value
        if (!current.progress.isUnlocked(caseId)) return

        val puzzle = allCases.firstOrNull { it.id == caseId } ?: allCases.first()
        val solved = current.progress.solvedCases[caseId]
        val savedProg = current.progress.inProgress[caseId]

        val initialPos: List<Int?> = when {
            solved != null -> puzzle.solution.map { it }
            savedProg != null && savedProg.pos.size == puzzle.peopleCount -> savedProg.pos
            else -> List(puzzle.peopleCount) { null }
        }
        val initialMarks: Set<Int> = if (solved != null) emptySet() else (savedProg?.marks ?: emptySet())
        val firstUnplaced = initialPos.indexOfFirst { it == null }.let { if (it < 0) 0 else it }

        history.clear()
        val updatedProgress = current.progress.copy(lastCaseId = caseId)
        store.save(updatedProgress)

        _uiState.value = current.copy(
            screen = AppScreen.PLAY,
            progress = updatedProgress,
            activeCase = puzzle,
            avatars = WhodunitEngine.makeAvatars(puzzle),
            pos = initialPos,
            marks = initialMarks,
            selectedPerson = firstUnplaced,
            markMode = false,
            armedSubmit = false,
            lastPlacedPerson = null,
            hintedPeople = emptySet(),
            activeHint = null,
            hintsUsedInCase = solved?.hintsUsed ?: 0,
            statusMessage = "",
            showExplanationSheet = false,
            showOutOfHintsDialog = false,
            canUndo = false,
            caseTransitionBanner = null
        )
    }

    fun continueRecommendedCase() {
        openCase(_uiState.value.progress.nextRecommendedCaseId())
    }

    fun goToNextCaseWithTransition() {
        val state = _uiState.value
        val curId = state.activeCase?.id ?: 1
        var nextId = curId + 1
        while (nextId <= PlayerProgressState.TOTAL_CASES && state.progress.solvedCases.containsKey(nextId)) {
            nextId++
        }
        if (nextId > PlayerProgressState.TOTAL_CASES || !state.progress.isUnlocked(nextId)) {
            nextId = state.progress.nextRecommendedCaseId()
        }
        val nextPuzzle = allCases.firstOrNull { it.id == nextId } ?: return
        _uiState.value = state.copy(caseTransitionBanner = nextPuzzle)
    }

    fun completeCaseTransition() {
        val target = _uiState.value.caseTransitionBanner ?: return
        openCase(target.id)
    }

    fun selectPerson(personIndex: Int) {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return
        _uiState.value = state.copy(
            selectedPerson = personIndex,
            markMode = false,
            armedSubmit = false,
            statusMessage = "Placing ${puzzle.people[personIndex]}."
        )
    }

    fun toggleMarkMode() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return
        val nextMode = !state.markMode
        _uiState.value = state.copy(
            markMode = nextMode,
            armedSubmit = false,
            statusMessage = if (nextMode) {
                "Pencil mode on: tap squares to cross them out."
            } else {
                "Placing ${puzzle.people[state.selectedPerson]}."
            }
        )
    }

    fun tapCell(cell: Int) {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return
        if (puzzle.room[cell] < 0) return

        val furniture = puzzle.obj[cell]

        if (state.markMode) {
            if (furniture?.blocks == true || state.pos.contains(cell)) return
            pushSnapshot(state)
            val newMarks = state.marks.toMutableSet()
            if (cell in newMarks) newMarks.remove(cell) else newMarks.add(cell)
            saveBoardProgress(puzzle.id, state.pos, newMarks)
            _uiState.value = _uiState.value.copy(
                marks = newMarks,
                armedSubmit = false,
                lastPlacedPerson = null,
                statusMessage = if (cell in newMarks) "Crossed out ${WhodunitEngine.squareLabel(cell, puzzle.cols)}." else "Cleared mark at ${WhodunitEngine.squareLabel(cell, puzzle.cols)}."
            )
            return
        }

        if (furniture?.blocks == true) {
            _uiState.value = state.copy(
                statusMessage = "Nobody can stand on ${if (furniture.key == "shelf") "a bookshelf" else "a ${furniture.label.lowercase()}"}."
            )
            return
        }

        val occupant = state.pos.indexOf(cell)
        if (occupant == state.selectedPerson) {
            pushSnapshot(state)
            val newPos = state.pos.toMutableList()
            newPos[state.selectedPerson] = null
            saveBoardProgress(puzzle.id, newPos, state.marks)
            _uiState.value = _uiState.value.copy(
                pos = newPos,
                armedSubmit = false,
                lastPlacedPerson = null,
                statusMessage = "${puzzle.people[state.selectedPerson]} removed."
            )
            return
        }

        if (occupant >= 0) {
            _uiState.value = state.copy(
                selectedPerson = occupant,
                armedSubmit = false,
                statusMessage = "${puzzle.people[occupant]} selected. Tap a square to move them, or tap again to remove."
            )
            return
        }

        pushSnapshot(state)
        val newPos = state.pos.toMutableList()
        val sel = state.selectedPerson
        newPos[sel] = cell
        val newMarks = state.marks - cell
        val nextUnplaced = newPos.indexOfFirst { it == null }
        val nextSel = if (nextUnplaced >= 0) nextUnplaced else sel
        saveBoardProgress(puzzle.id, newPos, newMarks)

        _uiState.value = _uiState.value.copy(
            pos = newPos,
            marks = newMarks,
            selectedPerson = nextSel,
            armedSubmit = false,
            lastPlacedPerson = sel,
            statusMessage = "${puzzle.people[sel]} placed at ${WhodunitEngine.squareLabel(cell, puzzle.cols)}."
        )
    }

    fun undo() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return
        val prev = history.removeLastOrNull()
        if (prev == null) {
            _uiState.value = state.copy(statusMessage = "Nothing to undo.")
            return
        }
        saveBoardProgress(puzzle.id, prev.pos, prev.marks)
        _uiState.value = _uiState.value.copy(
            pos = prev.pos,
            marks = prev.marks,
            armedSubmit = false,
            lastPlacedPerson = null,
            canUndo = history.isNotEmpty(),
            statusMessage = "Undid the last move."
        )
    }

    fun clearBoard() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return
        pushSnapshot(state)
        val emptyPos = List<Int?>(puzzle.peopleCount) { null }
        val emptyMarks = emptySet<Int>()
        saveBoardProgress(puzzle.id, emptyPos, emptyMarks)
        _uiState.value = _uiState.value.copy(
            pos = emptyPos,
            marks = emptyMarks,
            selectedPerson = 0,
            armedSubmit = false,
            lastPlacedPerson = null,
            statusMessage = "Board cleared. Undo brings it back."
        )
    }

    fun submit(activity: Activity? = null) {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return

        val missing = state.pos.count { it == null }
        if (missing > 0) {
            _uiState.value = state.copy(
                armedSubmit = false,
                statusMessage = "Place all ${puzzle.peopleCount} suspects first ($missing remaining)."
            )
            return
        }

        val clashes = WhodunitEngine.clashes(state.pos, puzzle.cols)
        if (clashes.isNotEmpty()) {
            _uiState.value = state.copy(
                armedSubmit = false,
                statusMessage = "Two suspects share a row or column. Fix the red highlights first."
            )
            return
        }

        if (!state.armedSubmit) {
            _uiState.value = state.copy(
                armedSubmit = true,
                statusMessage = "Tap Submit again to lock in your answer."
            )
            return
        }

        val won = puzzle.clues.all { WhodunitEngine.clueState(it, state.pos, puzzle) == ClueEval.TRUE }
        val guessList = state.pos.map { it ?: -1 }
        val newSolved = state.progress.solvedCases.toMutableMap()
        newSolved[puzzle.id] = SolvedRecord(won = won, guess = guessList, hintsUsed = state.hintsUsedInCase)

        val newInProg = state.progress.inProgress.toMutableMap()
        newInProg.remove(puzzle.id)

        val nextStreak = if (won) state.progress.streak + 1 else 0
        val nextBest = max(state.progress.bestStreak, nextStreak)
        // Grant +1 bonus hint every 5 won cases!
        val bonusHint = if (won && newSolved.values.count { it.won } % 5 == 0) 1 else 0

        val nextProgress = state.progress.copy(
            solvedCases = newSolved,
            inProgress = newInProg,
            streak = nextStreak,
            bestStreak = nextBest,
            hintsRemaining = state.progress.hintsRemaining + bonusHint
        ).recomputeUnlocked()

        store.save(nextProgress)

        _uiState.value = state.copy(
            progress = nextProgress,
            pos = puzzle.solution.map { it },
            armedSubmit = false,
            markMode = false,
            statusMessage = if (won) {
                if (bonusHint > 0) "Case closed! +1 bonus hint earned." else "Every statement checks out!"
            } else {
                "Some statements didn't match your arrangement."
            }
        )

        if (activity != null && playGamesState.value.isSignedIn) {
            syncPlayGames(activity)
        }
    }

    fun requestHint() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return

        if (state.progress.hintsRemaining <= 0) {
            rewardedAdManager.preload()
            _uiState.value = state.copy(showOutOfHintsDialog = true)
            return
        }

        val suggestion = WhodunitEngine.nextLogicalHint(puzzle, state.pos) ?: return
        pushSnapshot(state)

        val newPos = state.pos.toMutableList()
        // If target cell currently holds someone else (wrongly), remove them first
        val occupying = newPos.indexOf(suggestion.targetCell)
        if (occupying >= 0 && occupying != suggestion.personIndex) {
            newPos[occupying] = null
        }
        newPos[suggestion.personIndex] = suggestion.targetCell
        val newMarks = state.marks - suggestion.targetCell
        val nextUnplaced = newPos.indexOfFirst { it == null }

        val updatedProgress = state.progress.copy(
            hintsRemaining = (state.progress.hintsRemaining - 1).coerceAtLeast(0)
        )
        store.save(updatedProgress)
        saveBoardProgress(puzzle.id, newPos, newMarks)

        _uiState.value = _uiState.value.copy(
            progress = updatedProgress,
            pos = newPos,
            marks = newMarks,
            selectedPerson = if (nextUnplaced >= 0) nextUnplaced else suggestion.personIndex,
            markMode = false,
            armedSubmit = false,
            lastPlacedPerson = suggestion.personIndex,
            hintedPeople = state.hintedPeople + suggestion.personIndex,
            activeHint = suggestion,
            hintsUsedInCase = state.hintsUsedInCase + 1,
            statusMessage = "Hint: ${suggestion.reason}"
        )
    }

    fun dismissHintBanner() {
        _uiState.value = _uiState.value.copy(activeHint = null)
    }

    fun openOutOfHintsDialog() {
        rewardedAdManager.preload()
        _uiState.value = _uiState.value.copy(showOutOfHintsDialog = true)
    }

    fun dismissOutOfHintsDialog() {
        _uiState.value = _uiState.value.copy(showOutOfHintsDialog = false)
    }

    fun watchAdForMoreHints(activity: Activity) {
        rewardedAdManager.showAdForHints(
            activity = activity,
            onRewardEarned = { count ->
                val cur = _uiState.value
                val nextProg = cur.progress.copy(hintsRemaining = cur.progress.hintsRemaining + count)
                store.save(nextProg)
                _uiState.value = cur.copy(
                    progress = nextProg,
                    showOutOfHintsDialog = false,
                    statusMessage = "Earned +$count hints!"
                )
            },
            onUnavailable = { msg ->
                _uiState.value = _uiState.value.copy(statusMessage = msg)
            }
        )
    }

    fun setHowToPlayVisible(visible: Boolean) {
        _uiState.value = _uiState.value.copy(showHowToPlay = visible)
    }

    fun setExplanationSheetVisible(visible: Boolean) {
        _uiState.value = _uiState.value.copy(showExplanationSheet = visible)
    }

    fun checkPlayGamesAuth(activity: Activity) {
        playGamesManager.checkSignIn(activity)
    }

    fun signInPlayGames(activity: Activity) {
        playGamesManager.signIn(activity) {
            syncPlayGames(activity)
        }
    }

    fun syncPlayGames(activity: Activity) {
        playGamesManager.syncWithCloud(activity, _uiState.value.progress) { merged ->
            store.save(merged)
            _uiState.value = _uiState.value.copy(progress = merged)
        }
    }

    private fun pushSnapshot(state: GamePlayUiState) {
        history.addLast(BoardSnapshot(state.pos.toList(), state.marks.toSet()))
        if (history.size > 150) history.removeFirst()
        _uiState.value = _uiState.value.copy(canUndo = history.isNotEmpty())
    }

    private fun saveBoardProgress(caseId: Int, pos: List<Int?>, marks: Set<Int>) {
        val cur = _uiState.value.progress
        val map = cur.inProgress.toMutableMap()
        if (pos.all { it == null } && marks.isEmpty()) {
            map.remove(caseId)
        } else {
            map[caseId] = CaseProgress(pos = pos, marks = marks)
        }
        val next = cur.copy(inProgress = map)
        store.save(next)
        _uiState.value = _uiState.value.copy(progress = next)
    }
}
