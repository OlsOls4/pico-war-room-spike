package com.pico.warroom

import java.time.Duration
import kotlin.math.max
import kotlin.math.round
import kotlin.math.sqrt

/**
 * Deterministic scorer for War-Room incident bundles — a faithful port
 * of w1/scorer.py (Python, stdlib only). Same weights, same rules, same
 * rounding, so the Kotlin ranking must match the Python one exactly:
 * C1 79.78 / 82.9%, C2 10.5 / 10.9%, C3 5.93 / 6.2% on incident-4815.
 *
 * Bundle format 1.1 (Loop 1): the scoring patterns live IN THE BUNDLE
 * — each cause carries its own `support_patterns` /
 * `contradict_patterns` (see Model.kt). This scorer holds NO
 * per-cause-id rule table: it derives every ranking from the bundle's
 * patterns, never from cause ids and never from ground truth. A cause
 * whose id this code has never seen scores by its bundle patterns
 * (or at the floor if it carries none) — it never crashes.
 * Format 1.1 bundles carry their patterns in the bundle
 * itself (Loop 9: the frozen incident-4815.json was migrated from
 * 1.0.0 to 1.1.0 with the patterns embedded, identical values, and
 * the Model.kt migration shim deleted), so it scores exactly as
 * before with no cause-id-keyed table anywhere.
 *
 * Rules per cause:
 *  1. Support lines: in-window 5.0 x sqrt(n), out-of-window 3.0 x sqrt(n).
 *  2. Pinned evidence: 2.0 per pinned id that exists AND matches a
 *     support pattern, capped at 10.0.
 *  3. Error-rate spike: 40.0 x (in-window error rate - baseline error
 *     rate, floored at 0) x attribution — the fraction of the linked
 *     service's in-window ERROR lines matching this cause's patterns.
 *  4. Contradicting lines: in-window healthy ("ok") lines from the
 *     linked service, plus lines matching contradict patterns:
 *     1.5 each in-window, 1.0 each out-of-window, subtracted.
 * Scores are floored at 0.5, normalised to percentage shares, ties
 * break by cause id. Never reads ground truth — it is not in the model.
 */
object Scorer {

    // Tunable weights (identical to scorer.py).
    private const val SUPPORT_IN_W = 5.0
    private const val SUPPORT_OUT_W = 3.0
    private const val PINNED_W = 2.0
    private const val PINNED_CAP = 10.0
    private const val SPIKE_W = 40.0
    private const val CONTRADICT_IN_W = 1.5
    private const val CONTRADICT_OUT_W = 1.0
    private const val SCORE_FLOOR = 0.5

    private fun matches(message: String, patterns: List<String>): Boolean {
        val lowered = message.lowercase()
        return patterns.any { it.lowercase() in lowered }
    }

    private fun round2(v: Double): Double = round(v * 100) / 100.0
    private fun round1(v: Double): Double = round(v * 10) / 10.0

    /**
     * Log lines matching this cause's support patterns, earliest first.
     * W4's time axis filters these by timestamp: the evidence that is
     * *live* at a scrub time is the support that has happened by then.
     * The scorer's own support counts come from this same list, so the
     * live counts and the ranking can never disagree about what counts.
     *
     * Loop 1 Wave 2b — pull the pin: [excludedLineIds] are lines the
     * operator pulled; they never count as support.
     */
    fun supportLines(
        bundle: IncidentBundle,
        causeId: String,
        excludedLineIds: Set<String> = emptySet(),
    ): List<LogLine> {
        // Unknown cause id: no patterns, no support — never a crash.
        val cause = bundle.causes.firstOrNull { it.id == causeId } ?: return emptyList()
        return bundle.logLines
            .filter { it.id !in excludedLineIds && matches(it.message, cause.supportPatterns) }
            .sortedBy { it.timestamp }
    }

