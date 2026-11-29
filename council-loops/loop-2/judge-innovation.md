# Loop 2 — Judge verdict: Innovation / domain-value lens (fresh judge)

**Build scored:** Wave 1 + 2a + 2b, APK md5 `e16e64b18e9911007d30706b47696c43` (11,502,111 bytes), 79/79 tests.
**Loop 1 baseline (v3):** Innovation 6/6/6, Spatial 5/5/4, Technical 7/6/7, Polish 7/7/6 (totals 25/24/23).
**Evidence limitation:** NO fresh emulator screenshots or video of the new features exist; the only screenshot (`~/workspace/pico-mac/triage-v3.png`) is the pre-wave v3 UI. I scored the new features from code + implementation notes + test evidence. Nothing below is verified live on the emulator — the parent's live check could move scores, most plausibly down on Polish/Spatial.

## Scorecard

| Criterion | Loop 1 | Loop 2 (this judge) |
|---|---|---|
| Innovation & Creativity | 6 | **8** |
| Spatial Experience Design | 4–5 | **4** |
| Technical Implementation | 6–7 | **8** |
| Polish & Presentation | 6–7 | **7** |
| **Total /40** | **23–25** | **27** |

## Innovation & Creativity — 8/10 (primary lens)

Pull-the-pin plus re-roll makes the "forensic reconstruction" differentiator real and provable at the code level, not merely claimed. `Scorer.scoreBundle` now takes `excludedLineIds` (symmetric to cause rejection), filters the log lines once at the top so a pulled line leaves the scorer's view entirely — including the error-rate spike — and `MainActivity` re-runs the real scorer live on tap, with the pulled line struck through on screen and a status line reporting the re-rank. The acceptance numbers reproduce exactly in tests: pulling L055 kills C3 5.93→0.93 / 6.2%→1.0%, and excluding all gateway-error lines flips the ranking to C2 #1 at 91.3% (`Wave2bTest`, 9 tests). The re-roll is equally real: `IncidentGenerator` (seeded `Random`, 3 templates) produces a different correct #1 across seeds — seed 1 → C1 86.0%, seed 2 → C2 69.5% — with 20/20 decoy-margin wins (min margin 39.4pp) and a perturbation test that flips the ranking. This is now a mechanic no competitor in the field has: a verdict you can interrogate line by line, in front of a judge, plus a fresh incident on demand. It is no longer "Grafana, but floating" on the innovation axis — a dashboard cannot re-run its own ranking when you delete its evidence.

Why not 9: (a) the proof is still test-level, not demo-level — no judge has *seen* a pull flip a ranking or a re-roll flip the top cause on video, and the video is what judges score; (b) the triage engine itself is a deterministic keyword scorer, not an agent — "AI triages" remains unsupported wording, and the footer admits "no LLM"; (c) only 3 fault templates exist, and the DB-template decoy is floored at 0.4% (ruled out, not beaten), so the "decision" is thinner than the design's five-template ambition. **To reach 9:** the pull + re-roll must land in the 60s video as visible, silent-readable beats (a pull visibly flipping the cards; two taps visibly flipping the top cause), *and* one more genuinely new mechanic — the propagation wavefront (Wave 3) or a counterfactual ("what if this line were true?") beat — because one interrogation mechanic, however real, is a single trick.

## Spatial Experience Design — 4/10

Nothing spatial has been built since Loop 1, so the score cannot rise. I verified in code: `MainActivity : Activity()` (plain Android Activity, line 99), zero `com.pico.spatial.*` imports anywhere, no spatial panel code — the only "spatial" mention is a comment calling the flat layout "the click fallback for the spatial grab." The "room" is still a reordered list, the "walkable axis" still a flat SeekBar, the collapse still a 2D staged animation, and the wavefront — the load-bearing differentiator against DeepCube, whose own pricing page admits time-travel replay "is not available yet" — still does not exist. The shuffle test fails by inspection: shuffle the card positions and nothing is lost, because positions carry no argument. **To reach 9:** Wave 3 must land and pass — three cause cards as Spatial panels along the time axis, six services on an arc in causal order, scrubbing sweeping a visible green→amber→red boundary, with the cause card sitting at the crossing — *and* it must read on flat video via the on-screen timeline mirror. Without Wave 3, Spatial caps at ~5 regardless of what happens elsewhere; this is now the single biggest drag on the total (25% of the score).

