# Mission Control — triage screen concept

## What it is

A NASA flight-control / air-traffic flight-strip board, not a terminal. Warm off-white paper panels (`#F4EFE6`), near-black ink (`#1A1A18`), one hot signal-red accent (`#D93A1E`) reserved for the fault, amber (`#E8A020`) for degraded, green lamps only for healthy services. The collapse count is the biggest thing on screen — giant bold "200 lines → 3 causes" — with the discard accounting as four small labelled chips (KEPT 64 · DUPLICATE 119 · STALE 9 · UNRELATED 8). The three cause cards are flight strips pinned to the board, ranked by size and by the colour of their left edge bar (red / amber / ink): #1 Payment gateway timeout 82.9% dominates, #2 and #3 recede. Each card carries its support/contradict tally, pinned monospace evidence lines, and a solid GRAB button in the card's own colour against an outlined REJECT. The time axis is a bottom strip, 03:12:00–03:21:30, with six round service lamps (pay-gw and checkout red, inventory amber, auth/db/shipping green) and a "FIX VERIFIED — error rate 61% → 9% in 90s" stamp at the right. A dark ink header band ("WAR ROOM — INCIDENT TRIAGE", red lamp, clock 03:21:30) frames it like a control-room board. The room should feel like a place where a serious decision is made.

## Why it would win

- **Spatial Experience Design (25%):** the light panel is the differentiator. Nearly every VR demo and every rival entry will be dark-mode neon; a warm paper board floating in a bright room reads as a *place*, not a window, and the ranked strip sizes make the decision hierarchy spatial — the eye lands on #1 before reading anything.
- **Polish & Presentation (25%):** this is the criterion it moves most. In a silent <3 min video, a judge gets the whole story in one freeze-frame: 200→3 in huge numerals, one red card, one red GRAB. The current dark/green UI needs the narration to explain itself; this one doesn't.
- **Innovation & Creativity (25%):** the flight-strip / signal-box metaphor is a genuine concept, not a reskin — cards ranked by physical weight, status lamps instead of coloured text, a fix *stamp*. It makes the AI's triage feel like an operational procedure rather than a chatbot output.
- **Technical Implementation (25%):** neutral — it neither helps nor hurts, but it also doesn't fake anything the build can't do (no shaders, no particles); the wavefront is carried by the lamp colours flipping along the strip, which the existing SeekBar logic already supports.

## What it costs to implement (Android Views)

**Effort: LOW–MEDIUM.** No layout restructuring — same LinearLayout hierarchy, same data, same buttons; this is a reskin plus one sizing rule.

- **Colours:** replace the palette in `colors.xml` — panel background `#F4EFE6`, card background `#FBF8F1`, ink `#1A1A18`, signal red `#D93A1E`, amber `#E8A020`, healthy green `#2E7D4F` (lamps only), muted grey `#6B675F` for secondary text. Delete the green-on-navy scheme entirely.
- **Type:** two typefaces — a heavy grotesque for numerals/headings (system `sans-serif-black` or bundled Archivo/Inter ExtraBold; no new dependency needed) and monospace for evidence lines and timestamps (`monospace` / Roboto Mono if bundled). Collapse header ~64sp, card percentages ~48sp, evidence ~16–18sp monospace. All sizes already legible at video resolution because the hierarchy is size-driven, not colour-driven.
- **Drawables:** three small XML drawables — (1) card background: rounded-rect paper fill with a thick coloured left bar (use a `layer-list` or a 12dp `View` strip, simpler and cheaper); (2) status lamp: `oval` shape drawable in red/amber/green, swapped by state; (3) chip: rounded-rect outline for the accounting chips and service lamps. GRAB becomes a solid-filled `Button` with the card colour and white ink text; REJECT an outlined button (`stroke` drawable, transparent fill). No 9-patch, no bitmaps.
- **Layout changes:** one real change — card heights/weights by rank (e.g. #1 `layout_weight` 3, #2 weight 2, #3 weight 1.5, or fixed heights 1.4×/1×/0.85×) so rank reads as size, and the header becomes a full-width ink band instead of a plain title. The time axis moves to a bottom strip with lamp chips; the existing SeekBar thumb becomes the scrubber on that strip.

Roughly a day of focused work: half a day on colours/drawables/type, half a day tuning sizes against emulator screenshots at video resolution.

## Risks

- **Light panels in VR glare:** a near-white panel at full brightness can bloom on headset lenses and in emulator capture; mitigate by keeping the paper warm/off-white (`#F4EFE6`, never pure white) and the room behind it bright, so the panel isn't the only light source. Verify on a real emulator screenshot, not in the layout preview.
- **Red/amber overload:** if the wavefront state is wrong (e.g. all lamps red at scrub start), the board becomes a red wall and the ranking collapses; the lamp states must be driven by the same scrub-time logic as today, tested at 03:12:00, 03:16:00 and 03:21:30.
- **Evidence-line legibility:** monospace at 16sp is fine, but the L055 line is long — it must wrap to two lines or be trimmed with an ellipsis; a clipped line looks broken on video. Keep the "…and 46 more live evidence lines" affordance from the current UI.
- **"Card #N" labelling:** the hero render labels cards "Card #1" etc.; in the build use the bare "#1 / #2 / #3" rank marker (cleaner, matches the current UI).
- **Image caveat:** the generated hero has one uncorrected typo in the L055 evidence line ("tioneout" for "timeout") — a generation artefact, not a design choice; the real build uses the app's actual log strings, so it cannot occur there. Do not copy text from the image into the app.

## Verdict

Highest-legibility, lowest-risk direction of the set: it wins on presentation without asking the build to do anything new. The one thing to prove before committing is the light panel on an actual emulator capture — if it blooms, darken the paper to `#EDE6D6` before touching anything else.
