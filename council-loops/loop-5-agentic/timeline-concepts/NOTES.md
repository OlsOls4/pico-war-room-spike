# Timeline concepts — "The Fault Ribbon"

Concepts generated 29 Nov 2026 from the Build 8 reference frame
(`~/workspace/pico-mac/b8-panel.png`) and
`../TIMELINE-REDESIGN.md`. Concept renders only — the room, window and cause
cards are the reference frame's; only the timeline is redesigned. No app code
was touched.

Real data (for checking the renders against): C1 Payment gateway timeout
82.9%, C2 Database connection pool exhausted 10.9%, C3 Bad deploy v2.14.3
6.2%; collapse 64/119/9/8; axis 03:12:00–03:21:30; services
pay-gw / checkout / inventory / auth / db / shipping.

## 01-resting-frame.png (1616×1584 — NOT 16:9, see slips)

Resting frame: full room as in the reference, ribbon along the bottom,
playhead at the right end. The ribbon reads green → red fault band → teal →
green, with the red band clearly visible at rest. The translucent green
curtain stands at the right end with a red ring at its top and a 03:21:30
pill. All six service nodes are present (pay-gw, checkout, inventory left /
centre; auth, db, shipping right).

Slips:
- Aspect ratio is near-square (1616×1584), not the requested 16:9.
- The service discs sit *inside* the verdict window, above the ribbon, with
  long stems dropping to it — not pinned on the ribbon as designed.
- The old grey scrub circle is still sitting at the centre of the ribbon.
- No ink playhead rule is visible — the red ring floats at the top of the
  curtain with nothing connecting it to the ribbon.
- 03:12 and 03:21:30 are small chips *below* the ribbon (the old detached
  placement); only 03:14 is printed on the ribbon face.
- C2 card at bottom left reads **14.5%** — wrong; the real value is 10.9%.
  (C3 bottom right is too small to read reliably in this render.)

## 02-mid-scrub.png (1616×1584 — NOT 16:9, see slips)

Mid-scrub sweep: playhead + translucent red curtain at ~03:14, passing over
pay-gw and checkout. The red ring handle, ink rule and 03:14:07 clock pill
read well, and the ribbon is red behind the band and teal/green ahead of it.
Nodes are clustered correctly (pay-gw + checkout at the playhead, inventory
just right, auth/db/shipping at the far right).

Slips:
- Aspect ratio is near-square (1616×1584), not the requested 16:9.
- The service discs again hover inside the verdict window rather than
  sitting on the ribbon.
- No 03:14 tick label on the ribbon face; 03:12 / 03:21:30 are detached
  chips below the ribbon.
- The tall red curtain rises through the whole verdict window and partly
  obscures the C1 card text ("Payment gateway timeout") — a real design
  question: at mid-scrub the curtain occludes the window. Worth deciding
  whether the curtain should be shorter or sit in front of the ribbon only.
- Bottom cause cards are garbled: the C2 card (bottom left) appears to show
  **82.9%** (C1's number) under a garbled title, and the C3 card (bottom
  right) is illegible. Do not trust any number on the lower fan in this
  render; the centre C1 card (82.9%) is correct.

## 03-playhead-detail.png (2048×1152, true 16:9)

Close detail: ink playhead rule, red ring handle, translucent red curtain,
and the pay-gw node on the segmented ribbon (green / red / teal / green,
with 03:12 and 03:21:30 embossed on the ribbon face). The frosted disc
correctly shows the card icon, **03:14:07**, **pay-gw**, **down**. This is
the cleanest of the three for the playhead + node forms.

