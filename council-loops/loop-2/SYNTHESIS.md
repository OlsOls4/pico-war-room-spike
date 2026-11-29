# Loop 2 — Re-scoring after Loop 1 implementation (29 Nov 2026)

**Build scored:** Wave 1 + 2a + 2b, APK md5 `e16e64b18e9911007d30706b47696c43` (11,502,111 bytes), 79/79 tests (JUnitCore).
**Judges:** three FRESH independent judges (new agents, not the Loop 1 judges), one per primary lens: innovation, technical, spatial. Each scored all four official criteria 0–10.
**Evidence limitation (stated in every judge's brief):** no fresh emulator screenshots of the new features — the only screenshot is triage-v3.png (old v3 UI). Judges scored from code + implementation notes + test evidence (JUnitCore, not the canonical Gradle task). The parent's live emulator verification of Waves 2a/2b is the strongest evidence and is still pending; if it contradicts a judge's score, the score gets adjusted.

## Scores — three judges

| Criterion | Loop 1 | Innovation judge | Technical judge | Spatial judge | Loop 2 consensus |
|---|---|---|---|---|---|
| Innovation & Creativity | 6 | 8 | 7 | 7 | **7–8** (mean 7.3) |
| Spatial Experience Design | 4–5 | 4 | 4 | 4 | **4** (unanimous) |
| Technical Implementation | 6–7 | 8 | 8 | 8 | **8** (unanimous) |
| Polish & Presentation | 6–7 | 7 | 7 | 7 | **7** (unanimous) |
| **Total /40** | 23–25 | 27 | 26 | 26 | **26–27** (mean 26.3) |

**Stopping condition (9/10 everywhere) is NOT met on any criterion.**

## What improved

- **Innovation 6 → 7–8.** Pull-the-pin + re-roll are real and provable at code/test level. The innovation judge verified in code: `scoreBundle` takes `excludedLineIds` and filters lines entirely (including the error-rate spike); pulling L055 kills C3 5.93→0.93 and the gateway pull flips to C2 #1 at 91.3% in tests; generator gives seed 1 → C1 86.0%, seed 2 → C2 69.5%, 20/20 decoy margins (min 39.4pp), and ground-truth invariance holds. Genuine differentiating mechanic — a verdict you can interrogate — so the entry is no longer "Grafana, but floating" on the innovation axis. (The technical and spatial judges score it 7, the innovation judge 8 — the difference is whether the mechanic is proven at demo level, which it is not yet.)
- **Technical 6–7 → 8 (unanimous).** Now mostly an artifact score, not fully. The technical judge verified in code: `Scorer.kt` genuinely holds no per-cause-id table; generator gives different correct #1 per seed with 39.4pp min decoy margin over 20 seeds and exact 4815 parity; pull-the-pin reproduces both acceptance numbers exactly; ground truth is truly never read by the scorer (no reference in `Scorer.kt`; flip/delete tests leave ranking identical).

## What did not improve

- **Spatial 4–5 → 4 (unanimous, flat).** Zero `com.pico.spatial.*` imports anywhere in the app source — the only occurrence of "spatial" in `MainActivity.kt` is a comment (line 50, "click fallback for the spatial grab"). `MainActivity` still extends plain `android.app.Activity`. The spatial SDK libraries are linked in `build.gradle.kts` but never imported or called. The room is a `ScrollView` containing a vertical `LinearLayout`; the time axis is a flat `SeekBar`; the causal chain is a horizontal `LinearLayout` row of fixed 76dp nodes. "Room re-arranges" is a list reorder plus alpha 0.75f and a 24dp left margin. The wavefront exists only as data and reaches the screen as text ("crossed N of M") and icon tints. Collapse-as-process and fix-verified read as a flat panel with good motion — temporal sequences, not spatial ones. A judge watching the video will see a polished phone app, not a room.
- **Polish 6–7 → 7 (unanimous).** The collapse-as-process and fix-verified improved the demo arc, but Polish is held back by the missing 60s video cut, the unthemed ActionBar, and the mid-verify rotation edge (rotating mid-verify restores the scrub position but not the end-frame).

## What remains below 9/10 and why

- **Innovation 7–8 → 9 needs:** the pull/re-roll beats visible in video (not just proven in code/tests) plus a second mechanic. The innovation judge is explicit: the mechanic is proven at code/test level, not yet at demo level.
- **Spatial 4 → 9 needs Wave 3, in full.** The spatial judge is explicit: **"9/10 is not achievable without Wave 3 (or an equivalent real spatial implementation). The ceiling for this flat build is ~5: even a perfect version of the current UI — flawless motion, perfect legibility — is still a vertically scrolling 2D panel, and Spatial Experience Design scores *space*, not motion."** Waves 1/2a/2b confirmed this by elimination: they moved three criteria and Spatial not at all. Spatial is the binding constraint — 25% of the score, unanimous 4/10.
- **Technical 8 → 9 needs:** (a) a canonical Gradle `testDebugUnitTest` run that actually completes (79/79 rests on JUnitCore — the Gradle task has wedged in all three waves); (b) live emulator verification of the new features; (c) more generator templates (only 3 of 5; DB decoy floored at 0.4%); (d) the old `RULES` map still lives as `LEGACY_V1_PATTERNS` in `Model.kt:111`, and the default 4815 incident scores through it; (e) the mid-verify rotation edge closed.
- **Polish 7 → 9 needs:** the 60s video cut, the unthemed ActionBar fixed, and the mid-verify rotation edge closed.

## Findings that carry into the next loop

- **"AI triages" still unsupported** (technical judge, verified in code): deterministic substring scorer, no model; the app footer is honest ("no cloud calls, no LLM", `MainActivity.kt:728`).
- **L055 star-witness flaw still exists on 4815** (technical judge, read the bundle): L055's `connect_timeout` (underscore) doesn't match C1's "connect timeout" pattern; it matches C3's. C1's pinned list still contains it (48/49 match), and `MainActivity.kt:176–178` still shows the identical L055 string on both C1 and C3 cards. Fixed only for generated incidents (the generator's pinned evidence is exactly the pattern-matching lines).
- **Only the displayed line per card is pullable by tap** (innovation judge): the 52-line gateway pull has no UI gesture — L058 can't be pulled via UI. The full falsifiability proof is therefore a scorer-level test, not yet a demo gesture.
- **Cannot verify from the artifacts** (all three judges): no fresh emulator screenshots of any new feature; collapse timing, pull-the-pin rendering, NEW INCIDENT placement, and the fix-verified transition all await the parent's live check.

## Next step

**Wave 3 (Rank 5, spatial room + propagation wavefront) is the only path to Spatial 9/10.** It starts with a half-day API spike to confirm `com.pico.spatial.ui.*` can host Views panels in the emulator; implement only if the spike passes, else the curved-panel fallback. After Wave 3, Loop 3 re-scores with fresh judges. The 60s video cut (which Innovation and Polish both need) should be cut after Wave 3 lands, so the video shows the spatial room.

## Judge verdicts

- [judge-innovation.md](sandbox://workspace/hackathon-ideation/pico-space-program/council-loops/loop-2/judge-innovation.md) — Innovation 8, Spatial 4, Technical 8, Polish 7 (27/40)
- [judge-technical.md](sandbox://workspace/hackathon-ideation/pico-space-program/council-loops/loop-2/judge-technical.md) — Innovation 7, Spatial 4, Technical 8, Polish 7 (26/40)
- [judge-spatial.md](sandbox://workspace/hackathon-ideation/pico-space-program/council-loops/loop-2/judge-spatial.md) — Innovation 7, Spatial 4, Technical 8, Polish 7 (26/40)
