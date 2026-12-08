# Loop 5 — Spatial judge, Revision 2: the Fault Ribbon (DESIGN, not built)

**Judge:** fresh spatial judge (not a judge in Loops 1–4 or the v1 timeline round).
**Design scored:** `TIMELINE-REDESIGN.md` Revision 2 + `TIMELINE-IMPLEMENTATION-PLAN.md`
Revision 2 (29 Nov 2026, 20:52). Not implemented; no Build 9 frame exists.
**Baseline:** Loop 5 v1 — Spatial 7, Innovation 8 (both judges).

## Scores

| Criterion | v1 | **Revision 2** |
|---|---|---|
| Spatial Experience Design | 7 | **7 / 10 — no lift** |
| Innovation & Creativity | 8 | **8 / 10 — holds** |

**One line:** Revision 2 fixes exactly the two things Olly named — the red band
now reads without explanation, and the curtain is gone — but the design as written
still ships the v1 judge's two blockers to 8 (a playhead ring that is occluded at
central scrub, and a word count over cap at scrub start), and it introduces one new
factual error of its own (the never-flipped auth node sits on red, not green). The
distance to 8 has shrunk from a redesign to three small fixes — but it is not 8 yet.

## The test Olly set — does the encoding read WITHOUT explanation?

**The red band: yes, passes.** One red band labelled "FAULT" in white bold on its
face, green either side, needs no legend, no caption, no prior knowledge. A viewer
who has never seen the app reads the resting frame as "something was wrong here,
between these two times". This is the revision's real win, and it is the strongest
rest-state signal the timeline has ever had.

**The fault edge: only partially — it reads in motion, not in a still.**
Three reasons, all verifiable from the spec, not a matter of taste:

1. **Red on red.** The edge is signal red #D93A1E sitting on the ribbon's fault
   red #E5484D. Same hue family, similar lightness. It protrudes only 0.02 m
   above the ribbon top (0.90 vs 0.88) and 0.06 m below it. In a still frame
   mid-fault (e.g. 03:18, x = +0.38, fully inside the red band) it is a slightly
   darker thickening of the ribbon, not a distinct object. Its visible cue is
   mostly the part hanging below the ribbon, against the sofa/floor.
2. **The appearing/vanishing is the signal — so it only exists across two scrub
   positions.** A single still cannot show it. The doc's claim that "the ribbon
   behind it is red and ahead of it is green" is wrong for most of the band:
   from 03:14 to ~03:19 both sides of the edge are red; red-ahead/green-ahead
   contrast exists only in the last ~1 minute of the band. The sweep reads via
   the block's motion and the nodes' state words, not via the contrast around it.
3. **It carries no word of its own.** That is defensible (the FAULT label is
   0.30 m away at 03:18), but it means a first-time viewer seeing the block
   appear has to infer "fault, here, now" from colour sameness alone. In motion
   that inference is easy; in a still it is a guess.

Verdict on Olly's test: **the band passes outright; the edge passes only as a
motion cue.** That is still a large improvement on v1 (where *both* the gradient
and the curtain failed the test), and it is enough for the video's scrub beat —
but the edge is not self-evident in a still the way the band is.

## 1. Verification — recomputed from `incident-4815.json`, not from the doc

### 1.1 Binary ribbon — CONFIRMED

Worst-state rule (DOWN > DEGRADED > RECOVERING > OK), evaluated at each minute
midpoint from the bundle's own snapshots (03:14–03:21, no snapshots before 03:14,
so 03:12–03:14 is the no-snapshot → OK baseline, as in v1):

| Segment | Worst state | Colour (Rev 2) | Width |
|---|---|---|---|
| 03:12–03:14 | OK | green | 0.61 m |
| **03:14–03:20** | DOWN then DEGRADED | **red** | **1.83 m** |
| 03:20–03:21:30 | RECOVERING then OK | green | 0.46 m |

