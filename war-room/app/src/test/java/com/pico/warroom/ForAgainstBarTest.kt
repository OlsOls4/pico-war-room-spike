package com.pico.warroom

import com.pico.warroom.ui.forAgainstSegments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Build 10/11 regression: the app crashed with
 * `IllegalArgumentException: invalid weight; must be greater than zero`
 * ~10 s after launch, the first time the agent scrubbed back (step 3,
 * TestRival, 03:14:20, L055 excluded). The for/against bar built a Box
 * with `Modifier.weight(liveContradict.toFloat())` — and at 03:14:20
 * C1 has 14 live support and 0 live contradict, C2 has 1 and 0, so
 * the contradict Box was built with weight(0f), which Compose rejects.
 * At rest (03:21:30) every cause has both sides > 0, so the crash hid
 * until the first scrub. The same pattern lived in the room mirror.
 *
 * The fix: [forAgainstSegments] omits a zero side (never yields a
 * weight <= 0). This test pins the helper's contract AND reproduces
 * the exact agent step-3 state, proving the zero-side case is real
 * (the old code would have called weight(0f) for C1 and C2 here).
 */
class ForAgainstBarTest {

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
    fun segmentsKeepBothSidesWhenBothAreLive() {
        assertEquals(
            listOf(48f to true, 2f to false),
            forAgainstSegments(48, 2),
        )
    }

    @Test
    fun segmentsOmitAZerocontradictSide() {
        assertEquals(listOf(14f to true), forAgainstSegments(14, 0))
    }

    @Test
    fun segmentsOmitAZeroSupportSide() {
        assertEquals(listOf(5f to false), forAgainstSegments(0, 5))
    }

    @Test
    fun segmentsAreEmptyWhenNothingIsLive() {
        assertEquals(emptyList<Pair<Float, Boolean>>(), forAgainstSegments(0, 0))
    }

    @Test
    fun segmentsNeverYieldAZeroOrNegativeWeight() {
        for ((support, contradict) in listOf(
            48 to 2, 14 to 0, 0 to 5, 0 to 0, 1 to 0, 0 to 1, 3 to 3,
        )) {
            val segments = forAgainstSegments(support, contradict)
            assertTrue(
                "segments for ($support, $contradict) must all be > 0: $segments",
                segments.all { (weight, _) -> weight > 0f },
            )
        }
    }

    @Test
    fun agentStepThreeStateHasAZeroSideWithANonZeroTotal() {
        // Reproduce the agent's step 3 exactly: pull L055 (rule a),
        // then scrub to C2's earliest support line L076 (03:14:20).
        assertTrue(ui.excludeLine("L055"))
        val l076 = ui.room.bundle.logLines.first { it.id == "L076" }
        assertTrue(ui.scrubTo(l076.timestamp))

        var zeroSideSeen = false
        for (cause in ui.ranking) {
            val support = ui.liveSupportAtScrub(cause.causeId)
            val contradict = ui.liveContradictAtScrub(cause.causeId)
            val total = support + contradict
            if (total > 0 && (support == 0 || contradict == 0)) {
                zeroSideSeen = true
            }
            // The fix: the segments for this cause never contain a
            // zero weight, so the bar cannot crash.
            val segments = forAgainstSegments(support, contradict)
            assertTrue(
                "${cause.causeId} at step 3 ($support/$contradict): $segments",
                segments.all { (weight, _) -> weight > 0f },
            )
        }
        assertTrue(
            "step-3 state must contain a zero side with a non-zero total " +
                "(otherwise this test does not reproduce the crash)",
            zeroSideSeen,
        )
    }
}
