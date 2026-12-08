# Loop 8 — Technical judge report (Build 16, clean)

**Judge:** Technical (fresh; never judged this entry before). **Build:** 16 (clean),
APK md5 `f5b2b753edb4d88d90199eeea1748003`, 13,256,821 bytes, 146/146 tests claimed.
**Frames:** `b16-mid.png` (03:14:15), `b16-done.png` (03:21:30), both 2160×2158,
compared against `b15-mid.png` / `b15-done.png`.
All render claims below are pixel-measured from these frames (numpy/PIL, exact bboxes,
plus native-resolution crops read directly); all code claims cite file + line.
No build was run, no emulator started, no code modified, no test suite executed.

## Scores

| Criterion | Score | Status |
|---|---|---|
| Innovation (carried) | 8.5 | unchanged from Loop 7 |
| Spatial (carried) | 7 | unchanged from Loop 7 |
| **Technical (binding)** | **8.5** | **up half a point from Loop 7's 8 — real advances, 9 not met** |
| Polish (carried) | 7 | unchanged from Loop 7 |
| **Total (composition)** | **31/40** | Loop 7 composition was 30.5/40 |

Technical rises to 8.5 because this loop delivers verified fixes on three fronts at
once: the garbled strip's source is **identified by isolation and fixed live**
(0 white px in both frames), the rest handle/rule split is **≤5 px live at both
positions** (3.0 px mid, 3.5 px rest, was ~11 px at rest), and the rest tick is
**de-occluded with a harness assertion that now covers the pair**. The harness
itself demonstrably caught a real bug this loop (the 0.08 m pill value). Against
that: the disc is still visible (the cover failed at a second depth and was
removed, with no reframe), the Loop 5 9-conditions are **entirely unmoved for the
fourth loop** (v1.1 still 1.0.0, shim still present, still 3 templates), and the
mirror-garbling mechanism remains unexplained. 9 is not met — but the distance to
it is now two small, concrete items (§11).

## 1. APK identity and test count — md5 matches; count verified; pass unverified

- `md5sum` of `council-loops/loop-7/war-room-build16-clean-debug.apk`:
  **`f5b2b753edb4d88d90199eeea1748003`**, 13,256,821 bytes — **matches the claimed
  md5 and size exactly**.
- `@Test` annotations counted across `app/src/test/java/com/pico/warroom/*.kt`:
  **146 total**, identical distribution to Loop 7 (RoomUiStateTest 31, TimeAxisTest 24,
  TimelineTest 19, RoomStateTest 14, AgentInvestigatorTest 10, GeneratorTest 9,
  ScorerTest 9, Wave2bTest 9, TriageStateTest 8, ForAgainstBarTest 6, RoomSnapshotTest 6,
  PainterResourceDrawableTest 1).
- **The "146/146 pass, 0 failures, 0 skipped" claim is UNVERIFIED as a run** — no
  build or test execution was performed in this review (per brief). The count is
  confirmed; the pass status rests solely on the implementation note's Mac build
  record (`./gradlew testDebugUnitTest assembleDebug` — BUILD SUCCESSFUL, per the note).
  Same caveat as every prior loop.

## 2. The garbled strip — source identified by isolation AND fixed live

- **Strip white px in region x1053–1136, y1703–1719: 0 in BOTH B16 frames**
  (B15-done was 932, B14-done 1151; B15-mid was already 0). The Loop 7
  "verifiably failed" item is now fixed live, not just in code.
- The identification is methodologically sound: the 3-variant isolation
  (clock → 1151 unchanged; frontier → 1151 unchanged; collapse → 0) proves the
  strip **is** the CollapseMirror, and the control (clock variant's diff vs baseline
  is exactly the pill region, 444 px at x1955–2007, y1732–1758) proves the flag
  channel worked, so the two negatives are real. Loop 7's frontier-label
  hypothesis is now doubly falsified; the Loop 8 static analysis (strip size
  ≈94×18 px matching the verified-depth mirror at z −3.0, scale 2.2/3.0) is
  consistent with the isolation result.
