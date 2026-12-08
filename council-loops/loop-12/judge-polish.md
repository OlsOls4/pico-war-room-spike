# Loop 12 — Polish & Presentation Judge Report

**Judge:** Polish (fresh judge; judged no earlier loop)
**Build:** 20 (clean fix-round build) — APK md5 `be7aefdedab82ab3ab874a2616eb4712` (verified by me), 13,286,122 bytes, 156/156 tests (counted 156 `@Test` annotations in source; pass-as-run unverified, as in every loop)
**Frames judged (read directly, all 2160×2158):** `b20-mid.png` (agent at 03:14:16) and `b20-done.png` (FIX VERIFIED 03:21), compared against `b19-mid.png` / `b19-done.png` where a before/after claim matters
**Clip judged:** `b20-glide.mp4` (44.39 s, 23,047,948 bytes, 874 frames, h264 2160×2158, ~19.7 fps) — pill + chip tracked frame-by-frame at native fps (paper mask + strict-red chip mask), plus direct crop inspection of every flip window
**Method:** visual inspection of both frames at native scale (full frames + 1× crops) plus pixel measurement (numpy/PIL/scipy) for every geometric claim; no coordinator or implementation-note pixel claim taken on trust. Code claims cite file + line (source in-VM at `spike-build/war-room/`).
**Legibility standard applied (per brief):** native scale (1×). Every timeline word must be legible at 1× without zooming.

## Score

| Criterion | Loop 11 | **Loop 12 (Build 20, Polish binding)** |
|---|---|---|
| Innovation & Creativity (carried) | 9.0 | **9.0** |
| Spatial Experience Design (carried) | 8.5 | **8.5** |
| Technical Implementation (carried) | 9.0 | **9.0** |
| **Polish & Presentation (binding)** | 9.0 | **9.0** |
| **Total /40** | **35.5** | **35.5** |

**Polish 9.0/10 — 9/10 is MET, narrow hold under the 1× standard.** Arithmetic: 9.0 + 8.5 + 9.0 + 9.0 = **35.5/40** by composition.

This is the same number as Loop 11 for a different reason, and the margin is thin — say so plainly. Loop 11's 9.0 rested on every counted word being legible at 4×/5× zoom. Under the 1× standard this loop was told to apply, I hand-counted every word and checked each one at native scale: **all 26 mid words, all 35 done words, are legible at 1× without zooming** (§6). The literal 12 px glyph targets from the Loop 11 audits are NOT met anywhere except the FIX VERIFIED headline and the mid #2 titles — nodes 7–9 px, ticks 8 px, CONFIRMING 8–9 px, FAULT 11 px, closing titles 8–9 px. But the audits themselves named contrast, not size, as the binding constraint ("a 12 px glyph at 1.3:1 is still a pale glyph"), and Build 20 fixed the contrast: node/tick contrast 1.3–2.1:1 → 3.4–5.1:1 by the audit's median method, 9–14:1 on core strokes (§2). At 1× the words read because the ink is near-black on opaque paper, not because the glyphs hit 12 px. Olly's complaint — "very small, ugly and hard to read" — is answered in substance: nothing on the timeline is hard to read at 1× any more, and the six "ugly" defects are fixed or substantially fixed (§3). What keeps this a *narrow* hold rather than a comfortable one: the smallest words (auth/db/shipping, ticks, closing #3) decode at 1× but need a beat of attention in the full frame — they are legible, not effortless — and 9.5 is clearly not met (§8). I did not protect the earlier score: had any counted word failed at 1×, this would have been 8.5. None did.

## 1. Verified measurements (all mine, from these frames)

