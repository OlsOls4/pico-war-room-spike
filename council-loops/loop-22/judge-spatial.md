# Loop 22 — SPATIAL EXPERIENCE DESIGN judge (Build 28)

**Date:** 8 Dec 2026. **Build judged:** 28 (Loop 21 round).
**Materials:** `b28-mid.png` / `b28-done.png` (coordinator) +
`b28v-mid.png` / `b28v-done.png` (parent-verified, content-identical),
read at 1×; clip frames `f_001`, `f_010`, `f_020`, `f_030`, `f_040`
from `b28-glide.mp4` (39.5 s foreground glide clip); Loop 21
implementation note and Loop 20 SYNTHESIS read in full. Fresh judge —
scored from this evidence only, no anchoring on Loop 20's 8.5.

## Score: 9.0 / 10

**One line:** The timeline is now a travelled axis — the clip's sweep,
the lit pins, and the clamped rimmed thumb prove it in motion — but
the locked-off camera still gives no parallax, and the 62 px void and
sofa straddle remain.

## What I verified in the frames and clip

- **Rail genuinely detached (3-of-3 assemblies float).** In `b28-mid`
  and `b28-done` the left rail hangs free of the window with open room
  around it (curtain/floor-lamp visible through the gap), the window
  floats over the room, and the bottom bar floats above the floor with
  clear space beneath it. Identical in the `b28v-*` frames.
- **Ring pinned, 0 px drift.** The 87.5% confidence ring sits in the
  same position in mid and done in both frame pairs; no shift visible
  at 1×. (Note records centre (817, 1381) in both.)
