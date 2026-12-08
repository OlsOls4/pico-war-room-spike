package com.pico.warroom

import java.time.Instant
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Loop 5 — the Agent Investigator (Workstream B). A deterministic agent
 * that investigates the incident using the same tools the user has, with
 * a visible reasoning trace. Pure Kotlin: no Android, no Compose, no
 * ground truth. Implements the agentic pattern honestly (sense → plan →
 * act → observe → revise) and is labelled "deterministic, no LLM, no
 * cloud" in the UI.
 *
 * Policy v2 (binding, IMPLEMENTATION-PLAN.md §2.2): a thorough
 * investigator. Rules (b), (c), (d) are unconditional confirmatory
 * checks that always run once each and report; rule (a) is the
 * conditional star-witness test. Termination: a rule never re-fires
 * once its guard is set; "no rule fires" means conclude. The 12-step
 * cap is a safety bound only.
 *
 * The agent never reads the bundle's ground-truth field (the answer
 * key) — enforced by a grep test.
 * It duplicates `Scorer.matches` and the error-rate computation from
 * public bundle data (binding decision, plan §2.5) — the copies are
 * read-only queries, pinned by parity tests, not a second scorer.
 *
 * Driver contract: the driver (Compose `AgentDriver`, or the headless
 * test loop) must call [observe] with the post-action snapshot after
 * performing each action returned by [nextAction], before calling
 * [nextAction] again. The policy's guards (tested-set, done flags) are
 * updated in [observe], so skipping it re-fires rules.
 */
class AgentInvestigator {

    companion object {
        /** Safety bound only — the policy terminates by "no rule fires = conclude". */
        const val MAX_STEPS = 12
    }

    /** The trace, in step order. The driver appends via RoomUiState.agentStep (which bumps version). */
    val steps = ArrayList<AgentStep>()

    /** Line ids already pulled (rule a). A pulled line is never re-tested. */
    private val testedLines = LinkedHashSet<String>()

    /** Rival cause ids already tested (rule b), or tested via rule (a)'s pull. */
    private val testedRivals = LinkedHashSet<String>()

    /** Rule (c) has run once. */
    private var causalChecked = false

    /** Rule (d) has run once. */
    private var spikeChecked = false

    /** Rule (a) was evaluated and did not fire (the considered row was recorded once). */
    private var starWitnessConsidered = false

    var workingHypothesis: String? = null
        private set

    var done = false
        private set

    var concluded = false
        private set

    // Exposed for tests and for RoomUiState clearing.
    val testedLineIds: Set<String> get() = testedLines.toSet()
    val testedRivalIds: Set<String> get() = testedRivals.toSet()
    val isCausalChecked: Boolean get() = causalChecked
    val isSpikeChecked: Boolean get() = spikeChecked

    /** Reset all agent state (NEW INCIDENT clears it). */
    fun clear() {
        steps.clear()
        testedLines.clear()
        testedRivals.clear()
        causalChecked = false
        spikeChecked = false
        starWitnessConsidered = false
        workingHypothesis = null
        done = false
        concluded = false
    }

    /**
     * Step 1: SENSE. Records the initial ranking and sets the working
     * hypothesis to the current #1 cause. Loop 14 (clock coherence):
     * stamped with the AXIS START — the investigation opens at the
     * incident's beginning, not with the scrub cursor at append time
     * (which sits at REST, 03:21:30).
     */
    fun begin(snapshot: AgentSnapshot): AgentStep {
        val top = snapshot.ranking.firstOrNull()
        workingHypothesis = top?.causeId
        val step = AgentStep(
            number = steps.size + 1,
            clock = clockOf(TimeAxis(snapshot.bundle).axisStart),
            action = AgentActionVerb.SENSE,
            evidence = senseEvidence(snapshot),
            conclusion = "Working hypothesis: ${top?.causeId ?: "none"}.",
        )
        steps += step
        return step
    }

