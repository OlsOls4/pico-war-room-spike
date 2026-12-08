package com.pico.warroom

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Loop 5 — the Agent Investigator (Workstream B). Tests 1–9 of the
 * binding plan (§4.3). The agent is pure and headless: these tests
 * drive it through RoomUiState wrappers (no Compose, no emulator).
 *
 * All 4815 numbers are from Scorer / TimeAxis on the frozen bundle
 * (verified by an independent Python port of Scorer.kt, plan §2.4).
 */
class AgentInvestigatorTest {

    private lateinit var bundle: IncidentBundle

    @Before
    fun setUp() {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        bundle = IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
    }

    private fun uiFor(b: IncidentBundle = bundle) = RoomUiState(RoomState(b))

    /** Build the policy snapshot from RoomUiState (the driver's job in the app). */
    private fun snapshot(ui: RoomUiState): AgentSnapshot = ui.agentSnapshot()

    /**
     * Headless run loop: drives the investigator through RoomUiState
     * wrappers (the same wrappers the Compose AgentDriver uses), with
     * the 4 s verify simulated synchronously (no Compose driver).
     */
    private fun runAgent(ui: RoomUiState): AgentInvestigator {
        val agent = AgentInvestigator()
        agent.begin(snapshot(ui))
        var guard = 0
        while (!agent.done && guard < 30) {
            guard++
            val before = snapshot(ui)
            val action = agent.nextAction(before)
            when (action) {
                is AgentAction.PullLine -> ui.excludeLine(action.lineId)
                is AgentAction.ConsideredStarWitness -> { /* no state change */ }
                is AgentAction.TestRival -> ui.scrubTo(action.scrubTime)
                is AgentAction.ConfirmCausalOrder -> ui.scrubTo(action.scrubTime)
                is AgentAction.ConfirmSpike -> { /* no state change */ }
                is AgentAction.Grab -> ui.grab(action.causeId)
                AgentAction.BeginVerify -> {
                    val span = ui.beginVerify()
                    if (span != null) {
                        ui.verifyProgress(1f)
                        ui.completeVerify()
                    }
                }
                AgentAction.Conclude, AgentAction.StopNoConclusion -> { /* no state change */ }
            }
            agent.observe(before, snapshot(ui), action)
        }
        return agent
    }

    // -- 1. determinism ---------------------------------------------------

    @Test
    fun determinism_sameBundleSameTrace() {
        val a = runAgent(uiFor())
        val b = runAgent(uiFor())
        assertEquals("the agent must be deterministic", a.steps, b.steps)
        assertEquals(a.workingHypothesis, b.workingHypothesis)
        assertEquals(a.concluded, b.concluded)
    }

    // -- 2. 4815 step-by-step (plan §2.4, corrected numbers) -------------

