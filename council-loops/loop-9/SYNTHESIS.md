# Loop 9 — Re-score Synthesis (Build 17, clean)

- **Build judged:** 17 (clean), APK md5 `3015d90f8a7a06e03ef310c2535f3775`, 13,157,560 bytes, versionCode 2 / versionName 1.1, 146/146 tests (claimed)
- **Judges:** four fresh judges (none from Loops 1–8 or any timeline panel) — Innovation, Spatial, Technical, Polish, each scoring ONLY their own criterion
- **Frames judged:** `b17-mid.png` (agent at 03:14:14, crossed 2 of 6, C1 87.5% ✓8 · ✕0, L055 excluded, AgentLiveStrip steps 2–3, cursor "CONFIRMING") and `b17-done.png` (agent completed: FIX VERIFIED 03:21, C1 GRABBED — FIX SELECTED 87.5%, RESET visible, closing frame "FIX VERIFIED — CHECKOUT RECOVERING 03:21", "200 lines → 1 decision", AgentLiveStrip steps 7–8), compared against `b16-mid.png` / `b16-done.png`
- **Clip judged:** `b17-glide.mp4` (44.55 s, 21,004,727 bytes, 851 frames, h264 2160×2158) — the Innovation judge measured handle x frame-by-frame (2 fps whole clip, 10 fps across both glides, 30 fps across the jump); the Spatial judge sampled it at 1 fps; the Technical and Polish judges verified the artefact exists
- **Method:** every judge read the frames directly (2160×2158 native) and pixel-measured every geometric claim independently (PIL/numpy); three judges md5-verified the APK copy (Spatial did not — no APK copy was in its evidence set). No code or implementation-note claim was taken on trust; code claims cite file + line.

## Scores — 34.5/40 by composition; judge-carried totals 33.0/40

| Criterion | Loop 8 | **Loop 9** |
|---|---|---|
| Innovation | 8.5 | **9.0** (+0.5) — **9/10 MET** |
| Spatial | 7.5 | **8.0** (+0.5) — ceiling reached |
| Technical | 8.5 | **9.0** (+0.5) — **9/10 MET** |
| Polish | 8 | **8.5** (+0.5) |
| **Total** | **32.5 (composition)** | **34.5 by composition; judge-carried totals 33.0** |

