# Loop 22 — POLISH & PRESENTATION judge (Build 28)

**Date:** 8 Dec 2026. **Build judged:** 28 (Loop 21 round).
**Score: 9.0 / 10** — every Loop 20 Polish debit is closed or substantially
closed in pixels at 1x; what remains is minor nits, not unfinished work.

**Method:** fresh judge; Loop 20's 8.5 not carried. Loop 21 implementation
note read in full; Loop 20 SYNTHESIS read for the fix list only. All four
frames viewed at 1x (`b28-mid.png`, `b28-done.png`, `b28v-mid.png`,
`b28v-done.png` — the `v` pair is content-identical, live-room glass
variance only), plus clip samples `f_001 / f_010 / f_020 / f_030 / f_040`.
Two crops were used only to verify specific claims (evidence line,
thumb/rim, trace void); the score is on the 1x read.

## What I verified in the frames at 1x

- **Evidence line now reads at 1x (b28-mid, b28v-mid).** "L055 03:13:58
  deploy v2.14.3: config drift" is decipherable without zooming, with the
  strikethrough clearly marking it as pulled. It is still the faintest text
  on the hero card — visibly lighter than the "✓ 10 · ✕ 0" above it — but
  the Loop 20 "near-illegible" verdict no longer holds. I take the note's
  numbers at face value (mean 2.47:1, cores 5.78:1): the 1x read sides with
  the cores, not the mean. The strikethrough crosses mid-glyph and slightly
  interferes, but the words survive it.
