# Loop 8 implementation note — Build 16 (CLEAN BUILD, done-frame VERIFIED)

> **Status 30 Nov ~12:36: Build 16 CLEAN, built + verified on the Mac.
> Final APK md5 `f5b2b753edb4d88d90199eeea1748003`, 13,256,821 bytes,
> 146 tests, 0 failures, 0 skipped. Done-frame live verification:
> strip white 0 (was 1151), no red square below the ribbon, rest
> handle in-frame (x2049–2095), right tick present, app alive at
> 35 s. The disc remains visible (grey 1505) — proven emulator
> artefact; the cover was removed after two failed placements.
> The debug-hide hook is GONE. Still open: the parent's full
> rest+mid live verification + Loop 8 re-score.**

## What changed (VM copy, `spike-build/war-room/`)

All six Loop 7 fixes are implemented in code. Frozen files untouched;
root top padding still dp(80f).

### 1. Cover re-placed on the measured disc bbox — LIVE-CALIBRATED, NOT verified
- `RoomUiState.kt`: `DISC_COVER_X 0.024 → −0.008`, `DISC_COVER_Y 0.967 → 1.039`,
  `DISC_COVER_W 0.055 → 0.060`, `DISC_COVER_H 0.05 → 0.055`,
  `DISC_COVER_RIBBON_X 0.031 → −0.010`. Z stays −1.7.
- Derivation: the Loop 7 cover landed live at (1130, 1687), 73 px low /
  28 px right of the disc centre (1102, 1614). Shift by the measured
  live error at the local live scales (≈855 px/m horiz, ≈960 px/m
  vert at z −1.7) → (−0.008, 1.039). Model-inversion and the
  local-linear shift agree (−0.006…−0.009, 1.035…1.043); the midpoint
  is used. Enlarged because the Loop 7 box (47×48 px) was SMALLER
  than the disc (49×50 px) and could never drive the grey count to
  zero; 0.060 m renders ≈51 px wide and stays ≈2 px clear of FAULT
  (left edge ≈1130). Colour stays red on 4815 (−0.010 is inside the
  red band, x −0.84…+0.99).
- **NOT VERIFIED LIVE.** The required check (pixel-sample the disc
  bbox grey 138–152, must drop to ~0 from 1508) has not run. If the
  first live check still misses, correct from the measured residual
  and re-verify; after two failed attempts, REMOVE the cover (do not
  leave a floating red block).

### 2. C1 card vertical budget — restored in code, NOT verified live
- `WarRoomPanel.kt`: GRAB + REJECT now side by side in one Row
  (saves a full button height — the stacked pair pushed REJECT below
  the 720 dp fold). Both buttons are content-width, so the row is a
  compact left-aligned action group.
- Tightened gaps (all in dp): divider 12→8/8; CollapseAccounting top
  12→8, icon row 8→6; statusText top 8→4; clock row top 12→8;
  ChainRow top 6→4; slider 4/4→2/2; AgentLiveStrip top 8→6, row
  gaps 2→1 (strip content unchanged: header + 2 rows); WarButton
  vertical padding 12→10; cause-cards column top 12→8.
- Shorter card: cardPadding(1) 16→14; title 24→22 sp; share 28→26 sp
  and its bottom padding 6→4; share-bar height(1) 12→10; for/against
  bar top 4→2; tally top 4→2; evidence padding 2/2→1/1; pinned row
  top 4→2; "GRABBED" header bottom 4→2.