| Claim | Measured (B20) | B19 for comparison | Verdict |
|---|---|---|---|
| APK | md5 `be7aefde…` ✓, 13,286,122 bytes ✓ | — | Verified |
| Frame md5s | mid `83974732…` ✓, done `3bd688ce…` ✓ (note) | — | Match note |
| Line | y1687, lum>180 x148–2052 mid / x148–2093 done | Same | Held |
| Wash rows y1670/1680/1700/1710 (excl. button/pill/chip) | max\|Δ\| 6–9, **0 steps>10**, p95\|Δ\| 1.0, both frames | max\|Δ\| 4–7, 0 steps>10 | Seamless HELD (§5) |
| Wash steps>10 found | y1670/1680 x1080–1125 (disc button edge); y1700 x633–640, x725–727 (pill/chip), x322 (static wood, also in B19) | Same classes | Not seams |
| Clip wash (f60/300/500/700) | y1665 max\|Δ\| 4–5, 0 steps>10; y1675 3 steps>10, all x1083/1122 (button edge) | Same pattern | Seamless in video too |
| FAULT | **259 red px** (5 clusters x1135–1180, y1783–1793), glyphs 11 px, ~63 px below wash bottom | 112 red px, 7–8 px | Grew 2.3×; note's "234" wrong (§7) |
| FAULT contrast | 2.59:1 red on wood; halo annulus lum 57 vs wood 58 | 2.90:1 | Still <3:1; halo negligible (§4) |
| Disc | grey 1877 px, bbox x1078–1128 y1633–1683; bottom y1683, wash top at x1100 y1692 → **~9 px clear** | 1536/2860, ~27 px clear | Clear, thinner margin (§5) |
| Strip (white px) | 0 at min>240 in band y1590–1660, both frames | 0 | Held |
| Pill (mid) | "03:14:16", paper x560–641, glyphs 10 px, chip tethered, gap 0 px (touching) | 6 px glyphs | Size met; gap claim wrong (§7) |
| CONFIRMING chip | red x639–727, white glyphs 8–9 px, 3.94:1 | 8 px, 3.53:1 | 1 px short of target (§2) |
| Nodes | 65×21 / 77×20 / 79×21 / 45×19 / 35×19 / 70×18; glyphs 7–9 px, ink on opaque paper | 47–57×14–17, glyphs 5–8 px, state-colour text | Bigger, bolder, ink (§2) |
| Ticks | paper pills 37×18 / 54×18, glyphs 8 px, 4.2–4.4:1; MARKS present (near-black bars x287–292, x1908–1914, y1686–1697) | bare text on wood, 7 px, 1.5–2.1:1 | Backed + marked, but marks offset ~70 px from labels (§3) |
| Mid mirrors | #2 **302×60** (was 802), #3 145×50; titles 11–12 / 9–10 px; no tally | 800×61 / 800×54, tally present | Slab gone (§3) |
| Closing mirrors | #1 206×53, #2 252×49, #3 146×49; titles 8–9 px, share 10–12 px; "#" margin **6 / 6 / 7 px** | 149×41 / 182×37 / 104×37; "#" 7–10 px | Taller, "#" NOT fixed (§3) |
| FIX VERIFIED pill | 377×50, headline 12 px green caps, subline 8–9 px | 378×52, headline 12 px | Held |
| Clip opening | f0 line lum mean 208.2, wash R−G 52.7 — timeline on screen at frame 0 | Absent f0–f1, popped in at f2 | Wart gone (§4) |
| Clip duplicates | 143/873 exact-duplicate consecutive frames (~16%) | 147/738 (~20%) | Same class |
| Word count | **26 CONFIRMING / 27 rest / 35 verified** — every word legible at 1× | 30 / 31 / 35 | Verified (§6) |

## 2. Glyph sizes and contrast at 1× (measured, not eyeballed)

Glyph heights are connected-component heights of detected text pixels (cap height; descenders run +2–3 px). Contrast is WCAG ratio of median detected-text colour vs median local background — the Loop 11 audit-typography method, like-for-like — plus a core-stroke figure (darkest decile of text pixels) that shows what the glyph centres actually deliver.

