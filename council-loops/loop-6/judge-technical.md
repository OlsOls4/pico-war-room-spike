# Loop 6 — Technical judge (Build 14)

**Date:** 29 Nov 2026. **Build scored:** Build 14, APK md5 `fb3a21a08c7a927af8b693393988c412`
(implementation note, `LOOP-6-IMPLEMENTATION-NOTE.md`). **Judge:** technical only, fresh
— no Loop 1–5 judging.

## Score

| Criterion | Score | Whose |
|---|---|---|
| Innovation & Creativity | 7.3 | Loop 5 consensus, carried |
| Spatial Experience Design | 6.5 | Loop 5 consensus, carried |
| **Technical Implementation** | **8 / 10** | **mine** |
| Polish & Presentation | 6.3 | Loop 5 consensus, carried |
| **Total** | **28 / 40** (28.1) | carried + mine |

Only the Technical 8 is mine. The total is comparable to Loop 5's 28 by construction,
not by re-judging the other three criteria. Loop 5 consensus: Technical 8 (mean 7.8).
My 8 is the same number with a different composition (see §8).

## Method and limits

- Read all four frames with the read tool and pixel-sampled them with PIL:
  `b14-mid.png`, `b14-done.png`, `b13-mid.png`, `b13-done.png` (all 2160×2158),
  plus `b8-panel.png`, `b12-agent.png`, `b7-panel.png`, `b10-agent.png`,
  `triage-screen.png`, `spike-room1.png` for the disc question.
- Read the source: `WarRoomRoom.kt`, `RoomUiState.kt` (getters), `WarRoomPanel.kt`
  (driver), `TimelineTest.kt` (whole file), `Model.kt`, `IncidentGenerator.kt`,
  `WarColors.kt`, `lamp_dot_pending.xml`, `incident-4815.json`.
- Counted `@Test` annotations in the tree: **142**, matching the note's "142/142".
  **I did not execute the test suite** (no build per this brief): "142/142 pass" is the
  implementation note's claim. What I verified is that 142 tests exist and the ones
  I read assert what the note says they assert.
- 0 FATALs / 30 s+ lifetime is the parent's report; I have no logcat access in this
  brief and did not verify it independently. The code evidence for it is in §6.

---

## 1. Intent vs render on the grey disc — the note is right about the code, wrong about what the frame would show

**The ring entity is genuinely gone from the code.** There is no `createCylinder`
anywhere in `app/src/main/java/` (grep: 0 hits). The scene graph has exactly four
box meshes — ribbon segments (`WarRoomRoom.kt:194`), ink rule (`:205`), playhead
handle (`:226`, 0.06×0.06×0.01, `#D93A1E`), zone divider (`:234`) — and four
`ModelEntity` creations (`:244–260`). No cylinder, sphere, or disc entity exists
in the app. The note's claim "the ring entity is gone outright" is **true in code**.

**But the grey disc persists in both Build 14 frames, and it was never the ring.**
Pixel sampling (grey 138–152, tight predicate):

| Frame | Disc bbox (x, y) | px count | Centre px (1102,1614) |
|---|---|---|---|
| `b8-panel.png` | 1079–1128, 1588–1637 | 1535 | (206,207,205) |
| `b12-agent.png` | 1079–1128, 1588–1637 | 1535 | (206,207,205) |
| `b13-mid.png` | 1079–1126, 1591–1637 | 1514 | (207,206,205) |
| `b14-mid.png` | 1079–1126, 1591–1637 | 1477 | (207,206,205) |
| `b14-done.png` | 1079–1126, 1591–1637 | 1477 | (207,206,205) |

The disc is a ~48×47 px grey circle, centre ≈ (1102,1614), with a near-white centre
dot — pixel-identical in B8, B12, B13 and B14 (the small count drift, 1535→1477, is
edge anti-aliasing against different backgrounds: grey rail in B8/B12, red band in
B13/B14). It predates the ribbon (B8/B12 had the thin grey rail, no ribbon) and
predates the ring (introduced in Build 13). It is absent from `triage-screen.png`
(no 3D room; px (1102,1614) = (97,96,91)) and different in `spike-room1.png`
((190,61,46) — a different 3D scene), so it is tied to the War-Room 3D room scene,
not a 2D screen overlay.

