#!/usr/bin/env python3
"""War-Room Build 7 fix-round patch. Applies exact-string edits to the
Mac source tree. Every edit asserts exactly one match; aborts on miss.
Usage: python3 wr7_patch.py <src-root>  (e.g. /Users/olly/pico-war-room/war-room-src)
Dry-run against a copy first: python3 wr7_patch.py /tmp/wr7copy
"""
import sys, pathlib

ROOT = pathlib.Path(sys.argv[1])

def edit(rel, old, new, count=1):
    p = ROOT / rel
    text = p.read_text()
    n = text.count(old)
    assert n == count, f"{rel}: expected {count} match(es), found {n} for: {old[:90]!r}"
    p.write_text(text.replace(old, new))
    print(f"OK {rel}: {old[:60]!r}...")

SRC = "app/src/main/java/com/pico/warroom"
TEST = "app/src/test/java/com/pico/warroom"

# ---------------------------------------------------------------- RoomUiState
f = f"{SRC}/RoomUiState.kt"

# (1) Curated summaries next to the curated evidence map.
edit(f,
"""    private val curatedEvidence: Map<String, String> = mapOf(
        "C1" to "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s",
        "C2" to "L133 03:15:40 connection wait 850ms (pool nearly full)",
        "C3" to "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s",
    )""",
"""    private val curatedEvidence: Map<String, String> = mapOf(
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
    }""")

# (2) Cause arc: the lower fan. The Build 6 arc sat at eye level
# (±1.2m, y 1.4m, z -2.0m) — but the 1280x720dp window occludes the
# central ±29.5° of the emulator's ~72° field of view at that height,
# so only slivers showed. The fan now sits BELOW the window (world
# y ~0.5-0.7m, screen y below the window's bottom edge), fully in
# frame in one eye-sweep. Circle check: centre (0, -2.60m), radius
# 1.10m — (0, -1.5) and (±0.85, -1.9) both lie on it.
edit(f,
"""    /**
     * Concept 4 — the shallow curved arc. The window IS the #1 verdict
     * panel (centre, nearest), so the room arcs only the #2/#3 causes
     * out from it: #2 left, #3 right, at greater depth on the same
     * curve. Mirrors follow RANK, not cause id. Rejected causes have
     * no mirror. The arc is shallow by construction: centre depth
     * 1.5m, sides 2.0m — every panel visible in one eye-sweep, no
     * head-turn. (Circle check: centre (0, −3.19m), radius 1.69m —
     * (0, −1.5), (±1.2, −2.0) all lie on it.)
     *
     * - No grab: #2 (−1.2, 1.4, −2.0), #3 (1.2, 1.4, −2.0).
     * - Grabbed decoy (#2/#3): nearer on its side, larger;
     *   the other non-top cause recedes to the far slot.
     * - Grabbed #1: no centre mirror (the window already is #1);
     *   the others recede to the far slots.
     * - Verified: the others push to the far sides; the #1 mirror
     *   appears dimmed on the arc (see [topCausePlacement]) and the
     *   green verify panel takes the centre-low (see
     *   [verifyPanelPlacement]).
     *
     * Layout constraint (parent-verified): the control panel occludes
     * whatever sits at its projected position (centre, ~1.75m height).
     * Arc panels sit at y ≈ 1.4m at x = ±1.2m — off to the sides of
     * the window, clear of it; the verify panel sits centre-LOW
     * (y = 1.05m), below the window's footprint.
     */""",
"""    /**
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
     */""")

edit(f,
"""        if (fixVerified) {
            // Closing frame: the others push to the far sides. The
            // grabbed cause itself is the dimmed side mirror (see
            // topCausePlacement, key "top_<id>"), never listed twice.
            val others = survivors.filter { it.causeId != grabbedCauseId }
            others.getOrNull(0)?.let {
                placements.add(RoomPlacement(it.causeId, -2.2f, 1.1f, -3.2f, 0.6f))
            }
            others.getOrNull(1)?.let {
                placements.add(RoomPlacement(it.causeId, 2.2f, 1.1f, -3.2f, 0.6f))
            }
            return placements
        }
        when {
            grabbed != null && grabbed == second.causeId -> {
                placements.add(RoomPlacement(second.causeId, -0.7f, 1.4f, -1.65f, 1.0f))
                third?.let { placements.add(RoomPlacement(it.causeId, 1.9f, 1.3f, -2.7f, 0.6f)) }
            }
            grabbed != null && third != null && grabbed == third.causeId -> {
                placements.add(RoomPlacement(third.causeId, 0.7f, 1.4f, -1.65f, 1.0f))
                placements.add(RoomPlacement(second.causeId, -1.9f, 1.3f, -2.7f, 0.6f))
            }
            grabbed != null && grabbed == top.causeId -> {
                // The window already is #1; the others recede to the far slots.
                placements.add(RoomPlacement(second.causeId, -1.9f, 1.35f, -2.7f, 0.75f))
                third?.let { placements.add(RoomPlacement(it.causeId, 1.9f, 1.35f, -2.7f, 0.65f)) }
            }
            else -> {
                placements.add(RoomPlacement(second.causeId, -1.2f, 1.4f, -2.0f, 0.85f))
                third?.let { placements.add(RoomPlacement(it.causeId, 1.2f, 1.4f, -2.0f, 0.7f)) }
            }
        }""",
"""        if (fixVerified) {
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
        }""")

