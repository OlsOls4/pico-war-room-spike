# Loop 5 — Technical Implementation judge (fresh judge, Build 13)

**Judge:** fresh Loop 5 judge — not on Loops 1–4, not on any timeline v1/v2/v3 panel. Scored independently from the code and the four live frames listed below; no prior judge report was read or reused. The implementation note (`council-loops/loop-5-agentic/TIMELINE-IMPLEMENTATION-NOTE.md`) was read and then checked claim-by-claim against code and frames. Where note and frame disagree, the frame wins — and it disagrees in three places (ring, FAULT, ticks).

**Build under judgement:** Build 13, APK md5 `cc334fbde6656f92acacee924c3cef35`, 13,255,201 bytes, claimed 138/138 unit tests. Code at `spike-build/war-room/app/src`.

**Frames read (all 2160×2158, pixel-sampled, not just eyeballed):**
- `~/workspace/pico-mac/b13-done.png` — rest, agent completed ("FIX VERIFIED 03:21", C1 "GRABBED — FIX SELECTED" 87.5%, RESET visible)
- `~/workspace/pico-mac/b13-mid.png` — mid-scrub, agent at 03:14:13 ("crossed 2 of 6", C1 87.5%, "✓7 · ✕0", L055 excluded)
- `~/workspace/pico-mac/b8-panel.png` and `~/workspace/pico-mac/b12-agent.png` — comparison only

**What I could not verify:** I did not run the test suite (no build on the Mac per my brief; no test run exists in this VM to cite), so "138/138" is taken from the note as a claim, not verified by me — I verified the tests *exist* and assert what the note says. I have no logcat, so "0 FATALs" is not independently verified by me; the frames show the app alive at rest and mid-scrub. I have no video, so motion (the smooth scrub) cannot be observed directly — see Q6. I have no rotated-frame or tap log, so rotation and tap behaviour are code-only.

## Scores

| Criterion | Score | Basis |
|---|---|---|
| **Technical Implementation** | **8 / 10** | My criterion. Held from Loop 4's 8, not lifted. |
| Innovation (estimate only) | 7 / 10 | Frame-based estimate, not a full-criterion judgement |
| Spatial (estimate only) | 6 / 10 | Frame-based estimate, not a full-criterion judgement |
| Polish (estimate only) | 6 / 10 | Frame-based estimate, not a full-criterion judgement |
| **Total** | **27 / 40** | Technical verified; other three are my frame-based estimates, marked as such |

Loop 4 total was 27–29/40. Build 13 is roughly flat overall: real technical substance was added (ribbon data model, smooth-scrub driver, two crash fixes, projection harness), but the new ribbon's flagship element fails live and node visibility regressed against Build 8, cancelling the gain.

## The eight assigned checks

### Q1. Playhead ring: GREY DISC, not a red ring — and it does not track the playhead. FAIL.

This is the single most important finding. Code intent vs rendered result diverge completely.

**Code (intent):** `WarRoomRoom.kt:206-217` creates the ring as `MeshResource.createCylinder(0.03f, 0.01f)`, pitched `EulerAngles(90f, 0f, 0f)` (`:239-247`), red `#D93A1E` material (`:214-218`); `update()` repositions it to `playheadX()` every frame (`:283-284`).

**Frames (result):**
- There is **no `#D93A1E`-coloured pixel cluster at the playhead in either B13 frame**: 0 such pixels in the ribbon band of `b13-done.png`; 342 in `b13-mid.png`, all at x 300–317 (not the playhead position, x≈580 in mid / x≈2070 at rest).
- The playhead rule **does** move: black vertical rule at x≈580 in mid (clock pill "03:14:13" below it) and at x≈2060–2070 at rest (black bar y 1650–1750, `b13-done.png` col x=2070). The clock pill moves with it. So `update()` runs and `playheadX()` is correct — the ring alone does not follow.
- The only disc on the ribbon is a **grey disc, 48×49 px, x 1079–1127, y 1588–1637, pixel-identical in `b13-done.png` and `b13-mid.png`** (connected-component analysis; centre column x=1080 identical in both: grey `(157,156,154)` at y 1610, `(153,147,144)` at y 1620). It is also present at identical pixels in `b8-panel.png` and `b12-agent.png`, which predate the ring. It therefore cannot be the ring tracking the playhead: it sits at world x≈0 in all four builds regardless of scrub position, and it is grey, not red.
- Shape note: the static disc *is* near-circular (48×49), not a pin/ellipse — so the note's feared "pin/ellipse" failure mode is not what happened. What happened is worse in one way and better in another: the shape is disc-like, but the colour is wrong (grey, not red) and the position is frozen at x≈0.