**Mechanism / verdict:** the disc cannot be produced by any entity in the current
app — exhaustive search finds no disc-producing code. The note's conditional
("if the disc persists it is a separate stale/emulator artefact") is the correct
branch, and the frame resolves it: **the disc is a separate artefact, not the ring.**
The most likely sources are an emulator living-room/backdrop element or a PICO
runtime element rendering in front of the ribbon plane; I cannot distinguish those
two from the evidence available, and I do not claim to. What is established is the
negative: not the ring, not any current app entity.

**Consequence for Loop 5:** Loop 5's headline mechanism was wrong. The Build 13 ring
did not "render as a frozen grey disc" — it never rendered at all (zero
`#D93A1E`-family pixels in `b13-mid.png` by my sampling, matching Loop 5's zero
finding), and the grey disc the judges measured was always this unrelated artefact
sitting on top of the opaque band. The Loop 5 diagnosis conflated two things. The
Loop 6 repair fixed the real ring defect (a red handle now renders and moves, §2)
but the visible symptom the judges actually measured — a stationary grey disc on
the red band — is unchanged in the frame. A viewer still sees a grey disc that
reads as a broken playhead handle; the team now knows it is not theirs, but nothing
in the frame tells the viewer that.

---

## 2. The red box playhead — renders red and moves, but disagrees with the rule on screen

**Live measurements** (handle-red predicate ≈ gamma-corrected `#D93A1E`, solid fills):

| Frame | Handle bbox | Rule (black cols, y1660–1800) | Handle centre vs rule centre |
|---|---|---|---|
| `b14-mid.png` (03:14:13) | x 528–571, y 1645–1688 (44×44, 1913 px) | x 581–599 | ≈550 vs ≈590 — **~40 px apart** |
| `b14-done.png` (03:21:30) | x 2119–2159, y 1645–1689 (1833 px) | x 2051–2072 | ≈2139 vs ≈2062 — **~77 px apart** |
| `b13-mid.png` | none (zero handle-red pixels) | x 583–596 | — |

**Code:** `playheadHandleX() == playheadX()` by construction (`RoomUiState.kt:1006`
delegates to `playheadX()`, `:990`, which is `railMarkerX()`), and
`WarRoomRoom.kt:289–290` sets both positions from those getters every `update()`.
That half of the note's claim is true — in **world** space the two share x.

**Why the frame disagrees:** the two objects sit at different depths — handle at
`RIBBON_Z_FRONT = -2.05` (`RoomUiState.kt:1010,1215`), rule at `RAIL_Z = -2.2`
(`WarRoomRoom.kt:718`). Under perspective projection a closer object projects
further from the optical centre than a farther object at the same world x. At
playhead x < 0 (mid) the handle renders ~40 px left of the rule; at x = +1.45
(rest) it renders ~77 px right of the rule. The harness's own `project()`
(`TimelineTest.kt:385–389`, `sx = 1080 + degrees(atan2(x, -z)) * 27.6`) predicts
this split: at 03:14 it gives rule ≈545, handle ≈510 — a 35 px split against the
live 40 px. The note's "sharing the rule's x by construction — the two cannot
disagree again" is true in world coordinates and **false in screen coordinates**,
which is the only place a viewer can see it. Same class of error as Loop 5's
point-only harness: world-space reasoning applied to a perspective render.

**Two further live facts:**

- **The handle sits below the ribbon face, not on it.** Ribbon vertical extent at
  x=1500 and x=300 is y 1576–1641 in both B14 frames; the handle spans y 1645–1688
  — almost entirely below the ribbon's bottom edge (~1641). Handle world y is 0.83
  (`RoomUiState.kt:1008`), only 0.02 m below the ribbon centre 0.85, but the
  0.15 m depth advantage plus perspective drops it ~50 px below the ribbon centre
  on screen (the harness model predicts the same: handle centre ≈1657 vs ribbon
  centre ≈1606). "Placed at the ribbon's front edge" is true as a z-statement;
  as a rendered statement the handle reads as a small red square floating just
  below the band.
- **The rest position is off-frame — a code bug, not a framing artefact.** The
  ribbon's right end is at screen x≈2085 (green band row at y=1630 spans 117–2085);
  the handle at rest is at 2119–2159, past the ribbon end and clipped ~3 px at the
  2160 frame edge (44 px wide, so its true extent reaches ≈2163). The camera framing
  is unchanged from B13, where the rule at rest rendered in-frame at x 2048–2073.
  The overshoot is caused by the handle's z (−2.05 vs the ribbon's −2.2), not by the
  camera. The Loop 5 requirement "ribbon inset ≥40 px" was applied to the tick
  labels (`TimelineTest.kt` tick-margin assertions) but not to the handle's rest
  position; the handle's own harness check is only "in-frame" (right ≤ 2160), which
  it passes by 1 px while visibly cut.

