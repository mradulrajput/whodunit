package com.zerocade.whodunit.engine

enum class DifficultyTier(val label: String) {
    CASUAL("Casual"),
    STANDARD("Standard"),
    TRICKY("Tricky"),
    MASTER("Master");

    companion object {
        fun fromString(value: String): DifficultyTier = when (value.lowercase()) {
            "casual" -> CASUAL
            "tricky" -> TRICKY
            "master" -> MASTER
            else -> STANDARD
        }
    }
}

enum class FurnitureType(val key: String, val label: String, val blocks: Boolean) {
    CHAIR("chair", "Chair", false),
    BED("bed", "Bed", false),
    TABLE("table", "Table", true),
    PLANT("plant", "Plant", true),
    SHELF("shelf", "Bookshelf", true);

    companion object {
        fun fromKey(key: String): FurnitureType? = entries.firstOrNull { it.key == key }
    }
}

enum class BedPart { HEAD, FOOT }
enum class BedDir { H, V }

data class BedCell(val part: BedPart, val dir: BedDir)

data class Clue(
    val person: Int,
    val type: String,
    val argInt: Int = 0,
    val argStr: String = ""
)

enum class ClueEval { TRUE, FALSE, UNKNOWN }

data class ExplanationStep(
    val title: String,
    val text: String,
    val focusPerson: Int,
    val placedCell: Int,
    val ruledOutCells: List<Int>,
    val posSnapshot: List<Int>
)

data class AvatarStyle(
    val bgHex: Long,
    val skinHex: Long,
    val hairHex: Long,
    val shirtHex: Long,
    val accentHex: Long,
    val hairStyle: Int,
    val outfitStyle: Int,
    val eyewear: Int,
    val facialHair: Int,
    val hatStyle: Int,
    val expression: Int,
    val detail: Int
)

data class PuzzleCase(
    val id: Int,
    val seed: Long,
    val venue: String,
    val rows: Int,
    val cols: Int,
    val irregular: Boolean,
    val tier: DifficultyTier,
    val score: Double,
    val roomNames: List<String>,
    val room: IntArray,
    val obj: List<FurnitureType?>,
    val bed: Map<Int, BedCell>,
    val people: List<String>,
    val victim: Int,
    val murderer: Int,
    val solution: IntArray,
    val clues: List<Clue>,
    val steps: List<ExplanationStep>
) {
    val peopleCount: Int get() = people.size

    val layoutRuleLabel: String
        get() = when {
            rows == cols -> "$peopleCount suspects · 1 per row & col"
            rows > cols -> {
                val empty = rows - cols
                "$peopleCount suspects · $empty empty ${if (empty == 1) "row" else "rows"}"
            }
            else -> {
                val empty = cols - rows
                "$peopleCount suspects · $empty empty ${if (empty == 1) "col" else "cols"}"
            }
        }

    val shapeTag: String
        get() = when {
            rows == cols -> "1/Row & Col"
            rows > cols -> "Empty Rows"
            else -> "Empty Cols"
        }
}

data class HintSuggestion(
    val personIndex: Int,
    val targetCell: Int,
    val reason: String,
    val wasMisplacedFix: Boolean
)

data class ClueHint(
    val personIndex: Int,
    val message: String,
    val highlightCells: List<Int> = emptyList(),
    val crossOutCells: List<Int> = emptyList()
)
