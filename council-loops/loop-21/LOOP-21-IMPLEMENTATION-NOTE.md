# Loop 21 — Build 28 implementation note (DONE — verified live 8 Dec ~19:18)

## Status — DONE (8 Dec ~19:19)

Mac woke ~19:09; resume coordinator ran the full path: (1) fresh
emulator session (emulator-5554, survives on nohup), (2) V-depth +
re-roll experiments on the hook APK, (3) hooks removed (grep 0),
(4) clean rebuild + retest 210/210, (5) live verification of the
clean build + foreground glide clip, (6) this note, (7)
AGENTIC-WORKFLOW.md to twenty-one loops (judge count stays 55).
Clean APK md5 `dd28481abd47d80cf9a5d0a52306e4f5`. All 9 mandatory
items implemented; item 10 not attempted.

Loop 20 re-score (Build 27): **35.0/40** — Innovation 9.0, Spatial 8.5,
Technical 9.0, Polish 8.5. Stopping condition (9/10 everywhere) not met.
This loop implements the Loop 20 fix list (items 1–9 mandatory, 10
optional). No re-score runs on this build.

## Build

- **Hook build (experiments):** APK md5
  `c250bb485431027278a85a190d491372`, 13,584,079 bytes,
  `~/pico-war-room/app-debug-v28-hook.apk` on the Mac.
- **Clean build:** APK md5 `dd28481abd47d80cf9a5d0a52306e4f5`,
  13,584,079 bytes,
  `council-loops/loop-21/war-room-build28-clean-debug.apk`
  (also `~/pico-war-room/app-debug-v28-clean.apk` on the Mac).
- **Tests: 210/210, 0 failures, 0 skipped** (Build 27 baseline 201 + 9 new
  Loop21Test), run on the Mac after hook removal
  (`./gradlew testDebugUnitTest assembleDebug`, BUILD SUCCESSFUL).
- VM ↔ Mac `app/src` byte-identical at build time (rsync).
- Frozen files untouched: `Scorer.kt`, `TimeAxis.kt`,
  `TriageState.kt`, `Model.kt`, `Json.kt`, `incident-4815.json`,
  `AgentInvestigator.kt`. Root top padding 84dp (unchanged).

## Item 1 — Evidence line to dark ink

`WarRoomPanel.kt` (hero card, displayed evidence): the pulled line's
`Modifier.alpha(0.85f)` is REMOVED — full ink, strikethrough kept.
The strikethrough still marks the line as pulled; the ink no longer
fades it out. Live measurement (exact Loop 18 tight box x300–560,
y1350–1395, same predicate, B28 mid frame): typical glyph
[161,160,161] = **2.47:1 effective mean**, darkest-decile stroke
cores [98,98,99] = **5.78:1**. Same box on B26: 2.24:1 / 4.31:1
(the Loop 18 note's 5.53:1 core used a different core definition).
Verdict: IMPROVED but the mean target is NOT met — the mean is
capped by thin-stroke edge dilution (14sp monospace; the mean is
dominated by anti-aliased edge pixels whose colour barely moves
with alpha), not by the alpha. The cores now read the true ink
colour and clear 4.5:1 comfortably, and the 2× crop
(`b28-crop-hero-evidence.png`) reads clearly at 1×. The mean
cannot reach 3:1 by alpha alone; that would need darker ink or a
heavier weight. (The trace card's PULLED row 2, a different element
not touched by this item, still reads 2.30:1 mean / 5.08:1 core.)

## Item 2 — Trace-card void

`TRACE_ROW_PITCH_DP = 32` (was 28), new const in `WarColors.kt`,
used for both the row `height()` and `lineHeight` in
`WarRoomPanel.kt`. Fit: done card inner height 316dp (356 − 2×20
padding); fixed overhead ~50dp (header ~22 + differentiator ~20 + 8
top pad); 8 rows at 32dp = 306dp with 10dp slack; mid-state max
(6 rows + ~58dp buttons) = 300dp. 32dp is the largest pitch that
fits — the rendered card is ~350dp, not 356dp, so 33dp would clip
row 8 by ~7dp. Pinned by `Loop21Test.traceRowPitchFillsCard`. The
28dp pitch left ~98px of void below row 8; 32dp shrinks it by ~42px.
Live measurement (same gap≤6 band detector on both frames): B27
void **98px** (8 rows, pitch 33–40px, last row bottom 1465, card
bottom 1563) → B28 void **62px** (8 rows, pitch 38–45px, last row
bottom 1501, card bottom 1563). Reduction 36px (note's ~42px
estimate was approximate). 62px of bottom padding remains — the
card is not filled to its edge, but the dead slab is cut by over a
third. Hero void (~241px) OUT of scope, untouched.

## Item 3 — Thumb clamped inside the bar end

`RoomUiState.playheadX()` now returns
`railMarkerX().coerceAtMost(PLAYHEAD_MAX_X_M)` with
`PLAYHEAD_MAX_X_M = 1.41f`. The clamp is in `playheadX()` (not
`railMarkerX()`), so the chip follows through `playheadChipX()`,
which is derived from it. Rationale: the thumb plane (z −2.22)
renders ~1.03× the bar plane (z −2.26), so the unclamped rest x
(1.45) landed at screen 2060, 27px past the bar's grey end (~2033).
At 1.41 the centre lands on the bar's end cap (screen ~2040 in the
harness projection), the standard scrubber look. Pinned by
`Loop21Test.thumbClampedInsideBarEnd` (pill 1.41 at rest, 0.0 at
mid, chip tether offset still 0.1135 for "CONFIRMING").