    /**
     * Log lines contradicting this cause (the scorer's definition:
     * in-window healthy "ok" lines from the linked service, plus lines
     * matching the cause's contradict patterns), earliest first.
     *
     * Loop 1 Wave 2b — pull the pin: [excludedLineIds] are lines the
     * operator pulled; they never count as contradicting evidence.
     */
    fun contradictLines(
        bundle: IncidentBundle,
        causeId: String,
        excludedLineIds: Set<String> = emptySet(),
    ): List<LogLine> {
        // Unknown cause id: no contradicting lines — never a crash.
        val cause = bundle.causes.firstOrNull { it.id == causeId } ?: return emptyList()
        val contradictPatterns = cause.contradictPatterns
        val linked = cause.linkedService
        val windowStart = bundle.windowStart
        val windowEnd = bundle.windowEnd
        fun inWindow(ln: LogLine) = ln.timestamp >= windowStart && ln.timestamp < windowEnd
        val ids = HashSet<String>()
        for (ln in bundle.logLines) {
            if (ln.id in excludedLineIds) continue
            if (ln.service == linked && ln.level == "INFO"
                && "ok" in ln.message.lowercase() && inWindow(ln)
            ) ids.add(ln.id)
            if (matches(ln.message, contradictPatterns)) ids.add(ln.id)
        }
        val byId = bundle.logLines.associateBy { it.id }
        return ids.map { byId[it]!! }.sortedBy { it.timestamp }
    }

    /** Remaining/discarded accounting for the collapse. Port of `collapse_accounting`. */
    fun collapseAccounting(bundle: IncidentBundle): CollapseAccounting {
        val lines = bundle.logLines
        val evidenceIds = HashSet<String>()
        for (cause in bundle.causes) {
            evidenceIds.addAll(cause.pinnedEvidence)
            evidenceIds.addAll(cause.contradictingEvidence)
        }
        val allSupport = bundle.causes.flatMap { it.supportPatterns }
        val allContradict = bundle.causes.flatMap { it.contradictPatterns }
        val linkedServices = bundle.causes.map { it.linkedService }.toSet()

        fun inWindow(ln: LogLine) =
            ln.timestamp >= bundle.windowStart && ln.timestamp < bundle.windowEnd

        var kept = 0
        var duplicate = 0
        var stale = 0
        var unrelated = 0
        val seen = HashSet<Pair<String, String>>()
        for (ln in lines) {
            val isEvidence = ln.id in evidenceIds
                || matches(ln.message, allSupport)
                || matches(ln.message, allContradict)
                || (ln.service in linkedServices && ln.level == "INFO"
                    && "ok" in ln.message.lowercase() && inWindow(ln))
            if (isEvidence) {
                kept++
            } else {
                val key = ln.service to ln.message
                if (key in seen) duplicate++
                else if (ln.timestamp < bundle.windowStart) stale++
                else unrelated++
            }
            seen.add(ln.service to ln.message)
        }
        return CollapseAccounting(
            totalLines = lines.size,
            keptLines = kept,
            discardedDuplicate = duplicate,
            discardedStale = stale,
            discardedUnrelated = unrelated,
            causes = bundle.causes.size,
            label = "${lines.size} lines -> ${bundle.causes.size} causes",
        )
    }

