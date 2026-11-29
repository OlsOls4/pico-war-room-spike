package com.pico.warroom

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.Duration
import java.time.Instant

/**
 * Loop 3 — the state → Compose bridge. A plain-Kotlin holder wrapping a
 * [RoomState] (plus the UI-only state the Views MainActivity used to
 * keep in fields): fix verification, the re-roll seed, the collapse
 * staging, the verify animation. No Android dependencies, so it is
 * unit-testable (see RoomUiStateTest).
 *
 * Every mutation bumps [version], so Compose re-reads the derived
 * getters ([ranking], [arrangement], [wavefront], [serviceStatesAtScrub],
 * [scrubTime], [collapseLabelText], [excludedLineIds], ...). All UI
 * actions go through here; the Compose layer never touches [RoomState]
 * directly.
 *
 * Config-change survival: the holder lives in [WarRoomViewModel] (and
 * the same instance is held by the Application as a fallback), so a
 * rotation keeps [fixVerified] + the scrub position. An in-flight 4s
 * verify animation does NOT survive a rotation — it cancels and the
 * user re-taps APPLY FIX (same as the Views version's token guard).
 */
class RoomUiState(initialRoom: RoomState) {

    var room: RoomState = initialRoom
        private set

    /** Bumped after every mutation; Compose subscribes to this. */
    var version by mutableStateOf(0)
        private set

    var fixVerified by mutableStateOf(false)
        private set

    var fixApplying by mutableStateOf(false)
        private set

    /** Bumped whenever a verify run is (re)started or cancelled. */
    var verifyRunId by mutableStateOf(0)
        private set

    var currentGeneratedSeed: Long? by mutableStateOf(null)
        private set

    var nextSeed: Long = 1L
        private set

    /** Null once the collapse has staged (or a user action rendered the room). */
    var staging: StagingState? by mutableStateOf(null)
        private set

    /** True once the collapse accounting + cards are on screen. */
    var collapseStaged by mutableStateOf(false)
        private set

    /** Bumped only when a re-roll starts a fresh staging session (the driver keys on this). */
    var stagingRunId by mutableStateOf(0)
        private set

    /** True once a driver has started the current staging session (rotation mid-staging cancels). */
    var stagingDriven: Boolean = false

    /** Auto-open of the Stage is attempted once per process. */
    var stageOpened: Boolean = false

    var statusText by mutableStateOf("")
        private set

    private var verifyStart: Instant? = null
    private var verifyEnd: Instant? = null
    private var streamIndex = 0

    // -- derived getters (delegates to the frozen RoomState) ----------

    val ranking: List<RankedCause> get() = room.ranking
    val arrangement: List<ArrangedCause> get() = room.arrangement
    val collapse: CollapseAccounting get() = room.collapse
    val wavefront: Wavefront get() = room.wavefront
    val serviceStatesAtScrub: Map<String, ServiceState> get() = room.serviceStatesAtScrub
    val scrubTime: Instant get() = room.scrubTime
    val excludedLineIds: Set<String> get() = room.excludedLineIds
    val grabbedCauseId: String? get() = room.grabbedCauseId
    val rejectedIds: Set<String> get() = room.rejectedIds
    val survivingCauseCount: Int get() = room.survivingCauseCount
    val fixPanel: Fix? get() = room.fixPanel
    val narration: String get() = room.narration

    /** True when the collapse staging should (re)run on launch. */
    val shouldStage: Boolean get() = !collapseStaged && staging == null

    val collapseVisible: Boolean get() = collapseStaged
    val resetVisible: Boolean get() = rejectedIds.isNotEmpty() || grabbedCauseId != null

    /** The collapse label with the spec's → glyph; "1 cause", never "1 causes". */
    val collapseLabelText: String
        get() = room.collapseLabel.replace("->", "→")
            .replace(Regex("\\b1 causes\\b"), "1 cause")

    /** "INC-4815 · seed 4815 · 03:14–03:16 UTC" — the bundle's own window. */
    val incidentMetaText: String
        get() {
            val bundle = room.bundle
            val window = "${bundle.windowStart.toString().substring(11, 16)}–" +
                "${bundle.windowEnd.toString().substring(11, 16)} UTC"
            return "${bundle.incidentId} · seed ${bundle.seed} · $window"
        }

    val clockText: String get() = scrubTime.toString().substring(11, 19)

