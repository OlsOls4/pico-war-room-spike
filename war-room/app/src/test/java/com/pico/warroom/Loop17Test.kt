package com.pico.warroom

import androidx.compose.ui.graphics.Color
import com.pico.warroom.ui.BENTO_HEIGHT_DP
import com.pico.warroom.ui.CardLight
import com.pico.warroom.ui.CheckGreen
import com.pico.warroom.ui.FaultRed92
import com.pico.warroom.ui.HEADER_HEIGHT_DP
import com.pico.warroom.ui.PANEL_TOP_PADDING_DP
import com.pico.warroom.ui.RING_GAUGE_SIZE_DP
import com.pico.warroom.ui.RING_SWEEP_MS
import com.pico.warroom.ui.SlabLight
import com.pico.warroom.ui.TELEMETRY_HEIGHT_DP
import com.pico.warroom.ui.TRACE_HEIGHT_DP
import com.pico.warroom.ui.collapseHeadline
import com.pico.warroom.ui.revisionPillText
import com.pico.warroom.ui.traceRowText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

/**
 * Loop 17 (Olly's REVISED SPEC, 30 Nov 23:18 — Apple Light-Mode
 * Translucent Glass with dark charcoal typography, Build 25): the
 * spec pins. The Loop 16 white-on-neutral-glass palette is gone
 * (Loop16Test is deleted with it): the slab is #F7F8FA @80%, the
 * cards #FFFFFF @66%, all text dark charcoal #1C1C1E / #52525B.
 * The layout budget is exact (84 top + 88 header + 16 gap + 588
 * bento + 24 bottom = 800dp); the rail is a 3D room attachment
 * (detached, floating left of the window); the thumb is 88dp;
 * the filter row is 6 separate panels with 40sp glyphs (the
 * single 2600dp Row rendered only ~650px — the attachment caps
 * a Row's width at ~1300dp); the timeline pins mark the causes
 * in time; the hero revision pill shows the pre-agent →
 * post-agent shares; the ring sweeps over 350ms; the trace rows
 * are the 8 REAL steps in the §4E span format.
 */
class Loop17Test {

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
    fun slabIsF7F8FAAtEightyPercent() {
        // Spec §1: main window slab #F7F8FA at 78–82% (80% built).
        assertEquals(Color(0xCCF7F8FA), SlabLight)
    }

    @Test
    fun cardIsWhiteAtSixtySixPercent() {
        // Spec §1: inner bento cards #FFFFFF at 62–70% (66% built).
        assertEquals(Color(0xA8FFFFFF), CardLight)
    }

    @Test
    fun layoutBudgetSumsToEightHundredDp() {
        // Spec §3: 84 (top) + 88 (header) + 16 (gap) + 588
        // (bento) + 24 (bottom) = 800dp exactly. The bento is
        // hero 588 full height; the right column is telemetry
        // 216 + 16 gap + trace 356 = 588.
        assertEquals(84, PANEL_TOP_PADDING_DP)
        assertEquals(88, HEADER_HEIGHT_DP)
        assertEquals(588, BENTO_HEIGHT_DP)
        assertEquals(216, TELEMETRY_HEIGHT_DP)
        assertEquals(356, TRACE_HEIGHT_DP)
        assertEquals(
            800,
            PANEL_TOP_PADDING_DP + HEADER_HEIGHT_DP + 16 + BENTO_HEIGHT_DP + 24,
        )
        assertEquals(
            BENTO_HEIGHT_DP,
            TELEMETRY_HEIGHT_DP + 16 + TRACE_HEIGHT_DP,
        )
    }

    @Test
    fun ringGaugeIsOneEightyDpAndSweepsAtLeastTwoFiftyMs() {
        // Spec §4C: 180dp ring. Spec §6: the 82.9% → 87.5%
        // revision sweeps over ≥250ms (350ms built).
        assertEquals(180, RING_GAUGE_SIZE_DP)
        assertTrue(RING_SWEEP_MS >= 250L)
        assertEquals(350L, RING_SWEEP_MS)
    }

    @Test
    fun thumbRadiusIsZeroPointZeroFourFour() {
        // Spec §5: the thumb is 88dp in room units (renders
        // ~45px, ~3.9% of frame height) — radius 0.044m.
        assertEquals(0.044f, RoomUiState.THUMB_RADIUS_M, 0.001f)
        assertEquals(0.044f, ui.playheadPillHalfWidth(), 0.001f)
    }

