# Loop 13 — Polish & Presentation Judge Report

**Judge:** Polish (fresh judge; judged no earlier loop)
**Build:** 21 (clean build) — APK md5 `1eae64cef9b0bc2c15ef88662165ea49` (verified by me), 13,286,625 bytes, 159/159 tests claimed (pass-as-run unverified, as in every loop)
**Frames judged (read directly, all 2160×2158):** `b21-mid.png` (agent at 03:14:14 CONFIRMING) and `b21-done.png` (FIX VERIFIED 03:21), compared against `b20-mid.png` / `b20-done.png` where a before/after claim matters
**Clip judged:** `b21-glide.mp4` (44.57 s, 30,027,215 bytes, 1301 frames, h264 2160×2158) — pill + chip tracked frame-by-frame with my own tracker (shared offset definition), plus direct visual inspection of both flip windows and the two largest pill-step artefacts
**Method:** visual inspection of both frames at native scale (full frames + 1×/2×/3× crops) plus pixel measurement (numpy/PIL/scipy) for every geometric claim; no coordinator or implementation-note pixel claim taken on trust. Frame numbering in this report is 0-based (`f0152` = the 153rd frame, file `f_0153.jpg` in my extraction).
**Legibility standard applied (per brief):** native scale (1×). Every timeline word must be legible at 1× without zooming.

## Score

| Criterion | Loop 12 | **Loop 13 (Build 21, Polish binding)** |
|---|---|---|
| Innovation & Creativity (carried) | 9.0 | **9.0** |
| Spatial Experience Design (carried) | 8.5 | **8.5** |
| Technical Implementation (carried) | 9.0 | **9.0** |
| **Polish & Presentation (binding)** | 9.0 | **9.0** |
| **Total /40** | **35.5** | **35.5** |

