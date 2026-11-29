# War-Room — Loop 1: Principal Engineer (Reliability + Tests + Failure Modes)

**Reviewer lens:** reliability / tests / failure modes. **Snapshot:** v3, 29 Nov 2026.
**Scope reviewed (read in full):** `MainActivity.kt` (924 lines), `Scorer.kt`, `RoomState.kt`,
`TimeAxis.kt`, `TriageState.kt`, `Model.kt`, `Json.kt`, all four test files, the bundle
`incident-4815.json`, `AndroidManifest.xml`, `app/build.gradle.kts`, and the stored unit-test
reports. No emulator run was performed by this reviewer; every "verified" claim below is
verified in code and/or the bundle, and anything needing a live run is labelled as such.

**Test-run caveat:** this VM has no JDK (`JAVA_HOME` unset, no `java` on PATH), so the suite
could not be re-run here. The stored reports under
`app/build/test-results/testDebugUnitTest/` are timestamped 2026-11-29 14:10:56 UTC and show
**55/55 pass, 0 failures, 0 errors, 0 skipped** (RoomStateTest 14, ScorerTest 9,
TimeAxisTest 24, TriageStateTest 8), matching the current test files exactly. Treat "55/55"
as corroborated by same-day artifacts, not as a fresh run by this reviewer.

---

## (a) Verdict

**Most consequential finding: rotating the emulator or resizing its window wipes the entire
demo state.** `MainActivity` has no `onSaveInstanceState`, no `ViewModel`, and the manifest
declares no `android:configChanges` — so a config change destroys the Activity, rebuilds
`RoomState` from the frozen bundle, loses the grab, all rejects, and the scrub position, and
replays the 1.7 s collapse staging. It needs no bad input, no judge error, and no new
feature: one window resize mid-demo, right after the grab (the climax), snaps the room back
to the start. That is the single most likely visible reset in a judge's hands.

Second, and the biggest structural hole for a technical judge: **the scorer's rules are
hard-coded to C1/C2/C3** (`Scorer.RULES`). Any re-rolled incident with different cause ids
throws inside `RoomState` construction and lands on the red error screen — so refined-design
§3 (re-rollability) is currently unimplementable without a code change, and the "agent, not
theatre" claim rests on a scorer that only knows one incident.

The good news, honestly assessed: the engine underneath is well tested. The two perturbation
tests prove the ranking genuinely responds to its input (neutralising 41 timeout lines flips
C1→C2 at 91.3%), the reject/grab/scrub state machines are pinned by exact-value assertions,
and every probe in the brief except rotation/resize is already handled in code — out-of-range
scrub clamps, last-cause reject is refused, decoy grab degrades to a clear message, early
scrub shows an explicit empty state, and a malformed bundle produces a red error screen
instead of a crash. **What is not tested at all is the thing the camera sees:** `MainActivity`
has zero tests, `Json.kt` has zero tests, and there is no end-to-end test of the 60-second
demo path. The 55/55 figure proves the engine, not the screen.

---

## (b) Findings

### F1 — HIGH (verified defect) — Config change wipes all demo state
- **File/component:** `MainActivity.kt` + `AndroidManifest.xml` (whole Activity lifecycle).
- **What happens today:** No `onSaveInstanceState` / `onRestoreInstanceState`, no `ViewModel`,
  no retained fragment; manifest has no `configChanges`. On rotation or emulator window
  resize the Activity is destroyed and `onCreate` runs again: new `RoomState(bundle)`,
  `grabbedCauseId = null`, rejects cleared, `scrubTime` reset to axis end, and
  `stageCollapse()` replays (headline at 600 ms, cards at 900/1300/1700 ms). Verified by
  reading `onCreate`/`stageCollapse` and the manifest. Pending `Handler` callbacks from the
  destroyed Activity also still fire against detached views (≤1.7 s leak, no crash — the
  lambdas capture `this` on the main looper).
- **How bad on camera:** A judge resizing the window or rotating after the grab sees the
  room snap back to the pre-collapse state and the collapse replay — the climax visibly
  undone. In the pre-recorded 60 s video this only bites if the recording session resizes;
  in a live judge run of the APK it is the most probable visible reset.
