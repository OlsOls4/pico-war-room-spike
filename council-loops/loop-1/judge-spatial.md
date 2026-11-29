# Loop 1 — Judge (Spatial / Presentation lens)

**Judge:** spatial/presentation, independent. **Snapshot:** v3, 29 Nov 2026.
**Evidence inspected:** `~/workspace/pico-mac/triage-v3.png` (live screenshot),
`ui-redesign/DESIGN-SPEC.md`, `WAR-ROOM-REFINED-DESIGN.md` §1–§2/§6,
`spike-build/war-room/app/src/main/java/com/pico/warroom/` (MainActivity, RoomState, TimeAxis, Model).
**Confidence:** high on Spatial/Polish (screenshot + code agree); medium on Innovation/Technical (judged from the same artifacts, not a live run).

## Verdict

**The space is decoration, not load-bearing — and that is the most consequential finding.**
The live build is a flat, vertically scrolling 2D panel floating in the emulator's stock
living room (curtains, sofa, plant, floor lamp). It would work identically on a phone.
It fails the shuffle test outright: shuffle the cards, dots, or SeekBar and nothing
spatial is lost, because nothing is placed in space. The refined design's Spatial 8
describes an ambition (wavefront, evidence at coordinates, room re-arranging around
the fix); **none of it exists in the build**. The code confirms it: `MainActivity.kt`
has zero imports from the PICO Spatial SDK — it is a plain `Activity` of
`LinearLayout`/`SeekBar`/`Button`. The Spatial SDK deps (`tracking`, `sense`) are
declared in `build.gradle.kts` but unused in code. "Re-arrange" in the build is a
list reorder (grabbed card first, others alpha 0.75 + 24dp indent). The "time axis"
is a flat SeekBar. The room behind the panel is unrelated to the incident.