Red 03:14–03:20 confirmed: pay-gw down 03:14–03:17, degraded 03:17–03:20;
checkout degraded/down over the same span; the last DEGRADED snapshot ends at
03:20:00 (`recoveryStart()`), when both go RECOVERING. The v1 amber/teal error
is gone by construction — folding DEGRADED into red and RECOVERING into green is
honest, and the doc states the fold explicitly. One red band, 1.83 m, midpoint
x ≈ +0.08 — plenty of room for the FAULT label (≥ 0.4 m threshold met by 4×).
Minor looseness: the doc says the FAULT label "marks" the 03:14 start, but the
label is centred mid-band (≈ 03:17); the start boundary itself is marked only by
the colour change and the two node stems at x = −0.84. The dropped 03:14 tick is
still the right call — the colour edge is the mark — but the wording overclaims
slightly.

### 1.2 Node x positions and the ribbon tie-in — CONFIRMED except one NEW error

x = −1.45 + 2.9 × (t − 03:12) / 570 s. pay-gw + checkout at 03:14:00 →
**x = −0.839** ✓; inventory at 03:16:00 → **x = −0.229** ✓. Tie-break by first
ERROR (pay-gw 03:14:07, checkout 03:14:11) confirmed from the log lines; the
y-stagger fix from v1 is carried over.

**The tie-in claim is FALSE for one node.** The plan (§2.2) asserts "every
never-flipped node's x falls inside a clear (green) segment" and the design
(§2.2) says "every never-flipped node sits on green". The red band ends at
x = +0.992 (03:20:00); the never-flipped zone is auth/db/shipping at
+0.95 / +1.15 / +1.35. **Auth at +0.95 sits 0.04 m inside the red band.**
Its stem would rise from red ground — exactly the misreading ("this service was
in the fault") the tie-in was designed to prevent. db (+1.15) and shipping
(+1.35) are on green ✓. The zone divider at x ≈ +0.85 is likewise inside the
red band, so it divides the fault, not the zone. Fix is trivial: start the zone
at or after x ≈ +1.00 (e.g. +1.02 / +1.19 / +1.36, divider at +0.99) — but as
written, the plan's own tie-in test would FAIL on 4815. Flipped nodes are all
correct: pay-gw/checkout (−0.84, on the red boundary itself) and inventory
(−0.23) sit on red ✓.

### 1.3 Fault-edge visibility rule — CONFIRMED at all five probed scrubs

Worst state at scrub time → edge visible iff DOWN or DEGRADED:

| Scrub | Worst state | Edge visible? | Playhead x |
|---|---|---|---|
| 03:12:00 | OK | **No** ✓ | −1.45 |
| 03:14:07 | DOWN | **Yes** ✓ | −0.80 |
| 03:18:00 | DEGRADED | **Yes** ✓ | +0.38 |
| 03:20:30 | RECOVERING | **No** ✓ | +1.15 |
| 03:21:30 (rest) | OK | **No** ✓ | +1.45 |

Boundaries are exact: the edge appears at 03:14:00 and vanishes at 03:20:00,
the bundle's own snapshot instants. Note 03:20:30 is the discriminating case —
v1 called that stretch teal and the edge would have been ambiguous there; under
the binary rule it is unambiguously off, because RECOVERING folds to clear.

### 1.4 Playhead cap (y 0.95) and fault-edge top (y 0.90) vs the window — THE DESIGN'S CLAIM IS WRONG

Projection basis: Loop 4 calibration (horizon ≈ y 1138, ≈ 33.7 px/deg vertical,
eye ≈ 1.40 m, z = −2.2), which I re-checked against the B8 frame with a
centre-column pixel scan: the window's bottom edge in B8 is at **y ≈ 1545 px**
(brightness 224 → 111 between 1540 and 1550, consistent across x = 500/1080/1700),
i.e. world y ≈ **0.92 m** at z = −2.2. The B7 calibration put it at y ≈ 1592 px
(world y ≈ 0.87 m). The design itself states the range 0.87–0.93 m — and then
contradicts it:

- **Playhead top y 0.95 → screen y ≈ 1528 px.** That is *inside* the window
  rectangle under **both** calibrations (17 px above the B8 bottom edge,
  64 px above B7's), at every central scrub position (|x| ≲ 1.26 m, i.e.
  scrub fraction ~0.07–0.93). The ring handle (a ~0.10 m disc centred at
  y ≈ 0.95, spanning ≈ 0.90–1.00) is roughly half-hidden at centre scrub —
  it reads as a clipped half-ring, not a handle. The design §2.3 claims the
  0.95 cap means "the handle stays below the window at every scrub position";
  0.95 is *above* the design's own 0.87–0.93 window-bottom range. The v1
  failure (top 1.20, ~230 px inside) is reduced to ~20–60 px inside, not
  eliminated. The ring is visible only near the rail ends, exactly as in v1.
- **Fault-edge top y 0.90 → screen y ≈ 1570 px.** Below the B8 bottom edge
  (visible, ~25 px clear) but *above* the B7 bottom edge (hidden, ~22 px
  inside). It sits inside the calibration uncertainty — the design §2.4 claim
  that it "stays below the window's bottom edge at every scrub position" is
  not established; it is a coin flip between the two calibrations. The bulk of
  the block (y 0.76–0.88) is safely visible either way, so the edge as a whole
  survives — only its top 0.02 m is at risk.
- **Frontier label at y ≈ 0.90** inherits the same borderline status, and its
  text height is unspecified — if the panel is centred on 0.90, its top half
  rises toward the ring and into the window at central scrub. Unverified.
- **Ribbon top y 0.88 → ≈ 1586 px:** ~40 px clear in B8, ~6 px inside in B7.
  Same uncertainty class; flagged in v1, unchanged.

The honest summary: the curtain's occlusion failure is gone (it was the worst
element), the fault edge is *mostly* clear, but the playhead ring still fails
the projection test the v1 judges set. A cap at y ≈ 0.87 — or the ring moved
below the ribbon with the clock — is what actually clears the window; 0.95
does not. The implementation plan's projection test (§4) is the right
de-risk, but it must be run at 03:14/03:18 (central scrub, edge visible), not
just at rest, and it must use the *lower* window-bottom bound (0.87 m), since
the B7/B8 spread shows the edge moves between builds.