**Stopping condition (9/10 everywhere) NOT met on two criteria.** Innovation and Technical are now at 9.0 — the first criteria to reach 9. Spatial is at its architecture ceiling of 8 (9 confirmed NOT achievable on this architecture). Polish is at 8.5 with 9 achievable as layout work. All four judges carried 33.0/40 (each carrying the other three at Loop 8 values, except the Innovation judge who carried Spatial 7.5 — the Spatial judge's 8.0 is the binding number). The composition total (34.5) is the sum of the four binding criterion scores; the carried totals (33.0) are the conservative reading.

## Headline — the disc is off the face, the glide is proven, and two criteria hit 9

Build 17 is the first build where the Loop 8 headline fixes land live instead of being claimed, and the first build with a video clip as evidence. All four judges independently pixel-measured the same convergent facts:

- **Disc OFF the ribbon face — REAL, three ways verified.** Grey 138–152 strictly inside the band: **1507 → 0 px** in both frames (band y1660–1729, full width x90–2090, 0 at the disc's x-range too). The disc still exists — grey in its bbox 1572–1596/2860 depending on counting method (note: 1596; Innovation and Spatial: 1596; Technical: 1587; Polish: 1572 — method noise, not a real discrepancy), centre ≈ (1102, 1614), unchanged — but it now sits on the sofa with a **20–21 px gap** above the band, and the zoomed crop shows a grey circle with a white centre dot on visible cushion weave. Decisively, the clip's opening empty-room frame (t=0, no app running) shows the identical disc on the bedding — it is provably room furniture. Caveat, unanimous: it is gone from the face, not from the frame — it counts +89 grey px vs B16 (on red, the outer ring blended with the band), and it still draws the eye as a large grey circle directly above FAULT. Loop 8's condition was "disc gone from the ribbon face" — met literally and verified.
- **Smooth scrub — PROVEN, with one teleport.** Two monotonic eased ramps measured at 10 fps: glide 1 (t=13.7–17.2 s, 2069.5 → 609, ease-in-out, max step 104 px/0.1 s) and glide 2 (t=25.7–29.7 s, 1154 → 2069.5). But one genuine jump: **+612.5 px in a single frame at t≈25.67–25.70 s** (confirmed at 30 fps). It coincides with "C1 grabbed" → "Applying fix" (03:14:00 → 03:17:00), so it is semantically motivated — a state transition, narrated by the status line — but a viewer sees the playhead vanish and reappear mid-ribbon. The scrub is proven smooth; the clip contains one hard cut. The Innovation judge: the cheapest point on the board is to glide the re-target instead of teleporting.
- **Pill/label tracking — proven in video, static gaps unchanged.** At t=17.0 s the pill sits at handle +82 px, exactly its still-frame offset, and the glide frames show the label riding at the handle ("TESTING C2"). But the stills still show ~80 px pill-to-rule and ~83 px horizontal / ~113–116 px Euclidean label-to-handle, with no tether — and the vertical gaps **grew ~35–40 px** in this build (pill now 177.5 px below band centre vs 138; label-to-handle Euclidean ~116 px vs ~96). The RAIL_Y-derived offsets do not track the ribbon 1:1 in screen space. Handle/rule split improved to ~1 px at mid; at rest it is method-dependent (~3–5 px darkest-core vs ~10 px full-width geometric centre, unchanged from B16 — not a regression).
- **v1.1 + shim deletion — DONE, fully verified in code.** `LEGACY_V1_PATTERNS` survives only in two comments (Model.kt:19, 125); both `incident-4815.json` copies are format 1.1.0 with patterns embedded and byte-identical; `ScorerTest` asserts `"1.1.0"`, C1 82.9%/48, collapse 64/119/9/8; versionCode 2 / versionName 1.1 (build.gradle.kts:15–16). The GeneratorTest premise change is sound (in v1.1 identity is id+patterns, so stripping is required for the floor assertion).
- **#2/#3 mid cards — fixed.** The 4th line is gone; title + share + tally all fully inside the cards. The sliced-line defect is gone by construction.
- **Zone divider — GONE, unannounced.** 0 dark px at the red→green boundary vs 696 in B16-mid. The implementation note never mentions removing it. Small net win; the boundary is now only a colour change with a slanted edge, still unlabelled.
- **Held from Loop 8:** strip 0 white px both frames; red square gone (0 cover-red px below the ribbon); rest tick fully legible, ~41 px clear of the handle; C1 card restored (GRAB + REJECT in mid, "✓48 · ✕2" + evidence line in done); FAULT white-on-red; all six node chips visible, tie stagger reading; AgentLiveStrip steps 2–3 mid / 7–8 done above the fold.

## What is still broken (convergent)

- **Playhead still not one travelling assembly — and it stretched.** Handle+rule unified (~1 px mid), but the pill sits ~80 px off the rule and the label ~83 px horizontal / ~113–116 px Euclidean off the handle, at different heights, with bare sofa/floor between them and no visual tether. The RAIL_Y derivation moved everything down together, but the vertical separations grew ~35–40 px — the pill/label fall further behind with every ribbon move. The note's "moves as one assembly" is overstated; the note is honest that parenting is PARTIAL. This is now the single biggest remaining defect, named by all four judges in their 9-paths.
- **Node chips still sliced.** All six second lines ("down", "degraded", "ok" ×4) run to the chips' bottom edge in both frames; only top halves visible at 4×. Loop 8's "enlarge the node chips or drop their sliced second lines" was not attempted.
- **Done closing bar is a new wart.** The #2/#3 closing mirrors now exist in done (absent in B16) as a single 655×37–38 px bar (x1393–2048, y1757–1794) with ~5 px glyphs — half the mid cards' ~10 px. Legible zoomed 2×, marginal at native scale. The #3 mirror is markedly fainter than #2 (541 vs 68 title-row text px). The auth/db/shipping chips overlap the bar's top edge.
- **Rest rule still hangs** — 82 px below the closing bar's bottom edge into open rug (shorter than B16's ~131 px, same defect type). The black tab above the handle inside the band is the same black line as the rule below (identical x586–601), interrupted by the red handle — it reads coherently as one vertical line.
- **Word count 37/49 NOT supported.** The Polish judge's word-by-word floor-scene count is **36 mid / 45 done** vs the note's 37/36/49. The note's "37 at mid-scrub" contradicts its own "36 with CONFIRMING" for the same frame (the mid frame has the CONFIRMING cursor; adding a word cannot reduce the count). The done 49 is 4 short — exactly the panel's "FIX VERIFIED 03:21" (3) + "RESET" (1), suggesting panel words leaking into the count. And "every counted word is now legible" is false: 6 sliced node-chip words per frame.
- **Clip opens on a "STAGE SPIKE" debug panel** — the first seconds show the debug harness ("Tap ENTER THE ROOM…"), not the incident. A presentation wart for demo material; it does not affect the still-frame score.
- **Ribbon still a flat bar** — constant 70 px height, no vanishing point, no floor contact, stock living room, nothing outside the frontal cone. Floor cards are screen-parallel billboards. The lower position helps legibility and tightens the composition toward the floor cards, but the band's bottom edge now cuts across the cushion/table transition with no contact shadow — it reads more like a HUD element pasted over the room than a thing in it.
- **Trace rows** — AgentLiveStrip surfaces 2 rows above the fold, but the full 8-step trace is still below the fold (steps 1, 4, 5, 6 invisible in either still).
- **No new conceptual execution this loop** — the score rises because the execution now matches a concept that was already strong, not because the concept grew.

## Technical — 9 met, but the score sits at the bar's edge

- **Tests: 146 `@Test` annotations counted, matching the claim** (same distribution as Loop 8). **The "146/146 pass, 0 failures, 0 skipped" claim is UNVERIFIED as a run** — no judge executed the suite; it rests solely on the Mac build record. Same caveat as every prior loop.
- **Loop 8's four items for 9 — audit:** (1) v1.1 + shim deletion MET; (2) disc — reframe/move ribbon MET; (3) explain the verified-depth mirror garble NOT met; (4) video clip of the glide MET as an artefact (smooth-motion content is Innovation's call, and it is proven). Three of four met; Loop 8's bar said "(1)+(2) alone would reach 9". Both are met. Hence 9.0.
- **Two render-pipeline behaviours remain unexplained:** the verified-depth mirror garble (clean at z −2.2 mid-run, garbled at z −3.0 once verified — the comment at WarRoomRoom.kt:198–201 still only describes the symptom) and the cover depth miss (z −1.0 rendered at the right x/y but occluded nothing). Both are sidestepped by verified fixes (hide-on-verify; removal) rather than explained.
- **Harness calibration is stale — confirmed, and now measurably so.** TimelineTest.kt:457–493 still uses vertical 33.7 px/deg, horizon 1138, unchanged since the Build 8 frame. The ribbon move proved it overestimates (58 px actual vs 76–100 px predicted for 0.09 m). It still caught all three cascade collisions this loop, so it remains useful — but its vertical calibration was NOT re-derived for the new depth. The handle/rule ≤5 px assertion remains tautological (both sides from the same `project()`), though disclaimed.
- **Loop 5 9-conditions:** v1.1 + shim deletion DONE this loop. Still unmoved: 3 generator templates; rotation tests still drive `pauseAgent()`/`cancelVerify()` directly (real config-change wiring untested); tap hook unchanged (explained away by auto-start).