    val crossedText: String
        get() = "crossed ${wavefront.crossed.size} of ${serviceStatesAtScrub.size}"

    /** Scrub position as a 0..1 fraction of the axis. */
    val scrubFraction: Float
        get() {
            val axis = room.timeAxis
            val durationMs = Duration.between(axis.axisStart, axis.axisEnd).toMillis()
            if (durationMs <= 0) return 1f
            val elapsedMs = Duration.between(axis.axisStart, scrubTime).toMillis()
            return (elapsedMs.toDouble() / durationMs).toFloat().coerceIn(0f, 1f)
        }

    // -- actions -------------------------------------------------------

    private fun bump() {
        version++
    }

    /** Icon-led: status is a short label, never a sentence. */
    fun grab(causeId: String): Boolean {
        cancelStaging()
        cancelVerify()
        if (!room.grab(causeId)) return false
        fixVerified = false
        statusText = "$causeId grabbed"
        bump()
        return true
    }

    fun releaseGrab(): Boolean {
        cancelStaging()
        cancelVerify()
        if (!room.release()) return false
        fixVerified = false
        statusText = "Grab released"
        bump()
        return true
    }

    fun reject(causeId: String): Boolean {
        cancelStaging()
        cancelVerify()
        if (!room.reject(causeId)) return false
        statusText = "$causeId rejected"
        bump()
        return true
    }

    fun restore(causeId: String): Boolean {
        cancelStaging()
        cancelVerify()
        if (!room.restore(causeId)) return false
        statusText = "$causeId restored"
        bump()
        return true
    }

    fun reset() {
        cancelStaging()
        cancelVerify()
        room.reset()
        fixVerified = false
        statusText = "All restored"
        bump()
    }

    /** Pull (or restore) the pin on one evidence line; re-ranks live. */
    fun togglePulledLine(lineId: String) {
        cancelStaging()
        cancelVerify()
        val nowExcluded = room.toggleExcludedLine(lineId)
        statusText = if (nowExcluded) {
            "$lineId excluded"
        } else {
            "$lineId restored"
        }
        bump()
    }

    /** "New incident" re-roll: next seed, fresh room, re-run the staging. */
    fun rerollIncident() {
        cancelStaging()
        cancelVerify()
        val seed = nextSeed++
        currentGeneratedSeed = seed
        room = RoomState(IncidentGenerator.generate(seed))
        fixVerified = false
        stagingRunId++
        statusText = "New incident ${room.bundle.incidentId} · seed $seed"
        streamIndex = 0
        startStaging()
        bump()
    }

    /** Move the replay cursor; a no-op at the axis boundary. */
    fun scrubTo(time: Instant): Boolean {
        cancelStaging()
        cancelVerify()
        if (!room.scrubTo(time)) return false
        bump()
        return true
    }

    /** Scrub to a 0..1 fraction of the axis. */
    fun scrubToFraction(fraction: Float) {
        val axis = room.timeAxis
        val durationMs = Duration.between(axis.axisStart, axis.axisEnd).toMillis()
        val target = axis.axisStart.plusMillis(
            (fraction.coerceIn(0f, 1f) * durationMs).toLong(),
        )
        scrubTo(target)
    }

    // -- collapse staging (~7s, Loop 1 Wave 2a, ported) ---------------

    fun startStaging() {
        collapseStaged = false
        streamIndex = 0
        stagingDriven = false
        staging = StagingState(
            counter = room.bundle.logLines.size,
            streamLines = emptyList(),
            pilesRevealed = listOf(false, false, false),
        )
        bump()
    }

    fun stagingCounterTo(value: Int) {
        staging = staging?.copy(counter = value)
        bump()
    }

    fun stagingRevealPile(index: Int) {
        val current = staging ?: return
        val revealed = current.pilesRevealed.toMutableList()
        if (index in revealed.indices) revealed[index] = true
        staging = current.copy(pilesRevealed = revealed)
        bump()
    }

    /** Next real log-line strip for the staging stream (cycles, keeps last 5). */
    fun stagingNextStreamLine() {
        val current = staging ?: return
        val strips = stagingStripLines()
        if (strips.isEmpty()) return
        val line = strips[streamIndex % strips.size]
        streamIndex++
        staging = current.copy(streamLines = (current.streamLines + line).takeLast(5))
        bump()
    }

