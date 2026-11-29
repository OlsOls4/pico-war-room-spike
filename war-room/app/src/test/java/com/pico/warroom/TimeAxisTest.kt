package com.pico.warroom

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * W4 tests: the time axis as a genuine state change.
 *
 * Every expected value below is derived from the frozen bundle
 * (incident-4815.json) — service_states snapshots, log-line timestamps
 * and the scorer's own pattern lists — and was checked against the
 * bundle with Python before being written here. No timestamp is
 * invented: the axis runs from the first log line (03:12:00) to the
 * last (03:21:30, "checkout recovering — 03:21").
 */
class TimeAxisTest {

    private lateinit var bundle: IncidentBundle
    private lateinit var axis: TimeAxis
    private lateinit var room: RoomState

    private fun t(hhmmss: String): Instant =
        Instant.parse("2026-11-26T$hhmmss" + "Z")

    @Before
    fun setUp() {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        bundle = IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
        axis = TimeAxis(bundle)
        room = RoomState(bundle)
    }

    // ---- Axis bounds (derived from the log lines) ----

    @Test
    fun axisRunsFirstToLastLogLine() {
        assertEquals(t("03:12:00"), axis.axisStart)
        assertEquals(t("03:21:30"), axis.axisEnd)
    }

    // ---- Service states (service_states snapshots, step function) ----

    @Test
    fun payGwGoesDownDegradedRecoveringOk() {
        assertEquals(ServiceState.OK, axis.stateAt("pay-gw", t("03:13:00")))
        assertEquals(ServiceState.DOWN, axis.stateAt("pay-gw", t("03:14:00")))
        assertEquals(ServiceState.DOWN, axis.stateAt("pay-gw", t("03:16:30")))
        assertEquals(ServiceState.DEGRADED, axis.stateAt("pay-gw", t("03:17:00")))
        assertEquals(ServiceState.DEGRADED, axis.stateAt("pay-gw", t("03:19:59")))
        assertEquals(ServiceState.RECOVERING, axis.stateAt("pay-gw", t("03:20:00")))
        assertEquals(ServiceState.OK, axis.stateAt("pay-gw", t("03:21:00")))
    }

    @Test
    fun checkoutDegradesBeforeItGoesDown() {
        assertEquals(ServiceState.DEGRADED, axis.stateAt("checkout", t("03:14:00")))
        assertEquals(ServiceState.DOWN, axis.stateAt("checkout", t("03:15:00")))
        assertEquals(ServiceState.DOWN, axis.stateAt("checkout", t("03:16:59")))
        assertEquals(ServiceState.DEGRADED, axis.stateAt("checkout", t("03:19:00")))
        assertEquals(ServiceState.RECOVERING, axis.stateAt("checkout", t("03:20:30")))
        assertEquals(ServiceState.OK, axis.stateAt("checkout", t("03:21:30")))
    }

    @Test
    fun inventoryDipsOnlyAt0316() {
        assertEquals(ServiceState.OK, axis.stateAt("inventory", t("03:15:00")))
        assertEquals(ServiceState.DEGRADED, axis.stateAt("inventory", t("03:16:00")))
        assertEquals(ServiceState.DEGRADED, axis.stateAt("inventory", t("03:16:59")))
        assertEquals(ServiceState.OK, axis.stateAt("inventory", t("03:17:00")))
    }

    @Test
    fun healthyServicesNeverFlip() {
        for (service in listOf("shipping", "db", "auth")) {
            assertEquals(ServiceState.OK, axis.stateAt(service, t("03:15:00")))
            assertEquals(ServiceState.OK, axis.stateAt(service, t("03:21:30")))
        }
    }

    @Test
    fun statesAt031430() {
        val states = axis.statesAt(t("03:14:30"))
        assertEquals(ServiceState.DOWN, states["pay-gw"])
        assertEquals(ServiceState.DEGRADED, states["checkout"])
        assertEquals(ServiceState.OK, states["inventory"])
        assertEquals(ServiceState.OK, states["db"])
        assertEquals(ServiceState.OK, states["auth"])
        assertEquals(ServiceState.OK, states["shipping"])
        assertEquals(6, states.size)
    }

    @Test
    fun statesAtEndAreAllOk() {
        assertTrue(axis.allOkAt(t("03:21:00")))
        assertTrue(axis.allOkAt(t("03:21:30")))
        assertFalse(axis.allOkAt(t("03:14:30")))
        assertFalse(axis.allOkAt(t("03:20:00")))
    }