**Credit due:** the handle does exist now, is red, and does travel — mid x≈550 to
rest x≈2139, ~1590 px of travel, tracking the scrub. The Loop 5 core failure (no red
handle at the playhead) is fixed in substance; what remains is a screen-space
disagreement with the rule and a below-face / clipped rest position.

---

## 3. Projection harness — a genuine step, with one blind spot on the headline relationship

**What it is now** (`TimelineTest.kt`): rendered screen boxes via `panelRect`
(projected corners, `:385–404`) for node discs, handle, clock pill, ink rule,
frontier/cursor label, FAULT, ticks, divider and cause mirrors — asserted
in-frame, below the B7 window bottom (y 1592), and pairwise non-overlapping — at
four states: rest (`projection_allTimelineElementsBelowWindowAtRest`, `:564`),
central scrub 03:14 (`:571`), mid-scrub with cursor (`:580`), closing frame
(`:592`). Calibration test reproduces the judges' window-bottom anchors
(`:623–631`). This is a real advance over Loop 5's point-only harness, and it is
the Loop 5 gap most directly closed.

**Did it catch the claimed defects?** The assertions exist and are shaped to fail
on the first-draft geometry, so the note's claim is consistent with the code
(I did not execute the suite, so "caught" is the note's word, verified as
plausible, not as a passing run I observed):
- Tied discs overlapping 11 px → pairwise `assertNoOverlap` on all disc rects
  (`:442–461` area) plus the y-values asserted in `nodePlacementsOn4815`
  (`:169–176`: pay-gw bottom 0.733, checkout 0.658, stem step 0.075 m after the
  0.046 m first draft failed).
- Pill/label overlapping 8 px → `assertNoOverlap(pillRect, labelRect)` and
  pill-vs-rule / label-vs-rule non-overlap in `assertTimelineProjectsCleanly`.
- Rest label on the db disc → label-vs-disc non-overlap for every disc, at rest.
- Mirror boxes now scaled by placement scale (0.90×0.10 m × scale) rather than flat.

**The blind spot:** the harness projects the handle (z −2.05) and the rule (z −2.2)
through the same perspective `project()` — its own model *predicts* the ~35–40 px
handle/rule screen split (§2) — and **never asserts the two agree on screen**.
It asserts `handleRect` in-frame/below-window (`:465`) and `pillRect`/`labelRect`
clear of `ruleRect` (`:478`), but there is no assertion comparing handle-x to
rule-x, and no assertion that the handle sits on the ribbon face (its vertical
position is only checked against the window bottom and frame bounds). The harness
also, necessarily, has no assertion covering any non-app artefact — the grey disc
(§1) is outside its model entirely. So the harness would pass a build whose
playhead has two competing "now" markers 40–77 px apart — which is exactly what
Build 14 is. The Loop 5 lesson was "assert rendered extents"; the remaining lesson
is "assert the relationships between rendered elements, not just each element
against the frame".

---

## 4. Agent cursor + smooth scrub — correctly wired; stills still cannot prove the glide

**Wiring (verified in code):** `AgentDriver` (`WarRoomPanel.kt:340–418`) sets
`ui.setAgentCursor("TESTING ${action.causeId}")` before a `TestRival` glide
(`:372`) and `"CONFIRMING ORDER"` before a `ConfirmCausalOrder` glide (`:376`),
then `smoothScrubTo` (`:439–457`), then clears the cursor after `observe`
(`:407`, `setAgentCursor(null)`). `setAgentCursor` is the driver-only setter
(`RoomUiState.kt:118–128`); the label is cleared on stop/pause too (`:291,319,340`).
The room renders the cursor in the frontier label's slot, red, 2 words
(`WarRoomRoom.kt` frontier attachment), and the word-count test holds 51 with the
cursor set (`TimelineTest.kt:wordCountFiftyOneWithAgentCursorDuringScrub`).

