# Loop 7 — Re-score Synthesis (Build 15)

- **Build judged:** 15, APK md5 `6c21cf13dba8fda24becbba28c54b738`, 146/146 tests (claimed)
- **Judges:** four fresh judges (none from Loops 1–6 or any timeline panel) — Innovation, Spatial, Technical, Polish
- **Frames judged:** `b15-mid.png` (agent at 03:14:17, crossed 2 of 6, C1 87.5% ✓11 · ✕0, L055 excluded, AgentLiveStrip steps 2–3, cursor "CONFIRMING ORDER") and `b15-done.png` (agent completed: FIX VERIFIED 03:21, C1 GRABBED — FIX SELECTED 87.5%, RESET visible, closing frame "FIX VERIFIED — CHECKOUT RECOVERING 03:21", "200 lines → 1 decision", AgentLiveStrip steps 7–8), compared against `b14-mid.png` / `b14-done.png`
- **Method:** every judge read the frames directly (2160×2158 native) and pixel-measured every geometric claim independently (PIL/numpy). No code or implementation-note claim was taken on trust.

## Scores — 30.5/40 by composition; judge-carried totals 30–30.5

| Criterion | Loop 6 | **Loop 7** |
|---|---|---|
| Innovation | 8 | **8.5** |
| Spatial | 7 | **7** |
| Technical | 8 | **8** |
| Polish | 7 | **7** |
| **Total** | **30 (composition)** | **30.5 by composition; judge-carried totals 30–30.5** |

**Stopping condition (9/10 everywhere) NOT met on any criterion.** Innovation rose half a point on the AgentLiveStrip and the real handle/rule unification; Spatial, Technical and Polish held. The composition total (30.5) is the Innovation judge's carried total; the other three judges each carried 30.

## Headline — the disc suppression failed live, and the fix added a second artefact

All four judges independently pixel-sampled the disc bbox (x1077–1128, y1587–1641, grey 138–152) and reproduced the parent's numbers exactly: **b15-mid 1508, b15-done 1508, b14-done 1495** (of 2754). The disc is unchanged from Build 14 — not reduced by a single pixel. It sits on the red ribbon face, centre ≈ (1102, 1614), immediately left of FAULT, in both frames.

The red cover box — the suppression attempt — is a **new defect, not a neutral miss**. Measured bbox x1106–1153, y1663–1710 (48×48 px), centre (1130, 1686–1687), colour (173, 61, 59) ≈ ribbon red. The disc spans y1587–1641; the square's top edge (y1663) is 22 px *below* the disc's bottom edge, and its centre sits ~72–73 px below and ~28 px right of the disc centre. Zero overlap. It renders as a free-floating red block on the grey sofa below the ribbon, in both frames, and it **occludes text**: a small white chip below the ribbon (Spatial: ≈x1030–1140, y1690–1730, right half and all text hidden) and the garbled strip's right portion (Technical: the only B14→B15 pixel change in the strip region is exactly the cover footprint).

The Technical judge diagnosed the root cause from the code: the harness projects the cover (world 0.024, 0.967, −1.7) to screen (1102, 1614) — exactly the disc — but live it lands at (1130, 1687). The harness's projection is **73 px out vertically at the cover's depth (z −1.7)**; its "±5 px" calibration only holds near its calibration points (centre, z −2.2). The cover's world position is exactly what the (wrong) model derives — a **calibration failure, not a placement typo**.

The disc identification itself stands: `disc-spike.png` (War-Room force-stopped, Stage Spike foreground) shows the same disc (grey count 1491, centre pixel (208, 208, 206)) — the emulator sofa's centre button, not a War-Room entity. The "identified and proven emulator artefact" half of Loop 6's condition is met; "removed" is not.

## What Build 15 genuinely fixed (convergent)