    // ---- The causal chain (wavefront order) ----

    @Test
    fun causalOrderIsPayGwCheckoutInventory() {
        // pay-gw and checkout both flip at 03:14:00; the tie breaks on
        // first ERROR line — pay-gw 03:14:07 before checkout 03:14:11.
        // inventory flips at 03:16 with zero ERROR lines: only
        // service_states flips a service, never error counts.
        assertEquals(listOf("pay-gw", "checkout", "inventory"), axis.causalOrder)
        assertEquals(t("03:14:00"), axis.flipTimes["pay-gw"])
        assertEquals(t("03:14:00"), axis.flipTimes["checkout"])
        assertEquals(t("03:16:00"), axis.flipTimes["inventory"])
        assertNull(axis.flipTimes["db"])
        assertNull(axis.flipTimes["auth"])
        assertEquals(t("03:14:07"), axis.firstErrorTime("pay-gw"))
        assertEquals(t("03:14:11"), axis.firstErrorTime("checkout"))
        assertNull(axis.firstErrorTime("inventory"))
        assertEquals(t("03:13:10"), axis.firstErrorTime("auth"))
    }

    @Test
    fun wavefrontBeforeTheFault() {
        val wave = axis.wavefrontAt(t("03:13:00"))
        assertEquals(emptyList<String>(), wave.crossed)
        assertNull(wave.frontier)
        assertEquals("pay-gw" to t("03:14:00"), wave.next)
        assertEquals(0.0, wave.positionFraction, 0.001)
    }

    @Test
    fun wavefrontCrossesPayGwAndCheckoutInTheSameMinute() {
        // Both flip at 03:14:00 — pay-gw goes DOWN, checkout DEGRADES.
        // The wavefront crosses two services at once; what moves next
        // is checkout worsening (degraded -> down at 03:15) and then
        // inventory degrading at 03:16.
        assertEquals(emptyList<String>(), axis.wavefrontAt(t("03:13:59")).crossed)

        val at1400 = axis.wavefrontAt(t("03:14:00"))
        assertEquals(listOf("pay-gw", "checkout"), at1400.crossed)
        assertEquals("checkout", at1400.frontier)
        assertEquals("inventory" to t("03:16:00"), at1400.next)
        assertEquals(2.0 / 3.0, at1400.positionFraction, 0.001)

        val at1430 = axis.wavefrontAt(t("03:14:30"))
        assertEquals(listOf("pay-gw", "checkout"), at1430.crossed)
        assertEquals("checkout", at1430.frontier)
        assertEquals(ServiceState.DEGRADED, axis.stateAt("checkout", t("03:14:30")))
        assertEquals("inventory" to t("03:16:00"), at1430.next)
        assertEquals(2.0 / 3.0, at1430.positionFraction, 0.001)

        val at1530 = axis.wavefrontAt(t("03:15:30"))
        assertEquals(listOf("pay-gw", "checkout"), at1530.crossed)
        assertEquals("checkout", at1530.frontier)
        // No new service crossed, but the wavefront deepened: checkout
        // is DOWN now, not just degraded.
        assertEquals(ServiceState.DOWN, axis.stateAt("checkout", t("03:15:30")))
        assertEquals("inventory" to t("03:16:00"), at1530.next)

        val at1630 = axis.wavefrontAt(t("03:16:30"))
        assertEquals(listOf("pay-gw", "checkout", "inventory"), at1630.crossed)
        assertEquals("inventory", at1630.frontier)
        assertNull(at1630.next)
        assertEquals(1.0, at1630.positionFraction, 0.001)
    }

    // ---- Live evidence (scorer patterns, timestamp-filtered) ----