**Live:** `b14-mid.png` shows `CONFIRMING ORDER` in red below the ribbon
(≈x700–790, y≈1720), clock pill `03:14:13` clear of the rule (rule x581–599,
pill ≈x660–750), `crossed 2 of 6` — a genuine mid-glide ConfirmCausalOrder state,
not a flip point. The cursor mechanism is confirmed live, not just in code.

**The ramp:** `smoothScrubTo` is a ~3.5 s linear `scrubToFraction` ramp
(`SMOOTH_SCRUB_MS = 3500L`, `:460`; 16 ms frame loop, `:453`) with guards
re-checked every frame (pause / stop / new run-id aborts, `:449`) and rotation
cancelling via `CancellationException` → `pauseAgent()` (`:410–416`). Auto-start
is a 1500 ms delay after collapse staging (`:476`, `AgentAutoStart`).

**Stills cannot prove the glide — stated explicitly, as required.** The mid frame
is consistent with a mid-ramp position, but equally consistent with a discrete jump
that happened to land at 03:14:13. Only one frame shows the cursor, so even the
cursor's travel is not demonstrated across stills (nothing shows it at two
different x positions). The glide needs video; the stills prove the cursor exists
and rides the playhead at one instant, nothing about motion.

---

## 5. Loop 5 9-conditions re-audit — none moved

| Loop 4 condition (Loop 5 audit) | Status in Build 14 | Evidence |
|---|---|---|
| Migrate `incident-4815.json` to v1.1 | **NOT done** | asset still `"format_version": "1.0.0"` (`incident-4815.json:2`) |
| Delete `LEGACY_V1_PATTERNS` shim | **NOT done** | still present, `Model.kt:111`, used `:149,155` |
| Add remaining generator templates | **NOT done** | still exactly 3 (`FaultTemplate`, `IncidentGenerator.kt:38–47`) |
| Close the rotation edge | **PARTIAL (code only), unchanged** | no rotation test exists in `app/src/test/java/` (grep: none); `RoomUiState.kt:24–26` still documents the in-flight 4 s verify does not survive rotation |
| Projection / visibility harness | **Advanced: PARTIAL → substantially closed, with a blind spot** | rendered boxes at four states (§3), but no handle-vs-rule screen agreement assertion and no on-face assertion |
| Explain or replace the tap hook | **PARTIAL (explained), unchanged** | `tapBounds` log-only hook still `WarRoomPanel.kt:1215–1217`; auto-start still the explanation (`:465` comment); adb tap on Stage 3D panels still not working per parent |

**Plain statement:** Technical 9 is still blocked on the same grounds as Loop 5.
Five of the six conditions are untouched since Loop 5; the sixth advanced but its
own blind spot (§3) is on the headline relationship. A 9 would need at least the
harness blind spot closed *and* visible movement on the v1.1 / shim / template /
rotation items — none of which happened in this loop.

---

## 6. App lifetime / crash safety — code gives confidence; live frames agree

- Both B14 frames show the app alive and the agent run to completion
  (mid 03:14:13 `crossed 2 of 6`; done `FIX VERIFIED 03:21`, C1 `GRABBED — FIX
  SELECTED` 87.5%, `RESET` visible, closing frame `FIX VERIFIED — CHECKOUT
  RECOVERING 03:21`). No crash, freeze, or missing-panel signal in either frame.
- The Build 12 fixes are present in code, not just claimed: `lamp_dot_pending.xml`
  is a `<vector>` (its own header documents the Build 10 FATAL it fixed), and
  `forAgainstSegments` omits zero sides (`WarColors.kt:62–67`), used by both the
  panel and the room mirror (`WarRoomRoom.kt` cause mirror).
- The driver guards (§4) and the frozen-file discipline (Scorer, RoomState,
  TimeAxis, TriageState, Model, Json, `incident-4815.json` untouched per the note;
  I did not re-diff them) give no reason to doubt the lifetime. The 0-FATALs claim
  itself I take from the parent's report (no logcat access in this brief).
- No live-frame reason to doubt robustness: the only render anomalies are the
  geometry issues in §§1–2, which are placement defects, not stability defects.

---

## 7. AGENTIC-WORKFLOW.md — current as written, one step behind tonight

Checked against the loop records and the note. What is right:

- "Latest: Build 14, md5 `fb3a21a08c7a927af8b693393988c412`, 142/142 tests, built
  29 Nov 2026" — matches the Loop 6 note; I counted 142 `@Test` annotations in
  the tree (pass status per the note, not executed by me).
