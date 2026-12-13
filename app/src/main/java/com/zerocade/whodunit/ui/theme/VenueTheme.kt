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

        // Clean, flat semi-dark slate backgrounds with distinct per-case hue
        val (baseSlate, accent) = when (motif) {
            VenueMotif.MANOR_ARCH -> Color(0xFF201D2D) to Color(0xFFA78BFA)
            VenueMotif.RAIL_LINES -> Color(0xFF241F1C) to Color(0xFFF59E0B)
            VenueMotif.NAUTICAL_SONAR -> Color(0xFF19242E) to Color(0xFF38BDF8)
            VenueMotif.THEATER_SPOTLIGHT -> Color(0xFF281C23) to Color(0xFFFB7185)
            VenueMotif.BOTANICAL_RINGS -> Color(0xFF1A2521) to Color(0xFF34D399)
            VenueMotif.CELESTIAL_DOME -> Color(0xFF1C2030) to Color(0xFF818CF8)
            VenueMotif.GALLERY_FRAMES -> Color(0xFF1E222B) to Color(0xFFC084FC)
            VenueMotif.ALPINE_CHEVRONS -> Color(0xFF24201E) to Color(0xFFFB923C)
        }

        val secondarySlates = listOf(
            Color(0xFF27211C),
            Color(0xFF19262B),
            Color(0xFF251E2E),
            Color(0xFF1D2720),
            Color(0xFF291E22)
        )
        val partner = secondarySlates[(rand() * secondarySlates.size).toInt().coerceIn(0, secondarySlates.lastIndex)]
        val flatBg = lerp(baseSlate, partner, tintStrength * 0.55f)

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
