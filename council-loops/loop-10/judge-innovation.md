# Loop 10 — Innovation Judge Report (Build 18, Hairline)

- **Judge:** Innovation (fresh judge for this loop; never judged this entry before)
- **Build:** 18 (fix round), APK md5 `85e18cfa1127c62e6c84cd2b5fb3ab3d` — **verified by md5sum against the copy** at `council-loops/loop-9/war-room-build18-fix-debug.apk` (13,157,560 bytes as claimed). 147/147 tests is the implementation note's claim; as Innovation judge I did not count or run tests.
- **Frames judged (read directly, 2160×2158 native, pixel-measured with PIL/numpy, and viewed):** `b18-mid.png` (03:14:18) and `b18-done.png` (03:21:30) in `~/workspace/pico-mac/`, compared against `b17-mid.png` / `b17-done.png` where a before/after claim matters. Note: the task's `b18-mid.png` (md5 `6418c9f8…`) differs from `b18f1-mid.png` (md5 `35f12602…`) by 648 px — same moment, pill centroid 618.4 vs 617.4 — liveness, not a stale framebuffer. `b18-done.png` is byte-identical to `b18f1-done.png` (md5 `d4269127…`).
- **Clip judged:** `b18f1-glide.mp4` (md5 `8440a81c…`, 39.35 s, 769 frames, ~19.54 fps, 20,910,084 bytes, verified by ffprobe) — **watched and measured frame-by-frame**, not taken on trust. Pill x tracked at 4 fps across the whole clip (157/157 frames detected, using the coordinator's `b18f1-clip2/g_*.png` extraction — verified against the clip itself: t=20 s frame is a byte-exact match, frame 0 near-identical), and at native ~19.5 fps across the fast glide (t=4.8–8.2 s, 67 frames) and across the t≈13.1 discontinuity (t=12.4–14.0 s, 32 frames).
- **Method note:** the parent's live verification was used as a factual base and every render claim in it was re-measured. Its numbers hold within method tolerance except where listed under Corrections — the most important correction is that the done-frame wash is **not** fainter than mid (see §5). No code claim was taken on trust for any pixel claim; code symbols (`smoothScrubTo`, `PillPanel`, `washOpacityAt`) were **not** verifiable from source in this VM — targeted greps under `~/workspace/hackathon-ideation/pico-space-program` and `~/workspace/pico-mac` found no `.kt` containing them (the app source lives on the Mac), so code-level claims below rest on the implementation note and are labelled as such. Everything about the render is my own measurement.

## Score

| Criterion | Loop 9 | **Loop 10 (this judge)** |
|---|---|---|
| **Innovation (binding)** | 9.0 | **9.0 — 9/10 MET and HELD** |
| Spatial (carried) | 8.0 | 8.0 |
| Technical (carried) | 9.0 | 9.0 |
| Polish (carried) | 8.5 | 8.5 |
| **Total /40** | 34.5 (composition) | **34.5 carried** |

**9/10 IS met and held — on stronger foundations than Loop 9, but not exceeded.** Loop 9 set three things that would push Innovation beyond 9.0, and two of them are now met in their strongest form:

1. **Glide the fix-application re-target — MET, fully.** The +612.5 px teleport at t≈25.7 s is gone. The re-target is now a smooth ramp (measured §3).
2. **Close the ~83 px pill/label gaps or tether them — MET, in the strongest form.** The pill *is* the playhead and the chip is tethered to its edge with a 9 px gap (measured §2). The 83 px gaps are gone by construction, not by an offset tweak.
3. **New conceptual execution — NOT attempted.** The investigation itself is unchanged (same trace, same rival handling, §4).

What keeps the score at 9.0 rather than 9.5: the new design's centrepiece carries a visible structural artefact — the wash has slot seams (§5) — and the clip still contains one genuine pop, a +92 px single-frame jump at t≈13.1 s (§3). Both are small; neither overturns the redesign. But a 9.5 key frame has no visible glitch in its new centrepiece and a jump-free clip, and neither is true yet. The 9.5 path is achievable on this architecture (see §7) — it needs a seamless wash, glided dwell re-targets, and one new investigative surface, not a room rebuild.

## The verifications

### 1. The Hairline is a genuine design step, not decoration — the bar is gone

- **Bar → line, measured.** B17's band (y1660–1729) held 85,533 red-ish px. B18's same band holds 1,489 (wash + chip + FAULT only). The line core is y1685–1690 (6 px): bright run (>200 mean) x149–639 and x713–2051 in mid — the 640–712 gap is exactly the pill + chip occluding it — and x149–2085 continuous in done, where the pill sits at rest. Line mean brightness is 207 at every sampled x (200/400/900/1300/1600/1900), delta **+116 to +155** vs the background above/below (the note's +86–125 is conservative; my background windows differ — either way the line is uniformly bright, including over the light sofa).
- **The wash is real and feathered.** Red-excess (R − (G+B)/2) across the fault span x650–1650 is ~61–65; outside the span it falls to ~5–17, with a ramp at the edges (x550: 33.8, x1750: 1.9). Vertical profile at x1000: 42.5 at y1645 → ~61 at y1650–1675 → ~64 at y1695 → 58.5 at y1700 → 6.0 at y1705. So the wash is a ~57 px band centred on the line, feathered at both ends and top/bottom — no hard edges, as the concept required. FAULT is 112 red px in both frames, small red capitals below the line.
- **This answers Olly's critique directly.** Olly (30 Nov 13:36): "That timeline is very blocky and doesn't adhere to the apple design language." The built answer is Concept 3 Hairline with his modification (thicker, white line). The blocky bar, the handle, the rule and the zone divider are all gone — the rule/handle/divider deletion is by construction and confirmed live (0 px dark vertical run at the rest x, per the note; the frames show no rule anywhere). The rest-rule-hang defect vanishes with them.
- **Honest deviation from the concept render.** Concept 3 as drawn (`concept-3.png`): a 2 px *ink* hairline, a radial-glow wash, a *frosted* clock pill of 23 px radius (~46 px tall). What shipped is bolder and flatter: a 7 px *white opaque* line (Olly's modification), a 32-slot stepped wash at peak opacity 0.45, and an *opaque paper* pill 51×18 px (the note says translucent glass was deliberately avoided so the line wouldn't ghost through). The structure is the concept's — no bar, wash, pill-as-playhead, dots on hairlines — but the "whisper" became a shout: the white line + saturated wash (red-excess ~61) still dominates the lower frame. It reads Apple-restraint in structure, not in volume. That is a design judgement, not a defect, and Olly picked the direction — but the built Hairline is a louder interpretation of Concept 3 than the render.

### 2. The playhead is one travelling assembly at last — pill IS the playhead, chip tethered

- **Mid frame:** paper pill x582–632 (clean rows y1688/y1700), centre ≈607, 51 px wide × 18 px tall (paper rows y1685–1702 only). Strong-red CONFIRMING chip x641–711, centre ≈676. **Gap pill→chip: 9 px.** Centre-to-centre 69 px — but the two pieces touch-adjacent, so the assembly reads as one object straddling the line, which is exactly what Concept 3 promised ("the hairline disappears behind it and reappears on either side"). The zoomed crop confirms it visually: white "03:14:18" capsule, red CONFIRMING chip touching its right edge, line running through both.
- **Done frame:** pill x2036–2085, centre ≈2060.5, same 50 px width — the pill at rest, no chip (verified state needs none). The line runs unbroken x149–2085 behind it.
- **Side-flip confirmed in the clip:** the chip rides right of the pill at mid-scrub (e.g. t=18.0: pill 973, chip 1049) and left of it at rest (t=23.0: pill 2061, chip 1985), flipping as the pill crosses the line midpoint (~t=18.6, pill ≈1150) — consistent with the note's `playheadChipX` side-flip toward the ribbon centre. The tether is relative and it works; the harness's ~71 px absolute-x error (note) is a harness problem, not a render problem.
- **Loop 9's condition 2 is met in its strongest form.** Loop 9 left "two near neighbours" 83 px apart with no tether, tracking proven only in video. Loop 10 has one assembly: pill on the line, chip on the pill's edge, 9 px apart. This is the single biggest conceptual gain of the loop, and it is the Loop 9/8 playhead defect *closed*, not improved.

### 3. The glide — re-target fixed, fast glide continuous, one small pop remains

Pill detected in **157/157 frames at 4 fps**; trajectory (full-res x):

| t (s) | Pill x | What is happening |
|---|---|---|
| 0–4 | 1983 | parked near rest, app already running |
| 5–8 | 1901 → 669 | fast TestRival glide |
| 9–13 | 704 → 562 | investigation dwell, small steps |
| 13.1 | **544 → 636 in one frame** | **+92 px jump (see below)** |
| 17.5–22.75 | 811 → 2060 | re-target glide |
| 23–39 | 2061 | parked at rest |

- **Re-target glide — SMOOTH, no teleport.** t=18.0–22.75 s: pill 973 → 2060, **monotonic increasing across 20 consecutive 0.25 s samples, steps 44–78 px, mean 57.2 px**, then holds at 2061. Loop 9's +612.5 px single-frame teleport at the grab→apply-fix transition is gone. The cheapest point on the board from Loop 9 is now collected. (The note's `smoothScrubTo(durationMs)` / 2000 ms `BeginVerify` glide is the code claim behind this; not source-verified here — see Method note — but the render proves the behaviour.)
- **Fast glide — continuous, brisk, stuttery but not a teleport.** At native ~19.5 fps (t=4.8–8.2 s, 67 frames): per-frame steps −20 to −102 px, mostly −26 to −62, in a move-hold pattern (d=0 every other frame — the animation updates at ~10 fps against 19.5 fps video). Largest single-frame step −102 px at t=6.18 s, with intermediate positions either side (1532 → 1430 → 1382). A viewer sees a rapid scrub, not a vanish/reappear. Correction to the note: its "largest single-frame jump 167 px at t=7.5 s" is a **per-0.25 s sample** step, not a per-video-frame step; at native fps that glide's largest step is −102 px and it is continuous.
- **One genuine pop remains: +92 px at t≈13.07→13.12 s.** Pill centre stable at 544 for 14 consecutive native frames (t=12.40–13.07), then 636, stable thereafter — no intermediate positions. Verified visually: frame f_014 vs f_015 show the pill+chip one position left, then one position right, panel clock 03:14:00 in both. This is an investigation-dwell scrub re-target (544→636 ≈ 27 s of incident time) executed as an instant `scrubTo`, not a glide. It is 6.6× smaller than Loop 9's teleport and it is not the headline transition — but it is a real hard cut in the clip, and the note does not mention it. For a 9 it is tolerable (as Loop 9's much larger teleport was); for 9.5 the dwell re-targets need the same glide treatment as the fix-application one.
- **Clip opens inside the incident — MET.** Frame 1 (t=0): control panel already running ("200 lines → 3 causes", PAGER — INC-4815, "200 log lines · 03:14 UTC", "RUN INVESTIGATION"), timeline with wash + pill at 1983, no STAGE SPIKE panel anywhere. Loop 9's presentation wart is fixed.