## Corrections to the brief's / note's numbers (convergent across judges)

1. **Band y1660–1729** (note: y1659–1730). 1 px at each edge — threshold noise. Immaterial.
2. **Disc gap 21 px** (note/parent: 20 px). Trivial.
3. **Disc grey count is method-sensitive:** 1572–1596 across defensible methods (note: 1596; Innovation + Spatial: 1596; Technical: 1587; Polish: 1572). The rise from Loop 8's 1508 is expected, not a disc change: in Build 16 the band still covered the disc's lower rows inside the bbox; now the full sofa button shows. Future notes should state the counting method alongside the number.
4. **Word count 37/49 NOT supported.** Verified floor-scene counts are 36 mid / 45 done (Polish, word-by-word). The note's "37 at mid-scrub" contradicts its own "36 with CONFIRMING" for the same frame.
5. **"Moves as one assembly" overstated.** Horizontal separations unchanged (80/83 px); vertical separations grew ~35–40 px (Polish §4).
6. **Done closing-bar position:** x1393–2048, y1757–1794 (brief said y1800–1830 — ~35–40 px off in y).
7. **Rest handle/rule split is method-dependent:** ~3–5 px darkest-core vs ~10 px full-width geometric centre (Spatial §4). Both methods agree it is unchanged from B16 — not a regression — but the ≤5 px tolerance claim at rest rests on the core method.
8. **Label "~82 px" is the horizontal offset only;** Euclidean centre-to-centre is ~113 px (dx 80.3, dy 80.2). Same for the pill: 80 px is the perpendicular distance to the rule line.
9. **"Red below ribbon 0" is true for cover-red only, not literally.** Loose-tolerance red px below the band are the legitimate red "CONFIRMING" label (mid, 253 px) and the handle's bottom edge extending 4 px below the note's own 1730 band bottom (done, 3 px).
10. **Zone divider removal is unmentioned in the note** — it is gone (0 dark px at the boundary vs 696 in B16-mid).
11. **"Mid-frame NOT screenshot-verified by this round" (note) is out of date** — the parent verified b17-mid, and the Innovation judge verified it independently.
12. **Confirmed as stated:** APK md5 + 13,157,560 bytes (three judges); clip 44.55 s / 21,004,727 bytes; strip 0 both frames; rest handle x2049–2095; C1 budget restored; AgentLiveStrip steps 2–3 / 7–8 above the fold; ribbon moved down 84 px total.

## 9/10 achievability

