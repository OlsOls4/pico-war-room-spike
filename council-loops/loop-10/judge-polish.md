# Loop 10 — Polish & Presentation Judge Report

**Judge:** Polish (fresh judge; judged no earlier loop)
**Build:** 18 (fix round) — APK md5 `85e18cfa1127c62e6c84cd2b5fb3ab3d` (verified by me from the loop-9 APK copy), 13,157,560 bytes, 147/147 tests (claimed, not executed by me)
**Frames judged (read directly, all 2160×2158):** `b18-mid.png` (agent at 03:14:18) and `b18-done.png` (FIX VERIFIED 03:21), compared against `b17-mid.png` / `b17-done.png` where a before/after claim matters
**Clip judged:** `b18f1-glide.mp4` (39.35 s, 20,910,084 bytes, 769 frames, h264 2160×2158) — pill tracked frame-by-frame at 4 fps (whole clip) and 10 fps (both glides, pill-only detector)
**Method:** visual inspection of both frames plus zoomed crops (up to 5×) and pixel sampling (PIL/numpy, scipy connected components) for every geometric claim. No parent-brief or implementation-note pixel claim taken on trust. Code claims cite file + line.

## Score

| Criterion | Loop 9 | **Loop 10 (Build 18, Polish binding)** |
|---|---|---|
| Innovation & Creativity (carried) | 9.0 | **9.0** |
| Spatial Experience Design (carried) | 8.0 | **8.0** |
| Technical Implementation (carried) | 9.0 | **9.0** |
| **Polish & Presentation (binding)** | 8.5 | **8.5** |
| **Total /40** | **34.5** | **34.5** |

**Polish 8.5/10 — held from Loop 9. 9/10 is NOT met.**

This is a held score on a much cleaner frame, and the distinction matters. Every one of Loop 9's four 9-path items is met (three fully, one in effect): the playhead is parented at last — the pill *is* the playhead and the chip is tethered to its edge; the node chips are single-line with no slicing; the squeezed done bar is gone, replaced by three legible matched cards; the rest rule is deleted with the handle. The strip is 0, the disc is off the face, the clip opens inside the incident, and the re-target glide is a smooth ramp with no teleport. What keeps it at 8.5 instead of 9: the Hairline redesign introduces a new visible defect in the hero element itself — the red wash is visibly segmented. Its slot seams read as vertical divisions at normal scale and its top edge is a hard line, against the concept Olly picked, whose whole promise is "a blurred radial glow, no hard edges anywhere". A 9/10 key frame has no visible glitch; this frame has one, in the timeline itself. It is the only remaining defect of that class — everything else is a cosmetic nit — so the distance to 9 is now exactly one fix.

## 1. Verified measurements (all mine, from these frames)