| Element | Glyph height | Contrast (median method) | Contrast (core strokes) | Audit target | Verdict |
|---|---|---|---|---|---|
| pay-gw | 7–9 px | 4.78:1 (was 2.41:1) | 14.28:1 | ≥12 px, ≥4.5:1 | Size miss; contrast MET |
| checkout (tied) | 8–9 px | 4.03:1 (was 1.29:1) | 11.35:1 | ≥12 px, ≥4.5:1 | Size miss; contrast ~met |
| inventory | 7–9 px | 4.07:1 (was 1.52:1) | 14.33:1 | ≥12 px, ≥4.5:1 | Size miss; contrast ~met |
| auth | 8–9 px | 5.10:1 (was 1.89:1) | 10.67:1 | ≥12 px, ≥4.5:1 | Size miss; contrast MET |
| db | 9 px | 3.42:1 (was 1.74:1) | 9.20:1 | ≥12 px, ≥4.5:1 | Size miss; contrast short |
| shipping | 8–9 px | 4.48:1 (was 1.58:1) | 11.50:1 | ≥12 px, ≥4.5:1 | Size miss; contrast ~met |
| tick 03:12 | 8 px | 4.44:1 (was 2.05:1) | 9.28:1 | ≥12 px, ≥3:1 | Size miss; contrast MET |
| tick 03:21:30 | 8 px | 4.23:1 (was 1.51:1) | 8.84:1 | ≥12 px, ≥3:1 | Size miss; contrast MET |
| pill time | 10–11 px | 6.27:1 mid / 4.21:1 done (was 7.86 / 9.21:1) | 10.21 / 10.64:1 | ≥10 px | Size MET |
| CONFIRMING | 8–9 px | 3.94:1 (was 3.53:1) | — (white on red) | ≥10 px, ≥4.5:1 | Both just short |
| FAULT | 11 px | 2.59:1 (was 2.90:1) | — | ≥12 px, ≥4.5:1 | Size 1 px short; contrast short |
| closing #1 title / share | 8–9 / ~12 px | 2.88:1 (dimmed card) | — | ≥12 / ≥14 px | Both short |
| closing #2 title / share | 8–9 / ~11 px | 2.77:1 (dimmed card) | — | ≥12 / ≥14 px | Both short |
| closing #3 title / share | 8–9 / ~10 px | 3.13:1 (dimmed card) | — | ≥12 / ≥14 px | Both short |
| mid #2 title / share | 11–12 / 14 px | 3.68:1 | — | — | Title ~at target |
| mid #3 title / share | 9–10 / 10 px | 3.06:1 | — | — | — |
| FIX VERIFIED headline | 12 px | 3.26:1 (card median incl. subline) | — | reference standard | Held |

Two honest notes on the numbers. First, the coordinator's "~10:1" claim reproduces only on core strokes (9–14:1), not on the audit's median method (3.4–5.1:1 for nodes). Both are true at once: at 8–9 px most of a glyph's pixels are anti-aliased edges, which drag the median toward the paper, while the 1–2 px stroke centres are near-black (RGB ~31–57) on paper (RGB ~224–243). The eye at 1× reads the stroke centres — which is why the words are legible despite the median figures. Do not carry "~10:1" as the median figure; do not carry the B19 "1.3–2.1:1" as the current figure either. Second, the pill-time median contrast fell (7.86 → 6.27 mid, 9.21 → 4.21 done) while its core-stroke contrast held at ~10.2–10.6:1 — the median drop is a bigger-glyph edge-pixel artefact (26sp Bold has more edge pixels at this render scale), not a real legibility loss: the time reads clearly at 1× in the crops.

**The 12 px targets are not met, and that is not the same as failing the 1× test.** The px-per-sp ratio is ~0.31 in this boot (26sp → 8 px, 28sp → 9 px), as the note says — 12 px glyphs need ~36–40sp, which the note shows is beyond the disc-height cap and the mirror model. The audits set 12 px on the assumption that contrast would stay poor; with ink-on-opaque-paper the words read at 8–9 px. The right conclusion is not "targets missed, therefore illegible" — I verified legibility directly (§6) — but "targets missed, therefore the margin is thin": the smallest words have no headroom, and any regression in contrast would push them back under.

## 3. The six "ugly" defects (audit-polish) — which are fixed, which remain