# (3) Verify panel: centre-LOW below the window (was y 1.05, behind it).
edit(f,
"""    /**
     * Concept 6 — the closing frame's centre panel. Non-null only once
     * the fix is verified: green "FIX VERIFIED — CHECKOUT RECOVERING
     * 03:21" centre-LOW (y = 1.05m), below the window's footprint
     * rather than through it.
     */
    fun verifyPanelPlacement(): RoomPlacement? =
        if (fixVerified) RoomPlacement(VERIFY_PANEL_ID, 0f, 1.05f, -2.2f, 1.0f) else null""",
"""    /**
     * Concept 6 — the closing frame's centre panel. Non-null only once
     * the fix is verified: green "FIX VERIFIED — CHECKOUT RECOVERING
     * 03:21" centre-LOW (y = 0.55m, z −2.0m), below the window's
     * footprint rather than through it — Build 6's y = 1.05m sat
     * behind the window (occluded) in live verification.
     */
    fun verifyPanelPlacement(): RoomPlacement? =
        if (fixVerified) RoomPlacement(VERIFY_PANEL_ID, 0f, 0.55f, -2.0f, 1.0f) else null""")

# (4) Dimmed #1 mirror: lower-left (was eye-level left, half-occluded).
edit(f,
"""    /**
     * Concept 6 — the closing frame's dimmed #1 mirror, on the arc's
     * left side. Non-null only once the fix is verified. It is the
     * grabbed cause the fix addresses (the verdict), not necessarily
     * the current #1.
     */
    fun topCausePlacement(): RoomPlacement? {
        if (!fixVerified) return null
        val causeId = grabbedCauseId ?: return null
        // Distinct key ("top_<id>") so the side mirror never collides
        // with the same cause's mirror in causePlacements().
        return RoomPlacement("top_$causeId", -1.7f, 1.3f, -2.5f, 0.7f)
    }""",
"""    /**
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
    }""")

# (5) Services: pulled in so all six fit the ~72° field of view.
# Old outer slots (±2.0, −2.6) were off-frame (pay-gw/shipping
# invisible); new outer slots (±1.35, −2.2) sit ~200px inside the
# frame edges. Circle check: centre (0, −4.97m), radius 3.08m.
edit(f,
"""    /**
     * Concept 4 — the six services as a matching curved row: same
     * shallow-arc family as the causes, at y ≈ 0.9m, z −1.8 to −2.6m
     * (circle centre (0, −4.7m), radius 2.9m — (±2.0, −2.6),
     * (±1.2, −2.06), (±0.4, −1.83) all lie on it). Order is causal
     * left→right (chain first, then the unreached, alphabetical).
     * State is shown by icon + word, never by colour alone.
     */
    fun servicePlacements(): List<RoomPlacement> {
        val causal = room.timeAxis.causalOrder
        val ordered = causal + (serviceStatesAtScrub.keys - causal.toSet()).sorted()
        val slots = listOf(
            -2.0f to -2.6f,
            -1.2f to -2.06f,
            -0.4f to -1.83f,
            0.4f to -1.83f,
            1.2f to -2.06f,
            2.0f to -2.6f,
        )""",
"""    /**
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
        )""")

# (6) Rail labels: ±1.9 was off-frame (40.8° > ~36° half-FOV).
edit(f,
"""    fun railLabelPlacements(): List<RoomPlacement> = listOf(
        RoomPlacement(RAIL_START_ID, -1.9f, 0.85f, -2.2f, 1f),
        RoomPlacement(RAIL_END_ID, 1.9f, 0.85f, -2.2f, 1f),
    )

    /** The rail marker's x: -1.8 at the axis start, +1.8 at the end. */
    fun railMarkerX(): Float = -1.8f + 3.6f * scrubFraction""",
"""    // Build 7: ±1.9m sat at 40.8° — outside the ~36° half-FOV, so the
    // "03:12" / "03:21:30" end labels never showed. ±1.45m (≈33°)
    // sits just inside the frame edges; the marker range matches.
    fun railLabelPlacements(): List<RoomPlacement> = listOf(
        RoomPlacement(RAIL_START_ID, -1.45f, 0.85f, -2.2f, 1f),
        RoomPlacement(RAIL_END_ID, 1.45f, 0.85f, -2.2f, 1f),
    )

    /** The rail marker's x: -1.45 at the axis start, +1.45 at the end. */
    fun railMarkerX(): Float = -1.45f + 2.9f * scrubFraction""")

# (7) Collapse panel: below the window (was y 0.75 at z −3.2 — behind
# the window, occluded); in the verified frame it drops a little
# further so it never collides with the centre-low verify panel.
edit(f,
"""    /** The collapse-counts panel: quiet, low, centre-far. */
    fun collapsePanelPlacement(): RoomPlacement =
        RoomPlacement(COLLAPSE_PANEL_ID, 0f, 0.75f, -3.2f, 1f)""",
"""    /**
     * The collapse-counts panel: quiet, low, centre. Build 7: (0, 0.38,
     * −2.6) sits below the window (Build 6's (0, 0.75, −3.2) was
     * behind it, occluded). Once verified it drops to (0, 0.30, −3.0)
     * so it never collides with the centre-low verify panel.
     */
    fun collapsePanelPlacement(): RoomPlacement =
        if (fixVerified) RoomPlacement(COLLAPSE_PANEL_ID, 0f, 0.30f, -3.0f, 1f)
        else RoomPlacement(COLLAPSE_PANEL_ID, 0f, 0.38f, -2.6f, 1f)""")

