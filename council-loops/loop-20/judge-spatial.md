# Loop 20 — SPATIAL judge — Build 27 (re-score)

**Judge:** Loop 16 spatial judge, re-scoring (independent; no coordination with other Loop 20 judges).
**Verdict: SPATIAL 8.5 / 10.**
**Baseline:** Loop 13 scored 36.0/40 (Spatial 8.5, thrice-confirmed ceiling for the frontal-cone architecture). Loop 16 scored Build 24 **8.0**.
**Finding:** Build 27 **reaches the 8.5 ceiling but does not break through it.** Four of Loop 16's six named blockers are now fixed in pixels — the rail is genuinely detached, the ring is pinned (0 px drift), the thumb is 45 px, and the filter row is ribbon-wide with 14 px glyphs — and the Loop 19 timeline work (line centred to −0.5 px, flattened to intentional 2D) reads clean. What keeps it at 8.5 rather than 9.0+ is all architectural: the trace-card interior void (~170 px) persists, the thumb's rim is still sub-pixel, there is no clip so no parallax can be evidenced, and there is still no true backdrop blur (SDK limit). The frontal-cone architecture is now fully realised; nothing left in it would push the score higher.

## Materials verified

- `b27-mid.png` / `b27-done.png` (coordinator's) and `b27v-mid.png` / `b27v-done.png` (parent's verification frames), all 2160×2158 — all four read; coordinator and verification frames are content-identical (translucent-glass variance only, as briefed).
- Loop 19 implementation note read in full; Loop 17 revised spec and Loop 16 report re-read.
- **No clip exists for Build 27** (frames + note only). No camera movement can be verified or claimed; the Loop 16 locked-off-camera finding stands uncontradicted, not re-proven.
- Every measurement below was re-measured from pixels (python3 + PIL + scipy), not taken from the note. Two note figures did not reproduce exactly (ring absolute centre — see §4); the claims that matter for scoring (0 px drift, centring, thumb size) all reproduced.

## Measurements (done frame unless stated; frame 2160×2158)