## Technical Implementation — 8/10

The Loop 1 technical indictment is substantially answered in code. The hard-coded `RULES` map is deleted (0 occurrences); scoring reads `supportPatterns`/`contradictPatterns` from bundle v1.1.0; unknown cause IDs return empty patterns instead of crashing via `error()`; 4815 parity is exact (C1 79.78/82.9%, collapse 64/119/9/8); `expectedEffect` is now computed from generated lines rather than asserted; config-change survival is implemented via `RoomSnapshot` (rejected ids, grab, scrub, exclusions, generated seed) and tested. 79/79 tests pass in 2.2s under JUnitCore, including ground-truth invariance (flipping/deleting `groundTruthCauseId` leaves rankings identical — the scorer genuinely derives, not reads, the answer).

Why not 9: (a) the canonical `./gradlew testDebugUnitTest` has *never* completed in this VM — it wedges on the test executor in every wave (Wave 1, 2a, 2b all document the same failure); 79/79 is JUnitCore-over-Gradle-classes evidence, not the canonical green run, and that is a real verification gap, not a formality; (b) no emulator verification of any new feature; (c) only 3 of the design's 5 templates, and the DB-template deploy decoy at 0.4% shows the generator's decoy design is uneven. **To reach 9:** one quiet-window canonical Gradle test run going green, plus a live emulator pass confirming the pull/re-roll/fix-verified flows, plus two more templates (config drift, certificate expiry) with decoys that survive a first glance.

## Polish & Presentation — 7/10

The demo now has a beginning, middle, and end, which Loop 1 lacked. Collapse-as-process is a real ~6s launch sequence (pager → counter 200→87→31→3 with real log-line strips → 64/119/9/8 accounting → staggered cards); APPLY FIX plays a 4s scrub 03:17→03:21:30 with the chain flipping DEGRADED → RECOVERING (teal) → OK and lands on "FIX VERIFIED — CHECKOUT RECOVERING 03:21" + "200 lines → 1 decision"; the headline grammar bug is fixed at source ("1 cause", test corrected); chain labels are full "pay-gw / checkout / inventory"; the C2 self-contradiction is fixed.

Why not 9: (a) none of this has been *seen* — no fresh screenshot or video, so timing, legibility at video resolution, and the teal transition are all unverified claims; (b) known rough edges remain: rotating mid-verify-animation loses the end-frame (fix returns to READY TO APPLY); only the *displayed* line per card is pullable by tap, so the 52-line gateway pull that flips the ranking has no UI gesture; the black WarRoom ActionBar band is still unthemed (Loop 1 open defect, untouched by all three waves). **To reach 9:** a clean 60s video cut landing on the real emulator (collapse legible sound-off, pull + re-roll beats visible, end-frame intact), the ActionBar themed away, and the mid-verify rotation edge closed.

## Answers to the brief's three questions

(a) **Pull-the-pin + re-roll: real and provable — at code/test level, not yet at demo level.** The scorer genuinely re-runs; the numbers reproduce exactly; ground truth is never read by the scorer. What is *not* yet proven is that a cold judge watching the video believes it — that needs the live emulator check and the video beats.
(b) **Differentiating mechanic: yes, one — the interrogable verdict.** Pull-the-pin is a mechanic no competitor has, and it is the forensic-reconstruction claim made tangible. But it is a *flat-screen* mechanic; the *spatial* differentiator (wavefront) that separates War-Room from DeepCube still does not exist. The entry is now "forensic triage you can argue with" rather than "Grafana, but floating" — a real step, but half the differentiation story is still unbuilt.
(c) **What remains below 9:** everything. Innovation 8 (needs video proof + a second mechanic), Technical 8 (needs canonical Gradle green + live verification + more templates), Polish 7 (needs the video cut + ActionBar + rotation edge), Spatial 4 (needs Wave 3, full stop). Spatial is the binding constraint: it is 25% of the score, it has not moved since Loop 1, and no amount of Innovation/Technical work compensates for it.

## Verification gaps to flag (not scored, but the parent should know)

- Canonical Gradle `testDebugUnitTest` wedged in all three waves (VM-load executor failure); 79/79 rests on direct JUnitCore runs.
- No emulator verification of collapse timing, pull-the-pin UI, NEW INCIDENT button, fix-verified end-frame, or rotation at each beat.
- Only screenshot on disk is pre-wave v3 UI; do not use it to judge the current build.
