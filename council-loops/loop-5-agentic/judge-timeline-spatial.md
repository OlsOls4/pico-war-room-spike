# Loop 5 — Spatial judge: the Fault Ribbon timeline redesign (DESIGN, not built)

**Judge:** fresh spatial judge (not a judge in Loops 1–4). **Lens:** Spatial Experience Design (primary) + Innovation.
**Design scored:** `council-loops/loop-5-agentic/TIMELINE-REDESIGN.md` (29 Nov 2026, not implemented).
**Baseline:** Loop 4, Build 7 live frame — Spatial 6–7 (mean 6.3), ceiling after legibility 8, 9 needs envelopment.
**Evidence read by me:** the design doc; `b8-panel.png` (2160×2158, read at native resolution + centre-column pixel scan); `WarRoomRoom.kt` (rail 2.9×0.02×0.08 #8A8474, marker 0.12×0.06×0.12, slab 2.0×0.06×0.6, SLAB_Y 0.75, RAIL_Y 0.85, RAIL_Z −2.2); `RoomUiState.kt` (placements, `railMarkerX`, `wavefrontZ`, `roomVisibleWords`, `wavefrontColorHex`); `TimeAxis.kt` (`stateAt`, `flipTimes`, `causalOrder`, `wavefrontAt`, `recoveryStart`); `Model.kt` (`ServiceState.colorHex`); `incident-4815.json` (`service_states` read directly); Loop 4 `SYNTHESIS.md` + `judge-spatial.md`; `RoomUiStateTest.kt` / `TimeAxisTest.kt` word-count and causal-order assertions.

## Verdict in one paragraph

The ribbon is the best spatial idea since Loop 3: making the fault's footprint visible at rest fixes the exact defect Loop 4 named ("the timeline does not read spatially at rest"). But as dimensioned, the design repeats the Loop 3 error class — it never projects anything to screen space — and its three vertical elements (playhead rule to y 1.20, ring + clock at its top, 0.50 m curtain, rising node stems) project **inside the window rectangle and behind the window plane for central scrub positions**, i.e. they will be invisible precisely during the scrub beat the design is built around. As specified it does **not** lift Spatial above Loop 4's 7. With the verticals re-dimensioned and projection-tested, it would be an 8. It does not move toward 9.

## Scores

### Spatial Experience Design — 7/10 (Loop 4: 7)

What earns a point: the ribbon itself. A state-coloured rail turns dead grey into the incident's history at rest — green, red, amber, teal, green — with node spacing encoding propagation delay. That is a genuinely spatial encoding (time as a path in the room, distance as delay), it fixes three Loop 4 defects at once (invisible fault at rest, unexplained red wedge, detached labels), and it uses only data `TimeAxis` already computes. On the ribbon alone this design is an 8.

What takes the point back: the verticals, as specified, fail the projection test (see §1.3 below). A playhead whose handle and clock are occluded for ~90% of the scrub, a curtain whose top is sliced by the window, and nodes whose height is never specified and cannot rise above ~0.9 m without disappearing, are not a finished spatial design — they are a sketch that has not met the room. I score the design as written, not the idea behind it: **7, no lift**.

### Innovation & Creativity — 8/10 (Loop 4: 7)

First genuinely new creative move since Loop 3's wavefront/arc ideas (Build 7 was a fix round, Innovation 7 unanimous). The ribbon-as-history plus the curtain sweeping over the nodes is a new spatial encoding of the same data, and it strengthens the entry's one defensible differentiator against DeepCube (time replay, which DeepCube's own pricing page says is "not available yet"). Honest caveat: colour-segmenting a rail is **not** 3D-only — a flat timeline can do it. The 8 rests on the pair (ribbon + curtain passing over nodes + time-as-distance), not on the colour alone; colour alone would be a 7. It is a new encoding, not a new interaction — the scrub already existed — so it does not reach 9.

## 1. Verification of the design's factual claims

### 1.1 Flip times — CONFIRMED, with one correction

From `incident-4815.json` `service_states` and `TimeAxisTest.causalOrderIsPayGwCheckoutInventory` (asserted in tests, re-derived by me from the bundle):

| Service | Flip | First ERROR | Design claim |
|---|---|---|---|
| pay-gw | 03:14:00 → **down** | 03:14:07 | ✓ tie at 03:14:00 |
| checkout | 03:14:00 → **degraded** (down only at 03:15) | 03:14:11 | ~ — "down at 03:14" is wrong by one minute |
| inventory | 03:16:00 → degraded | none | ✓ |
| db / auth / shipping | never flip | auth has 2 ERRORs at 03:13, never flips | ✓ |

`causalOrder` = [pay-gw, checkout, inventory]; tie-break by first ERROR (03:14:07 vs 03:14:11) confirmed. Node x-positions check out exactly: x = −1.45 + 2.9 × (t − 03:12)/(570 s) gives **−0.839** for 03:14 (design: ≈ −0.84 ✓) and **−0.229** for 03:16 (design: ≈ −0.23 ✓).

### 1.2 Ribbon colour sequence — the design's headline claim is WRONG in the middle third

State colours confirmed in `Model.kt`: OK `#4CC38A` green, DEGRADED `#E8B93E` amber, DOWN `#E5484D` red, RECOVERING `#3EC6E8` teal. The "worst state at that time" rule is realisable from `stateAt()` — but the design never defines the severity order (down > degraded > recovering > ok is the only sensible one; it must be written down, because a generated incident can have one service down while another recovers).

Derived from the bundle's own snapshots (1-minute granularity — segment boundaries can only fall on minute marks):

| Segment | Design says | Actually (worst state) | Width |
|---|---|---|---|
| 03:12–03:14 | green | green | 0.61 m |
| 03:14–03:17 | red | red (pay-gw down; checkout degraded→down) | 0.92 m |
| 03:17–03:20 | **teal** ("turn to teal", "teal ~03:17–03:21") | **amber** (pay-gw + checkout degraded) | **0.92 m** |
| 03:20–03:21 | (folded into "teal") | teal (both recovering) | 0.31 m |
| 03:21–03:21:30 | green | green | 0.15 m |

Two errors, both material to the build: **(a)** the ribbon turns to **amber at 03:17, not teal** — `recoveryStart()` (first RECOVERING snapshot) is **03:20:00**, confirmed in the data; the 03:17–03:20 band is amber and it is as wide as the red band (0.92 m). **(b)** The design's §2.5 claim "the 03:17 recovery shows as the ribbon's turn to teal" is false; 03:17 is the fix-apply start (`beginVerify` scrubs 03:17→03:21:30), not the recovery. The real ribbon is red + amber = **1.83 m of 2.9 m in warm colours**, with only a 0.31 m teal coda. The implementation plan must build the amber band the design's narrative omits, or the ribbon will contradict the data on first render.

### 1.3 Geometry — the ribbon fits; the verticals do not (the critical finding)

Projection basis: Loop 4's empirical calibration from the live frame, which I reuse rather than re-derive — horizon ≈ y 1138, ≈ 33.7 px/deg vertical, ≈ 27.6 px/deg horizontal, eye ≈ 1.40 m (consistent with the rail marker at (1.45, 0.85, −2.2) rendering at ≈ (2070, 1612)). My own B8 centre-column scan puts the window bottom edge at y ≈ 1550 (B7: ≈ 1592), i.e. at z = −2.2 the window bottom corresponds to world y ≈ **0.87–0.92 m** (the spread is the inter-frame calibration uncertainty; I use the range, not a point). The window rectangle is x ≈ 257–1939, y ≈ 620–1550. Anything at z = −2.2 projecting inside that rectangle is behind the window plane and invisible — established live twice (Build 6 eye-level arc showed "only slivers"; Build 7 slab at (0, 1.1, −2.3) invisible at rest).

- **Ribbon footprint — fits, marginally.** Same x/z as the current rail; 0.06 tall → spans y 0.82–0.88. Top edge (0.88) sits exactly on the window-bottom threshold (0.87–0.92): mostly visible, its top edge may kiss or tuck behind the window at centre. Flag for the B9 frame; not fatal.
- **Playhead rule (y 0.70–1.20) — FAILS.** At the fault scrub (03:14, x = −0.84): screen x ≈ 1080 − 20.9° × 27.6 ≈ 503, screen y of the top (y 1.20) ≈ 1138 + 5.2° × 33.7 ≈ **1313 — inside the window rectangle**. The top ~0.3 m of the rule, the red ring handle, and the clock pill riding it are all occluded for central scrub positions. The rule is fully visible only when |x| ≳ 1.33 (screen x outside the window's x-range), i.e. scrub fraction ≲ 0.04 or ≳ 0.96 — the first/last ~20 s of the axis. **At rest (x = +1.45, screen x ≈ 2070) the whole playhead is visible, so a rest-frame check would pass and the scrub beat — the design's signature moment — would fail.** That is the worst failure mode: invisible to the check most likely to be run.
- **Curtain (0.30 × 0.50 × 0.60) — UNVERIFIABLE as specified.** The design gives no centre height. Centred on the ribbon it spans y 0.60–1.10, so its top ~0.2 m is occluded centrally, and the frontier label "riding the band's top" goes with it. Its depth (z −1.9…−2.5) correctly envelops the nodes (z −2.2/−2.1) — that part works. But the height must be specified and projected before build.
- **Nodes — height unspecified, so the form is unbuildable as drawn.** Stems "rise from the ribbon to a small frosted disc" with no height given. Any disc above y ≈ 0.87–0.92 at central x is occluded; the current chips already sit at y 0.90 with their tops near the edge. Either the discs sit so low (~0.03 m stems) that nodes are indistinguishable from the current chips, or they rise into the occluded cone. The design must state a disc height and prove it projects below the window — it does neither.
- **Collapse mirror (0, 0.40, −2.2) unchanged — confirmed in code.** No collision with the curtain at rest (curtain x 1.30–1.60 then); mid-scrub the curtain at x ≈ 0 spans y ≥ 0.60 if ribbon-centred, so it clears the collapse mirror at y 0.40 — but only if the curtain's height is as assumed, which is unspecified.

### 1.4 Word budget — "≈51, at the cap" is true at rest and FALSE at scrub start

`RoomUiStateTest.roomWordCountStaysAtOrBelowFiftyOne` asserts the baseline: **49 at rest** (C2 15 + C3 14 + services 12 + rail 2 + collapse 4 + frontier 2), **50 at axis start** ("before the fault" = 3 words vs "all recovered" = 2), 49 verified. I counted the delta by hand from `roomVisibleWords()` (not by executing it — see §5):

- 3 tick labels replace 2 rail labels: **+1**. Playhead clock: **+1**. Net **+2**, as the design says.
- Rest: 49 + 2 = **51 — at the cap ✓**. Verified frame: 49 + 2 = **51 ✓**.
- **Axis start: 50 + 2 = 52 — OVER the 51 cap by one.** The design's claim holds only at rest; the scrub-start state breaches it. A one-word saving is needed somewhere (e.g. the frontier label at scrub start, or dropping the playhead clock when it duplicates a tick — at rest it duplicates "03:21:30").
- Two sloppinesses: §2.5 counts "five time tokens (3 ticks + playhead clock + the window's own clock)" — the window clock is flat UI, not counted by `roomVisibleWords()`, so the room carries 4 time tokens, not 5. And "verified by `roomWordCount()` in the implementation (see plan §4)" points at §4, which is the geometry table — **there is no verification step in the doc at all**.

### 1.5 Smaller claim checks

- **Confirmed:** scrub API (`scrubTo`, `scrubToFraction`, `scrubFraction`, `railMarkerX`) and wavefront derivation (`wavefrontAt`, `positionFraction`, `wavefrontColorHex`) exist as described; `stateAt()` exists; ring red `#D93A1E` matches the existing marker material; root top padding `dp(80f)` confirmed (`WarRoomPanel.kt:125`); collapse placement (0, 0.40, −2.2) confirmed. B8 frame confirms §1's grey bar and red wedge at the right edge; the rail labels **do** now render as glass chips in B8 ("03:12" / "03:21:30" visible) — Loop 4's invisibility is fixed, so §1.5 is now a style complaint, not a rendering bug.
- **Wrong:** the marker is **0.12 × 0.06 × 0.12 m, not a "0.12 m cube"** (§1.3); checkout is degraded, not down, at 03:14 (§1.2 above).
- **N/A for a design:** "frozen files untouched" — nothing is built, so there is nothing to diff (no git repo in this VM in any case).

## 2. The design's three open questions

### (a) Is the state-coloured ribbon too much colour for a 3am room? — No, but the doc mis-sells the balance

Colour here is the existing state vocabulary (`ServiceState.colorHex`), already used on the nodes and slab — the ribbon reuses it rather than inventing a palette, and the v2 rule (state by icon + word, never colour alone) survives via the node state words. A red band across the ribbon is the loudest element in the room, and it should be: the fault is the subject, and at rest it is the only thing that tells the story. The honest correction is quantitative, not aesthetic: the ribbon is not "a red band" — it is **red 0.92 m + amber 0.92 m**, nearly two-thirds warm, with a small teal coda. That is the data (6 of 9.5 minutes non-green), not decoration, so I would not mute the hexes — muting would break consistency with the node/slab colours. Keep the existing hexes at the specified 0.06 m height (do not make the ribbon taller — its top already kisses the window edge). The one change I would make: fix the narrative (§1.2) so the build paints the amber band instead of a teal band that starts three minutes early.

### (b) Nodes at flip times vs even causal-order spacing — flip times, but the tie stagger and right-end grouping as specified are NOT readable

- **Flip-time placement: yes.** It is the design's best idea after the ribbon — distance between nodes *is* propagation delay, and the 2-minute pay-gw→inventory gap reads as 0.61 m of ribbon. Even spacing would lie about the incident. Keep it.
- **The tie stagger: not readable as specified.** Pay-gw (z −2.2) and checkout (z −2.1) share x = −0.84 with a 0.1 m depth stagger. Head-on at ~2.2 m that is ~2.6° of depth — the two discs, same x and same (unspecified) y, will overlap almost exactly, the nearer hiding the farther. "Both readable" is not credible from the frontal viewpoint; depth stagger alone does not separate objects on the same sight-line. Fix: stagger in **y** as well (checkout's stem one step taller, with its disc visibly above pay-gw's) or nudge x by ±0.05 m with a small true-time tick under each — the y-stagger is cleaner, since it does not lie about time.
- **Right-end grouping: not readable, and misleading.** db/auth/shipping at +0.95 / +1.20 / +1.45 sit 0.25 m apart with name + state word beside each disc — adjacent labels at that pitch will collide (current chips are ~0.3 m wide in practice), and shipping at +1.45 sits at the frame edge where the red wedge is already cut off. Worse, on a time axis those positions *mean* flip times (~03:19:52, ~03:20:41, 03:21:30) for services that never flipped — the "never affected zone" has no specified visual marker (no bracket, no divider, no label), so a viewer reads three late flips. Fix, all three: (i) a visible zone divider on the ribbon at ~+0.85; (ii) a distinct form for never-flipped nodes (hollow/outline discs, no stem — or stems without the red history beneath); (iii) pull shipping in from the edge (e.g. +0.80 / +1.05 / +1.30). Also correct the doc: the order given ("db, auth, shipping — alphabetical") is **not alphabetical** (alphabetical is auth, db, shipping; the existing causal+alphabetical order is auth, db, shipping). The plan must pick one order and state it.
- **Unstated:** node disc size and text size are never specified, so the collision and legibility claims above are estimates from the current chips (~60–80 px pills, ~10 px text in B7/B8). The plan must specify them.

### (c) Does this lift Spatial toward 9/10? — Toward 8, yes (once fixed). Toward 9, no.

Loop 4's bar stands: 9 needs **envelopment** — content outside the frontal cone that rewards turning the head — plus the stock living room becoming incident-specific. Everything in this design lives on the same ribbon at z = −2.2, y ≈ 0.85, inside the central cone. A spatial timeline deepens the frontal experience; it does not envelop. It is still a room you face, not a room you turn inside. So: fixed and built, this design lifts Spatial 7 → **8** (it is the best available route to 8 — it fixes the legibility defects *and* adds a genuinely spatial encoding, which the Loop 4 legibility pass alone would not have done). 9 still needs an off-axis element (e.g. a side-wall element the curtain's sweep points toward, or the timeline continuing around a corner) and incident-specific dressing of the room. Do not score this design as progress toward 9.

## 3. Single biggest risk — and how to de-risk it

**Biggest risk: the playhead's handle and clock (and the curtain top, and any raised node disc) are occluded by the window for central scrub positions — the design's signature interaction is invisible exactly when the video shows it.** This is the same error class as Loop 3's occlusion finding (wrong by ~150–190 px) and Loop 4's slab finding, and the design repeats it by dimensioning verticals in world coordinates without a single screen-space projection. Compounding it: the resting frame looks correct, so the most likely check (a rest screenshot) will pass and the failure will only surface in the scrub beat.

**De-risk, in order, before any build:**
1. **Project first.** Using Loop 4's calibration (horizon ≈ 1138, 33.7 px/deg V, 27.6 px/deg H), project every new element (ribbon top edge, playhead top/ring/clock at x = −0.84, 0, +1.45; curtain top; node discs at their specified heights) and assert each falls below the window bottom edge (world y ≲ 0.87 m at z = −2.2) or outside the window's x-range. Write the numbers into the plan; do not build on assertion.
2. **Add the projection test class Loop 3/4 called for** (project every placement to screen space; assert in-frame, not occluded by the window, text not clipped) and extend it to the new placements *before* the B9 frame is taken. The clipped summaries and invisible labels Loop 4 found are exactly what this class catches.
3. **Verify with a mid-scrub frame, not a rest frame.** The B9 check must include scrub = 03:14 (playhead at the fault) as well as rest — the rest frame cannot catch this failure.
4. **Have a fallback geometry ready:** hang the handle and clock *below* the ribbon (a tab at y 0.70–0.88, always below the window edge), cap the rule at y ≈ 0.87, centre the curtain low (y ≈ 0.62, spanning ~0.37–0.87), and keep node discs at y ≲ 0.87 with the tie resolved by y-stagger. If the "rule rising above the nodes" cannot survive projection, the below-ribbon tab is the honest version of the same idea — decide it in the plan, not mid-build.

## 4. What would get Spatial to 8 (and what 9 still needs)

- **To 8:** this design, with (i) the amber band corrected (§1.2), (ii) verticals re-dimensioned to survive projection (§3), (iii) the tie given a y-stagger and the never-flipped zone given a divider + distinct node form (§2b), (iv) the word budget fixed to ≤ 51 at *every* scrub position (§1.4), verified in a B9 frame at rest **and** at 03:14. That is a complete, shippable step: the ribbon at rest + the sweep mid-scrub, both legible.
- **To 9:** still needs envelopment and an incident-specific room (Loop 4's conditions, unchanged by this design). The most promising follow-on is already latent here: let the curtain's sweep *point* somewhere off-axis — e.g. a side element the wavefront reaches — rather than ending at the ribbon's right edge. That is a Loop 6 design question, not this one.

## 5. What I did NOT verify

- **Nothing is built.** No Mac access, no build, no emulator started, no new screenshot taken (per brief). All geometry conclusions rest on Loop 4's calibration plus my B8 centre-column scan — I did not re-derive a fresh calibration from B8, and the window-bottom threshold carries the stated 0.87–0.92 m uncertainty.
- **The word count was counted by hand** from `roomVisibleWords()` logic and the test's asserted baseline (49/50/49); `roomWordCount()` was not executed.
- **Frozen files were not diffed** against a baseline (no git repo in this VM); "untouched" is N/A for a design in any case.
- **Generated incidents not checked:** ribbon segmentation, flip-time placement and the "worst state" order were verified only on INC-4815. On a re-rolled bundle the segment boundaries, tie behaviour and a possible down+recovering overlap are unverified.
- **Node disc size, text size, curtain centre height and stem heights are unspecified in the design**, so collision/occlusion claims for nodes and the curtain are bounds and estimates from current chip sizes, not measurements of specified values.
- **B8 was read once at native resolution** (plus the centre-column scan); I did not re-measure every element pixel by pixel as Loop 4 did for B7, and I did not verify the C2/C3 summary clipping state in B8.
- **The segmented-ribbon implementation** (N meshes/materials replacing the single rail mesh in `WarRoomRoom.kt`) was not prototyped; feasibility is assumed from the existing slab-colour-update pattern, not demonstrated.
