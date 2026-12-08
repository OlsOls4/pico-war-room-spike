# Loop 4 — Judge (Technical Implementation lens) — 29 Nov 2026

Fresh judge; did not judge Loops 1–3. Scored Build 7 from the source on
disk, the APK file, the fix-round patch, the official PICO SDK docs, and
the live screenshot `~/workspace/pico-mac/b7-panel.png` (29 Nov ~18:28),
which I read and measured myself. **This is the first loop with live
emulator evidence**, and it moves exactly one score.

## Headline finding

The live pass is real progress and a partial pass. The room is visible
(StageStyle.Mixed confirmed on screen and the SDK quote verified against
PICO's own docs), and the Loop 3 spatial judge's headline finding is
**disproved**: the middle four service chips (checkout, inventory, auth,
db) sit below the window and are readable — they were never occluded
behind it. But the fix round repeated the *same class of error* on the
horizontal axis: I measured the C3 card running off the right frame edge
(x 1370–2159, the image edge), and the outer service chips (pay-gw,
shipping) sit at the frame edges as clipped fragments. The code's own
layout comment reasons only about vertical occlusion ("every room panel
below lives at screen y > 1544px … so none of them is occluded at any
depth") and never considers horizontal frame bounds — and no test asserts
projected screen-space visibility, so nothing could have caught it. The
tap hook is present in code and still does not work in practice
(uiautomator sees nothing, WarRoomTap log empty), which leaves the
interaction beats undemonstrable on this emulator. Technical holds at 8:
the engineering is careful and honest, but the three carried gaps are
unchanged and the hook failure is now a demonstrated miss, not a paper
risk.

## Scorecard

| Criterion | Loop 3 | Loop 4 (this judge) |
|---|---|---|
| Innovation & Creativity | 7–8 | **7** |
| Spatial Experience Design | 5–6 (mean 5.7) | **6** |
| Technical Implementation | 8 | **8** |
| Polish & Presentation | 7 | **7** |
| **Total /40** | **27–29 (mean 28)** | **28** |

Stopping condition (9/10 everywhere) NOT met on any criterion. The total
is flat versus Loop 3's mean, but the composition moved: Spatial 5→6 on
live evidence; everything else is unchanged because the live pass
confirmed the centre of the frame and exposed the edges in equal measure.

## Innovation & Creativity — 7/10

No new mechanic in Build 7 — it is a fix round on Build 6, and it should
be scored as one. What is genuinely inventive is the diagnosis chain:
deriving the black background from the SDK's Full/Mixed semantics plus
the `SeeThrough needsPass=false` logcat line, then fixing it with a
one-word change at two call sites rather than faking a backdrop. The
bundle-true summaries on the cause mirrors are a small creative gain
(each mirror carries a readable "why" in the log's own words). But the
ceiling is unchanged: the generator still covers 3 of the design's 5
fault templates (verified in `IncidentGenerator.kt`: `FaultTemplate` has
exactly three values; `templateFor` draws `TEMPLATES[Random(seed)
.nextInt(3)]`), there is still no model anywhere in the app, so "AI
triages" remains a deterministic scorer, and the wavefront is still the
only spatial mechanic. To reach 9: a 4th/5th fault template, plus either
a real model layer or an honest pitch that stops claiming in-app AI, plus
one more genuinely new spatial mechanic.

## Spatial Experience Design — 6/10

Up from 5, and this point is earned on screen, not on paper — the first
Spatial point in any loop that rests on a screenshot rather than a
calculation. What I verified live (measured on `b7-panel.png`,
2160×2158, not taken from any report):

- **Room visible.** The emulator's simulated living room shows around
  the panel: curtains and floor lamp left, sofa centre, shelves and plant
  right. `StageStyle.Mixed` is the right fix, and I verified the SDK
  wording independently against PICO's official 6.2.8 docs
  (developer.picoxr.com): Mixed = "Mixed your virtual content with
  video passthrough"; Full = "App takeover all display, video
  passthrough will be turned off." The code comment quotes Full
  verbatim. This closes Loop 3's open SDK-verification item.
- **Loop 3 occlusion finding disproved.** Central window spans
  x 260–1940, y 660–~1560. The middle four service chips sit below the
  window (y ≈ 1620–1680) and are readable in one sweep — they are not
  behind the window at any depth. The services-row fix was correctly
  cancelled.
- **C2 readable in one sweep.** C2 card spans x ≈ 40–839, y ≈ 1860–1920,
  fully in frame: "#2 Database connection pool exhausted, 10.9%,
  ✓4 ×5" legible.

What caps it at 6 — the live pass was partial, not clean:

- **C3 is cut at the right edge.** Measured: the C3 card spans
  x ≈ 1370–2159, i.e. it runs off the image edge. "#3 Bad deploy
  v2.14.3, 6.2%, ✓2 ×6" is readable, but the card is materially
  truncated — more than the "slightly cut" the brief claims. The test
  asserts C3 at x = 0.85, scale 0.7 (`RoomUiStateTest.kt`,
  `causePlacementsArcTwoAndThree`) and comments "fully in frame" — the
  assertion is about the intended coordinate, not the rendered frame.
- **Outer service chips are edge fragments.** pay-gw (far left) and
  shipping (far right, with the red slab running off-frame to ~2100)
  sit at/over the frame edges; the middle four are clean, the outer two
  are not. All six chips are also *tiny* — a few pixels of label text —
  legible at full resolution but not designed elements at a glance.
- **Still a frontal cone.** Everything the user sees is one big flat
  panel plus small labels below it. The room is visible *around* the
  panel, but nothing in the room rewards a head-turn, and the wavefront
  reads on screen as a flat grey beam across the sofa (bright band
  x 180–2024 at y ≈ 1560–1600), not a wave sweeping through services.
  The "real 3D incident room" still presents as a 2D dashboard with a
  living-room wallpaper.

To reach 9: fix the horizontal frame bounds (C3 and the outer chips
inside the frame with margin), add a screen-space projection test that
would have caught this (see Technical), and add genuine envelopment —
content that exists outside the frontal cone or a depth cue beyond flat
panels at different z (e.g. the wavefront visibly sweeping through the
services as you scrub). Loop 3's ceiling judgement stands: without
envelopment, Spatial tops out at 7–8 even with perfect placement.

## Technical Implementation — 8/10 (primary lens)

The strongest criterion, and this 8 is now better-evidenced than Loop
3's: the two items Loop 3 left unverified (SDK wording, live rendering)
are both closed, and I verified the honesty claims against the raw
bundle rather than the notes. What I checked in code (see Verification
below): `StageStyle.Mixed` at both open sites; the tap hook present on
every button (`contentDescription` + `testTag` + `WarRoomTap` bounds
logging, `WarRoomPanel.kt:148–149, 690–691, 773–774, 783–784, 846–847,
930–963`); the scorer deriving rankings from bundle patterns and never
touching ground truth (no `groundTruth` reference in `Scorer.kt`);
`fixFor` computing the expected effect from generated lines
(`IncidentGenerator.kt:487–502`); the generator using real seeded RNG
(`Random(seed)`); the fix effect recomputed from the raw bundle lines
as 61% (11/18 checkout errors in-window) → 9% (1/11 post-fix), matching
the stored string exactly; collapse arithmetic 64+119+9+8 = 200;
98 `@Test` annotations counted across the eight test files; the patch
touching exactly five files with all seven frozen files untouched by
construction; top padding `80.dp` (`WarRoomPanel.kt:119`); axis
03:12:00–03:21:30 derived from first/last log lines (`TimeAxis.kt:39,
42`); scorer test asserting C1 82.9/48, C2 10.9, C3 6.2.

What keeps it below 9, unchanged from Loop 3 — plus one new item:

1. **`LEGACY_V1_PATTERNS` still in `Model.kt:111–130`** — now confirmed
   by direct grep, not by exclusion as in Loop 3. The scorer's
   "holds NO per-cause-id rule table" claim is literally a relocation,
   not an elimination: the table moved to `Model.kt` and the shipped
   demo incident (format 1.0.0) still scores through it. The
   architecture is honest about this in comments, but the default
   demo — the one judges will see — does not exercise the general
   path.
2. **Generator still 3 of 5 templates.**
3. **Mid-verify rotation edge unclosed** — documented in code
   (`RoomUiState.kt:24–26`: an in-flight 4s verify animation cancels
   on rotation, user re-taps APPLY FIX). Disclosed, not fixed.
4. **No screen-space visibility/occlusion test exists.** Every
   placement test asserts intended coordinates (`servicePlacementsAre
   AMatchingCurvedRow`, `causePlacementsArcTwoAndThree`,
   `railAndCollapsePanels`); none projects a placement into the
   1280×720dp window or asserts it is inside the frame. This is the
   exact test class that would have caught both the Loop 3 services
   error and this loop's C3 cut. The geometry comments even assert
   "fully in frame" next to values that are not.
5. **NEW — the tap hook does not work in practice.** The hook is
   present and complete in code, yet uiautomator still shows only
   "all recovered" and the WarRoomTap log is empty. The adb-tap
   failure itself is an emulator limitation (SELinux denial on
   `/dev/uinput`, 'virtual touchpad service not added') and I do not
   count it against the app. But whether the semantics hook is being
   stripped by the PICO Compose fork's Stage window or attached to
   nodes outside the accessibility tree is *unexplained* — the team
   claimed the hook "closes" the interaction-testing block, and it
   demonstrably did not. Until the mechanism is understood, grab /
   fix / pull-the-pin / re-roll cannot be demonstrated on this
   emulator at all.
6. **98/98 not re-runnable by me** (no Mac access; no build log in
   the workspace). The count is arithmetically consistent (97 + 1 =
   98) and the differing APK md5 corroborates a rebuild, not the
   test count.

To reach 9: migrate `incident-4815.json` to v1.1 (patterns in the
bundle), delete the shim, add the remaining templates, close the
rotation edge, add a projection/visibility test harness that asserts
every placed panel is inside the frame, and either explain or fix why
the semantics hook does not surface in uiautomator — or replace it
with an in-app debug trigger (see below).

## Polish & Presentation — 7/10

The centre of the frame is genuinely polished, and the numbers are all
true — I recomputed them rather than trusting the note: C1 82.9%
(48 support / 2 contradict), C2 10.9% (4/5), C3 6.2% (2/6), collapse
64/119/9/8 = 200, axis 03:12:00–03:21:30, fix "error rate 61% → 9%
in 90s", "crossed 3 of 6" with pay-gw/checkout/inventory ticked. The
headline "200 lines → 3 causes" is visible with the 80dp top padding
doing its job (headline at y ≈ 770, clear of the ActionBar zone), the
word budget is asserted at 49/50/49 against the ≤ 51 cap, and the
emulator passthrough is honestly a simulated living room, not a real
room. But the live screenshot is also where polish is most punished:
C3's card is cut at the right edge in the hero frame, the six service
chips are tiny labels rather than readable design elements, and the
grey wavefront slab reads as an unexplained beam across the sofa.
There is still no 60 s video cut, and — critically — the interactive
beats (grab, fix-verify, pull-the-pin, re-roll) still cannot be
demonstrated on this emulator, so a video today can only show a
static room. To reach 9: fix the edge clipping, make the service
chips legible at a glance, and land a clean 60 s video cut on Build 7
that shows the green verified frame — which requires the interaction
block to be solved first.

## 9/10 achievability

| Criterion | 9 achievable? | What it needs |
|---|---|---|
| Innovation | Yes, with new work | 4th/5th template + model layer or honest framing + one more spatial mechanic |
| Spatial | Yes, but only with envelopment | Edge-clipping fix + projection test + content outside the frontal cone or a real depth cue; paper-perfect placement alone caps at ~7–8 |
| Technical | Yes, narrowly defined | Migrate 4815 to v1.1, delete `LEGACY_V1_PATTERNS`, remaining templates, rotation edge, projection test harness, tap-hook mechanism explained or replaced |
| Polish | Yes, gated on interaction | Edge clipping + legible chips + 60 s video cut showing the verified frame; the video needs demonstrable grab/fix beats |

## Single most important thing (lowest score: Spatial, 6/10 — but the lever is Technical)

**Build an in-app debug trigger / scripted auto-demo that plays the
grab → fix-verify → pull-the-pin → re-roll beats without adb tap.**
Judges are not required to run the APK (rules §4) — the video carries
the case, and right now the video cannot show a single interactive
beat because emulator input is dead and the tap hook does not surface.
A debug trigger (e.g. a timed auto-play, or a button that steps through
the beats) unblocks the 60 s video cut, proves the interaction code
actually works end-to-end, and sidesteps the unexplained uiautomator
silence entirely. Second priority, in the same round: a projection test
that asserts every placed panel is inside the frame — C3's cut is the
second placement bug of the same class in two loops, and a third one
will cost more than the test ever will. No further room-layout
tweaking until the projection test exists; the geometry is as good as
calculation can make it, and only a rendered-frame assertion can move
it further.

## Verification log — what I checked vs what I could not

**Verified myself (code / files / arithmetic / screenshot):**
- APK `war-room-fix-debug.apk`: md5 `70794550e74841b426c62c30d077b151`,
  13,140,964 bytes — matches the claim exactly (computed locally).
  It is byte-for-byte the same size as Build 6 (13,140,964) with a
  different md5: it is a genuinely different build, and the size
  coincidence stands unexplained but is not evidence of a stale file.
- Patch `wr7_patch.py` read in full: touches exactly five files —
  `RoomUiState.kt`, `ui/WarRoomRoom.kt`, `ui/WarRoomPanel.kt`,
  `WarRoomApp.kt`, `RoomUiStateTest.kt`. Frozen files (`Scorer.kt`,
  `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`, `Model.kt`,
  `Json.kt`, `incident-4815.json`) have no edit targeting them —
  untouched by this round, by construction.
- `StageStyle.Mixed` at both open sites (auto-open `LaunchedEffect`
  and ENTER THE ROOM fallback); `StageStyle.Full` appears only in
  comments. SDK wording verified against PICO's official 6.2.8 docs
  (developer.picoxr.com): Mixed mixes virtual content with video
  passthrough; Full turns passthrough off. The code comment quotes
  Full verbatim. Immersion default 0 unchanged.
- Tap hook present in code: `contentDescription` + `testTag` on
  NEW INCIDENT, RESET, ENTER THE ROOM, GRAB/REJECT per cause,
  APPLY FIX, FIX APPLIED, RESTORE, and `evidence_<lineId>`; `tapBounds`
  logs `WarRoomTap … boundsInWindow=…` via `onGloballyPositioned`
  (`WarRoomPanel.kt:930–963`).
- Scorer: derives rankings from bundle patterns; no `groundTruth`
  reference in `Scorer.kt` or `RoomUiState.kt`; `groundTruthCauseId`
  is set by the generator and never read by the scorer.
- Fix effect computed, not asserted: `fixFor`
  (`IncidentGenerator.kt:487–502`) computes checkout error rate
  in-window vs 90 s post-fix from generated lines. Recomputed from
  the raw frozen bundle: 61% (11/18) → 9% (1/11) — matches the stored
  "error rate 61% → 9% in 90s" exactly.
- Collapse arithmetic 64+119+9+8 = 200; axis 03:12:00–03:21:30 from
  first/last log lines; bundle format 1.0.0, 200 lines.
- `LEGACY_V1_PATTERNS` still present, `Model.kt:111–130`, confirmed
  by direct grep; applied only to v1.0 causes with no patterns.
- Generator: exactly 3 `FaultTemplate` values; seeded RNG
  `Random(seed)`; `templateFor` is the first RNG draw.
- Mid-verify rotation edge: documented in code as cancelling the
  animation (`RoomUiState.kt:24–26`, `WarRoomViewModel.kt:12–13`).
- Test count: 98 `@Test` annotations counted across the eight test
  files (9+6+14+19+9+24+8+9). No placement test projects into
  screen space or asserts frame containment (grep for
  occlu/visib/project/bounds/frustum across tests and main: only
  bounds/clamp hits are axis clamping and visibility flags).
- Screenshot `b7-panel.png` (2160×2158) measured with pixel scans:
  window x 260–1940, y 660–~1560; C2 card x ≈ 40–839, y ≈ 1860–1920
  (fully in frame); C3 card x ≈ 1370–2159 (runs off the right edge);
  services row y ≈ 1620–1680; wavefront band x 180–2024 at
  y ≈ 1560–1600. Room visible: curtains, lamp, sofa, shelves, plant.
  Loop 3's middle-four occlusion claim disproved by these
  measurements.
- Word counts 49/50/49: asserted in `RoomUiStateTest.kt`
  (`roomWordCountStaysAtOrBelowFiftyOne`); I verified the assertions
  exist, not the count itself from the render.

**NOT verified (still open):**
- The canonical Gradle run (98/98, BUILD SUCCESSFUL in 11 s): no
  build log in the workspace and no Mac access from this session.
  Count is consistent; run is the coordinator's claim.
- Anything interactive on screen: grab/reject/pull-the-pin/APPLY FIX/
  re-roll behaviour, uiautomator content-descs, WarRoomTap log lines.
  All pending — and the tap hook's silence in uiautomator is
  unexplained (emulator input failure accounts for adb taps, not
  for the missing semantics tree).
- The 60 s video: does not exist yet for Build 7.
- Whether the C3/outer-chip clipping also occurs on a real headset
  (different FOV/aspect) — the emulator frame is the only evidence.
- The local PICO SDK samples contain no `StageStyle` usage (grep
  returned nothing), but the shipped 6.2.8 `platform` AAR in the
  local Gradle cache was extracted and its `StageStyle` class
  confirms the enum values `Mixed` and `Full` exist in the SDK the
  app builds against; the passthrough semantics are verified from
  PICO's official web docs above, which is the authoritative source.
