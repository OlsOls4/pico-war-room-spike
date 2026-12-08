# Loop 21 (Build 28) — STATUS: DONE, verified live 8 Dec ~19:18

**Date:** 8 Dec 2026. **Trigger:** Olly "Continue to completion" (8 Dec).
**Loop 20 re-score (Build 27): 35.0/40** — Innovation 9.0, Spatial 8.5, Technical 9.0,
Polish 8.5. Stopping condition (9-everywhere) NOT met. Full fix list in
`council-loops/loop-20/SYNTHESIS.md` (read in full) + judge reports in the same dir.
No re-score runs on this build.

**Resume 8 Dec ~19:09:** Mac woke on the watch's first probe. Resume coordinator
ran the full path: V-depth + re-roll experiments on the hook APK (md5
`c250bb485431027278a85a190d491372`), hooks removed (grep 0), clean rebuild +
retest **210/210**, live verification pid 9266, 0 FATALs, foreground glide clip
`b28-glide.mp4` (39.51 s). Clean APK md5 `dd28481abd47d80cf9a5d0a52306e4f5`,
13,584,079 bytes → `council-loops/loop-21/war-room-build28-clean-debug.apk`.
Full record: `council-loops/loop-21/LOOP-21-IMPLEMENTATION-NOTE.md`.
AGENTIC-WORKFLOW.md updated to twenty-one loops (judge count stays 55).

## Fix list for the resume (items 1–9 mandatory; 10 optional)

1. **Evidence line to dark ink, strikethrough kept** — Loop 19 note's next step is
   alpha 1.0 (`WarRoomPanel.kt:520`, currently 0.85). Target: effective mean clears
   3:1, cores over 4.5:1. Measure on the live mid frame.
2. **Kill the trace-card interior void (~170 px)** — row 8 ends ~1390, card bottom
   ~1560. Reflow the 8 rows to fill the card (larger pitch / a footer element) or
   shrink the card to the content. Last in-window dead space. (Hero void ~241 px
   is OUT of scope — matches the reference; do not touch.)
3. **Clamp the thumb inside the bar end** — done frame shows thumb centre x2060 vs
   bar end ~2033. Extend the bar ~25 px right, or clamp the done-state thumb
   centre to the bar's end cap minus half the thumb diameter.
4. **Record a clip AND run the V-depth experiment** — one piece of work serving
   three criteria. Record the glide clip in the FOREGROUND during live
   verification (a background screenrecord corrupts the clip — proven Build 18).
   Camera movement: the rendering-constraints doc (`loop-16/RENDERING-CONSTRAINTS.md`)
   says the camera is fixed frontal on this emulator — determine whether any
   camera move is actually possible in PICO SDK 6.2.8 Stage, attempt it only if
   real, record the outcome honestly either way. V-depth isolation, Loop 14
   method: the done-frame mirror at z −2.2 vs the doubling at z −3.0.
5. **Close the re-roll item properly** — live re-roll on a different seed with a
   frame proving the re-rolled wash is flat; try/catch guard plus fallback around
   the write/load; direct test of `washGradientBitmap()` (pure-function extraction
   so plain JUnit can test it, or Robolectric for that one test class).
6. **RAIL_Y duplicate-const sync test** — one assertion pinning the `RoomUiState.kt`
   and `WarRoomRoom.kt:1420` constants equal.
7. **Clear the two spec-miss numbers** — deepen the "3 causes" gradient so BOTH ends
   clear 4.8:1 (orange end is weak at 4.23:1; crimson end 4.60:1); darken the
   filter-row checkmark green a touch to clear 3:1 (now 2.94:1).
8. **Give the thumb a visible rim** — measurable (≥2 px) darker ring or edge
   highlight readable above and below the line at 1×.
9. **Active pins / visible live re-weighting** (Innovation's route to 9.5) — build
   ONE, whichever the code supports cleanly: pins light when the trace reaches
   their timestamp (and dim when the agent revises a cause down); OR the split
   numbers visibly shift as the trace revises. Prove it in the clip/frames.
10. **(Optional)** Floor mirrors and wash ends — raise the #1/#2/#3 mirror chips
    and centre tally strip to readable contrast, or drop the tally strip (it
    duplicates the telemetry card); soften the wash's square ends with a short
    ramp, or trim the band to ~44 px. Only if budget allows after 1–9.

## Keep / do not touch

KEEP all functional work: V-depth fix (z −2.2, hide-on-verify), clock coherence,
Fault chip (model API), real content (8 steps, 03:21, tally 64/119/9/8, fix line
"error rate 61% → 9% in 90s" verbatim, pre-agent 82.9/10.9/6.2 → post-agent
87.5/11.5/1.0), Loop 18 pin zone, filter-row span, Loop 19 line centring
(RAIL_Y 0.745) and flat wash. FROZEN files: Scorer.kt, TimeAxis.kt,
TriageState.kt, Model.kt, Json.kt, incident-4815.json, AgentInvestigator.kt.
Root top padding 84dp. Follow `literal_visual_spec_implementation` skill.

## Deliverables (when the Mac wakes)

- Clean APK → `council-loops/loop-21/war-room-build28-clean-debug.apk`
- Note → `council-loops/loop-21/LOOP-21-IMPLEMENTATION-NOTE.md`
- Glide clip → `~/workspace/pico-mac/b28-glide.mp4` (foreground recording)
- `AGENTIC-WORKFLOW.md` → twenty-one loops (judge count stays 55 — NO re-score)
- Tests must pass (Build 27 baseline: 201/201) and run on the Mac.
- Verify live on the Mac; record the verification boot's geometry.
- NO re-score; NO parent verification screenshots (those are the parent's).
