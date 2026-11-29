package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Loop 3 — the RoomUiState bridge: grab/reject/pull/re-roll/scrub re-read correctly. */
class RoomUiStateTest {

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
    fun initialReadsMatchTheFrozenIncident() {
        assertEquals(0, ui.version)
        assertEquals(listOf("C1", "C2", "C3"), ui.ranking.map { it.causeId })
        assertEquals(82.9, ui.ranking[0].sharePercent, 0.01)
        assertEquals(10.9, ui.ranking[1].sharePercent, 0.01)
        assertEquals(6.2, ui.ranking[2].sharePercent, 0.01)
        assertEquals(64, ui.collapse.keptLines)
        assertEquals(119, ui.collapse.discardedDuplicate)
        assertEquals(9, ui.collapse.discardedStale)
        assertEquals(8, ui.collapse.discardedUnrelated)
        assertEquals("200 lines → 3 causes", ui.collapseLabelText)
        assertEquals("INC-4815 · seed 4815 · 03:14–03:16 UTC", ui.incidentMetaText)
        assertEquals("03:21:30", ui.clockText)
        assertEquals(1f, ui.scrubFraction, 0.001f)
        assertEquals("crossed 3 of 6", ui.crossedText)
        assertFalse(ui.fixVerified)
        assertFalse(ui.fixApplying)
        assertNull(ui.grabbedCauseId)
    }

    @Test
    fun grabBumpsVersionAndRecedesTheRoom() {
        val before = ui.version
        assertTrue(ui.grab("C1"))
        assertTrue(ui.version > before)
        assertEquals("C1", ui.grabbedCauseId)
        assertNotNull(ui.fixPanel)
        // Concept 4: the window IS the #1 verdict — C1 has no room
        // mirror; the #2/#3 mirrors recede to the far lower-fan slots
        // (Build 7: below the window, fully in frame).
        val placements = ui.causePlacements()
        assertEquals(listOf("C2", "C3"), placements.map { it.key })
        assertEquals(-1.15f, placements[0].x, 0.001f)
        assertEquals(1.15f, placements[1].x, 0.001f)
        assertTrue(placements.all { it.z == -2.3f })
        // A second grab of the same cause is a no-op (no version bump).
        val v = ui.version
        assertFalse(ui.grab("C1"))
        assertEquals(v, ui.version)
    }

    @Test
    fun grabDecoyMovesItNearerOnItsSide() {
        assertTrue(ui.grab("C2"))
        val placements = ui.causePlacements()
        val grabbed = placements.first { it.key == "C2" }
        assertEquals(-0.55f, grabbed.x, 0.001f)
        assertEquals(0.70f, grabbed.y, 0.001f)
        assertEquals(-1.60f, grabbed.z, 0.001f)
        assertEquals(1.0f, grabbed.scale, 0.001f)
        val other = placements.first { it.key == "C3" }
        assertEquals(1.15f, other.x, 0.001f)
        assertEquals(-2.3f, other.z, 0.001f)
        assertEquals(0.6f, other.scale, 0.001f)
    }

    @Test
    fun rejectReranksAndHeadlineFollows() {
        val before = ui.version
        assertTrue(ui.reject("C3"))
        assertTrue(ui.version > before)
        assertEquals(listOf("C1", "C2"), ui.ranking.map { it.causeId })
        assertEquals("200 lines → 2 causes", ui.collapseLabelText)
        assertTrue(ui.resetVisible)
        assertTrue(ui.restore("C3"))
        assertEquals(listOf("C1", "C2", "C3"), ui.ranking.map { it.causeId })
        assertEquals("200 lines → 3 causes", ui.collapseLabelText)
    }

    @Test
    fun pullThePinReranksAndRestores() {
        val before = ui.version
        ui.togglePulledLine("L055")
        assertTrue(ui.version > before)
        val c3 = ui.ranking.first { it.causeId == "C3" }
        assertEquals(0.93, c3.score, 0.01)
        assertEquals(1.0, c3.sharePercent, 0.01)
        // The pulled line stays displayed, struck through.
        val evidence = ui.displayedEvidence("C1")!!
        assertEquals("L055", evidence.lineId)
        assertTrue(evidence.pulled)
        // Collapse accounting never changes on a pull.
        assertEquals(64, ui.collapse.keptLines)
        assertEquals(119, ui.collapse.discardedDuplicate)
        ui.togglePulledLine("L055")
        assertEquals(5.93, ui.ranking.first { it.causeId == "C3" }.score, 0.01)
        assertFalse(ui.displayedEvidence("C1")!!.pulled)
    }