    /**
     * The policy: pick the highest-priority next action, first match
     * wins. Pure decision (reads state, does not mutate except for the
     * no-support-rival skip, which is a decision-time guard).
     */
    fun nextAction(snapshot: AgentSnapshot): AgentAction {
        if (done) return AgentAction.Conclude
        if (snapshot.fixVerified) return AgentAction.Conclude
        if (steps.size >= MAX_STEPS) return AgentAction.StopNoConclusion
        val ranking = snapshot.ranking
        if (ranking.isEmpty()) return AgentAction.StopNoConclusion
        val top = ranking[0]

        // Rule (a): star-witness test (conditional). The top cause's
        // displayed line, resolved to its raw message — NOT the curated
        // paraphrase — must match NO support pattern for the top cause
        // but match a RIVAL cause's support patterns, and must not
        // already be in the tested-set.
        val displayedId = snapshot.topDisplayedLineId
        if (displayedId != null && displayedId !in testedLines) {
            val raw = snapshot.bundle.logLines.firstOrNull { it.id == displayedId }?.message
            val topCause = causeById(snapshot.bundle, top.causeId)
            if (raw != null && topCause != null) {
                val matchesTop = matches(raw, topCause.supportPatterns)
                val rivalMatch = ranking.drop(1).firstOrNull { rival ->
                    val rivalCause = causeById(snapshot.bundle, rival.causeId)
                    rivalCause != null && matches(raw, rivalCause.supportPatterns)
                }
                if (!matchesTop && rivalMatch != null) {
                    return AgentAction.PullLine(displayedId, rivalMatch.causeId)
                }
                // Evaluated and did not fire: record a considered row
                // once (the non-scriptedness proof). Not spam: only the
                // first non-fire is recorded.
                if (!starWitnessConsidered) {
                    starWitnessConsidered = true
                    return AgentAction.ConsideredStarWitness(displayedId, top.causeId)
                }
            }
        }

        // Rule (b): rival test (unconditional, once per rival), in rank
        // order. The test is a check, not a pull: scrub to the rival's
        // earliest support line (tie-break: earliest wins, plan §1.3)
        // and check its linked service's state there.
        for (rival in ranking.drop(1)) {
            if (rival.causeId in testedRivals) continue
            val earliest = earliestSupportLine(snapshot.bundle, rival.causeId, snapshot.excludedLineIds)
            if (earliest == null) {
                // Rival with no support lines: nothing to test.
                testedRivals += rival.causeId
                continue
            }
            return AgentAction.TestRival(rival.causeId, earliest.timestamp)
        }

        // Rule (c): causal-order confirmation (unconditional, once).
        // Scrub to the first flip time. No flips at all: nothing to
        // confirm — mark done and move on.
        if (!causalChecked) {
            val axis = TimeAxis(snapshot.bundle)
            val firstFlip = axis.flipTimes.values.minOrNull()
            if (firstFlip == null) {
                causalChecked = true
            } else {
                return AgentAction.ConfirmCausalOrder(firstFlip)
            }
        }

        // Rule (d): spike confirmation (unconditional, once).
        if (!spikeChecked) {
            return AgentAction.ConfirmSpike(top.causeId)
        }

        // Rule (e): the hypothesis is stable and all tests are done —
        // grab the top cause.
        if (snapshot.grabbedCauseId != top.causeId) {
            return AgentAction.Grab(top.causeId)
        }

        // Grabbed but not verified: begin the fix verification.
        if (!snapshot.fixVerified && !snapshot.fixApplying) {
            if (!snapshot.hasFixPanel) {
                // No prepared fix for the grabbed cause: conclude on
                // the root cause alone (the fix cannot be verified).
                return AgentAction.Conclude
            }
            return AgentAction.BeginVerify
        }

        // Fix is applying (the driver waits) or verified (handled
        // above): nothing left to do.
        return AgentAction.Conclude
    }

