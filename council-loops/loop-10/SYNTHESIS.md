# Loop 10 — Re-score Synthesis (Build 18, Hairline fix round)

- **Build judged:** 18 (fix round), APK md5 `85e18cfa1127c62e6c84cd2b5fb3ab3d`, 13,157,560 bytes, 147/147 tests (claimed)
- **Judges:** four fresh judges (none from Loops 1–9 or any timeline panel) — Innovation, Spatial, Technical, Polish, each scoring ONLY their own criterion
- **Frames judged:** `b18-mid.png` (agent at 03:14:18, crossed 2 of 6, C1 87.5% ✓12 · ✕0, L055 excluded, AgentLiveStrip steps 2–3, cursor "CONFIRMING") and `b18-done.png` (agent completed: FIX VERIFIED 03:21, C1 GRABBED — FIX SELECTED 87.5%, RESET visible, closing frame "FIX VERIFIED — CHECKOUT RECOVERING 03:21", "200 lines → 1 decision", AgentLiveStrip steps 7–8), compared against `b17-mid.png` / `b17-done.png`
- **Clip judged:** `b18f1-glide.mp4` (39.35 s, 20,910,084 bytes, 769 frames, h264 2160×2158) — the Innovation judge tracked the pill frame-by-frame (157/157 frames detected); the Technical judge sampled at 4 fps whole-clip and 20 fps across the two suspicious windows; the Spatial judge sampled at 1 fps with 10 fps across both glides; the Polish judge tracked pill-only at 10 fps
- **Method:** every judge read the frames directly (2160×2158 native) and pixel-measured every geometric claim independently (PIL/numpy); all four md5-verified the APK copy. No code or implementation-note claim was taken on trust; code claims cite file + line.

## Scores — 35.0/40 by composition; judge-carried totals 34.5–35.0

| Criterion | Loop 9 | **Loop 10** |
|---|---|---|
| Innovation | 9.0 | **9.0** (hold) — **9/10 MET** |
| Spatial | 8.0 | **8.5** (+0.5) — ceiling revised |
| Technical | 9.0 | **9.0** (hold) — **9/10 MET** |
| Polish | 8.5 | **8.5** (hold) |
| **Total** | **34.5** | **35.0 by composition; carried 34.5–35.0** |

**Stopping condition (9/10 everywhere) NOT met on two criteria.** Innovation and Technical hold their 9.0. Spatial rises to 8.5 and its ceiling is revised upward (see below). Polish holds at 8.5 with 9 achievable as one fix. The composition total (35.0) is the sum of the four binding criterion scores; the judges' carried totals are the conservative reading — 34.5 by three judges (each carrying the other three at Loop 9 values), 35.0 by the Spatial judge (which carried all four at Loop 10 values). The Spatial judge's parenthetical "(Composition, if the other three hold at Loop 9: 35.5/40)" is arithmetically wrong — Loop 9 values (9.0 + 9.0 + 8.5) plus Spatial 8.5 is 35.0, not 35.5.

## Headline — the hairline is real, the playhead is one assembly at last, and the wash seams are the whole game now

Build 18 is the first build where Olly's own design direction lands live — he picked Concept 3 Hairline and asked for a thicker, white line — and all four judges independently pixel-measured the same convergent facts:

- **Hairline LANDED, genuinely Apple in restraint.** The bar is gone: band red px 85,533 in B17 → 1,489 (Innovation). A white line, 6 px core at y1685–1690, runs the full width — bright run x150–2051 mid / x150–2085 done (Technical; Spatial: done one continuous run x149–2087, mid interrupted by the pill/chip, longest run x711–2052). Contrast is stronger than the note's +86–125: +116–155 by Innovation's windows, +100–150 by Polish's, +107 on the light sofa and +150 on dark wood; the note's −22 at x=2000 is wrong — Polish measures +148 there. The line reads on light sofa and dark wood alike.
- **Playhead parented at last — by construction, not by offset.** The pill IS the playhead (opaque paper #F4EFE6, centred on the line, occluding it) and the CONFIRMING chip is tethered to its edge: pill paper x582–633, chip strict-red x641–713, 8 px gap to the chip's red text (Spatial, Innovation) — the chip itself touches the pill's edge (Polish: 0 gap between the elements). The 83 px untethered gaps of Loop 9 are gone. The chip side-flips across the midpoint in the clip. Done pill x2036–2085, centre 2060.5. Rule / handle / zone divider are deleted — the rest-rule-hang defect vanishes by construction (0 px dark run below the line at the rest x).
- **Smooth scrub PROVEN, teleport gone.** The re-target is a smooth monotonic ramp: pill 973→2060/2061 over clip t≈17–22.8 s, steps 44–80 px/0.25 s (Innovation) / max 72 px/0.1 s (Polish). The fast TestRival glide is continuous (max 139–140 px/0.1 s). Loop 9's +612.5 px teleport is gone. The clip opens inside the incident (frame 1: panel + PAGER + RUN INVESTIGATION, no STAGE SPIKE panel).
- **Disc off the face, held.** Grey 138–152 in its bbox: 1530–1538/2860 across methods (method noise), 0 grey inside the wash band, in both frames. The bbox holds 2860 px (52×55), not 2754. The disc still exists on the sofa above the line, clear of the wash.
- **Held from Loop 9:** strip 0 white px in both frames; C1 card restored (GRAB + REJECT visible in mid, ✓48 · ✕2 + evidence line in done); FAULT 112 red px in both frames (all four judges agree exactly); all six node chips single-line with no slicing (Polish verified at 5×); AgentLiveStrip steps 2–3 mid / 7–8 done above the fold; closing #1 "#1 Payment gateway timeout 87.5%" legible.
- **Fix round verified:** closing #2/#3 use `CauseMirrorDimmed` once verified (title + share only) — legible 2-line cards, no tally, no slicing. But they are smaller than the note claims: ~37–42 px tall (Technical ~37–40, Polish 37–42), glyphs ~9–10 px — not "~45–55 px" / "~10–12 px". The code comment "~90 px" (`WarRoomRoom.kt:322`) is stale. Word counts hold: Polish hand-counted mid 30 (with CONFIRMING), verified 35, every word legible — the note's 31 rest / 30 CONFIRMING / 35 verified stands.

## Still broken (convergent)

- **Wash slot seams — the single biggest remaining defect, named by all four judges, and now the only thing standing between Polish 8.5 and 9.** The 32-slot stepped pool reads as vertical divisions at normal scale in the mid frame (Innovation: step edges |Δ|>10 at ~58 px spacing, FFT period 58.8 px; Spatial: ~6.6 R−G units folded at the 39 px slot period; Polish: FFT period 29.3 px, p95 banding ±11 on base 59, a hard top edge R−G 1→59 over ~10 px, and a stepped right end, the 41-plateau) — against the picked concept's promise of "no hard edges anywhere". One disagreement of degree: Technical's 1× column profile was flat ("subtle at 1×" is the accurate framing by its measure) but it confirmed the seams visually at 2×. Three of four find them perceptible at native scale. The seams are structural (one shared mesh per slot), not a placement error.
- **One genuine pop remains in the clip.** Innovation found a +92 px single-frame jump at t≈13.07→13.12 s (544 stable for 14 frames → 636, visually confirmed frame-to-frame; the note doesn't mention it). Polish adds the chip's side-flip at the midpoint as a real one-frame pop (cosmetic nit). Technical's +130/−141/+99 jumps are detector artefacts (the paper frontier chip appearing beside the pill — proven at 20 fps), and its −77 step at t=8.10 is encoder frame duplication (frames byte-identical). The t=18.75 "dip" in a pill+chip track is an artefact of the side-flip (the pill itself is monotonic).
- **Closing title "#" tight to the left edge** (4–8 px from the card edge, Polish; ~6 px, note) — legible, not clipped, but tight-looking against the wood. Present in Build 18's #1 too.
- **Mid-frame #2/#3 mirrors still show the tally in small text** (unchanged from Build 18).
- **Harness debt, new and old.** Absolute pill-x error is ~84–117 px by Technical's definitions, not the note's ~71 px — the horizontal calibration is now the suspect one (vertical was refit this loop: H=1170.0, S=30.92, residuals max 15 px, pinned by a new test). The harness 0.12 m closing-mirror model overestimates the real ~37 px card by more than 2×. `smoothScrubTo` is a linear ramp, not eased.
- **Unmoved:** the mirror garble mechanism is still unexplained (symptom-only, `WarRoomRoom.kt:198–201`); Loop 5 leftovers unmoved (3 generator templates, rotation tests drive pause/cancel directly, tap hook unchanged); stale header doc (`WarRoomRoom.kt:64–72`).
- **No new conceptual execution this loop** (Innovation): the investigation itself is unchanged — same trace, still below the fold, no live rival-elimination display.
- **147 @Test annotations counted; the pass is unverified as a run** (all four judges note the same caveat, as in every loop).

## Corrections to the brief and the note (all four judges, independently)

1. **Done wash is NOT fainter — proven four ways.** Technical: red-excess px 52,557 mid vs 52,763 done. Spatial: per-bin R−G profiles pixel-identical (mean 46.6 vs 46.0, median 58 both). Innovation: red-excess mean 34.93 mid vs 34.90 done, profiles identical to 0.1. Polish: pixel-identical R−G profiles. The parent's 687-vs-1609 red-ish count is a threshold artefact of the CONFIRMING chip's presence in mid (721 strict-red px in mid, 0 in done — Spatial; Polish reproduced 1676 vs 687, and 972 vs 0 at a stricter threshold). **Do not repeat the faintness claim.**
2. **Disc denominator is 2860, not 2754** (bbox 52×55); the 1530–1538 counts match.
3. **Closing cards are ~37–42 px tall, glyphs ~9–10 px** — not "~45–55 px" / "~10–12 px".
4. **Harness pill-x error is ~84–117 px**, not ~71 px.
5. **The note's "largest single-frame jump 167 px at t=7.5 s" is a per-0.25 s sample step, not a per-video-frame jump** (native max −102 px, continuous — Innovation).
6. **Line contrast is stronger than the note's +86–125** (+116–155 Innovation, +100–150 Polish; x=2000 is +148, not −22).
7. **Mid-frame md5 differs from the note's copy** (liveness, expected); done md5 matches.
8. **Innovation judge could not source-verify code symbols in this VM** (no `.kt` containing them under `pico-space-program/` or `pico-mac` — the source lives on the Mac); its code claims rest on the note, its render claims are its own measurement. The Technical judge did verify code with file/line cites, so the code verification stands; this is a judge search-path caveat, not a build finding.

## 9/10 achievability

- **Innovation 9.0 — MET and HELD.** Beyond 9 (the 9.5 path, all achievable on this architecture): a seamless wash + glided dwell re-targets + one new investigative surface (full trace visible, or a live rival-elimination display). Loop 9's two named conditions for beyond-9 are met in their strongest form (glided re-target, tethered playhead); the third (new conceptual execution) was not attempted.
- **Spatial 8.5 — ceiling REVISED, not overturned.** Loop 9 said 9 was not achievable and the ceiling was 8.0. The hairline lifts the achievable ceiling to **8.5**: both of Loop 9's 8.5 conditions are met (playhead parented, readable closing mirrors), and the bar's ~138,000 px of room occlusion is gone. But **9 is still NOT met**: the line is still screen-parallel with no vanishing point / floor contact / contact shadow, the cards are still billboards, the room is still stock with the wash as its only incident mark. The cheapest spatial point on the board is fixing the wash seams (a single gradient wash, not the 32-slot pool).
- **Technical 9.0 — MET and HELD.** Loop 9's hold-9 condition (harness vertical recalibration) is done and tested; the playhead is parented by construction; the Loop 9 teleport is gone. It does not rise to 9.5: the garble is still unexplained, Loop 5 leftovers are unmoved, and new harness debt appears (horizontal calibration suspect, mirror model overestimates by >2×).
- **Polish 8.5 — achievable as one fix.** Loop 9's four 9-path items are all met (three fully, one in effect): playhead parented, node chips single-line, squeezed done bar gone, rest rule deleted. What blocks 9 is exactly one visible defect in the hero element: the segmented wash. Fix it — replace the 32-slot stepped pool with a single FADE gradient plane, or smooth adjacent-slot deltas to <2–3 R−G units — a mesh/material change, no layout work — and 9 is in reach. Everything else is a cosmetic nit (the "#" margin, the chip side-flip pop).

**Highest-leverage next fix (convergent):** replace the 32-slot stepped wash pool with a single seamless FADE gradient wash — it is the one visible glitch in the hero element, named by all four judges, and the only thing standing between Polish 8.5 and 9. Second: glide the dwell re-targets (the +92 px pop at t≈13.1 s) and soften the chip side-flip. Third: re-derive the harness horizontal calibration from live line ends.

## Files

- `SYNTHESIS.md` (this file)
- `judge-innovation.md` — 9.0, carried 34.5
- `judge-spatial.md` — 8.5, carried 35.0
- `judge-technical.md` — 9.0, carried 34.5
- `judge-polish.md` — 8.5, carried 34.5
- `scratch/` and `scratch-clip/` — Technical judge's clip frame extracts (157 frames at 4 fps + 62 at 20 fps in the two suspicious windows)

## Judge-process caveats

- The Technical judge's run recorded one failed exec (exit 1) and one killed process (sigterm); the Spatial judge's run one failed exec (exit 1); the Innovation judge's run one killed process (sigterm); the Polish judge's run four failed execs (exit 228 ×2, exit 1 ×2). All four reports are complete and internally consistent — these are judge-tooling artefacts (frame-extraction plumbing), not build defects.