1. **Thin/light type — FIXED for nodes, ticks, pill.** Bold ink (24–26sp) on opaque paper throughout the timeline band. The node labels are the clearest win: B19's amber "checkout" smear at 1.29:1 is now ink at 4.03:1 median / 11.35:1 core. Closing cards are the exception: dimmed by design, their median contrast is 2.8–3.1:1 and titles are 8–9 px — readable at 1×, but still the lightest type in the frame.
2. **State colours used as text colours — FIXED.** Node text medians are near-neutral ink ([106,105,103], [118,116,113], [117,116,113]…) in all six chips; state survives only as the coloured icon/dot. Amber no longer exists as a typeface.
3. **No lift (shadow/glow/halo) — SUBSTANTIALLY ADDRESSED by material, not by shadow.** No visible rim, glow, or drop shadow on any node pill or mirror in the render. But the opaque paper (lum ~230) against wood (lum ~55–110) separates the pills from the grain by luminance alone — they no longer sink. The tick pills do carry `shadow(4.dp)` in code (`WarRoomRoom.kt:507–510`), though no shadow is distinguishable at 1×. FAULT's paper halo exists in code (`WarRoomRoom.kt:531–532`, `Shadow(Paper, blurRadius 12f)`) and is faintly measurable — lum +5–9 above the glyphs, +15–20 below at 3 px — but the annulus median (57) is indistinguishable from bare wood (58): it does not lift FAULT off the wood in any visible way (§4).
4. **Cramped internals — MIXED.** Checkmark collision FIXED (icon and first letter separated by the new 8dp padding; visible in the 1× nodes crop). Tally deleted from the mid mirrors. **"#" margin NOT fixed: measured 8 px (#1), 6 px (#2), 7 px (#3)** — letter-component leftmost x minus paper edge, confirmed by a second row-scan method (paper edge min>150: 275/1602/1656). The note's "10–12 px" does not reproduce; B19 was 7–10 px, so this is unchanged, not improved, despite the code change (padding 12→16dp, `WarRoomRoom.kt:936–942` region). Mid mirrors are the same: 8 px (#2), 6 px (#3).
5. **Orphaned elements — PARTLY FIXED.** Tick MARKS exist and render: near-black vertical bars 6 px wide × 10–12 px tall, lum ~7, straddling the line at x287–292 (left) and x1908–1914 (right), present in both frames — confirmed by column profiles and 4× crops. The code is real (`WarRoomRoom.kt:418–433`, 0.002m × 0.016m ink box at `tickLabelX`, z −2.209). BUT the marks sit ~70 px inboard of their label pills (marks x290/x1911; pill centres x220/x1985; ~50 px gap from pill edge to mark). The cause is in the code: mark and label share the anchor `tickLabelX` (`RoomUiState.kt:1194–1196`, inset 0.22m from the rail ends — my projected anchors x292/x1908 match the measured bars exactly), but the label renders at `RIBBON_Z_FRONT` while the mark sits at the line's z, so perspective shifts the label outward. The marks anchor the axis endpoints; they do not sit under their labels. A viewer at 1× sees a black dash on the line near each end and a pill below the line further out — loosely associated, not anchored. FAULT still reads as alone in an empty wood field (halo negligible, §4) — bigger and bolder now, so it reads as a label rather than a smear, but the orphaning itself is unchanged.
6. **Empty-area ratio — FIXED.** Mid #2 is now 302×60 px (was 802×61); #3 145×50. Content fills the cards; the ~820 px white slab is gone. The mid mirrors now match the done mirrors' proportions.

## 4. Hierarchy, FAULT, and the pill/chip assembly

- **Hierarchy — PARTLY FIXED.** By size the inversion is corrected: pill time 26sp Bold (10–11 px glyphs) vs CONFIRMING 24sp (8–9 px). By salience it is not: in the 1× pill crop the saturated-red CONFIRMING chip with white bold caps is still the loudest thing in the assembly, and the time — though clearly legible — is the quieter half. The eye still lands on the status first. The audit's fix (bigger time, gap or equal-height assembly) is half done: the size half landed, the colour-salience half did not.
- **Pill/chip gap — the note's "8 px" is wrong; the rendered result is the audit's acceptable alternative.** Pill paper x560–641, chip x639–727: they touch and overlap by 2 px (gap 0, not 8). What renders is a fused two-tone lozenge of similar heights (pill 25 px, chip 21 px) — exactly the "equal-height two-tone assembly" the audit allowed as an alternative to a gap. Measurement correction, not a defect.
- **FAULT — bigger, still the weakest contrast on the timeline.** 259 red px (not the note's 234 — the five clusters sum 44+67+50+51+47 = 259; the Loop 11 threshold method gives 112 for B19 and 259 for B20, so 259 is the like-for-like figure), glyphs 11 px tall (was 7–8), tracked 2sp, ~63 px below the wash bottom. It reads "FAULT" clearly at 1× in the crop. But its contrast is 2.59:1 — below the 3:1 large-text floor, and slightly *worse* than B19's 2.90:1 by my measure (brighter red 192 vs 173 on a similar dark-wood patch; the glyphs moved 32 px down to y1783, onto a different board). The paper halo does not rescue it (§3.3). FAULT is the one element where Build 20 spent size without buying contrast.

## 5. Held from Loop 11 (re-verified, not carried)

- **Wash seamless — held, beyond the Loop 11 bar.** All four rows (y1670/1680/1700/1710), both frames, excluding button/pill/chip: max|Δ| 6–9, 0 steps>10, p95|Δ| 1.0. The note's "max|Δ| ≤3" does not reproduce (mine is 6–9, same magnitude as Loop 11's 4–7); the Loop 11 bar (p95|Δ| = 1, zero steps>10) is met. Steps>10 found are the disc button edge (x1080–1125), pill/chip edges (x633–640, x725–727), and a static wood edge at x322 (present in B19 too). Clip wash: same, sampled f60/300/500/700 — the three y1675 steps>10 are all at x1083/1122, the button edge.
- **Line** bright full-width (y1687, x148–2052 mid / x148–2093 done). **Strip 0** (min>240 in the band y1590–1660, both frames). **Disc clear of the wash** — bottom y1683, wash top at the disc's centre x1100 y1692 → ~9 px clear (the note's "~12 px" uses a looser grey threshold that stops the disc at y1668; by my strict grey range the rim reaches y1683). No grey inside the wash at the disc's x. It reads as a sofa button behind the glow, not a defect — but the margin is boot-dependent and thinner than B19's ~27 px.
- **C1 card budget holds** (GRAB + REJECT in mid; "✓48 · ✕2" + evidence line in done). **Collapse mirror hidden once verified** (strip 0 in done).