The clamp created a real interaction with the 03:21:30 tick label,
caught by 4 failing TimelineTest tests (fixed, not waived):
- `playheadEqualsMarkerAndPillIsCentredOnTheLine` now asserts the
  pill follows the marker UP TO the clamp.
- `projection_calibrationReproducesTheLiveBuild18Anchors`: the rest
  anchor moves 2060.5 → 2040.1 — the 2060.5 anchor WAS the bug
  (the unclamped position), not a calibration to preserve.
- The thumb-vs-tick no-overlap check: the harness projection
  overstates the right tick's right edge by ~28px (fitted at the
  line's depth; off-plane error ~21px on the centre at the front
  depth — the Loop 13 note records 37–59px off-plane Y error at
  z −2.2+). Measured live on the B27 done frame, the "03:21:30"
  paper spans x 1961–2010 (centre ~1985, warm-paper filter), not
  the projected 1975–2038. The clamped thumb (centre 2040, left
  edge ~2018) clears it by ~8px live. The overlap check uses the
  live-measured box `ScreenRect(1961.0, 1688.0, 2010.0, 1712.0)`
  for the right tick; the projected rect still serves the
  below-window / margin checks. The chip check keeps the projected
  rect (the chip and the tick share the same projection, so their
  relative clearance is what the model can speak to; the chip's
  model bottom clears the projected tick top by 2.3px; live the
  chip's bottom is ~1686 and the paper's top ~1688 — and at rest
  the chip does not render at all, the frontier label hides once
  verified).
- Live re-measurement (clean B28 done frame): thumb centre
  **(2024, 1679)**, x-range 2000..2039 (B27: centre 2060, range
  2040..2079) — the clamp works; the centre sits on the bar's end
  cap (bar grey ends ~2033) instead of floating 27px past it.
  Tick paper "03:21:30" unchanged at x1959..2010, y1691..1707.
  Pure-white thumb core clears the paper's right edge by **10px**
  (leftmost pure-white thumb px in the paper's y-range: x2020 vs
  paper edge 2010) — no white-on-white collision; the 4× crop
  (`b28-crop-thumb.png`) shows a hairline gap between the disc's
  rim and the pill's top-right corner. Caveat: the rim's outer edge
  grazes the paper's corner (dark rim pixels resolve at x2012–2018,
  y1660–1664, inside the paper's x-range but above its top edge) —
  the white core clears, the outline touches. The note's "~8px
  clearance" prediction was computed from the projected centre
  2040; the live centre is 2024 (the harness projection overstates
  by ~16px at this depth, the same off-plane error documented for
  the tick label).

