# Legibility audit — POLISH / APPLE LANGUAGE lens (Loop 11)

- **Judge:** Polish (fresh judge; no prior loop, no timeline panel)
- **Build judged:** 19 (APK md5 `295794a7d2c01a4c80f9b4c54bdf6012`, 151/151 tests claimed)
- **Frames judged:** `~/workspace/pico-mac/b19-mid.png` + `b19-done.png` (2160×2158), against `b18-mid.png` / `b18-done.png` for before/after
- **Method:** frames read at native scale and in 2×–5× Lanczos crops of native pixels (no AI enhancement); element sizes measured with PIL thresholding. No code read, no clip judged, no build run — frames only, per brief.
- **Context read:** Loop 10 `SYNTHESIS.md` (35.0/40; Polish 8.5, wash seams the only thing between Polish and 9), `LOOP-11-IMPLEMENTATION-NOTE.md` (Build 19: seamless wash, chip flip slides, harness recalibrated), Loop 9 `timeline-apple-concepts/CONCEPTS.md` (Concept 3 Hairline is Olly's pick and the language to preserve).

## Verdict in one paragraph

Olly is right, and "small" is only half of it. The Hairline itself is now genuinely good — the line is bright full-width, the wash is seamless (no steps visible at 2× in the band crop; the Build 19 note's max|Δ| 4–7, 0 steps >10, is borne out visually), the disc is clear, the strip is 0. What is ugly is everything *hanging off* the line: it is still at the old bar-era scale and the old bar-era typography, while the line got the Apple treatment. The timeline's largest glyph is ~11 px; the control panel sitting directly above it sets nothing smaller than ~13 px. So the timeline reads as a different, smaller, cheaper product pasted under a good one. "Ugly" here decomposes into six distinct defects, none of which is size alone: (1) type too thin and light for its size; (2) state colours used as *text* colours at 7–8 px, which washes them out — amber "checkout" is a yellow smear even at 4×; (3) no lift anywhere — zero shadow, glow or halo, so the pills sink into the wood grain instead of sitting on it; (4) cramped internals — checkmark colliding with the first letter, 1–2 px padding, "#" 4–8 px from the card edge; (5) orphaned elements — ticks with no tick mark floating ~35 px below the line, stems that read as scratches, FAULT alone in an empty wood field; (6) empty-area ratio — the mid-frame #2 mirror is an ~820 px white slab whose content occupies the top-left third. Fix the type treatment, not the concept: the Hairline language is the right one, and the proof is already in the frame (see "The reference standard").

**No legibility change B18 → B19** — expected and not a criticism: Build 19 changed the wash, the chip flip and the harness, none of which touch label type. The legibility debt is carried over whole from Build 18.

## Measured sizes (native px, B19; ±1 px on glyph heights)

| Element | Size now | Glyph height |
|---|---|---|
| Node chips (pay-gw / inventory / auth / db / shipping) | 21 px tall, 22–56 px wide | ~7–8 px, thin weight |
| checkout chip (tie stagger, 2nd row) | 16 px tall, 55 px wide | ~7 px, thin weight |
| Clock pill (mid, "03:14:15") | ~51 × 20 px | ~10–11 px, regular weight |
| CONFIRMING chip | ~72 × 20 px, 0 px gap to pill | ~11 px, white bold caps |
| Clock pill at rest (done, "03:21:30") | ~50 × 20 px | ~10 px, regular weight |
| Ticks ("03:12", "03:21:30") | bare text, no mark, no backing | ~10 px, black regular |
| FAULT | 30 px wide × 8 px tall, 112–136 red px | 8 px, bold caps |
| Closing mirrors #1/#2/#3 | ~37–42 px tall (Loop 10, confirmed) | title ~10–11 px, % ~12–13 px, tally ~8 px |
| FIX VERIFIED centre pill (done) | ~376 px wide, 2 lines | line 1 ~13–14 px green bold caps, line 2 ~11 px ink |
| Hairline | 6 px core, x150–2051 mid / x150–2085 done | — |

For scale: at 2160 px wide, an 8 px glyph is 0.37% of frame width. A judge who has to zoom to 4× to tell "pay-gw" from a red smudge is not judging legibility — the frame is failing it.

## The reference standard (already in the frame)

The done-frame **FIX VERIFIED — CHECKOUT RECOVERING 03:21** pill is the best timeline typography in either frame: green bold caps at ~13–14 px on opaque paper, generous padding, second line in ink at ~11 px, and it reads at native scale without zooming. The **CONFIRMING** chip proves the same point in red: white bold caps on signal red at 88% read clearly at ~11 px where thin state-colour text at 8 px does not. The treatment that works in this exact room and light is therefore known: **opaque paper pill + semibold/bold ink or white text + generous padding + real size**. The fix is to apply that treatment to the six node labels, the mirrors and the pill — not to invent a new one. (The main panel above proves the same point at larger scale: "200 lines → 3 causes" is the most legible thing in the room because it is big, bold and dark on paper.)

## Per-element diagnosis and recommended treatment

### 1. Node labels — worst in the frame, fix first

**What is ugly and why.** Six tiny pills (21 px tall; checkout 16 px) carrying a checkmark + a name in thin state-colour text at ~7–8 px. Three compounding failures: (a) *colour as text* — red/amber/green text on near-white paper at 7 px has almost no contrast; amber "checkout" is the worst (pale amber on paper, decipherable at 4× only because you already know the word) and "db" at 22 px wide is two blobs with a green smudge for a checkmark; (b) *collision* — the checkmark bleeds into the first letter ("pay-gw" reads as ✓p-ay-gw at 4×; the hyphen nearly vanishes; the "y" descender crowds the pill edge); (c) *no lift* — no shadow or rim, so on the mid-brown wood grain the pills sink (on the black rug at right they float only by luminance accident, not by design). The stems make it worse: 1 px black lines that read as scratches, with the pay-gw→checkout stem visibly passing *behind* the pay-gw pill so the pill looks impaled rather than hung. Concept 3 itself flagged this: "the state words are the smallest text in the frame and the lowest-contrast — the one legibility risk in this concept." It is now the realised risk.

**Treatment that keeps the Hairline language.** Keep dots-on-stems and pills — do not go back to orbs or boxes. (a) **Ink text, state dot:** the name in semibold ink `#1A1D21`, the state carried by a small filled dot (or the checkmark inside a small filled state-colour disc) to the left of the name. Colour becomes a mark, not a typeface — the Apple move, and it fixes amber entirely. (b) **Scale 1.6–1.8×:** chips ~34–36 px tall, glyphs 12–13 px semibold, side padding 8–10 px, gap between dot and text ≥4 px. (c) **Lift:** 1 px white rim at ~60% + a soft fake shadow (FADE plane, ~25% black, offset 4–6 px down — the documented fallback, since the SDK has no true shadow API). (d) **Stems 2 px ink at 45%**, with a small dot where the stem meets the line, and the stem terminating at the pill's top edge, never passing behind it. The tied checkout stagger stays (it is the only reason the tie reads), with the same vertical gap it has now, just at the new scale.

### 2. Closing mirrors — the single ugliest object is the mid-frame #2 slab

**What is ugly and why.** The done mirrors (#1 ~147 px wide, #2, #3) are small but honest: title ~10–11 px ink, % in bold state colour, 2 lines in a ~37–42 px card. Their defects are proportion, not concept — "#" tight to the left edge (4–8 px, confirmed Loop 10), title nearly touching the top edge, and the card carrying an empty lower half (built for 3–4 lines, holding 2). The mid-frame #2 is the same card at ~820 px wide and the defect becomes the whole object: three lines of 9–11 px text crammed into the top-left third and ~60% pure empty white, plus the tally line "✓0 · ✕0" at ~8 px — the smallest text in the frame, pure noise at 1×, adding clutter without information. A vast blank white slab floating half over the wood edge and half over the black void at the bottom of the frame reads as a sticker, not a card. And the mid #2/#3 still show the tally that the done mirrors already dropped — the two states disagree.

**Treatment that keeps the Hairline language.** (a) **Shrink to fit:** card width = content + padding, never a fixed wide slab; the mid #2 should be roughly the done #1's proportions, not 820 px. (b) **Grow the type to fill what remains:** title 14–15 px semibold ink, % 16 px bold in its state colour, "#" with a proper 12 px inset. Match the FIX VERIFIED pill's type scale — it is the in-frame proof of what reads. (c) **Delete the tally everywhere** (extend the done behaviour to mid; the tally is also available on the main C1 card if a judge wants it). (d) Larger corner radius and the same soft fake shadow as the node pills, so the three mirrors and the centre pill read as one family. No new layout: same positions, same 2-line content, same dimming in done.

### 3. Clock pill + CONFIRMING chip — good bones, wrong hierarchy

**What is ugly and why.** The pill *is* the playhead and the tether works (Loop 10 verified the parenting by construction) — this is not a parenting defect any more. The defects are typographic: the time is set in regular weight at ~10–11 px while the status word next to it is bold white caps at ~11 px on saturated red, so **the status out-shouts the primary data** — the eye lands on CONFIRMING first and has to hunt for the time. The two pills touch with a 0 px gap, so at native scale they fuse into a single lozenge with a red half and a paper half rather than reading as two pieces in an assembly. The pill itself is squat (~51 × 20 px) with tight vertical padding, and the done pill at rest is the same small regular-weight lozenge sitting on the line end. None of this breaks the language; it just under-uses it — the pill is the hero element and it is set smaller and lighter than the FIX VERIFIED pill sitting 200 px below it.

**Treatment that keeps the Hairline language.** (a) **Scale 1.5×:** pill ~75 × 30 px, time 14–15 px semibold ink on opaque paper `#F4EFE6`, kept straddling the line so the line disappears behind it and reappears either side (the Concept 3 "now" reading). (b) **A real gap:** 6–8 px of clear space between pill and chip, vertically centred, so the assembly reads as two pieces, not one fused lozenge. Alternatively — acceptable and arguably cleaner — make the chip exactly the pill's height so they read as one two-tone assembly. (c) Keep the chip exactly as it is in colour and weight (signal red 88%, white bold caps); it is the one timeline label that already works. (d) At rest, inset the done pill ~20 px inside the line end so the line has a visible tail past it, rather than the pill sitting on the terminus. No handle, no rule, no connector — the pill-is-playhead construction stays untouched.

### 4. Ticks — the axis has no axis

**What is ugly and why.** "03:12" and "03:21:30" are bare ~10 px black regular text floating ~35 px below the line with **no tick mark at all** — nothing connects the number to the line it labels, so they read as stray numbers in the wood, not as an axis. Placement compounds it: the left tick sits over a wood-grain knot (at 5× the "0" in "03:12" reads as "D" — the counter fills in at this size), and the right tick straddles the rug/wood seam, half over near-black rug. They are also the only timeline text with no backing of any kind, so they inherit whatever background happens to be behind them. A timeline whose axis labels are unreadable at native scale has no scale.

**Treatment that keeps the Hairline language.** Concept 3 already specifies this: minute ticks, 1 px at 30%. Build it properly: (a) **Real tick marks** — 2 px white/ink vertical ticks 12–16 px long, straddling the line at both ends (and, if cheap, faint minute ticks between). (b) **Labels anchored to their tick** with a 4–6 px gap, not 35 px adrift. (c) **12–13 px semibold**, ink on a small paper pill (the same pill family as the nodes) — or white semibold with a soft shadow where the background is dark rug. A pill per tick is the safer choice: it makes the label background-independent, which is exactly what the wood grain demands. No boxes, no leader lines, no arrows.

### 5. FAULT — small but bold; fix by scale and tracking, not by weight

**What is ugly and why.** At 5× FAULT is actually well-formed bold red caps — the weight is right. The failure is scale and context: 30 px wide × 8 px tall, 112–136 red px total, sitting alone ~60 px below the line centre in a large empty wood field, in the same red as the wash, so at native scale it dissolves into the wash's lower edge and reads as a red smudge. It is the only word that names the fault, and it is the smallest bold thing in the frame.

**Treatment that keeps the Hairline language.** (a) **13–14 px bold red caps with 2–3 px letter-spacing** — tracking is the Apple move for micro-caps and it buys legibility without weight. (b) Centre it under the wash's peak (it already is, roughly — hold that). (c) A faint soft shadow/halo behind it so it separates from the wash edge. Keep it below the line, keep it red, keep it unboxed — Concept 3's placement was right, the size was not.

## What "ugly" means, in design terms (beyond size)

1. **Hierarchy inversion.** The status word (CONFIRMING) out-shouts the primary data (the time); in the mid mirrors the tally (noise, 8 px) is set at nearly the same size as the % (signal). The loudest thing should be the most important thing; on this timeline it is not.
2. **Colour used as text.** State colours at 7–8 px on paper wash out — worst for amber, bad for pale green, survivable only for red. Apple uses colour as a dot, a fill or a glow, and ink for words. Every timeline label currently violates that.
3. **No depth.** There is not one shadow, rim or glow on any timeline label, while the panel above has real depth and rounded corners. The timeline looks *pasted* on the room rather than *placed* in it. This is a large part of what Olly's "ugly" is pointing at: the labels have no material.
4. **High-frequency ground.** The wood grain is a busy, mid-tone, high-contrast background. Small thin bare text cannot win against it; only backing (a pill), weight and shadow can. The fix is material, not more colour.
5. **Scale mismatch with the room.** The panel's smallest text is ~13 px; the timeline's largest is ~11 px. Two type scales in one frame reads as two products. The timeline needs to join the panel's scale, not invent a third one.

## What must NOT be done (language breakers)

These preserve the Hairline language Olly picked. The implementer must not:

- **Reintroduce a bar** — no opaque band, capsule, pill-track or coloured segment behind the line, in any colour or opacity. The line + wash is the track now.
- **Heavy borders** — no 2 px+ outlines on any pill or card; a 1 px white rim at ~60% is the maximum. Outlined pills would read as stickers, not glass.
- **Saturated fills** — no solid red/green/amber pill or card fills. State colour only as a dot, a checkmark disc, or the CONFIRMING chip's 88% red. Never a green-filled node pill.
- **Bold black text on the wash** — the wash is a glow, not a ground; nothing is ever set on it.
- **Extra chrome** — no boxes around ticks, no underlines, no leader lines with arrowheads, no drop-shadows with hard offsets, no bevels or gradients on the pills themselves.
- **All-caps everywhere** — caps only for the status words that already have them (FAULT, CONFIRMING, FIX VERIFIED). Node names and mirror titles stay sentence case.
- **Shrinking the wash to make room** — the wash is the hero and it is now seamless; labels grow into the empty wood *below* the line, not into the wash. Do not narrow the fault span or dim the wash to fit bigger labels.
- **New colours** — stay in the Concept 3 / mission-control palette: paper `#F4EFE6`, ink `#1A1D21`, signal red `#D93A1E`/`#E5484D`, amber `#D98E04`, green `#4CC38A`. No blue, no purple, no new accent.
- **Rotation or tilt** — everything stays screen-parallel. Depth/perspective is a Spatial question, not a legibility fix, and tilting type would destroy readability.
- **A different typeface or a serif/display face** — same family throughout; legibility comes from size, weight and tracking, not a new face.
- **Re-segmenting the wash** — the 32-slot pool is gone for a reason (Loop 10: seams were the whole game). Any label change that needs the wash re-cut is the wrong change.

## Ranked fix list (highest visual impact first)

1. **Node labels — ink text + state dot, 1.6–1.8×, semibold, with lift** (chips ~34–36 px tall, glyphs 12–13 px; stems 2 px ink at 45% with a dot at the line; stem never behind the pill). Fixes the six most illegible words in the frame — the thing Olly actually pointed at. Biggest single legibility gain.
2. **Closing mirrors — shrink to fit + type to 14–16 px + delete the tally in mid.** Fixes the single ugliest object (the mid #2 slab) and unifies mid/done states. Match the FIX VERIFIED pill's type scale.
3. **Clock pill + CONFIRMING — 1.5× pill, 14–15 px semibold time, 6–8 px gap (or equal-height two-tone assembly).** Fixes the hero element's readability and the fused-lozenge look; restores the time as the loudest thing in the assembly.
4. **Ticks — real 2 px tick marks straddling the line + 12–13 px semibold labels in small paper pills, anchored 4–6 px under their tick.** Fixes the orphaned axis; without it the timeline has no readable scale.
5. **FAULT — 13–14 px bold caps with 2–3 px tracking + faint halo.** Smallest change; completes the set so no timeline word is below ~12 px.
6. **Stems (with #1) — 2 px, ink 45%, dot at the line, terminate at the pill edge.** Cheap; do it in the same pass as the node pills.
7. **One shared soft-shadow treatment for all timeline pills/cards** (1 px white 60% rim + FADE fake shadow, ~25% black, 4–6 px down). Consistency is what makes it read as Apple rather than as seven separate fixes.

## What is NOT broken (do not touch)

- **Wash:** seamless in Build 19 — no steps at 2× in the band crop; the Loop 10 Polish blocker is closed. Do not re-cut, re-tint or re-shape it.
- **Hairline:** bright, full-width, high contrast on sofa and wood alike. Do not thicken it further — Olly already asked for thicker once and got it; the line is done.
- **Pill-is-playhead construction:** parenting by construction works; the chip tether holds. Scale it, do not rebuild it.
- **Disc / strip:** disc clear of the wash, strip 0 white px in both frames — held from Loop 10.
- **FIX VERIFIED centre pill:** the reference standard. Copy its treatment outward; do not redesign it.

## Caveats

- Glyph heights are estimates from thresholded bounding boxes (±1 px); chip/card bboxes are direct measurements.
- No clip was judged (frames only, per brief); the chip-flip slide and scrub smoothness are therefore not assessed here.
- The 03:12/03:21:30 tick positions are as measured in the frames; the left tick sits over a wood-grain knot in both frames, which is a property of the room, not of the frame chosen.
- All "Apple" judgements are against Concept 3 Hairline as Olly picked it (thin white line, soft seamless wash, pill as playhead) and the v2 Vision Pro / mission-control palette cited in `CONCEPTS.md` — not against an external Apple spec.
