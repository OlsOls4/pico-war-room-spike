# War-Room — Principal Engineer Review (Loop 1, Architecture Lens)

- **Reviewer:** Principal Software Engineer (architecture lens)
- **Date:** 29 Nov 2026
- **Snapshot reviewed:** v3, `spike-build/war-room/` — classic Android Views, package `com.pico.warroom`, PICO Spatial SDK BOM 6.2.8
- **Files read in full:** `MainActivity.kt` (924 lines), `Scorer.kt` (254), `RoomState.kt` (198), `TimeAxis.kt` (189), `Model.kt` (179), `Json.kt` (165), `TriageState.kt` (52); all four test files; `app/build.gradle.kts`, `gradle/libs.versions.toml`, `AndroidManifest.xml`; `incident-4815.json` (md5 `bd57f95c…`, identical in `assets/` and test resources); `WAR-ROOM-REFINED-DESIGN.md` §3/§5.
- **Test evidence:** prior run artifacts in `app/build/test-results/testDebugUnitTest/` (29 Nov 14:10) show 14 + 9 + 24 + 8 = **55 tests, 0 failures, 0 errors, 0 skipped**. I could **not** re-run the suite in this VM — no Java on `PATH`, `JAVA_HOME` unset, `./gradlew` fails before starting — so 55/55 is verified from the stored XML, not from a fresh run.

## (a) Verdict

**The non-UI core is genuinely good engineering. The UI/spatial layer is where the entry's claims outrun the code — and the next two features are blocked by hard-coding, not by hard problems.**

Most consequential finding first: **re-rollability (refined design §3) is currently impossible without editing source code, in two independent places.** `Scorer.RULES` is keyed by literal cause IDs `C1`/`C2`/`C3` with incident-specific substrings (`Scorer.kt:46–62`), and `MainActivity.curatedEvidence` hard-codes full evidence strings keyed by the same IDs (`MainActivity.kt:102–107`). A generated incident with new cause IDs crashes the scorer (`error("no scorer rules…")`); the same IDs with a different fault scores wrong silently; and the UI would still display incident-4815's evidence lines. Until both are data-driven, the "agent" can only ever triage the one canned incident — which is exactly the scripted-animation reading §3 warns the judges will (rightly) make. Everything else in this review is secondary to that.

What is sound, and should not be rewritten:

- **Clean layering, one direction, no cycles.** `assets/incident-4815.json` → `JsonParser` → `IncidentBundle` (pure data) → `Scorer` (pure function) → `TriageState` → `RoomState` → `TimeAxis` → `MainActivity` (rendering only). `Scorer`, `TriageState`, `RoomState`, `TimeAxis` import nothing from Android — they are JVM-testable, and the tests prove it.
- **The scorer is honest.** `Model.kt` deliberately does not model `ground_truth_cause_id` even though the JSON carries it (`"ground_truth_cause_id": "C1"` is present in the file; the parser ignores it). `ScorerTest.scorerNeverReadsGroundTruth` flips and deletes the field and the ranking does not move. The perturbation tests are the load-bearing ones: neutralising the 41 `connect timeout` lines flips the top cause to C2 at 91.3%; removing the 4 db-pool lines collapses C2 to 0.6% while C1 stays top. The scorer is demonstrably sensitive to its input, not theatre.
- **The state machines are well-designed.** `RoomState.arrangement` is a pure derivation of (rejected set, grabbed cause) — deterministic, tested across grab/re-grab/reject/release/reset. The grab never auto-fires (only the GRAB button calls `room.grab()`). Scrubbing is display-only and never touches ranking, grab, or rejects (tested). The last surviving cause cannot be rejected. The collapse-accounting invariant (`kept + duplicate + stale + unrelated == total`) is enforced in `CollapseAccounting.init`.
- **Justified trade-offs.** Views over Compose (Spatial SDK Views path, emulator-proven); hand-rolled JSON parser over `org.json` (documented reason: `org.json` is stubbed on the JVM so unit tests would throw); deterministic scorer over an LLM (keyless, reproducible, exactly portable from the Python scorer — 82.9/10.9/6.2 reproduced exactly); a frozen bundle for the spike (correct at the time, now the binding constraint).

