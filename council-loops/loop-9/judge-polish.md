# Loop 9 — Polish & Presentation Judge Report

**Judge:** Polish (fresh judge; judged no earlier loop)
**Build:** 17 — APK md5 `3015d90f8a7a06e03ef310c2535f3775` (verified by me from the loop-8 APK copy), 13,157,560 bytes, 146/146 tests (claimed, not executed by me)
**Frames judged (read directly, all 2160×2158):** `b17-mid.png` (agent at 03:14:14) and `b17-done.png` (FIX VERIFIED 03:21), compared against `b16-mid.png` / `b16-done.png`
**Method:** visual inspection of both frames plus zoomed crops (up to 6×) and pixel sampling (PIL/numpy, scipy connected components) for every geometric claim. No parent-brief or implementation-note pixel claim taken on trust. The glide clip `b17-glide.mp4` exists (44.55 s, 21,004,727 bytes — matches the note); motion smoothness was not judged from stills.

## Score

| Criterion | Loop 8 | **Loop 9 (Build 17, Polish binding)** |
|---|---|---|
| Innovation & Creativity (carried) | 8.5 | **8.5** |
| Spatial Experience Design (carried) | 7.5 | **7.5** |
| Technical Implementation (carried) | 8.5 | **8.5** |
| **Polish & Presentation (binding)** | 8 | **8.5** |
| **Total /40** | **32.5** | **33.0** |

**Polish 8.5/10 — up half a point from Loop 8. 9/10 is NOT met.**

The two headline items Loop 8 set actually landed: the disc is off the ribbon face (0 grey px inside the band, both frames) and the #2/#3 mid cards are clean (4th line gone, all three lines fully legible). That is real, visible progress on the exact gates. What keeps it at 8.5 instead of 9: the playhead is still not parented — and its vertical gaps actually *grew* in this build; all six node-chip second lines are still sliced; and the done frame has a new wart, the #2/#3 closing bar squeezed to ~5 px glyphs with a faint #3 mirror. A 9/10 key frame has no visible glitch; these frames have four small-but-visible ones.

## 1. Verified measurements (all mine, from these frames)

| Claim | Measured (B17) | Verdict |
|---|---|---|
| Band | y1660–1729, centre 1694.5 (B16: y1576–1642, centre 1609) — shift **+85.5 px** | Ribbon moved down as claimed |
| Disc grey 138–152 (strict, each channel), bbox x1077–1128 × y1587–1641 | **1572/2860** both frames (note claims 1596 — see §7); disc y-extent 1590–1639 | Disc unchanged in itself |
| Grey strictly inside band (y1660–1729, full width) | **0 px** both frames; gap disc-bottom → band-top **20 px** (1639 → 1660) | **DISC OFF THE RIBBON — FIXED** |
| Strip / garble | No garbled strip visible; collapse-mirror pill visible mid (x1042–1160 y1895–1917), hidden in done | Held |
| Red below ribbon | Mid 486 px, all accounted for (handle protrusion x569–612 y1731–1734 + CONFIRMING text); done 158 px = handle bottom edge only | No red-square companion |
| Mid handle / rule | Handle x569–612 (centre 590.5); rule x586–601, y1736–1875 (140 px); split **~3 px** | Held |
| Clock pill (mid) | "03:14:14" x647–700 y1860–1884, centre (673.5, 1872) | Legible |
| Pill centre-to-rule | **80.0 px** horizontal (B16: 79.5–84); **177.5 px** below band centre (B16: 138) | Horizontal unchanged; vertical **+40 px worse** |
| Cursor label (mid) | "CONFIRMING" x642–705 y1789–1796, centre (673.5, 1792.5) | Legible |
| Label centre-to-handle | **83 px** horizontal (B16: 82–83); Euclidean **~116 px** (B16: ~96 by same method) | Horizontal unchanged; Euclidean **+20 px worse** |
| Rest pill / rule (done) | Pill "03:21:30" x1955–2008 y1860–1884, centre (1981.5, 1872); rule x2051–2072 y1736–1876; pill dx from rule **79.5 px**; handle/rule split ~7.5 px (Loop 8: ~3 px by a narrower core; 22 px overlap, so cosmetic) | Unparented at rest too |
| #2 card (mid) | x118–917 y1956–2016 (800×61); title / 11.5% / ✓0·✕0, tally ends 7 px above card bottom | **FIXED — no slicing** |
| #3 card (mid) | x1292–2089 y1959–2012 (798×54); title / 1.0% / ✓1·✕4, all inside card | **FIXED — no slicing** |
| Closing bar (done) | Single bar x1393–2047 y1757–1794 (655×38), two mirrors side by side, seam ~x1656; glyph rows ~5 px tall (title y1762–1766, % y1771–1776, rule y1780, tally y1785–1788) | Present but **squeezed — new wart** |
| #3 mirror contrast (done bar) | Title-row text px at min<210: **#2 541 px vs #3 68 px** | #3 markedly fainter than #2 |
| Node chips (both frames) | Six chips, 26–28 px tall; text rows run to the chip's bottom edge in every chip (e.g. mid auth: text to y1766 = chip bottom; mid pay-gw "down" rows 1783–1791 = bottom 1791; done identical) | **Second lines still sliced** |
| Zone divider | **0 dark px** in band x1700–1850; red→green boundary is a diagonal colour seam (last-red x 1742 at y1662 → 1774 at y1700, then vertical) | Black slash gone; unlabelled seam remains |
| Rest rule hang (done) | Rule bottom y1876, **82 px below** the closing bar's bottom (1794), ending in open rug (B16: ~131 px below bar) | Shorter, still hanging |
| Right tick (done) | "03:21:30" fully legible on green, clear of the handle (handle starts x2049) | Held |
| FAULT | White-on-red, x1138–1176, both frames | Held |
| C1 card | Mid: GRAB + REJECT visible; done: "✓48 · ✕2" + evidence line visible | Held |

