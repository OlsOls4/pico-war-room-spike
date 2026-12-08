# Loop 5 — Spatial judge, Revision 3: the Fault Ribbon with NO wavefront element

**Judge:** fresh spatial judge (not a judge in Loops 1–4 or the v1/v2 timeline rounds).
**Design scored:** `TIMELINE-REDESIGN.md` Revision 2 + `TIMELINE-IMPLEMENTATION-PLAN.md` Revision 2,
as amended by Olly's single Revision 3 order (29 Nov 20:57): **remove the curtain entirely,
do NOT redesign it as a different wavefront** — which also deletes Revision 2's "fault edge"
(a redesigned wavefront). No wavefront element remains beyond the playhead and the ribbon.
Not implemented; no Build 9 frame exists.
**Baseline:** Loop 5 v2 — Spatial 7, Innovation 8 (both judges).

## Scores

| Criterion | Rev 2 | **Revision 3** |
|---|---|---|
| Spatial Experience Design | 7 | **7 / 10 — no movement** |
| Innovation & Creativity | 8 | **8 / 10 — holds, thinnest margin yet** |

**One line:** Deleting the fault edge removes the one element both Rev 2 judges flagged
as borderline-occluded — but it removes the only moving object that *was* the fault,
while leaving all three of Rev 2's blockers to 8 untouched (occluded ring, 52 words at
scrub start, auth node on red). The resting frame is as strong as ever; the scrub beat
is thinner; the score does not move.

## 1. Verification — recomputed from `incident-4815.json`, not from the doc

Scripted from the bundle's own `service_states` (worst-state rule DOWN > DEGRADED >
RECOVERING > OK; axis 03:12:00–03:21:30 = 570 s; x = −1.45 + 2.9 × (t − 03:12)/570).

### 1.1 Binary ribbon — CONFIRMED, unchanged

| Segment | Worst state | Colour | Width | x-range |
|---|---|---|---|---|
| 03:12–03:14 | OK (no snapshots before 03:14 — baseline, not measured health) | green | 0.61 m | −1.45 → −0.84 |
| **03:14–03:20** | DOWN 03:14–03:17, DEGRADED 03:17–03:20 | **red** | **1.83 m** | −0.84 → **+0.99** |
| 03:20–03:21:30 | RECOVERING → OK | green | 0.46 m | +0.99 → +1.45 |

Red ends exactly at 03:20:00 (`recoveryStart()`), when pay-gw and checkout leave DEGRADED.
FAULT label: band 1.83 m ≥ 0.4 m threshold ✓, centred at x ≈ +0.08 (≈ 03:17:30 — mid-band,
not at the 03:14 start; the start is marked only by the colour edge and the two node stems).

### 1.2 Node x positions and ribbon tie-in — CONFIRMED except the Rev 2 error, still present

pay-gw + checkout at 03:14:00 → **x = −0.839** ✓; inventory at 03:16:00 → **x = −0.229** ✓.
Tie-break by first ERROR (pay-gw 03:14:07, checkout 03:14:11) confirmed from the log lines;
y-stagger carried over. Flipped nodes all sit on red ✓.

**The tie-in claim is still FALSE for one node.** Red band ends at x = +0.992; the
never-flipped zone is auth/db/shipping at +0.95 / +1.15 / +1.35. **Auth at +0.95 sits
0.04 m inside the red band** — its stem rises from red ground, the exact misreading
("this service was in the fault") the tie-in was designed to prevent. db (+1.15) and
shipping (+1.35) are on green ✓. The zone divider at x ≈ +0.85 is likewise inside the
red band, so it divides the fault, not the zone. Rev 3 changes nothing here; the fix is
still the same one line (zone from x ≈ +1.00, divider at +0.99). The plan's own tie-in
test would still FAIL on 4815.

### 1.3 Playhead cap (y 0.95) vs the window — UNCHANGED, still fails at central scrub

