# Loop 16 — Build 24: Olly's written spec, implemented

**Date:** 30 Nov 2026, ~22:00–22:27. **Trigger:** Olly rejected Build 23 a third
time at 21:53 ("It still looks completely different from the preferred concept")
and sent a FULL WRITTEN DESIGN SPEC (visionOS / Liquid Glass, sections 1–6),
with the light frosted-glass reference re-sent
(`~/workspace/user/files/14547_6_sz8x.jpg`). The spec is the BINDING target and
supersedes all image-only briefs. The Loop 15 re-score was CANCELLED — no Loop 15
score is claimed, and this loop runs NO re-score.

**Deliverables:** clean APK
`council-loops/loop-15/war-room-build24-clean-debug.apk` (md5
`91c90304d66a13f9d782aca7dfe357d0`, 13,584,079 bytes). **185/185 tests pass**
on the Mac (baseline 175 + 10 new `Loop16Test`). Verified live 30 Nov ~22:21
(pid 16656 alive, 0 FATALs). Frames `~/workspace/pico-mac/b24-mid.png` (md5
`4588a5d208853e3aa25e9e02b83dc6f9`), `b24-done.png` (md5
`29b877f15817a56b06a874705f48723c`, two shots 3 s apart byte-identical — settled
done state), clip `b24-glide.mp4` (md5 `2dfcaedf8393a096fee732de4cc50971`,
54.3 s, 41.5 MB, valid h264 2160×2158).

## 1. Side-by-side gap list (reference vs Build 23 done frame)

Measured by the coordinator running `~/workspace/pico-mac/b23v-compare.py`
30 Nov ~21:55, reproducing the parent's numbers exactly. Frame fractions are
the unit; the reference is 2048×1143, Build 23 is 2160×2158.

- **RING (measured, coral mask, reliable):** reference ring diameter ~266 px =
  23.3% of frame height, centre at frame-fraction (0.42, 0.66) — bottom-right of
  the hero card. Build 23 ring ~215 px = 10.0% of frame height, centre
  (0.34, 0.56) — centred. The reference ring is ~2.3× bigger relative to the
  frame and sits bottom-right, not centred. The spec's 160–180 px and
  bottom-right govern the fix (see §3).
- **TITLE (directional only):** reference title block 9.4% of frame height vs
  Build 23's 6.0% — the reference title reads ~1.6× bigger relative to the
  frame, and wraps over 3 lines where Build 23's is one line. The spec's
  32–36 px governs.
- **PANEL-ROW detector FAILED on both images** (it caught the bright
  ceiling/wall, not the panel) — do not use those numbers; measure the panel
  bbox by edge/border, not by luminance profile. Parent's visual estimate:
  reference panel ~73% of frame height, Build 23's ~43% — the spec's 16:10
  aspect governs.
