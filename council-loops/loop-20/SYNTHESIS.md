# Loop 20 — SYNTHESIS (Build 27 re-score)

**Date:** 8 Dec 2026. **Build judged:** 27 (Loop 19 timeline centre + flatten round).
**Materials:** `b27-mid.png` / `b27-done.png` (coordinator's) + `b27v-mid.png` /
`b27v-done.png` (parent's verification frames; content-identical, not
byte-identical — normal translucent-glass rendering variance), read at 1×.
Loop 19 implementation note read in full. **No clip exists for Build 27** —
frames + note only; no motion, cadence, sweep or parallax claim is made from
a clip, and none is invented. All four judges landed.

## Scores

| Criterion | Loop 13 baseline | Loop 16 (Build 24) | **Loop 20 (Build 27)** |
|---|---|---|---|
| Innovation | 9.5 | 8.5 | **9.0** |
| Spatial | 8.5 | 8.0 | **8.5** |
| Technical | 9.0 | — (no report) | **9.0** |
| Polish | 9.0 | 7.5 | **8.5** |
| **Total** | **36.0/40** | — | **35.0/40** |

**Composition total: 35.0/40. Judge-carried total: 35.0/40** (all four judges
landed, so the two totals are identical). Down 1.0 from Loop 13 (Innovation
−0.5, Polish −0.5; Spatial and Technical held).

## Stopping condition (9/10 everywhere): NOT MET

- Innovation **9.0 — MET.**
- Technical **9.0 — MET.**
- Spatial **8.5 — NOT MET.**
- Polish **8.5 — NOT MET.**

## What each score means

**Innovation 9.0 (was 9.5).** Build 27 closes all three Loop 16 losses: the
differentiator ("Deterministic · no LLM · no cloud") is visible under the
Agent header in both states; six frosted pins hang from the timeline in
addition to the filter row; the thumb is a real 45 px handle that travels
the bar. The Loop 19 flattening is roughly neutral for the concept — the
axis keeps its spatial identity through floor placement and scale, losing
only a little "objectness". But Build 27 adds zero new invention: Builds
25–27 are faithful craft in borrowed visionOS language, and the wavefront
sweep that 9.5 requires cannot be verified — no clip exists, and the stills
only suggest the wash lengthens. 9.5 needs a War-Room-owned beat shown in
motion (the sweep, active pins, or a visible live re-weighting).

**Spatial 8.5 (held — the Loop 13 ceiling).** Four of Loop 16's six blockers
are now fixed in pixels: the rail is genuinely detached (14–36 px of open
room around it — all three assemblies now float, 3-of-3), the ring is pinned
(0 px mid→done drift), the thumb is 45×45 px, and the filter row is
ribbon-wide (1900 px span, 14 px glyphs, readable at 1×). The Loop 19
timeline work lands: the line is centred to 0.0 px by the judge's own
measure and the flattened wash reads as intentional flat design, not
failed 3D. What holds it at 8.5 is architectural: the trace-card interior
void (~170 px) persists, the thumb's rim is still sub-pixel, no clip means
no parallax can be evidenced, and there is still no true backdrop blur (SDK
limit). The frontal-cone architecture is now fully realised; 9.0+ requires a
genuine spatial move beyond it, first among them camera movement.

**Technical 9.0 (held).** Loop 19's centring fix is principled, not a hack:
the note re-measured the bar/line properly, explained the +16 px offset as
~4 px of constants plus perspective, moved the single RAIL_Y constant
(+0.025 m) with the wash following, and the prediction landed exactly
(−16.0 px, line within 0.5 px of bar centre, thumb/pins/ticks all tracking).
The flattening is verifiably flat on both wash paths — the regenerated asset
matches the bitmap function exactly and live pixels read ~44–45 uniform —
with the underlay deleted cleanly (grep-verified, no dangling references)
and 201/201 tests pinning the change and the Loop 18 items. It does not
reach 9.5: the Loop 12/13 9.5 rule requires any two 9.5 items with the
garble/V-depth gate first, and V-depth was not run; the re-roll path is only
partly closed (flat by equivalence, still unguarded, `washGradientBitmap()`
has no direct unit test); `smoothScrubTo` is still linear.

**Polish 8.5 (was 9.0; Loop 16 was 7.5).** The contrast collapse that sank
Build 24 is gone — headline 16.48:1, trace rows 12.5–15:1, subtitle 5.73:1,
badge 4.83:1 — and both of Olly's Build 26 complaints are fixed in pixels
(line centred to 0.5 px, timeline honestly flat). What keeps it below 9.0 is
not the timeline: the mid-state evidence line is still the weakest glyph at
a 2.24:1 effective mean (near-illegible at 1×), and dead space persists.
One new finish nit: in the done frame the thumb sits almost entirely beyond
the bar's right end (centre x2060 vs bar end ~2033) and reads as a detached
disc.

## Coordinator's corrections and inter-judge discrepancies

1. **Technical judge's "carried total 35.5/40" is superseded.** It carried
   Innovation 9.0 + Spatial 8.5 + Polish 9.0 at Loop 12/13 values because the
   other three Loop 20 scores were not yet known. With the actual Loop 20
   scores the judge-carried total is **35.0/40**, identical to the
   composition total. No judge's score changes; only the carry arithmetic.
2. **Polish judge's dead-space debit partly rests on a stale measurement.**
   Its −0.4 cites the Loop 16 "~192 px empty slab band below the cards".
   The Spatial judge re-measured and found the slab-level band **gone**
   (cards run to ~1560–1563, slab bottom 1596, ~33–36 px of padding). The
   real remainder is the trace-card interior void (~170 px, Spatial's
   measure) plus the hero interior void (~183–190 px, both judges agree).
   The Polish score stands as written — the debit direction holds — but
   the slab-band component of it is stale; a re-measure would be needed to
   say whether Polish is 8.5 or slightly higher.
3. **Spatial judge: ring absolute centre (816, 1365) vs the note's (816,
   1350)** — 15 px apart in y, a different centre definition; x matches
   exactly. The claim that matters — **0 px mid→done drift** — reproduces
   exactly (identical coral bbox in both frames). No score impact.