- **Innovation (9.0) — MET.** Beyond 9: (1) glide the fix-application re-target (the single teleport at t≈25.7 s — the cheapest point on the board); (2) close the ~83 px pill/label gaps or tether them; (3) new conceptual execution, not defect-removal — e.g. the full 8-step trace visible, or a rival-elimination display that shows C2/C3 being crossed out live as their evidence fails.
- **Spatial (8.0) — 9 NOT achievable on this architecture; ceiling 8, now reached.** 9 needs envelopment + incident-specific backdrop + true floor-plane perspective + a parented playhead — a room rebuild, not a patch. For 8.5: parent the playhead (gaps <40 px or a visible tether) and bring the closing mirrors up to a readable size.
- **Technical (9.0) — MET.** To hold 9: re-derive the harness vertical calibration from a live Build 17 frame (the 58-vs-76–100 px miss is now a known, quantified error). Toward 9.5+: explain the garble mechanism or prove by construction it cannot recur; close one Loop 5 leftover (a real config-change rotation test, or a fourth generator template). What would pull it back to 8.5: any next-loop change that relies on the uncalibrated harness as sole verifier for a tight placement, or a regression of the strip/handle fixes.
- **Polish (8.5) — achievable as layout work, no architecture change.** (1) Parent the playhead (mandatory) — a leader line, shared chip, or centre-to-centre distances under ~40 px, AND re-base the RAIL_Y derivation so the pill/label track the ribbon 1:1 in screen space instead of stretching a further ~40 px per move; (2) node chips +8–10 px height or drop the second lines; (3) done closing bar ~55–60 px height (or two separate cards, as in mid) with matched #3 contrast, chips clear of the bar's top edge; (4) end the rest rule at the closing bar's bottom edge. Any three of the four, with (1) mandatory, would reach 9.

## Single highest-leverage next fix

**Parent the playhead with a real tether and re-based offsets, in the same pass as the node-chip height and the done-bar height — and glide the fix-application re-target.**

All four judges converge on the playhead as the single biggest remaining defect: it is the one item on every judge's 9-path (Innovation's condition 2, Spatial's 8.5 path, Technical's hold-9 context, Polish's mandatory item 1). The tether must come with re-based offsets, or the next ribbon move stretches it again. In the same pass: node chips +8–10 px (or drop the second lines) and the done bar at ~55–60 px with matched #3 contrast. Second: glide the 03:14:00 → 03:17:00 re-target (one-line animation change, the cheapest point on the board) and re-derive the harness vertical calibration from a live Build 17 frame. Third: open the glide clip inside the incident, not on the STAGE SPIKE debug panel.

Do not let the playhead block shipping: two criteria are at 9, Spatial is at its ceiling, and the frames are visibly cleaner than Build 16. But the frames are still not clean — a 9/10 key frame has no visible glitch, and these have four small-but-visible ones.

## Files

- `SYNTHESIS.md` (this file)
- `judge-innovation.md` — 9.0/10, carried 33.0
- `judge-spatial.md` — 8.0/10, carried 33.0
- `judge-technical.md` — 9.0/10, carried 33.0
- `judge-polish.md` — 8.5/10, carried 33.0
- AGENTIC-WORKFLOW.md updated to the Loop 9 outcome (nine loops, thirty-two fresh judges) at `~/workspace/hackathon-ideation/pico-space-program/AGENTIC-WORKFLOW.md`

## Caveats

- Each judge scored only their own criterion; the 34.5/40 total is a composition (Innovation 9.0 + Spatial 8.0 + Technical 9.0 + Polish 8.5). The judges' carried totals (33.0) are the conservative reading.
- "146/146 tests pass, 0 failures, 0 skipped" is the implementation note's claim: the Technical judge counted 146 `@Test` annotations and verified the ones read assert what the note says, but no judge executed the suite.
- 0 FATALs / 35 s+ lifetime is the parent's live-verification report; no judge had logcat access.
- The Innovation judge's run recorded one failed exec (exit code 1); the report is complete and its measurements are internally consistent, but the failed command is unidentified in the record.
- The Spatial judge did not re-verify the APK md5 (no APK copy in its evidence set); the score rests on the frames and clip.
- Glide smoothness was measured frame-by-frame by the Innovation judge (2 fps whole clip, 10 fps across both glides, 30 fps across the jump); the Spatial judge sampled at 1 fps (positions/travel verified, frame-to-frame smoothness not assessed by that sample).
- The rest handle/rule split is method-dependent (darkest-core ~3–5 px vs full-width geometric centre ~10 px); both methods agree it is unchanged from B16.
- The parent's brief contained eleven small factual errors (band y-range, gap 20 vs 21 px, disc count method, word count, "one assembly", closing-bar y, rest split, label distance, "red below ribbon 0", zone-divider removal unmentioned, note's "mid-frame not verified" out of date). All four judges independently corrected them from the frames; the synthesis uses the corrected numbers.
