# Loop 11 — Polish & Presentation Judge Report

**Judge:** Polish (fresh judge; judged no earlier loop)
**Build:** 19 (seamless wash) — APK md5 `295794a7d2c01a4c80f9b4c54bdf6012` (verified by me), 13,169,590 bytes, 151/151 tests (claimed, not executed by me)
**Frames judged (read directly, all 2160×2158):** `b19-mid.png` (agent at 03:14:15) and `b19-done.png` (FIX VERIFIED 03:21), compared against `b18-mid.png` / `b18-done.png` where a before/after claim matters
**Clip judged:** `b19-glide.mp4` (44.39 s, 18,430,445 bytes, 738 frames, h264 2160×2158, ~16.63 fps) — pill tracked frame-by-frame at native fps (paper mask + red-chip mask), plus direct crop inspection of every suspicious window
**Method:** visual inspection of both frames plus zoomed crops (up to 4×) and pixel sampling (PIL/numpy) for every geometric claim; the Loop 10 seam measurements re-run like-for-like on B19. No parent-brief or implementation-note pixel claim taken on trust. Code claims cite file + line (source found in-VM at `spike-build/war-room/`, unlike Loop 10's Innovation judge).

## Score

| Criterion | Loop 10 | **Loop 11 (Build 19, Polish binding)** |
|---|---|---|
| Innovation & Creativity (carried) | 9.0 | **9.0** |
| Spatial Experience Design (carried) | 8.5 | **8.5** |
| Technical Implementation (carried) | 9.0 | **9.0** |
| **Polish & Presentation (binding)** | 8.5 | **9.0** |
| **Total /40** | **35.0** | **35.5** |

**Polish 9.0/10 — 9/10 is MET.** Arithmetic: 9.0 + 8.5 + 9.0 + 9.0 = **35.5/40** by composition.

Loop 10 set exactly one blocker: de-segment the wash, and 9 would be in reach. The wash is now genuinely seamless — verified like-for-like against the Loop 10 measurements, at native scale, 2×, and 4×, in both still frames and in the clip — with nothing else regressed. The chip side-flip still jumps in one frame in the clip (the note's slide does not read as a slide), but Loop 10 explicitly classified that as a cosmetic nit, "not a score item on its own", and it is unchanged in kind from B18. A 9/10 key frame has no visible glitch; these frames have none. The remaining items are nits for a 9.5 path, not blockers.

## 1. Verified measurements (all mine, from these frames)

| Claim | Measured (B19) | B18 for comparison | Verdict |
|---|---|---|---|
| APK | md5 `295794a7…` ✓, 13,169,590 bytes ✓ | — | Verified |
| Wash FFT (col profile y1665–1680, x560–1760) | No dominant period; top magnitudes 57/50/49 @ 10.2/11.2/18.7 px (flat spectrum) | Top 396/395 @ 19.4/29.0 px | Seam periodicity GONE (§2) |
| Wash residual (vs 31-px rolling mean) | std 0.89, p95 \|dev\| 1.74, max 6.0 | std 4.49, p95 10.3, max 22.9 | Banding ÷5 (§2) |
| Wash row y1665 (x600–1700) | mean 12.4, max\|Δ\| 4, **0 steps>10**, p95\|Δ\| 1 | mean 60.1, max\|Δ\| 26, 20 steps>10 | Gone |
| Wash row y1675 | mean 58.6, max\|Δ\| 6, **0 steps>10**, 1 step>5, p95\|Δ\| 1 | mean 60.8, max\|Δ\| 25, 20 steps>10 | Gone |
| Wash rows y1695/y1700, done | max\|Δ\| 6/7, **0 steps>10** both | 20/13 steps>10 | Gone |
| Wash rows y1695/y1700, mid | 60/11 steps>10 — **all x623–704** | — | Pill+chip only (§3) |
| Wash top edge (x1000, per-row) | 0→58 ramp over y1662–1678 (~18 px) | Flat 59 from y1646 (hard start) | Feathered (§2) |
| Wash bottom edge (x1000) | 60→0 ramp over y1700–1712 (~12 px) | 63→1 in ~4 px | Feathered (§2) |
| Wash right end (y1675 bins) | 56.0 / 65.2 / 61.2 / 30.5 / 2.3 / 0 — smooth ramp | 57.5 / 67.2 / 41.9 / 41.6 / 36.2 / 0 — 41 plateau | Smooth (§2) |
| Wash centring | Above-line peak 58–60, below-line peak 60–62; spans y1663–1684 / y1692–1712 | 38 px above, ~15 px below | Centred on the line (§2) |
| Wash strength, peak | Row-mean max 62.8; peak R−G 58–62 | Row-mean max 64.7; peak 59–64 | Peak UNCHANGED (§2) |
| Wash strength, total | Integral (y1640–1720, x600–1750) 1,993,282; p99 R−G 77 mid / 63 done | Integral 3,438,631; p99 86 / 81 | 42% LESS total red (§2) |
| FAULT | **112 red px both frames**, x1143–1172, y1751–1758 | 112 both | Held; note's "125 mid" wrong (§7) |
| Disc grey 138–152, bbox 52×55 | **1536/2860** both frames; 0 grey in wash band at disc x-range | 1538/2860 | Held |
| Strip (white px) | **0** at min>200 and min>240, both frames | 0 | Held |
| Line | Lum 207 full width; mid runs x148–630 + 703–2052 (pill/chip occlusion), done x148–2086 continuous | Same | Held |
| Pill (mid) | Paper x572–698, CONFIRMING chip red x630–704, 0 gap, straddling the line | Same | Pill IS the playhead |
| Closing cards (done) | #1 148×39 (x305–452, y1821–1859); #2 180×35; #3 102×35; title glyphs ~9 px | 151×42 / 182×37 / 106×39 | Held, ~2–4 px smaller (§5) |
| "#" margin in closing cards | Leftmost title glyphs x312–315 / x1648 / x1686 → ~7–10 px from paper edge | 4–8 px | Tight, unchanged (§5) |
| Mid mirrors | #2 800×61, #3 800×54; tally still in ~7–8 px text ("✓0 · ✕0", "✓1 · ✕4") | Same | Unchanged nit (§5) |
| Node chips | All six single-line, legible at 4× | Same | Held |
| Tally pill | "64 115 9 8" (4 words) | "64 115 9 8" | Held |
| Clip wash (f60/300/500/700) | y1675 max\|Δ\| 5, **0 steps>10**; y1665 max\|Δ\| 4, 0 steps>10 | — | Seamless in video too (§4) |
| Word count (floor scene) | **Mid 30, done 35** — every counted word legible | 30 / 35 | Held (§6) |

## 2. The wash — the blocker is gone, like-for-like

This was Loop 10's single blocker, and the Loop 11 fix is exactly what Loop 10 prescribed (one plane + one gradient texture, `WarRoomRoom.kt:350` loads `texture/wash-gradient.png` from assets; the asset md5 `64d57011b7421b86f3ad1fc6b509fc84` matches the note; `WASH_CENTRE_Y = 0.707f` at `RoomUiState.kt:1443`). I re-ran the predecessor's measurements, not the note's:

- **FFT:** the 29.3 px seam period is gone. The B19 column profile has no dominant period — its strongest FFT components (57, 50, 49) are ~7× smaller than B18's (396, 395) and spread across 10–19 px, i.e. a flat noise spectrum. The 20-px-bin profile is flat (42.5–45.5) where B18 alternated 58–67.
- **Banding:** residual std 4.49 → 0.89, p95 |deviation| 10.3 → 1.74 on the same base. Loop 10's bar was "adjacent-slot deltas <2–3 R−G units": p95 |Δ| is 1 in every wash row, max 6–7 (single-pixel texture noise, not steps). No step edge |Δ|>10 remains anywhere in the wash in either frame.
- **Top and bottom edges:** B18's wash started as a hard horizontal line at y1646 (1→28→59 in ~8 px) and ended 63→1 in ~4 px below the line. B19 ramps 0→58 over ~18 px above the line and 60→0 over ~12 px below it. Both edges are feathers now, not lines.
- **Right end:** B18 stepped down to a flat 41.4 plateau for ~50 px. B19 ramps monotonically 61→30→2 over ~60 px. The left end feathers gradually too (bins 7.6/26.6/41.6/44.1, vs B18's 24.4/52.0/51.8/60.0).
- **Centring:** the wash now straddles the line — peak 58–60 above, 60–62 below — where B18 sat mostly above it (38 px above, ~15 px below). The disc stays clear: 0 grey in the wash band, ~25 px gap disc-bottom → wash-top.
- **Visual, at 1×, 2×, 4×:** the 1× wash crop is a continuous glow with no vertical divisions; at 2× and 4× there is no internal structure at all, only sofa fabric texture. B18's 4× crop shows the seam lines plainly. The done-frame wash is pixel-identical to mid (same profiles to 0.1), as in B18.

**Wash strength — the parent's "slightly more saturated/brighter" is NOT supported.** Peak R−G is unchanged (58–62 in both builds; row-mean max 62.8 vs 64.7), total red-excess is 42% lower (integral 1.99M vs 3.44M), and p99 R−G is lower (77 vs 86 mid, 63 vs 81 done). The wash reads *cleaner* because it is uniform — no seam dips breaking it up — and because the below-line feather makes it read as one glow rather than a slab. It is not stronger, and it is still a soft red wash with no hard edges, exactly as the picked concept promises. Do not carry "B19 wash brighter" forward.

## 3. The y1695 steps are the pill and chip, not seams — attribution verified

The parent's attribution is correct, with a tighter x-range. In the mid frame, rows y1695/y1700 are the only wash rows with steps>10, and every one sits inside x623–704:

- Paper pill at y1695 spans x572–698 (min>200); the red CONFIRMING chip spans x630–704 (R>150, R−G>50). The y1695 R−G values across x624–704 swing 15/63/128/16/111/101/… — chip glyph edges on paper, not wash structure. Outside x623–704, R−G is flat (~4 left of the pill, 60–62 wash right of the chip).
- The parent's "pill's edges at x585–763" is roughly right in spirit but 763 is too far right: the assembly ends at x704. Correct range: **pill + chip assembly x572–704**.
- The done frame (pill at rest, x2036–2085) is clean at y1695/y1700 too (0 steps>10), which is the control: same wash, no pill in the span, no steps.

## 4. The clip — opens inside the incident; glides smooth; the +92 pop is an artefact again; the chip flip still jumps

**Opening: inside the incident, with one new 2-frame wart.** Frame 0 shows the panel ("200 lines → 3 causes", PAGER — INC-4815, "200 log lines · 03:14 UTC", RUN INVESTIGATION), chain row, "crossed 3 of 6" — no STAGE SPIKE panel. But the timeline itself is absent in frames 0–1 (line lum 77 at y1688, wash R−G −2.1) and appears in full in a single frame step at f2 (lum 202.7, wash 48.2). The hero element pops in at t≈0.12 s. B18's clip had the timeline in frame 0. This is a sub-second launch pop-in, before the agent starts — a cosmetic nit, not a score item, but it is new and the note does not mention it.

**Glides: smooth, no teleport.** Pill-only tracking at native fps (~16.63 fps, 738 frames): pill at rest 1984 for t≈0.7–7.2 s; fast glide t≈7.7–11.4 s moves monotonically left 2068→~620 with per-frame steps −42…−92 (fast, ~1500 px/s peak, every frame an intermediate position — a quick scrub, not a cut); re-target glide t≈19.4–25.6 s moves monotonically right 564→2061 with steps +41…+79/frame; pill at rest 2061 from t≈26.6 s to the end. No reversal, no teleport anywhere in the pill's own track.

**The +92 "pop" is a detector artefact — re-proven for this clip, twice.** At t=11.37 (f189) the pill-centre track jumps +92 (612→704.5) and the detected run widens to 112 px. The below-line paper run proves the pill does not move: run [586,638] is identical in f188 and holds unchanged through f204, while a second paper run [649,760] appears at f189 — the paper frontier chip ("wavefront: checkout", legible at 4×) appearing beside the pill at the grab. Same signature at t=15.88 (f264): pill [519,570] unchanged f260–270 while a paper run [582,692] appears and the red chip vanishes. The pill is stationary within 1 px across both windows; only chips appear/vanish. No genuine pill pop remains. (Side note: the pill's time label steps 03:14:30 → 03:14:20 at f188→f189 with the pill stationary — a 10 s label step at the grab, barely noticeable at ~8 px glyphs.)

**The chip side-flip does NOT slide in the delivered clip — the note's §3 fix does not read.** The slide machinery exists in code (`RoomUiState.kt:1073` `playheadChipX`, `:1090` `playheadChipZ`, `:1101` `startChipFlip`, `:1108` `chipFlipProgress`; driver at `WarRoomPanel.kt:536`), and it is unit-tested, but in the clip the chip jumps sides in a single frame:

- Re-target glide flip: f358 chip "APPLYING FIX" right of the pill [1166,1243] vs pill [1103,1155]; f359 chip left of the pill [1062,1139] vs pill [1140,1176]. Chip centre 1204 → 1100 (−104 px) in one frame step (t=21.53→21.59). No intermediate frame exists — and this is not an encoder artefact: f356–f358 are byte-identical duplicates, f359 is a distinct unique frame, so the flip happens between two consecutive unique frames with nothing between them.
- Fast-glide flips: f164→f165 left→right, f167→f168 right→left — two side swaps in ~0.24 s as the pill crosses the midpoint at ~50–90 px/frame.
- The clip has 147 exact-duplicate consecutive frames out of 738 (~20%), so effective unique rate is ~13 fps — but that does not explain the flip: a 300 ms slide would still produce intermediate unique frames. There are none.

Visually (crops f358/f359/f360): "APPLYING FIX" is right of "03:16:47" in one frame and left of "03:16:58" in the next. During the slow re-target glide this is a visible one-frame pop of a ~70 px label. It is the same defect Loop 10 already classified as a cosmetic nit, unchanged in kind — which is why it does not block 9 — but the note's claim that it "now slides" is **not borne out in the render**, and the reason the slide doesn't appear is unexplained (a question for Technical, not Polish).

**Clip wash:** seamless in video too — sampled frames f60/300/500/700: y1675 max|Δ| 5, 0 steps>10; y1665 max|Δ| 4, 0 steps>10 (p95|Δ| 3.0 vs 1.0 in stills — compression noise only, no steps).

## 5. The nits — all unchanged, none a blocker

- **"#" tight to the left edge:** closing-card paper boxes #1 x305–452, #2 x1639–1818, #3 x1678–1779; leftmost title glyphs at x312–315 / x1648 / x1686, i.e. ~7–10 px from the paper edge (dark-core ~4–6 px). Same as Loop 10's 4–8 px. Legible, not clipped, tight-looking against the wood. Unchanged.
- **Mid mirrors still show the tally** in ~7–8 px text ("✓0 · ✕0", "✓1 · ✕4"), same as B18, with ~70% empty white space right of the titles. Unchanged.
- **Closing cards slightly smaller than Loop 10:** 148×39 / 180×35 / 102×35 vs 151×42 / 182×37 / 106×39 — a few px, within threshold noise, still legible 2-line dimmed cards with matched rendering (background luminance 208–214) and no faint #3. The FIX VERIFIED pill is clean ("FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision").
- **C1 card holds** (GRAB + REJECT visible in mid, "✓48 · ✕2" + evidence line in done); AgentLiveStrip steps 2–3 mid / 7–8 done; ticks legible; strip 0; disc off the face.

## 6. Word count — 30 mid / 35 done, every word legible; rest 31 supported

Hand-counted from the frames, floor scene only (same scope as Loop 10):

**Mid — 30 (note: "CONFIRMING 30" ✓):** ribbon 03:12, FAULT, 03:21:30 (3) + pill 03:14:15 (1) + CONFIRMING (1) + node chips ×6 (6) + tally pill "64 115 9 8" (4) + #2 mirror "#2 Database connection pool exhausted 11.5% ✓0 ✕0" (8) + #3 mirror "#3 Bad deploy v2.14.3 1.0% ✓1 ✕4" (7) = **30**.

**Done — 35 (note: "verified 35" ✓):** ribbon (3) + pill 03:21:30 (1) + nodes (6) + #1 closing "#1 Payment gateway timeout 87.5%" (5) + #2 closing (6) + #3 closing (5) + FIX VERIFIED pill "FIX VERIFIED CHECKOUT RECOVERING 03:21 200 lines 1 decision" (9) = **35**.

**Rest — 31, supported (not directly in evidence, same as Loop 10):** the frontier chip in the clip reads "wavefront: checkout" (2 words, legible at 4×), so mid-with-frontier = 30 − CONFIRMING (1) + 2 = 31. The arithmetic the note relies on checks out against the rendered chip.

## 7. Corrections to the brief / note

1. **Note's "FAULT: 125 red px mid" is wrong.** I measure exactly 112 in both frames (R>150, R−G>50, R−B>40; x1143–1172, y1751–1758) — the parent's 112 is right, matching Loop 10.
2. **Parent's "wash reads slightly more saturated/brighter than B18" is wrong.** Peak unchanged (row-mean max 62.8 vs 64.7), total red 42% lower, p99 lower (77 vs 86 mid). It reads cleaner because it is uniform, not because it is stronger. Do not carry the brighter claim forward.
3. **Note's pill-edge range "x585–763" for the y1695 steps is too wide.** The steps are x624–704; the assembly is pill x572–698 + chip x630–704. The attribution (pill/chip, not wash) stands.
4. **Note §3 "chip side-flip now slides" is not visible in the delivered clip.** The chip jumps sides in one frame at f358→f359 (re-target glide) and twice during the fast glide (f164→f165, f167→f168). No intermediate frame exists. The code exists (`RoomUiState.kt:1073–1108`, `WarRoomPanel.kt:536`) and is unit-tested, but the render does not show a slide.
5. **Note's "steps>10 = 0, p95|Δ| = 1 inside the wash y1665–1680" — confirmed.** My like-for-like re-run: max|Δ| 4 (y1665) / 6 (y1675), 0 steps>10, p95|Δ| 1, both frames. ✓
6. **Mid-frame md5 differs from the note's copy** (`fe714959…` vs the note's `9f912b7f…`) — re-captured in the parent's run, liveness, expected; done md5 `5186fdfa…` and clip md5 `bb3348fc…` match the note. ✓
7. **Tally pill reads "64 115 9 8"**, same as B18 (not 119) — the count (4 words) holds either way.
8. **Clip opening (not in the note):** the timeline is absent in frames 0–1 and pops in at f2 (t≈0.12 s). The panel opens inside the incident; the hero element does not quite.

## 8. Is 9/10 met? Yes. What would get to 9.5?

**9/10 is MET.** Loop 10's 9-path was one fix — de-segment the wash — and it is done, verified beyond the bar Loop 10 set (adjacent deltas <2–3 R−G units: p95 |Δ| = 1 in every wash row; no step >10 anywhere in the wash; FFT seam period gone; both edges feathered; right end smooth; wash centred). The stills have no visible glitch at 1×, 2×, or 4×, and the clip's wash is seamless too. Nothing regressed: the chip flip, "#" margin, and mid-mirror tally are the same cosmetic nits Loop 10 already weighed and set aside, and the two new nits (2-frame timeline pop-in, −10 s pill-label step at the grab) are sub-second and invisible in stills.

**What would get to 9.5/10 (all achievable, none architectural):**

1. **Make the chip flip actually slide in the render** — the one remaining visible pop in motion. Find why the 300 ms smoothstep does not produce intermediate frames in the recording (driver wiring? flip re-triggered per frame? recorder frame duplication swallowing the animation?) and pixel-verify it in a clip, not just unit-test it.
2. **Fade the timeline in at the clip start** instead of popping it in at f2.
3. **Cosmetic, with the pass open:** "#" margin to 10–12 px on the closing cards; drop the tally from the mid #2/#3 mirrors.

## Bottom line

- **Polish 9.0/10, carried total 35.5/40** (Innovation 9.0 + Spatial 8.5 + Technical 9.0 carried from Loop 10 + Polish 9.0).
- Build 19 does what Loop 10 asked: the wash is one seamless gradient — no FFT period, p95 banding 1.7 vs 10.3, zero steps>10 in the wash in either frame, feathered top/bottom/right edges, centred on the line, same peak strength as B18 (not brighter). The +92 pop is re-proven a detector artefact (pill stationary, paper chip appears). Word counts verify at 30 mid / 35 done, every word legible. The done-wash "faintness" stays refuted; the "brighter" claim is now refuted too.
- The note's chip-flip slide does not show in the delivered clip — the chip still jumps sides in one frame — and the timeline pops in over the clip's first two frames. Both are nits; neither is a visible glitch in the stills, and neither blocks 9.
- **Highest-leverage next step:** get the flip slide rendering visibly in the clip. That is the only motion defect left, and it is the whole distance from 9 to 9.5.

## Files

- `judge-polish.md` (this report)
- `scratch-clip/frame0.png` — clip opening frame
- `scratch-clip/results.json` — full per-frame wash measurements (B18 vs B19)
- `scratch-clip/track2.json` — per-frame pill/chip track for all 738 clip frames (extracted JPEGs deleted after tracking; re-extract with `ffmpeg -i b19-glide.mp4 -q:v 3 f_%04d.jpg`)
