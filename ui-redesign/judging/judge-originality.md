# Judge — Originality & Differentiation lens: War-Room UI redesign

**Judge role:** independent council judge, originality/differentiation lens (skeptical).
**Baseline for calibration:** current dark/green terminal UI ≈ Innovation 5, Spatial 5, Technical 9, Polish 7.
**Judging context:** Pico Space Program, judges watch a <3 min video (real emulator capture only), sound off, and are not required to run the APK. The UI must read at a glance and be memorable after ~20 entries.

**One observation about the set before the scores:** three of the four concepts are the same palette — warm cream paper, black ink, one red/orange accent. Mission-control, editorial and clinical are palette siblings; only evidence-board breaks the monoculture. Choosing between the three light ones is choosing a shade, not a direction, and any of them risks blurring into the others if a rival entrant also goes "light and clean".

---

## 1. Mission-control

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 6/10 | The flight-strip / signal-box metaphor is a real idea, but the rendered image barely delivers it — it reads as a polished light-mode SaaS dashboard with coloured left bars. The stamp and status lamps are the only devices that feel mission-control-specific. |
| Spatial Experience Design | 6/10 | Ranked card sizes and the lamp strip give the hierarchy some physicality, and the ink header band frames it as a board; but it is still one flat rectangle floating in a room, no depth, no object-ness beyond the panel itself. |
| Technical Implementation | 9/10 | A pure reskin plus a sizing rule — no new tech, nothing that can break the working build. The lamp-driven wavefront reuses existing scrub logic. |
| Polish & Presentation | 8/10 | Very legible freeze-frame: giant 200→3, one red card, one red GRAB. Deducted because every card — including #3 at 6.2%, the reject candidate — gets an identical GRAB button, which muddles the verdict logic, and the "Card #1" labels are clutter. |

**Differentiation note:** Memorable for being light in a field of dark dashboards, forgettable in itself — this is the single most common "clean dashboard" look in design portfolios. **Closest look-alike:** a Linear/Notion-style ops dashboard, or any Dribbble "admin panel redesign" with coloured status bars.

## 2. Evidence-board

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 8/10 | The only concept where the metaphor *is* the product: pinning evidence to a cause, thread physically connecting a verdict to its proof, rubber stamps as verdicts. No other entry will look like this. Deducted one point because the detective corkboard is itself a well-worn trope (every crime drama, every Miro template) — the idea is borrowed, even if the application to log triage is fresh. |
| Spatial Experience Design | 8/10 | The strongest spatial claim in the set: cards at angles, pins and thread in depth, service tags hanging below a tape-measure ruler. The board reads as a physical object you walk up to, which is exactly what VR should be doing — and the grab maps naturally onto pulling a card off the board. |
| Technical Implementation | 8/10 | No new tech, only art direction — but the thread lines and card rotation are the fiddliest implementation in the set, and if they get dropped as too fragile the concept loses most of what makes it distinctive. |
| Polish & Presentation | 7/10 | Reads at a glance in the hero (TRIAGED stamp, 82.9%, CONFIRMED), but it is the busiest frame of the four: the dark room and cork texture fight the small evidence slips, which are the tiniest text in the set, and red thread + stamps + GRAB + red tags risk compressing into one red mass on video. |

**Differentiation note:** The most memorable of the four by a clear margin — a judge will remember "the corkboard one" after 20 entries. The risk is the opposite of forgettable: it can read as a *gimmick* if the board never moves. **Closest look-alike:** a crime-show evidence wall, or a Miro board screenshot — the build must move (grab, stamp, re-arrange) to prove it is an app and not a stock photo.

## 3. Editorial

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 6/10 | Ranking-by-type-size is a genuine idea tightly tied to the product's claim (the verdict *is* the typography), and "200 → 3" at poster scale is the single most arresting image in the set. But Swiss/International-style poster design is the most imitated style in contemporary design — every portfolio "redesign" looks like this, so the *language* is borrowed even though the application is apt. |
| Spatial Experience Design | 6/10 | The poster-on-a-wall framing uses the headset's field of view well, and the huge type survives any video resolution. But it is flat by design — the concept's own rationale admits it risks reading as a 2D slide pasted into VR, and the floor timeline is the thinnest spatial element in the set. |
| Technical Implementation | 9/10 | Looks expensive, costs a reskin plus a layout restructure; no new tech, no risk to the working build. Judges who know Android will respect that. |
| Polish & Presentation | 9/10 | The cleanest, most intentional frame of the four — strict grid, one accent, nothing competing. The verdict survives a paused or low-resolution frame better than any other concept. Deducted one point because the evidence lines shrink to the smallest type in the set and will blur first under compression. |

**Differentiation note:** Memorable for one image — the giant "200 → 3" — rather than for a visual world. A judge remembers the number, not necessarily the app. **Closest look-alike:** any Swiss-poster Dribbble shot or a Kinfolk-style magazine spread; the "broadsheet" framing is a coat any dashboard could wear.

## 4. Clinical

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 4/10 | The weakest stance in the set and the only score below baseline. "Calm professional triage board" is a euphemism for generic: there is no metaphor here beyond the word "triage", no device that belongs to this product, and it is near-identical to mission-control minus its few distinctive elements (no ink header band, no stamp, no flight-strip language). A palette swap is not a concept. |
| Spatial Experience Design | 5/10 | Flat panel, same as baseline; the amber time band is its only spatial gesture, and the room does nothing. The hierarchy is carried by size and one red bar, which works, but nothing about the room or the panel justifies VR. |
| Technical Implementation | 9/10 | The cheapest concept — a pure reskin with system fonts and XML drawables. Nothing can break. That is also the problem: it asks nothing of the build and gives nothing back. |
| Polish & Presentation | 8/10 | Clean, high-contrast, and legible in a paused frame; the red-scarcity rule is disciplined and the #1 card dominates properly. But polish without a stance is just neatness — it looks deliberately designed yet entirely familiar. |

**Differentiation note:** Forgettable. In a judging queue it is "another clean light dashboard" — and worse, it is visually interchangeable with mission-control, so even its own sibling concept cannibalises it. **Closest look-alike:** a hospital admin dashboard, a public-information sign, or any generic "clean SaaS" template.

---

## Ranking

| Rank | Concept | Total | One-line reason |
|---|---|---|---|
| 1 | **Evidence-board** | 31/40 | The only concept with a visual world of its own — the metaphor is the product, and it is the one a judge will still remember at entry 20. |
| 2 | **Editorial** | 30/40 | One unforgettable image ("200 → 3" at poster scale), but the Swiss-poster language is the most imitated style in design. |
| 3 | **Mission-control** | 29/40 | The most legible and lowest-risk, but the image reads as a generic light dashboard — its metaphor doesn't survive the render. |
| 4 | **Clinical** | 26/40 | Neat, legible, and entirely generic — a palette swap with no stance, and a near-duplicate of mission-control. |

## Winner: Evidence-board

**Highest-upside recommendation:** Make the grab *physical*. When the operator grabs #1, the card should lift off the board — pin pops, red thread snaps, the CONFIRMED stamp slams down — and the room re-arranges around the fix. That single motion is what turns a corkboard picture into a spatial app no rival can copy, and it is the moment the silent video will be remembered by.

**Biggest originality risk:** If the build drops the fiddly bits (thread, rotation, pins) as too fragile, the concept collapses into a brown Miro board — a static detective-wall cliché that reads as a stock image rather than a product. The board must move, or it is decoration; and the dark room plus busy cork texture must be lightened and flattened, or the evidence text will muddy on compressed video and the whole thing reads as atmosphere over legibility.
