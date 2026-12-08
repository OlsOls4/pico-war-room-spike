# Loop 16 — Judge: POLISH — Build 24

**Score: 7.5 / 10** (baseline Loop 13 Polish: 9.0)

**Verdict:** The most spec-faithful, best-composed build yet — the Liquid Glass language finally lands (ring, titles, filter row, rail, thumb all present and right) — but the spec's neutral-glass trade costs more legibility than it buys in looks. Every white-on-slab text element measures 1.1–1.35:1, the trace log regressed from 4.5:1+ (Loop 15) to **2.28:1**, and the Fix Verified badge regressed from 5.4:1 (Loop 14) to **1.96:1**. Everything still reads at 1×, but only because a drop shadow is doing the work the surfaces won't. That is not polish; it is a rescue. Below 9.0 on the contrast regressions alone; dead space and small-thumb/ribbon issues hold it at 7.5.

## Materials verified

- Frames `b24-mid.png` (md5 `4588a5d2…`), `b24-done.png` (md5 `29b877f1…`), 2160×2158 — md5s match the task.
- Clip `b24-glide.mp4` (md5 `2dfcaedf…`, 54.3 s) — frames extracted at n=300 and n=900, both viewed.
- Implementation note and Olly's spec read; every claim below was re-measured in pixels (python3 + PIL), not taken from the note. Where my direct measurement disagrees with the note's two-layer blend model, I report mine — the model is consistently optimistic.

## 1× legibility (the Loop 12 standard — read at native scale, no zoom)

Read every glyph in native-scale crops. What reads, and what doesn't:

| Element | Reads at 1×? | Measured contrast (direct pixels) |
|---|---|---|
| Panel headline "200 lines → 3 causes" (36sp) | Yes — crisp, shadow-carried | white (255) vs slab (222) = **1.35:1** |
| Subtitle "INC-4815 · seed 4815 · 03:14–03:16 UTC" | Barely — faintest text in the UI | brightest px (242) vs slab (223) = **1.20:1** |
| Eyebrow "FIX VERIFIED 03:21" above cards | Barely — guessable only | brightest px (234) vs slab (222) = **1.12:1** |
| Hero title "#1 Payment gateway timeout" (2 lines) | Yes — crisp, shadow-carried | white (255) vs card (199) = **1.71:1**; shadow halo (133) vs card (199) ≈ 2.2:1 |
| "87.5%" / "Confidence" in ring | Yes / faint but readable | 87.5% = **2.08:1**; Confidence (210) vs (180) = **1.36:1** |
| All 8 trace rows (13sp, 1.55 lh) | Yes — every word readable | text (250) vs card bg (168) = **2.28:1** |
| Telemetry ○64 ●119 ●9 ●8, clock 03:21:30, "crossed 3 of 6" | Yes | clock white vs card ≈ 2.3:1 (same surface) |
| Buttons: Reset, New Incident, Grab, Reject, Pause, Stop | Yes — crispest text in the build | New Incident: charcoal on white @90% (passes easily); Grab: white on coral, readable |
| • LIVE pill | Yes | text (254) vs pill (172,124,121) = **3.52:1** — the only badge that clears 3:1 |
| ✓ Fix Verified · 03:21 badge | Yes, but low | text (255) vs badge green (156,195,160) = **1.96:1** |
| Filter-row pills (6, spec order) | Yes | white on dark pill over wood — reads; exact bg varies by backdrop |
| Mid-state evidence line "L055 03:13:58 deploy v2.14.3: config drift —" | **No — near-illegible** (faint grey + strikethrough, 13sp) | not measurable as text; visually the weakest glyph in either frame |
| Rail inactive icons (search, waveform, bell, settings) | Ghosts — faint outlines only | white @85% on WHITE @33% slab over a light wall |

The headline, hero title and trace rows pass the 1× test *despite* their contrast, not because of it: 36sp/34sp size plus the `GlassTextShadow` halo carries them. The subtitle, eyebrow and evidence line sit at the legibility floor and would fail on any brighter backdrop. The Loop 12 standard ("every timeline glyph must read at normal size without zooming") is met for the timeline itself (filter pills, clock pills, chips all read) but not for the header's small text.