# (8) Word counting: state words for all six services, summaries at
# readable scales (mirrors what CauseMirror/ServiceMirror render).
edit(f,
"""    /**
     * Icon-led budget — the words the room shows right now, counted
     * exactly as rendered (cause mirrors with tally, service names +
     * state words, rail times, collapse numbers, frontier label,
     * verify panel when present). Tokens are whitespace-split with
     * pure-glyph tokens (✓ ✕ · — →) dropped; numbers count. The
     * spatial room must stay at or below the flat UI's ~51.
     */""",
"""    /**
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
     */""")

edit(f,
"""        for (placement in causePlacements()) {
            val ranked = byRank[placement.key] ?: continue
            add("#${ranked.rank} ${ranked.title}")
            add("${ranked.sharePercent}%")
            add("${liveSupportAtScrub(ranked.causeId)} ${liveContradictAtScrub(ranked.causeId)}")
        }""",
"""        for (placement in causePlacements()) {
            val ranked = byRank[placement.key] ?: continue
            add("#${ranked.rank} ${ranked.title}")
            add("${ranked.sharePercent}%")
            add("${liveSupportAtScrub(ranked.causeId)} ${liveContradictAtScrub(ranked.causeId)}")
            if (placement.scale >= 0.7f) {
                causeSummary(ranked.causeId)?.let { add(it) }
            }
        }""")

edit(f,
"""        val causal = room.timeAxis.causalOrder
        for (placement in servicePlacements()) {
            val service = placement.key.removePrefix("svc_")
            add(service)
            if (service in causal) {
                add(serviceStatesAtScrub[service]?.displayName ?: "")
            }
        }""",
"""        for (placement in servicePlacements()) {
            val service = placement.key.removePrefix("svc_")
            add(service)
            // V2: every service chip carries its state word, not just
            // the causal three (pay-gw degraded, checkout failing,
            // inventory healthy, auth healthy, db degraded, shipping ok).
            add(serviceStatesAtScrub[service]?.displayName ?: "")
        }""")

print("--- RoomUiState.kt done ---")

# ---------------------------------------------------------------- WarRoomRoom
f = f"{SRC}/ui/WarRoomRoom.kt"

edit(f,
"""import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource""",
"""import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource""")

# Header KDoc: lower fan + Mixed.
edit(f,
""" * - Wavefront slab: the proven mechanism, driven ONLY by the scrub
 *   cursor and the user-initiated verify animation — no free-running
 *   motion, no auto-sweep timer (the spike's timer is NOT in this app).
 *   Colour by the frontier service's state (green ahead / amber
 *   degraded / red down / teal recovering).
 * - Timeline rail: a thin track along the bottom (03:12 left,
 *   03:21:30 right) with a marker that rides the scrub position.
 *   Scrubbing the rail is the one spatial moment: the fault spreads.
 * - Closing frame (fix verified): green "FIX VERIFIED — CHECKOUT
 *   RECOVERING 03:21" dead centre, the #1 mirror dimmed to the side,
 *   the six services green (their state at the scrub end).
 *""",
""" * - Wavefront slab: the proven mechanism, driven ONLY by the scrub
 *   cursor and the user-initiated verify animation — no free-running
 *   motion, no auto-sweep timer (the spike's timer is NOT in this app).
 *   Colour by the frontier service's state (green ahead / amber
 *   degraded / red down / teal recovering).
 * - Timeline rail: a thin track along the bottom (03:12 left,
 *   03:21:30 right) with a marker that rides the scrub position.
 *   Scrubbing the rail is the one spatial moment: the fault spreads.
 * - Closing frame (fix verified): green "FIX VERIFIED — CHECKOUT
 *   RECOVERING 03:21" centre-low, the #1 mirror dimmed lower-left,
 *   the other two dimmed lower-right, the six services green (their
 *   state at the scrub end).
 * - Build 7 lower fan: the cause arc and the verify/collapse panels
 *   sit BELOW the 1280x720dp window (the window occludes the central
 *   ±29.5° of the emulator's ~72° field of view at eye level, so the
 *   Build 6 eye-level arc showed only slivers). Every room panel now
 *   lives at screen y below the window's bottom edge.
 * - Build 7 background: the Stage is opened Mixed (see WarRoomPanel),
 *   so a real headset shows the real room through passthrough at
 *   immersion 0 — and the emulator shows its simulated living room
 *   (after-grab.png proves the emulator renders one around windows).
 *   No virtual backdrop is added: opaque boxes would hide that room.
 *   If live verification still shows black under Mixed, that is a
 *   finding to report, not something to paper over here.
 *""")

edit(f,
"""    var slab by remember { mutableStateOf<ModelEntity?>(null) }
    var railTrack by remember { mutableStateOf<ModelEntity?>(null) }
    var railMarker by remember { mutableStateOf<ModelEntity?>(null) }""",
"""    var slab by remember { mutableStateOf<ModelEntity?>(null) }
    var railTrack by remember { mutableStateOf<ModelEntity?>(null) }
    var railMarker by remember { mutableStateOf<ModelEntity?>(null) }""")

edit(f,
"""    DisposableEffect(Unit) {
        onDispose {
            slab?.takeIf { it.valid }?.destroy()
            railTrack?.takeIf { it.valid }?.destroy()
            railMarker?.takeIf { it.valid }?.destroy()""",
"""    DisposableEffect(Unit) {
        onDispose {
            slab?.takeIf { it.valid }?.destroy()
            railTrack?.takeIf { it.valid }?.destroy()
            railMarker?.takeIf { it.valid }?.destroy()""")

edit(f,
"""            slab = null
            railTrack = null
            railMarker = null""",
"""            slab = null
            railTrack = null
            railMarker = null""")