## 6. Word count — 26 / 27 / 35, every word legible at 1×

Hand-counted from the frames at native scale (floor scene only, same scope as Loops 10–11). Legibility verdicts are from the 1× crops: ✓ = reads at 1× without zooming.

**Mid — 26 (note: "26 CONFIRMING" ✓):** ribbon 03:12 ✓, FAULT ✓, 03:21:30 ✓ (3) + pill 03:14:16 ✓ (1) + CONFIRMING ✓ (1) + nodes pay-gw ✓, checkout ✓, inventory ✓, auth ✓, db ✓, shipping ✓ (6) + tally pill "64 115 9 8" ✓ (4) + #2 mirror "#2 Database connection pool exhausted 11.5%" ✓ (6) + #3 mirror "#3 Bad deploy v2.14.3 1.0%" ✓ (5) = **26**.

**Done — 35 (note: "35 verified" ✓):** ribbon (3) + pill 03:21:30 ✓ (1) + nodes (6) + #1 closing "#1 Payment gateway timeout 87.5%" ✓ (5) + #2 closing ✓ (6) + #3 closing ✓ (5) + FIX VERIFIED pill "FIX VERIFIED CHECKOUT RECOVERING 03:21 200 lines 1 decision" ✓ (9) = **35**.

**Rest — 27, supported (note: "27 rest/mid" ✓):** mid-with-frontier = 26 − CONFIRMING (1) + frontier chip (2 words) = 27. The frontier chip in this clip reads "TESTING C2" (clip f198 crop), not Loop 11's "wavefront: checkout" — two words either way, so the arithmetic holds with the text corrected.

**Which words are legible at 1× and which are not:** all 26 + all 35 are legible at 1× in native crops. The honest gradation: pill time, CONFIRMING, FAULT, mid #2 mirror, closing #1/#2, and FIX VERIFIED read at a glance in the full frame. The six node labels, both ticks, the tally pill, and closing #3 read in the 1× crops but need a beat of attention in the full frame — at 8–9 px they decode without zooming, they do not jump off the frame. No counted word is illegible at 1×. That is the whole of the 1× verdict: the complaint "hard to read" is answered; "effortless at a glance" is not yet true for the smallest words.

## 7. The clip — opening fixed, glides smooth, the flip STILL POPS (census-proven)

**Opening: the f0–f1 pop wart is GONE.** Frame 0: line lum mean 208.2, wash R−G mean 52.7 — the timeline is on screen at frame 0 (B19 f0: lum 77, wash −2.1). f0–f3 are not byte-identical (63k–243k px differ — ambient room/panel motion), but the timeline is fully present in all of them. The note is right that this is by recording discipline (recording started after the room attached), not by code — but the delivered clip opens correctly, which is what a viewer sees. Loop 11's 9.5 item (2) is met in the artefact.

**Glides: smooth monotonic ramps, NO teleport.** Pill centre tracked every frame (874 frames): rest 2060 → fast glide left (f140: 1774 → f200: 723) → rest → slow drift to 555 → rest 656 → re-target glide right (f380: 836 → f500: 2061) → rest 2061 to the end. Largest steps +111 (f198, f291), −91 (f168), −86.5, −84.5 — all with intermediates either side. The two +111 steps are detector artefacts of the same class as B19's +92, re-proven: at f198 the paper run widens 580–644 → 657–789 as the paper frontier chip appears beside the pill and the red chip vanishes; at f291 the same signature (512–577 → 589–722). The pill does not jump; a chip appears. No genuine pill teleport anywhere in the track.

