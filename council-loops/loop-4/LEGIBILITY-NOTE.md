# War-Room legibility pass — Build 8

**Date:** 29 Nov 2026. **Status:** BUILT and green (Mac build 19:39). Awaiting live verification on the emulator (parent's job). **Re-dispatch:** the previous coordinator errored (output token cap) and landed nothing — Mac APK was confirmed still Build 7 (md5 `70794550`) before this round began. This round is legibility ONLY; the scripted auto-demo is NOT built (the Agent Investigator, loop-5-agentic Workstream B, subsumes it and comes after).

## APK
- `council-loops/loop-4/war-room-legibility-debug.apk`
- md5: `f6d7e22bc4ba74b0cdc001b488c2f5d5`
- size: 13,140,964 bytes (same byte size as Build 7, different md5 — genuinely different build, same coincidence as Build 6→7)
- Built on Olly's Mac (`~/pico-war-room/war-room-src`), `./gradlew assembleDebug testDebugUnitTest` — BUILD SUCCESSFUL in 3s.
- Tests: **98/98, 0 failures** — canonical `./gradlew testDebugUnitTest` on the Mac (9+6+14+19+9+24+8+9 across the eight test files).

## What was wrong (Build 7, live frame `b7-panel.png`, 2160×2158)
1. **C2/C3 summaries sliced** by their own cards' bottom edges (~88 px tall cards; only the tops of the summary glyphs render).
2. **C3's card runs off the right frame edge** (x ≈ 1370–2159).
3. **Service chips ~10 px text**, low-contrast on the sofa, all six reading identical "ok".
4. **Collapse mirror a 74×16 px speck.**
5. **Rail end labels ("03:12" / "03:21:30") nowhere in the frame.**
6. **Wavefront slab invisible in the resting frame** (positionFraction 0.5 → slab z −2.3, behind the window).
7. **Scrub marker an unexplained red wedge.**

## Fixes (all layout values; no new features)
- **Cause mirrors (1, 2):** content was ~20dp taller than the panel as rendered. `GlassPanel` gains a `padding` parameter (default 12dp); cause mirrors use 8dp. Title/share/tally/summary fonts each −1–2sp, bar 8→6dp, gaps 4→2dp, summary capped at **one line** with ellipsis (a wrapping second line is what pushed content past the edge). Fan pulled in: C2/C3 x ±0.85 → **±0.75** (symmetric), so both cards sit fully in-frame. Verified-frame second "other" 1.45 → **1.25** (same off-frame class).
- **Service chips (3):** name 20→24sp, state word 14→16sp and MutedInk→**Ink**, icon 20→24dp. No new backing strip — the chips are 80%-opaque paper already; size + darker state word is the fix.
- **Collapse mirror (4):** icon 16→24dp, number 14→20sp; panel moved closer, (0, 0.38, −2.6) → **(0, 0.40, −2.2)**.
- **Rail labels (5):** root cause — at rail height (y 0.85) they sat **inside the rail track box itself**, and bare 16sp MutedInk had no contrast on the floorboards/sofa. They now sit just below the track (y 0.85 → **0.78**, x stays ±1.45) as glass chips in 20sp Ink. Once these render, the red marker's position on the rail reads.
- **Wavefront remnant (6):** `SLAB_Y` 1.1 → **0.75m**. At the resting scrub (03:21:30, crossed 3/6) the slab sits at z −2.3; at y 0.75 it sweeps just below the service row and stays below the window's bottom edge at every scrub position. The frontier label rides the slab, so it drops below the window too.
- **Red wedge (7):** labelled by context, not removed — with the rail end labels rendering, the marker's position between "03:12" and "03:21:30" states the scrub time. Marker shape unchanged.

## Files changed (3)
- `RoomUiState.kt` (not frozen): fan x ±0.75, verified other 1.25, rail-label y 0.78, collapse (0, 0.40, −2.2).
- `ui/WarRoomRoom.kt`: `GlassPanel(padding)` param, cause-mirror tightening + one-line summary, service/collapse/rail-label enlargements, `SLAB_Y` 0.75.
- `app/src/test/.../RoomUiStateTest.kt`: placement assertions updated to the new values; word counts unchanged (49/50/49, ≤51).

**Frozen files untouched:** `Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`, `Model.kt`, `Json.kt`, `incident-4815.json`. Root top padding stays `dp(80f)`. Fixed content preserved (200→3, C1 82.9% 48/2, C2 10.9% 4/5, C3 6.2% 2/6, collapse 64/119/9/8, axis 03:12:00–03:21:30).

## Sync
VM source pushed to the Mac before the build; after the build **all source files byte-identical VM↔Mac** (md5 over the whole `app/src` tree). APK copied back to the VM; md5 matches the Mac build.

## Honest gaps
- **Not live-verified yet.** These are calculated fixes from the Loop 4 frame measurements (spatial judge's calibration: horizon y≈1138, ~33.7 px/deg vertical, ~27.6 px/deg horizontal). The parent must confirm on a fresh screenshot that the summaries are whole, C3 is in-frame, the chips/collapse/labels read, and the slab shows below the window at the end state.
- **The cause-mirror panel height was never confirmed from the SDK.** I did not get the `AttachmentPanel` default `IntSize` out of the 6.2.8 AAR (SSH throttled mid-inspection). The fix assumes the panel is ~117dp tall and the content now fits inside it (~113dp); if the live frame still slices the summary, the panel needs an explicit taller size or the summary must be dropped.
- **No projection test was added.** Loop 4 asked for one (C3's cut is the second placement bug of the same class); it belongs with the auto-demo/Workstream B follow-up, not this layout-values round. The placement assertions in `RoomUiStateTest` are the only frame-containment check.
- **Mac SSH throttled during this round** (~19:02–19:38, ~36 min; cleared on its own after quiet). One build failed first (my scp put a stray duplicate `WarRoomRoom.kt` in the wrong package dir — removed, rebuilt clean). The stray never reached the VM.
- **"All six read ok" is unchanged** — at the resting scrub (03:21:30, past the fault) every service is OK by the bundle's own states. That is the initial frame by design, not a layout defect.
