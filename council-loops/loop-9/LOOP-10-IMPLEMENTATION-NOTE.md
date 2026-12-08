# Loop 10 implementation note — Build 18: Apple Hairline timeline + fix round

Build 18 implements Concept 3 (Hairline) with Olly's modification (30 Nov 13:46:
line slightly thicker than the concept's 2 px, and WHITE for visibility), folds in
the Loop 9 fixes, and — in a fix round the same afternoon — repairs the two
defects the first Build 18 live verification found (closing stack, node labels).

## The line (Olly's modification, decided + verified live)

- **White opaque box, 0.007 m thick (~7 px at z −2.2)**, at z −2.22, with a **dark
  underlay box (0.011 m, ink at 45% opacity, z −2.23)** as the subtle dark edge,
  so it reads on the light sofa as well as dark wood.
- **Live-measured contrast (fix round, 30 Nov 14:24):** line core vs background
  delta **+86 to +125 at x=200–1800** in both frames (dark wood x1800: +119;
  sofa/wood x200–1600: +86–103). At x=2000 the delta is −22 — the line there
  crosses the bright right-tick label, not bare background. Build 18's first
  measurement agreed (+84–136 at 8 positions). The line renders at y1685–1690
  (6 px core).

## What changed (Build 18, Hairline)

- **No bar.** The 32-slot segment pool is repurposed as a **wash pool**: one
  shared thin box mesh (2.9 × 0.08 × 0.02 m), one TRANSPARENT red material +
  entity per slot, per-slot opacity from `washOpacityAt()` (0 outside the fault
  span, raised-cosine ramp at each end — feathered, no hard edges — peak 0.45).
  Wash centre y 0.725, z −2.25 (behind the line and underlay). Line/underlay/
  wash are static; only wash opacities change on a re-roll.
- **Pill IS the playhead:** new opaque `PillPanel` (solid paper `#F4EFE6`, NOT
  translucent glass — the 80% GlassPanel would ghost the line through),
  centred on the line at `playheadX()`, z −2.2 (in front of the line, so it
  occludes it). New `playheadChipX(text)` — the chip tethers to the pill's
  edge (pill half-width 0.045 m + 0.008 m gap + chip half-width), toward the
  ribbon centre (side flips at the midpoint).
- **FAULT:** 18sp bold SignalRed below the line (was 24sp white on the red
  face). Glyph centre 0.054 m below the line; glyph top clears the wash bottom
  edge by ~9 px.
- **Rule / handle / zone divider DELETED** (entities, materials, meshes, update
  code, getters). The rest-rule-hang defect vanishes by construction.