**Unverified hypotheses for the mechanism (do not treat as findings):** the ring may be buried inside the ribbon slab (ring at `RAIL_Z = -2.2`, `WarRoomRoom.kt:689`, slab depth 0.10 m vs ring thickness 0.01 m — the ring's whole z-extent sits inside the slab), or the `components.set(TransformComponent(...))` in the initial block (`:239-247`) may defeat the later `setPosition` update. I cannot distinguish these from stills + code; either way the rendered outcome is the same. The note's own fallback condition is triggered: the live frame does not show a red ring, so the thin-box fallback (0.06×0.01×0.06) should have been applied — it was not.

### Q2. "FAULT" label: BELOW the ribbon, not on its face. Note's claim is false live.

- `b13-done.png` / `b13-mid.png`: white "FAULT" pixels span **x 1053–1136, y 1703–1719**. The ribbon's bottom edge at that x is y≈1650 (red `(173,61,59)` at y 1620–1640, sofa grey at y 1660+). The label sits **~55 px below the ribbon, on the grey sofa**, not on the red face.
- Code places it at `(faultX, RAIL_Y, RAIL_Z_FRONT)` — `WarRoomRoom.kt:177` and `:341-348` (white bold 24sp, `RoomUiState.kt:854-868`). The anchor is on the ribbon, but the rendered text panel's centre lands below it (panel anchoring + the closer z −2.05 projecting lower). The note says "white bold 24sp on the red band" — false in both frames.
- It is still legible (white bold on mid-grey sofa, readable in both ribbon crops), so this is a placement miss, not an illegibility failure. But the design intent — the word sitting *on* the fault band — is not delivered.

### Q3. Rail end labels: left readable but off-ribbon; right clipped at the frame edge. FAIL on the right.

- Left "03:12": dark pixels x 47–76, y 1649–1656 in both B13 frames — **left of the ribbon's left edge** (ribbon starts x≈116 at y 1620) and below the ribbon face, on dark floor/runway. Small but readable. Not on the ribbon face as the note claims ("tick labels are bare Ink text on the ribbon face").
- Right "03:21:30": visible only as **"03:21:3" at the extreme right edge in both frames** (right crops of both B13 frames); the final "0" is cut at x=2160. The tick is centred on the axis end (x=+1.45 → screen ≈2054), so its text box extends past the frame.
- Code: `RoomUiState.kt:942-950` derives two ticks; `WarRoomRoom.kt:172-176` centres each panel on its endpoint. Centring on the endpoints is the bug: endpoint-anchored text needs insetting (right-aligned at the right end, left-aligned at the left end), not centring.
- Why the tests miss it: the projection harness (`TimelineTest.kt:297-303, 326-331`) asserts only the **anchor point** is in-frame (`sx in 0..2160`), never the rendered text's extent. The anchor passes; the text clips. Same point-vs-extent hole as Q2 and Q4.

### Q4. Node tie-stagger: does NOT read. The stagger hides a node; the discs are mostly occluded. FAIL, and a regression vs Build 8.

- **Data (verified):** `RoomUiState.kt:886-918` pins flipped nodes at flip-time x; `STEM_STANDARD = 0.05f`, `STEM_TALL = 0.17f` (`:1075-1080`) — the 0.12 m stagger is real in the data, and `TimelineTest.kt:169-176` asserts it (pay-gw/checkout x=−0.84, stem difference exactly 0.12 m).
- **Render (does not match the tested geometry):** `WarRoomRoom.kt:444-475` renders stems as **24dp standard / 80dp tied** — a compressed stand-in, not 0.12 m at this depth. The test asserts data, not rendered positions.
- **Live:** in both B13 frames only **one** node chip is visible on the ribbon — "checkout", a small white pill straddling the green/red boundary at x≈520–580, y≈1555–1585 (tie crops), showing only its lower half; its state word is cut. **pay-gw is nowhere visible** (same x as checkout, taller stem → disc higher → fully behind the control panel). Inventory (−0.23, screen ≈950) is nowhere visible. The never-flipped hollow nodes (auth/db/shipping, +1.02/+1.19/+1.36) appear only as **three faint outline arcs on the green ribbon's top edge** (zone crop, x≈1850/1950/2050) — they read as scratches, not nodes; no names or state words are legible.
- **Cause:** nodes are anchored at `RAIL_Y` (`WarRoomRoom.kt:169-171`) with the disc *above* the anchor, and the control panel occupies x 257–1939, y 620–~1550 at that depth. Disc tops project into the window rectangle and are occluded. The projection test only projects the anchor point (`TimelineTest.kt:315-317`, y=0.85), never the disc tops — the note itself concedes the tops "graze the B7 window-bottom line". Live, they do worse than graze: all but one are hidden.
- **Regression:** `b8-panel.png` shows five chips (pay-gw, checkout, inventory, auth, db) fully visible *below* the rail. Build 13 moved the nodes onto the ribbon and lost that visibility.

### Q5. Zone divider: READS. PASS.

- Black vertical strip at **x≈1783, full ribbon height**, in both B13 frames (ribbon-band sampling: red ends / green begins at 1783 at y 1620; visible in both ribbon crops and the zone crop).
- Code: `RoomUiState.kt:871-877` derives it from the red band's right edge (+0.992, not hard-coded); `WarRoomRoom.kt:220, 251-253, 285-289`. Test: `TimelineTest.kt:212-216` asserts 0.99. The +0.99 choice (over the plan's contradictory +0.85) matches the live red/green boundary. Clean pass — the one ribbon element with no live defect.