**The chip side-flip does NOT slide — proven by complete census, not sampling.** In 279 frames with a chip present, **zero frames have |chip offset| < 50 px**; offsets cluster at the settled positions only (±60–120, mostly ±80–90). A 700 ms slide at ~19.7 fps would put ~14 frames per flip in the mid-transit band. There are none. The clean single-frame swaps:

- Fast glide: f176→f177, chip 1062 → 1165 (+104) while the pill moves −60 — offset −81 → +84 in one frame. f179→f180, chip 1165 → 926 (−239), pill −87 — offset +84 → −69 in one frame, then holds −69 for five frames (a settled offset for a shorter label, not mid-transit).
- Re-target glide: f398→f399, chip 1188.5 → 1026.5 (−162) while the pill moves +16.5 — offset +89 → −89.5 in one frame. f399→f400, chip 1026.5 → 1200.5 (+174), pill +14.5 — back to the right in one frame. Two full side swaps in two consecutive frame steps during the *slow* glide, where a slide would be easiest to see.

The slide machinery is real in code (`WarRoomPanel.kt:502` `CHIP_FLIP_MS = 700L`; `:541` `animateFraction(CHIP_FLIP_MS)`; `RoomUiState.kt:1108` `chipFlipProgress`; unit test `ChipFlipDurationTest.kt:22` requires ≥600 ms) and the unit test passes — but no intermediate chip position reaches the presented frames in this clip. **"The flip now slides" must NOT be carried as a rendered fact.** This is the third loop running with the same render finding (Loop 10, Loop 11, now Loop 12 with a longer slide and a complete census). Loop 11's 9.5 path item (1) is definitively not met.

## 8. Is 9/10 met? Yes — narrowly. What would get to 9.5?

**9/10 is MET.** The 1× test the brief set — every timeline word legible at 1× without zooming — passes for all 26 mid and 35 done words, measured and eye-checked at native scale. The six "ugly" defects are fixed (2, 6), substantially fixed (1, 3, 5), or mixed (4, with "#" unmoved). Nothing regressed: wash, strip, disc, line, C1 budget all hold; the clip opening wart is gone; the glides are smooth. The flip was classified as "a cosmetic nit, not a score item on its own" in Loops 10 and 11, and the "#" margin was a 9.5 item — neither can retroactively become the reason to revise a 9.0 down when the 1× legibility test it was all built for passes.

**What would get to 9.5/10 (in order):**

1. **Make the chip flip actually slide in the render** — the one remaining visible pop in motion, and the whole distance from 9 to 9.5. Three loops of slide code (300 ms, now 700 ms) have produced zero intermediate frames; the fix needs to find why intermediate states never reach the presented frames (driver wiring? flip re-triggered per frame? version bumps not re-presented?) and pixel-verify it in a clip, not just unit-test it.
2. **"#" margin to 10–12 px on the closing cards** — measured 6–9 px, unchanged from B19 despite the code change; the padding is not landing where the note says it is.
3. **FAULT contrast to ≥3:1** — a halo that actually lifts (the current one adds +5–20 lum, invisible) or a brighter red; FAULT is the weakest contrast on the timeline and the word that names the fault.
4. **The 12 px glyph targets via the Loop 13 geometry re-think** (bigger discs / re-stagger / a different node layout) — this would turn the narrow 9.0 into a comfortable one. As §2 shows, contrast now carries the legibility; size is the remaining headroom, not the binding constraint.

## 9. Corrections to the brief / note

