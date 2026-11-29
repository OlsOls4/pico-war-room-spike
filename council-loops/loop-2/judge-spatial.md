# Loop 2 — Judge (Spatial / Presentation lens) — Fresh judge

**Build scored:** Wave 1 + 2a + 2b, APK md5 `e16e64b18e9911007d30706b47696c43` (11,502,111 bytes).
**Loop 1 baseline:** Innovation 6, Spatial 4–5, Technical 6–7, Polish 6–7 (totals 23–25/40).
**Evidence used:** Loop 1 SYNTHESIS.md, Wave 1/2a/2b notes, code grep + read of `spike-build/war-room/app/src/main/java/com/pico/warroom/` (`MainActivity.kt` 1,628 lines, `RoomState.kt`, `TimeAxis.kt`, `Scorer.kt`), test evidence (79/79 via JUnitCore).
**Evidence NOT available:** no emulator screenshot of the Wave 2b features was supplied (only the old v3 screenshot per the task brief); no live emulator verification was done. Scores below are from code + notes + tests. Anything about on-screen legibility of the new features is therefore a code-level inference, flagged where it matters.

## Verdict — the headline first

**Spatial is unchanged since Loop 1, and that is the whole story of this build.** I grepped the code myself: zero `com.pico.spatial.*` imports anywhere in the app source — the only occurrence of the word "spatial" in `MainActivity.kt` is a comment (line 50, "click fallback for the spatial grab"). `MainActivity` still extends plain `android.app.Activity` (line 99). The spatial SDK libraries are linked in `build.gradle.kts` (core, foundation, ui, tracking, sense) but never imported or called. Waves 1, 2a and 2b are real, substantial improvements to the *logic and the flat UI* — but they add exactly zero spatial implementation. Loop 1 Judge C's finding stands verbatim: "the space is decoration, not load-bearing."

| Criterion | Loop 1 | Loop 2 (this judge) | Change |
|---|---|---|---|
| Innovation & Creativity | 6 | **7** | +1 |
| Spatial Experience Design | 4–5 | **4** | 0 (flat) |
| Technical Implementation | 6–7 | **8** | +1–2 |
| Polish & Presentation | 6–7 | **7** | 0–1 |
| **Total /40** | **23–25** | **26** | +1–3 |

Stopping condition (9/10 everywhere) is not met on any criterion.

---

## 1. Spatial Experience Design — 4/10

**Evidence.** The "room" is a `ScrollView` containing a vertical `LinearLayout` (`MainActivity.kt:489–501`); the cause cards live in a vertical `LinearLayout` (`cardsContainer`, line 720–721); the time axis is a flat `SeekBar` (line 670); the causal chain is a horizontal `LinearLayout` row of fixed 76dp nodes joined by 2dp ink connectors (`rebuildChain()`, lines ~740–830). The "room re-arranges around the fix" is a list reorder plus, on non-grabbed cards, `alpha = 0.75f` and a 24dp left margin (`addCard()`, lines 1138–1142). There is no depth, no viewpoint, no panel placed in space, no teleport, no walkable axis. The wavefront exists only as data — `TimeAxis.wavefrontAt()` / `RoomState.wavefront` — and reaches the screen as text ("crossed N of M") and icon tints in that flat row. Shuffle test (refined design §2): reorder the cards or the chain nodes arbitrarily and nothing about the argument is lost, because position carries no meaning. That is the definition of decoration.

**On (a) — is space load-bearing now?** No. Nothing in Waves 1/2a/2b touches spatial placement. Wave 1 is a scorer/generator (no UI at all). Wave 2b's pull-the-pin and NEW INCIDENT button are taps on a scrolling list. The state layer (`arrangement`, `wavefront`, `stateAt`) is still, as in Loop 1, a pure derivation rendered into a 1D list.