### Q6. Smooth scrub: code is correct and well-wired; the glide itself is NOT provable from a still.

- **Code (verified):** `AgentDriver` routes both `TestRival` and `ConfirmCausalOrder` through `smoothScrubTo()` (`WarRoomPanel.kt:361-366`); the driver is a ~3.5 s linear ramp (`SMOOTH_SCRUB_MS = 3500L`, `:443`), ~60 fps (`delay(16)`, `:438`), stepping `scrubToFraction` (`:436`). Guards re-checked every frame (`:432`: returns at once on pause/stop/new run id); rotation cancels via `CancellationException` from the `delay`, caught in `AgentDriver` which pauses the run (`:393-397`). Manual slider scrub stays direct (`:194`); verify keeps its own 4 s ramp. The ~7 s run growth (2 scrub steps × 3.5 s) follows from the code. No separate demo mode — the agent's own steps glide, which is the right architectural call.
- **What the still can prove:** `b13-mid.png` shows the playhead at an intermediate position (rule x≈580, clock "03:14:13", frontier "wavefront: checkout") — consistent with a mid-ramp position.
- **What it cannot prove:** a single still cannot distinguish a smooth ramp from a discrete jump that happened to land at 03:14:13. The glide is a motion claim; it needs a frame sequence or video. I verified the mechanism, not the motion.
- **Adjacent live defect:** the clock pill is bisected by the playhead rule in both frames (see Polish note below) — the rule and the pill share x=`playheadX()` and overlap in y (rule 0.64–0.83, `WarRoomRoom.kt:199`; pill at `playheadClockY()` 0.66, `RoomUiState.kt:935`), so the rule passes through the pill's centre. In mid, the pill spans x≈565–615 at y≈1720 with the black rule at x≈590 through it; at rest the same at x≈2060. The frontier label is likewise bisected at rest ("all re|overed", done right crop).

### Q7. Word count 51/51/51: test exists and asserts it; frames show no word-count clipping — but the count is modelled, not rendered-visible.