# Rail track mesh 3.6 -> 2.9 to match the pulled-in labels/marker.
edit(f,
"""            val railMesh = withContext(Dispatchers.IO) {
                MeshResource.createBox(BoxOption(Vector3(3.6f, 0.02f, 0.08f)))
            }""",
"""            val railMesh = withContext(Dispatchers.IO) {
                MeshResource.createBox(BoxOption(Vector3(2.9f, 0.02f, 0.08f)))
            }""")

# Backdrop creation in `initial`, right after the rail marker is placed.
edit(f,
"""            railMarker = ModelEntity(markerMesh, markerMat).apply {
                setPosition(Vector3(ui.railMarkerX(), RAIL_Y, RAIL_Z))
                content.addEntity(this)
            }""",
"""            railMarker = ModelEntity(markerMesh, markerMat).apply {
                setPosition(Vector3(ui.railMarkerX(), RAIL_Y, RAIL_Z))
                content.addEntity(this)
            }""")

# Frontier label: centre it on the slab (was x -2.6, off-frame).
edit(f,
"""    // The frontier label rides the slab.
    val frontierPlacement = RoomPlacement(FRONTIER_ID, -2.6f, SLAB_Y, ui.wavefrontZ(), 1f)""",
"""    // The frontier label rides the slab, centred on it. Build 7: it
    // was at x −2.6m (37°+ off-axis — never in frame); at x 0 it reads
    // whenever the slab is below the window.
    val frontierPlacement = RoomPlacement(FRONTIER_ID, 0f, SLAB_Y, ui.wavefrontZ(), 1f)""")

# ServiceMirror: state word (and icon) for all six services.
edit(f,
"""/** A service panel: state icon + name + state word (icon-led; never colour alone). */
@Composable
private fun ServiceMirror(ui: RoomUiState, service: String) {
    val state = ui.serviceStatesAtScrub[service] ?: ServiceState.OK
    val unreached = service !in ui.room.timeAxis.causalOrder
    GlassPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!unreached) {
                Icon(
                    painter = painterResource(stateIconRes(state)),
                    contentDescription = null,
                    tint = stateColor(state),
                    modifier = Modifier.size(20.dp).padding(end = 6.dp),
                )
            }
            Text(
                text = service,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (unreached) MutedInk else stateColor(state),
            )
        }
        if (!unreached) {
            Text(
                text = state.displayName,
                fontSize = 14.sp,
                color = MutedInk,
            )
        }
    }
}""",
"""/** A service chip: state icon + name + state word (v2 04 — every one
 * of the six carries its state word, never colour alone). */
@Composable
private fun ServiceMirror(ui: RoomUiState, service: String) {
    val state = ui.serviceStatesAtScrub[service] ?: ServiceState.OK
    GlassPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(stateIconRes(state)),
                contentDescription = null,
                tint = stateColor(state),
                modifier = Modifier.size(20.dp).padding(end = 6.dp),
            )
            Text(
                text = service,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = stateColor(state),
            )
        }
        Text(
            text = state.displayName,
            fontSize = 14.sp,
            color = MutedInk,
        )
    }
}""")

# CauseMirror: one-line summary at readable scales.
edit(f,
"""/** A cause card mirror: rank, title, big share, for/against bar + tally. Icon-led. */""",
"""/** A cause card mirror: rank, title, big share, for/against bar +
 * tally, plus a one-line bundle-true summary (v2 04) at readable
 * scales. Receded/dimmed mirrors (scale < 0.7) stay name + % + tally,
 * like the dimmed cards in v2 06. */""")

edit(f,
"""            Row(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = "✓ $liveSupport",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = rankColor(ranked.rank),
                )
                Text(
                    text = " · ✕ $liveContradict",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedInk,
                )
            }
        }
    }
}""",
"""            Row(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = "✓ $liveSupport",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = rankColor(ranked.rank),
                )
                Text(
                    text = " · ✕ $liveContradict",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedInk,
                )
            }
            // V2 — a one-line summary under the tally (bundle-true
            // text, see RoomUiState.causeSummary). Only at readable
            // scales; receded/dimmed mirrors drop it.
            if (scale >= 0.7f) {
                ui.causeSummary(ranked.causeId)?.let { summary ->
                    Text(
                        text = summary,
                        fontSize = 13.sp,
                        color = MutedInk,
                        maxLines = 2,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}""")

print("--- WarRoomRoom.kt done ---")

# ---------------------------------------------------------------- WarRoomPanel
f = f"{SRC}/ui/WarRoomPanel.kt"

edit(f,
"""import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier""",
"""import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics""")

# Stage open style: Full -> Mixed (both call sites). Full turns video
# passthrough OFF per the 6.2.8 SDK docs — that is why the Stage was a
# black void at immersion 0. Mixed mixes virtual content with
# passthrough; immersion 0 = the real room.
edit(f,
"""    // Auto-open the Stage once per process; the ENTER THE ROOM button
    // below is the fallback if the auto-open fails.
    LaunchedEffect(Unit) {
        if (!ui.stageOpened) {
            ui.stageOpened = true
            try {
                navigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Full)
            } catch (e: Exception) {
                // Fallback button below re-opens it; never crash the panel.
            }
        }
    }""",
"""    // Auto-open the Stage once per process; the ENTER THE ROOM button
    // below is the fallback if the auto-open fails.
    // Build 7: StageStyle.Mixed, NOT Full. Per the 6.2.8 SDK docs Full
    // means "App takeover all display, video passthrough will be
    // turned off" — that is why the Stage was a black void at
    // immersion 0 (logcat: SeeThrough needsPass=false). Mixed mixes
    // virtual content with video passthrough, and immersion 0 shows
    // the real room: on a real headset the user's room, in the
    // emulator the emulator's simulated living room.
    LaunchedEffect(Unit) {
        if (!ui.stageOpened) {
            ui.stageOpened = true
            try {
                navigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Mixed)
            } catch (e: Exception) {
                // Fallback button below re-opens it; never crash the panel.
            }
        }
    }""")