**On (b) — do collapse-as-process and fix-verified read as spatial?** No — they read as a flat panel with good motion, and the motion is genuinely good *as flat motion*. `stageCollapse()` is a `ValueAnimator` counter (200→87→31→3) plus log-line strips fading in (`alpha` 0→1 over 150ms) inside a vertical `LinearLayout`, then staggered card adds at 400ms intervals (lines 862–1040). Fix-verified is a 4s animated scrub driving the same `SeekBar` and the same chain row through DEGRADED → RECOVERING (teal) → OK. Both are legible, well-engineered *temporal* sequences — time passing on a screen — not *spatial* ones. Nothing moves through space, nothing changes viewpoint, nothing is revealed by position. A judge watching the video will see a polished phone app, not a room. The one genuine spatial-adjacent property — the chain row flipping state in causal order — is a 1D strip, and it was already present in v3.

**What would need to change to reach 9/10:** Wave 3, in full — see §5 below. Without it, Spatial cannot pass ~5.

## 2. Innovation & Creativity — 7/10

**Evidence.** Two mechanics in this build are genuinely new for the genre and work as *systems*, not animations. Pull-the-pin: `scoreBundle` gained `excludedLineIds` (`Scorer.kt`), the exclusion filters the scorer's whole view of the incident, and the pinned numbers reproduce Judge A's acceptance values exactly — pulling L055 kills C3 5.93→0.93 (6.2%→1.0%), excluding all gateway-error lines flips the ranking to C2 #1 at 91.3% (`Wave2bTest`, 9 tests). Re-roll: `IncidentGenerator` (536 lines, 3 templates, seeded RNG) plus the NEW INCIDENT button; seed 2 visibly flips the top cause to C2 at 69.5%, seed 5 is the first C3-top seed. Together with collapse-as-process and the fix-verified ending, the demo is now an interrogable system the judge can challenge, not a scripted animation — that is the Loop 1 Rank 1+2 promise delivered.

**Why not higher:** the interrogation is still tap-to-exclude on a flat list; the spatial mechanic that would make the *idea* itself novel (wavefront you walk through) is absent, so the innovation reads as "clever triage UI" rather than "a new kind of incident room." And "AI triages" remains a deterministic substring scorer — honest (the footer says "no LLM"), but it caps the creativity claim: the agent's intelligence is a scoring function, and a technical judge will notice. **To reach 9:** Wave 3's spatial interrogation (grab/reject *in space*, evidence at its coordinates) plus one more genuinely new mechanic — e.g. the judge perturbing a line and watching the wavefront itself move — or a real model in the loop. Pull-the-pin + re-roll alone cannot carry Innovation to 9.

## 3. Technical Implementation — 8/10

**Evidence.** The Loop 1 technical indictment is largely closed in code. `Scorer.RULES` hard-coded map is deleted (0 occurrences); scoring reads patterns from the bundle (`Scorer.kt`); unknown cause IDs return empty support instead of `error()`; the generator's decoy margin holds 20/20 seeds with a minimum 39.4pp margin; 4815 parity is exact (C1 79.78/82.9%, collapse 64/119/9/8); `expectedEffect` is now computed from generated lines rather than asserted; config-change survival round-trips rejects, grab, scrub time, pulled lines and generated seed (`RoomSnapshot`). **79/79 tests pass** (70 existing + 9 new `Wave2bTest`).

**Why not 9 — two honest deductions.** (1) *Verification gap, not a code gap:* the canonical `./gradlew testDebugUnitTest` wedged on VM infrastructure in all three waves (test executor idle at ~0–1% CPU, no new test XMLs); the 79/79 evidence is direct JUnitCore runs over Gradle-compiled classes. That is credible but not the canonical green, and it needs one quiet-window Gradle run before anyone claims 9. (2) *Unresolved Loop 1 defects in the shipped bundle:* the L055 star-witness flaw persists — the frozen 4815 bundle keeps its own pinned lists untouched (Wave 1 note §2), so C1's displayed line still matches C3's patterns; and no emulator verification of the Wave 2b UI exists yet (button placement, struck-through line legibility, tap affordance of the underlined line are all unconfirmed on screen). **To reach 9:** canonical Gradle green + L055 fixed at source (or the patterns fixed) + live emulator confirmation of the 2b interactions.

## 4. Polish & Presentation — 7/10