- Test exists: `TimelineTest.kt:262-275` asserts `roomWordCount() == 51` at rest, at scrub start ("fault ahead", `RoomUiState.kt:969-975`), and at mid-scrub (03:14:07). Counting code: `RoomUiState.kt:1002-1049` (ticks + FAULT + clock + node names/state words + collapse + frontier + verify).
- I did **not** execute the suite, so 51 is verified as an asserted value, not as a passing run.
- Live caveat: the count includes node names + state words for **all six** services, but in the frames only "checkout" is legible and its state word is cut. The test counts words the model says are shown, not words a viewer can actually read. That is a test-fidelity gap, not a word-count breach — but it means "51" overstates the visible text.
- No clipped text in the frames is attributable to the word budget. The half-cut REJECT button in `b13-mid.png` is the panel's scroll fold (see Q8), not a word-count issue.

### Q8. Agent trace below the fold: reachable, not unreachable — a minor gap, not a technical defect.

- The trace lives in the 2D panel, not the room (`WarRoomPanel.kt:466-534`: `AgentInvestigatorSection`, plain `Column` of `AgentTraceRow`s). The panel's root `Column` has **`.verticalScroll(rememberScrollState())`** (`WarRoomPanel.kt:132`). The trace is therefore one scroll away in the panel — reachable by the same 2D interaction that works for the panel's buttons. It is invisible at rest in both frames, and the demo video will not show it unless someone scrolls, which weakens the "agent" story in the default framing — but that is a framing/polish issue, not unreachable content and not an emulator limitation. I do **not** count it as a technical defect.
- The trace itself is technically sound: deterministic policy (`AgentInvestigator.kt`), property test 3 seeds × 3 templates (`AgentInvestigatorTest.kt:219`), no-ground-truth source test (`:362-375`, reads `AgentInvestigator.kt` and asserts no "groundtruth" mention — I confirmed no such mention exists in the file), termination/step-cap tests. The scorer never reads ground truth (`Model.kt:22-27`).

## What is technically strong in Build 13 (credit where due)

- **Ribbon data model:** pure getters, no new mutable state (`RoomUiState.kt:792-949`); worst-state runs with same-value merge, exact tiling (first start 0, last end 1), 32-run cap preserving tiling. Live-verified: pixel sampling at y 1620 gives green `(93,170,126)` x 116–532, red `(173,61,59)` x 532–1783, green x 1783+ — three runs, boundaries at the bundle's first flip (03:14) and `recoveryStart()` (03:20), matching the tested 1.83 m red width.
- **Segment pool:** one shared 2.9×0.06×0.10 box mesh, 32 materials/entities, `update()` repositions/rescales/recolours, unused slots parked at y=−100 (`WarRoomRoom.kt:121-128, 188-197, 272-280`). No mesh rebuild on re-roll — efficient and correct in code.
- **Smooth-scrub driver:** correctly wired into the agent's own steps (Q6), abort-safe on pause/stop/new run/rotation.
- **Two crash fixes, root-caused and tested:** `lamp_dot_pending.xml` is now a `<vector>` (its own comment cites the Build 10 FATAL at `WarRoomPanel.kt:646` — `<shape>` passed to `painterResource`); `PainterResourceDrawableTest` (3 tests) covers it. The zero-weight crash is fixed in three places by omitting zero sides (`WarRoomPanel.kt:903-914` for/against bar, `:614-619` collapse accounting, `WarRoomRoom.kt` mirror). **Live evidence:** `b13-mid.png` shows the inventory pending hollow dot (○) at 03:14:13 — the exact branch that crashed in Build 10 — rendering without a crash, and the agent reaches completion in both B13 frames.
- **Projection harness exists** (`TimelineTest.kt:291-365`, calibration reproducing B7 1592 / B8 1545 within ~4–5 px) — a genuine addition, but see below: it tests points, not extents.

## Loop 4's conditions for 9/10 — audit (did Build 13 close them?)