edit(f,
"""        WarButton(
            text = "NEW INCIDENT",
            onClick = { ui.rerollIncident() },
            outlineColor = Ink,
            textColor = Ink,
        )""",
"""        WarButton(
            text = "NEW INCIDENT",
            onClick = { ui.rerollIncident() },
            outlineColor = Ink,
            textColor = Ink,
            contentDescription = "NEW INCIDENT",
            testTag = "new_incident",
        )""")

edit(f,
"""        WarButton(
            text = "ENTER THE ROOM",
            onClick = {
                scope.launch {
                    try {
                        navigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Full)
                    } catch (e: Exception) {
                        // The room is already open, or unavailable; ignore.
                    }
                }
            },
            outlineColor = MutedInk,
            textColor = MutedInk,
        )""",
"""        WarButton(
            text = "ENTER THE ROOM",
            onClick = {
                scope.launch {
                    try {
                        // Mixed, not Full (see the auto-open above):
                        // Full turns video passthrough off.
                        navigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Mixed)
                    } catch (e: Exception) {
                        // The room is already open, or unavailable; ignore.
                    }
                }
            },
            outlineColor = MutedInk,
            textColor = MutedInk,
            contentDescription = "ENTER THE ROOM",
            testTag = "enter_the_room",
        )""")

# Evidence line: semantics hook + bounds log (the pull-the-pin target).
edit(f,
"""                    modifier = Modifier
                        .padding(top = 2.dp, bottom = 2.dp)
                        .then(if (evidence.pulled) Modifier.alpha(0.55f) else Modifier)
                        .clickable { ui.togglePulledLine(evidence.lineId) },
                )""",
"""                    modifier = Modifier
                        .padding(top = 2.dp, bottom = 2.dp)
                        .then(if (evidence.pulled) Modifier.alpha(0.55f) else Modifier)
                        .clickable { ui.togglePulledLine(evidence.lineId) }
                        .semantics { contentDescription = "Evidence ${evidence.lineId}" }
                        .testTag("evidence_${evidence.lineId.lowercase()}")
                        .tapBounds("Evidence ${evidence.lineId}"),
                )""")

# RESET button hook.
edit(f,
"""        if (ui.resetVisible) {
            WarButton(
                text = "RESET",
                onClick = { ui.reset() },
                outlineColor = MutedInk,
                textColor = MutedInk,
            )
        }""",
"""        if (ui.resetVisible) {
            WarButton(
                text = "RESET",
                onClick = { ui.reset() },
                outlineColor = MutedInk,
                textColor = MutedInk,
                contentDescription = "RESET",
                testTag = "reset",
            )
        }""")

# RELEASE GRAB hook.
edit(f,
"""            if (grabbed) {
                WarButton(
                    text = "RELEASE GRAB",
                    onClick = { ui.releaseGrab() },
                    outlineColor = Ink,
                    textColor = Ink,
                )
            } else {""",
"""            if (grabbed) {
                WarButton(
                    text = "RELEASE GRAB",
                    onClick = { ui.releaseGrab() },
                    outlineColor = Ink,
                    textColor = Ink,
                    contentDescription = "RELEASE GRAB ${ranked.causeId}",
                    testTag = "release_grab_${ranked.causeId.lowercase()}",
                )
            } else {""")

# GRAB / REJECT hooks (the two the parent could not find).
edit(f,
"""                WarButton(
                    text = "GRAB",
                    onClick = { ui.grab(ranked.causeId) },
                    solidColor = solidColor,
                    outlineColor = outlineColor,
                    textColor = grabColor,
                    iconRes = R.drawable.ic_download_tray,
                    iconTint = grabColor,
                )
                WarButton(
                    text = "REJECT",
                    onClick = { ui.reject(ranked.causeId) },
                    outlineColor = MutedInk,
                    textColor = MutedInk,
                    iconRes = R.drawable.ic_cross,
                    iconTint = MutedInk,
                )""",
"""                WarButton(
                    text = "GRAB",
                    onClick = { ui.grab(ranked.causeId) },
                    solidColor = solidColor,
                    outlineColor = outlineColor,
                    textColor = grabColor,
                    iconRes = R.drawable.ic_download_tray,
                    iconTint = grabColor,
                    contentDescription = "GRAB ${ranked.causeId}",
                    testTag = "grab_${ranked.causeId.lowercase()}",
                )
                WarButton(
                    text = "REJECT",
                    onClick = { ui.reject(ranked.causeId) },
                    outlineColor = MutedInk,
                    textColor = MutedInk,
                    iconRes = R.drawable.ic_cross,
                    iconTint = MutedInk,
                    contentDescription = "REJECT ${ranked.causeId}",
                    testTag = "reject_${ranked.causeId.lowercase()}",
                )""")

# APPLY FIX / FIX APPLIED hooks.
edit(f,
"""            WarButton(
                text = "FIX APPLIED ✓",
                onClick = {},
                solidColor = FixGreen,
                textColor = Color.White,
                enabled = false,
            )""",
"""            WarButton(
                text = "FIX APPLIED ✓",
                onClick = {},
                solidColor = FixGreen,
                textColor = Color.White,
                enabled = false,
                contentDescription = "FIX APPLIED",
                testTag = "fix_applied",
            )""")

