# Loop 13 — Spatial judge (Build 21, flip-race + full-trace round)

- **Build judged:** 21 (clean build), APK md5 `1eae64cef9b0bc2c15ef88662165ea49` — **verified by this judge** (`md5sum`, 13,286,625 bytes, matches the note and the brief).
- **Judge:** fresh Spatial judge (no earlier loop judged)
- **Frames judged:** `b21-mid.png` (agent at 03:14:14, CONFIRMING) and `b21-done.png` (FIX VERIFIED 03:21), both 2160×2158, compared pixel-by-pixel against `b20-mid.png` / `b20-done.png`; plus `b21-glide.mp4` (44.57 s, 1301 frames, 2160×2158, h264) — sampled frames f0, f150, f485, f1300 measured directly.
- **Method:** every geometric claim below was pixel-measured independently with PIL/numpy/scipy (connected components, per-row R−G profiles, run-length scans). No note/coordinator number was taken on trust. Frames also read visually at native scale from crops (band, nodes, closing cards).
- **Legibility standard applied:** 1× native scale, as settled in Loop 12.

## Score: Spatial 8.5 / 10 — HOLD

**Carried total: 35.5 / 40** — Innovation 9.0 (carried from Loop 12), **Spatial 8.5**, Technical 9.0 (carried), Polish 9.0 (carried). Arithmetic: 9.0 + 8.5 + 9.0 + 9.0 = **35.5**. Binding score is Spatial only; the other three are carried unchanged at their Loop 12 values, not re-judged — Loop 13's Innovation/Technical/Polish reports may move them, and this carried total is provisional pending those reports.

## Verdict in one paragraph

Build 21 makes **no room change, verified by pixel equality, not by trust**: the disc region is byte-identical to B20, the done-frame wash region is byte-identical to B20, and every node/tick/FAULT bbox reproduces B20 exactly. The one room-side change is the tick-mark x shift, and it is a small genuine improvement (right mark now centred under its label; left mark moved 50 px toward its label). Nothing else in the room moved, and nothing moves toward the 9-path: the line is still screen-parallel with no vanishing point, floor contact or contact shadow; the closing cards are still screen-parallel billboards; the room is still stock with the wash as its only incident mark. The disc overlaps the wash by the same 18 px as in B20 — same, not worse, not better — and still reads as a sofa button in front of the glow, not a timeline glitch. **9/10 is NOT met, and 8.5 is the ceiling on this architecture — re-confirmed for a third consecutive loop.**

## 1. No room change — proved, not assumed

| Element | B20 (Loop 12) | **B21 (measured)** |
|---|---|---|
| Line | y1687, x150–2051 mid / x150–2093 done | **y1685–1690 core, x153–2049 mid / x153–2092 done** (bright>190 rows y1684–1690; x-range identical to B20 within 1–4 px of feather) |
| Wash top / bottom (mean R−G >10) | top y1665, peak 58–61 | **top y1665, bottom y1709, peak 58–61** — done-frame wash region **byte-identical to B20** |
| Disc | x1078–1128, y1633–1683, bottom 2 px above line | **x1078–1128, y1633–1683, 51×51, 1883 px — disc region byte-identical to B20** |
| FAULT | x1135–1180, y1783–1793, 218 strict-red px, 11 px glyphs | **identical: x1135–1180, y1783–1793, 218 px, 11 px** |
| Node chips | 65/79/77/44/34/70 px wide, glyphs 8–9 px | **identical bboxes: pay-gw 65×21, checkout 77×20, auth 44×17, db 34×17, shipping 70×17** |
| Ticks | 35×17 / 53×17 paper pills | **identical: left x203–237, right x1959–2011, y1708–1724** |
| Mid mirrors #2 / #3 | 301×59 / 145×50 | **identical: 301×59 (x367–667, y1957–2015), 145×49 (x1620–1764, y1962–2010)** |
| Closing mirrors | #1 206×47 / #2 252×49 / #3 144×48 | **#1 209×52 (x274–482, y1814–1865), #2 254×48 (x1602–1855, y1850–1897), #3 147×47 (x1656–1802, y1950–1996)** — same kind, ±3 px of B20 |
| Strip | 0 white px | **0 white px, y1595–1665, both frames** |

