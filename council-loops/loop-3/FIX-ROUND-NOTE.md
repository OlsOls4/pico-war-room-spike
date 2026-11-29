# War-Room fix round — Build 7 (v2 direction)

**Date:** 29 Nov 2026. **Status:** BUILT and green (Mac build completed 17:51 after SSH recovered at 17:50). Awaiting live verification on the emulator (parent's job).

## APK
- `council-loops/loop-3/war-room-fix-debug.apk`
- md5: `70794550e74841b426c62c30d077b151`
- size: 13,140,964 bytes
- Built on Olly's Mac (`~/pico-war-room/war-room-src`), `./gradlew assembleDebug testDebugUnitTest` — BUILD SUCCESSFUL in 11s.
- Tests: 98/98, 0 failures, 0 errors — canonical `./gradlew testDebugUnitTest` on the Mac (RoomUiStateTest now 19 with the new `causeSummariesAreBundleTrueFragments` test).

## What was wrong (Build 6, live verification 29 Nov ~16:59)
Measured from the Build 6 verification screenshot (`rewrite-panel.png`,
2160×2158; window x 273–1929px, y 613–1544px; 1.294 px/dp; camera
centre ≈ (1100, 1095), focal ≈ 1468px ⇒ ~72° field of view, window
occludes the central ±29.5° at eye level):
1. **Black background at immersion 0.** Real room did not show.
2. **C2/C3 arc panels mostly off-frame** — only slivers at the edges.
3. **Services arc partially visible** — pay-gw/shipping off-frame; checkout/db cut.
   Also found in the same analysis: the rail end labels (±1.9m, 40.8°) and
   the frontier label (x −2.6m) were off-frame, and the verify panel
   (y 1.05m) and collapse panel (y 0.75m, z −3.2m) sat behind the window
   (occluded). All fixed in this round as the same field-of-view defect.

## Fix 1 — background: `StageStyle.Full` was turning passthrough off
Root cause found in the PICO 6.2.8 SDK docs (developer.picoxr.com,
`StageStyle`): `Full` means "App takeover all display, video
passthrough will be turned off", while `Mixed` means "Mixed your virtual
content with video passthrough. User can adjust immersion ratio from 0%
to 100%." Build 6 opened the Stage with `StageStyle.Full` in both call
sites (`WarRoomPanel`: auto-open `LaunchedEffect` + ENTER THE ROOM
button) — so at immersion 0 the compositor ran no passthrough pass
(logcat `SeeThrough needsPass=false`) and the Stage was a black void.
Immersion 0 was never the problem.
- Change: both `openStage` calls now use `StageStyle.Mixed`.
  `Immersion(default = 0, min = 0, max = 100)` is unchanged — 0 means
  full passthrough under Mixed.
- No virtual backdrop was added, deliberately: `after-grab.png` (the old
  Views build) proves the emulator renders a simulated living room
  (curtains, floor lamp, wooden floor, sofa, shelves, plant) around
  windows — under Mixed the Stage should show that same room. Opaque
  backdrop boxes would hide it, and would also make it impossible to
  tell whether Mixed itself worked. If live verification still shows
  black under Mixed, that is a finding to report, not something to paper
  over here.
- `SurroundingsEffect` (the only Stage surroundings API in 6.2.8) is
  just `ColorMultiply`/`Dimming` — effects on the surroundings, not a
  virtual environment. No virtual-room API exists in the Stage DSL.
- **Real headset vs emulator (honest statement):** on a real PICO
  headset, Mixed + immersion 0 shows the user's real room through video
  passthrough — that is the v2 05 minimum-immersion look. In the
  emulator there are no cameras, so "passthrough" is the emulator's
  simulated living room, not a real room. If the emulator shows black
  under Mixed, the emulator's passthrough substitute is not reaching
  Stages and a virtual room would be needed for demo purposes only.

## Fix 2 — arc pulled into a lower fan (below the window)
The Build 6 arc sat at eye level inside the window's occluded cone, so
no eye-level position could ever be fully visible: at that height only
the 29.5°–36° side strips are visible (~6.5° wide — too narrow for a
readable card). The fan now sits **below the window** (world y ≈
0.5–0.7m, screen y below the window's bottom edge), where the full width
is visible. The v2 04 framing (all three cards readable in one
eye-sweep, C1 largest centre) is preserved in spirit: C1 is the window
(centre, largest), C2/C3 flank below it, fully legible.
- No grab: C2 (−0.85, 0.62, −1.90, 0.85), C3 (0.85, 0.62, −1.90, 0.70).
  Arc circle: centre (0, −2.60m), radius 1.10m.
- Grabbed decoy: (±0.55, 0.70, −1.60, 1.0); other recedes to
  (∓1.15, 0.55, −2.30, 0.6).
- Grabbed #1: others recede to (±1.15, 0.55, −2.30, 0.75/0.65).
- Verified: dimmed #1 lower-left (−1.15, 0.50, −2.40, 0.7); others
  dimmed lower-right side by side (1.05, 0.42, −2.60, 0.55) and
  (1.45, 0.42, −2.60, 0.55).
- Verify panel: (0, 0.55, −2.00) — centre-low below the window (was
  y 1.05, occluded). Collapse panel: (0, 0.38, −2.60); once verified it
  drops to (0, 0.30, −3.00) so it never collides with the verify panel.
- Rail labels pulled in to ±1.45m (was ±1.9m, off-frame); marker range
  ±1.45m (was ±1.8m); rail track mesh 3.6m → 2.9m. Frontier label
  centred on the slab (x 0, was −2.6m, off-frame).

## Fix 3 — services pulled in (all six in one sweep)
- Slots (y 0.9m kept): pay-gw (−1.35, −2.20), checkout (−0.80, −2.00),
  inventory (−0.27, −1.90), auth (0.27, −1.90), db (0.80, −2.00),
  shipping (1.35, −2.20). Arc circle: centre (0, −4.97m), radius 3.08m.
  Old outer slots (±2.0, −2.6) were off-frame. New outer chips sit
  ~200px inside the frame edges (measured: pay-gw ≈ px 199, shipping
  ≈ px 2001 on the 2160px screenshot).
- Every service chip now carries icon + name + state word (v2 04 style:
  pay-gw degraded, checkout failing, inventory healthy, auth healthy,
  db degraded, shipping ok) — previously only the three causal services
  showed a state word. State words are the bundle's own `displayName`
  values (`ok`/`degraded`/`down`/`recovering`); "ok" is not renamed.

## V2 alignment in the room mirrors
- Cause mirrors now carry a one-line summary under the tally
  (`RoomUiState.causeSummary`), shown at readable scales (≥ 0.7) and
  dropped on receded/dimmed mirrors (< 0.7), exactly like the dimmed
  cards in v2 06. Every word is a near-verbatim fragment of a real log
  line — never invented:
  - C1: "connect timeout after 30s · checkout upstream 504" (L058/L062)
  - C2: "pool 38/40 in use · connection wait 850ms" (L076/L133)
  - C3: "deploy finished clean · health checks 3/3 passing" (L056/L057)
  - Generated incidents (re-rolls): the earliest live support line's own
    message, truncated to 60 chars. Summaries are cause descriptions, so
    they show even before the fault (tally 0/0 shows nothing has happened
    yet).
- The room word budget (≤ 51) HOLDS: initial 49, before-the-fault 50,
  verified 49 (was 32/33/46). Deltas: summaries +14 (initial), state
  words for all six +3. Verified stays low because dimmed mirrors drop
  their summaries.
- Deliberately NOT added to the room (to hold the budget): the
  "error rate 61% → 9% in 90s" line in the room verify mirror — it
  already lives in the window's fix panel (`expectedEffect`), and the
  room verify mirror keeps title + "200 lines → 1 decision". Collapse
  stays icon+number in the room (words would add 4 and break the cap);
  the full "64 kept · 119 duplicate · 9 stale · 8 unrelated" text is
  available via `collapseCountsText()`.

## Tap coordinates / test hook (REQUIRED — previously blocked)
Two mechanisms, both in this build:
- **(b) Semantics hook (primary):** every button carries a
  `contentDescription` + `testTag`, so `uiautomator dump` finds it by
  name (the three GRAB/REJECT buttons share one text; the description
  names the cause). `content-desc` values: `GRAB C1`, `REJECT C1`,
  `GRAB C2`, `REJECT C2`, `GRAB C3`, `REJECT C3`, `APPLY FIX`,
  `NEW INCIDENT`, `RELEASE GRAB C1`, `RESET`, `RESTORE C2/C3`,
  `ENTER THE ROOM`, `FIX APPLIED`; evidence line: `Evidence L055`
  (testTag `evidence_l055`). Resource-ids are the matching testTags
  (`grab_c1`, `reject_c1`, `apply_fix`, `new_incident`,
  `evidence_l055`, …). The panel is a normal Android window — its
  nodes dump; only the Stage window is opaque to uiautomator.
- **(a) Logged bounds (cross-check):** every hooked control logs its
  exact bounds in the 1280×720dp window space on every layout pass,
  Logcat tag `WarRoomTap`, e.g. `GRAB C1 boundsInWindow=Rect(52.0,
  601.0, 153.0, 644.0)`. Grep logcat for `WarRoomTap`.
- **Computed bounds (Build 6 screenshot, scroll offset 0, dp in the
  1280×720 window; measured, not guessed — window origin px (273, 613),
  1.294 px/dp):**

  | Control | dp bounds (x0, y0, x1, y1) | dp centre | screen px centre |
  |---|---|---|---|
  | NEW INCIDENT | (20, 183, 173, 222) | (97, 202) | (398, 875) |
  | GRAB (C1 card) | (52, 601, 153, 644) | (103, 622) | (406, 1418) |
  | REJECT (C1 card) | (52, 654, 171, 697) | (111, 676) | (417, 1488) |
  | L055 evidence line | (64, 550, 1055, 589) | (560, 570) | (997, 1338) |
  | APPLY FIX | (64, 843, 222, 887) est. | (143, 865) est. | — below fold |

  APPLY FIX is **estimated only** (±30dp) and **below the fold at
  scroll 0** (window is 720dp tall; the grabbed card runs to ~900dp):
  scroll the panel down ~150dp (swipe up ~190px on the panel) before
  tapping it, or read its exact `WarRoomTap` log line (logged even
  off-screen). GRAB/REJECT/L055 sit above the fold in the initial frame;
  C2/C3 GRAB/REJECT need a scroll (cards below the fold). NEW INCIDENT
  is always visible at the top. The computed bounds assume the panel
  layout is unchanged by this round (only semantics/logging were added
  to the panel) — the runtime log is authoritative if they disagree.

## Files changed
- `RoomUiState.kt` (not frozen): new placements (arc, services, rail,
  collapse, verify, top), `causeSummary()` + curated summaries,
  `roomVisibleWords()` counts summaries (scale ≥ 0.7) and state words
  for all six services.
- `ui/WarRoomRoom.kt`: rail track 2.9m, frontier label centred, service
  chips with state words for all six, cause-mirror summaries, KDoc.
- `ui/WarRoomPanel.kt`: `StageStyle.Mixed` (both open sites), semantics
  + testTag + `tapBounds` logging on all buttons and the evidence line.
- `WarRoomApp.kt`: comment only (why Mixed, why immersion stays 0).
- `app/src/test/.../RoomUiStateTest.kt`: placement assertions updated to
  the new values; word counts 32/33/46 → 49/50/49; new
  `causeSummariesAreBundleTrueFragments` test; rail marker ±1.45m.
- **Frozen files untouched:** `Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`,
  `TriageState.kt`, `Model.kt`, `Json.kt`, `incident-4815.json`.
  No exceptions. Root top padding stays `dp(80f)` (untouched).
- **Fixed content preserved:** 200 lines → 3 causes; C1 82.9% (48/2),
  C2 10.9% (4/5), C3 6.2% (2/6); collapse 64/119/9/8; time axis
  03:12:00–03:21:30; fix "error rate 61% → 9% in 90s" (C1
  payment-gateway fix, in the window's fix panel).

## Verification checklist (parent — emulator/screenshots/adb)
1. **Room visible, not black** (Mixed + immersion 0): the emulator's
   simulated living room around/behind the panels. If black, report it
   with the `StageStyle` used — do not assume.
2. **C2/C3 fully readable in one eye-sweep**, below the window, with
   name + % + for/against + summary; no head-turn.
3. **All six service chips readable in one sweep** (pay-gw … shipping),
   each with icon + name + state word.
4. **Rail end labels visible** ("03:12" left, "03:21:30" right); marker
   rides the scrub position and stays in frame at both ends.
5. **Collapse panel visible** below the window (centre, low), icon bar
   64/119/9/8; in the verified frame it drops clear of the verify panel.
6. **Grab C2** → it moves nearer/larger lower-left; C3 recedes.
   **Grab C1** → C2/C3 recede; window is the verdict.
7. **APPLY FIX → verified frame:** green FIX VERIFIED centre-low,
   visible BELOW the window (scroll the panel ~150dp to reach APPLY FIX
   first); C1 dimmed lower-left; C2/C3 dimmed lower-right; six services
   green.
8. **Pull-the-pin:** tap the L055 evidence line (content-desc
   `Evidence L055`, or dp centre (560, 570)) → struck through, C3
   collapses 5.93 → 0.93; tap again restores.
9. **NEW INCIDENT** re-rolls (seed 1 → C1 86.0%, seed 2 → C2 69.5%)
   with the ~7s collapse staging.
10. **Tap hook check:** `uiautomator dump` shows content-desc `GRAB C1`
    etc.; `adb logcat -s WarRoomTap` shows the exact dp bounds.
11. **Glass translucency:** panels are translucent warm-paper tint over
    the room, never opaque slabs. (No true backdrop blur in SDK 6.2.8.)

## §6 — SSH blocker (Mac build pending)
SSH to Olly's MacBook Pro (`100.118.110.2`, `~/.ssh/mac_pico`, Tailscale
tunnel proxy) has refused every new connection since ~17:08 on 29 Nov:
`kex_exchange_identification: Connection closed by remote host`
(`Connection closed by UNKNOWN port 65535`). The tunnel proxy itself
works (CONNECT to 100.118.110.2:22 returns HTTP 200 and TCP connects),
but no SSH banner ever arrives — sshd is accepting TCP and then not
processing the handshake (consistent with sshd throttling/wedged, not
with the tunnel being down). It worked earlier in the day (last known
good ~17:05). The patch below is tested locally (applies cleanly) and
the word-count arithmetic is verified against the Build 6 asserted
counts, but the Mac build + `./gradlew testDebugUnitTest` run + APK
copy have NOT run yet — they need one working SSH session.
- Patch (ready to apply on the Mac): `council-loops/loop-3/wr7_patch.py`
  in this workspace (also `/tmp/wr7/wr7_patch.py` in this VM) — copy it to
  the Mac and run `python3 wr7_patch.py ~/pico-war-room/war-room-src`,
  then `./gradlew assembleDebug testDebugUnitTest`. The patch asserts
  every edit matches exactly once and aborts otherwise; it was verified
  against a copy of the Build 6 tree. If `Modifier.testTag` does not
  exist in the PICO Compose fork, compilation will fail on that import —
  drop the `testTag` import and its two uses in `WarRoomPanel.kt`
  (contentDescription alone is the working hook) and rebuild.
- If SSH stays down, the parent needs Olly (or a Mac-side check) to
  restart sshd / wake the Mac before this round can be built.
  Update 17:55: still down after a 280s quiet wait. Latest diagnostics:
  tunnel proxy CONNECT to 100.118.110.2:22 still returns HTTP 200, but
  no SSH banner arrives — the last hostname attempt hung in banner
  exchange until the 20s timeout (earlier attempts closed fast). Ports
  80/548 give no response. That points at the Mac side (sshd not
  completing handshakes / Mac asleep), not the tunnel. Further SSH
  probes from this VM may be counterproductive if it is a connection
  backlog — stop probing and check the Mac itself.
  **Update 17:50 (coordinator): SSH recovered on its own — a single
  probe succeeded ("SSH OK Sun Nov 29 17:50:31 GMT 2026"). The patch
  was applied on the Mac and the build completed 17:51 (see APK above).
  No Mac-side intervention was needed; the ~40-minute outage
  (17:08–17:50) looks like sshd throttling/backlog from the day's many
  rapid sessions, clearing on its own.**
