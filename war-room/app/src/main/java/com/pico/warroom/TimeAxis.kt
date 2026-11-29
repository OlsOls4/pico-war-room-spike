package com.pico.warroom

import java.time.Instant

/**
 * W4 — the time axis as a genuine state change (refined design §2).
 *
 * The room is a corridor along time. Scrubbing the floor timeline moves
 * a replay cursor through the incident, and the room's state at that
 * moment is derived from the bundle — nothing is invented, nothing is
 * hard-coded:
 *
 * - Each service's state at time t is the latest `service_states`
 *   snapshot at or before t (a service with no snapshot yet is OK —
 *   the pre-incident baseline). Behind the wavefront the room is red,
 *   ahead of it still green; after the fix it recovers.
 * - Each cause's *live* evidence at time t is the evidence whose log
 *   line has already happened by t (support lines, pinned lines and
 *   contradicting lines, all filtered by timestamp through the
 *   scorer's own pattern lists). Scrubbing back to 03:13 shows a room
 *   where only the deploy cause has any evidence at all.
 * - The wavefront is the causal chain: services ordered by the moment
 *   they first went non-OK, tie-broken by their first ERROR line
 *   (pay-gw 03:14:07 before checkout 03:14:11). A service that never
 *   flips (db, auth, shipping) is never on the wavefront — an ERROR
 *   line alone does not flip a service; only `service_states` does.
 *   (inventory flips at 03:16 with zero ERROR lines; auth has two
 *   ERROR lines at 03:13 and never flips.)
 *
 * The axis runs from the first log line (03:12:00) to the last
 * (03:21:30, "checkout recovering — 03:21"). Scrubbing to the end
 * shows the full incident: every service OK, all evidence live.
 * Scrubbing never changes the ranking — the scorer scores the whole
 * bundle; the axis only filters what is *shown* at a moment.
 */
class TimeAxis(val bundle: IncidentBundle) {

    /** First log line — the axis starts before the fault. */
    val axisStart: Instant = bundle.logLines.minOf { it.timestamp }

    /** Last log line — the axis ends on the recovery. */
    val axisEnd: Instant = bundle.logLines.maxOf { it.timestamp }

    private val linesById = bundle.logLines.associateBy { it.id }

    /** First time each service went non-OK (first non-OK snapshot), or null if it never flipped. */
    val flipTimes: Map<String, Instant> =
        bundle.serviceStates.mapValues { (_, snapshots) ->
            snapshots.firstOrNull { it.state != ServiceState.OK }?.timestamp
        }.filterValues { it != null }.mapValues { it.value!! }

    /**
     * The causal chain: services that ever flipped, in flip order.
     * Ties on flip time break by first ERROR line, then by name —
     * pay-gw (first ERROR 03:14:07) before checkout (03:14:11).
     */
    val causalOrder: List<String> =
        flipTimes.keys.sortedWith(
            compareBy<String> { flipTimes[it]!! }
                .thenBy { firstErrorTime(it) ?: Instant.MAX }
                .thenBy { it },
        )

    /** First ERROR line for a service, or null if it has none. */
    fun firstErrorTime(service: String): Instant? =
        bundle.logLines
            .filter { it.service == service && it.level == "ERROR" }
            .minOfOrNull { it.timestamp }

    /** A service's state at time t: latest snapshot at or before t, OK if none yet. */
    fun stateAt(service: String, time: Instant): ServiceState {
        val snapshots = bundle.serviceStates[service] ?: return ServiceState.OK
        return snapshots.lastOrNull { it.timestamp <= time }?.state ?: ServiceState.OK
    }

    /** Every service's state at time t. */
    fun statesAt(time: Instant): Map<String, ServiceState> =
        bundle.serviceStates.keys.associateWith { stateAt(it, time) }

    /** Services that have flipped by time t, in causal order. */
    fun crossedAt(time: Instant): List<String> =
        causalOrder.filter { flipTimes[it]!! <= time }

    /** The next service the fault will reach after time t, and when — null once all have flipped. */
    fun nextFlip(time: Instant): Pair<String, Instant>? =
        causalOrder.firstOrNull { flipTimes[it]!! > time }
            ?.let { it to flipTimes[it]!! }

