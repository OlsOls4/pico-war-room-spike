# Loop 1 — Synthesis (29 Nov 2026)

## Loop 1 scorecard (three independent judges, v3 snapshot)

| Criterion | Judge A (innovation) | Judge B (technical) | Judge C (spatial) | Range |
|---|---|---|---|---|
| Innovation & Creativity | 6 | 6 | 6 | **6** |
| Spatial Experience Design | 5 | 5 | 4 | **4–5** |
| Technical Implementation | 7 | 6 | 7 | **6–7** |
| Polish & Presentation | 7 | 7 | 6 | **6–7** |
| **Total /40** | **25** | **24** | **23** | **23–25** |

Stopping condition (9/10 on every criterion) NOT met on any criterion. All three judges agree the prior internal scores (Innovation 7, Spatial 7–8, Technical 7, Polish 8) scored the design doc, not the artifact. The refined design's 32/40 is a design score, not an artifact score.

## Convergent findings (multiple panels agree)

1. **No spatial implementation at all.** Zero `com.pico.spatial.*` imports; `MainActivity` extends plain `android.app.Activity`; tracking/sense linked but never called. "Room" is a reordered list; "walkable axis" is a flat SeekBar. Spatial 4–5. (Judges A/B/C, eng-claims, eng-architecture.)
2. **Scorer is real but hard-coded to one incident.** `RULES` is a per-cause-id substring map (`Scorer.kt:46–62`); `generate_bundle.py` uses no RNG — "seed 4815" is a label, not a seed. New cause IDs crash via `error()`; same IDs + new fault score wrong silently. Re-rollability is currently unimplementable without a code change. (Judge B, eng-architecture, eng-claims, eng-reliability F5.)
3. **"AI triages" wording is unsupported.** Deterministic substring scorer, no model; the app's own footer says "no LLM". A technical judge will call this out. (Eng-claims 1b.)
4. **Star-witness flaw.** C1's only displayed evidence line L055 matches NO C1 support pattern (`connect_timeout` ≠ `connect timeout`) — it matches C3's patterns. The curated C1/C3 line is not verbatim bundle L055 (drops "finished; … detected:"), and C1/C3 show the identical L055. (Judge B, eng-claims 1c, eng-architecture.)
5. **No ending.** The journey opens on the already-resolved answer (scrub cursor at the axis end) and stops at "FIX — READY TO APPLY" with no apply action and no verification. The refined design is explicit: the demo "ends on fix verified, not fix selected" — that beat does not exist. (UI/UX, proxy-SRE, proxy-judge, videographer.)
6. **Collapse is static, not a process.** `stageCollapse()` is a 600ms jump-reveal + cards landing; no count-up, no 200→87→31→3, no streaming lines. The opening 10 seconds — the whole claim — do not exist. (Videographer, proxy-judge, UI/UX.)
7. **Headline invisible on screen; black WarRoom band is the system ActionBar.** ROOT CAUSE CONFIRMED (parent, 29 Nov, from a live uiautomator dump): the system ActionBar ("WarRoom", 128px tall, bounds [0,0][2160,128]) is drawn ON TOP of the app content, and the app's ScrollView starts at y=0 under it. The headline TextView exists with correct text but sits at y=40–147, almost entirely under the ActionBar, so it is hidden. The INC-4815 line at y=147 is visible, proving anything below y=128 renders. A separate small subagent is fixing this by pushing the headline below the 128px ActionBar. **Do NOT edit MainActivity.kt until that fix has landed AND the parent has confirmed the headline is visible on the emulator.** This also explains the black band: it is the system ActionBar, not a themed element — theming it away (or accounting for its 128px) is part of the fix. All Wave 2 UI work must start content below y=128.
8. **Chain labels clipped** to "pa / che / inv" — the wavefront is illegible at video resolution. (Judges, proxies, UI/UX, videographer.)
9. **Rotation/resize wipes the entire demo state.** No `onSaveInstanceState`, no `ViewModel`, manifest declares no `configChanges`. One resize after the grab snaps the room back to the start and replays the collapse staging. (Eng-reliability F1 — most consequential reliability finding.)
10. **"200 lines → 1 causes" grammar bug** after two rejects — and a test asserts that exact string, so the suite green-lights the bug. (Eng-reliability F2.)
11. **C2 card contradicts itself** 03:14:20–03:15:39 (tally shows ✓1–3 while the body says "No evidence yet"). (Eng-reliability F3.)
12. **Shares don't follow the scrub cursor** — at 03:12:00 cards claim full confidence with zero evidence. (Eng-reliability F4.)
13. **Fix's claimed effect (61% → 9%) is an asserted string**, never computed or verified. Recovery is baked into `service_states`; `expectedEffect` never computed. (Judge B, eng-architecture.)
14. **Wavefront jumps** 0→2/3 in one frame (pay-gw+checkout flip same minute); no walkable axis. Crossed label reads "3 of 6" vs wavefront 3 of 3. (Eng-claims 3, eng-architecture.)

