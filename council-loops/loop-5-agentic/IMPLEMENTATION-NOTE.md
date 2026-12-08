# Workstream B — Agent Investigator: Implementation Note

**Build 9 (agent). APK md5 `b2b8508acbef5cd3bef9d136660386cc`, 13,140,964 bytes (13.1 MB).**
**Tests: 113/113 pass** (canonical `./gradlew testDebugUnitTest` on the Mac, 3 s).
VM and Mac source trees byte-identical after sync. APK at `loop-5-agentic/war-room-agent-debug.apk`
(also on the Mac as `~/pico-war-room/app-debug-v9-agent.apk`).

## What changed (5 files; frozen files untouched, root padding still dp(80f))

- **NEW `AgentInvestigator.kt`** — pure Kotlin, no Android/Compose. Policy v2
  (thorough investigator): rule (a) star-witness pull (conditional), rules
  (b)/(c)/(d) unconditional confirmatory checks, each once, tested-set +
  "no rule fires = conclude" so it terminates; 12-step cap is a safety bound.
  Duplicates `Scorer.matches` + the error-rate computation from public bundle
  data (binding decision, plan §2.5), pinned by parity tests. Never reads the
  answer key (grep test). `AgentStep` trace rows: number + scrub clock, verb
  (SENSE/TESTED/PULLED/SCRUBBED/GRABBED/VERIFIED/CONCLUDED/CONSIDERED),
  evidence as numbers, one conclusion ≤ 12 words.
- **NEW `AgentInvestigatorTest.kt`** — 10 tests (plan's 9 areas; termination
  split into two). 4815 produces the 8-step table with the corrected numbers
  (C3 5.93 → 0.93, share 6.2% → 1.0%; C1 79.78 unchanged, shares 87.5%/11.5%;
  pay-gw 95.3% (41 of 43) vs 0.0% baseline, spike 38.14, attribution 1.0).
  Property test: 3 seeds × 3 templates, agent concludes with the true cause
  as #1 without reading the answer key.
- **`RoomUiState.kt`** — idempotent `excludeLine(lineId)` wrapper; agent state
  (`agentSteps`, `agentRunning`, `agentPaused`, `agentDone`, `agentRunId`,
  all mutableStateOf); actions `startAgent` / `pauseAgent` / `resumeAgent` /
  `stopAgent` / `agentStep` / `agentSnapshot()`; `rerollIncident()` clears
  agent state. `startAgent()` is a no-op until `collapseStaged`.
- **`RoomUiStateTest.kt`** — +5 tests (10–14): actions, excludeLine
  idempotency, re-roll clears agent, waits-for-staging, word count
  unaffected (49/51 with a full trace present).
- **`WarRoomPanel.kt`** — `AgentDriver` (LaunchedEffect keyed on
  `agentRunId` + `agentPaused`, ~1.2 s/step, waits while `fixApplying`,
  run-id guards, pauses on rotation); trace UI below the cause cards +
  RUN INVESTIGATION / PAUSE / RESUME / STOP (RUN disabled until
  `collapseStaged`). Header: "Agent Investigator — deterministic, no LLM,
  no cloud." The agent IS the auto-demo (one mechanism, not two).

## Corrections to the plan (all documented in code + tests)

1. **Rule (b) scrubs to L076 (03:14:20), not L133 (03:15:40).** The plan's
   §2.4 table calls L133 "C2's earliest support line" — wrong. C2's support
   lines are L076 (03:14:20), L097, L128, L133. L133 is the *displayed*
   line, not the earliest. The binding policy (§2.2/§1.3, "earliest wins")
   points to L076. db is OK at both times, so observation and conclusion
   are identical either way.
2. **Step 7 evidence is "pay-gw 200s return", not "checkout 200s".** The
   plan says "checkout 200s return", but the observed recovery line is
   pay-gw 200 (L199) per the Wave 2a accuracy correction. The conclusion
   ("FIX VERIFIED — CHECKOUT RECOVERING 03:21.") is unchanged.
3. **SENSE includes all three breakdowns** (the plan's table abbreviates
   C2). C2: support 10.0, pinned 8.0, spike 0.0, contradict −7.5.
4. **Step 2 conclusion cut to 10 words** ("…, no longer a rival" dropped)
   — the plan's own wording runs to 14 words, violating its ≤ 12-word
   trace rule. The evidence still shows the reduction to 1.0%.
5. **Rule (a) marks the pulled rival as tested for rule (b)** (a pulled
   line was that rival's evidence). Without this, rule (b) would re-test
   C3 after the pull. This keeps the 4815 table at 8 steps.

## Honest gaps / not verified

- **Not verified live.** No emulator run, no screenshots (parent verifies).
  The driver + trace UI are compiled and unit-tested, but the live
  behaviour (1.2 s pacing, the 4 s verify wait, pause/resume on rotation,
  the trace rendering in the panel) has not been seen on the emulator.
- **The "considered" row appears only when rule (a) does not fire.**
  On 4815 rule (a) fires, so no CONSIDERED row appears there; it appears
  on generated incidents (verified in the termination-regression test).
- **APK size is byte-for-byte the same as Builds 6/7/8 (13,140,964).**
  md5 differs (`b2b8508a…` vs Build 8 `f6d7e22b…`), so it is a new build;
  the identical size is a build artefact, not a stale APK. Confirm the
  md5 on disk before installing, as Loop 3 advised.
- **One Kotlin warning** (not an error): `AgentInvestigatorTest.kt:368`
  nullable-receiver warning on the grep test's `file.readText()`. Harmless.
