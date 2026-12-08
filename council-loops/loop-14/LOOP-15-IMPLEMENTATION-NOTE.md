# Loop 15 — Build 23 implementation note (30 Nov 2026, ~21:20–21:50)

Olly's verdict on Build 22 (21:19, reference re-sent): "They still look
very different. You need to match this UI." Loop 14's re-score was
CANCELLED — no Build 22 scoring. This loop is a LOOK match, not a logic
change. Build 23, clean APK md5 `f2fd769accc9e622d406548d8bd10be8`,
13,584,079 bytes, at `council-loops/loop-14/war-room-build23-clean-debug.apk`.
**175/175 tests, 0 failures** (Build 22 baseline: 172/172). Verified live
on the Mac (emulator-5554): pid 3752 alive at 35 s, 0 FATALs, done frame
byte-identical across two captures. Frames `~/workspace/pico-mac/b23-mid.png`
(md5 `0ed7f869…`) / `b23-done.png` (md5 `1e026c13…`); clip
`~/workspace/pico-mac/b23-glide.mp4` (39.48 s, 988 frames, md5 `c0042ebe…`,
opens with 1 trace line, ends done with 10).

## 1. Side-by-side gap list (measured, script `~/workspace/pico-mac/b23-gap.py`)

Reference `~/workspace/user/files/14547_5_wi7y.jpg` (2048x1143) vs B22
frames (2160x2158). Every gap below was measured against pixels, not taken
on trust.

- **(a) TRANSLUCENCY — CONFIRMED, the big one.** Reference curtain strip
  INSIDE the panel std 31.3 vs OUTSIDE 33.0 (texture survives almost fully);
  B22 inside std 5.4 (flat). Reference medians: slab header (179,172,169),
  hero card (154,140,136), hist card (132,128,125), trace card (101,95,92),
  rail (156,144,139), pill bar (149,116,115) — a luminance GRADIENT, slab
  lightest, trace darkest, texture surviving everywhere (std 25–42). B22:
  slab header (111,111,111), hero (108,108,107), trace (105), hist (106) —
  all ~the same flat grey; cards indistinguishable from the slab.
- **(b) DEAD SPACE — CONFIRMED (~235 px).** Hero card content ends ~y1330,
  slab bottom ~y1565; the dead band is under the hero card only (right
  column's trace card bottom ~y1520 sets the slab bottom). The reference's
  hero card fills the full body height.
- **(c) HISTOGRAM — CONFIRMED.** Reference bars 23 runs, mean width 8.9 px,
  max height 93 px, median 20 px; B22 bars 13 runs, mean width 31.6 px, max
  height 44 px, median 9 px.
- **(d) MINI-SCRUBBER — CONFIRMED.** Reference 10 px thick; B22 31 px.
- **(e) TRACE CARD BUTTON.** Reference has no button, just the list; B22's
  big coral RUN INVESTIGATION in the done card reads wrong.
- **(f) PILL BAR — measured.** Reference bar 80 px tall, median
  (149,116,115); B22 bar 79 px tall, median (153,149,149). Same
  height/luminance, but B22's is flatter/greyer (65% opacity kills the wood
  grain).
- **(g) RAIL — measured.** Reference rail median (156,144,139); B22 rail
  (110,109,109) — darker. Home disc: reference (225,217,211) bright white;
  B22's sample (176,176,176) was the ink icon at the disc centre, not the
  disc (disc is FrostWhite, white at 92%).
- **(h) TEXT GLOW — VERIFIED POSSIBLE.** The PICO design `Text` DOES accept
  a `style: TextStyle` parameter — proven by `javap` on
  `design-6.2.8.aar` (`Text-w6ahP1s(..., TextStyle, ...)`). No double-render
  fallback was needed.

## 2. The new palette (computed from two-layer sRGB blends over the measured room)

| surface | tint @ alpha | composite over wall | white text |
|---|---|---|---|
| slab | WHITE @33% (`0x54FFFFFF`) | ~178 | 2.1:1 |
| hero card | #6B6B6B @40% (`0x666B6B6B`) | ~150 | 3.0:1 |
| hist card | #555555 @42% (`0x6B555555`) | ~139 | 3.5:1 |
| trace card | #2E2E2E @55% (`0x8C2E2E2E`) | ~105 | 5.4:1 |
| rail | #6B6B6B @33% (`0x546B6B6B`) | ~155 | — |
| pill bar | #C8C8C8 @42% (`PILL_BAR_OPACITY`) | — | — |
| chips/mirrors | #767676 @55% (unchanged) | — | — |

