# Loop 19 — Implementation Note (Build 27)

**Scope:** TIMELINE-ONLY fix round, driven by Olly's verdict on Build 26 (2 Dec 11:26):
"the timeline line isn't vertically centered in it's grey background, plus it looks
like it's trying to be 3d and failing so looks bad, maybe make it 2d like its bg".
Two items, nothing else. The panel, the floor verdict mirrors, the hero void (241 px)
and the "3 causes" gradient are OUT of scope.

**Clean APK:** `war-room-build27-clean-debug.apk`, md5 `1c4c027c086e4d750fd2bda2d739772b`,
13,584,079 bytes. **Tests: 201/201, 0 failures** (Build 26 baseline 198 + 3 new
`Loop19Test`). VM ↔ Mac `app/src/` byte-identical (rsync, 5 files md5-verified both
sides). Frozen files untouched (Scorer.kt, TimeAxis.kt, TriageState.kt, Model.kt,
Json.kt, incident-4815.json, AgentInvestigator.kt). Root top padding 84dp.

**Live verification (coordinator):** pid **22756** alive, **FATAL_COUNT 0**. Frames
`~/workspace/pico-mac/b27-mid.png` (md5 `2e7c8fb6…`) and `b27-done.png` (md5
`c790e659…`). No emulator restart needed — Build 26's emulator session was still up.
Boot geometry (this boot): window x 257–1933, y 560–1596; line y~1671; bar
y 1632–1711; disc (sofa tufting button) bottom ~1682; thumb done (2060, 1677),
45 px; ring centre (816, 1350) mid and done — 0 px drift. Mid (~15 s): clock
03:14:15, step 3 TESTED, "crossed 2 of 6", tally "✓ 9 · ✕ 0", CONFIRMING chip.
Done (~37 s): clock 03:21:30, step 8 CONCLUDED, "crossed 3 of 6", tally
"✓ 48 · ✕ 2", Fix Verified · 03:21, all 8 trace rows, revision pill
"82.9 / 10.9 / 6.2 → 87.5 / 11.5 / 1.0", fix line "error rate 61% → 9% in 90s"
verbatim. All 6 timeline pins visible; filter row spans the full bar; "•••"
still gone.

## Item 1 — Centre the line

### The old numbers were wrong
The Loop 18 note's baseline (bar y1655–1733, line y~1690) measured the bar's
visible grey extent at a column confused by the sofa cushion. Re-measured
with a robust detector (`~/workspace/pico-mac/b27-measure.py`, three B26 frames
— b26v-done, b26-done, b26v-mid — identical geometry, clean columns x=1750 and
x=1900):

- **Bar: y 1632–1711 (80 px), centre 1671.5.** Above it dark wood [60–75], below
  it dark wood [39–49]; bar grey uniform [122–130].
- **Line: bright rows 1684–1690, core [207,207,208], centre 1687.0** (full span
  incl. edge rows 1684–1691, centre 1687.5). The line renders [207], not [255],
  though its material is opaque white — unexplained (tonemapping or MSAA
  blending with the bar); it still reads clearly against the bar's 127.
- **Wash: rows 1668–1706, centre 1687.0** — centred on the line. But above the
  wash: 1632–1668 = **36 px of plain grey**; below it: 1706–1711 = **5 px**.
  That is what Olly saw: a big empty grey cap above, the red/white strip
  hugging the bottom.
- **Line offset: +16 px below the bar's centre** (1687.5 vs 1671.5). The Y
  constants alone do not explain it: line RAIL_Y 0.72 vs bar centre 0.726
  differ by only 0.006 m (~4 px) — the rest is perspective (the line at
  z −2.22 renders lower than the same Y at the bar's depth z −2.26).
- **Underlay (a raised-ridge 3D cue):** per-row scan at x=1900 shows dark rows
  y1679–1683 ([98–114] vs bar grey [127]) ABOVE the line's core — the dark
  underlay (0.011 m, ink @45%, z −2.23, behind the line) is shifted up by
  parallax and reads as a shadow above the line; nothing dark below the line
  (the line occludes the underlay's lower part). The underlay is a depth cue,
  not just a contrast aid.
- Pins: bright cores at cx 544 (tied pair), 949, 1770, 1849, 1928, peak row
  y=1727 — pin centres ~1727, tops ~1713, i.e. 2 px below the bar's bottom edge
  (1711). They hang from the line (pinTopY = lineBottomY) and move with it.
- Tick labels: "03:12" pill x 202–238, "03:21:30" pill x 1958–2012, peak row
  y=1712.
- Scale calibration: bar 0.125 m → 80 px = 640 px/m at z −2.26; line at
  z −2.22 → ~651 px/m; wash at z −2.25 → ~643 px/m. Needed shift 16 px →
  ΔY ≈ +0.025 m. The line's rendered height (~8 px for a 0.007 m box) is
  consistent with the box's 0.01 m z-depth viewed at ~17° from above (top face
  adds ~2 px).

### The fix — move the LINE up, not the bar down
Decision: RAIL_Y 0.72 → **0.745f** (in `RoomUiState.kt` and the duplicated
private const in `WarRoomRoom.kt:1420` — both stay in sync), WASH_CENTRE_Y
0.707 → **0.732f** (keeps the wash's −0.013 m offset from the line, i.e. the
wash stays centred on the line). Rationale: the bar's position follows the
spec's layout budget (window→bar gap already 56 px vs ~36 px nominal; moving
the bar down would make it ~72 px); the pins hang from the line by design
(pinTopY = lineBottomY), so they must follow it; RAIL_Y is the designed lever
("the whole assembly derives from this one constant, so it moves as a unit" —
the Loop 9 mechanism). Every line-derived element moves with it: thumb Y,
frontier/cursor chip Y, tick-label Y, pin top Y, tied-pin top Y.

