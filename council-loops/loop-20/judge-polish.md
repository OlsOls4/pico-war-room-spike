# Loop 20 — Judge: POLISH — Build 27 (re-score)

**Score: 8.5 / 10** (Loop 16 / Build 24: 7.5; baseline Loop 13 Polish: 9.0)

**Verdict:** The contrast collapse that sank Build 24 is gone — the dark-ink-on-light-glass regime is real in these frames, the timeline is now exactly centred and honestly flat, and Olly's two explicit complaints from Build 26 are both fixed in pixels. What keeps this below the 9.0 stopping condition is not the timeline at all: it is the mid-state evidence line, still the weakest glyph in the product at a 2.24:1 effective mean, and the dead space Loop 16 flagged, still untouched. One new finish nit appears in the done frame: the thumb overhangs the bar's right end and reads as a detached disc.

## Materials verified

- Frames `b27-mid.png`, `b27-done.png` (coordinator's) and `b27v-mid.png`, `b27v-done.png` (parent's verification frames), all 2160×2158. The two pairs are content-identical; only translucent-glass rendering variance between them. All four viewed at 1×.
- **No clip exists for Build 27** (frames + implementation note only). Nothing below is claimed from motion; the Loop 16 clip observations are not carried forward.
- Loop 19 implementation note read in full; the revised spec (Loop 17) and the reference image re-read. Pixel checks below were re-measured by me (python3 + PIL) where stated; Build 25 contrast values are taken from the task brief, spot-checked against the frames, not re-measured end to end.

## 1× legibility (the binding standard — read at native scale, no zoom)

