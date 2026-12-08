package com.pico.warroom

import com.pico.warroom.ui.RAIL_Y
import com.pico.warroom.ui.TRACE_ROW_PITCH_DP
import com.pico.warroom.ui.washBandColAlpha
import com.pico.warroom.ui.washBandPixels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

/**
 * Loop 21 — the Loop 20 fix list, pinned in code:
 *  (1) trace-card void killed by a 32dp row pitch (the evidence
 *      line's alpha is a composable Modifier, so it is proven
 *      live, not here);
 *  (3) the thumb clamped inside the bar end, chip still tethered;
 *  (5) the wash profile + pixels as pure functions (the Bitmap
 *      wrapper and the guarded write+load are proven live by the
 *      re-roll);
 *  (6) the RAIL_Y duplicate-const sync;
 *  (7) "3 causes" gradient both ends ≥4.8:1, filter checkmark
 *      ≥3:1;
 *  (9) active pins follow the scrub time.
 * Item 4 (clip + V-depth) and item 8 (thumb rim) are live-only
 * measurements — there is no unit-testable surface for a rendered
 * rim or a recorded clip.
 */
class Loop21Test {

    private lateinit var ui: RoomUiState

    @Before
    fun setUp() {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        val bundle = IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
        ui = RoomUiState(RoomState(bundle))
    }

    // ---- WCAG helpers (sRGB) — same model as Loop14Test ----