- **The fix is clean in code, triple-gated** (`WarRoomRoom.kt`): placement excluded
  when verified (`:203`, `collapsePlacementOrNull = if (!ui.fixVerified)
  collapsePlacement else null`), attachment excluded (`:390–392`, `if
  (!ui.fixVerified) { AttachmentPanel(COLLAPSE_PANEL_ID) { CollapseMirror(ui) } }`),
  and the stale-entity pass removes a lingering entity (`:321–324`, `stale =
  panelEntities.keys - desiredIds`, `content.removeEntity`). The comment at
  `:197–202` records the isolation result and the live numbers.
- **But the garbling MECHANISM remains unexplained — the fix sidesteps it.**
  The mirror renders clean at z −2.2 mid-run (legible at bottom centre,
  "✓64 · 119 · 9 · 8", measured white group x1042–1160, y1895–1917) and garbled
  at z −3.0 once verified. Hiding it on verify is legitimate — the accounting
  stays legible on the control panel and the mirror is redundant once verified —
  but a panel that renders clean at one depth and garbled at another is a live
  renderer anomaly with no root cause. It is the same class of unknown as the
  cover's second failure (§3): the projection/render pipeline has behaviours
  nobody in the loop can yet explain. Technically this matters less than the
  cover case (the workaround is complete and verified, not partial), but it is
  not a closed item.
- Mid-run mirror legibility confirmed: the centre pill "✓64 · 119 · 9 · 8" is
  legible in `b16-mid.png` (x1042–1160, y1895–1917). One nit: the note places it
  at "~(1080, 1960)"; measured centre is ≈(1101, 1906) — ~54 px off in y.

## 3. The cover — removed, not placed: a correct call, a half-met condition

- **Cover removal is complete and clean.** `grep -rni "DISC_COVER|discCover|
  debugHide|warroom_hide"` across `app/src` returns **zero matches**. The
  removal deleted the entity, material, recolour, constants, `discCoverColorHex()`,
  and harness pins; `ribbonColorHexAtX` is kept as a tested utility
  (`RoomUiState.kt:1087–1096`, with a comment at `:1395+` recording both failed
  placements). The debug-hide hook is also gone (zero `debugHide`/`warroom_hide`
  references). The 2-attempt rule from the Loop 8 note was followed exactly:
  z −1.7 missed, z −1.0 missed, cover removed.
- **The second artefact is gone:** red px below the ribbon (x900–1300, y1650–1850)
  = **0 in both B16 frames** (B15: 2304 in both — the 48×48 red square). The
  Loop 7 "new defect" is fully reverted.
- **The disc is unchanged and still visible.** Grey 138–152 count in the disc
  bbox (1077–1128 × 1587–1641): **1508** by the each-channel method on the
  inclusive box (52×55 = 2860 px) in both B16 frames — identical to B15-done
  (1508) and B14-done (1495–1508 by method). The parent's "1511/2754" reproduces
  under a tolerance-based count (±12 channel spread) and/or the exclusive-end
  box (51×54 = 2754 px); counts across defensible methods span 1505–1511.
  Whichever method is used, the disc is **pixel-identical to B15** (centre pixel
  (207, 206, 205) in B16 vs (206, 206, 205) in B15) and still sits on the red
  ribbon face next to FAULT. Its identification as the emulator sofa's tufting
  button stands unchallenged.
