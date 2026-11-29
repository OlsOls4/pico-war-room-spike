# Wave 2a implementation note — Loop 1 (29 Nov 2026)

Implementer: Wave 2a subagent. Headline gate was lifted; headline verified visible
before starting. Root top padding `dp(80f)` untouched (MainActivity.kt:393).

## Files changed

- `spike-build/war-room/app/src/main/java/com/pico/warroom/MainActivity.kt`
  (all three features + the three small defects)
- `spike-build/war-room/app/src/main/java/com/pico/warroom/RoomState.kt`
  (narrow exception only: `RoomSnapshot` data class + `snapshot()` / `restore()`;
  no existing state-machine logic changed)
- `spike-build/war-room/app/src/main/res/drawable/btn_solid_green.xml` (new,
  mirrors `btn_solid_red.xml` with `@color/fix_green`)
- `spike-build/war-room/app/src/test/java/com/pico/warroom/RoomSnapshotTest.kt`
  (new, 6 tests)
- NOT touched: `Scorer.kt`, `Model.kt`, `Json.kt`, `TimeAxis.kt`,
  `TriageState.kt`, `incident-4815.json`, any existing test.

## Feature 1 — Collapse-as-a-Process

`stageCollapse()` is now a ~6s launch sequence: pager card
("PAGER — INC-4815", "200 log lines · 03:14 UTC", 03:14 derived from the
first flip time) → counter falls in held steps 200 → 87 → 31 → 3 (three
1s legs, each waypoint readable) with real bundle log-line strips
streaming through (sampled every 11th line, id + timestamp + truncated
message) → each waypoint reveals one discard pile (DUPLICATE 119, then
STALE 9 + UNRELATED 8, the bundle's own accounting) → staging view is
removed, the accounting bar lands (64/119/9/8) and the three cards land
staggered as before. Ends on the unchanged triage screen. Any user
action mid-sequence (scrub/grab/reject) cancels staging via a token and
renders immediately; stale callbacks no-op (including the
finishStaging staggered adds — a double-add race was caught and fixed
by always bumping the token in `cancelStaging()`). Pager text
deliberately avoids the forbidden incident name "Checkout failing —
03:14". Waypoints 200/87/31/3 are presentation steps, not data; every
accounting number is the bundle's.

## Feature 2 — Apply the fix → Verify it

Solid fix-green APPLY FIX button in the grabbed card's fix panel (fix
cause only; C2/C3 grabs unchanged). Tap: 4s animated scrub 03:17
(axis start + 5 min) → 03:21:30 through `updateTimeline()`, so the
chain visibly flips DEGRADED → RECOVERING (teal, 03:20) → OK (03:21).
End-frame (verification panel inside the fix panel): "FIX VERIFIED —
CHECKOUT RECOVERING 03:21" + "200 lines → 1 decision" + Expected
(forecast): the bundle's `expectedEffect` verbatim + Observed, all
derived at render time from the bundle: "pay-gw, checkout recovering
03:20" (`recoveryStart()`), "all services OK 03:21" (first all-OK
snapshot time), "checkout 200 — L197, L198" / "pay-gw 200 — L199"
(200-lines at/after all-OK, grouped by service), "L200 03:21:30 —
checkout recovering — 03:21" (last line verbatim). Note: L199 is a
pay-gw 200, not a checkout 200 — the observed lines say so exactly
rather than repeating the brief's "checkout 200s L197–L199" shorthand.
Expected-effect line now reads "Expected effect (forecast): …"
everywhere. `fixVerified` is UI-only state, cleared by release /
reset / re-grab; a mid-flight takeover (release, scrub, reject)
cancels the animation via a run-id guard and never lands the
end-frame. RESET returns to the pre-fix triage state.

## Feature 3 — Demo state survives config change

`RoomState.snapshot()` / `restore()` round-trip rejected ids (in
order), grabbed cause, scrub time (epoch millis; `scrubTo` clamps).
`MainActivity.onSaveInstanceState` persists the snapshot plus
`fixVerified`; `onCreate` restores and calls `renderCards()` directly,
skipping the collapse staging. `onDestroy` cancels staging/verify
callbacks so a destroyed Activity never animates detached views.
Rotation during staging restores straight to the final triage screen.

## Small defects fixed

- (a) Grammar: headline pluralises at display time — "200 lines → 1
  cause". Caveat: `TriageState.collapseLabel` still returns "1 causes"
  and `TriageStateTest:64` pins that string; the display-layer fix was
  used because this task forbade modifying existing tests. If the
  source string is to be fixed, that test must be updated too
  (the Loop 1 synthesis says the same).
- (b) Chain labels: nodes are now fixed 76dp wide with `maxLines = 1`,
  connectors fixed 16dp (the old weight-1 connectors squeezed labels
  to "pa / che / inv"). Full names "pay-gw / checkout / inventory".
- (c) C2 contradiction: when the curated line is not yet live but
  `liveSupport > 0`, the card shows the earliest live support line
  (e.g. L076 03:14:20 "db pool 38/40 connections in use") instead of
  "No evidence yet". Empty state kept only when `liveSupport == 0`.

## Build / tests

- `./gradlew --no-daemon testDebugUnitTest assembleDebug` FAILED twice
  on infrastructure, not code: `:app:testDebugUnitTest` — "Unable to
  connect to the child process 'Gradle Test Executor 1'… timeout after
  120.0 seconds… build machine is extremely loaded" (17m30s, then
  12m41s after `./gradlew --stop`). Both runs also stalled repeatedly
  on approval cards. Compilation succeeded in both runs.
- Evidence instead: direct JUnitCore run over the Gradle-compiled
  classes (same classpath Gradle would use) — **OK (70 tests)** in
  1.5s: the 64 pre-existing tests (55 original + Wave 1's 9
  GeneratorTest) + 6 new RoomSnapshotTest. No failures.
- `./gradlew --no-daemon assembleDebug` — **BUILD SUCCESSFUL**.
- APK: `spike-build/war-room/app/build/outputs/apk/debug/app-debug.apk`,
  11,403,814 bytes, md5 `e1aefac1c677bc04a5df30a4351d62a8` (repackaged
  15:34 from current sources; identical md5 to the 15:06 build,
  confirming no source drift).

## Not verified / gaps (for the parent)

- No emulator verification was done (per task). In particular the
  chain-label fix, the collapse sequence timing on screen, the
  RECOVERING-teal transition, and rotation at each demo beat all need
  a live check.
- Edge: rotating mid-verify-animation restores the scrub position but
  NOT the end-frame (`fixVerified` is false until the animation
  completes) — the fix panel returns to READY TO APPLY and APPLY FIX
  can be tapped again. Acceptable, but not identical-screen.
- The Gradle `testDebugUnitTest` executor failure needs a re-run when
  the VM is quieter (or a parent-side run) to get the canonical green
  result; the JUnitCore run above is the evidence in the meantime.