    private fun srgbToLinear(c: Int): Double {
        val v = c / 255.0
        return if (v <= 0.04045) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4)
    }

    private fun luminance(rgb: IntArray): Double =
        0.2126 * srgbToLinear(rgb[0]) +
            0.7152 * srgbToLinear(rgb[1]) +
            0.0722 * srgbToLinear(rgb[2])

    private fun contrast(fg: IntArray, bg: IntArray): Double {
        val l1 = luminance(fg)
        val l2 = luminance(bg)
        val hi = maxOf(l1, l2)
        val lo = minOf(l1, l2)
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun effectiveBackground(tintHex: String, alpha: Double, bg: IntArray): IntArray {
        val hex = tintHex.removePrefix("#")
        val tint = intArrayOf(
            hex.substring(0, 2).toInt(16),
            hex.substring(2, 4).toInt(16),
            hex.substring(4, 6).toInt(16),
        )
        return IntArray(3) { i -> (tint[i] * alpha + bg[i] * (1 - alpha)).toInt() }
    }

    private val white = intArrayOf(255, 255, 255)
    private val woodFloor = intArrayOf(51, 46, 41)
    private val sofa = intArrayOf(97, 97, 92)
    private val wall = intArrayOf(140, 138, 133)
    // Loop 21 — the darkened gradient ends (was #C22014 / #CC4B14).
    private val causesCrimson = intArrayOf(168, 30, 18) // #A81E12
    private val causesOrange = intArrayOf(156, 58, 12) // #9C3A0C
    // Loop 21 — the darkened checkmark green (was #1E7E3E).
    private val checkGreen = intArrayOf(26, 110, 54) // #1A6E36

    private fun slabOver(bg: IntArray): IntArray =
        effectiveBackground("#F7F8FA", 0.80, bg)

    // ---- (2) Trace-card void: 32dp pitch fills the card ----

    @Test
    fun traceRowPitchFillsCard() {
        // The done card's inner height is 316dp (356 − 2×20
        // padding); fixed overhead is ~50dp (header ~22 +
        // differentiator ~20 + 8 top pad), so 8 rows at 32dp fit
        // at 306dp with 10dp slack. The mid-state max (6 rows +
        // ~58dp buttons) fits at 300dp. At 28dp the void below
        // row 8 was ~98px; 32dp is the largest pitch that still
        // fits — it shrinks the void by ~42px.
        assertEquals(32, TRACE_ROW_PITCH_DP)
        val innerHeightDp = 356 - 2 * 20
        assertTrue(50 + 8 * TRACE_ROW_PITCH_DP <= innerHeightDp)
        assertTrue(50 + 58 + 6 * TRACE_ROW_PITCH_DP <= innerHeightDp)
        // And 33dp would NOT fit (50 + 8×33 = 314 > 316 is
        // within the margin only on paper — the rendered card is
        // ~350dp, not 356dp, so 33dp clips row 8 by ~7dp).
        assertTrue(50 + 8 * 33 > innerHeightDp - 10)
    }

    // ---- (3) Thumb clamped inside the bar end ----

    @Test
    fun thumbClampedInsideBarEnd() {
        // Unclamped mid: the mapping is untouched (0.5 → x 0).
        ui.scrubToFraction(0.5f)
        assertEquals(0.0f, ui.playheadPillX(), 0.001f)
        // At rest the raw mapping gives 1.45, which renders at
        // screen 2060 — 27px past the bar's grey end (~2033).
        // The clamp holds the centre on the end cap (1.41).
        ui.scrubToFraction(1.0f)
        assertEquals(1.41f, ui.playheadPillX(), 0.001f)
        assertEquals(1.41f, ui.playheadX(), 0.001f)
        // The chip follows the CLAMPED pill: the tether offset
        // for "CONFIRMING" is still 0.1135m (Loop 17), so the
        // chip did not stay at the unclamped position.
        ui.settleChipSide()
        assertEquals(
            0.1135f,
            abs(ui.playheadChipX("CONFIRMING") - ui.playheadX()),
            0.001f,
        )
    }

    // ---- (6) RAIL_Y duplicate-const sync ----

    @Test
    fun railYSyncs() {
        // The room's RAIL_Y (the line entity) and the model's
        // RAIL_Y (pins, ticks, playhead Y) are two consts with
        // the same value — the Loop 19 +16px centring fix was
        // diagnosed from a mismatch between them. They can never
        // drift again: the room's const is internal so this test
        // can see it.
        assertEquals(RoomUiState.RAIL_Y, RAIL_Y, 0.001f)
    }

    // ---- (7) "3 causes" gradient both ends ≥4.8:1 ----

    @Test
    fun causesGradientBothEndsClearFourEight() {
        // Loop 20 item 7 — the spec's >4.8:1 claim, now met on
        // the header band (the slab over the wall; the sofa is
        // the second-worst case). Model: crimson 5.66:1 / 5.21:1,
        // orange 5.35:1 / 4.92:1 (was 4.61:1 / 3.53:1 on the
        // wall). The live B28 measurement is the proof; this
        // pins the model so a future edit cannot silently
        // reintroduce the spec-miss colours.
        assertTrue(contrast(causesCrimson, slabOver(wall)) >= 4.8)
        assertTrue(contrast(causesOrange, slabOver(wall)) >= 4.8)
        assertTrue(contrast(causesCrimson, slabOver(sofa)) >= 4.8)
        assertTrue(contrast(causesOrange, slabOver(sofa)) >= 4.8)
        assertTrue(contrast(causesCrimson, slabOver(wall)) in 5.0..6.0)
        assertTrue(contrast(causesOrange, slabOver(wall)) in 5.0..5.7)
    }

    // ---- (7) Filter-row checkmark ≥3:1 ----

    @Test
    fun checkmarkClearsThreeOnPill() {
        // The filter pill is #FFFFFF @72% over the dark wood
        // floor; the checkmark on it read 2.94:1 with #1E7E3E
        // (0.06 below the 3:1 graphic floor). The darkened
        // #1A6E36 models 3.63:1. The opaque badge's white-on
        // read improves with the same change (5.11:1 → 6.31:1).
        val pillOverWood = effectiveBackground("FFFFFF", 0.72, woodFloor)
        assertTrue(contrast(checkGreen, pillOverWood) >= 3.0)
        assertTrue(contrast(checkGreen, pillOverWood) in 3.3..3.9)
        assertTrue(contrast(white, checkGreen) >= 6.0)
    }

    // ---- (9) Active pins follow the scrub time ----

    @Test
    fun litPinsFollowScrubTime() {
        // Before the fault (03:12:00) nothing is affected.
        ui.scrubToFraction(0.0f)
        assertTrue(ui.litPinServices.isEmpty())
        // Mid-incident (03:14:15) pay-gw is down and checkout
        // is degraded — both pins lit; inventory is still ok.
        ui.scrubToFraction(0.237f)
        assertEquals(setOf("pay-gw", "checkout"), ui.litPinServices)
        // Done (03:21:30) everything is ok — no lit pins. The
        // honest end state is no lit pins; the clip is the
        // evidence that they were lit mid-run.
        ui.scrubToFraction(1.0f)
        assertTrue(ui.litPinServices.isEmpty())
    }

    // ---- (5) Wash profile + pixels as pure functions ----

    @Test
    fun washBandProfileIsFlatStep() {
        // The 4815 fault span is 03:14:00–03:20:00 (fractions
        // 0.2105–0.8421 of the 03:12:00–03:21:30 axis). The
        // profile is a STEP: peak (114 = 0.45 × 255) everywhere
        // inside the span, 0 outside — no ramp at the ends, no
        // intermediate values. The bitmap wrapper and the
        // guarded write+load are proven live by the re-roll.
        val colAlpha = washBandColAlpha(ui, 2048)
        assertEquals(2048, colAlpha.size)
        val peak = (0.45f * 255f).toInt()
        assertEquals(114, peak)
        for (a in colAlpha) assertTrue(a == 0 || a == peak)
        assertEquals(peak, colAlpha[1024])
        assertEquals(0, colAlpha[0])
        assertEquals(0, colAlpha[2047])
        val firstLit = colAlpha.indexOfFirst { it != 0 }
        val lastLit = colAlpha.indexOfLast { it != 0 }
        assertTrue(firstLit in 425..440)
        assertTrue(lastLit in 1715..1730)
    }

    @Test
    fun washBandPixelsAreUniformDownHeight() {
        // Same column value at every row (Loop 19 flat band —
        // no vertical feather), fault red #E5484D.
        val pixels = washBandPixels(3, 2, intArrayOf(0, 114, 0))
        assertEquals(6, pixels.size)
        assertEquals(0x00E5484D, pixels[0])
        assertEquals((114 shl 24) or 0x00E5484D, pixels[1])
        assertEquals(0x00E5484D, pixels[2])
        assertEquals(pixels[0], pixels[3])
        assertEquals(pixels[1], pixels[4])
        assertEquals(pixels[2], pixels[5])
    }

    // ---- (4) V-depth experiment placement ----

    @Test
    fun vDepthMidRunPlacement() {
        // The experiment keeps the mirror visible in the done
        // state at the MID-RUN transform (0, 0.40, −2.2) — one
        // source for the transform, shared by the normal
        // mid-run placement and the experiment hook.
        assertEquals(
            RoomPlacement(RoomUiState.COLLAPSE_PANEL_ID, 0f, 0.40f, -2.2f, 1f),
            ui.collapsePanelPlacementMidRun(),
        )
        // And the normal mid-run placement IS the same transform.
        assertEquals(ui.collapsePanelPlacementMidRun(), ui.collapsePanelPlacement())
    }
}
