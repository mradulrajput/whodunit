package com.zerocade.whodunit.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.zerocade.whodunit.engine.PuzzleCase
import com.zerocade.whodunit.engine.WhodunitEngine
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val bgMid: Color,
    val bgBottom: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val glowXFraction: Float,
    val glowYFraction: Float,
    val motif: VenueMotif,
    val roomPalette: List<Color>
)

object VenueThemeResolver {

    fun resolve(puzzle: PuzzleCase): VenueTheme {
        val v = puzzle.venue.lowercase()
        val rand = WhodunitEngine.rng(WhodunitEngine.hash("${puzzle.venue}:${puzzle.seed}"))
        val jitter1 = (rand() * 0.28).toFloat()
        val jitter2 = (rand() * 0.25).toFloat()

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

        val base = when (motif) {
            VenueMotif.MANOR_ARCH -> Triple(Color(0xFF140D1F), Color(0xFF0D0B14), Color(0xFF1A0F18)) to (Color(0xFFA855F7) to Color(0xFFF26D66))
            VenueMotif.RAIL_LINES -> Triple(Color(0xFF1A120E), Color(0xFF0E0D12), Color(0xFF131622)) to (Color(0xFFF59E0B) to Color(0xFF60A5FA))
            VenueMotif.NAUTICAL_SONAR -> Triple(Color(0xFF081822), Color(0xFF090F17), Color(0xFF0B1C20)) to (Color(0xFF2DD4BF) to Color(0xFF38BDF8))
            VenueMotif.THEATER_SPOTLIGHT -> Triple(Color(0xFF210C15), Color(0xFF0F0B12), Color(0xFF1B1022)) to (Color(0xFFF43F5E) to Color(0xFFFBBF24))
            VenueMotif.BOTANICAL_RINGS -> Triple(Color(0xFF0B1C14), Color(0xFF0A100E), Color(0xFF141B10)) to (Color(0xFF34D399) to Color(0xFFA3E635))
            VenueMotif.CELESTIAL_DOME -> Triple(Color(0xFF0D1026), Color(0xFF0A0B14), Color(0xFF141028)) to (Color(0xFF818CF8) to Color(0xFF38BDF8))
            VenueMotif.GALLERY_FRAMES -> Triple(Color(0xFF11141C), Color(0xFF0B0C11), Color(0xFF19131F)) to (Color(0xFFC084FC) to Color(0xFFF472B6))
            VenueMotif.ALPINE_CHEVRONS -> Triple(Color(0xFF181210), Color(0xFF0D0C10), Color(0xFF10181C)) to (Color(0xFFFB923C) to Color(0xFF2DD4BF))
        }

        val (stops, glows) = base
        val mixAccent = lerp(glows.first, glows.second, rand().toFloat())
        val bgTop = lerp(stops.first, mixAccent, 0.06f + jitter1 * 0.55f)
        val bgMid = lerp(stops.second, glows.second, 0.03f + jitter2 * 0.35f)
        val bgBot = lerp(stops.third, lerp(glows.second, glows.first, rand().toFloat()), 0.06f + jitter2 * 0.55f)

        // Subtle per-case floor tint shift while keeping rooms bright and distinct
        val roomPalette = WhodunitColors.RoomPalette.mapIndexed { idx, col ->
            val targetTint = if (idx % 2 == 0) glows.first else glows.second
            lerp(col, targetTint, 0.06f + (rand() * 0.09).toFloat())
        }

        return VenueTheme(
            bgTop = bgTop,
            bgMid = bgMid,
            bgBottom = bgBot,
            glowPrimary = glows.first,
            glowSecondary = glows.second,
            glowXFraction = 0.15f + (rand() * 0.70).toFloat(),
            glowYFraction = 0.08f + (rand() * 0.25).toFloat(),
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

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(theme.bgTop, theme.bgMid, theme.bgBottom)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Ambient radial glows shifted per case
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.glowPrimary.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(w * theme.glowXFraction, h * theme.glowYFraction),
                    radius = w * 0.75f
                ),
                center = Offset(w * theme.glowXFraction, h * theme.glowYFraction),
                radius = w * 0.75f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.glowSecondary.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * (1f - theme.glowXFraction), h * 0.82f),
                    radius = w * 0.65f
                ),
                center = Offset(w * (1f - theme.glowXFraction), h * 0.82f),
                radius = w * 0.65f
            )

            // Subtle architectural / location motif watermark
            val lineCol = theme.glowPrimary.copy(alpha = 0.07f)
            val stroke = Stroke(width = 2f)
            when (theme.motif) {
                VenueMotif.NAUTICAL_SONAR -> {
                    val c = Offset(w * 0.85f, h * 0.18f)
                    for (r in 1..5) {
                        drawCircle(lineCol, radius = w * 0.16f * r, center = c, style = stroke)
                    }
                }
                VenueMotif.CELESTIAL_DOME -> {
                    val c = Offset(w * 0.5f, h * 0.14f)
                    for (r in 1..4) {
                        drawCircle(lineCol, radius = w * 0.18f * r, center = c, style = stroke)
                    }
                    for (a in 0 until 8) {
                        val rad = a * (PI / 4.0)
                        drawLine(
                            lineCol,
                            c,
                            Offset(c.x + (cos(rad) * w * 0.7f).toFloat(), c.y + (sin(rad) * w * 0.7f).toFloat()),
                            strokeWidth = 1.5f
                        )
                    }
                }
                VenueMotif.RAIL_LINES -> {
                    for (i in -2..6) {
                        val y0 = h * (0.12f * i)
                        drawLine(lineCol, Offset(0f, y0), Offset(w, y0 + w * 0.35f), strokeWidth = 2f)
                    }
                }
                VenueMotif.THEATER_SPOTLIGHT -> {
                    drawArc(
                        brush = Brush.verticalGradient(listOf(theme.glowSecondary.copy(alpha = 0.08f), Color.Transparent)),
                        startAngle = 25f,
                        sweepAngle = 130f,
                        useCenter = true,
                        topLeft = Offset(-w * 0.25f, -h * 0.1f),
                        size = Size(w * 1.5f, h * 0.85f)
                    )
                }
                VenueMotif.BOTANICAL_RINGS -> {
                    for (i in 0..3) {
                        drawOval(
                            lineCol,
                            topLeft = Offset(w * (0.15f * i - 0.1f), h * (0.08f + 0.18f * i)),
                            size = Size(w * 0.7f, w * 0.45f),
                            style = stroke
                        )
                    }
                }
                VenueMotif.GALLERY_FRAMES -> {
                    val pad = w * 0.08f
                    drawRect(lineCol, Offset(pad, h * 0.08f), Size(w - pad * 2, h * 0.28f), style = stroke)
                    drawRect(lineCol, Offset(pad * 1.8f, h * 0.11f), Size(w - pad * 3.6f, h * 0.22f), style = stroke)
                }
                VenueMotif.ALPINE_CHEVRONS -> {
                    for (i in 0..3) {
                        val y = h * (0.15f + i * 0.18f)
                        drawLine(lineCol, Offset(0f, y + w * 0.2f), Offset(w * 0.5f, y), strokeWidth = 2f)
                        drawLine(lineCol, Offset(w * 0.5f, y), Offset(w, y + w * 0.2f), strokeWidth = 2f)
                    }
                }
                VenueMotif.MANOR_ARCH -> {
                    for (i in 0..2) {
                        val inset = w * (0.12f + i * 0.10f)
                        drawArc(
                            color = lineCol,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(inset, h * 0.06f + i * 24f),
                            size = Size(w - inset * 2, w - inset * 2),
                            style = stroke
                        )
                    }
                }
            }
        }

        content()
    }
}