    @Test
    fun liveSupportGrowsAsTheFaultHappens() {
        // Before the fault nothing supports any cause.
        assertEquals(0, axis.liveSupport("C1", t("03:12:00")))
        assertEquals(0, axis.liveSupport("C2", t("03:12:00")))
        assertEquals(0, axis.liveSupport("C3", t("03:12:00")))
        assertEquals(0, axis.liveSupport("C1", t("03:13:00")))
        // The deploy line (L055, 03:13:58) is C3's first evidence.
        assertEquals(1, axis.liveSupport("C3", t("03:13:58")))
        assertEquals(0, axis.liveSupport("C1", t("03:13:58")))
        // The first timeout (L058, 03:14:07) supports C1 — and C3 too:
        // its message is also the "first ERROR after deploy".
        assertEquals(1, axis.liveSupport("C1", t("03:14:07")))
        assertEquals(2, axis.liveSupport("C3", t("03:14:07")))
        assertEquals(5, axis.liveSupport("C1", t("03:14:11")))
        assertEquals(24, axis.liveSupport("C1", t("03:14:30")))
        assertEquals(1, axis.liveSupport("C2", t("03:14:30")))
        assertEquals(2, axis.liveSupport("C3", t("03:14:30")))
        assertEquals(47, axis.liveSupport("C1", t("03:15:00")))
        assertEquals(2, axis.liveSupport("C2", t("03:15:00")))
        assertEquals(48, axis.liveSupport("C1", t("03:16:00")))
        assertEquals(4, axis.liveSupport("C2", t("03:16:00")))
    }

    @Test
    fun liveSupportAtEndEqualsFullSupport() {
        // Scrubbing to the end shows the full incident: live counts
        // equal the ranking's support totals (48 / 4 / 2).
        assertEquals(48, axis.liveSupport("C1", t("03:21:30")))
        assertEquals(4, axis.liveSupport("C2", t("03:21:30")))
        assertEquals(2, axis.liveSupport("C3", t("03:21:30")))
    }

    @Test
    fun livePinnedIsInTimeOrder() {
        // C1's first pinned line is the shared deploy line L055.
        assertEquals(listOf("L055"), axis.livePinned("C1", t("03:13:58")))
        assertEquals(listOf("L055", "L058"), axis.livePinned("C1", t("03:14:07")))
        val at1430 = axis.livePinned("C1", t("03:14:30"))
        assertEquals(25, at1430.size)
        assertEquals("L055", at1430.first())
        assertEquals("L087", at1430.last())
        // 49 pinned ids in total: 41 timeout lines + 7 checkout 504s +
        // the shared deploy line L055 (the ranking's support total is
        // 48 because L055 matches no C1 support pattern).
        assertEquals(49, axis.livePinned("C1", t("03:21:30")).size)
        // C2's first pinned line is the pool line L076 (03:14:20).
        assertEquals(listOf("L076"), axis.livePinned("C2", t("03:14:30")))
        assertEquals(4, axis.livePinned("C2", t("03:21:30")).size)
        // C3 shares L055 with C1 — the shared line is shown on both.
        assertEquals(listOf("L055"), axis.livePinned("C3", t("03:13:58")))
        assertEquals(listOf("L055", "L058"), axis.livePinned("C3", t("03:14:07")))
        assertEquals(2, axis.livePinned("C3", t("03:21:30")).size)
    }

    @Test
    fun liveContradictGrowsToo() {
        assertEquals(0, axis.liveContradict("C1", t("03:14:29")))
        assertEquals(1, axis.liveContradict("C1", t("03:14:30")))
        assertEquals(2, axis.liveContradict("C1", t("03:14:55")))
        assertEquals(2, axis.liveContradict("C1", t("03:21:30")))
        assertEquals(1, axis.liveContradict("C2", t("03:14:30")))
        assertEquals(5, axis.liveContradict("C2", t("03:21:30")))
        // C3's contradicting evidence pre-dates the fault: the two
        // auth errors (03:13:10, 03:13:22) and the clean-deploy lines.
        assertEquals(4, axis.liveContradict("C3", t("03:13:59")))
        assertEquals(6, axis.liveContradict("C3", t("03:21:30")))
    }

    @Test
    fun implicatedCausesFollowTheEvidence() {
        assertEquals(emptyList<String>(), axis.implicatedCauses(t("03:12:00")))
        assertEquals(listOf("C3"), axis.implicatedCauses(t("03:13:58")))
        assertEquals(listOf("C1", "C3"), axis.implicatedCauses(t("03:14:07")))
        assertEquals(listOf("C1", "C2", "C3"), axis.implicatedCauses(t("03:14:30")))
        assertEquals(listOf("C1", "C2", "C3"), axis.implicatedCauses(t("03:21:30")))
    }

    // ---- Recovery (the fix taking effect) ----

    @Test
    fun recoveryStartsAt032000() {
        assertEquals(t("03:20:00"), axis.recoveryStart())
        assertEquals(emptyList<String>(), axis.recoveredAt(t("03:16:30")))
        assertEquals(listOf("inventory"), axis.recoveredAt(t("03:17:00")))
        assertEquals(
            listOf("pay-gw", "checkout", "inventory"),
            axis.recoveredAt(t("03:20:00")),
        )
        assertEquals(
            listOf("pay-gw", "checkout", "inventory"),
            axis.recoveredAt(t("03:21:30")),
        )
    }

