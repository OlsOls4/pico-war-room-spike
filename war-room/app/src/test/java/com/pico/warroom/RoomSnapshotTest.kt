package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Loop 1 Rank 6: RoomState snapshot / restore round-trips (config-change survival). */
class RoomSnapshotTest {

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
    fun snapshotOfInitialStateRoundTrips() {
        val snapshot = state.snapshot()
        assertTrue(snapshot.rejectedIds.isEmpty())
        assertNull(snapshot.grabbedCauseId)
        assertEquals(state.timeAxis.axisEnd.toEpochMilli(), snapshot.scrubTimeMillis)

        val other = RoomState(state.bundle)
        other.restore(snapshot)
        assertEquals(state.ranking, other.ranking)
        assertEquals(state.arrangement, other.arrangement)
        assertEquals(state.scrubTime, other.scrubTime)
        assertNull(other.grabbedCauseId)
    }

    @Test
    fun snapshotPreservesRejectGrabAndScrub() {
        assertTrue(state.reject("C3"))
        assertTrue(state.grab("C1"))
        val scrubTarget = state.timeAxis.axisStart.plusSeconds(150) // 03:14:30
        assertTrue(state.scrubTo(scrubTarget))
        val snapshot = state.snapshot()
        assertEquals(listOf("C3"), snapshot.rejectedIds)
        assertEquals("C1", snapshot.grabbedCauseId)
        assertEquals(scrubTarget.toEpochMilli(), snapshot.scrubTimeMillis)

        val other = RoomState(state.bundle)
        other.restore(snapshot)
        assertEquals(listOf("C3"), other.rejectedIds.toList())
        assertEquals("C1", other.grabbedCauseId)
        assertEquals(scrubTarget, other.scrubTime)
        assertEquals(state.ranking, other.ranking)
        assertEquals(state.arrangement, other.arrangement)
        assertTrue(other.fixPanel != null)
    }

    @Test
    fun snapshotPreservesTwoRejects() {
        assertTrue(state.reject("C3"))
        assertTrue(state.reject("C2"))
        assertEquals(1, state.survivingCauseCount)
        val snapshot = state.snapshot()
        assertEquals(listOf("C3", "C2"), snapshot.rejectedIds)

        val other = RoomState(state.bundle)
        other.restore(snapshot)
        assertEquals(1, other.survivingCauseCount)
        assertEquals("C1", other.ranking[0].causeId)
        assertEquals(100.0, other.ranking[0].sharePercent, 0.001)
    }

    @Test
    fun restoreClampsScrubTimeToTheAxis() {
        val snapshot = RoomSnapshot(
            rejectedIds = emptyList(),
            grabbedCauseId = null,
            scrubTimeMillis = 0L, // long before the incident
        )
        val other = RoomState(state.bundle)
        other.restore(snapshot)
        assertEquals(state.timeAxis.axisStart, other.scrubTime)
    }

    @Test
    fun restoreIgnoresGrabOfRejectedCause() {
        // An inconsistent snapshot (grabbed id also rejected) degrades
        // to the reject only — never a grabbed-but-rejected room.
        val snapshot = RoomSnapshot(
            rejectedIds = listOf("C1"),
            grabbedCauseId = "C1",
            scrubTimeMillis = state.timeAxis.axisEnd.toEpochMilli(),
        )
        val other = RoomState(state.bundle)
        other.restore(snapshot)
        assertEquals(setOf("C1"), other.rejectedIds)
        assertNull(other.grabbedCauseId)
        assertNull(other.fixPanel)
    }

    @Test
    fun snapshotIsACopyNotALiveView() {
        val snapshot = state.snapshot()
        assertTrue(state.reject("C3"))
        assertTrue(state.grab("C1"))
        // The earlier snapshot still describes the pre-reject room.
        assertTrue(snapshot.rejectedIds.isEmpty())
        assertNull(snapshot.grabbedCauseId)
    }
}