    /**
     * Rank the bundle's causes. [rejectedIds] are excluded before scoring
     * (the reject path: re-rank the survivors, shares renormalised).
     *
     * Loop 1 Wave 2b — pull the pin: [excludedLineIds] is the symmetric
     * line-level exclusion. A pulled line is gone from the scorer's
     * view of the incident entirely: it cannot support, contradict,
     * pin, or drive the error-rate spike — the ranking is computed
     * over the surviving lines only. That full removal is what the
     * acceptance numbers require: excluding a line from support /
     * contradict / pinned alone does NOT reproduce the gateway flip
     * (C1 keeps its spike and stays #1 at 76.2%); only removing the
     * lines from the spike's error rate and attribution flips the
     * ranking to C2 at 91.3% (verified against the real 4815 bundle
     * in Wave2bTest). The collapse accounting below still uses the
     * full bundle — the collapse already happened; only the cause
     * ranking re-runs. Pure and deterministic: same inputs, same
     * ranking; unknown ids are no-ops.
     */
    fun scoreBundle(
        bundle: IncidentBundle,
        rejectedIds: Set<String> = emptySet(),
        excludedLineIds: Set<String> = emptySet(),
    ): ScoreResult {
        val lines = if (excludedLineIds.isEmpty()) bundle.logLines
        else bundle.logLines.filter { it.id !in excludedLineIds }
        val byId = lines.associateBy { it.id }
        val windowStart = bundle.windowStart
        val windowEnd = bundle.windowEnd
        val baselineStart = windowStart.minus(Duration.ofMinutes(2))

        fun inWindow(ln: LogLine) = ln.timestamp >= windowStart && ln.timestamp < windowEnd
        fun inBaseline(ln: LogLine) = ln.timestamp >= baselineStart && ln.timestamp < windowStart

        fun errorRate(service: String, predicate: (LogLine) -> Boolean): Pair<Double, Int> {
            val svcLines = lines.filter { it.service == service && predicate(it) }
            if (svcLines.isEmpty()) return 0.0 to 0
            val errors = svcLines.count { it.level == "ERROR" }
            return (errors.toDouble() / svcLines.size) to errors
        }

        val survivors = bundle.causes.filter { it.id !in rejectedIds }
        val ranked = ArrayList<RankedCause>()
        for (cause in survivors) {
            val supportPatterns = cause.supportPatterns
            val linked = cause.linkedService

            val supportLines = supportLines(bundle, cause.id, excludedLineIds)
            val supportIn = supportLines.filter { inWindow(it) }
            val supportOut = supportLines.filter { !inWindow(it) }

            val contradictLines = contradictLines(bundle, cause.id, excludedLineIds)
            val contradictIn = contradictLines.filter { inWindow(it) }
            val contradictOut = contradictLines.filter { !inWindow(it) }

            val pinnedExisting = cause.pinnedEvidence.filter { it in byId }
            val pinnedMatched = pinnedExisting.count { matches(byId[it]!!.message, supportPatterns) }

            val (errW, _) = errorRate(linked, ::inWindow)
            val (errB, _) = errorRate(linked, ::inBaseline)
            val spike = max(0.0, errW - errB)
            val windowErrors = lines.filter {
                it.service == linked && inWindow(it) && it.level == "ERROR"
            }
            val matchingErrors = windowErrors.filter { matches(it.message, supportPatterns) }
            val attribution = if (windowErrors.isEmpty()) 0.0
            else matchingErrors.size.toDouble() / windowErrors.size

            val supportScore = SUPPORT_IN_W * sqrt(supportIn.size.toDouble()) +
                SUPPORT_OUT_W * sqrt(supportOut.size.toDouble())
            val pinnedScore = minOf(PINNED_CAP, PINNED_W * pinnedMatched)
            val spikeScore = SPIKE_W * spike * attribution
            val contradictScore = CONTRADICT_IN_W * contradictIn.size +
                CONTRADICT_OUT_W * contradictOut.size
            val total = max(
                SCORE_FLOOR,
                supportScore + pinnedScore + spikeScore - contradictScore,
            )

            ranked.add(
                RankedCause(
                    causeId = cause.id,
                    title = cause.title,
                    rank = 0, // assigned after sorting
                    score = round2(total),
                    sharePercent = 0.0, // assigned after normalising
                    support = supportIn.size + supportOut.size,
                    supportInWindow = supportIn.size,
                    contradict = contradictIn.size + contradictOut.size,
                    contradictInWindow = contradictIn.size,
                    pinnedEvidence = pinnedExisting.sorted(),
                    pinnedMatched = pinnedMatched,
                    breakdown = ScoreBreakdown(
                        support = round2(supportScore),
                        pinned = round2(pinnedScore),
                        spike = round2(spikeScore),
                        contradict = round2(-contradictScore),
                    ),
                ),
            )
        }

        val totalScore = ranked.sumOf { it.score }
        val withShares = ranked.map {
            it.copy(sharePercent = round1(100.0 * it.score / totalScore))
        }
        val sorted = withShares.sortedWith(compareByDescending<RankedCause> { it.score }.thenBy { it.causeId })
        val final = sorted.mapIndexed { i, r -> r.copy(rank = i + 1) }

        // Collapse accounting describes the original collapse (all causes);
        // rejection re-ranks survivors, it does not rewrite the accounting.
        return ScoreResult(
            incidentId = bundle.incidentId,
            ranking = final,
            collapse = collapseAccounting(bundle),
        )
    }
}