## Contrast — measured, not modelled

Direct pixel measurements (WCAG ratio, text colour vs immediate rendered background):

- **Trace card: 2.28:1.** The note's model says ~2.8:1 over wall; the rendered card bg is (168,168,167) and the text renders (250,250,250). Either way it fails 4.5:1 and fails 3:1. The Loop 15 card cleared 4.5:1. This is a straight regression on the build's most-read surface — the 8-row investigation log is the product's evidence.
- **Fix Verified badge: 1.96:1.** Note's model says 2.27:1 over wall; measured badge bg (156,195,160). Loop 14's solid green read 5.4:1. The spec's translucent emerald costs 3.4 points of contrast on a status badge whose entire job is to be believed at a glance.
- **Slab headline: 1.35:1; subtitle: 1.20:1; eyebrow: 1.12:1.** Note's model says 2.17:1 over wall for the headline — that model assumes the wall as backdrop, but the rendered slab over the wall at header height is (222–233), nearly white. White text on a near-white slab is 1.2:1, full stop. The shadow halo (darkest halo px ≈ (133) around the hero title) is the only reason any of it reads.
- **Reference comparison — the build is now *less* legible than its own reference:** the reference's hero-card band measures 3.24:1 (per the note); the build's hero card is 1.71:1 and its trace card 2.28:1. The reference's glass is darker/more translucent, so its white text has real contrast. The build lightened the slab past the point where white text works.

## Spec checklist — verified against pixels