    fun finishStaging() {
        if (staging == null) return
        staging = null
        collapseStaged = true
        bump()
    }

    /**
     * Cancel a running staging and render the room immediately (user
     * took over, or a config change landed mid-sequence). The accounting
     * becomes visible, exactly as a renderCards() would have done.
     */
    fun cancelStaging() {
        if (staging == null) return
        staging = null
        collapseStaged = true
        bump()
    }

    /** "200 log lines · 03:14 UTC" — the bundle's own first-flip time. */
    fun pagerSubtitle(): String {
        val totalLines = room.bundle.logLines.size
        val firstFlip = room.timeAxis.flipTimes.values.minOrNull()
            ?.toString()?.substring(11, 16) ?: ""
        return "$totalLines log lines · $firstFlip UTC"
    }

    /** Real log-line strips, sampled from the bundle (never invented text). */
    fun stagingStripLines(): List<String> =
        room.bundle.logLines.filterIndexed { i, _ -> i % 11 == 0 }
            .map { line ->
                "${line.id} ${line.timestamp.toString().substring(11, 19)} " +
                    line.message.take(48)
            }

    // -- fix verification (4s scrub 03:17 → 03:21:30) ------------------

    /**
     * Start the verify animation. Returns the (start, end) instants the
     * Compose driver scrubs between, or null when there is nothing to
     * verify (no fix panel, already applying/verified).
     */
    fun beginVerify(): Pair<Instant, Instant>? {
        if (fixApplying || fixVerified) return null
        if (room.fixPanel == null) return null
        val axis = room.timeAxis
        val start = axis.axisStart.plus(Duration.ofMinutes(5)) // 03:17
        val end = axis.axisEnd // 03:21:30
        fixApplying = true
        verifyRunId++
        verifyStart = start
        verifyEnd = end
        room.scrubTo(start)
        statusText = "Applying fix"
        bump()
        return start to end
    }

    /** One animation frame: scrub to start + fraction * span. */
    fun verifyProgress(fraction: Float) {
        val start = verifyStart ?: return
        val end = verifyEnd ?: return
        if (!fixApplying) return
        val spanMs = Duration.between(start, end).toMillis()
        room.scrubTo(start.plusMillis((spanMs * fraction.coerceIn(0f, 1f)).toLong()))
        bump()
    }

    /** End of the verify animation: end-frame reached, fix verified. */
    fun completeVerify() {
        if (!fixApplying) return
        val end = verifyEnd ?: return
        room.scrubTo(end)
        fixVerified = true
        fixApplying = false
        statusText = "FIX VERIFIED ${lastLineClock()}"
        bump()
    }

    /** Cancel a running verify (user took over / Activity destroyed). */
    fun cancelVerify() {
        verifyRunId++
        if (fixApplying) {
            fixApplying = false
            bump()
        }
    }

    // -- evidence + verification derivations (ported from MainActivity) -

    /**
     * Curated per-card evidence (DESIGN-SPEC v2.0 §5): exactly one line
     * per card, 4815-specific. C1 and C3 share L055 deliberately (C3
     * has no independent evidence; it is C1's shadow).
     */
    private val curatedEvidence: Map<String, String> = mapOf(
        "C1" to "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s",
        "C2" to "L133 03:15:40 connection wait 850ms (pool nearly full)",
        "C3" to "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s",
    )

    /**
     * Build 7 (v2) — the room mirrors carry a one-line summary each
     * (cause names, percentages, for/against, short summaries). Every
     * word is a near-verbatim fragment of a real log line from the
     * bundle — never invented. C1: L058/L062 (connect timeout after
     * 30s; checkout upstream 504). C2: L076/L133 (pool 38/40 in use;
     * connection wait 850ms). C3: L056/L057 (deploy finished clean;
     * health checks 3/3 passing — the reason it scores low).
     */
    private val curatedSummaries: Map<String, String> = mapOf(
        "C1" to "connect timeout after 30s · checkout upstream 504",
        "C2" to "pool 38/40 in use · connection wait 850ms",
        "C3" to "deploy finished clean · health checks 3/3 passing",
    )

