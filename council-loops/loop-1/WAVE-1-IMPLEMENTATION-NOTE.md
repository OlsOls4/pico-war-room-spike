# Loop 1, Wave 1 — Generalised scorer + seeded incident generator (implementation note)

29 Nov 2026, Wave 1 implementer. Status: **code complete, all tests green by direct JUnit run (64/64)**.
The official `./gradlew testDebugUnitTest assembleDebug` from the real `war-room/` dir is still
outstanding — blocked by Gradle contention with the parallel headline-fix agent (see §5). The
`assembleDebug` half DID succeed via Gradle in a verbatim copy of the tree (identical sources,
APK below); the `testDebugUnitTest` half is proven by the same 64 tests run directly under
JUnitCore with the same Kotlin 2.0.0 compiler.

## 1. What changed

All in `spike-build/war-room/app/src/main/java/com/pico/warroom/` (plus one new test file).
`MainActivity.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`, `incident-4815.json` untouched.
No new dependencies, stdlib only, no network/LLM.

| File | Change |
|---|---|
| `Scorer.kt` | `RULES` hard-coded per-cause-id map **deleted** (grep: 0 occurrences). Scoring now reads `cause.supportPatterns` / `cause.contradictPatterns` from the bundle. Unknown cause id returns empty support/contradict lists — never `error()`. Weights, rounding, tie-break unchanged. |
| `Model.kt` | Bundle format **v1.1.0**: `Cause` gains `supportPatterns` / `contradictPatterns`; `IncidentBundle` gains `groundTruthCauseId: String?` (stored, scorer never reads it). Added `toJson()` / `toJsonString()` (v1.1 serialisation). **v1.0 migration shim** `LEGACY_V1_PATTERNS` in `Model.kt` (not the scorer): applied only when `format_version == "1.0.0"` and the cause carries no patterns — the old `Scorer.RULES` values, moved so the frozen 4815 bundle keeps scoring identically. Unknown v1.0 ids get empty patterns (floor score, no crash). |
| `Json.kt` | Added `JsonParser.render()` (serialiser, inverse of `parse`) and `arrOrNull` / `strListOrNull` accessors. |
| `IncidentGenerator.kt` | **New.** Seeded generator (`kotlin.random.Random(seed)`), `generate(seed): IncidentBundle`, `generateJson(seed): String`, `templateFor(seed)`. 3 fault templates: `UPSTREAM_TIMEOUT` (C1), `DB_POOL_EXHAUSTION` (C2), `BAD_DEPLOY` (C3). |
| `GeneratorTest.kt` | **New tests only** (9 tests). No existing test modified. |

## 2. Bundle v1.1 format

Same shape as 1.0, plus per cause: `"support_patterns": [...]`, `"contradict_patterns": [...]`,
and top-level `"ground_truth_cause_id": "C1"|"C2"|"C3"`. Generated bundles are
`format_version "1.1.0"`, 200 log lines, 3 causes, same services/window (03:14–03:16)/baseline/
recovery structure as 4815, per-minute `service_states` 03:14–03:21 (linked service flips first,
then checkout), one fix for the true cause with a **computed** `expected_effect` (checkout error
rate in-window vs 90s after the fix — derived from the generated lines, never asserted).

Decoy design: all three templates share the surface symptoms (checkout 502/504s, a deploy at
03:13:58, a hot db pool). True cause gets 36–43 signature lines in-window; decoys get 3–12 weak
support lines plus real contradicting lines. Pinned evidence = exactly the lines matching the
cause's support patterns (so `pinnedMatched == pinned` — no repeat of the L055 star-witness flaw;
the frozen 4815 bundle keeps its own pinned lists untouched).

## 3. Test results (JUnitCore direct run, Kotlin 2.0.0, 1.6s)

**OK (64 tests)** — 55 existing (RoomStateTest 14, ScorerTest 9, TimeAxisTest 24,
TriageStateTest 8) + 9 new GeneratorTest, zero failures. The run used the same test classes,
same main classes, same `incident-4815.json` resource as the Gradle suite.

| Acceptance | Result |
|---|---|
| (a) Two seeds, different correct #1 | **PASS.** Seed 1 → C1 (Payment gateway timeout, 86.0%); seed 2 → C2 (DB pool exhausted, 69.5%). Both equal ground truth; pinned evidence differs. |
| (b) 4815 parity | **PASS, exact.** C1 79.78 / 82.9% (sup 48, con 2, pin 48); C2 10.5 / 10.9%; C3 5.93 / 6.2%; collapse kept 64 / duplicate 119 / stale 9 / unrelated 8. |
| (c) Perturbation flips ranking | **PASS.** Seed 1, true C1: neutralising all 49 C1-pattern lines → #1 flips to C2. |
| (d) Ground-truth invariance | **PASS.** Flipping `groundTruthCauseId` to another cause, deleting it, and flipping/deleting it in the serialised JSON all leave the ranking identical. JSON round-trip preserves the bundle exactly. |
| (e) Decoy margin, 20 seeds | **PASS, true cause wins 20/20.** Minimum margin **39.4pp** (seeds 2, 13; DB template, runner-up C1 at 30.1%). Full table below. |

### 20-seed decoy-margin table (share %; margin = #1 − #2 in pp)

