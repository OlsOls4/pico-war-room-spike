# Loop 22 — Re-score of Build 28 (SYNTHESIS)

**Date:** 8 Dec 2026. **Build judged:** 28 (Loop 21 round, clean APK md5
`dd28481abd47d80cf9a5d0a52306e4f5`, 210/210 tests, 0 failures).
**Verification:** coordinator live ~19:18 (pid 9266, 0 FATALs); parent
live ~19:40 (pid 14071, 0 FATALs; parent frames `b28v-mid.png` /
`b28v-done.png` content-identical to coordinator's). Glide clip
`b28-glide.mp4` (foreground, 39.5 s, 998 frames) exists — the first
re-score with motion evidence.

**Four fresh judges** (none from Loop 20), each scoring /10 from the
evidence only — coordinator + parent frames, the 40 extracted clip
frames, the Loop 21 implementation note, and the Loop 20 synthesis.
Reports: `judge-innovation.md`, `judge-spatial.md`,
`judge-technical.md`, `judge-polish.md`.

## Scores

| Criterion | Loop 20 (Build 27) | Loop 22 (Build 28) | Δ |
|---|---:|---:|---:|
| Innovation & Creativity | 9.0 | **9.5** | +0.5 |
| Spatial Experience Design | 8.5 | **9.0** | +0.5 |
| Technical Implementation | 9.0 | **9.5** | +0.5 |
| Polish & Presentation | 8.5 | **9.0** | +0.5 |
| **Composition total** | **35.0/40** | **37.0/40** | **+2.0** |

**Judge-carried total: 37.0/40** (sum of the four single scores; no
range — each judge gave one number).

**Stopping condition: MET.** 9/10 everywhere for the first time
(9.5 / 9.0 / 9.5 / 9.0). This is also the highest composition total
yet, above Loop 13's 36.0/40. The council loop series ends here by
its own rule; see "Loop 23" below for the optional stretch list.

## What moved, per criterion

**Innovation 9.0 → 9.5.** The clip proves in motion the three beats
Loop 20 named as the route to 9.5: the wash/thumb sweep (short wash
at 03:14:02 → full wash at 03:21:15–30 across clip frames), active
pins (coral pair lit in the mid frame, none in done), and visible
live re-weighting (confidence ring 82.9% → 87.5% from the first clip
frames to the tenth). The judge is explicit that 10 is out of reach:
no new invention beyond the Loop 20 concept, the camera is locked-off
with zero parallax, the pins are subtle (~20 px) with the dimming
half not independently visible, and the wavefront is a flat 2D scrub
whose leading edge is just the thumb. Innovation is done at 9.5.

**Spatial 8.5 → 9.0.** The clip changes the evidence class: the
timeline is now a travelled axis, not a static bar — thumb sweeps
1936 → 542 → 2024, the wash lengthens behind it, pins light coral
mid-run and dim frosted in done, and the floor mirror is clean and
single at z −2.2. Loop 20's "8.5 architectural cap" was written for
static frames only. Still holding it back: no parallax and no true
blur (both impossible in SDK 6.2.8), the remaining 62 px trace void,
the sofa disc straddling the bar's left end, and faint floor mirrors.

**Technical 9.0 → 9.5.** Both Loop 20 open items are now closed in
substance: V-depth re-ran (mirror clean/single at z −2.2; the 73
white px in the strip region are all the timeline pin's centre dot,
proven pixel-by-pixel) and the re-roll ran live on seed 1 (INC-1,
86.0%, agent auto-started, wash flat), with the guard and pure-function
extraction unit-tested. The clamp interaction was handled with
exemplary rigour: 4 failing TimelineTest tests fixed, not waived, and
a ~28 px harness projection error found and corrected against live
measurement; hooks grep-verified 0; clean rebuild 210/210; geometry
identical to Build 27 (bar centre 1671.5, line 1671.0, ring 0 px
drift). Frames confirm it at 1×: thumb clamped on the bar end in
done, lit coral pins mid / frosted done, all 8 trace rows fitting,
continuous end → incident → done glide in the sampled clip frames.
What holds back 10: the guard itself remains live-unproven (no seed
can change the fixed fault segment), the latent 9-step trace
overflow, linear `smoothScrubTo`, and the SDK caps.

**Polish 8.5 → 9.0.** Every Loop 20 Polish debit is closed or
substantially closed at 1×: the evidence line reads clearly with its
strikethrough kept; the thumb sits attached on the bar end cap, 10 px
clear of the 03:21:30 tick; "3 causes" (6.50/6.21) and the filter
checkmark (3.83) clear their bars; the clip glides cleanly with no
garble. What holds it at 9.0: 62 px of blank still sits below trace
row 8 (confirmed in crop, down from 98 px); the evidence-line mean
is still 2.47:1 by the coordinator's box (cores 5.78:1 — the 1× read
sides with the cores); the thumb rim measures ~2 px but is not
discernible at 1×; wash square ends and faint floor mirrors (Loop 21
item 10, unattempted) remain.

## Honest gaps carried forward (unchanged)

- Evidence-line effective mean is **box-dependent**: coordinator 2.47,
  parent's independent box 3.46 (cores 4.58–5.78). The line reads
  clearly at 1× in both frame sets; the exact mean depends on how
  much struck-through edge is included. Do not quote a single mean
  without its box.
- 62 px trace-card void remains (last row band bottom 1501, card
  bright end 1563, parent-measured).
- Re-roll write+load guard **not exercised live** (fault segment is
  fixed across seeds; no `wash-gradient-reroll.png` was written).
- Seed-1's agent took 9 steps; row 9 half-clips. The shipped 4815
  incident has 8 steps and fits — a latent edge, not a shipped defect.
- Sofa disc still straddles the bar's left end (line reads white
  over it); the demo still needs a clear-disc boot.
- Camera locked-off, no true backdrop blur — both impossible in
  PICO SDK 6.2.8. The clip is honest locked-off footage.
- Hero void ~241 px remains; it matches Olly's reference and is out
  of scope.

## Loop 23 — optional stretch list, NOT mandated

The stopping condition is met, so no Loop 23 is required. The
judges named the following real items that could plausibly buy the
last half-points (Polish ~9.5, Spatial/Technical small gains); they
are recorded here so the parent can choose, not as a mandate:

1. Kill the 62 px void — shrink the trace card to the content or add
   a footer element (Polish).
2. Evidence line to a 3:1 mean by **weight / darker ink** — alpha is
   exhausted; the mean is a thin-stroke edge-dilution problem, not a
   fade problem (Polish).
3. Loop 21 item 10 — wash end ramp (or trim band to ~44 px) and
   floor-mirror / tally-strip contrast (Spatial, Polish).
4. Thumb rim dark enough to register at 1× (Polish).
5. Vary the fault segment per seed so the re-roll guard is
   exercised live; fix the 9-step trace clip (Technical).

Innovation has no Loop 23 route: 10 needs a new invention or camera
motion, neither available. Expected value of a Loop 23 is at most
+0.5 on Polish and smaller elsewhere, against the risk of another
Mac-sleep round-trip and the remaining submission work (GitHub push,
Devpost content, demo video, social post, Mission Control) — which is
where the entry's remaining value now sits.
