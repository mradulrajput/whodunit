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
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.engine.WhodunitEngine
import com.zerocade.whodunit.services.AdRewardType
import com.zerocade.whodunit.services.MusicPlayerManager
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
    val hintedPeople: Set<Int> = emptySet(),
    val highlightedCells: Set<Int> = emptySet(),
    val activeNotice: String? = null,
    val lastMilestoneReward: String? = null,
    val hintsUsedInCase: Int = 0,
    val statusMessage: String = "",
    val showHowToPlay: Boolean = false,
    val showTutorialSlides: Boolean = false,
    val showSettings: Boolean = false,
    val showExplanationSheet: Boolean = false,
    val showOutOfHintsDialog: Boolean = false,
    val showOutOfPlaceDialog: Boolean = false,
    val canUndo: Boolean = false,
    val caseTransitionBanner: PuzzleCase? = null
)

class WhodunitViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ProgressStore(application)
    val playGamesManager = PlayGamesSyncManager(application)
    val rewardedAdManager = RewardedAdManager(application)
    private val musicManager = MusicPlayerManager(application)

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
    val hintAdState: StateFlow<RewardedAdState> = rewardedAdManager.hintAdState
    val placeAdState: StateFlow<RewardedAdState> = rewardedAdManager.placeAdState

    init {
        rewardedAdManager.preloadAll()
        musicManager.setEnabled(_uiState.value.progress.musicEnabled)
    }

    override fun onCleared() {
        super.onCleared()
        musicManager.release()
    }

    fun onAppForeground() {
        musicManager.onForeground()
    }

    fun onAppBackground() {
        musicManager.onBackground()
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
            solved != null && solved.won -> puzzle.solution.map { it }
            solved != null -> solved.guess.map { if (it >= 0) it else null }
            savedProg != null && savedProg.pos.size == puzzle.peopleCount -> savedProg.pos
            else -> List(puzzle.peopleCount) { null }
        }
        val initialMarks: Set<Int> = if (solved != null) emptySet() else (savedProg?.marks ?: emptySet())
        val firstUnplaced = initialPos.indexOfFirst { it == null }.let { if (it < 0) 0 else it }

        history.clear()
        val updatedProgress = current.progress.copy(lastCaseId = caseId)
        store.save(updatedProgress)

        val shouldShowTutorial = !current.progress.hasSeenTutorial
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
            hintedPeople = emptySet(),
            highlightedCells = emptySet(),
            activeNotice = null,
            lastMilestoneReward = null,
            hintsUsedInCase = solved?.hintsUsed ?: 0,
            statusMessage = "",
            showTutorialSlides = shouldShowTutorial,
            showExplanationSheet = false,
            showOutOfHintsDialog = false,
            showOutOfPlaceDialog = false,
            canUndo = false,
            caseTransitionBanner = null
        )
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
            statusMessage = ""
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
            statusMessage = ""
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
                highlightedCells = state.highlightedCells - cell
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
                statusMessage = "${puzzle.people[state.selectedPerson]} removed."
            )
            return
        }

        if (occupant >= 0) {
            _uiState.value = state.copy(
                selectedPerson = occupant,
                armedSubmit = false,
                statusMessage = "${puzzle.people[occupant]} selected."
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
            highlightedCells = state.highlightedCells - cell,
            statusMessage = ""
        )
    }

    fun undo() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return
        val prev = history.removeLastOrNull() ?: return
        saveBoardProgress(puzzle.id, prev.pos, prev.marks)
        _uiState.value = _uiState.value.copy(
            pos = prev.pos,
            marks = prev.marks,
            armedSubmit = false,
            canUndo = history.isNotEmpty(),
            statusMessage = ""
        )
    }

    fun clearBoard() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return
        pushSnapshot(state)
        val emptyPos = List<Int?>(puzzle.peopleCount) { null }
        saveBoardProgress(puzzle.id, emptyPos, emptySet())
        _uiState.value = _uiState.value.copy(
            pos = emptyPos,
            marks = emptySet(),
            selectedPerson = 0,
            armedSubmit = false,
            highlightedCells = emptySet(),
            statusMessage = ""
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
                statusMessage = "Place all ${puzzle.peopleCount} suspects first ($missing left)."
            )
            return
        }

        val clashes = WhodunitEngine.clashes(state.pos, puzzle.cols)
        if (clashes.isNotEmpty()) {
            _uiState.value = state.copy(
                armedSubmit = false,
                statusMessage = "Two suspects share a row or column."
            )
            return
        }

        if (!state.armedSubmit) {
            _uiState.value = state.copy(
                armedSubmit = true,
                statusMessage = "Tap Submit again to lock in."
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
        val totalWon = newSolved.values.count { it.won }

        // Milestone awards: every 5 won cases -> +1 Hint; every 10 won cases -> +1 Place a Person
        val hintBonus = if (won && totalWon > 0 && totalWon % 5 == 0) 1 else 0
        val placeBonus = if (won && totalWon > 0 && totalWon % 10 == 0) 1 else 0
        val milestoneMsg = when {
            hintBonus > 0 && placeBonus > 0 -> "Milestone ($totalWon cases): +1 Hint & +1 Place a Person!"
            hintBonus > 0 -> "Milestone ($totalWon cases): +1 Hint awarded!"
            else -> null
        }

        val nextProgress = state.progress.copy(
            solvedCases = newSolved,
            inProgress = newInProg,
            streak = nextStreak,
            bestStreak = nextBest,
            hintsRemaining = state.progress.hintsRemaining + hintBonus,
            placeRemaining = state.progress.placeRemaining + placeBonus
        ).recomputeUnlocked()

        store.save(nextProgress)

        _uiState.value = state.copy(
            progress = nextProgress,
            pos = if (won) puzzle.solution.map { it } else state.pos,
            armedSubmit = false,
            markMode = false,
            activeNotice = null,
            highlightedCells = emptySet(),
            lastMilestoneReward = milestoneMsg,
            statusMessage = ""
        )

        if (activity != null && playGamesState.value.isSignedIn) {
            syncPlayGames(activity)
        }
    }

    /**
     * Clears a failed submission on the active case so the player can retry from a fresh board.
     */
    fun retryCase() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        val newSolved = state.progress.solvedCases.toMutableMap()
        newSolved.remove(puzzle.id)
        val newInProg = state.progress.inProgress.toMutableMap()
        newInProg.remove(puzzle.id)

        val nextProgress = state.progress.copy(
            solvedCases = newSolved,
            inProgress = newInProg,
            lastCaseId = puzzle.id
        )
        store.save(nextProgress)
        history.clear()

        _uiState.value = state.copy(
            progress = nextProgress,
            pos = List(puzzle.peopleCount) { null },
            marks = emptySet(),
            selectedPerson = 0,
            markMode = false,
            armedSubmit = false,
            hintedPeople = emptySet(),
            highlightedCells = emptySet(),
            activeNotice = null,
            lastMilestoneReward = null,
            statusMessage = "",
            showExplanationSheet = false,
            canUndo = false
        )
    }

    /**
     * Hint button: gives a logical clue / rules out impossible squares without placing the person.
     */
    fun requestHint() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return

        if (state.progress.hintsRemaining <= 0) {
            rewardedAdManager.preload(AdRewardType.HINTS)
            _uiState.value = state.copy(showOutOfHintsDialog = true)
            return
        }

        val clueHint = WhodunitEngine.nextClueHint(puzzle, state.pos, state.marks) ?: return
        val newMarks = if (clueHint.crossOutCells.isNotEmpty()) {
            pushSnapshot(state)
            (state.marks + clueHint.crossOutCells)
        } else {
            state.marks
        }
        if (clueHint.crossOutCells.isNotEmpty()) {
            saveBoardProgress(puzzle.id, state.pos, newMarks)
        }

        val updatedProgress = state.progress.copy(
            hintsRemaining = (state.progress.hintsRemaining - 1).coerceAtLeast(0)
        )
        store.save(updatedProgress)

        _uiState.value = _uiState.value.copy(
            progress = updatedProgress,
            marks = newMarks,
            selectedPerson = clueHint.personIndex,
            markMode = false,
            armedSubmit = false,
            highlightedCells = clueHint.highlightCells.toSet(),
            activeNotice = clueHint.message,
            hintsUsedInCase = state.hintsUsedInCase + 1,
            statusMessage = ""
        )
    }

    /**
     * Place a Person button: directly places a deduced suspect in their true room square.
     */
    fun requestPlacePerson() {
        val state = _uiState.value
        val puzzle = state.activeCase ?: return
        if (state.progress.solvedCases.containsKey(puzzle.id)) return

        if (state.progress.placeRemaining <= 0) {
            rewardedAdManager.preload(AdRewardType.PLACE_PERSON)
            _uiState.value = state.copy(showOutOfPlaceDialog = true)
            return
        }

        val suggestion = WhodunitEngine.nextLogicalHint(puzzle, state.pos) ?: return
        pushSnapshot(state)

        val newPos = state.pos.toMutableList()
        val occupying = newPos.indexOf(suggestion.targetCell)
        if (occupying >= 0 && occupying != suggestion.personIndex) {
            newPos[occupying] = null
        }
        newPos[suggestion.personIndex] = suggestion.targetCell
        val newMarks = state.marks - suggestion.targetCell
        val nextUnplaced = newPos.indexOfFirst { it == null }

        val updatedProgress = state.progress.copy(
            placeRemaining = (state.progress.placeRemaining - 1).coerceAtLeast(0)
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
            hintedPeople = state.hintedPeople + suggestion.personIndex,
            highlightedCells = emptySet(),
            activeNotice = suggestion.reason,
            statusMessage = ""
        )
    }

    fun dismissNotice() {
        _uiState.value = _uiState.value.copy(activeNotice = null, highlightedCells = emptySet())
    }

    fun dismissOutOfHintsDialog() {
        _uiState.value = _uiState.value.copy(showOutOfHintsDialog = false)
    }

    fun dismissOutOfPlaceDialog() {
        _uiState.value = _uiState.value.copy(showOutOfPlaceDialog = false)
    }

    fun watchAdForHints(activity: Activity) {
        rewardedAdManager.showAdForReward(
            activity = activity,
            type = AdRewardType.HINTS,
            onRewardEarned = { count ->
                val cur = _uiState.value
                val nextProg = cur.progress.copy(hintsRemaining = cur.progress.hintsRemaining + count)
                store.save(nextProg)
                _uiState.value = cur.copy(
                    progress = nextProg,
                    showOutOfHintsDialog = false,
                    activeNotice = "Earned +$count hints!"
                )
            },
            onUnavailable = { msg ->
                _uiState.value = _uiState.value.copy(statusMessage = msg)
            }
        )
    }

    fun watchAdForPlacePerson(activity: Activity) {
        rewardedAdManager.showAdForReward(
            activity = activity,
            type = AdRewardType.PLACE_PERSON,
            onRewardEarned = { count ->
                val cur = _uiState.value
                val nextProg = cur.progress.copy(placeRemaining = cur.progress.placeRemaining + count)
                store.save(nextProg)
                _uiState.value = cur.copy(
                    progress = nextProg,
                    showOutOfPlaceDialog = false,
                    activeNotice = "Earned +$count Place a Person!"
                )
            },
            onUnavailable = { msg ->
                _uiState.value = _uiState.value.copy(statusMessage = msg)
            }
        )
    }

    fun toggleHaptics(enabled: Boolean) {
        val cur = _uiState.value.progress
        val next = cur.copy(hapticsEnabled = enabled)
        store.save(next)
        _uiState.value = _uiState.value.copy(progress = next)
    }

    fun toggleMusic(enabled: Boolean) {
        val cur = _uiState.value.progress
        val next = cur.copy(musicEnabled = enabled)
        store.save(next)
        musicManager.setEnabled(enabled)
        _uiState.value = _uiState.value.copy(progress = next)
    }

    fun setHowToPlayVisible(visible: Boolean) {
        _uiState.value = _uiState.value.copy(showHowToPlay = visible)
    }

    fun openTutorialSlides() {
        _uiState.value = _uiState.value.copy(showHowToPlay = false, showTutorialSlides = true)
    }

    fun dismissTutorialSlides() {
        val cur = _uiState.value.progress
        val next = if (cur.hasSeenTutorial) cur else cur.copy(hasSeenTutorial = true).also { store.save(it) }
        _uiState.value = _uiState.value.copy(progress = next, showTutorialSlides = false)
    }

    fun setSettingsVisible(visible: Boolean) {
        _uiState.value = _uiState.value.copy(showSettings = visible)
    }

    fun setExplanationSheetVisible(visible: Boolean) {
        val state = _uiState.value
        val activeId = state.activeCase?.id
        val wonActive = activeId != null && state.progress.solvedCases[activeId]?.won == true
        _uiState.value = state.copy(showExplanationSheet = visible && wonActive)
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