### 1.5 Word budget — hand-counted, CONFIRMED, and still over cap at scrub start

Baseline is test-asserted (`RoomUiStateTest.roomWordCountStaysAtOrBelowFiftyOne`):
**49 at rest** (C2 15 + C3 14 + services 12 + rail 2 + collapse 4 + frontier 2),
**50 at scrub start** ("before the fault" 3 vs "all recovered" 2). I verified the
baseline composition in `roomVisibleWords()` (`RoomUiState.kt:840-881`).

Revision 2 delta vs baseline: 2 tick labels replace 2 rail labels (0 net —
"03:12" and "03:21:30" are one token each either way); playhead clock **+1**;
"FAULT" label **+1**. Total **+2**, exactly as the doc says, and word-neutral
vs v1 (dropped 03:14 tick −1, added FAULT +1):

- **Rest (03:21:30): 49 + 2 = 51 — at cap ✓**
- **Scrub start (03:12:00): 50 + 2 = 52 — OVER the 51 cap by one ✗**
- Mid-scrub (e.g. 03:14:07, frontier "wavefront: pay-gw" = 2 tokens): 51 ✓ —
  only scrub start breaches.

The doc and plan both acknowledge this and name the fix ("fault ahead", 2 words)
— but neither adopts it; both leave it as a conditional for the implementation
to apply *if* the count exceeds. As written, the design ships a known cap
breach. That is the same breach the v1 spatial judge listed as a blocker to 8,
unfixed in Revision 2.

## 2. Why Spatial stays at 7 (and what would make it 8)

The v1 spatial judge's path to 8 was: (i) ribbon bands corrected, (ii) verticals
re-dimensioned to survive projection, (iii) tie y-stagger + never-flipped zone
given divider + hollow form, (iv) word budget ≤ 51 at *every* scrub position.
Revision 2 delivers (i) — the binary fold removes the amber error entirely —
and (iii) is carried over. But (ii) is only half-delivered (curtain deleted ✓,
ring still occluded ✗) and (iv) is not delivered at all (52 at scrub start).
Scoring the design as written at 8 would repeat Loop 3's mistake of awarding
geometry that fails its own projection test.