    @Test
    fun scrubMovesCursorWavefrontAndSlab() {
        val axis = ui.room.timeAxis
        assertTrue(ui.scrubTo(axis.axisStart))
        assertEquals(0f, ui.scrubFraction, 0.001f)
        assertTrue(ui.wavefront.crossed.isEmpty())
        assertEquals(-1.2f, ui.wavefrontZ(), 0.001f)
        // Green before the fault.
        assertEquals("#4CC38A", ui.wavefrontColorHex())
        assertEquals("before the fault", ui.frontierLabelText())
        // Scrub to the first flip: pay-gw AND checkout flip together
        // at 03:14:00 (minute-granular snapshots — the tie is real,
        // TimeAxis breaks it by first ERROR line, pay-gw first).
        assertTrue(ui.scrubTo(axis.flipTimes.getValue("pay-gw")))
        assertEquals(listOf("pay-gw", "checkout"), ui.wavefront.crossed)
        assertEquals("wavefront: checkout", ui.frontierLabelText())
        assertEquals(-1.2f - 2.2f * 2f / 3f, ui.wavefrontZ(), 0.001f)
        assertTrue(ui.scrubTo(axis.axisEnd))
        assertEquals(1f, ui.scrubFraction, 0.001f)
        assertEquals(-3.4f, ui.wavefrontZ(), 0.001f)
        assertEquals("all recovered", ui.frontierLabelText())
        assertEquals("#4CC38A", ui.wavefrontColorHex())
    }

    @Test
    fun rerollChangesIncidentAndRestages() {
        val before = ui.version
        ui.rerollIncident()
        assertTrue(ui.version > before)
        assertEquals(1L, ui.currentGeneratedSeed)
        assertEquals("INC-1", ui.room.bundle.incidentId)
        assertEquals("C1", ui.ranking[0].causeId)
        assertEquals(86.0, ui.ranking[0].sharePercent, 0.01)
        assertNotNull(ui.staging)
        assertFalse(ui.collapseStaged)
        assertFalse(ui.fixVerified)
        ui.rerollIncident()
        assertEquals(2L, ui.currentGeneratedSeed)
        assertEquals("INC-2", ui.room.bundle.incidentId)
        assertEquals("C2", ui.ranking[0].causeId)
        assertEquals(69.5, ui.ranking[0].sharePercent, 0.01)
    }

    @Test
    fun stagingStepsAdvanceAndFinish() {
        ui.startStaging()
        val staging = ui.staging!!
        assertEquals(200, staging.counter)
        assertEquals(listOf(false, false, false), staging.pilesRevealed)
        assertTrue(staging.streamLines.isEmpty())
        ui.stagingCounterTo(87)
        assertEquals(87, ui.staging!!.counter)
        ui.stagingRevealPile(0)
        assertEquals(listOf(true, false, false), ui.staging!!.pilesRevealed)
        ui.stagingNextStreamLine()
        assertEquals(1, ui.staging!!.streamLines.size)
        assertTrue(ui.staging!!.streamLines[0].startsWith("L"))
        ui.finishStaging()
        assertNull(ui.staging)
        assertTrue(ui.collapseStaged)
        assertFalse(ui.shouldStage)
    }

    @Test
    fun cancelStagingRendersImmediately() {
        ui.startStaging()
        assertNotNull(ui.staging)
        ui.cancelStaging()
        assertNull(ui.staging)
        assertTrue(ui.collapseStaged)
        // A user action mid-staging cancels it too.
        ui.startStaging()
        ui.grab("C1")
        assertNull(ui.staging)
        assertTrue(ui.collapseStaged)
        assertEquals("C1", ui.grabbedCauseId)
    }