### Before / after (same detector, B26 vs B27 done frames)
| | B26 | B27 | Δ |
|---|---|---|---|
| Bar extent / centre | 1632–1711 / 1671.5 | 1632–1711 / 1671.5 | 0 (bar untouched) |
| Line core centre | 1687.0 | **1671.0** | −16.0 px (predicted −16) |
| Line offset from bar centre | +16 px below | **−0.5 px** | centred within 1 px |
| Wash centre | 1687.0 | **1670.5** | centred on the line (0.5 px) |
| Wash band | 1668–1706 (38 px, feathered) | **1645–1696 (51 px, uniform)** | full band height, 13 px grey above / 15 px below — balanced |
| Dark underlay rows above line | y1679–1683 [98–114] | **none** — bar grey [127–130] | underlay removed (see Item 2) |
| Thumb (done) | (2060, 1694) | **(2060, 1677)** | −17 px, tracks the line |
| Pin bright cores | peak y 1727 | **peak y 1701** (tied pair 1724, 23 px drop) | track the line |
| Tick-label peaks | y 1712 | **y 1704** | track the line |

The line's full span incl. anti-aliased edge rows is ~1667–1678 (centre
~1672.5) — either measure puts it within 1 px of the bar centre 1671.5.
**Centring is exact within measurement noise; no second correction round
needed.**

## Item 2 — Flatten the timeline to 2D

Every depth cue in the timeline assembly was removed; every element's
position, content and function is unchanged. Only the depth cues go.

**Removed:**
1. **The line's dark underlay — deleted as an entity.** The 0.011 m ink-@45%
   box behind the line (z −2.23) was the raised-ridge cue: parallax shifted
   it up so it read as a shadow above the line. Declaration, onDispose
   destroy + null, mesh/material creation, entity creation, and the
   `meshes`/`materials` list entries are all gone — verified by grep, no
   dangling references. The constants (`LINE_UNDERLAY_THICKNESS_M` etc.)
   are retained in `RoomUiState.kt` only as documentation of the old geometry
   (comment updated).
2. **The wash's vertical feather and end ramps — flattened to a uniform
   band.** `washGradientBitmap()` no longer ramps: colAlpha = peak (114) if
   `washOpacityAt > 0`, else 0; all rows identical; colour #E5484D. The
   re-rendered asset `app/src/main/assets/texture/wash-gradient.png` (span
   cols 435–1719 preserved, width 1285; alpha binary {0, 114}; RGB uniform
   #E5484D [229,72,77]; all 128 rows identical; new md5
   `79e66e01f25b7ceaf7f3d3327bd68769`, old md5 64d57011… backed up at
   `/tmp/wash-gradient-b26-gradient.png`) matches the bitmap function
   exactly, so the initial render and re-rolls agree. The old asset's RGB
   varied across the band ([204,51,102], [213,85,85], [219,73,73],
   [223,64,64]…) — a pre-existing quirk, not the documented constant
   #E5484D. The rendered wash loads from this ASSET file
   (`TextureResource.load FROM_ASSETS`); `washGradientBitmap()` feeds only
   the re-roll path (writes wash-gradient-reroll.png to external files,
   loads FROM_STORAGE) — both paths are now flat. `washOpacityAt()` and
   `washVerticalFeather()` are KEPT unchanged (fault-profile model, pinned
   by `TimelineTest`) — the render just no longer uses their ramps.
3. **Thumb shadow** — `.shadow(8.dp, CircleShape)` removed; the thumb is now
   a flat white disc + ring (comment updated).
4. **Tick-pill shadow** — `.shadow(4.dp, RoundedCornerShape(12.dp))` removed.
5. **Frontier/cursor chip shadow** — removed.
6. **Wash glow** — the feathered vertical gradient was the glow; gone with
   the flattening (see 2).

**Already flat (verified, no change needed):** the bar itself is a plain
#C8C8C8 @ 0.42 plane — no specular border or shadow in code; its grey is
uniform [122–130] in pixels, so the 3D read came from the underlay/wash/
shadows, not the bar. `ServiceFilterPill` has no shadow. `ServicePin` has no
shadow (frosted disc + 2dp ring). **Out of scope and untouched:** the 4
remaining `.shadow(` calls are all on unrendered or out-of-scope panels —
GlassPanel (cause mirrors), PillPanel, NodeGlassPanel, FaultChip. The floor
verdict mirrors and the panel are NOT in scope.