- **Verdict on Loop 7's condition (1): half-met, not a pass and not a sidestep.**
  The condition's intent was suppression without a second artefact. Removal
  delivers the "without a second artefact" half and honestly concedes the rest —
  no suppression is claimed. But the Loop 7 synthesis's own alternative was
  explicit: "remove it … **and** move/resize the ribbon so the button is not on
  its face, or reframe so it is out of shot." The second half was not done.
  Worse, the second failure mode is new information about the pipeline: at
  z −1.0 the cover "rendered at the right x/y but occluded nothing — a depth
  miss". So the projection model cannot place an overlay on a measured screen
  point at **either** depth tried, via **different** failure modes (73 px low at
  z −1.7; right x/y but non-occluding at z −1.0), with no root cause established.
  That is a genuine technical deficit: overlay placement by model is currently
  unusable, and the honest response (remove) is the right call — but the
  underlying capability gap is now larger than Loop 7 believed, not smaller.

## 4. Handle/rule agreement — ≤5 px live at BOTH positions: MET

- **Mid-scrub (03:14:15): split 3.0 px.** Handle (darker-red block, colour
  (162, 47, 32) vs ribbon (173, 61, 59)): **x571–615, y1603–1647, centre 593.0**;
  ink rule (near-black bar, y1650–1800): **x587–605, centre 596.0**. (B15-mid:
  handle 578–622 centre 600.0, rule 602.5, split 2.5 px — essentially unchanged.)
- **Rest: split 3.5 px.** Handle **x2049–2095, y1604–1647, centre 2072.0**;
  rule **x2066–2071, centre 2068.5**. (B15-done: handle centre 2072, rule
  centre ~2061, split ~11 px.) The rest split is down from ~11 px to 3.5 px —
  the harness recalibration (29.94 px/deg, centre 1090) moved the rule's live
  position ~7 px right, onto the handle.
- Loop 7's condition (2) is **met live at both positions**. Small correction to
  the brief: the rest split is **3.5 px, not "~2 px**" — same conclusion (≤5 px),
  different number.

## 5. Rest tick de-occluded, and the harness now asserts the pair: MET

- **"03:21:30" is fully legible on the green ribbon in `b16-done.png`** (crop-verified),
  left of the red handle with ~20 px clearance (tick glyphs end x2029, handle
  starts x2049). In `b15-done.png` only "03:" was visible, the handle sitting on
  "21:30" — the Loop 7 regression is fixed. The fix is `TICK_INSET_X 0.12 → 0.22 m`
  (`RoomUiState.kt:1333`), whose doc comment derives the value from the live
  measurement (tick ≈70 px wide centred ≈2062, handle 2049–2095 → move left
  ≈58 px; 0.22 m not 0.20 m because the model compresses the gap ~17 px at the
  right end).
- **The harness gap that let the regression through is closed:**
  `TimelineTest.kt` now asserts `assertNoOverlap(handleRect, tickRect, ...)` for
  both ticks **at every scrub position** (in `assertTimelineProjectsCleanly`,
  called at rest, central scrub, mid-scrub-with-cursor, and verified rest).
  Tick widths are measured live (left 0.06 m, right 0.09 m) instead of the
  conservative 0.09/0.13 m that overstated the right tick by 44%.
- Loop 7's condition (3) is **met in frames and in code**.

## 6. Pill and cursor label docking — verified live; the 0.08 → 0.12 correction checks out

- **Clock pill:** `b16-mid.png` pill "03:14:15" white bbox **x649–702, y1735–1759,
  centre 675.5** (B15-mid: x762–815, centre 788.5). Centre-to-rule: **79.5 px**
  (was ~186 px); near edge 53 px from the rule. The note's prediction (centre
  ~85 px, near edge ~55 px) matches within ~5 px. The brief's "~60 px from the
  rule" is a fair summary of the near-edge measure.