    /** The room mirror's summary line for a cause, or null when there is none. */
    fun causeSummary(causeId: String): String? {
        if (room.bundle.incidentId == "INC-4815") return curatedSummaries[causeId]
        // Generated incidents: the earliest live support line's own
        // message, truncated — real bundle text, never invented.
        val earliest = Scorer.supportLines(room.bundle, causeId)
            .filter { it.timestamp <= room.scrubTime }
            .minByOrNull { it.timestamp } ?: return null
        return earliest.message.take(60)
    }

    /** Live support at the scrub moment, pulled lines removed. */
    fun liveSupportAtScrub(causeId: String): Int =
        Scorer.supportLines(room.bundle, causeId, room.excludedLineIds)
            .count { it.timestamp <= room.scrubTime }

    /** Live contradict at the scrub moment, pulled lines removed. */
    fun liveContradictAtScrub(causeId: String): Int =
        Scorer.contradictLines(room.bundle, causeId, room.excludedLineIds)
            .count { it.timestamp <= room.scrubTime }

    /** Live pinned ids at the scrub moment, pulled lines removed. */
    fun livePinnedShown(causeId: String): List<String> =
        room.livePinned(causeId).filter { it !in room.excludedLineIds }

    /**
     * The one evidence line a card shows: the curated line on INC-4815
     * when it is live, else the earliest live support line (F3
     * fallback — a card with live support never shows "No evidence
     * yet"). Null when nothing has happened by the scrub time. Which
     * line is shown ignores exclusion — a pulled line stays on screen,
     * struck through; only counts/tallies/shares are exclusion-aware.
     */
    fun displayedEvidence(causeId: String): DisplayedEvidence? {
        val livePinnedRaw = room.livePinned(causeId)
        val curated = if (room.bundle.incidentId == "INC-4815") {
            curatedEvidence[causeId]
        } else {
            null
        }
        val curatedId = curated?.substringBefore(" ")
        if (curated != null && curatedId != null && livePinnedRaw.contains(curatedId)) {
            return DisplayedEvidence(curatedId, curated, curatedId in room.excludedLineIds)
        }
        if (room.liveSupport(causeId) > 0) {
            val earliest = Scorer.supportLines(room.bundle, causeId)
                .filter { it.timestamp <= room.scrubTime }
                .minByOrNull { it.timestamp }
            if (earliest != null) {
                val text = "${earliest.id} ${earliest.timestamp.toString().substring(11, 19)} " +
                    earliest.message
                return DisplayedEvidence(earliest.id, text, earliest.id in room.excludedLineIds)
            }
        }
        return null
    }

    /** HH:MM of the last log line ("03:21") — the recovery's own clock. */
    fun lastLineClock(): String =
        room.bundle.logLines.maxOf { it.timestamp }.toString().substring(11, 16)

    /** First snapshot time at which every service is OK again, or null. */
    fun earliestAllOkTime(): Instant? {
        val axis = room.timeAxis
        val times = room.bundle.serviceStates.values.flatten()
            .map { it.timestamp }.toSortedSet()
        return times.firstOrNull { axis.allOkAt(it) }
    }

    /**
     * Observed recovery, derived at render time from the bundle's own
     * service_states and log lines — nothing invented.
     */
    fun observedRecoveryLines(): List<String> {
        val axis = room.timeAxis
        val lines = ArrayList<String>()
        axis.recoveryStart()?.let { recovery ->
            val recovering = room.bundle.serviceStates.entries
                .filter { (_, snaps) ->
                    snaps.any { it.timestamp == recovery && it.state == ServiceState.RECOVERING }
                }.map { it.key }.sorted()
            if (recovering.isNotEmpty()) {
                lines.add(
                    "${recovering.joinToString(", ")} recovering " +
                        recovery.toString().substring(11, 16),
                )
            }
        }
        val allOk = earliestAllOkTime()
        if (allOk != null) {
            lines.add("all services OK ${allOk.toString().substring(11, 16)}")
        }
        val okAt = allOk ?: axis.axisEnd
        room.bundle.logLines
            .filter { it.timestamp >= okAt && it.message.contains(" 200 ") }
            .groupBy { it.service }
            .toSortedMap()
            .forEach { (service, serviceLines) ->
                lines.add("$service 200 — ${serviceLines.joinToString(", ") { it.id }}")
            }
        room.bundle.logLines.maxByOrNull { it.timestamp }?.let { last ->
            lines.add(
                "${last.id} ${last.timestamp.toString().substring(11, 19)} — ${last.message}",
            )
        }
        return lines
    }