Projection basis: Loop 4 calibration (horizon ≈ y 1138, ≈ 33.7 px/deg vertical,
eye ≈ 1.40 m, z = −2.2). Window bottom edge: B8 ≈ 1545 px → world y ≈ 0.93 m;
B7 ≈ 1592 px → world y ≈ 0.87 m. The design's own range is 0.87–0.93 m.

- **Playhead top y 0.95 → screen y ≈ 1528 px: inside the window rectangle under BOTH
  calibrations** (17 px inside B8's edge, 64 px inside B7's) at every central scrub
  position (|x| ≲ 1.26 m, scrub fraction ~0.07–0.93). The ring handle (~0.10 m disc,
  y ≈ 0.90–1.00) is roughly half-hidden at centre scrub — a clipped half-ring, not a
  handle. The design's §2.3 claim ("the handle stays below the window at every scrub
  position") is still false: 0.95 is above the design's own 0.87–0.93 range. Rev 3
  changes nothing here.
- **Frontier label at y ≈ 0.90 → screen y ≈ 1569 px: below the B8 edge, above the B7
  edge.** It inherits *exactly* the borderline status the deleted fault edge had
  (same y, same screen position). Its panel height is unspecified, so its top half is
  at risk at central scrub under the B7 calibration.
- **Ribbon top y 0.88 → ≈ 1586 px:** ~40 px clear in B8, ~6 px inside in B7. Same
  marginal class; the bulk of the ribbon (0.82–0.88) is visible either way.
- **Clock pill (y 0.70–0.88):** bulk safely below the window; only its top edge shares
  the ribbon's marginal 6 px.

### 1.4 The Rev 2 spec defect is moot — but the occlusion class is NOT gone

The Rev 2 innovation judge flagged the fault-edge top (y 0.90) vs the window bottom
(0.87–0.93 m). That defect is deleted with the edge — confirmed moot. But the *class*
survives: the playhead ring fails the same test worse than the edge did (0.95 vs 0.90),
and the frontier label fails it identically (0.90, same screen position as the edge).
Deleting the edge removed the smallest instance of the problem, not the problem.
Node disc/stem heights remain unspecified in the design (carried over from v1), so any
disc above y ≈ 0.87 at central x is in the same class unverified — the plan must state
disc heights and project them.

### 1.5 Word budget — hand-counted, CONFIRMED: 51 at rest, 52 at scrub start

Baseline verified in source, not just carried forward: `RoomUiStateTest
.roomWordCountStaysAtOrBelowFiftyOne` asserts **49 at rest, 50 at scrub start**, and
`roomVisibleWords()` (`RoomUiState.kt:840–881`) gives the composition (C2 15 + C3 14 +
services 12 + rail 2 + collapse 4 + frontier 2 = 49; "before the fault" 3 vs
"all recovered" 2 at scrub start = 50). I hand-counted the Rev 3 delta: 2 tick labels
replace 2 rail labels (0 net); playhead clock +1; "FAULT" +1; the deleted fault edge
carried no words (0). Total +2, word-neutral vs Rev 2:

- **Rest (03:21:30): 49 + 2 = 51 — at cap ✓**
- **Scrub start (03:12:00): 50 + 2 = 52 — OVER the 51 cap by one ✗**
- Mid-scrub (e.g. 03:14:07, frontier "wavefront: pay-gw" = 2 tokens): 51 ✓ — only scrub
  start breaches.

Same breach as v1 and Rev 2, still unadopted: the fix ("fault ahead", 2 words) is named
in doc and plan but left conditional on the implementation. As written, Rev 3 still
ships a known cap breach.

## 2. Question 1 — does the playhead + ribbon ALONE carry the wavefront?

**Partly, and thinner than Rev 2. The sweeping *moment* — a visible thing that is the
fault, moving — is gone.**

What survives the deletion:

- **Boundary crossings.** The playhead crossing green→red at 03:14 and red→green at
  03:20 are visible events: the ink rule passes over a colour edge. Those two moments
  still read.
- **Ground colour.** The rule stands on red ground inside the fault and green ground
  outside it, so "where you are" is readable at any scrub position — the ribbon does
  the work the edge used to do, statically.
- **Node state words + frontier label** changing as the playhead passes each node.