    @Test
    fun serviceFilterRowIsSixPanelsSpanningTheBar() {
        // Spec §5: the filter row spans the full bar width
        // evenly. Build 25b — SIX separate panels, one per pill
        // (the single 2600dp Row rendered only ~650px live: the
        // attachment caps a Row's width at ~1300dp, so doubling
        // the dp changed nothing). Loop 18 — the centres span
        // FILTER_ROW_LEFT..FILTER_ROW_RIGHT (−1.35..+1.35), NOT
        // the ribbon's slot centres (−1.208..+1.208): the slot
        // formula rendered 247–1951px, 88% of the bar, bunching
        // in the centre third. The new span is the bar's ±1.475m
        // half-width less ~0.125m for the outer pills'
        // half-widths, so the outer pills' edges land on the
        // bar's ends. At FILTER_ROW_Y, RIBBON_Z, in the spec's
        // order.
        val pills = ui.filterPillPlacements()
        assertEquals(6, pills.size)
        assertEquals(
            listOf("pay-gw", "inventory", "Fault", "auth", "db", "shipping"),
            pills.map { it.key.removePrefix("filter_pill_") },
        )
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
        // The six centres span 2.70m of the 2.95m bar (91%).
        assertEquals(2.70f, pills.last().x - pills.first().x, 0.01f)
        // Glyphs are 40sp: 26sp rendered ~9px cap height live
        // (the spec's "~24–28sp → ≥14px" estimate does not
        // reproduce at the room's ~0.49 px/dp font scale).
        assertEquals(40, RoomUiState.FILTER_PILL_FONT_SP)
    }

    @Test
    fun navRailIsDetachedLeftOfTheWindow() {
        // The IMAGE governs: the rail is a room attachment,
        // detached and floating left of the window (NOT the
        // text's inset rail, NOT a second window). Centre room
        // x −1.34 puts its right edge ~20px left of the window's
        // left edge (screen x≈256). Build 25b — y 1.65 is the
        // window's centre height MEASURED live: y 1.44 rendered
        // the rail centred 140px below the window (screen
        // y≈1217 vs the window's centre y≈1077); calibrated from
        // the frame (26.4 px/degree, horizon y≈1248), the
        // window's centre is y_room 1.65.
        val rail = ui.navRailPlacement()
        assertEquals(RoomUiState.NAV_RAIL_ID, rail.key)
        assertEquals(-1.34f, rail.x, 0.01f)
        assertEquals(1.65f, rail.y, 0.01f)
        assertEquals(RoomUiState.RIBBON_Z, rail.z, 0.001f)
        assertTrue("rail must be left of the ribbon's left edge", rail.x < 0f)
    }

    @Test
    fun timelinePinsMarkTheCausesInTime() {
        // Spec §5 + the Loop 16 Innovation judge: small frosted
        // discs on the timeline marking where each cause sits in
        // time, IN ADDITION to the filter row. 6 pins: 3 flipped
        // (at their flip-time x, hanging just below the line —
        // top at the line's bottom edge, no stem) + 3
        // never-flipped (hollow, in the right-end zone). The tied
        // pin (checkout, same flip time as pay-gw) drops 0.04m
        // so the two pins do not overlap. Every pin clears the
        // filter row's top (0.6225) and sits below the line.
        val pins = ui.servicePinPlacements()
        assertEquals(6, pins.size)
        val flipped = pins.filter { it.flipped }
        val hollow = pins.filter { it.hollow }
        assertEquals(3, flipped.size)
        assertEquals(3, hollow.size)
        val lineBottomY = RoomUiState.RAIL_Y - 0.0035f
        for (pin in pins) {
            // Top at or below the line's bottom edge.
            assertTrue(pin.y + RoomUiState.PIN_DISC_HEIGHT_M <= lineBottomY + 0.001f)
            // Bottom clears the filter row's top (0.60 + 0.0225).
            assertTrue(pin.y >= 0.6225f)
            assertEquals(0f, pin.stemHeight, 0.001f)
        }
        // The tied pin hangs exactly PIN_TIED_DROP_M lower than
        // the standard pins.
        val standardY = flipped.filter { it.service != "checkout" }
            .map { it.y }.distinct()
        assertEquals(1, standardY.size)
        val tied = flipped.first { it.service == "checkout" }
        assertEquals(
            RoomUiState.PIN_TIED_DROP_M,
            standardY.first() - tied.y,
            0.001f,
        )
        // Never-flipped pins sit in the right-end zone, hollow.
        for ((i, pin) in hollow.withIndex()) {
            assertEquals(RoomUiState.NEVER_FLIPPED_ZONE_XS[i], pin.x, 0.001f)
        }
    }

    @Test
    fun revisionSharesArePreAgentVersusCurrent() {
        // Spec §4C — the hero revision pill: pre-agent shares
        // (the scorer on the untouched bundle) → current shares.
        // At rest the agent has not pulled L055 yet, so both
        // sides are the collapse shares 82.9 / 10.9 / 6.2.
        val (pre, post) = ui.revisionShares()
        assertEquals(listOf(82.9, 10.9, 6.2), pre)
        assertEquals(listOf(82.9, 10.9, 6.2), post)
        // After the agent's L055 pull, the current shares revise
        // to 87.5 / 11.5 / 1.0 while the pre-agent side stays.
        assertTrue(ui.excludeLine("L055"))
        val (pre2, post2) = ui.revisionShares()
        assertEquals(listOf(82.9, 10.9, 6.2), pre2)
        assertEquals(listOf(87.5, 11.5, 1.0), post2)
    }