    // -- room layout (pure geometry — the Stage reads this) ------------

    /**
     * Concept 4 — the shallow curved arc, Build 7 lower fan. The window
     * IS the #1 verdict panel (centre, nearest), so the room fans only
     * the #2/#3 causes: #2 left, #3 right, on the same curve. Mirrors
     * follow RANK, not cause id. Rejected causes have no mirror.
     *
     * Build 6 put the arc at eye level (±1.2m, y 1.4m, z −2.0m) — but
     * live verification showed only slivers: the 1280x720dp window
     * occludes the central ±29.5° of the emulator's ~72° field of
     * view at that height, and the arc sat inside the occluded cone.
     * The fan now sits BELOW the window (world y ≈ 0.5–0.7m, i.e.
     * screen y below the window's bottom edge), so every panel is
     * fully readable in one eye-sweep with no head-turn. (Circle
     * check: centre (0, −2.60m), radius 1.10m — (0, −1.5) and
     * (±0.85, −1.9) both lie on it.)
     *
     * - No grab: #2 (−0.85, 0.62, −1.90), #3 (0.85, 0.62, −1.90).
     * - Grabbed decoy (#2/#3): nearer on its side, larger, slightly
     *   higher; the other non-top cause recedes to the far slot.
     * - Grabbed #1: no centre mirror (the window already is #1);
     *   the others recede to the far slots.
     * - Verified: the others push to the lower-right, dimmed; the #1
     *   mirror appears dimmed lower-left (see [topCausePlacement])
     *   and the green verify panel takes the centre-low (see
     *   [verifyPanelPlacement]).
     *
     * Layout constraint (parent-verified 29 Nov, Build 6 screenshot
     * 2160x2158, window x 273–1929px y 613–1544px): the control panel
     * occludes whatever sits behind it. Every room panel below lives
     * at screen y > 1544px (below the window's bottom edge), so none
     * of them is occluded at any depth.
     */
    fun causePlacements(): List<RoomPlacement> {
        val grabbed = grabbedCauseId
        val survivors = ranking.filter { it.causeId !in rejectedIds }
        if (survivors.size < 2) return emptyList()
        val top = survivors[0]
        val second = survivors[1]
        val third = survivors.getOrNull(2)
        val placements = ArrayList<RoomPlacement>()
        if (fixVerified) {
            // Closing frame: the dimmed #1 mirror takes the lower-left
            // (see topCausePlacement, key "top_<id>"); the others sit
            // dimmed side by side lower-right, never listed twice.
            val others = survivors.filter { it.causeId != grabbedCauseId }
            others.getOrNull(0)?.let {
                placements.add(RoomPlacement(it.causeId, 1.05f, 0.42f, -2.6f, 0.55f))
            }
            others.getOrNull(1)?.let {
                placements.add(RoomPlacement(it.causeId, 1.45f, 0.42f, -2.6f, 0.55f))
            }
            return placements
        }
        when {
            grabbed != null && grabbed == second.causeId -> {
                placements.add(RoomPlacement(second.causeId, -0.55f, 0.70f, -1.60f, 1.0f))
                third?.let { placements.add(RoomPlacement(it.causeId, 1.15f, 0.55f, -2.3f, 0.6f)) }
            }
            grabbed != null && third != null && grabbed == third.causeId -> {
                placements.add(RoomPlacement(third.causeId, 0.55f, 0.70f, -1.60f, 1.0f))
                placements.add(RoomPlacement(second.causeId, -1.15f, 0.55f, -2.3f, 0.6f))
            }
            grabbed != null && grabbed == top.causeId -> {
                // The window already is #1; the others recede to the far slots.
                placements.add(RoomPlacement(second.causeId, -1.15f, 0.55f, -2.3f, 0.75f))
                third?.let { placements.add(RoomPlacement(it.causeId, 1.15f, 0.55f, -2.3f, 0.65f)) }
            }
            else -> {
                placements.add(RoomPlacement(second.causeId, -0.85f, 0.62f, -1.9f, 0.85f))
                third?.let { placements.add(RoomPlacement(it.causeId, 0.85f, 0.62f, -1.9f, 0.7f)) }
            }
        }
        return placements
    }