    @Test
    fun incident4815_stepByStep() {
        val agent = runAgent(uiFor())
        val steps = agent.steps
        assertEquals("4815 must produce the 8-step table", 8, steps.size)
        assertTrue(agent.done)
        assertTrue(agent.concluded)
        assertEquals("C1", agent.workingHypothesis)

        // Step 1 — SENSE. Loop 14 clock coherence: stamped at the
        // axis start (03:12:00) — the investigation time it
        // concerns, not the scrub cursor at append time (03:21:30).
        assertEquals(AgentActionVerb.SENSE, steps[0].action)
        assertEquals("03:12:00", steps[0].clock)
        assertEquals(
            "C1 82.9% (48 for · 2 against; support 34.64, pinned 10.0, spike 38.14, contradict -3.0) · " +
                "C2 10.9% (4 for · 5 against; support 10.0, pinned 8.0, spike 0.0, contradict -7.5) · " +
                "C3 6.2% (2 for · 6 against; support 8.0, pinned 4.0, spike 0.93, contradict -7.0) · 64/119/9/8",
            steps[0].evidence,
        )
        assertEquals("Working hypothesis: C1.", steps[0].conclusion)

        // Step 2 — rule (a): pull L055. Loop 14: stamped at L055's
        // own line time (03:13:58), not the scrub cursor.
        assertEquals(AgentActionVerb.PULLED, steps[1].action)
        assertEquals("03:13:58", steps[1].clock)
        assertEquals(
            "C3 5.93 → 0.93 · share 6.2% → 1.0% · C1 79.78 unchanged · C1 87.5% · C2 11.5%",
            steps[1].evidence,
        )
        assertEquals(
            "L055 was C3's evidence, not C1's. C3 reduced to 1.0%.",
            steps[1].conclusion,
        )

        // Step 3 — rule (b): test rival C2. The binding policy scrubs
        // to the rival's EARLIEST support line (plan §2.2/§1.3):
        // L076 (03:14:20), not L133 (03:15:40) as the plan's §2.4
        // table claims. L133 is C2's displayed line, not its earliest
        // support line. db is OK at both times, so the observation
        // and conclusion are identical either way. Loop 14 clock
        // coherence: stamped at the flip time the test concerns
        // (03:14:00 — db never flips, so the first flip), NOT the
        // check time 03:14:20. The evidence line still carries the
        // exact check time (03:14:20) — a 20 s clock/evidence gap,
        // recorded, not hidden: the clock says when the fault
        // started, the evidence says when the check ran.
        assertEquals(AgentActionVerb.TESTED, steps[2].action)
        assertEquals("03:14:00", steps[2].clock)
        assertEquals("db ok at 03:14:20 · never flips · C2 4 for · 5 against", steps[2].evidence)
        assertEquals("C2's evidence is real but weak: 4 lines, and db stayed ok.", steps[2].conclusion)

        // Step 4 — rule (c): causal-order confirmation.
        assertEquals(AgentActionVerb.SCRUBBED, steps[3].action)
        assertEquals("03:14:00", steps[3].clock)
        assertEquals(
            "pay-gw 03:14:00 → checkout 03:14:00 → inventory 03:16:00 · " +
                "first ERROR pay-gw 03:14:07 · first ERROR checkout 03:14:11",
            steps[3].evidence,
        )
        assertEquals("Causal order confirms C1: fault started at pay-gw.", steps[3].conclusion)

        // Step 5 — rule (d): spike confirmation.
        assertEquals(AgentActionVerb.TESTED, steps[4].action)
        assertEquals("03:14:00", steps[4].clock)
        assertEquals(
            "C1 spike 38.14 of 79.78 · pay-gw 95.3% (41 of 43) vs 0.0% baseline · attribution 1.0",
            steps[4].evidence,
        )
        assertEquals("The spike is real and attributed to C1's patterns.", steps[4].conclusion)

        // Step 6 — rule (e): grab C1.
        assertEquals(AgentActionVerb.GRABBED, steps[5].action)
        assertEquals("03:14:00", steps[5].clock)
        assertEquals("C1 87.5% · fix panel ready", steps[5].evidence)
        assertEquals("Root cause: Payment gateway timeout (C1).", steps[5].conclusion)

        // Step 7 — verify the fix.
        assertEquals(AgentActionVerb.VERIFIED, steps[6].action)
        assertEquals("03:21:30", steps[6].clock)
        assertEquals("Services recover; pay-gw 200s return.", steps[6].evidence)
        assertEquals("FIX VERIFIED — CHECKOUT RECOVERING 03:21.", steps[6].conclusion)

        // Step 8 — conclude.
        assertEquals(AgentActionVerb.CONCLUDED, steps[7].action)
        assertEquals("03:21:30", steps[7].clock)
        assertEquals("Root cause C1, fix verified. C2 11.5% · C3 1.0%", steps[7].evidence)
        assertEquals("Investigation complete.", steps[7].conclusion)
    }

    // -- Loop 14: clock coherence --------------------------------------

    @Test
    fun traceClocksAreNonDecreasing() {
        val agent = runAgent(uiFor())
        val clocks = agent.steps.map { it.clock }
        assertEquals(
            listOf("03:12:00", "03:13:58", "03:14:00", "03:14:00", "03:14:00", "03:14:00", "03:21:30", "03:21:30"),
            clocks,
        )
        for (i in 1 until clocks.size) {
            assertTrue("clock $i (${clocks[i]}) must not precede clock ${i - 1} (${clocks[i - 1]})", clocks[i] >= clocks[i - 1])
        }
    }

    // -- 3. termination regression ----------------------------------------

