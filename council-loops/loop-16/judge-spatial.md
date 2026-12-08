# Loop 16 — SPATIAL judge — Build 24

**Judge:** fresh (no Loops 1–13 judged; Loops 14/15 re-scores cancelled, no prior Build 22/23 score).
**Verdict: SPATIAL 8.0 / 10.**
**Baseline:** Loop 13 scored 36.0/40 (Spatial 8.5, thrice-confirmed ceiling for the frontal-cone architecture).
**Finding:** Build 24 does **not** break through the 8.5 ceiling — it confirms it, and sits a half-point under it. The spec's headline spatial idea (three detached floating glass assemblies) is delivered 1-of-3: only the timeline bar is genuinely detached. The rail is an inset pill inside the window, not a floating ornament. The composition still reads, at first glance, as a flat panel with a timeline underneath — with real but partial depth cues (detached bar, bottom-right ring, staggered floating mirrors) fighting two stacked voids of dead space, a thumb that reads as a dot, and a locked-off camera that contributes zero parallax.

## Materials verified

- `b24-done.png` md5 `29b877f1…`, `b24-mid.png` md5 `4588a5d2…`, both 2160×2158 — md5s match the task.
- `b24-glide.mp4` md5 `2dfcaedf…`, 54.3 s, 2160×2158, 1348 frames — md5 matches.
- Implementation note and Olly's binding spec read; every claim below was re-measured from pixels (python3 + PIL + scipy), not taken from the note. Two note claims did **not** reproduce (thumb size, gap size — see §4).

## Measurements (done frame unless stated; frame 2160×2158)