Slips:
- The clock pill and the node disc are merged into a single disc — the
  design has them separate (pill riding the playhead ring, disc on the
  node's own stem). Here one disc carries both the time and the service
  name/state.
- The 03:14 tick label is missing from the ribbon face (only 03:12 and
  03:21:30 are shown).
- The verdict-window text in the blurred background is illegible/garbled
  ("200 lines → 3 causes" is unreadable) — background blur artefact, not a
  data error, but don't quote anything from it.
- The ribbon renders as chunky embossed blocks rather than a slim flat
  ribbon — a stylistic deviation, thicker than the 0.06 m design.

## Overall verdict for Olly

The direction reads: the state-coloured ribbon tells the incident at a
glance in all three frames, and the playhead + curtain sweep (02) is the
strongest spatial moment. Two things to settle before implementation:
1. Node placement — the generator kept putting the discs inside the window
   instead of on the ribbon; confirm the intended look is discs sitting
   just above the ribbon on short stems.
2. Curtain height — at mid-scrub it covers the verdict window; decide
   whether to cap its height below the window or accept the overlap.

---

# Revision 2 concepts (29 Nov 2026, 20:52)

Trigger: Olly on the v1 images — "I don't get why there's a random
coloured gradient and get curtain in them." Revision 2 fixes both: the
ribbon is now BINARY (green everywhere, one solid red band labelled
"FAULT" in white bold — no gradient, no amber, no teal) and the curtain
is DELETED (replaced by a short solid opaque red block, the "fault edge",
on the ribbon at the playhead, visible only while inside the fault).
Design: `../TIMELINE-REDESIGN.md` Revision 2, plan
`../TIMELINE-IMPLEMENTATION-PLAN.md` Revision 2. V1 images are preserved
above; v2 images are the `-v2` files. Generated from the Build 8
reference frame (`~/workspace/pico-mac/b8-panel.png`). Concept renders
only — no app code was touched.

Real data (for checking the renders against): C1 Payment gateway timeout
82.9%, C2 Database connection pool exhausted 10.9%, C3 Bad deploy v2.14.3
6.2%; collapse 64/119/9/8; axis 03:12:00–03:21:30; fault band
03:14–03:20; services pay-gw / checkout / inventory / auth / db /
shipping.

## 01-resting-frame-v2.png (1616×1584 — NOT 16:9, see slips)

Resting frame: the binary ribbon reads green → red FAULT band → green,
with "FAULT" printed in white on the red band. All six service nodes sit
ON the ribbon as small pills (pay-gw, checkout, inventory on the red
band; auth, db, shipping on the green right end). The 03:12 and 03:21:30
labels are printed on the ribbon face. C1 82.9%, C2 10.9%, C3 6.2% all
correct. No gradient, no curtain — the encoding reads without a caption.

Slips:
- Aspect ratio is near-square (1616×1584), not the requested 16:9
  (same slip as v1 01/02).
- The playhead ring at the far right end sits at the frame edge and is
  slightly cut; the ink rule is barely visible, so the ring floats and
  the 03:21:30 clock pill below the ribbon reads as a detached chip
  rather than hanging from the playhead.
- The nodes read as pills sitting on the ribbon rather than pins on
  stems — acceptable at this scale, but the stems are barely visible.

## 02-mid-scrub-v2.png (2048×1152, true 16:9)

Mid-scrub at 03:14:07: the playhead (red ring + ink rule + 03:14:07
clock pill) stands at the left edge of the red FAULT band, and the solid
red fault-edge block sits ON the ribbon at the playhead — opaque, chunky,
clearly a block, not a sheet. pay-gw + checkout are pinned at the
playhead, inventory just right, auth/db/shipping as hollow rings at the
far right. No curtain, nothing obscures the verdict window. The encoding
reads without a caption.

Slips:
- **The red band runs to the right edge and never returns to green.**
  The design has the fault band 03:14–03:20 with green 03:20–03:21:30
  after it; this render paints red all the way to the right end, which
  misrepresents the data (it implies the fault never ended). Generator
  error, not a design error — the design's band ends at 03:20.
- The auth node is a filled pill while db/shipping are hollow rings;
  the design has all three never-flipped nodes hollow.
- The window's own clock still reads 03:21:30 while the scrub is at
  03:14:07 — a reference-frame artefact (the window clock is the
  reference frame's, not the scrub time). Do not quote it as the scrub
  time.
- The bottom cause cards (C2/C3 fan) are cropped out of this frame.

## 03-playhead-detail-v2.png (2048×1152, true 16:9)

Close detail: the binary ribbon (green left, red right with FAULT in
white bold), the thin ink playhead rule, the solid red fault-edge block
on the ribbon at the playhead, and the 03:14:07 clock pill hanging below
the ribbon. The pay-gw node disc reads "pay-gw / down". This is the
cleanest of the three for the fault edge + ribbon forms — the encoding
reads without a caption, and there is no curtain and no gradient.

Slips:
- The red ring handle is missing — the disc at the top of the rule is
  the pay-gw node disc, not the ring handle. The design has both (red
  ring on the playhead, node disc on its own stem); the generator merged
  them into one disc (same class of slip as v1 03).
- The verdict-window text in the blurred background is illegible/garbled
  — background blur artefact, not a data error; do not quote anything
  from it.

## Overall verdict for Olly (Revision 2)

The two confusions are fixed in the renders: there is no coloured
gradient (two colours, one red band, the word FAULT printed on it) and
no curtain (a short solid red block on the ribbon instead). A viewer who
has never seen the app can read all three frames without a caption. The
remaining slips are generator artefacts (aspect ratio on 01, the red
band running to the edge on 02, the missing ring handle on 03), not
design flaws — the design doc has the corrected geometry in each case.

---

# Revision 3 concepts (29 Nov 2026, 20:57)

Trigger: Olly — REMOVE the curtain entirely, do not redesign it as a
different wavefront. That also removes Revision 2's "fault edge" (a
solid red block), because it is a redesigned wavefront. Revision 3 has
NO wavefront object at all: the wavefront is the playhead sweeping
along the binary ribbon (green everywhere, one red band labelled
"FAULT"). Design: `../TIMELINE-REDESIGN.md` Revision 3, plan
`../TIMELINE-IMPLEMENTATION-PLAN.md` Revision 3. V1 and v2 images are
preserved above; v3 images are the `-v3` files. Generated from the
Build 8 reference frame (`~/workspace/pico-mac/b8-panel.png`). Concept
renders only — no app code was touched.

Real data (for checking the renders against): C1 Payment gateway timeout
82.9%, C2 Database connection pool exhausted 10.9%, C3 Bad deploy v2.14.3
6.2%; collapse 64/119/9/8; axis 03:12:00–03:21:30; fault band
03:14–03:20; services pay-gw / checkout / inventory / auth / db /
shipping.

## 01-resting-frame-v3.png (1616×1584 — NOT 16:9, see slips)

Resting frame: the binary ribbon reads green → red FAULT band → green,
with "FAULT" printed in white on the red band and the band correctly
returning to green at the right end. All six service nodes sit ON the
ribbon as lollipop pins (pay-gw, checkout, inventory on the red band;
auth, db, shipping on the green right end). The 03:12 and 03:21:30
labels are printed on the ribbon face. C1 82.9%, C2 10.9%, C3 6.2% all
correct. No curtain, no red block, no gradient — the encoding reads
without a caption.

Slips:
- Aspect ratio is near-square (1616×1584), not the requested 16:9
  (third time — the generator keeps doing this on the resting frame).
- The playhead ring at the far right end sits at the frame edge and is
  slightly cut; the clock pill is not separately visible (merged with
  the 03:21:30 tick label — at rest both read 03:21:30).
- The node name pills sit below the ribbon rather than beside the discs
  — a layout deviation, but they read clearly.

## 02-mid-scrub-v3.png (1616×1584 — NOT 16:9, see slips)

Mid-scrub at 03:14:07: the playhead (red ring + thin rule + 03:14:07
clock pill) stands at the green→red boundary, and the ribbon behind it
(left) is green while ahead (right) is red with "FAULT" in white — the
red/green boundary AT the playhead is the wavefront, and it reads
without a caption. The red band correctly ends and returns to green
before the right end (the v2 slip is fixed). pay-gw + checkout are
pinned at the playhead, inventory just right, auth/db/shipping as
hollow rings at the far right. No curtain, no red block, nothing
obscures the verdict window.

Slips:
- Aspect ratio is near-square (1616×1584), not the requested 16:9.
- The playhead's ink rule is very short (the ring sits just above the
  ribbon) — the playhead reads more as a ring + clock than as a tall
  rule.
