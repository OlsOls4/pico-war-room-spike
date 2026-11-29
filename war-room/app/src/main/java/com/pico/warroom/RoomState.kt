package com.pico.warroom

/**
 * W3 room state: the W2 triage state plus the operator's grab.
 *
 * The grab is the demo's climax (refined design §1, 30–40s) and the
 * lesson of D2's cold-test failure (BUILD-CONSTRAINTS.md #6): it must be
 * a visible, deliberate action — the grabbed card moves to the centre,
 * the others recede, the fix panel appears — never auto-fired, never a
 * border-colour change only. Nothing in this class grabs on its own:
 * the only way a grab exists is an explicit [grab] call (the UI's GRAB
 * button). There is no auto-grab on load, on collapse, or on reject.
 *
 * The room arrangement is a pure derivation of (rejected set, grabbed
 * cause): the same inputs always give the same arrangement, so the
 * re-arrange is deterministic and testable.
 *
 * The bundle carries ONE prepared fix — the fix for the incident's
 * leading cause (the original #1 ranking, C1 here: roll back the
 * gateway config, fail over to pay-gw-2). The fix panel is shown only
 * when the grabbed cause is that cause. Grabbing a decoy still
 * re-arranges the room around it, but there is no prepared fix for it
 * (fixPanel == null); per-cause fixes are not in the bundle format yet.
 * The fix is never invented: fixPanel is either the bundle's fix
 * verbatim or absent.
 */
class RoomState(val bundle: IncidentBundle) {

    val triage = TriageState(bundle)

    /** W4: the time axis. Scrubbing it re-colours the room and filters
     * live evidence; it never touches the grab or the rejected set. */
    val timeAxis = TimeAxis(bundle)

    /**
     * The replay cursor. Starts at the end of the axis — the full
     * incident — so the initial screen is exactly the W2/W3 triage
     * view. Scrubbing left replays the incident backwards.
     */
    var scrubTime: java.time.Instant = timeAxis.axisEnd
        private set

    /** The cause the bundle's prepared fix addresses: the original #1 ranking. */
    val fixCauseId: String =
        Scorer.scoreBundle(bundle).ranking.first().causeId

    var grabbedCauseId: String? = null
        private set

    /**
     * Loop 1 Rank 2 — pull the pin: log-line ids the operator pulled.
     * Per incident (a re-roll builds a fresh RoomState, so a new
     * incident starts with no pulled lines). The set is the UI-facing
     * exclusion state; the scorer itself stays pure (it takes the set
     * as a parameter and never holds it).
     */
    private val excludedLines = LinkedHashSet<String>()
    private val lineIds: Set<String> = bundle.logLines.map { it.id }.toSet()

    /** Pulled line ids, in pull order. */
    val excludedLineIds: Set<String> get() = excludedLines.toSet()

    /** Pull the pin on a line: exclude it from the ranking. No-op for
     * unknown ids. Returns false if nothing changed. */
    fun excludeLine(lineId: String): Boolean {
        if (lineId !in lineIds) return false
        return excludedLines.add(lineId)
    }

    /** Push a pulled pin back in. Returns false if it was not pulled. */
    fun includeLine(lineId: String): Boolean = excludedLines.remove(lineId)

    /**
     * Toggle a line's exclusion. Returns true if the line is now
     * excluded, false if it is now restored (or unknown — unknown ids
     * never enter the set).
     */
    fun toggleExcludedLine(lineId: String): Boolean {
        if (lineId in excludedLines) {
            excludedLines.remove(lineId)
            return false
        }
        if (lineId !in lineIds) return false
        excludedLines.add(lineId)
        return true
    }

    /** Ranking with pulled lines excluded (re-ranked live, shares renormalised). */
    val ranking: List<RankedCause>
        get() = Scorer.scoreBundle(bundle, triage.rejectedIds, excludedLines).ranking

    // Passthroughs so W2 call sites keep working unchanged.
    val collapse: CollapseAccounting get() = triage.collapse

