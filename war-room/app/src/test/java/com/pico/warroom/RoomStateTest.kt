package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** State transitions for the W3 grab + room re-arrange. */
class RoomStateTest {

    private lateinit var state: RoomState

    @Before
    fun setUp() {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        val bundle = IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
        state = RoomState(bundle)
    }

    @Test
    fun initialStateHasNoGrabAndTriageLayout() {
        assertNull(state.grabbedCauseId)
        assertNull(state.fixPanel)
        assertEquals("C1", state.fixCauseId) // the bundle's fix is C1's fix
        val arrangement = state.arrangement
        assertEquals(
            listOf("C1", "C2", "C3"),
            arrangement.map { it.causeId },
        )
        assertTrue(arrangement.all { it.position == RoomPosition.IN_PLACE })
        assertEquals(listOf(1, 2, 3), arrangement.map { it.rank })
    }

    @Test
    fun grabC1SelectsTheFix() {
        assertTrue(state.grab("C1"))
        assertEquals("C1", state.grabbedCauseId)
        val fix = state.fixPanel
        assertTrue(fix != null)
        assertEquals(
            "Roll back gateway config to v2.14.2 and fail over to standby gateway (pay-gw-2)",
            fix!!.title,
        )
        assertEquals(4, fix.steps.size)
        assertEquals("error rate 61% → 9% in 90s", fix.expectedEffect)
        // The fix steps are the bundle's, verbatim.
        assertTrue(fix.steps[0].startsWith("Roll back pay-gw config to v2.14.2"))
    }

    @Test
    fun grabC1RearrangesRoomAroundIt() {
        assertTrue(state.grab("C1"))
        val arrangement = state.arrangement
        assertEquals(listOf("C1", "C2", "C3"), arrangement.map { it.causeId })
        assertEquals(RoomPosition.CENTRE, arrangement[0].position)
        assertEquals(RoomPosition.RECEDED, arrangement[1].position)
        assertEquals(RoomPosition.RECEDED, arrangement[2].position)
        assertEquals(1, arrangement[0].rank)
        // The room state reflects the chosen cause: shares are unchanged
        // by the grab — the grab is a selection, not a re-score.
        assertEquals(82.9, state.ranking[0].sharePercent, 0.001)
    }

    @Test
    fun grabDecoyRearrangesButHasNoPreparedFix() {
        assertTrue(state.grab("C2"))
        assertEquals("C2", state.grabbedCauseId)
        val arrangement = state.arrangement
        assertEquals(listOf("C2", "C1", "C3"), arrangement.map { it.causeId })
        assertEquals(RoomPosition.CENTRE, arrangement[0].position)
        assertEquals(RoomPosition.RECEDED, arrangement[1].position)
        assertEquals(RoomPosition.RECEDED, arrangement[2].position)
        // The bundle's single prepared fix is C1's; no fix is invented
        // for a decoy grab.
        assertNull(state.fixPanel)
    }

    @Test
    fun reGrabIsDeterministic() {
        assertTrue(state.grab("C1"))
        val first = state.arrangement
        assertTrue(state.grab("C2"))
        assertTrue(state.grab("C1"))
        assertEquals(first, state.arrangement)
        // A fresh state with the same ops gives the same arrangement.
        val other = RoomState(state.bundle)
        assertTrue(other.grab("C1"))
        assertEquals(first, other.arrangement)
    }

    @Test
    fun grabRejectedCauseIsRefused() {
        assertTrue(state.reject("C3"))
        assertFalse(state.grab("C3"))
        assertNull(state.grabbedCauseId)
        assertNull(state.fixPanel)
        assertEquals(2, state.survivingCauseCount)
    }

    @Test
    fun grabUnknownCauseIsNoop() {
        assertFalse(state.grab("C9"))
        assertNull(state.grabbedCauseId)
    }

    @Test
    fun grabIsIdempotent() {
        assertTrue(state.grab("C1"))
        assertFalse(state.grab("C1"))
        assertEquals("C1", state.grabbedCauseId)
        assertEquals(3, state.arrangement.size)
    }

    @Test
    fun cannotRejectGrabbedCause() {
        assertTrue(state.grab("C1"))
        assertFalse(state.reject("C1"))
        assertEquals(3, state.survivingCauseCount)
        assertEquals("C1", state.ranking[0].causeId)
        assertEquals("C1", state.grabbedCauseId)
        // Release first, then the reject works.
        assertTrue(state.release())
        assertTrue(state.reject("C1"))
        assertEquals("C2", state.ranking[0].causeId)
    }

    @Test
    fun grabSurvivesRejectOfAnotherCause() {
        assertTrue(state.grab("C1"))
        assertTrue(state.reject("C3"))
        assertEquals("C1", state.grabbedCauseId)
        assertTrue(state.fixPanel != null)
        val arrangement = state.arrangement
        assertEquals(listOf("C1", "C2", "C3"), arrangement.map { it.causeId })
        assertEquals(RoomPosition.CENTRE, arrangement[0].position)
        assertEquals(RoomPosition.RECEDED, arrangement[1].position)
        assertEquals(RoomPosition.REJECTED_DIMMED, arrangement[2].position)
        assertEquals(0, arrangement[2].rank)
    }

    @Test
    fun releaseReturnsToTriageLayout() {
        assertTrue(state.grab("C1"))
        assertTrue(state.release())
        assertNull(state.grabbedCauseId)
        assertNull(state.fixPanel)
        assertTrue(state.arrangement.all { it.position == RoomPosition.IN_PLACE })
        assertEquals(listOf("C1", "C2", "C3"), state.arrangement.map { it.causeId })
    }

    @Test
    fun releaseWithNoGrabIsNoop() {
        assertFalse(state.release())
    }

    @Test
    fun resetClearsGrabAndRejects() {
        assertTrue(state.grab("C1"))
        assertTrue(state.reject("C3"))
        state.reset()
        assertNull(state.grabbedCauseId)
        assertNull(state.fixPanel)
        assertEquals(3, state.survivingCauseCount)
        assertEquals("200 lines -> 3 causes", state.collapseLabel)
        assertTrue(state.arrangement.all { it.position == RoomPosition.IN_PLACE })
    }

    @Test
    fun rejectTopCauseThenGrabDecoyHasNoFixPanel() {
        // The bundle's fix addresses the original #1 (C1). Once C1 is
        // rejected, grabbing the new #1 still has no prepared fix.
        assertTrue(state.reject("C1"))
        assertEquals("C2", state.ranking[0].causeId)
        assertTrue(state.grab("C2"))
        assertEquals("C2", state.grabbedCauseId)
        assertNull(state.fixPanel)
        assertEquals(RoomPosition.CENTRE, state.arrangement[0].position)
    }
}