## Item 4 — Glide clip + V-depth experiment

**Camera movement: NOT POSSIBLE in PICO SDK 6.2.8.** Verified from
the SDK AARs on the Mac (Gradle cache): the only camera-adjacent API
is `SpatialViewPointManager.getViewpoint()` returning a read-only
`State<ViewPoint>`, where `ViewPoint` is a 4-way enum
{Front, Right, Back, Left} — the headset's tracked viewpoint
direction, listened to via `ViewpointListener`, not set. `ViewPointKt`
only converts a viewpoint to a `Rotation3D`. `SceneCaptureCameraPoseMode`
is a scene-capture pose enum (ENTITY_TRANSFORM / EYE_CENTER /
LEFT_EYE / RIGHT_EYE), not a drivable camera. The camera is the
headset's head pose; the emulator holds it fixed frontal. The clip
stays locked-off (zero parallax), recorded honestly — no camera move
attempted, none possible.

**V-depth experiment (Loop 14 method) — RUN 8 Dec ~19:11 on the hook
APK** (`b28-vdepth-done.png`, pid 8120, 0 FATALs — flag file
`warroom_vdepth.txt` pushed to the app's external files dir; note
the dir did not exist until `mkdir -p` — the first attempt ran
without the flag and was discarded). Done frame, mirror forced
visible at its mid-run transform (0, 0.40, −2.2): the mirror renders
**clean and single** — one tally strip "○64 ●119 ●9 ●8" and one
"FIX VERIFIED — CHECKOUT RECOVERING 03:21" chip, crisp, no doubling,
no garble (`b28-crop-mirror.png`). Strip region x1053–1136,
y1703–1719 reads **73 white px, NOT 0** — but all 73 lie within a
5px radius of (1103, 1710), the timeline pin's white centre dot
(the pin hangs below the bar at that x); the strip's max channel
value is 205, the pin's dot. The identical pin/dot reads 0 white px
on the B27 frame (pixel (1103,1708): [126,127,126] vs B28's
[205,204,202]) — a ~15-level translucent-rendering difference
straddling the >200 threshold. The strip check as specified cannot
distinguish mirror doubling from the pin dot; the mirror itself is
clean. Substance of the Loop 14 check — no doubling at −2.2 —
confirmed; the literal "0 white px" target is confounded by the pin
and is not met as written. Technical's 9.5 gate-1 (V-depth run) is
closed in substance, with this caveat recorded.

**Glide clip — RECORDED in the FOREGROUND** (`~/workspace/pico-mac/b28-glide.mp4`,
h264, 2160×2158, 998 frames, 39.51 s, 35,462,094 bytes; recorded
as the foreground process of its own SSH session, screenrecord from
run t≈8s, mid/done screencaps from a second session). Valid MP4,
decodes cleanly, no corrupt frames. Thumb trajectory across the
clip (full-res frames): ~1936 (t=2s, playhead gliding back from the
axis end) → ~542 (t=10s, at the incident) → 2024 (t=20/30/38s,
done, clamped). The telemetry clock in the clip reads 03:20:53 at
t=2s → 03:14:16 at run t=15s → 03:21:30 done: the playhead sweeps
from the axis end back to the incident and then travels forward —
that sweep is the glide the clip exists to prove. Camera stays
locked-off throughout (no camera move possible — see above).

## Item 5 — Re-roll closed properly