## Research (Loop 1)

- **Rules (re-read 29 Nov):** No rule change blocks War-Room. "Best use of OpenAI" does NOT exist in the binding rules — Agentic Workflow is the real bonus lane (Rules §8; §11.6 Official Rules prevail). Social post worded as a general entry requirement on the main page but Most Viral-only in the rules — publish one post anyway (covers both + $500 lane). Mission Control still "Coming soon", but Finale invites (top 20) require Mission Control registration by 1 Feb 2027 — watch item. Video must show real emulator footage; Agentic-lane videos must explain how the AI agent built the project. Seeded data is allowed but must be labelled as seeded/synthetic in video + description. Do NOT claim Frontier Models (requires a frontier model integrated INTO the app). Max 2 prizes per entrant. Deadlines unchanged. Participants ~420 → ~495–497.
- **Previous winners:** PASS — no failed pick. This Pico competition is a FIRST edition (no previous winner to collide with). No adjacent competition winner built incident triage or observability in XR — the genre is unoccupied. The real collision is a live product: DeepCube (formerly Immersive APM) does spatial observability + Tessa AI root-cause + Code Fix + Shoebox failure injection. BUT DeepCube's own pricing page states time-travel replay "is not available yet" — War-Room's walkable time-axis wavefront occupies a gap the incumbent explicitly lacks. That is the load-bearing differentiator. Per-idea verdicts: triage→3 causes survives conditionally (physical verdict cards + visible counter-evidence + grab-reject); wavefront survives cleanly; room-re-arranges survives on the spatial mechanic; re-roll survives narrowly (only if two-seed + perturbation tests pass).
- **Current entries:** Devpost gallery STILL unpublished (0 entries visible). Only one identifiable entrant: THE ARCANUM (fantasy living desktop) — no conflict. No conflict found for log triage / incident / war-room, but low confidence (~497 building in private). War-Room is the only serious B2B tool in a games-and-ports field.

## Feature ranking (Loop 1 implementation order)

Ranked by (criterion moved × cash at stake) ÷ (effort × risk). All are NEW FEATURES, not polish.