- **Handle/rule agreement at mid-scrub: FIXED.** Handle centre x≈600, rule centre x≈602–603 — split ~2–3 px, down from 40 px in Build 14. At mid-scrub the rule and handle are one "now" marker. The depth-ratio inversion (`playheadHandleX() = playheadX() × 2.05/2.2`) works live in direction and magnitude.
- **Handle in-frame at rest: FIXED.** B15 handle x2049–2095, y1603–1647 — fully in-frame, right edge 65 px inside the 2160 frame edge. B14's was x2119–2159, genuinely clipped. (See "Corrections to the brief" — the brief described B14, not B15.)
- **Handle no longer occludes pay-gw at mid-scrub.** Pay-gw chip sits fully left of the handle; in B14-mid the handle sat on top of it.
- **AgentLiveStrip: the one clear win.** "AGENT — LIVE" with the last 2 trace rows above the fold in both frames — mid: steps 2–3 (PULLED L055 / TESTED C2); done: steps 7–8 (VERIFIED / CONCLUDED). Legible, designed-in, wired to the real `agentSteps.takeLast(2)` (Technical: `WarRoomPanel.kt:609–630`, call site `:212`). First build where the agent's reasoning reads above the fold. Innovation's "single biggest conceptual gain since the ribbon itself."
- **FAULT, left tick, all six nodes, tie stagger: held.** FAULT white-on-red on the ribbon face; left "03:12" in-frame; all six node chips visible with the tie stagger reading; hollow never-flipped nodes visible.

## What is still broken (convergent)

