# Timeline redesign — implementation plan ("The Fault Ribbon")

**Status:** Draft — Revision 3 (29 Nov 2026, 20:57), council re-score COMPLETE (Revision 2: Spatial 7, Innovation 8; Revision 3: Spatial 7, Innovation 8 — see design §5.2/§5.3). The judges' three fixes are adopted in this plan (zone from +1.02, playhead capped at y 0.86, "fault ahead" adopted). Sections marked **[COUNCIL]** change if the judges disagree with the design; everything else is binding.
**Design:** `TIMELINE-REDESIGN.md` Revision 3 (same directory). **Build target:** Build 9 (after the Agent Investigator, Workstream B, lands — this is a separate implementation step; do not start until Workstream B is verified live, so the two do not edit the same app).
**Scope:** The timeline rail only. The window, cause mirrors, collapse mirror and verify panel do not move. Frozen files untouched; scrub API unchanged; root top padding `dp(80f)`.

## Revision 2 changes (vs v1)

- **Ribbon is binary, not five-colour (§2.1, §3.1):** red = fault active (worst state DOWN or DEGRADED), green = clear (OK or RECOVERING). The v1 five-segment sequence (green/red/amber/teal/green) is gone — Olly could not read it without a legend. The red band carries a "FAULT" label printed on its face.
- **The translucent curtain is deleted. The wavefront is now the "fault edge" (§2.3, §3.4):** a short solid opaque red block on the ribbon at the playhead, rendered ONLY while the scrub time is inside the fault window. No translucency, no tall sheet, never near the window.
- **The 03:14 tick is dropped (§2.4, §3.5):** the FAULT label marks the fault's start, so the tick is redundant. Two ticks remain (03:12, 03:21:30). Word-neutral vs v1.
- **The frontier label rides the playhead (§3.4),** not the (deleted) curtain's top.

## Revision 3 changes (vs Revision 2) — Olly, 29 Nov 20:57: REMOVE the curtain entirely, do not redesign it as a different wavefront

- **The "fault edge" is DELETED (§2.3, §3.4, §4).** It was a redesigned wavefront, so it goes with the curtain. There is NO wavefront element at all: no curtain, no solid red block, no `faultEdgeVisible()` / `faultEdgeX()` getters, no fault-edge tests. The wavefront is carried by the playhead (§2.3) and the binary ribbon (§2.1) alone.
- **The frontier label still rides the playhead (§3.4)** — it anchors to the playhead rule, not to any wavefront object.
- **Judges' three fixes adopted (Revision 3, after the re-score):** (1) the never-flipped zone starts at x ≈ +1.02 with the divider at +0.99 (§2.2) — the draft's +0.95 put auth inside the red band; (2) the playhead assembly tops out at y 0.86 (rule to 0.83, ring on the ribbon, frontier label at 0.78, clock at 0.66) (§2.3, §3.3, §3.4) — the draft's y 0.95 projected inside the window under both calibrations; (3) the scrub-start frontier label is "fault ahead" (2 words), adopted unconditionally (§4) — the draft shipped a known 52-at-scrub-start breach. All three are the judges' own prescriptions, not new design.
- **Everything else is unchanged from Revision 2:** the binary ribbon, the FAULT label, the nodes' flip-time pinning, the two ticks, the frozen files.

## 1. What changes (files)

| File | Change |
|---|---|
| `RoomUiState.kt` | New derived getters (pure geometry, §2). No state-machine change. No new mutable state. |
| `ui/WarRoomRoom.kt` | Ribbon segments replace the single rail box; service nodes replace the glass chips; playhead replaces the cube marker; the slab is deleted with NO replacement wavefront element (Revision 3 — no curtain, no fault edge); tick labels replace the detached rail-label chips. |
| `RoomUiStateTest.kt` | New tests (§4). |
| `ui/WarRoomPanel.kt` | **No change expected.** The playhead is driven by the existing scrub API (`scrubToFraction`); the Agent Investigator's driver calls the same API. If a change is needed, it must be stated explicitly and separately. |

**Do NOT touch:** `Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`, `Model.kt`, `Json.kt`, `incident-4815.json` (frozen). `WarRoomApp.kt`, `WarRoomViewModel.kt`, `AgentInvestigator.kt` (Workstream B) — unless the plan's sequencing (§5) requires it, stated explicitly.

## 2. New derived getters (`RoomUiState.kt`)