edit(f,
"""            WarButton(
                text = "APPLY FIX",
                onClick = { ui.beginVerify() },
                solidColor = FixGreen,
                textColor = Color.White,
                iconRes = R.drawable.ic_check,
                iconTint = Color.White,
                enabled = !ui.fixApplying,
            )""",
"""            WarButton(
                text = "APPLY FIX",
                onClick = { ui.beginVerify() },
                solidColor = FixGreen,
                textColor = Color.White,
                iconRes = R.drawable.ic_check,
                iconTint = Color.White,
                enabled = !ui.fixApplying,
                contentDescription = "APPLY FIX",
                testTag = "apply_fix",
            )""")

# RESTORE hook.
edit(f,
"""        WarButton(
            text = "RESTORE",
            onClick = { ui.restore(causeId) },
            outlineColor = MutedInk,
            textColor = MutedInk,
        )""",
"""        WarButton(
            text = "RESTORE",
            onClick = { ui.restore(causeId) },
            outlineColor = MutedInk,
            textColor = MutedInk,
            contentDescription = "RESTORE $causeId",
            testTag = "restore_${causeId.lowercase()}",
        )""")

# WarButton: accept the hook params and wire semantics/testTag/bounds.
edit(f,
"""/** 16sp bold button in one of the spec's four styles (DESIGN-SPEC §4). */
@Composable
private fun WarButton(
    text: String,
    onClick: () -> Unit,
    solidColor: Color? = null,
    outlineColor: Color? = null,
    textColor: Color,
    iconRes: Int? = null,
    iconTint: Color = textColor,
    enabled: Boolean = true,
) {
    var modifier = Modifier
        .padding(top = 8.dp)
        .clickable(enabled = enabled, onClick = onClick)""",
"""/** 16sp bold button in one of the spec's four styles (DESIGN-SPEC §4).
 * Build 7 — every button carries a contentDescription + testTag so
 * uiautomator can find it by name (three GRAB/REJECT buttons share
 * one text; the description names the cause), and logs its exact
 * bounds in the 1280x720dp window (Logcat tag "WarRoomTap") for adb
 * taps. Neither changes layout or behaviour. */
@Composable
private fun WarButton(
    text: String,
    onClick: () -> Unit,
    solidColor: Color? = null,
    outlineColor: Color? = null,
    textColor: Color,
    iconRes: Int? = null,
    iconTint: Color = textColor,
    enabled: Boolean = true,
    contentDescription: String? = null,
    testTag: String? = null,
) {
    var modifier = Modifier
        .padding(top = 8.dp)
        .clickable(enabled = enabled, onClick = onClick)
        .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .then(if (contentDescription != null) Modifier.tapBounds(contentDescription) else Modifier)""")

# tapBounds helper, right before the WarButton KDoc.
edit(f,
"""/** 16sp bold button in one of the spec's four styles (DESIGN-SPEC §4).""",
"""/**
 * Build 7 — debug affordance: log this control's bounds in the
 * window's 1280x720dp space (Logcat tag "WarRoomTap") so the parent can
 * tap it via adb without guessing, and cross-check the semantics hook.
 * Logs on every layout pass (including scroll); grep logcat for the tag.
 */
private fun Modifier.tapBounds(tag: String): Modifier =
    onGloballyPositioned { coords ->
        Log.d("WarRoomTap", "$tag boundsInWindow=${coords.boundsInWindow()}")
    }

/** 16sp bold button in one of the spec's four styles (DESIGN-SPEC §4).""")

print("--- WarRoomPanel.kt done ---")

# ---------------------------------------------------------------- WarRoomApp
f = f"{SRC}/WarRoomApp.kt"
edit(f,
"""        // Concept 5 — minimum immersion: the verdict panel lives in
        // the user's real room, NOT a blacked-out void. The spike used
        // default 100 and the screenshots went black; default 0 keeps
        // the emulator's living-room environment visible around the
        // panels. If Stage content does not show at 0, that is a
        // verification finding (try a small value next), not an
        // assumption to paper over.
        Stage(
            id = STAGE_ROOM_ID,
            immersion = Immersion(default = 0, min = 0, max = 100),
        ) {""",
"""        // Concept 5 — minimum immersion: the verdict panel lives in
        // the user's real room, NOT a blacked-out void. Immersion 0
        // means full passthrough — but only under StageStyle.Mixed:
        // Build 6 opened the Stage with StageStyle.Full, which per the
        // 6.2.8 SDK docs turns video passthrough OFF ("App takeover
        // all display"), so the Stage was a black void at immersion 0
        // (logcat: SeeThrough needsPass=false). WarRoomPanel now opens
        // it Mixed; on a real headset the user's real room shows, in
        // the emulator the emulator's simulated living room.
        Stage(
            id = STAGE_ROOM_ID,
            immersion = Immersion(default = 0, min = 0, max = 100),
        ) {""")

print("--- WarRoomApp.kt done ---")

# ---------------------------------------------------------------- Tests
f = f"{TEST}/RoomUiStateTest.kt"