    // ---- Narration (the strip that carries the story) ----

    @Test
    fun narrationReadsFromTheWavefront() {
        val before = axis.narrationAt(t("03:12:30"))
        assertTrue(before.contains("03:12:30"))
        assertTrue(before.contains("all services healthy"))
        val during = axis.narrationAt(t("03:14:30"))
        assertTrue(during.contains("03:14:30"))
        assertTrue(during.contains("wavefront at checkout: degraded"))
        assertTrue(during.contains("pay-gw"))
        assertTrue(during.contains("crossed pay-gw, checkout (2 of 3)"))
        assertTrue(during.contains("next: inventory 03:16:00"))
        val after = axis.narrationAt(t("03:21:30"))
        assertTrue(after.contains("03:21:30"))
        assertTrue(after.contains("all services ok"))
        assertTrue(after.contains("all recovered"))
    }

    // ---- RoomState integration: scrubbing is display-only ----

    @Test
    fun roomStartsAtTheEndOfTheAxis() {
        assertEquals(axis.axisEnd, room.scrubTime)
        assertEquals(48, room.liveSupport("C1"))
        assertTrue(room.serviceStatesAtScrub.values.all { it == ServiceState.OK })
        assertEquals(listOf("C1", "C2", "C3"), room.implicatedCauses)
    }

    @Test
    fun scrubClampsToTheAxis() {
        assertTrue(room.scrubTo(t("03:11:00")))
        assertEquals(axis.axisStart, room.scrubTime)
        assertTrue(room.scrubTo(t("03:22:00")))
        assertEquals(axis.axisEnd, room.scrubTime)
        assertFalse(room.scrubTo(axis.axisEnd)) // already there: no move
        assertTrue(room.scrubTo(t("03:14:07")))
        assertEquals(t("03:14:07"), room.scrubTime)
        assertFalse(room.scrubTo(t("03:14:07")))
    }

    @Test
    fun scrubbingDoesNotChangeTheRanking() {
        val before = room.ranking.map { it.causeId to it.sharePercent }
        assertTrue(room.scrubTo(t("03:12:00")))
        assertEquals(before, room.ranking.map { it.causeId to it.sharePercent })
        assertEquals(82.9, room.ranking[0].sharePercent, 0.001)
        assertEquals(10.9, room.ranking[1].sharePercent, 0.001)
        assertEquals(6.2, room.ranking[2].sharePercent, 0.001)
        assertEquals(emptyList<String>(), room.implicatedCauses)
        assertEquals(0, room.liveSupport("C1"))
    }

    @Test
    fun grabSurvivesScrubbing() {
        assertTrue(room.grab("C1"))
        assertTrue(room.scrubTo(t("03:12:00")))
        // The grab persists even though its evidence hasn't happened
        // yet at 03:12 — scrubbing never undoes the operator's choice.
        assertEquals("C1", room.grabbedCauseId)
        assertEquals(RoomPosition.CENTRE, room.arrangement[0].position)
        assertTrue(room.fixPanel != null)
        assertEquals(0, room.liveSupport("C1"))
        assertEquals(emptyList<String>(), room.livePinned("C1"))
    }

    @Test
    fun rejectSurvivesScrubbing() {
        assertTrue(room.reject("C3"))
        assertTrue(room.scrubTo(t("03:12:00")))
        assertTrue(room.isRejected("C3"))
        assertEquals(2, room.survivingCauseCount)
        assertEquals(88.4, room.ranking[0].sharePercent, 0.001)
        assertEquals("C1", room.ranking[0].causeId)
    }

    @Test
    fun implicatedRespectsRejects() {
        assertTrue(room.reject("C3"))
        assertTrue(room.scrubTo(t("03:14:30")))
        assertEquals(listOf("C1", "C2"), room.implicatedCauses)
    }

    @Test
    fun resetReturnsCursorToTheFullIncident() {
        assertTrue(room.grab("C1"))
        assertTrue(room.scrubTo(t("03:14:00")))
        room.reset()
        assertEquals(axis.axisEnd, room.scrubTime)
        assertNull(room.grabbedCauseId)
        assertEquals(3, room.survivingCauseCount)
        assertEquals(48, room.liveSupport("C1"))
    }
}
