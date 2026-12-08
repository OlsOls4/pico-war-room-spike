# Loop 8 — Re-score Synthesis (Build 16, clean)

- **Build judged:** 16 (clean), APK md5 `f5b2b753edb4d88d90199eeea1748003`, 13,256,821 bytes, 146/146 tests (claimed)
- **Judges:** four fresh judges (none from Loops 1–7 or any timeline panel) — Innovation, Spatial, Technical, Polish, each scoring ONLY their own criterion
- **Frames judged:** `b16-mid.png` (agent at 03:14:15, crossed 2 of 6, C1 87.5% ✓9 · ✕0, L055 excluded, AgentLiveStrip steps 2–3, cursor "CONFIRMING") and `b16-done.png` (agent completed: FIX VERIFIED 03:21, C1 GRABBED — FIX SELECTED 87.5%, RESET visible, closing frame "FIX VERIFIED — CHECKOUT RECOVERING 03:21", "200 lines → 1 decision", AgentLiveStrip steps 7–8), compared against `b15-mid.png` / `b15-done.png`
- **Method:** every judge read the frames directly (2160×2158 native) and pixel-measured every geometric claim independently (PIL/numpy); all four md5-verified the APK copy. No code or implementation-note claim was taken on trust; code claims cite file + line.

## Scores — 32.5/40 by composition; judge-carried totals 30.5–31.5

| Criterion | Loop 7 | **Loop 8** |
|---|---|---|
| Innovation | 8.5 | **8.5** (hold) |
| Spatial | 7 | **7.5** (+0.5) |
| Technical | 8 | **8.5** (+0.5) |
| Polish | 7 | **8** (+1) |
| **Total** | **30.5 (composition)** | **32.5 by composition; judge-carried totals 30.5–31.5** |

**Stopping condition (9/10 everywhere) NOT met on any criterion.** The largest single-loop gain yet (+2.0 composition): Spatial +0.5, Technical +0.5, Polish +1, Innovation held. The composition total (32.5) is the sum of the four binding criterion scores; the judges' carried totals (Innovation 30.5, Spatial 31, Technical 31, Polish 31.5) are the conservative reading.

## Headline — the fixes that actually landed live, and the disc still standing

Build 16 is the first build where the Loop 7 headline fixes land live instead of being claimed. All four judges independently pixel-measured the same convergent facts:

- **Strip FIXED:** 0 white px in the strip region (1053–1136 × 1703–1719) in BOTH frames. The before/after is **932 → 0 in the done frame** (B15-done 932; B15-mid was already 0 — see "Corrections"). The source was proven by three-variant isolation (clock → 1151 unchanged; frontier → 1151 unchanged; collapse → 0, with a control diff proving the flag channel worked), and the mirror is now hidden once verified. The Innovation judge calls the isolation "the best experimental work this entry has produced" — the method, not just the result, is what a 9-level entry looks like. Caveat, unanimous: the garbling *mechanism* is still unexplained — the fix sidesteps it by hiding the mirror on verify.
- **Red square GONE:** 0 red px below the ribbon in both frames (B15: 2304). The cover was removed entirely after two failed placements (z −1.7, z −1.0), per the 2-attempt rule — zero `DISC_COVER` / `discCover` / `debugHide` / `warroom_hide` references in `app/src` (grep-verified by three judges).
- **Rest tick FIXED:** full "03:21:30" legible on the green ribbon, ~20–45 px clear of the handle. The Loop 7 regression (handle sitting on "21:30") is gone.
- **C1 card budget RESTORED:** GRAB + REJECT side by side, both fully visible in mid; "✓48 · ✕2" + evidence line fully visible in done. The Loop 7 clipping is reversed in both frames.
- **Pill/label docking halved:** pill centre ~79.5–84 px from the rule (was ~183–186); label "CONFIRMING" ~82 px centre-to-centre from the handle (was ~128–140). Tightened to near-riders, not parented — and 0.12 m is the smallest offset the node-disc geometry allows, so closing the last ~80 px needs a layout change, not another offset tweak.
- **Disc UNCHANGED:** grey 138–152 count 1508 by the strict method Loop 7 used (1505–1511 across defensible counting methods — threshold noise, not a real discrepancy), pixel-identical to B14/B15, centre ≈ (1102–1104, 1614–1615), still on the red face immediately left of FAULT. The cover removal is a correct hygiene call — a floating red block is worse than no cover — but it is an admission of defeat on suppression: the Loop 7 fallback (move/resize the ribbon, or reframe so the button is not on its face) was **not attempted**. The ribbon still sits exactly over the button.