| Claim | Measured (B18) | Verdict |
|---|---|---|
| APK | md5 `85e18cfa…` ✓, 13,157,560 bytes ✓ | Verified |
| Line | y1685–1690 (6 px core), 207 grey-white, x149–2052 mid, x149–2087 done | Hairline landed, full width |
| Line contrast (lum delta vs background above) | +100 (x150) / +107 (x200, light sofa) / +107 (x400) / +116–128 (x600–1600) / +150 (x1800, dark wood) / +148 (x2000) | Reads everywhere; strongest on dark wood, still +107 on light sofa |
| Wash (R-G above line, fault span) | mean 57.7, median 59.0, in **both** frames — profiles byte-identical | Wash identical mid vs done (§2) |
| Wash vertical extent (x1000, x1400) | y1646–1704 — 38 px above the line, ~15 px below | Asymmetric; sits mostly above the line |
| Wash ends | Left feather x~560–600 (R-G 2.4→47→53); right step x1690–1740 (73.8→41.4 plateau→31→0) | Left feathers; right steps, not a smooth ramp |
| Wash seams | FFT period 29.3 px; residual std 5.0, p95 ±10.8 on base ~59 | Visible vertical banding (§2) |
| FAULT | 112 red px both frames, x1143–1172, y1751–1758 (8 px glyphs) | Small red capitals below the line ✓ |
| Disc grey 138–152, bbox x1077–1128 × y1587–1641 | **1538/2860** both frames; y-extent 1588–1637, x-extent 1079–1128 | Disc unchanged in itself |
| Grey in wash band at disc x-range (y1659–1731) | **0 px** both frames; 9 px gap disc-bottom (1637) → wash-top (1646) | Disc clear of the wash |
| Strip (white px, 1053–1136 × 1703–1719) | **0** at min>200 and min>240, both frames | Held |
| Rest rule | B17's sharp luminance edge (167→43 at x2051) gone; B18 gentle wood gradient 87→62, no edge | Rule/handle deleted, by construction |
| Pill (mid) | Paper pill x~582–640 straddling the line, "03:14:18"; CONFIRMING red chip x641–711 touching its right edge | Pill IS the playhead; chip tethered, 0 gap |
| Pill (done) | Paper pill x2035–2087 straddling the line at its right end, "03:21:30" | At rest, clear of the right tick |
| Node chips | pay-gw 51×20, checkout 57×18, inventory 59×19, auth 32×14, db 23×14, shipping 50×14 — all single-line | No slicing anywhere (§4) |
| Ticks | "03:12" (left) and "03:21:30" (right) below the line, dark on wood, both frames | Legible |
| Closing cards (done) | #1 x303–453 y1819–1860 (151×42); #2 x1638–1819 y1856–1892 (182×37); #3 x1676–1781 y1953–1991 (106×39); bg lum 208–214 | 2-line dimmed cards, matched (§5) |
| "#" margin in closing cards | #1 ~6–8 px (core x305, # at x311–313); #2 ~4–6 px; #3 ~4 px | Tight, not clipped |
| Mid mirrors | #2 x116–919 y1953–2017 (804×65); #3 x1290–2092 y1958–2014 (803×57); tally in ~7–8 px text | Tally still small (§5) |
| C1 card | Mid: GRAB + REJECT visible, "✓12 · ✕0"; done: "✓48 · ✕2" + evidence line | Held |
| AgentLiveStrip | Mid steps 2–3, done steps 7–8, above the fold | Held |
| Clip | 39.35 s / 20,910,084 bytes / 769 frames; frame 0 inside the incident (panel + RUN INVESTIGATION + hairline, no STAGE SPIKE) | Clip wart fixed (§6) |
| Re-target glide (clip t=17–22.8 s) | Pill 649→2061, monotonic at 10 fps, max step 72 px/0.1 s, holds 2061 | Smooth ramp, NO teleport (§6) |
| Fast glide (clip t=6.5–8.3 s) | Pill 1313→613, monotonic at 10 fps, max step 140 px/0.1 s | Fast but continuous, NO teleport (§6) |
| Word count (floor scene, hand-counted) | **Mid 30, verified 35** — every counted word legible | Note's 31/30/35 reconciled (§7) |

## 2. The wash — the concept's glow, built as a segmented bar

This is the loop's one remaining visible defect, and it sits in the hero element, so it carries the score.