### Flatness, proven by pixels (B27 done vs B26 done)
- **Wash uniformity:** R−G at x=1500, y1640–1700 step 4 — B26:
  `[-1,-1,-1,-1,-1,-2,3,18,36,45,35,2,0,45,45,40]` (feathered ramps,
  3→45→2). B27: `[-1,13,44,44,45,44,45,9,0,29,45,44,45,45,28,-1]` —
  **~44–45 uniform across the band**; the dips at y1668 (9) and y1672 (0)
  are the white line crossing the band, and y1676 (29) its lower edge.
  Same at x=1200. Hard top/bottom edges (1645/1697).
- **Underlay gone:** x=1900 rows y1662–1680 (R) — B26 ended `…130, 98`
  (the dark row at y1680); B27 reads `[127,128,130,185,207,207,199,149,
  130,130]` — bar grey above the line, line core 1668–1674, bar grey below.
- **Visual read (frames inspected):** the wash is a flat, uniform dusty-red
  rectangle with straight edges — a painted band, not a glow. The line is a
  clean white line through its middle. The thumb is a flat white disc on
  the line. The pins hang flat below the line. The bar reads as one flat
  grey pill.

## Tests
- `Loop19Test.kt` (3 tests): `lineIsCentredOnThePillBarScreenCentre`
  (RAIL_Y 0.745, WASH_CENTRE_Y 0.732, wash−line offset −0.013 unchanged,
  RAIL_Y − PILL_BAR_CENTRE_Y = +0.019 with the perspective explanation,
  thumb/chip/tick-label/pin Y all track RAIL_Y),
  `washSpanIsUnchangedByTheFlattening` (fault span 03:14–03:20, fractions
  ≈0.21–0.84; peak 0.45; half-height 0.04),
  `loop18ItemsAreUnchanged` (pin zone [1.01, 1.13, 1.25], bar centre 0.726,
  bar height 0.125, bar opacity 0.42, filter-row Y 0.60, filter span
  −1.35/+1.35).
- `TimelineTest.kt` updated for RAIL_Y +0.025: node Y 0.6275 → 0.6525,
  tied 0.5525 → 0.5775, disc tops 0.6895 → 0.7145, tied top 0.6145 →
  0.6395, line bottom 0.7165 → 0.7415; wash centre 0.707 → 0.732; pin/thumb
  comment values 0.7165 → 0.7415, tied pin top 0.6765 → 0.7015, thumb
  bottom 0.676 → 0.701, last-pin x 1.36 → 1.25 (Loop 18 zone; was stale);
  filter-row deviation comment updated (tied disc hangs to 0.5775, still
  overlapping the row's 0.57–0.63 band; standard/hollow discs now clear
  the row by 0.0225 m in the model — was ~0.2 px).
  `washOpacityProfileIsFeathered` and `washGradientIsSeamless` tests
  UNCHANGED (they test the model functions, which are unchanged).
- No Robolectric in the project (plain JUnit only) — `washGradientBitmap()`
  (uses android.graphics.Bitmap) is NOT unit-tested directly; the flat
  bitmap/asset are verified by the Python measurement and the live pixel
  measurement above.
- **Total: 201/201, 0 failures** (198 baseline + 3 new).

## Honest gaps
1. **The sofa disc now straddles the line's y on this boot** (bottom ~1682,
   line 1671.5). The opaque line still reads white over it (the disc is the
   room background behind the bar), and the wash's flat band passes in front
   of it — but the disc no longer clears the line. Disc position varies ±5 px
   per boot (B25 bottom 1669, B26 bottom 1682). The demo still needs a
   clear-disc boot — a different AVD/room spawn, not another reboot of this
   AVD.
2. **The wash band is now 51 px tall** (its full 0.08 m) vs B26's 38 px
   visible — it fills more of the bar (13 px grey above, 15 px below). That
   is the flat band's honest height, not a defect.
3. **The wash has hard square ends** at the fault-span boundaries (03:14 and
   03:20). It reads as a painted band; the feathered ends are gone by design.
4. **The thumb ring is sub-pixel** — the rim-strengthening from Loop 18
   remains unmeasurable in pixels; the thumb reads as a flat white disc.
5. **The pins now straddle the bar's bottom edge** (centres ~1701, bar ends
   1711) — they sit half-on the bar, hanging from the line. Reads fine in
   the frames.
6. **The tick labels sit closer to the bar's bottom edge** at the ends, where
   the bar curves. They read fine in the frames.
7. **Evidence-line effective mean still 2.24:1** (Loop 18 honest gap) — the
   line was not in scope for Loop 19.
8. **Hero void (~241 px) and "3 causes" gradient (4.2–4.6:1 vs the spec's
   >4.8:1 claim) untouched** — out of scope for Loop 19.
9. **The line renders [207], not [255]** — unexplained (tonemapping or MSAA
   blending with the bar); it reads clearly against the bar's 127, so no
   action taken.

## No re-score
Loop 19 runs no re-score (same as Loops 14–18 — no re-score until Olly
accepts the look). Judge count stays fifty-one.