**Amber and GreenBright are NO LONGER text colours on the light glass**
(amber 1.07:1, green 1.18:1 on the new slab — invisible); they survive as
dots, pills, bars and the ring. Coral "3 causes" stays coral (1.31:1 on the
slab — the reference's own treatment, its coral reads 1.20:1; large bold,
hue-carried). "FIX SELECTED" header GreenBright → White; hero tally is an
AnnotatedString (green ✓ + white number, muted " · ✕ " + white number — the
reference's coloured-mark + white-number pattern); status text AmberLight →
White. `GlassTextShadow = Shadow(Black @45%, Offset(0, 2), blurRadius 8)`
applied via `TextStyle(shadow = …)` on the panel's white texts and centrally
in `WarButton`'s Text.

**Live numbers differ from the model — see §5.** The model used the B22 wall
patch (140,138,133); the wall behind the panel top is actually ~210, so
everything measures lighter live. The gradient and the translucency are real;
the absolute contrasts are lower than predicted. Deliberately NOT darkened:
darkening would trade the translucency win for a contrast number, and the
reference's own headline band is 2.24:1 (also below 4.5).

## 3. What was implemented

### `WarColors.kt` (rewritten palette)
New hex consts `GlassLightHistCardHex "#555555"`,
`GlassLightTraceCardHex "#2E2E2E"`, `GlassLightSlabHex "#FFFFFF"`; new colours
`GlassLightHistCard`, `GlassLightTraceCard`, `GlassTextShadow`; slab
`#5A5A5A @82%` → WHITE @33%, hero card `#6B6B6B @62%` → @40%, rail
`#6B6B6B @62%` → @33%. Doc comment rewritten to the Loop 15 model. Imports
for `Shadow`/`Offset` added.

### `WarRoomPanel.kt`
- **Hero card fills the column:** `fillMaxHeight()` + `Arrangement.SpaceBetween`
  (title top, ring centre, tally/fix bottom) + ring 150 dp → **175 dp**.
  **Fix-round correction:** `fillMaxHeight()` alone does NOT stretch inside
  the vertically scrolling Column (incoming max height is infinite, so it
  falls back to content height) — the first B23 build measured the hero
  130 px short of the trace card (hero bottom y1342 vs trace y1509). Fixed
  with `.height(IntrinsicSize.Max)` on the two-column Row, which pins the
  Row to the taller column; the hero then genuinely fills it (done: hero
  bottom y1500 vs trace y1505; mid: y1429 vs y1434).
- **HistogramCard → `GlassLightHistCard`:** thin skyline bars via
  `BoxWithConstraints` — each bar ~45% of its pitch (the reference's bar:gap
  ratio), band 80 dp tall, bars to 68 dp. **Fix-round:** track 10 dp → **7 dp**
  (the 10 dp track measured 14 px; 7 dp renders 9 px — the reference's is
  10 px). The PICO Slider is gone; the track is a display-only Box (coral
  fill = `scrubFraction`). The Slider's drag was already unreachable on the
  emulator and the room pill is the scrub control — stated trade-off.
  `scrubToFraction` is still used by the agent driver (`smoothScrubTo`) and
  tests; removing the Slider's `onValueChange` breaks nothing else.
  `Slider`/`SliderDefaults` imports removed; `TextStyle` + `fillMaxSize` +
  `BoxWithConstraints` imports added.
- **AgentInvestigatorSection → `GlassLightTraceCard`:** the RUN INVESTIGATION
  button is gated on `!ui.fixVerified` — it stays at rest and while running
  (RUN / PAUSE / RESUME / STOP) and the done card shows just the list, as in
  the reference.
- **Text shadows everywhere white text sits on glass** (headline, subtitle,
  status, Fix Verified pill, hero title/tally/fix/evidence, ring share +
  "Confidence", tally dots row, clock row, trace rows, chain labels,
  staging view, rejected cards, `WarButton` centrally) — via the verified
  `style = TextStyle(shadow = GlassTextShadow)` parameter.
- **Fix-round:** subtitle, `crossedText`, "Confidence" and the
  "Deterministic · no cloud · no LLM" caption changed MutedLight → White —
  on the bright slab (median 223 live) the secondary grey (232,232,232) is
  nearly invisible; white + shadow is the best available.

### `WarRoomRoom.kt` + `RoomUiState.kt`
Pill bar opacity 0.65 → **0.42**, via new const
`RoomUiState.PILL_BAR_OPACITY = 0.42f` (next to `PILL_BAR_CENTRE_Y`),
applied at `WarRoomRoom.kt:454–455`. (`RoomUiState.kt` is NOT in the frozen
list; the frozen files — `Scorer.kt`, `TimeAxis.kt`, `TriageState.kt`,
`Model.kt`, `Json.kt`, `incident-4815.json`, `AgentInvestigator.kt`'s policy —
were not touched. Root top padding still dp(80f).)

### `Loop14Test.kt` (contrast tests rewritten to the two-layer model)
- New `twoLayer()` helper (tint at alpha over the slab composite over the
  room) and `slabOver()`; new `wall` background (140,138,133 is the B22
  patch — the wall behind the panel top is brighter live, see §5; the test
  keeps the B22 patch as the documented worst case for the model).
- Slab headline band RECORDED 2.0–2.6 (wall/sofa), ≥4.5 over wood only —
  NOT ≥4.5. Trace card two-layer ≥4.5 on every background. Hero
  (2.5–3.5 over wall, ≥4.5 over wood) and hist (3.0–4.0 over wall, ≥4.5 over
  wood) recorded, not claimed. Chip over the trace card (its real stack)
  ≥4.5; chip over slab recorded ~3.5. Amber/green on the new slab recorded
  <3:1 (they are no longer text colours). Coral still <3:1. Bar @0.42 bare
  red still <3:1. Fault chip still ≥3:1. New test `pillBarOpacityIsTranslucent`
  pins the 0.42 const. Histogram / ring / V-depth / Fault-chip-placement
  tests unchanged. Net: 172 → **175 tests**.

### Caveat (unchanged)
True backdrop blur does NOT exist in PICO SDK 6.2.8 — built glass is
translucent tint + opacity only, a half-step less frosted than the renders.

## 4. Build
VM ↔ Mac `app/src` byte-identical (rsync --checksum dry run: no diffs).
Mac `./gradlew testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL,
**175/175, 0 failures**. (One compile error on the first attempt:
`fillMaxSize` import missing — fixed, rebuilt.) Clean APK copied to the Mac
as `~/pico-war-room/app-debug-v23-clean.apk` (md5 `f2fd769a…`, 13,584,079
bytes — same size as B22 by coincidence; different md5) and to
`council-loops/loop-14/war-room-build23-clean-debug.apk`. Note: the first
B23 APK (`3099e81d…`) was superseded by the fix-round APK (`f2fd769a…`);
the verified frames/clip below are all from the fix-round APK.

## 5. Live verification (Mac, emulator-5554, fix-round APK)

- App pid 3752 alive at 35 s, **0 FATALs**. Done frame byte-identical across
  two captures (deterministic final state).
- **Geometry:** line y1685, bright run 1929 px (done) / 1800 px (mid);
  panel bottom y1565. The sampler's pill-bar detector is polluted by the
  now-light slab (it reports bar top y1500 — that is the slab, not the
  bar); the column profile at x=1100 is the reliable bar measurement:
  slab ~194 to y1590, dark gap ~100 to y1630, **bar top ~y1633, bar bottom
  ~y1712** (79 px, as B22).
- **Translucency LIVE:** slab header median (223,222,221) std 7.7; curtain
  texture through the slab's left edge std 33.8 vs 39.0 outside; shelf
  texture through the right edge std 49.9. Card gradient **223 → 175 → 152
  → 112** (slab → hero → hist → trace); rail 187. The room reads through
  the glass at the edges (curtain folds left, shelves right). The medians
  are lighter than the reference's (179/154/132/101) because our emulator
  room's back wall is ~210, not the reference's darker room — the
  translucency (texture survival + gradient) is what matches, not the
  absolute luminance.
- **Live contrasts (honest):** slab headline **1.34:1** (model said 2.0–2.6;
  the wall behind the panel top is ~210), hero 2.22:1, hist 2.89:1,
  **trace 4.96:1 (clears 4.5)**, rail 1.94:1, bar white 2.99:1 /
  #9E1B0F 2.68:1. The headline reads clearly at display size — the shadow
  carries it, as the reference's halo carries its 2.24:1 band. The 14 sp
  subtitle/status lines are still faint despite white + shadow.
- **Dead space GONE:** hero bottom y1500 vs trace y1505 (done); y1429 vs
  y1434 (mid). The remaining 65 px below the hero is the footer zone
  ("Deterministic" caption + ENTER THE ROOM button), not empty slab.
- **Histogram:** 18 runs in-region (the 19th sits at the region edge),
  mean width **18.2 px** (2.4% of card width; reference 1.9%, B22 7.0%),
  max height 80 px, median 20 px; red columns 35 (bars 4–5, the fault
  burst). Thin skyline, as specified.
- **Mini-scrubber:** coral fill rows y1129–1137 = **9 px thick**
  (reference 10 px; B22 31 px), full width at rest.
- **RUN button:** gone in done (trace-card coral 121 px = the live dot
  only); PAUSE/STOP present mid-run.
- **Held from Loop 14:** wash seamless (done max|Δ| ≤2, 0 steps>10 except
  2 pill-edge steps at y1670); strip **0**; FAULT chip **447 red px**,
  bbox x1133–1169 y1754–1773, 68 white text px (same 447 as B22 — the 218
  figure was B21's, a different boot scale);
  tick Δ~7 px (left mark x243 vs label centre ~250; right centre 1984);
  clock column non-decreasing (03:12:00, 03:13:58, 03:14:00×4, 03:21:30×2);
  all 8 trace rows visible and legible at 1×; closing mirrors #1/#2/#3 +
  done bar "FIX VERIFIED — CHECKOUT RECOVERING 03:21" visible; C1 card
  GRAB+REJECT in mid, "✓8 · ✕0" live tally; fix line verbatim in done.
- **Clip:** `b23-glide.mp4`, 39.48 s, 988 frames, md5 `c0042ebe…`, opens
  with 1 trace line, ends done (10 lines).

## 6. Disc — still overlaps the bar (one restart attempted, recorded)

The sofa button still sits on the pill bar in this boot: grey (138–152)
y1633–1740 at x1050–1160, bar top ~y1633 — the button is visible as a round
shape THROUGH the now-translucent bar at the centre. **ONE alternate spawn
attempted** (fresh emulator restart ~21:43, `adb emu kill` + clean start):
the new session reproduced the SAME geometry (line y1690 vs 1685, identical
x=1100 column profile, disc grey y1633–1740) — the emulator restores the
same room spawn for this AVD. No further reboots attempted. The demo video
still needs a session whose boot has a clear disc — a different AVD/room
spawn, not another reboot of this one.

## 7. Honest gaps / observations

- Headline band 1.34:1 live (see §5) — shadow-carried; the small secondary
  lines stay faint. Do NOT "fix" by darkening the slab: that trades the
  translucency win for a contrast number, and the reference's own band is
  2.24:1.
- FAULT 447 px, same as B22 (the 218 figure was B21's).
- ENTER THE ROOM button still half-cut at the panel bottom in done
  (pre-existing — also below the fold in B22; the "Deterministic" caption is
  now visible, the button top shows).
- The hero card interior has breathing room between the ring and the tally
  in done (SpaceBetween within the taller card) — reads as intentional, as
  in the reference's airy hero.
- The first B23 APK (`3099e81d…`) is superseded by the fix-round APK
  (`f2fd769a…`); only the fix-round APK is the Loop 15 deliverable.
- Process note: the first glide-clip attempt looked like a failure
  ("No such file") — the `ls` in my check ran on the Mac, not the
  emulator; the clip file was fine on the device. Quote the `ls` inside
  `adb shell` next time.
- Sampler note: `b23-sample.py`'s pill-bar detector is polluted by the
  light slab; its histogram-bar section is polluted by the tally row
  (use the tight y1000–1080 band) and its scrubber section by the red bars
  (use the per-row coral count). The numbers in §5 are from the corrected
  probes, not the raw sampler output.

## 8. What is NOT done (no re-score, per the task)

No Loop 15 re-score was run (the Loop 14 re-score was cancelled and this
loop is a look match, judged by Olly's eye, not by fresh judges).
AGENTIC-WORKFLOW.md updated to fifteen loops; **48 fresh scoring judges**
(verified by counting: loops 1–4 = 3 each = 12; loops 5–13 = 4 each = 36;
Loop 14's re-score cancelled and Loop 15 ran no re-score — both add none).
The Loop 13 decision panel (3 fresh judges) and garble researcher (1) stand
as additional reviewers, as before.