### 4. The investigation — unchanged, and that is the 9.0 ceiling's other half

- **Held from Loop 9:** AgentLiveStrip steps 2–3 mid ("PULLED — L055 was C3's evidence, not C1's. C3 reduced to 1.0%." / "TESTED — C2's evidence is real but weak: 4 lines, and db stayed ok.") and 7–8 done ("VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21." / "CONCLUDED — Investigation complete."); C1 "#1 Payment gateway timeout 87.5%", GRAB + REJECT visible mid ("✓12 · ✕0"), "✓48 · ✕2" + evidence line done; closing frame "FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision"; strip 0 white px in both frames (old strip region 1053–1136 × 1703–1719, measured).
- **No new conceptual execution.** The full 8-step trace is still below the fold (steps 1, 4, 5, 6 invisible in either still — same as Loop 9). There is still no live rival-elimination display (C2/C3 being crossed out as their evidence fails). Loop 9's 9.0 was priced as "execution now matches a concept that was already strong, not because the concept grew" — Loop 10 the *timeline* concept grew, but the *investigation* concept did not. That is the second reason the score stops at 9.0: above 9 needs something new in the investigation itself, and nothing here attempted it.

### 5. Wash seams — the new design's own visible artefact (and a correction)

- **Seams are real, structural, and visible at 1× in the mid frame.** In the above-line wash band (y1655–1680), the red-excess column profile has sharp step edges (|Δ|>10) at x≈806, 867, 923/925, 1274/1276, 1332/1335, 1453, 1565–1570, 1623/1624, 1687/1688, 1746/1747 — spacing ~57–64 px, and the FFT's dominant period is **58.8 px**, matching a 32-slot pool over the ~1,900 px line. I can see the vertical divisions in the wash in the rendered mid frame at normal scale, and they are unmistakable in the zoomed pill crop. The note is honest that they are structural (one shared mesh per slot, opacity steps) and unfixed. This is the one place where the built wash falls short of the concept render (a radial glow has no seams by construction) — and it sits in the exact element that replaced the bar, so a stills judge meets it immediately.
- **Correction — the done-frame wash is NOT fainter.** The parent's 687 vs 1,609 red-threshold count is a threshold artefact. Measured properly (red-excess mean over the fault span, line rows excluded): **34.93 mid vs 34.90 done**; the above-line column profiles are identical to 0.1 at every sampled x, and the seam step positions are identical in both frames. The wash does not fade on verification. Do not carry the 687/1,609 numbers forward.
- **Disc — unchanged, still in-frame.** Grey 138–152 in bbox 1077–1128 × 1587–1641: **1530/2754** in both frames by my method (parent: 1538 — ±8 px method noise, not a discrepancy); 0 grey at the disc's x-range strictly inside the wash band (y1659–1730) in both frames. The disc still sits directly above FAULT as a large grey circle with a white centre dot — it reads as a sofa button now that the wash is below it with a gap, but it still draws the eye first. Loop 9's caveat carries unchanged.