- "Loop 5 (27–29/40, mean 28)" — matches `loop-5/SYNTHESIS.md`.
- "Five council loops, sixteen fresh judges" — checks out for loops 1–5 main
  judges (3+3+3+3+4 = 16 judge reports in `loop-1/`–`loop-5/`). A sponsor
  counting *all* `judge-*.md` files would find more (8 in `loop-5-agentic/`, 3 in
  `loop-6/` so far) — the doc underclaims rather than overclaims, which is the
  safe direction, but the count's scope ("main scoring loops") should be named.
- The lane framing (dev workflow, not in-app agent; prompt-logs route) is unchanged
  and still accurate.

What is now stale:

- **"Live verification PENDING (parent verifies rest + 03:14 frames; do not claim
  verified live until that lands)" is out of date as of tonight.** The parent has
  verified live — the `b14-mid.png` / `b14-done.png` frames I judged are that
  verification (~23:00). The doc correctly refused to claim it before it landed;
  it now understates the state and must be updated to record the verification
  (frames, time, outcome) before submission.
- **"Five council loops" will be wrong the moment Loop 6 lands** — six loops,
  twenty main-loop judges. The doc needs a Loop 6 line when the re-score is
  complete.
- The commit hashes (`6d68c65b`, `19882f75`) and the "follow-up GitHub push …
  pending the Loop 6 re-score" claim are **not verifiable from this tree**
  (the spike-build directory is not a git repo here); I neither confirm nor
  dispute them.

Verdict: it would survive a sponsor spot-check on the facts it states (all
traceable to `council-loops/`), unlike Loop 5's five-builds-out-of-date version —
but the PENDING line must be updated now that verification has landed, or the doc
is again behind reality at submission time.

---

## 8. Why 8, not 7 or 9

Loop 5's 8 was "strong substance, broken render". Loop 6 fixes five of the six
Loop 5 live render defects in the frame (FAULT on the face, ticks in-frame, pill
clear of the rule, all six nodes readable, cursor live) plus the harness gap —
real, verified progress. It does not earn 9 because: the flagship playhead still
has two screen "nows" 40–77 px apart with the handle below the ribbon face and
clipped at rest (§2); the grey disc still sits on the band (§1); and none of the
six 9-conditions fully closed (§5). It does not drop to 7 because the render fixes
are live-verified (not just claimed), the harness is genuinely stronger, the cursor
is confirmed live, and I verified the test count (142) and both crash fixes in
code — the evidentiary basis Loop 5's 7 rested on is stronger now.

**What 9 needs (small, specific):** (1) handle and rule agreeing on screen at
both scrub positions — project the handle through the ribbon's depth or
compensate its x, and assert handle-x ≈ rule-x in the harness; (2) handle on the
ribbon face / rest position inside the 40 px frame margin; (3) the grey disc
identified and removed, or proven to be an emulator artefact with evidence a
viewer can be shown; (4) visible movement on the 9-conditions (v1.1 migration,
shim deletion, rotation test at minimum). Until (1)–(3) show in one live frame,
Technical stays at 8.

## Evidence index

- Frames: `~/workspace/pico-mac/b14-mid.png`, `b14-done.png`, `b13-mid.png`,
  `b13-done.png`, `b8-panel.png`, `b12-agent.png` (all 2160×2158).
- Note: `council-loops/loop-5/LOOP-6-IMPLEMENTATION-NOTE.md`.
- Loop 5 synthesis: `council-loops/loop-5/SYNTHESIS.md`.
- Code: `spike-build/war-room/app/src/main/java/com/pico/warroom/ui/WarRoomRoom.kt`
  (handle `:205–233,253–256,289–290`; constants `:717–720`),
  `RoomUiState.kt` (handle getters `:990–1012`; `RIBBON_Z_FRONT :1215`),
  `ui/WarRoomPanel.kt` (driver `:340–418`; `smoothScrubTo :439–460`; auto-start
  `:473–481`; `tapBounds :1215–1217`), `app/src/test/java/com/pico/warroom/TimelineTest.kt`
  (harness `:385–404,442–563`; projection tests `:564–631`),
  `Model.kt:111,149,155`, `IncidentGenerator.kt:38–47`,
  `incident-4815.json:2`, `WarColors.kt:62–67`.
- Evidence doc: `AGENTIC-WORKFLOW.md` (`~/workspace/hackathon-ideation/pico-space-program/AGENTIC-WORKFLOW.md`).
