# Loop 16 — Judge: INNOVATION (Build 24)

**Judge:** fresh (no Loops 1–13; Loops 14/15 re-scores cancelled — Build 22/23 never scored).
**Score: 8.5 / 10** (Loop 13 baseline: Innovation 9.5; total 36.0/40)

**Materials verified:** `b24-mid.png` md5 `4588a5d2…`, `b24-done.png` md5 `29b877f1…`,
`b24-glide.mp4` md5 `2dfcaedf…` (54.3 s, 2160×2158, 1348 frames) — all match the task.
Frames + clip from disk only; no build, no screenshots, no app contact.
All pixel numbers below were measured by me (python3 + PIL), not copied from the
implementation note — the note was used only as a list of claims to check.

## Verdict

The concept is still genuinely novel and it is still all there — but Build 24
adds **zero new invention**, and it quietly removes two of the concept's own
devices while hiding its key differentiator. The loop's entire achievement is a
faithful re-presentation of the concept in someone else's design language
(Apple's visionOS/Liquid Glass, per Olly's binding spec). Faithful execution
is worth credit; it is not originality. 8.5: the spatial incident-room concept
still carries the entry, the borrowed chrome and the two small losses cost the
point off 9.5.

## What is still inventive (the concept, intact)

- **Time as a walkable axis.** The incident timeline is a physical bar across
  the room floor (line y=1685, pill bar y≈1632–1711), with a red fault wash
  spreading along it and a circular frosted thumb as the playhead. Mid frame:
  thumb at x≈566–583 (densest bright 30 px window at x566, matches the note's
  x≈583); clip t≈24 s: thumb advanced to x≈1330 with the APPLYING FIX chip
  tethered to it; done: thumb at rest x≈2061. The playhead visibly travels
  the room as the incident unfolds. (Caveat: my red-wash extent detector was
  confounded by the wood floor showing through the translucent bar, so the
  wash's growth is a visual read — mid wash reads shorter than the done wash —
  not a clean numeric extent. The wash is unambiguously present in all three
  states.)
- **200 → 3 triage with pinned evidence.** Title "200 lines → 3 causes"
  (gradient on "3 causes") renders in both frames; hero shows the selected
  cause with a live evidence tally that grows as the agent works — "✓ 5 · × 0"
  with pinned line "L055 03:13:58 deploy v2.14.3 config drift" (mid) →
  "✓ 48 · × 2" with the fix line **verbatim** "Fix: error rate 61% → 9% in
  90s" (done). The evidence is real content, not lorem.
- **Room re-arranges around the fix.** The three candidate-cause mirrors sit
  in the room itself and change across states: mid shows #2 (bottom-left) and
  #3 (bottom-right) only; done adds #1 top-left plus the centre mirror
  "FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision". The
  room's furniture literally becomes the verdict.