    @Test
    fun terminationRegression_ruleADoesNotReFireAfterPull() {
        // The v1 policy (design §3.3) had no tested-set: the displayed
        // line IGNORES exclusion (it stays on screen, struck through),
        // so v1 would pull L055, see it still displayed, pull it again
        // — forever. v2 must pull it once and move on.
        val ui = uiFor()
        val agent = AgentInvestigator()
        agent.begin(snapshot(ui))
        val first = agent.nextAction(snapshot(ui))
        assertTrue("rule (a) must fire first on 4815", first is AgentAction.PullLine)
        assertEquals("L055", (first as AgentAction.PullLine).lineId)
        val before = snapshot(ui)
        ui.excludeLine("L055")
        agent.observe(before, snapshot(ui), first)
        // The displayed line is STILL L055 (displayedEvidence ignores exclusion).
        assertEquals("L055", ui.displayedEvidence("C1")?.lineId)
        // v2 must NOT return PullLine(L055) again.
        val second = agent.nextAction(snapshot(ui))
        assertFalse(
            "rule (a) must not re-fire on an already-tested line",
            second is AgentAction.PullLine && second.lineId == "L055",
        )
        // And the full run terminates with exactly one pull.
        val full = runAgent(uiFor())
        assertTrue(full.done)
        assertTrue(full.concluded)
        assertEquals(1, full.steps.count { it.action == AgentActionVerb.PULLED })
        assertEquals(setOf("L055"), full.testedLineIds)
    }

    @Test
    fun terminationRegression_agentConcludesWhenRuleADoesNotFire() {
        // The v1 policy had only the conditional rule (a): on an
        // incident where the displayed line matches the top cause, it
        // produced nothing — no table, no conclusion. v2's unconditional
        // confirmatory checks (b/c/d) must still run and conclude.
        // Generated incidents use the earliest live support line as the
        // displayed evidence, so rule (a) never fires on them.
        val b = IncidentGenerator.generate(1L)
        val agent = runAgent(uiFor(b))
        assertTrue("agent must conclude even when rule (a) never fires", agent.concluded)
        assertTrue(agent.steps.any { it.action == AgentActionVerb.TESTED })
        assertTrue(agent.steps.any { it.action == AgentActionVerb.SCRUBBED })
        assertTrue(agent.steps.any { it.action == AgentActionVerb.GRABBED })
        assertTrue(agent.steps.any { it.action == AgentActionVerb.VERIFIED })
        assertTrue(agent.steps.any { it.action == AgentActionVerb.CONCLUDED })
        // The non-firing rule (a) is recorded once (non-scriptedness proof).
        assertEquals(1, agent.steps.count { it.action == AgentActionVerb.CONSIDERED })
    }

    // -- 4. property test: all three templates ----------------------------

    @Test
    fun propertyTest_agentConcludesWithTrueCauseOnAllTemplates() {
        // 3 seeds per template (9 incidents). The test reads the true
        // cause from bundle.groundTruthCauseId for VERIFICATION only;
        // the agent never reads it (enforced by the grep test, #9).
        val byTemplate = mutableMapOf<FaultTemplate, MutableList<Long>>()
        for (seed in 1L..60L) {
            val t = IncidentGenerator.templateFor(seed)
            val list = byTemplate.getOrPut(t) { mutableListOf() }
            if (list.size < 3) list += seed
            if (byTemplate.values.all { it.size >= 3 }) break
        }
        assertEquals("all three templates must be covered", 3, byTemplate.size)
        for ((template, seeds) in byTemplate) {
            assertEquals("3 seeds per template", 3, seeds.size)
            for (seed in seeds) {
                val b = IncidentGenerator.generate(seed)
                val ui = uiFor(b)
                val agent = runAgent(ui)
                assertTrue("seed $seed ($template): agent must conclude", agent.concluded)
                assertEquals(
                    "seed $seed ($template): agent must conclude with the true cause",
                    b.groundTruthCauseId, agent.workingHypothesis,
                )
                assertEquals(
                    "seed $seed ($template): final #1 must be the true cause",
                    b.groundTruthCauseId, ui.ranking[0].causeId,
                )
            }
        }
    }

    // -- 5. rival elimination order (rule b, rank order) ------------------

    @Test
    fun rivalEliminationOrder_ruleBTestsRivalsInRankOrder() {
        // On a generated incident rule (a) never fires, so rule (b)
        // tests both rivals. They must be tested in ranking order
        // (#2 before #3), not in any other order.
        val b = IncidentGenerator.generate(1L)
        val ui = uiFor(b)
        val initialRanking = ui.ranking.map { it.causeId }
        val agent = runAgent(ui)
        // The rival-test steps, in trace order. Rival evidence reads
        // "<service> <state> at <clock> · <flipped> · <causeId> <n> for
        // · <m> against" — the cause id is the third " · " segment.
        // (The spike test, rule d, has a different shape and is
        // excluded by the " for · " filter.)
        val testedOrder = agent.steps
            .filter { it.action == AgentActionVerb.TESTED && it.evidence.contains(" for · ") }
            .map { it.evidence.split(" · ").getOrNull(2)?.substringBefore(" ") ?: "?" }
        // Only the rival tests (rule b) match that shape.
        val rivalTests = testedOrder.filter { it in initialRanking.drop(1) }
        assertEquals(
            "rule (b) must test rivals in rank order",
            initialRanking.drop(1), rivalTests,
        )
    }

