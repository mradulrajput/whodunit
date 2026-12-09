package com.zerocade.whodunit.engine

import kotlin.math.floor

object WhodunitEngine {
    private val UNARY_TYPES = setOf("room", "notroom", "row", "col", "on", "floor", "next")
    private const val COL_LETTERS = "ABCDEFGH"

    private val SKIN_COLORS = longArrayOf(
        0xFFFBE3D2, 0xFFF5D3B8, 0xFFE8B894, 0xFFD9A074, 0xFFC98E66,
        0xFFB57850, 0xFFA26A45, 0xFF8C5535, 0xFF7A4A2C, 0xFF5D341D
    )
    private val HAIR_COLORS = longArrayOf(
        0xFF2B1D14, 0xFF5A3825, 0xFFA0612F, 0xFFD9A441, 0xFF1A1A1A, 0xFF9A9A9A,
        0xFFB8432F, 0xFFE6D2A2, 0xFF28355E, 0xFF5D294D, 0xFF7A2D28, 0xFF71665E
    )
    private val SHIRT_COLORS = longArrayOf(
        0xFF1E3A8A, 0xFF7C2D12, 0xFF14532D, 0xFF581C87, 0xFF334155, 0xFF9D174D, 0xFF0F766E,
        0xFFB45309, 0xFF0369A1, 0xFF4338CA, 0xFFBE123C, 0xFF15803D, 0xFF3F3F46, 0xFF6D28D9
    )
    private val ACCENT_COLORS = longArrayOf(
        0xFFE11D48, 0xFFF59E0B, 0xFF0EA5E9, 0xFF10B981, 0xFFA855F7,
        0xFFFB7185, 0xFFF97316, 0xFF14B8A6, 0xFFFACC15, 0xFFEC4899,
        0xFF38BDF8, 0xFF84CC16, 0xFF6366F1, 0xFFF43F5E
    )
    private val AVATAR_BGS = longArrayOf(
        0xFF60A5FA, 0xFFF472B6, 0xFF34D399, 0xFFFBBF24, 0xFFA78BFA, 0xFFFB923C, 0xFF2DD4BF,
        0xFFF87171, 0xFF818CF8, 0xFFA3E635, 0xFF38BDF8, 0xFFE879F9, 0xFFFACC15, 0xFF4ADE80
    )

    /** Bit-exact Mulberry32 PRNG matching engine.js. */
    fun rng(seed: UInt): () -> Double {
        var a = seed.toInt()
        return {
            a = a + 0x6d2b79f5
            var t = (a xor (a ushr 15)) * (1 or a)
            t = (t + ((t xor (t ushr 7)) * (61 or t))) xor t
            val u = (t xor (t ushr 14)).toUInt()
            u.toDouble() / 4294967296.0
        }
    }

    /** Bit-exact 32-bit hash matching engine.js. */
    fun hash(s: String): UInt {
        var h = 1779033703 xor s.length
        for (i in s.indices) {
            h = (h xor s[i].code) * -862048943 // 3432918353 signed 32-bit
            h = (h shl 13) or (h ushr 19)
        }
        return h.toUInt()
    }

    fun squareLabel(cell: Int, cols: Int): String {
        val col = COL_LETTERS[cell % cols]
        val row = (cell / cols) + 1
        return "$col$row"
    }

    fun neighbors(i: Int, rows: Int, cols: Int): List<Int> {
        val r = i / cols
        val c = i % cols
        val out = ArrayList<Int>(4)
        if (r > 0) out.add(i - cols)
        if (r < rows - 1) out.add(i + cols)
        if (c > 0) out.add(i - 1)
        if (c < cols - 1) out.add(i + 1)
        return out
    }

    fun isUnary(type: String): Boolean = type in UNARY_TYPES

    fun cellOk(clue: Clue, cell: Int, puzzle: PuzzleCase): Boolean {
        val r = cell / puzzle.cols
        val c = cell % puzzle.cols
        return when (clue.type) {
            "room" -> puzzle.room[cell] == clue.argInt
            "notroom" -> puzzle.room[cell] != clue.argInt
            "row" -> r == clue.argInt
            "col" -> c == clue.argInt
            "on" -> puzzle.obj[cell]?.key == clue.argStr
            "floor" -> puzzle.obj[cell] == null
            "next" -> neighbors(cell, puzzle.rows, puzzle.cols).any { nb ->
                puzzle.obj[nb]?.key == clue.argStr && puzzle.room[nb] == puzzle.room[cell]
            }
            else -> true
        }
    }