- **Deterministic reasoning trace, visible and real.** 8 numbered rows in the
  Agent card (done, read at full frame, no zoom): 03:12:00 SENSE →
  03:13:58 PULLED → 03:14:00 TESTED → 03:14:00 SCRUBBED → 03:14:00 TESTED →
  03:14:00 GRABBED → 03:21:30 VERIFIED → 03:21:30 CONCLUDED.
  **Non-decreasing ✓.** The trace revises itself in public (row 2: "L055 was
  C3's evidence, not C1's, C3 reduced to 1.0%") — a visible revise step, not a
  straight-line log.
- **Real data throughout.** Histogram: 19 bars at ~41 px pitch (counted from
  the crop), 2 tall orange fault-burst bars at indices 4–5, tally dots
  64 / 119 / 9 / 8, "crossed 3 of 6", progress track full in done. Nothing
  here is placeholder.

## Claim check — one mismatch in the brief

The task brief states the split as **C1 82.9% / C2 10.9% / C3 6.2%**. The
pixels say otherwise, and they are internally consistent:

| Claim | Pixels (done frame) |
|---|---|
| C1 confidence | Ring centre "87.5%", arc bbox 219×219 px, centre (914, 1260) = frame (0.42, 0.58) |
| C2 | Mirror "#2 Database connection pool exhausted — **11.5%**" |
| C3 | Mirror "#3 Bad deploy v2.14.3 — **1.0%**"; trace row 2: "C3 reduced to 1.0%" |
| Sum | 87.5 + 11.5 + 1.0 = **100.0** |

The brief's 82.9/10.9/6.2 appears nowhere in any frame or clip frame I checked.
The rendered split is self-consistent, so no content-integrity penalty — but
the brief numbers are stale (presumably an earlier build) and should be
corrected in the Loop 17 brief. All other real-content claims check out:
200→3 ✓, 87.5% ✓, real histogram ✓, 8-step trace ✓, non-decreasing clocks ✓,
fix line verbatim ✓.

## What the spec layout adds — and what it takes away

Measured spec execution (all confirmed): window 1676×1031 px = aspect **1.626**
(16:10 = 1.6) ✓; ring 219 px bottom-right of the hero card ✓; 44/56 bento
columns ✓; detached rail pill with 5 icons, active home in a white disc ✓;
bottom timeline ornament with circular thumb ✓; filter row of **6 pills in the
spec's exact order** — ✓ pay-gw, ✓ inventory, Fault (coral), ✓ auth, ✓ db,
✓ shipping — legible at full frame, unclipped ✓.

**What it adds inventively: nothing.** Every one of those elements is the
reference's design language, executed to Olly's written spec — concentric
radii, frosted pills, gradient ring, detached ornaments. The execution is
faithful (the ring centre x matches the reference's 0.42 exactly; the window
aspect lands), and faithful execution of a good spec is a real achievement,
but it is craft, not invention. No element in Build 24 is War-Room's own new
idea; the loop's novelty budget was spent entirely on matching a picture.

**What it takes away (two small, real losses):**

1. **The hanging node discs are gone.** Build 24 removes the node discs and
   their stems from the timeline and replaces them with the flat filter row.
   The discs pinned causes *to the time axis* — a spatial device that was
   part of the concept. The filter row is a conventional filter UI that any
   dashboard has. The Fault pill is legible and in spec order, but the
   timeline no longer carries the causes on it.
2. **The differentiator is invisible.** The trace is labelled "deterministic,
   no LLM, no cloud" in the concept — the single most distinctive claim in
   the entry (a reasoning agent that pointedly is *not* an LLM). In Build 24
   that caption lives in the footer, which is **hidden whenever the Stage
   opens** (implementation note §2). It appears in none of the captured
   states: not mid, not done, not clip frames at t=0/12/24/36/48 s. A judge
   or demo viewer cannot see the "no LLM" claim anywhere on screen; only the
   phase tags (SENSE/PULLED/TESTED…) hint at it. The trace is still there,
   but the label that makes it a *claim* is not.

Also noted, minor: the thumb renders ~32–35 px (1.5% of frame height) vs the
reference's ~45 px in a 1143 px frame (3.9%) — the tactile handle the spec
wanted is the smallest, weakest ornament on the timeline; and the hero card
carries ~190 px of empty space between title block and bottom row, which
reads as the layout having room it does not use.

## Legibility standard (1×, no zoom)

Passes for timeline glyphs: end pills "03:12" / "03:21:30", CONFIRMING and
APPLYING FIX chips, all 6 filter pills, and all 8 trace rows read at normal
size in the full frames. (The faint subtitle and the tiny floor-centre tally
echo are contrast issues for the Polish judge, not timeline glyphs.)

## What would move it toward 9.5

1. **Put the differentiator back on screen.** One line, visible in done:
   "deterministic · no LLM · no cloud" — e.g. under the Agent card header or
   as a chip beneath the trace. The concept's sharpest claim must be readable,
   not hidden behind a stage-open condition. This alone is worth ~0.3.
2. **Restore a spatial pinning device for the causes.** Bring back small
   frosted discs on the timeline (even without stems) marking where each cause
   sits in time, *in addition to* the filter row — keep the spec's filter row,
   but don't let a conventional filter be the only place the causes live on
   the axis. Worth ~0.3.
3. **Make the thumb tactile.** Render it at the reference's ~3.9% of frame
   height instead of 1.5% — the playhead is the user's hand on time; at
   32 px it reads as a dot, not a handle.
4. **Add one new War-Room-owned beat, not a spec beat.** The strongest
   candidate is already half-built: make the fault wavefront *visibly sweep*
   — the red wash advancing along the floor bar ahead of the thumb, with the
   mirrors settling into place as the playhead passes their timestamps,
   instead of the mirrors simply appearing between states. That would be an
   invention of this entry's, not the reference's — and it is the only kind of
   addition that can recover the point the reskin cost.

## Score

**INNOVATION: 8.5 / 10.** Concept intact and still the entry's strength; the
loop contributes faithful craft in borrowed language, removes one spatial
device, and hides the "no LLM" differentiator. Items 1–2 above would put it
at ~9.0; item 4 is what 9.5 requires.
