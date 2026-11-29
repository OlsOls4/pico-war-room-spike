package com.pico.warroom

/**
 * W2 triage state: the frozen bundle, the set of rejected causes, and
 * the ranking of the survivors.
 *
 * The collapse (200 lines -> 3 causes, kept 64, discarded duplicate 119
 * / stale 9 / unrelated 8) is computed once from the full bundle — it
 * describes what the collapse did. Rejecting a cause re-ranks the
 * survivors with shares renormalised (W1 contract: dropping C3 gives
 * C1 88.4%, C2 11.6%); it does not rewrite the collapse accounting.
 * The header label counts surviving causes, so after a rejection it
 * reads e.g. "200 lines -> 2 causes" — never "0 log lines".
 */
class TriageState(val bundle: IncidentBundle) {

    private val rejected = LinkedHashSet<String>()

    val rejectedIds: Set<String> get() = rejected.toSet()

    /** Ranking of the surviving causes, best first. */
    val ranking: List<RankedCause>
        get() = Scorer.scoreBundle(bundle, rejected).ranking

    /** The original collapse accounting (full bundle). */
    val collapse: CollapseAccounting
        get() = Scorer.collapseAccounting(bundle)

    /**
     * Header label: total lines -> surviving causes, pluralised
     * correctly ("1 cause", never "1 causes"). Loop 1 Wave 2b fixes
     * the source string itself (the display layer in MainActivity
     * used to paper over it because the test below pinned the bug).
     */
    val collapseLabel: String
        get() {
            val count = bundle.causes.size - rejected.size
            val noun = if (count == 1) "cause" else "causes"
            return "${bundle.logLines.size} lines -> $count $noun"
        }

    val survivingCauseCount: Int
        get() = bundle.causes.size - rejected.size

    /** Reject a cause and re-rank the survivors. No-op for unknown ids. Returns false if nothing changed. */
    fun reject(causeId: String): Boolean {
        if (causeId !in bundle.causes.map { it.id }) return false
        if (survivingCauseCount <= 1) return false // never reject the last cause
        return rejected.add(causeId)
    }

    /** Restore a rejected cause. Returns false if it was not rejected. */
    fun restore(causeId: String): Boolean = rejected.remove(causeId)

    /** Restore all causes. */
    fun reset() {
        rejected.clear()
    }

    fun isRejected(causeId: String): Boolean = causeId in rejected
}