What is not yet true, and must not be scored as if it were: **there is no spatial code in this app.** Zero `com.pico.spatial.*` imports in `src/` (verified by grep). Plain `Activity` + `Theme.Material`, `ScrollView` + `LinearLayout`, no XR manifest config. `tracking` and `sense` are linked in `build.gradle.kts` but nothing calls them. The "room re-arranging" is a vertical list reordered with alpha/margin changes; the "walkable time axis" is a `SeekBar` plus a row of icons. That is an honest spike position — but Spatial Experience Design currently rests on a promise, and the known adb-tap grab failure is structural: no controller-input path exists at all, only the GRAB-button fallback.

## (b) Findings

### F1 — Scorer rules hard-coded per cause ID: re-roll is impossible, new causes crash
- **File:** `Scorer.kt:46–62` (`RULES` map), `Scorer.kt:80,91,181` (`error("no scorer rules for cause …")`).
- **Risk:** Any incident whose causes are not exactly C1/C2/C3 with these exact symptoms either throws (new IDs → `error()` from `scoreBundle`, which propagates through `RoomState`'s `fixCauseId` init into `onCreate`'s catch-all and lands the user on a red error screen) or scores wrong silently (same IDs, different fault — e.g. a certificate-expiry incident still scored by "connect timeout"/"pool"/"config drift" patterns). The per-cause `linkedService` is data-driven (from the bundle), but the patterns — the actual intelligence — are compiled in. This single fact blocks refined-design §3 end to end.
- **Severity:** High.
- **Fix:** Move the rules into the bundle format (v1.1): each cause carries its own `support_patterns` / `contradict_patterns` (and the spike/error-rate weights stay global constants). `Scorer` reads rules from `Cause`, never from a static map. Unknown/missing patterns fail loudly at generation/parse time, not at score time. Keep the 4815 numbers pinned by the existing regression test.
- **Effort:** Medium (half a day: format change + `Model`/`Scorer` edit + generator-side emission + tests).
- **Acceptance:** (i) Two bundles with different cause IDs and different fault types score correctly with zero code change; (ii) `ScorerTest.rankingMatchesPythonScorerExactly` still passes unchanged on 4815; (iii) a bundle with a cause missing its patterns is rejected at load with a named error, never a mid-render crash.

### F2 — Curated evidence is hard-coded strings in the UI, and one is not verbatim
- **File:** `MainActivity.kt:94–107` (`curatedEvidence`), `:302` (hard-coded `"INC-4815 · 03:14–03:16 UTC"` meta line), `:175–183` (`collapseLabelSpanned` searches the literal `"3 causes"`).
- **Risk:** (i) Re-roll breaks visibly: any new incident still shows 4815's evidence text. (ii) **Verified defect:** the C1/C3 curated string is *not* the bundle line, despite the comment claiming it "matches on every word and number". Bundle L055 reads `pay-gw deploy v2.14.3 finished; config drift detected: connect_timeout=30s (expected 5s) — upstream closes idle connections at 5s`; the curated string drops `finished;` and `detected:` and re-punctuates (`deploy v2.14.3: config drift — …; upstream …`). L133 is correctly derived (only the `db ` prefix dropped). The C1/C3 sharing of L055 *is* correct — both causes pin L055 in the bundle — but the text shown is an edit, not a quote, which undercuts the "evidence is objects, not footnotes" claim. (iii) The `"3 causes"` span silently disappears after a reject (`200 lines → 2 causes`), so rank-1 red highlighting is inconsistent.
- **Severity:** High (for re-roll; the verbatim drift itself is small but it is a trust claim).
- **Fix:** Derive the curated line from the bundle: per card, take the earliest live pinned evidence ID (`room.livePinned(causeId)` already exists and is time-ordered), look up its `LogLine`, render `id + timestamp + message` with only the service-name prefix stripped programmatically. Derive the meta line from `bundle.incidentId` + `windowStart/windowEnd`. Span the dynamic cause-count suffix, not a literal.
- **Effort:** Small (one focused edit + a test asserting displayed text equals bundle message minus prefix).
- **Acceptance:** (i) A bundle with different evidence lines renders correctly with no code change; (ii) a unit/instrumentation check asserts the shown line equals the bundle line modulo the documented prefix strip; (iii) rejecting a cause keeps the red span on the surviving count.