| Element | Reads at 1×? | Measured contrast |
|---|---|---|
| Panel headline "200 lines → 3 causes" (30sp) | Yes — crisp dark ink | 16.48:1 (Build 25 measure; my spot check finds dark-ink cores (27,27,29) on a (243) slab) |
| Subtitle "INC-4815 · seed 4815 · 03:14–03:16 UTC" | Yes | 5.73:1 (Build 25); my spot check: darkest px (27,27,29) vs slab (243,242,244) ≈ 15.4:1 on stroke cores |
| Hero title "#1 Payment gateway timeout" | Yes — crisp | dark ink on near-white card |
| "87.5%" / "Confidence" in ring | Yes / yes | dark ink; ring arc saturated coral→amber |
| All 8 trace rows (done) / 3 rows (mid) | Yes — every word readable | 12.54–15.08:1 (Build 25); my spot check: card bg (248,248,248), darkest text px (27,27,29) ≈ 14:1 |
| Telemetry ○64 ●119 ●9 ●8, clock, "crossed 2/3 of 6" | Yes | dark ink on white card |
| Buttons: Reset, New Incident, Grab, Reject, Pause, Stop | Yes — crispest text in the build | New Incident white on solid charcoal; Grab white on coral |
| • LIVE pill | Yes | 4.69:1 (Build 25) |
| ✓ Fix Verified · 03:21 badge | Yes | 4.83:1 (Build 25) — below the spec's >5.1:1 claim by 0.27, clears 4.5:1 |
| Filter-row pills (6, spec order) | Yes, all six, full-width span | white pills, dark ink; checkmark 2.94:1 (0.06 below the 3:1 graphic floor) |
| Rail icons (home, search, waveform, bell, settings) | Yes — no longer ghosts | dark charcoal on white capsule (Loop 16's faint-white-on-white rail is fixed by the dark-ink regime) |
| Mid-state evidence line "L055 03:13:58 deploy v2.14.3: config drift —" | **Barely — the weakest glyph in either frame** | effective mean 2.24:1, stroke cores 5.53:1 (Loop 18/19 honest gap, unchanged). Faint grey + strikethrough at 13sp. My pixel hunt over the hero card's lower box found no glyph pixel darker than mid-grey outside the tally/ring — consistent with the 2.24:1 mean. |
| Floor verdict mirrors ("#1 Payment gateway timeout 87.5%", "#2 Database connection pool exhausted 11.5%", "#3 Bad deploy v2.14.3 1.0%", "FIX VERIFIED — CHECKOUT RECOVERING 03:21") | Partially — the green FIX VERIFIED strip reads; the #1/#2/#3 chips are small grey-on-dark and faint at 1× | not measured; visually the dimmest text on the floor plane. The tiny centre tally strip below the bar ("○64 ●119 ●9 ●8") is barely readable at 1×. |
| Timeline tick labels "03:12" / "03:21:30" | Yes | dark text on light pills, sitting close to the bar's curved ends but unclipped |

The Loop 16 verdict — "every white-on-slab text element measures 1.1–1.35:1" — no longer describes this build. White text now appears only on solid fills (New Incident, Grab, LIVE, Fix Verified, Fault), exactly as the revised spec §2 requires, and every one of those clears 4.5:1 except the gradient headline (see below).

## The five Loop 20 questions

### (1) Is the trace still fully legible at 1× after the flattening?
Yes. The flattening touched only the timeline assembly; the trace card is unchanged, and all 8 rows in the done frame and all 3 rows in the mid frame read cleanly at 1×, including the long row 2 ("PULLED — L055 was C3's evidence, not C1's. C3 reduced to 1.0%.") and row 7 ("VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21."). No regression.

### (2) Does the mid-state evidence line read at 1× now, or is the mean still the weakest glyph?
Still the weakest glyph, unchanged. It is a faint grey struck-through line on a near-white card; at 1× I can make out the words only with effort, and the strikethrough cuts through the middle of already-thin glyphs. The Loop 19 note is explicit that this was out of scope and the 2.24:1 mean stands. Partial mitigation, honestly noted: the line is *rejected* evidence, so faintness is semantically defensible — a pulled line should look pulled. But the words themselves ("deploy v2.14.3: config drift") are the product's record of a wrong turn, and as rendered they are near-illegible. A rejected line can be struck through and still dark; faintness is not what makes it read as rejected, the strikethrough is.

### (3) Does the flattened timeline read as clean finish or as a crude band?
Clean finish, with one heaviness caveat. Verified in pixels (done frame, my own measurement): bar y1632–1711, centre 1671.5; line bright core rows 1669–1673, centre 1671.0 — **0.5 px off centre**, exactly as the note claims. Wash R−G at x=1500 is ~44–45 uniform across the band with hard top/bottom edges at 1645/1697; the dark underlay rows above the line are gone (bar grey [127–130] straight through). Visually the bar reads as one flat grey pill, the wash as a painted dusty-red band, the line as a clean white line through its middle, the thumb as a flat white disc. The fake-3D ridge Olly called out is gone. The caveat: the band is now 51 px tall inside an 80 px bar (13 px grey above, 15 px below), so it fills most of the bar and reads heavier than B26's feathered 38 px wash, and the hard square ends at the fault-span boundaries (03:14 / 03:20) sit against the bar's rounded ends without any transition. It reads as deliberate, not crude — but the band is the loudest flat shape on the floor plane, and the square ends are the one place the flatness looks unfinished rather than designed.

### (4) Is the line's [207]-not-[255] rendering visible as a defect at 1×?
No. The line renders [207] against bar grey [127] — roughly 2.9:1 — and reads as a clean white line in both frames. Whatever causes the [207] (tonemapping or MSAA blending, per the note) is not visible as a defect at normal size. No action needed; do not chase the [255].

### (5) Does anything clip, cut, or sit half-off the panel at 1×?
One real item, in the done frame: **the thumb overhangs the bar's right end.** Measured: the bar's grey row ends at x≈2033; the done thumb's bright core spans x2038–2082, centre (2060, 1677.5), ~45 px diameter. The thumb sits almost entirely *beyond* the bar's right end — a white disc floating off the rail against the dark wood floor, with only its left edge touching the bar. At 1× it reads as a detached disc, not a thumb on a rail. (At the end of the scrub the thumb belongs at the end of the track, but the bar should extend under it or the thumb should clamp inside the bar's end cap.) Everything else sits cleanly: the six pins hang from the line and straddle the bar's bottom edge by design (centres ~1701, bar ends 1711 — reads fine, the tied pair below inventory overlaps slightly but reads as a pair); tick labels sit close to the bar's curved ends but are unclipped; the CONFIRMING chip tethers to the mid-state thumb without overlap; no panel text clips or runs off any card edge in either frame.

## What changed since Build 24 / Loop 13

- **Contrast regime fixed (the Loop 16 −1.5):** headline 1.35:1 → 16.48:1; trace 2.28:1 → 12.54–15.08:1; subtitle 1.20:1 → 5.73:1; Fix Verified badge 1.96:1 → 4.83:1; LIVE pill 3.52:1 → 4.69:1; rail icons from ghosts to legible dark charcoal. This is the single biggest polish gain since Loop 16 and it holds in both frames.
- **Timeline centred (Olly's Build 26 complaint, fixed):** line was +16 px below the bar centre in B26; now −0.5 px. The big empty grey cap above the strip is gone (13 px above / 15 px below the wash — balanced).
- **Timeline flattened (Olly's Build 26 complaint, fixed):** underlay deleted, wash a uniform flat band, thumb/tick/chip shadows removed. The "trying to be 3D and failing" read is gone.
- **Filter row now full-width:** the six pills span the bar (pay-gw → shipping across ~x150–2050), not the 653 px centre-cluster Loop 16 measured. Spec order exact.
- **Thumb bigger:** 45 px in done vs 33–35 px in B24; reads as a handle in mid (disc + ring + tethered CONFIRMING chip). Still short of the spec's "~3.9% of frame height" phrasing (45 px is ~2.1% of the 2158 px frame), but the spec's own "~45 px" figure is met.
- **Unchanged, still debited:** the ~192 px dead slab band below the cards and the ~190 px empty hero-card interior (title ends ~y960, ring top ~y1150); the mid-state evidence line (2.24:1 mean); the "3 causes" gradient at 4.60/4.23:1, below the spec's >4.8:1 claim (clears the 3:1 large-bold floor); the filter-row checkmark at 2.94:1, 0.06 below the 3:1 graphic floor.
- **Out of scope, not penalised:** the hero void (~241 px) matches the reference image; the sofa disc is a per-session room feature — this boot it straddles the line's y (bottom ~1682 vs line 1671.5), but the opaque line still reads white over it and the wash passes in front of it. The demo still needs a clear-disc boot; that is a boot choice, not a build defect.

## Scoring breakdown (from 10)

- −0.5 mid-state evidence line: 2.24:1 effective mean, near-illegible at 1×, the weakest glyph in the product — unchanged since Loop 16
- −0.4 dead space: ~192 px empty slab band below the cards + ~190 px empty hero-card interior, unchanged since Loop 16
- −0.2 done-state thumb overhanging the bar's right end (centre 26 px past the bar end; reads as a detached disc)
- −0.15 "3 causes" gradient 4.60/4.23:1 vs the spec's >4.8:1 claim, and filter checkmark 2.94:1 vs the 3:1 floor
- −0.15 floor verdict mirrors faint at 1× (#1/#2/#3 chips, centre tally strip) and the 51 px wash band reading heavy with hard square ends

**8.5 / 10.** A full point above Build 24: the contrast regime, the centred line, the flat timeline, the full-width filter row and the legible rail are all real, visible gains, and Olly's two explicit Build 26 complaints are fixed in pixels. Below the 9.0 stopping condition because the two most visible remaining defects — the evidence line and the dead space — are in the hero frames a judge stares at, and neither was in Loop 19's scope.

## What would move it toward 9.5

1. **Fix the evidence line without breaking its "rejected" semantics (+0.5).** Keep the strikethrough — that is what says "pulled" — but render the glyphs in dark ink (≥4.5:1 on the card) instead of faint grey, or put the line on a light chip. The cheapest single-point gain in the build; it is the only near-illegible glyph left.
2. **Fill or cut the dead space (+0.4).** Shrink the window toward ~720dp tall, or redistribute the 192 px band into the spec's 24–28 px card padding (the build uses 16dp — the room is there). Either kills the empty-slab look and the hero-card void in one move.
3. **Clamp the thumb inside the bar end (+0.2).** Extend the bar ~25 px right, or clamp the done-state thumb centre to the bar's end cap minus half the thumb diameter, so the disc never floats off the rail against the wood.
4. **Clear the two spec-miss numbers (+0.15).** Deepen the "3 causes" gradient so both ends clear 4.8:1 (the orange end is the weak one at 4.23:1); darken the filter-row checkmark green a touch to clear 3:1.
5. **Floor mirrors and wash ends (+0.15).** Raise the #1/#2/#3 mirror chips and the centre tally strip to a readable contrast on the dark wood (or accept them as ambience and drop the tally strip, which duplicates the telemetry card); soften the wash's square ends with a short ramp, or trim the band to ~44 px so it sits lighter inside the 80 px bar.