- **Thumb is attached, not detached (b28-done, b28v-done).** The white disc
  sits on the bar's end cap at the far right; the white line enters its
  left edge and the disc's centre is on the cap. It no longer reads as a
  floating disc past the rail (Loop 20's B27 nit, centre x2060). The
  "03:21:30" tick paper sits below-left with a hairline gap — no collision
  at 1x, and the paper itself is crisp.
- **Thumb rim: measurable, not readable at 1x.** In the 4x crop of the done
  frame the rim is a distinct ~2px grey outline around the white disc,
  visible above and below the line, and the disc's top-left arc resolves
  against the bar. But in the full frame at 1x I could not discern the rim
  — the disc reads as a plain white circle against the white line. Pixel
  proof is not 1x proof; this fix earns no visual credit at the judging
  standard, though it is no longer a defect either.
- **"3 causes" gradient reads rich at 1x (both frames).** Crimson "3" into
  burnt-orange "causes", both ends bold and legible against the card. The
  note's 6.50/6.21 matches what the eye sees: no weak orange end anymore.
- **Filter-row checkmarks read (b28-done).** Green ticks in the pay-gw /
  checkout / inventory pills are small but visible at 1x; the pills
  themselves are clean and the row spans the telemetry card.
- **Lit pins mid, none done (b28-mid vs b28-done).** In mid, two stacked
  coral discs hang below the timeline near inventory — clearly lit against
  the frosted pins. In done, all six pins are frosted, 0 coral. The state
  change reads exactly as specified, and all six pins are visible at rest
  in both frames.
- **Trace-card void: 62px remains (b28-done).** Last row ("8. 03:21:30
  CONCLUDED") ends ~y1501, card bottom ~y1563 — a band of blank white
  about 1.3 row-pitches deep below row 8, confirmed in the 2x crop. Down
  from 98px and no longer a slab, but still visible dead space inside an
  otherwise finished card. All 8 rows are crisp, evenly pitched, clocks
  non-decreasing, no clipping.
- **Timeline line centred in a flat wash (all frames).** The wash is a
  uniform flat red-pink band; the white line runs centred through it. The
  wash's square ends are visible — hard vertical cut-offs at both ends of
  the band — slightly unfinished, reads as a deliberate flat band with
  abrupt ends.
- **Sofa disc still straddles the bar's left end (all frames).** The grey
  cushion overlaps the timeline's left portion and the white line reads
  over it. Continuous and legible, but the left end of the rail is
  visually muddied by the furniture behind it.
- **Clip (f_001–f_040) reads cleanly.** No garble, tearing, flicker, or
  doubling across the samples. The thumb glides from the axis end back to
  the incident and forward to done; the CONFIRMING chip tracks it; text
  stays stable throughout. Locked-off camera throughout (no parallax) —
  competent presentation, not cinematic movement. f_020 catches the
  mid-run "Release Grab" state cleanly; f_030/f_040 hold the done state
  steady with the Fix Verified badge legible.
- **Everything else is finished at 1x.** Headline, "FIX SELECTED / #1
  Payment gateway timeout", "error rate 61% → 9% in 90s", 87.5% ring,
  revision pill, Fix Verified badge (solid emerald, 03:21 crisp), tally
  64/119/9/8 with the 19-bar histogram, Live/Fault pills, Reset / New
  Incident — all legible, no garble, no overhang, no clipping. The hero
  void (~241px, matches Olly's reference) is out of scope and not debited.

## What moved vs Loop 20's stated basis (Polish 8.5)

| Loop 20 debit | Build 28 state |
|---|---|
| Evidence line 2.24:1 mean, near-illegible at 1x | Reads clearly at 1x; cores 5.78:1, mean 2.47:1 — visually closed, numerically short of 3:1 |
| Thumb detached disc past bar end (centre x2060) | Clamped on the end cap (centre x2024), 10px clear of the tick paper — closed |
| "3 causes" orange end 4.23:1, checkmark 2.94:1 | 6.50/6.21 and 3.83 — both clear with margin — closed |
| Trace-card void ~98–170px | 62px — cut by over a third, not eliminated — partial |
| Thumb rim sub-pixel | ~2px, measurable in crop, not discernible at 1x — partial at best |
| No clip (motion unjudgeable) | 39.5s glide clip exists, clean locked-off glide — motion confirmed clean |

## What still holds the score back (9.0, not higher)

1. **62px trace void** — the largest remaining in-window dead space; the
   card still ends well below its content.
2. **Evidence-line mean 2.47:1** — the 1x read is fine, but the number
   says the fix (alpha removal) is exhausted; the line is still the
   faintest glyph on the card and any stricter reading would flag it.
3. **Rim not readable at 1x** — a fix that exists in pixels but not in the
   judge's eye at the stated standard.
4. **Wash square ends + faint floor mirrors (item 10, not attempted)** —
   hard band ends, and the #1/#2/#3 floor chips plus tally strip remain
   low-contrast and barely readable at 1x.
5. **Sofa straddle at the bar's left end** — the line stays legible, but
   the rail's left end reads muddied.
6. **Locked-off clip** — no motion defect, but also no parallax or camera
   move to lift presentation beyond competent (SDK-impossible, so this is
   a ceiling, not a demerit).

## Could a Loop 23 build plausibly raise Polish?

Yes — to ~9.5, but only via the specific remaining items; there is no
other low-hanging Polish work left:

1. **Kill the 62px trace void** — shrink the card to the content or add a
   footer element (e.g. a "8 steps · 03:12–03:21" footer line) so the card
   ends at its content. This is the single biggest remaining gain.
2. **Get the evidence line to a 3:1 mean by weight/ink, not alpha** — the
   note itself records alpha is exhausted (thin-stroke edge dilution); a
   heavier weight or darker ink is the only route. Until then the weakest
   glyph stays a known-quantified shortfall.
3. **Item 10 (wash ends + floor mirrors)** — a short ramp on the wash ends
   and raised-contrast mirror chips, or drop the tally strip that
   duplicates the telemetry card.
4. **Make the rim read at 1x** — a darker/stronger outline, not a wider
   one; the current 4dp @45% measures but does not register at 1x.

Anything beyond those four is rework, not polish: the rest of the build
reads finished. The re-roll guard (unproven live) is Technical, not
Polish, and is not debited here.

## Verdict

**Polish & Presentation: 9.0/10.** Build 28 is a finished-looking,
legible-at-1x presentation. The Loop 20 debits that mattered most — the
evidence line and the detached thumb — are fixed in the frames, and the
gradient/checkmark numbers now clear their bars with margin. It stops at
9.0 because the trace card still carries 62px of visible dead space, the
evidence line's mean contrast is still definition-dependent and under 3:1,
and the thumb rim does not register at 1x.
