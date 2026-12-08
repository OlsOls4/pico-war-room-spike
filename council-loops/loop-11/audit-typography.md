# Loop 11 — Typography / Legibility Audit (Build 19)

- **Lens:** typography and legibility measurement only. Fresh judge, no Loop 1–10 panel member.
- **Build judged:** 19 (APK md5 `295794a7d2c01a4c80f9b4c54bdf6012`, 151/151 tests claimed), frames `b19-mid.png` / `b19-done.png` (2160×2158), compared against `b18-mid.png` / `b18-done.png`.
- **Method:** numpy/PIL pixel sampling only — no eyeballed sizes. Chip/card bboxes from connected components of light pixels; glyph height from connected components of text pixels (colour-distance from the chip background median, threshold >40, core pixels >80 for contrast); contrast = WCAG ratio of median text colour vs median local background. Every element measured in both frames; native scale + 2× crops inspected (`/tmp/b19-*-band2x.png`, `pill4x`, `ltick/rtick` crops).
- **Headline:** the timeline's text is systematically too small AND too pale. Every timeline glyph is 5–8 px tall and every node-label/tick contrast is 1.3–2.1:1 — below even the 3:1 large-text floor, let alone 4.5:1. At native scale the six node labels and both ticks are effectively unreadable; at 2× they decode, but only because zooming doubles the glyphs, not because the rendering is good. The pill time is the one element with good contrast (7.9–9.2:1) — it fails on size alone (6 px). Build 19 changed nothing typographic vs Build 18: every number below is byte-identical between B18 and B19 (chips, ticks, mirrors all match to the pixel).

## Measured inventory (Build 19, both frames unless noted)

### Six node labels hanging below the line

| Label | Chip (w×h px) | Position | Glyph height | Core contrast | Verdict |
|---|---|---|---|---|---|
| pay-gw | 47×17 | x522–569, y1745–1762 | 6–7 px (median 7) | 2.15:1 red-on-paper (mid); 1.31:1 green (done) | pale, tiny |
| checkout | 56×17 | x517–573, y1812–1829 (staggered one row down) | 6–8 px (median 6) | 1.29:1 amber (mid); 1.26:1 green (done) | worst contrast of the six in mid |
| inventory | 57×17 | x921–978, y1745–1762 | 5–7 px (median 5) | 1.51:1 green-on-paper | smallest median glyph |
| auth | 33×14 | x1760–1793, y1740–1754 | 5–7 px (median 6) | 1.49:1 green-on-paper | right trio: 14 px chips, not 17 |
| db | 24×14 | x1877–1901, y1740–1754 | 5–8 px (median 5) | 1.50:1 green-on-paper | narrowest chip; text merges into 2 components |
| shipping | 51×14 | x1977–2028, y1740–1754 | 6–7 px (median 7) | 1.45:1 green-on-paper | — |

Notes: the right trio (auth/db/shipping) renders smaller than the left trio — 14 px chips vs 17 px — a perspective/depth effect, not a font choice; it cannot be fixed by a single global font-size bump. Text colour is a pale tint on near-white paper (bg ≈ RGB 211–225, text core ≈ RGB 123–225 tinted) — the tint, not the size, is the primary defect: even at 2× the labels read as washed-out. At native scale none of the six is reliably readable; at 2× all six decode but remain pale. State colour changes the contrast: pay-gw is red in mid (2.15:1, best of the six) and green in done (1.31:1).

### Clock pill time text

- Mid pill "03:14:15": pill paper x582–633, body below the line y1692–1703 (~12 px tall); glyphs **6 px** tall (x577–617, y1691–1697), dark text on paper, contrast **7.86:1**. Done pill "03:21:30" (x2036–2085): glyphs **5–6 px**, contrast **9.21:1**.
- Verdict: best contrast in the audit, worst size-for-contrast ratio — the one element where a pure size fix works. At native scale the time is a 6 px smudge that only resolves because it is near-black on white; at 2× it is cleanly legible.

### CONFIRMING chip (mid only)

- Chip 73×17 px (x631–704, y1686–1703), tethered to the pill. White glyphs on red, **8 px** tall (y1690–1698) — the largest timeline glyphs. Contrast **3.53:1** (text RGB 240/217/215 vs chip red 200/72/45).
- Verdict: best-sized timeline text, but below WCAG AA 4.5:1; legible at native scale, marginal at a glance. Absent in done (no chip), as expected.

### Ticks

| Tick | Position | Glyph height | Contrast | Verdict |
|---|---|---|---|---|
| 03:12 (left) | x206–235, y1721–1728 | 7 px | **2.05:1** (text RGB 55/47/43 on mid-brown wood 113/91/73) | dark-on-mid-brown; readable at 2×, faint at native |
| 03:21:30 (right) | x1980–2045, y1721–1728 | 7 px | **1.51:1** (text RGB 33/33/34 on dark wood 72/60/49) | **worst contrast in the audit**; black on dark-brown wood, effectively invisible at native scale, still faint at 2× |