- **DETERMINISM FLAG (parent's Build 23 verification, pid 12270):** the
  parent's own live verification produced a done frame that is NOT
  byte-identical to the coordinator's `b23-done.png` — 664,163 px differ >10
  (14% of frame), 336,699 px >50, bbox x271–1935 y611–1682, mean abs diff
  7.90. The Loop 15 note's "done frame byte-identical across two captures"
  holds for the coordinator's own two captures but does NOT reproduce across
  runs — likely a scroll offset or timing variance in the panel. Do not carry
  "deterministic final state" as an unqualified claim; it is a CONTENT claim
  (same words, same state), not a pixel claim. Build 24's own done frame was
  byte-identical across two captures 3 s apart, but the cross-run variance is
  NOT resolved by that.

## 2. The spec, as implemented

The spec is written in CSS/web terms; the translation to native Compose on
PICO SDK 6.2.8 is: rgba fills → alpha tints; px → dp at the panel's scale;
SF Pro → system sans with tabular numerals (`fontFeatureSettings = "tnum"` on
trace rows, clock, tally numbers, percentages) where the font supports it;
hover states → N/A on the emulator, not implemented (noted, not built).

**The single unreproducible element:** backdrop-filter blur (blur(40px)
saturate(160%)). True backdrop blur does NOT exist in PICO SDK 6.2.8
(verified). Built glass is translucent tint + opacity + 1px specular
top-edge borders + soft shadows. Everything else was maximised.

What landed (all per the binding decisions):

- **Window 1280×800dp (~16:10).** WORKED, no revert: window x 273–1933
  (1660 px), top ~559, bottom ~1590 → 1031 px tall, aspect 1.61. Not clamped;
  clears the pill-bar top (~1632) by ~42 px.
- **Inner cards: neutral translucent glass** — black @12%
  (`GlassNeutralCard = Color(0x1F000000)`) for hero, histogram, and trace.
  The trace card's #2E2E2E @55% is gone (spec §6: avoid opaque #222/#333).
  Slab stays WHITE @33%; pill bar stays #C8C8C8 @42%.
- **Hero card:** Column { title block top; `Spacer(weight 1f)`; bottom Row {
  left column (tally, fix/evidence, buttons) weight 1f; RingGauge 180dp } }.
  Ring is BOTTOM-RIGHT, 180dp (`RING_GAUGE_SIZE_DP = 180`), track white @14%,
  arc = sweep gradient Coral→AmberLight (the app's Coral #FF6B4A and
  AmberLight #F5A623 — within a few units of the spec's #FF5E57→#FF9F43; the
  constants were NOT changed, to avoid a palette-wide shift), rounded caps
  (`StrokeCap.Round`), faint glow arc (Coral @15%, wider) behind the arc
  only. Centre: "87.5%" 36sp semibold tabular over "Confidence" 13sp White
  @75%. Measured live: arc bbox 219×219 px, full ring ≈233 px, centre
  (915, 1260) = frame fractions (0.42, 0.58), 22.6% of window height
  (reference ~27% of its panel height — close, not exact; see §5).
- **Hero title:** 34sp, lineHeight 38sp (1.12×), pure white, wraps to 2 lines
  ("#1 Payment gateway timeout"). "3 causes" is a coral→amber gradient Brush
  in the AnnotatedString (`SpanStyle` with `Brush.linearGradient`), not solid
  coral. Subtitle 13sp White @70%. Headline (panel) 36sp, gradient "3 causes".
  Eyebrow FIX SELECTED 12sp Medium, uppercase, letterSpacing 0.72sp (+0.06em),
  White @75%.
- **Histogram card:** neutral glass, 20dp radius. Telemetry row: hollow neutral
  ring + "64", Emerald dot + "119", AmberLight dot + "9", BlueDot + "8"
  (numbers only, no words). Emerald = #34C759 (spec's emerald, for checkmarks
  + the 119 dot); BlueDot = #0A84FF (replaces PurpleDot #8A8AFF in the tally
  AND the CollapseMirror; PurpleDot removed). Sparkline: the 19 REAL per-30s
  bars (data-true; spec's 20–24 is a range, 19 is one short — noted), rounded
  top caps (4dp), neutral white alpha 0.45–0.75 by height; the 2 fault-burst
  bars (indices 4–5, the only data-true anomaly) in a vertical
  linearGradient(AmberLight → Coral) brush (not solid red). Progress track:
  neutral translucent track (white @35%) with a horizontal
  linearGradient(AmberLight → Coral) fill, fraction = live scrubFraction
  (data-driven, not a fixed 50%). ChainRow: crossed services as neutral
  frosted-glass capsule pills (GlassNeutralCard, capsule) with Emerald ✓ +
  name; unreached stay as muted dots. The state icon drops from the panel's
  chain row.
- **Agent section:** neutral glass, 20dp radius. Header: "Agent" 17sp Semibold
  + compact translucent coral • LIVE capsule (`LivePill = rgba(255,85,80,0.35)`)
  + single subtle 8dp Coral status dot far right. Trace rows: 13sp, lineHeight
  20sp (1.55×), tabular numerals, all 8 real steps (the reference's "6-item
  log" was its own simplification, like 02:21 — hiding 2 real investigation
  steps would falsify the trace).
- **Buttons:** New Incident = frosted white fill White @90% + dark charcoal
  text #1C1C1E (`Charcoal`); Reset = neutral glass pill + white text + 1px
  top-edge highlight. Title Case, not all-caps. Fix Verified badge =
  translucent emerald-to-teal `rgba(52,199,89,0.35)` capsule, white text
  "✓ Fix Verified · 03:21" (02:21 corrected to the real fix time 03:21),
  right-aligned under the buttons. Displayed button texts changed to Title
  Case ("Grab", "Reject", "Run Investigation", "Pause", "Resume", "Stop",
  "Release Grab", "Restore", "Enter the Room") — testTags/contentDescriptions
  unchanged; eyebrows (FIX SELECTED) stay uppercase per the spec.
- **Left rail:** a distinct pill inside the window, separated from the main
  content by a 20dp gap of slab glass (`RAIL_GAP_DP = 20`), vertically centred
  in the Row (`verticalAlignment = CenterVertically`, `height(IntrinsicSize.Max)`).
  Rail background = the slab glass (WHITE @33% — `GlassLightRail` re-pointed
  to `0x54FFFFFF`), capsule shape, ~56dp wide. Active home in FrostWhite disc
  (Ink icon). Inactive icons white @85% (translucent white). Measured live:
  home disc at x 326–344 / y 900–920, ~35 px gap to the hero card (~20dp at
  panel scale).
- **Room timeline:** the clock PillPanel (rectangular opaque pill with text)
  is replaced by a CIRCULAR frosted-glass thumb: 44dp diameter, white @60%
  (`ThumbGlass`), 1dp white rim, NO text, at the same playhead position
  (`THUMB_RADIUS_M = 0.022f`; `playheadPillHalfWidth()` returns it;
  `playheadChipX` uses it — the chip tether offset for "CONFIRMING" is now
  0.0915m = 0.022 + 0.008 + 0.0615). The live clock text stays in the panel's
  histogram card. Tick pills are ALREADY centred on the line (anchor minus the
  0.04m drop) — no change. The hanging node discs and Fault chip are REMOVED
  from the render (the stems go with them); the service filter row replaces
  them: a single attachment panel below the bar (`service_filter_row`, x 0,
  y `FILTER_ROW_Y = 0.60f`, z `RIBBON_Z`, width 1300dp, `SpaceBetween`) with
  6 pills in the spec's exact order — "✓ pay-gw", "✓ inventory", "Fault"
  (Coral @25% tint), "✓ auth", "✓ db", "✓ shipping" (service pills:
  GlassNeutralCard, capsule, Emerald ✓ + white name). Verdict-floor stems
  removed (`stemDp = 0.dp` at the CauseMirrorDimmed / VerifyMirror /
  CollapseMirror call sites) — the mirrors float below the filter row. The
  verify panel moved from y 0.55 → 0.47 (at 0.55 it would overlap the filter
  row; at 0.47 it clears it by ~39 px).
- **Footer:** the "Deterministic · no cloud · no LLM" caption + ENTER THE ROOM
  button are hidden when `ui.stageOpened` is true (the Stage auto-opens; the
  button is a fallback only) and shown only when the Stage failed to open.
  This also fixes the half-cut button and frees ~80dp so the content fits
  without scrolling.
- **Layout:** body columns 0.44f / 0.56f, gap 16dp. Inner cards 20dp radii.
  Buttons/pills full capsule (`RoundedCornerShape(50)`). Card padding 16dp
  (the spec says 24–28 px, but the height budget requires 16dp — noted
  trade-off).
- **Kept, untouched:** V-depth fix (z −2.2, hide-on-verify stays), clock
  coherence (non-decreasing), Fault chip (as a model + the filter-row Fault
  pill), tick Δ~7 px, real histogram data, real content (8 steps, 03:21,
  tally 64/119/9/8, fix line verbatim). Frozen files untouched (Scorer.kt,
  TimeAxis.kt, TriageState.kt, Model.kt, Json.kt, incident-4815.json,
  AgentInvestigator.kt policy). Root top padding never below dp(80f).

## 3. Limitations, stated honestly

- **Backdrop blur: the single unreproducible element** (see §2). Glass is
  translucent tint + opacity + specular borders + soft shadows.
- **Main-window 32 px radius: NOT achievable.** The slab is the window
  background and must stay rectangular or show black corners (the Loop 14
  code comment — the window is opaque). The inner 20dp radii and capsule
  buttons/pills DO land.
- **Literal 20 px detachment (room showing through the gap): NOT attempted.**
  The rail is a distinct pill with a 20dp gap of slab glass, not a separate
  floating window (a second window was considered and rejected — the system
  places windows; precise 20 px positioning is unreliable).
- **Ring scale:** the spec's 160–180 px governs; the 180dp ring renders
  ~233 px (22.6% of window height) vs the reference's 23.3% of frame height
  (266 px). Close, not exact. The reference's ring/hero-card ratio (43.6%)
  would need ~210dp, which does not fit with the title + tally/fix — 180dp
  is the spec's top and the largest that fits.
- **Room dp scale ≠ panel dp scale.** The room's attachment dp scale is
  ~0.5–0.75 px/dp at z −2.2, not the panel's ~1.28. So the 44dp thumb renders
  ~32–35 px (not ~56 px) and the 1300dp filter row renders ~680 px (not
  ~1660 px). See §5.

## 4. Live verification (Build 24, 30 Nov ~22:21)

Emulator-5554 was already booted; pid 16656 alive at capture; 0 FATALs.
Boot geometry (this boot, 2160×2158):

- **Line y = 1685** (confirmed at x 300/700/1500/1900). Pill bar ~80 px tall
  (y ~1632–1711 at left), spans nearly full width.
- **Thumb:** circular, ~32–35 px, no text; rest x≈2061, mid-run x≈583,
  centred on the line; CONFIRMING chip tethers to its right edge (chip
  starts x≈606).
- **Disc (sofa button, boot artefact): centre ≈(1100, 1650), ~50 px
  diameter, bottom y≈1677** — overlaps the bar/wash top by ~20 px, clears
  the hairline by ~8 px. **This boot is NOT clear for the demo** (same known
  issue; a clear boot is still needed for recording).
- **Filter row:** 6 pills in spec order, y≈1774, x 766–1448 (~680 px,
  centred, legible, unclipped). Fault pill coral tint visible.
- **Ring:** 180dp as specified; arc bbox 219×219 px, full ring ≈233 px,
  centre (915, 1260) = frame fractions (0.42, 0.58), bottom-right of the hero
  card.
- **Titles:** collapse headline 36sp ("200 lines → 3 causes", gradient on
  "3 causes" visible); hero title 34sp wrapping to 2 lines ("#1 Payment
  gateway timeout"); subtitle 13sp White @70% renders very faint on the
  light slab (measured 2.17:1 over wall in the Loop 16 contrast model — as
  expected, not a surprise).
- **Rail:** distinct pill, home disc at x 326–344 / y 900–920, ~35 px gap to
  the hero card.
- **Footer hidden in done** ✓. All 8 trace rows in done, clock 03:14:11
  (mid) → 03:21:30 (done), trace timestamps non-decreasing. FAULT visible
  (filter-row pill). Verify panel moved to y 0.47 clears the filter row;
  mirrors float below it with no stems.
- **800dp window:** worked, no revert (see §2).

## 5. Honest gaps

1. **Filter row narrower than the spec's implied ribbon-wide row.** 1300dp in
   room units renders ~680 px wide (0.31 frame width), pills clustered in the
   centre third. Legible and as-intended visually, but not ribbon-wide (room
   dp scale, §3).
2. **~180 px dead slab band** below the cards in done (cards end ~1406, slab
   bottom ~1590) — the 800dp height plus the hidden footer leaves empty white
   slab. The hero card interior also has ~190 px of empty grey between the
   title block and the bottom row (`Spacer(weight 1f)`, per design).
3. **Sofa disc overlaps the bar/wash this boot** (see §4) — demo still needs
   a clear boot.
4. **Clock scrub-back observed:** histogram clock read 03:14:11 in the mid
   screencap (launch+16 s) but 03:14:01 in the glide clip at ~launch+18 s,
   before advancing to 03:21:30. Likely the designed step-4 SCRUBBED rewind
   (trace row 4 is "SCRUBBED — Causal order confirms C1"); trace timestamps
   themselves stay non-decreasing. Flagging, not asserting the mechanism.
5. **Carried deviations:** checkout-disc MODEL box still overlaps the
   filter-row box (model-only; no disc renders — the test excludes checkout
   with a comment); 19 histogram bars vs the spec's 20–24 range; card
   padding 16dp vs the spec's 24–28 px (height budget).
6. **Trace-card contrast:** white text on the neutral card does NOT clear
   4.5:1 — recorded as measured ranges in Loop14Test, never claimed (see §6).
7. **Thumb smaller than designed:** 44dp renders ~32–35 px (room dp scale,
   §3); the reference's thumb is ~45 px in a 1143 px frame (3.9% of frame
   height) vs ours ~33 px in a 2158 px frame (1.5%). It reads as a handle
   (white rim on the bright line + the tethered chip), but it is not as
   tactile as the reference's.
8. **Ring centre y:** (0.42, 0.58) frame fractions vs the reference's
   (0.42, 0.66) — the x matches; ours sits higher in the frame because the
   window is taller and the hero card's bottom row is higher.

## 6. Contrast, measured honestly (Loop 16 model, two-layer sRGB blends)

Over the measured emulator room (wall (140,138,133), sofa (97,97,92)):

- Slab headline (white on WHITE @33% slab): **2.17:1 over wall, 3.01:1 over
  sofa** (≥4.5 over the wood floor). The reference's own band (2.24:1) —
  recorded, not claimed as passing 4.5:1. Carried by the `GlassTextShadow`
  halo + size.
- Neutral card (white on black @12% over the slab): **~2.8:1 over wall
  (2.5–3.0), ~3.8:1 over sofa (3.5–4.0)** — does NOT clear 4.5:1 over wall
  or sofa (≥4.5 over wood floor only). The Loop 15 trace card cleared 4.5:1;
  the Loop 16 neutral card does not. This is the spec's own trade (neutral
  glass, no muddy dark fills) and matches the reference's own hero-card band
  (3.24:1). Recorded, not claimed.