- **Ring:** confirmed. Saturated-arc bbox 208×218 px, centre (910, 1260) = frame fractions (0.421, 0.584) — matches the note's 219×219 / (0.42, 0.58) within measurement tolerance. Bottom-right of the hero card, coral→amber gradient, rounded caps, faint glow arc behind it (pale-glow bbox 209×220). 87.5% / Confidence centred. Reference ring is 23.3% of frame height; ours is 22.6% of window height — close.
- **Sparkline:** ~19 bars counted visually in the histogram crop (my pixel counter was contaminated by the clock text; the visual count is 4 tall white + 2 orange gradient spikes + ~13 small white = 19), rounded caps, 2 gradient spike bars at x≈1230–1320. ✓
- **Progress track:** amber-to-coral gradient fill, full width in done, ~80% in glide frame 300 (03:19:20). ✓
- **Service pills:** ✓ pay-gw, ✓ checkout, ✓ inventory with emerald checkmarks in the histogram card; "crossed 3 of 6" legible. ✓
- **Agent header:** "Agent" + • LIVE coral capsule (3.52:1) + coral status dot far right. ✓ All 8 trace rows present, legible at 1×. ✓
- **Rail:** distinct pill, ~35 px gap to the hero card, home in a crisp frosted-white disc. Inactive icons are faint ghosts (see above). Half-credit.
- **Thumb:** circular frosted disc with white rim and white centre dot, straddling the line; bright-dot rows y1688–1705 imply ~33–35 px diameter = **1.5–1.6% of frame height vs the reference's 3.9%**. Reads as a handle (rim + dot + tethered chip), but it is not tactile at this size. ⚠️ Discrepancy flagged: the note says "rest x≈2061", but the done frame's thumb circle sits at x≈1105 on the line (bright dot x1097–1109, y1660–1669; the x2030–2072 bright blob is the line's right-end marker/03:21:30 pill area, not the thumb). The thumb's done position needs re-pinning, not a polish fix — but the note's claim does not match the pixels.
- **Filter row:** 6 pills in exact spec order (✓ pay-gw, ✓ inventory, Fault, ✓ auth, ✓ db, ✓ shipping), y≈1774, span x780–1433 = **653 px measured** (note says ~680 px) = 0.30 frame width, clustered in the centre third. Legible and unclipped, but not ribbon-wide as the spec's layout implies. ⚠️
- **Typography:** hero title 34sp wrapping to 2 lines ✓; headline 36sp ✓; Title Case buttons throughout (Reset, New Incident, Grab, Reject, Pause, Stop) ✓; tabular numerals on clock/tally ✓ (visually aligned).
- **Footer hidden in done** ✓ — no half-cut ENTER THE ROOM button; the mid frame's Grab/Reject and Pause/Stop states are clean.

## Dead space — confirmed, and it is the second-biggest polish debit

- **~192 px dead slab band below the cards in done:** cards end y≈1406 (dark border row y1390, slab resumes y1420 at (206,206,204)); slab bottom y≈1598 (column profiles at x600/x1000/x1500). 1598 − 1406 = **192 px** of empty white slab. The note says ~180 px; measured 192 px.
- **~190 px empty inside the hero card:** title block ends y≈960; ring top y≈1150; tally/fix row at y≈1280. The Spacer leaves a ~190 px grey void between the title and the bottom row, visible in the hero crop as half an empty card.
- The 800dp window is too tall for its content. The spec asks for 24–28 px card padding and the build uses 16dp — the slack is sitting in these two voids instead of in the padding where it would read as intentional breathing room.

## Disc overlap — confirmed, minor

Sofa-button disc, centre ≈(1100, 1650): dark pixels (101,100,96) at x1100 down to y≈1655; pill-bar top ≈1632; hairline y=1685. The disc dips **~20–23 px into the bar's top edge** and clears the hairline by ~8 px. It does not occlude the line, wash, thumb, or chips, but it is visible in the done frame as a grey blob sitting on the bar's top edge. Boot geometry, not build — still needs a clear boot for the demo.

## Glide clip

Frames n=300 (~10 s, clock 03:19:20, "TESTING C2" chip tethered to the thumb) and n=900 (~30 s, done state) both hold legibility in motion: trace rows, ring, filter pills and chips all read at 1×. No flicker, no clipping, no layout shift between the two extracted frames and the stills. The clip is not the problem; the stills are.

## Scoring breakdown (from 10)

- −0.7 trace log 2.28:1 (was 4.5:1+) — the core evidence surface
- −0.3 Fix Verified badge 1.96:1 (was 5.4:1)
- −0.5 slab headline/subtitle/eyebrow at 1.12–1.35:1, entirely shadow-carried
- −0.4 dead space: 192 px dead slab band + ~190 px empty hero interior
- −0.6 thumb 1.5% vs 3.9% reference, filter row 653 px centre-clustered, disc overlap ~20 px, faint rail icons, near-illegible mid-state evidence line

**7.5 / 10.** The build looks the most like Olly's concept of any build so far — the glass language, ring placement and composition are genuinely right — but polish is judged as rendered, and as rendered the three most-read surfaces all fail 3:1. The spec's trade bought the look and paid for it in legibility; on balance it cost more than it bought.

## What would move it toward 9.5

1. **Restore the log and badge without breaking the glass.** The cheapest honest fix: deepen the neutral card tint only where text sits (black @12% → @22–25% on the trace card) or add a text-only scrim behind the rows — trace back over 4.5:1. Return the Fix Verified badge to a semi-solid emerald (Loop 14's 5.4:1) or darken its tint to @60%+. These two alone are worth ~1.0.
2. **Give the slab header real contrast.** Either a darker slab tint behind the header band, or a tighter, darker text shadow (the current halo is soft grey ≈ (133) only around the hero title; the slab headline has almost no halo). Subtitle needs white @85%+ or +1sp. Worth ~0.5.
3. **Fill or cut the dead space.** Shrink the window ~720dp tall, or redistribute the 192 px band into the spec's 24–28 px card padding (the build uses 16dp — the room is there). Either kills the empty-slab look. Worth ~0.4.
4. **Thumb and filter row at room scale.** The 44dp thumb renders 33–35 px because the room dp scale is ~0.5–0.75 px/dp; double it in room units (≈88dp) to reach ~3.5–4% of frame height, and widen the filter row (1300dp → ~2600dp room units) so the pills spread ribbon-wide. Worth ~0.3.
5. **Small things:** mid-state evidence line needs a non-strikethrough, higher-contrast treatment (it is currently the least legible glyph in the product); rail inactive icons need a darker rail tint or more opaque white; demo needs a clear boot (disc overlap is boot geometry, ~20 px this boot).