    // -- 6. matcher parity ------------------------------------------------

    @Test
    fun matcherParity_agentMatchesAgreesWithScorerOnAllLines() {
        // The agent's duplicate of Scorer.matches must agree with the
        // scorer on every line × every cause on 4815.
        val agent = AgentInvestigator()
        for (cause in bundle.causes) {
            val scorerIds = Scorer.supportLines(bundle, cause.id).map { it.id }.toSet()
            val agentIds = bundle.logLines
                .filter { agent.matches(it.message, cause.supportPatterns) }
                .map { it.id }.toSet()
            assertEquals(
                "agent.matches must agree with Scorer.supportLines for ${cause.id}",
                scorerIds, agentIds,
            )
        }
    }

    // -- 7. error-rate parity ---------------------------------------------

    @Test
    fun errorRateParity_reproducesSpikesExactly() {
        // The agent's duplicate error-rate computation must reproduce
        // the scorer's spike components exactly on 4815.
        val agent = AgentInvestigator()
        val result = Scorer.scoreBundle(bundle)
        for (cause in bundle.causes) {
            val details = agent.spikeDetails(bundle, cause)
            val ranked = result.ranking.first { it.causeId == cause.id }
            assertEquals(
                "spike for ${cause.id} must match the scorer's breakdown",
                ranked.breakdown.spike, details.spike, 0.001,
            )
        }
        // C1's rates, the numbers the trace reports.
        val c1 = bundle.causes.first { it.id == "C1" }
        val d1 = agent.spikeDetails(bundle, c1)
        assertEquals(41.0 / 43.0, d1.inWindowRate, 0.0001)
        assertEquals(0.0, d1.baselineRate, 0.0001)
        assertEquals(1.0, d1.attribution, 0.0001)
        assertEquals(38.14, d1.spike, 0.001)
        assertEquals(41, d1.inWindowErrors)
        assertEquals(43, d1.inWindowTotal)
        // C3's spike (attribution 1/41).
        val c3 = bundle.causes.first { it.id == "C3" }
        val d3 = agent.spikeDetails(bundle, c3)
        assertEquals(0.93, d3.spike, 0.001)
        assertEquals(1.0 / 41.0, d3.attribution, 0.0001)
    }

    // -- 8. step cap ------------------------------------------------------

    @Test
    fun stepCap_stopsAtTwelveWithoutGrabbing() {
        // The 12-step cap is a safety bound. Force it (white-box: fill
        // the trace to the cap) and assert the agent stops honestly
        // instead of grabbing.
        val ui = uiFor()
        val agent = AgentInvestigator()
        agent.begin(snapshot(ui))
        // Fill the trace to the cap with placeholder steps.
        while (agent.steps.size < AgentInvestigator.MAX_STEPS) {
            agent.steps += AgentStep(
                number = agent.steps.size + 1,
                clock = "03:21:30",
                action = AgentActionVerb.TESTED,
                evidence = "cap probe",
                conclusion = "cap probe.",
            )
        }
        assertEquals(AgentInvestigator.MAX_STEPS, agent.steps.size)
        val action = agent.nextAction(snapshot(ui))
        assertTrue("at the cap the agent must stop, not grab", action is AgentAction.StopNoConclusion)
        val step = agent.observe(snapshot(ui), snapshot(ui), action)
        assertEquals(AgentActionVerb.CONCLUDED, step.action)
        assertEquals("12 steps, hypothesis unchanged — stopping, not concluding.", step.conclusion)
        assertTrue(agent.done)
        assertFalse("a capped run must not conclude", agent.concluded)
        assertEquals("a capped run must not have grabbed", null, ui.grabbedCauseId)
    }

    // -- 9. no ground truth -----------------------------------------------

    @Test
    fun noGroundTruth_agentSourceNeverMentionsGroundTruth() {
        // The agent must never read groundTruthCauseId (it is the
        // investigator, not the answer key). Enforced by reading the
        // agent's own source file.
        val candidates = listOf(
            File("src/main/java/com/pico/warroom/AgentInvestigator.kt"),
            File(System.getProperty("user.dir") + "/src/main/java/com/pico/warroom/AgentInvestigator.kt"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("AgentInvestigator.kt not found under: ${candidates.joinToString()}")
        val source = file.readText()
        assertFalse(
            "AgentInvestigator.kt must not mention ground truth",
            source.lowercase().contains("groundtruth"),
        )
    }
}