**Polish 9.0/10 — 9/10 is MET, 9.5 is NOT met.** Arithmetic: 9.0 + 8.5 + 9.0 + 9.0 = **35.5/40** by composition (other criteria carried from Loop 12; their scores are the other judges' to set).

This is the same number as Loop 12, for a different reason — and the headline item genuinely landed. The chip flip **does slide in the render now**: my own frame-by-frame tracker finds intermediate chip positions on both flips, zero far-side frames before either slide starts, and zero single-frame side swaps (§3). Loop 12's census (0/279 chip frames mid-transit) is overturned — the race fix works, and the slide is visible in the clip, confirmed by direct visual strips as well as numbers. The "#" margin is fixed on the closing cards (11–14 px by two methods, §4), and the tick marks now sit on their labels (right centred to 3.5 px, left from 70 px to 22 px off). Those were 9.5 items (1) and (2), both met.

What keeps this at 9.0 rather than 9.5 is two things, stated plainly. First, 9.5 item (3) was not attempted: FAULT is still 2.59:1, below the 3:1 large-text floor, byte-identical to B20 (§6). Second — and this is the new fact this loop has to weigh — the full-trace strip **cuts the panel's #1 card in the done frame**: "87.5%" is sliced mid-glyph at the panel's bottom edge and the tally/evidence are below the visible window (§5). The room's closing frame is complete (the closing #1 mirror carries the verdict in full, the panel scrolls), so this is not a 9.0-threatening regression — every Loop 12 hold is preserved and the 1× test still passes for every word. But 9.5 means near-perfect presentation in the delivered frames, and the closing frame now carries a visibly sliced verdict card that B20 did not have. The concrete path to 9.5 (§9) is short and entirely achievable on this architecture: FAULT contrast to ≥3:1, plus the done panel's #1 card back to full visibility without losing the full trace, plus trimming the clip opening to the agent start.

## 1. Verified measurements (all mine, from these frames)

| Claim | Measured (B21) | B20 for comparison | Verdict |
|---|---|---|---|
| APK | md5 `1eae64ce…` ✓, 13,286,625 bytes ✓ | — | Verified |
| Frame md5s | mid `7273aeaf…` ✓, done `a20a1974…` ✓ (note) | mid `83974732…`, done `3bd688ce…` | Match note |
| Clip | 44.57 s, 1301 frames, md5 `a9e67aa3…` ✓ | 44.39 s, 874 frames | Verified |
| Line | y1685–1690, lum>180 x152–2049 mid / x152–2093 done | y1687, x148–2052 / x148–2093 | Held (±1 px) |
| Wash y1665 (x700–1600, R−G) | max\|Δ\| 5, **0 steps>10**, p95\|Δ\| 1.0, both frames | Same | Seamless HELD (§6) |
| Wash y1675 | 5 steps>10, all disc edge x1083–84, x1120–22 | Same | Attributable |
| Wash y1685/1695/1705 done | **0 steps>10** in all three rows | Same | Held |
| Wash y1695 mid | 11 steps>10 at x701–720 (pill time-text digits) | 21 steps, same class | Attributable, not seams |
| FAULT | **259 / 218 / 145 red px** (methods §6), bbox x1135–1180, y1783–1793, glyphs 11 px, ~98 px below line | Identical in all three methods | Unchanged, byte-identical |
| FAULT contrast | **2.59:1** red on wood (txt [192,87,67], bg [68,54,42]) | 2.59:1 | Still <3:1 (§6) |
| Disc | grey col x1100 y1591–1683 → bottom y1683, wash top y1666 → **overlap ~17 px**; strict grey in wash rows at disc x-range 617–619 px | Same geometry | Overlaps, boot geometry (§6) |
| Strip (white px) | 0 at min>240 in box x1053–1137 y1703–1720, both frames | 0 | Held |
| Pill (mid) | paper x560–632, chip red x633–719 y1684–1703, gap 0 px (fused lozenge) | paper x560–641, chip x640–725, gap 0 | Held |
| CONFIRMING chip | white glyphs 9 px, **4.01:1** (was 3.94) | 8–9 px, 3.94:1 | Held |
| Pill time | glyphs 10–11 px, 5.25:1 (full-box method) | 10–11 px, 6.27 (other box) | Held |
| Nodes | glyphs 8–9 px, contrast 3.42–5.10:1 median, 8.0–14.0:1 core | Identical figures | Held (§2) |
| Ticks | glyphs 8 px, 4.44 / 4.23:1; marks left x240–243, right x1987–1991 | marks x289–291 / x1909–1913 | Marks FIXED (§4) |
| "#" margin closing | **13 / 11 px** (dist>40); **14 / 13 / 12 px** (L<120) | 8 / 6 / 7 (dist>40) | FIXED (§4) |
| "#" margin mid mirrors | 7–8 px, unchanged | 7–8 px | NOT fixed (closing-only, as specified) |
| Full trace strip | done 8 rows SENSE→CONCLUDED, mid 3 rows, all legible at 1× | 2 rows max | LANDED (§5) |
| Panel #1 card (done) | "87.5%" glyphs y1553–1564, sliced at panel bottom; tally/evidence below window | Fully visible (y1413–1436) | **REGRESSION (§5)** |
| Done bar | "FIX VERIFIED — CHECKOUT RECOVERING 03:21" + "200 lines → 1 decision", legible | Same | Held |
| Clip opening | f0 line lum mean 208.6, wash R−G 7.4 — timeline on screen at f0; pill at 2060 (REST); panel on pre-agent verdict state | Timeline on screen at f0; stale state ~3 s | Same wart, ~2.7 s (§8) |
| Word count | **27 rest / 26 CONFIRMING / 35 verified** — every word legible at 1× | 27 / 26 / 35 | Verified (§7) |

## 2. Glyph sizes and contrast at 1× (measured, not eyeballed)

Same method as Loop 12 (audit-typography median + core-stroke). The figures are, to the pixel, the Loop 12 figures — Build 21 changed no room typography, and the numbers confirm it rather than assuming it.

| Element | Glyph height | Contrast (median) | Contrast (core strokes) | Verdict |
|---|---|---|---|---|
| pay-gw | 8–9 px | 4.03:1 | 10.87:1 | Size miss (ceiling); contrast MET |
| checkout (tied) | 8–9 px | 4.78:1 | 13.98:1 | Size miss; contrast MET |
| inventory | 8–9 px | 4.07:1 | 13.06:1 | Size miss; contrast MET |
| auth | 8–9 px | 5.10:1 | 9.91:1 | Size miss; contrast MET |
| db | 9 px | 3.42:1 | 8.02:1 | Size miss; contrast short |
| shipping | 8–9 px | 4.48:1 | 10.61:1 | Size miss; contrast ~met |
| tick 03:12 | 8 px | 4.44:1 | 8.15:1 | Size miss; contrast MET |
| tick 03:21:30 | 8 px | 4.23:1 | 8.24:1 | Size miss; contrast MET |
| pill time | 10–11 px | 5.25:1 | 11.20:1 | Size MET |
| CONFIRMING | 9 px | 4.01:1 (white on red) | — | Both just short |
| FAULT | 11 px | 2.59:1 | — | Size 1 px short; contrast short |
| closing #1 title / share | 8–9 / ~12 px | 2.89:1 (dimmed card) | 3.75:1 | Both short |
| closing #2 title / share | 8–9 / ~11 px | 2.85:1 | 3.56:1 | Both short |
| closing #3 title / share | 8–9 / ~10 px | 3.12:1 | 3.83:1 | Both short |
| mid #2 title / share | 11–12 / 14 px | 3.68:1 | 6.46:1 | Title ~at target |
| mid #3 title / share | 9–10 / 10 px | 3.06:1 | 6.75:1 | — |
| FIX VERIFIED headline | 12 px | 3.26:1 | 3.95:1 | Held |

The 12 px targets are still not met anywhere (nodes/ticks/closing titles 8–9 px), and that is still not the same as failing the 1× test (§7) — but it is now a **documented ceiling** (Loop 13 decisions §2), not an open item. Legibility continues to rest on contrast, which is unchanged from Loop 12. The smallest words still have no headroom.

## 3. The flip — VERIFIED: the slide renders on both flips (my own tracker)

**Method (mine, written fresh for this loop):** all 1301 extracted frames, full-frame. Pill centre = dark time-text centroid inside the widest pill-paper run in band y1692–1706 (run centre when <10 dark px); chip centre = median x of strict-red pixels (R>180, G<100, B<80) in band y1660–1713; offset = chip − pill. Pill detected directly in 1303/1303 frames; chip present in 421 (f0080–f0642). This is the shared offset definition from the brief, implemented independently — I read the coordinator's audit script only to confirm frame indexing, and my numbers below are my tracker's output, not theirs.

**Flip 1 (pill leftward, chip left → right), my track:**

| Frames | Offset | Reading |
|---|---|---|
| f0135–f0152 | −70…−86 | Settled left; pill crosses the midpoint at f0143, chip HOLDS the old side — no far-side frames |
| f0153–f0155 | −64 → −57 → −56 | Slide begins |
| f0156–f0159 | +6 (centred) | Chip centred on the pill |
| f0160–f0163 | +50 → +51 → +61 → +68 | Slide continues to the right |
| f0166–f0175 | +80…+86 | Settled right |

**Flip 2 (pill rightward, chip right → left), my track:**

| Frames | Offset | Reading |
|---|---|---|
| f0475–f0485 | +82…+96 | Settled right |
| f0486–f0490 | +77 → +71 → +60 → +60 → +28 | Slide begins |
| f0491–f0493 | −2 (centred) | Chip centred on the pill |
| f0494–f0495 | −51 → −68 | Slide continues to the left |
| f0497–f0515 | −76…−89 | Settled left |

**Census:** 9 frames at strict-intermediate |offset| < 50 px — f0156–f0160 (+6, +6, +6, +6, +50) and f0490–f0493 (+28, −2, −2, −2). Counting slide frames the note's way (from the first off-settled frame to settled: |offset| below the settled band ~±70–80), it is 13 (f0153–f0165) and 5 (f0486–f0490) — the note's 13/5 reproduces under that rule. Either way the substance is the same and it is the opposite of Loop 12's 0/279: **the slide renders**. Both sign changes pass *through the centre* (f0155→f0156: −56 → +6; f0490→f0491: +28 → −2) — there is **no single-frame side swap and no far-side frame before either slide starts**. The per-distinct-frame steps (up to ~65 px) are the clip's render cadence sampling a 700 ms smoothstep, not pops: the offsets move monotonically through the centre on both flips.

**Visual confirmation (not just numbers):** contact strips of the pill band for f0143–f0167 and f0483–f0499 show the red status chip ("TESTING C2" in flip 1, "APPLYING FIX" in flip 2) holding its side, then sitting centred on the pill (covering the clock text), then emerging on the other side. The race fix is working in the render, not just in the unit tests. Loop 12's 9.5 item (1) is **met**.

**Glides — smooth, no teleport (re-proven, fourth time for the artefact class).** Pill track: rest 2060 → fast glide left (f0100: 1766 → f0200: 711) → dwell ~556–711 → re-target glide right (f0500: 1252 → f0600: 2027) → rest 2060 to the end. Largest pill-centre steps: +103.7 (f0182), −107.9 (f0218), −92.6 (f0426), +87.1 (f0321). All four are the same detector artefact as B19/B20's +92, proven visually in two instances this time (f0181→f0182 and f0319→f0320): the pill does not move at all — the red status chip is *replaced beside it* by the white paper "wavefront: checkout" chip (or vice versa), and my paper-run pill centre jumps by ~the chip width. The clock on the pill is unchanged across the swap (03:14:26 → 03:14:20 is the scrub ticking, not a jump). No genuine pill teleport anywhere in the track.

## 4. "#" margin and tick marks — both fixed (with one honest imperfection each)

**"#" margin — FIXED on the closing cards.** Title-band measurement, two methods (dist>40 from card-bg median; L<120 dark pixels), paper edge by min>150 row scan:

| Card | B20 (dist>40) | B21 (dist>40) | B21 (L<120) |
|---|---|---|---|
| Closing #1 | 8 px | **13 px** | 14 px |
| Closing #2 | 6 px | **11 px** | 13 px |
| Closing #3 | 7 px | — (dist>40 contaminated by the card's left edge stripe) | **12 px** |
| Mid #2 | 7 px | 7 px | 8 px |
| Mid #3 | 8 px | — (same contamination) | 8 px |

The dist>40 method is the binding one: it reproduces Loop 12's B20 figures (8/6/7) exactly, so the B21 gains (8→13, 6→11) are real, not a method artefact. The note's "~10 px / 11–15 px" visual estimates are consistent within method tolerance. Target 10–12 px is met — #1 at 13–14 px is 1–2 px over the top of the range, which is breathing room, not cramping; the 3× crops show the "#" sitting comfortably inside the card edge on all three closing cards. Mid mirrors are unchanged (7–8 px), as the implementation specified closing-only. Loop 12's 9.5 item (2) is **met** for the cards it named.

**Tick marks — FIXED in substance.** Near-black cores (lum<40): left mark x240–243, y1688–1696 (lum<80: x239–245, y1686–1698); right mark x1987–1991, y1686–1697. Label pill centres: left 220 (pill x202–238), right 1985.5 (pill x1959–2012). Offsets: **left +21.5 px, right +3.5 px** — against B20's +70 px (mark x289–291) and −74.5 px (mark x1909–1913). The right mark is centred under its label. The left mark sits above the pill's *right edge* (3 px past it), not its centre — visually associated with the pill, clearly its mark (the 3× crop shows the black dash straddling the line directly above the pill's right end), but not exactly centred. The note's "left mark x~235 vs label centre x~230" does not reproduce: the mark centre is 241.5 and the label centre is 220. The fix moved the mark ~48 px toward its label; the remaining 21.5 px on the left is a minor imperfection, not a failed fix.

## 5. Full trace — landed; and the cut card it costs

**The strip is the full trace now, and it reads.** Done frame: all 8 rows SENSE → CONCLUDED, in order, with clocks and conclusions ("1. 03:21:30 SENSE — Working hypothesis: C1." … "7. 03:21:30 VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21." / "8. 03:21:30 CONCLUDED — Investigation complete."). Mid frame: 3 rows at ~15 s, accumulating as designed. The rows are 13sp panel type, dark ink on cream, and every row is legible at 1× in the full frame (I read all 8 from the native frame; the 2× crop reads cleanly). The strip's own presentation is good — the arc is whole on screen.

**The cost is real and visible in the done frame.** The 8-row strip pushes the panel's #1 card down ~140 px (its "87.5%" sat at y1413–1436 in B20; in B21 it is at y1553–1564). Measured: the card's green left stripe runs x298–318, y1454–1564 — to the panel's bottom edge; the "GRABBED — FIX SELECTED" line at y1479–1493 is fully visible; the "87.5%" glyphs run y1553–1564, sliced mid-glyph at the panel bottom (y1564), with the tally and evidence line entirely below the visible window. In B20 the same card was fully visible (✓48 · ✕2 + evidence). In the mid frame the card is whole (87.5% at y1414–1432) — the cut is done-frame only.

**My weighing (as the brief asks, on what the frame shows):** this is a Polish defect in the done frame, not a free trade. The done frame is the money frame, the panel fills most of it, and a viewer sees the verdict card cut off mid-number. It is mitigated, not erased, by the facts the panel cites: the panel scrolls (content exists, one scroll away), and the room's closing #1 mirror ("#1 Payment gateway timeout / 87.5%") carries the verdict in full, as do the closing #2/#3 mirrors and the done bar — the *room's* closing frame is complete. So the defect is confined to the control UI, and it does not touch the 9.0: no legibility or room-presentation regression, and the strip itself is a presentation gain. But it does block 9.5: a closing frame with a sliced verdict card is not near-perfect presentation. The fix is small (cap the strip's visible rows with a fade/scroll cue, or reflow the panel so the card clears the window — any fix that keeps the full trace) and it belongs in the next fix round, not in a scene rebuild.

## 6. Held from Loop 12 (re-verified, not carried) — plus FAULT, still the weak spot

- **Wash seamless — held.** §1 table. Every step>10 in mid is attributable (disc edge, pill/chip edges, pill time-text digits at y1695); done has zero steps>10 in y1685/1695/1705. The note's "max|Δ| 5" at y1665 reproduces exactly.
- **Line** bright full-width (y1685–1690, x152–2049 mid / x152–2093 done). **Strip 0** both frames. **Done bar** visible and legible. **Node glyphs** 8–9 px (ceiling), all six visible and legible at 1×.
- **Disc — overlaps the wash in this boot, reads as furniture.** Bottom y1683 (grey column x1100: y1591–1683), wash top y1666 → overlap ~17–18 px, 2 px above the line core, directly above FAULT. Strict grey inside the wash rows at the disc's x-range: 617–619 px (the note's "1133–1136 px broad net" does not reproduce under my methods — broad gives 1220 at that x-range; the overlap and bottom-y do reproduce, and the conclusion is the same). The 3× crop shows a round grey button with a centre hole sitting *in front of* the red glow, its bottom edge dipping into the wash — it reads unmistakably as a sofa button, not a timeline glitch. Boot geometry, not a build defect (identical geometry in B20's stills). It is the same small regression against B19 as in Loop 12, no worse.
- **FAULT — unchanged, still the weakest contrast on the timeline, 9.5 item (3) NOT met.** Three methods, all identical between B20 and B21 (the room text is static in this boot): Loop-11 method (R>150, R−G>50, R−B>40) **259 px**; strict (G<110, B<110) **218 px**; strict90 (G<90, B<90) **145 px**. Bbox x1135–1180, y1783–1793, glyphs 11 px, ~98 px below the line. Contrast **2.59:1** — below the 3:1 large-text floor, the same figure Loop 12 measured. Correction to the note: "B20 = 234 by the same method" is wrong — 234 was Technical's Loop 12 method, not the strict110 one; strict110 gives 218 for *both* builds, so FAULT did not change at all in Build 21. It reads "FAULT" clearly at 1×, but it is the one timeline word whose contrast was not bought by the legibility round, and this build did not attempt it.
- **Hierarchy — size fixed, colour not (unchanged from Loop 12).** Pill time 26sp Bold (10–11 px) vs CONFIRMING 24sp (9 px) — by size the inversion is corrected. By salience it is not: in the 3× pill crop the saturated-red CONFIRMING chip (4.01:1 white-on-red) is still the loudest thing in the assembly, and the time, though clearly legible, is the quieter half. The eye still lands on the status first.

## 7. Word count — 27 / 26 / 35, every word legible at 1×

Hand-counted from the frames at native scale (floor scene only, same scope as Loops 10–12). ✓ = reads at 1× without zooming.

**Mid — 26 (note: "26 CONFIRMING" ✓):** ribbon 03:12 ✓, FAULT ✓, 03:21:30 ✓ (3) + pill 03:14:14 ✓ (1) + CONFIRMING ✓ (1) + nodes pay-gw ✓, checkout ✓, inventory ✓, auth ✓, db ✓, shipping ✓ (6) + tally pill "64 115 9 8" ✓ (4) + #2 mirror "#2 Database connection pool exhausted 11.5%" ✓ (6) + #3 mirror "#3 Bad deploy v2.14.3 1.0%" ✓ (5) = **26**.

**Done — 35 (note: "35 verified" ✓):** ribbon (3) + pill 03:21:30 ✓ (1) + nodes (6) + #1 closing "#1 Payment gateway timeout 87.5%" ✓ (5) + #2 closing ✓ (6) + #3 closing ✓ (5) + FIX VERIFIED pill "FIX VERIFIED CHECKOUT RECOVERING 03:21 200 lines 1 decision" ✓ (9) = **35**.

**Rest — 27, supported:** 26 − CONFIRMING (1) + frontier chip (2 words) = 27. Correction to the note's §6 carry-forward: in the B21 clip the frontier (white paper) chip reads **"wavefront: checkout"** (seen at f0182, f0320, replacing the red status chip beside the pill) — "TESTING C2" is the *red status chip's* text during the early run (f0143–f0181), not the frontier chip's. Both are two words, so the arithmetic holds with the text corrected.

**Which words read at a glance and which need a beat:** same gradation as Loop 12, unchanged. Pill time, CONFIRMING, FAULT, mid #2 mirror, closing #1/#2, and FIX VERIFIED read at a glance in the full frame. The six node labels, both ticks, the tally pill, and closing #3 read in the 1× crops but need a beat of attention in the full frame — at 8–9 px they decode without zooming, they do not jump off the frame. No counted word is illegible at 1×. The tally reads **"64 115 9 8"** (3× crop; the note's §6 correction stands — it is 115, not 119).

## 8. The clip — opening wart persists (~2.7 s, not ~5 s); glides smooth

**Opening: timeline on screen at frame 0, on the pre-agent verdict state.** f0: line lum mean 208.6, wash R−G 7.4, pill paper x1927–2093 (at REST, clock 03:21:30). The panel at f0 shows the pre-agent state: "#2 Database connection pool exhausted 10.9%", "crossed 3 of 6", and a GRAB/REJECT card with a completed-run tally — a verdict asserted before the investigation has begun. The agent starts at ~f0080 (chip first appears; pill begins moving ~f0085–f0090), so the pre-agent state lasts **~2.7 s**, not the note's "~5 s". The note's explanation (fresh state: `RoomState.scrubTime` initialises to `axisEnd`, force-stop + relaunch shows the same) I cannot verify from the VM — no Mac access — but the frame-0 state itself is verified, and the fix is recording discipline either way: start after the agent has begun, or trim the first ~3 s in post. This is the same wart in kind as B20's; it does not move the score, but it is still the first thing a viewer sees.

**Glides: smooth monotonic ramps, no teleport** (§3). The four largest pill steps are detector artefacts of the chip-swap class, visually proven twice.

## 9. Is 9/10 met? Yes. What would get to 9.5?

**9/10 is MET.** The 1× test passes for all 26 mid and 35 done words; the flip — the only motion defect — now slides visibly in the render; the "#" margin and tick marks are fixed; wash, strip, line, disc, C1 budget, and the full trace all hold or improve. Nothing regressed in the room. The 9.0 is wider than Loop 12's narrow hold on the motion and typography axes.

**9.5 is NOT met.** In order:

1. ~~Make the chip flip actually slide in the render~~ — **MET** (§3). This was the whole distance from 9 to 9.5 in Loop 12, and it landed.
2. ~~"#" margin to 10–12 px on the closing cards~~ — **MET** (§4).
3. **FAULT contrast to ≥3:1** — NOT met, not attempted (2.59:1, §6). A brighter red or a halo that actually lifts (the current one is invisible) — cheap, no geometry.
4. **12 px glyphs** — documented ceiling, not achievable on this architecture; correctly not attempted.
5. **New: restore the done panel's #1 card to full visibility** (§5) — without losing the full trace. And trim the clip opening (§8). Both small.

Items (3) and (5) are the whole remaining distance, and both are achievable on this architecture with no scene rebuild: a FAULT contrast fix plus a panel reflow (or a capped strip with a scroll/fade cue) would put 9.5 in reach. Until then, 9.0 is the honest score — the flip fix deserves to be recorded as the loop's headline, but a 9.5 cannot sit on a closing frame with a sliced verdict card and FAULT still below the large-text floor.

## 10. Corrections to the brief / note

1. **Note's "B20 = 234 by the same method" (FAULT) is wrong.** 234 was Technical's Loop 12 method. By the strict110 method the count is **218 for both B20 and B21**; by the Loop-11 method 259 for both; by strict90 145 for both. FAULT is byte-identical between builds.
2. **Note's disc "1133–1136 px broad net" does not reproduce.** My methods: strict grey 617–619 px, broad 1220 px, at the disc's x-range in the wash rows. Overlap ~17 px and bottom y1683 do reproduce; the conclusion (boot geometry, reads as furniture) stands.
3. **Note's "13 and 5 intermediate frames" reproduces only under the slide-window rule** (|offset| below the settled band). Under the strict |offset| < 50 census it is 5 (flip 1) and 4 (flip 2), 9 total. Both describe the same verified slide; carry the census with its rule named.
4. **Note's clip opening "~5 s" of pre-agent state is ~2.7 s** (chip first appears f0080, pill moves from ~f0085).
5. **Note's "frontier chip reads TESTING C2" is the status chip's text, not the frontier chip's.** In B21 the white paper frontier chip reads **"wavefront: checkout"** (f0182, f0320); the red status chip reads "TESTING C2" early in the run. Both two words; rest count 27 unaffected.
6. **Note's tick-mark numbers are approximate.** Left mark centre 241.5 (core x240–243) vs label centre 220 → +21.5 px, not "~235 vs ~230". Right mark centre 1989 vs label centre 1985.5 → +3.5 px (note's ~1997 is near the mark's right edge, not its centre). The fix is real; the left mark sits at the pill's right edge, not its centre.
7. **Note's "#" "~10 px" for closing #1 is 13 px (dist>40) / 14 px (L<120)**; #2 11/13, #3 12 (L<120). Target met with margin; #1 is 1–2 px over the 12 top.
8. **Tally "64 115 9 8" ✓** (3× crop) — the note's §6 correction stands.
9. **Pill–chip gap 0 px (fused lozenge) held** — pill paper x560–632, chip x633–719 in mid.
10. **Wash "y1695/y1705 0 steps in done" ✓ reproduces**; mid y1695's 11 steps (x701–720) are pill time-text digits, attributable, not seams.

## Bottom line

- **Polish 9.0/10, carried total 35.5/40** (Innovation 9.0 + Spatial 8.5 + Technical 9.0 carried from Loop 12 + Polish 9.0).
- Build 21's headline landed and is verified by my own tracker, not the note's word: the chip flip slides through the centre on both flips, with zero far-side frames and zero single-frame swaps — Loop 12's 0/279 census is overturned. The "#" margin (11–14 px) and the tick marks (right centred, left from 70 px to 22 px off) are fixed. Every word is legible at 1×; the full 8-row trace reads in the done frame.
- The hold is no longer narrow on motion or typography — but 9.5 is blocked by FAULT at 2.59:1 (not attempted) and by the new cut card in the done frame (the 8-row strip pushes the panel's #1 card down ~140 px, slicing "87.5%" at the panel edge). Both are small, achievable fixes on this architecture.
- **Highest-leverage next step:** FAULT contrast to ≥3:1 plus the done panel's #1 card back to full visibility (keep the full trace). Then trim the clip opening to the agent start. That is the whole distance from 9 to 9.5.

## Files

- `judge-polish.md` (this report)
- `scratch-polish/measure1.py` … `measure7.py` (+ `.out` files) — still-frame measurement scripts (line, wash rows, FAULT × 3 methods, disc, strip, paper regions, glyph heights/contrast, "#" margins × 2 methods, tick-mark column profiles, panel #1 cut)
- `scratch-polish/track21.py`, `track21.out`, `clip21-track.json` — my own per-frame pill/chip track for all 1301 clip frames (shared offset definition; pill = dark time-text centroid, chip = red median-x)
- `scratch-polish/clip21/` — extracted clip frames `f_0001.jpg` … `f_1301.jpg` (315 MB)
- `scratch-polish/flip1-strip2.png`, `flip2-strip2.png` — visual contact strips of both flip windows (pill band, x900–1450)
- `scratch-polish/jump1-strip.png`, `jump2-strip.png` — visual proof the large pill steps are chip-swap artefacts, not teleports
- `scratch-polish/*-3x.png`, `strip-*-2x.png`, `disc-3x.png`, `clip-f0-*.png` — native-scale crops inspected for the 1× verdicts and the clip opening
