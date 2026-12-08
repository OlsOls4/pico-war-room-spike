# Loop 9 — Spatial judge (Build 17)

- **Build judged:** 17, APK md5 `3015d90f8a7a06e03ef310c2535f3775` (not re-verified by this judge — no APK copy was supplied in the evidence set; the frames + clip were judged, not the binary)
- **Judge:** fresh Spatial judge (no earlier loop judged)
- **Frames judged:** `b17-mid.png` (agent at 03:14:14) and `b17-done.png` (FIX VERIFIED 03:21), both 2160×2158, compared against `b16-mid.png` / `b16-done.png`; plus `b17-glide.mp4` (44.55 s, 851 frames, 2160×2158) sampled at 1 fps
- **Method:** every geometric claim below was pixel-measured independently with PIL/numpy. No parent/note number was taken on trust. Thresholds stated with each measurement.

## Score: Spatial 8 / 10

**Carried total: 33 / 40** — Innovation 8.5 (carried from Loop 8), **Spatial 8**, Technical 8.5 (carried), Polish 8 (carried). Binding score is Spatial only; the other three are carried unchanged, not re-judged.

## Verdict in one paragraph

The disc is genuinely off the ribbon face, and it now reads as what it is — a sofa cushion button. That was the single blocker for 8, and Loop 6's three legibility conditions are now **three of three met** (handle ✓, strip ✓, disc ✓), so **8 is reached**. Nothing about 9 moved: the ribbon is still a flat 70 px bar with no vanishing point and no floor contact, the floor cards are still screen-parallel billboards, the playhead is still unparented (pill 80 px off the rule, label ~113 px Euclidean from the handle — unchanged from Loop 8), and the backdrop is still the stock living room. **9/10 is NOT met, and I confirm Loop 8's verdict that 9 is not achievable on this architecture.** What would be needed for 8.5: parent the playhead (gaps <40 px or a visible tether) and bring the closing mirrors up to a readable size. What would be needed for 9: a room rebuild — envelopment, an incident-specific backdrop, true floor-plane perspective, a parented playhead.

## 1. The disc — genuinely off the face, reads as a sofa button

Measured, both frames, grey = all channels 138–152 with max channel spread <8:

| Measurement | B16 (before) | B17 (after) |
|---|---|---|
| Grey in disc bbox 1077–1128 × 1587–1641 | 1507 / 2860 | **1596 / 2860** (both frames, identical) |
| Disc y-range / centre | 1592–1638, ~(1102, 1614) | 1590–1639, (1102, 1614) — unchanged |
| Grey strictly inside the band, full width | 1507 | **0** (both frames) |
| Grey strictly inside the band, disc x-range | 1507 | **0** (both frames) |
| Gap, disc bottom → band top | −62 px (overlapping) | **+21 px** (disc bottom y1639, band top y1660) |

The disc still exists — 1596/2860 grey px in its bbox, pixel-identical in both frames, centre (1102, 1614). But it is no longer on the ribbon. The zoomed crop (x950–1260, y1540–1780) settles the reading question: the disc is a grey circle with a white centre dot sitting on visible cushion weave, 21 px clear of the red band, with the cushion's own fabric texture around it. It reads as upholstery, not as a second playhead or a rendering bug. In the glide clip it reads the same way at every sampled second — a button on the cushion, never a mark on the timeline.

Note on the count: the implementation note's 1596/2860 matches my measurement exactly. My B16 count is 1507 vs Loop 8's 1508 (strict method) — 1 px of threshold noise, not a real discrepancy; the disc is unchanged in itself.

## 2. The ribbon, lower — still a timeline, still floating

Band measured by green (93,170,126) / red (173,61,59) masks, rows with >1000 band px:

| | B16 | B17 |
|---|---|---|
| Band y-range | 1576–1642 (67 px) | **1660–1729 (70 px)** |
| Band x-range | 116–2086 | 116–2086 (unchanged) |
| Red segment | x531–1768 (mid) | x531–1774 (mid); to x2095 at rest |