    fun clueState(clue: Clue, pos: List<Int?>, puzzle: PuzzleCase): ClueEval {
        val p = pos[clue.person]
        if (isUnary(clue.type)) {
            return if (p == null) ClueEval.UNKNOWN else if (cellOk(clue, p, puzzle)) ClueEval.TRUE else ClueEval.FALSE
        }
        val allPlaced = pos.all { it != null }
        if (clue.type == "with") {
            val q = pos[clue.argInt]
            if (p == null || q == null) return ClueEval.UNKNOWN
            return if (puzzle.room[p] == puzzle.room[q]) ClueEval.TRUE else ClueEval.FALSE
        }
        if (p == null) return ClueEval.UNKNOWN
        val pRoom = puzzle.room[p]
        val countInRoom = pos.count { it != null && puzzle.room[it] == pRoom }
        val need = if (clue.type == "alone") 1 else 2
        if (countInRoom > need) return ClueEval.FALSE
        return if (allPlaced) {
            if (countInRoom == need) ClueEval.TRUE else ClueEval.FALSE
        } else {
            ClueEval.UNKNOWN
        }
    }

    fun clueText(clue: Clue, puzzle: PuzzleCase): String {
        return when (clue.type) {
            "room" -> "was in the ${puzzle.roomNames[clue.argInt]}."
            "notroom" -> "was not in the ${puzzle.roomNames[clue.argInt]}."
            "row" -> when (clue.argInt) {
                0 -> "was in the top row."
                puzzle.rows - 1 -> "was in the bottom row."
                else -> "was in row ${clue.argInt + 1}."
            }
            "col" -> "was in column ${COL_LETTERS[clue.argInt]}."
            "on" -> if (clue.argStr == "chair") "was sitting in a chair." else "was lying on a bed."
            "floor" -> "was standing, not on any furniture."
            "next" -> {
                val objName = when (clue.argStr) {
                    "chair" -> "a chair"
                    "bed" -> "a bed"
                    "table" -> "a table"
                    "plant" -> "a plant"
                    "shelf" -> "a bookshelf"
                    else -> clue.argStr
                }
                "was beside $objName."
            }
            "alone" -> "was alone in a room."
            "with" -> "was in the same room as ${puzzle.people[clue.argInt]}."
            "victim" -> "was alone with the murderer."
            else -> ""
        }
    }

    fun clashes(pos: List<Int?>, cols: Int): Set<Int> {
        val bad = HashSet<Int>()
        for (p in pos.indices) {
            val a = pos[p] ?: continue
            for (q in p + 1 until pos.size) {
                val b = pos[q] ?: continue
                if (a / cols == b / cols || a % cols == b % cols) {
                    bad.add(p)
                    bad.add(q)
                }
            }
        }
        return bad
    }

    fun candidates(puzzle: PuzzleCase, clues: List<Clue> = puzzle.clues): List<List<Int>> {
        val total = puzzle.rows * puzzle.cols
        return List(puzzle.peopleCount) { p ->
            val mine = clues.filter { it.person == p && isUnary(it.type) }
            val list = ArrayList<Int>()
            for (cell in 0 until total) {
                if (puzzle.room[cell] < 0 || puzzle.obj[cell]?.blocks == true) continue
                if (mine.all { cellOk(it, cell, puzzle) }) list.add(cell)
            }
            list
        }
    }

    data class SolveResult(val count: Int, val first: IntArray?, val cand: List<List<Int>>)

