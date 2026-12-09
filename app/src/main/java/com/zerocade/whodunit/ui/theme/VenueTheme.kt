package com.zerocade.whodunit.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.engine.WhodunitEngine

enum class VenueMotif {
    MANOR_ARCH,
    RAIL_LINES,
    NAUTICAL_SONAR,
    THEATER_SPOTLIGHT,
    BOTANICAL_RINGS,
    CELESTIAL_DOME,
    GALLERY_FRAMES,
    ALPINE_CHEVRONS
}

data class VenueTheme(
    val bgTop: Color,
    val accent: Color,
    val motif: VenueMotif,
    val roomPalette: List<Color>
)

object VenueThemeResolver {

    fun resolve(puzzle: PuzzleCase): VenueTheme {
        val v = puzzle.venue.lowercase()
        val rand = WhodunitEngine.rng(WhodunitEngine.hash("${puzzle.venue}:${puzzle.seed}"))
        val tintStrength = (0.18f + rand() * 0.65).toFloat()

        val motif = when {
            listOf("express", "flyer", "zephyr", "orient", "car ").any { it in v } -> VenueMotif.RAIL_LINES
            listOf("lighthouse", "beacon", "stormwatch", "gullcrest", "blackreef", "marigold", "albatross", "poseidon", "sea lark", "solstice", "nautilus", "deepwatch", "bathysphere", "trench", "pelagic", "yacht", "catamaran", "cruiser", "marina").any { it in v } -> VenueMotif.NAUTICAL_SONAR
            listOf("theater", "opera", "playhouse", "stage", "hippodrome", "casino", "dice", "mirage", "flush", "club").any { it in v } -> VenueMotif.THEATER_SPOTLIGHT
            listOf("gardens", "kew", "conservatory", "orchid", "fernwood", "vineyard", "château", "oakbarrel", "bramble wine", "vintner").any { it in v } -> VenueMotif.BOTANICAL_RINGS
            listOf("observatory", "cinder", "starfall", "zenith", "aether", "clock", "chronos", "pendulum", "spire", "ben").any { it in v } -> VenueMotif.CELESTIAL_DOME
            listOf("gallery", "pavilion", "museum", "kestrel", "cromwell", "books", "arcade", "folio", "bindery", "vellum").any { it in v } -> VenueMotif.GALLERY_FRAMES
            listOf("chalet", "lodge", "frostpeak", "timberline", "glacier", "hotel", "meridian", "astoria", "belvedere", "crown", "tea", "jade", "lantern", "willow", "bamboo").any { it in v } -> VenueMotif.ALPINE_CHEVRONS
            else -> VenueMotif.MANOR_ARCH
        }

        // Clean, flat pastel paper backgrounds (no dark gradients) with distinct per-case tint
        val (basePaper, accent) = when (motif) {
            VenueMotif.MANOR_ARCH -> Color(0xFFF6F1FA) to Color(0xFF7C3AED)
            VenueMotif.RAIL_LINES -> Color(0xFFFAF4EB) to Color(0xFFD97706)
            VenueMotif.NAUTICAL_SONAR -> Color(0xFFEEF6FB) to Color(0xFF0284C7)
            VenueMotif.THEATER_SPOTLIGHT -> Color(0xFFFDF0F3) to Color(0xFFE11D48)
            VenueMotif.BOTANICAL_RINGS -> Color(0xFFEEF8F2) to Color(0xFF16A34A)
            VenueMotif.CELESTIAL_DOME -> Color(0xFFF0F2FC) to Color(0xFF4F46E5)
            VenueMotif.GALLERY_FRAMES -> Color(0xFFF3F4F8) to Color(0xFF9333EA)
            VenueMotif.ALPINE_CHEVRONS -> Color(0xFFFCF4EC) to Color(0xFFEA580C)
        }

        val secondaryPastels = listOf(
            Color(0xFFFDF6EA),
            Color(0xFFEFF8FA),
            Color(0xFFF7F0FC),
            Color(0xFFF2F9EF),
            Color(0xFFFDF0F0)
        )
        val partner = secondaryPastels[(rand() * secondaryPastels.size).toInt().coerceIn(0, secondaryPastels.lastIndex)]
        val flatBg = lerp(basePaper, partner, tintStrength * 0.45f)

        val roomPalette = WhodunitColors.RoomPalette.map { col ->
            lerp(col, accent, (0.04f + rand() * 0.08).toFloat())
        }

        return VenueTheme(
            bgTop = flatBg,
            accent = accent,
            motif = motif,
            roomPalette = roomPalette
        )
    }
}

@Composable
fun VenueBackdrop(
    puzzle: PuzzleCase,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val theme = remember(puzzle.id, puzzle.venue) { VenueThemeResolver.resolve(puzzle) }

    Box(modifier = modifier.background(theme.bgTop)) {
        content()
    }
}