The trace-strip change (8 rows) is panel text, not a room entity, and it leaves no trace in any room measurement. The tick-mark x values are the only geometry constants that changed, and only the marks moved (§3).

## 2. The disc — same overlap as B20, same reading, two corrections to the note

- **Measured:** disc component (grey 125–170, spread <15, connected component) **x1078–1128, y1633–1683, 51×51 px, 1883 px**, with a white centre dot — byte-identical to B20. **Disc bottom y1683, 2 px above the line core (y1685).** Wash top (mean R−G >10, x600–1000 and x1200–1700) is **y1665**. Overlap = **18 px** (y1665–1683), exactly Loop 12 Spatial's 18 px. **Same as B20 — not worse, not better.**
- **Correction 1 — the grey count.** The note's "grey strictly inside the wash rows at the disc's x-range: 1133–1136 px" **does not reproduce**. The disc component itself contributes **633 px** inside the wash rows (y1666–1709, x1078–1128); the same 633 px under the note's wider band (y1666–1799), because no disc pixel exists below y1683. The 1133 figure evidently counts cushion grey outside the disc component (a broad x-range / loose threshold sweeps in the cushion, whose own grey component spans x327–1585, y1591–1679). Carry **633 px**, disc-component only.
- **Correction 2 — the wash band.** The note's "wash band y1666–1799" is wrong as a glow band: mean R−G falls below 10 at **y1710** (10.8 at y1709, 6.4 at y1710, ~0.5 by y1712). The actual glow band is **y1665–1709**. The overlap conclusion is unaffected (it turns on the top edge, y1665), but 1799 is not a wash edge.
- **How it reads:** in the band crop the grey button with its white centre dot sits on top of the red glow, its bottom edge a hair above the white line, directly above FAULT. It reads unambiguously as a **sofa button in front of the glow, not a timeline glitch** — the same reading as Loop 12. But it is still the most prominent object in the band after the line itself, and the wash's upper half is occluded by cushion + button through the middle of the frame, so the glow reads as two side lobes plus a red band below the line rather than one halo around it. The disc caps the presentation in these frames exactly as much as it did in B20 — no more, no less.
- **Boot geometry, not a build defect — confirmed again.** Same APK, same disc position in B20 and B21 (byte-identical region), different from the B19 boot (disc clear). The B21 clip's sampled frames (f0, f150, f485, f1300) all show the identical disc bbox x1078–1128, y1633–1683 — geometry is stable within the clip/session. The demo-video consequence stands unchanged from Loop 12: record in a session whose boot has a visible timeline **and** a clear disc; this boot has the first and fails the second.

## 3. Tick marks — genuinely improved, one of them; the note overstates the left one

- **Right mark: FIXED.** Black run (lum <20) **x1988–1991, y1686–1696**, vs the right label pill centre x1985 — **4 px off centre**. B20 was x1910–1913, ~74 px inboard. The mark now sits under its label.
- **Left mark: improved, NOT centred.** Black run **x240–243, y1688–1696**, vs the left label pill (x203–237) centre **x220** — **21 px from centre, 4 px right of the label's right edge**. B20 was x289–291, ~70 px inboard, so this is a ~50 px improvement, but the note's "left mark x~235 vs label centre x~230" is wrong on both numbers (mark x240–243, centre x220). Visually it reads as a dash at the label's right end, not under its middle.
- **Neither mark straddles the line.** Under a strict black threshold (lum <20) there are **0 black px above the line (y1670–1682)** at either mark in B20 or B21. Both marks are below-line dashes only (y1686–1696). Loop 12's "right tick: a genuine straddle" was wood darkness (lum 40–60) above the line, not the mark (lum 8) — the mark itself never had an above-line segment. The fix moved the marks horizontally to (nearly) under their labels; it did not give them an above-line leg. This is a small, real spatial improvement — the labels are now anchored to the line instead of floating ~70 px away from their marks — but it is sub-point work on an 8.5, and it does not touch any 9-path item.