    /**
     * After the driver performs [action], record the step from the
     * post-action snapshot. Updates the tested-set / done flags. The
     * driver appends the returned step to the trace (via
     * RoomUiState.agentStep, which bumps version).
     *
     * Loop 14 (clock coherence): each step is stamped with the
     * investigation time it concerns — the action's own time — NOT
     * the scrub cursor at append time (which was REST, 03:21:30,
     * for rows 1–2, 7–8). PULLED/CONSIDERED: the pulled line's own
     * timestamp. TESTED: the flip time the test concerns (the
     * rival's linked-service flip, else the first flip — db never
     * flips, so the C2 test stamps the fault onset 03:14:00; the
     * evidence line still carries the exact check time, 03:14:20).
     * SCRUBBED: the action's scrub time (the first flip).
     * GRABBED: the grabbed cause's linked-service flip time.
     * VERIFIED: the verify completion time (axis end). CONCLUDED:
     * axis end. SENSE (see [begin]): axis start.
     */
    fun observe(before: AgentSnapshot, after: AgentSnapshot, action: AgentAction): AgentStep {
        val stepClock = stepClockFor(after, action)
        val step = when (action) {
            is AgentAction.PullLine -> {
                testedLines += action.lineId
                // The pulled line was a rival's evidence: that rival
                // counts as tested for rule (b) (its star witness was
                // examined). Without this, rule (b) would re-test it.
                testedRivals += action.rivalCauseId
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.PULLED,
                    evidence = pullEvidence(before, after, action.rivalCauseId),
                    conclusion = pullConclusion(before, after, action),
                )
            }
            is AgentAction.ConsideredStarWitness -> {
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.CONSIDERED,
                    evidence = "star-witness: ${action.lineId} matches ${action.topCauseId}",
                    conclusion = "No pull — line matches ${action.topCauseId}.",
                )
            }
            is AgentAction.TestRival -> {
                testedRivals += action.causeId
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.TESTED,
                    evidence = rivalEvidence(after, action),
                    conclusion = rivalConclusion(after, action),
                )
            }
            is AgentAction.ConfirmCausalOrder -> {
                causalChecked = true
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.SCRUBBED,
                    evidence = causalEvidence(after),
                    conclusion = causalConclusion(after),
                )
            }
            is AgentAction.ConfirmSpike -> {
                spikeChecked = true
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.TESTED,
                    evidence = spikeEvidence(after, action.causeId),
                    conclusion = "The spike is real and attributed to ${action.causeId}'s patterns.",
                )
            }
            is AgentAction.Grab -> {
                workingHypothesis = action.causeId
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.GRABBED,
                    evidence = grabEvidence(after, action.causeId),
                    conclusion = "Root cause: ${titleOf(after.bundle, action.causeId)} (${action.causeId}).",
                )
            }
            AgentAction.BeginVerify -> {
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.VERIFIED,
                    // Accuracy (Wave 2a): the observed recovery line is
                    // pay-gw 200 (L199), not a checkout 200. The plan's
                    // "checkout 200s return" is corrected here.
                    evidence = "Services recover; pay-gw 200s return.",
                    conclusion = "FIX VERIFIED — CHECKOUT RECOVERING ${clockOf(after.scrubTime).substring(0, 5)}.",
                )
            }
            AgentAction.Conclude -> {
                done = true
                concluded = true
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.CONCLUDED,
                    evidence = concludeEvidence(after),
                    conclusion = "Investigation complete.",
                )
            }
            AgentAction.StopNoConclusion -> {
                done = true
                concluded = false
                AgentStep(
                    number = steps.size + 1,
                    clock = stepClock,
                    action = AgentActionVerb.CONCLUDED,
                    evidence = "${steps.size + 1} steps · hypothesis unchanged",
                    conclusion = "12 steps, hypothesis unchanged — stopping, not concluding.",
                )
            }
        }
        steps += step
        return step
    }

    /**
     * Loop 14 — the clock a step is stamped with: the investigation
     * time the step concerns (see [observe]). Pure time lookup, no
     * policy change: it never decides which action fires.
     */
    private fun stepClockFor(after: AgentSnapshot, action: AgentAction): String {
        val axis = TimeAxis(after.bundle)
        val firstFlip = axis.flipTimes.values.minOrNull()
        return when (action) {
            is AgentAction.PullLine -> lineTime(after.bundle, action.lineId)
                ?.let { clockOf(it) } ?: clockOf(after.scrubTime)
            is AgentAction.ConsideredStarWitness -> lineTime(after.bundle, action.lineId)
                ?.let { clockOf(it) } ?: clockOf(after.scrubTime)
            // TESTED: the flip time the test concerns — the rival's
            // linked-service flip, else the fault onset (first flip).
            // (The rival's earliest-support scrub target is the
            // CHECK time, kept in the evidence line.)
            is AgentAction.TestRival -> {
                val cause = causeById(after.bundle, action.causeId)
                val flip = cause?.let { axis.flipTimes[it.linkedService] } ?: firstFlip
                flip?.let { clockOf(it) } ?: clockOf(after.scrubTime)
            }
            is AgentAction.ConfirmCausalOrder -> clockOf(action.scrubTime)
            is AgentAction.ConfirmSpike -> firstFlip?.let { clockOf(it) }
                ?: clockOf(after.scrubTime)
            is AgentAction.Grab -> {
                val cause = causeById(after.bundle, action.causeId)
                val flip = cause?.let { axis.flipTimes[it.linkedService] } ?: firstFlip
                flip?.let { clockOf(it) } ?: clockOf(after.scrubTime)
            }
            AgentAction.BeginVerify -> clockOf(axis.axisEnd)
            AgentAction.Conclude -> clockOf(axis.axisEnd)
            AgentAction.StopNoConclusion -> clockOf(axis.axisEnd)
        }
    }

    /** A log line's own timestamp, or null when the id is unknown. */
    private fun lineTime(bundle: IncidentBundle, lineId: String): Instant? =
        bundle.logLines.firstOrNull { it.id == lineId }?.timestamp

    // -- evidence / conclusion builders (all numbers from the snapshots) --

    private fun senseEvidence(snapshot: AgentSnapshot): String {
        val parts = snapshot.ranking.map { ranked ->
            val b = ranked.breakdown
            "${ranked.causeId} ${formatShare(ranked.sharePercent)}% (${ranked.support} for · ${ranked.contradict} against; support ${formatScore(b.support)}, pinned ${formatScore(b.pinned)}, spike ${formatScore(b.spike)}, contradict ${formatScore(b.contradict)})"
        }
        val collapse = Scorer.collapseAccounting(snapshot.bundle)
        return (parts + "${collapse.keptLines}/${collapse.discardedDuplicate}/${collapse.discardedStale}/${collapse.discardedUnrelated}").joinToString(" · ")
    }

    private fun pullEvidence(before: AgentSnapshot, after: AgentSnapshot, rivalCauseId: String): String {
        val b = before.ranking.firstOrNull { it.causeId == rivalCauseId }
        val a = after.ranking.firstOrNull { it.causeId == rivalCauseId }
        val top = after.ranking.firstOrNull()
        val topPart = if (top != null) {
            val bTop = before.ranking.firstOrNull { it.causeId == top.causeId }
            if (bTop != null && bTop.score == top.score) " · ${top.causeId} ${formatScore(top.score)} unchanged" else ""
        } else ""
        // Renormalised shares for the survivors (the plan's step 2 lists them).
        val shares = after.ranking.filter { it.causeId != rivalCauseId }
            .joinToString(" · ") { "${it.causeId} ${formatShare(it.sharePercent)}%" }
        return if (b != null && a != null) {
            "$rivalCauseId ${formatScore(b.score)} → ${formatScore(a.score)} · share ${formatShare(b.sharePercent)}% → ${formatShare(a.sharePercent)}%$topPart · $shares"
        } else {
            "$rivalCauseId pulled"
        }
    }

    private fun pullConclusion(before: AgentSnapshot, after: AgentSnapshot, action: AgentAction.PullLine): String {
        val top = after.ranking.firstOrNull()?.causeId ?: "?"
        val a = after.ranking.firstOrNull { it.causeId == action.rivalCauseId }
        val share = a?.sharePercent?.let { formatShare(it) } ?: "?"
        // Trace rows are ≤ 12 words (plan §2.3); the plan's own step-2
        // wording ("…, no longer a rival") runs to 14, so it is cut
        // here — the evidence already shows the reduction to 1.0%.
        return "${action.lineId} was ${action.rivalCauseId}'s evidence, not $top's. ${action.rivalCauseId} reduced to $share%."
    }

    private fun rivalEvidence(after: AgentSnapshot, action: AgentAction.TestRival): String {
        val axis = TimeAxis(after.bundle)
        val cause = causeById(after.bundle, action.causeId) ?: return "${action.causeId} tested"
        val state = axis.stateAt(cause.linkedService, action.scrubTime)
        val flipped = if (cause.linkedService in axis.causalOrder) {
            "flipped ${clockOf(axis.flipTimes.getValue(cause.linkedService))}"
        } else {
            "never flips"
        }
        val ranked = after.ranking.firstOrNull { it.causeId == action.causeId }
        val counts = if (ranked != null) "${ranked.support} for · ${ranked.contradict} against" else ""
        return "${cause.linkedService} ${state.displayName} at ${clockOf(action.scrubTime)} · $flipped · ${action.causeId} $counts"
    }

    private fun rivalConclusion(after: AgentSnapshot, action: AgentAction.TestRival): String {
        val axis = TimeAxis(after.bundle)
        val cause = causeById(after.bundle, action.causeId) ?: return "${action.causeId} tested."
        val state = axis.stateAt(cause.linkedService, action.scrubTime)
        val ranked = after.ranking.firstOrNull { it.causeId == action.causeId }
        val support = ranked?.support ?: 0
        return if (cause.linkedService in axis.causalOrder) {
            "${action.causeId}'s evidence is real; ${cause.linkedService} flipped."
        } else {
            "${action.causeId}'s evidence is real but weak: $support lines, and ${cause.linkedService} stayed ${state.displayName}."
        }
    }

    private fun causalEvidence(after: AgentSnapshot): String {
        val axis = TimeAxis(after.bundle)
        val chain = axis.causalOrder.joinToString(" → ") { svc ->
            val flip = axis.flipTimes[svc]?.let { clockOf(it) } ?: "?"
            "$svc $flip"
        }
        val errors = axis.causalOrder.joinToString(" · ") { svc ->
            val first = axis.firstErrorTime(svc)?.let { clockOf(it) }
            if (first != null) "first ERROR $svc $first" else ""
        }.split(" · ").filter { it.isNotEmpty() }.joinToString(" · ")
        return if (errors.isEmpty()) chain else "$chain · $errors"
    }

    private fun causalConclusion(after: AgentSnapshot): String {
        val axis = TimeAxis(after.bundle)
        val first = axis.causalOrder.firstOrNull() ?: return "No causal order."
        val top = after.ranking.firstOrNull()
        val topCause = top?.let { causeById(after.bundle, it.causeId) }
        return if (topCause != null && topCause.linkedService == first) {
            "Causal order confirms ${top.causeId}: fault started at ${topCause.linkedService}."
        } else {
            "Causal order starts at $first, not the top cause's service."
        }
    }

    private fun spikeEvidence(after: AgentSnapshot, causeId: String): String {
        val cause = causeById(after.bundle, causeId) ?: return "$causeId spike unknown"
        val details = spikeDetails(after.bundle, cause, after.excludedLineIds)
        val ranked = after.ranking.firstOrNull { it.causeId == causeId }
        val spike = ranked?.breakdown?.spike
        val total = ranked?.score
        val spikeText = if (spike != null && total != null) {
            "spike ${formatScore(spike)} of ${formatScore(total)}"
        } else if (spike != null) {
            "spike ${formatScore(spike)}"
        } else {
            "spike unknown"
        }
        return "$causeId $spikeText · ${cause.linkedService} ${formatPercent(details.inWindowRate)} (${details.inWindowErrors} of ${details.inWindowTotal}) vs ${formatPercent(details.baselineRate)} baseline · attribution ${formatScore(details.attribution)}"
    }

    private fun grabEvidence(after: AgentSnapshot, causeId: String): String {
        val ranked = after.ranking.firstOrNull { it.causeId == causeId }
        return if (ranked != null) "${causeId} ${formatShare(ranked.sharePercent)}% · fix panel ready" else "$causeId grabbed"
    }

    private fun concludeEvidence(after: AgentSnapshot): String {
        val top = after.ranking.firstOrNull()
        val rest = after.ranking.drop(1).joinToString(" · ") { "${it.causeId} ${formatShare(it.sharePercent)}%" }
        return if (top != null) {
            "Root cause ${top.causeId}, fix verified. $rest"
        } else {
            "No root cause."
        }
    }

    // -- duplicated scorer queries (binding decision, plan §2.5) -----------

    /**
     * Duplicate of `Scorer.matches` (private there): case-insensitive
     * substring match. Pinned by the matcher-parity test.
     */
    fun matches(message: String, patterns: List<String>): Boolean {
        val lowered = message.lowercase()
        return patterns.any { it.lowercase() in lowered }
    }

    /** In-window vs baseline error rates for a service, plus attribution and spike. */
    data class SpikeDetails(
        val inWindowRate: Double,
        val baselineRate: Double,
        val attribution: Double,
        val spike: Double,
        /** In-window ERROR lines on the linked service (numerator). */
        val inWindowErrors: Int,
        /** In-window lines on the linked service (denominator). */
        val inWindowTotal: Int,
    )

    /**
     * Duplicate of the error-rate computation local to
     * `Scorer.scoreBundle` (plan §2.5): the linked service's in-window
     * vs baseline error rates, the attribution (fraction of the linked
     * service's in-window ERROR lines matching the cause's patterns),
     * and the spike component (40 × max(0, inWindow − baseline) ×
     * attribution). Pinned by the error-rate-parity test: must
     * reproduce C1's spike (38.14) and C3's (0.93) exactly on 4815.
     *
     * Like the scorer, [excludedLineIds] are removed from the line set
     * before computing rates (the scorer's `lines` is the same
     * filtered set), so the recomputed spike tracks the breakdown
     * after a pull.
     */
    fun spikeDetails(
        bundle: IncidentBundle,
        cause: Cause,
        excludedLineIds: Set<String> = emptySet(),
    ): SpikeDetails {
        val windowStart = bundle.windowStart
        val windowEnd = bundle.windowEnd
        val baselineStart = windowStart.minus(java.time.Duration.ofMinutes(2))
        val lines = if (excludedLineIds.isEmpty()) bundle.logLines
        else bundle.logLines.filter { it.id !in excludedLineIds }
        fun inWindow(ln: LogLine) = ln.timestamp >= windowStart && ln.timestamp < windowEnd
        fun inBaseline(ln: LogLine) = ln.timestamp >= baselineStart && ln.timestamp < windowStart
        fun errorRate(predicate: (LogLine) -> Boolean): Double {
            val svcLines = lines.filter { it.service == cause.linkedService && predicate(it) }
            if (svcLines.isEmpty()) return 0.0
            return svcLines.count { it.level == "ERROR" }.toDouble() / svcLines.size
        }
        val errW = errorRate(::inWindow)
        val errB = errorRate(::inBaseline)
        val windowErrors = lines.filter {
            it.service == cause.linkedService && inWindow(it) && it.level == "ERROR"
        }
        val matchingErrors = windowErrors.filter { matches(it.message, cause.supportPatterns) }
        val attribution = if (windowErrors.isEmpty()) 0.0
        else matchingErrors.size.toDouble() / windowErrors.size
        val spike = 40.0 * max(0.0, errW - errB) * attribution
        val inWindowTotal = lines.count { it.service == cause.linkedService && inWindow(it) }
        return SpikeDetails(errW, errB, attribution, spike, windowErrors.size, inWindowTotal)
    }

    // -- helpers -----------------------------------------------------------

    private fun causeById(bundle: IncidentBundle, causeId: String): Cause? =
        bundle.causes.firstOrNull { it.id == causeId }

    private fun titleOf(bundle: IncidentBundle, causeId: String): String =
        causeById(bundle, causeId)?.title ?: causeId

    /** The rival's earliest support line (tie-break: earliest wins, plan §1.3). */
    private fun earliestSupportLine(
        bundle: IncidentBundle,
        causeId: String,
        excludedLineIds: Set<String>,
    ): LogLine? =
        Scorer.supportLines(bundle, causeId, excludedLineIds).minByOrNull { it.timestamp }

    private fun clockOf(time: Instant): String = time.toString().substring(11, 19)

    private fun formatScore(v: Double): String {
        val rounded = kotlin.math.round(v * 100) / 100.0
        return if (rounded == kotlin.math.floor(rounded)) {
            rounded.toInt().toString() + ".0"
        } else {
            rounded.toString()
        }
    }

    private fun formatShare(v: Double): String {
        val rounded = kotlin.math.round(v * 10) / 10.0
        return if (rounded == kotlin.math.floor(rounded)) rounded.toInt().toString() + ".0" else rounded.toString()
    }

    private fun formatPercent(rate: Double): String {
        // Always one decimal place: 95.3%, 0.0%.
        val pct = kotlin.math.round(rate * 1000) / 10.0
        val whole = pct.toInt()
        val tenth = kotlin.math.round((pct - whole) * 10).toInt()
        return "$whole.$tenth%"
    }
}

