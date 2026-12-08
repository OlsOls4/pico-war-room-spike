# Loop 13 — Innovation Judge Report (Build 21, Full-Trace Round)

- **Judge:** Innovation (fresh judge; judged no earlier loop)
- **Build:** 21, APK md5 `1eae64cef9b0bc2c15ef88662165ea49` — **verified by md5sum against the copy** at `council-loops/loop-12/war-room-build21-clean-debug.apk` (13,286,625 bytes as claimed). 159 `@Test` annotations counted by grep across the VM test sources (sums to 159); the pass-as-run is unverified, as in every loop.
- **Frames judged (read directly, 2160×2158 native, pixel-measured with PIL/numpy, and viewed):** `b21-mid.png` (03:14:14 CONFIRMING) and `b21-done.png` (03:21:30), md5 `7273aeaf…` / `a20a1974…` — both match the note exactly. Compared against `b20-mid.png` / `b20-done.png` where a before/after claim matters.
- **Clip judged:** `b21-glide.mp4` (md5 `a9e67aa3…`, 44.57 s, 1301 frames, 29.19 fps, 30,027,215 bytes, verified by ffprobe/md5) — strip region sampled at 1 fps (45 frames, row-counted), timeline band streamed frame-by-frame for the pill/chip track, plus 8 band crops viewed directly and frame 0 viewed in full.
- **Method note:** every render claim in the coordinator's note was re-measured; its numbers hold except where listed under Corrections. The parent's own live verification is PENDING (the Mac went to sleep mid-run); 0 FATALs / run-to-completion is the coordinator's live-verification report, not the parent's. The flip race fix is NOT scored here (Polish/Technical own it); only the glides' smoothness as part of the arc's readability, per the brief.

## Score

| Criterion | Loop 12 | **Loop 13 (this judge)** |
|---|---|---|
| **Innovation (binding)** | 9.0 | **9.5 — 9/10 MET, 9.5 MET** |
| Spatial (carried) | 8.5 | 8.5 |
| Technical (carried) | 9.0 | 9.0 |
| Polish (carried) | 9.0 | 9.0 |
| **Total /40** | 35.5 (composition) | **36.0 carried** |