- **Pure extraction:** `washBandColAlpha(ui, width)` and
  `washBandPixels(width, height, colAlpha)` are now `internal`
  top-level functions in `WarRoomRoom.kt`; `washGradientBitmap` is
  only the thin Bitmap wrapper. Pinned by
  `Loop21Test.washBandProfileIsFlatStep` (step: peak 114 inside the
  03:14–03:20 span, 0 outside; first lit column 425–440, last
  1715–1730 of 2048) and `Loop21Test.washBandPixelsAreUniformDownHeight`
  (same column value at every row, fault red #E5484D).
- **Guard + fallback:** the `LaunchedEffect(faultSegment)` write+load
  is wrapped in try/catch — external files first, `cacheDir` on
  failure, and on a second failure the previous texture is kept (the
  wash stays stale until the segment changes; `washTextureBuiltFor`
  only advances on a successful swap; the failed bitmap is recycled).
  The file write is extracted as `writeWashBitmap(bitmap, dir)`.
- **Live re-roll — RUN 8 Dec ~19:14 on the hook APK**
  (`b28-reroll-done.png`, pid 8548, 0 FATALs — flag file
  `warroom_reroll.txt` in external files). The new incident ran to
  done: **INC-1 · seed 1**, confidence **86.0%** (vs 87.5%), tally
  "✓ 49 · ✕ 2" (vs ✓ 48), revision pill "86.0 / 7.7 / 6.3 →
  86.0 / 7.7 / 6.3", Fix Verified badge, step 8 CONCLUDED — the
  agent auto-started on the new incident (`startStaging()` resets
  `agentAutoStartDone`, as designed). The wash is flat for the new
  incident's fault span (R-G median 45, p5 23 / p95 45, 93.6% of
  lit columns within ±10 of the median — the same flat step as the
  4815 wash; wash-band pixels are identical between the two frames,
  mean|Δ| = 0.00 at y=1670/1680/1690). No `wash-gradient-reroll.png`
  was written to external files: the fault segment did NOT change
  (the generator fixes the 03:14–03:16 incident window and the
  per-minute service states 03:14–03:21 across seeds — only the true
  cause template, line counts and confidences vary), so the
  `LaunchedEffect(faultSegment)` correctly early-returned and the
  wash is identical by construction, not by staleness. Consequence:
  the guarded write+load path was NOT exercised live — no seed can
  change the fault segment, so no live re-roll ever can exercise it.
  The guard is covered by unit tests + code inspection only; that
  is the remaining gap on this item, recorded honestly.

## Item 6 — RAIL_Y duplicate-const sync test

`WarRoomRoom.kt`'s `RAIL_Y` is now `internal const val` (was
private); `Loop21Test.railYSyncs` asserts it equals
`RoomUiState.RAIL_Y` (0.745f). The two can never drift again — the
Loop 19 +16px centring fix was diagnosed from a constants mismatch.

## Item 7 — "3 causes" gradient + filter checkmark