## 2. The disc — off the ribbon, and it reads as furniture now

This is the loop's headline fix and it landed exactly as specified. The band moved down 85.5 px; the disc (grey 1572/2860 in its bbox, y1590–1639, centre ≈(1102, 1614)) now sits wholly on the sofa above the ribbon with a 20 px gap of sofa fabric between disc-bottom and band-top, and 0 grey px strictly inside the band in either frame. In the 3× disc crop the grey circle with its white centre dot sits on grey sofa fabric, clearly separated from the red band below it — it now reads as a sofa button, not as a knob on the timeline. The cover route stays correctly un-retried.

One qualification, and it is a small one: the disc is still the most conspicuous circular element in the lower frame, sitting directly above the FAULT label at frame centre. A viewer who does not know it is a sofa button still sees a grey knob hovering over the timeline — but it no longer touches, overlaps, or competes with any app element, and provenance is now inferable from the frame itself (it sits on the sofa, off the ribbon). For Polish, the disc-on-ribbon defect is fixed; the disc-as-room-object is a property of the stock room, not of the app.

## 3. #2/#3 cards — fixed in mid, squeezed in done

**Mid: fixed.** Both cards show exactly three lines — title, percentage, tally — all fully inside the card, the tally ending 7 px above the card bottom. No 4th line, no slicing at the card edge. The Loop 8 fix (drop the 4th line) worked.