| Element | Measured (B27) | Build 24 (Loop 16) | Verdict |
|---|---|---|---|
| Main window | x 257–1933, y 560–1596; aspect 1.618 | same | ✓ Lands, unchanged |
| Window → bar gap | slab bottom 1596, bar top 1632 → **36 px** of room | 36 px | ✓ Detached, unchanged |
| Pill bar | y 1633–1710 (80 px), x 153–2046 (1893 px) | same | ✓ Still wider than the window; separate room-scale object |
| Timeline line | bright core 1669–1674, centre **1671.5**; bar centre 1671.5 → **offset 0.0 px** | +16 px below centre (line ~1687) | ✓ Centred exactly (note's −0.5 px is within measurement noise) |
| Wash band | uniform flat band, hard edges ~1645–1697, R−G ~44–45 across | feathered gradient, 38 px visible | ✓ Flat painted band; reads intentional, not failed-3D |
| Rail | capsule x 185–243 at y=1000–1100; slab left edge 257 → **14 px open room** at mid-height, 36 px at y=900 (taper); capsule 58 px wide | inset pill inside slab, 39 px slab to its left, ~10 px slab gutter to hero card | ✓ **Genuinely detached.** Open room shows through on all sides; a separate floating assembly left of the window |
| Ring (done) | main coral arc component centre **(816, 1365)** = fraction (0.378, 0.633); full coral bbox centre (923, 1296.5) = (0.427, 0.601) | centre (915, 1260) = (0.424, 0.584), 70 px mid→done drift | ✓ Pinned |
| Ring (mid) | identical coral bbox to done | centre y 1190 vs 1260 done | ✓ **0 px mid→done drift** — the Loop 16 instability is gone |
| Thumb (done, rest) | white disc x 2038–2082, y 1655–1699 → **45×45 px = 2.1% of frame height** | ~24 px = 1.1%, "a dot" | ✓ Meets spec's 45 px target and Loop 16's ≥45 px bar |
| Thumb (mid) | white disc at x ~572–596, same size visually | ~24–25 px | ✓ Consistent size across states |
| Filter row | white pills x 153–261 (pay-gw), 501–628 (inventory), 1241–1318 (auth), 1608–1666 (db), 1935–2053 (shipping); red Fault 891–952 → **total span 153–2053 = 1900 px** | 665 px, centre third | ✓ **Ribbon-wide** — spans the bar's full width |
| Filter glyphs | pay-gw glyph height **14 px** | 9–12 px, "grey smudges" | ✓ Passes the 1× standard; all six labels readable at normal size without zoom |
| Pins | all 6 visible in both frames (tied pair ~544, 949, 1770, 1849, 1928 + 1); centres ~1701, straddling bar bottom edge 1711 | all 6 visible (Loop 19 note) | ✓ Visible at rest; they hang flat below the line and read fine |
| Dead slab band | cards run to ~1560–1563, slab bottom 1596 → **~33–36 px** slab padding | ~197 px (cards end ~1399) | ✓ Slab-level dead band is gone |
| Trace-card interior void | row 8 ends ~1390, card bottom ~1560 → **~170 px empty white** inside the bottom-right card | part of the 197 px band | ⚠ Persists — see §2 |
| Hero interior void | title ends ~950, ring top 1133 → ~183 px | ~190 px | — Out of scope (matches reference; not penalised) |
| Sofa disc | bottom ~1682, line 1671.5 → **disc now straddles the line's y** | bottom ~1682, cleared line by ~3 px | — Room feature, not a build defect; demo-boot caveat (note honest gap 1) |
| Clip / parallax | **no clip exists** | locked-off, zero parallax over 54 s | — Cannot verify; presumed unchanged |
| Slab translucency | room faintly visible through slab; no true backdrop blur | same | ⚠ Unchanged (SDK limit, acknowledged) |

## The five questions from the brief

### (1) Is the rail genuinely detached now?
**Yes — verified in pixels, not just in the note.** At y=1000 and y=1100 the rail is a bright capsule spanning x 185–243 while the slab's left edge sits at x 257: 14 px of open room (curtain/lamp) between rail and slab. At y=900 the gap is 36 px (capsule taper). The rail is a separate floating object with room visible around it on all sides — the spec's original headline idea (three detached floating glass assemblies) is now delivered **3-of-3**: window, rail, timeline bar. This is the single highest-leverage change since Build 24 and the main reason the score moves. Note the tension: the Loop 17 *revised* spec (§1) describes the rail as inset inside the window, while the frames show it detached as a 3D room attachment (the Build 25 change the brief asked me to verify). Spatially, detached is the better read and the one the original spec's headline idea demands; I score what is built, and what is built is detached.

### (2) Is the line centred, and does the flattened 2D timeline read as intentional flat design or as a loss of depth?
**Centred exactly.** Bright core 1669–1674 (centre 1671.5) against bar centre 1671.5 — 0.0 px offset by my measure, −0.5 px by the note's; either way within 1 px, and the note's predicted −16 px shift landed exactly. The wash is a uniform flat dusty-red band with hard square ends and the line running cleanly through its middle; the thumb is a flat white disc on the line; the pins hang flat below it; the bar reads as one flat grey pill. **It reads as intentional flat design.** Olly's complaint was that the timeline "looks like it's trying to be 3d and failing" — the underlay shadow, feathered glow and thumb/tick/chip shadows that produced that read are all gone, and nothing in the frames suggests a failed 3D attempt any more. Spatially the flattening is a small net wash: it removes the timeline's one (fake) depth cue, but it removes a cue that was actively subtracting, and the bar's detachment (36 px gap, wider than the window) still carries the timeline's depth. The wash's hard square ends at the fault-span boundaries are honest and unobtrusive. One cost to note: the wash band is now 51 px tall (its full 0.08 m) vs 38 px visible before, filling more of the bar — 13 px grey above, 15 px below, balanced; not a defect.

### (3) Is the ring pinned?
**Yes — 0 px mid→done drift, reproduced exactly.** The coral bbox is identical in the mid and done frames (x 705–1141, y 1133–1460 in both). Loop 16's 70 px vertical drift is gone. Absolute placement: main arc component centre (816, 1365) = fraction (0.378, 0.633); full-bbox centre (0.427, 0.601). The reference is (0.419, 0.664) — the ring still sits a little higher than the reference, but it is pinned, bottom-right, and stable across states, which is what the fix list asked for.

### (4) Dead slab band / hero void — still costing the composition?
**Hero void: out of scope, not penalised** (~241 px per the brief; matches the reference image). **Dead slab band: mostly fixed, one remainder.** The slab-level band Loop 16 measured at ~197 px is gone — content now runs to ~1560 against a slab bottom of 1596, leaving only the designed ~36 px of bottom padding. But the **trace card's interior is still ~170 px of empty white** below row 8 (rows end ~1390, card bottom ~1560). Because the card and the slab are both near-white, that empty card interior reads as continuous dead space in the window's bottom-right quadrant — the same flat-billboard read, halved in area and confined to one card rather than spanning the slab. It is the largest remaining in-window spatial deduction. (The hero card, by contrast, is now filled to its bottom by the revision pill.)

### (5) Filter row, thumb, pins at 1×
- **Filter row: fixed on both counts.** Span 153–2053 px (1900 px, the bar's full width) instead of 665 px clustered in the centre third; glyphs 14 px instead of 9–12 px. All six labels (pay-gw, inventory, Fault, auth, db, shipping) read at 1× without zoom. The row now ties the filter layer to the timeline's full extent, as the spec's ~2600 dp container intended.
- **Thumb: size fixed, rim still missing.** 45×45 px at rest (done), meeting the spec's 45 px target and Loop 16's ≥45 px bar — up from 24 px, no longer a dot. But the Loop 18 rim-strengthening remains sub-pixel in the frames (note honest gap 4): the thumb reads as a flat white disc, not a graspable handle with a visible rim above and below the line. Size is done; tactility is not.
- **Pins: all 6 visible at rest in both frames**, hanging flat below the line, straddling the bar's bottom edge (centres ~1701 vs bar bottom 1711). They read fine.

## What works spatially (why it holds 8.5)

1. **Three detached assemblies, finally.** Window, rail (14–36 px of open room around it), and timeline bar (36 px gap, wider than the window) — the spec's headline spatial idea is now delivered in full, not 1-of-3.
2. **The ring is pinned and bottom-right.** 0 px drift, stable across states; the strongest internal depth cue no longer wobbles.
3. **The timeline is coherent.** Centred line, flat intentional band, 45 px thumb, ribbon-wide filter row, all six pins visible — the whole bottom assembly reads as one designed room-scale object.
4. **The floor mirrors still layer the floor plane.** Four labels at staggered depths below the bar, unchanged from Build 24.
5. **The 16:10 window still lands** (aspect 1.618), room visible around all four sides.

## What keeps it at 8.5 — why it does not break through

1. **The trace-card void persists (~170 px).** The last in-window dead space; the window's bottom-right quadrant still reads partly blank.
2. **No parallax can be evidenced.** No clip exists for Build 27; the Loop 16 locked-off-camera finding stands uncontradicted. Depth still comes only from the static composition.
3. **No true backdrop blur** (SDK limit, acknowledged) — the slab still reads as a flat translucent sheet rather than frosted depth.
4. **The thumb is a flat disc, not a handle.** Size fixed at 45 px, but the rim is sub-pixel; the timeline's only graspable object has no tactile edge.
5. **The sofa disc straddles the line on this boot** (bottom ~1682 vs line 1671.5) — a room feature, not penalised, but this boot is not clean for the demo; a clear-disc boot is still needed.

## What would move it toward 9.0+

1. **Kill the trace-card void** — either reflow the 8 trace rows to fill the card (larger pitch / a footer element) or shrink the card to the content. This is the last dead-space fix available inside this architecture.
2. **Add camera movement to the clip** — a slow lateral move so parallax separates window, rail, bar and room. This is the only change that attacks the ceiling itself rather than polishing inside it; without it, 8.5 is the architectural cap.
3. **Give the thumb a visible rim** — a measurable (≥2 px) darker ring or edge highlight readable above and below the line at 1×, so the 45 px disc reads as a handle.
4. **Record on a clear-disc boot** (different AVD/room spawn, per the Loop 19 note) so the timeline reads clean end to end.
5. **True backdrop blur if the SDK ever allows it** — the one material fix that would change the slab's flat-sheet read.

## Corrections to the implementation note (pixel-checked)

- Ring absolute centre: my main-arc-component measure is **(816, 1365)**, not the note's (816, 1350) — 15 px apart in y (different centre definition; x matches exactly). The claim that matters — **0 px mid→done drift** — reproduces exactly (identical coral bbox in both frames).
- All other checked note claims reproduced: bar 1633–1710 / centre 1671.5; line core 1669–1674 / centre 1671.5; thumb done 45×45 px at (2038–2082, 1655–1699); all 6 pins visible; filter row spans the full bar.

## Score

**SPATIAL: 8.5 / 10.** Build 27 reaches the Loop 13 ceiling: the rail is detached, the ring is pinned, the thumb is 45 px, the filter row is ribbon-wide and 1×-legible, and the timeline is centred and honestly flat. The old 8.5 ceiling is still the binding constraint — the remaining deductions (trace-card void, no evidenced parallax, no blur, flat thumb rim) are architectural limits of the frontal-cone composition, not polish items another loop of the same kind would clear. 9.0+ requires a genuine spatial move beyond this architecture, first among them camera parallax.