    /**
     * Headline label: total lines -> causes that still have at least
     * one pinned line standing (not rejected, and not all pulled).
     * Pulling every pinned line of a cause drops it from the count —
     * the cause is eliminated from the triage, even though the scorer
     * still ranks it at the floor. With nothing pulled this is exactly
     * TriageState's label ("200 lines -> 3 causes"); pluralised
     * correctly ("1 cause"). Every cause in the shipped bundles
     * carries pinned evidence, so the count only drops on a pull or
     * a reject — never on load.
     */
    val collapseLabel: String
        get() {
            val count = bundle.causes.count { cause ->
                !triage.isRejected(cause.id) &&
                    cause.pinnedEvidence.any { it !in excludedLines }
            }
            val noun = if (count == 1) "cause" else "causes"
            return "${bundle.logLines.size} lines -> $count $noun"
        }
    val survivingCauseCount: Int get() = triage.survivingCauseCount
    val rejectedIds: Set<String> get() = triage.rejectedIds

    // W4 passthroughs: the room at the scrub moment.
    val wavefront: Wavefront get() = timeAxis.wavefrontAt(scrubTime)
    val serviceStatesAtScrub: Map<String, ServiceState>
        get() = timeAxis.statesAt(scrubTime)
    val narration: String get() = timeAxis.narrationAt(scrubTime)

    /** A cause's support lines live at the scrub moment (of its full total). */
    fun liveSupport(causeId: String): Int = timeAxis.liveSupport(causeId, scrubTime)

    /** A cause's pinned evidence ids live at the scrub moment, in time order. */
    fun livePinned(causeId: String): List<String> = timeAxis.livePinned(causeId, scrubTime)

    /** A cause's contradicting lines live at the scrub moment. */
    fun liveContradict(causeId: String): Int = timeAxis.liveContradict(causeId, scrubTime)

    /** Surviving causes with live support at the scrub moment, in rank order. */
    val implicatedCauses: List<String>
        get() = timeAxis.implicatedCauses(scrubTime, ranking.map { it.causeId })

    /**
     * Move the replay cursor. Clamped to the axis — scrubbing before
     * the first log line or past the last is a no-op at the boundary,
     * never an error. Returns false if the cursor did not move.
     * Scrubbing is display-only: it never changes the ranking, the
     * grab, or the rejected set.
     */
    fun scrubTo(time: java.time.Instant): Boolean {
        val clamped = when {
            time < timeAxis.axisStart -> timeAxis.axisStart
            time > timeAxis.axisEnd -> timeAxis.axisEnd
            else -> time
        }
        if (clamped == scrubTime) return false
        scrubTime = clamped
        return true
    }

    fun isRejected(causeId: String): Boolean = triage.isRejected(causeId)

    /**
     * The fix panel: the bundle's fix, shown only when the grabbed cause
     * is the one the fix addresses. Null when nothing is grabbed, or
     * when a decoy (with no prepared fix) is grabbed.
     */
    val fixPanel: Fix?
        get() = if (grabbedCauseId != null && grabbedCauseId == fixCauseId) bundle.fix else null

    /**
     * Room arrangement, derived deterministically from the rejected set
     * plus the grab. Order: grabbed cause first (CENTRE), other
     * survivors in rank order (RECEDED while a grab exists, IN_PLACE
     * otherwise), rejected causes last (REJECTED_DIMMED).
     */
    val arrangement: List<ArrangedCause>
        get() {
            val grabbed = grabbedCauseId
            val ordered = ArrayList<ArrangedCause>()
            if (grabbed != null) {
                val g = ranking.firstOrNull { it.causeId == grabbed }
                if (g != null) {
                    ordered.add(ArrangedCause(g.causeId, g.title, RoomPosition.CENTRE, g.rank))
                }
            }
            for (ranked in ranking) {
                if (ranked.causeId == grabbed) continue
                val pos = if (grabbed != null) RoomPosition.RECEDED else RoomPosition.IN_PLACE
                ordered.add(ArrangedCause(ranked.causeId, ranked.title, pos, ranked.rank))
            }
            for (cause in bundle.causes) {
                if (isRejected(cause.id)) {
                    ordered.add(
                        ArrangedCause(cause.id, cause.title, RoomPosition.REJECTED_DIMMED, 0),
                    )
                }
            }
            return ordered
        }

