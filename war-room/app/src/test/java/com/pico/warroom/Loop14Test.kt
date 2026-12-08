package com.pico.warroom

import com.pico.warroom.ui.CardLightHex
import com.pico.warroom.ui.GlassLightBarHex
import com.pico.warroom.ui.GlassLightChipHex
import com.pico.warroom.ui.SlabLightHex
import com.pico.warroom.ui.ringGaugeSweepDegrees
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Loop 14 — the light-glass build: histogram computed from the
 * bundle (never hardcoded), ring gauge, WCAG contrast of the built
 * glass over the measured emulator room, the Fault chip, and the
 * clock-coherence columns.
 *
 * Loop 15 — the contrast section is rewritten to the TWO-LAYER
 * model: the panel glass is now highly translucent (slab WHITE
 * @33%, hero #6B6B6B @40%, hist #555555 @42%, trace #2E2E2E
 * @55%), so a card's effective background is its tint over the
 * slab composite over the room — not its tint over the room
 * directly. Colour model: sRGB blend, then WCAG 2.x relative
 * luminance (the conservative model for white text — linear
 * blend gives the same verdicts, checked by hand). Room
 * backgrounds are the B22 live-frame medians
 * (~/workspace/pico-mac/b22-done.png, b22-mid.png): dark wood
 * floor (51,46,41) L 0.028, sofa (133,111,90) L 0.171, wall
 * above the panel (140,138,133) L 0.440. The wall is the
 * brightest patch behind the panel top (the headline band), so
 * it is the worst case for white text there; the sofa is the
 * worst case for the lower glass.
 *
 * Loop 16 — the contrast section is rewritten AGAIN to the
 * NEUTRAL model: the inner bento cards are all black @12%
 * ([GlassNeutralCardHex]) over the slab now — the Loop 15
 * hero/hist/trace tints are gone, so there is ONE card stack.
 * Room backgrounds are the measured emulator room per the Loop 16
 * brief: wall (140,138,133), sofa (97,97,92), wood floor
 * (51,46,41). Honest record (not a pass): white text on the
 * neutral cards reads only ~2.8:1 over the wall and ~3.8:1 over
 * the sofa — the trace card NO LONGER clears 4.5:1 anywhere
 * except over the dark wood floor (5.9:1). Nothing in the panel
 * claims 4.5:1 now; the text is carried by the shadow
 * (GlassTextShadow) + size, as the reference's own glass is.
 *
 * Loop 17 — the contrast section is rewritten AGAIN to the
 * DARK-ON-LIGHT model (Olly's revised spec, 30 Nov 23:18): the
 * Loop 16 white-on-neutral-glass strategy measured 1.12–1.35:1
 * live and is abandoned. The slab is #F7F8FA @80% and the cards
 * #FFFFFF @66%; ALL text is dark charcoal #1C1C1E (primary) or
 * #52525B (secondary). The model is the same two-layer sRGB
 * blend (tint over slab over room) and the same room
 * backgrounds (wall (140,138,133), sofa (97,97,92), wood
 * (51,46,41)). The verdicts FLIP: primary reads 14.8–15.6:1
 * on the cards (the spec's >10:1 CONFIRMED), secondary
 * 6.7–7.1:1 (the spec's >5.5:1 CONFIRMED). Two spec claims do
 * NOT reproduce and are recorded honestly, not claimed: the
 * "3 causes" gradient's orange end (#CC4B14) reads 3.54:1 on
 * the slab (the spec's >4.8:1 was computed from the crimson
 * end alone — both ends clear the 3:1 large-bold floor), and
 * the 92% pills read below their claimed values (badge
 * 4.54:1, LIVE 4.19:1) — so the badge and the • LIVE pill are
 * OPAQUE in the build (5.11:1 and 4.59:1), and the Fault pill
 * keeps its 92% only because it sits over dark wood (5.03:1).
 * The filter-row checkmark reads 2.94:1 (0.06 below the 3:1
 * graphic floor — the spec's 72% pill; carried by the
 * adjacent 9.79:1 name). The ring's amber tail reads 1.97:1
 * (a hue accent, not a contrast carrier; the coral head
 * clears 3:1).
 *
 * Loop 21 — the two spec-miss colours are DARKENED, not
 * recorded: the "3 causes" gradient #C22014 → #CC4B14 becomes
 * #A81E12 → #9C3A0C (both ends now clear the spec's >4.8:1
 * claim on the header band: 5.66:1 / 5.35:1 over the wall,
 * 5.21:1 / 4.92:1 over the sofa), and CheckGreen #1E7E3E
 * becomes #1A6E36 (the filter checkmark 2.94:1 → 3.63:1,
 * clearing the 3:1 floor; the opaque badge's white-on read
 * 5.11:1 → 6.31:1). The old values survive in the assertions
 * only where they pin a historical fact (the 92% badge read).
 */
class Loop14Test {

    private lateinit var ui: RoomUiState

    @Before
    fun setUp() {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        val bundle = IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
        ui = RoomUiState(RoomState(bundle))
    }

    // ---- WCAG helpers (sRGB) ----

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

    /** Tint (hex, opaque, with or without a leading '#') at [alpha] over a room background, blended in sRGB. */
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
    private val sofa = intArrayOf(97, 97, 92) // Loop 16 brief: measured emulator room
    private val wall = intArrayOf(140, 138, 133)
    private val coral = intArrayOf(255, 107, 74)
    private val amber = intArrayOf(245, 166, 35)
    private val greenBright = intArrayOf(76, 217, 100)
    private val signalRed = intArrayOf(217, 58, 30)
    private val faultRedDeep = intArrayOf(158, 27, 15) // #9E1B0F
    // Loop 17 — the dark-on-light palette (revised spec §2).
    private val inkPrimary = intArrayOf(28, 28, 30) // #1C1C1E
    private val inkSecondary = intArrayOf(82, 82, 91) // #52525B
    private val causesCrimson = intArrayOf(168, 30, 18) // #A81E12 (Loop 21 — was #C22014)
    private val causesOrange = intArrayOf(156, 58, 12) // #9C3A0C (Loop 21 — was #CC4B14)
    private val ringCoral = intArrayOf(232, 67, 46) // #E8432E
    private val ringAmber = intArrayOf(245, 158, 11) // #F59E0B
    private val checkGreen = intArrayOf(26, 110, 54) // #1A6E36 (Loop 21 — was #1E7E3E)

    /**
     * Loop 15 — two-layer glass: [tintHex] at [alpha] over [under],
     * where [under] is itself a composite (slab over room). The
     * inner cards sit on the slab, not on the bare room.
     */
    private fun twoLayer(tintHex: String, alpha: Double, under: IntArray): IntArray =
        effectiveBackground(tintHex, alpha, under)

    /** Loop 17 — the slab composite over a room background: #F7F8FA @80% (was WHITE @33%). */
    private fun slabOver(bg: IntArray): IntArray =
        effectiveBackground(SlabLightHex, 0.80, bg)

    /** Loop 17 — the inner-card composite over the slab: #FFFFFF @66% over the slab composite. */
    private fun cardOver(bg: IntArray): IntArray =
        twoLayer(CardLightHex, 0.66, slabOver(bg))

    // ---- Histogram: computed from the bundle ----

    @Test
    fun histogramCountsAreComputedFromTheBundle() {
        val counts = ui.logLinesPer30s()
        assertEquals(
            listOf(14, 13, 16, 14, 29, 37, 8, 5, 7, 6, 4, 4, 4, 4, 4, 8, 8, 7, 8),
            counts,
        )
        assertEquals(200, counts.sum())
        assertEquals(19, counts.size)
    }

    @Test
    fun histogramFaultBurstCarriesTheErrorLines() {
        val errors = ui.logLineErrorCountsPer30s()
        assertEquals(55, errors.sum())
        assertEquals(25, errors[4])
        assertEquals(26, errors[5])
        assertEquals(51, errors[4] + errors[5])
    }

    // ---- Ring gauge ----

    @Test
    fun ringGaugeShareMapsToSweepDegrees() {
        assertEquals(315f, ringGaugeSweepDegrees(87.5), 0.001f)
        assertEquals(0f, ringGaugeSweepDegrees(0.0), 0.001f)
        assertEquals(360f, ringGaugeSweepDegrees(100.0), 0.001f)
    }

    // ---- Dark ink on the built light glass (Loop 17 two-layer model) ----

    @Test
    fun primaryInkOnCardClearsTenToOne() {
        // Loop 17 — the spec's >10:1 primary claim, CONFIRMED by
        // the model: #1C1C1E on the #FFFFFF @66% card reads
        // 15.61:1 over the wall, 15.20:1 over the sofa, 14.80:1
        // over the wood. (Loop 16's white-on-neutral read 2.8:1
        // over the wall — the flip is the whole point of Loop 17.)
        assertTrue(contrast(inkPrimary, cardOver(wall)) in 14.0..16.5)
        assertTrue(contrast(inkPrimary, cardOver(sofa)) in 14.0..16.5)
        assertTrue(contrast(inkPrimary, cardOver(woodFloor)) in 14.0..16.5)
        assertTrue(contrast(inkPrimary, cardOver(wall)) >= 10.0)
    }

    @Test
    fun secondaryInkOnCardClearsFivePointFiveToOne() {
        // Loop 17 — the spec's >5.5:1 secondary claim,
        // CONFIRMED: #52525B on the card reads 7.09:1 over the
        // wall, 6.90:1 over the sofa, 6.72:1 over the wood.
        assertTrue(contrast(inkSecondary, cardOver(wall)) in 6.0..7.5)
        assertTrue(contrast(inkSecondary, cardOver(sofa)) in 6.0..7.5)
        assertTrue(contrast(inkSecondary, cardOver(woodFloor)) in 6.0..7.5)
        assertTrue(contrast(inkSecondary, cardOver(wall)) >= 5.5)
    }

    @Test
    fun primaryAndSecondaryOnSlabClearTheirBars() {
        // Loop 17 — the header sits on the SLAB (not a card):
        // primary #1C1C1E reads 13.11:1 over the wall / 12.06:1
        // over the sofa (≥10), secondary #52525B reads 5.95:1
        // over the wall (≥5.5 — the header band is over the
        // wall, never the wood). Over the sofa the secondary
        // reads 5.48:1 — 0.02 below 5.5, recorded not claimed;
        // no slab text sits over the sofa (the bento is covered
        // by the cards).
        assertTrue(contrast(inkPrimary, slabOver(wall)) >= 10.0)
        assertTrue(contrast(inkPrimary, slabOver(sofa)) >= 10.0)
        assertTrue(contrast(inkSecondary, slabOver(wall)) >= 5.5)
        assertTrue(contrast(inkSecondary, slabOver(sofa)) in 5.0..5.5)
    }

    @Test
    fun causesGradientEndsRecorded() {
        // Loop 21 — the "3 causes" gradient is 30sp Bold (large
        // text, 3:1 floor), DARKENED from the spec's #C22014 →
        // #CC4B14 to #A81E12 → #9C3A0C: the spec ends read 4.60:1
        // / 4.23:1 live (B25), below the spec's own >4.8:1 claim
        // (computed from the crimson end alone). The darkened
        // ends model 5.66:1 / 5.35:1 over the wall and 5.21:1 /
        // 4.92:1 over the sofa — both ends now clear 4.8:1 on the
        // header band. The live B28 measurement is the proof.
        assertTrue(contrast(causesCrimson, slabOver(wall)) in 5.0..6.0)
        assertTrue(contrast(causesOrange, slabOver(wall)) in 5.0..5.7)
        assertTrue(contrast(causesCrimson, slabOver(sofa)) >= 4.8)
        assertTrue(contrast(causesOrange, slabOver(sofa)) >= 4.8)
        assertTrue(contrast(causesOrange, slabOver(wall)) >= 4.8)
    }

    @Test
    fun fixMetricOnCardClearsFourPointFive() {
        // Loop 21 — the verbatim fix metric ("error rate 61% →
        // 9% in 90s") is #A81E12 15sp Medium on the hero card:
        // 6.72:1 over the wall, 6.56:1 over the sofa, 6.33:1 over
        // the wood — clears 4.5:1 everywhere (was 5.49:1 /
        // 5.34:1 / 5.20:1 with #C22014).
        assertTrue(contrast(causesCrimson, cardOver(wall)) in 6.0..7.0)
        assertTrue(contrast(causesCrimson, cardOver(sofa)) in 6.0..7.0)
        assertTrue(contrast(causesCrimson, cardOver(woodFloor)) >= 4.5)
    }

    @Test
    fun fixVerifiedBadgeOpaqueClearsFivePointOne() {
        // Loop 21 — the badge is OPAQUE #1A6E36 in the build:
        // white reads 6.31:1 on it (was 5.11:1 with #1E7E3E),
        // clearing the spec's >5.1:1 claim with margin. The
        // spec's 92% translucency is NOT used: at 92% over the
        // slab the OLD #1E7E3E read 4.54:1 over the wall — below
        // the spec's own claim. (The darkened green at 92% now
        // models 5.51:1 — it would clear — but the build keeps
        // opaque, the better read.) Recorded, not claimed.
        assertTrue(contrast(white, checkGreen) >= 6.0)
        assertTrue(contrast(white, twoLayer("#1A6E36", 0.92, slabOver(wall))) in 5.3..5.7)
        assertTrue(contrast(white, twoLayer("#1E7E3E", 0.92, slabOver(wall))) in 4.5..4.7)
    }

    @Test
    fun livePillOpaqueClearsFourPointFive() {
        // Loop 17 — the • LIVE pill is OPAQUE #D93A1E in the
        // build: white reads 4.59:1 on it, the spec's claimed
        // value. The spec's 92% is NOT used here: at 92% over the
        // light card it reads 4.19:1 — below 4.5:1. Recorded, not
        // claimed. (The Fault pill keeps its 92% — it sits over
        // dark wood, where it reads 5.03:1; see below.)
        assertTrue(contrast(white, signalRed) >= 4.5)
        assertTrue(contrast(white, twoLayer("#D93A1E", 0.92, cardOver(wall))) in 4.0..4.3)
        assertTrue(contrast(white, twoLayer("#D93A1E", 0.92, cardOver(wall))) < 4.5)
    }

    @Test
    fun revisionPillInksClearTheirBars() {
        // Loop 17 — the hero revision pill is #000000 @5% over
        // the card: pre-agent #52525B reads 6.37:1 over the wall
        // / 6.19:1 over the sofa (≥5.5), post-agent #1C1C1E reads
        // 14.01:1 / 13.63:1 (≥10).
        val revWall = twoLayer("#000000", 0.05, cardOver(wall))
        val revSofa = twoLayer("#000000", 0.05, cardOver(sofa))
        assertTrue(contrast(inkSecondary, revWall) >= 5.5)
        assertTrue(contrast(inkSecondary, revSofa) >= 5.5)
        assertTrue(contrast(inkPrimary, revWall) >= 10.0)
        assertTrue(contrast(inkPrimary, revSofa) >= 10.0)
    }

    @Test
    fun ringGradientEndsRecorded() {
        // Loop 17 — the ring is a graphic (14dp stroke, 3:1
        // floor for the arc as a whole). The coral head #E8432E
        // reads 3.65:1 over the wall / 3.56:1 over the sofa on the
        // card (clears 3:1); the amber tail #F59E0B reads 1.97:1
        // / 1.92:1 (below 3:1 — a hue accent, not a contrast
        // carrier; the coral head carries the arc). Recorded.
        assertTrue(contrast(ringCoral, cardOver(wall)) >= 3.0)
        assertTrue(contrast(ringCoral, cardOver(sofa)) >= 3.0)
        assertTrue(contrast(ringAmber, cardOver(wall)) < 3.0)
    }

    @Test
    fun grabButtonsUseTheDeeperCoral() {
        // Loop 17 — Grab / Run / Resume are 16sp Bold white on
        // the spec's ring coral #E8432E: 3.98:1, clearing the 3:1
        // large-text floor. The old Coral #FF6B4A read 2.82:1
        // (below 3:1 — the Loop 16 judges called it "readable",
        // but it did not clear the floor). Recorded.
        assertTrue(contrast(white, ringCoral) in 3.5..4.5)
        assertTrue(contrast(white, coral) < 3.0)
    }

    @Test
    fun mirrorChipOverWoodClearsFourPointFive() {
        // Loop 17 — the ROOM MIRRORS' glass (GlassLightChip
        // #767676 @55%) sits over the DARK WOOD floor, not over
        // the slab: white text on the chip-over-wood composite
        // reads ~7.35:1 — clears 4.5:1. (The old
        // chip-over-slab stack, ~2.5:1 over the sofa on the new
        // lighter slab, describes nothing in the build anymore:
        // the panel has no GlassLightChip chips and the mirrors
        // are in the room, over wood.)
        val chipOverWood = effectiveBackground(GlassLightChipHex, 0.55, woodFloor)
        assertTrue(contrast(white, chipOverWood) in 6.0..9.0)
        assertTrue(contrast(white, chipOverWood) >= 4.5)
    }

    // ---- Accents on the slab: 3:1 (large-text floor) ----

    @Test
    fun amberAndGreenAccentsRecordedBelowThreeToOneOnNewSlab() {
        // Loop 15 — amber (1.07:1) and green (1.18:1) are INVISIBLE
        // as text on the new white slab, so they are no longer
        // text colours at all: they survive only as dots, pills
        // and bars. Locked in (< 3:1 over wall and wood) so a
        // future edit cannot silently reintroduce them as text.
        // Loop 17 — the slab is #F7F8FA @80% now (lighter), so
        // they read even lower; the same lock holds.
        val slabWall = slabOver(wall)
        val slabWood = slabOver(woodFloor)
        assertTrue(contrast(amber, slabWall) < 3.0)
        assertTrue(contrast(amber, slabWood) < 3.0)
        assertTrue(contrast(greenBright, slabWall) < 3.0)
        assertTrue(contrast(greenBright, slabWood) < 3.0)
    }

    @Test
    fun coralIsRecordedBelowThreeToOneOnTheSlab() {
        // Coral is a mid-luminance accent: ~1.33:1 over the wall,
        // ~1.67:1 over wood on the new slab — it does NOT clear
        // 3:1, and this test locks that in so nobody claims it
        // does. It is carried by hue contrast, as in the reference
        // itself (its coral read 1.20:1 against its own slab).
        // NOT asserted >= 3.
        // Loop 17 — the slab is #F7F8FA @80% now (lighter), so
        // Coral reads lower still; the same lock holds, and it is
        // the reason no Coral text survives on the light glass.
        val slabWall = slabOver(wall)
        val slabWood = slabOver(woodFloor)
        assertTrue(contrast(coral, slabWall) < 3.0)
        assertTrue(contrast(coral, slabWood) < 3.0)
    }

    // ---- FAULT: the chip is the only read clearing 3:1 ----

    @Test
    fun faultChipWhiteOnRedClearsThreeToOne() {
        // White "Fault" text on the #D93A1E chip: 4.59:1.
        assertTrue(contrast(white, signalRed) >= 3.0)
    }

    @Test
    fun bareRedTextOnTheBuiltBarFailsThreeToOne() {
        // The light pill bar sits over the dark wood floor, so its
        // effective background is #C8C8C8 @42% (Loop 15, was 65%)
        // over wood — and #9E1B0F on THAT reads ~1.58:1, below 3:1
        // (it only clears 3:1 against the bare tint, 4.80:1).
        // Signal red as bare text is worse (~1.10:1). This is WHY
        // Fault is a chip with white text instead of bare red text
        // on the bar.
        val barOverWood = effectiveBackground(
            GlassLightBarHex,
            RoomUiState.PILL_BAR_OPACITY.toDouble(),
            woodFloor,
        )
        assertTrue(contrast(faultRedDeep, barOverWood) < 3.0)
        assertTrue(contrast(signalRed, barOverWood) < 3.0)
        assertTrue(contrast(faultRedDeep, intArrayOf(200, 200, 200)) >= 3.0)
    }

    @Test
    fun pillBarOpacityIsTranslucent() {
        // Loop 15 — the pill bar is a slim, highly translucent
        // pill (0.42), not B22's flat 0.65 grey: the wood grain
        // reads through it, as in the reference. Pinned to the
        // const WarRoomRoom.kt actually applies.
        assertEquals(0.42f, RoomUiState.PILL_BAR_OPACITY, 0.001f)
    }

    @Test
    fun faultChipPlacementHangsBelowTheBarAtTheFaultPoint() {
        // Loop 16 — this test stays as MODEL API: the chip is
        // replaced by the filter row's Fault pill in the Build 24
        // render, but faultChipPlacement() is retained as the
        // timeline's data model.
        val chip = ui.faultChipPlacement()
        assertNotNull(chip)
        chip!!
        assertEquals(RoomUiState.FAULT_CHIP_ID, chip.key)
        // The chip hangs on the node row below the bar (y below the
        // bar's centre, in the same band as the service nodes),
        // at the fault x (the red run's midpoint).
        assertTrue(chip.y < RoomUiState.PILL_BAR_CENTRE_Y)
        assertEquals(ui.faultLabelX()!!, chip.x, 0.001f)
        assertTrue(chip.x > 0f)
    }

    // ---- V-depth: no text panel at z -3.0 ----

    @Test
    fun collapsePlacementVerifiedBranchIsAtMinusTwoPointTwo() {
        // Mid-run: (0, 0.40, -2.2). Verified: y 0.30, z -2.2 — the
        // Loop 14 V-depth experiment (done-frame mirror at -2.2
        // clean and single, strip region clean) confirmed the
        // doubling was minification at -3.0, not the verify
        // transition. No text panel sits at z -3.0 anymore.
        val mid = ui.collapsePanelPlacement()
        assertEquals(0f, mid.x, 0.001f)
        assertEquals(0.40f, mid.y, 0.001f)
        assertEquals(-2.2f, mid.z, 0.001f)
        assertTrue(ui.grab("C1"))
        assertNotNull(ui.beginVerify())
        ui.verifyProgress(1f)
        ui.completeVerify()
        assertTrue(ui.fixVerified)
        val verified = ui.collapsePanelPlacement()
        assertEquals(0f, verified.x, 0.001f)
        assertEquals(0.30f, verified.y, 0.001f)
        assertEquals(-2.2f, verified.z, 0.001f)
    }
}