- **Fix:** Save `rejectedIds` (String list), `grabbedCauseId`, and `scrubTime` epoch-millis in
  `onSaveInstanceState`; in `onCreate`, re-apply them to the fresh `RoomState` (reject each
  id, grab, `scrubTo`) and call `renderCards()` directly, skipping `stageCollapse()`.
  Cheaper alternative: `android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize"`
  in the manifest (one line; the layout is a `ScrollView` of `MATCH_PARENT` widths, so it
  mostly survives a resize) — but that is a band-aid: it does not cover process death while
  backgrounded, which `onSaveInstanceState` does.
- **Effort:** S–M (~1–2 h). **Acceptance:** rotate/resize at each demo beat (post-collapse,
  post-reject-C3, post-grab-C1, mid-scrub 03:14:30) — visible screen identical before/after,
  collapse staging does NOT replay; background 60 s and return — state intact; 55/55 existing
  tests still pass.

### F2 — MEDIUM (verified defect) — Headline reads "200 lines → 1 causes"
- **File/component:** `TriageState.kt` (`collapseLabel`), `MainActivity.kt` (headline).
- **What happens today:** The label is always `"${n} lines -> ${surviving} causes"` with no
  singular branch. After two rejects the headline reads "200 lines → 1 causes" — and
  `TriageStateTest.rejectDownToOneCauseGives100Percent` asserts that exact string, so the
  bug is enshrined in a test.
- **How bad on camera:** Low-medium. Only appears after two rejects, but the headline is
  40 sp bold — the largest text on screen — so a judge who rejects twice will read it.
- **Fix:** Singular/plural branch in `collapseLabel`; update the asserting test.
- **Effort:** XS (<15 min). **Acceptance:** reject C3 then C2 → headline "200 lines → 1 cause";
  reject one → "2 causes"; unit test asserts both.

### F3 — MEDIUM (verified defect) — C2 card contradicts itself for 80 s of the axis
- **File/component:** `MainActivity.kt` `addCard()` (curated-evidence branch).
- **What happens today:** The card shows its one curated evidence line only once that line's
  log line is live; otherwise it shows "No evidence yet at $clock — the fault hasn't reached
  this cause." But the tally row above it is live counts. C2's first support line is L076 at
  03:14:20; its curated line is L133 at 03:15:40 (bundle timestamps verified). So from
  03:14:20–03:15:39 the C2 card simultaneously shows "✓ 1–3 · ✕ n" and "No evidence yet".
  Both cannot be true. (C1/C3 do not have this window: their curated line L055 at 03:13:58
  precedes their first support.)
- **How bad on camera:** Medium if a judge scrubs the mid-axis — a self-contradicting card
  is exactly the kind of detail a technical judge photographs. In the scripted 60 s video
  it only appears if the scrub pauses in that window.
- **Fix:** When `liveSupport > 0` but the curated line is not yet live, show the earliest
  live support line (same format) instead of the "No evidence yet" text; keep the empty
  state only when `liveSupport == 0`.
- **Effort:** S (~30 min). **Acceptance:** scrub 03:14:20–03:15:39 → C2 card shows a real log
  line; scrub before 03:14:20 → still shows the empty state; C1/C3 unchanged.

### F4 — MEDIUM (design gap, not a defect) — Shares don't follow the scrub cursor
- **File/component:** `RoomState.kt` / `TimeAxis.kt` (ranking is full-bundle by design).
- **What happens today:** Scrubbing filters evidence but the ranking and share percentages
  are full-bundle scores. At 03:12:00 all three cards show 82.9% / 10.9% / 6.2% with
  "No evidence yet" and tally ✓0 ✕0. This is intentional — `TimeAxisTest.scrubbingDoesNotChangeTheRanking`
  asserts it, and the code comments say so — so this is a design opinion with a checkable
  consequence, not a bug: the agent appears to claim 82.9% confidence before any evidence
  exists.
- **How bad on camera:** Medium-low. A technical judge scrubbing to the start can read it as
  the ranking not being time-consistent; a casual viewer won't notice.
- **Fix (if accepted):** Dim/grey the share bar and percentage before a cause's first live
  evidence, or label the shares "final". Do not re-score per scrub time — that would break
  the deterministic-ranking contract.
- **Effort:** S. **Acceptance:** at 03:12:00 the shares are visibly marked as not-yet-earned;
  at axis end they render exactly as today. **Evidence to settle:** a cold viewer reading
  the 03:12 frame aloud — if they don't flag the confidence, leave it.

