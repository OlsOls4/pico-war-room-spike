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
        assertEquals("fault ahead", ui.frontierLabelText())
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
        // Loop 4: ±0.85 put C3's card off the right frame edge.
        assertEquals(-0.75f, c2.x, 0.001f)
        assertEquals(0.49f, c2.y, 0.001f) // Loop 9: mirrors down with the ribbon (round 2)
        assertEquals(-1.9f, c2.z, 0.001f)
        assertEquals(0.85f, c2.scale, 0.001f)
        assertEquals(0.75f, c3.x, 0.001f)
        assertEquals(0.49f, c3.y, 0.001f) // Loop 9: mirrors down with the ribbon (round 2)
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
        // Loop 16: 0.55 → 0.47 — the service filter row sits at
        // 0.60 (spans 0.5775–0.6225); 0.47 spans 0.43–0.51, clearing
        // it by ~39 px.
        assertEquals(0.47f, verify.y, 0.001f)
        assertEquals(-2.0f, verify.z, 0.001f)
        val top = ui.topCausePlacement()!!
        assertEquals("top_C1", top.key)
        // Loop 6: moved from (−1.15, 0.50) — the hanging tied node
        // disc kissed the mirror's top edge; 0.05m left + 0.08m down
        // clears it by ~50 px (see topCausePlacement). Loop 9 round 2:
        // the ribbon moved down, the tied disc hangs lower, and the
        // disc's bottom edge kissed the mirror's top again (4 px
        // overlap, harness caught it) — 0.42 → 0.38 restores ~26 px.
        assertEquals(-1.20f, top.x, 0.001f)
        assertEquals(0.38f, top.y, 0.001f)
        assertEquals(-2.4f, top.z, 0.001f)
        // Loop 10 — the other mirrors STACK vertically lower-right
        // at scale 0.80 (was dimmed side by side at 0.55, rendering
        // 655×37 px with ~5 px glyphs and #3 markedly fainter).
        val others = ui.causePlacements()
        assertEquals(listOf("C2", "C3"), others.map { it.key })
        assertEquals(1.15f, others[0].x, 0.001f)
        assertEquals(0.20f, others[0].y, 0.001f)
        assertEquals(1.15f, others[1].x, 0.001f)
        assertEquals(0.02f, others[1].y, 0.001f)
        assertTrue(others.all { it.z == -2.6f && it.scale == 0.80f })
        // The collapse panel drops so it never collides with the
        // centre-low verify panel. Loop 14 V-depth: verified z is
        // -2.2, not -3.0 — the done-frame mirror at -2.2 renders
        // clean and single; -3.0 minified its 1-2 px strokes into
        // the garbled strip.
        val collapse = ui.collapsePanelPlacement()
        assertEquals(0.30f, collapse.y, 0.001f)
        assertEquals(-2.2f, collapse.z, 0.001f)
    }

    @Test
    fun railAndCollapsePanels() {
        // The scrub starts at the end of the axis: marker right.
        // Build 7: ±1.45m — the old ±1.8m sat off-frame.
        assertEquals(1.45f, ui.railMarkerX(), 0.001f)
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertEquals(-1.45f, ui.railMarkerX(), 0.001f)
        val labels = ui.tickLabels()
        assertEquals(listOf(0f, 1f), labels.map { it.fraction })
        assertEquals(listOf("03:12", "03:21:30"), labels.map { it.text })
        val collapse = ui.collapsePanelPlacement()
        assertEquals(RoomUiState.COLLAPSE_PANEL_ID, collapse.key)
        assertEquals(0f, collapse.x, 0.001f)
        // Build 7: below the window (was 0.75 at z −3.2, occluded).
        // Loop 4: at z −2.6 it rendered as a 74×16 px speck.
        assertEquals(0.40f, collapse.y, 0.001f)
        assertEquals(-2.2f, collapse.z, 0.001f)
        assertEquals("64 kept · 119 duplicate · 9 stale · 8 unrelated", ui.collapseCountsText())
    }

    @Test
    fun roomWordCountStaysAtOrBelowFiftyOne() {
        // Loop 5 (Fault Ribbon): the ticks replace the old rail
        // labels word-for-word; the FAULT label (+1) and the playhead
        // clock (+1) are the only additions. Initial frame (Loop 9:
        // the mid mirrors dropped their summaries, −14; Loop 10 fix
        // round: the node state words dropped, −6; Build 20: the
        // mid mirrors dropped their tallies too, −4):
        // C2 6 + C3 5 + filter row 6 + ticks 2
        // + collapse 4 + frontier 2 = 25. (Loop 16: the node names
        // (−6), FAULT label (−1) and clock (−1) are out; the filter
        // row (+6) is in — net −2 from Build 20's 27.)
        assertEquals(25, ui.roomWordCount())
        assertTrue(ui.roomWordCount() <= 51)
        // Scrub start: "fault ahead" (2) keeps the count at 25.
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertEquals(25, ui.roomWordCount())
        // Verified frame: verify 9 + dimmed C1 5 + C2 6 + C3 5
        // (the closing #2/#3 are 2-line dimmed cards, so their
        // tallies are not displayed) + services 6
        // + ticks 2 + FAULT 1 + clock 1 + collapse 0 + frontier 0
        // (Loop 6: the frontier label is hidden once the fix is
        // verified — the verify panel carries the message. Loop 10:
        // the collapse mirror is hidden once verified too (Loop 8),
        // so its 4 numbers drop out. Loop 10 fix round: 45−4
        // (tallies) −6 (node state words) = 35. Loop 16: 35−2 = 33
        // (node names, FAULT label and clock out, filter row in).
        // Still under the cap.)
        ui.scrubTo(ui.room.timeAxis.axisEnd)
        ui.grab("C1")
        ui.beginVerify()
        ui.completeVerify()
        assertEquals(33, ui.roomWordCount())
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

    // -- Loop 5: Agent Investigator wiring (tests 10–14, plan §4.3) ----

    @Test
    fun agentActions_startPauseResumeStopAndStepsAppendInOrder() {
        ui.startStaging()
        ui.finishStaging()
        assertTrue(ui.collapseStaged)
        val v0 = ui.version
        ui.startAgent()
        assertTrue(ui.agentRunning)
        assertFalse(ui.agentPaused)
        assertFalse(ui.agentDone)
        assertEquals(1, ui.agentRunId)
        assertTrue(ui.version > v0)
        // Steps append in order, each bumping version.
        val step1 = AgentStep(1, "03:21:30", AgentActionVerb.SENSE, "C1 82.9%", "Working hypothesis: C1.")
        val step2 = AgentStep(2, "03:21:30", AgentActionVerb.PULLED, "C3 5.93 → 0.93", "L055 was C3's evidence.")
        val v1 = ui.version
        ui.agentStep(step1)
        assertEquals(listOf(step1), ui.agentSteps)
        assertTrue(ui.version > v1)
        val v2 = ui.version
        ui.agentStep(step2)
        assertEquals(listOf(step1, step2), ui.agentSteps)
        assertTrue(ui.version > v2)
        // Pause / resume.
        val v3 = ui.version
        ui.pauseAgent()
        assertTrue(ui.agentPaused)
        assertTrue(ui.agentRunning)
        assertTrue(ui.version > v3)
        val v4 = ui.version
        ui.resumeAgent()
        assertFalse(ui.agentPaused)
        assertTrue(ui.agentRunning)
        assertTrue(ui.version > v4)
        // Stop. The trace persists after the run ends.
        val v5 = ui.version
        ui.stopAgent()
        assertFalse(ui.agentRunning)
        assertFalse(ui.agentPaused)
        assertTrue(ui.agentDone)
        assertTrue(ui.version > v5)
        assertEquals(listOf(step1, step2), ui.agentSteps)
    }

    @Test
    fun rotationSurvivesAgentState_pausePreservesTraceAndResumeContinues() {
        // Loop 7 (bounded Technical item): rotation is code-only with
        // no test until now. The agent state lives in RoomUiState
        // (held by the ViewModel/Application, retained across a
        // config change) — not in a Composable's remember — so a
        // rotation must preserve the trace and the run, pausing it
        // (the AgentDriver's CancellationException handler calls
        // pauseAgent) so the user resumes explicitly. This test drives
        // exactly that sequence: run two steps, rotate (pause), resume.
        ui.startStaging()
        ui.finishStaging()
        ui.startAgent()
        val sense = ui.agentInvestigator.begin(ui.agentSnapshot())
        ui.agentStep(sense)
        val step2 = AgentStep(2, "03:21:30", AgentActionVerb.PULLED, "C3 5.93 → 0.93", "L055 was C3's evidence.")
        ui.agentStep(step2)
        assertEquals(listOf(sense, step2), ui.agentSteps)
        assertTrue(ui.agentRunning)
        assertFalse(ui.agentPaused)
        // The driver sets a cursor label before a scrub step; a
        // rotation must clear it (it belongs to the in-flight step).
        ui.setAgentCursor("TESTING C3")
        assertEquals("TESTING C3", ui.agentCursorLabel)
        val runId = ui.agentRunId
        // --- rotation: the driver is cancelled, pauseAgent() runs ---
        ui.pauseAgent()
        // The trace and the run survive; only the pause flag and the
        // in-flight cursor change.
        assertEquals(listOf(sense, step2), ui.agentSteps)
        assertTrue(ui.agentRunning)
        assertTrue(ui.agentPaused)
        assertFalse(ui.agentDone)
        assertEquals(runId, ui.agentRunId)
        assertNull(ui.agentCursorLabel)
        // The investigator itself holds only the SENSE step from
        // begin() (step2 was mirrored to the UI trace via agentStep,
        // as the driver does after observe — it is not a second
        // investigator step). Both traces survive the rotation.
        assertEquals(1, ui.agentInvestigator.steps.size)
        // Resume continues the same run (same run id, trace intact).
        ui.resumeAgent()
        assertFalse(ui.agentPaused)
        assertTrue(ui.agentRunning)
        assertEquals(runId, ui.agentRunId)
        assertEquals(listOf(sense, step2), ui.agentSteps)
        // A second rotation mid-run is the same shape (idempotent).
        ui.pauseAgent()
        assertTrue(ui.agentPaused)
        assertEquals(listOf(sense, step2), ui.agentSteps)
        ui.resumeAgent()
        assertFalse(ui.agentPaused)
        ui.stopAgent()
        assertTrue(ui.agentDone)
        assertEquals(listOf(sense, step2), ui.agentSteps)
    }

    @Test
    fun rotationCancelsVerifyAndLeavesStateConsistent() {
        // Rotation cancels an in-flight verify (the driver is
        // cancelled; cancelVerify() runs) — the fix is neither
        // applying nor verified, and a fresh verify can start.
        ui.startStaging()
        ui.finishStaging()
        assertTrue(ui.grab("C1"))
        assertNotNull(ui.beginVerify())
        assertTrue(ui.fixApplying)
        assertFalse(ui.fixVerified)
        // --- rotation ---
        ui.cancelVerify()
        assertFalse(ui.fixApplying)
        assertFalse(ui.fixVerified)
        // The state is consistent: a fresh verify starts cleanly.
        assertNotNull(ui.beginVerify())
        assertTrue(ui.fixApplying)
        ui.completeVerify()
        assertTrue(ui.fixVerified)
        assertFalse(ui.fixApplying)
    }

    @Test
    fun excludeLineIdempotent_callingTwiceLeavesLineExcluded() {
        assertTrue(ui.excludedLineIds.isEmpty())
        assertTrue(ui.excludeLine("L055"))
        assertEquals(setOf("L055"), ui.excludedLineIds)
        // Calling again is a no-op (does not toggle back).
        assertFalse(ui.excludeLine("L055"))
        assertEquals(setOf("L055"), ui.excludedLineIds)
        // Contrast: togglePulledLine WOULD restore it.
        ui.togglePulledLine("L055")
        assertTrue(ui.excludedLineIds.isEmpty())
    }

    @Test
    fun rerollIncidentClearsAgentState() {
        ui.startStaging()
        ui.finishStaging()
        ui.startAgent()
        // Drive one investigator step (appends to the investigator's
        // trace) and mirror it to the UI trace (as the AgentDriver does).
        val sense = ui.agentInvestigator.begin(ui.agentSnapshot())
        ui.agentStep(sense)
        assertEquals(1, ui.agentInvestigator.steps.size)
        assertEquals(1, ui.agentSteps.size)
        assertTrue(ui.agentRunning)
        ui.rerollIncident()
        assertFalse(ui.agentRunning)
        assertFalse(ui.agentPaused)
        assertFalse(ui.agentDone)
        assertTrue(ui.agentSteps.isEmpty())
        assertTrue(ui.agentInvestigator.steps.isEmpty())
        assertFalse(ui.agentInvestigator.done)
        assertEquals(null, ui.agentInvestigator.workingHypothesis)
    }

    @Test
    fun agentWaitsForStaging_startAgentIsNoopUntilCollapseStaged() {
        // Fresh ui: collapseStaged is false (staging has not run).
        assertFalse(ui.collapseStaged)
        val v0 = ui.version
        ui.startAgent()
        assertFalse("startAgent must be a no-op until collapseStaged", ui.agentRunning)
        assertEquals(0, ui.agentRunId)
        assertEquals(v0, ui.version)
        // Once staging finishes, startAgent works.
        ui.startStaging()
        ui.finishStaging()
        assertTrue(ui.collapseStaged)
        ui.startAgent()
        assertTrue(ui.agentRunning)
        assertEquals(1, ui.agentRunId)
    }

    // -- Loop 5 auto-start (fires once after staging) ----------------

    @Test
    fun autoStart_firesOnceAfterStaging() {
        // Before staging, auto-start is a no-op and does not consume
        // the one shot.
        assertFalse(ui.collapseStaged)
        assertFalse(ui.tryAutoStartAgent())
        assertFalse(ui.agentRunning)
        assertFalse(ui.agentAutoStartDone)
        // Once staging finishes, the first call starts the agent.
        ui.startStaging()
        ui.finishStaging()
        assertTrue(ui.collapseStaged)
        assertTrue(ui.tryAutoStartAgent())
        assertTrue(ui.agentRunning)
        assertFalse(ui.agentPaused)
        assertFalse(ui.agentDone)
        assertTrue(ui.agentAutoStartDone)
        // A second call is a no-op (fires once per incident).
        assertFalse(ui.tryAutoStartAgent())
        assertTrue(ui.agentRunning)
    }

    @Test
    fun autoStart_doesNotFireBeforeStaging() {
        assertFalse(ui.collapseStaged)
        assertFalse(ui.tryAutoStartAgent())
        assertFalse(ui.agentRunning)
        assertEquals(0, ui.agentRunId)
        // Still armed: staging then fires.
        ui.startStaging()
        ui.finishStaging()
        assertTrue(ui.tryAutoStartAgent())
        assertTrue(ui.agentRunning)
    }

    @Test
    fun autoStart_doesNotRefireAfterManualStop() {
        ui.startStaging()
        ui.finishStaging()
        assertTrue(ui.tryAutoStartAgent())
        assertTrue(ui.agentRunning)
        // Manual STOP ends the run; auto-start must not restart it.
        ui.stopAgent()
        assertFalse(ui.agentRunning)
        assertTrue(ui.agentDone)
        assertFalse(ui.tryAutoStartAgent())
        assertFalse(ui.agentRunning)
        // Manual RUN still works after a stop.
        ui.startAgent()
        assertTrue(ui.agentRunning)
        assertFalse(ui.agentDone)
        // ...and stopping again does not re-arm auto-start either.
        ui.stopAgent()
        assertFalse(ui.tryAutoStartAgent())
    }

    @Test
    fun autoStart_rearmsOnReroll() {
        ui.startStaging()
        ui.finishStaging()
        assertTrue(ui.tryAutoStartAgent())
        assertTrue(ui.agentRunning)
        // Re-roll clears the agent and re-stages; auto-start is
        // re-armed for the new incident.
        ui.rerollIncident()
        assertFalse(ui.agentRunning)
        assertFalse(ui.agentDone)
        assertFalse(ui.collapseStaged)
        assertFalse(ui.agentAutoStartDone)
        // Before the new staging finishes, auto-start is a no-op.
        assertFalse(ui.tryAutoStartAgent())
        // Once the new incident stages, it fires again.
        ui.finishStaging()
        assertTrue(ui.collapseStaged)
        assertTrue(ui.tryAutoStartAgent())
        assertTrue(ui.agentRunning)
    }

    @Test
    fun autoStart_doesNotFireWhileRunning() {
        ui.startStaging()
        ui.finishStaging()
        // Manual RUN first: auto-start must not disturb a running agent.
        ui.startAgent()
        assertTrue(ui.agentRunning)
        assertFalse(ui.tryAutoStartAgent())
        assertTrue(ui.agentRunning)
        assertEquals(1, ui.agentRunId)
    }

    @Test
    fun roomWordCountUnaffectedByAgentTrace() {
        // The trace is in the window (panel), not the room —
        // roomWordCount counts room placements only, so it must stay
        // ≤ 51 with a full agent trace present. (Loop 9: 37 — the
        // mid mirrors dropped their summaries. Loop 10 fix round:
        // 31 — the node state words dropped. Build 20: 27 — the
        // mid mirrors dropped their tallies. Loop 16: 25 — the node
        // names, FAULT label and clock dropped; the filter row adds 6.)
        assertEquals(25, ui.roomWordCount())
        ui.startStaging()
        ui.finishStaging()
        ui.startAgent()
        val steps = listOf(
            AgentStep(1, "03:21:30", AgentActionVerb.SENSE, "C1 82.9%", "Working hypothesis: C1."),
            AgentStep(2, "03:21:30", AgentActionVerb.PULLED, "C3 5.93 → 0.93", "L055 was C3's evidence."),
            AgentStep(3, "03:14:20", AgentActionVerb.TESTED, "db ok", "C2 weak."),
            AgentStep(4, "03:14:00", AgentActionVerb.SCRUBBED, "pay-gw → checkout", "Causal order confirms C1."),
            AgentStep(5, "03:14:00", AgentActionVerb.TESTED, "spike 38.14", "Spike is real."),
            AgentStep(6, "03:14:00", AgentActionVerb.GRABBED, "C1 87.5%", "Root cause C1."),
            AgentStep(7, "03:21:30", AgentActionVerb.VERIFIED, "Services recover.", "FIX VERIFIED."),
            AgentStep(8, "03:21:30", AgentActionVerb.CONCLUDED, "Root cause C1.", "Investigation complete."),
        )
        for (step in steps) ui.agentStep(step)
        assertEquals(8, ui.agentSteps.size)
        assertEquals(25, ui.roomWordCount()) // Loop 9: was 51 (rest count, trace adds no room words)
        assertTrue(ui.roomWordCount() <= 51)
    }
}
