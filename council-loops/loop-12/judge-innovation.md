# Loop 12 — Innovation Judge Report (Build 20, Legibility Round)

- **Judge:** Innovation (same judge as Loop 11; carried findings re-tested, not assumed)
- **Build:** 20, fix-round APK only, md5 `be7aefdedab82ab3ab874a2616eb4712` — **verified by md5sum against the copy** at `council-loops/loop-11/war-room-build20-clean-debug.apk` (13,286,122 bytes as claimed). 156 `@Test` annotations counted by grep across the test files (sums to 156, incl. `TimelineTest` 28 and `ChipFlipDurationTest` 1); the pass-as-run is unverified, as in every loop. The superseded first Build 20 APK (`cbe90fe2…`) was not judged.
- **Frames judged (read directly, 2160×2158 native, pixel-measured with PIL/numpy, and viewed):** `b20-mid.png` (03:14:16) and `b20-done.png` (03:21:30) in `~/workspace/pico-mac/`, md5 `83974732…` / `3bd688ce…` — both match the note exactly. Compared against `b19-mid.png` / `b19-done.png` where a before/after claim matters.
- **Clip judged:** `b20-glide.mp4` (md5 `320782ad…`, 44.385 s, 874 frames, 19.69 fps, 23,047,948 bytes, verified by ffprobe/md5) — **tracked frame-by-frame, all 874 frames**, streamed through ffmpeg as a y1600–1820 band and measured in memory (pill-paper run below the line, strict-red chip run, every frame; no frame stored). Full frames viewed at f0, f2, t≈3 s, plus both stills.
- **Method note:** every render claim in the coordinator's note was re-measured; its numbers hold except where listed under Corrections — the two that matter are FAULT's red count and the disc clearance. Code claims below are source-verified with file + line cites from the VM copy at `spike-build/war-room/`.

## Score

| Criterion | Loop 11 | **Loop 12 (this judge)** |
|---|---|---|
| **Innovation (binding)** | 9.0 | **9.0 — 9/10 MET and HELD** |
| Spatial (carried) | 8.5 | 8.5 |
| Technical (carried) | 9.0 | 9.0 |
| Polish (carried) | 9.0 | 9.0 |
| **Total /40** | 35.5 (composition) | **35.5 carried** |

**9/10 IS met and held — on slightly stronger foundations than Loop 11, but not exceeded.** This was a legibility round, not a concept round, and it scores exactly as such:

1. **Neither 9.5 path item was attempted (§4).** No full trace, no live rival-elimination display. The binding constraint from Loop 11 is untouched, by design.
2. **The legibility growth helps the arc read, but does not extend it (§5).** The investigation's labels are now readable at 1× (nodes 7→~11 px glyphs, FAULT 8→11 px, ticks backed, mid #2 mirror 802→301 px wide), and the clip now opens at the raw-material beginning instead of mid-incident. The arc is easier to follow; it is not a longer or more complete arc — still 2 of 8 trace rows, still no in-room elimination.
3. **The chip flip still pops — and my full-frame track finds it pops FIVE times, not once (§3).** The 700 ms lengthening did not work: zero intermediate chip positions in any of the 874 frames, across two glide windows. The "make the flip slide" item is now proven to need a different fix, not a longer duration.
4. **Two small regressions, neither score-moving (§6–§7):** the disc now overlaps the wash band's top by ~18 px in this boot (B19: 0 grey in band), and the clip opens on the previous run's stale verdict numbers for ~3 s. Both read as environment/continuity, not concept damage.

## 1. The seamless wash — held, with the attribution re-proven