| Rank | Feature | Moves | Effort | Risk | Source panels |
|---|---|---|---|---|---|
| 1 | **Generalised scorer + seeded incident generator + "New incident" re-roll** — rules move from hard-coded `RULES` into the bundle per cause (bundle v1.1); 3 fault templates with decoys sharing symptoms; in-app re-roll. Two seeds → different correct #1; 4815 parity preserved; perturbation test on the new seed; decoy-margin floor across 20 seeds; no cause-id-keyed rule table remains. | Technical 6→9, Innovation 6→7 | ~1–2 days | Low (stdlib only, no SDK) | Judge B, eng-architecture, eng-claims (runner-up) |
| 2 | **"Pull the pin" — interrogate the verdict** — tap a pinned evidence line to exclude it; the real scorer re-runs live and cards re-rank on screen. Verified: pulling L055 kills C3 (5.93→0.93, share 6.2%→1.0%); excluding all gateway-error lines flips the ranking (C2 #1 at 91.3%). `scoreBundle` already takes a cause-exclusion set; this adds the symmetric line-exclusion parameter. | Innovation 6→8 (9 with re-roll in-video), Technical lift | ~1–2 days | Low (Views, no new deps) | Judge A |
| 3 | **Collapse-as-a-Process** — launch-triggered ~7s sequence: pager card, counter falling 200→87→31→3 with lines streaming into three piles, landing on the 64/119/9/8 accounting and the staggered cards. | Innovation 5→7, Polish + | Small | Low (Views-only animation over already-computed numbers) | Videographer, proxy-judge |
| 4 | **"Apply the fix → Verify it"** — solid fix-green APPLY FIX button in the grabbed card's fix panel → animated scrub 03:17→03:21:30 (chain flips to RECOVERING teal → OK) → verification end-frame with expected (bundle string, labelled) vs observed (pay-gw recovering 03:20, all OK 03:21, checkout 200s L197–L199, L200) and "FIX VERIFIED — CHECKOUT RECOVERING 03:21" + "200 lines → 1 decision". Surfaces `TimeAxis` recovery APIs currently dead on screen. | Polish (ending/recency) most, Innovation + Technical | Small–medium (~1–2 days) | Low (zero new deps) | UI/UX, proxy-SRE |
| 5 | **Minimal real spatial room + propagation wavefront** — three cause cards as Spatial panels along the time axis in the emulator, driven by the untouched state layer (`arrangement`, `wavefront`, `stateAt`); six services as separate panels along an arc in causal order; scrubbing sweeps a green→amber→red boundary; cause card sits at the crossing; GRAB button kept as click fallback. Fallback if multi-panel fails: one wide curved panel with six causal zones. | Spatial 4–5→8–9, Polish 6→8 | ~1–2 days after a half-day API spike | HIGH (multi-panel placement in the emulator unverified; no spatial API ever run here) | Judge C, eng-claims |
| 6 | **Demo state survives config change** — save rejected ids + grabbed cause + scrub time in `onSaveInstanceState`, restore and render directly skipping staging; factor snapshot/restore into `RoomState` so it is unit-testable. (Robustness, not a feature — prevents a fatal on-camera failure.) | Technical (reliability) | S–M | None | Eng-reliability |

Runner-up / deferred: second incident bundle alone (not a seed re-run — needs the scorer generalisation first, so it folds into Rank 1); true spatial placement deferred pending the Rank 5 API spike.

## Implementation plan

- **Wave 1 (now, no MainActivity.kt):** Rank 1 — generalised scorer + generator + re-roll. Touches `Scorer.kt`, `Model.kt`, `Json.kt`, new generator files, and tests. Does NOT touch `MainActivity.kt` (avoids colliding with the headline fix, which is still in flight).
- **Wave 2 (after the headline fix reports back AND Wave 1 lands):** Ranks 2, 3, 4 — pull-the-pin, collapse-as-process, fix-verified. These touch `MainActivity.kt` and depend on the scorer API from Wave 1.
- **Wave 3 (spike first):** Rank 5 — spatial room + wavefront. Half-day API spike to confirm `com.pico.spatial.ui.*` can host Views panels in the emulator; implement only if the spike passes, else the curved-panel fallback.
- **Wave 1 also includes Rank 6** (config-change survival) if it fits cleanly — it touches `MainActivity.kt` + `RoomState.kt`, so it may need to wait for Wave 2. Decide at implementation time.

## Frozen-file exception (stated explicitly)

Rank 1 genuinely requires editing the frozen files: `Scorer.kt` (the `RULES` map must move into the bundle), `Model.kt`/`Json.kt` (bundle format v1.1 with per-cause patterns), and `incident-4815.json` is the v1.0 bundle that must keep working (4815 parity is an acceptance condition). This is not a casual edit — it is the Technical-9 path the judges and all three engineers identified, and it cannot be done without touching these files. The exception is limited to: (a) moving scoring patterns into the bundle, (b) the generator, (c) the re-roll control. No other frozen-file changes. Tests may be ADDED (new generator/scorer tests); existing tests must keep passing unless a test asserts a bug (see F2: the "1 causes" test asserts a bug — that test must be fixed, not preserved).

## Open defects to fix alongside (small, high-value)

- F2: "200 lines → 1 causes" grammar bug + the test that asserts it (fix both).
- F3: C2 card self-contradiction 03:14:20–03:15:39.
- Chain labels clipped to "pa/che/inv" (widen or abbreviate properly).
- L055 star-witness: C1's displayed line must be a line that actually matches C1's patterns (or the patterns must be fixed) — do not display a line as C1's star witness when it matches C3's patterns.
- Black WarRoom band (stock `Theme.Material` action bar) — theme it away per the spec.
- Collapse labels diverging after reject (eng-claims).
- C1 pinned 49 vs support 48 (eng-claims) — reconcile the count.
- `expectedEffect` (61% → 9%) must be computed or labelled as a forecast, not presented as a measured result.
- Malformed bundle → bare red error screen with raw exception text (graceful error instead).

## What remains below 9/10 (after Loop 1, projected)

| Criterion | Now | After Loop 1 (projected) | Path to 9 |
|---|---|---|---|
| Innovation | 6 | 8 (pull-the-pin + re-roll in-video) | Re-roll in the video + pull-the-pin proven live; a second new mechanic if still short |
| Spatial | 4–5 | 8–9 (spatial room + wavefront) | Rank 5 must land and pass the shuffle test + cold-viewer narration test |
| Technical | 6–7 | 9 (generalised scorer + generator + re-roll) | Rank 1 acceptance conditions all green |
| Polish | 6–7 | 8 (collapse-as-process + fix-verified + headline/chain fixes) | 9 needs the full 60s video cut landing cleanly (Loop 2) |

Loop 2 (after Loop 1 implementation + fresh re-score) will target whatever is still below 9, and will include the 60s video cut.
