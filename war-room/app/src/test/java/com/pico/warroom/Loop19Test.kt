package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Loop 19 (timeline-only fix round, Build 27 — Olly 2 Dec 11:26:
 * the timeline line "isn't vertically centered in its grey
 * background, plus it looks like it's trying to be 3d and failing
 * so looks bad, maybe make it 2d like its bg").
 *
 * Two items, both model-level pins here (the render — the flat
 * wash, the removed underlay and shadows — is verified live on
 * the Mac by pixel measurement, not here):
 *  1. CENTRE THE LINE: RAIL_Y 0.72 → 0.745 and WASH_CENTRE_Y
 *     0.707 → 0.732, so the line and the wash sit on the pill
 *     bar's SCREEN centre. Measured live on three B26 frames:
 *     bar 1632–1711 (centre 1671.5), line core 1684–1691 (centre
 *     1687.5) — the line sat 16 px below the bar's centre. The
 *     line's Y is therefore 0.019m ABOVE the bar centre's Y
 *     (0.726): the line (z −2.22) renders ~16 px lower than the
 *     same Y at the bar's depth (z −2.26) — perspective. The
 *     screen centre is what is aligned, verified live.
 *  2. FLATTEN TO 2D: the dark underlay entity is gone, the
 *     thumb/tick-pill/frontier-chip drop shadows are gone, and
 *     the wash texture is a flat uniform-opacity band (see
 *     WarRoomRoom.washGradientBitmap + the regenerated asset
 *     texture/wash-gradient.png). The wash's fault span still
 *     comes from washOpacityAt (alpha > 0 exactly inside the
 *     span); only the profile is flat. The bar, pins, ticks and
 *     filter pills were already shadow-free / flat.
 * Everything else is Build 26's: the hero void and the "3 causes"
 * gradient are OUT OF SCOPE, the frozen files are untouched, and
 * the pin zone [1.01, 1.13, 1.25], the filter-row span, the
 * evidence-line alpha 0.85 and the "•••" removal are kept.
 */
class Loop19Test {

    private lateinit var ui: RoomUiState

    @Before
    fun setUp() {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        val bundle = IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
        ui = RoomUiState(RoomState(bundle))
    }

    @Test
    fun lineIsCentredOnThePillBarScreenCentre() {
        // B26 (measured live, three frames, identical geometry):
        // bar 1632–1711 (80 px, centre 1671.5), line core 1684–1691
        // (centre 1687.5) — the line sat 16 px BELOW the bar's
        // centre, with the wash (1668–1706, centre 1687) straddling
        // it, so the bar read as a grey cap over a low red/white
        // strip. +0.025m at ~651 px/m at the line's depth moves the
        // line up ~16 px onto the bar's screen centre.
        assertEquals(0.745f, RoomUiState.RAIL_Y, 0.001f)
        // The wash tracks the line: it moves by the same +0.025m,
        // so the wash stays centred on the line (their offset is
        // unchanged from Build 26: 0.707 − 0.72 = −0.013).
        assertEquals(0.732f, RoomUiState.WASH_CENTRE_Y, 0.001f)
        assertEquals(
            -0.013f,
            RoomUiState.WASH_CENTRE_Y - RoomUiState.RAIL_Y,
            0.001f,
        )
        // The line's Y sits 0.019m ABOVE the bar centre's Y —
        // NOT a bug: the line (z −2.22) renders lower than the
        // same Y at the bar's depth (z −2.26). The screen centre
        // is what is aligned (verified live on the Mac); a future
        // "correction" that sets RAIL_Y == PILL_BAR_CENTRE_Y would
        // put the line ~16 px low again.
        assertEquals(
            0.019f,
            RoomUiState.RAIL_Y - RoomUiState.PILL_BAR_CENTRE_Y,
            0.001f,
        )
        // The whole ribbon assembly moves as a unit with RAIL_Y:
        // the thumb rides the line, the chip tethers to it, the
        // tick labels sit below it, and the pins hang from the
        // line's bottom edge — all of them move up 0.025m with it.
        assertEquals(RoomUiState.RAIL_Y, ui.playheadPillY(), 0.001f)
        assertEquals(RoomUiState.RAIL_Y, ui.playheadChipY(), 0.001f)
        assertEquals(
            RoomUiState.RAIL_Y + RoomUiState.TICK_RENDER_DROP,
            ui.tickLabelY(),
            0.001f,
        )
        val lineBottomY = RoomUiState.RAIL_Y - 0.0035f
        for (pin in ui.servicePinPlacements()) {
            assertTrue(
                "pin ${pin.service} hangs from the line's bottom edge",
                pin.y + RoomUiState.PIN_DISC_HEIGHT_M <= lineBottomY + 0.001f,
            )
        }
    }

    @Test
    fun washSpanIsUnchangedByTheFlattening() {
        // The flat band keeps the fault's TRUE extent: the span
        // still comes from washOpacityAt (alpha > 0 exactly inside
        // the span). Only the profile is flat — the render no
        // longer uses the cosine ramps or the vertical feather.
        // On 4815 the fault span is 03:14–03:20 (fractions
        // ≈0.21–0.84); the model profile is unchanged (pinned by
        // TimelineTest.washOpacityProfileIsFeathered).
        val fault = ui.faultSegment()!!
        assertTrue(fault.startFraction > 0.20f && fault.startFraction < 0.22f)
        assertTrue(fault.endFraction > 0.83f && fault.endFraction < 0.85f)
        assertEquals(0f, ui.washOpacityAt(0f), 0.001f)
        assertEquals(0f, ui.washOpacityAt(1f), 0.001f)
        assertEquals(0.45f, ui.washOpacityAt((fault.startFraction + fault.endFraction) / 2f), 0.001f)
        assertEquals(0.45f, RoomUiState.WASH_PEAK_OPACITY, 0.001f)
        assertEquals(0.04f, RoomUiState.WASH_HALF_HEIGHT_M, 0.001f)
    }

    @Test
    fun loop18ItemsAreUnchanged() {
        // Regression pins: Loop 19 touches only the line/wash
        // heights and the depth cues. The pin zone, the filter-row
        // span and the bar itself are exactly Build 26's.
        assertEquals(
            listOf(1.01f, 1.13f, 1.25f),
            RoomUiState.NEVER_FLIPPED_ZONE_XS,
        )
        assertEquals(0.726f, RoomUiState.PILL_BAR_CENTRE_Y, 0.001f)
        assertEquals(0.125f, RoomUiState.PILL_BAR_HEIGHT_M, 0.001f)
        assertEquals(0.42f, RoomUiState.PILL_BAR_OPACITY, 0.001f)
        assertEquals(0.60f, RoomUiState.FILTER_ROW_Y, 0.001f)
        assertEquals(-1.35f, RoomUiState.FILTER_ROW_LEFT, 0.001f)
        assertEquals(1.35f, RoomUiState.FILTER_ROW_RIGHT, 0.001f)
    }
}
