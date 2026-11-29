# Judge — Technical Credibility & Buildability (independent)

**Lens:** principal-engineer eye: is this buildable in classic Android Views (programmatic LinearLayout / TextView / Button / SeekBar, custom drawables / colours / type only — no Compose, no shaders, no physical-device features) in the PICO emulator within ~1 day, and will it stay legible when rendered by real Views at video resolution, sound off?

**Baseline for calibration:** the current dark/green terminal UI scores roughly Innovation 5, Spatial 5, Technical 9, Polish 7 (total 26/40). Scores below are relative to that. I have not seen any other judge's conclusions. I scored from the images first, the rationale files second — where a rationale claims a build is "just a reskin", I checked the claim against what the image actually shows.

**One cross-cutting observation before the scores:** three of the four concepts converge on the same palette — warm off-white paper, near-black ink, one red/orange accent. That is a strength (light panels are the right differentiator against dark VR dashboards) and a warning: Mission-control, Editorial and Clinical will look like siblings, not rivals, in the judging queue. What separates them is not colour but *mechanism* — ranked strip sizes, poster type, or plain hierarchy — and that mechanism is where the build risk lives. Evidence-board is the only one with a genuinely different visual identity, and it is also the only one whose identity depends on effects Views cannot reproduce.

---

## 1. Mission-control

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 7/10 | The flight-strip / signal-box metaphor is a real concept, not a reskin — ranked strips, status lamps instead of coloured text, a fix stamp. But "mission control" is itself a familiar trope; it is well-executed, not startling. |
| Spatial Experience Design | 7/10 | The light panel reads as a place, not a window, and rank-by-size makes the decision hierarchy spatial — the eye lands on #1 before reading. Still a flat board, though; no depth device beyond strip weighting and the header band. |
| Technical Implementation | 9/10 | Plain Views throughout: paper `shape` drawables, a 12dp coloured `View` strip (cheaper and safer than a `layer-list` left bar), `oval` lamp drawables, outlined chips, `layout_weight` for rank sizing. Nothing new to invent; equals the baseline's 9. |
| Polish & Presentation | 8/10 | Best freeze-frame readability of the set: "200 lines → 3 causes" huge, one red card, one red GRAB. Loses a point for the two risks below — bloom and evidence wrap — which are testable, not structural. |

**Total: 31/40**

### Buildability verdict: Buildable as drawn, with minor changes

- Drop the mockup's "Card #1" labels to bare "#1 / #2 / #3" (as the rationale itself notes).
- Force the L055 evidence line to wrap to two lines or ellipsize — at 16sp monospace it will not fit on one line at real panel width.
- Test lamp states at 03:12:00, 03:16:00 and 03:21:30 before committing; the wavefront is carried by lamp colour, so a wrong state table turns the board into a red wall.
- Verify the paper hex on a real emulator capture first; if `#F4EFE6` blooms, darken to `#EDE6D6` before tuning anything else. Keep the room behind the panel bright so the panel is not the only light source.

### Most likely way the real build looks worse than the mockup

Flatter and harsher. The mockup's slight perspective tilt and soft photographic depth will not exist — the real panel is front-on Views in the emulator — and the near-white panel may bloom or wash out against the pale room, while the coloured left bars read as plain stripes without the mockup's paper texture. The black header band could also dominate more than in the render. None of this breaks the design; it just narrows the margin between "control room" and "slide".

---

## 2. Evidence-board

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 9/10 | The most memorable idea in the set: triage as detective work, evidence physically pinned and strung to its conclusion. The metaphor *is* the product idea made visible; no rival entry will look like this. |
| Spatial Experience Design | 7/10 | In the mockup, genuinely spatial — cards at angles, thread in depth, tags hanging below the ruler. Scored on the image as presented; the real build will lose most of this depth (see below), so treat this as a ceiling, not a forecast. |
| Technical Implementation | 4/10 | Its beauty depends on image-generation artefacts Views cannot reproduce: cork grain, torn-paper edges, distressed rubber stamps, red thread at exact angles, push-pin shadows. Thread alignment is per-screen-size manual positioning; rotation tilts evidence text and touch targets; the 3-column grid is a layout restructure, not the claimed reskin. |
| Polish & Presentation | 5/10 | The mockup is beautiful; the real build will be muddy. Grain behind small typewriter text, tilted evidence lines, and red thread + red stamps + red GRAB + red tags will compress into clutter at video resolution, and the stamps will read as cheap outlined `TextView`s without the distressed texture. |

