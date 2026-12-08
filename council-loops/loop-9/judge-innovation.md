# Loop 9 — Innovation Judge Report (Build 17)

- **Judge:** Innovation (fresh judge; never judged this entry before, including Loops 1–8)
- **Build:** 17, APK md5 `3015d90f8a7a06e03ef310c2535f3775` — **verified by md5sum against the copy** at `council-loops/loop-8/war-room-build17-ribbon-debug.apk` (13,157,560 bytes as claimed). 146/146 tests is the implementation note's claim; as Innovation judge I did not count or run tests.
- **Frames judged (read directly, 2160×2158 native, pixel-measured with PIL/numpy):** `b17-mid.png` (03:14:14) and `b17-done.png` (03:21:30), compared against `b16-mid.png` / `b16-done.png` where a before/after claim matters.
- **Clip judged:** `b17-glide.mp4` (44.55 s, 21,004,727 bytes, 851 frames, verified by ffprobe) — **watched and measured frame-by-frame**, not taken on trust. Handle x-position measured at 2 fps across the whole clip, at 10 fps across both glides, and at 30 fps across the one jump.
- **Method note:** the parent's live verification was used as a factual base and every render claim in it was re-measured. Its numbers hold within method tolerance; the corrections are small and listed below. No code or implementation-note claim was taken on trust for any pixel claim.

## Score

| Criterion | Loop 8 | **Loop 9 (this judge)** |
|---|---|---|
| **Innovation (binding)** | 8.5 | **9.0 — 9/10 MET** |
| Spatial (carried) | 7.5 | 7.5 |
| Technical (carried) | 8.5 | 8.5 |
| Polish (carried) | 8 | 8 |
| **Total /40** | 32.5 (composition) | **33.0 carried** |

**9/10 IS met.** Loop 8 set three explicit conditions for Innovation 9, and all three are now met in substance — each verified by my own measurement, not by the note's word:

1. **Disc gone from the ribbon face** — grey 138–152 strictly inside the band: **1507 → 0 px** in both frames (band y1660–1729, full width x90–2090, 0 at the disc's x-range too). The disc now sits on the sofa with a 21 px gap, and the clip's opening empty-room frame (t=0, no app running) shows the identical disc on the bedding — it is provably room furniture, not app rendering.
2. **Pill/label tracking proven in video** — the pill/label now derive from `RAIL_Y` (they translate down with the ribbon as one unit) and the clip proves they track the handle through the scrub: at t=17.0 s the pill sits at handle +82 px, exactly its still-frame offset, and the glide frames show the label riding at the handle ("TESTING C2" at t=15.0 and t=17.0).
3. **A video clip of the glide** — supplied, and the glides are proven smooth: two monotonic eased ramps (glide 1: 2069.5 → 609 over t=13.7–17.2 s; glide 2: 1154 → 2069.5 over t=25.7–29.7 s), with the ease-in-out profile visible in the per-0.1 s steps.

This is 9.0, not higher, and the reasons are stated plainly below: one genuine teleport in the clip (+612.5 px in a single frame at t≈25.7 s), the ~83 px static pill/label gaps are unchanged, the disc still exists in-frame as a conspicuous grey circle, and there is no new conceptual execution this loop — the score rises because the execution now matches a concept that was already strong, not because the concept grew.

## The verifications

### 1. Disc off the face — REAL, verified three ways; it now reads as furniture

- **Band moved down 84 px:** B16 band y1576–1642 → B17 band y1660–1729 (row-profile method, red+green count >1500 per row, x90–2090). The note says y1659–1730; my 1 px edge difference is threshold noise (see Corrections).
- **Grey inside the band: 0 px.** B17-mid and B17-done both measure **0 grey 138–152 px** inside y1660–1729, full width and at the disc's x-range. B16 measured **1507** in the same test. Before/after: **1507 → 0**.
- **Disc still present, same place:** grey 138–152 in bbox 1077–1128 × 1587–1641 = **1596/2860 in both B17 frames** (parent's number confirmed exactly), bbox x1080–1128, y1590–1639, centre ≈ (1104, 1614) — unchanged from B16. Gap disc-bottom (1639) → band-top (1660) = **21 px**.
- **It reads as a sofa button now.** The enlarged disc crop (x1000–1200, y1520–1760) shows a grey circle with a white centre dot on grey woven upholstery, cleanly separated from the red ribbon by a band of cushion fabric — unambiguously a tufting button at that magnification. Decisively, the clip's opening frame (t=0.0 s) shows the **empty room with no app running** and the identical disc sitting on the bed — a viewer who watches the clip meets the disc as furniture before the ribbon ever appears. That is the strongest possible provenance evidence, and it is in the submitted clip itself.
- **Honest caveat (why this is 9.0 and the disc still matters):** the disc is *more* grey-visible as an object than it was on the red face — 1596 grey px vs 1507 in B16 (+89; on red, the outer ring blended with the band). In the stills it remains a large, perfectly circular grey disc with a white centre dot, dead-centre in the frame, directly above FAULT. It no longer reads as a defect *on the app*, but a stills-only judge still has to do the work of reading it as furniture, and its white centre dot still makes it look faintly like a UI button. Loop 8's condition was "disc gone from the ribbon face" — met literally and verified. The residual is a stills-reading risk, not a defect.

### 2. Smooth scrub — PROVEN: two eased ramps, plus one genuine teleport

Measured handle x (dark-red handle box, column-histogram detector, verified against the stills: 591 mid / 2070 rest):

- **Glide 1, t=13.7–17.2 s: smooth ramp, ease-in-out.** Handle 2069.5 → 609.0, monotonic decreasing across 35 consecutive 0.1 s samples; per-step deltas −18 to −104 px, accelerating out of rest (22, 28, 48, 62, 90) and decelerating into the stop (44, 27, 38, 0). No step larger than 104 px/0.1 s, no reversal, no jump. 1460 px in 3.5 s (≈417 px/s mean). This is a genuine eased glide, not a stepped animation.
- **Dwell, t=17.2–25.6 s:** handle creeps 609 → 541.5 in small steps (5–12 px per 0.5 s) as the agent investigates — smooth small motion, consistent with the agent scrubbing through time.
- **TELEPORT, t≈25.67–25.70 s: +612.5 px in one frame.** At 30 fps extraction the handle sits at 541.5 through t=25.67 s and at 1154.0 from t=25.70 s — no intermediate positions. This is a real jump, not an extraction artefact.
- **Glide 2, t=25.7–29.7 s: smooth ramp.** Handle 1154 → 2069.5, monotonic increasing across 40 consecutive 0.1 s samples; per-step deltas +10 to +58 px. 915 px in 4.0 s (≈229 px/s).
- **Parked at rest, t=29.7–44.0 s:** handle 2069.5, unmoving.

**What the teleport is:** the two frames either side explain it. At t≈25.67 s the panel reads "03:14:00", status "C1 grabbed", steps 5–6 (TESTED — spike real, attributed to C1; GRABBED — root cause: Payment gateway timeout). At t≈25.70 s the panel reads "03:17:00", status "Applying fix", same steps 5–6, C1 card now "✓48 · ✕2" (it flashed "✓0 · ✕0" in the grab frame — a one-frame count flicker). The cursor re-targets from the grabbed time to the fix-application time and then glides to rest for verification. So the jump is **semantically motivated** — a state transition inside the agent workflow, narrated by the status line — not a scrub defect. But a viewer *sees* the playhead vanish from the left and reappear mid-ribbon. The scrub is proven smooth; the clip contains one hard cut. For a 9 this is tolerable (the condition was "prove the glide", and the glide is proven twice over); it is the clearest reason the score stops at 9.0. The fix is small: glide the cursor from 03:14:00 to 03:17:00 instead of re-targeting, or cut the demo clip at the transition.

- **Clip structure (for the record):** t=0–8 s empty room, then the panel appears (t≈8.0 s: "200 lines → 3 causes", PAGER log lines, "Agent Investigator — deterministic, no LLM, no cloud.", RUN INVESTIGATION); ribbon appears t≈8.5 s with the handle at rest; glide 1 at 13.7 s; investigation dwell; grab at ~25.6 s; teleport + glide 2; FIX VERIFIED, handle parked at rest from 29.7 s to the end at 44.5 s.

### 3. Pill/label — tracking proven in video; static gaps unchanged

- **Mid-scrub, B17:** pill centre **(673, 1872)**, x647–700, y1860–1884; handle centre x **591** (dark-red box x570–612); rule centre x **≈590** (dark cols x586–594). **Handle–rule split ≈ 1 px** (B16: ~2.5–3.5 px — improved). Pill centre-to-rule: **83 px** (B16: 85 px). Pill edge gap: 53 px (B16: 57 px). Label "CONFIRMING" x643–705, y1790–1795, centre x **674** → centre-to-handle **83 px**, edge gap 31 px (B16: 82 px / 29 px).
- **Tracking in the clip:** at t=17.0 s (handle 674.5) the pill fill measures x730–783, centre 756 → **offset +82 px, exactly the still-frame offset**. The glide frames show the label riding at the handle through the scrub ("TESTING C2" at the rule's foot at t=15.0, handle 1504; "TESTING C2" at the handle at t=17.0, handle 674.5), and the pill riding below-right of it. The pill and label move with the handle; they are not left behind by the glide.
- **Judgement:** Loop 8's condition 2 offered two routes — "parented, or proven tracking in video". The video route is now proven: the pill/label demonstrably travel with the handle through a 1460 px glide. The note is honest that this is PARTIAL — the pill/label now derive from `RAIL_Y`, so the whole assembly translates down as one unit with the ribbon (pill y1746 → 1872, label y1671 → 1790, band +84 px), but the **~83 px horizontal gaps are unchanged** and there is still no leader line, shared chip, or tether. In the stills the assembly still reads as "one travelling group with two near neighbours". That is what keeps the score at 9.0 rather than higher: the tracking is proven, the static assembly is not yet one object. Closing the last ~83 px needs the layout change Loop 8 named (re-spaced node discs, a smaller pill, or a label stacked under the handle) — not another offset tweak.

### 4. The agent's reasoning — genuinely investigative, unchanged from Loop 8

- **Mid still (03:14:14):** AgentLiveStrip steps 2–3 above the fold — "2. 03:21:30 PULLED — L055 was C3's evidence, not C1's. C3 reduced to 1.0%." / "3. 03:14:20 TESTED — C2's evidence is real but weak: 4 lines, and db stayed ok." C1 "#1 Payment gateway timeout 87.5%", "✓8 · ✕0", GRAB + REJECT both fully visible; the L055 evidence line is struck through (excluded evidence, shown as excluded — a nice honest touch).
- **Done still (03:21:30):** steps 7–8 — "7. 03:21:30 VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21." / "8. 03:21:30 CONCLUDED — Investigation complete." C1 "GRABBED — FIX SELECTED", "✓48 · ✕2" + evidence line, RESET visible, closing frame "FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision".
- **In the clip** the full arc is visible across the run: SENSE (working hypothesis C1) → PULLED (L055 reassigned to C3, C3 demoted to 1.0%) → TESTED (C2 real but weak) → TESTED (spike real, attributed to C1) → GRABBED → VERIFIED → CONCLUDED. Rival elimination is explicit and evidence-linked (L055's reassignment is the mechanism that kills C3; the 4-line weakness is the mechanism that demotes C2), and the support counts move as the agent tests (✓8 → ✓32 → ✓48 across the run). This is a real investigation with a falsifiable trail, not a canned animation — and the "deterministic, no LLM, no cloud" label is on the pre-run panel. Held from Loop 8; no new investigative surface this loop (the full 8-step trace is still below the fold — steps 1, 4, 5, 6 invisible in either still).
- **C2/C3 4th line — fixed as claimed:** the bottom mirror strips in B17-mid are y1956–2016 (61 px) vs B16's y1848–1920 (73 px) — 12 px shorter, three lines, no sliced 4th line. Visually confirmed: "#2 Database connection pool exhausted 11.5% ✓0 · ✕0" and "#3 Bad deploy v2.14.3 1.0% ✓1 · ✕4", fully legible, nothing cut. The dropped-line fix the brief offered is the fix that shipped.

### 5. The ribbon move, conceptually

- The time axis now sits lower, over the table/sofa boundary (band y1660–1729; the ribbon's top edge is below the cushion's centre and its face crosses the cushion-to-table edge). This helps twice: it gets the ribbon off the sofa button, and it grounds the ribbon nearer the table surface where the node chips and mirror strips live — the whole lower assembly (ribbon, rule, chips, strips) now reads as one workspace on the table rather than a bar floating over a cushion. It does not change the concept — the ribbon is still a flat 70 px bar with no vanishing point and no floor contact — but it removes the one place where the room and the UI collided. The zone divider (unlabelled black slash at the red→green boundary, x≈1740–1782) is still there, still semantically empty.
- **Held from Loop 8:** strip 0 white px in both frames (old strip region 1053–1136 × 1703–1719); red below the ribbon 0 px in both frames; rest handle in-frame x2049–2095 (b17-done, y1690–1734); right tick "03:21:30" legible, clear of the handle; FAULT white-on-red on the ribbon face, both frames; all six node chips visible; rest rule's black bar still hangs below the floor strip (pre-existing).

## Loop 8's three conditions, re-scored for Build 17

| Loop 8 condition for Innovation 9 | Build 17 |
|---|---|
| Disc gone from the ribbon face via ribbon move/reframe, verified by pixel sampling | **MET** — grey inside band 1507 → 0 px, both frames; disc on the sofa, 21 px gap; empty-room clip frame proves it is furniture ✓ |
| Pill/label truly riding (parented, or proven tracking in video) | **MET in its video form** — pill/label derive from `RAIL_Y` and track the handle through the glide (pill at handle +82 at t=17.0 s, matching the still); static ~83 px gaps unchanged, no tether ◐ |
| Short video clip of the glide | **MET, with one qualifier** — 44.55 s clip supplied; two smooth eased ramps measured; one +612.5 px teleport at the grab→apply-fix transition (t≈25.7 s), semantically motivated but visible ◐ |

## Corrections to the brief's / note's numbers

1. **Band y1659–1730 (note) vs my y1660–1729.** 1 px at each edge — row-threshold noise. Immaterial; the note's band is fine.
2. **Disc gap "20 px" (note/parent) vs my 21 px** (disc bottom 1639 → band top 1660). Trivial.
3. **Red in band "85,580 / 87,772" (parent) vs my 85,519 (mid) / 87,478 (done).** Differences of 61/294 px from band-bound choices (my strict y1660–1729). Same conclusion; the parent's numbers are within method tolerance.
4. **Disc grey 1596/2860 (parent) — confirmed exactly** in both B17 frames. But note the direction: B16 measured 1507 (Loop 8's Innovation judge: 1508, ±1 threshold noise) — the disc counts **+89 grey px on the sofa** versus on the red face. It is gone from the face, not from the frame, and marginally more prominent as an object. The note does not mention this.
5. **Pill/label "~80 px" — confirmed, unchanged:** pill centre-to-rule 83 px (B16: 85), label centre-to-handle 83 px (B16: 82). The note's "PARTIAL" on parenting is honest.
6. **Handle/rule split at mid is ~1 px** (handle 591, rule ~590), improved from B16's ~2.5–3.5 px. Not stated in the brief; a genuine small gain.
7. **"Mid-frame NOT screenshot-verified by this round" (note) is out of date** — the parent verified b17-mid in the brief, and I verified it independently here.
8. **Confirmed as stated:** APK md5 + 13,157,560 bytes; clip 44.55 s / 21,004,727 bytes; strip 0 both frames; 0 red px below the ribbon; rest handle x2049–2095; C1 budget restored; AgentLiveStrip steps 2–3 / 7–8 above the fold; ribbon moved down 84 px total (note's round 1: 58 px + round 2: ~26 px).

## What would get beyond 9 (achievable on this architecture)

1. **Glide the fix-application re-target.** The single teleport (541.5 → 1154.0 at t≈25.7 s) is the only visible jump in an otherwise proven-smooth clip. Animate the cursor from 03:14:00 to 03:17:00 over ~1 s, or cut the demo clip at the transition. This is a one-line animation change, and it is the cheapest point on the board.
2. **Close the ~83 px pill/label gaps or tether them.** A leader line, a shared chip, or the layout change Loop 8 named (re-spaced node discs / smaller pill / label stacked under the handle). The video proves co-movement; the stills still show three separate elements. Either the gaps close to <40 px centre-to-centre or a visible tether makes the grouping explicit.
3. **New conceptual execution, not defect-removal.** 9.0 prices the current concept executed cleanly. Above 9 needs something new in the investigation itself — e.g. the full 8-step trace visible (it is still below the fold), or a rival-elimination display that shows C2/C3 being crossed out live as their evidence fails. Nothing in this loop attempted that, and nothing in it needed to for 9.

## Carried total

- **Innovation (binding): 9.0.** Spatial (carried): 7.5 — the disc-off-face was Spatial's blocker for 8 and is now met, so the Loop 9 Spatial judge may award 8; I carry 7.5 conservatively since the disc still sits in-frame and the ribbon is still a flat bar. Technical (carried): 8.5 — v1.1 + shim deletion (Loop 8's smallest unmoved item) is now done, so the Technical judge may go higher; I carry 8.5 conservatively with the mirror-garble mechanism still unexplained. Polish (carried): 8 — strip stays 0, the C2/C3 slice is gone, the disc is off the face; the disc still draws the eye and the zone divider is still unlabelled.
- **Carried total: 33.0/40** (9.0 + 7.5 + 8.5 + 8.0).