- LIVE pill (white on #FF5550 @35%): 3.0–3.5 over wall, 3.5–4.0 over sofa.
- Fix Verified badge (white on #34C759 @35%): **2.27:1 over wall, 2.81:1
  over sofa** — below 4.5, recorded. (The Loop 14 solid FixGreen #1E7A3C
  read 5.4:1; the spec's translucent emerald does not. The badge is carried
  by the green tint + the text shadow.)
- Amber (1.07:1), green (1.18:1), coral (~1.33:1 over wall, ~1.67:1 over
  wood) on the slab: all below 3:1, invisible as text — they survive only as
  dots, pills, bars, and the ring. Coral "3 causes" is carried by hue, as in
  the reference itself (its coral read 1.20:1).
- Fault chip (white on SignalRed #D93A1E): ≥3.0 (4.59:1 per Loop 14). Bare
  #9E1B0F on the bar: ~1.58:1 over wood — below 3:1, which is WHY the Fault
  chip exists.

## 7. Tests changed

- **Loop14Test.kt:** the contrast section rewritten AGAIN to the Loop 16
  neutral model (§6). Histogram counts, ring, FAULT, V-depth,
  `PILL_BAR_OPACITY == 0.42f`, faultChipPlacement, collapsePlacement tests
  kept. `faultChipPlacementHangsBelowTheBarAtTheFaultPoint` stays (model API)
  with a comment that the chip is replaced by the filter row's Fault pill in
  the render.
- **TimelineTest.kt:** `playheadPillHalfWidth` pin 0.055f → 0.022f; chip
  offset pins 0.1245f → 0.0915f for "CONFIRMING"; harness pill box
  0.11×0.04 → 0.044×0.044, renamed "clock pill" → "thumb"; filter-row
  harness check added (below window, in-frame, no overlap with verify
  panel, mirrors, thumb, chip, ticks, or discs). Disc/fault-chip harness
  checks stay (model API) with a comment that they're model geometry, not
  rendered in Build 24.
- **RoomUiStateTest.kt:** verify y 0.55f → 0.47f; word-count pins updated
  (rest/mid 27→25, CONFIRMING 26→24, verified 35→33 — net −2: −6 node names,
  −1 clock, −1 faultLabel, +6 filter-row words).
- **Loop16Test.kt (new, 10 tests):** `GlassNeutralCard` hex 0x1F000000;
  `RING_GAUGE_SIZE_DP == 180`; `THUMB_RADIUS_M == 0.022f`;
  `serviceFilterRowPlacement()` (key, x 0, y 0.60, z `RIBBON_Z`);
  `RAIL_GAP_DP == 20`; LivePill 0x59FF5550; FixVerifiedGlass 0x5934C759;
  Emerald 0xFF34C759; BlueDot 0xFF0A84FF; collapseHeadline's AnnotatedString
  has a SpanStyle with a non-null brush (gradient "3 causes");
  `playheadChipX("CONFIRMING") − playheadX() == 0.0915f`.
- **PainterResourceDrawableTest:** the ChainRow rewrite removed the only
  `painterResource(R.drawable.lamp_dot_pending)` call. That is the correct
  Loop 16 outcome (ChainRow renders no icons now), so the test's "regression
  must be in the set" assertion is stale: updated with a Loop 16 comment —
  the guarded branch is deleted, not uncovered; the remaining drawables are
  still guarded. The drawable file stays in `res/drawable`, unused.
- **Build fixes en route:** `RingGauge`'s `val size = RING_GAUGE_SIZE_DP.dp`
  shadowed `DrawScope.size` inside the Canvas lambda — renamed to
  `gaugeSize`. A duplicate `Offset` import from the edit — removed.
  `Loop16Test`: `Color.toArgb()` is unresolved in this SDK fork's unit
  tests — pins now use `assertEquals(Color(0x…), const)`.
- **Frozen files untouched.** `serviceNodePlacements()` and
  `faultChipPlacement()` are retained as model API (tested, but no longer
  placed in the room — the filter row replaces them in the render).

## 8. Not done

No re-score (per the Loop 16 task — Loop 16 runs no re-score). The parent's
own live verification is still owed. `AGENTIC-WORKFLOW.md` is updated
separately to sixteen loops (judge total stays 48 — Loops 14/15 re-scores
cancelled, Loop 16 runs no re-score; verified by counting judge reports:
Loops 1–4 = 3 each, Loops 5–13 = 4 each, 12 + 36 = 48; loop-14/ and
loop-15/ contain no judge reports). The follow-up GitHub push (Builds 8–24
+ loop-6 through loop-16 records + AGENTIC-WORKFLOW.md at repo root) is still
to do once Loop 16 lands.