Notes: ticks sit directly on the wood floor with no chip, no halo, no backing — their legibility is entirely at the mercy of whatever floorboard is underneath. The right tick lands on darker wood than the left, which is why it is worse despite identical glyph size. Both identical in B18 and B19.

### FAULT label below the line

- 30×8 px total (x1143–1172, y1751–1758), 5 letters, glyphs **7–8 px** tall, 112 strict-red px in both frames (matches Loop 10 exactly). Red text RGB 173/62/38 on very dark wood, contrast **~2.5–3.0:1** (background sample-dependent).
- Verdict: legible at 2×, a red smear at native scale; too small for a label that names the fault span — the one word a judge most needs to read.

### Closing mirrors (C1/C2/C3 cards at the bottom of the room)

Done frame (the closing state — the numbers that matter for the final impression):

| Card | Size (w×h) | Title glyphs | % glyphs | Verdict |
|---|---|---|---|---|
| #1 Payment gateway timeout | 149×41 (x304–453, y1820–1861) | 8 px | 10 px | smallest acceptable; title thin |
| #2 Database connection pool exhausted | 182×37 (x1638–1820, y1856–1893) | **6 px** | 8 px | smallest card text in the audit |
| #3 Bad deploy v2.14.3 | 104×37 (x1677–1781, y1955–1992) | **6 px** | 8 px | title barely decodes at native |
| FIX VERIFIED — CHECKOUT RECOVERING 03:21 | 378×52 (x915–1293, y1864–1916) | headline **12 px** (green, 2.41:1), subline "200 lines → 1 decision" 8 px | — | the only closing text that reads at native scale |

Mid frame (big floor cards, y1955–2018 — a different, larger render than the done mirrors):

| Card | Size (w×h) | Title glyphs | % glyphs | Tally glyphs |
|---|---|---|---|---|
| #2 Database connection pool exhausted | 802×63 (x117–919, y1955–2018) | 10 px | 11 px | 8 px |
| #3 Bad deploy v2.14.3 | 802×56 (x1291–2093, y1958–2014) | 8 px | 9 px | 8 px (faint; band method) |

Notes: the mid big cards are already the most legible closing text — do not grow them further; they sit at the very bottom of the frame and #2's title starts ~4–8 px from the card's left edge (Loop 10's tight-"#" nit, still present). The done #2/#3 are the problem: same content at 6 px titles because the cards shrink to 37 px tall. Loop 10's "~37–42 px tall, glyphs ~9–10 px" is confirmed for card height but slightly generous on glyphs — I measure title 6–8 px, % 8–10 px (the 9–10 px figure matches the % line, not the title). The tally pill (121×26, x1041–1162, y1893–1919) reads ~8–9 px in mid and falls below the detection threshold in done (contrast <~1.5:1) — effectively invisible in the closing frame.

### Comparison vs Loop 10