### F3 — No spatial placement: the entry's central claim has no implementation behind it
- **File:** `app/src/main/AndroidManifest.xml` (plain activity, no XR config), `MainActivity.kt` (entire UI is `ScrollView`/`LinearLayout`/`SeekBar`), `app/build.gradle.kts` (`tracking` + `sense` linked, zero call sites).
- **Risk:** The two highest-weighted rubric areas (Innovation 5→7, Spatial 5→8 in the refined design) depend on space being load-bearing. Today the shuffle test from §2 fails trivially: shuffling the list order loses nothing, because position carries no meaning. The grab-via-adb failure is not a bug in a spatial path — there is no spatial path; the GRAB button is the *only* input. A judge running the APK sees a well-built 2D triage list, not a room.
- **Severity:** High (for the score the entry is aiming at; low as a crash risk — the 2D app demonstrably works).
- **Fix:** Do not claim spatial until one real placement lands. Smallest real step: place the three cause cards as Spatial panels at distinct depths/positions through `core`/`foundation` (Views path), with the room re-arrange expressed as panel positions driven by the *existing* `RoomState.arrangement` (CENTRE / RECEDED / REJECTED_DIMMED already encode exactly this — the state machine is ready, only the renderer is 2D). Keep the GRAB button as the fallback input. Verify the exact Spatial Views panel API against BOM 6.2.8 docs before estimating — I did not verify that API surface in this review.
- **Effort:** Medium–Large (new renderer behind the existing state machine; API verification first).
- **Acceptance:** (i) Cards occupy distinct 3D positions in the emulator and move when `arrangement` changes; (ii) the 2D fallback still works (GRAB button); (iii) a cold viewer can say which card is "in front" without reading text.

### F4 — "Fix verified" ending is unearned: recovery shows even if no fix is ever grabbed
- **File:** `TimeAxis.kt:103–112` (`recoveryStart`, `recoveredAt` — pure functions of `service_states`), `RoomState.kt:101–105` (`fixPanel`), `Model.kt` (fix `expectedEffect: "error rate 61% → 9% in 90s"` is a bundle string, never computed).
- **Risk:** Scrubbing to the end of the axis shows all services OK and narration "all recovered" regardless of whether the operator grabbed anything. The recovery is baked into `service_states`, not caused by the fix. The demo's closing beat (§1, 55–60s: "Checkout recovering — 03:21") therefore proves nothing about the fix — and a judge who grabs the *decoy* (C2/C3) and scrubs to the end sees the same recovery, which actively teaches the wrong lesson. Separately, `expectedEffect` is an unverified claim in data.
- **Severity:** Medium.
- **Fix:** Compute the before/after check from the log lines: after a grab, compare the linked service's error rate in a window before the fix time vs after it (the data exists — `service_states` recovery at 03:20 and log lines to 03:21:30). Show "fix verified" only when the grabbed cause's fix is applied *and* the computed error rate falls; show "incident ended — fix not applied" when scrubbing with no grab; show a distinct state for a decoy grab. Do not render `expectedEffect` as fact — label it as the bundle's prediction until the computed check confirms it.
- **Effort:** Medium (pure function + UI state; no format change needed if fix time is taken from first RECOVERING snapshot).
- **Acceptance:** (i) No grab + scrub to end → recovery shown as incident outcome, not fix verification; (ii) grab C1 + scrub past 03:20 → computed before/after error rate displayed; (iii) grab decoy + scrub to end → no "fix verified" state appears.

