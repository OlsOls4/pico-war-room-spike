# Loop 11 — Legibility audit, SPATIAL LAYOUT lens (Build 19)

- **Build judged:** 19 (APK md5 `295794a7d2c01a4c80f9b4c54bdf6012`, 13,169,590 bytes, 151/151 tests claimed)
- **Frames judged:** `~/workspace/pico-mac/b19-mid.png` + `b19-done.png` (2160×2158), compared against `b18-mid.png` / `b18-done.png`
- **Lens:** spatial layout and growth budget ONLY. No score given (audit, not re-score); Loop 10 carried: 35.0/40, Spatial 8.5.
- **Method:** numpy pixel sampling throughout — exact bboxes from thresholded masks + connected components (scipy `ndimage.label`), per-row R−G wash profiles, per-row run-length scans. Nothing eyeballed except the two below-line crops used to confirm which blob is which label. Every anchor below was measured in BOTH B19 frames and cross-checked against B18.

## 0. Measured anchors (the fixed geometry everything hangs off)

Frame 2160×2158. All four frames agree on every anchor — **B18 → B19 changed nothing except the wash** (see §6).

| Anchor | Measured bbox / extent |
|---|---|
| Line (white hairline) | core y1685–1690 (6 px full-bright, mean 207), feather y1683–1691 (9 px total). Left end x149–153. Right end x2051–2052 (mid) / x2085–2087 (done, pill at rest). |
| Wash (seamless, B19) | visible y1662–1711 (50 px tall). R−G 0.2 at y1661 → 3.5 (y1663) → peak 59–65 (y1676–1678, y1697–1699) → 0.3 at y1712. Dip at the line (y1684–1691, line occludes). Horizontal span x581–1725 (main fault span). |
| Disc (sofa button) | tight bbox **x1078–1128, y1588–1637 (51×50 px)**. Bottom edge **y1637**. Identical in all four frames. |
| Control panel | bottom edge ≈ **y1510–1520** (soft shadow; last >1000-px-wide paper run y1519 in both frames; column x=1000: paper [236,236,234] to y1498, shadow gradient y1501–1516, cushion [228,225,218] from y1519). Left edge x~273, right edge x~1907. |
| Table front edge | ≈ **y2017–2020** (x=600: mean 226 at y2000 → 13 at y2020). Below it, dark rug y~2020–2158 (~138 px), empty in both frames. |
| Pill (playhead) | mid **x572–623, y1685–1702 (52×18)**; done **x2035–2087, y1685–1702 (53×18)**. Clock digits 7 px tall (dark px y1690–1696). CONFIRMING chip (mid): strict-red x631–703, y1686–1702; whole assembly x572–~713. |
| FAULT | **x1144–1171, y1751–1757 (28×7)**, 62 strict-red px. Identical both frames and B18. |
| Ticks | "03:12" **x206–234, y1721–1727 (29×7)**. "03:21:30" same row y1721–1727, x≈1925–1995 (visual + partial isolation; exact x confounded by the dark rug edge sweeping through that zone — see §6). |
| Node chips (below line) | pay-gw x522–568, y1745–1761 (47×17); checkout x518–572, y1812–1827 (55×16), joined to pay-gw by a near-black leader line x~545, y1761–1812 (51 px); inventory x921–977, y1745–1761 (57×17); auth x1760–1791, y1740–1753 (32×14); db x1878–1900, y1740–1753 (23×14); shipping x1977–2026, y1740–1753 (50×14). Chip text 5–7 px. |
| Counts pill (mid) | x1042–1160, y1894–1917 (119×24). |
| FIX VERIFIED pill (done) | x915–1291, y1865–1914 (377×50). |
| Closing mirrors (mid) | #2 x118–917, y1954–2016 (800×62); #3 x1292–2091, y1959–2012 (800×54). |
| Closing mirrors (done) | #1 x305–452, y1821–1859 (148×39); #2 x1639–1818, y1857–1891 (180×35); #3 x1678–1779, y1955–1990 (102×36). |

**The one number that governs this whole audit:** every timeline text element is in a **7 px class** — pill clock 7 px, FAULT 7 px, both ticks 7 px, chip labels 5–7 px. Only the closing-mirror glyphs (9–10 px, Loop 10) are bigger. The timeline is legible in structure and illegible in glyph size, uniformly.

**The vertical stack, in order:** panel bottom ~1515 → cushion (empty except the disc) → disc bottom 1637 → **26 px** → wash top 1663 → line 1685–1690 → wash bottom 1711 → **29 px** → chip row 1740 → FAULT 1751–1757 / ticks 1721–1727 → checkout 1812–1827 → #1/#2 mirrors (done) 1821–1891 / counts pill 1894–1917 / FIX pill 1865–1914 → #3 mirror (done) 1955–1990 / mid mirrors 1954–2016 → table edge ~2017 → rug to 2158.