    @Test
    fun revisionPillTextFormat() {
        // "82.9 / 10.9 / 6.2 → 87.5 / 11.5 / 1.0": pre-agent in
        // #52525B, the arrow + post-agent in #1C1C1E.
        val text = revisionPillText(
            listOf(82.9, 10.9, 6.2),
            listOf(87.5, 11.5, 1.0),
        )
        assertEquals("82.9 / 10.9 / 6.2 → 87.5 / 11.5 / 1.0", text.text)
        val preSpan = text.spanStyles.firstOrNull {
            it.item.color == com.pico.warroom.ui.InkSecondary
        }
        assertTrue("a span must carry the secondary ink", preSpan != null)
        preSpan!!
        assertEquals(0, preSpan.start)
        assertEquals("82.9 / 10.9 / 6.2".length, preSpan.end)
        val postSpan = text.spanStyles.firstOrNull {
            it.item.color == com.pico.warroom.ui.InkPrimary
        }
        assertTrue("a span must carry the primary ink", postSpan != null)
        postSpan!!
        assertEquals("82.9 / 10.9 / 6.2".length, postSpan.start)
        assertEquals(text.text.length, postSpan.end)
    }

    @Test
    fun traceRowTextUsesTheSectionFourESpans() {
        // Spec §4E: "[#]. [HH:MM:SS]" #52525B tnum + "[STAGE]"
        // #1C1C1E SemiBold + "— [summary]" #1C1C1E. REAL content
        // governs: the 8 real steps, real stage names, real
        // non-decreasing clocks — never the image's 6 rows or
        // the text's APPLIED/MONITOR names.
        val step = AgentStep(
            number = 1,
            clock = "03:12:00",
            action = AgentActionVerb.SENSE,
            evidence = "",
            conclusion = "200 lines collapse to 3 causes",
        )
        val text = traceRowText(step)
        assertEquals("1. 03:12:00 SENSE — 200 lines collapse to 3 causes", text.text)
        val clockSpan = text.spanStyles.firstOrNull {
            it.item.color == com.pico.warroom.ui.InkSecondary
        }
        assertTrue("the clock span must carry the secondary ink", clockSpan != null)
        clockSpan!!
        assertEquals(0, clockSpan.start)
        assertEquals("1. 03:12:00 ".length, clockSpan.end)
        val stageSpan = text.spanStyles.firstOrNull {
            it.item.fontWeight == androidx.compose.ui.text.font.FontWeight.SemiBold
        }
        assertTrue("the stage span must be SemiBold", stageSpan != null)
        stageSpan!!
        assertEquals("1. 03:12:00 ".length, stageSpan.start)
        assertEquals("1. 03:12:00 SENSE".length, stageSpan.end)
    }

    @Test
    fun collapseHeadlineGradientIsCrimsonToOrange() {
        // Spec §4B: "3 causes" is a #C22014 → #CC4B14 gradient
        // brush in the AnnotatedString — NOT Loop 16's
        // coral→amber. Loop 21 — the build darkens both ends
        // (#A81E12 → #9C3A0C): the spec's ends read 4.60:1 /
        // 4.23:1 live, below the spec's own >4.8:1 claim. The
        // hue sweep (crimson → orange) is unchanged; only the
        // depth moved. This test pins the brush + span, not the
        // hexes (the hexes are pinned by Loop21Test).
        val headline = collapseHeadline(ui.collapseLabelText)
        assertTrue("headline must contain '3 causes'", headline.text.contains("3 causes"))
        val gradientSpan = headline.spanStyles.firstOrNull { it.item.brush != null }
        assertTrue("a SpanStyle must carry a gradient brush", gradientSpan != null)
        gradientSpan!!
        val start = headline.text.indexOf("3 causes")
        assertEquals(start, gradientSpan.start)
        assertEquals(start + "3 causes".length, gradientSpan.end)
    }

    @Test
    fun checkGreenAndFaultRedAreTheSpecColours() {
        // Checkmark green #1A6E36 (opaque — the badge fill too:
        // Loop 21 darkened it from #1E7E3E, whose opaque badge
        // read 5.11:1 and whose filter checkmark read 2.94:1,
        // below the 3:1 graphic floor; the darkened green reads
        // 6.31:1 as the badge and 3.63:1 as the checkmark).
        // Fault pill red #D93A1E @92% (over dark wood it reads
        // 5.03:1).
        assertEquals(Color(0xFF1A6E36), CheckGreen)
        assertEquals(Color(0xEBD93A1E), FaultRed92)
    }

    @Test
    fun chipTetherOffsetIsZeroPointOneOneThreeFive() {
        // Thumb radius 0.044 + 0.008 gap + "CONFIRMING" half-width
        // 0.0615 = 0.1135m (was 0.0915m with the 44dp thumb).
        ui.scrubToFraction(0.25f)
        ui.settleChipSide()
        assertEquals(
            0.1135f,
            abs(ui.playheadChipX("CONFIRMING") - ui.playheadX()),
            0.001f,
        )
    }
}
