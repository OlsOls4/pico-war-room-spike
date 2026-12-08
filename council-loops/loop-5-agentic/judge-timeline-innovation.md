# Timeline redesign ("The Fault Ribbon") — Innovation judge report

**Judge:** Innovation (fresh — not a judge in Loops 1–4). **Date:** 29 Nov 2026.
**Scored:** the DESIGN in `TIMELINE-REDESIGN.md` (not implemented, no build exists).
**Baseline:** Loop 4, Build 7 (live frame) — Innovation 7 (unanimous), Spatial 6–7, total 27–29/40.
**Verification done by this judge:** read the design doc in full; read the B8 frame
(`~/workspace/pico-mac/b8-panel.png`) myself; read `TimeAxis.kt`, `RoomUiState.kt`,
`WarRoomRoom.kt`, `Model.kt` (state colours) and `AgentInvestigator.kt` / the Loop 5
implementation plan (driver pacing, scrub mechanics); recomputed every ribbon band,
flip time and node x-position from `incident-4815.json` with a script (not from the
doc's assertions). I did not trust the design doc's claims.

## Verdict

| Criterion | Loop 4 (Build 7) | This design | Meaning |
|---|---|---|---|
| Innovation & Creativity | 7 | **8 / 10** | A real creative step up — but not a 9. |
| Spatial Experience Design | 6–7 (mean 6.3) | **7 / 10** | Top of the Loop 4 range; 8 needs a live frame. |

**One line:** this is a genuinely new creative move *for this entry* — the rail stops
being a scrollbar and becomes the incident's own history, and distance along it becomes
propagation delay — but it is a new *representation*, not a new *interaction*, and its
core idea (a state-coloured history strip with time-pinned nodes) would work on a flat
dashboard. It does not meet Loop 4's stated bar for Innovation 9 ("one more genuinely
new interaction that only works in 3D"), and it should not be scored as if it did.

## 1. New move or refinement? The 3D-only test

**What is genuinely new here.** Two ideas that did not exist in Build 7:

1. **The rail is the incident's history.** A grey track becomes a worst-state ribbon
   derived from the bundle. At rest the timeline tells the whole fault without a scrub —
   the single biggest defect Loop 4 named for the timeline ("the fault is invisible at
   rest") is fixed at the design level, not by adding a label.
2. **Distance is propagation delay.** Services pinned at their flip times (pay-gw and
   checkout together at 03:14, inventory at 03:16) turn the causal chain from a list
   into a path. The tie is shown honestly (shared x, depth stagger) instead of being
   hidden by even spacing. This is the most inventive element in the design, and the
   only one that changes what a viewer *learns* from the room rather than how clearly
   they see it.

**What is refinement.** The playhead (vertical rule + ring + clock pill) and the
curtain are better renderings of things that already exist: the cube marker at
`railMarkerX()` and the slab driven by `wavefrontColorHex()`. No new user action, no
new capability, same scrub API. The curtain fixes an invisible element; it does not
invent one.

**Could a flat dashboard do the same?** The ribbon itself, yes — a state-coloured
timeline strip with event markers is standard observability UI (Grafana state
timelines, incident timelines). A flat version loses only the staging: nodes as
physical pins you stand in front of, a curtain sweeping *through* the room and passing
over the nodes, a vertical rule rising out of the ribbon, the 0.1 m depth stagger that
separates the tied nodes. That staging is 3D-native, but in this design the depth play
is shallow (one 0.1 m stagger; everything else on the same z = −2.2 plane, same
footprint, same frontal cone). Loop 4's "walkable time axis is oversold" still applies:
you still scrub a rail, you do not walk it. The design is a creative reframe of the
scrub rail, not a new 3D-only interaction — hence 8, not 9.

## 2. Scores, with evidence

### Innovation 8/10 (was 7)

For: the reframe is a real idea, carried consistently through every element (ribbon,
nodes, playhead, curtain, labels all serve "the rail is the history"); the flip-time
pinning is original within this entry and truthful (verified §4); it directly answers
Olly's "rubbish" verdict on the Build 8 frame, which I confirmed myself — grey bar,
red wedge cut off at the right edge, six chips scattered vertically across the sofa
cushion, all reading "ok", C2/C3 summaries sliced by the frame edge, collapse mirror a
74×16 px speck. Against that frame, this design is a step change, not a tweak.

Against 9: no new interaction (Loop 4's explicit condition); the core is portable to
2D; and the doc's own worked example misstates its bands (see §4 — the amber band is
omitted entirely). An 8 that ships with a factual error in its headline claim is the
right score; a 9 would require the error fixed *plus* a new 3D-only interaction (see §6).

### Spatial 7/10 (was 6–7)

For: it repairs both spatial defects Loop 4 assigned to the timeline — dead at rest
(the ribbon's red band is the dominant rest-state signal) and the invisible wavefront
(a 0.50 m tall curtain cannot hide the way a 0.06 m edge-on slab did). The timeline
becomes a spatial path with volume (curtain 0.30 × 0.50 × 0.60 m) and depth (tie
stagger), not a flat bar.

Against 8: everything stays in the frontal cone at the same footprint (x ±1.45,
y 0.85, z −2.2) — Loop 4's ceiling-after-legibility was 8, and 8 on paper would repeat
Loop 3's mistake of scoring geometry without a frame. Two things I cannot award
without a live render: whether the 0.06 m tall ribbon's colour bands read at a glance
from 2.2 m, and whether the vertical playhead survives the window (see §5). Also the
colour balance shifts: red + amber + teal cover ~7 of the 9.5-minute axis (~74% of the
ribbon), so the "quiet" room gains a loud, mostly-coloured object — defensible for a
3am incident room, but it answers the design's own open question 1 in the loud
direction, and I have not seen it.

## 3. Video demonstrability — strong at rest, conditional on the sweep

**Resting frame (the hero shot): yes, clearly.** The video's opening frame finally
shows the incident without any interaction: green → red → amber → teal → green ribbon
(corrected bands, §4), three nodes pinned along it, playhead parked at the right end.
This is the design's biggest video win, and it does not depend on the agent at all.

**The scrub beat (sweep left to 03:14, nodes flipping as the band passes): not as
specified.** The design says "the Agent Investigator drives it". The agent as
specified does not sweep — it jumps. Its actions are discrete `RoomUiState.scrubTo(time)`
calls (`AgentInvestigator.kt`: `TestRival`, `ConfirmCausalOrder`), the driver paces
~1.2 s per step (implementation plan §2.7), and the AGENTIC-DESIGN run scrubs
03:21:30 → 03:15:40 → 03:14:07 — instant teleports, backwards in time. The only
smooth scrub motion in the app is the 4 s verify animation (03:17 → 03:21:30), which
covers recovery, not the fault's spread. A jump still flips node state words, so the
video would show state *changes*, but the signature moment — the curtain visibly
passing over each node in turn — never appears on camera. The design does not depend
on the agent in principle (a manual smooth scrub would do), but emulator input is dead,
so in practice the sweep needs a new smooth-scrub driver (animate `scrubToFraction`
over ~3–4 s, using the verify `animateFraction` template) or an animated-scrub action
added to the agent. Until that exists, score the video on the resting frame plus
jumps, not on the sweep the doc describes.

## 4. Honesty — the rule is right, the doc's worked bands are wrong

Recomputed from `incident-4815.json` (snapshots minutely, 03:14–03:21; `stateAt`
semantics from `TimeAxis.kt`; colours from `Model.kt`: OK `#4CC38A`, DEGRADED `#E8B93E`,
DOWN `#E5484D`, RECOVERING `#3EC6E8`).

| Claim in the design | Verified |
|---|---|
| Flip times: pay-gw + checkout 03:14:00, inventory 03:16:00; db/auth/shipping never flip | **Correct.** First non-OK snapshots exactly as stated. Tie-break correct: first ERROR pay-gw 03:14:07, checkout 03:14:11. |
| Node x: −0.84 (03:14), −0.23 (03:16) | **Correct.** Axis 570 s; −1.45 + 2.9 × 120/570 = −0.84; × 240/570 = −0.23. |
| Ribbon: green 03:12–03:14 → red 03:14–~03:17 → teal ~03:17–03:21 → green | **Wrong in the middle.** True worst-state sequence: green 03:12–03:14, **red 03:14–03:17, amber 03:17–03:20, teal 03:20–03:21**, green 03:21–03:21:30. The design omits the 3-minute amber band (≈0.92 m, ~32% of the ribbon) and calls 03:17 the "recovery start" / "turn to teal" (§2.1, §2.5, §1 defect 2). `TimeAxis.recoveryStart()` — first RECOVERING snapshot — is **03:20:00**, not 03:17. At 03:17–03:20 pay-gw/checkout are DEGRADED, i.e. the fix has not taken effect yet; painting that stretch teal would overstate recovery. 03:17 is the verify animation's start (`axisStart + 5 min`), not the bundle's recovery start — the doc conflates the two. |
| Segment boundaries at snapshot times; colours = existing state colours | **Correct as a rule.** The rule (worst state via `stateAt()`) is honest; an implementation following the rule produces the correct 5-band ribbon. An implementation following the doc's prose produces a wrong one. **Fix the doc before implementing.** |
| Green 03:12–03:14 | Correct with a caveat: no snapshots exist before 03:14, so this is the "no snapshot yet → OK" baseline, not measured health. Legitimate per `TimeAxis`, but it is an assumption, not data. |
| Scrub API / frozen files unchanged | **Correct.** `scrubTo`, `scrubToFraction`, `railMarkerX`, `wavefrontColorHex` all exist as cited; the design is rendering-only. |
| Word budget +2 net, total ≈51 at cap | Plausible direction (+1 for the 03:14 tick, +1 for the clock pill vs 2 end labels) but **not verified by me** — I did not run `roomWordCount()`. Note the clock pill duplicates the end tick at rest (both "03:21:30"). |
| Never-flipped zone x +0.95 / +1.20 / +1.45 | Positions are as stated, but they sit at ribbon positions that *read as times* ≈03:19:52 / ≈03:20:41 / 03:21:30 for services that have no time. The prose calls it a zone; the spec gives no visual zone marker or "never affected" label. Mild honesty/readability tension — add the divider or label, or the nodes will be misread as late flips. |
| Tie stagger 0.1 m in z separates the nodes | Real in geometry, **unverified as readable** — head-on, two discs at the same x 0.1 m apart in depth will nearly overlap. Needs a live frame. |

Nothing else in the design invents data. The node state words, the curtain colour
(`wavefrontColorHex()`), and the tick labels all derive from the bundle via the frozen
`TimeAxis`.

## 5. Single biggest risk — the playhead rises into the window

**Risk:** the vertical playhead rule (y 0.70–1.20) with its ring handle and clock pill
at the top will be hidden behind the window for most of the scrub range — repeating
the Build 6 eye-level arc mistake that Loop 4 documented.

**Why I think so (measured, not asserted):** using Loop 4's empirical calibration
(horizon ≈ y 1138, ≈33.7 px/deg vertical, from the B7 frame), the window's bottom edge
(y ≈ 1544 px in frame) sits at ≈12° below horizon, i.e. world y ≈ 0.93 m at z −2.2.
The playhead top (y 1.20) projects to ≈5° below horizon, ≈1313 px — well inside the
window's 613–1544 px band. The ring and clock pill would be visible only near the rail
ends (|x| ≳ 1.2 m, outside the window's ±29.5°); at centre scrub the handle and the
clock — the two elements that make the playhead "unmistakable" — disappear. The same
applies to the top of the 0.50 m curtain if centred on y 0.85 (top ≈1.10), though its
lower part stays visible, and to any node disc rising above y ≈ 0.93 (disc height is
unspecified in the design).

**De-risk in the implementation plan:** (1) cap the rule below the window's bottom
edge — top ≈ y 0.95, ring at or just above ribbon level, clock pill *below* the
ribbon (or on the ring only where the ring is below the window); (2) add the
projection/visibility test Loop 4 called for — assert every timeline element projects
below the window's bottom edge at its z — before building; (3) verify with a live B9
frame at centre scrub (playhead at x ≈ 0), not just at rest. Do not approve a taller
playhead on geometry alone; Loop 3's occlusion error is the warning.

## 6. What would get Innovation to 9/10

Loop 4's condition stands: one more genuinely new interaction that only works in 3D,
demonstrated live. For the timeline specifically, the credible 9-path is to make the
ribbon itself interactive in 3D — e.g. **grab a service node and pull it off the ribbon**
into your hand to open its evidence (marrying pull-the-pin, the entry's most inventive
interaction, to the timeline), or drag the curtain by hand along the ribbon. A smooth
agent-driven sweep on video is necessary but not sufficient — it demonstrates the
existing scrub, it does not add an interaction. Also required first: correct the amber
band (§4) and survive the live-frame check (§5). Without a new interaction, 8 is the
ceiling for this design however well it is built.

## 7. What I did NOT verify

- No live build or frame of the design exists (not implemented) — all spatial claims
  above are design + projection, not observation; I did not build on the Mac, start
  the emulator, or take screenshots.
- I did not run any tests or `roomWordCount()` (word-budget total unverified).
- The window-occlusion conclusion uses Loop 4's calibration and assumes the window
  plane sits in front of z −2.2; I did not verify the window's world z from code.
- Node disc/stem geometry, the tie stagger's readability, and the ribbon's colour
  readability at 0.06 m tall are all unverified — they need the B9 live frame.
- I did not re-verify the Loop 5 agentic design beyond the scrub mechanics cited in §3.