edit(f,
"""        // Concept 4: the window IS the #1 verdict — C1 has no room
        // mirror; the #2/#3 mirrors recede to the far arc slots.
        val placements = ui.causePlacements()
        assertEquals(listOf("C2", "C3"), placements.map { it.key })
        assertEquals(-1.9f, placements[0].x, 0.001f)
        assertEquals(1.9f, placements[1].x, 0.001f)
        assertTrue(placements.all { it.z == -2.7f })""",
"""        // Concept 4: the window IS the #1 verdict — C1 has no room
        // mirror; the #2/#3 mirrors recede to the far lower-fan slots
        // (Build 7: below the window, fully in frame).
        val placements = ui.causePlacements()
        assertEquals(listOf("C2", "C3"), placements.map { it.key })
        assertEquals(-1.15f, placements[0].x, 0.001f)
        assertEquals(1.15f, placements[1].x, 0.001f)
        assertTrue(placements.all { it.z == -2.3f })""")

edit(f,
"""        val grabbed = placements.first { it.key == "C2" }
        assertEquals(-0.7f, grabbed.x, 0.001f)
        assertEquals(1.4f, grabbed.y, 0.001f)
        assertEquals(-1.65f, grabbed.z, 0.001f)
        assertEquals(1.0f, grabbed.scale, 0.001f)
        val other = placements.first { it.key == "C3" }
        assertEquals(1.9f, other.x, 0.001f)
        assertEquals(-2.7f, other.z, 0.001f)
        assertEquals(0.6f, other.scale, 0.001f)""",
"""        val grabbed = placements.first { it.key == "C2" }
        assertEquals(-0.55f, grabbed.x, 0.001f)
        assertEquals(0.70f, grabbed.y, 0.001f)
        assertEquals(-1.60f, grabbed.z, 0.001f)
        assertEquals(1.0f, grabbed.scale, 0.001f)
        val other = placements.first { it.key == "C3" }
        assertEquals(1.15f, other.x, 0.001f)
        assertEquals(-2.3f, other.z, 0.001f)
        assertEquals(0.6f, other.scale, 0.001f)""")

edit(f,
"""        // One matching curve at y ≈ 0.9m, z −1.8 to −2.6m.
        assertTrue(placements.all { it.y == 0.9f })
        assertEquals(
            listOf(-2.0f, -1.2f, -0.4f, 0.4f, 1.2f, 2.0f),
            placements.map { it.x },
        )
        assertEquals(
            listOf(-2.6f, -2.06f, -1.83f, -1.83f, -2.06f, -2.6f),
            placements.map { it.z },
        )""",
"""        // One matching curve at y ≈ 0.9m, pulled in (Build 7) so all
        // six fit the emulator's ~72° field of view — the old outer
        // slots (±2.0, −2.6) were off-frame.
        assertTrue(placements.all { it.y == 0.9f })
        assertEquals(
            listOf(-1.35f, -0.8f, -0.27f, 0.27f, 0.8f, 1.35f),
            placements.map { it.x },
        )
        assertEquals(
            listOf(-2.2f, -2.0f, -1.9f, -1.9f, -2.0f, -2.2f),
            placements.map { it.z },
        )""")

edit(f,
"""        val c2 = placements.first { it.key == "C2" }
        val c3 = placements.first { it.key == "C3" }
        assertEquals(-1.2f, c2.x, 0.001f)
        assertEquals(1.4f, c2.y, 0.001f)
        assertEquals(-2.0f, c2.z, 0.001f)
        assertEquals(0.85f, c2.scale, 0.001f)
        assertEquals(1.2f, c3.x, 0.001f)
        assertEquals(1.4f, c3.y, 0.001f)
        assertEquals(-2.0f, c3.z, 0.001f)
        assertEquals(0.7f, c3.scale, 0.001f)""",
"""        val c2 = placements.first { it.key == "C2" }
        val c3 = placements.first { it.key == "C3" }
        // Build 7 lower fan: below the window, fully in frame.
        assertEquals(-0.85f, c2.x, 0.001f)
        assertEquals(0.62f, c2.y, 0.001f)
        assertEquals(-1.9f, c2.z, 0.001f)
        assertEquals(0.85f, c2.scale, 0.001f)
        assertEquals(0.85f, c3.x, 0.001f)
        assertEquals(0.62f, c3.y, 0.001f)
        assertEquals(-1.9f, c3.z, 0.001f)
        assertEquals(0.7f, c3.scale, 0.001f)""")

edit(f,
"""        val verify = ui.verifyPanelPlacement()!!
        assertEquals(RoomUiState.VERIFY_PANEL_ID, verify.key)
        assertEquals(0f, verify.x, 0.001f)
        assertEquals(1.05f, verify.y, 0.001f)
        assertEquals(-2.2f, verify.z, 0.001f)
        val top = ui.topCausePlacement()!!
        assertEquals("top_C1", top.key)
        assertEquals(-1.7f, top.x, 0.001f)
        assertEquals(1.3f, top.y, 0.001f)
        assertEquals(-2.5f, top.z, 0.001f)
        // The other mirrors push to the far sides.
        val others = ui.causePlacements()
        assertEquals(listOf("C2", "C3"), others.map { it.key })
        assertTrue(others.all { it.z == -3.2f && it.scale == 0.6f })""",
"""        val verify = ui.verifyPanelPlacement()!!
        assertEquals(RoomUiState.VERIFY_PANEL_ID, verify.key)
        assertEquals(0f, verify.x, 0.001f)
        // Build 7: centre-LOW below the window (was 1.05, occluded).
        assertEquals(0.55f, verify.y, 0.001f)
        assertEquals(-2.0f, verify.z, 0.001f)
        val top = ui.topCausePlacement()!!
        assertEquals("top_C1", top.key)
        assertEquals(-1.15f, top.x, 0.001f)
        assertEquals(0.50f, top.y, 0.001f)
        assertEquals(-2.4f, top.z, 0.001f)
        // The other mirrors sit dimmed side by side lower-right.
        val others = ui.causePlacements()
        assertEquals(listOf("C2", "C3"), others.map { it.key })
        assertEquals(1.05f, others[0].x, 0.001f)
        assertEquals(1.45f, others[1].x, 0.001f)
        assertTrue(others.all { it.z == -2.6f && it.scale == 0.55f })
        // The collapse panel drops so it never collides with the
        // centre-low verify panel.
        val collapse = ui.collapsePanelPlacement()
        assertEquals(0.30f, collapse.y, 0.001f)
        assertEquals(-3.0f, collapse.z, 0.001f)""")