- **Seams are still gone.** Red-excess rows, x600–1700, both frames: y1665 max|Δ| **5**, steps>10 **0**, p95 **1.0**; y1710 max|Δ| **3**, steps>10 **0**. Same as B19 (max|Δ| 4–6.5, steps>10: 0). No vertical divisions visible at native scale in either frame.
- **The y1675/y1680 mid-frame steps are the button, not seams — attribution confirmed, x-range now exact.** y1675 has 5 steps>10, all at **x1083–1122**; y1680 has 3, at **x1089–1117**. That is the grey sofa button's edge crossing the wash rows (button x1078–1128, §6). y1700's 7 steps>10 sit at **x633–640 and x725–727** — the pill/chip edges. Away from button/pill/chip there are zero steps>10 on every wash row, in both frames.
- **Code unchanged in this respect** (one plane + one gradient texture, Loop 11 §1 cites stand). The legibility round touched nothing in the wash path, and the pixels confirm nothing in it regressed.

## 2. The glides are smooth ramps, no teleport — re-proven for B20

- **Fast TestRival glide (f128–198, t≈6.5–10.1 s):** pill centre 2060 → 612, **monotonic decreasing** with an intermediate position in every distinct frame; largest genuine per-frame step **92 px** (f128), then 27–91 px steps, all same-direction. No vanish/reappear; every frame has a pill.
- **Re-target glide (f362–481, t≈18.4–24.5 s):** pill centre 585 → 2058, **monotonic increasing**, steps 27–65 px, intermediates throughout. No teleport.
- **The +92 px pop is a detector artefact — confirmed a third time, in B20's own clip.** Pill tracked every native frame t=12.0–14.65 s: 602 → 545, monotonic in **0–7 px steps**, largest step 7 px. At f290→f291 the red chip vanishes and the pill run's centre shifts 544 → 655 — the paper↔red chip swap (paper chip appears beside the pill, merged blob), pill unmoved. Same mechanism as B19 f207→f208, same conclusion: no pill pop exists.
- **Tracker-artefact flag (do NOT carry as a finding):** my raw track shows pill "jumps" of +990/−1181/+834/−733 px at f185–188 and f403–411. These are the **right-tick paper pill (x1960–2010)** being mistaken for the playhead pill when the playhead nears the right end — the widest-bright-run rule locks onto the tick pill. The chip track is continuous through both windows and the pill reappears on its glide line immediately after. Genuine max pill step is 92 px (§2, first bullet).

## 3. The chip side-flip — code slides for 700 ms, clip pops five times

- **Five single-frame side swaps, zero intermediate frames.** Full 874-frame track (pill centre vs red-chip centre, offsets in px):
  - Fast glide: chip LEFT f168–176 (offset ≈ −81) → **RIGHT f177–179 (+83)** → **LEFT f180–187 (−69)** → **RIGHT f188 onward (+73)**. Swaps at f177, f180, f188.
  - Re-target glide: chip RIGHT f389–398 (offset ≈ +88) → **LEFT f399 (−89)** → **RIGHT f400–402 (+90)**. Swaps at f399, f400.
  - At every swap the chip is fully on one side in one frame and fully on the other in the next. A mid-flip frame would show the chip centred on the pill (it is z-nudged +0.01 m in front mid-flip, `RoomUiState.kt:1090`); **zero such frames exist in either window**. Settled offsets are ±69–90 px; no frame shows an offset near 0.
- **The note's flip description is confirmed in substance and understated in count.** The note's "five distinct frames … fully LEFT then fully RIGHT, no intermediate position" matches the first fast-glide swap; my per-frame track finds the chip actually swaps sides three times in that window and twice more in the re-target window. The 700 ms slide (`CHIP_FLIP_MS = 700`, `WarRoomPanel.kt:502`; driver `:526–541`; `animateFraction` 16 ms loop `:728–737`; smoothstep lerp `RoomUiState.kt:1076–1078`) is real code and unit-tested — and it produces **no** intermediate rendered position, same as the 300 ms version did in B19 (which popped twice). Lengthening the duration did not work.
- **Why it still doesn't render — the band is mostly static.** Only **214 of 874 band frames are unique (24.5%)**, i.e. ~4.8 distinct fps in the timeline band. A 700 ms slide should still span ~3 distinct frames at that rate — yet none shows an intermediate chip position. The intermediate states never reach the presented frames. This is now a presentation-path question, not a duration question (the note's open question: whether the SpatialView `update` re-runs on chipFlipT-driven version bumps at presentation rate). "The flip now slides" must NOT be carried as a rendered fact.
- **Innovation weight:** the same as Loop 11, slightly heavier. The flip is a label chip, not the playhead, and the glides themselves are smooth — but the clip now contains five visible pops where B19 had two, all in the agent's presentation of its own movement. "Jump-free clip" — half of Loop 10's stated 9.5 condition — is further from true, not closer.