1. **Note's "FAULT: 234 red px" is wrong.** I measure **259** with the Loop 11 threshold method (R>150, R−G>50, R−B>40), which gives exactly 112 for B19 — the five clusters sum 44+67+50+51+47 = 259. Glyphs 11 px, x1135–1180, y1783–1793.
2. **Note's "max|Δ| ≤3" in the wash does not reproduce.** Mine is 6–9 (same magnitude as Loop 11's 4–7); p95|Δ| = 1.0 and 0 steps>10 do reproduce, and the Loop 11 bar is met. Do not carry "≤3".
3. **Note's "#" margin "10–12 px" is wrong.** Measured 8/6/7 px (#1/#2/#3) by two methods; B19 was 7–10 px. Unchanged, not fixed.
4. **Note's "gap stays 8 px" (pill–chip) is wrong.** Pill x560–641, chip x639–727 — they touch/overlap by 2 px. The rendered two-tone lozenge matches the audit's acceptable alternative, so this is a measurement correction, not a defect.
5. **Note's "disc ~12 px clear" is threshold-dependent.** Strict grey range gives disc bottom y1683, wash top at x1100 y1692 → ~9 px clear. Clear either way; carry ~9–12 px.
6. **Note's tally "64/119/9/8" is wrong.** The mid tally pill reads **"64 115 9 8"** (4 words), as in Loop 11. Word-count arithmetic unaffected.
7. **Note's frontier text "wavefront: checkout" is stale for this clip.** The frontier chip at the f198 grab reads **"TESTING C2"** — two words either way; rest count 27 holds.
8. **Note's "~10:1" contrast reproduces only on core strokes** (9–14:1). By the audit's median method nodes/ticks are 3.4–5.1:1 (up from 1.3–2.1:1). Carry both figures with the method named.
9. **Note's "chip flip" verdict is confirmed — it still pops** — now by complete census (0/279 chip frames mid-transit), including two single-frame swaps in the slow re-target glide.
10. **Stale comment:** `RoomUiState.kt:926` still says "FAULT_BELOW_LINE_M (0.054m)" — the value is now 0.12f (`RoomUiState.kt:1404`). Un-updated, as the Loop 11 stale comments were.
11. **Code verified (not taken on trust):** `CHIP_FLIP_MS = 700L` (`WarRoomPanel.kt:502`); `FAULT_BELOW_LINE_M = 0.12f`, `FAULT_RENDER_DROP = 0.060f`, `TICK_RENDER_DROP = 0.04f`, `NODE_DISC_HEIGHT_M = 0.062f` (`RoomUiState.kt:1402–1426`); tick-mark mesh/mat + entities (`WarRoomRoom.kt:418–433`); FAULT 26sp + letterSpacing 2sp + paper halo (`WarRoomRoom.kt:528–532`); tick paper pill + shadow (`WarRoomRoom.kt:507–510`); pill time 26sp Bold (`WarRoomRoom.kt:545`); closing mirror 28/34sp (`WarRoomRoom.kt:936–942`); 156 `@Test` annotations counted (was 151).

## Bottom line

- **Polish 9.0/10, carried total 35.5/40** (Innovation 9.0 + Spatial 8.5 + Technical 9.0 carried from Loop 11 + Polish 9.0).
- Build 20 answers Olly's complaint in substance at 1×: every one of the 26 mid / 35 done words reads without zooming; node/tick contrast is up 3× (1.3–2.1:1 → 3.4–5.1:1 median, 9–14:1 core); state-as-text is gone; the 820 px slab is gone; the tally is gone; the ticks have marks and backing; the clip opens on the timeline at frame 0. The 12 px targets miss everywhere, but the 1× legibility test — the bar this loop was told to apply — passes, because the contrast fix does the work the size fix was assumed to need.
- The hold is narrow: the smallest words need attention rather than reading at a glance, the "#" margin did not move (6–9 px), FAULT sits at 2.59:1 with a halo that does not lift it, CONFIRMING still out-shouts the time by colour, and the chip flip still teleports — proven by census, 0 intermediate frames in 279.
- **Highest-leverage next step:** get the flip slide rendering visibly in the clip. It is the only motion defect left, and it is the whole distance from 9 to 9.5. Second: the "#" margin and a FAULT halo that actually lifts. Third (Loop 13 decision): the geometry re-think for 12 px glyphs, which would make this 9.0 comfortable instead of narrow.

## Files

- `judge-polish.md` (this report)
- `scratch/measure1.py`, `measure2.py`, `measure3.py` — still-frame measurement scripts (bboxes, wash rows, glyph heights, contrast, tick marks, disc, strip, "#" margins)
- `scratch/track_clip2.py`, `scratch/clip20-track.json` — per-frame pill/chip track for all 874 clip frames (extracted JPEGs deleted after tracking; re-extract with `ffmpeg -i b20-glide.mp4 -q:v 3 f_%04d.jpg`)
- `scratch/*-1x.png`, `*-2x.png`, `mark-*-4x.png`, `frontier-f198-2x.png`, `tally-2x.png` — native-scale crops inspected for the 1× verdicts