edit(f,
"""    fun railAndCollapsePanels() {
        // The scrub starts at the end of the axis: marker right.
        assertEquals(1.8f, ui.railMarkerX(), 0.001f)
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertEquals(-1.8f, ui.railMarkerX(), 0.001f)
        val labels = ui.railLabelPlacements()
        assertEquals(listOf(RoomUiState.RAIL_START_ID, RoomUiState.RAIL_END_ID), labels.map { it.key })
        assertTrue(labels.all { it.y == 0.85f && it.z == -2.2f })
        val collapse = ui.collapsePanelPlacement()
        assertEquals(RoomUiState.COLLAPSE_PANEL_ID, collapse.key)
        assertEquals(0f, collapse.x, 0.001f)
        assertEquals(0.75f, collapse.y, 0.001f)
        assertEquals("64 kept · 119 duplicate · 9 stale · 8 unrelated", ui.collapseCountsText())
    }""",
"""    fun railAndCollapsePanels() {
        // The scrub starts at the end of the axis: marker right.
        // Build 7: ±1.45m — the old ±1.8m sat off-frame.
        assertEquals(1.45f, ui.railMarkerX(), 0.001f)
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertEquals(-1.45f, ui.railMarkerX(), 0.001f)
        val labels = ui.railLabelPlacements()
        assertEquals(listOf(RoomUiState.RAIL_START_ID, RoomUiState.RAIL_END_ID), labels.map { it.key })
        assertEquals(-1.45f, labels[0].x, 0.001f)
        assertEquals(1.45f, labels[1].x, 0.001f)
        assertTrue(labels.all { it.y == 0.85f && it.z == -2.2f })
        val collapse = ui.collapsePanelPlacement()
        assertEquals(RoomUiState.COLLAPSE_PANEL_ID, collapse.key)
        assertEquals(0f, collapse.x, 0.001f)
        // Build 7: below the window (was 0.75 at z −3.2, occluded).
        assertEquals(0.38f, collapse.y, 0.001f)
        assertEquals(-2.6f, collapse.z, 0.001f)
        assertEquals("64 kept · 119 duplicate · 9 stale · 8 unrelated", ui.collapseCountsText())
    }""")

# Word counts: Build 7 true values are filled in from the test run
# (placeholders 49/50/49 — see FIX-ROUND-NOTE; corrected after run).
edit(f,
"""    @Test
    fun roomWordCountStaysAtOrBelowFiftyOne() {
        // Initial frame (scrub at end): 32 words by the count rule
        // (C2 8 + C3 7 + services 9 + rail 2 + collapse 4 + frontier 2).
        assertEquals(32, ui.roomWordCount())
        assertTrue(ui.roomWordCount() <= 51)
        // Before the fault: "before the fault" (3) replaces "all recovered" (2).
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertEquals(33, ui.roomWordCount())
        // Verified frame is the wordiest: 46, still at/below 51.
        ui.scrubTo(ui.room.timeAxis.axisEnd)
        ui.grab("C1")
        ui.beginVerify()
        ui.completeVerify()
        assertEquals(46, ui.roomWordCount())
        assertTrue(ui.roomWordCount() <= 51)
    }""",
"""    @Test
    fun roomWordCountStaysAtOrBelowFiftyOne() {
        // Build 7 (v2): summaries (+7 per readable cause mirror) and
        // state words for all six services (+3). Initial frame:
        // C2 15 + C3 14 + services 12 + rail 2 + collapse 4 + frontier 2.
        assertEquals(49, ui.roomWordCount())
        assertTrue(ui.roomWordCount() <= 51)
        // Before the fault: "before the fault" (3) replaces "all recovered" (2).
        ui.scrubTo(ui.room.timeAxis.axisStart)
        assertEquals(50, ui.roomWordCount())
        // Verified frame: verify 9 + dimmed C1 5 + C2 8 + C3 7
        // (summaries dropped at scale 0.55, v2 06 style) + services 12
        // + rail 2 + collapse 4 + frontier 2.
        ui.scrubTo(ui.room.timeAxis.axisEnd)
        ui.grab("C1")
        ui.beginVerify()
        ui.completeVerify()
        assertEquals(49, ui.roomWordCount())
        assertTrue(ui.roomWordCount() <= 51)
    }

    @Test
    fun causeSummariesAreBundleTrueFragments() {
        // Near-verbatim fragments of real log lines (L058/L062,
        // L076/L133, L056/L057) — never invented.
        assertEquals("connect timeout after 30s · checkout upstream 504", ui.causeSummary("C1"))
        assertEquals("pool 38/40 in use · connection wait 850ms", ui.causeSummary("C2"))
        assertEquals("deploy finished clean · health checks 3/3 passing", ui.causeSummary("C3"))
    }""")

print("--- RoomUiStateTest.kt done ---")
print("ALL PATCH EDITS APPLIED")