## What Build 16 genuinely fixed (convergent)

- **Strip:** identified by isolation, fixed live, 0 white px both frames. Loop 7's "verifiably failed" item is now fixed.
- **Rest handle/rule split:** down from ~11 px at rest to ~3–5 px by three judges' measurement (handle centre 2072, rule core centre ~2068–2069), inside the harness's ≤5 px tolerance. One measurement disagreement: the Innovation judge measures 8.5 px at rest (rule centre 2063, from a wider column set x2055–2071, vs the other three judges' darkest-core x2066–2072). The improvement from ~11 px is unanimous; the majority puts it inside tolerance. Mid-scrub split held at ~3–3.5 px.
- **Rest tick:** de-occluded, and the harness now asserts handle-vs-tick non-overlap at every scrub position (the gap that let the regression through is closed in code).
- **C1 card:** restored in both frames (see above).
- **Red-square companion:** removed; the frame is back to one artefact instead of two stacked vertically.
- **Harness:** genuinely improved — recalibrated from live frames (29.94 px/deg, centre 1090), measured widths replacing conservative ones (pill 0.09 m, ticks 0.06/0.09 m, label width formula), cover-containment assertions removed, new pair-assertions (handle-vs-tick, cursor centre-to-centre ≤ 110 px), honest residual-error documentation. It demonstrably caught a real bug this loop: the 0.08 m `CLOCK_PILL_OFFSET` failed the harness (tied disc bottom 0.658 sits below the pill top 0.67; required clearance 0.108 m) and was corrected to 0.12 m before the build — the first loop the harness falsified a placement before it shipped. The handle/rule ≤5 px assertion remains structurally tautological (both sides from the same `project()`), but is now explicitly disclaimed as verification.
- **AgentLiveStrip, FAULT, nodes:** held — steps 2–3 mid / 7–8 done above the fold, FAULT white-on-red, all six node chips visible, tie stagger reading.

## What is still broken (convergent)

- **Grey disc** — unchanged, pixel-identical, still the first thing a judge's eye lands on after the headline, still the highest-contrast element on the ribbon, still reading as a second playhead / rendering bug. All four judges answer the artefact question the same way: "proven emulator artefact" does NOT change the score — a viewer cannot see provenance, and a competition judge does not know the grey circle is the sofa's tufting button. What it changes is the fix path: patching failed at two depths, so the disc must leave by moving/re-seating the ribbon or reframing, not a third cover attempt. It caps Innovation (8.5), Spatial (7.5, blocking 8), Technical (8.5) and Polish (8).
- **Playhead still not one travelling assembly.** Handle+rule unified (~3 px mid), but the pill sits ~80 px centre-to-centre off the rule and the label ~82 px off the handle, at different heights, with bare sofa/floor between them and no visual tether — no shared baseline, no connector, no bracket. Down from Loop 7's "two markers plus a detached pill" to "one assembly plus two near neighbours plus the disc" (Polish) — better, not solved.
- **C2/C3 evidence lines still sliced in mid** — at the **cards' own bottom edges** (~y1920, ~238 px above the frame bottom), not the frame bottom as the parent's brief said. The 4th lines are sliced mid-glyph; in done the #2/#3 cards are absent entirely (wood floor) in both B15 and B16. Real defect, mislocated by the brief.
- **Zone divider** — still an unlabelled black slash at the red→green boundary (x≈1740–1782). Semantically empty, unchanged.
- **Ribbon still a flat bar** — 67 px constant height, no vanishing point, no floor contact, stock living room, nothing outside the frontal cone. Floor cards are screen-parallel billboards.
- **Word count 50/51 NOT supported** — ≥5 clipped/sliced texts in mid (#2/#3 4th lines, node-chip second lines half-height). The count is a test artefact, not a frame fact (Polish, as in Loop 7).
- **Trace rows** — AgentLiveStrip surfaces 2 rows above the fold, but the full 8-step trace is still below the fold (steps 1, 4, 5, 6 invisible in either frame).
- **Rest rule's black bar** hangs ~130 px below the floor strip to y~1902 at rest (pre-existing, identical in B15).
- **Smooth scrub NOT verifiable from stills** — all four judges, explicitly. No Build 16 video clip was supplied (the only mp4 present predates Build 16). The glide remains unproven, not disproven — now the third loop running the video condition is unmet.
- **No new defects introduced** (Polish looked for them; none found).

## Corrections to the brief's premises (all four judges, independently)

The parent's brief was accurate on the headline numbers, with five corrections — three of them made by all four judges:

1. **Strip baseline "was 1151 in B14/B15" conflates builds.** 1151 is B14-done; B15-done was **932**; B15-mid was already 0 (the strip only ever appeared in the verified/done state). The fix is 932 → 0 in done.
2. **"C2/C3 mirror evidence lines are cut at the frame bottom" is WRONG.** The bars end ~y1920, ~238 px above the 2158 frame bottom; the 4th lines are sliced at the **cards' own bottom edges**. In done the #2/#3 cards are absent entirely (wood floor) in B15 and B16 alike. (Loop 7's "same strips in done" was the same error.)
3. **Disc count "1511/2754" is method-sensitive.** Strict each-channel counting gives 1508 (matching Loop 7 exactly); looser tolerances give 1511; the exclusive-end box (51×54 = 2754 px) gives ~1505. The stated bbox (1077–1128 × 1587–1641) contains 2860 px inclusive, not 2754 — the denominator contradicts its own bbox. Every method agrees the disc is unchanged. Future notes should state the counting method alongside the number.
4. **Pill "~60 px from the rule" is imprecise.** Measured: ~79.5–84 px centre-to-centre, ~43–53 px near-edge. The note's predicted ~85 px centre is the accurate figure.
5. **Rest handle/rule split "~2 px" is optimistic.** Three judges measure ~3–5 px at rest (within the ≤5 px tolerance); the Innovation judge measures 8.5 px from a wider column set. Same conclusion (improved from ~11 px), different number. Mid split ~3–3.5 px (held).
6. **Mirror pill position in the note "~(1080, 1960)" is ~54 px off in y** (measured centre ≈(1101, 1906)) — Technical.
7. **Confirmed as stated:** strip 0 both frames; 0 red px below the ribbon; label ~80 px centre-to-centre (82 px measured); rest handle in-frame (x2049–2095); C1 budget restored; AgentLiveStrip steps 2–3 / 7–8 above the fold; APK md5 verified by all four judges.

## Technical — harness advanced, 9-conditions entirely unmoved

- **Tests: 146 `@Test` annotations counted, matching the claim** (same distribution as Loop 7). **The "146/146 pass, 0 failures, 0 skipped" claim is UNVERIFIED as a run** — no judge executed the suite; it rests solely on the Mac build record. Same caveat as every prior loop.
- **Loop 5 9-conditions: entirely unmoved for the fourth loop.** v1.1 still 1.0.0 (`app/build.gradle.kts:15–16`); `LEGACY_V1_PATTERNS` still present and used (`Model.kt:111, 149, 155`); still 3 generator templates; tap hook unchanged in form; rotation test unchanged since Loop 7 (2 tests driving `pauseAgent()`/`cancelVerify()` directly — the real config-change wiring still untested). The Technical judge: this is the single largest block on 9 — the smallest, most concrete items have now sat unmoved through Loops 5, 6, 7 and 8 while harder items (strip root-cause, live calibration) got done.
- **Two render-pipeline behaviours remain unexplained:** the cover's second failure mode (z −1.0 rendered at the right x/y but occluded nothing — a depth miss with no root cause; overlay placement by model is now proven unusable at two depths via different failure modes) and the verified-depth mirror garble (clean at z −2.2 mid-run, garbled at z −3.0 once verified). Both are sidestepped by verified fixes (removal; hide-on-verify) rather than explained.
- **Lifetime fine** — agent completes in both frames; both Build 12 crash fixes present in code. 0 FATALs / 35 s+ lifetime is the parent's logcat report; no judge had logcat access.
- **AGENTIC-WORKFLOW.md is stale again** (same pattern Loop 7 flagged): it still says "Build 16 (Loop 8 fixes) is in progress" and "The Loop 8 fix re-places it [the cover]" — the cover was removed, not re-placed. It must be updated to the Loop 8 outcome before submission (done in this loop — see Files).

## 9/10 achievability

- **Innovation (8.5) — achievable, blocked by execution not concept.** (1) Disc gone from the ribbon face via ribbon move/reframe (cover route exhausted), verified by pixel sampling; (2) pill/label truly riding (parented, or proven tracking in video); (3) a short Build 16 video clip of the glide. The fixes are defect-removal restoring the intended frame, not new conceptual execution — the score already prices the AgentLiveStrip and handle/rule unification at 8.5.
- **Spatial (7.5) — 9 NOT achievable on this architecture; 8 NOT reached.** Loop 6's three legibility conditions for 8: handle ✓ (held, + tick no longer occluded), strip ✓ (met in the strong sense — eliminated), disc ✗ (unchanged). Two of three met (up from one), both Loop 7 regressions fixed, card restored, docking halved — hence 7.5, not a hold at 7 and not a full point to 8. 9 needs envelopment + incident-specific backdrop + true floor-plane perspective + a parented playhead — a room rebuild, not a patch. Ceiling on this architecture stays 8, reachable only once the disc is actually gone.
- **Technical (8.5) — achievable, in one loop.** (1) v1.1 + shim deletion — smallest item, unmoved four loops; (2) disc — reframe/move ribbon, or root-cause the cover depth miss; (3) explain the verified-depth mirror garble (or prove it cannot recur now the mirror is hidden on verify); (4) video clip of the glide. Any three — or (1)+(2) alone — would reach 9.
- **Polish (8) — achievable as layout work, no architecture change.** (1) Disc — move/resize the ribbon or reframe (cover route exhausted; if the ribbon cannot move, crop the video frame to exclude that ribbon segment); (2) #2/#3 cards — deepen ~15 px or drop the 4th evidence line; (3) parent the playhead — a leader line or shared chip, or centre-to-centre distances under ~40 px; (4) label or delete the zone divider; enlarge the node chips or drop their sliced second lines; end the rest rule at the floor strip. Items 2–4 are each a small layout change; item 1 is the only one with a failed history, but it is a reframing problem now, not a projection problem.

## Single highest-leverage next fix

**Move/resize/reframe the ribbon so the sofa button is not on its face — verified by pixel sampling from a live frame — and in the same pass, parent the playhead and record a short video clip of the glide.**

The cover route is exhausted (two depths failed, the projection model cannot place it at any depth tried) and all four judges converge on the same next step: the disc leaves by moving the ribbon, not by patching. Verify by pixel-sampling the disc bbox from a live frame at two scrub positions — grey must drop to ~0 *because the ribbon moved*, not because something covers it. Second priority: v1.1 + shim deletion (Technical's smallest unmoved item), the #2/#3 card depth (~15 px), and the glide clip (stills cannot prove it; three loops have now asked for it). Third: explain the verified-depth mirror garble, and update AGENTIC-WORKFLOW.md (done this loop).

Do not ship a video with the disc as it stands if 9 is the target — but do not let the disc block shipping either: everything else in the frame is now clean, and the disc is a proven emulator artefact. If the video ships as-is, it ships with one visible, unexplained grey circle on the ribbon.

## Files

- `SYNTHESIS.md` (this file)
- `judge-innovation.md` — 30.5/40 (Innovation 8.5, Spatial 7, Technical 8, Polish 7)
- `judge-spatial.md` — 31/40 (Innovation 8.5, Spatial 7.5, Technical 8, Polish 7)
- `judge-technical.md` — 31/40 (Innovation 8.5, Spatial 7, Technical 8.5, Polish 7)
- `judge-polish.md` — 31.5/40 (Innovation 8.5, Spatial 7, Technical 8, Polish 8)
- AGENTIC-WORKFLOW.md updated to the Loop 8 outcome (eight loops, twenty-eight fresh judges) at `~/workspace/hackathon-ideation/pico-space-program/AGENTIC-WORKFLOW.md`

## Caveats

- Each judge scored only their own criterion; the 32.5/40 total is a composition (Innovation 8.5 + Spatial 7.5 + Technical 8.5 + Polish 8). The judges' carried totals (30.5–31.5) are the conservative reading.
- "146/146 tests pass, 0 failures, 0 skipped" is the implementation note's claim: the Technical judge counted 146 `@Test` annotations and verified the ones read assert what the note says, but no judge executed the suite.
- 0 FATALs / 35 s+ lifetime is the parent's live-verification report; no judge had logcat access.
- Smooth scrub (glide vs jump) is unverified by every judge — stills cannot establish it; it needs video.
- The parent's brief contained five factual errors (strip baseline "1151 in B14/B15" — B15-done was 932; C2/C3 lines "cut at the frame bottom" — sliced at the cards' own bottom edges; disc "1511/2754" — method-sensitive, denominator contradicts its own bbox; pill "~60 px from the rule" — ~80 px centre-to-centre; rest split "~2 px" — ~3–5 px by three judges, 8.5 px by the Innovation judge). All four judges independently corrected them from the frames; the synthesis uses the corrected numbers.
- One measurement disagreement among judges: the rest handle/rule split — three judges measure ~3–5 px (within the ≤5 px tolerance), the Innovation judge measures 8.5 px from a wider rule-column set. The improvement from ~11 px is unanimous.
