# Wave 2b implementation note — Loop 1 (29 Nov 2026)

Implementer: Wave 2b subagent. Features: **"Pull the pin"** (Rank 2) +
**"New incident" re-roll button** (Rank 1, UI half). Status: **code complete,
79/79 tests green by direct JUnit run** (see §4). No emulator verification
(per task — parent to do).

## 1. What changed

All in `spike-build/war-room/` (main) plus one new test file. No new
dependencies, no network, no LLM. Headline root top padding `dp(80f)`
untouched (MainActivity.kt, still the value that keeps the headline below
the 128px ActionBar).

| File | Change |
|---|---|
| `app/src/main/java/com/pico/warroom/Scorer.kt` | `scoreBundle` gains `excludedLineIds: Set<String> = emptySet()` (symmetric counterpart to `rejectedIds`); `supportLines` / `contradictLines` gain the same optional parameter. Weights, rounding, tie-breaks unchanged. |
| `app/src/main/java/com/pico/warroom/RoomState.kt` | Pull-the-pin state: `excludedLineIds` set + `excludeLine` / `includeLine` / `toggleExcludedLine`; `ranking` now scores with both rejections and exclusions; `collapseLabel` counts causes with a standing pinned line (see §2); `reset()` clears exclusions; `RoomSnapshot` gains `excludedLineIds` (+ `snapshot()` / `restore()` round-trip it). |
| `app/src/main/java/com/pico/warroom/TriageState.kt` | **Source fix for the "1 causes" grammar bug only**: `collapseLabel` now pluralises ("1 cause"). |
| `app/src/main/java/com/pico/warroom/MainActivity.kt` | Tappable evidence lines (pull the pin) + "NEW INCIDENT" button + re-roll flow + seed in the meta line + generated-seed/exclusion survival across config change. |
| `app/src/test/java/com/pico/warroom/Wave2bTest.kt` | **New, 9 tests** (see §3). |
| `app/src/test/java/com/pico/warroom/TriageStateTest.kt:64` | **The one allowed existing-test change**: `"200 lines -> 1 causes"` → `"200 lines -> 1 cause"` — the old assertion pinned the bug fixed above. No other existing test touched. |

NOT touched: `Model.kt`, `Json.kt`, `TimeAxis.kt`, `incident-4815.json`.

## 2. Design decisions (the ones that matter)

### 2a. What "excluded" means — the acceptance numbers force full removal

Judge A's two numbers constrain the semantics, and the narrow reading
("excluded lines don't count toward support/contradict/pinned") is NOT
enough. Verified first with a Python mirror of `Scorer.kt` (baseline
reproduced exactly: C1 79.78/82.9, C2 10.5/10.9, C3 5.93/6.2), then pinned
in `Wave2bTest`:

- **Pull L055 → C3 0.93 / 1.0%**: reproduces under either semantics
  (L055 is WARN, so it never touches the spike). C1 79.78/87.5%,
  C2 10.5/11.5%.