- **Grey disc** — unchanged, pixel-identical, still the first thing a judge's eye lands on after the headline (Polish: "the highest-contrast element on the ribbon"). Now with a red-square companion stacked vertically beneath it.
- **Playhead is still not one travelling assembly.** Handle+rule are unified, but the clock pill floats ~150–185 px right of the rule (pill centre x≈788 vs rule x≈603; by design, 0.28 m `PLAYHEAD_LABEL_OFFSET`) and the cursor label "CONFIRMING ORDER" sits ~127–140 px centre-to-centre from the handle (x679–779 vs handle x577–623), below the ribbon on the sofa — a caption, not a rider. The note's "~55 px" is true only edge-to-edge (56–58 px). At mid-scrub the playhead is three separate floating elements, not one parented assembly. Down from three competing "now" markers (Loop 6) to two (handle+rule vs frozen disc), plus a detached pill.
- **Rest handle occludes the right tick — a regression vs B14.** In B15-done only "03:" of "03:21:30" is visible on the green ribbon; the handle (x2049–2095) sits on top of "21:30". In B14-done the full tick was legible. The tick label's centre essentially coincides with the handle's rest x. The harness never asserts handle-vs-tick non-overlap, which is how it slipped through.
- **Rest handle/rule split ~11 px at rest** (handle centre 2072, rule centre ~2061) — vs the harness's ≤5 px assertion. The residual grows with |x|, consistent with the harness's horizontal scale error (see below).
- **Rest pill / garbled strip NOT fixed.** The strip is still present in `b15-done.png` at the identical bbox x1053–1136, y1703–1719 (white-pixel count 932 vs 1151 in B14-done — the drop fully explained by the cover occluding its right end). `frontierLabelText()` does return null while `fixApplying`, but the live frame **falsifies the diagnosis**: the strip persists with the frontier label suppressed, so the strip is *not* (only) the frontier label. Its source remains unidentified. The rest clock time itself is clean ("03:21:30" legible on the floor strip's right end), but the strip body is still double-printed (#2/#3 texts overlapping, unreadable) and the small white pill below the ribbon centre still shows double-printed unreadable text, now half-covered by the red square. (Innovation and Technical disagree on whether the strip fix is "unverifiable" or "verifiably failed" — the strip's *presence* is confirmed in both readings; the fix did not land either way.)
- **C1 card bottom clipped in both frames — a regression.** The AgentLiveStrip consumed the card's vertical budget: mid frame, GRAB reduced to a red sliver and REJECT invisible (worse than B14-mid, where GRAB was fully visible and REJECT half-clipped); done frame, "✓48 · ✕2" sliced at the card's bottom edge, the L055 line and "+47 · 48" gone (fully visible in B14-done).
- **Zone divider** — still an unlabelled black slash at the red→green boundary (x≈1760–1782), semantically empty.
- **Word count 51/49 NOT supported** — clipped/garbled text in ≥4–5 places per frame (card clipping, #2/#3 strip overflow top and bottom, garbled pill, clipped tick, occluded chip text). "51" is a test artefact, not a frame fact. No judge endorses a count from these frames.
- **Trace rows** — AgentLiveStrip surfaces 2 rows above the fold, but the full 8-step trace is still below the fold (steps 1, 4, 5, 6 invisible in either frame).
- **Ribbon still a flat bar** — constant height, no vanishing point, no floor contact, stock living room, no content outside the frontal cone.
- **Smooth scrub NOT verifiable from stills** — all four judges state this explicitly. The frames prove the handle moved (x≈600 → x≈2071) and the agent's steps advance, but nothing about smoothness, easing, or the ~3.5 s ramp. The driver code is correctly wired (Technical: `smoothScrubTo()`, 3500 ms, per-frame guards, rotation → pause), but the glide needs video.

## Corrections to the brief's premises (all four judges, independently)

The parent's brief contained three errors, each caught by every judge:

1. **"Red rectangle at x≈2110, partially cut off at the frame edge" in b15-done describes Build 14, not Build 15.** B14-done handle: x2119–2159, clipped. B15-done handle: x2049–2095, fully in-frame, 65 px margin. Loop 7 *did* fix the rest-handle clipping.
2. **The cursor label is at x679–779 (handle x577–623), gap 56 px — not x700–830 vs handle x560 (~140 px).** The implementation note's "~55 px" claim is correct (edge-to-edge). Centre-to-centre it is ~127–140 px, which is the measure that matters for "riding the handle."
3. **The red square's centre is (1130, 1687), ~73 px below the disc centre** — not ~90 px. Same conclusion (misses entirely), different number.

The implementation note's coordinates are wrong in three further places (Innovation): handle "1985–2018" (actual 2048–2095); "ink rule runs from the pill up into the handle's centre" (pill centre 788 vs rule 603 — true only of the y-span); cover box suppressing the disc (disc unchanged, square 72 px low). Future notes should quote measured frame coordinates, not world-space offsets.

## Technical — harness advanced, 9-conditions barely moved

- **Harness validates its own projection model, not the live render.** Its handle/rule ≤5 px assertion is tautological (both sides computed from the same `project()` with x/z ratios equal by construction — it can never fail on the model; only the live render falsifies it, and at rest it does, mildly, 11 px vs 5 px tolerance). Its rest-handle numbers were 64–77 px off live; its ribbon ends are x158.5/x2001.5 vs live ≈x90/x2084–2095 — the horizontal scale (27.6 px/deg) underestimates the live field of view by ~8%, with error growing with |x|. It has no handle-vs-tick check. Until the harness is calibrated against live frames (or its assertions checked against measured pixels), it will keep passing builds the frames falsify. That calibration gap is the largest remaining Technical risk.
- **Tests: 146 `@Test` annotations counted, matching the claim** (RoomUiStateTest 31, TimeAxisTest 24, TimelineTest 19, RoomStateTest 14, AgentInvestigatorTest 10, GeneratorTest 9, ScorerTest 9, Wave2bTest 9, TriageStateTest 8, ForAgainstBarTest 6, RoomSnapshotTest 6, PainterResourceDrawableTest 1). **The "146/146 pass" claim is UNVERIFIED as a run** — no judge executed the suite.
- **Loop 5 9-conditions: only rotation moved.** Rotation test added (2 tests — they drive `pauseAgent()`/`cancelVerify()` directly, not via a real config change; the wiring itself is untested). v1.1 still 1.0.0, `LEGACY_V1_PATTERNS` still present and used, still 3 generator templates, tap hook unchanged.
- **Lifetime fine** — agent completes in both frames; both Build 12 crash fixes present in code (`lamp_dot_pending` vector, `forAgainstSegments` zero-side guard).
- **AGENTIC-WORKFLOW.md:** current as written (Build 14 verified live, Loop 6 scores, "six loops, twenty fresh judges") — but it will be stale the moment Loop 7 lands (seven loops, twenty-four fresh judges), and must be updated before submission.

## 9/10 achievability

- **Innovation (8.5) — achievable, blocked by execution not concept.** Loop 6's five conditions: disc suppression FAILED (source identified ✓, suppression ✗); one travelling assembly HALF (box+rule ✓, pill ✗, label ✗); box in-frame at rest ✓; stop occluding pay-gw ✓; video clip of the glide ✗ (not supplied). Remaining items are small and concrete: re-aim the patch onto the disc (or move the ribbon), dock pill + label to the rule/handle, supply a video clip, keep "03:21:30" legible at rest.
- **Spatial (7) — 9 NOT achievable on this architecture; 8 NOT reached.** Loop 6's three legibility conditions for 8: only the handle condition is met (on the ribbon, in-frame at rest). The disc is not removed or parented; the rest pill/strip is not un-garbled. Two new legibility defects appeared (square occluding a chip; handle occluding the right tick). 9 needs envelopment + an incident-specific backdrop + true floor-plane perspective + a parented playhead — a room rebuild, not a patch. Ceiling on this architecture stays 8.
- **Technical (8) — achievable, blocked on four concrete items.** Live-calibrated cover placement (re-place from *live* pixel measurements — the cover renders +29 px x, +73 px y from the model — and re-verify by pixel sampling); rest handle/rule split ≤5 px (small measured correction to the depth ratio at the right end); de-occlude the rest tick (handle-vs-tick non-overlap asserted in the harness); v1.1 + shim deletion. None is architecturally blocked.
- **Polish (7) — achievable as a layout fix.** Loop 5's 7 conditions: 2 done (route clear of node chips; surface 2–3 trace rows), 1 half (inset rest position — in-frame but occludes the tick), 4 not done (disc; give strips room; un-clip REJECT; dock cursor label / fix rest-pill garble), 1 regressed (C1 card bottom clipped). The disc is the pacing item: its position is fixed and known to the pixel (x1079–1128, y1589–1639, identical across four builds), so a cover placed on those exact coordinates — **verified live by pixel sampling before claiming** — can work. A second unverified miss would cap Polish at 8.

## Single highest-leverage next fix

**Re-place the cover on the measured disc bbox and verify by pixel sampling from a live frame before claiming anything — and in the same pass, give the C1 card its vertical budget back and stop the rest handle short of the tick.**

Three things, one pass, all measured against live frames (not the harness model, which is 73 px out at the cover's depth and ~8% out horizontally):

1. **Disc:** place the cover on the measured disc bbox (x1079–1128, y1589–1639) — shift the world position by the observed live error (+29 px x, +73 px y from the model) — and verify by pixel-sampling the disc bbox from a live frame at two scrub positions before claiming suppression. If the cover cannot be landed, remove it (it is currently a second artefact) and move/resize the ribbon so the button is not on its face, or reframe so it is out of shot. Do not ship a video with the red square as it stands.
2. **Card budget:** the AgentLiveStrip pushed the C1 card down — GRAB is a sliver and REJECT invisible in mid, the evidence line sliced in done. Restore the card's vertical budget (shorten the panel's middle expanse or the strip) so GRAB, REJECT and the evidence line are fully visible in both frames.
3. **Rest handle vs tick:** stop the handle short of the "03:21:30" tick label (inset the ribbon end or dock the handle short of the tick) and assert handle-vs-tick non-overlap in the harness, so the rest position no longer eats the label it was just moved in-frame to protect.

Second priority: dock the clock pill to the rule and the cursor label to the handle (one travelling assembly), clean the rest strip (single-printed #2/#3 text — the frontier-label diagnosis is falsified, the source is still unidentified), and calibrate the harness against live frames. Third: a short video clip of the glide (stills cannot prove it), and update AGENTIC-WORKFLOW.md to Loop 7.

## Files

- `SYNTHESIS.md` (this file)
- `judge-innovation.md` — 30.5/40 (Innovation 8.5, Spatial 7, Technical 8, Polish 7)
- `judge-spatial.md` — 30/40 (Innovation 8, Spatial 7, Technical 8, Polish 7)
- `judge-technical.md` — 30/40 (Innovation 8, Spatial 7, Technical 8, Polish 7)
- `judge-polish.md` — 30/40 (Innovation 8, Spatial 7, Technical 8, Polish 7)

## Caveats

- Each judge scored only their own criterion; the 30.5/40 total is a composition (Innovation 8.5 from the Innovation judge + Spatial 7 + Technical 8 + Polish 7). The judges' carried totals (30–30.5) are the conservative reading.
- "146/146 tests pass" is the implementation note's claim in every report: the Technical judge counted 146 `@Test` annotations and verified the ones read assert what the note says, but no judge executed the suite.
- 0 FATALs / 30 s+ lifetime is the parent's live-verification report; no judge had logcat access.
- Smooth scrub (glide vs jump) is unverified by every judge — stills cannot establish it; it needs video.
- The parent's brief contained three factual errors (rest handle described as clipped at x≈2110 — that was B14; cursor label at x700–830 vs handle x560 — actual x679–779 vs x577–623; red square ~90 px low — actual ~73 px). All four judges independently corrected them from the frames; the synthesis uses the corrected numbers.