### F5 — MEDIUM today, HIGH for the re-roll milestone (verified fragility) — Scorer rules hard-coded to C1/C2/C3
- **File/component:** `Scorer.kt` (`RULES` map), `RoomState.kt` (`fixCauseId`), `MainActivity.kt`
  (`curatedEvidence` map).
- **What happens today:** `scoreBundle` throws `error("no scorer rules for cause $id")` for any
  cause id outside C1/C2/C3. `RoomState` construction calls `scoreBundle` for `fixCauseId`,
  so a bundle with different causes dies during load; `MainActivity.onCreate` catches it and
  shows the red error screen — no crash, but a dead app. `ServiceState.fromString` likewise
  throws on any unknown state string. `formatVersion` is never validated, so a 2.0.0 bundle
  would load silently and then fail unpredictably. Separately, `curatedEvidence` is keyed by
  C1/C2/C3, so a re-rolled bundle's causes would show "No evidence yet" forever (no crash).
- **How bad on camera:** Nil for the frozen demo (single bundle). Fatal for refined-design §3:
  re-rollability cannot ship without a code change per incident, and a judge probing "show me
  a second incident" gets a red screen. This is the load-bearing blocker for the §3
  acceptance test ("a perturbed log line must demonstrably move the ranking" works today only
  because the perturbation stays inside C1/C2/C3).
- **Fix:** Move per-cause support/contradict patterns into the bundle (or a per-template rules
  file the bundle references) and validate at load: unknown cause id / unknown state /
  version mismatch → a clear, specific load error, not a bare exception message. Derive the
  curated line from live pinned evidence instead of a hard-coded map.
- **Effort:** M (~half a day incl. tests). **Acceptance:** a synthetic second bundle with
  causes C4/C5/C6 and its own patterns loads, ranks, and renders with zero code changes; a
  unit test loads it; the existing bundle's scores are unchanged (79.78/82.9 etc.).

### F6 — LOW (verified) — Malformed/missing bundle → bare red error screen, no recovery
- **File/component:** `MainActivity.kt` `onCreate` catch block.
- **What happens today:** Any load failure (missing asset, malformed JSON, missing field, bad
  timestamp, empty `logLines` — `TimeAxis` calls `minOf` on an empty list) is caught and shows
  a red `TextView` with the raw exception message ("missing string field 'title'"). No crash
  — that part is good — but no retry, no fallback bundle, no usable screen, and the raw
  message leaks internals.
- **How bad on camera:** Low for the video (frozen asset, trigger is nil unless the APK is
  built wrong); a dead take if it ever fires. For a judge running the APK, a corrupt-asset
  build is a dead app rather than a degraded one.
- **Fix:** Embed a minimal fallback bundle (or a "tap to retry" path) and show a user-facing
  message instead of the raw exception.
- **Effort:** S. **Acceptance:** corrupt the asset in a test build → app shows a readable
  error/retry screen, never a blank or red-text dump; uncorrupted build unaffected.
  **Evidence to settle:** this path was verified by reading the catch block only — a
  corrupted-asset run in the emulator would confirm the exact pixels.

### F7 — LOW (verified wart) — `JsonParser` accepts malformed numbers, then throws in `toDouble()`
- **File/component:** `Json.kt` `number()`.
- **What happens today:** The scanner consumes any run of digits/`.`/`e`/`E`/`+`/`-`, so
  `"1.2.3"` or `"12e"` passes the scan and throws `NumberFormatException` in `toDouble()`.
  Caught by F6's handler → red screen, no crash. Only reachable with a corrupt bundle.
- **Fix:** Validate the scanned token against a strict JSON-number pattern before `toDouble()`.
- **Effort:** XS. **Acceptance:** `JsonParser` unit tests (see coverage gap) assert malformed
  numbers fail with a clear parse error.

### F8 — UNVERIFIED, needs a screenshot — Headline may clip; brief says it is missing live
- **File/component:** `MainActivity.kt` headline (`collapseLabel`, 40 sp bold, `maxLines = 1`,
  no ellipsize).