## 4. The investigation — unchanged, and that is still the binding constraint

- **Held from Loop 11, verified in the pixels:** AgentLiveStrip shows steps **2–3 mid** ("PULLED — L055 was C3's evidence, not C1's. C3 reduced to 1.0%." / "TESTED — C2's evidence is real but weak: 4 lines, and db stayed ok.") and **7–8 done** ("VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21." / "CONCLUDED — Investigation complete."); C1 "#1 Payment gateway timeout 87.5%", GRAB + REJECT visible mid, "✓48 · ✕2" + evidence line done; closing frame "FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision"; strip 0 white px in done; line bright full-width (mid x148–2052, 1806 bright px at y1687; done x148–2093, 1933 bright px); clip runs 44.39 s to FIX VERIFIED.
- **No new conceptual execution — confirmed in code, not just in the frames.** `AgentLiveStrip` renders `ui.agentSteps.takeLast(2)` (`WarRoomPanel.kt:685`) — two rows by construction, six rows below the fold. A grep for a trace rail / rival-elimination display surface finds nothing new (only `AgentInvestigator.kt`, the agent logic itself, mentions rivals). The "crossed 2 of 6" → "crossed 3 of 6" progression is panel text only; C2/C3 are crossed out only as small dimmed closing cards, never as a visible in-room elimination while their evidence fails.

### Does the clip read as an agent reasoning, or a canned animation?

As in Loop 11: an agent reasoning **in fragments, with a better opening**. What changed for the arc is the beginning: B19 opened mid-incident; B20 opens on the raw material — the pager ("200 log lines · 03:14 UTC", 105 lines counting down to 87 by f2, log lines L045–L100 visible) — and then the agent starts, scrubs to a rival, dwells while the strip reports PULLED/TESTED, glides to the fix and verifies. Sense → test → revise → conclude is legible in the strip text and in the pill's purposeful movement, and now the viewer also sees what the agent started from. But the viewer still never sees the whole reasoning: only 2 of 8 trace rows are above the fold at any moment, and the rival elimination — the most legible possible proof that the agent weighed alternatives — still happens off-screen in text. That caps the innovation reading exactly where Loop 11 put it.

## 5. Does the legibility growth change how the investigation reads? — yes, at the margins

Measured myself (connected-component method, as in audit-typography; chip bboxes from paper-blob detection):

| Element | B19 | **B20** | Note's claim |
|---|---|---|---|
| pay-gw chip | 47×16, glyphs 7 px | **65×21, glyphs ~11 px** | 65×21, 8–9 px ✓/≈ |
| inventory chip | 55×16 | **78×21** | 79×21 ✓ |
| checkout chip | 55×16 | **77×20, glyphs 10 px** | 77×20 ✓ |
| auth / db / shipping chips | 14 px tall | **44×17 / 34×17 / 70×17** | ✓ |
| Ticks | no backing, 7 px on wood | **paper pills 35×17 / 53×17, glyphs 8–9 px** | ✓ |
| Pill time | 6 px | **11–12 px** | ~11 px ✓ |
| FAULT | 112 strict-red px, glyphs 8 px | **145 strict-red px, glyphs 11 px, x1135–1180** | 234 px ✗ (§8.1) |
| Mid #2 mirror | 800×61 px slab | **301×59 px** (shrink-to-fit worked) | 304×63 ✓ |
| Paper | 80% glass, median RGB ~224 | **opaque paper, median RGB 243/239/231** | ✓ |