- **Nodes:** stems 4 dp → 2 dp (the concept's 1 px hairlines); content shrunk
  (name 20→18sp, state 14→12sp, padding 6→4 dp); discs hang from the hairline.
  Hollow nodes hang at the standard stem height with NO stem drawn.
- **Closing stack:** #2/#3 stack vertically at (1.15, 0.20, −2.6, 0.80) and
  (1.15, 0.02, −2.6, 0.80). Same 0.75 dim, matched fonts, no summary.
- **Re-target glide:** `smoothScrubTo()` takes a `durationMs`; the agent's
  `BeginVerify` glides to 03:17:00 over 2000 ms with cursor "APPLYING FIX" set
  first, so `beginVerify()`'s internal `scrubTo` is a no-op. Manual VERIFY taps
  keep the jump (user-initiated).
- **Harness recalibration:** vertical refit from four live B17 anchors at
  z −2.2 (H=1170.0, S=30.92 px/deg; residuals +1.6, −7.1, +15.1, −9.7 px, max
  15 px — the render is NOT a pinhole). Horizontal stays 29.94 px/deg, centre
  1090.
- **Word-count bug fixed:** `roomVisibleWords()` added the 4 collapse numbers
  unconditionally, but the collapse mirror is hidden once verified (Loop 8) —
  verified count is 45, not 49 (exactly the Loop 9 judges' hand count).

## Fix round (30 Nov ~14:15–14:35, same build)

Two defects from the first Build 18 live verification:

1. **Closing stack #2/#3 NOT fixed.** The 2-line change did not fix it: the
   cards rendered ~28 px tall with ~5 px glyphs and the tally sliced at the
   card's bottom edge. Root cause (measured live): the rendered size is set by
   the composable, not the placement scale — `CauseMirror` (4 lines: title +
   share + bar + tally) renders ~28 px at the closing stack's depth, while the
   2-line `CauseMirrorDimmed` (the closing #1) renders ~50 px and legible.
   **Fix:** the closing #2/#3 now use `CauseMirrorDimmed` (title + share only)
   once verified; the mid frames keep `CauseMirror` (tally + bar visible while
   the incident runs). The harness now models CauseMirrorDimmed panels at the
   measured 0.12 m height (the old 0.10×scale underestimated the dimmed card
   — an unsafe direction; 0.12 m overestimates the real ~50 px card, which is
   conservative for overlap).
2. **Node state lines STILL SLICED.** The Build 18 shrink (18sp/12sp, 4 dp
   padding) left the second line cut at the disc's bottom edge (disc ~40 px,
   content ~46 dp). **Fix:** the state word is dropped from the room discs
   (icon + name only). The state is still carried by icon + colour in the room
   and by icon + word in the control panel's chain row — nothing is lost.
   (The judges' Loop 9 fix options were "node chips +8–10 px or drop second
   lines"; dropping is the robust one.)
- **Word count after the fix round:** rest/mid **31**, CONFIRMING **30**,
  verified **35** (was 37/36/45). The tally is counted only while displayed
  (not verified); the node state words are gone. Every counted word is legible.

## Live verification (fix round, 30 Nov ~14:24–14:33)

Fresh run on the Mac (emulator-5554), APK md5
`85e18cfa1127c62e6c84cd2b5fb3ab3d`, 13,157,560 bytes. App alive (pid 16279,
then 20181 on the re-record), **0 FATALs**. Agent ran to completion in both
runs (FIX VERIFIED 03:21, C1 GRABBED — FIX SELECTED 87.5%, RESET visible,
closing frame).

- **Mid frame 03:14:18** (`b18f1-mid.png`, md5 35f12602…): C1 87.5%
  ✓12 · ✕0, GRAB+REJECT visible, AgentLiveStrip steps 2–3, "CONFIRMING" chip
  tethered to the pill on the line (red run x641–711), all six node names
  legible (pay-gw, checkout, inventory, auth, db, shipping — single line, no
  slicing), FAULT label, both ticks in-frame.
- **Done frame 03:21:30** (`b18f1-done.png`, md5 d4269127…): C1
  "✓48 · ✕2" + evidence line fully visible, right tick "03:21:30" fully
  legible clear of the pill, closing stack #2/#3 as 2-line cards (title +
  share, ~45–55 px tall, ~10–12 px glyphs, no tally, no slicing),
  AgentLiveStrip steps 7–8, strip 0 white px, red below the ribbon 0.
- **Disc:** grey 1538/2754 in its bbox (still present, above the wash); **grey
  at the disc x-range strictly inside the wash band (y1659–1730): 0 in both
  frames.** Disc fully clear of the wash.
- **Line:** delta +86–125 at x200–1800 (above). **FAULT:** 112 red px in both
  frames (x1050–1180, y1720–1760), small red capitals below the line.
- **Rest rule GONE:** 0 px dark vertical run in y1700–1780 at x2040–2090
  (the rest pill x). The rule/handle entities are deleted, so this is by
  construction, confirmed live.
- **Glide clip** (`b18f1-glide.mp4`, md5 `8440a81c0141b3bdca6fb8260ea210fe`,
  h264 2160×2158, 39.35 s, 20,910,084 bytes): opens **inside the incident**
  (frame 1 bright fraction 0.423 in the control-panel area — the app running,
  no STAGE SPIKE panel). Pill detected in 157/157 frames at 4 fps. **Re-target
  is a smooth ramp, NO teleport:** clip t=18.0–22.75 s, pill 973→2061, steps
  45–80 px per 0.25 s frame, then holds at 2061 (rest). Largest single-frame
  jump anywhere is 167 px at t=7.5 s, mid-way through the fast TestRival glide
  (a continuous ramp — the frames either side show intermediate positions).
  The Build 18 clip's +88 px step at t=10.0 was a detector artefact, not a
  jump: the pill's left edge was 520 vs 526 (unmoved) — the bright run widened
  because the paper frontier chip appeared beside it when the red CONFIRMING
  chip cleared on grab.

## Tests

`./gradlew clean testDebugUnitTest assembleDebug` on the Mac
(GRADLE_OPTS="-Xmx4g"): **BUILD SUCCESSFUL, 147/147 tests, 0 failures,
0 errors, 0 skipped.** VM ↔ Mac `app/src` byte-identical (73 files).
APK at `council-loops/loop-9/war-room-build18-fix-debug.apk` (md5
`85e18cfa1127c62e6c84cd2b5fb3ab3d`, 13,157,560 bytes; the first Build 18 APK
was `83d0d666007a8af094c15723458af2e2`, same byte size, different md5).
Glide clip at `council-loops/loop-9/b18f1-glide.mp4`.

## Honest gaps

- **Wash slot seams:** faint vertical seams in the wash at 4× (the 32-slot
  opacity steps). Subtle at 1×, visible at 4×. Not fixed — the wash is one
  shared mesh per slot, so the steps are structural.
- **Closing title "#" tight to the left edge:** the "#" sits ~6 px inside the
  bright core (the true margin is ~12 dp once the dimmed card edge is counted)
  — legible, not clipped, but tight-looking against the wood. Present in
  Build 18's #1 too (CauseMirrorDimmed unchanged); the fix round extends the
  same composable to #2/#3.
- **Mid-frame #2/#3 mirrors** (CauseMirror, not verified) still show the tally
  in small text — unchanged from Build 18. The Loop 9 mid-mirror fix (dropping
  the summary) holds; the mid tally was not re-sized.
- **Harness absolute pill-x is ~71 px off at mid-scrub** (model ~524 vs live
  ~595 at 03:14:17; line ends also render narrower than the model, ~150/2010
  vs 98/2082). The horizontal calibration needs re-checking against live line
  ends. The pill/chip tether is relative and verified working; only the
  harness's absolute x predictions are suspect.
- **Harness 0.12 m closing-mirror model overestimates** the real ~50 px card
  (~83 px modelled) — conservative for overlap, but the model is not the
  render. The #1 mirror's exact height was never precisely measured (the
  "~90 px" in the Build 18 notes was an overestimate from an unmeasured top).
- **Process note:** the first glide-clip pull was corrupt (the background
  screenrecord was killed when the capture script exited, before the moov atom
  was written). Re-recorded in the foreground — record screen captures in the
  foreground so they complete before pulling.
- **Build problems hit and fixed:** rsync `-e` with `~/.ssh/mac_pico` expanded
  to /root (use the absolute key path); one `./gradlew --stop` + GRADLE_OPTS
  OOM was already handled in the Build 18 round (not re-hit — the clean build
  ran first time here).
- AGENTIC-WORKFLOW.md is still at Build 17 / Loop 9 — update it when Loop 10
  lands (the re-score is the parent's next step, not this build's).