## 4. Held spatial facts — all verified

- **Line bright full-width y1685**, x153–2049 mid / x153–2092 done (§1). Screen-parallel, constant width, no vanishing point.
- **Wash seamless.** Row y1665 (x700–1600): max|Δ| **5**, **0 steps>10**, p95|Δ| **1.0**, both frames — reproduces the note exactly. Steps>10 at y1670/1675/1680 occur **only at the disc edges** (x1080–1125, max 29); at y1695 they occur only at the pill/chip edges (x701–720, mid frame). No periodic banding, no seam. (Mid-frame wash region differs from B20 only where the pill sits; done-frame wash is byte-identical.)
- **FAULT below the wash:** bbox x1135–1180, y1783–1793, 74 px below the wash bottom (y1709), on the line's axis, above the mirrors. Unchanged from B20.
- **All six node chips visible:** pay-gw, inventory, checkout, auth, db, shipping — all present with the B20 bboxes (§1). Only the pay-gw→checkout pair has a visible hanging stem (confirmed visually in the nodes crop: a vertical leader from pay-gw down to checkout, 47 px); inventory, auth, db and shipping are still small white pills floating below the line with no connection to it. Unchanged from Loop 11/12.
- **Closing mirrors on the floor plane — in the weak sense only.** Done #1/#2/#3 are flat, screen-parallel white rectangles facing the camera dead-on, no tilt, no foreshortening, no contact shadow. The stagger (#3 lower = nearer) is still the only depth cue and still works weakly — in the done crop #3 does read as nearer than #2. "Reads as placed on the table" is still not "in the room's perspective". The FIX VERIFIED bar (376×49, x916–1291, y1866–1914) is likewise a flat billboard.
- **The pill IS the playhead, chip tethered.** Mid frame: red CONFIRMING chip x633–719, y1684–1704, directly abutting the pill paper (0 px gap, fused two-tone lozenge, as in Loop 12). Done frame: pill at rest x1991–2093, y1682–1706. Confirmed visually in the band crop.
- **Clip opening:** frame 0 has the line present (1,938 bright px at y1687) and the disc in its usual place (x1078–1128, y1633–1683); the timeline is on screen at frame 0, and the disc overlaps the wash in the clip exactly as in the stills. (Whether frame 0 shows fresh or stale panel state is the Innovation judge's territory, not Spatial's.)

## 5. The 9-path — nothing moved (third consecutive loop)

- **The line still floats.** No vanishing point, no floor contact, no contact shadow; it crosses cushion → wood with no acknowledgement; both ends stop in mid-air over rug/wood. Identical placement to B19/B20.
- **Closing cards are still billboards** (§4). No tilt, no foreshortening, no contact shadow.
- **The room still doesn't know an incident happened.** Same stock living room; the wash is still the only incident mark, confined to the timeline band; nothing outside the frontal cone; no envelopment.
- **Node stems:** still only one pair (§4).
- **9 is NOT met, and the ceiling stands — third confirmation.** Loop 11 took the last patch-level point (seams) and the score did not move; Loop 12 fixed the next-biggest visible spatial defects (empty slab, orphaned ticks, unreadable labels) and the score still did not move; Loop 13 fixes the tick anchoring and the flip race and changes nothing room-side at all. The 9-path is unchanged from Loops 11–12: (a) perspective timeline receding toward a vanishing point, with the pill travelling in depth; (b) floor contact and a contact shadow under the line and the pill; (c) closing cards on the floor plane in perspective (tilted, foreshortened, receding); (d) one incident mark outside the frontal cone. All achievable in the SDK in principle, but a different composition, not a loop fix — and it would risk the 9.0s held elsewhere. **Recommendation, unchanged: hold Spatial at 8.5, declare it the ceiling, and spend further loops on criteria that can still move.**

