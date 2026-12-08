# Loop 7 — Technical judge report (Build 15)

**Judge:** Technical (fresh; never judged Loops 1–6). **Build:** 15, APK md5 `6c21cf13dba8fda24becbba28c54b738`, 146/146 tests claimed.
**Frames:** `b15-mid.png`, `b15-done.png` (2160×2158), compared against `b14-mid.png`, `b14-done.png` and `disc-spike.png`.
All render claims below are pixel-measured from these frames (numpy scans, exact bboxes); all code claims cite file + line.
No build was run, no emulator started, no code modified.

## Scores

| Criterion | Score | Status |
|---|---|---|
| Innovation (carried estimate) | 8 | unchanged from Loop 6 |
| Spatial (carried estimate) | 7 | unchanged from Loop 6 |
| **Technical (binding)** | **8** | **unchanged from Loop 6 — held, not raised** |
| Polish (carried estimate) | 7 | unchanged; the new red-square artefact puts this at risk of 6 from a polish judge |
| **Total (composition)** | **30/40** | same as Loop 6 |

Technical stays at 8 because the headline Loop 7 item — the disc suppression — **failed live**, the rest handle newly occludes the axis-end tick (a regression vs B14), and the garbled strip is still present. Against that, real progress: the screen-compensated handle works live at mid-scrub (∼2 px split), the handle is on the ribbon face and fully in-frame at rest, the disc is now *identified and proven* to be an emulator artefact, AgentLiveStrip works in both frames, and rotation is now tested. The distance to 9 is now measurable and small (see §11) — but 9 is not met.

## 1. The grey disc — suppression FAILED live; identification stands