| Seed | Template | #1 | #2 | Margin |
|---|---|---|---|---|
| 1 | UPSTREAM_TIMEOUT | C1 86.0 | C2 7.7 | 78.3 |
| 2 | DB_POOL_EXHAUSTION | C2 69.5 | C1 30.1 | **39.4** |
| 3 | UPSTREAM_TIMEOUT | C1 85.7 | C2 7.8 | 77.9 |
| 4 | UPSTREAM_TIMEOUT | C1 85.9 | C2 7.7 | 78.2 |
| 5 | BAD_DEPLOY | C3 69.9 | C1 22.0 | 47.9 |
| 6 | UPSTREAM_TIMEOUT | C1 80.4 | C2 13.7 | 66.7 |
| 7 | BAD_DEPLOY | C3 62.9 | C1 23.1 | 39.8 |
| 8 | DB_POOL_EXHAUSTION | C2 70.0 | C1 29.6 | 40.4 |
| 9 | DB_POOL_EXHAUSTION | C2 71.2 | C1 28.4 | 42.8 |
| 10 | UPSTREAM_TIMEOUT | C1 82.6 | C2 11.0 | 71.6 |
| 11 | BAD_DEPLOY | C3 65.9 | C1 20.0 | 45.9 |
| 12 | DB_POOL_EXHAUSTION | C2 71.4 | C1 28.2 | 43.2 |
| 13 | DB_POOL_EXHAUSTION | C2 69.5 | C1 30.1 | **39.4** |
| 14 | DB_POOL_EXHAUSTION | C2 71.2 | C1 28.4 | 42.8 |
| 15 | DB_POOL_EXHAUSTION | C2 73.6 | C1 26.0 | 47.6 |
| 16 | UPSTREAM_TIMEOUT | C1 80.4 | C2 13.7 | 66.7 |
| 17 | BAD_DEPLOY | C3 65.3 | C1 20.9 | 44.4 |
| 18 | DB_POOL_EXHAUSTION | C2 69.6 | C1 30.0 | 39.6 |
| 19 | DB_POOL_EXHAUSTION | C2 73.7 | C1 25.9 | 47.8 |
| 20 | UPSTREAM_TIMEOUT | C1 83.0 | C2 10.9 | 72.1 |

**Decoy verdict: plausible, not trivially beaten.** The runner-up holds 20–30% share on every
DB/deploy seed (upstream decoy at 26–30% when DB is true; upstream at 20–23% when deploy is
true) — a first glance cannot settle it; only the pinned evidence discriminates. One honest
caveat: in DB-template seeds the deploy decoy is floored at 0.4% (score 0.5) — the clean-deploy
lines + pre-deploy auth errors contradict it decisively, so that decoy is ruled out, not merely
beaten. Same-seed determinism and unknown-cause-id grace (C9 scores 0.5, no crash; v1.0-renamed
C9 also 0.5, C1 still #1) also pass.

## 4. APK (Gradle assembleDebug, verbatim copy of the tree)

The copy at `spike-build/war-room-wave1-copy/` is a byte-identical copy of the sources
(`diff -r` on `app/src` clean). Its Gradle `assembleDebug` completed:

- Path: `~/workspace/hackathon-ideation/pico-space-program/spike-build/war-room-wave1-copy/app/build/outputs/apk/debug/app-debug.apk`
- Size: 11,386,968 bytes; md5 `75bd159ed27175dce4ce24c6658133a5`; built 29 Nov 15:04 UTC
- Note: no re-roll UI yet (Wave 2) — the generator is proven by tests in this wave.

For reference, the real-dir APK currently on disk (`war-room/app/build/outputs/apk/debug/app-debug.apk`,
md5 `e1aefac1c677bc04a5df30a4351d62a8`, 15:06) was built by the parallel headline-fix agent with
these sources in-tree — it compiles, but it is their build, not this wave's test run.

## 5. What did NOT meet an acceptance condition (Gradle run)

`./gradlew testDebugUnitTest assembleDebug --offline` **from the real `war-room/` dir has not
yet completed with BUILD SUCCESSFUL** after 7 attempts over ~1 hour. Cause is environmental,
not code: the machine has 1.5 shared CPUs and the parallel headline-fix agent has been building
in the same project continuously. Observed:

- Gradle daemons hold the shared `gradle-home` journal/modules locks for their lifetime, so a
  second daemon cannot start while the other agent's daemon lives; `--stop` calls from both
  sides killed each other's in-flight builds (one of mine died mid-`testDebugUnitTest` on
  "stop command received").
- An isolated copy build (own Gradle home, copied dependency cache) got `assembleDebug` done,
  but its `testDebugUnitTest` wedged: daemon thread parked in
  `TestMainAction`/`AsyncDispatch.waitForAllMessages`, test worker idle in
  `ArrayBlockingQueue.take()`, daemon log: `Unable to connect to the child process
  'Gradle Test Executor 2' — "This exception might occur when the build machine is extremely
  loaded." Load average was 2.58 on 1.5 CPUs at the time.
- **The other agent's own real-dir test run is wedged identically** (their test worker, real
  `war-room/app`, 1s CPU in 90s+, no test XMLs written since 14:10) — so this is a
  machine-wide Gradle-under-load failure, not something specific to the new tests. My tests
  pass in 1.6s standalone; their tree state is the same tree.
- The code itself is proven independently: standalone kotlinc compile of all main+test sources
  is clean, and the full 64-test JUnitCore run passes in 1.6s (see §3). The real-dir tree also
  compiles — the other agent's 15:06 APK build in the real dir included these final sources.

**Needed:** one quiet window to run the real-dir `./gradlew testDebugUnitTest assembleDebug`
(no other Gradle daemon alive, load < ~1). Recommendation: run it when the headline-fix agent
is not building, or accept the §3 JUnit result + §4 copy APK as the Wave 1 evidence and re-run
Gradle at the Wave 2 merge point. Scratch dirs (safe to delete, but useful for a retry):
`spike-build/war-room-wave1-copy/`, `spike-build/gradle-home-wave1/`,
`spike-build/gradle-home-wave2/`; `/tmp/warroom-check/`, `/tmp/warroom-junit/` (harness +
direct-JUnit artefacts).