    /**
     * Concept 6 — the closing frame's centre panel. Non-null only once
     * the fix is verified: green "FIX VERIFIED — CHECKOUT RECOVERING
     * 03:21" centre-LOW (y = 0.55m, z −2.0m), below the window's
     * footprint rather than through it — Build 6's y = 1.05m sat
     * behind the window (occluded) in live verification.
     */
    fun verifyPanelPlacement(): RoomPlacement? =
        if (fixVerified) RoomPlacement(VERIFY_PANEL_ID, 0f, 0.55f, -2.0f, 1.0f) else null

    /**
     * Concept 6 — the closing frame's dimmed #1 mirror, lower-left.
     * Non-null only once the fix is verified. It is the grabbed cause
     * the fix addresses (the verdict), not necessarily the current #1.
     * Build 6's (−1.7, 1.3, −2.5) sat half in the window's occluded
     * cone; (−1.15, 0.50, −2.40) is fully below the window.
     */
    fun topCausePlacement(): RoomPlacement? {
        if (!fixVerified) return null
        val causeId = grabbedCauseId ?: return null
        // Distinct key ("top_<id>") so the side mirror never collides
        // with the same cause's mirror in causePlacements().
        return RoomPlacement("top_$causeId", -1.15f, 0.50f, -2.4f, 0.7f)
    }

    /**
     * Concept 4 — the six services as a matching curved row: same
     * shallow-arc family as the causes, at y ≈ 0.9m (circle centre
     * (0, −4.97m), radius 3.08m — (±1.35, −2.20), (±0.80, −2.00),
     * (±0.27, −1.90) all lie on it). Build 7 pulled the row in:
     * the old outer slots (±2.0, −2.6) were off-frame in the
     * emulator's ~72° field of view (pay-gw and shipping invisible);
     * all six now read in one sweep. Order is causal left→right
     * (chain first, then the unreached, alphabetical). State is shown
     * by icon + word, never by colour alone.
     */
    fun servicePlacements(): List<RoomPlacement> {
        val causal = room.timeAxis.causalOrder
        val ordered = causal + (serviceStatesAtScrub.keys - causal.toSet()).sorted()
        val slots = listOf(
            -1.35f to -2.20f,
            -0.80f to -2.00f,
            -0.27f to -1.90f,
            0.27f to -1.90f,
            0.80f to -2.00f,
            1.35f to -2.20f,
        )
        return ordered.mapIndexed { index, service ->
            val (x, z) = slots.getOrElse(index) { 2.0f to -2.6f }
            RoomPlacement("svc_$service", x, 0.9f, z, 1f)
        }
    }

    /**
     * Concept 1 — the timeline rail along the bottom: end labels for
     * the axis (03:12 left, 03:21:30 right) at rail height.
     */
    // Build 7: ±1.9m sat at 40.8° — outside the ~36° half-FOV, so the
    // "03:12" / "03:21:30" end labels never showed. ±1.45m (≈33°)
    // sits just inside the frame edges; the marker range matches.
    fun railLabelPlacements(): List<RoomPlacement> = listOf(
        RoomPlacement(RAIL_START_ID, -1.45f, 0.85f, -2.2f, 1f),
        RoomPlacement(RAIL_END_ID, 1.45f, 0.85f, -2.2f, 1f),
    )

    /** The rail marker's x: -1.45 at the axis start, +1.45 at the end. */
    fun railMarkerX(): Float = -1.45f + 2.9f * scrubFraction

    /**
     * The collapse-counts panel: quiet, low, centre. Build 7: (0, 0.38,
     * −2.6) sits below the window (Build 6's (0, 0.75, −3.2) was
     * behind it, occluded). Once verified it drops to (0, 0.30, −3.0)
     * so it never collides with the centre-low verify panel.
     */
    fun collapsePanelPlacement(): RoomPlacement =
        if (fixVerified) RoomPlacement(COLLAPSE_PANEL_ID, 0f, 0.30f, -3.0f, 1f)
        else RoomPlacement(COLLAPSE_PANEL_ID, 0f, 0.38f, -2.6f, 1f)

    /** Wavefront slab z: near (-1.2m) at fraction 0, far (-3.4m) at 1.0. */
    fun wavefrontZ(): Float = -1.2f - 2.2f * wavefront.positionFraction.toFloat()

    /** Wavefront slab colour: the frontier service's state colour (green before the fault). */
    fun wavefrontColorHex(): String {
        val frontier = wavefront.frontier ?: return ServiceState.OK.colorHex
        return room.timeAxis.stateAt(frontier, scrubTime).colorHex
    }

