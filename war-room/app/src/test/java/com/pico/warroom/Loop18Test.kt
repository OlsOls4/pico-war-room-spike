package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Loop 18 (timeline-only fix round, Build 26 — Olly 2 Dec 10:38:
 * "Continue. The timeline could still do with some tweaks").
 * All pins are model-level (the UI-only items — the evidence
 * line's alpha, the dots' removal, the thumb ring — are verified
 * live on the Mac, not here): the never-flipped pin zone
 * re-spaced so shipping's pin clears the 03:21:30 tick label,
 * and the filter row spread to the pill bar's full width.
 * Everything else is Build 25's: the hero void and the "3 causes"
 * gradient are OUT OF SCOPE (Olly did not name them; the void
 * matches the reference), the frozen files are untouched, and
 * the V-depth fix, clock coherence and real content are kept.
 */
class Loop18Test {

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
    fun neverFlippedZoneIsReSpacedSoShippingClearsTheTickLabel() {
        // Build 25: shipping's pin at 1.36 rendered directly
        // behind the "03:21:30" tick label (label paper spans
        // screen 1959–2011; the pin's linear-fit screen x was
        // ~2001), so only 5 of 6 pins were visible at rest.
        // The zone is re-spaced evenly at 0.12m: shipping at
        // 1.25 renders at screen ~1929, clearing the label's
        // left edge by ~17px live (Build 26, verified on the
        // Mac). The zone's left end is bounded below by the red
        // band's end (x ≈ 0.99): auth must stay on green ground
        // (TimelineTest.nodesSitOnMatchingRibbonGround), so
        // 1.01 is as far left as the zone can go. The label
        // itself sits at tickLabelX(1.0) = 1.23 at
        // RIBBON_Z_FRONT (−2.05m, nearer than the pins' −2.2m),
        // so it projects further right than the pin at the same
        // model x — the clearance is a live-measured fact, not
        // a model-x comparison.
        assertEquals(
            listOf(1.01f, 1.13f, 1.25f),
            RoomUiState.NEVER_FLIPPED_ZONE_XS,
        )
        val xs = RoomUiState.NEVER_FLIPPED_ZONE_XS
        assertEquals(0.12f, xs[1] - xs[0], 0.001f)
        assertEquals(0.12f, xs[2] - xs[1], 0.001f)
        // The pins still use the zone values (Loop17Test's
        // timelinePinsMarkTheCausesInTime pins this), and all
        // three stay in the right-end quarter.
        val pins = ui.servicePinPlacements()
        val hollow = pins.filter { it.hollow }
        assertEquals(3, hollow.size)
        for ((i, pin) in hollow.withIndex()) {
            assertEquals(xs[i], pin.x, 0.001f)
            assertTrue("pin ${pin.service} stays right of centre", pin.x > 0.9f)
        }
        assertEquals("shipping", hollow.last().service)
        assertEquals(1.25f, hollow.last().x, 0.001f)
    }

    @Test
    fun filterRowSpansThePillBarsFullWidth() {
        // Build 25's ribbon slot-centre formula (−1.208..+1.208)
        // rendered 247–1951px, 88% of the bar. The row now spans
        // −1.35..+1.35 (the bar's ±1.475m half-width less ~0.125m
        // for the outer pills' half-widths), so the outer pills'
        // edges land on the bar's ends. Six centres, even 0.54m
        // spacing, spec order, same y/z as before.
        val pills = ui.filterPillPlacements()
        assertEquals(6, pills.size)
        assertEquals(
            listOf("pay-gw", "inventory", "Fault", "auth", "db", "shipping"),
            pills.map { it.key.removePrefix("filter_pill_") },
        )
        assertEquals(-1.35f, RoomUiState.FILTER_ROW_LEFT, 0.001f)
        assertEquals(1.35f, RoomUiState.FILTER_ROW_RIGHT, 0.001f)
        val span = RoomUiState.FILTER_ROW_RIGHT - RoomUiState.FILTER_ROW_LEFT
        for ((i, pill) in pills.withIndex()) {
            assertEquals(
                RoomUiState.FILTER_ROW_LEFT + i * (span / 5f),
                pill.x,
                0.001f,
            )
            assertEquals(RoomUiState.FILTER_ROW_Y, pill.y, 0.001f)
            assertEquals(RoomUiState.RIBBON_Z, pill.z, 0.001f)
        }
        assertEquals(2.70f, pills.last().x - pills.first().x, 0.01f)
        assertEquals(0.54f, pills[1].x - pills[0].x, 0.001f)
        // The span sits inside the bar (half-width 1.475m) with
        // room for the outer pills' half-widths.
        assertTrue(pills.first().x > -RoomUiState.PILL_BAR_WIDTH_M / 2f)
        assertTrue(pills.last().x < RoomUiState.PILL_BAR_WIDTH_M / 2f)
    }

    @Test
    fun allSixPinsArePlaced() {
        // The centre disc on the bar in Build 25's frames is
        // inventory's timeline pin (a frosted disc with a green
        // ✓, hanging just below the line at its flip time) — a
        // legitimate element, NOT a duplicate thumb. It stays:
        // all six pins are placed, three flipped at their
        // flip-time x and three hollow in the re-spaced zone.
        val pins = ui.servicePinPlacements()
        assertEquals(6, pins.size)
        assertEquals(3, pins.count { it.flipped })
        assertEquals(3, pins.count { it.hollow })
        val inventory = pins.first { it.service == "inventory" }
        assertTrue("inventory's pin is flipped (it has a flip time)", inventory.flipped)
    }
}