The ribbon moved down 84 px (RAIL_Y 0.85 → 0.72) and now straddles the cushion-to-table boundary: its top edge crosses the grey cushion, its bottom edge sits over the wood table. It still reads as a timeline — both ticks in-frame ("03:12" x206–234, "03:21:30" x1962–2008, both y1721–1727), FAULT white-on-red at x1139–1173, y1703–1710, playhead travelling it in the clip. The lower position **helps** legibility (it is what freed the disc) and tightens the composition toward the floor cards. It **hurts** room integration slightly: the band's bottom edge now cuts across the cushion/table transition with no contact shadow, so the ribbon floats over two different surfaces at once — it reads more like a HUD element pasted over the room than a thing in it. No floor contact in either frame; the ribbon's bottom edge (y1730) ends ~145 px above where the rule bottom lands and ~225 px above the floor cards. Net: a wash on the room, a clear win on the timeline.

## 3. The three legibility conditions for 8 — re-tested

| Condition | Loop 8 | B17 | Verdict |
|---|---|---|---|
| Handle | ✓ held | Mid split 3 px; rest split ~10 px by full-width centre (see §4) — unchanged from B16 by identical method | ✓ held |
| Strip | ✓ eliminated | **0 white px** in the old strip region (1053–1136 × 1703–1719) and 0 white px below the band (y1731–1850) in both frames; 0 red px below the band in done | ✓ held |
| Disc | ✗ unchanged | **0 grey px inside the band**, 21 px gap, reads as sofa button | ✓ **now met** |

Three of three met (up from two of three). By Loop 6's own test, **8 is reached**.

## 4. Playhead as one travelling assembly — still not one assembly

Handle square = distinct darker red (162,47,32) vs band red (173,61,59); rule = strict-black (<30 all channels) vertical bar.

| | Mid (03:14:14) | Rest (03:21:30) |
|---|---|---|
| Handle square bbox | x569–612, y1690–1734, centre (590.5, 1712.0) | x2049–2094, y1690–1734, centre (2071.6, 1712.4) |
| Rule bar | x586–601, y1737–1875, centre x 593.5 | x2051–2072, y1737–1875, centre x 2061.5 |
| Handle/rule split | **3.0 px** (within ≤5 px tolerance) | **~10 px** by full-width geometric centre |
| Pill (clock) centre | (673.6, 1872.0) — pill bbox x647–700, y1860–1884 | (1981.4, 1872.0) — pill bbox x1954–2008, y1860–1884 |
| Pill → rule line | **80.1 px** perpendicular (dx) | **80.1 px** perpendicular (dx) |
| Label → handle centre | "CONFIRMING" centroid (670.8, 1792.2); dx 80.3, dy 80.2 → **~113 px Euclidean** | n/a (no label in done state) |

Three points, all measured, not assumed:

- **Mid split is genuinely 3 px and held.** B16-mid by the same method: square centre 593.0, rule centre 596.0 → 3 px. No change.
- **Rest split is method-dependent, and I flag it rather than smoothing it over.** By full-width geometric centre it is ~10 px in B17 — and ~11 px in B16 by the identical method (square centre 2071.6, rule cols 2050–2071, centre 2060.5), so this is **not a regression**; it is unchanged. Loop 8's majority reported 3–5 px using a "darkest-core" reading of the rule (x2066–2072). My strict-black plateau is uniform across x2051–2071 (counts 134–139, no darker core on the right), so I cannot reproduce the 3–5 px figure from the pixels. The visual fact both methods agree on: the rule hangs left-of-centre under the rest square, not dead-centre. The handle condition stays ✓ because nothing changed, but the ≤5 px tolerance claim at rest rests on Loop 8's core method, not on the bar's geometric centre.
- **Pill and label are still not parented — gaps unchanged from Loop 8.** The pill sits 80 px perpendicular off the rule in both frames (Loop 8: ~79.5–84 px). The label is 80 px horizontally and ~113 px Euclidean from the handle centre; Loop 8's "~82 px centre-to-centre" is the horizontal offset only (dx = 80.3), not the Euclidean distance. The implementation note is honest here: parenting is partial — pill and label now derive from `RAIL_Y`, so the whole assembly moved down with the ribbon as one unit (the pill is at y1860–1884 in B17, and it travelled with the ribbon in the glide clip), but the ~80 px gaps were **not** closed to <40 px. There is still no tether, shared baseline, or bracket, and bare sofa/floor sits between the elements. The playhead reads as "one bar plus two near neighbours", exactly as Loop 8 left it.
- **Rest tick clearance holds:** "03:21:30" ends x2008; the rest square starts x2049 → **41 px clear**. The Loop 7 occlusion regression stays fixed.
- **The rest rule still hangs mid-air:** y1737–1875, i.e. 145 px below the band bottom, ending over the wood table with no floor contact. (In B16 it ended y1748, ~106 px below its band — the hang is longer now because the band moved down while the rule length stayed ~138 px.)