**9/10 IS met and 9.5 IS met.** Loop 12's binding constraint is gone: the full 8-step trace is visible above the fold, legible at 1×, untruncated, and it shows the agent weighing alternatives — not just outcomes. The decision panel's one residual risk (single-line truncated conclusions reading as fragments) is refuted in fact: no row is truncated at all. The regression (panel #1 card cut in the done frame) is real, measured, and does not cost the arc — the verdict is carried in full by the room, and the cut is in the control panel, not the judged room content, exactly the trade the panel accepted.

## 1. The full trace — landed, whole, and legible (§ the 9.5 condition)

Done frame, strip region (panel x300–1800, header + rows by dark-ink row profile, lum<130):

| Row | y-band | x-range | Text (read at 1×, confirmed in the 2× crop) |
|---|---|---|---|
| header | 1200–1209 | — | AGENT — LIVE |
| 1 | 1223–1233 | 300–879 | 1. 03:21:30 SENSE — Working hypothesis: C1. |
| 2 | 1246–1256 | 300–900 | 2. 03:21:30 PULLED — L055 was C3's evidence, not C1's. C3 reduced to 1.0%. |
| 3 | 1270–1279 | 300–871 | 3. 03:14:20 TESTED — C2's evidence is real but weak: 4 lines, and db stayed ok. |
| 4 | 1293–1303 | 300–833 | 4. 03:14:00 SCRUBBED — Causal order confirms C1: fault started at pay-gw. |
| 5 | 1317–1326 | 300–816 | 5. 03:14:00 TESTED — The spike is real and attributed to C1's patterns. |
| 6 | 1340–1349 | 300–842 | 6. 03:14:00 GRABBED — Root cause: Payment gateway timeout (C1). |
| 7 | 1363–1373 | 300–685 | 7. 03:21:30 VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21. |
| 8 | ~1386–1396 | — | 8. 03:21:30 CONCLUDED — Investigation complete. |

- **All 8 rows SENSE → CONCLUDED, above the fold, with clocks and conclusions.** Row pitch ~23–24 px, glyphs 10–11 px, dark ink on cream; I read every row in the full frame at native scale and again in the 2× crop. Total strip height ~173 px (rows y1223–1396), matching the note's "≈170 px".
- **Zero truncation.** The widest row ends at x900; ~700 px of panel width sits empty to its right. No ellipsis anywhere. The Loop 13 decision panel's residual risk — "8 single-line truncated conclusions may still read as fragments if the conclusions alone don't carry the reasoning" — does not materialise: the conclusions are complete sentences, and they carry the reasoning.
- **Mid frame: 3 rows, accumulating as designed** (rows 1–3, same y-bands and text as above; #1 card fully visible below them — see §3).

## 2. Does it read as an agent weighing alternatives, or as fragments?

As an agent reasoning — this time the whole of it. The arc, in order:

1. **Hypothesis** (SENSE — working hypothesis C1).
2. **First revision, against a rival** (PULLED — L055 was C3's evidence, not C1's; C3 reduced to 1.0%). The viewer sees a rival *lose on evidence*, with the evidence named (L055) and the consequence quantified.
3. **Second rival tested and kept weak** (TESTED — C2's evidence is real but weak: 4 lines, db stayed ok). C2 is not dismissed; it is weighed and found wanting — the distinction between "real but weak" and "wrong" is exactly the weighing.
4. **Double confirmation of C1** (SCRUBBED — causal order confirms C1; TESTED — the spike is real and attributed to C1's patterns). Two independent confirmations, different kinds (order, pattern).
5. **Commitment and proof** (GRABBED — root cause; VERIFIED — fix verified; CONCLUDED).

That is sense → test → revise → conclude with two hypothesis revisions visible on screen, where Loop 12 had only the last two rows and the revisions happened off-screen in text. The verbs + conclusions carry the reasoning; the evidence line stays one scroll away in the panel, as specified, and is not needed to follow the arc. The one channel that does *not* cohere is the clocks (§4) — a blemish, not a break, because the numbers + verbs carry the order.

**Accumulation in the clip (1 fps strip census, header + rows):** 0 rows t=0–1 s, 2 rows t=2–5 s, 3 rows t=6–10 s, 4 rows t=11 s, 5 rows t=12 s, 6 rows t=13–20 s, 7 rows t=21 s, **8 rows t=22–44 s (stable to the end)**. The trace grows during the run and the full arc is on screen for the final ~22 s. The mid still's 3 rows at ~15 s and the clip's 6 rows at t=15 s are different runs progressing at different rates; both show accumulation as designed.

## 3. The regression — panel #1 card cut in the done frame: real, measured, does not cost the arc

- **Confirmed.** B21 done: the panel's #1 card is sliced at the panel bottom (cream column x1000 ends y1564); the "87.5%" is half-cut and the tally/evidence line are below the visible window. Red px in the panel-bottom region (y1440–1570, x300–900): **1,146 px, y1480–1563** — the card's red bar and GRABBED text are gone. B20 done, same region: **10,291 red px, y1453–1503** — the full card (✓48·✕2 + evidence). The 8-row strip pushes the card down ~114 px, as the note says.
- **Why it does not cost Innovation 9.5:**
  - The **room's** closing frame is complete: closing #1 mirror "#1 Payment gateway timeout 87.5%" fully visible bottom-left, closing #2 (11.5%) and #3 (1.0%) visible, done bar "FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision" visible. The verdict the card carries is redundantly on screen in the judged room content.
  - The cut exists **only in the done frame, only in the control panel**: in the mid frame the panel's #1 card is fully visible (✓8·✕0 + evidence line + GRAB/REJECT), and the panel scrolls, so the content exists one scroll down — it is hidden, not absent.
  - The council panel anticipated this exact trade ("panel crowding: 8 rows push the panel's cause cards further down the scroll… the panel cards are the control UI, not the judged room content") and accepted it. The trade bought the whole arc; it cost a duplicated verdict line in one still's control panel. That is the right trade for Innovation, and the right one to have made explicitly.
  - It is still a defect, and it belongs on the Loop 14 list as a panel-layout item (e.g. a shorter card or a scroll position that keeps #1 visible at done) — but it is a Polish/control-UI defect, not a hole in the investigation, and I do not dock Innovation for it.

## 4. Glides smooth, no teleport — re-proven; the +92 px pop is a detector artefact, fourth confirmation

- **Fast glide:** red-chip centre every 30 frames f90–f300: 1822.5 → 1375.5 → 951.5 → 716.0 → (flip window) → 679.5 → 659.5 → 639.5 — monotonic decreasing with intermediates throughout. Pill centres match (1957 → 1458.5 → 1026.5 → 634 → 596.5 → 576 → 556.5).
- **Re-target glide:** chip f450–f630: 893.5 → 1201.5 → 1245.0 → 1483.0 → 1713.5 → 1939.5 → 1972.0 — monotonic increasing; pill 804.5 → 985.5 → 1332.5 → 1571 → 1803 → 2011 → 2060.
- **The +92 px pop window (t≈12–14 s): no pop.** Eight band crops viewed directly (f350, f379, f409, f439, f500, f515, f530, f545): the pill is present in every one. In the dwell window it sits at ~x850 in f350, f379 and f409 — stationary within ~±20 px, "03:14:00 / wavefront: checkout". In the re-target window it moves in small smooth steps (~3–5 px/frame: f500→f515→f530→f545 centres ≈1420→1500→1550→1620). No vanish/reappear anywhere.
- **Tracker-artefact flag (do NOT carry as findings):** my raw per-frame pill track shows "steps" up to 324.5 px (f533) and offset sign changes at f507/f514/f534. These are the known tick-pill misread (Loop 12 Innovation §2): while the chip straddles the playhead pill mid-flip the pill's paper run is covered, and the tracker locks onto the right tick pill (x~1997). The contact sheet refutes them directly — the pill is present and ~70 px apart between f530 and f545, so no 324 px jump occurred. My tracker's None values at f330–420 are the same class: during the dwell the chip beside the pill is the paper "wavefront: checkout" label, not red, so the red-chip detector finds nothing — the pill itself is visible and still in all three sampled frames.
- **Clip opening:** frame 0 shows the timeline on screen (line y1685, 1,454 bright px; pill at the right end) — but on the **pre-agent verdict state**, as the note says: #1 82.9%, #2 10.9%, #3 6.2% in the room mirrors, "crossed 3 of 6", clock 03:21:30, "all recovered", strip empty (0 rows at t=0–1 s). This is the app's fresh state, not a leftover run — but the opening frame still asserts a verdict the investigation has not yet reached. Same wart class as Loop 12, unchanged in effect; the fix remains recording discipline (start after the agent begins, or trim the first ~5 s). Not score-moving: the arc that follows is the judged content.

## 5. Blemishes that remain (honest, not 9.5-blockers)

1. **The clock column is non-monotonic — the one incoherence inside the trace itself.** Rows 1–2 and 7–8 are stamped 03:21:30; rows 3–6 are stamped 03:14:xx. The stamp is evidently the scrub cursor at append time (the cursor starts at REST = 03:21:30, scrubs back to 03:14 for the middle steps, returns to 03:21:30 to verify), not the investigation's logical time — so SENSE, the first step, is stamped at the end time. A viewer who reads the clocks sees the investigation begin at 03:21:30. The numbered verbs carry the order, so the arc still reads on first viewing; this is a second-look blemish. Fix (Loop 14, small): stamp each step with the investigation time it concerns (or the clock at the scrub position the step is about), so the column reads 03:14 → 03:21 in step order.
2. **Rival elimination (b) still absent** — no in-room elimination display; C2/C3 lose only in the trace text and as dimmed closing cards. The trace shows the weighing in words; (b) would show it in the room. Kept as the possible second surface.
3. **Disc still overlaps the wash** in these frames (grey button bottom y1683, line y1685 — seen in the full frames and the band crops). Boot geometry, carried from Loop 12, not scored here.
4. **Clip opening** still asserts the pre-agent verdict for ~2 s (§4) — recording discipline, not code.

## 6. Corrections to the brief's / note's numbers

1. **Strip height is ~173 px of rows** (y1223–1396), not "≈170 px" only in the loose sense — the note's figure holds.
2. **Mid-frame row count is 3 at ~15 s in the still, but the clip reaches 6 rows by t=13 s** — different runs progress at different rates; the still and the clip are not the same run's timeline. No contradiction; accumulation is confirmed in both.
3. **Confirmed as stated:** APK md5 + 13,286,625 bytes; frame md5s; clip 44.57 s / 1301 frames / 30,027,215 bytes; 159 `@Test` annotations (counted); line y1685 bright full-width; strip 0 in the old strip box (no garble near the line in the done frame — verified by eye in the full frame); C1 budget holds in mid (✓8·✕0 + evidence + GRAB/REJECT) and in the room at done; disc bottom y1683 overlapping the wash ~17 px (note's figure, reproduced by eye); clip opens on the timeline at frame 0.

## Loop 12's 9.5 path, re-scored for Build 21

| Loop 12 condition for Innovation 9.5 | Build 21 |
|---|---|
| (a) the full 8-step trace visible | **MET, completely** — all 8 rows above the fold at done, legible at 1×, zero truncation, conclusions carry the reasoning, accumulating live in the clip (§1–§2) ✓ |
| (b) a live rival-elimination display | **NOT attempted — rejected by the Loop 13 panel, kept as a second surface** (§5.2) ○ |
| Seamless wash + legible labels (preconditions) | **Held** — carried from Loop 12; no regression in the frames judged |

## What would get beyond 9.5 (toward 10)

1. **(b) the live rival-elimination display** — the second surface the panel kept open: C2/C3 visibly eliminated in the room as their evidence fails, reusing the elimination the trace already proves in text. With (a) landed, (b) is the remaining new-surface work. It needs the invented elimination predicate the panel flagged (tested AND share < 5%?) — the one design question left.
2. **Clock coherence in the trace** (§5.1) — stamp steps with the investigation time they concern so the clock column reads in step order. Small, no architecture change.
3. **10/10 is not established as achievable on this architecture.** Loop 12's position stands: 10 would need a new investigation concept, not just a new surface. (a) + (b) + coherent clocks would be the complete presentation of *this* investigation; whether that closes to 10 is a Loop 14 judgement call, not something this loop can claim. The honest ceiling statement for now: **9.5 is met; 10 remains unproven, not in reach.**

## Carried total

- **Innovation (binding): 9.5.** Spatial (carried): 8.5 — Loop 12 value. Technical (carried): 9.0 — Loop 12 value. Polish (carried): 9.0 — Loop 12 value. I have no evidence to carry any of the other three differently; their own Loop 13 judges score them.
- **Carried total: 36.0/40** (9.5 + 8.5 + 9.0 + 9.0 = 36.0).

## Evidence files

- Report: `council-loops/loop-13/judge-innovation.md` (this file)
- Scratch evidence in `council-loops/loop-13/scratch-innovation/`: `b21-done-strip2x.png`, `b21-mid-strip2x.png`, `b20-done-strip2x.png` (strip crops), `b21-pill-chip-track.json` (per-frame pill/chip track, all 1301 clip frames — see the tracker-artefact flag in §4 before reusing it), `band-contact.png` + `band-f*.png` (timeline-band crops f350–f545), `clip-f0.png` (clip opening frame), `strip1fps/` (45 strip-region frames, 1 fps), `measure1.py`, `measure2.py`, `crop.py`, `clip1.py`, `clip2.py`, `clip3.py` (measurement scripts)