- Estimated recovery ≈110 dp (side-by-side ≈52 + gaps ≈40 +
  card ≈14 + button padding), against the ≈80 dp needed for REJECT
  (mid) and ≈31–52 dp for the done-frame evidence line. **Must be
  confirmed from the live rest + mid frames** (parent's verification).

### 3. Rest handle short of the "03:21:30" tick
- `RoomUiState.kt`: `TICK_INSET_X 0.12 → 0.22 m`. Measured live
  (B14-done): the right tick is ≈70 px wide, centred ≈2062, while
  the rest handle spans 2049–2095 — the tick must move left ≈58 px
  to clear it. 0.22 m (not 0.20 m) because the harness model
  compresses the handle/tick gap by ~17 px at the right end: 0.20 m
  clears live by ≈13 px but the model still shows a 2.8 px overlap,
  so the harness could never pass it; 0.22 m clears live by ≈30 px
  and in the model by ≈9 px. Same inset clears the left tick from
  the handle at scrub start.
- Harness (`TimelineTest.kt`): tick widths are now MEASURED live
  (left 0.06 m, right 0.09 m) instead of conservative (0.09/0.13 m —
  the old 0.13 m overstated the right tick by 44% and made the check
  unpassable), and `assertTimelineProjectsCleanly` now asserts
  handle-vs-tick non-overlap at every scrub position.

### 4. Pill docked to the rule, label docked to the handle
- `RoomUiState.kt`: new `CLOCK_PILL_OFFSET = 0.12 m` and
  `clockPillX()` getter. **CORRECTED during the Build 16 run
  (30 Nov ~11:15): first value 0.08 m FAILED the harness —
  at central scrub the pill overlapped the checkout disc,
  because the TIED checkout disc hangs to y 0.658, BELOW the
  pill's top edge (0.67); the "pill sits below the discs, no
  disc clearance needed" claim was wrong for tied discs.
  0.12 m is the smallest offset clearing the widest disc
  centred on the rule (checkout half 0.063 + pill half 0.045
  = 0.108 m).** The pill rides 0.12 m from the rule
  (was 0.28 m): measured live the pill is ≈65 px wide (≈0.083 m),
  so 0.12 m puts its near edge ~55 px from the rule and its centre
  ~85 px from it. It sits at y 0.64, below the node discs, so no
  disc clearance is needed. `WarRoomRoom.kt` places the pill with
  `clockPillX()`; the frontier label keeps `playheadLabelX()` (0.28 m).
- Cursor label: `CURSOR_LABEL_OFFSET 0.19 → 0.12 m`, and the driver
  text shortened "CONFIRMING ORDER" → "CONFIRMING"
  (`WarRoomPanel.kt:389`). The short form (10 chars, ≈0.088 m,
  half 0.044 m) is what makes 0.12 m clear the widest disc
  (0.044 + 0.063 = 0.107 < 0.12). The trace rows keep the full step
  text; only the travelling label is abbreviated. Mid-scrub word
  count with the "CONFIRMING" cursor is 50 (was 51); the cap is 51.
- Harness: pill rect uses `clockPillX()` and width 0.09 m (measured;
  the old 0.20 m was a 2.4× overestimate and would false-fail the
  docked pill); label width formula uses the measured rate
  (0.012 + 0.0076×len — the old 0.038+0.011×len overstated
  "CONFIRMING ORDER" by 75%: model 166 px vs live 95 px); cursor
  gap assertion is now CENTRE-to-centre ≤ 110 px (was edge-to-edge
  ≤ 150 px, which the 56 px edge gap already passed); new
  `clockPillX` offset test (≥ 0.06 m clearance); cursor clearance
  floor 0.15 → 0.10 m.

### 5. Rest strip — source NOT identified; isolation hook ready, NOT run
- Static analysis (new): the strip's content is the CollapseMirror's
  icon+number row, but its size (≈94×18 px) matches the collapse
  mirror rendered at its VERIFIED depth (z −3.0, scale 2.2/3.0 →
  ≈92×18 px vs the 125×25 px unverified mirror at z −2.2), while
  its position matches the FRONTIER label's ramp-midpoint slot
  (world ≈0.02, 0.72, −2.2 → screen (1094, 1711)). The actual
  CollapseMirror is NOWHERE visible in `b15-done.png` at its
  expected verified position (screen ≈(1080, 1814)). Static analysis
  cannot resolve the mechanism (stale/attachment mix-up is
  suspected but not proven).
- Temporary hook ADDED to `WarRoomRoom.kt` (REMOVE before final
  Build 16): reads a one-word flag from the app's files dir
  (`warroom_hide.txt` — "frontier" / "clock" / "collapse"), set via
  `adb run-as com.pico.warroom sh -c 'echo -n <flag> >
  files/warroom_hide.txt'` then force-stop + relaunch. It gates BOTH
  the placement and the attachment, so a hidden element is never
  added to the scene. Run the three variants (frontier → clock →
  collapse), screenshotting the done state (~35 s) after each; the
  strip (white px in x1053–1136, y1703–1719; B14: 1151, B15: 932)
  disappears in exactly one variant — that element is the source.
  Then remove/fix the source, delete the hook, and rebuild clean.
- **The isolation has NOT run (no emulator access). The strip source
  is still unidentified. Do NOT claim it fixed.**

### 6. Harness calibration
- `TimelineTest.kt`: horizontal scale 27.6 → 29.94 px/deg, centre
  1080 → 1090 (live ribbon-ends fit: model x158.5/x2001.5 vs live
  ≈x90/x2084–2095). Vertical unchanged (33.7, horizon 1138 — no
  clean live vertical anchor pair). Documented residual error: the
  live render is NOT a pinhole (same angle renders at different sx
  for different y/z; mid-field error up to ~44 px), so no single
  linear scale fits the whole field. The model is calibrated where
  it matters most (ribbon ends, cover neighbourhood); pixel-precision
  checks are relative (handle-vs-rule, non-overlap) or verified live.
- Cover: the model-based containment assertions are REMOVED (they
  passed in Loop 7 while the live frame showed a miss — the model
  is ~73 px out vertically at z −1.7, so model containment is worse
  than useless). The harness now pins the live-calibrated constants
  (X/Y/Z/W/H/RIBBON_X) and records the live disc bbox as the anchor;
  containment is verified live by pixel sampling only.

### AGENTIC-WORKFLOW.md — updated to Loop 7
- Seven loops, twenty-four fresh judges; Build 15 verified live
  30 Nov ~00:05 (Loop 7 scores 30.5/40 composition, judge-carried
  30–30.5); Loop 7's cover-failure lesson recorded; Build 16 noted
  as in progress, live verification pending.

## Test count
- 146 `@Test` annotations (unchanged from Build 15 — the new
  `clockPillX` checks sit inside an existing test). **No test run
  has been executed** (needs the Mac). The canonical
  `./gradlew testDebugUnitTest` must pass on the Mac before the
  build is accepted.

## Files changed (VM)
- `app/src/main/java/com/pico/warroom/RoomUiState.kt` (cover, tick
  inset, CLOCK_PILL_OFFSET + clockPillX(), CURSOR_LABEL_OFFSET,
  cursor-label doc)
- `app/src/main/java/com/pico/warroom/ui/WarRoomPanel.kt`
  (vertical-budget tightening, side-by-side GRAB/REJECT,
  "CONFIRMING", Arrangement import)
- `app/src/main/java/com/pico/warroom/ui/WarRoomRoom.kt`
  (clockPillX placement, temporary debug-hide hook)
- `app/src/test/java/com/pico/warroom/TimelineTest.kt`
  (projection recalibration, pill/label widths, cursor centre
  assertion, handle-vs-tick, cover constant pins, word-count test)
- `~/workspace/hackathon-ideation/pico-space-program/AGENTIC-WORKFLOW.md`
  (Loop 7 update)
- Helpers (not part of the app): `~/workspace/pico-mac/l8-sample.py`
  (pixel-sampling verifier), `~/workspace/pico-mac/l8-runbook.md`
  (resume runbook), `~/workspace/pico-mac/l8-*.png` (measurement crops).

## Honest gaps / what is NOT done
- NO Build 16 APK (no md5, no size). NO test run. NO live verification
  of ANY placement claim — cover, card budget, tick, pill/label
  docking are all code-complete but unverified.
- Strip source unidentified; isolation not run.
- The temporary debug-hide hook is still IN `WarRoomRoom.kt` and
  MUST be removed (placements + attachments ungated) before the final
  clean Build 16, followed by a rebuild + re-sync.
- The harness's residual model error (up to ~44 px mid-field) means
  the model still cannot verify the cover or any placement whose
  margin is smaller than that error — live pixel sampling remains
  the adjudicator for those.

## Round-2 resume, 30 Nov ~12:00 GMT (Mac died mid-run)
- Mac answered at ~11:56; fixed `run-variant.sh` re-uploaded to
  Mac `~/pico-mac/` (absolute files-dir path verified present).
  Emulator was up (emulator-5554); intermediate Build 16 APK present
  with the expected md5; app installed and running (pid 7242).
- **Strip isolation BLOCKED — new finding:** `run-as` cannot write
  the flag file at all on this emulator. Absolute path gives
  `can't create /data/data/com.pico.warroom/files/warroom_hide.txt:
  Permission denied`. The relative-path bug was not the whole story;
  the run-as write channel itself is denied. The 3-variant loop was
  launched anyway and hung after the frontier `am start` (no output
  ~6 min; session killed). No variant screenshots captured. 0 of 3 run.
- **Next (strip isolation):** diagnose run-as in one session when the
  Mac returns (`run-as … id`, `pwd; ls -la`, `ls -ld` both
  `/data/data/…/files` and `/data/user/0/…/files`, try writing to the
  `/data/user/0` path). If run-as is broken on this image, use a
  different flag channel: (a) debug build reading the flag from
  /sdcard instead of filesDir; (b) build-time flag — 3 separate APKs,
  one per hidden element; (c) check for stale files-dir perms from a
  previous install (reinstall). Do NOT re-run the same run-as write
  blindly.
- **Cover depth test — computed, NOT applied:** single attempt at
  z −1.0, then REMOVE if it misses. Model inversion with the
  live-vs-model offset (+18 px x, +85 px y at this screen point):
  X −0.0035, Y 1.190, W 0.035, H 0.032 (keeps ~51 px render),
  RIBBON_X −0.008 (still red). Horizontal is insensitive (x≈0);
  vertical MUST be re-derived per z — do not change z alone.
- Mac died ~12:10 (SSH "Connection closed by UNKNOWN port 65535",
  throttling/sleep signature). Coordinator stopped probing; marker
  deleted. Round-2 watch (every 30 min) will retry.
- STILL OPEN: strip isolation (blocked on run-as), cover depth test
  or removal, debug-hook removal, clean rebuild + final APK identity,
  parent rest+mid verification + Loop 8 re-score.

## Round-2 resume (continued), 30 Nov ~12:24–12:36 GMT — Mac stayed up (Olly: "Continue")
- Marker created 12:24 (deleted on completion). Mac answered at once; emulator already up (emulator-5554, boot completed). No SSH throttling this window.
- **Strip isolation — SOLVED.** The hook was given an external-files fallback (filesDir first, then `getExternalFilesDir` — writable via plain `adb push`, no run-as). Three variants run on the isolation build (APK md5 `08e9b36996db673830848d1695056eb4`, 146/146 tests): clock → strip white 1151 (unchanged); frontier → 1151 (unchanged); **collapse → 0**. The strip IS the CollapseMirror. Control confirmed: the clock variant's diff vs baseline is exactly the pill region (444 px at x1955–2007, y1732–1758) — the flag channel works, so the two negatives are real. (run-as itself is still broken on this emulator — Permission denied on the absolute filesDir path — but it is no longer needed.)
- **Cover depth test — FAILED, cover REMOVED.** z −1.0 (X −0.0035, Y 1.190, W 0.035, H 0.032): disc grey 1505, unchanged. Two failed attempts (z −1.7, z −1.0) → cover removed entirely per the 2-attempt rule: entity + material + recolour + `DISC_COVER_*` constants + `discCoverColorHex()` + harness pins deleted; `ribbonColorHexAtX` kept as a tested utility. The disc remains visible (1505) — proven emulator artefact (sofa tufting button). No red-square companion remains (0 red px below the ribbon in the clean done-frame).
- **Strip fix:** the collapse mirror is now hidden once the fix is verified (placement + attachment gated on `!fixVerified`; the update() stale-entity pass removes it — the same pattern as the verify/top-cause panels). Mid-run it stays, legible at the bottom centre (verified in b15-mid: "✓64 · 119 · 9 · 8" at ~(1080, 1960)). The accounting stays legible on the control panel.
- **Clean build:** the debug-hide hook + external-files fallback removed completely — zero `debugHide` / `warroom_hide` / `discCover` / `DISC_COVER` references in `app/src` (grep-verified); unused `LocalContext` import removed. `./gradlew testDebugUnitTest assembleDebug` — BUILD SUCCESSFUL, **146 tests, 0 failures, 0 skipped**. Final APK `~/pico-war-room/app-debug-v16-clean.apk`, md5 **`f5b2b753edb4d88d90199eeea1748003`**, 13,256,821 bytes; copy at `council-loops/loop-7/war-room-build16-clean-debug.apk` (md5 verified on copy). VM↔Mac `app/src` byte-identical (rsync `--checksum` dry-run: no differences).
- **Live verification (done-frame, clean build, `l8-clean-done.png`):** strip white **0** (was 1151); no red square below the ribbon (0 red px in y1650–1850, x900–1300); rest handle in-frame (x2049–2095, y1603–1647); right tick present; app alive at 35 s (pid 18467). Disc grey 1505 (accepted — emulator artefact).
- **Honest gaps:** the cover-depth derivation was wrong a second time (the z −1.0 values did not land on the disc either — the projection model cannot place the cover at any depth tried; removal was the right call). The verified-position mirror garbling mechanism is unexplained (the panel renders clean at z −2.2 mid-run but garbled at z −3.0 once verified) — hiding it on verify sidesteps the mechanism rather than explaining it. The parent's full rest+mid verification has NOT run yet (only the done-frame checks in this round).
- **Still open (parent):** full rest+mid live verification + Loop 8 re-score. AGENTIC-WORKFLOW.md still says Build 16 in progress — update it with the Loop 8 outcome after the re-score.