**Total: 25/40**

### Buildability verdict: Not buildable as drawn

To make it buildable you have to remove what makes it Evidence-board:

- Drop the literal red thread (or keep only short near-vertical threads directly below each card); rotated-`View` thread positioning across panel widths is the fiddliest piece and the first thing to misalign by tens of dp.
- Drop card rotation to ≤1° or 0°, and keep every evidence slip upright — tilted monospace at 12–14sp is illegible in compressed video, and rotated containers clip unpredictably at card bounds.
- Use flat cork brown, never a grain texture under or near text; all text must sit on solid kraft slips.
- Accept that the rubber stamps will be plain rotated `TextView`s with a red stroke border — no grunge, no ink bleed. If that looks like clip-art on the first emulator screenshot, it will look like clip-art to the judges too.
- The 3-column card row plus hanging ruler tags is a real layout restructure (unequal card heights, tag anchors tied to ruler ticks), not a one-day reskin.

After those changes it is buildable — but it is no longer Evidence-board; it is kraft Clinical with pins. That is the honest trade: this concept's differentiation is inseparable from its unbuildable parts.

### Most likely way the real build looks worse than the mockup

Everything that makes the mockup charming becomes noise: cork grain muddies the small type, thread lines land a few dp off their pins and look like a bug rather than a detail, tilted evidence is hard to read, and the red elements bleed into one red mass under video compression. The mockup also contains a garbled evidence line ("connect_tionect") — a generation artefact, not a design choice — which is a reminder that none of the fine print in this image is real text.

---

## 3. Editorial

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 8/10 | "The verdict is the typography" is the strongest editorial idea here — triage as an editorial act, 200 lines of noise reduced to one printed verdict. Docked because Swiss broadsheet itself is a well-worn design trope; the idea is fresh for this product, not for design. |
| Spatial Experience Design | 6/10 | The poster uses the headset's field of view well and captures cleanly with no glow or bloom, but a flat broadsheet risks reading as a 2D slide pasted into VR. The floor timeline and the room re-arranging on grab have to carry the spatial proof; the panel itself adds little depth. |
| Technical Implementation | 8/10 | Colours, hairline `View` rules, elevation shadow, `StateListDrawable` buttons — all trivial Views work. Docked one point for the single real fragility: poster-scale type (96–120sp) sized against an assumed panel width that may not hold in the emulator. |
| Polish & Presentation | 7/10 | If the type fits, the highest legibility at distance in the set — "200 → 3" and "82.9%" survive a paused frame. Docked because the evidence lines shrink to ~14–16sp and will blur first in compressed video, and `#FF4D00` small orange labels are marginal contrast on paper. |

**Total: 29/40**

### Buildability verdict: Buildable with changes

- Bundle one open display font in `res/font/` (e.g. Archivo Black / Inter ExtraBold) — do not rely on `sans-serif-black`, which varies by OEM and may not render the `→` glyph or the poster weights as drawn.
- Size the #1 title to fit on two lines *by design* (as in the mockup) and test the longest strings ("Payment gateway timeout", "Database pool exhausted") at real panel width in the emulator before locking sizes; cap the hero percentages rather than scaling them freely.
- Use orange only at display sizes and for solid buttons/dots; set small orange timeline labels in a darker burnt orange (`#D63C00`) for contrast.
- Cap evidence at 2 lines per card with ellipsis, never three; strengthen the panel edge with a thin ink border plus elevation so the paper does not dissolve into the pale room.

### Most likely way the real build looks worse than the mockup

Giant-type overflow. "Payment gateway timeout" at poster size wraps to three lines or clips, pushing #2/#3 off the panel or forcing a scroll the video never shows — and the failure is visible in the first two seconds of the demo, exactly where this concept is supposed to win. Secondarily, the real build's evidence lines will be smaller and greyer than the mockup's crisp render, so the bottom half of the panel goes soft while the top shouts.

---