## 1. Growth budget per element

"Max growth" is the largest symmetric growth that keeps ≥8–10 px clearance to the named collision, unless stated otherwise. Directions are in frame px.

### Node chips (pay-gw / checkout / inventory / auth / db / shipping)

- **Up: +29 px** (chip tops y1740–1745 → wash bottom y1711). The wash is the ceiling for all six.
- **Down:** pay-gw +51 px (to checkout top y1812 — the leader zone); checkout +67 px (to counts-pill top y1894, mid) ; inventory +104 px (to FIX-pill top y1865, done; ~250 px to the mirror row in mid); auth +104 px (to done #2-mirror top y1857); db / shipping +~260 px (to table edge y2017 — nothing below them in either frame).
- **Sideways:** pay-gw / inventory: hundreds of px (nearest in-row neighbours 353 px and 783 px away). auth ±43 px (gap to db 87 px); db ±38 px (gap to shipping 77 px); shipping +38 px left, +134 px right (to frame edge x2160).
- **Binding collision:** the wash above (29 px) and, for pay-gw, the checkout stagger below (51 px). Nothing else is close.

### Pill (playhead) + tethered chip

- **Up: +40 px** before the pill top (now y1685) reaches the disc bottom (y1637) with 8 px clearance — **but only at the disc's x (1078–1128), which the pill passes during every scrub**. Elsewhere upward is cushion to the panel (~175 px). The wash top (y1663, 22 px above the pill top) is NOT a collision: the pill already occludes the wash by design.
- **Down: +38 px** (pill bottom y1702 → chip-row tops y1740; at rest the nearest is shipping, x1977–2026, top y1740).
- **Left:** at mid position +423 px to the line end (x149); at rest, free leftward along the rail to x149. No element sits at line height to the left of the pill at any point of its travel.
- **Right: +0 px at rest** — done pill right edge x2087 IS the line end (x2085–2087). +73 px to the frame edge (x2160) only if overhanging the rail end is tolerated. It is not: the rail end is the design's hard stop.
- **Binding collision:** the disc during scrub (up), the chip row (down), the rail end at rest (right).

### FAULT

- **Up: +40 px** (y1751 → wash bottom y1711).
- **Down: +108 px** (done, to FIX-pill top y1865; +137 px in mid, to counts-pill top y1894). x-overlap confirmed for both (FAULT x1144–1171 ⊂ FIX x915–1291 and counts x1042–1160).
- **Sideways: ±80 px** conservatively (inventory ends x977, 167 px left; auth starts x1760, 589 px right).
- **Binding collision:** none within 40 px in any direction. FAULT is the most growth-rich element on the timeline.

### Ticks ("03:12" / "03:21:30")

- **Up: +30 px** to the line bottom (y1691). The wash bottom (y1711, 10 px above the tick tops) does NOT bind: the ticks sit at x206–234 and x~1925–1995, outside the wash span (x581–1725).
- **Down: +227 px** (to mid-mirror tops y1954/1959; x-overlap confirmed: left tick x206–234 ⊂ #2 x118–917; right tick x~1925–1995 ⊂ #3 x1292–2091).
- **Sideways:** free for tens of px in-row (nothing else lives on the y1721–1727 row).
- **Binding collision:** the line above (30 px); nothing below for 227 px.

### Closing mirrors

- **Done #1 (148×39):** up +100 px (to the chip row — no x-overlap with checkout/pay-gw, so in practice free to the line, ~130 px); down +158 px (to table edge y2017; below it is empty wood — the FIX pill x915–1291 does not overlap #1's x305–452); sideways +1187 px to #2 on the same row. The emptiest card on the screen.
- **Done #2 (180×35):** up +104 px (to auth/db chip bottoms y1753, x-overlap confirmed); down +64 px (to #3 top y1955, x-overlap confirmed).
- **Done #3 (102×36):** up +64 px (to #2 bottom y1891); down +27 px (to table edge y2017). **#3-down is the tightest mirror budget on the board.**
- **Mid #2 (800×62) / #3 (800×54):** down +0–1 px — their bottoms (y2016/2012) already sit on the table front edge (y~2017). They can only grow **up** (+127 px to the checkout row for #2; +198 px to the inventory row for #3, x-overlaps checked) or **sideways** (#2: +118 px left to frame, +375 px right to #3; #3: +375 px left, +69 px right to frame).
- **Binding collision:** the table edge below (mid mirrors, done #3), the neighbouring mirror above/below (done #2/#3).

### Counts pill (mid) / FIX VERIFIED pill (done)

- **Counts pill (119×24):** up +137 px (to FAULT bottom y1757, x-overlap confirmed); down +100 px (to table edge — no x-overlap with either mid mirror); sideways hundreds of px. Free in every direction.
- **FIX pill (377×50):** up +104 px (to inventory-chip bottom y1761 / FAULT bottom y1757, x-overlap confirmed); down +103 px (to table edge; no x-overlap with #2/#3); sideways +~500 px left, +~350 px right to #2. Already the biggest below-line element; needs no growth, has room for all of it.

### Wash

- **Up: +26 px** to the disc (at the disc's x only); elsewhere to the panel (~145 px). **Down: +29 px** to the chip row. **Sideways:** left +432 px (to line end x149), right +326–362 px (to line end). Growing the wash taller/wider is not a legibility fix — it is a glow, and its span encodes the fault span, so sideways growth would change meaning. Not recommended on any axis.

## 2. Node dots vs glass pills — RECOMMEND GLASS PILLS

First, a correction to the brief's framing: there are **no separate dots on the line**. The nodes ARE the below-line chips — 14–17 px tall pills carrying a ✓/✗ glyph and a 5–7 px label (pay-gw, checkout staggered a row down on a 51 px leader, inventory, auth, db, shipping). The "tiny dots" complaint is really "tiny pills with microtext". That is good news: the conversion is a resize, not a re-architecture.

**The budget proves it fits.** A proper glass pill at **~28 px tall with 10–12 px text**, centred on each chip's current centre, needs +6–8 px up and +6–8 px down per chip. Budgets: up +29 px everywhere; down +38 px at the tightest (shipping/auth row) to +104 px. Even a 34 px tall pill fits (up +29, down +38). Sideways, a 10–12 px "shipping" label needs a ~90–100 px pill vs the current 50 px — +20–25 px per side: inside the ±38–43 px gaps at the tight right-hand cluster (auth/db/shipping), and nowhere near a limit on the left (pay-gw/inventory gaps are 353–783 px).

**Two conditions:**
1. **Keep the checkout stagger and its leader.** pay-gw grown to 28 px (y1739–1767) and checkout grown to 28 px (y1806–1834) leaves the leader at ~39 px (from 51 px) — still readable as a connection. If checkout is centred instead of staggered, it collides with nothing either, but the stagger is the only thing distinguishing the causal chain's second step; keep it.
2. **Grow the pill, not just the text.** 12 px text in a 17 px pill clips; the 28 px height is the point. The chips' current 14–17 px height is the constraint, not the text size alone.

## 3. Moving the timeline — RECOMMEND NO

Both directions are blocked within ~15–25 px, and neither buys anything, because nothing below the line needs the line to move toward it — the chips, FAULT, ticks and mirrors all have 2× growth room in place.

**Move UP — blocked by the disc, max ~16 px with sane clearance.**
- Wash top y1663 → disc bottom y1637 = **26 px** gap (measured in both frames, identical B18→B19). An up-move of N px leaves 26−N px. 16 px up keeps 10 px clearance; 25 px up keeps 1 px (not viable).
- Panel clearance is NOT the constraint: panel bottom ~1515 → line centre 1687 is 172 px; after a 16 px move it is still ~156 px.
- What it buys: 16 px more room below the line (wash→chip gap 29→45 px). Nothing needs it — the tightest below-line growth (glass pills, +8 px down) already fits in 29 px. And it costs disc clearance the pill needs during scrub (pill-top→disc gap 48→32 px) and moves the rail toward the one unmovable object in the room.
- Verdict: no. The disc is a 26 px hard ceiling and the gain is nil.

**Move DOWN — blocked by the chips and the right tick, max ~15 px.**
- Wash bottom y1711 → chip-row tops y1740 = **29 px** gap. A down-move of N px leaves 29−N px. ~19 px down keeps 10 px to the chips.
- The tighter limit is the pill vs the right tick: pill bottom y1702 → tick row y1721–1727 = 19 px, and the pill **passes the right tick's x (~1925–1995) during every scrub** (its travel is x~545–2060). A down-move over ~15 px puts the pill bottom into the tick row mid-scrub. (The left tick never meets the pill: travel starts at x~545.)
- What it buys: nothing — moving the rail down *shrinks* the below-line growth room (wash→chip gap 29→14 px at a 15 px move) while the elements that need room are below the line, not on it.
- Verdict: no. The current position is the balanced point: 26 px to the disc above, 29 px to the chips below. Leave it.

**Corollary:** no timeline move is available that changes the Spatial ceiling either (Loop 10: 9 needs a vanishing point / floor contact / non-billboard cards). The rail is where it is; the legibility work is all in-place resizing.

## 4. Ranked fix list (legibility gain per spatial cost, highest first)

1. **FAULT 7 px → 14 px tall, ~28 px → ~60 px wide.** Cost: ~0. Budgets +40 up / +108 down / ±80 side — the largest free space of any timeline element, and FAULT is the smallest text on the rail (7 px) naming the incident's key fact. Double it; nothing moves.
2. **Node chips → glass pills, ~28 px tall, text 10–12 px** (from 14–17 px / 5–7 px), centred on current centres, keeping the checkout stagger + leader (shortens 51→~39 px). Cost: +6–8 px vertically per chip, inside every budget (up +29, down +38 worst case, side ±38 worst case). This is the fix for the "tiny dots" complaint and the biggest single legibility win: six labels go from microtext to readable in one resize.
3. **Pill 52×18 → ~72×28 px, clock text 7 px → 11 px.** Cost: +5 px up (disc clearance during scrub 48→43 px — still safe), +5 px down (chip gap 38→33 px); width grows leftward only, right edge pinned at the rail end (x2087 at rest). The clock is the playhead's whole job and its digits are 7 px.
4. **Ticks 7 px → 12 px** ("03:12", "03:21:30"). Cost: +2–3 px vertically; budgets +30 up / +227 down. Cheap, low gain (axis furniture, not content) — do it only with #2/#3, same pass.
5. **Done closing mirrors 35–39 px → ~60 px tall, glyphs 9–10 px → 12 px.** Cost: +11 px up / +11 px down each; tightest is #3-down (+27 px to the table edge) — fits. Mid mirrors: grow **up only** (bottoms already on the table edge, +0 px down); they have +127/+198 px upward.
6. **Counts pill / FIX VERIFIED pill: leave as-is.** Both already the most legible below-line elements and both have 100+ px budgets in every direction. Any growth here is spend with no legibility return.
7. **Do NOT move the timeline** (up: disc-blocked at 26 px; down: chip-blocked at 29 px, pill-vs-right-tick at ~15 px). **Do NOT grow the wash** (glow, not text; its span encodes the fault span).

## 5. What this audit does NOT claim

- No Spatial score change is implied. These are in-place legibility resizes; Loop 10's Spatial 8.5 and its 9-path (vanishing point / floor contact / non-billboard cards) are untouched by every fix above.
- The done mirrors' small size (102–180 px wide vs mid's 800 px) is a content decision (dimmed 2-line mirrors), not a spatial constraint — #1 has 1187 px of empty row space to #2. If the done mirrors stay small, that is a choice, not a budget.
- The 138 px of empty rug below the table edge (y~2020–2158) is real, unused space — but it is off the table. Growing the mid mirrors down onto it would keep them legible (white on dark rug) at the cost of the "cards sit on the table" spatial logic. Not recommended; noted because it is the only large empty region in the frame.

## 6. Method, thresholds, caveats

- Line: bright rows = mean 207 at y1685–1690; run-length on R,G,B>200 at y1687.
- Wash: per-row mean R−G over x600–1700; top = first row >3 (y1663), bottom = last row >3 (y1711); peak 59–65. The brief's band y1659–1730 includes the feather margins; the visible wash is y1662–1711.
- Disc: grey = all channels 125–165, max−min <15; tight bbox x1078–1128, y1588–1637. **Count caveat:** my strict threshold gives 1859 px inside that bbox vs the note's 1536/2860 — the count is threshold-dependent (the note's grey definition is looser). The bbox and the bottom edge (y1637) are identical under both definitions and identical B18→B19, so the clearance numbers stand.
- Panel bottom: soft shadow edge, reported as y1510–1520 (±10 px). The gap to the wash (145 px) is large enough that ±10 px changes nothing.
- Chips / mirrors / pills: connected components on mean>195 (light pills/cards on dark wood) + per-row runs; text heights from strict-red (FAULT) and dark-px (pill clock) masks.
- Right tick x: the dark rug edge sweeps through x1900–2010 at y1715–1794, so the "03:21:30" x-extent (≈1925–1995) is visual + partial isolation, not a clean mask. Its row (y1721–1727, 7 px) is exact — it matches the left tick's row and height.
- B18→B19: disc bbox, FAULT bbox + count (62 px), and line ends (mid x150–2051, done x150–2085) are **pixel-identical** between builds. The only measured change is the wash (seamless gradient, same span/placement). The implementation note's placements (WASH_CENTRE_Y 0.707; wash top ~25 px below disc bottom; band y1659–1730) are confirmed: wash top y1663 vs disc bottom y1637 = 26 px.