| Element | Measured | Spec / reference | Verdict |
|---|---|---|---|
| Main window | x 256–1932 (1676 px), y 560–1596 (1036 px), aspect **1.618** | 1280×800dp, ~16:10 (1.60) | ✓ Lands |
| Window → pill-bar gap | slab bottom y 1596, bar top y 1632 → **36 px** of room/floor showing | ~20 px detachment | ✓ Detached (note claimed ~42 px; measured 36 px) |
| Pill bar | y 1632–1711 (~80 px tall), x 153–2046 (**1893 px**, 0.88 frame width) — wider than the window (1676 px) | spans window + left ornament | ✓ Strong: reads as a separate room-scale object |
| Hairline | y 1685–1690 (g≈207 band) | — | ✓ Clean, unbroken end to end |
| Ring (done) | coral bbox 218×218 px, centre (915, 1260) = frame fraction **(0.424, 0.584)**; 21.0% of window height | reference 257×259 px, centre (858, 760) = (0.419, 0.664), 22.7% of frame height | ✓ Bottom-right placement lands; sits 0.08 frame-heights higher than reference |
| Ring (mid) | centre (915, 1190) = (0.424, 0.551) | — | ⚠ Drifts **70 px vertically** between mid and done — spatial instability across states |
| Rail | pill x ~295–388 (~90 px wide), icons y ~850–1190; **inside** the slab (slab left edge x 256 → 39 px of slab to the rail's left); gap rail-right-edge → hero-card-left-edge ≈ **10 px** of slab | detached ornament left of window, ~20 px of OPEN SPACE (room) between | ✗ **Not detached.** Inset sidebar inside the window, not a floating assembly |
| Thumb (done, rest) | bright core x 2049–2072, y ~1682–1706 → diameter **~24 px = 1.1% of frame height**; upper half nearly invisible against the bar (g 138 vs bar 126) | reference 48×48 px = **4.2%** of frame height, solid white, visible above and below the line | ✗ Reads as a dot on the line, not a tactile handle. Note claimed 32–35 px — **not reproduced** |
| Thumb (mid) | x ~572–596, same ~24–25 px diameter | — | Same size; consistent, but consistently too small |
| Filter row | pills x 769–1434 = **665 px, 0.31 frame width**, centred; glyph height **9–12 px** | ribbon-wide row under the bar, spec order ✓ (order is correct) | ⚠ Clustered in the centre third, not ribbon-wide; glyphs fail the 1× standard (below) |
| Dead slab band | cards end ~1399, slab bottom 1596 → **~197 px** empty (19% of window height) | — | ✗ Note said ~180 px; measured 197 px |
| Hero interior void | title block ends ~y 950, ring top y 1151 → **~190 px** of flat empty card between them | — | ✗ Second stacked void, inside the hero card |
| Disc (sofa button, boot artefact) | bright/dark feature x 1079–1127, y 1640–1682, ~48 px wide; bottom **~1682**, hairline top ~1685 → clears by **~3 px** | clear boot | ⚠ Better than B22/B23 (−108 px) but still occludes the bar's upper half across ~48 px at centre; note claimed bottom 1677 / 8 px clearance — measured ~3 px |
| Verdict mirrors | #1 x 276–476 y 1821–1860; #2 x 1611–1850 y ~1859–1870; FIX VERIFIED x 921–1282 y 1935–1964; #3 x 1673–1796 y 1958–1987 — staggered y, no stems | float below with no stems | ✓ Genuine floor-plane layering; the best depth cue outside the bar |
| Clip parallax | slab bbox x 257–1932 and bar x 153–2046 **identical** in clip frames at 9/18/27/36/45 s; f_01 (0 s) is the empty room, UI fades in by 9 s | "glide" | ✗ **Locked-off camera, zero parallax.** The 54 s glide contributes nothing spatial; depth must come from the static composition alone |
| Slab translucency | room (curtain/wall texture) faintly visible through the slab; no true backdrop blur (SDK limit, acknowledged) | blur(40px) frosted glass | ⚠ Reads as a flat translucent sheet, not frosted depth |

## 1× legibility (Loop 12 standard: every timeline glyph must read at normal size WITHOUT zooming)

- **Clock pills PASS:** "03:12" (x 201–239, y 1706–1719, ~13 px glyphs) and "03:21:30" readable at 1× in the full frame.
- **Filter-row pills FAIL:** six labels at 9–12 px glyph height (0.42–0.56% of frame height) — decipherable only with prior knowledge of the words or with zoom. At 1× they are a row of grey smudges with checkmarks.
- **Verdict mirrors MIXED:** FIX VERIFIED (13 px, green, centred) passes; #1/#2/#3 two-line mirrors at ~10–13 px are borderline — readable at 1× only with effort, and they compete with wood-floor texture.

## What works spatially (why it holds 8.0, not less)

1. **The detached bar is real.** 36 px of room between window and bar, bar wider than the window (1893 vs 1676 px), hairline unbroken — the timeline reads as a separate object floating in the room, not as the window's footer. This is the single biggest genuine depth cue in the build.
2. **The ring breaks the grid.** 218 px, bottom-right of the hero card (centre 82% across, 77% down the card — actually more bottom-right than the reference's 71%/66%), circular against all rectangles, with the gradient arc as its own object. The strongest internal depth cue.
3. **The mirrors layer the floor.** Four labels at four different depths (y 1821 / 1859 / 1935 / 1958), no stems, no connecting lines — the floor plane gains real depth steps.
4. **The 16:10 window lands.** Aspect 1.618 measured; the window fills 78% of frame width with the room visible around all four sides. The frontal cone is well-framed.

## What keeps it under the 8.5 ceiling (why it does not break through)

1. **The rail is not detached — the spec's central spatial move is missing.** Spec §4: three detached floating assemblies, rail "to the left of the main window, detached by ~20px" with open space between. Built: a brighter pill *inside* the slab, 39 px of slab to its left, ~10 px of slab gutter to the hero card. No room shows through anywhere around it. The composition is therefore one window (with an inset sidebar) plus a timeline — the exact "flat panel with a timeline underneath" the spec was written to escape.
2. **The thumb is a dot, not a handle.** 24 px measured (note's 32–35 px does not reproduce), 1.1% of frame height vs the reference's 4.2%; its upper half is ~12 grey levels above the bar background and effectively invisible. The timeline's only graspable 3D object has no tactile presence.
3. **Two stacked voids flatten the window.** ~197 px dead slab below the cards + ~190 px empty inside the hero card. The reference panel is filled edge-to-edge; Build 24's window is a billboard whose bottom fifth is blank. Dead space reads as flatness, not depth.
4. **The filter row is a centred footnote, not a ribbon.** 665 px clustered in the centre third vs the bar's 1893 px span. It fails to tie the filter row to the timeline's full extent, and its 9–12 px glyphs fail 1× legibility.
5. **No parallax, no blur.** Locked-off camera across 54 s (identical slab/bar bboxes in all sampled clip frames) and no true backdrop blur (SDK limit) mean the only depth cues are static overlap and translucency — and the translucency is faint.
6. **Boot artefact still on the bar.** The sofa disc occludes the bar's upper half at centre (x 1079–1127), bottom ~3 px above the hairline. Better than B22/B23, but this boot is still not clean for the demo, and the disc sits exactly where the eye follows the timeline.

## What would move it toward 9.5

1. **Detach the rail for real** — move it outside the slab to the left with ~20 px of actual room showing through the gap (separate attachment/window). This one change converts "one panel + timeline" into three floating assemblies and is the highest-leverage spatial fix in the spec.
2. **Thumb ≥45 px diameter** (≥2.1% of frame height; reference is 4.2%) with a bright rim visible above *and* below the line, so it reads as a graspable handle at 1×.
3. **Kill the dead space** — either shrink the window to the content (cards end ~1399 → window bottom ~1440) or enlarge/reflow the cards to fill the 16:10 window. Removing the 197 px dead band and the 190 px hero void removes the flat-billboard read.
4. **Filter row ribbon-wide** — spread the six pills across the bar's full 1893 px span (or at least the window's 1676 px) and raise glyphs to ≥14 px so the row passes the 1× standard.
5. **Clear boot + camera move** — record on a boot with no disc on the bar, and add a slow lateral camera move to the clip so parallax separates window, bar, and room. The static frontal cone caps the score on its own.
6. **Pin the ring** — centre y to ~0.64–0.66 frame fraction (reference 0.664) and stop the 70 px mid→done vertical drift.

## Corrections to the implementation note (pixel-checked)

- Thumb is **~24 px**, not 32–35 px (both mid x≈584 and done x≈2057).
- Window→bar gap is **36 px**, not ~42 px (slab bottom 1596, bar top 1632).
- Dead slab band is **~197 px**, not ~180 px (cards end ~1399).
- Disc bottom is **~1682**, clearing the hairline by **~3 px**, not 1677 / 8 px.
- All other note claims checked (ring 218 px at (0.424, 0.584); filter row 665 px / 0.31 frame; window aspect 1.618; bar 1893 px wide; line y 1685–1690) reproduced.

## Score

**SPATIAL: 8.0 / 10.** Fresh judgement: a competent, genuinely layered frontal composition whose detached bar, bottom-right ring, and staggered floating mirrors earn its score — but the rail was never detached, the thumb is a dot, the filter row is a clustered footnote that fails 1×, two voids flatten the window, and the locked-off clip adds no parallax. It confirms the 8.5 ceiling rather than breaking through it.
