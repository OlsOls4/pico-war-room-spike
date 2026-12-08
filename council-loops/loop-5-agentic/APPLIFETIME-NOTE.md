# App lifetime — Build 10 death, Build 12 fix (APPLIFETIME-NOTE.md)

**Build 12 (fixed). APK md5 `6890c087c4f706c796c3d3ce1735cd8e`, 13,242,292 bytes.**
**Tests: 125/125 pass** (canonical `./gradlew testDebugUnitTest` on the Mac; was 118/118).
VM and Mac source trees byte-identical after sync (72 files). APK at
`loop-5-agentic/war-room-applifetime-debug.apk` (also Mac
`~/pico-war-room/app-debug-v12-applifetime.apk`).

## Root cause — TWO crashes, not a lifecycle bug

The parent's brief said "no FATAL" — the FATALs were there, but the
emulator logs ~1,000 lines/sec, so a `-t 200` logcat window scrolled
past them in under a second. A continuous logcat capture to a file
caught both. The app was not being removed by the system; it was
crashing, and the "onTaskRemoved" container destruction was the
consequence, not the cause. Both crashes fire only when the agent
scrubs back in time — which is why Build 9 (agent never ran) stayed
alive and Build 10 died at ~10 s.

### Crash 1 — `lamp_dot_pending` is a `<shape>` (Build 10, fixed in Build 11)

`IllegalArgumentException: Only VectorDrawables and rasterized asset
types are supported`, at `WarRoomPanel.kt:646` (ChainRow). The pending
dot for a not-yet-crossed service was `lamp_dot_pending.xml`, a
`<shape>` oval, passed to Compose `painterResource`, which only
accepts VectorDrawables and PNG/JPG/WEBP. At rest (03:21:30) every
causal service has crossed, so the pending branch never ran; the
agent's step 3 (scrub to 03:14:20) was the first time a service was
uncrossed, and the app crashed. Fix: the drawable is now a `<vector>`
circle with the same appearance (fill `#E3DCCB`, 1dp `#5C6470`
stroke, 20dp). Audit: it was the ONLY non-vector drawable reaching
`painterResource` (all 12 collected sites verified).

### Crash 2 — `Modifier.weight(0f)` in the for/against bar (Build 11, fixed in Build 12)

`IllegalArgumentException: invalid weight; must be greater than zero`,
at `WarRoomPanel.kt:865` (CauseCard). At the step-3 scrub (03:14:20,
L055 excluded) C1 has 14 live support / 0 live contradict and C2 has
1 / 0, so the contradict Box was built with `weight(0f)`, which
Compose rejects. At rest every cause has both sides > 0, so this hid
too. Fix: new pure helper `forAgainstSegments(liveSupport,
liveContradict)` (WarColors.kt) returns only positive-weight segments;
both the panel CauseCard and the room mirror use it, and the
CollapseAccounting bar got the same guard for a zero-count segment
(latent: a generated incident can have a zero category).

## What changed (6 files; frozen files untouched, root padding still dp(80f))

- `ui/WarColors.kt` — `forAgainstSegments()` helper.
- `ui/WarRoomPanel.kt` — CauseCard + CollapseAccounting use the guard.
- `ui/WarRoomRoom.kt` — room mirror uses the guard.
- `res/drawable/lamp_dot_pending.xml` — `<shape>` → `<vector>` circle.
- `PainterResourceDrawableTest.kt` (new) — every drawable reaching
  `painterResource` must be a `<vector>` or raster (12 collected).
- `ForAgainstBarTest.kt` (new, 6 tests) — helper contract, plus the
  exact agent step-3 state (exclude L055, scrub to L076 03:14:20)
  proving a zero side with a non-zero total exists and is handled.

## Live verification (Build 12, 29 Nov ~20:31)

- Process alive at every 2 s poll from 2 s to 26 s (Build 10 died at
  ~10 s). **0 FATALs.**
- Screenshot `~/workspace/pico-mac/b12-agent.png` at ~26 s: the agent
  ran to completion — "FIX VERIFIED 03:21", C1 "GRABBED — FIX
  SELECTED" at 87.5%, RESET visible, and the room's closing frame
  ("FIX VERIFIED — CHECKOUT RECOVERING 03:21", "200 lines → 1
  decision"). The full 8-step run (SENSE → CONCLUDED) is proven by
  the end state.

## Honest gaps

- The agent's trace rows themselves are below the fold in the panel
  and not visible in the 26 s frame (adb cannot scroll the panel, and
  adb tap/swipe still does not reach the Stage). The trace is
  unit-tested and its effects (pull, grab, verify) are all visible;
  the rows will be visible on a real headset or in the video capture.
- The `lamp_dot` (non-pending) and `seek_thumb` `<shape>` drawables
  are unused by any Kotlin code (legacy Views); left alone.
- The CollapseAccounting zero-segment guard is defensive (no
  generated incident has yet been observed with a zero category).