- **Exclude all gateway-error lines → C2 #1 at 91.3%**: reproduces ONLY
  if a pulled line is gone from the scorer's view of the incident
  entirely — support, contradict, pinned, AND the error-rate spike
  (error rate + attribution). Under support/contradict/pinned-only
  exclusion C1 keeps its spike and stays #1 at 76.2% (48-line set)
  or 84.1% (41-line set). Under full removal, both the 52-line set
  (all in-window ERROR lines from pay-gw + checkout: 41 connect-timeouts
  + 7 upstream-504s + 4 checkout 502s) and the 48-line set (all lines
  matching C1's support patterns) give exactly C2 10.5/91.3%,
  C1 0.5/4.3%, C3 0.5/4.3% — identical to the neutralisation test's
  numbers in `ScorerTest`. The implementation filters `logLines` once
  at the top of `scoreBundle` and passes the set through to
  `supportLines` / `contradictLines`; the collapse accounting is still
  computed from the FULL bundle (`collapseAccounting(bundle)`) — the
  collapse already happened, only the cause ranking re-runs.
- "All gateway-error lines" is defined in the test as the 52 in-window
  ERROR lines from pay-gw + checkout (the whole gateway error surface);
  the 48-line C1-support set is pinned as a cross-check with the same
  result (the extra 4 checkout 502s match no cause pattern and touch
  no linked service, so they cannot move any score).

### 2b. Headline count = causes with a standing pinned line

`RoomState.collapseLabel` counts non-rejected causes with at least one
pinned line NOT in the exclusion set. Pulling L055 leaves C3 with L058
standing, so the headline stays "200 lines → 3 causes"; pulling L055
AND L058 drops C3 to zero pinned lines and the headline becomes
"200 lines → 2 causes". With nothing pulled this is exactly
TriageState's label, so all existing label assertions still hold.
Pluralised correctly in both layers ("1 cause"). Note the deliberate
consequence: after the full gateway pull the headline reads "2 causes"
(C1 has zero pinned lines standing) while three cards are still ranked
(C1 at 0.5/4.3%) — the headline counts triage standing, the cards show
the ranking; that is what the task's "drops to zero pinned lines"
rule specifies.

### 2c. Where the exclusion state lives

In `RoomState` (not `TriageState` — the task restricted TriageState.kt
to the pluralisation fix). `RoomState.ranking` calls
`Scorer.scoreBundle(bundle, triage.rejectedIds, excludedLines)`;
`TriageState.ranking` is untouched and still the W2 reject-only ranking
its tests pin. `fixCauseId` stays the construction-time #1 (the fix
addresses the ORIGINAL #1, per W3) — pulling lines never re-points the
fix. Exclusions survive config change via `RoomSnapshot.excludedLineIds`
and `MainActivity`'s saved-state keys.

### 2d. UI treatment (pull the pin)

- The displayed evidence line per card (curated line on 4815, earliest
  live support line otherwise) is tappable — underlined as the affordance,
  no new words — and so is its `+N · M` pin-count row (pulls the same pin).
- Tap → line excluded, scorer re-runs, cards re-rank live (shares, the
  ✓/✕ tally and the pinned count all update; the tally/count filters
  live in `MainActivity.liveSupportAtScrub` / `liveContradictAtScrub` /
  the `livePinnedShown` filter — `TimeAxis` is frozen, so the exclusion
  filter is applied at display time through the scorer's own pattern
  lists; with nothing pulled these equal the TimeAxis values exactly).
- The excluded line stays on screen, struck through and dimmed (alpha
  0.55), with an accessibility description ("Evidence line L055,
  excluded — tap to restore"); tap again restores it. Which line is
  displayed is decided WITHOUT regard to exclusion, so a pulled line is
  never silently swapped for another line. Status line reports the
  re-rank ("L055 excluded — re-ranked (C1 87.5%, C2 11.5%, C3 1.0%)").
- The collapse bar (64/119/9/8) never changes on a pull.
- UI limitation (by design, per task scope): only the DISPLAYED line per
  card is pullable by tap. The scorer-level test covers multi-line
  exclusion (the 52-line gateway set); there is no UI gesture to pull
  an undisplayed pinned line such as L058.

### 2e. "New incident" re-roll

- Outlined-ink "NEW INCIDENT" button in the header, between the divider
  and the collapse accounting — below the headline, below y=128, visible
  from the first frame. Text only, mission-control style.
- Tap → next seed (`nextSeed`, counts up from 1) → `IncidentGenerator.
  generate(seed)` → fresh `RoomState` (no rejects, no grab, no pulled
  lines, scrub at the end, `fixVerified = false` — a new incident is not
  verified) → the collapse-as-process staging plays for the new incident
  → cards land with new shares/evidence. Pager card uses the bundle's own
  incident id ("PAGER — INC-2"); the meta line shows id + seed + the
  bundle's own window ("INC-2 · seed 2 · 03:14–03:16 UTC").
- Seeds count up from 1 (deterministic, reproducible from the seed on
  screen). Seed 1 → C1 86.0% (same #1 as 4815, different shares/evidence);
  **seed 2 → C2 69.5% — the second tap visibly flips the top cause**
  (report this seed to the parent: tap twice to see the flip; seed 5 is
  the first C3-top seed per the Wave 1 table).
- The curated evidence strings are 4815-specific, so on a re-rolled
  incident the cards show the earliest live support line (real text from
  that bundle — the existing F3 fallback path). The generated bundle's fix
  addresses its own #1, so grab → APPLY FIX → verify works on re-rolled
  incidents too (pinned by test).
- Config change after a re-roll restores the RE-ROLLED incident: only the
  seed is persisted (`KEY_GENERATED_SEED`; the generator is deterministic)
  and `onCreate` regenerates it; `nextSeed` continues past the restored
  seed so a later tap never repeats the incident on screen.

## 3. Test results

**OK (79 tests)** — direct JUnitCore 4.13.2 run over the Gradle-compiled
classes (same classpath Gradle would use), 2.2s. 70 existing (with the one
corrected `TriageStateTest:64` assertion) + 9 new `Wave2bTest`:

| Test | Result |
|---|---|
| `pullingL055KillsC3` | PASS — C3 0.93 / 1.0%, C1 79.78 / 87.5%, C2 10.5 / 11.5%; L055 gone from C3's pinned evidence; collapse 64/119/9/8 untouched |
| `excludingAllGatewayErrorLinesFlipsRankingToC2` | PASS — 52-line set, C2 #1 10.5 / 91.3%, C1 0.5 / 4.3%, C3 0.5 / 4.3%; collapse untouched |
| `excludingC1SupportLinesGivesTheSameFlip` | PASS — 48-line set, same flip (cross-check) |
| `lineExclusionIsPureAndAnUnknownIdIsANoop` | PASS — empty set == baseline, unknown id L999 == baseline, deterministic, composes with cause rejection |
| `roomStatePullThePinReranksAndHeadlineFollowsPinnedLines` | PASS — L055: C3 0.93/1.0%, headline stays 3 causes; +L058: headline "200 lines → 2 causes"; toggles restore; C3 back to 5.93 |
| `roomStateExcludeUnknownLineIsNoopAndResetClearsExclusions` | PASS |
| `snapshotPreservesPulledLines` | PASS — reject + grab + pull round-trips through `RoomSnapshot` (ranking, headline, grab equal) |
| `loadingGeneratedBundlesIntoRoomStateGivesDifferentTopCauses` | PASS — seed 1 → C1 86.0% (INC-1), seed 2 → C2 69.5% (INC-2), different pinned evidence; **the UI-facing load path** (RoomState construction, exactly what the button does) |
| `generatedRoomStateHasWorkingFixForItsTopCause` | PASS — seed 2: fixCauseId C2, grab C2, fixPanel present; collapse sums to 200 |

One test-authoring correction during the wave: the first version of
`generatedRoomStateHasWorkingFixForItsTopCause` asserted `keptLines == 64`
on seed 2; the generated collapse kept count varies by template (61 on
this DB-template seed), so the test now asserts the invariant (accounting
sums to 200) instead. App code was not at fault.

## 4. Build

- Baseline (before any edit): `./gradlew --no-daemon testDebugUnitTest`
  wedged on the test executor (25+ min, zero output, no new test XMLs —
  the same VM-load failure Wave 1 and Wave 2a hit); killed, daemons
  stopped. Baseline proven instead by JUnitCore over the Gradle-compiled
  classes: **OK (70 tests)** in 1.6s — Wave 2a's code was sound to build on.
- After the edits: `./gradlew --no-daemon compileDebugKotlin
  compileDebugUnitTestKotlin` — **BUILD SUCCESSFUL** (3m28s; the Kotlin
  daemon failed to start and it fell back to "Compile without Kotlin
  daemon" — a warning, not an error). Full JUnitCore run: **OK (79 tests)**.
- `./gradlew --no-daemon assembleDebug` — **BUILD SUCCESSFUL** (49s).
  - APK: `spike-build/war-room/app/build/outputs/apk/debug/app-debug.apk`
  - Size: 11,502,111 bytes; md5 `e16e64b18e9911007d30706b47696c43`
- Canonical `./gradlew --no-daemon testDebugUnitTest`: attempted TWICE
  this session (baseline before edits, ~25 min; final build, ~4 min) —
  BOTH wedged the same way: the Gradle Test Executor process stays alive
  at ~0–1% CPU, no new test XMLs are written (only the stale 14:10 ones),
  zero output. Killed both times; daemons stopped afterwards. This is the
  same VM-load failure Wave 1 and Wave 2a documented, not a code failure:
  the same 79 tests pass in 2.2s under JUnitCore, and the compile tasks
  (`compileDebugKotlin`, `compileDebugUnitTestKotlin`, `assembleDebug`)
  all reach BUILD SUCCESSFUL through Gradle itself. The canonical run
  needs a re-run in a quiet window or on a bigger machine.

## 5. Acceptance checklist

- [x] Pull L055 → C3 5.93→0.93, share 6.2%→1.0% (scorer + RoomState tests).
- [x] Exclude all gateway-error lines → C2 #1 at 91.3% (both the 52-line
      gateway-error set and the 48-line C1-support set).
- [x] Headline updates when a cause drops to zero pinned lines; "1 cause"
      pluralised (source fix + corrected test).
- [x] Collapse accounting (64/119/9/8) never changes on a pull.
- [x] "New incident" produces a fresh 200-line incident with a different
      seed; a different correct #1 is reachable — **seed 2 → C2 top
      (69.5%)**; collapse staging re-plays; cards land with new
      shares/evidence; fix-verified state resets; seed shown on screen.
- [x] 70 existing tests keep passing (one corrected assertion, §1).
- [ ] NOT verified: anything on the emulator (per task). Parent to check:
      headline still visible (dp(80f) untouched); NEW INCIDENT button
      placement below the headline; tap 1 → INC-1/C1 86.0%, tap 2 →
      INC-2/C2 69.5%; tap L055 on the C1 or C3 card → C3 collapses to
      1.0% live, L055 struck through on both cards (it is shared);
      rotate after a pull and after a re-roll (incident + pulls survive);
      the underlined evidence line reads as tappable without adding words.