That said, the gap is now small and entirely fixable without another redesign:

1. **Cap the playhead at y ≈ 0.87** (or move the ring below the ribbon with
   the clock pill) so the handle clears the window's *lower* bound at central
   scrub. One number.
2. **Shift the never-flipped zone to start at x ≈ +1.00** (divider at +0.99)
   so auth sits on green and the tie-in test passes.
3. **Adopt "fault ahead"** (or any 2-word scrub-start frontier label) so the
   word count is 51 at every scrub position, not just at rest.

With those three, this design is an 8 on paper; the live Build 9 frame at rest
*and* at 03:14/03:18 is then the only remaining gate. Without them it is a 7
with a better ribbon — which is real progress, just not a point.

## 3. Why Innovation holds at 8 (and what still blocks 9)

The core reframe is unchanged: the rail is the incident's history, distance is
propagation delay, nodes are pinned at flip times. The binary simplification is
a creative improvement in its own right — it is the "one question, one answer"
discipline that makes the ribbon self-evident — and the fault edge's
appearing/vanishing is a genuinely conditional signal (existence *is* the
information), which the always-present curtain lacked. That compensates for the
curtain's removal: the 8 no longer rests partly on the curtain's 3D staging,
it now rests on ribbon + nodes + conditional edge, which is a fair trade.

Against 9, nothing has changed since v1, and the v1 innovation judge's condition
stands: 9 needs a genuinely new 3D-only interaction on the ribbon itself —
e.g. grab a node and pull it off the ribbon to open its evidence — demonstrated
live on video. A smooth agent-driven sweep would help the video but is not
sufficient (it demonstrates the existing scrub). No new interaction is added
here, so 8 is the ceiling for this design however well it is built.

## 4. Smaller notes

- **B8 frame re-read:** grey bar, six chips reading "ok", red wedge cut off at
  the right edge, "03:12" / "03:21:30" chips visible — the §1 defects stand.
  Shipping's chip is already clipped at the frame edge, supporting the pull-in
  to +1.35.
- **Node disc/stem heights still unspecified** (carried over from v1): any disc
  above y ≈ 0.87–0.92 at central x is occluded; the plan must state disc heights
  and project them, or the tie-stagger readability remains an estimate.
- **FAULT label legibility** (white bold on #E5484D) is plausible for large bold
  text but unverified live; the Ink-on-white-pill fallback in the plan is the
  right escape hatch. Check it in the B9 frame.
- **Green = clear while "recovering":** at 03:20–03:21 the ribbon reads green
  while pay-gw/checkout state words still read "recovering". Defensible (the
  fault is over) and the doc owns the fold — but it is a mild mixed signal a
  viewer could notice. Not a deduction.
- **Video:** the resting frame is now the strongest hero shot yet (red FAULT
  band + three nodes on red + hollow nodes on green, no scrub needed). The
  scrub beat still needs the smooth-scrub driver decision from the plan (§6) —
  discrete agent jumps will show the edge appearing/vanishing, but not a sweep.

## 5. What I did NOT verify

- Nothing is built: no Mac build, no emulator, no new screenshot (per brief).
  All occlusion conclusions rest on Loop 4's calibration plus my own B8
  centre-column pixel scan (window bottom ≈ 1545 px); the B7/B8 spread
  (1592 vs 1545 px) is the stated uncertainty, and the design's claims fail
  inside it.
- `roomWordCount()` was not executed — the count is hand-derived from the
  test-asserted baseline (49/50) plus the design's delta, verified against
  `roomVisibleWords()` source.
- Generated incidents unchecked (4815 only): a narrow fault band (< 0.4 m)
  drops the FAULT label per the plan, and the binary fold's behaviour on a
  down+recovering overlap is unverified.
- Node disc size/text size, fault-edge red-on-red contrast, and FAULT label
  legibility at 0.06 m ribbon height all need the Build 9 live frame.