- Closing cards: confirmed ~37–42 px tall (done #1 41, #2 37, #3 37); glyphs 6–10 px, not 9–10 px across the board — the title lines are 6–8 px.
- FAULT: confirmed 112 red px in done, 7–8 px glyphs, both frames.
- Word-count / strip / disc: out of lens, not re-measured.
- B18 → B19: zero typographic change. Every chip bbox, tick, and mirror bbox is pixel-identical between builds. The wash fix did not touch type.

## 2× verdicts (crop-and-zoom)

- Node labels at 2× (10–16 px effective): all six decode, but remain pale — zooming fixes size, not the 1.3–2.2:1 tint contrast.
- Ticks at 2× (14 px effective): 03:12 reads; 03:21:30 still faint on its dark board.
- Pill time at 2× (12 px effective): cleanly legible — the only element fully fixed by zooming.
- CONFIRMING at 2× (16 px effective): cleanly legible.
- FAULT at 2× (14–16 px effective): legible.
- Done #2/#3 titles at 2× (12 px effective): decode, but thin; #1 and FIX VERIFIED are comfortable.

## Numeric targets for the Build 20 fix

| # | Target | One-line justification |
|---|---|---|
| T1 | Node labels ≥ **12 px glyph height** (chips ≥ 30 px tall) | 5–7 px glyphs are below the ~9–10 px floor where letterforms survive at native scale; below that, strokes are 1 px and anti-aliasing eats them. |
| T2 | Node-label text contrast ≥ **4.5:1** (full-strength state colour, or near-black text with a coloured tick) | 1.3–2.2:1 fails even the 3:1 large-text floor; doubling the size alone leaves pale-on-white text pale. |
| T3 | Ticks ≥ **12 px glyphs** AND contrast ≥ **3:1** (put both on light chips, or lighten the floor beneath them) | The right tick at 1.51:1 is invisible at native scale on dark wood; size without backing still leaves black-on-dark-brown. |
| T4 | Pill time text ≥ **10 px glyphs** (pill body ≥ 20 px tall below the line) | Contrast is already 7.9–9.2:1, so this is a pure size fix — the cheapest certain win in the audit. |
| T5 | CONFIRMING ≥ **10 px glyphs**, contrast ≥ **4.5:1** (darker red chip and/or brighter white) | It is already the largest timeline text at 8 px; 3.53:1 is the only thing stopping it being the legibility benchmark. |
| T6 | FAULT ≥ **12 px glyphs**, contrast ≥ **4.5:1** (brighter red, or a dark backing chip) | The word naming the fault span must read at a glance at native scale; at 7–8 px / ~3:1 it is a red smear. |
| T7 | Closing cards (done) ≥ **60 px tall**, title glyphs ≥ **12 px**, % glyphs ≥ **14 px** | Done #2/#3 titles at 6 px are the smallest card text in the audit; the mid big cards already prove 10–11 px works. |
| T8 | Tally line ≥ **10 px glyphs**, contrast ≥ **3:1** | It falls below detection threshold in the done frame — the evidence line is currently unreadable exactly when the investigation concludes. |

## Ranked fix list (highest legibility gain first)

1. **Recolour the six node labels (T2) — no layout change.** Darken the state tints to full-strength colour (or near-black text + coloured status dot). This is the biggest gain per unit of work: it lifts the worst contrast in the timeline (1.3:1) toward 4.5:1 without moving a single element.
2. **Back the two ticks (T3).** Put 03:12 and 03:21:30 on small light chips like the node labels (or a soft halo). Fixes the audit's worst single contrast (1.51:1) in one move; the glyphs are already 7 px and read once backed.
3. **Enlarge the node labels 2× (T1).** Chips 14–17 px → ~30 px tall, glyphs 5–7 px → 12 px. Do this after the recolour, or the bigger glyphs stay pale.
4. **Enlarge the done closing #2/#3 cards 2× (T7).** 37 px → ~60 px tall, titles 6 px → 12 px. The mid big cards show the target already works; the done state is where the closing impression lands.
5. **Enlarge the pill time text (T4).** 6 px → 10 px, pill body 12 px → 20 px tall. Contrast is already excellent; this is pure size.
6. **Enlarge + brighten FAULT (T6).** 7–8 px → 12 px with a brighter red or dark backing; it names the fault span and currently cannot be read at a glance.
7. **CONFIRMING contrast + size (T5).** Darken the chip red, 8 px → 10 px glyphs. Smallest gain because it is already the best timeline text — do it last among the timeline elements.
8. **Tally line (T8).** 8–9 px → 10 px with real contrast in the done frame; currently invisible at the moment the verdict lands.

## What cannot be fixed by size alone (honest limits)

- **Contrast is the binding constraint on the node labels and ticks, not size.** A 12 px glyph at 1.3:1 (pale green on white) is still a pale glyph — bigger, but no more readable at a glance. Any fix that only scales the font will under-deliver; the tint-on-paper palette has to change (darker text, or text + coloured marker instead of coloured text).
- **Font weight matters as much as size at these scales.** Current glyph strokes are 1–2 px; at 5–7 px, anti-aliasing dissolves thin strokes. A semibold/bold weight at 10–12 px will read better than a regular weight at 14 px.
- **Perspective foreshortening splits the node labels in two classes.** The right trio renders at 14 px chips vs 17 px on the left; a single global size bump leaves auth/db/shipping ~20% smaller. They need a per-depth compensation (or a size floor in screen space), not one font size.
- **The ticks' background is uncontrolled.** Their contrast depends on which floorboard they happen to sit over (left 2.05:1, right 1.51:1 on darker wood). No font change fixes that — only a backing chip, halo, or moving them onto the line's own light band.
- **Enlarging chips risks overlap.** pay-gw and checkout are already staggered (checkout one row down, joined by a vertical line); inventory/auth/db/shipping sit ~64 px apart in x with harness uncertainty of the same order. Doubling chip sizes needs the stagger and spacing re-checked live, not just scaled.
- **The mid big closing cards are already legible — do not grow them.** Further growth at the bottom of the frame risks clipping against the frame edge and the carpet; the fix belongs to the done-state small cards, not the mid ones.
- **Legibility is not the same as hierarchy.** Even at target sizes, six equal-weight labels + two ticks + pill + chip + FAULT + three cards compete on one 70 px band of screen. Size fixes reading; only spacing/weight can fix which element the eye lands on first.

## Caveats

- Glyph heights are connected-component heights of detected text pixels; merged letters (e.g. "db", "pay-gw") understate individual glyph height by ~1 px, and card-band rows include card rules/edge bars (the 17–19 px components in the mid-card bands are the left edge bars, not glyphs) — title/% figures above exclude those.
- Contrast figures use median detected-text colour vs median local background; anti-aliased edge pixels pull the median toward the background, so core-stroke contrast is slightly better than quoted and edge contrast slightly worse. The ranking (ticks worst, pill best) is robust to that.
- The done tally pill fell below the distance->40 detection threshold; its "invisible" verdict is a measured non-detection, not an eyeball claim.
- 147 @Test annotations claimed for Build 19 (per the implementation note); the pass is unverified as a run, as in every loop.