    @Test
    fun verifyLifecycleScrubsAndEndsVerified() {
        assertTrue(ui.grab("C1"))
        val span = ui.beginVerify()
        assertNotNull(span)
        assertTrue(ui.fixApplying)
        assertEquals("03:17:00", span!!.first.toString().substring(11, 19))
        assertEquals("03:21:30", span.second.toString().substring(11, 19))
        assertEquals("03:17:00", ui.clockText)
        ui.verifyProgress(0.5f)
        assertTrue(ui.clockText > "03:17:00" && ui.clockText < "03:21:30")
        ui.completeVerify()
        assertTrue(ui.fixVerified)
        assertFalse(ui.fixApplying)
        assertEquals("03:21:30", ui.clockText)
        // Already verified: no second run.
        assertNull(ui.beginVerify())
        // Release clears the verification.
        assertTrue(ui.releaseGrab())
        assertFalse(ui.fixVerified)
    }

    @Test
    fun servicePlacementsAreAMatchingCurvedRow() {
        val placements = ui.servicePlacements()
        assertEquals(6, placements.size)
        assertEquals(
            listOf("svc_pay-gw", "svc_checkout", "svc_inventory", "svc_auth", "svc_db", "svc_shipping"),
            placements.map { it.key },
        )
        // One matching curve at y ≈ 0.9m, pulled in (Build 7) so all
        // six fit the emulator's ~72° field of view — the old outer
        // slots (±2.0, −2.6) were off-frame.
        assertTrue(placements.all { it.y == 0.9f })
        assertEquals(
            listOf(-1.35f, -0.8f, -0.27f, 0.27f, 0.8f, 1.35f),
            placements.map { it.x },
        )
        assertEquals(
            listOf(-2.2f, -2.0f, -1.9f, -1.9f, -2.0f, -2.2f),
            placements.map { it.z },
        )
    }

    @Test
    fun causePlacementsArcTwoAndThree() {
        val placements = ui.causePlacements()
        // Concept 4: the window is the #1 verdict — no C1 mirror.
        assertEquals(listOf("C2", "C3"), placements.map { it.key })
        val c2 = placements.first { it.key == "C2" }
        val c3 = placements.first { it.key == "C3" }
        // Build 7 lower fan: below the window, fully in frame.
        assertEquals(-0.85f, c2.x, 0.001f)
        assertEquals(0.62f, c2.y, 0.001f)
        assertEquals(-1.9f, c2.z, 0.001f)
        assertEquals(0.85f, c2.scale, 0.001f)
        assertEquals(0.85f, c3.x, 0.001f)
        assertEquals(0.62f, c3.y, 0.001f)
        assertEquals(-1.9f, c3.z, 0.001f)
        assertEquals(0.7f, c3.scale, 0.001f)
        // A rejected cause leaves the room entirely.
        ui.reject("C3")
        assertEquals(listOf("C2"), ui.causePlacements().map { it.key })
    }

    @Test
    fun verifiedFrameIsCentrePanelPlusDimmedTopMirror() {
        assertNull(ui.verifyPanelPlacement())
        assertNull(ui.topCausePlacement())
        ui.grab("C1")
        ui.beginVerify()
        ui.completeVerify()
        assertTrue(ui.fixVerified)
        val verify = ui.verifyPanelPlacement()!!
        assertEquals(RoomUiState.VERIFY_PANEL_ID, verify.key)
        assertEquals(0f, verify.x, 0.001f)
        // Build 7: centre-LOW below the window (was 1.05, occluded).
        assertEquals(0.55f, verify.y, 0.001f)
        assertEquals(-2.0f, verify.z, 0.001f)
        val top = ui.topCausePlacement()!!
        assertEquals("top_C1", top.key)
        assertEquals(-1.15f, top.x, 0.001f)
        assertEquals(0.50f, top.y, 0.001f)
        assertEquals(-2.4f, top.z, 0.001f)
        // The other mirrors sit dimmed side by side lower-right.
        val others = ui.causePlacements()
        assertEquals(listOf("C2", "C3"), others.map { it.key })
        assertEquals(1.05f, others[0].x, 0.001f)
        assertEquals(1.45f, others[1].x, 0.001f)
        assertTrue(others.all { it.z == -2.6f && it.scale == 0.55f })
        // The collapse panel drops so it never collides with the
        // centre-low verify panel.
        val collapse = ui.collapsePanelPlacement()
        assertEquals(0.30f, collapse.y, 0.001f)
        assertEquals(-3.0f, collapse.z, 0.001f)
    }

