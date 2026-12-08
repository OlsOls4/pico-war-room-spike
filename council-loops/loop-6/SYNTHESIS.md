# Loop 6 — Synthesis (Build 14, Fault Ribbon repair)

**Build scored:** Build 14, APK md5 `fb3a21a08c7a927af8b693393988c412`, 142/142 tests (per the implementation note; no judge re-ran the suite).
**Judges:** four fresh judges (none from Loops 1–5 or the timeline panels), one per criterion, each scoring only their own criterion and carrying Loop 5 consensus for the other three.
**Frames:** `b14-mid.png` (agent at 03:14:13, "CONFIRMING ORDER") and `b14-done.png` (agent completed, "FIX VERIFIED 03:21"), both 2160×2158, vs `b13-mid/done.png` and `b8-panel.png`.

## Scores

| Criterion | Loop 4 | Loop 5 | **Loop 6** |
|---|---|---|---|
| Innovation & Creativity | 7 | 7–8 (mean 7.3) | **8** |
| Spatial Experience Design | 6–7 (mean 6.3) | 6–7 (mean 6.5) | **7** |
| Technical Implementation | 8 | 8 (mean 7.8) | **8** |
| Polish & Presentation | 6–7 (mean 6.7) | 6–7 (mean 6.3) | **7** |
| **Total** | **27–29 (mean 28)** | **27–29 (mean 28)** | **30/40 by composition; judge-carried totals 28–29** |