- **Disc still visible in both B15 frames.** Pixel sample of the disc bbox (1077–1128 × 1587–1641), grey 138–152: **b15-mid 1508, b15-done 1508** (my box is 52×55 = 2860 px; the parent's 1508/2754 reproduces exactly). B14-done was 1495 — the disc is **unchanged, if anything 13 px greyer**. Centre pixel (1102, 1614) is (206, 206, 205) in both B15 frames, identical to B14. The disc crop shows the grey button with its white centre sitting on the red ribbon next to FAULT, fully intact.
- **The cover box is the red square below the ribbon — and it misses the disc entirely.** New in B15 (absent in B14 at this location): a solid red block **x1106–1153, y1663–1710 (48×48 px), centre (1130, 1687)**, colour (173, 61, 59) ≈ `#E5484D`. It is the cover: it is static across both frames, its size matches a 0.055×0.05 m box at z −1.7, and the B14→B15 pixel diff in the region is exactly its footprint (x1104–1154 × y1662–1711). The disc bbox bottom is y1641; the cover top is y1663 — a **22 px vertical gap, zero overlap**. The cover centre is (+28 px, +73 px) from the disc centre (1102, 1614).
- **Was the placement math wrong, or is the disc not where the math says?** The code is correct *per its model* and the box renders where the code puts it — the failure is that **the model's projection does not reproduce the live render at the cover's depth**. The harness projects the cover (world 0.024, 0.967, −1.7) to screen (1102, 1614) — exactly the disc — but live it lands at (1130, 1687). The model was "calibrated to ±5 px from the judges' window-bottom anchors", but that calibration only holds near its calibration points (centre, z −2.2). At z −1.7 it is 73 px out vertically. This is a **calibration failure, not a placement typo**: `DISC_COVER_X/Y/Z` (`RoomUiState.kt:1367–1369`) are exactly the values the (wrong) model derives, and `discCoverColorHex()` (`RoomUiState.kt:1085`) correctly returns `#E5484D` on 4815.
- **The cover is a new artefact, not a neutral miss.** A 48×48 px red square floating on the grey sofa below the ribbon reads as a defect in its own right, in both frames. It also partially occludes the garbled strip (§6).
- **Identification stands.** `disc-spike.png` (War-Room force-stopped, Stage Spike foreground): grey count 1491 in the same bbox, centre pixel (208, 208, 206) — the same disc with the app dead. The disc is the emulator sofa's centre button, not a War-Room entity. The "identified and proven emulator artefact" half of the Loop 6 9-condition is now met; "removed" is not.

## 2. Handle at rest — in-frame, but the note's numbers are wrong and it occludes the tick

- **Correction to the brief's premise:** there is **no** red rectangle at x≈2110 partially cut off in `b15-done.png`. That describes **B14-done** (handle x2119–2159, y1645–1689, reaching the frame edge). In B15-done the handle is a red block **x2049–2095, y1603–1647 (47×45 px), fully in-frame, right edge 65 px inside the 2160 frame**. It satisfies the harness's 40 px margin (2095 ≤ 2120) — but with less than half the margin the note claims.
- **The note's "in-frame at rest (1985–2018, 142 px inside)" is a harness-model number, not a live measurement.** The harness `project()` (`TimelineTest.kt:459–463`) predicts the rest handle at (1985.3, 1580.2, 2017.5, 1633.4); live it is (2049, 1603, 2095, 1647) — **off by +64/+77 px**. Same systematic error as the ribbon itself: harness ribbon ends are x158.5 / x2001.5 vs live ≈x90 / x2084–2095. The harness's horizontal scale (27.6 px/deg) underestimates the live field of view by ~8%, with error growing with |x|.
- **Regression: the rest handle occludes the axis-end tick.** In B14-done the full "03:21:30" is legible on the green ribbon (crop verified). In B15-done only **"03:"** is visible left of the handle; the handle (x2049–2095) sits on top of "21:30" — the tick label's centre (`tickLabelX(1f)`, `RoomUiState.kt:1128–1131`) essentially coincides with the handle's rest x. The harness never asserts handle-vs-tick non-overlap (it asserts handle-vs-disc, pill-vs-rule, FAULT-vs-handle, tick-in-frame — but not this pair), which is how the regression slipped through.

## 3. Handle/rule agreement — works at mid, ~11 px split at rest

- **Mid-scrub (03:14:17): split ≈ 2 px.** Handle (darker-red block on the fault band) **x577–623, y1587–1648, centre (600, 1617)**; ink rule (near-black vertical bar) **x593–612, centre ≈602**, running y1645–1760. The depth-ratio inversion (`playheadHandleX() = playheadX() × 2.05/2.2`, `RoomUiState.kt:1016`) is correct in direction and magnitude live. Down from Loop 6's 40 px.
- **Rest: split ≈ 11 px.** Handle centre (2072, 1625); rule (near-black bar below the ribbon) **x2050–2072, centre ≈2061**. The residual grows with |x|, consistent with the harness's horizontal scale error (§2). The harness asserts ≤ 5 px — but that assertion is **tautological on the model**: handle and rule screen-x are computed from the same `project()` with x/z ratios equal by construction, so it can never fail on the model. Only the live render can falsify it, and at rest it does, mildly (11 px vs the 5 px tolerance).
- **Handle is on the ribbon face at both positions** (screen centre y1617 mid / 1625 rest vs ribbon face centre ≈1609–1610). Loop 6's "below the face" defect is fixed. At mid it no longer occludes pay-gw (it rides above the hanging discs; harness asserts handle-vs-disc non-overlap, and the frames agree).

## 4. Cursor label — the note's claim is right; the brief's premise is wrong

- **Correction to the brief's premise:** "CONFIRMING ORDER" is **not** at x≈700–830 with the handle at x≈560. Measured red-text glyphs in `b15-mid.png`: **x679–779, y1665–1685**. Handle right edge is x623 → **gap 56 px** from the handle's near edge; 77 px from the handle/rule centre (600/602). The note's "~55 px from the handle" and "~0.09 m (≈65 px) from the rule" are essentially correct, and the harness's ≤ 150 px assertion passes live (56 px by its own centre-minus-half-widths definition). `cursorLabelX()` (`RoomUiState.kt:1065–1066`, 0.19 m offset) is implemented as described.
- **Caveat:** the label still sits **below the ribbon on the sofa** (y1670–1677), not on the ribbon face. It is x-docked to the travelling assembly, but it is still a caption below the ribbon rather than a cursor riding it. The clock pill is likewise offset: pill "03:14:17" is at **x762–815, y1735–1759, centre (788, 1747)** (crop-verified), while the rule is at x≈602 — a **~150 px horizontal gap by design** (0.28 m `PLAYHEAD_LABEL_OFFSET`). The note's "ink rule runs from the clock pill up into the handle" is true only of the *y-span*; visually the rule hangs free and the pill floats beside it. "One connected assembly" holds for handle+rule only.

## 5. AgentLiveStrip — works, wired to the real trace, in both frames

- `b15-mid.png`: strip under the "AGENT — LIVE" header shows **steps 2 and 3** ("2. 03:21:30 PULLED — L055 was C3's evidence, not C1's. C3 reduced to 1.0%." / "3. 03:14:20 TESTED — C2's evidence is real but weak: 4 lines, and db stayed ok."). `b15-done.png`: shows **steps 7 and 8** ("7. 03:21:30 VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21." / "8. 03:21:30 CONCLUDED — Investigation complete."). Both above the fold in the panel, below the floor-timeline slider.
- Code: `AgentLiveStrip` (`WarRoomPanel.kt:609–630`) is a pure view over `ui.agentSteps.takeLast(2)` — the same rows the full trace renders, so it cannot diverge; hidden until the agent has taken a step. Call site directly below the slider (`WarRoomPanel.kt:212`). This is the first build where the trace reads above the fold. Real wiring, verified live.

## 6. Rest pill / garbled strip — the strip is NOT fixed; the frontier-label hypothesis is falsified

- The strip is **still present in `b15-done.png` at the identical bbox x1053–1136, y1703–1719** (white-pixel count 932 vs 1151 in B14-done). The B14→B15 pixel diff in that region is *exactly* the cover-box footprint (x1104–1154 × y1662–1711) — i.e. the only change is the cover occluding the strip's right end. White-pixel drop 1151→932 is fully explained by that occlusion. The strip is absent in `b15-mid.png` (0 white px in the region), as in B14-mid.
- `frontierLabelText()` (`RoomUiState.kt:1164`) does return null while `fixApplying` (in addition to `fixVerified`), with test `frontierLabelHiddenDuringVerifyRamp` (`TimelineTest.kt:321`). The code change is real — but **the live frame falsifies the diagnosis**: the strip persists with the frontier label suppressed, so the strip is *not* (only) the frontier label. The note's own "honest gap" (§3) is confirmed: the source remains unidentified.
- The strip fix **cannot be fully assessed for content** because the misplaced cover box now hides the strip's right portion (x1106–1136, y1703–1711) — but its *presence* is confirmed, which is sufficient to say the fix did not land.
- The rest clock pill's own cleanliness could not be separately established from `b15-done.png` (no isolated legible "03:21:30" pill could be isolated by pixel analysis; the white bar at y1734–1771, x1700–2049 is not demonstrably the pill). The decisive point is the strip persists.

## 7. Test suite — count verified, pass claim unverified

- `@Test` annotations counted across `app/src/test/java/com/pico/warroom/*.kt`: **146 total** (RoomUiStateTest 31, TimeAxisTest 24, TimelineTest 19, RoomStateTest 14, AgentInvestigatorTest 10, GeneratorTest 9, ScorerTest 9, Wave2bTest 9, TriageStateTest 8, ForAgainstBarTest 6, RoomSnapshotTest 6, PainterResourceDrawableTest 1) — matches the note's "146/146". The four new tests named in the note exist (`frontierLabelHiddenDuringVerifyRamp`, `discCoverColourMatchesTheRibbonBehindIt`, the two rotation tests). Spot-read assertions match what the note says they assert.
- **The "146/146 pass" claim is UNVERIFIED as a run**: no build was executed in this review (per brief). The count is confirmed; the pass status is not.

## 8. Loop 5 9-conditions audit — only rotation moved

| Condition | Status | Evidence |
|---|---|---|
| v1.1 migration | **NOT moved** — still 1.0.0 | `app/build.gradle.kts:15–16`: `versionCode = 1`, `versionName = "1.0"` |
| `LEGACY_V1_PATTERNS` deletion | **NOT moved** — still present and used | `Model.kt:111` (map), `Model.kt:149, 155` (reads) |
| 3 generator templates | **NOT moved** — still 3 | `IncidentGenerator.kt:38`, `FaultTemplate.values()` — UPSTREAM_TIMEOUT, DB_POOL_EXHAUSTION, BAD_DEPLOY |
| Rotation test | **MOVED** — 2 tests added this round | `RoomUiStateTest.kt:435` (`rotationSurvivesAgentState_pausePreservesTraceAndResumeContinues`: 2 steps, cursor set, `pauseAgent()`, trace/run-id survive, cursor clears, `resumeAgent()` continues same run) and `:492` (`rotationCancelsVerifyAndLeavesStateConsistent`: `cancelVerify()` → neither applying nor verified → fresh verify starts cleanly). Caveat: both tests drive `pauseAgent()`/`cancelVerify()` directly — they do **not** test that a real config change / driver cancellation invokes them. That wiring exists in code (`AgentDriver` catch, `WarRoomPanel.kt:422–427`: `if (ui.agentRunning && !ui.agentPaused) ui.pauseAgent()`), but the wiring itself is untested. |
| Tap hook | **NOT moved** — present, unchanged in form | `tapBounds()` Logcat "WarRoomTap" bounds logger + semantics/testTag on `WarButton` (`WarRoomPanel.kt:1256–1293`); no test asserts it. No evidence of any change this round. |

## 9. Lifetime — agent completes in both frames; Build 12 fixes present

- Both frames show the agent run to completion: mid at 03:14:17 (crossed 2 of 6, C1 87.5%, ✓11 · ✕0, L055 excluded); done at FIX VERIFIED 03:21 (C1 "GRABBED — FIX SELECTED" 87.5%, RESET visible, room closing frame "FIX VERIFIED — CHECKOUT RECOVERING 03:21", "200 lines → 1 decision"). No FATAL visible; the app stayed alive across the run.
- `lamp_dot_pending.xml` is a proper `<vector>` drawable (20 dp, circle path) with the Build 10 crash documented in its header comment; referenced at `WarRoomPanel.kt:761`. `forAgainstSegments()` (`WarColors.kt:62–68`) omits zero sides (no `weight(0f)`), with an empty→TrackBg fallback at both call sites (`WarRoomPanel.kt:968`, `WarRoomRoom.kt:619`). Both Build 12 fixes are present in code. (Frozen files: no git repo in the VM tree, so untouched-ness could not be diff-verified; nothing in the code read contradicts the note's claim.)

## 10. Smooth scrub — stills cannot prove the glide; driver code is correctly wired

- **Stills cannot establish the glide** — this is unchanged and unchangeable from stills. The two frames show the playhead at two positions (mid x≈600, rest x≈2072) with the cursor label docked in x; that is consistent with a glide and with a jump. No video was supplied or reviewed.
- Driver code is correctly wired: `smoothScrubTo()` (`WarRoomPanel.kt:451–470`) ramps `scrubToFraction` over `SMOOTH_SCRUB_MS = 3500L` (`:472`) with per-frame guards (`agentRunning`, `!agentPaused`, run-id match, checked every frame) and 16 ms steps; rotation cancels it via `CancellationException` like every other driver step; the `AgentDriver` (`:356–430`) sets the cursor label before each scrub glide (`TESTING …` / `CONFIRMING ORDER`) and clears it on landing, and pauses (not crashes) on cancellation. "TESTING C3" appears in neither frame — the mid frame correctly shows "CONFIRMING ORDER" for the in-flight ConfirmCausalOrder step.

## 11. Technical 9/10 achievability — achievable, still blocked on four concrete items

Loop 6's achievability conditions, assessed against Build 15:

1. **Handle/rule agreeing at both scrub positions** — *nearly met*: 2 px at mid, ~11 px at rest (harness tolerance 5 px). Needs a small measured correction to the depth ratio at the right end (or acceptance that the live projection is not a perfect pinhole). Achievable in one iteration.
2. **Handle on the ribbon face / rest inside the 40 px margin** — *met*: on the face at both positions; rest right edge 2095, 65 px inside the frame. (But it now occludes the tick — see 3.)
3. **Disc identified and removed, or proven an emulator artefact with evidence** — *half met*: identified and proven (isolation, §1). Removal failed; the cover misses by 73 px. Fixable now that the live error is measured: re-place the cover from *live* pixel measurements (cover renders +29 px x, +73 px y from the model — shift the world position by the observed error and re-verify), or suppress it another way. Achievable, but it must be calibrated against the live render, not the harness model.
4. **Visible movement on the 9-conditions** — *one of four moved*: rotation test added. v1.1 migration and `LEGACY_V1_PATTERNS` deletion (the two large refactors) and the 3-template consolidation remain unmoved.

**Verdict:** Technical 9 is achievable — the path is now four concrete, measured fixes (live-calibrated cover placement; rest handle/rule split ≤ 5 px; de-occlude the rest tick, e.g. handle-vs-tick non-overlap asserted in the harness; v1.1 + shim deletion). None is architecturally blocked. But Build 15 does not meet 9, and the deeper lesson of this loop is a test-infrastructure one: **the harness validates its own projection model, not the live render** — its handle/rule assertion is tautological, its rest-handle numbers were 70 px off live, and it has no handle-vs-tick check. Until the harness is calibrated against live frames (or its assertions are checked against measured pixels), it will keep passing builds the frames falsify. That calibration gap is itself the largest remaining Technical risk.

## Corrections to the brief's premises (for the parent)

- The "red rectangle at x≈2110, partially cut off at the frame edge" in `b15-done.png` is **B14's** handle (x2119–2159). B15's rest handle is x2049–2095, fully in-frame.
- The cursor label is at **x679–779** (handle x577–623), gap **56 px** — not x700–830 vs handle x560 (~140 px). The note's ~55 px claim is correct.
- The red square's centre is **(1130, 1687)**, bbox x1106–1153 × y1663–1710 — ~73 px below the disc centre, not ~90 px, same conclusion.
- Grey-count reproduction: b15-mid/done **1508**, b14-done **1495** (my counting box is 52×55 = 2860 px; counts match the parent's to the pixel).