    @Test
    fun railAndCollapsePanels() {
        // The scrub starts at the end of the axis: marker right.
        // Build 7: ±1.45m — the old ±1.8m sat off-frame.
        assertEquals(1.45f, ui.railMarkerX(), 0.001f)
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertEquals(-1.45f, ui.railMarkerX(), 0.001f)
        val labels = ui.railLabelPlacements()
        assertEquals(listOf(RoomUiState.RAIL_START_ID, RoomUiState.RAIL_END_ID), labels.map { it.key })
        assertEquals(-1.45f, labels[0].x, 0.001f)
        assertEquals(1.45f, labels[1].x, 0.001f)
        assertTrue(labels.all { it.y == 0.85f && it.z == -2.2f })
        val collapse = ui.collapsePanelPlacement()
        assertEquals(RoomUiState.COLLAPSE_PANEL_ID, collapse.key)
        assertEquals(0f, collapse.x, 0.001f)
        // Build 7: below the window (was 0.75 at z −3.2, occluded).
        assertEquals(0.38f, collapse.y, 0.001f)
        assertEquals(-2.6f, collapse.z, 0.001f)
        assertEquals("64 kept · 119 duplicate · 9 stale · 8 unrelated", ui.collapseCountsText())
    }

    @Test
    fun roomWordCountStaysAtOrBelowFiftyOne() {
        // Build 7 (v2): summaries (+7 per readable cause mirror) and
        // state words for all six services (+3). Initial frame:
        // C2 15 + C3 14 + services 12 + rail 2 + collapse 4 + frontier 2.
        assertEquals(49, ui.roomWordCount())
        assertTrue(ui.roomWordCount() <= 51)
        // Before the fault: "before the fault" (3) replaces "all recovered" (2).
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertEquals(50, ui.roomWordCount())
        // Verified frame: verify 9 + dimmed C1 5 + C2 8 + C3 7
        // (summaries dropped at scale 0.55, v2 06 style) + services 12
        // + rail 2 + collapse 4 + frontier 2.
        ui.scrubTo(ui.room.timeAxis.axisEnd)
        ui.grab("C1")
        ui.beginVerify()
        ui.completeVerify()
        assertEquals(49, ui.roomWordCount())
        assertTrue(ui.roomWordCount() <= 51)
    }

    @Test
    fun causeSummariesAreBundleTrueFragments() {
        // Near-verbatim fragments of real log lines (L058/L062,
        // L076/L133, L056/L057) — never invented.
        assertEquals("connect timeout after 30s · checkout upstream 504", ui.causeSummary("C1"))
        assertEquals("pool 38/40 in use · connection wait 850ms", ui.causeSummary("C2"))
        assertEquals("deploy finished clean · health checks 3/3 passing", ui.causeSummary("C3"))
    }

    @Test
    fun displayedEvidenceCuratedThenPulled() {
        val c1 = ui.displayedEvidence("C1")!!
        assertEquals("L055", c1.lineId)
        assertTrue(c1.text.startsWith("L055 03:13:58 deploy v2.14.3"))
        assertFalse(c1.pulled)
        val c2 = ui.displayedEvidence("C2")!!
        assertEquals("L133", c2.lineId)
        // Before any evidence is live, the card shows nothing.
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertNull(ui.displayedEvidence("C1"))
    }

    @Test
    fun observedRecoveryLinesAreDerivedNotInvented() {
        val lines = ui.observedRecoveryLines()
        assertTrue(lines.any { it.contains("all services OK") })
        assertTrue(lines.any { it.contains("200 —") })
        assertTrue(lines.any { it.startsWith("L200 ") })
        assertEquals("03:21", ui.lastLineClock())
        assertNotNull(ui.earliestAllOkTime())
    }

    @Test
    fun resetRestoresTheFullIncident() {
        ui.reject("C3")
        ui.grab("C1")
        ui.togglePulledLine("L055")
        ui.scrubTo(ui.room.timeAxis.axisStart)
        ui.reset()
        assertEquals(listOf("C1", "C2", "C3"), ui.ranking.map { it.causeId })
        assertNull(ui.grabbedCauseId)
        assertTrue(ui.excludedLineIds.isEmpty())
        assertEquals(1f, ui.scrubFraction, 0.001f)
        assertFalse(ui.fixVerified)
        assertFalse(ui.resetVisible)
    }
}