- **The 0.08 → 0.12 correction is verified in code, arithmetically.**
  `CLOCK_PILL_OFFSET = 0.12f` (`RoomUiState.kt:1369`), `clockPillX()` at
  `:1066–1067`, placed in `WarRoomRoom.kt:188`. The doc's derivation:
  `RAIL_Y = 0.85` (`:1284`), band bottom 0.82, tied disc bottom edge =
  0.82 − `STEM_RENDER_TIED_M` 0.102 − `NODE_DISC_HEIGHT_M` 0.06 = **0.658**
  (`serviceNodePlacements()`, `:962–972`; `NodePlacement.y` is the bottom edge,
  per the doc at `:940–953`), while the pill (centre `playheadClockY() = 0.64`,
  `:1126`) has top edge 0.67 — so the tied disc's bottom (0.658) sits **below**
  the pill's top (0.67), a 0.012 m vertical overlap, and horizontal clearance is
  genuinely required. Required clearance: checkout half-width 0.063 +
  pill half-width 0.045 = **0.108 m**; 0.08 < 0.108 (fails), 0.12 > 0.108
  (clears). Checkout's 0.126 m width is the harness formula
  `0.038 + 0.011 × len` for 8 chars (`TimelineTest.kt`, `nodeDiscWidth`) —
  consistent, not invented. The harness's pill-vs-disc check genuinely failed
  on the 0.08 value during the Build 16 run (per the note and the harness
  comment) — the first loop in which the harness demonstrably falsified a
  placement before it shipped.
- **Cursor label:** "CONFIRMING" red-text bbox **x643–707, centre 675.0** in
  `b16-mid.png`; handle centre 593.0 → **centre-to-centre 82.0 px** (B15:
  "CONFIRMING ORDER" x678–779, centre 728.5, 128.5 px). The brief's "~80 px"
  is exact. `CURSOR_LABEL_OFFSET = 0.12f` (`RoomUiState.kt:1385`),
  `cursorLabelX()` at `:1083`, short-form text at `WarRoomPanel.kt:389`.
  The harness now asserts centre-to-centre ≤ 110 px (model distance ≈86–93 px)
  instead of the edge-to-edge ≤ 150 px that the 56 px edge gap already passed —
  the measure that matters for "riding the handle".
- The playhead is still three elements with gaps (pill centre 79.5 px from the
  rule, label centre 82 px from the handle), but both are now docked to the
  travelling assembly by measured offsets with harness assertions, where Loop 7
  had a 186 px pill gap and a 128.5 px caption-style label. This is a Technical
  fix (positions, offsets, assertions), even though the visual unity question
  belongs to Spatial/Polish.

## 7. Harness calibration — genuinely improved; one tautology remains, now disclaimed

- **Recalibrated from live frames:** horizontal 27.6 → **29.94 px/deg**, centre
  1080 → **1090** (`TimelineTest.kt:464–490`), fitted to the live ribbon ends
  (model x158.5/x2001.5 vs live ≈x90/x2084–2095). The comment documents the
  residual error honestly: the live render is **not a pinhole** (same angle
  renders at different sx for different y/z; mid-field error up to ~44 px —
  handle at mid-scrub model 556 vs live ~593–600 by my measurement) and "the
  model must never again be the sole verifier for a placement whose margin is
  smaller than its error".
- **Model-containment assertions for the cover are REMOVED** — they passed in
  Loop 7 while the live frame showed a 73 px miss. The harness now pins the
  live-calibrated constants and records the live disc bbox as the anchor;
  containment is verified live by pixel sampling only. (Moot in practice now
  that the cover is deleted — zero references remain — but the principle is
  recorded in the code.)
- **Measured widths replace conservative ones** throughout: pill 0.09 m
  (measured ≈65 px, ≈0.083 m), tick widths 0.06/0.09 m, label width formula
  0.012 + 0.0076×len (old formula overstated "CONFIRMING ORDER" by 75%:
  model 166 px vs live 95 px). New assertions: handle-vs-tick (§5),
  pill-vs-rule/disc, cursor centre-to-centre ≤ 110 px.