- The window's own clock still reads 03:21:30 while the scrub is at
  03:14:07 — a reference-frame artefact (the window clock is the
  reference frame's, not the scrub time). Do not quote it as the scrub
  time.
- The bottom cause cards (C2/C3 fan) are cropped out of this frame.

## 03-playhead-detail-v3.png (2048×1152, true 16:9)

Close detail: the binary ribbon (green left, red right with FAULT in
white bold), the thin ink playhead rule with a clear RED RING handle at
its top, and the 03:14:07 clock pill hanging below the ribbon. The
pay-gw node disc ("pay-gw / down") is on its own stem above the
playhead — separate from the ring handle (the v2 slip is fixed). This is
the cleanest of the three for the playhead + ribbon forms. No curtain,
no red block, no gradient — the encoding reads without a caption.

Slips:
- The verdict-window text in the blurred background is illegible/garbled
  — background blur artefact, not a data error; do not quote anything
  from it.
- The ribbon's red band extends to the right edge of the frame (it is a
  close-up, so the green return is out of frame) — fine for a detail
  shot, not a data error.

## Overall verdict for Olly (Revision 3)

The curtain is gone and nothing replaces it: the three frames show only
the playhead and the binary ribbon, and the encoding reads without a
caption in all three — the red band labelled FAULT, the playhead on the
green→red boundary in 02/03, the nodes pinned on the ribbon. The
remaining slips are generator artefacts (aspect ratio on 01/02, the
short playhead rule on 02, the garbled background on 03), not design
flaws — the design doc has the corrected geometry in each case.