### 6. Nodes — the concept's quietest treatment, executed

- Nodes are tiny glass dots hanging below the line on 2 dp hairlines, name only (state word dropped from the room discs; state still in the control-panel chain row). All six names legible (pay-gw, checkout, inventory, auth, db, shipping). This is the Loop 9 fix option taken in its robust form ("drop the second lines") and it matches Concept 3's quietest node treatment. It is a genuine simplification of the frame, and it contributes to the Hairline reading as a redesign rather than a reskin. (Node legibility at native scale is Polish's call, not mine.)

## Loop 9's three conditions for beyond-9, re-scored for Build 18

| Loop 9 condition for Innovation >9 | Build 18 |
|---|---|
| Glide the fix-application re-target | **MET** — 973→2060 monotonic ramp, steps 44–78 px/0.25 s, no teleport (§3) ✓ |
| Close the ~83 px pill/label gaps or tether them | **MET, strongest form** — pill IS the playhead, chip tethered 9 px from its edge (§2) ✓ |
| New conceptual execution, not defect-removal | **NOT attempted** — investigation unchanged, trace still below fold (§4) ✗ |

## Corrections to the brief's / note's numbers

1. **Done wash NOT fainter.** Red-excess mean 34.93 (mid) vs 34.90 (done); profiles identical to 0.1. The parent's 687 vs 1,609 count is a threshold artefact — do not repeat it.
2. **Disc grey 1530, not 1538** (my method; ±8 px method noise). Bbox area is 2754 px (51×54), as the note has it.
3. **"Largest single-frame jump 167 px at t=7.5 s" (note) is a per-0.25 s step, not per video frame.** At native fps the fast glide's largest step is −102 px (t=6.18 s) inside a continuous ramp. **And the note misses a real single-frame jump: +92 px at t≈13.07→13.12 s** (544 stable 14 frames → 636 stable, no intermediates, visually confirmed).
4. **Line contrast is stronger than the note's +86–125** by my background windows: line mean 207, delta +116 to +155 at six sampled x. The line is uniformly bright; the note's numbers are conservative, not wrong.
5. **Pill size (unstated in the note): 51×18 px**, far smaller than Concept 3's 23 px-radius frosted capsule — the built pill is a flat paper capsule, not the render's frosted one. Chip gap 9 px (note: "tethered" — confirmed and measured).
6. **Confirmed as stated:** APK md5 + 13,157,560 bytes; clip 39.35 s / 20,910,084 bytes / md5 `8440a81c…`; strip 0 both frames; FAULT 112 red px both frames; line y1685–1690; disc 0 grey in the wash band at its x-range; clip opens inside the incident; re-target ramp 973→2061 with steps 45–80 px/0.25 s (mine: 44–78, mean 57.2).