    fun solve(
        puzzle: PuzzleCase,
        clues: List<Clue> = puzzle.clues,
        cap: Int = 2,
        given: List<List<Int>>? = null
    ): SolveResult {
        val cols = puzzle.cols
        val m = puzzle.peopleCount
        val cand = given ?: candidates(puzzle, clues)
        val rel = clues.filter { !isUnary(it.type) }
        val order = (0 until m).sortedBy { cand[it].size }
        val pos = MutableList<Int?>(m) { null }
        var count = 0
        var first: IntArray? = null
        val withs = rel.filter { it.type == "with" }

        fun rec(k: Int, rowM: Int, colM: Int) {
            if (count >= cap) return
            if (k == m) {
                if (rel.all { clueState(it, pos, puzzle) == ClueEval.TRUE }) {
                    count++
                    if (first == null) first = IntArray(m) { pos[it]!! }
                }
                return
            }
            val p = order[k]
            for (cell in cand[p]) {
                val r = cell / cols
                val c = cell % cols
                if (((rowM ushr r) and 1) != 0 || ((colM ushr c) and 1) != 0) continue
                pos[p] = cell
                var bad = false
                for (w in withs) {
                    if (clueState(w, pos, puzzle) == ClueEval.FALSE) {
                        bad = true
                        break
                    }
                }
                if (!bad) {
                    rec(k + 1, rowM or (1 shl r), colM or (1 shl c))
                }
                pos[p] = null
                if (count >= cap) return
            }
        }

        rec(0, 0, 0)
        return SolveResult(count, first, cand)
    }

    /**
     * Produces a logical nudge (Hint) without auto-placing a suspect:
     * flags a misplaced suspect if one exists, or highlights the next logical
     * suspect and shows impossible cells that can be ruled out.
     */
    fun nextClueHint(puzzle: PuzzleCase, currentPos: List<Int?>, currentMarks: Set<Int>): ClueHint? {
        val m = puzzle.peopleCount
        // 1. Warn if any placed suspect is currently in the wrong square
        for (p in 0 until m) {
            val placed = currentPos[p]
            if (placed != null && placed != puzzle.solution[p]) {
                val sq = squareLabel(placed, puzzle.cols)
                return ClueHint(
                    personIndex = p,
                    message = "Check ${puzzle.people[p]} at $sq — that square doesn't fit all clues together.",
                    highlightCells = listOf(placed)
                )
            }
        }

        // 2. Find an explanation step that narrows or places an unplaced suspect
        for (step in puzzle.steps) {
            if (step.focusPerson >= 0 && currentPos[step.focusPerson] == null) {
                val p = step.focusPerson
                val unplacedMarks = step.ruledOutCells.filter { it !in currentMarks && !currentPos.contains(it) }
                if (unplacedMarks.isNotEmpty()) {
                    return ClueHint(
                        personIndex = p,
                        message = "Focus on ${puzzle.people[p]}: ${step.title} rules out ${unplacedMarks.joinToString(", ") { squareLabel(it, puzzle.cols) }}.",
                        crossOutCells = unplacedMarks
                    )
                }
                if (step.placedCell >= 0) {
                    val rowColHint = puzzle.clues.filter { it.person == p && it.type != "victim" }
                        .joinToString(" ") { "${puzzle.people[p]} ${clueText(it, puzzle)}" }
                    val validRow = (step.placedCell / puzzle.cols) + 1
                    return ClueHint(
                        personIndex = p,
                        message = "Focus on ${puzzle.people[p]} (row $validRow): $rowColHint".trim(),
                        highlightCells = listOf(step.placedCell)
                    )
                }
            }
        }

        val unplaced = (0 until m).firstOrNull { currentPos[it] == null } ?: return null
        val target = puzzle.solution[unplaced]
        val roomName = puzzle.roomNames[puzzle.room[target]]
        return ClueHint(
            personIndex = unplaced,
            message = "Look closely at ${puzzle.people[unplaced]} — check squares inside the $roomName."
        )
    }