- **Thumb 45 px, now clamped on the bar with a visible rim.** In
  `b28-done` the white disc sits on the bar's right end cap, not
  floating past it — the Loop 20 detached-disc read is gone. Its rim
  is readable at 1× above and below the line. In `b28-mid` the thumb
  sits mid-bar (~x542) with the red CONFIRMING chip tethered to it.
  The rim's outer edge does graze the "03:21:30" tick paper's corner
  (per the note's measurement), but at 1× the white core clears the
  paper and the graze does not read as a collision.
- **Timeline line centred, wash flat and intentional.** The white line
  runs dead-centre through the frosted bar in both states, and the red
  fault wash is a uniform flat band with square ends. It reads as
  deliberate flat design, not failed 3D: nothing else in the bar
  pretends to be dimensional, and the flatness is consistent with the
  bar's frosted-ribbon language. The bar is a flat object placed in a
  3D room, and that placement — floor-level, detached, spanning the
  room's width — is what gives the axis its spatial identity.
- **Filter row ribbon-wide.** The service chips (pay-gw, inventory,
  Fault, auth, db, shipping) span the full bar width below it in both
  frames, readable at 1×.
- **V-depth: mirror clean and single in the done state.** In
  `b28-done` there is one tally strip ("○64 ●119 ●9 ●8") and one
  "FIX VERIFIED — CHECKOUT RECOVERING 03:21" chip at floor centre —
  no doubling, no garble. (The note's strip-check caveat — 73 white px
  from the timeline pin's centre dot — is a measurement confound, not
  a visible defect; at 1× the mirror reads clean.)
- **Active pins light and dim with the scrub.** In `b28-mid` the
  pay-gw + checkout pins below the bar are two stacked coral discs
  at the incident position — visible at 1× under the bar near the
  inventory chip. In `b28-done` all six pins are frosted. Mid lit,
  done unlit, exactly as the scrub state demands.
- **The clip's glide reads as a wavefront travelling through the
  room.** `f_001`: thumb at the axis end, done state. `f_010`: thumb
  pulled back to the incident (~x542 in full-res terms), wash short,
  CONFIRMING chip attached. `f_020`: thumb sweeping right again with
  the orange wash lengthening behind it. `f_030`/`f_040`: thumb back
  on the end cap, wash spanning the full fault span, Fix Verified
  badge up. The wash grows behind the thumb as it travels, so the
  sweep reads as a front advancing along the axis — the timeline
  behaves as a walkable axis in time, not a static ribbon. The
  camera is locked-off throughout (no parallax — SDK 6.2.8 makes
  camera movement impossible, verified in the note), so the depth
  evidence is motion-along-the-axis only, not viewpoint change.

## What moved vs Loop 20's stated basis

Loop 20's Spatial blockers were: trace-card void (~170 px), thumb rim
sub-pixel, no clip / no parallax, no true backdrop blur. Loop 21
moved three of the four:

- **Void 98 px → 62 px** (Loop 20's "~170 px" was the pre-Loop-19
  figure; Loop 21 re-measured 98 → 62). Cut by over a third, not
  killed — still the largest remaining in-window dead space.
- **Thumb rim now real.** 1 dp @30% (sub-pixel, never resolved) →
  4 dp @45%, measurable at 1×. The thumb now reads as a physical
  handle on the rail.
- **Thumb clamped.** The done-state disc no longer floats 27 px past
  the bar end; it sits on the end cap. This was Loop 20's new Polish
  nit, but it is a spatial fix too — the handle now belongs to the
  rail.
- **Clip exists; sweep evidenced.** Loop 20 had no clip and could make
  no motion claim. The glide clip now evidences the wavefront sweep
  and the pins lighting in sequence. Parallax is still absent, and
  remains impossible in this SDK — but the evidence class changed
  from "static frames only" to "motion along the axis", which is why
  this score moves despite the parallax ceiling standing.
- **Active pins (new).** A genuine spatial-temporal beat: floor-plane
  objects respond to the playhead's position. Not in Loop 20's
  Spatial basis at all; it lands here.
- **V-depth run (new).** Mirror clean and single at z −2.2 in the
  done state closes the depth-integrity question Loop 20 left open.

Loop 20's ceiling argument ("without camera parallax, 8.5 is the
architectural cap") does not survive unchanged: it was written when
the only evidence was static frames. The clip + lit pins are a
genuine spatial move of a different kind — axis travel rather than
viewpoint travel — and they earn the half point. They do not earn
more, because the parallax half of the argument still stands.

## What still holds the score back

- **No parallax, by SDK necessity.** Locked-off camera in every frame
  of the clip. The room's depth is conveyed only by static layering
  (window / rail / bar / floor). No viewpoint evidence exists, and
  none can exist in PICO SDK 6.2.8.
- **No true backdrop blur.** Glass is translucent tint + opacity
  only. The frosted assemblies read as tinted panels, not as blurred
  glass; the depth cue that real blur would give is missing.
- **Trace-card void 62 px remains.** Row 8 ends ~62 px above the
  card bottom in the done state. The card is still not filled to its
  edge; it is the last in-window dead space.
- **Sofa disc straddles the bar's left end.** In both frames the grey
  sofa cushion overlaps the bar's left portion and the white timeline
  reads over it. It is a boot-dependent placement, not a build defect,
  but in these frames it muddies the bar's left end.
- **Floor mirrors still low-contrast.** The #1/#2/#3 mirror chips and
  centre tally strip are barely readable at 1× (Loop 21 item 10 not
  attempted). The mirror layer exists but whispers.
- **Hero void ~241 px** — out of scope per Olly's reference, not
  debited.

## Could any Loop 23 build work plausibly raise Spatial?

- **Yes, one item, and it is the only honest one: Loop 21 item 10
  (floor mirrors and wash ends).** Raising the #1/#2/#3 mirror chips
  and centre tally strip to readable contrast would make the floor
  layer — the third depth plane after window and bar — actually
  legible, and softening the wash's square ends would finish the
  flat-ribbon read. That is real, in-scope work that could plausibly
  take Spatial from 9.0 toward 9.5. Everything else on the Spatial
  list is either impossible (camera movement, true blur — both SDK
  limits) or already done (rail, ring, thumb, pins, clip).
- **Killing the remaining 62 px trace void** would also help, but it
  is a card-layout fix, not a spatial move; it would polish the
  interior rather than deepen the room. Worth doing, but it would not
  by itself lift Spatial.
- **No further loop of the same kind raises Spatial past ~9.0–9.5.**
  The remaining gap is parallax, and parallax is impossible in this
  SDK. A 10/10 would need a viewpoint change the platform cannot
  express.

## Verdict

**Spatial 9.0/10.** Build 28's room is genuinely spatial: three
detached assemblies, a pinned ring, a handled thumb on a centred
axis, a flat wash that reads as intentional, a clean single floor
mirror, and — new in this build — a clip proving the timeline is a
travelled axis with pins that light as the wavefront passes. What
keeps it from 9.5 is architectural and unfixable in SDK 6.2.8: no
parallax, no true blur, plus the remaining 62 px void, the sofa
straddle, and the faint floor mirrors.
