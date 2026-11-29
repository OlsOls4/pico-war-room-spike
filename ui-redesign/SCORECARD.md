# War-Room UI redesign — scorecard & down-select (council, 29 Nov 2026)

## Snapshot
- Baseline: dark/green terminal UI (live screenshot `~/workspace/pico-mac/triage-screen.png`). Internal refined-design baseline ≈ Innovation 5, Spatial 5, Technical 9, Polish 7 (26/40).
- Four concepts, each with a hero image + rationale in `ui-redesign/concepts/`:
  - `mission-control.png` — NASA flight-strip / signal-box board.
  - `evidence-board.png` — forensic corkboard, kraft cards, red thread, rubber stamps.
  - `editorial.png` — Swiss-broadsheet poster, ranking by type size.
  - `clinical.png` — warm hospital-triage / ATC-strip board.
- Three independent judges (value, technical, originality), no cross-talk before scoring. Files in `ui-redesign/judging/`.

## Scorecard (official rubric, /10 each, 25% each)

| Concept | Originality (Inn/Spat/Tech/Pol) | Value (Inn/Spat/Tech/Pol) | Technical (Inn/Spat/Tech/Pol) | Total /120 |
|---|---|---|---|---|
| **Mission-control** | 29 (6/6/9/8) | 29 (6/7/8/8) | 31 (7/7/9/8) | **89** |
| **Editorial** | 30 (6/6/9/9) | 30 (7/6/8/9) | 29 (8/6/8/7) | **89** |
| **Evidence-board** | 31 (8/8/8/7) | 28 (9/6/7/6) | 25 (9/7/4/5) | **84** |
| **Clinical** | 26 (4/5/9/8) | 27 (5/6/8/8) | 28 (5/6/9/8) | **81** |

## Down-select: WINNER — Mission-control

Mission-control and Editorial tie at 89/120. The tiebreak is buildability + Spatial:
- **Buildability:** Mission-control is the technical judge's clear #1 (31) and "buildable as drawn with minor changes". Editorial's giant-type overflow (96–120sp against an assumed panel width) is a visible failure mode in the first 2 seconds of the demo — exactly where Editorial is supposed to win.
- **Spatial (25% of score):** Mission-control has a real spatial device (ranked flight strips + a lamp wavefront on a control-room board). Editorial is flat by design (Spatial 6 from two judges) and risks reading as a 2D slide pasted into VR.
- **Fix convergence:** the value judge's sharpest criticism of Editorial (identical GRAB buttons contradict the type hierarchy) is fixed by exactly what Mission-control already does — rank the GRAB treatment by cause rank. Editorial's fix moves it toward Mission-control.

### Runner-up: Editorial
**Promotion condition:** promote Editorial if the mission-control build blooms unacceptably on the emulator (paper washes out even after darkening to `#EDE6D6` + ink border + elevation) OR if the flight-strip hierarchy does not read at video resolution. Editorial uses the same warm-paper language but its type-size hierarchy is more robust to bloom.

### Why the other two lose
- **Evidence-board (84):** wins Originality (31) and is the most memorable — but the technical judge's verdict is fatal: "Not buildable as drawn." Its identity depends on image-generation artefacts Views cannot reproduce (cork grain, torn edges, distressed stamps, red thread at exact angles). The buildable version is "kraft Clinical with pins". It also has the worst video legibility (smallest evidence text, busiest frame). A concept that degrades in the build cannot win cash.
- **Clinical (81):** consistently last/near-last. Innovation 4/10 from the originality judge — below the baseline — for being "a palette swap with no stance", and a near-duplicate of mission-control. Neat and legible but forgettable.

### Cross-cutting findings (all three judges agree)
- Three of the four concepts share one palette (cream paper, black ink, one red/orange accent). The differentiator is mechanism, not colour.
- Every concept's evidence lines are the smallest text and the first to blur under video compression — cap at 2 lines per card.
- The GRAB hierarchy must match the type hierarchy (only #1 gets the solid accent GRAB); identical GRAB buttons on all cards contradict the verdict.

## Refined spec — Mission-control ("Flight Strip" v1.0)

See `DESIGN-SPEC.md` for the full buildable spec. Headline decisions:
- Warm paper panel `#F4EFE6` (fallback `#EDE6D6` if it blooms), 2dp ink border + elevation, ink `#1A1D21`.
- Rank encoded in three channels at once: card size, left edge-bar colour, GRAB treatment.
- Service "chips" become lamp rows (oval lamp + service name + state), driven by the existing scrub-time logic.
- GRAB: #1 solid signal-red `#D93A1E`; #2 outlined amber; #3 outlined ink. REJECT: quiet outlined muted-ink on all cards.
- Bare `#1 / #2 / #3` labels (no "Card #N"). Evidence capped at 2 lines per card, monospace, wraps/ellipsises.
- Fix panel: light green-tint block with "FIX — READY TO APPLY" + expected effect; grabbed card gets a "GRABBED — FIX SELECTED" label.
- System fonts only (sans-serif bold for display, monospace for data/evidence) — no bundled font.
- Gate: verify the paper on a real emulator capture (03:12:00, 03:16:00, 03:21:30) before tuning any other detail.
