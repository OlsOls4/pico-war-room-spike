# Loop 14 implementation note — Build 22 (light frosted glass)

**Date:** 30 Nov 2026. **Baseline:** Build 21 (159/159 tests, md5
`1eae64cef9b0bc2c15ef88662165ea49`). **Result:** Build 22 clean,
**172/172 tests, 0 failures**, APK md5
`d6c2647a6aa0de8b416b839435b486cb`, 13,584,079 bytes, at
`council-loops/loop-13/war-room-build22-clean-debug.apk` (Mac:
`~/pico-war-room/app-debug-v22-clean.apk`). VM ↔ Mac `app/src`
byte-identical (rsync `--checksum` dry-run: nothing to transfer).
**Loop 14 re-score has NOT run** — pending; no Loop 14 score exists
or is claimed here.

## The superseding brief

Olly rejected both light tone variants 30 Nov 20:28 and ordered HIS
concept; 20:34 he sent the LIGHT frosted-glass version ("More like
this", `~/workspace/user/files/14547_4_jgus.jpg`), which SUPERSEDED
the dark-glass brief. The dark palette was never built. The light
target: light translucent frosted-glass panels (room visible
through), WHITE text throughout, hero header "FIX SELECTED" (done) /
"TOP CAUSE" (mid), ring "87.5%" + "Confidence" inside, trace header
"Agent" + "• LIVE" pill, Reset = glass pill / New Incident = WHITE
SOLID pill, green "✓ Fix Verified" pill (corrected to 03:21 — the
reference's 02:21 is its error), bottom glass pill timeline bar with
hanging chips INCLUDING a red "Fault" chip, full 5-icon left rail.
Reference errors corrected, never copied: 02:21 → 03:21; 6 trace
steps → the real 8; "do" → db.

## What changed

- **WarColors.kt (rewritten):** light palette. Slab #5A5A5A @82%,
  inner cards #6B6B6B @62%, pill bar #C8C8C8 @65% (light), rail
  #6B6B6B @60%, chips/mirrors #767676 @55%. White text, MutedLight
  #E8E8E8, Coral #FF6B4A, AmberLight #F5A623, GreenBright #4CD964,
  FixGreen #1E7A3C (pill background under white text, 5.4:1),
  PurpleDot #8A8AFF, SignalRed #D93A1E. Two greens: GreenBright for
  green TEXT/icons on glass; FixGreen as pill BACKGROUND (white on
  #4CD964 would be 1.8:1). True backdrop blur does NOT exist in PICO
  SDK 6.2.8 — built glass is translucent tint + opacity only.
- **WarRoomPanel.kt (rewritten):** root Column, GlassLightSlab, top
  padding 80dp unchanged; Row { IconRail; content }. Header:
  headline 36sp + subtitle left; Reset (glass) / New Incident (white
  solid) + green pill right; divider. Body Row: hero card (weight
  0.47) + right column (0.53, histogram card over trace card). Ring
  gauge via Canvas (150dp, coral arc 315° + glow, "87.5%" +
  "Confidence"). Histogram: Row of Boxes from
  `RoomUiState.logLinesPer30s()` (computed from the bundle, never
  hardcoded); mini-scrubber is the PICO Slider with
  `sliderColors(progressColor=Coral, thumbColor=Coral,
  trackColor=white 35%)` — the first attempt used
  `activeTrackColor`/`inactiveTrackColor` and failed to compile; the
  SDK's signature is `trackColor`/`progressColor`. Trace card:
  one-line rows ("N. clock VERB — conclusion", 13sp, maxLines 1).
  The old 3-line trace section, the standalone AgentLiveStrip, the
  standalone Slider row, #2/#3 panel cards, FixPanel/VerifyPanel and
  the APPLY FIX button are all gone (same lists/drivers, never
  rendered twice). RejectedCard stays; RUN/PAUSE/RESUME/STOP stay.
  CollapseAccounting's stacked-bar form is replaced by the histogram
  card's dot tally (same numbers, no duplication). StagingView stays,
  restyled light.
- **WarRoomRoom.kt:** pill bar entity (plane 2.95×0.125m, corner
  radius = half height, #C8C8C8 @65% TRANSPARENT, centre
  (0, 0.726, −2.26) — BEHIND wash/line/underlay/ticks/pill).
  FAULT is a red chip (`faultChipPlacement()`, node-row, stem +
  1px white border, white "Fault"). Verdict-floor stems: 2dp
  hairlines, white 50%, on #1 (150dp), #2/#3 top-of-stack (150dp),
  verify (130dp), collapse (180dp) — first guesses, verified live
  (all four stems visible in the done frame). All room panels
  re-skinned light glass + white text; tick pills UNCHANGED (opaque
  light, ink text — the reference's own exception). RAIL_Y, wash and
  closing stack unmoved.
- **RoomUiState.kt:** `logLinesPer30s()` /
  `logLineErrorCountsPer30s()` (computed from `bundle.logLines`);
  `faultChipPlacement()`; pill-bar constants; `vDepthExperiment`
  removed with the hook (see below); doc nits fixed (pill starts at
  REST, −1; reset/re-roll land at axisEnd; `frontierLabelText()` doc
  corrected per garble-research §9 — the strip is the collapse
  mirror, not a stale frontier label).
- **AgentInvestigator.kt (clock stamp only, no policy change):**
  SENSE → axis start; PULLED → pulled line's own time; TESTED →
  flip time the test concerns; SCRUBBED → action.scrubTime;
  GRABBED → grabbed cause's linked-service flip; VERIFIED /
  CONCLUDED → axis end. New clock column:
  03:12:00, 03:13:58, 03:14:00, 03:14:00, 03:14:00, 03:14:00,
  03:21:30, 03:21:30.
- **5 new vector drawables** (`ic_home`, `ic_search`,
  `ic_activity`, `ic_bell`, `ic_settings`).

## FAULT — measured on the live light bar (the headline number)

- Live bar background (B22 frames, x300–500 median): RGB
  **(153, 153, 151), L=0.318**.
- **#9E1B0F on it: 2.81:1 — BELOW 3:1.** Bare red text on the built
  bar FAILS (the earlier "clears 3:1" baseline held only against the
  bare tint, 4.80:1, or over the bright sofa patch, 3.45:1). Signal
  red as bare text is worse (1.48:1 on the model bar). This is WHY
  Fault is a chip, not bare text.
- **White "Fault" text on the #D93A1E chip: 4.59:1 — clears 3:1.**
  Live chip: **447 strict-red px, bbox x1133–1169 y1754–1773, 68
  white text px inside** (8 px "Fault" glyphs).
- Chip-vs-stem offset (recorded, not hidden): the chip centre
  (x1151) sits **48 px right of its stem/anchor (x1103, the spec
  fault x)**. The node discs show the same rightward tendency
  (pay-gw stem x545 vs disc centre ~565), so this is the systematic
  AttachmentPanel anchor convention, not a FaultChip-specific defect.
  The chip is unambiguously at the fault point, directly under the
  red wash. No fix attempted in this loop.

## White-text contrast — live (B22 done frame)

- Slab background median (x400–600, y1400–1500): RGB (108, 108,
  107), L=0.150 → **white on it 5.26:1** (≥4.5:1 ✓). Model values:
  slab 7.79 (wood) / 6.45 (sofa); card 5.11; chip 4.65 (tightest);
  rail 5.10 — all ≥4.5.
- Amber on slab 3.84 (wood) / 3.18 (sofa) ✓; GreenBright 4.23 /
  3.50 ✓ (≥3:1).
- **Coral on slab 2.76 (wood) / 2.29 (sofa) — BELOW 3:1, recorded
  not claimed.** It is carried by hue contrast, as in the reference
  itself (its coral reads 1.20:1 on its own glass; its white headline
  only 2.35:1 — the build is held to the stricter rule and reads
  darker/more contrasty than the reference).
- Tally dots (reference mapping): kept = hollow white, duplicate =
  green, stale = amber/orange, unrelated = purple/blue.

## V-depth experiment — CONFIRMED (minification at −3.0)

- Isolation build (V-depth APK md5
  `e065f7a5c8ee8734aff49d9f92d848a1`, 171/171 tests): flag file
  `warroom_vdepth.txt` in the app's external files dir, collapse
  mirror kept visible in the done state at its mid-run transform
  (0, 0.40, −2.2). Done frame `b22v-done.png` (md5
  `3a1c456c9fd5f482bb10349159828237`).
- **Result: clean and single.** The mirror renders as ONE glass chip
  ("✓ 64 ● 119 ● 9 ● 8", white/green/amber/purple icons, white
  numbers) at the bottom centre; the old strip region (x1053–1136,
  y1703–1719) measures **0 white px**. The doubling tracks DEPTH,
  not the verify transition: texture minification of 1–2 px strokes
  at z −3.0.
- **Fix applied:** verified branch of `collapsePanelPlacement()` →
  **(0f, 0.30f, −2.2f, 1f)**; no text panel sits at z −3.0 anymore.
  **Hide-on-verify stays** — the shipped build still hides the
  mirror once verified (the accounting stays legible on the control
  panel); the placement fix is defensive correctness. Pinned by the
  new Loop14Test (`collapsePlacementVerifiedBranchIsAtMinusTwoPointTwo`)
  and by updating the old −3.0 pin in RoomUiStateTest
  (`verifiedFrameIsCentrePanelPlusDimmedTopMirror` — the value the
  fix deliberately changes, not a weakened assertion).
- **All V-depth hook code REMOVED, grep-verified** (flag read in
  WarRoomRoom, `vDepthExperiment` field, both `|| ui.vDepthExperiment`
  gates, the placement conditional, the stale doc block). The clean
  build has no flag path.

## Clock coherence — and the 20 s gap (recorded, not hidden)

- New clock column verified live in all 8 trace rows (mid + done
  frames) and by `traceClocksAreNonDecreasing`.
- **Row 3 clock/evidence gap:** row 3 is stamped 03:14:00 (the flip
  time the test concerns — db never flips, so the first flip) while
  its evidence line still carries the exact check time 03:14:20
  ("db ok at 03:14:20"). The clock says when the fault started; the
  evidence says when the check ran. The brief's literal
  "action.scrubTime where the action has one" would have stamped row
  3 at 03:14:20, which DECREASES to row 4's 03:14:00 and fails the
  brief's own non-decreasing test — the flip-time reading was adopted
  to satisfy both. The 20 s gap is a display tension to revisit, not
  a data error.

## Tick re-measure

- Left tick mark **x243** vs left tick label centre **x250** —
  **Δ7 px** (mark essentially under the label). The old B21 gap
  (241.5 vs 220, 21 px) is gone with the bar; **the tickMarkX formula
  is untouched** — no compensation error for the bar. Right mark
  ~1997 vs label centre 1984 (Δ13). Both tick pills (opaque light,
  ink text) are legible and in-frame; at rest the clock pill sits at
  the right end next to the tick end label — two "03:21:30" pills,
  separate, both legible (pill = playhead at rest, tick = axis end).

## Rail mapping deviation (flag to parent)

- The rail shows all 5 pictured icons; only the **pulse is live**
  (agent-status coral dot while running; tap toggles pause/resume).
  Home = highlighted current-view marker (white disc, ink icon; no
  destination). Search, bell, settings = **unmapped chrome (THREE,
  not two)**. The brief's "two" assumed two of the five would carry
  the header actions, but no pictured icon means "new incident" or
  "reset", so putting +/↻ on home/settings would invent a misleading
  destination; +/↻ live in the header buttons instead.

## Live verification (clean Build 22, fresh cold boot 21:06)

- Mid frame `b22-mid.png` (~15 s, md5
  `ab1ed27fd204f4277d0368569be36685`): TOP CAUSE, "L055 excluded",
  GRAB/REJECT, PAUSE/STOP, 3 trace rows so far (rest honestly empty),
  clock 03:14:15, "crossed 2 of 6", struck-through star witness,
  collapse mirror visible mid-run (single, clean). Histogram counter
  reads **19 runs** here.
- Done frame `b22-done.png` (~35 s, md5
  `4dff0eda43dd22174fe1cb7dfe951fbe`; done2 identical): FIX
  SELECTED, "✓ Fix Verified · 03:21" green pill, all 8 trace rows,
  hero card content ends ~y1330 — fully above the slab bottom edge
  (~y1565); collapse mirror hidden, strip **0** white px.
- Fresh-boot re-check `b22f-done.png` (md5
  `abdb221de4c18eb41ff9f10754b5f450`, `b22f-mid.png` md5
  `dd2401e6d050d5c66ab4f7869ba8e291`): identical geometry.
- **Line y1685** (spec target), bright run x153–2092 (1929 px,
  full-width). **Pill bar y1632–1711, x153–2046** (spec 1635–1725;
  line inside). **Wash seamless** (steps>10 = 0 on all rows,
  max|d| ≤1). **Strip 0.**
- **Histogram:** 19 bars visible, bars 4–5 red (83 red columns in
  the done frame; 90 in mid). The sampler's run counter reads 17 in
  the done frame — it merges two adjacent short bars; the mid frame
  reads 19 and the visual count is 19. Counter artefact, not a
  missing bar.
- **App alive at 35 s, 0 FATALs** (pid 21884 first boot, 3374 fresh
  boot).
- **Glide clip** `b22-glide.mp4` (foreground screenrecord, started
  ~9 s after launch per the trim discipline): 24.49 s, 582 frames,
  2160×2158 h264, md5 `3f836dbd22a2d7140466da229bc81cf4`. Opens
  mid-run (2 trace rows, PAUSE/STOP visible — not the pre-agent
  state), ends in the done state (8 rows + green pill in the last
  frame). Frames in `~/workspace/pico-mac/b22-clip-frames/`.

## Recording-boot check — FAILED, twice (honest gap)

- **Disc bottom y1740 vs bar top y1632 → clearance −108 px in BOTH
  B22 boots.** The first "fresh" start silently reused the
  emulator running since 18:01 (qemu pid 82854, up 2:22); `adb emu
  kill` + cold boot at 21:06 (uptime 0 min) reproduced the SAME disc
  geometry byte-for-byte (Fault chip, bar bg, disc bottom all
  identical). The disc geometry is effectively deterministic for
  this AVD — the B19 clear boot from an earlier loop has not
  recurred. The disc sits on the bar's upper centre; it does NOT
  occlude the line, wash, Fault chip, nodes or ticks (all fully
  visible), but the bar is not clear of the disc, so the demo video
  still needs a boot where timeline + disc + bar are all clear —
  that may need a different AVD/room spawn, not another reboot of
  this one. One retry was done, per the brief; no further reboots
  attempted.

## Gaps / nits carried forward (not fixed here)

- Panel chain row shows **3 of 6 service chips + "•••"**
  (pay-gw, checkout, inventory; auth/db/shipping appear only as room
  discs). Overflow truncation, not a content error.
- "RUN INVESTIGATION" button shows in the done trace card (controls
  stay per the brief; reads oddly once done).
- Fault chip centre +48 px vs its stem (see above) — systematic
  anchor convention, recorded.
- Histogram run counter merges adjacent short bars (17 vs 19) —
  sampler artefact; visual count is 19.
- The mid-frame histogram clock reads 03:21:30 (rest cursor) until
  the agent's first scrub — the Loop 13 fresh-state finding, unchanged.
- Loop 14 re-score NOT run (pending).

## Build issues found and fixed

- `SliderDefaults.sliderColors(activeTrackColor=…)` does not exist
  in this SDK — the signature is `trackColor`/`progressColor`/
  `thumbColor` (+ `progressHighColor`, `thumbHighColor`,
  `segmentDotColor`).
- Test hex consts are `GlassLightSlabHex` etc. (rail shares the card
  tint `#6B6B6B`); the `#` prefix must be stripped before
  `toInt(16)`.
- First clean-build attempt: 172 tests, 1 failed — the old −3.0 pin
  in RoomUiStateTest (updated, see V-depth).

## Files

- Note: `council-loops/loop-13/LOOP-14-IMPLEMENTATION-NOTE.md` (this file)
- APK: `council-loops/loop-13/war-room-build22-clean-debug.apk`
- Sampler: `~/workspace/pico-mac/b22-sample.py` (adapted from b21)
- Frames/clip: `~/workspace/pico-mac/b22-{mid,done,f-mid,f-done}.png`,
  `b22v-done.png` (V-depth), `b22-glide.mp4`