**Total: 23/40** (vs. refined design's own 32/40 for the *design*, not the build).
No criterion is at 9/10. Stopping condition not met.

## Scores

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | **6/10** | The reframe is real and survives scrutiny: forensic reconstruction built for one decision (eliminate 200→3, show counter-evidence) vs. Immersive APM's live mirror. But the *build* does not yet demonstrate it: the triage presents as a static ranked list; no visible live collapse, no re-roll/new-incident control, one seeded incident, no fix-verified ending. Concept 7–8, demonstrated 5–6; scored 6. |
| Spatial Experience Design | **4/10** | Fails the shuffle test (see verdict). One flat panel; services are 3 dots on a line *inside* the panel; time is a SeekBar; the "room" is a stock environment with no incident identity; no wavefront, no 3D re-arrangement, no evidence at coordinates, no floor timeline. Credit for: the panel genuinely floats in space, and the chain row + "crossed 3 of 6" gesture at causality-in-space. A flat dashboard in a room is the definition of 4, not 7–8. The current internal 7–8 scores the design doc, not this build. |
| Technical Implementation | **7/10** | The non-spatial engineering is genuinely solid: deterministic scorer, seeded bundle, 55/55 tests passing, emulator-native classic Views, no cloud/LLM dependency. But the spatial engineering is absent (zero Spatial SDK calls; grab is a button, and adb-tap grab does not work), and there is no re-rollability yet (single frozen incident). 7 = strong core, missing spatial layer. |
| Polish & Presentation | **6/10** | The panel craft is good (8/10 on its own): warm paper/ink/red discipline, rank-encoded GRAB, for/against bars that make C2/C3 net-contested legible, icon-led collapse accounting (64/119/9/8). But the *frame* fails: (1) the headline "200 lines → 3 causes" — the single most important line — is **missing** from the screenshot (black `WarRoom` band the spec forbids is still there); (2) chain labels are clipped to "pa / che / inv"; (3) card #2 is cut off at the fold and #3 is invisible — a judge never sees all three causes in one frame; (4) the stock living room distracts and says nothing about an incident room. On flat video, sound off, a judge sees a scrolling phone UI, not a war-room. Panel 8, frame 4–5; scored 6. |

## What would make Spatial genuinely 9/10

Space must encode the argument, so that shuffling destroys it. All five, in order:

1. **Services as separate panels in space, in causal order along a time axis** — not dots on a line inside one panel. Position = service × time. Shuffle the positions and the causal chain is unreadable.
2. **The propagation wavefront** (see feature proposal below) — a visible boundary sweeping the room as the fault crosses services.
3. **Grab re-arranges in 3D, not in a list** — the grabbed cause's panel moves to centre/forward, others recede in *depth*, the fix panel appears beside it. A list reorder with alpha does not count.
4. **Evidence pinned at coordinates** — each cause's evidence line visibly attached to its service × time position, so the C1/C3 shared-L055 shadow is a visible convergence, not a duplicated text line.
5. **A walkable/scrubbable floor timeline** — scrubbing moves the wavefront and the whole room's state changes around the viewer; teleporting along it lands you in a different moment.

## What would make Polish undeniable on flat video, sound off

- Headline present as frame 1 ("200 lines → 3 causes"), all three cause cards visible in one frame (no scroll cut), close-up cuts per card, an on-screen timeline graphic mirroring the axis, the colour wave visible in a wide shot, and an end frame that closes the loop ("200 lines → 1 decision" + fix-verified metrics, currently absent).
- Dress or dim the environment: the stock living room actively undermines the premise. Either the room reads as an incident room or it recedes to near-black with the panels as the light source. A judge should never wonder why there is a houseplant in a war-room.
- Fix the clipped chain labels and the forbidden black band before any video is cut; both are visible in the current screenshot.

## Highest-upside NEW FEATURE: the propagation wavefront as a visible colour wave through the room

**Single most load-bearing missing spatial feature: the wavefront.**

**Proposal.** Place the six services as six separate small panels arranged along an
arc/corridor in 3D space, in causal order along the time axis (pay-gw → checkout →
inventory → auth → db → shipping), each panel showing its service name and state
colour at the scrub time. Scrubbing the floor timeline (SeekBar retained as the
mouse/keyboard fallback) drives a visible boundary — the wavefront — through the
arc: services behind it flip green → amber → red in causal order; services ahead
stay green. The boundary's position is the fault's position in time, and the cause
card sits at the crossing point. At 03:14:07 pay-gw is red while downstream is
still green; at 03:21:30 all flip to green/recovering. This is refined-design §2
implemented literally, and it is the one beat (40–55s) that makes the 60s demo
legible with the sound off.

- **Moves:** Spatial Experience Design (4 → 8–9: position now encodes causality;
  the shuffle test passes — randomise panel positions and the propagation story
  is destroyed) and Polish & Presentation (6 → 8: the wave sweep is the video's
  wide-shot money beat, readable without audio or narration).
- **Effort:** medium. Reuses what already exists and is tested: `RoomState`
  (state-at-time, `crossed` count), `TimeAxis` (scrub mapping), `Model`
  (service states/colours), the 55-test suite. New work is panel placement +
  scrub-driven recolour + 2–3 preset layouts swapped by the existing state
  machine (exactly the "no custom shaders / no physics engine" constraint in
  refined-design §5). No new scorer, bundle, or data work.
- **Dependencies:** PICO Spatial SDK multi-panel placement in the emulator
  (the emulator already renders one floating panel; this adds N panels at
  distinct positions/depths — the SDK's core pattern, not an exotic API).
  Must be verified in the emulator, not assumed from docs. Mouse/keyboard
  scrub fallback must remain, per the video plan.
- **Buildable in Android Views on the PICO Spatial SDK in the emulator?** Yes,
  as scoped above: standard Views panels placed in 3D + colour state machine.
  No physical-device-only features (no hand tracking, no passthrough, no
  headset-only APIs), no custom shaders, no free-form 3D. The one risk is
  panel-placement API ergonomics in the emulator; if multi-panel placement
  proves unworkable, the fallback is a single wide curved panel with six
  service zones in causal order — weaker (2.5D), but still a wavefront.
- **Observable acceptance conditions:**
  1. Cold viewer, shown only the 40–55s scrub segment with no explanation, narrates back cause → propagation → intervention → outcome.
  2. Shuffle test: randomising the six service panels' positions destroys the causal reading (a rater can no longer say which service failed first).
  3. Scrub to 03:14:07 shows pay-gw DOWN/red with downstream green; scrub to 03:21:30 shows all green/recovering; the crossed count (3 of 6) matches the red set.
  4. Works in the emulator with mouse/keyboard scrub; no headset-only interaction required.
  5. Reads on flat video at YouTube size: the wave is visible in a single wide shot, not only in close-up.

**Runner-up (not chosen):** the visible live collapse — 200 lines streaming into
three piles with the counter falling 200 → 87 → 31 → 3 in the opening 10s. High
Polish/Innovation upside and easier (animation within panels), but it does not
make space load-bearing; the wavefront does. Build the wavefront first; the
collapse is the opening shot that feeds it.

## Disagreements / unknowns / what would change my assessment

- **Disagreement with current internal scores:** Spatial 7–8 and Polish 8
  over-score the build by ~3 and ~2 points respectively. They appear to score
  the refined design and the panel reskin; the live screenshot and the code
  (zero Spatial SDK usage, headline missing, #3 below the fold) do not support
  them. Innovation 7 is close (I score 6 — same concept, less demonstrated);
  Technical 7 I agree with.
- **Unknowns:** (a) whether multi-panel placement behaves in the PICO emulator
  as assumed — unverified, and the wavefront proposal depends on it; (b) whether
  the grab can ever work via emulator input, or whether the GRAB button is
  permanently the only path (affects whether "grab re-arranges in 3D" is
  demonstrable on video); (c) what the room looks like from other camera
  angles — one screenshot, one viewpoint; the stock-environment problem could
  be worse (or the panel could read better) from a wider shot.
- **What would change my scores:** Spatial +3 if the wavefront lands per the
  acceptance conditions above (shuffle test passed, cold-viewer narration);
  Polish +2 if the headline is restored, all three cards fit one frame, and a
  video cut exists showing the wavefront sound-off; Innovation +1 if re-roll
  (new incident, different correct cause) is demonstrated; Technical −2 if
  multi-panel placement fails in the emulator and no fallback is built.