All pure functions of the bundle + `TimeAxis` (frozen). No new mutable state. Each is unit-testable on the VM.

### 2.1 `ribbonSegments(): List<RibbonSegment>`

```kotlin
data class RibbonSegment(val startFraction: Float, val endFraction: Float, val faultActive: Boolean)
```

- Collect every distinct state-change instant across all services from `room.bundle.serviceStates` (each snapshot timestamp). Sort them. The segments are the intervals between consecutive change instants, plus the axis start/end.
- Each segment's `faultActive` = true iff the **worst** state across all six services at the segment's midpoint time is DOWN or DEGRADED, via `room.timeAxis.stateAt(service, t)`. Worst ordering: DOWN > DEGRADED > RECOVERING > OK. RECOVERING folds into clear (green); DEGRADED folds into fault-active (red). Merge adjacent segments with the same `faultActive` so the ribbon is at most three segments on 4815 (green → red → green) — the ribbon is a rendering, not a data structure; merging same-value neighbours is lossless.
- Segments must tile the axis exactly: first `startFraction` = 0, last `endFraction` = 1, no gaps, no overlaps.
- On 4815 the expected sequence (verify in test): green (03:12–03:14) → red (03:14–03:20) → green (03:20–03:21:30). The red band ends at 03:20 (`recoveryStart()`), when the last service leaves DEGRADED. The exact boundaries are the bundle's own snapshot times — assert them from the bundle, do not hard-code clock strings.
- Segment x-range: `x = −1.45 + 2.9 × fraction` (same mapping as `railMarkerX()`).
- The red band's label: `faultLabel(): String?` — returns "FAULT" iff a red segment exists and its width is ≥ ~0.4m (2.9 × (endFraction − startFraction) ≥ 0.4); returns null for a narrower band (the red alone reads). The label's x is the red segment's midpoint.

### 2.2 `serviceNodePlacements(): List<NodePlacement>`

```kotlin
data class NodePlacement(val service: String, val x: Float, val z: Float, val flipped: Boolean)
```

