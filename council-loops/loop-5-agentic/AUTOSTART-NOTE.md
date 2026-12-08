# Auto-start — Agent Investigator runs on its own (Loop 5)

## Why

The agent required tapping RUN INVESTIGATION to start, but adb input
cannot reach the Stage's 3D panels on the PICO emulator (the virtual
input service fails to attach, SELinux denial on /dev/uinput), so the
agent could not be started or demonstrated live, and the parent could
not verify it. A tap is also awkward for the 60 s demo video.

## Change

After `collapseStaged` completes, the agent starts AUTOMATICALLY
after a ~1.5 s delay, with no tap. RUN / PAUSE / RESUME / STOP keep
working for manual control (RUN still starts it if stopped).

- `RoomUiState.tryAutoStartAgent()`: fires at most once per
  incident. A no-op unless `collapseStaged`, the agent is neither
  running nor done, and the auto-start has not already fired for this
  staging cycle. Returns true if the agent was started.
- `RoomUiState.agentAutoStartDone`: set when auto-start fires;
  reset by `startStaging()`, so a re-roll re-arms it.
- `WarRoomPanel.AgentAutoStart`: a `LaunchedEffect` on
  `collapseStaged` that delays 1500 ms then calls
  `tryAutoStartAgent()`. Sits next to `AgentDriver`.
- Header unchanged: "Agent Investigator — deterministic, no LLM, no
  cloud."

## Files changed (3)

- `RoomUiState.kt` — `agentAutoStartDone` state, `tryAutoStartAgent()`,
  reset in `startStaging()`.
- `ui/WarRoomPanel.kt` — `AgentAutoStart` composable + call site.
- `RoomUiStateTest.kt` — 5 new auto-start tests.

Frozen files untouched (`Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`,
`TriageState.kt`, `Model.kt`, `Json.kt`, `incident-4815.json`);
root top padding still `dp(80f)`.

## Tests

Canonical `./gradlew testDebugUnitTest` on the Mac: BUILD
SUCCESSFUL. **118/118, 0 failures** (was 113/113 — RoomUiStateTest
24 → 29). The 5 new tests:

- `autoStart_firesOnceAfterStaging` — fires once after staging;
  second call is a no-op.
- `autoStart_doesNotFireBeforeStaging` — no-op until
  `collapseStaged`; still armed, fires after staging.
- `autoStart_doesNotRefireAfterManualStop` — no re-fire after STOP;
  manual RUN still works after a stop.
- `autoStart_rearmsOnReroll` — re-roll clears the flag; fires again
  once the new incident stages.
- `autoStart_doesNotFireWhileRunning` — manual RUN first; auto-start
  does not disturb a running agent.

## Build

APK md5 `7b056ba22c55db61e3ea414ff5749ad9`, 13,140,964 bytes
(`war-room-autostart-debug.apk`, copy in this dir). `assembleDebug`
BUILD SUCCESSFUL on the Mac. VM source byte-identical to the Mac
tree (md5 over the whole `app/src` tree, 70 files) after the build.

## Gaps

- Not live-verified yet — the parent must confirm on the emulator
  that the agent starts on its own ~1.5 s after staging with no tap,
  and that the trace fills in. (That is the point of this change:
  the emulator could not start it by tap at all.)
- The Compose effect itself (`LaunchedEffect` + delay) is not unit
  tested — only the `tryAutoStartAgent()` guard is. The delay and
  the key are three lines; live verification covers them.
- If the user takes over during staging (grab/scrub), `cancelStaging`
  sets `collapseStaged = true` and auto-start fires 1.5 s later.
  The agent's snapshot reflects the user's action (e.g. an already
  grabbed cause), so it investigates around it rather than fighting
  it — but this path has not been exercised live.
