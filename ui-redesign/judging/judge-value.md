# Judge — Value + Presentation (independent)

**Lens:** domain value + presentation. Does the concept make the forensic triage verdict, the checkable evidence, and the grab-the-right-cause decision legible to a judge watching the <3 min video cold, sound off, without running the APK?

**Baseline for calibration:** current dark/green terminal UI — Innovation 5, Spatial 5, Technical 9, Polish 7. All four concepts are reskins of the same fixed content and layout; none adds new functionality, so no concept scores above baseline on Technical Implementation, and none earns a high Spatial score merely for being a flat panel in a room. Scores are relative to that baseline, not inflated. Generation typos in the mockups ("tioneout", "connect_tionect", "connect_tooneut") are artefacts, not design choices, and are not penalised — but the small type sizes that would make real evidence lines blur in compressed video are penalised, because that is a property of the design.

---

## 1. Mission-control

| Criterion | Score /10 | Rationale |
|---|---|---|
| Innovation & Creativity | 6 | Flight-strip / signal-lamp metaphor is a real concept, not a reskin, but "mission control" is the most worn trope in this set — the default visual language for any incident room. |
| Spatial Experience Design | 7 | Best spatial hierarchy of the four: rank is encoded in three channels at once (card size, left-bar colour, GRAB colour) and the lamp strip makes the fault's spread across services spatial. Still a single flat board, though — no floor or depth beyond the bottom strip. |
| Technical Implementation | 8 | Honest, low-risk reskin: palette, type scale, lamp drawables, rank-by-weight. No new capability over the working build, and lamp states add a small state-correctness risk, so below the baseline 9. |
| Polish & Presentation | 8 | One freeze-frame tells the whole story: giant "200 lines → 3 causes", one red card, one red GRAB, FIX VERIFIED stamp. Loses a point to Editorial on sheer poster impact and to the "Card #N" labelling clutter. |
| **Total** | **29 / 40** | |

**UI/UX note:** Legibility is excellent — the largest type after Editorial, evidence lines are a readable size, and the accounting chips (KEPT 64 / DUPLICATE 119 / STALE 9 / UNRELATED 8) are the clearest of the four. Hierarchy: eye lands on "200 lines → 3 causes", then the red 82.9%, then the red GRAB — exactly the right order. First impression in 2 seconds: "a control room has already decided; the red one is the answer." Sound-off readability is strong: the verdict, the ranking, and the fix outcome are all visible without narration. Weakness: the dark header band plus red/amber/black cards is the busiest of the light concepts, and if the lamps are ever all-red at scrub start the ranking collapses into a red wall.

## 2. Evidence-board

| Criterion | Score /10 | Rationale |
|---|---|---|
| Innovation & Creativity | 9 | The only concept where the metaphor *is* the product: pinning evidence to a cause, thread connecting slip to verdict, CONFIRMED / WEAKENS stamps. No rival entry will look like this, and it is conceptually exact for forensic triage. |
| Spatial Experience Design | 6 | A board is a spatial object in principle, and the grab-as-take-a-card-off-the-board mapping is natural — but the depth here is pictorial (texture, tilt, thread drawn on a flat surface), not real spatial layout. The board fills the frame; the room and floor disappear. |
| Technical Implementation | 7 | The fiddliest build of the four: cork texture, torn edges, rotation, pins, thread lines that must align per screen size. Nothing it needs is impossible, but it is the most likely to look broken in the real emulator rather than in the mockup. |
| Polish & Presentation | 6 | Below the baseline 7 despite being beautiful as a still. Cork grain, typewriter type, and the smallest evidence slips of the set will muddy first under video compression; the FIX note hangs detached at bottom-right, outside the board; three near-equal columns weaken the #1 dominance. |
| **Total** | **28 / 40** | |

**UI/UX note:** Legibility is the worst of the four — evidence slips are small, low-contrast typewriter text on kraft, and the L055/L058 lines are already hard to read in the full-resolution mockup, let alone a compressed video frame. Hierarchy: eye lands on "200 lines → 3 causes" and the 82.9%, which is good, but then wanders across pins, thread, and stamps with no clear second step; the stamps (CONFIRMED/WEAKENS) are genuinely useful verdict signals that the other concepts lack. First impression in 2 seconds: "a detective board — memorable, warm, human." Sound-off readability is mixed: the *idea* reads instantly, the *evidence* does not — a judge pausing the video cannot check a log line, which is the entry's core claim (checkable evidence). That is the concept's central tension: it dramatises forensics while making the forensic text hardest to verify.

## 3. Editorial