- For a service that flipped (`flipTimes[service]` exists): `x = −1.45 + 2.9 × (flipTime − axisStart) / (axisEnd − axisStart)`, `z = −2.2`, `flipped = true`. The node's stem height is the standard height, except for a tie (below).
- **Tie:** if two services share a flip time (pay-gw + checkout, 03:14:00), the one ordered later by `causalOrder` (checkout — first ERROR 03:14:11 vs pay-gw 03:14:07) has a stem ~0.12m **taller** (y-stagger). *Correction (spatial judge, v1): a 0.1m z-stagger does not separate the tied discs head-on. The `NodePlacement` carries a `stemHeight` (standard vs +0.12m) instead of a z offset.*
- For a service that never flipped: place it in the right-end "never affected" zone — `x` spread over [+1.02, +1.19, +1.36] in alphabetical order (auth, db, shipping), `z = −2.2`, `flipped = false`, and a `hollow = true` flag (open-ring node form, distinct from the filled discs). The zone is marked by a divider tick on the ribbon at the zone's left edge (x ≈ +0.99 — exactly the red band's right edge, so the divider marks "fault ends here, never-affected zone starts"). Shipping is pulled in from the frame edge (the draft's +1.45 sits at the edge). *Correction (both Revision 2/3 spatial judges): the draft put the zone at +0.95/+1.15/+1.35, but the red band ends at x = +0.992 — auth at +0.95 sat 0.04m inside the red band. The zone now starts at +1.02.*
- Order of the returned list: causal order first (flipped, by flip time), then never-flipped alphabetical — the same order `servicePlacements()` uses today.
- **Ribbon tie-in (Revision 2):** every flipped node's x falls inside a red segment; every never-flipped node's x falls inside a green segment. Assert this in the test — it is the property that makes the node colours self-explanatory (red ground = this service was in the fault).

### 2.3 Playhead (no wavefront element — Revision 3)

- `playheadX(): Float` — **identical to the existing `railMarkerX()`** (`−1.45 + 2.9 × scrubFraction`). Keep `railMarkerX()` as the implementation; `playheadX()` is an alias for clarity. Do not change the mapping.
- `playheadTopY(): Float = 0.86f` — the playhead assembly's top (the ring's top). *Correction (both Revision 2/3 spatial judges): the draft's rule rose to y 0.95, but the window's bottom edge is ≈ world y 0.87–0.93m at z −2.2 — y 0.95 projects inside the window under BOTH calibrations at central scrub. The assembly now tops out at y 0.86, below the window's lower bound (0.87m).*
- `playheadRuleTopY(): Float = 0.83f` — the rule's top. The ring handle is a 0.06m disc centred at y 0.83 (spans 0.80–0.86), sitting on the ribbon. The rule spans y 0.64–0.83. The frontier label sits on the rule at y ≈ 0.78; the clock pill sits on the rule at y ≈ 0.66. All playhead elements are at or below y 0.86.
- **No wavefront getters (Revision 3).** There is no `faultEdgeVisible()` / `faultEdgeX()` — the Revision 2 fault edge is deleted (Olly: remove the curtain, do not redesign it as a different wavefront). The playhead sweeping along the binary ribbon IS the wavefront; no separate entity carries it.
- The old `wavefrontZ()` (slab depth by `positionFraction`) and `wavefrontColorHex()` are no longer used by the ribbon; keep both functions (the window's chain may use them) but nothing in the timeline reads them. Do not delete API in this round.

### 2.4 `tickLabels(): List<TickLabel>`

```kotlin
data class TickLabel(val fraction: Float, val text: String)
```

- **Two ticks:** axis start → "03:12" (substring(11, 16) of `axisStart`), axis end → "03:21:30" (substring(11, 19) of `axisEnd`). All derived from the bundle/axis — no hard-coded strings.
- **The 03:14 tick is dropped (Revision 2):** the red band starts at 03:14 and carries the "FAULT" label, so the tick is redundant. The 03:17 recovery is likewise not a tick (it shows as the ribbon turning green at 03:20).
- The "FAULT" label is not a tick — it comes from `faultLabel()` (§2.1) and is rendered on the red band's face, not on the ribbon's front edge.

## 3. Rendering (`WarRoomRoom.kt`)

### 3.1 Ribbon segments (replaces the single rail box)

- Remove the single `railMesh` (2.9×0.02×0.08, #8A8474) and `railMat`.
- In `SpatialView initial`: for each segment from `ui.ribbonSegments()`, create a box mesh sized `(width = 2.9 × (endFraction − startFraction), 0.06, 0.10)` and an `UnlitMaterial` coloured by the segment (`faultActive` → DOWN red #E5484D, else OK green #4CC38A), positioned at `x = −1.45 + 2.9 × (startFraction + endFraction) / 2`, `y = RAIL_Y (0.85)`, `z = RAIL_Z (−2.2)`.
- **FAULT label:** if `ui.faultLabel()` is non-null, render "FAULT" in white bold on the red band's face — an `AttachmentPanel` at the red segment's midpoint x, on the ribbon's front edge (z −2.05), y 0.85. If the text is unreadable against the red in the live frame, fall back to an Ink-on-white pill and note it in the implementation note.
- In `update`: if the bundle changed (re-roll — `ui.room.bundle` identity or seed changed), destroy and rebuild the segment entities + label; otherwise leave them (segment colours do not change with scrub — the ribbon is the *history*, not the current state).
- Keep a `List<ModelEntity>` for the segments + their meshes/materials, destroyed in `DisposableEffect onDispose` alongside the existing slab/rail/marker cleanup.

### 3.2 Service nodes (replaces the `ServiceMirror` glass chips)

- Replace the `servicePlacements()`-driven `AttachmentPanel` loop with a `serviceNodePlacements()`-driven loop. Each node is an `AttachmentPanel` containing a `ServiceNode` composable: a thin vertical stem (a narrow `Box`, ~0.02m wide, from the ribbon up to the standard height — or +0.12m for the tied-later node) topped by a small frosted disc (`GlassPanel` with a small `Icon` + name + state word, same text as the current chip: name in `stateColor`, state word in Ink). Never-flipped nodes use the hollow form (open ring instead of a filled disc). The zone divider is a thin vertical tick on the ribbon at x ≈ +0.85.
- Node panel position: `(placement.x, 0.85, placement.z)` — the panel's anchor is the ribbon; the stem rises from it. The panel size must fit the disc + text; if the attachment clips (the Loop 4 panel-height problem), reduce the text to icon + name only and move the state word into the playhead readout — but only if the live frame shows clipping, and only with the spatial judge's agreement (state by icon + word is a v2 rule).
- Delete `ServiceMirror` (or leave it unused — prefer deleting it so the dead code does not confuse the next loop; note the deletion in the implementation note).

### 3.3 Playhead (replaces the marker cube)

- Remove the `markerMesh` (0.12m cube) and `markerMat` (#D93A1E).
- Playhead rule: a thin box (0.02 wide × 0.19 tall × 0.02 deep) in Ink (#1A1D21), positioned at `(playheadX(), 0.735, RAIL_Z)` — spanning y 0.64–0.83. *Correction (both Revision 2/3 spatial judges): the draft's rule spanned y 0.70–0.95; its top projected inside the window at central scrub. The rule now tops out at y 0.83 and the whole assembly at y 0.86, below the window's lower bound (0.87m).* Created once in `initial`, repositioned in `update` via `setPosition` (same pattern as the existing `railMarker`).
- Ring handle: a small flat disc on the ribbon at the top of the rule (y ~0.83, 0.06m diameter), signal red #D93A1E. **Verify first:** check whether `MeshResource` in 6.2.8 offers a cylinder/disc primitive (`javap` the AAR, as the Stage spike did). If it does, use it. If it only offers boxes, use the thinnest box available (0.06 × 0.01 × 0.06) as the disc — a flat square reads as a handle at this scale. Do not invent a mesh API. If the live frame shows any clipping of the ring's top (y 0.86) under the B7 calibration, shrink it to 0.05m or move it below the ribbon with the clock pill, and note it in the implementation note.
- Clock pill: an `AttachmentPanel` anchored **below the ribbon** (`(playheadX(), 0.66, RAIL_Z)` — hanging under the playhead), a `GlassPanel` containing the current scrub time (`ui.clockText`, "HH:MM:SS") in 20sp Ink Bold. It moves with the playhead (repositioned in `update`).
- Frontier label: an `AttachmentPanel` anchored to the playhead rule at `(playheadX(), 0.78, RAIL_Z)` — just below the ribbon, between the ring and the clock pill. *Correction (Revision 3 spatial judge): the draft anchored it at y ≈ 0.90, which projected to ≈1569 px — below the B8 edge but above the B7 edge, the same borderline status the deleted fault edge had. At y ≈ 0.78 it is safely below the window under both calibrations.* Its text is `ui.frontierLabelText()` — with the scrub-start wording adopted as "fault ahead" (see §4).
- The playhead + ring + frontier label + clock pill move together as one unit, driven by `scrubFraction`.

### 3.4 No wavefront element (the slab is deleted; the v1 curtain and the Revision 2 fault edge are NOT built)

- Remove the `slabMesh` (2.0×0.06×0.6) and its `slabMaterial` / `lastSlabColor` logic. **Do not build the v1 curtain** (0.30 × 0.30 × 0.60 translucent band) **and do not build the Revision 2 fault edge** (0.15 × 0.14 × 0.10 solid red block). Revision 3 has no wavefront entity: the playhead (§3.3) sweeping along the binary ribbon (§3.1) is the wavefront.
- Frontier label: keep the existing `FRONTIER_ID` `AttachmentPanel`, anchored to the playhead rule (`(playheadX(), 0.78, −2.2)`) — just below the ribbon, between the ring and the clock pill. Its text is unchanged (`ui.frontierLabelText()`) except the scrub-start wording, adopted as "fault ahead" (see §4).
- Delete the `SLAB_Y` constant and the old `wavefrontZ()` usage in the room (keep `wavefrontZ()` itself — see §2.3).

### 3.5 Tick labels (replaces the detached rail-label chips)

- Remove the `RailLabel` glass chips at (±1.45, 0.78, −2.2) and `railLabelPlacements()`.
- Tick labels: for each tick from `ui.tickLabels()`, an `AttachmentPanel` at `(x = −1.45 + 2.9 × fraction, 0.85, −2.05)` — on the ribbon's front edge (0.15m nearer than the ribbon centre, so the text sits on the ribbon's face, not behind it) — containing the tick text in 20sp Ink Bold, no glass chip background (the ribbon is the background). If the text is unreadable against the segment colour in the live frame, fall back to the glass-chip background (the Build 8 form) and note it in the implementation note.
- The "FAULT" label (§3.1) is rendered separately from the ticks — it sits on the red band's face, not on the front edge.

### 3.6 What does not move

- The collapse mirror stays at `(0, 0.40, −2.2)` (or `(0, 0.30, −3.0)` when verified). The verify panel, top-cause mirror and cause fan are untouched.
- The window (C1 verdict) is untouched.

## 4. Tests (`RoomUiStateTest.kt` + a new `TimelineTest.kt` if cleaner)

- **Ribbon tiles the axis:** `ribbonSegments()` first start = 0, last end = 1, consecutive segments join exactly (end[i] == start[i+1]), no gaps/overlaps.
- **Ribbon is binary on 4815:** exactly three segments — green (03:12–03:14), red (03:14–03:20), green (03:20–03:21:30). The segment covering 03:14:30 is fault-active (red); the segment covering 03:12:30 is clear (green); the segment covering 03:18:00 is fault-active (red — *Revision 2: v1 called this amber; DEGRADED folds into fault-active*); the segment covering 03:20:30 is clear (green — *Revision 2: v1 called this teal; RECOVERING folds into clear*). Boundaries equal the bundle's own snapshot times.
- **Ribbon is data-driven:** for each of the three generator templates (seeds 1, 2, and a third), `ribbonSegments()` is computed from that bundle's own states — the test generates a bundle, computes the segments, and asserts each segment's `faultActive` equals (worst state at its midpoint is DOWN or DEGRADED). No 4815 constants in the test.
- **FAULT label:** `faultLabel()` returns "FAULT" on 4815 (red band 1.83m wide, ≥ 0.4m) and null for a bundle whose fault band is narrower than 0.4m (construct one in the test, or assert the width threshold directly).
- **Node placements on 4815:** pay-gw x ≈ −0.84 and checkout x ≈ −0.84 (within 0.01), checkout's stem ~0.12m taller than pay-gw's (y-stagger, not z); inventory x ≈ −0.23; auth/db/shipping x in [+1.02, +1.36], `flipped = false`, `hollow = true`. *Correction (both Revision 2/3 spatial judges): the draft's zone [+0.95, +1.35] put auth at +0.95, 0.04m inside the red band (which ends at x = +0.992). The zone now starts at +1.02.*
- **Nodes sit on matching ribbon ground (Revision 2):** every flipped node's x falls inside a fault-active (red) segment; every never-flipped node's x falls inside a clear (green) segment. *This test FAILED on the draft's zone (auth on red) and is the regression test for the fix.*
- **Playhead = marker:** `playheadX() == railMarkerX()` at scrub fractions 0, 0.5, 1.0. **Playhead assembly tops out at y 0.86:** `playheadTopY() == 0.86f`; the ring (0.06m disc centred at y 0.83) and the frontier label (y 0.78) and the clock pill (y 0.66) are all at or below y 0.86 — below the window's lower bound (0.87m). *Correction (both Revision 2/3 spatial judges): the draft's playhead topped out at y 0.95, which projected inside the window under both calibrations.*
- **Nodes sit on matching ribbon ground (Revision 2):** every flipped node's x falls inside a fault-active (red) segment; every never-flipped node's x falls inside a clear (green) segment.
- **Playhead = marker:** `playheadX() == railMarkerX()` at scrub fractions 0, 0.5, 1.0.
- **Tick labels:** exactly two ticks; texts are "03:12" and "03:21:30" on 4815 (derived, not hard-coded — assert they equal the substrings of `axisStart` and `axisEnd`). No 03:14 tick.
- **No fault-edge tests (Revision 3):** there is no `faultEdgeVisible()` / `faultEdgeX()` to test — the Revision 2 tests for them are deleted, not kept. The wavefront is the playhead sweeping the ribbon, which the playhead and ribbon tests already cover.
- **Word budget:** `roomWordCount() ≤ 51` with the new timeline (2 ticks + playhead clock + FAULT label + frontier label). Update `roomVisibleWords()` to count the tick texts + the playhead clock + the FAULT label, and the tick labels replace the old rail-label words. **ADOPTED (Revision 3): the scrub-start frontier label is "fault ahead" (2 words)** — so the count is 51 at rest, 51 at scrub start, and 51 at mid-scrub. *Correction (both Revision 2/3 spatial judges): the draft left the scrub-start label as "before the fault" (3 words) with the fix named but conditional, shipping a known 52-at-scrub-start breach. The fix is now adopted unconditionally.* The test must assert the count at THREE scrub positions: 03:12:00 (scrub start), 03:14:07 (mid-scrub), and 03:21:30 (rest). Do not silently raise the cap.
- **Projection test (Loop 4's missing class — add it here):** project every ribbon segment, node, playhead element (rule, ring, frontier label, clock pill) and tick label to screen space (using the Loop 4 calibration: horizon ≈ y 1138, ≈33.7 px/deg vertical, ≈27.6 px/deg horizontal, window bottom edge y ≈ 1592 under B7 / ≈1545 under B8 — **use the LOWER bound (B7, y ≈ 1592) as the pass threshold, since the B7/B8 spread shows the edge moves between builds**) and assert each is in-frame (x within [0, 2160], y within [0, 2158]) and below the window's bottom edge (y > 1592) — i.e. not occluded. This is the test that would have caught the Build 7 defects. **Assert it at scrub 03:14:00 (mid-scrub, playhead central) as well as at rest** — the playhead-occlusion bug only shows at central scrub positions. If the calibration constants belong in a shared test helper, put them there and reference Loop 4's measurements. (Revision 3: there is no fault edge to project — the Revision 2 innovation judge's clipping concern about the edge top at y 0.90 is moot. The ring top at y 0.86 and the frontier label at y 0.78 are the elements this test protects.)

## 5. Sequencing

1. **After Workstream B (Agent Investigator) is verified live.** Do not start this implementation while the agent coordinator is editing the app. Check that the Mac APK is the agent build and the VM source matches it byte-for-byte before beginning (the same pre-flight the legibility round used).
2. `RoomUiState.kt` derived getters + tests first (pure Kotlin — runnable and testable on the VM before any rendering work).
3. `WarRoomRoom.kt` rendering (ribbon, nodes, playhead, ticks) — one file, in the order §3.1 → §3.5. **There is no §3.4 wavefront object to build** (Revision 3 — the slab is deleted, nothing replaces it).
4. Build on the Mac (`~/pico-war-room/war-room-src/`): canonical `./gradlew testDebugUnitTest` must pass. Report APK md5 + size + test count.
5. Sync the built source back to the VM copy (`spike-build/war-room/`) byte-for-byte (md5 over `app/src`).
6. Write a SHORT implementation note in `council-loops/loop-5-agentic/` (`TIMELINE-IMPLEMENTATION-NOTE.md`): what changed, test results, APK md5, honest gaps (including whether the ring used a real disc primitive or a thin box, whether the tick labels needed the glass-chip fallback, and whether the FAULT label needed the white-on-red or the Ink-on-white-pill form).
7. Parent verifies live (fresh screenshot) and runs Loop 5 re-score. **Do NOT run a re-score yourself.**

## 6. Risks (for the implementer)

- **The ring primitive may not exist.** `MeshResource` in 6.2.8 is verified to offer `createBox` only (Stage spike). If no disc/cylinder exists, use the thin-box fallback (§3.3) — do not block on it.
- **Tick-label legibility on a coloured ribbon.** Ink text on a red segment may be low-contrast. The glass-chip fallback (§3.5) is the escape hatch; check it in the live frame. (The two ticks sit on green segments on 4815, so this is a generated-incident risk, not a 4815 one.)
- **FAULT label legibility.** White bold on red #E5484D should read, but verify in the live frame; the Ink-on-white-pill fallback (§3.1) is the escape hatch.
- **Segment count.** If the bundle has many distinct change instants, the ribbon has many thin segments — fine (they are boxes), but cap the segment count at 32 and merge adjacent same-value segments (the ribbon is a rendering, not a data structure; merging same-value neighbours is lossless — §2.1 already merges).
- **The fault edge + playhead at the same x — GONE (Revision 3).** There is no fault edge, so there is no z-fighting or visual merge to manage.
- **Word budget — ADOPTED, not conditional (Revision 3).** The scrub-start frontier label is "fault ahead" (2 words), so the count is 51 at every scrub position (§4). The draft left this as a conditional for the implementation to apply *if* the count exceeded — as written, it shipped a known 52-at-scrub-start breach. Do not raise the cap silently.
- **The video sweep needs a smooth-scrub driver — now LOAD-BEARING (Revision 3).** The Agent Investigator's scrubs are discrete `scrubTo` jumps (~1.2s/step); the app's only smooth scrub is the 4s verify sweep over recovery only. With no wavefront object, a discrete jump shows only a teleporting cursor and changing words — no sweep of any kind. For the video's scrub beat to exist at all, the implementation coordinator must decide: add a timed `scrubToFraction` ramp driver (~3–4 s), or accept that the video has no scrub beat. Record the decision in the implementation note. This is a new dependency, not a free win from Workstream B.