- **The handle/rule ≤5 px assertion is still structurally tautological.**
  The handle's world x is the rule's x scaled by the depth ratio
  (`playheadHandleX() = playheadX() × 2.05/2.2`, `RoomUiState.kt:1016`) and
  both are projected through the same `project()` at depths that make their
  angles equal by construction — it can still never fail on the model. What
  changed is that the harness no longer presents it as verification: the
  calibration comment explicitly disclaims model-as-verifier for tight
  placements, and the live frames are the adjudicator (3.0/3.5 px, §4). The
  tautology persists in form but no longer misleads. Residual gaps: vertical
  calibration unchanged (33.7 px/deg, horizon 1138 — "no clean live vertical
  anchor pair exists"), and mid-field model error up to ~44 px remains, so any
  future overlay placement still cannot be model-verified.
- Net: the harness went from "validates its own model" (Loop 7) to "calibrated
  against live frames, with measured widths, new pair-assertions, honest error
  bounds, and one demonstrated catch". That is the second-largest technical
  advance of the loop after the strip fix.

## 8. Loop 5 9-conditions audit — entirely unmoved (fourth loop)

| Condition | Status | Evidence |
|---|---|---|
| v1.1 migration | **NOT moved** — still 1.0.0 | `app/build.gradle.kts:15–16`: `versionCode = 1`, `versionName = "1.0"` |
| `LEGACY_V1_PATTERNS` deletion | **NOT moved** — still present and used | `Model.kt:111` (map), `Model.kt:149, 155` (reads); doc at `:18` says the shim exists "so the frozen bundle keeps" working |
| 3 generator templates | **NOT moved** — still 3 | `IncidentGenerator.kt:38`, `FaultTemplate.values()` — UPSTREAM_TIMEOUT, DB_POOL_EXHAUSTION, BAD_DEPLOY |
| Rotation test | **MOVED (Loop 7, unchanged since)** — 2 tests exist | `RoomUiStateTest.kt:435` (`rotationSurvivesAgentState…`), `:492` (`rotationCancelsVerifyAndLeavesStateConsistent`). Same caveat as Loop 7: both drive `pauseAgent()`/`cancelVerify()` directly — they do **not** test that a real config change / driver cancellation invokes them. That wiring exists in code (`AgentDriver` catch, `WarRoomPanel.kt:422–427`) but is still untested. |
| Tap hook | **NOT moved** — present, unchanged in form | `tapBounds()` Logcat "WarRoomTap" bounds logger + semantics/testTag on `WarButton` (`WarRoomPanel.kt:1270–1303`); no test asserts it. No evidence of any change this round. |

Loop 7's condition (4) — "v1.1 + shim deletion" — is **zero of two moved**, and
the templates/tap-hook items are likewise untouched. This is the single largest
block on 9: the smallest, most concrete items on the 9-path have now sat unmoved
through Loops 5, 6, 7 and 8 while harder items (strip root-cause, live
calibration) got done.

## 9. Held items — card budget, strip wiring, crash fixes, lifetime, scrub

- **C1 card budget restored live.** Mid frame (native crop): GRAB (red, filled)
  + REJECT side by side, both fully visible; "✓9 · ✕0"; evidence line
  "L055 · 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected
  5s); upstream closes idle connections at 5s" fully visible; AgentLiveStrip
  steps 2–3 above the card. Done frame: RESET visible; "GRABBED — FIX
  SELECTED"; **"✓48 · ✕2"** + evidence line fully visible. Code:
  side-by-side Row (`WarRoomPanel.kt:1096–1116`) plus the gap/padding
  tightening. The Loop 7 regression (GRAB a sliver, REJECT invisible mid;
  evidence sliced in done) is fixed. (The evidence text carries a
  strikethrough — that is the by-design "L055 excluded" styling, not a defect.)