Two remaining blemishes in mid: the cards are ~800 px wide while their titles span only ~217 px (#2) / ~100–180 px (#3) — roughly 70% empty white space, unchanged from Loop 8; and the two cards differ in height by 7 px (#2 61 px, #3 54 px).

**Done: new wart.** The #2/#3 closing mirrors are now present (in B16-done they were absent entirely), but squeezed into a single 655×38 px bar holding both mirrors side by side. Three text rows are packed into 38 px at ~5 px glyph height — half the mid cards' ~10 px. At 6× zoom all six lines are readable (#2 title / 11.5% / ✓4·✕8; #3 title / 1.0% / ✓1·✕4) and the titles do *not* overlap (a 4× view had suggested they collide; the 6× crop and the pixel runs refute that — #2's title ends x1576, #3's starts ~x1670). But at native full-frame size the text is marginal, and the #3 mirror is markedly fainter than the #2: in the title row, #2 yields 541 text pixels at min<210 against #3's 68 over a comparable zone. The auth/db/shipping node chips (y1741–1767) also overlap the bar's top edge (bar top y1757), straddling it and cluttering the bar's top 10 px. Present-but-cramped replaces absent — more informative, less clean.

## 4. Playhead parenting — not done, and the assembly stretched

No leader line, shared chip, bracket, or tether was added, and the <40 px test is met nowhere: pill-to-rule is 80.0 px horizontal in mid (79.5 px at rest), label-to-handle 83 px horizontal (~116 px Euclidean). Those horizontal numbers are essentially identical to Loop 8 (79.5–84 / 82) — the note's "moves as one assembly" is true only in the weak sense that everything moved down together.

Worse, the assembly *stretched* vertically. The pill moved down 125 px while the band moved 85.5 px, so the pill centre is now 177.5 px below the band centre (was 138 px). The label moved down 119 px while the handle moved ~86 px, so label-to-handle Euclidean distance grew from ~96 px to ~116 px. The RAIL_Y-derived offsets do not track the ribbon 1:1 in screen space — the pill/label fall ~35–40 px further behind with every ribbon move. The black rule grew with the gap (104 px in B16 → 140 px in B17) and now ends at pill-centre height, 53 px left of the pill, in open wood — it reads as a pointer to a pill it does not touch. Verdict: still "one assembly plus two near neighbours", now with a longer leash.

One correction to Loop 8 in passing: the small black tab above the handle inside the band (x586–601 y1662–1675) is not unexplained — it is the same black line as the rule below (identical x-range), interrupted by the red handle square. It reads coherently as one vertical line with a red block on it.

## 5. Node chips — second lines still sliced in both frames

All six chips (pay-gw, checkout, inventory, auth, db, shipping) keep the Loop 8 defect: two text rows in a 26–28 px chip, with the second line's glyphs cut at the chip's bottom edge. Measured, not eyeballed: text rows run to the chip's bottom edge in every chip in both frames (mid pay-gw "down" rows 1783–1791 = bottom 1791; mid auth rows to y1766 = bottom 1766; done identical). At 4× zoom the second lines ("down", "degraded", "ok" ×4) show only their top halves. They are guessable from context, not legible as text — Loop 8's "enlarge the node chips or drop their sliced second lines" was not attempted. First lines (names) are all legible.

## 6. Word count — the note's 37/49 are NOT supported; supported counts are 36 mid / 45 done

The note never states what the count covers. Full-frame counts are 117 (mid) and 114 (done) by my enumeration, so the note's numbers can only be a floor-scene count (ribbon + nodes + mirrors + pill + labels, excluding the main panel). Counting the floor scene word by word:

**Mid — my count 36 (note claims 37 at mid-scrub, 36 with CONFIRMING):**

| Element | Words |
|---|---|
| Ribbon: 03:12, FAULT, 03:21:30 | 3 |
| Node chips: 6 names + 6 second lines (down, degraded, ok ×4) | 12 |
| Cursor label CONFIRMING | 1 |
| Clock pill 03:14:14 | 1 |
| Centre tally pill: 64, 119, 9, 8 | 4 |
| #2 card: #2, Database, connection, pool, exhausted, 11.5%, ✓0, ✕0 | 8 |
| #3 card: #3, Bad, deploy, v2.14.3, 1.0%, ✓1, ✕4 | 7 |
| **Total** | **36** |

The note's two mid numbers are internally inconsistent: the mid frame *has* the CONFIRMING cursor, so "37 at mid-scrub" and "36 with CONFIRMING" cannot both describe it — adding a word cannot reduce the count. My verified mid count is 36, matching the note's "36 with CONFIRMING"; I cannot find a 37th legible word in the mid frame, so **37 is not supported**.

**Done — my count 45 (note claims 49):**

| Element | Words |
|---|---|
| Ribbon: 03:12, FAULT, 03:21:30 | 3 |
| Node chips: 6 names + 6 × "ok" | 12 |
| Clock pill 03:21:30 | 1 |
| C1 chip: #1, Payment, gateway, timeout, 87.5% | 5 |
| Closing bar: #2 (8) + #3 (7) | 15 |
| FIX VERIFIED pill: FIX, VERIFIED, CHECKOUT, RECOVERING, 03:21, 200, lines, 1, decision | 9 |
| **Total** | **45** |

**49 is not supported** as a floor-scene count — 4 words short. The gap is exactly the size of the panel's "FIX VERIFIED 03:21" (3) + "RESET" (1), the most likely explanation being panel words leaking into the count — i.e. the count's scope is unstated and inconsistent between frames.

And the note's "every counted word is now legible" is **false**: the 6 node-chip second lines are sliced in both frames (§5), and the done bar's ~5 px glyphs are marginal at native size with the #3 mirror markedly fainter (§3). That is 6 not-fully-legible words per frame out of 36/45 counted.

## 7. Corrections to the brief / note

1. **Word count 37 / 49 — NOT supported.** Verified floor-scene counts are 36 mid / 45 done (§6). The note's "37 at mid-scrub" contradicts its own "36 with CONFIRMING" for the same frame.
2. **Disc 1596/2860 — method-sensitive, immaterial.** My strict count (each channel 138–152, inclusive bbox 1077–1128 × 1587–1641) gives **1572**; the note's 1596 differs by 24 px (~1.5%), the same order as the Loop 7/8 recount spread (1508–1512). The disc is unchanged in itself either way; the conclusion (0 px in the band) is unaffected.
3. **"Pill/label move as one assembly with the ribbon" — overstated.** They move *with* the ribbon but not *as one*: horizontal separations are unchanged (80/83 px) and vertical separations grew ~35–40 px (§4). The derivation from RAIL_Y does not preserve screen-space offsets.
4. **Done closing-bar location in the brief ("~x1400–2000, y1800–1830") — wrong in y.** The bar is x1393–2047, **y1757–1794** — ~35 px higher than stated.
5. **Confirmed as stated:** band y1659–1730 (≈1660–1729 by my scan — 1 px, immaterial); disc grey in its bbox with a 20 px gap; strip 0; red below ribbon only the handle/label; rest handle in-frame; C1 restored; FAULT on red; both ticks legible; all six node chips visible; glide clip exists at the stated size/duration.

## 8. New defects introduced by the ribbon move

- **Playhead stretch (§4)** — the move's cascade lengthened the pill/label offsets by ~35–40 px. New/worse, caused by the move.
- **Done closing bar squeeze (§3)** — new; B16-done had no #2/#3 mirrors at all, so there was no squeezed bar to compare against.
- **No collision or clipping from the move itself.** The band, chips, pill, label, and cards all clear each other and the frame; the band now sits over the table/sofa junction without cutting any text, and the disc's new position reads as furniture. The ribbon's lower position is, if anything, better seated against the table edge than the old one.

## 9. Loop 8 Polish items — re-audit

| Loop 8 item | Loop 9 |
|---|---|
| (1) Disc — move/resize ribbon or reframe | **Done** — 0 grey px in band, 20 px gap (§2) |
| (2) #2/#3 cards — deepen ~15 px or drop 4th line | **Done in mid** (4th line dropped, all legible); done-frame version is a new squeezed-bar wart (§3) |
| (3) Parent the playhead — leader/shared chip or <40 px | **Not done** — 80/83 px, no tether, vertical gaps grew (§4) |
| (4) Label or delete zone divider; enlarge node chips or drop sliced 2nd lines; end rest rule at floor strip | **Half / Not done / Half** — black slash gone but seam unlabelled; chips still sliced; rule hang shortened 131 → 82 px but still hangs |

## 10. Is 9/10 met? No. What would get there, and is it achievable?

**9/10 is NOT met.** The disc gate is cleared, but a 9/10 key frame has no visible glitch, and four remain visible: the unparented (and now stretched) playhead, six sliced node-chip second lines per frame, the squeezed done closing bar with its faint #3 mirror, and the hanging rest rule.

**9 is achievable, as layout work — no architecture change:**

1. **Parent the playhead (mandatory).** A leader line from rule to pill and label, or a shared chip, or centre-to-centre distances under ~40 px — *and* re-base the RAIL_Y derivation so the pill/label track the ribbon 1:1 in screen space instead of stretching a further ~40 px per move. The current derivation is the reason this item got worse while the ribbon moved.
2. **Node chips:** +8–10 px of chip height, or drop the second lines. The fix Loop 8 asked for, still undone.
3. **Done closing bar:** ~55–60 px of bar height (or two separate cards, as in mid) so glyphs return to ~10 px; match the #3 mirror's contrast to #2's; move the auth/db/shipping chips clear of the bar's top edge.
4. **End the rest rule at the closing bar's bottom edge** instead of letting it hang 82 px into open rug.

Any three of the four, with (1) mandatory, would reach 9. All four are small layout changes.

## Bottom line

- **Polish 8.5/10, carried total 33.0/40** (Innovation 8.5 + Spatial 7.5 + Technical 8.5 carried from Loop 8 + Polish 8.5).
- Build 17 does what Build 16 only planned: the disc is off the ribbon face (verified 0 px in the band), and the #2/#3 mid cards are clean. The black zone-divider slash is gone too.
- But the ribbon move stretched the playhead instead of docking it, the node chips are still sliced, and the done frame trades the old (absent) #2/#3 mirrors for a squeezed 38 px bar with 5 px glyphs and a faint #3 mirror. The frames are visibly cleaner than Build 16 — and still not clean.
- **Highest-leverage next step:** parent the playhead with a real tether and re-based offsets, in the same pass as the node-chip height and the done-bar height. Those three layout changes are the whole distance from 8.5 to 9.