    /**
     * Produces the exact placement for the "Place a Person" power-up.
     * Prioritizes fixing a misplaced suspect, or places the next logical unplaced suspect.
     */
    fun nextLogicalHint(puzzle: PuzzleCase, currentPos: List<Int?>): HintSuggestion? {
        val m = puzzle.peopleCount
        // 1. Check if any currently placed suspect is in the wrong square
        for (p in 0 until m) {
            val placed = currentPos[p]
            if (placed != null && placed != puzzle.solution[p]) {
                val correct = puzzle.solution[p]
                val sqCorrect = squareLabel(correct, puzzle.cols)
                val roomCorrect = puzzle.roomNames[puzzle.room[correct]]
                return HintSuggestion(
                    personIndex = p,
                    targetCell = correct,
                    reason = "${puzzle.people[p]} doesn't fit at ${squareLabel(placed, puzzle.cols)} — they belong at $sqCorrect in the $roomCorrect.",
                    wasMisplacedFix = true
                )
            }
        }

        // 2. Find the next suspect from the precomputed logical walkthrough order
        for (step in puzzle.steps) {
            if (step.placedCell >= 0 && step.focusPerson >= 0) {
                val p = step.focusPerson
                if (currentPos[p] == null) {
                    return HintSuggestion(
                        personIndex = p,
                        targetCell = puzzle.solution[p],
                        reason = step.text,
                        wasMisplacedFix = false
                    )
                }
            }
        }

        // 3. Fallback: pick any remaining unplaced suspect
        val unplaced = (0 until m).firstOrNull { currentPos[it] == null } ?: return null
        val target = puzzle.solution[unplaced]
        val roomName = puzzle.roomNames[puzzle.room[target]]
        return HintSuggestion(
            personIndex = unplaced,
            targetCell = target,
            reason = "${puzzle.people[unplaced]} belongs at ${squareLabel(target, puzzle.cols)} in the $roomName.",
            wasMisplacedFix = false
        )
    }

    fun makeAvatars(puzzle: PuzzleCase): List<AvatarStyle> {
        val caseRng = rng(hash("avatars:${puzzle.id}:${puzzle.seed}"))
        val bgIndices = AVATAR_BGS.indices.toMutableList()
        for (i in bgIndices.lastIndex downTo 1) {
            val j = floor(caseRng() * (i + 1)).toInt()
            val tmp = bgIndices[i]
            bgIndices[i] = bgIndices[j]
            bgIndices[j] = tmp
        }

        return puzzle.people.mapIndexed { idx, name ->
            val r = rng(hash("avatar:$name:${puzzle.seed}:$idx"))
            fun pick(arr: LongArray): Long = arr[floor(r() * arr.size).toInt().coerceIn(0, arr.size - 1)]
            val skin = pick(SKIN_COLORS)
            val hair = pick(HAIR_COLORS)
            val shirt = pick(SHIRT_COLORS)
            val accent = pick(ACCENT_COLORS)
            val hairStyle = floor(r() * 12).toInt().coerceIn(0, 11)
            val outfitStyle = floor(r() * 5).toInt().coerceIn(0, 4)

            val eyeRoll = r()
            val eyewear = when {
                eyeRoll < 0.56 -> 0 // None
                eyeRoll < 0.72 -> 1 // Round glasses
                eyeRoll < 0.85 -> 2 // Square glasses
                eyeRoll < 0.94 -> 3 // Sunglasses
                else -> 4           // Monocle
            }

            // Long/bun/bob/space-bun styles avoid beards most of the time; others get beard/mustache/goatee
            val longHair = hairStyle in setOf(2, 3, 6, 8)
            val facialRoll = r()
            val facialHair = if (longHair || facialRoll < 0.65) {
                0
            } else {
                when {
                    facialRoll < 0.78 -> 1 // Full beard
                    facialRoll < 0.90 -> 2 // Mustache
                    else -> 3              // Goatee
                }
            }

            val hatRoll = r()
            val hatStyle = when {
                hatRoll < 0.64 -> 0 // None
                hatRoll < 0.74 -> 1 // Detective Fedora
                hatRoll < 0.83 -> 2 // Beret
                hatRoll < 0.92 -> 3 // Beanie
                else -> 4           // Headband
            }

            val expression = floor(r() * 4).toInt().coerceIn(0, 3)
            val detailRoll = r()
            val detail = when {
                detailRoll < 0.55 -> 0 // None
                detailRoll < 0.72 -> 1 // Rosy cheeks
                detailRoll < 0.86 -> 2 // Freckles
                else -> 3              // Earrings
            }

            AvatarStyle(
                bgHex = AVATAR_BGS[bgIndices[idx % bgIndices.size]],
                skinHex = skin,
                hairHex = hair,
                shirtHex = shirt,
                accentHex = accent,
                hairStyle = hairStyle,
                outfitStyle = outfitStyle,
                eyewear = eyewear,
                facialHair = facialHair,
                hatStyle = hatStyle,
                expression = expression,
                detail = detail
            )
        }
    }
}