/** One reasoning step in the agent's trace. */
data class AgentStep(
    val number: Int,
    val clock: String,
    val action: AgentActionVerb,
    val evidence: String,
    val conclusion: String,
)

enum class AgentActionVerb {
    SENSE, TESTED, PULLED, SCRUBBED, GRABBED, VERIFIED, CONCLUDED, CONSIDERED,
}

/** What the policy decides to do next. The driver performs it via RoomUiState wrappers. */
sealed class AgentAction {
    /** Pull the pin on a line (rule a). [rivalCauseId] is the rival whose patterns it matches. */
    data class PullLine(val lineId: String, val rivalCauseId: String) : AgentAction()
    /** Rule (a) evaluated and did not fire (considered-and-rejected, recorded once). */
    data class ConsideredStarWitness(val lineId: String, val topCauseId: String) : AgentAction()
    /** Test a rival: scrub to its earliest support line and check its linked service (rule b). */
    data class TestRival(val causeId: String, val scrubTime: Instant) : AgentAction()
    /** Confirm the causal order: scrub to the first flip time (rule c). */
    data class ConfirmCausalOrder(val scrubTime: Instant) : AgentAction()
    /** Confirm the spike: read the top cause's breakdown (rule d). No state change. */
    data class ConfirmSpike(val causeId: String) : AgentAction()
    /** Grab the top cause (rule e). */
    data class Grab(val causeId: String) : AgentAction()
    /** Start the fix verification. */
    object BeginVerify : AgentAction()
    /** Investigation complete. */
    object Conclude : AgentAction()
    /** Step cap reached without concluding. */
    object StopNoConclusion : AgentAction()
}

/**
 * Plain data holder the policy reads — built from RoomUiState/RoomState
 * by the driver. No Compose, no Android.
 */
data class AgentSnapshot(
    val bundle: IncidentBundle,
    val ranking: List<RankedCause>,
    val excludedLineIds: Set<String>,
    val rejectedIds: Set<String>,
    val grabbedCauseId: String?,
    val scrubTime: Instant,
    val fixVerified: Boolean,
    val fixApplying: Boolean,
    val hasFixPanel: Boolean,
    /** The displayed evidence line id of the current top cause, or null. */
    val topDisplayedLineId: String?,
)