**Evidence.** The Loop 1 polish gaps that were fixable in code are fixed: the demo now *opens* (6s collapse sequence with readable waypoints and real log strips, instead of a static jump-reveal) and *ends* ("FIX VERIFIED — CHECKOUT RECOVERING 03:21" + "200 lines → 1 decision", expected labelled as forecast, observed derived at render time); the chain labels are full names ("pay-gw / checkout / inventory") at fixed 76dp instead of "pa / che / inv"; the "1 causes" grammar bug is fixed at source with its test corrected; the headline padding fix (dp(80f)) is untouched. The C2 self-contradiction is fixed (earliest live support line shown instead of "No evidence yet").

**Why not higher:** there is still no video cut, so Presentation — half of what this criterion judges — is unproven; the Wave 2b additions (NEW INCIDENT button, struck-through excluded lines, re-rank status line) have never been seen on screen, so their legibility is asserted, not shown; and the stock `Theme.Material` ActionBar black band remains (Loop 1 open defect, unaddressed). Motion polish is strong; visual identity is still default-Android. **To reach 9:** a 60s video cut landing cleanly (Loop 2's job) with the collapse, pull-the-pin and fix-verified beats all legible sound-off, plus the ActionBar themed away and the 2b UI confirmed live.

---

## 5. Wave 3 — what it must deliver to move Spatial to 9/10, and whether 9 is possible without it

**9/10 is not achievable without Wave 3 (or an equivalent real spatial implementation).** The ceiling for this flat build is ~5: even a perfect version of the current UI — flawless motion, perfect legibility — is still a vertically scrolling 2D panel, and Spatial Experience Design scores *space*, not motion. Every point above 5 must come from space doing work a dashboard cannot do. I am explicit about this because the Loop 1 projection ("Spatial 8–9 after Rank 5") is the only path, and Waves 1/2a/2b have confirmed it by elimination: they moved three criteria and Spatial not at all.

**What Wave 3 must deliver (acceptance bar for 9):**

1. **Real spatial panels, verified in the emulator** — cause cards as `com.pico.spatial.ui.*` panels placed along the time axis (not a `LinearLayout` reordered to *simulate* placement), with the six services as separate panels in causal order. The half-day API spike must pass first; if multi-panel placement fails, the curved-panel fallback (one wide curved panel, six causal zones) is the minimum — a single flat panel with zones is not enough for 9.
2. **The wavefront as a visible boundary in space** — scrubbing sweeps a green→amber→red boundary through the room; behind it red, ahead of it green; the cause card sits at the crossing point. On flat video this must read via close-up cuts plus the on-screen timeline mirror (refined design §1, 40–55s).
3. **The shuffle test passes** — randomly permute the panels' positions and the argument must visibly break (evidence clusters no longer converge, the crossing point is lost). If a shuffle loses nothing, the layout is still decoration and the score stays ≤6 no matter how pretty it is.
4. **The grab is spatial with a click fallback** — grabbing a card in space re-arranges the room (other cards recede *in depth*, fix panel appears at centre); the existing click fallback stays, but the spatial grab must be the primary path shown in the video.
5. **Cold-viewer narration test** — a fresh viewer shown the 40–55s segment with no explanation narrates back cause → propagation → intervention → outcome. If the wavefront reads as a camera pan or a light show, Spatial is not 9 (refined design §6, test 1).

**Risks to flag:** Wave 3 is the only HIGH-risk item in the Loop 1 ranking (multi-panel placement in the emulator is unverified; no spatial API has ever run here). If the spike fails, the honest Spatial ceiling for this entry is 5–6 and the council should re-allocate effort to maximising Innovation/Technical/Polish rather than chasing a spatial score the artifact cannot support. Do not let a fallback curved panel be scored as if it were the room.

## What I could not verify (flagged, not assumed)

- No Wave 2b emulator screenshot or live run: NEW INCIDENT button placement, struck-through excluded line legibility, underlined-line tap affordance, and the re-rank status line are all code claims, not seen states.
- Canonical Gradle test run (wedged on VM load in all three waves); 79/79 rests on JUnitCore direct runs.
- The L055 star-witness flaw in the 4815 bundle (C1's displayed line matches C3's patterns) — unresolved per the Wave 1 note; Wave 2b's pull-the-pin numbers depend on L055 being shared, which is consistent with the flaw rather than a fix for it.
- Whether the ~6s collapse and 4s verify animations read at video resolution — timing and legibility need the Loop 2 video cut, not code review.