| Loop 4 condition | Status in Build 13 | Evidence |
|---|---|---|
| Migrate `incident-4815.json` to v1.1 (patterns in bundle) | **NOT done** | Asset still `"format_version": "1.0.0"`, causes carry no `support_patterns`/`contradict_patterns` (verified by parsing `app/src/main/assets/incident-4815.json`) |
| Delete the `LEGACY_V1_PATTERNS` shim | **NOT done** | Still present, `Model.kt:111-155`, applied for v1.0 bundles (`:149, :155`). Contained (frozen-bundle-only, unknown ids → empty patterns), but not deleted. |
| Add the remaining generator templates | **NOT done** | Still exactly 3 templates — `FaultTemplate` enum, `IncidentGenerator.kt:38-47` (UPSTREAM_TIMEOUT, DB_POOL_EXHAUSTION, BAD_DEPLOY). No new template in the tree. |
| Close the rotation edge | **PARTIAL (code only)** | State held across config changes (`WarRoomViewModel.kt:7-12`); `CancellationException` → `pauseAgent()` (`WarRoomPanel.kt:393-397`); smooth-scrub cancels the same way. But **no rotation test exists** in the suite (grep: zero rotation tests) and no rotated frame was supplied — and the in-flight 4 s verify still does not survive rotation (documented, `WarRoomViewModel.kt:12`). |
| Add the projection/visibility test harness | **PARTIAL** | Harness added (`TimelineTest.kt:291-365`) and it would have caught the old playhead-occlusion bug — but it projects **anchor points only**. Live frames falsify its implied coverage three times: FAULT renders ~55 px below its anchor, the right tick clips past its in-frame anchor, and node discs rise above their anchors into the window. The harness needs rendered extents (disc tops, text boxes), not points. |
| Explain or replace the tap hook | **PARTIAL (explained)** | `tapBounds` logcat hook retained (`WarRoomPanel.kt:1194-1227`); the *need* for a tap is explained away by auto-start (`:448-459`: no tap on RUN because taps cannot reach Stage 3D panels; panel buttons are Compose clickables, "adb tap is proven to work on it", `:71`). The hook itself is unchanged and tap behaviour is not verifiable from stills. |

Two of six closed (none fully), three partial, two not done. That alone keeps 9 out of reach — before even counting the new live defects.

## Is 9/10 met? No. Is it achievable? Yes — with a specific, small set of fixes.

**Verdict: 9/10 is NOT met on Technical.** Build 13's technical *substance* improved on Loop 4 (driver, fixes, harness, ribbon model), but its flagship new render — the playhead ring — fails live in every frame, node visibility regressed against Build 8, and two of Loop 4's explicit 9-conditions (v1.1 migration + shim deletion, new templates) were not attempted. A 9 requires the code's claims to survive contact with the live frame; here the three most load-bearing live claims (red ring at the playhead, FAULT on the band, nodes reading on the ribbon) do not.

**What would get to 9 (in order):**
1. **Make the ring render red at the playhead** — move it to `RAIL_Z_FRONT` (in front of the ribbon slab) or use the note's own thin-box fallback, and verify live at two scrub positions (rest + 03:14) that a red disc sits exactly on the rule. Until the playhead's handle is visible, the smooth-scrub driver has nothing to show.
2. **Migrate the frozen bundle to v1.1 and delete `LEGACY_V1_PATTERNS`** — the Loop 4 condition, still open; it is the cleanest remaining debt removal.
3. **Anchor text boxes, not points** — inset the end ticks (right-align "03:21:30" inside the frame, left-align "03:12"), put FAULT on the ribbon face (verify the rendered text centre, not the anchor), offset the clock pill and frontier label off the rule's x so the rule stops bisecting them — and extend the projection harness to assert rendered extents (disc tops, full text boxes), which would have caught all three live failures.
4. **Move the node discs below the ribbon top edge** (or drop the disc tops below the window bottom) so all six read — restoring Build 8's chip visibility — and add one more generator template if the "remaining templates" gap is to close.
5. **Add a rotation test** (state + scrub position survive; agent pauses, not crashes) — the last code-only edge.

## Single highest-leverage next fix for Technical

**Fix the playhead ring so it renders red at the playhead (item 1 above).** It is the one defect that is visible in every frame, it is the visual anchor of the smooth-scrub driver — the feature this loop's technical work exists to serve — and the note itself already named the fallback (thin box) for exactly this failure. One live re-verification at rest and at 03:14 would confirm it. Everything else on the list is real, but none of it matters to a viewer if the playhead still has no handle.