| Criterion | Score /10 | Rationale |
|---|---|---|
| Innovation & Creativity | 7 | A broadsheet as an incident UI is a genuine, conceptually apt idea — triage as an editorial act, 200 lines of noise reduced to one printed verdict. But Swiss-poster typography is a familiar design-school trope, less product-specific than the evidence board. |
| Spatial Experience Design | 6 | The huge type uses the headset's field of view well and the panel reads as a physical poster on a wall, but this is the flattest concept: an empty room, a flat panel, a thin ruled timeline. It risks reading as a 2D slide pasted into VR rather than a spatial experience. |
| Technical Implementation | 8 | Cheap and honest — palette, type scale, hairline rules, one bundled font. No new tech and no fake capability; the real work is a layout restructure, which is straightforward. No gain over the working build, so below baseline. |
| Polish & Presentation | 9 | Best freeze-frame of the four: "200 → 3" and "82.9%" survive a thumbnail, a paused frame, or a low-resolution stream. Strict grid, single orange accent, ranking by type size alone — the verdict is unmissable. Capped at 9 because the evidence lines are the smallest trade-off for that poster scale. |
| **Total** | **30 / 40** | |

**UI/UX note:** Legibility is the best at the top of the hierarchy and the weakest at the bottom: the headline and percentages are enormous, but the pinned log lines shrink to ~14–16sp and will be the first thing to blur in compressed video. Hierarchy is the cleanest of the four — eye lands on "200 → 3", then "#1 Payment gateway timeout / 82.9%", then #2 and #3 stepping down in lockstep; no other concept ranks the three causes this unambiguously. First impression in 2 seconds: "200 became 3, the answer is 82.9%." Sound-off readability is the strongest: a judge who watches muted gets the entire case from one frame. Sharp flaw, visible in the image itself: all three GRAB buttons are the same solid orange, so the action hierarchy contradicts the type hierarchy — it implies any cause is equally grabbable, when the product's whole point is grabbing the *right* one.

## 4. Clinical

| Criterion | Score /10 | Rationale |
|---|---|---|
| Innovation & Creativity | 5 | A warm, calm triage board is a defensible stance ("triage, not hacking"), but visually this is the closest to a generic clean SaaS / hospital dashboard. No metaphor beyond tidiness; the most me-too direction of the four. |
| Spatial Experience Design | 6 | The panel reads as a physical board you would walk up to, and size + position + one red accent do the ranking cleanly. But there is no spatial gesture beyond the panel — no floor use, no depth, no object-ness beyond a rounded rectangle. |
| Technical Implementation | 8 | Lowest-risk reskin of the four: same hierarchy, palette and type scale only, no custom views. Deliberate as a system, but adds nothing technically over the working build. |
| Polish & Presentation | 8 | Highest-contrast pairing available (cream on near-black) and the most compression-proof after Editorial; the amber time band with service lamps is the most legible timeline of the four. Loses to Editorial on memorability — a judge will struggle to recall this frame an hour later. |
| **Total** | **27 / 40** | |

**UI/UX note:** Legibility is very good — #1's evidence lines are set as a clean two-line ledger and remain readable, and the amber time band is the clearest timeline strip. Hierarchy: eye lands on "200 lines → 3 causes", then the red 82.9% and the solid red GRAB — correct, and the #2/#3 cards recede properly with small outline buttons (unlike Editorial, the grab hierarchy here is right). First impression in 2 seconds: "a calm professional has this under control." Sound-off readability is strong for the verdict, weaker for distinctiveness: it reads as competent and forgettable, and the static frame alone does not prove this is a live spatial app — the grab, the scrub, and the room re-arranging have to carry that proof in motion.

---

## Ranked order

1. **Editorial (30/40)** — the verdict is unmissable in a single muted frame; the best video-first presentation.
2. **Mission-control (29/40)** — the most complete single frame (verdict + evidence + lamps + fix stamp), a point behind only on poster impact and originality.
3. **Evidence-board (28/40)** — the most memorable and most conceptually exact, held back by the worst video legibility.
4. **Clinical (27/40)** — the safest and most legible, but the most generic; a judge will not remember it.

## Winning concept: Editorial

**Single highest-upside recommendation:** Make the GRAB hierarchy match the type hierarchy — only #1 gets the solid orange GRAB; #2 and #3 get quiet outline buttons (as Clinical already does). Right now the poster screams "the answer is #1" in type and then whispers "any of these is fine" in identical orange buttons; fixing that one inconsistency makes the core interaction — grabbing the *right* cause — legible in the same 2-second glance as the verdict, at zero implementation cost.

**Single biggest risk:** It reads as a flat 2D poster, not a spatial app. If the room stays empty and the panel stays flat, judges may score Spatial Experience Design down and doubt the entry is a spatial experience at all. The mitigation is not on the panel — it is in the video: the floor timeline / colour wavefront and the room visibly re-arranging on the grab must be prominent in the 60-second arc, because the static Editorial frame alone will not prove "this is VR".