- **What I observed:** The code sets the headline from the first frame in `buildLayout`
  (before `setContentView`) and again at 600 ms — there is no timing path by which it can be
  absent. But 40 sp bold with `maxLines = 1` and no ellipsize means on a narrow window the
  tail ("3 causes", the red part) can be cut off at the view edge. The task brief says the
  headline is missing from the live screen (being fixed separately) — that contradicts the
  code unless the emulator is running a stale APK. **I did not observe this defect; do not
  treat it as one.**
- **Evidence to settle:** Rebuild, reinstall, screenshot the first frame in the emulator and
  measure rendered headline width vs window width. If it clips, the fix is smaller type or
  `ellipsize` + a two-line allowance; if the emulator build is stale, the fix is a reinstall.

### Probes that are already handled (verified, no action)
- **Scrub outside 03:12:00–03:21:30:** impossible through the UI — the `SeekBar` maps 0–1000
  onto the axis and `RoomState.scrubTo` clamps to `[axisStart, axisEnd]`; tested
  (`TimeAxisTest.scrubClampsToTheAxis`).
- **Reject leaving 0 causes:** impossible — `TriageState.reject` refuses when one survivor
  remains; tested (`cannotRejectLastCause`). Latent only: `Scorer.scoreBundle` with all causes
  rejected would divide by zero (`totalScore = 0.0` → `sharePercent = NaN`); no UI path
  reaches it. One-line guard + test would close it (XS).
