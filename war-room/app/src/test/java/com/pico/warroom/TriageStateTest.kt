package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** State transitions for the W2 reject path (collapse + re-rank). */
class TriageStateTest {

    private lateinit var state: TriageState

    @Before
    fun setUp() {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        val bundle = IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
        state = TriageState(bundle)
    }

    @Test
    fun initialStateIsThreeRankedCauses() {
        assertEquals(3, state.survivingCauseCount)
        assertEquals("200 lines -> 3 causes", state.collapseLabel)
        assertEquals("C1", state.ranking[0].causeId)
        assertEquals(82.9, state.ranking[0].sharePercent, 0.001)
        assertEquals(64, state.collapse.keptLines)
        assertFalse(state.collapseLabel.contains("0 log lines"))
    }

    @Test
    fun rejectC3RenormalisesShares() {
        assertTrue(state.reject("C3"))
        assertEquals(2, state.survivingCauseCount)
        assertEquals("200 lines -> 2 causes", state.collapseLabel)
        assertEquals("C1", state.ranking[0].causeId)
        assertEquals(88.4, state.ranking[0].sharePercent, 0.001)
        assertEquals("C2", state.ranking[1].causeId)
        assertEquals(11.6, state.ranking[1].sharePercent, 0.001)
        assertTrue(state.isRejected("C3"))
        // The collapse accounting is the original collapse, untouched.
        assertEquals(64, state.collapse.keptLines)
        assertEquals("200 lines -> 3 causes", state.collapse.label)
    }

    @Test
    fun rejectC1PromotesC2ToTop() {
        assertTrue(state.reject("C1"))
        assertEquals("C2", state.ranking[0].causeId)
        assertEquals(63.9, state.ranking[0].sharePercent, 0.001)
        assertEquals("C3", state.ranking[1].causeId)
        assertEquals(36.1, state.ranking[1].sharePercent, 0.001)
    }

    @Test
    fun rejectDownToOneCauseGives100Percent() {
        assertTrue(state.reject("C3"))
        assertTrue(state.reject("C2"))
        assertEquals(1, state.survivingCauseCount)
        assertEquals("C1", state.ranking[0].causeId)
        assertEquals(100.0, state.ranking[0].sharePercent, 0.001)
        assertEquals("200 lines -> 1 causes", state.collapseLabel)
    }

    @Test
    fun cannotRejectLastCause() {
        assertTrue(state.reject("C3"))
        assertTrue(state.reject("C2"))
        assertFalse(state.reject("C1"))
        assertEquals(1, state.survivingCauseCount)
    }

    @Test
    fun rejectUnknownCauseIsNoop() {
        assertFalse(state.reject("C9"))
        assertEquals(3, state.survivingCauseCount)
        assertEquals("C1", state.ranking[0].causeId)
    }

    @Test
    fun restoreAndResetBringBackAllCauses() {
        assertTrue(state.reject("C3"))
        assertTrue(state.restore("C3"))
        assertEquals(3, state.survivingCauseCount)
        assertEquals("C1", state.ranking[0].causeId)
        assertEquals(82.9, state.ranking[0].sharePercent, 0.001)
        assertFalse(state.restore("C3")) // already restored

        assertTrue(state.reject("C1"))
        state.reset()
        assertEquals(3, state.survivingCauseCount)
        assertEquals("200 lines -> 3 causes", state.collapseLabel)
        assertTrue(state.rejectedIds.isEmpty())
    }

    @Test
    fun rejectIsIdempotent() {
        assertTrue(state.reject("C3"))
        assertFalse(state.reject("C3"))
        assertEquals(2, state.survivingCauseCount)
    }
}