    /** First time any service enters RECOVERING — the fix taking effect. Null if none ever does. */
    fun recoveryStart(): Instant? =
        bundle.serviceStates.values.flatten()
            .filter { it.state == ServiceState.RECOVERING }
            .minOfOrNull { it.timestamp }

    /** Flipped services whose state at time t is RECOVERING or OK again. */
    fun recoveredAt(time: Instant): List<String> =
        causalOrder.filter {
            val s = stateAt(it, time)
            s == ServiceState.RECOVERING || s == ServiceState.OK
        }

    /** True once every service is OK at time t. */
    fun allOkAt(time: Instant): Boolean =
        bundle.serviceStates.keys.all { stateAt(it, time) == ServiceState.OK }

    /** The wavefront at time t: what has crossed, where it sits, what is next. */
    fun wavefrontAt(time: Instant): Wavefront {
        val crossed = crossedAt(time)
        return Wavefront(
            crossed = crossed,
            frontier = crossed.lastOrNull(),
            next = nextFlip(time),
            positionFraction = if (causalOrder.isEmpty()) 1.0
            else crossed.size.toDouble() / causalOrder.size,
        )
    }

    /** A cause's support lines that have happened by time t (scorer patterns, timestamp-filtered). */
    fun liveSupport(causeId: String, time: Instant): Int =
        Scorer.supportLines(bundle, causeId).count { it.timestamp <= time }

    /** A cause's pinned evidence ids whose log lines have happened by time t, in time order. */
    fun livePinned(causeId: String, time: Instant): List<String> {
        val cause = bundle.causes.firstOrNull { it.id == causeId }
            ?: error("unknown cause $causeId")
        return cause.pinnedEvidence
            .mapNotNull { linesById[it] }
            .filter { it.timestamp <= time }
            .sortedBy { it.timestamp }
            .map { it.id }
    }

    /** A cause's contradicting lines that have happened by time t (scorer's definition). */
    fun liveContradict(causeId: String, time: Instant): Int =
        Scorer.contradictLines(bundle, causeId).count { it.timestamp <= time }

    /**
     * Causes with live support at time t, in ranking order. [survivingIds]
     * defaults to all causes; pass the triage survivors so a rejected
     * cause stops being implicated.
     */
    fun implicatedCauses(
        time: Instant,
        survivingIds: Collection<String> = bundle.causes.map { it.id },
    ): List<String> {
        val rankOrder = Scorer.scoreBundle(bundle).ranking.map { it.causeId }
        return rankOrder
            .filter { it in survivingIds && liveSupport(it, time) > 0 }
    }

    /** One-line narration of the room at time t, derived from the wavefront — the narration strip. */
    fun narrationAt(time: Instant): String {
        val clock = time.toString().substring(11, 19) // HH:MM:SS, UTC
        val wave = wavefrontAt(time)
        val recovered = recoveredAt(time)
        return when {
            wave.crossed.isEmpty() ->
                "$clock — all services healthy, before the fault"
            allOkAt(time) ->
                "$clock — all services ok · fault crossed ${wave.crossed.joinToString(", ")} · all recovered"
            else -> {
                val frontier = wave.frontier!!
                val parts = ArrayList<String>()
                parts.add("$clock — wavefront at $frontier: ${stateAt(frontier, time).displayName}")
                parts.add(
                    "crossed ${wave.crossed.joinToString(", ")} " +
                        "(${wave.crossed.size} of ${causalOrder.size})",
                )
                wave.next?.let { (service, at) ->
                    parts.add("next: $service ${at.toString().substring(11, 19)}")
                }
                if (recovered.isNotEmpty()) parts.add("recovering: ${recovered.joinToString(", ")}")
                parts.joinToString(" · ")
            }
        }
    }
}

/** The propagation wavefront at one scrub moment. */
data class Wavefront(
    /** Services the fault has reached by this time, in causal order. */
    val crossed: List<String>,
    /** The most recently crossed service — where green becomes red. Null before the fault. */
    val frontier: String?,
    /** The next service the fault will reach, and when. Null once all have flipped. */
    val next: Pair<String, Instant>?,
    /** Fraction of the causal chain crossed (0.0–1.0). */
    val positionFraction: Double,
)