- **Grab on a card with no prepared fix (C2/C3):** handled — room re-arranges around the decoy
  and the card shows "No prepared fix for this cause — the prepared fix addresses the
  top-ranked cause." Tested (`grabDecoyRearrangesButHasNoPreparedFix`,
  `rejectTopCauseThenGrabDecoyHasNoFixPanel`). Note for the demo script, not the code: if the
  operator grabs a decoy (or rejects C1 first, then grabs the new #1 C2), the climax ends on
  that negative message — the script should grab C1.
- **Empty evidence at an early scrub time:** handled — explicit "No evidence yet at $clock"
  line, empty for/against track, tally ✓0 ✕0; no crash, no blank card. Except the F3 window.
- **Backgrounded and resumed mid-demo:** no crash path found. No `onPause`/`onResume` handling
  exists, but nothing needs it: `Handler` callbacks fire on the main looper while backgrounded,
  state lives in memory, and process death degrades to a cold restart that re-stages the
  collapse. If F1's `onSaveInstanceState` fix lands, process-death restore comes with it.
- **Grab via adb tap not registering:** not a code finding — the GRAB button is a plain
  `OnClickListener` and the triage screen was confirmed live via adb. The adb-tap failure is
  most plausibly an emulator input-mapping issue (spatial/pointer), outside this review's
  evidence. The click fallback required by refined-design §"What still needs proving" #3
  exists and works in code.

---

## (c) Highest-upside improvement

**Make the demo state survive a config change (F1's fix), with the restore logic factored so
it is unit-testable.**

- **What:** `onSaveInstanceState` persisting `rejectedIds` + `grabbedCauseId` + `scrubTime`;
  restore in `onCreate` and render directly, skipping the staged collapse. Factor the
  snapshot/restore into `RoomState` (e.g. `snapshot()` / `restore(snapshot)`) so the
  round-trip is a JVM unit test, not only a manual emulator check.
- **Criterion it moves:** Technical Implementation (robustness under judge handling) and
  Polish (no visible reset); it protects the Spatial score indirectly by keeping the grab
  climax alive through a resize. It is the only item on the list that removes a failure
  needing zero bad input.
- **Effort:** S–M (~1–2 h). **Dependencies:** none — plain `Activity` APIs, Views, Spatial
  SDK untouched, emulator as the only run target.
- **Observable acceptance conditions:**
  1. Rotate/resize at each demo beat (post-collapse, post-reject-C3, post-grab-C1,
     mid-scrub 03:14:30): the screen after the change is identical — same cards, same grab
     state, same scrub time, same headline — and the collapse staging does not replay.
  2. Background 60 s and return: state intact. Kill the process (`adb shell am force-stop`)
     and relaunch: state restored (or, if the platform drops it, a clean staged start with
     no crash — document which).
  3. New unit test: `RoomState` snapshot → restore round-trip preserves rejected ids,
     grabbed cause, scrub time, ranking, and arrangement.
  4. No regression: the 55 existing tests still pass.
- **Runner-up:** a golden-path demo-script test (load → reject C3 → grab C1 → scrub 03:16 →
  scrub end → reset, asserting every intermediate state). Cheap and worth doing, but it
  prevents nothing on camera by itself. The F5 scorer-rules-in-bundle change is the real
  next milestone, but it is bigger and not demo-blocking today.

---

## (d) Coverage assessment

**Genuinely tested (behaviour pinned by exact-value assertions against the frozen bundle):**
- **Scorer (9 tests):** exact scores/shares (C1 79.78/82.9%, C2 10.5/10.9%, C3 5.93/6.2%),
  collapse accounting 64/119/9/8, determinism, ground-truth independence (field mutated to C3
  and deleted — ranking identical), and the two load-bearing perturbation tests: neutralising
  the 41 "connect timeout" lines flips the ranking to C2 at 91.3%; removing the 4 db-pool lines
  keeps C1 top and collapses C2 to 0.6%. These perturbation tests are the strongest evidence
  in the suite — they prove the ranking responds to its input, which is the §3 re-rollability
  criterion in miniature.
- **TriageState (8):** reject/restore/reset, last-cause guard, idempotency, exact renormalised
  shares (C1 88.4/C2 11.6 after rejecting C3; C2 63.9/C3 36.1 after rejecting C1; 100% single
  survivor).
- **RoomState (14):** grab → fix panel verbatim (4 steps, "error rate 61% → 9% in 90s"),
  decoy grab with no invented fix, grab-after-reject-C1 → no fix, re-grab determinism,
  grab-rejected/unknown/idempotent, cannot-reject-grabbed, grab survives reject-of-another,
  release, reset.
- **TimeAxis (24):** axis bounds 03:12:00–03:21:30, per-service step functions at exact minutes,
  causal order pay-gw → checkout → inventory with the first-ERROR tie-break, wavefront at five
  moments, live support/pinned/contradict at exact timestamps, implicated causes, recovery at
  03:20:00, narration strings, scrub clamping, and scrub/grab/reject independence.

**Only asserted (weak assertions — `contains`/`assertTrue` on values the test doesn't pin):**
- `collapseLabelNeverReadsZeroLogLines` — `assertFalse(contains(...))`; the label's content is
  pinned elsewhere, so this is fine.
- Narration tests use `contains()` on substrings — a garbled narration that still contains the
  clock and a service name would pass. Low stakes: the strip is `GONE` in the current UI.
- The F2 grammar bug shows the failure mode of exact-value tests: `rejectDownToOneCauseGives100Percent`
  pins the *wrong* string ("1 causes"), so the suite green-lights a visible defect.

**Untested:**
- **`Json.kt` — zero tests.** Malformed JSON, truncated input, bad escapes, bad numbers (F7),
  duplicate keys, trailing characters. The parser is exercised only incidentally, on the happy
  path, by every test's bundle load.
- **`Model.kt` `fromJson` error paths — zero tests.** Missing fields, wrong types, bad timestamps,
  unknown service state, empty `logLines` (would throw in `TimeAxis.minOf`), duplicate ids,
  unchecked `formatVersion`.
- **`MainActivity` — zero tests.** No Robolectric, no instrumentation tests (`build.gradle.kts`
  declares only `testImplementation(libs.junit)`). All UI logic — staging delays, card rendering,
  the F2 grammar bug, the F3 contradiction, headline rendering/clipping (F8), seekbar mapping,
  reset-button visibility, status-line text — is untested. The "55/55" figure covers the engine
  and the state machines; the thing the camera sees has no tests.
- **No second bundle / seed.** Nothing loads any incident but 4815, so F5 is untested and the §3
  re-roll acceptance test has no harness.
- **No golden-path demo test.** Nothing drives load → collapse → reject → grab → scrub → reset
  end to end.
- **No all-rejected guard test.** `scoreBundle` with every cause rejected would produce `NaN`
  shares (latent, unreachable via UI).

**Bottom line on coverage:** the suite is unusually good for a spike where it exists — exact
numbers cross-checked against Python, perturbation tests that prove input-sensitivity — and
honest about where it doesn't: the parser, the bundle loader, and the entire Activity are
uncovered, and the suite's one exact-value test on the single-cause headline pins a bug
instead of catching it.