    /**
     * Grab a cause: the operator's deliberate choice. Only a surviving
     * cause can be grabbed — rejected causes cannot be grabbed, unknown
     * ids are a no-op, and re-grabbing the already-grabbed cause changes
     * nothing. Grabbing a different cause re-arranges the room around
     * the new choice. Returns false if nothing changed.
     */
    fun grab(causeId: String): Boolean {
        if (causeId !in bundle.causes.map { it.id }) return false
        if (isRejected(causeId)) return false
        if (grabbedCauseId == causeId) return false
        grabbedCauseId = causeId
        return true
    }

    /**
     * Release the grab; the room returns to the triage layout.
     * Returns false if nothing was grabbed.
     */
    fun release(): Boolean {
        if (grabbedCauseId == null) return false
        grabbedCauseId = null
        return true
    }

    /**
     * Reject a cause (W2 path). The grabbed cause cannot be rejected —
     * it is the chosen fix; release the grab first. Delegates to
     * TriageState otherwise.
     */
    fun reject(causeId: String): Boolean {
        if (causeId == grabbedCauseId) return false
        return triage.reject(causeId)
    }

    fun restore(causeId: String): Boolean = triage.restore(causeId)

    /** Restore all causes, release any grab, and return the cursor to the full incident. */
    fun reset() {
        triage.reset()
        excludedLines.clear()
        grabbedCauseId = null
        scrubTime = timeAxis.axisEnd
    }

    /**
     * Loop 1 Rank 6 — a serialisable snapshot of the demo state, so a
     * config change can restore the room exactly instead of replaying
     * the collapse staging. Pure data capture / re-application: the
     * state-machine logic above is untouched. [restore] re-applies
     * rejects (never rejecting the last survivor), re-grabs (a no-op
     * if the cause was rejected or unknown) and re-seeks (clamped to
     * the axis by [scrubTo]).
     */
    fun snapshot(): RoomSnapshot = RoomSnapshot(
        rejectedIds = rejectedIds.toList(),
        grabbedCauseId = grabbedCauseId,
        scrubTimeMillis = scrubTime.toEpochMilli(),
        excludedLineIds = excludedLineIds.toList(),
    )

    fun restore(snapshot: RoomSnapshot) {
        // Pulled lines first (they never affect reject/grab eligibility).
        excludedLines.clear()
        for (id in snapshot.excludedLineIds) {
            if (id in lineIds) excludedLines.add(id)
        }
        for (id in snapshot.rejectedIds) {
            if (survivingCauseCount <= 1) break
            triage.reject(id)
        }
        snapshot.grabbedCauseId?.let { grab(it) }
        scrubTo(java.time.Instant.ofEpochMilli(snapshot.scrubTimeMillis))
    }
}

/** Serializable demo state for config-change survival (Loop 1 Rank 6). */
data class RoomSnapshot(
    val rejectedIds: List<String>,
    val grabbedCauseId: String?,
    /** [RoomState.scrubTime] as epoch millis. */
    val scrubTimeMillis: Long,
    /** Pulled line ids, in pull order (Loop 1 Rank 2). */
    val excludedLineIds: List<String> = emptyList(),
)

/** Where a cause sits in the room. */
enum class RoomPosition {
    /** Triage layout, no grab: cards in rank order, equal standing. */
    IN_PLACE,
    /** The grabbed cause: moved to the centre, enlarged. */
    CENTRE,
    /** A surviving cause while another is grabbed: receded, dimmed. */
    RECEDED,
    /** A rejected cause: dimmed at the bottom. */
    REJECTED_DIMMED,
}

data class ArrangedCause(
    val causeId: String,
    val title: String,
    val position: RoomPosition,
    /** Rank among survivors; 0 for a rejected cause. */
    val rank: Int,
)