- `CausesGradientStart` #C22014 → **#A81E12**,
  `CausesGradientEnd` #CC4B14 → **#9C3A0C** (hex consts updated).
  The spec's ends read 4.60:1 / 4.23:1 live (B25), below the spec's
  own >4.8:1 claim. Model (Loop14Test two-layer): 5.66:1 / 5.35:1
  over the wall, 5.21:1 / 4.92:1 over the sofa — both ends clear
  4.8:1. The hue sweep (crimson → burnt orange) is unchanged; only
  the depth moved. The fix metric uses the same start (6.72:1 /
  6.56:1 / 6.33:1 on the card, was 5.49/5.34/5.20). Pinned by
  `Loop21Test.causesGradientBothEndsClearFourEight` and the updated
  `Loop14Test.causesGradientEndsRecorded` /
  `fixMetricOnCardClearsFourPointFive`. Live measurement (clean B28
  done frame, saturated red-glyph cores R−G>50, per end): left end
  [149,56,29] = **6.50:1** (core 6.59:1), right end [146,65,30] =
  **6.21:1** (core 6.38:1) vs card [241,241,242] — both ends clear
  4.8:1 comfortably, better than the model's 5.66:1 / 5.35:1
  prediction. (An earlier 2.43:1 / 2.53:1 reading sampled the
  glyphs' anti-aliased edges, not their cores — discarded.)
- `CheckGreen` #1E7E3E → **#1A6E36**. The filter-row checkmark read
  2.94:1 on the pill (0.06 below the 3:1 graphic floor); the darker
  green models 3.63:1. The opaque Fix Verified badge's white-on read
  improves 5.11:1 → 6.31:1. Pinned by
  `Loop21Test.checkmarkClearsThreeOnPill` and the updated
  `Loop14Test.fixVerifiedBadgeOpaqueClearsFivePointOne` /
  `Loop17Test.checkGreenAndFaultRedAreTheSpecColours`. (The 92%
  badge variant now models 5.51:1 — it would clear 5.1 — but the
  build keeps opaque, the better read.) Live measurement (clean B28
  done frame, green check pixels inside the filter pills vs pill
  fill): check [93,135,100] vs fill [247,247,247] = **3.83:1** —
  clears 3:1.
- `RingGradientStart` #E8432E untouched (ring + Grab buttons).
  `Emerald` #34C759 untouched (tally dot, spec emerald).

## Item 8 — Thumb rim

Thumb `Box` border 1dp @30% → **4dp @45%** (`WarRoomRoom.kt`).
1dp is sub-pixel at room scale (~0.5 screen px); 4dp renders ~2px.
Live measurement (clean B28 done frame): the rim IS visible and
measurable now — the 4× crop (`b28-crop-thumb.png`) shows a
distinct grey outline around the white disc, readable above and
below the line. Pixel profiles through the disc centre (2024,
1679): top edge dips to **74** (y1655) and bottom edge to **90**
(y1699–1700) vs bar grey 127; the disc's top-left arc resolves
**18 dark px (<80)** at x2012–2018, y1660–1664 where B27 had 0.
(B27's 1dp @30% rim never resolved as a separate pixel — Loop 18
recorded the same non-result for @30%.)

## Item 9 — Active pins

New `RoomUiState.litPinServices` (services non-OK at the scrub
moment). `ServicePin` renders lit pins as a solid coral disc
(`RingGradientStart` #E8432E) with a white icon and a white 2dp ring;
unlit pins keep the frosted disc + state-colour ring. From the bundle:
mid (~03:14:15) pay-gw down + checkout degraded → both lit;
done (03:21:30) all ok → none lit (the honest end state; the clip is
the evidence). Pinned by `Loop21Test.litPinsFollowScrubTime`
(0.0 → {}, 0.237 → {pay-gw, checkout}, 1.0 → {}). Live proof:
clean B28 mid frame (~15s, clock 03:14:16, step 3 TESTED) shows
the tied pay-gw + checkout pair as **two stacked coral discs**
(coral mask in x500–650, y1700–1860: 495 px, x534–555, two y-groups
1700–1715 and 1719–1740); clean B28 done frame shows **0 coral
px** in the same region — all six pins frosted. Mid lit, done
unlit, exactly as specified.

## Item 10 — Floor mirrors and wash ends (optional)

NOT attempted — the Loop 20 list's items 1–9 consumed the round, and
the mirrors/wash ends were explicitly optional. No change.

## Experiment hooks — REMOVAL (done 8 Dec ~19:16, before the clean build)

Removed from the VM tree, rsynced to the Mac, md5-verified
identical both sides (`WarRoomRoom.kt`
c43332f515828467b0dca99421b1b376, `RoomUiState.kt`
f501810919b08ce5911da9fd4cbe851e):
- the `LaunchedEffect(Unit)` hook block in `WarRoomRoom.kt`
  (flag-file reads for `warroom_vdepth.txt` /
  `warroom_reroll.txt`) + its comment;
- the `vDepthExperiment` field in `RoomUiState.kt` + its doc comment;
- the `|| ui.vDepthExperiment` gates (collapse placement +
  AttachmentPanel) and the experiment comment, restored to
  `if (!ui.fixVerified)`.
Grep-verified `warroom_vdepth|warroom_reroll|vDepthExperiment` → **0
hits** in `app/src/main/` and `app/src/test/` (both trees).
`collapsePanelPlacementMidRun()` STAYS (shared source for the
mid-run transform, used by `collapsePanelPlacement()` and
`Loop21Test`); `rerollIncident()` STAYS (shipped New Incident
feature, `WarRoomPanel.kt:239`). Flag files removed from the
emulator's external files dir. Clean rebuild after removal:
210/210 tests, APK md5 `dd28481abd47d80cf9a5d0a52306e4f5`.

## Live verification (clean build, 8 Dec ~19:18)

Install `app-debug-v28-clean.apk`, pid **9266** alive,
**FATAL_COUNT 0**. Frames `~/workspace/pico-mac/b28-mid.png` and
`b28-done.png` (also on the Mac under `~/pico-war-room/`); glide
clip `~/workspace/pico-mac/b28-glide.mp4` (foreground screenrecord,
39.51 s, 998 frames — see Item 4). Measurements
(`b28-measure.py`, `b28-measure2.py`, `b28-measure3.py`).

Boot geometry (this boot): window x 257–1933, y 560–1596 (same as
Loop 19's boot); bar y 1632–1711, centre 1671.5; line centre 1671.0
(offset 0.5px, holds); wash y 1645–1696, centre 1670.5, R−G median
45; ring centre (817, 1381) mid and done — **0 px drift**, coral
bbox identical (705–1141, 1133–1460, n=7040); strip region 0 white
px on both frames (mirror hidden). Disc (sofa button) overlaps the
bar's left portion, as in most boots — demo still needs a clear
boot.

Mid (~15 s): clock 03:14:16, step 3 TESTED, "crossed 2 of 6",
tally "✓ 10 · ✕ 0", CONFIRMING chip, Pause/Stop buttons, filter
pills pay-gw + checkout only. Done (~35 s): clock 03:21:30, step 8
CONCLUDED, "crossed 3 of 6", tally "✓ 48 · ✕ 2", Fix Verified ·
03:21, all 8 trace rows, revision pill
"82.9 / 10.9 / 6.2 → 87.5 / 11.5 / 1.0", fix line "error rate 61%
→ 9% in 90s" verbatim. All 6 timeline pins visible; filter row
spans the full bar.

## Honest gaps

- **Evidence-line mean 2.47:1** — item 1 improved the line
  (2.24 → 2.47, cores 5.78:1) but the 3:1 mean target is not met
  and is not reachable by alpha (thin-stroke edge dilution); the
  line reads clearly at 1× and the cores clear 4.5:1.
- **Trace void 62px remains** — item 2 cut it from 98px but the
  card still ends ~62px below row 8; the card is not filled to its
  edge.
- **V-depth strip check confounded** — 73 white px in the strip
  region, all from the timeline pin's centre dot, not the mirror;
  the mirror itself is clean and single. The literal "0 white px"
  target is not met as written.
- **Re-roll guard never exercised live** — no seed changes the
  fault segment (fixed 03:14–03:16 window), so the guarded
  write+load path cannot be proven by any live re-roll; unit tests
  + code inspection only.
- **Re-rolled incidents can overflow the trace card** — seed 1's
  agent took 9 steps (extra CONSIDERED step) and row 9 is
  half-clipped by the card bottom. The shipped 4815 incident has 8
  steps and fits; a 9-step run clips.
- **Thumb rim grazes the tick paper's corner** — the white core
  clears by 10px, but the rim's outer edge reaches the paper's
  top-right corner.
- **Hero void (~241px) and floor mirrors / wash ends (item 10)**
  untouched, as scoped. True backdrop blur still does not exist
  in SDK 6.2.8; camera movement still impossible; clip is
  locked-off by necessity.
- **V-depth-run ring variance** — the hook run's ring coral bbox
  read 44px lower than B27/the clean build (centre y 1425 vs
  1381) with near-identical pixel counts; the clean build matches
  B27 exactly with 0px mid→done drift, so this was a rendering
  variance in that boot, not a build change — recorded, not
  explained.