- The 12 px glyph target is **not met** for nodes (11 px max) or ticks (8–9 px) — but the growth is real (+3–4 px), the ink-on-opaque-paper contrast is visibly higher, and at 1× the six node labels, both ticks and FAULT now decode where B19's were pale smears. Viewed at native scale, `pay-gw`, `checkout`, `inventory`, `03:12`, `03:21:30` and `FAULT` all read; `auth`/`db`/`shipping` remain small (14–17 px chips) but legible as labels with their coloured icons.
- **Innovation effect:** the rivals' names are now readable on the timeline itself, so the "which cause is being tested" question a viewer asks during the scrub has an on-screen answer — in B19 it did not. FAULT now names the fault span in 11 px caps instead of an 8 px smear. The mid #2 mirror no longer wastes 800 px on a near-empty slab, so the closing state reads as three comparable verdicts rather than one slab plus two cards. These are presentation gains to the same investigation, not a new investigative surface. They make the arc easier to follow; they do not make it longer or more complete.

## 6. The disc — new overlap with the wash band (correction to the note)

- **The note's "~12 px clear" is wrong.** The grey sofa button is one connected component, **x1078–1128, y1632–1683** (1,973 px), in both frames. Its bottom edge is **y1683**, not ~1668. The wash's upper ramp is already strong at y1670–1675 (red-excess 40–58 at x1000/x1500), so the button overlaps the wash band's top by **~18 px** — 764 grey px strictly inside y1663–1721 at x950–1250, and the y1675/y1680 wash-row steps (§1) are its edge. B19's button ended at y1638 with **0 grey px** in the band and ~27 px clear.
- **Weight:** small, and not a design defect — the button is room furniture, its position is boot-dependent (this boot's geometry puts it lower), and in the stills it reads as a sofa button sitting in front of the glow, not as a timeline glitch. But the direction is a regression against B19, and the clearance claim must not be carried forward. It does not threaten the 9.0: the wash itself is seamless, and nothing about the investigation changes.

## 7. The clip opening — timeline on screen at frame 0, but on stale state (new wart)

- **Confirmed:** frame 0 shows the timeline on screen (line y1687, pill at the right end, nodes, FAULT, closing mirrors) and frame 2 is near-identical — the B19 f0–f1 pop wart is gone, by recording discipline as the note says.
- **New wart the note does not mention:** frame 0 is the **pre-run pager state with the previous run's verdict still showing** — "crossed 3 of 6", closing mirrors #2 "Database connection pool exhausted **10.9%**" and #3 "Bad deploy v2.14.3 **6.2%**", clock 03:21:30, "all recovered" tick label. The new run only starts after ~1.5–3 s (at t≈3 s the panel shows #1 climbing at 82.9% toward 87.5%; the mid-run still shows #2 11.5% / #3 1.0%). So the clip's first ~3 s shows verdict numbers that the run then overwrites. For a demo video this is a small continuity defect: the opening frame asserts a conclusion the investigation has not yet reached. It is also, honestly, a slightly better arc opening than B19's mid-incident start (§4) — the viewer sees the raw logs first — but the stale numbers undercut it. Not score-moving at Innovation's level; worth one line in the Loop 13 list (reset the closing state before recording, or cut the first ~3 s).

## 8. Corrections to the brief's / note's numbers

1. **FAULT is 145 strict-red px in BOTH frames, not 234.** Loop 11's method (R>150, G<90, B<90), y1700–1850, x1000–1300: **145 px**, 8 connected clusters, x1135–1180, y1783–1793, glyphs 11 px tall. A looser threshold (R>150, G<120, B<120) gives ~244, close to the note's 234 — so 234 is a threshold artefact, not a miscount of the same thing. Either way FAULT grew from B19's 112 (strict): +33 px, glyphs 8→11 px, x-range widened 1143–1172 → 1135–1180. Direction confirmed, number corrected.
2. **Disc bottom is y1683, not ~1668; it overlaps the wash band by ~18 px, not "~12 px clear"** (§6). B19: bottom y1638, 0 grey in band.
3. **The flip swaps sides five times, not once, in the clip** (§3: f177, f180, f188 fast glide; f399, f400 re-target). The note's "no intermediate position" is confirmed; its five-sample description understates the swap count.
4. **Clip opening is pre-run with stale verdict state for ~3 s** (§7), not simply "inside the incident" — the timeline is on screen at f0 (confirmed), but the panel shows the previous run's numbers until the new run starts.
5. **Confirmed as stated:** wash seamless (steps only at button x1083–1122 and pill/chip x633–640/x725–727); line x148–2052 mid / x148–2093 done; mid #2 mirror 301×59 (note 304×63, threshold noise); node/tick/pill sizes per §5; clip 44.385 s / 23,047,948 bytes; APK md5 + 13,286,122 bytes; frame md5s match the note.
6. **Band-frame duplication is heavier than B19:** 214 unique of 874 band frames (24.5% unique, ~4.8 distinct fps in the band). This is the mechanism that swallows the 700 ms flip — and the fact that no intermediate chip position appears even at ~3 distinct frames per slide is the evidence the intermediate states never reach the presented frames.

## Loop 11's three conditions for beyond-9, re-scored for Build 20

| Loop 11 condition for Innovation >9 | Build 20 |
|---|---|
| Seamless wash | **MET, held** — seams still gone (§1) ✓ |
| Glided dwell re-targets | **DISSOLVED, re-confirmed** — no dwell re-target existed; the +92 px pop is a detector artefact, third confirmation (§2) ○ |
| New conceptual execution, not defect-removal | **NOT attempted** — trace still `takeLast(2)`, no live rival-elimination display (§4) ✗ |

## What would get beyond 9 (achievable on this architecture)

Unchanged from Loop 11, with one correction to the flip item:

1. **One new investigative surface — the binding constraint.** Either (a) the full 8-step trace visible — a compact trace rail or a second strip row so the whole sense → test → revise → conclude arc is on screen at once (currently `takeLast(2)`, `WarRoomPanel.kt:685`); or (b) a live rival-elimination display — C2/C3 crossed out in the room as their evidence fails, reusing the state the panel already tracks ("crossed 2 of 6" → "crossed 3 of 6"). Both are layout/state-presentation changes on existing data; neither needs a room rebuild, a new investigation concept, or new agent logic. Either one alone would put 9.5 in reach now that the wash is seamless and the labels are legible; both would argue it strongly.
2. **Make the chip flip survive the render cadence — but NOT by lengthening it again.** 300 ms → 700 ms changed nothing in the render (B19: two pops; B20: five pops, zero intermediate frames). The fix is to find why the intermediate states never present — whether the SpatialView `update` re-runs on chipFlipT-driven version bumps at presentation rate — and pixel-verify an intermediate frame in a clip, not just unit-test the driver. Until a clip shows one, "the flip slides" stays unproven.
3. **10/10 is not achievable on this architecture.** It would need a new investigation concept, not just a new surface for the existing one.

## Carried total

- **Innovation (binding): 9.0.** Spatial (carried): 8.5 — Loop 11 value. Technical (carried): 9.0 — Loop 11 value. Polish (carried): 9.0 — Loop 11 value. I have no evidence to carry any of the other three differently; their own Loop 12 judges score them.
- **Carried total: 35.5/40** (9.0 + 8.5 + 9.0 + 9.0 = 35.5).

## Evidence files

- Report: `council-loops/loop-12/judge-innovation.md` (this file)
- Scratch evidence in `council-loops/loop-12/scratch-innovation/`: `b20-pill-chip-track.json` (per-frame pill/chip runs, all 874 clip frames), `clip-f0.jpg`, `clip-f2.jpg`, `clip-t3.jpg`, `clip-t25.jpg` (clip opening / early-run frames)
- Measurement scripts: `/tmp/innov12.py`, `/tmp/innov12b.py`, `/tmp/innov12c.py`, `/tmp/innov12d.py`, `/tmp/innov12clip2.py`, `/tmp/innov12clip3.py`, `/tmp/innov12e.py`, `/tmp/innov12f.py`, `/tmp/innov12g.py` (ephemeral; key numbers reproduced in this report)