## 6. Corrections to the brief / implementation note

1. **Grey strictly inside the wash rows at the disc's x-range is 633 px (disc component only), not 1133–1136 px.** The larger figure counts cushion grey outside the disc. (§2.)
2. **The wash glow band is y1665–1709, not y1666–1799.** Mean R−G is <10 from y1710. Overlap is still 18 px (wash top y1665 vs disc bottom y1683). (§2.)
3. **Left tick mark is x240–243 vs label centre x220 (21 px off), not "x~235 vs centre x~230".** Right mark x1988–1991 vs centre x1985 (4 px) is fixed as stated. Neither mark has an above-line segment in B20 or B21 — both are below-line dashes only; Loop 12's "right straddle" was wood darkness, not the mark. (§3.)
4. **Confirmed as stated:** APK md5 + 13,286,625 bytes; line y1685 full-width; wash y1665 max|Δ| 5, 0 steps>10, p95 1.0, both frames; disc bottom y1683, 2 px above the line, overlap ~18 px; FAULT 218 red px, x1135–1180, y1783–1793, 11 px glyphs; strip 0; six node chips visible; closing mirrors present and flat; pill IS the playhead with the chip tethered (0 px gap mid); clip opens with the timeline on screen at frame 0; disc geometry identical across B20/B21 stills and across the B21 clip.
5. **Not spatial-scored, noted for the record:** the implementation note's panel regression (8-row strip pushes the panel's #1 card down ~114 px, "87.5%" half-cut at the panel's bottom edge in the done frame) is in the control panel, not the room — the room's closing #1 mirror still carries the verdict in full. It does not move the Spatial score.

## What would be needed

- **For 9 (not on this architecture):** the Loop 11 scene rebuild, unchanged — perspective timeline with a vanishing point and the pill travelling in depth; floor contact and contact shadow under the line and pill; closing cards on the floor plane in perspective; one incident mark outside the frontal cone. Three loops of evidence now say the score is gated by architecture, not by element quality.
- **Cheapest remaining spatial work, if any loop touches this again:** (a) give the other four node chips visible stems so the "hanging" language lands across the row, not just on pay-gw/checkout; (b) give the pill a contact shadow so the playhead touches the line it rides; (c) extend the tick marks above the line so they are true straddles, and centre the left mark under its label (21 px to go). None buys 9; all are sub-point polish on an 8.5.
- **Highest-value zero-code spatial action:** record the final demo video in a boot where the timeline is visible **and** the disc is clear of the wash (B19's geometry had both). This boot has the timeline visible but the disc on the wash. Check both axes at the start of the recording session — rebooting inside one session does not re-randomise the geometry (B21 boots 1–3 identical, per the note; confirmed in kind by the B20/B21 pixel identity).
- **Recommendation:** hold Spatial at 8.5, declare it the ceiling on this architecture (now thrice-confirmed), and spend further loops on criteria that can still move. Do not chase a scene rebuild inside this entry — it would risk the 9.0s held elsewhere.

## Judge-process caveats

- 0 FATALs / run-to-completion is the coordinator's live-verification report (the parent's own live verification is pending — the Mac went to sleep); no judge had logcat access. The frames show the app alive at mid and done and the clip runs 44.57 s to FIX VERIFIED.
- VM↔Mac tree sync was not independently verified by this judge (no SSH to the Mac, per brief); the APK copy in hand matches the claimed md5 and size.
- Pill bboxes in the mid frame merge with the bright line under a white threshold, so pill position is established from the red chip abutting it (x633–719) and the visual crop, not from a standalone pill bbox. No conclusion rests on a merged bbox.
- Evidence kept in `loop-13/scratch-spatial/` (measurement scripts `measure.py`, `measure2.py`, `measure3.py`, `measure4.py`, `measure5.py`; clip frames `clip/f001–f004.png`; crops `b21-mid-band.png`, `b21-done-nodes.png`, etc.).