4. **Polish judge's thumb-overhang nit is new** (bar grey ends x≈2033,
   thumb centre x2060). It is not in the Loop 19 note; the Spatial judge
   measured the same thumb position without flagging it. It is a genuine
   observation and is in the fix list below.
5. **Spec-number tension, not a build defect:** the thumb's 45 px is ~2.1%
   of the 2158 px frame, against the spec's "~3.9% of frame height"
   phrasing — but the spec's own "~45 px" figure is met. The percentage
   phrasing is inconsistent with 45 px on this frame; do not chase 3.9%.

## Fix list for the next loop (Loop 21), prioritised

1. **Evidence line to dark ink, strikethrough kept** (Polish +0.5 — the
   cheapest single-point gain in the build; the Loop 19 note's own next
   step is alpha 1.0). Faintness is not what makes a pulled line read as
   rejected; the strikethrough is.
2. **Kill the trace-card void (~170 px)** — reflow the 8 rows to fill the
   card (larger pitch / a footer element) or shrink the card to the
   content. The last in-window dead space; Spatial's #1 remaining item.
3. **Clamp the thumb inside the bar end** (Polish +0.2) — extend the bar
   ~25 px right, or clamp the done-state thumb centre to the bar's end cap
   minus half the thumb diameter, so the disc never floats off the rail.
4. **Record a clip AND run the V-depth experiment** — one piece of work
   serving three criteria: Innovation's wavefront sweep needs motion
   evidence (no B27 clip exists); Spatial's parallax ask needs camera
   movement; Technical's 9.5 gate-1 is V-depth. Do both in the same round.
5. **Close the re-roll item properly** (Technical) — a live re-roll on a
   different seed with a frame proving the re-rolled wash is flat, a
   try/catch guard plus fallback around the write/load, and a direct test
   of `washGradientBitmap()` (pure-function extraction so plain JUnit can
   test it, or Robolectric for that one test class).
6. **RAIL_Y duplicate-const sync test** (Technical) — one assertion pinning
   the `RoomUiState.kt` and `WarRoomRoom.kt:1420` constants equal; Loop 19
   widened the blast radius of a future one-sided edit.
7. **Clear the two spec-miss numbers** (Polish +0.15) — deepen the "3
   causes" gradient so both ends clear 4.8:1 (the orange end is the weak
   one at 4.23:1); darken the filter-row checkmark green a touch to clear
   3:1 (now 2.94:1).
8. **Give the thumb a visible rim** (Spatial) — a measurable (≥2 px) darker
   ring or edge highlight readable above and below the line at 1×.
9. **Active pins / visible live re-weighting** (Innovation's alternative
   routes to 9.5) — pins light when the trace reaches their timestamp (and
   dim when the agent revises a cause down); or the split numbers visibly
   shift as the trace revises.
10. **Floor mirrors and wash ends** (Polish +0.15, optional) — raise the
    #1/#2/#3 mirror chips and centre tally strip to readable contrast, or
    drop the tally strip (it duplicates the telemetry card); soften the
    wash's square ends with a short ramp, or trim the band to ~44 px.

## Realistic Loop 21 outlook

Items 1 + 3 + 7 can plausibly lift Polish to 9.0; items 4–6 can move
Technical toward 9.5 (V-depth + one more full item); item 9 is
Innovation's route to 9.5. **Spatial 9.0 is the hard one:** the judge's
ceiling argument stands — without camera parallax, 8.5 is the
architectural cap, and no same-kind loop clears it. The 9-everywhere
stopping condition is therefore unlikely to be met by another loop of the
same kind; reaching it requires the genuine spatial move (camera movement
in the clip) alongside the cheap in-window fixes.

## Files

- `judge-innovation.md` — Innovation 9.0
- `judge-spatial.md` — Spatial 8.5
- `judge-technical.md` — Technical 9.0
- `judge-polish.md` — Polish 8.5
- `SYNTHESIS.md` (this file)