## 5. Zone divider, node chips, flat bar, floor cards

- **Zone divider: GONE — unannounced.** In B16-mid there were 696 dark (<40) px in the band rows excluding the handle, forming a diagonal black slash from (1749, y1584) to (1770–1780, y1612–1626) at the red→green boundary — 1882 dark px in the boundary window. In B17-mid and B17-done there are **0 dark px** at the boundary (window x1734–1814, band rows 1660–1730), and only 12 dark px in the whole band width excluding the handles, all of them tick-label glyphs. The implementation note never mentions removing the divider. The removal is a small net win — one fewer semantically empty mark — though the zone boundary is now only a colour change with a slanted edge. A viewer gets no cue what the red→green transition means; that was true before too, minus the slash.
- **Node chips: all six visible in both frames, tie stagger reading.** Mid: pay-gw (519–571, y1764–1791), checkout (514–576, y1831–1858), inventory (917–981, y1764–1791), auth (1759–1794, y1741–1766), db (1876–1901, y1741–1766), shipping (1973–2029, y1741–1767). The left chips sit ~24 px lower than the right chips (centroids y~1778 vs y~1754) — the stagger reads as intentional grouping, not misalignment.
- **Ribbon still a flat bar:** constant 70 px height across the full 1970 px width, no vanishing point, no perspective taper, no floor contact. Unchanged in kind from B16 (67 px).
- **Floor cards still screen-parallel billboards:** #2/#3 cards at y1955–1999 (mid), flat, facing the camera. The 4th evidence line is gone as the note says (no sliced line at the cards' bottom edges — verified: no clipped text rows at the card bottoms), which removes a Loop 8 defect, but the cards are still billboards on the floor plane, not objects in it.

## 6. C2/C3 closing mirrors in the done frame — present now, fine print

In B16-done the #2/#3 cards were absent entirely (wood floor). In B17-done they exist as one white bar:

- **Bar bbox: x1393–2048, y1757–1794** (655 × 37 px). The brief's "~x1400–2000, y1800–1830" is wrong on y by ~40 px and short on x by ~48 px.
- **Contents:** two columns — "#2 Database connection pool exhausted / 11.5% / ✓4 · ✕8" and "#3 Bad deploy v2.14.3 / 1.0% / ✓1 · ✕4". The title line's dark glyphs occupy rows y1762–1766 only — **~5 px glyph height**. The percentage and tally lines are the same scale, in orange/red/green.
- **Legibility verdict:** correct content, present where there was nothing — but at ~5 px glyph height it is fine print. Legible when the frame is zoomed 2× (verified from the crop), marginal at native 2160 px scale, and it would be unreadable at a glance in the headset at floor-plane distance. It is a real improvement over absence, and it is not yet a readable element. For 8.5 this bar needs to be roughly 2× its current height or moved closer to the viewer.

Also in done: the "FIX VERIFIED — CHECKOUT RECOVERING 03:21" green pill (x915–1291, y1865–1914, centroid (1107.9, 1890.5)) and the C1 chip (x400–452, y1821–1859) are both present and legible.

## 7. The glide clip — playhead travels, ribbon reads in motion, clip opens on a debug panel

