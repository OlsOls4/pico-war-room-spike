# War-Room spatial rewrite — build 6 (4/5/6 + icon-led)

**Date:** 29 Nov 2026. **Status:** builds clean, all tests green. Awaiting live verification on the emulator (parent's job).

## APK
- `council-loops/loop-3/war-room-rewrite-debug.apk`
- md5 `9093c36949138f85f596093c0679e66b`, 13,140,964 bytes
- Built on Olly's Mac (`~/pico-war-room/war-room-src`), `./gradlew assembleDebug compileDebugUnitTestKotlin` — BUILD SUCCESSFUL.
- `MainActivity.kt` (Views, ~1400 lines) deleted in this build; only comment references remain. Rebuild + full suite green after deletion.

## Tests — 97/97, 0 failures
- Canonical `./gradlew testDebugUnitTest` on the Mac: **BUILD SUCCESSFUL** (8s — the VM wedge does not reproduce on the Mac).
- Per-suite: RoomStateTest 14, ScorerTest 9, TimeAxisTest 24, TriageStateTest 8, GeneratorTest 9, RoomSnapshotTest 6, Wave2bTest 9, **RoomUiStateTest 18** (17 + new word-count test). JUnitCore run agrees: OK (97 tests).
- Two test bugs found and fixed in this round (code was right, tests wrong):
  - `scrubMovesCursorWavefrontAndSlab`: pay-gw and checkout flip at the SAME instant (03:14:00, minute-granular snapshots — the tie is real and documented in `TimeAxis`). At pay-gw's flip time crossed = `[pay-gw, checkout]`, frontier `wavefront: checkout`, slab at −1.2 − 2.2×⅔.
  - `roomWordCountStaysAtOrBelowFiftyOne`: my hand count was 35/36/49; the true counts are **32/33/46** — I had counted a state word for all six services, but only the three causal services show one (unreached show name only). Test now asserts the true values.

## What this build is (4/5/6 + icon-led, evolution of Concept 1)
- **4. The arc:** shallow curved arc, circle centre (0, −3.19m) radius 1.69m. Window IS the C1 verdict panel (centre, nearest, 0, ~1.4m, −1.5m — no room mirror for C1). C2 (−1.2, 1.4, −2.0, 0.85), C3 (1.2, 1.4, −2.0, 0.7). Services on the matching curve, centre (0, −4.7m) radius 2.9m, y 0.9m: pay-gw (−2.0, −2.6), checkout (−1.2, −2.06), inventory (−0.4, −1.83), auth (0.4, −1.83), db (1.2, −2.06), shipping (2.0, −2.6). Grabbed decoy → (±0.7, 1.4, −1.65, 1.0), other recedes (±1.9, 1.3, −2.7, 0.6); grabbed #1 → others recede (±1.9, 1.35, −2.7, 0.75/0.65). Closing frame: verify panel (0, 1.05, −2.2) centre-LOW, dimmed top mirror (−1.7, 1.3, −2.5, 0.7), others (±2.2, 1.1, −3.2, 0.6).
- **5. Minimum immersion:** `Stage` now `Immersion(default = 0, min = 0, max = 100)` (was 100). If Stage content does not show at 0, that is a verification finding — try a small value next, do not assume.
- **6. The ending:** unchanged — green "FIX VERIFIED — CHECKOUT RECOVERING 03:21" centre-low, C1 dimmed to the side, six services green.
- **Icon-led:** room cause mirrors now carry for/against stacked bar + ✓/✕ tally; service mirrors carry a state icon next to the name; collapse panel is 4 icon+number pairs (no words). Window: status strings are labels only ("C1 grabbed", "Applying fix", "FIX VERIFIED 03:21", "New incident INC-4815 · seed 4815"); "No evidence yet…" → clock icon + "No evidence yet"; "No prepared fix…" → "No fix for this cause"; footer → "Deterministic · no cloud · no LLM". Evidence lines stay as single short monospace lines (the pull-the-pin targets). Fix-panel steps keep short imperative phrases. No true backdrop blur exists in the 6.2.8 SDK (verified by javap: no Glass/Frost/Blur component) — frosted glass remains translucent paper tint + soft shadow, reported honestly.
- Frozen files untouched: `Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`, `Model.kt`, `Json.kt`, `incident-4815.json`.

## Words per frame
- **Room (computed by `RoomUiState.roomWordCount()`, asserted in tests): initial 32, before-the-fault 33, verified frame 46 — all ≤ 51.** Breakdown initial: C2 8 + C3 7 + services 9 + rail 2 + collapse 4 + frontier 2.
- **Window (hand-count, initial frame): ~105 words** (108 with the transient "ENTER THE ROOM" button). Dominated by the three curated evidence lines (40 tokens) — required pull targets — plus cause names/percentages/tallies/buttons. The ≤51 budget applies to the room, not the console; the window's sentences are all cut, but its evidence lines, names and controls are the console's job.

## Verification checklist (parent — emulator/screenshots/adb)
1. **Real room visible behind/around the panels** (immersion 0) — NOT a black void. If the Stage is empty/black at 0, report it; do not assume.
2. **C2/C3 arc visible at the frame edges** (±1.2m, y 1.4m, z −2.0m), smaller/dimmer than the centre verdict, readable in one eye-sweep with no head-turn.
3. **Services arc readable in one sweep** — six lamp/icon panels on the curve at y ≈ 0.9m, pay-gw left through shipping right; pay-gw/checkout/inventory carry state words, auth/db/shipping name only.
4. **Rail + marker move on scrub** — track at y 0.85m z −2.2m, marker −1.8 → +1.8; wavefront slab sweeps z −1.2 → −3.4, colour by frontier state (green before fault / at end, red/amber mid-fault).
5. **Collapse icon bar** — 4 icon+number pairs (✓ 64, copy 119, clock 9, slash 8) at (0, 0.75, −2.2).
6. **Grab C2** → it moves to (−0.7, 1.4, −1.65) larger; C3 recedes to (1.9, 1.3, −2.7). **Grab C1** → no C1 room mirror (window is the verdict); C2/C3 recede to ±1.9.
7. **APPLY FIX → verified frame:** green "FIX VERIFIED — CHECKOUT RECOVERING 03:21" centre-LOW at y 1.05m — must be visible BELOW the window, not hidden behind/through it; C1 dimmed at (−1.7, 1.3, −2.5); six services green.
8. **Glass translucency:** panels are translucent warm-paper tint over the room, never opaque slabs.
9. **Pull-the-pin:** tap the underlined L055 evidence line on C1 → struck through, C3 collapses 5.93 → 0.93; tap again restores.
10. **NEW INCIDENT** re-rolls (seed 1 → C1 86.0%, seed 2 → C2 69.5%) with the ~7s collapse staging.

## Known gaps / honest flags
- No true backdrop blur in PICO 6.2.8 (see above); frosted glass is tint + shadow.
- Immersion 0 is untested live — Stage content may not render at 0. That is the top verification risk.
- The verify panel at y 1.05m is deliberately below the window's footprint; confirm it is actually visible and not occluded by the window or the rail.
- `testDebugUnitTest` wedges on the 1.5-CPU VM (known); it passes on the Mac in 8s. JUnitCore and Gradle agree at 97/97.
- Mac SSH note: `~/.ssh/known_hosts` was missing in this VM (host key accepted once via `accept-new` against Olly's Tailscale IP 100.118.110.2); future syncs work without the flag now.
- Third concept sprint (6 further images, icon-led 4/5/6) not yet received — build does not wait for it.