### F5 — Wavefront is a 3-step jump, not a moving boundary
- **File:** `TimeAxis.kt:44–52` (`flipTimes` from per-minute snapshots), `:85–93` (`wavefrontAt`), `TimeAxisTest.kt:98–130`.
- **Risk:** `pay-gw` and `checkout` both flip in the 03:14:00 snapshot, so `positionFraction` jumps 0 → 0.67 → 1.0 — the wavefront crosses two services in a single scrub tick and then sits still for two minutes while `checkout` worsens (degraded → down at 03:15) with no wavefront movement. The narration at 03:14:30 says "wavefront at checkout: degraded" while `pay-gw` is DOWN — the frontier is the *last* crossed service, which understates severity. The §2 promise ("stand at the exact point where the wavefront starts") has no continuous point to stand at.
- **Severity:** Medium (weakens the named spatial mechanic; not a correctness bug — the step function is faithful to the snapshot data).
- **Fix:** Derive sub-minute ordering from the log lines: order the wavefront by each service's first ERROR line (`firstErrorTime` already exists) where snapshots tie, and/or interpolate the frontier between snapshot minutes. At minimum, make the narration name the worst state crossed, not just the latest.
- **Effort:** Small–Medium.
- **Acceptance:** (i) Scrubbing 03:14:00→03:14:30 shows the wavefront *deepening* (checkout degraded → down) as a visible change, not a static 2/3; (ii) cold-viewer test: a fresh viewer narrates "fault moved from pay-gw to checkout" from the scrub alone.

### F6 — MainActivity is a god-file; the next three features all land in it
- **File:** `MainActivity.kt` (924 lines, already rewritten twice per the task brief). Six parallel rank mappings that must stay in sync (`rankColor`, `titleSize`, `shareSize`, `edgeBarWidth`, `barHeight`, `cardPadding` — six separate `when (rank)` blocks), plus layout, styling, staging, and behaviour. Two paths build the same cards: `stageCollapse()` incrementally `addCard()`s on timers, while `renderCards()` removes all views and re-adds them (and also re-runs `updateTimeline()` + `setAccounting()`; the staged path does not).
- **Risk:** Every upcoming feature — wavefront rendering, re-roll control, fix-verified panel — is an edit to this file, in the same 900 lines, with the two render paths able to diverge silently (they already differ in which refresh steps they run). Rank styling can drift (change one `when`, miss another) with no test able to catch it — there are no UI tests.
- **Severity:** Medium (velocity/quality risk, not a current defect).
- **Fix:** Extract a `RankStyle` data class (one `when (rank)` producing size/color/width/padding together); extract a `CauseCardView` factory (or a `CardRenderer` taking `RankedCause` + `RoomState`) so `stageCollapse` and `renderCards` share one build path; extract the timeline row into its own view. Do not introduce Compose or a ViewModel framework — a plain extraction preserves the Views/Spatial path.
- **Effort:** Medium (half a day, mechanical, behaviour-preserving).
- **Acceptance:** (i) `MainActivity.kt` under ~400 lines or card rendering in its own file; (ii) exactly one `when (rank)` for styling; (iii) staged and re-rendered cards produced by the same function (delete one call path or prove both delegate to it); (iv) 55/55 tests still pass, behaviour unchanged on the emulator.

### F7 — No lifecycle handling: rotation loses all operator state; staged callbacks can fire on a dead Activity
- **File:** `MainActivity.kt:75` (`Handler`), `:560–570` (`stageCollapse` posts at 600/900/1300/1700 ms), `AndroidManifest.xml` (no `configChanges`).
- **Risk:** Verified by grep: zero lifecycle overrides — no `onDestroy`, `onSaveInstanceState`, `onPause`, no `ViewModel`. Rotating the emulator recreates the Activity, discards the grab/reject/scrub state, and restages the collapse from scratch. The posted lambdas capture the Activity; if it is destroyed before they fire, `addCard`/`setAccounting` run against a dead Activity (leak at best, crash at worst). Unlikely to be hit in a 60-second fixed-orientation demo, but it is exactly the kind of thing a judge rotating a device, or a second demo run, will hit.
- **Severity:** Medium.
- **Fix:** Cancel pending handler callbacks in `onDestroy`; persist `rejectedIds` + `grabbedCauseId` + `scrubTime` in `onSaveInstanceState` and restore them (or hold `RoomState` in a `ViewModel` — the state classes are already lifecycle-free, so this is cheap).
- **Effort:** Small.
- **Acceptance:** (i) Rotate the emulator mid-demo → grab, rejects, and scrub position survive; (ii) no handler callback fires after `onDestroy` (verified by rotation + log, or by test on the state-restore path).