## 4. Clinical

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 5/10 | A warm clinical board is a defensible stance ("triage, not hacking"), but visually it is generic clean-light UI — the least differentiated of the light trio, closest to a standard gov/health design template. The safe, me-too option. |
| Spatial Experience Design | 6/10 | The panel reads as a physical board you would walk up to, and size + position + one red accent do the ranking sound-off in under a second. But there is no spatial device beyond that hierarchy — same flat board as the others, no lamps-as-place or poster-as-wall move. |
| Technical Implementation | 9/10 | The lowest-risk build in the set: a pure reskin of the existing LinearLayout hierarchy, no restructure, no custom views, no custom fonts, no rotation, no texture. Equals the baseline's 9 and is the most likely to look on day one like it looked on paper. |
| Polish & Presentation | 8/10 | Cream-on-ink is the highest-contrast pairing available and survives video compression better than any dark or textured alternative; every number is legible in a paused frame. Docked for the "too plain" risk — without glow it can read as a slide, and the grab/timeline must prove it is a live app. |

**Total: 28/40**

### Buildability verdict: Buildable as drawn

- Add a 1dp hairline stroke to the white cards — white on `#FAF6EF` has almost no edge in a bright room, and without the border #2/#3 will visually dissolve into the panel.
- Verify the cream hex on a real emulator capture; be ready to cool it slightly (`#F7F3EA`) if it reads yellow on video.
- Keep evidence at ≥12sp and 2 lines max on #1; enforce the red-scarcity guardrail (red = #1 cause + its GRAB + fault lamps, nothing else) or the hierarchy collapses.
- The amber time band with a restyled SeekBar thumb is the only mildly fiddly piece; test that the thumb stays visible and tappable on the amber, and that the band does not read as a highlighter smear.

### Most likely way the real build looks worse than the mockup

Flatness. The mockup's soft shadows and warm room do a lot of work; the real build is white cards on cream in a pale emulator room, and without strong borders/elevation it can read as a blank slide with a red stripe — competent, forgettable, and dependent on the grab interaction and timeline scrub to prove it is a spatial app at all.

---

## Ranking

1. **Mission-control (31/40)** — the best balance of distinctiveness and buildability; its hierarchy is size-driven, so it survives real Views and video compression.
2. **Editorial (29/40)** — the highest ceiling for legibility at a glance, with one manageable fragility (giant-type sizing) rather than structural risk.
3. **Clinical (28/40)** — the safest build in the set and the most likely to land exactly as drawn, but the least memorable; a competent board, not a winning one.
4. **Evidence-board (25/40)** — the most original idea and the least buildable; its identity depends on textures, rotations and thread that Views cannot reproduce, so the real build will be a worse, messier version of the mockup.

Editorial vs Clinical is close (29 vs 28) and flips if the poster type cannot be tamed in one emulator pass — in that case Clinical becomes the fallback. Mission-control leads by a clear enough margin that it is the pick, not a coin toss.

## Winning concept — highest-upside recommendation

**For Mission-control: lock the size-driven hierarchy and the lamp wavefront as the spatial proof, and gate everything on a real emulator capture in the first hour.** Fix the rank weights (#1 dominant, #2/#3 receding), drive every lamp colour from the existing scrub-time logic, and screenshot the panel at 03:12:00, 03:16:00 and 03:21:30 before tuning any other detail. If the paper blooms, darken it to `#EDE6D6` and add a thin ink border plus elevation so the panel holds its edge in the pale room. That one capture answers the concept's only existential question early, and everything after it — chips, header band, button styles — is low-risk polish on a proven base. Do not spend the day perfecting the header band before proving the paper.

## Winning concept — biggest technical risk

**Light-panel bloom / washout in the emulator capture.** A near-white panel is a large light source in a bright room; if it blooms or its edge dissolves into the pale wall, the whole hierarchy — the thing this concept is betting on — collapses into a glowing rectangle, and no amount of red accent will rescue it. Mitigation is cheap (warmer/darker paper, ink border, elevation, brighter room behind) but only if it is tested on the actual emulator screenshot, not in the layout preview. The secondary risk is lamp-state error: if the wavefront logic puts all lamps red at scrub start, the board becomes a red wall and the ranking the lamps are supposed to carry disappears.