`b17-glide.mp4`: 44.55 s, 851 frames, 2160×2158, h264. Sampled at 1 fps (45 frames viewed/checked at half scale):

- The playhead travels the full ribbon in both directions — 03:14:00 at ~x540 native (f025), 03:19:54 at ~x1830 native (f015), rest at x2071 (f042) — and the ribbon, ticks, FAULT label and pill stay legible throughout. The disc reads as a cushion button at every sampled second. At 1 fps sampling I verified positions and travel, **not** frame-to-frame smoothness; smoothness itself remains unproven by my sample, though nothing in the 1 fps sequence suggests jumps.
- **The clip opens on a "STAGE SPIKE" debug panel** (f005): "Tap ENTER THE ROOM. Inside the Stage a red boundary slab sweeps between z = -1.2 m and z = -3.4 m every ~1.6 s, with a label attached above it. That slab is the wavefront; the label is the cause/service label mechanism." with ENTER THE ROOM / CLOSE STAGE buttons. That is the first thing in the 44-second clip. For demo material this is a presentation wart: the clip starts inside a debug harness, not inside the incident. It does not affect the still-frame score, but it should not ship as the demo's opening seconds.

## Corrections to the brief / implementation note

1. **C2/C3 bar position:** brief says ~x1400–2000, y1800–1830; measured **x1393–2048, y1757–1794**. Y is ~40 px off.
2. **Disc gap:** note says 20 px; measured **21 px** (disc bottom y1639, band top y1660). Trivial, same conclusion.
3. **Band y-range:** note says y1659–1730; measured rows >1000 px are **y1660–1729** (height 70). 1 px edge difference.
4. **Label distance:** Loop 8's "~82 px centre-to-centre" is the horizontal offset only (dx = 80.3 px). Euclidean centre-to-centre is **~113 px** (dx 80.3, dy 80.2). Same for the pill: 80 px is the perpendicular distance to the rule line, not a centre-to-centre distance to the handle.
5. **Rest handle/rule split:** Loop 8's "3–5 px" is a darkest-core reading I cannot reproduce — the strict-black rule plateau is uniform (x2051–2071, counts 134–139). By full-width geometric centre the split is **~10 px in B17 and ~11 px in B16** — unchanged, not a regression, but outside the ≤5 px tolerance by this method.
6. **Zone divider removal is unmentioned in the note** — it is gone (0 dark px at the boundary vs 696 in B16-mid), and nothing in the Loop 9 note says it was removed or why.
7. **Confirmed as stated:** disc 1596/2860 both frames (exact match); 0 grey in-band both frames; strip 0 white px both frames; 0 red px below the ribbon in done; rest handle in-frame (x2049–2094); both ticks in-frame and clear (41 px); FAULT on the red face; all six node chips visible; pill/label gaps not closed to <40 px; glide clip exists (44.55 s).

## What would be needed

- **For 8.5 (next loop):** (1) parent the playhead — pill and label centre-to-centre gaps under ~40 px, or a visible tether/shared chip; the RAIL_Y derivation already moves them as a unit, so this is a layout change, not another offset; (2) the C2/C3 closing bar at readable size (~2× glyph height, or closer to the viewer); (3) the rest rule centred under the rest square by geometric centre, not just by core. Any two of the three would justify 8.5.
- **For 9 (not on this architecture):** envelopment (something outside the frontal cone), an incident-specific backdrop (the room does not know an incident happened), true floor-plane perspective for the ribbon and cards (vanishing point, floor contact, contact shadow), and a parented playhead. None of these moved in Build 17, and none is a patch-level change. Loop 8's ceiling of 8 stands — now reached, not exceeded.

## Caveats

- The APK md5 was not re-verified by this judge (no APK copy in the evidence set); the score rests on the frames and clip.
- "146/146 tests pass" is the implementation note's claim; no judge executed the suite.
- Glide smoothness was checked at 1 fps sampling (positions/travel verified, frame-to-frame smoothness not assessed).
- The rest handle/rule split is method-dependent (§4); I report both readings rather than picking the favourable one.