### F8 — Repeated full re-scoring on every getter: accidental cost, no caching
- **File:** `TriageState.kt:21–27` (`ranking` and `collapse` recompute on every access), `RoomState.kt:45` (`fixCauseId` scores once at init — fine — but `arrangement` re-reads `ranking`, so one `renderCards()` triggers several full `scoreBundle` runs), `TimeAxis.kt:146` (`implicatedCauses` re-scores the whole bundle to get rank order), `Scorer.kt:251` (`scoreBundle` also recomputes `collapseAccounting`, which `TriageState.collapse` then recomputes separately).
- **Risk:** At 200 lines this is sub-millisecond per call and **not** a performance defect today — I am not claiming one. The risk is architectural: getters with hidden O(causes × lines) cost and duplicated work, which becomes real the moment bundles get bigger (a generator producing 2,000-line incidents) or re-roll re-scores per frame during scrubbing. `MainActivity.renderCards()` → `room.ranking` + `room.arrangement` (ranking again) + per-card `liveSupport`/`liveContradict`/`livePinned` (each re-scans all lines through the pattern lists) is on the order of 5–8 full scorings per render.
- **Severity:** Low.
- **Fix:** Cache the `ScoreResult` in `TriageState`, invalidated only on reject/restore; cache per-cause support/contradict lists once per bundle in `Scorer`/`TimeAxis` (they are pure functions of the bundle). Keep the public getters' signatures.
- **Effort:** Small.
- **Acceptance:** (i) A counting test/wrapper proves one state change causes exactly one `scoreBundle` evaluation; (ii) all 55 tests still pass with identical numbers.