**Stopping condition (9/10 everywhere) NOT met on any criterion.** This is the first loop the total has moved (28 → 30 by composition of the four fresh criterion scores; the judges' carried totals are 28, 28.6, 28.8, 28.8). Innovation, Spatial and Polish each rose a half-step; Technical held at 8. The composition caveat matters: each criterion was scored by a different fresh judge, so 30 is a composite, not four judges scoring the whole entry — but the direction is consistent across all four narratives, and no criterion fell.

## Headline — Loop 5's diagnosis was wrong; the disc was never the ring

All four judges independently verified the grey disc persists, pixel-identical, in both Build 14 frames. The Technical judge went further and re-diagnosed it from the code, and that re-diagnosis is the most important finding of this loop:

- **The ring entity is genuinely gone from the code.** No `createCylinder` anywhere in `app/src/main/java/` (grep: 0 hits). The scene graph has exactly four box meshes (ribbon segments, ink rule, playhead handle, zone divider) and four `ModelEntity` creations. No cylinder, sphere, or disc entity exists in the app. The implementation note's claim "the ring entity is gone outright" is **true in code**.
- **But the disc was never the ring.** Pixel sampling (grey 138–152): the disc is a ~48×47 px grey circle, centre ≈ (1102, 1614), with a near-white centre dot — pixel-identical in B8, B12, B13 and B14 (counts 1535 → 1477, the drift being edge anti-aliasing against different backgrounds). It predates the ribbon (B8/B12 had the thin grey rail, no ribbon) and predates the ring (introduced in Build 13). It is absent from `triage-screen.png` (no 3D room) and different in `spike-room1.png` (a different 3D scene), so it is tied to the War-Room 3D room scene, not a 2D overlay. **Loop 5's headline mechanism was wrong:** the Build 13 ring did not "render as a frozen grey disc" — it never rendered at all (zero `#D93A1E`-family pixels in `b13-mid.png`), and the disc the judges measured was always an unrelated artefact sitting on top of the opaque band. Most likely sources are an emulator living-room/backdrop element or a PICO runtime element rendering in front of the ribbon plane; the Technical judge could not distinguish those two from the evidence available.
- **Consequence:** the Loop 6 repair fixed the real ring defect (a red handle now renders and moves — §2) but the visible symptom the judges actually measured — a stationary grey disc on the red band — is unchanged in the frame. A viewer still sees a grey disc that reads as a broken playhead handle; the team now knows it is not theirs, but nothing in the frame tells the viewer that. And "delete the disc entity" is no longer a code fix: the disc is not an app entity, so it must be *identified* (emulator backdrop? runtime element?) and suppressed — or proven to be an emulator artefact with evidence a viewer can be shown. Since the demo video is emulator capture, the disc *will* appear in the video unless dealt with.

## The red box playhead — renders and moves, but disagrees with its own rule

- Travel is real: mid x≈550 → rest x≈2139, ~1,590 px, tracking the scrub; zero handle-red pixels in B13. The Loop 5 core failure (no red handle at the playhead) is fixed in substance.
- **But it disagrees with the ink rule on screen: ~40 px apart at mid, ~77 px at rest.** Cause (Technical judge, code-verified): the handle sits at `RIBBON_Z_FRONT = -2.05` vs the rule at `RAIL_Z = -2.2`; under perspective projection a closer object projects further from the optical centre than a farther object at the same world x. World-space x is shared by construction (`playheadHandleX() == playheadX()`), but screen-space x is not. The harness's own `project()` predicts the split (~35 px) but never asserts handle-x ≈ rule-x.
- **The handle renders below the ribbon face, not on it** (y 1645–1688 vs ribbon bottom ~1641; world y 0.83, only 0.02 m below the ribbon centre, but the 0.15 m depth advantage plus perspective drops it ~50 px below the ribbon centre on screen). It reads as a small red square floating just below the band.
- **The rest position is off-frame — a code bug, not a framing artefact.** Handle at rest x 2119–2159, clipped ~3 px at the 2160 frame edge, past the ribbon's right end (x≈2085), ~50 px right of the rule (x2060–2070), floating over the wood floor. The camera framing is unchanged from B13, where the rule at rest rendered in-frame at x 2048–2073. The overshoot is caused by the handle's z, not the camera. The Loop 5 requirement "ribbon inset ≥40 px" was applied to the tick labels but not to the handle's rest position; the handle's own harness check is only "in-frame" (right ≤ 2160), which it passes by 1 px while visibly cut.
- **At mid-scrub the box occludes the pay-gw node chip** (box x528–571 sits on top of the chip; its name line half-hidden). The fix that was meant to free the nodes now covers the most important one.
- Net: the playhead has gone from two competing "now" markers (Loop 5) to **three** (Innovation judge): the frozen grey disc at ribbon centre x~1103, the moving ink rule, and the moving red box — and the most handle-like one is the one that never moves.

## What Build 14 fixed (all four judges agree)

| Loop 5 defect | Build 14 status |
|---|---|
| FAULT below ribbon, on sofa (~55 px below bottom edge) | **Fixed** — white bold on the red face (glyphs x1140–1176, y1608–1617), both frames |
| Right tick "03:21:30" clipped at frame edge | **Fixed** — fully in-frame, complete at x≈2050–2130, both frames |
| Only one node chip readable (checkout) | **Fixed** — all six visible and labelled, tie stagger reads (pay-gw upper, checkout staggered lower) |
| Hollow never-flipped nodes invisible (faint outlines, scratches) | **Fixed as visibility** — white labelled chips with green text; hollow-vs-filled distinction not legible (Spatial judge) |
| Clock pill bisected by its own rule (`03:__13` / `03:__30`) | **Fixed mid-scrub** — "03:14:13" clean at x≈740–800, clear of the rule (x585–590) |
| No agent visible on the ribbon | **Half delivered** — "CONFIRMING ORDER" in saturated red (x725–824, y1671–1676) in the mid frame, absent at rest by design; but it sits ~170 px right of the playhead, below the ribbon on the sofa — a caption near the scrub, not a cursor riding the ribbon. "TESTING C3" appears in neither frame; unverifiable. |
| No red handle at the playhead | **Fixed in substance** — red box renders and travels ~1,590 px (see above for the placement defects) |

## What is still broken (convergent across judges)

- **Grey disc** — identical pixels in B8/B12/B13/B14, centre ≈(1103–1105, 1612–1614), ~48 px. The single most visible defect (Polish judge: "the first thing a judge's eye lands on after the headline"; Innovation judge: "the whole cost of the 9").
- **Playhead as one unit** — disc + rule + box disagree by 40–77 px; box below the face and clipped at rest; box occludes pay-gw mid-scrub.
- **Rest clock pill garbled (new finding, Spatial + Polish judges)** — not bisected but double-printed overlapping text, pixel-identical crop between B13-done and B14-done, unreadable at rest. Carried over unchanged from Build 13, not introduced by Loop 6. Loop 5 described it as "bisected"; the frames show overlapping/double-printed text.
- **Zone divider** — still an unlabelled black slash (x1770–1785), reads as a crack, semantically empty. Unlabelled by design (word budget).
- **Word count 51/49 NOT supported by the frames** — clipped text in ≥4–6 places: garbled rest pill, pay-gw occluded mid-scrub, box sliced at frame edge, #2/#3 strip second lines sliced at strip bottoms (both frames; worse in done), REJECT half-clipped by the panel's bottom edge (mid, y≈1515), illegible small pill below the ribbon centre at rest. The panel alone is ≈51 tokens before the ribbon is counted; only 5 of 6 node names are legible mid-scrub. "51" is a test artefact, not a frame fact — do not quote it in the submission narrative as if a viewer can verify it.
- **Trace rows** — still below the fold in both frames; the cursor only partly compensates. The panel has `.verticalScroll`, so the trace is one scroll away (reachable, not unreachable), but on video the viewer would never see it unless the video deliberately scrolls the panel.
- **Ribbon still a flat bar** — constant 65 px height at every x (y1577–1641), no scale gradient, no vanishing point, no floor contact, stock living room, nothing incident-specific, no content outside the frontal cone.

## Technical — harness advanced, 9-conditions unmoved

- **Harness is a genuine advance:** rendered screen boxes via `panelRect` for node discs, handle, pill, rule, frontier/cursor label, FAULT, ticks, divider and mirrors — asserted in-frame, below the B7 window bottom, pairwise non-overlapping — at four states (rest, 03:14, mid-scrub with cursor, closing frame). The assertions exist and are shaped to fail on the first-draft geometry (tied discs overlapping 11 px, pill/label 8 px, rest label on the db disc). **Blind spot:** it projects handle and rule through the same perspective `project()` — its own model *predicts* the ~35–40 px split — and never asserts the two agree on screen; no assertion that the handle sits on the ribbon face; no coverage of non-app artefacts (the grey disc is outside its model entirely). The harness would pass a build whose playhead has two competing "now" markers 40–77 px apart — which is exactly what Build 14 is. Lesson: assert the relationships between rendered elements, not just each element against the frame.
- **Cursor + smooth scrub correctly wired** (`AgentDriver` sets `TESTING C3` / `CONFIRMING ORDER` before glides, clears on landing; ~3.5 s linear ramp, per-frame guards, rotation → pause). `CONFIRMING ORDER` confirmed live in b14-mid. **Stills cannot prove the glide** — all four judges state this explicitly; only one frame shows the cursor, so even the cursor's travel is not demonstrated across stills. The glide needs video.
- **Loop 5 9-conditions re-audit: none moved.** v1.1 still 1.0.0, `LEGACY_V1_PATTERNS` still present (`Model.kt:111`), still 3 generator templates, rotation still code-only with no test, tap hook unchanged (log-only). Only the harness advanced (partial → substantially closed, with the blind spot above).
- **Lifetime:** both Build 12 crash fixes present in code (`lamp_dot_pending.xml` is a `<vector>`; `forAgainstSegments` omits zero sides); agent to completion in both frames; 0 FATALs per the parent's report (no logcat access in this brief).
- **AGENTIC-WORKFLOW.md:** current as written (Build 14, md5, 142 tests counted by the Technical judge — pass status per the note, not executed), but **"live verification PENDING" is now stale** — verification landed tonight (~23:00, b14-mid/done) and must be recorded before submission. "Five council loops" will be wrong the moment Loop 6 lands (six loops, twenty main-loop judges).

## 9/10 achievability

- **Innovation (8) — achievable.** Needs: identify the disc's source and remove/suppress it (it is not an app entity — pixel-sample two scrub positions to verify it is gone, do not trust a code claim), parent red box + ink rule + agent step-label into a single moving assembly riding the ribbon's front edge so "now" and "what the agent is doing" are one travelling object (label *on* the assembly, not on the sofa 170 px away), keep the box in frame at rest, stop it occluding pay-gw — plus a short video clip of the glide. One live frame showing a single moving "now" (no disc, box + rule + label travelling together at 03:14:13) plus the video clip clears 9. Nothing in that move requires rethinking the ribbon or the agent.
- **Spatial (7) — 9 NOT achievable on this architecture; 8 reachable.** 8 turns on legibility: remove the disc (or parent it to the rule), keep the box on the ribbon and in-frame at the right end, un-garble the rest pill. 9 needs envelopment (content outside the frontal cone) and the stock living-room backdrop becoming incident-specific. Still a flat bar with coloured segments, not a walkable axis.
- **Technical (8) — achievable.** Needs: (1) handle and rule agreeing on screen at both scrub positions — project the handle through the ribbon's depth or compensate its x, and assert handle-x ≈ rule-x in the harness; (2) handle on the ribbon face / rest position inside the 40 px frame margin; (3) the grey disc identified and removed, or proven to be an emulator artefact with evidence a viewer can be shown; (4) visible movement on the 9-conditions (v1.1 migration, shim deletion, rotation test at minimum).
- **Polish (7) — achievable, as a layout fix.** Loop 5's 7 conditions: 3 done (FAULT, ticks, hollow nodes), 2 half (pill, tie nodes), 2 not done (red ring handle moved with the rule, trace rows above the fold). All remaining defects are layout: delete/recolour the disc, inset the playhead's rest position, route its path clear of node chips, give the #2/#3 strips room, un-clip REJECT, surface 2–3 trace rows.

## Single highest-leverage next fix

**Finish the playhead as one unit — but with the corrected diagnosis.** The fix is now two-part, and the order matters:

1. **Identify the grey disc.** It is not the ring and not any app entity (present since B8, pixel-identical across four builds). Determine what it is — emulator living-room/backdrop element, or PICO runtime element — by isolating it (different AVD/backdrop, hide the ribbon, or render the room without the app). If it is an emulator/backdrop artefact, suppress it or prove it will not appear on device; since the demo video is emulator capture, "it won't appear on a real headset" is not sufficient — it must not appear in the video either. Verify by pixel-sampling two scrub positions, not by reading code.
2. **Unify box + rule + label at one depth.** Put the handle at the ribbon's depth (or compensate its x through the same projection the harness uses) so handle-x ≈ rule-x on screen at both scrub positions, assert that relationship in the harness, keep the handle on the ribbon face and in-frame at rest (inside the 40 px margin), and route its path clear of the node chips (nodes hang below the ribbon exactly where the box travels). Dock the agent step-label onto the assembly itself.

That one rework clears the disc, the 40–77 px split, the below-face handle, the clipped rest position, and the pay-gw occlusion — five defects, one assembly. Second priority: un-garble the rest clock pill (double-print, carried over from B13) and record the live verification in AGENTIC-WORKFLOW.md. Third: surface 2–3 trace rows above the fold so the video can show the agent reasoning, not just its effects.

## Files

- [SYNTHESIS.md](sandbox://workspace/hackathon-ideation/pico-space-program/council-loops/loop-6/SYNTHESIS.md) (this file)
- [judge-innovation.md](sandbox://workspace/hackathon-ideation/pico-space-program/council-loops/loop-6/judge-innovation.md) — 28.8/40 (Innovation 8, Spatial 7, Technical 8, Polish 6 — carried except Innovation)
- [judge-spatial.md](sandbox://workspace/hackathon-ideation/pico-space-program/council-loops/loop-6/judge-spatial.md) — 28.6/40 (Spatial 7)
- [judge-technical.md](sandbox://workspace/hackathon-ideation/pico-space-program/council-loops/loop-6/judge-technical.md) — 28/40 (Technical 8)
- [judge-polish.md](sandbox://workspace/hackathon-ideation/pico-space-program/council-loops/loop-6/judge-polish.md) — 28.8/40 (Polish 7)

## Caveats

- Each judge scored only their own criterion; the 30/40 total is a composition of four independent single-judge scores, not four judges scoring the whole entry. The judges' carried totals (28–29) are the conservative reading.
- "142/142 tests pass" is the implementation note's claim in every report: the Technical judge counted 142 `@Test` annotations and verified the ones read assert what the note says, but no judge executed the suite.
- 0 FATALs / 30 s+ lifetime is the parent's live-verification report; no judge had logcat access.
- Smooth scrub (glide vs jump) is unverified by every judge — stills cannot establish it; it needs video.
