# Clinical — warm, high-contrast triage board

## What it is

A hospital triage board / air-traffic strip bay / public-information sign, not a terminal. Cream-ivory panel (#FAF6EF) with near-black ink (#1A1714), one warm red reserved strictly for the fault (#C0392B-ish), generous whitespace, and grouping by proximity rather than boxes and borders. Cause #1 is the one urgent thing in the room — thick red left border, largest type, 82.9% in red, solid red GRAB button — while #2 and #3 recede into quiet neutral cards with small outline buttons. Evidence lines are set like a clean ledger in small monospace; the time axis is a warm amber band with round service lamps (red/amber/green) instead of a thin green slider. The feeling is "a calm professional has this under control at 3am."

## Why it would win

- **Spatial Experience Design (25%)** — the strongest move. The room itself becomes calm and human; the panel reads as a physical object in the space (a board you would walk up to), not a floating IDE window. Hierarchy is spatial: size, position, and one red accent do the ranking, so the judge's eye lands on #1 in under a second, sound off.
- **Polish & Presentation (25%)** — the biggest single gain over the baseline. Cream-on-ink is the highest-contrast pairing available and survives video compression far better than dark navy with thin green text; every number in the hero is legible in a paused frame. It also looks deliberately designed rather than default-Android, which is exactly what "polish" judges score.
- **Innovation & Creativity (25%)** — a genuine stance: every other entrant will ship a dark glowing dashboard; a warm clinical board is memorable and defensible as a design decision ("triage, not hacking"). It also differentiates the video thumbnail.
- **Technical Implementation (25%)** — neutral to slightly positive: it proves the UI is a deliberate system (palette, type scale, states) rather than default widgets, without adding any risky tech.

## What it costs to implement (Android Views)

**Effort: LOW.** No layout restructuring, no new screens, no custom views — a reskin of the existing LinearLayout/TextView/Button/SeekBar hierarchy.

- **Colours (colors.xml):** background `#FAF6EF`, ink `#1A1714`, muted ink `#5A534B`, card white `#FFFFFF`, fault red `#B3271E`, amber band `#F2D8A7`, lamp red/amber/green, hairline `#E3DCCF`. One semantic rule: red is used *only* for the fault and the primary action.
- **Type:** keep the system sans (Roboto) — just set the scale properly: headline ~34sp bold, card titles ~20sp bold, body 14sp, evidence monospace 12sp. No custom fonts needed (a condensed/humanist font would be a nice-to-have, not required).
- **Drawables:** rounded-corner card backgrounds via `shape` XML (white fill, 12dp radius, 1dp hairline stroke); #1 card gets a red left edge via a layered drawable or a 8dp red View strip; GRAB = red filled rounded button, REJECT = ink-outline button; service lamps = small `oval` shape drawables in three colours; the amber time band = a rounded rect with the SeekBar thumb restyled (larger, ink-filled) on top.
- **Layout changes:** increase padding (24dp panel, 16dp card gutters), enlarge #1 card (taller, bigger percentage TextView), shrink #2/#3 text sizes by ~2sp, move the collapse accounting directly under the headline, put the time band + service chips in one horizontal strip at the bottom. The grab/reject buttons stay where they are — only their styles change.

## Risks

- **Bright panel in a dark VR room.** A near-white panel is a big light source in the headset; in the emulator it can bloom or feel glaring next to the warm room. Mitigate by keeping the cream slightly warm/dark (#FAF6EF, not pure white) and testing the actual emulator capture before committing.
- **Red-overuse creep.** The direction only works if red stays scarce. If the fix panel, timeline, or error states also go red, the hierarchy collapses into noise. Guardrail: red = #1 cause + its GRAB button + fault lamps, nothing else.
- **Evidence legibility at video resolution.** The ledger lines are the smallest text on screen; at 1080p video they are fine, but if the capture is downscaled or the panel sits far back in the room, they blur first. Mitigate by keeping evidence to 2 lines on #1 (as in the mockup) and never going below 12sp.
- **"Too plain" read.** Without the glow, a judge skimming might read it as a slide rather than an app. The grab interaction, the timeline scrub, and the room re-arranging after the grab must carry the "this is a live spatial app" proof in the video — the static frame alone will not.
- **Cream vs. emulator colour.** Emulator colour rendering can shift warm tones; verify the exact hexes on a real capture, and be ready to cool the cream slightly (#F7F3EA) if it reads yellow on video.