- **AgentLiveStrip held:** mid shows steps 2–3 ("PULLED — L055 was C3's evidence…"
  / "TESTED — C2's evidence is real but weak…"), done shows steps 7–8
  ("VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21." / "CONCLUDED —
  Investigation complete."), both above the fold. Wiring unchanged and real:
  pure view over `ui.agentSteps.takeLast(2)` (`WarRoomPanel.kt:610`), call site
  `:213`.
- **Build 12 crash fixes still present:** `lamp_dot_pending` vector drawable
  referenced at `WarRoomPanel.kt:766`; `forAgainstSegments()` zero-side guard
  (`WarColors.kt:62–68`) with the empty→TrackBg fallback at both call sites
  (`WarRoomPanel.kt:970–973`, `WarRoomRoom.kt:573–575`).
- **Lifetime:** the agent completes in both frames (mid 03:14:15, C1 87.5%;
  done FIX VERIFIED 03:21, C1 "GRABBED — FIX SELECTED" 87.5%, closing frame
  "FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision").
  **0 FATALs / 35 s+ lifetime is the parent's logcat report; I had no logcat
  access and did not verify it.**
- **Smooth scrub: still not verifiable from stills.** The frames prove the
  playhead moved (x≈593 → x≈2072) and the steps advance, but nothing about
  smoothness, easing, or the ~3.5 s ramp. Driver wiring unchanged and correct:
  `smoothScrubTo()` (`WarRoomPanel.kt:452–470`), `SMOOTH_SCRUB_MS = 3500L`
  (`:473`), per-frame guards, rotation → pause. A video clip is still the only
  way to establish the glide.
- **AGENTIC-WORKFLOW.md is stale again** (same pattern Loop 7 flagged): line 75
  still says "Build 16 (Loop 8 fixes) is in progress", and line 52 still says
  "The Loop 8 fix re-places it [the cover]" — the cover was removed, not
  re-placed. It must be updated to the Loop 8 outcome before submission.

## 10. Corrections to the brief's premises

1. **"Strip white 0 (was 1151 in B14/B15)"** — imprecise. B14-done was 1151;
   **B15-done was 932** (Loop 7 measured; the drop fully explained by the cover
   occluding the strip's right end). B15-mid was already 0. The B16 fix is
   932 → 0 in the done frame, not 1151 → 0.
2. **"Rest handle/rule split ~2 px"** — measured **3.5 px** (handle centre 2072.0,
   rule centre 2068.5). Same conclusion (≤5 px), different number.
3. **"C2/C3 mirror evidence lines are cut at the frame bottom in the mid frame"**
   — **wrong location.** The C2/C3 mirror bars are complete bars (left
   y1848–1920, 73 px tall; right y1852–1916, 65 px), **identical in B15 and B16**,
   ending **~238 px above the frame bottom** (2158); the frame bottom is dark
   floor with no white bands. What IS cut is each mirror's **evidence line
   (4th line), sliced at the bottom edge of its own bar** (y≈1920) — visible in
   native crops: "#2 Database connection pool exhausted / 11.5% / ✓9 · ✕0" and
   "#3 Bad deploy v2.14.3 / 1.0% / ✓1 · ✕4" are fully legible, but the evidence
   text below the tally shows only the top halves of its glyphs. Real defect,
   mislocated by ~238 px.
4. **Disc count "1511/2754"** — method-sensitive, not wrong. Each-channel
   138–152 on the inclusive box gives 1508; tolerance-based counting gives
   1511; the exclusive-end box (51×54 = 2754 px) gives ~1505. All methods agree
   the disc is unchanged from B14/B15. Future notes should state the counting
   method alongside the number.
5. **Mirror pill "~(1080, 1960)"** (implementation note) — measured centre
   ≈(1101, 1906). ~54 px off in y.
6. Everything else in the brief verified exactly as stated: strip 0 both frames;
   0 red px below the ribbon both frames; pill centre 79.5 px from the rule
   ("~60 px" near-edge 53 px — fair); cursor label centre-to-centre 82 px
   ("~80 px" — exact); handle in-frame at rest x2049–2095; FAULT on the red
   face; both ticks in-frame; all six node chips visible; AgentLiveStrip steps
   2–3 mid / 7–8 done.

## 11. Verdict — Technical 8.5/10; 9 not met; achievable in one loop

Loop 7's four blockers, reassessed against Build 16:

| Blocker | Loop 7 | Loop 8 |
|---|---|---|
| (1) Live-calibrated cover placement | failed live (73 px miss) | **half-met** — second artefact removed cleanly, disc still visible, no reframe; placement proven unusable at a second depth with a new failure mode |
| (2) Rest handle/rule split ≤5 px | ~11 px at rest | **met** — 3.5 px rest, 3.0 px mid |
| (3) De-occlude rest tick (+ harness assertion) | regression (handle on "21:30") | **met** — full "03:21:30" legible, ~20 px clearance, handle-vs-tick asserted at every scrub position |
| (4) v1.1 + shim deletion | unmoved | **unmoved** — version still 1.0.0, shim still present and used |

Plus, outside the four: the strip — Loop 7's other headline failure — is now
**identified by isolation and fixed live**, and the harness **demonstrably caught
a real bug** (0.08 m pill) and is honestly calibrated. That is more than Loop 7
held, and it earns the half point. But 9 is not met, and the bar should not move:
two of the four named blockers are not fully met, and the unmoved one (v1.1 +
shim) is the smallest item on the list — it has now survived four loops while
harder work got done around it.

**Concrete path to 9 (all achievable, none architecturally blocked):**

1. **v1.1 + `LEGACY_V1_PATTERNS` deletion** — bump `versionName` to 1.1, delete
   the shim and its reads (`Model.kt:111, 149, 155`), confirm the frozen bundle
   still loads. Small refactor; the most glaring "still not done" item.
2. **Disc, one of:** (a) reframe or move/resize the ribbon so the sofa button
   is not on the ribbon face (the Loop 7 synthesis's own alternative, still
   undone); or (b) establish the root cause of the cover failures — why z −1.0
   rendered at the right x/y but occluded nothing (depth sorting? stale
   attachment? z-fighting?) — and place from that understanding, verified live
   by pixel sampling before claiming.
3. **Explain the verified-depth mirror garble** (or prove it cannot recur now
   the mirror is hidden on verify — e.g. confirm the stale-entity pass, not a
   renderer quirk, was the mechanism).
4. **A short video clip of the glide** — stills cannot prove smooth scrub, and
   it remains the only unverified driver claim.

Any three of these — or (1) + (2) alone — would put Technical at 9. Until then,
**8.5** is the honest score: the build is measurably better than Loop 7's in
every geometry the frames can check, with a root-caused strip fix and a harness
that now earns its keep, but with the version/shim cleanup still untouched, the
disc still on the ribbon, and two render-pipeline behaviours (cover depth miss,
verified-depth garble) still unexplained.

## Files

- `judge-technical.md` (this file)
- Frames measured: `~/workspace/pico-mac/b16-mid.png`, `~/workspace/pico-mac/b16-done.png`
  (vs `b15-mid.png`, `b15-done.png`); APK md5-verified at
  `~/workspace/hackathon-ideation/pico-space-program/council-loops/loop-7/war-room-build16-clean-debug.apk`
- Code read: `spike-build/war-room/app/src/main/java/com/pico/warroom/RoomUiState.kt`,
  `ui/WarRoomRoom.kt`, `ui/WarRoomPanel.kt`, `ui/WarColors.kt`, `Model.kt`,
  `IncidentGenerator.kt`; tests `TimelineTest.kt`, `RoomUiStateTest.kt`

## Caveats

- "146/146 pass" is the implementation note's Mac build record; the count (146
  `@Test`) is verified, the pass status is not.
- 0 FATALs / 35 s+ lifetime is the parent's logcat report; no judge had logcat access.
- Smooth scrub is unverified by stills, as in every loop — it needs video.
- The disc grey count is method-sensitive (1505–1511 across defensible methods);
  every method agrees it is unchanged from B14/B15.