What is lost:

- **Any moving object that is the fault.** Inside the band — 03:15–03:19, roughly
  two-thirds of its length — the playhead is indistinguishable from a plain cursor.
  The Rev 2 doc's claim that "the ribbon behind it is red and ahead of it is green"
  was already corrected by both Rev 2 judges and is worth repeating here because it is
  now the *whole* mechanism: from 03:14 to ~03:19 both sides of the playhead are red;
  behind-red / ahead-green contrast exists only in the last ~1 minute of the band.
  There is no longer anything that *sweeps* — there is a cursor over a static history.
- **The appearing/vanishing signal.** Rev 2's edge appeared at 03:14 and vanished at
  03:20; that existence-change was the one cue that read across the Agent
  Investigator's discrete ~1.2 s scrub jumps. Without it, a jump from 03:15:40 to
  03:14:07 shows only the rule teleporting on red ground with changed node words.
  The smooth-scrub driver (plan §6) goes from "helps the sweep read" to **load-bearing
  for the scrub beat**: without a ~3–4 s `scrubToFraction` ramp, the video's scrub beat
  is a cursor jumping on a coloured bar.

Verdict: the wavefront is carried as *information* (the ribbon + crossings + ground
colour tell you where the fault is and when you enter/leave it) but not as a *moment*.
The scrub beat becomes "a cursor crossing a coloured bar" rather than "a fault sweeping
through the services". For a design whose signature video beat was the sweep, that is a
real downgrade — though Rev 2's edge was itself weak (red-on-red, motion-only, no word
of its own), so what was lost was a flawed object, not a strong one.

## 3. Question 2 — does the encoding still read without explanation (Olly's test)?

**The red band: passes outright, unchanged.** One red band labelled "FAULT" in white
bold, green either side, two tick labels — a viewer who has never seen the app reads
the resting frame as "something was wrong here, between these two times". This is the
element that matters most (it is what Olly was looking at), and Rev 3 does not touch it.

**The playhead as a scrubber: passes.** Ink rule + ring + clock pill showing the current
time is a conventional cursor; no explanation needed for "you are here".

**The sweeping fault, in motion: only partially.** A first-time viewer watching the
scrub understands "time is passing, services change state" — from the node words and
the clock — and understands "there was a fault here" — from the static band. But the
*motion itself* no longer says "fault": the moving thing is a cursor, and the fault
reading comes from the ground it stands on, which requires noticing the ground colour
under a 0.02 m rule. Nothing moving carries the word "FAULT" or the colour distinction
as its own object.

**Overall verdict on Olly's test: passed where it counts** — the resting frame, which is
what he objected to, now reads without explanation, and Rev 3 removes nothing from it.
The residual gap is confined to the mid-scrub still/motion, where the fault's movement
is now implied by the static band rather than shown by a moving element.

## 4. Question 3 — does Spatial move from Rev 2's 7/10, and what now blocks 8/9?

**Spatial stays at 7.** Rev 2's path to 8 was four items: (i) ribbon bands corrected —
delivered by the binary fold ✓; (ii) verticals re-dimensioned to survive projection —
**not delivered** (ring still occluded, §1.3); (iii) tie y-stagger + never-flipped zone
divider/hollow form — carried over, but the zone placement still puts auth on red (§1.2);
(iv) word budget ≤ 51 at every scrub position — **not delivered** (52 at scrub start,
§1.5). Rev 3 fixes none of (ii)–(iv) and adds no new defect, but it also removes the
edge's conditional-motion signal, so the 8 that those three fixes would unlock is now a
slightly weaker 8 for the video (rest frame as strong as ever; scrub beat thinner).

**The same three one-line fixes still unlock 8:**

1. Cap the playhead at y ≈ 0.87 (or move the ring below the ribbon with the clock pill)
   so the handle clears the window's *lower* bound at central scrub.
2. Shift the never-flipped zone to start at x ≈ +1.00 (divider at +0.99) so auth sits on
   green and the tie-in test passes.
3. Adopt "fault ahead" (or any 2-word scrub-start frontier label) so the count is 51 at
   every scrub position.