**What the concept promises.** Concept 3 (Olly's pick, `timeline-apple-concepts/CONCEPTS.md`): "the fault is a soft red wash behind the line — a blurred radial glow, **no hard edges anywhere**". The render shows a smooth wash with feathered top and bottom edges and no internal structure.

**What the build delivers.** The wash is a row of 32 slots with stepped opacities, and the steps show:

- **Vertical seams, visible at normal scale.** In the 1× wash crop (x560–1760) the wash reads as a row of red rectangles divided by vertical lines. Quantitatively: the 1-px column profile of R-G above the line has a dominant FFT period of 29.3 px with residual std 5.0 and p95 |deviation| ±10.8 on a base of ~59 — i.e. typical banding ±8%, worst ~±18%. The 20-px-bin profile alternates ~58.6 / ~60–67 down the span. In the full mid frame the divisions are visible if you look at the wash for a second; in the crop they are plain. The note is honest that this is structural ("the wash is one shared mesh per slot, so the steps are structural. Not fixed") — honest, but the frame still shows it.
- **A hard top edge.** R-G by row at x1000 goes 1.0 → 39.4 → 59.2 over ~10 px (y1640–1655): the wash starts as a straight horizontal line at y1646, not a feather. The bottom edge (y1704) is the same kind of line, only ~15 px below the line, so the wash is also visibly asymmetric — a red slab sitting mostly *above* the line rather than a glow centred on it.
- **A stepped right end.** The right feather is not a ramp: R-G holds ~58–74 to x~1690, steps down to a flat 41.4 plateau for ~50 px (x1690–1740), then 31, then 0. The left end feathers properly (2.4→47→53 over x560–600). The asymmetry is visible in the crop as a lighter red step at the right end.

**What is NOT a wash defect — the done-frame "faintness" is refuted.** The parent's brief flagged the done wash reading fainter (687 vs 1609 red-ish px in y1650–1740) and told me not to repeat it without measuring properly. Measured properly, the wash is **pixel-identical in mid and done**: identical mean R-G (57.7), identical 20-px-bin profiles to 0.1, identical row-by-row R-G, identical seam FFT. The count difference is a threshold artefact, and I reproduced it: at R>150 & R-G>60 & R-B>40 I get 1676 mid vs 687 done — because the red CONFIRMING chip (~1000 px) is present in mid and absent in done, and the wash's R-G of ~59 sits just under the 60 threshold, so the count is dominated by chip px plus threshold-edge wash px. At R>180 & R-G>50 it is 972 mid vs 0 done — same story. The wash does not fade; the chip leaves. The parent's "done wash reads slightly fainter" is **wrong**, and the note's wash numbers are consistent with identical wash in both frames.

**Net:** the wash works as a fault indicator (red, in the right span, behind the line) and fails as the concept's glow (segmented, hard-edged). It is the only element in the frame that visibly contradicts the design Olly picked.

## 3. The line — Olly's modification, delivered

The concept specified a 2 px ink line; Olly picked it thicker and white (30 Nov 13:46). The build is a 6 px white line (y1685–1690, lum 207) with a dark underlay, running the full width (x149–2052 mid, x149–2087 done). Contrast is excellent everywhere I sampled: +107 on the light sofa (x200), +116–128 across the mid-span, +148–150 on the dark wood (x1800–2000). The note's claimed deltas (+86–125) understate what I measured (+100–150); the direction agrees. One correction: the note's "at x=2000 the delta is −22 — the line there crosses the bright right-tick label" is wrong — I measure +148 at x2000 in both frames. The tick label sits *below* the line (y1715+), not on it; nothing crosses the line at x2000. The line reads on every background in the frame, exactly as Olly's modification intended. The pill occludes it cleanly (line disappears behind the paper pill, reappears either side — visible in the 3× pill crop), which is what makes the pill read as the playhead.

## 4. Playhead parenting — DONE, and the node chips with it

Loop 9's mandatory item is met, completely and by construction. There is no rule, no handle, no 80 px pill-to-rule gap left to measure — the entities are deleted. The clock pill *is* the playhead: an opaque paper pill (`#F4EFE6`, measured RGB 243/239/230 at the line) straddling the line at `playheadX()`, occluding it. The CONFIRMING chip touches the pill's right edge with 0 gap (3× crop: pill "03:14:18" then red "CONFIRMING" immediately adjacent, sharing an edge). In the clip the pill rides the line for the whole run (§6). The old failure mode — "moves as one assembly" while the offsets stretched ~40 px per ribbon move — cannot recur: there is no RAIL_Y-derived offset left in the playhead, because the playhead is one object on the line.

The node chips are fixed via the drop option Loop 9 offered: all six chips are single-line (icon + name only) in both frames, verified at 5× — pay-gw (red ✕), checkout (amber ⚠), inventory, auth, db, shipping (green ✓). No second line exists to slice. The state word is gone from the room, and the state is still carried by icon + colour in the room and by icon + word in the control panel's chain row (panel shows pay-gw / checkout / inventory with icons; the AGENT — LIVE trace carries the words). Nothing is lost for a colour-sighted viewer; a colour-blind viewer loses the state word in the room itself but keeps it in the panel. That is the right trade against sliced text, and the note says so honestly (RoomUiState.kt:1228–1235). One small inconsistency: the hollow nodes (auth 32×14, db 23×14, shipping 50×14) render smaller than the solid ones (pay-gw 51×20, inventory 59×19, checkout 57×18) — all legible, but the set is not uniform in size. Cosmetic.

## 5. Closing cards — the squeezed bar is gone; the cards are smaller than specified

Loop 9's done-frame wart (a single 655×38 px bar, ~5 px glyphs, #3 markedly fainter at 541 vs 68 title-row text px) is gone. The done frame now has three separate 2-line dimmed cards (title + share, no tally, no slicing): #1 "Payment gateway timeout / 87.5%" (151×42), #2 "Database connection pool exhausted / 11.5%" (182×37), #3 "Bad deploy v2.14.3 / 1.0%" (106×39), all legible at 5× with matched rendering — same composable, background luminance 208–214 across all three, no faint #3. #2/#3 stack vertically at the right (x~1640–1820, y1856 and y1953), #1 sits at the left (x303–453, y1819–1860). The FIX VERIFIED pill ("FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision", 381×53, green on paper) is clean and fully legible.

Two qualifications, both small:

- **The cards are smaller than the note claims and smaller than Loop 9's target.** Measured heights are 42 / 37 / 39 px, not the note's "~45–55 px"; title glyphs are ~9–10 px, not "~10–12 px". Loop 9's path asked for ~55–60 px with matched #3 contrast. The contrast half is fully met; the size half is not — but the defect the size was meant to fix (illegible squeezed glyphs) is gone anyway, because separate cards at 37–42 px read fine. I count this item met-in-effect, not met-as-specified.
- **The "#" is tight to the left edge on all three cards.** Measured from title-row luminance cuts: #1's card core starts x305, "#" at x311–313 (margin ~6–8 px); #2 core x1640, "#" at x1644–1646 (~4–6 px); #3 core x1678, "#" at x1682 (~4 px). Legible, not clipped, but tight-looking against the wood — the note's "~6 px" is confirmed, and it is a cosmetic nit, not a defect.

**Mid mirrors unchanged (admitted in the note).** #2 (804×65) and #3 (803×57) still show the tally in ~7–8 px text ("✓0 · ✕0", "✓1 · ✕4") — legible at 3×, small at native scale — and the cards are still ~70% empty white space to the right of their titles. Same as B17; not a regression, not fixed.

## 6. The clip — opens inside the incident; both glides are smooth ramps, no teleport

**Opening: fixed.** Frame 0 shows the app running inside the incident — control panel ("200 lines → 3 causes", PAGER — INC-4815, "14 lines", RUN INVESTIGATION), the hairline + wash, node chips, tally pill, #2/#3 mirrors. No STAGE SPIKE debug panel. Loop 9's clip wart is gone. (Frames 0–~2 s are static at rest, pill at x~1983, before the agent starts — fine for a demo open.)

**Re-target glide: smooth ramp, NO teleport.** Pill-only tracking at 10 fps (paper mask, red chip excluded) across t=17–25 s detects the pill in 80/80 frames: centre 649 → 2061, strictly non-decreasing at every 0.1 s step, max step 72 px/0.1 s at glide start (t=17.6), then holds at 2061 from t=22.8. This matches the note's "973→2061" (my track reads 973 at t=18.1) and refutes any B17-style jump: B17's teleport was +612.5 px in a single 33 ms frame; here every 0.1 s frame shows an intermediate position. The note's "steps 45–80 px per 0.25 s" is the typical step (average ~61 px/0.25 s over the glide); the peak is higher (72 px/0.1 s ≈ 180 px/0.25 s at glide start) but still a continuous ramp.

**Fast glide: fast but continuous, NO teleport.** Pill-only tracking at 10 fps across t=6.5–9 s: centre 1313 → 613, monotonic, max step 140 px/0.1 s at t=7.6. That is fast (~1400 px/s at peak) — a viewer sees a quick scrub, not a gentle one — but every frame shows an intermediate position, so it reads as motion, not a cut. My 4 fps whole-clip track agrees (max step 166 px/0.25 s at t=7.5, matching the note's 167).

**Two detector artefacts I checked and cleared (not real motion):** (a) a −86 px "dip" at t=18.75 in a naive pill+chip centroid track — the pill itself moves monotonically there (direct crops: pill centre ~1014 → ~1020 → ~1084 across t=18.5–19.0); the dip is the red chip flipping sides. (b) A +91 px "jump" at t=8.4 in the fast glide — the paper frontier chip appearing beside the pill at the grab, merging into the detected run; the pill itself keeps moving left.

**One real motion wart: the chip side-flip.** `playheadChipX` flips the chip to the pill's other edge at the ribbon midpoint, so between t=18.75 (chip right of pill, "03:16:40" + APPLYING FIX) and t=19.0 (chip left, APPLYING FIX + "03:17:00") the red chip pops from one side of the pill to the other in a single frame, just as the pill crosses the line midpoint (x1118; pill centre ~1160–1185 at the flip). The pill glides; the chip teleports. One frame, one small label — a minor pop, worth one line, not a score item on its own.

## 7. Word count — the note's 31/30/35 reconciled; every counted word is legible

Hand-counted from the frames, floor scene only (ribbon + nodes + mirrors + pill + labels, excluding the main panel), same scope as Loop 9:

**Mid — my count 30 (note: "CONFIRMING 30" ✓):**

| Element | Words |
|---|---|
| Ribbon: 03:12, FAULT, 03:21:30 | 3 |
| Clock pill 03:14:18 | 1 |
| CONFIRMING chip | 1 |
| Node chips: 6 names (state words gone) | 6 |
| Centre tally pill: 64, 115, 9, 8 | 4 |
| #2 card: #2, Database, connection, pool, exhausted, 11.5%, ✓0, ✕0 | 8 |
| #3 card: #3, Bad, deploy, v2.14.3, 1.0%, ✓1, ✕4 | 7 |
| **Total** | **30** |

**Done — my count 35 (note: "verified 35" ✓):**

| Element | Words |
|---|---|
| Ribbon: 03:12, FAULT, 03:21:30 | 3 |
| Clock pill 03:21:30 | 1 |
| Node chips: 6 names | 6 |
| #1 closing: #1, Payment, gateway, timeout, 87.5% | 5 |
| #2 closing: #2, Database, connection, pool, exhausted, 11.5% | 6 |
| #3 closing: #3, Bad, deploy, v2.14.3, 1.0% | 5 |
| FIX VERIFIED pill: FIX, VERIFIED, CHECKOUT, RECOVERING, 03:21, 200, lines, 1, decision | 9 |
| **Total** | **35** |

The note's numbers hold, and the code agrees: `roomVisibleWords()` (RoomUiState.kt:1196–1261) counts exactly this way — tallies only while displayed (verified 45 − 4 tallies − 6 state words = 35, per the comment at :1207–1211), node names only (:1228–1235), collapse numbers only while the mirror is visible (:1246–1252). The "rest 31" is the same count with the 2-word frontier label in place of 1-word CONFIRMING (comment at :1255–1260) — not directly verifiable from these two frames, since no rest frame is in evidence, but the arithmetic is consistent and the code supports it.

**Every counted word is legible** — the Loop 9 failure ("every counted word is now legible" was false: 6 sliced node words) is fixed. The smallest counted words are the mid-mirror tallies (~7–8 px) and the node names (~8–10 px); both are legible at zoom and decipherable at native scale in context. The tally pill reads "64 115 9 8" (115, not Loop 9's 119 — the numbers moved, the count holds).

## 8. Loop 9 Polish items — re-audit

| Loop 9 item | Loop 10 |
|---|---|
| (1) Parent the playhead (mandatory) — leader/shared chip or <40 px, AND re-base RAIL_Y derivation | **Done, by construction** — pill IS the playhead, chip tethered with 0 gap; no rule/handle/offsets remain to stretch (§4) |
| (2) Node chips +8–10 px or drop second lines | **Done via drop** — all six single-line, no slicing (§4) |
| (3) Done closing bar ~55–60 px with matched #3 contrast | **Met in effect** — squeezed bar gone, three matched 2-line cards, #3 no longer faint; but cards are 37–42 px, not 55–60 (§5) |
| (4) End the rest rule at the closing bar's bottom edge | **Done by construction** — rule/handle deleted; no dark line below the line at rest (§1) |

Plus the Loop 9 leftovers the Hairline was meant to address: the clip now opens inside the incident (was: STAGE SPIKE debug panel), and the re-target glide is smooth (was: +612.5 px teleport). Both fixed.

## 9. Corrections to the brief / note

1. **Done wash NOT fainter — refuted.** The wash is pixel-identical in mid and done (identical R-G profiles, §2). The parent's 687-vs-1609 count is a threshold artefact of the CONFIRMING chip's presence in mid (reproduced: 1676 vs 687 at R>150 & R-G>60 & R-B>40; 972 vs 0 at R>180 & R-G>50). Do not carry "done wash fainter" forward.
2. **Line delta at x=2000 is +148, not −22.** Nothing crosses the line there; the tick label sits below it. The note's −22 is wrong.
3. **Closing cards "~45–55 px tall, ~10–12 px glyphs" overstated.** Measured 42 / 37 / 39 px tall, glyphs ~9–10 px.
4. **Wash seams "subtle at 1×" understated.** Seams are visible at 1× in the wash crop and at full-frame scale (FFT 29.3 px, p95 banding ±11 on base 59); the top edge is a hard line and the right end is stepped, not feathered.
5. **Re-target step range "45–80 px per 0.25 s" is the typical step, not the peak.** Pill-only 10 fps tracking: typical ~45–70 px/0.25 s, peak 72 px/0.1 s at glide start. The no-teleport conclusion stands and is strengthened (80/80 frames detected, monotonic).
6. **The t=18.75 "dip" in a pill+chip centroid track is an artefact** of the chip side-flip at the midpoint, not pill motion — the pill moves monotonically there by direct crop measurement.
7. **b18-mid.png differs from b18f1-mid.png** (1522 px, max diff 192) — the mid frame is live, not a stale framebuffer; the done frames are byte-identical. Immaterial to the score.
8. **Confirmed as stated:** APK md5 + bytes; clip 39.35 s / 20,910,084 bytes; strip 0 both frames; disc 1538/2860 with 0 grey in the wash band; FAULT 112 red px both frames; "#" ~6 px from the card edge; mid #2/#3 tally still small text; harness pill-x ~71 px off (not a Polish item — Technical's).

## 10. Is 9/10 met? No. What would get there, and is it achievable?

**9/10 is NOT met.** Loop 9's 9-path items are met, but the path was written before the Hairline redesign, and the redesign brings a new visible defect in the hero element: the wash reads as a segmented bar with a hard top edge, not the soft glow Olly picked. A 9/10 key frame has no visible glitch, and the wash seams are visible at normal scale in the mid frame — the first thing the eye catches in the timeline after the line itself.

**What would get there — one fix, and it is achievable:**

1. **De-segment the wash (the only blocker).** Replace the 32-slot stepped-opacity pool with a single FADE-blended gradient plane (or smooth the per-slot opacities so adjacent slots differ by <2–3 R-G units instead of the current ±11 swings), and feather the wash's top edge the same way the left end already feathers. This is a mesh/material change, not layout — one build, no geometry moves. The CONCEPTS.md buildability note already names the fallback (a flattened translucent red sphere has no edges by construction; three concentric FADE planes of decreasing opacity). Either route removes the seams and the hard edge in one pass.
2. **Cosmetic, do with it if the pass is open:** give the closing "#" a couple more px of left margin (4–8 px now; 10–12 px would stop it looking tight), and stop the chip side-flip from popping (keep the chip on one side through the midpoint, or cross-fade it) — one frame in the clip, invisible in stills.

No architecture change is needed. The frame is one wash fix away from 9: everything else Loop 9 asked for is already in it, and the clip is clean.

## Bottom line

- **Polish 8.5/10, carried total 34.5/40** (Innovation 9.0 + Spatial 8.0 + Technical 9.0 carried from Loop 9 + Polish 8.5).
- Build 18 does what Build 17 only planned: the playhead is one assembly at last (pill IS the playhead, chip tethered, 0 gap), the node chips are clean single lines, the done closing cards are legible and matched, the rest rule is gone, the strip is 0, the clip opens inside the incident, and the re-target glide is a smooth monotonic ramp with no teleport. Word counts verify at 30 mid / 35 done, every word legible. The done-wash "faintness" in the brief is refuted — the wash is identical in both frames.
- But the Hairline's wash is visibly segmented — slot seams at normal scale, a hard top edge, a stepped right end — against the concept's "no hard edges anywhere". That is the one remaining visible glitch, and it is the whole distance from 8.5 to 9.
- **Highest-leverage next step:** de-segment the wash with a single gradient/FADE plane. One build, no layout change, and the frame is clean.
