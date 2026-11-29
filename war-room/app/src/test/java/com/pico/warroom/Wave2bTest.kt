package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Loop 1, Wave 2b — "Pull the pin" + "New incident" re-roll.
 * NEW tests only (plus the one allowed correction in TriageStateTest:64).
 *
 * Pull-the-pin acceptance numbers are Judge A's verified evidence on
 * the real 4815 bundle (SYNTHESIS.md, Rank 2): pulling L055 kills C3
 * 5.93 -> 0.93 (share 6.2% -> 1.0%); excluding all gateway-error
 * lines flips the ranking to C2 #1 at 91.3%. Both are reproduced here
 * through the real scorer + the real bundle — no mocks.
 *
 * One semantics note the numbers force: a pulled line is gone from
 * the scorer's view of the incident entirely — it cannot support,
 * contradict, pin, or drive the error-rate spike. Excluding it from
 * support/contradict/pinned alone does NOT reproduce the flip (C1
 * keeps its spike and stays #1 at 76.2%); only full removal flips
 * the ranking to C2 at 91.3%. The collapse accounting is computed
 * from the full bundle either way — the collapse already happened.
 */
class Wave2bTest {

    private fun load4815(): IncidentBundle {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        return IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
    }

    /** All in-window ERROR lines from the gateway path (pay-gw + checkout). */
    private fun gatewayErrorLineIds(bundle: IncidentBundle): Set<String> =
        bundle.logLines
            .filter {
                it.service in setOf("pay-gw", "checkout") && it.level == "ERROR" &&
                    it.timestamp >= bundle.windowStart && it.timestamp < bundle.windowEnd
            }.map { it.id }.toSet()

    // ---- Pull the pin: scorer level ----

    @Test
    fun pullingL055KillsC3() {
        val bundle = load4815()
        val result = Scorer.scoreBundle(bundle, excludedLineIds = setOf("L055"))
        assertEquals(listOf("C1", "C2", "C3"), result.ranking.map { it.causeId })

        val c3 = result.ranking.first { it.causeId == "C3" }
        assertEquals(0.93, c3.score, 0.001)
        assertEquals(1.0, c3.sharePercent, 0.001)

        // The other causes do not move: L055 never matched C1's
        // patterns, and C2 does not touch it.
        val c1 = result.ranking.first { it.causeId == "C1" }
        assertEquals(79.78, c1.score, 0.001)
        assertEquals(87.5, c1.sharePercent, 0.001)
        val c2 = result.ranking.first { it.causeId == "C2" }
        assertEquals(10.5, c2.score, 0.001)
        assertEquals(11.5, c2.sharePercent, 0.001)

        // The pulled line is gone from C3's pinned evidence.
        assertFalse(c3.pinnedEvidence.contains("L055"))
        assertEquals(1, c3.pinnedMatched)

        // The collapse already happened: accounting untouched.
        assertEquals(64, result.collapse.keptLines)
        assertEquals(119, result.collapse.discardedDuplicate)
        assertEquals(9, result.collapse.discardedStale)
        assertEquals(8, result.collapse.discardedUnrelated)
        assertEquals("200 lines -> 3 causes", result.collapse.label)
    }

    @Test
    fun excludingAllGatewayErrorLinesFlipsRankingToC2() {
        val bundle = load4815()
        val excluded = gatewayErrorLineIds(bundle)
        // 41 pay-gw connect-timeout ERRORs + 7 checkout upstream-504s
        // + 4 checkout 502s = the whole gateway error surface.
        assertEquals(52, excluded.size)
        val result = Scorer.scoreBundle(bundle, excludedLineIds = excluded)
        assertEquals("C2", result.ranking[0].causeId)
        assertEquals(10.5, result.ranking[0].score, 0.001)
        assertEquals(91.3, result.ranking[0].sharePercent, 0.001)
        assertEquals(0.5, result.ranking[1].score, 0.001)
        assertEquals(4.3, result.ranking[1].sharePercent, 0.001)
        assertEquals(0.5, result.ranking[2].score, 0.001)
        assertEquals(4.3, result.ranking[2].sharePercent, 0.001)
        // Collapse accounting still the original collapse.
        assertEquals(64, result.collapse.keptLines)
        assertEquals("200 lines -> 3 causes", result.collapse.label)
    }

    @Test
    fun excludingC1SupportLinesGivesTheSameFlip() {
        // Cross-check: the 48 lines matching C1's own support patterns
        // (41 timeouts + 7 upstream 504s) flip the ranking identically —
        // the extra 4 checkout 502s match no cause pattern and touch no
        // linked service, so they cannot move any score.
        val bundle = load4815()
        val excluded = Scorer.supportLines(bundle, "C1").map { it.id }.toSet()
        assertEquals(48, excluded.size)
        val result = Scorer.scoreBundle(bundle, excludedLineIds = excluded)
        assertEquals("C2", result.ranking[0].causeId)
        assertEquals(91.3, result.ranking[0].sharePercent, 0.001)
        assertEquals(0.5, result.ranking[1].score, 0.001)
        assertEquals(0.5, result.ranking[2].score, 0.001)
    }

    @Test
    fun lineExclusionIsPureAndAnUnknownIdIsANoop() {
        val bundle = load4815()
        val baseline = Scorer.scoreBundle(bundle)
        // Empty set == no exclusion.
        assertEquals(baseline, Scorer.scoreBundle(bundle, excludedLineIds = emptySet()))
        // Unknown line id changes nothing.
        assertEquals(baseline, Scorer.scoreBundle(bundle, excludedLineIds = setOf("L999")))
        // Deterministic: same exclusion, same result.
        val pulled = Scorer.scoreBundle(bundle, excludedLineIds = setOf("L055"))
        assertEquals(pulled, Scorer.scoreBundle(bundle, excludedLineIds = setOf("L055")))
        assertNotEquals(baseline, pulled)
        // Exclusion composes with cause rejection.
        val both = Scorer.scoreBundle(
            bundle, rejectedIds = setOf("C3"), excludedLineIds = setOf("L055"),
        )
        assertEquals(listOf("C1", "C2"), both.ranking.map { it.causeId })
    }

    // ---- Pull the pin: RoomState level (the UI-facing state) ----

    @Test
    fun roomStatePullThePinReranksAndHeadlineFollowsPinnedLines() {
        val state = RoomState(load4815())
        assertEquals("200 lines -> 3 causes", state.collapseLabel)

        // Pull L055: C3 collapses to 0.93 / 1.0%, but it still has L058
        // pinned, so the headline still counts 3 causes.
        assertTrue(state.toggleExcludedLine("L055"))
        assertEquals(setOf("L055"), state.excludedLineIds)
        val c3 = state.ranking.first { it.causeId == "C3" }
        assertEquals(0.93, c3.score, 0.001)
        assertEquals(1.0, c3.sharePercent, 0.001)
        assertEquals("200 lines -> 3 causes", state.collapseLabel)
        assertEquals(64, state.collapse.keptLines)

        // Pull L058 too: C3 now has zero pinned lines standing, so the
        // headline drops it — "200 lines -> 2 causes".
        assertTrue(state.toggleExcludedLine("L058"))
        assertEquals("200 lines -> 2 causes", state.collapseLabel)

        // Toggle again re-includes the line: C3 has a standing pinned
        // line (L055) again, so the headline counts 3 causes — even
        // though its score is still floored while L058 stays out.
        assertFalse(state.toggleExcludedLine("L055"))
        assertEquals(setOf("L058"), state.excludedLineIds)
        assertEquals("200 lines -> 3 causes", state.collapseLabel)
        assertEquals(0.5, state.ranking.first { it.causeId == "C3" }.score, 0.001)
        assertFalse(state.toggleExcludedLine("L058"))
        assertTrue(state.excludedLineIds.isEmpty())
        assertEquals("200 lines -> 3 causes", state.collapseLabel)
        assertEquals(5.93, state.ranking.first { it.causeId == "C3" }.score, 0.001)
    }

    @Test
    fun roomStateExcludeUnknownLineIsNoopAndResetClearsExclusions() {
        val state = RoomState(load4815())
        assertFalse(state.toggleExcludedLine("L999"))
        assertTrue(state.excludedLineIds.isEmpty())
        assertTrue(state.toggleExcludedLine("L055"))
        state.reset()
        assertTrue(state.excludedLineIds.isEmpty())
        assertEquals("200 lines -> 3 causes", state.collapseLabel)
        assertEquals(82.9, state.ranking[0].sharePercent, 0.001)
    }

    @Test
    fun snapshotPreservesPulledLines() {
        val state = RoomState(load4815())
        assertTrue(state.reject("C3"))
        assertTrue(state.grab("C1"))
        assertTrue(state.toggleExcludedLine("L055"))
        val snapshot = state.snapshot()
        assertEquals(listOf("L055"), snapshot.excludedLineIds)

        val other = RoomState(state.bundle)
        other.restore(snapshot)
        assertEquals(listOf("L055"), other.excludedLineIds.toList())
        assertEquals(state.ranking, other.ranking)
        assertEquals(state.collapseLabel, other.collapseLabel)
        assertEquals("C1", other.grabbedCauseId)
    }

    // ---- New incident: the UI-facing load path ----

    @Test
    fun loadingGeneratedBundlesIntoRoomStateGivesDifferentTopCauses() {
        // This is exactly what the "New incident" button does: generate
        // a seed, build a RoomState from it, read the ranking.
        // Seed 1 -> C1 86.0%; seed 2 -> C2 69.5% (Wave 1 numbers).
        val first = RoomState(IncidentGenerator.generate(1L))
        assertEquals("INC-1", first.bundle.incidentId)
        assertEquals(1L, first.bundle.seed)
        assertEquals(200, first.bundle.logLines.size)
        assertEquals("C1", first.ranking[0].causeId)
        assertEquals(86.0, first.ranking[0].sharePercent, 0.001)
        assertEquals("200 lines -> 3 causes", first.collapseLabel)

        val second = RoomState(IncidentGenerator.generate(2L))
        assertEquals("INC-2", second.bundle.incidentId)
        assertEquals(2L, second.bundle.seed)
        assertEquals("C2", second.ranking[0].causeId)
        assertEquals(69.5, second.ranking[0].sharePercent, 0.001)
        assertEquals("C2", second.bundle.groundTruthCauseId)
        assertEquals("200 lines -> 3 causes", second.collapseLabel)

        assertNotEquals(first.ranking[0].causeId, second.ranking[0].causeId)
        // Different pinned evidence, not just a different label.
        val pinned1 = first.bundle.causes.first { it.id == "C1" }.pinnedEvidence.toSet()
        val pinned2 = second.bundle.causes.first { it.id == "C2" }.pinnedEvidence.toSet()
        assertNotEquals(pinned1, pinned2)
    }

    @Test
    fun generatedRoomStateHasWorkingFixForItsTopCause() {
        // The re-rolled incident must still support the grab -> fix
        // path: its fix addresses its own #1 (the true cause).
        val state = RoomState(IncidentGenerator.generate(2L))
        assertEquals("C2", state.fixCauseId)
        assertTrue(state.grab("C2"))
        assertTrue(state.fixPanel != null)
        // Collapse accounting still sums to 200 on a generated bundle
        // (kept is 61 on this DB-template seed, not 4815's 64 — the
        // kept count varies by template; only the sum is invariant).
        val collapse = state.collapse
        assertEquals(
            200,
            collapse.keptLines + collapse.discardedDuplicate +
                collapse.discardedStale + collapse.discardedUnrelated,
        )
    }
}