With those three, plus the live Build 9 frame at rest *and* at 03:14/03:18, this design is
an 8 on paper. Without them it is a 7 with a better ribbon — which is real progress,
just not a point. Note the frontier label (§1.3) should be projected with the same fix:
at y ≈ 0.90 it sits in the same borderline band the edge occupied.

**Innovation holds at 8, thinner margin.** The core reframe is intact: the rail is the
incident's history, distance is propagation delay — the two ideas both prior innovation
judges called genuinely new, and the binary fold's self-evidence is creative discipline,
not just simplification. What Rev 3 loses is the third leg both prior innovation judges
counted on (v1: ribbon + curtain passing over nodes + time-as-distance; Rev 2: ribbon +
nodes + conditional edge). The conditional-existence trick — "existence *is* the
information" — is gone, and the design is now carried entirely by static encodings; the
scrub beat contributes nothing new. I hold the 8 because the edge was the smallest of
the three legs and the two that remain include the most inventive element (distance as
delay) — but this is the weakest 8 yet, and under a strict reading of the prior judges'
trio framing a 7 is defensible. Any further subtraction (e.g. cutting the FAULT label or
the node state words) would drop it to 7.

**What still blocks 9 — unchanged since v1:**

- **Spatial 9:** envelopment — content outside the frontal cone that rewards turning
  the head — plus an incident-specific room. Everything here still lives on one ribbon
  at z = −2.2, y ≈ 0.85, inside the central cone.
- **Innovation 9:** a genuinely new 3D-only interaction on the ribbon itself, demonstrated
  live — e.g. grab a service node and pull it off the ribbon to open its evidence
  (marrying pull-the-pin to the timeline). Dragging the playhead by hand would not count
  (same scrub, different input); a smooth agent sweep demonstrates the existing scrub, it
  does not add an interaction.

## 5. Smaller notes

- **The implementation plan is now stale and dangerous if followed literally.** Rev 3
  has no updated plan: `TIMELINE-IMPLEMENTATION-PLAN.md` still specifies the fault edge
  (§2.3 `faultEdgeVisible()` / `faultEdgeX()`, §3.4 rendering, §4 edge tests). If the
  implementer builds from the plan as written, the edge gets built. The plan needs a
  Rev 3 delta deleting §2.3's edge getters and §3.4's edge rendering before Build 9.
- **Green = clear while "recovering":** at 03:20–03:21 the ribbon reads green while
  pay-gw/checkout state words still read "recovering" (checkout still erroring 18% at
  03:20:15, 9% at 03:21:00, stale-retry 502 at 03:20:10, L181). Defensible (the fault is
  over) and the doc owns the fold — but it slightly flatters the tail, and the
  simplification should stay declared in any video narration.
- **Video:** the resting frame remains the strongest hero shot yet (red FAULT band +
  three nodes on red + hollow nodes on green, no scrub needed). The scrub beat now
  depends on the smooth-scrub driver decision (plan §6) more than it did in Rev 2 —
  discrete agent jumps no longer have an appearing/vanishing edge to catch the eye.

## 6. What I did NOT verify

- Nothing is built: no Mac build, no emulator, no new screenshot (per brief). All
  occlusion conclusions rest on Loop 4's calibration plus the v2 spatial judge's B8
  centre-column scan (window bottom ≈ 1545 px); the B7/B8 spread (1592 vs 1545 px) is
  the stated uncertainty, and the ring fails under both ends of it while the frontier
  label and ribbon top fail only under B7's.
- `roomWordCount()` was not executed — the 51/52 counts are hand-derived from the
  test-asserted baseline (49/50) plus the design's delta, verified against
  `roomVisibleWords()` source.
- Generated incidents unchecked (4815 only): the binary fold, the FAULT label width
  threshold (≥ 0.4 m) and the playhead's ground-colour reading on a narrow fault band
  are unverified.
- Node disc size/text size, tie-stagger readability and ribbon legibility at 0.06 m tall
  remain unverified — they need the Build 9 live frame.