## What would get beyond 9 (achievable on this architecture)

1. **Seamless wash.** Replace the 32-slot stepped opacity with a continuous gradient (single mesh / per-pixel falloff). This is the one visible artefact in the new design's centrepiece; removing it is the single highest-leverage Innovation step, and it is a material change, not a room rebuild.
2. **Glide every scrub re-target, not just the fix-application one.** The t≈13.1 s +92 px dwell jump is the same `scrubTo`-vs-glide issue in miniature — route investigation re-targets through the same `smoothScrubTo` path. One animation change, same as the one already shipped.
3. **New conceptual execution in the investigation.** The full 8-step trace visible, or a live rival-elimination display (C2/C3 crossed out as their evidence fails). This is what Loop 9 named as the price of >9, and it is still unattempted. Any one of (1)+(2) together, or (3) alone, would put 9.5 in reach; all three would argue it strongly.
4. **10/10 is not achievable on this architecture.** It would need a new investigation concept (not just a new timeline), and the frontal-cone room still caps what the concept can be — the Spatial judge's ceiling argument applies to Innovation at the top end too.

## Carried total

- **Innovation (binding): 9.0.** Spatial (carried): 8.0 — Loop 9 value; the Hairline does not change the frontal-cone architecture. Technical (carried): 9.0 — Loop 9 value. Polish (carried): 8.5 — Loop 9 value.
- **Carried total: 34.5/40** (9.0 + 8.0 + 9.0 + 8.5).

## Evidence files

- Report: `council-loops/loop-10/judge-innovation.md` (this file)
- Scratch evidence in `council-loops/loop-10/scratch/`: `pill-mid.png`, `pill-done.png` (2× pill crops); `clip_f0.png`, `clip_f20s.png` (clip frame checks); `t13/f_*.png` (32 native-fps frames across the t≈13.1 jump); `t58/f_*.png` (67 native-fps frames across the fast glide).
- Measurement scripts: `/tmp/innov10.py`, `/tmp/innov10b.py`, `/tmp/innov10c.py`, `/tmp/innov10d.py` (ephemeral; key numbers reproduced in this report).