### F9 — Single-fix model: the most interesting operator path dead-ends
- **File:** `RoomState.kt:44–45,101–105` (`fixCauseId` = original #1; `fixPanel` null otherwise), `RoomStateTest.kt:rejectTopCauseThenGrabDecoyHasNoFixPanel` (documents the behaviour as intended).
- **Risk:** Reject C1 (the top cause — the operator disagreeing with the agent is the trust behaviour §4 wants to showcase), grab the new #1 C2, and the room re-arranges but there is no fix — the demo's climax is a "No prepared fix for this cause" line. The behaviour is tested and deliberate given the format, but the format is the constraint: one `fix` per bundle, not per cause. A judge who tests the reject path — the path the design most wants them to test — gets the weakest ending.
- **Severity:** Low–Medium.
- **Fix:** Bundle format v1.1: optional `fix` per cause (nullable). `fixPanel` becomes "the grabbed cause's fix, if it has one". Decoys without a prepared fix keep the honest null state.
- **Effort:** Small–Medium (format + generator + the UI already handles null).
- **Acceptance:** (i) Grabbing any cause that carries a fix shows its fix panel; (ii) a cause without one still shows the honest "no prepared fix" state; (iii) 4815 behaviour unchanged (only C1 has a fix).

### F10 — Hand-rolled JSON parser has no direct tests
- **File:** `Json.kt` (165 lines), no `JsonTest.kt` — the parser is exercised only indirectly through bundle loads.
- **Risk:** `number()` accepts malformed numbers (it consumes `[0-9.eE+-]` greedily; `"1.2.3"` reaches `toDouble()` and throws) and missing-field access throws `error()` with a bare message. Mitigated in practice: `MainActivity.onCreate` catches load failure and shows a red error screen, and `ScorerTest` covers ground-truth removal. But a generator emitting slightly malformed JSON in front of a judge would surface as an unhelpful crash-to-error-screen with no diagnostic.
- **Severity:** Low.
- **Fix:** Add `JsonTest` (malformed numbers, trailing characters, bad escapes, missing fields, nested structures) — or keep the parser and add a validating load step that names the offending field. Do not swap in `org.json`: the JVM-stub reason in the file header is valid for tests.
- **Effort:** Small.
- **Acceptance:** Malformed-input cases fail with a named error; the valid bundle still parses to identical values.

## (c) Highest-upside engineering improvement (required deliverable)

### Build the seeded incident generator as a clean in-app module, with the scorer deriving (never hard-coding) ground truth

**What:** A `Generator` module (`IncidentGenerator.kt`, pure Kotlin, no Android deps, same package) that takes a seed and produces a valid `IncidentBundle` — plus the two format changes that make it possible (F1: per-cause scoring patterns in the bundle; F9: optional per-cause fix). The generator owns: fault-type template selection (bad deploy / pool exhaustion / upstream degradation / config drift / certificate expiry — the §3 set), affected service, timing offsets, which log lines are true evidence vs decoys, and `service_states` snapshots. It emits `ground_truth_cause_id` into the bundle for the *test harness only*; the app path never reads it (the existing `Model` exclusion stays). The UI changes are the F2 derivation (curated line from the bundle) plus a visible "New incident" control showing the seed.

**Criterion moved:** Technical Implementation primarily — this is the difference between "deterministic scorer proven on one frozen bundle" and "an agent that triages unseen incidents". It also moves Innovation (real decoys that survive a first glance, §3) and protects the entry against the single most damaging judge inference: *scripted animation*.

**Why this, not the spatial placement (F3):** Spatial placement is the larger score swing on paper, but it carries unverified SDK API risk (I could not confirm the Views panel API for BOM 6.2.8 from the code) and it decorates a triage that is still canned. The generator removes the two hard-coded fragilities, is buildable entirely in Views on the current SDK with zero new API surface, reuses the already-excellent scorer/state machines unchanged, and produces a *testable* claim: a fresh seed is a fresh decision. It also de-risks the video — the "New incident" re-roll can be filmed.

**Effort:** Medium (1–2 focused days: generator + format v1.1 + F2 derivation + tests). **Dependencies:** F1 (per-cause patterns) and F2 (derived evidence) are prerequisites, not follow-ups — do them inside this change. F9 (per-cause fix) is a small included format addition. No new dependencies, no accounts, no spend, no Spatial API verification needed.

**Observable acceptance conditions:**
1. `Generator.generate(seed)` returns a valid bundle for at least 3 distinct seeds; each parses, scores, and renders with zero code change.
2. Two different seeds produce a **different correct cause**, different pinned evidence lines, and the same three-card structure (the §3 acceptance test, automated as a unit test).
3. The scorer ranks both correctly **without reading ground truth**: flipping/deleting `ground_truth_cause_id` on generated bundles leaves the ranking unchanged (extend the existing `scorerNeverReadsGroundTruth` test to generated bundles).
4. A perturbed log line in a generated bundle demonstrably moves the ranking (extend the perturbation tests to a generated bundle).
5. Seed 4815 still reproduces the frozen numbers exactly (C1 79.78 / 82.9%, collapse 64/119/9/8) — the generator must be able to emit the frozen bundle as a regression case, or 4815 stays as the pinned fixture.
6. The UI shows the generated incident's own evidence lines (F2) and the seed on screen ("Incident #N"); no hard-coded C1/C2/C3 string remains in `MainActivity.kt` (grep-verifiable).
7. All existing 55 tests still pass, plus new generator tests (seed determinism: same seed → identical bundle; decoy strength: each generated incident's top-two causes are within a stated share margin, so the answer is not obvious from the symptom alone).

**Runner-up (do next, not instead):** F3 — one real spatial placement of the three cards driven by the existing `RoomState.arrangement`. It is the right second step precisely because the arrangement state machine is already correct; only the renderer needs to become spatial.

## (d) Verified defects vs design opinions

### Verified defects (observed in the code/data, with the evidence)

| # | Defect | Evidence |
|---|---|---|
| D1 | Scorer rules hard-coded by cause ID; new cause IDs crash, same IDs + new fault score wrong | `Scorer.kt:46–62` static `RULES`; `error()` at `:80,91,181`; grep shows no other rule source |
| D2 | Curated evidence strings hard-coded in UI; C1/C3 string is not the verbatim bundle line | `MainActivity.kt:102–107` vs bundle L055 (verified by direct comparison: `finished;` and `detected:` dropped) |
| D3 | Zero spatial API usage; tracking/sense linked but uncalled; "room" is a reordered list | `grep -r "com.pico.spatial"` over `src/` returns nothing; manifest has no XR config; `build.gradle.kts` links the libs |
| D4 | Recovery/"fix verified" shows with no grab; `expectedEffect` is an unverified bundle string | `TimeAxis.recoveryStart/recoveredAt` are pure functions of `service_states`; no code path conditions recovery on `grabbedCauseId` |
| D5 | No lifecycle handling; rotation loses grab/reject/scrub; staged `Handler` callbacks can fire on a dead Activity | `grep` for `onDestroy\|onSaveInstanceState\|onPause\|removeCallbacks\|configChanges` returns nothing |
| D6 | Wavefront jumps 0 → 2/3 → 3/3 in one-minute snapshot steps; frontier understates severity at 03:14:30 | `TimeAxis.kt:44–52,85–93`; `TimeAxisTest.wavefrontCrossesPayGwAndCheckoutInTheSameMinute` asserts the jump |
| D7 | Full re-scoring on every getter; ~5–8 scorings per card render, `collapseAccounting` computed twice per score | Call-site grep: `TriageState.ranking`/`collapse`, `RoomState.arrangement`, `TimeAxis.implicatedCauses`, `Scorer.scoreBundle:251` |

### Design opinions (judgement calls, not defects — evidence that would settle each)

| # | Opinion | Evidence that would settle it |
|---|---|---|
| O1 | MainActivity at 924 lines will block the next features; extract card/timeline rendering now | Settle by attempt: time the wavefront or re-roll change as an edit to `MainActivity.kt` vs to an extracted renderer; if the edit touches >2 unrelated sections, the extraction was owed |
| O2 | The single-fix model (F9) weakens the reject path more than the format saving is worth | Settle by cold test: have a fresh viewer reject C1, grab C2, and report whether the "no prepared fix" ending reads as honest or as a dead end |
| O3 | The 2D list + SeekBar is an acceptable stand-in for the spatial room *for the spike*, but must not be scored as spatial | Settle by the §2 shuffle test once F3 lands: shuffle card positions in space; if nothing is lost, the layout is decoration and the Spatial score is unearned |
| O4 | Hand-rolled JSON is the right call (org.json JVM stub), but it needs direct tests | Settle by writing `JsonTest` with malformed inputs; if any malformed input produces a confusing failure, the tests were owed (F10) |
| O5 | The "200 lines → 3 causes" headline being fixed separately is the right priority order vs the generator | Settle by cold video test: if a sound-off viewer cannot state the 200→3 claim from the first 10 seconds, the headline matters more than re-roll for the video; if they can, the generator matters more for the live APK |
| O6 | Caching the score (F8) is premature optimisation at 200 lines and should ride along with the generator, not precede it | Settle by measurement: profile one `renderCards()` on the emulator; if a render exceeds ~16 ms, cache first; if not, defer |

### Things I checked and found sound (so they are not filed as findings)

- Scorer never reads ground truth (test + `Model.kt` exclusion + parser ignoring the field).
- Perturbation sensitivity (41-line neutralisation flips the ranking; 4-line removal collapses C2).
- Grab never auto-fires; scrub is display-only; last-cause reject guard; collapse invariant in `init`.
- `TimeAxis` correctly refuses to flip a service on ERROR lines alone (inventory flips at 03:16 with zero ERRORs; auth has two ERRORs at 03:13 and never flips) — the snapshot-driven design is faithful to its data.
- Test/resource bundle copies are byte-identical (md5 `bd57f95c…` for both).
- The `onCreate` load-failure path degrades to a readable error screen rather than a crash.
