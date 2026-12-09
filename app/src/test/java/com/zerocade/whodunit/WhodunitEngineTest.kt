package com.zerocade.whodunit

import com.zerocade.whodunit.data.CaseRepository
import com.zerocade.whodunit.data.PlayerProgressState
import com.zerocade.whodunit.data.SolvedRecord
import com.zerocade.whodunit.engine.ClueEval
import com.zerocade.whodunit.engine.DifficultyTier
import com.zerocade.whodunit.engine.WhodunitEngine
import com.zerocade.whodunit.ui.theme.VenueThemeResolver
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WhodunitEngineTest {

    private fun loadPack(): List<com.zerocade.whodunit.engine.PuzzleCase> {
        val candidates = listOf(
            File("src/main/assets/cases_500.json"),
            File("app/src/main/assets/cases_500.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate cases_500.json from ${File(".").absolutePath}")
        return CaseRepository.parseCasesJson(file.readText())
    }

    @Test
    fun hashAndRngMatchJsReference() {
        val h = WhodunitEngine.hash("whodunit:2026-12-09")
        assertEquals(585289585u, h)
        val rand = WhodunitEngine.rng(h)
        assertEquals(0.384324649348855, rand(), 1e-12)
        assertEquals(0.7687139303889126, rand(), 1e-12)
    }

    @Test
    fun all500CasesAreUniqueSolvableAndVaried() {
        val cases = loadPack()
        assertEquals(500, cases.size)

        // 500 unique locations
        val venues = cases.map { it.venue }.toSet()
        assertEquals(500, venues.size)

        // Both 1-per-row/col square boards and empty-row boards exist
        assertTrue(cases.count { it.rows == it.cols } >= 150)
        assertTrue(cases.count { it.rows > it.cols } >= 100)
        assertTrue(cases.count { it.cols > it.rows } >= 50)

        // Randomized difficulties across all tiers
        assertTrue(cases.any { it.tier == DifficultyTier.CASUAL })
        assertTrue(cases.any { it.tier == DifficultyTier.STANDARD })
        assertTrue(cases.any { it.tier == DifficultyTier.TRICKY })
        assertTrue(cases.any { it.tier == DifficultyTier.MASTER })

        // Every single case solves uniquely to its stored solution and has valid steps & hints
        for (c in cases) {
            val res = WhodunitEngine.solve(c, c.clues, cap = 2)
            assertEquals("Case #${c.id} should have unique solution", 1, res.count)
            assertNotNull(res.first)
            assertArrayEquals("Case #${c.id} solution mismatch", c.solution, res.first)

            val solPos = c.solution.map { it }
            assertTrue(
                "Case #${c.id} clues must all pass on solution",
                c.clues.all { WhodunitEngine.clueState(it, solPos, c) == ClueEval.TRUE }
            )
            assertTrue("Case #${c.id} must have explanation steps", c.steps.isNotEmpty())

            val hint = WhodunitEngine.nextLogicalHint(c, List(c.peopleCount) { null })
            assertNotNull("Case #${c.id} should produce a place-person suggestion", hint)
            assertEquals(c.solution[hint!!.personIndex], hint.targetCell)

            val clueHint = WhodunitEngine.nextClueHint(c, List(c.peopleCount) { null }, emptySet())
            assertNotNull("Case #${c.id} should produce a clue hint", clueHint)
        }
    }

    @Test
    fun progressRollingUnlockAndCloudMergeWorkCorrectly() {
        var state = PlayerProgressState()
        assertEquals(8, state.unlockedCount)
        assertEquals(5, state.hintsRemaining)
        assertEquals(2, state.placeRemaining)
        assertTrue(state.isUnlocked(8))
        assertTrue(!state.isUnlocked(9))

        // Solve case 1 -> unlocks up to 9 so 8 unsolved remain open
        val solved = HashMap(state.solvedCases)
        solved[1] = SolvedRecord(won = true, guess = listOf(0, 1, 2, 3, 4))
        state = state.copy(solvedCases = solved).recomputeUnlocked()
        assertEquals(9, state.unlockedCount)

        // Merge local & cloud preserves union of solved cases and max hints/place charges
        val cloud = PlayerProgressState(
            solvedCases = mapOf(2 to SolvedRecord(won = true, guess = listOf(1, 2, 3, 4, 0))),
            hintsRemaining = 7,
            placeRemaining = 3,
            streak = 4
        ).recomputeUnlocked()

        val merged = PlayerProgressState.merge(state, cloud)
        assertEquals(2, merged.totalSolvedCount)
        assertEquals(10, merged.unlockedCount)
        assertEquals(7, merged.hintsRemaining)
        assertEquals(3, merged.placeRemaining)
        assertEquals(4, merged.streak)
    }

    @Test
    fun venueThemesVaryAcrossCases() {
        val cases = loadPack()
        val distinctBgTop = cases.map { VenueThemeResolver.resolve(it).bgTop }.toSet()
        val distinctMotifs = cases.map { VenueThemeResolver.resolve(it).motif }.toSet()
        assertTrue(distinctMotifs.size >= 7)
        assertTrue(distinctBgTop.size >= 100)
    }

    @Test
    fun avatarsHaveHighPermutationDiversity() {
        val cases = loadPack()
        val allAvatars = cases.flatMap { c ->
            val avs = WhodunitEngine.makeAvatars(c)
            // No two suspects in the same case share a background color
            assertEquals(c.peopleCount, avs.map { it.bgHex }.toSet().size)
            avs
        }
        // Almost every generated character across 500 cases (~2800 suspects) should be unique
        val uniqueAvatars = allAvatars.toSet()
        assertTrue("Expected > 2500 unique avatars, got ${uniqueAvatars.size}", uniqueAvatars.size > 2500)
        assertTrue(allAvatars.map { it.hairStyle }.toSet().size >= 10)
        assertTrue(allAvatars.map { it.outfitStyle }.toSet().size == 5)
        assertTrue(allAvatars.map { it.hatStyle }.toSet().size == 5)
        assertTrue(allAvatars.map { it.eyewear }.toSet().size == 5)
    }
}