    /** Frontier label riding the slab. Before the fault nothing has crossed. */
    fun frontierLabelText(): String {
        return when {
            wavefront.crossed.isEmpty() -> "before the fault"
            room.timeAxis.allOkAt(scrubTime) -> "all recovered"
            else -> "wavefront: ${wavefront.frontier}"
        }
    }

    /** "64 kept · 119 duplicate · 9 stale · 8 unrelated" — the bundle's own accounting. */
    fun collapseCountsText(): String {
        val c = collapse
        return "${c.keptLines} kept · ${c.discardedDuplicate} duplicate · " +
            "${c.discardedStale} stale · ${c.discardedUnrelated} unrelated"
    }

    /**
     * Word budget — the words the room shows right now, counted exactly
     * as rendered (cause mirrors with tally + summary at readable
     * scales, service names + state words for all six, rail times,
     * collapse numbers, frontier label, verify panel when present).
     * Tokens are whitespace-split with pure-glyph tokens (✓ ✕ · — →)
     * dropped; numbers count. The spatial room must stay at or below
     * the flat UI's ~51. Build 7 (v2): summaries and all-six state
     * words are the v2 balance of text and visuals — the cap holds
     * because receded/dimmed mirrors (scale < 0.7) drop their summary,
     * exactly like the dimmed cards in v2 06.
     */
    fun roomVisibleWords(): List<String> {
        val words = ArrayList<String>()
        fun add(text: String) {
            words += text.split(Regex("\\s+"))
                .filter { it.any { ch -> ch.isLetterOrDigit() } }
        }
        val byRank = ranking.associateBy { it.causeId }
        for (placement in causePlacements()) {
            val ranked = byRank[placement.key] ?: continue
            add("#${ranked.rank} ${ranked.title}")
            add("${ranked.sharePercent}%")
            add("${liveSupportAtScrub(ranked.causeId)} ${liveContradictAtScrub(ranked.causeId)}")
            if (placement.scale >= 0.7f) {
                causeSummary(ranked.causeId)?.let { add(it) }
            }
        }
        topCausePlacement()?.let { placement ->
            val ranked = byRank[placement.key.removePrefix("top_")] ?: return@let
            add("#${ranked.rank} ${ranked.title}")
            add("${ranked.sharePercent}%")
        }
        if (fixVerified) {
            add("FIX VERIFIED — CHECKOUT RECOVERING ${lastLineClock()}")
            add("${room.bundle.logLines.size} lines → 1 decision")
        }
        for (placement in servicePlacements()) {
            val service = placement.key.removePrefix("svc_")
            add(service)
            // V2: every service chip carries its state word, not just
            // the causal three (pay-gw degraded, checkout failing,
            // inventory healthy, auth healthy, db degraded, shipping ok).
            add(serviceStatesAtScrub[service]?.displayName ?: "")
        }
        add(room.timeAxis.axisStart.toString().substring(11, 16))
        add(room.timeAxis.axisEnd.toString().substring(11, 19))
        val c = collapse
        add("${c.keptLines} ${c.discardedDuplicate} ${c.discardedStale} ${c.discardedUnrelated}")
        add(frontierLabelText())
        return words
    }

    fun roomWordCount(): Int = roomVisibleWords().size

    companion object {
        /** Build a RoomUiState from a bundle (used by the ViewModel / Application). */
        fun fromBundle(bundle: IncidentBundle): RoomUiState = RoomUiState(RoomState(bundle))

        const val VERIFY_PANEL_ID = "verify_panel"
        const val RAIL_START_ID = "rail_start"
        const val RAIL_END_ID = "rail_end"
        const val COLLAPSE_PANEL_ID = "collapse_counts"
    }
}

/** One beat of the collapse-as-process staging. Immutable; replaced per step. */
data class StagingState(
    val counter: Int,
    val streamLines: List<String>,
    /** Revealed per waypoint: duplicate, stale, unrelated. */
    val pilesRevealed: List<Boolean>,
)

/** The one evidence line a card shows. */
data class DisplayedEvidence(
    val lineId: String,
    val text: String,
    val pulled: Boolean,
)

/** A panel's place in the room (metres, origin = the user, -z forward). */
data class RoomPlacement(
    val key: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val scale: Float,
)
