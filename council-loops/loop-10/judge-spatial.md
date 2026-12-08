# Loop 10 — Spatial judge (Build 18, Hairline)

- **Build judged:** 18 (fix round), APK md5 `85e18cfa1127c62e6c84cd2b5fb3ab3d` — **verified by this judge** (`md5sum`, 13,157,560 bytes, matches the note and the brief). First loop in which the Spatial judge verified the binary.
- **Judge:** fresh Spatial judge (no earlier loop judged)
- **Frames judged:** `b18-mid.png` (agent at 03:14:18) and `b18-done.png` (FIX VERIFIED 03:21), both 2160×2158, compared against `b17-mid.png` / `b17-done.png`; plus `b18f1-glide.mp4` (39.35 s, 769 frames, 2160×2158, h264) — pill tracked at 2 fps whole clip and 10 fps across both glides.
- **Method:** every geometric claim below was pixel-measured independently with PIL/numpy. No parent/note number was taken on trust. Thresholds stated with each measurement. Frames also read visually at native scale and from enlarged crops.

## Score: Spatial 8.5 / 10

**Carried total: 35.0 / 40** — Innovation 9.0 (carried from Loop 9), **Spatial 8.5**, Technical 9.0 (carried), Polish 8.5 (carried). Binding score is Spatial only; the other three are carried unchanged, not re-judged. (Composition, if the other three hold at Loop 9: 35.5/40.)

## Verdict in one paragraph

The hairline changes the ceiling — but only by half a point. Loop 9's two conditions for 8.5 are both met decisively: the playhead is finally one travelling assembly (the pill *is* the playhead, the CONFIRMING chip tethered 8 px off its edge, gliding as one with no teleport), and the closing mirrors are readable 2-line cards. The bar's ~138,000 px of room occlusion is gone, the room shows through where the bar used to be, and the wash gives the fault span a soft spatial presence with feathered ends. That is a genuine change in kind, not a patch — and it is exactly what 8.5 means. **9/10 is NOT met, and Loop 9's ceiling assessment is revised, not overturned: the achievable ceiling on this architecture is now 8.5, not 8.0 — but 9 still needs the room rebuild.** The line is still screen-parallel with no vanishing point, no floor contact and no contact shadow; the floor cards are still screen-parallel billboards (readable now, but billboards); the backdrop is still the stock living room, and the wash is the only incident mark on it; and the wash carries a visible defect of its own — regular vertical slot seams, perceptible at native scale. A 9/10 key frame has no visible glitch; these frames have one, plus a floating line.

## 1. The line — landed, bright, full-width, and the room shows through

Bright = all channels >200, rows y1660–1720, x90–2090:

| | Mid (03:14:18) | Done (03:21:30) |
|---|---|---|
| Line core rows | y1685–1690 (6 px) | y1685–1690 (6 px) |
| Bright px per core row | 1828–1836 | 1921–1939 |
| Longest continuous bright run | x711–2052 (1340 px) | x149–2087 (1939 px) |

The mid run starts at x711, not x150, because the pill (x582–633) and the CONFIRMING chip (x641–713) occlude the line there — the line itself reaches the left end (1828 bright px/row). The parent's "x150–2051 mid" is the full extent including the occluded span; the continuous-run reading is x711–2052. Done is one unbroken run, x149–2087. The line is white, ~6 px, dead straight, and — the spatial point — it occludes ~12,000 px where the B17 bar occluded ~138,000 px (70 × 1970). The cushion weave and the wood table show through on both sides of it. The timeline now whispers; the room does the talking, as Concept 3 intended. Olly's modification (thicker than the concept's 2 px, white) is what makes it hold at this scale: a 2 px ink line would have vanished on the cushion.

## 2. The wash — real spatial presence, feathered ends, visible slot seams

Wash measured by red-dominance (R−G) in the fault span x531–1774:

- **Extent:** y1650–1705 (~55 px tall, straddling the line, slightly top-heavy: ~35 px above, ~15 px below). Mean R−G in the fault span 58–64 across x590–1690, feathering to ~24 at x1690–1790 and ~12 at x490–590. No hard edges anywhere — the feathered ends the note claims are real.
- **Presence:** the wash reads, at native scale, as a soft red glow behind the line across the fault span — a region in the room, not a painted rectangle. It is the only mark the incident leaves on the room itself.
- **Seams — CONFIRMED, visible at native scale.** The enlarged wash crop (x500–1800, y1580–1760) shows regular vertical divisions across the whole fault span, roughly every ~39 px (32 slots over 1243 px). Quantified: folding the per-x R−G profile at the 39 px slot period gives a 6.6-unit swing (58.6–65.2); there are no deep dips (no local minima deeper than 4 below neighbours). So the seams are low-amplitude banding, not hard lines — but they are perceptible in the still at normal scale, and they read as a row of red tiles rather than one soft glow. This is the one visible glitch in the key frames, and it is structural (one shared mesh per slot, per the note) — not fixable by tuning opacity.
- **Disc clearance:** grey 138–152 in the disc bbox 1077–1128 × 1587–1641: **1538/2860 in both frames**, disc y1588–1637, centre ≈ (1103, 1612). Grey strictly inside the wash band (y1650–1740) at the disc's x-range: **0 in both frames**. The disc sits above the wash on the sofa with a clear gap, and the crop shows it unambiguously as a grey button with a white centre dot on cushion weave. It still draws the eye — the largest grey object in the lower frame, directly above FAULT — but it reads as furniture now, not as a timeline defect.

## 3. The wash does NOT fade in the done frame — correcting the parent's count

The parent's "687 vs 1609 red-ish px" (mid vs done) is a threshold artefact, and I do **not** repeat it as a finding. Measured properly:

| | Mid | Done |
|---|---|---|
| Mean R−G, wash rows y1655–1705, fault span | 46.6 | 46.0 |
| Median R−G, same | 58.0 | 58.0 |
| Median R, same | 132 | 132 |
| Per-10px-bin R−G profile, x600–1700 | identical to done, bin for bin | identical to mid, bin for bin |

The wash is pixel-identical between the two frames. The redish-count gap is fully explained by the red CONFIRMING chip: strict red (R>180, R−G>100) gives **721 px at x641–713, y1686–1702 in mid and 0 in done** — the chip sits on the line in mid and is gone once verified, and the pill sits at rest (x2035–2087) outside the fault span in done. The note's "wash fainter in done" is wrong; the wash is unchanged. (Also corrected: the note's "1538/2754" — the disc bbox is 52 × 55 = **2860** px, not 2754; the 1538 count itself matches exactly.)

## 4. Playhead — one travelling assembly at last (Loop 9's 8.5 condition 1: MET)

- **Mid:** pill paper (R>230, G>225, B>210) x582–633, y1684–1703 — centred on the line (y1685–1690), occluding it. Strict-red CONFIRMING chip x641–713, y1686–1702: **8 px gap** off the pill's right edge, vertically centred on the line. Two pieces, touching, travelling together — exactly Concept 3's "no rule, no handle, no connector needed".
- **Done:** pill x2035–2087, y1684–1703 (rest); no strict-red px near the line; right tick "03:21:30" legible clear of the pill.
- **Position check:** at 03:14:18 the pill centre (~607) sits ~24% along the line (x150–2085) — and 03:14:18 is 138 s into the 570 s 03:12–03:21:30 span, i.e. 24%. The pill's screen position matches the time mapping. (The harness's absolute pill-x being ~71 px off at mid-scrub is a harness-calibration matter, not a render defect — the render is right.)
- **Rest rule: GONE.** 0 dark (<30) px in y1700–1780 at x2040–2090 in both frames. The Loop 9 hang defect vanishes by construction.
- **FAULT:** 112 red px in both frames, y1751–1758 (~8 px glyphs), small red capitals below the line. Exact match with the note.
- **Strip:** 0 white px in the old strip region (1053–1136 × 1703–1719) in both frames. Held.

## 5. The glide clip — smooth ramps, NO teleport, opens inside the incident

`b18f1-glide.mp4`: 39.35 s, 769 frames, 2160×2158, h264. Pill tracked by paper-bright run at the line rows:

- **Opens inside the incident — Loop 9's presentation wart is FIXED.** Frame 1 (t=0) shows the control panel mid-incident ("200 lines → 3 causes", PAGER — INC-4815, "7 lines", RUN INVESTIGATION) with the hairline, wash, disc and nodes below. No STAGE SPIKE debug panel anywhere in the opening seconds.
- **Re-target glide (t=16.7–22.8 s): smooth ramp, NO teleport.** Pill 561 → 2060, monotonic, max single 0.1 s step **70 px** (t=17.6), typical 10–40 px/frame, then holds at rest (2060). B17's +612.5 px single-frame jump is gone.
- **Fast TestRival glide (t=4.8–8.3 s): continuous ramp.** Pill 2039 → 611, monotonic, max single 0.1 s step **139 px** (t=7.6) — fast, but the positions either side are intermediate (881 → 821 → 781 → 751 → 669), so it is a fast glide, not a vanish-and-reappear. No step anywhere near 600 px. (My max-step figures differ slightly from the coordinator's 167 px because the detector sometimes merges pill + chip; the conclusion — no teleport — agrees.)
- **Slow scrub (t=9.5–12.5 s):** ~10 px/0.5 s drift while the agent tests rivals; pill + chip hold together throughout.
- The pill is detected in every sampled frame (2 fps whole clip, 10 fps across both glides); the line, wash, ticks and nodes stay legible throughout. The disc reads as a cushion button at every sampled second.

## 6. Nodes and closing mirrors (Loop 9's 8.5 condition 2: MET)

- **Nodes — single line, no slicing.** All six visible in both frames (pay-gw, checkout staggered below, inventory, auth, db, shipping), each a small glass dot on a 2 dp hairline stem with a one-line name label. Verified visually from the enlarged nodes crop (x480–2100, y1730–1920): no second line, nothing cut at a chip edge. The Loop 9 fix option "drop the second lines" was taken, and it works — the state word lives in the control panel chain row instead.
- **Closing mirrors, done — 2-line dimmed cards, legible, no tally, no slicing.** #2 "Database connection pool exhausted / 11.5%" and #3 "Bad deploy v2.14.3 / 1.0%" verified from 2× crops: title + share only, ~10 px glyphs, fully legible at native scale. #1 "#1 Payment gateway timeout / 87.5%" legible in the full frame. Measured bright cores: #2 x1638–1819, y1856–1892 (37 px); #3 x1677–1780, y1954–1991 (104 × 38 px); FIX VERIFIED pill x915–1291, y1865–1915 (51 px, matching Loop 9's B17 measurement). The dimmed cards blend with the wood at brightness thresholds, so full card extents are reported from the crops, not segmentation. The Loop 9 done-bar wart (655 × 37 px, ~5 px glyphs) is gone.
- **Mid mirrors — unchanged, tally still in small text.** Mid #2 x117–918 and #3 x1291–2092, y1954–2017 (802 × 56–64 px), CauseMirror with tally — as the parent states. Not a spatial regression; the mid tally was not part of this loop's fix.
- **Ticks:** "03:12" left (80 dark px in its window) and "03:21:30" right, both legible in both frames, clear of the pill at rest.

## 7. What is still broken — and why 9 is not met

- **Wash slot seams (§2).** Visible banding across the fault span at native scale. Small, but it is the one visible glitch in the key frames, and it is structural to the 32-slot pool.
- **The line still floats.** Screen-parallel, constant 6 px, no vanishing point, no floor contact, no contact shadow. It crosses from cushion to wood table with no acknowledgement of the surface change, and both ends stop in mid-air over rug/wood. As a hairline this reads far better than the bar did — a string in the room rather than a billboard — but it is still not *in* the room's perspective.
- **Floor cards are still billboards.** Readable now, but screen-parallel, flat, facing the camera. The closing stack staggers vertically (a depth cue of sorts), but there is no floor-plane perspective.
- **The room still doesn't know an incident happened.** Same stock living room; the wash is the only incident mark on the room, and it is confined to the timeline band. No envelopment, nothing outside the frontal cone.
- **The disc still competes.** It is furniture now, not a defect — but a large grey circle directly above FAULT remains the most prominent grey object in the lower frame.

None of these is a patch-level change, which is the point: Loop 9's 9-requirements were envelopment + incident-specific backdrop + true floor-plane perspective + a parented playhead. Only the last has moved. The hairline moved the ceiling from 8.0 to 8.5 by changing the timeline's relationship to the room (occlusion → line); it did not change the room's relationship to the incident. **9 remains not achievable on this architecture.**

## Corrections to the brief / implementation note

1. **Wash does NOT fade in done** (§3). Mean/median R−G and per-bin profiles are identical between frames. The 687-vs-1609 redish count is the CONFIRMING chip (721 strict-red px in mid, 0 in done), not a wash change.
2. **Disc denominator is 2860, not 2754** (bbox 1077–1128 × 1587–1641 = 52 × 55). Count 1538/2860 both frames — the count matches, the note's denominator is wrong.
3. **Mid line run:** longest continuous bright run x711–2052 (pill + chip occlude x582–713); the line reaches x~150 on the left but is interrupted there. Done is one run, x149–2087.
4. **Wash seams quantified:** ~6.6 R−G units folded at the 39 px slot period, no deep dips — subtle banding, visible at native scale in the crop, not hard seams.
5. **Confirmed as stated:** APK md5 + 13,157,560 bytes (verified by this judge); line core y1685–1690, 6 px; FAULT 112 red px both frames; rest rule 0 dark px; strip 0 white px; disc 0 grey in wash band; pill/chip tether (8 px gap); nodes single-line; closing mirrors 2-line, no tally, no slicing; clip opens inside the incident; re-target is a smooth ramp with no teleport; mid #2/#3 mirrors still show the tally in small text.
6. **"147/147 tests pass" is the implementation note's claim; no judge executed the suite.** Same caveat as every prior loop; the Spatial score does not rest on it.

## What would be needed

- **For 9 (not on this architecture):** a room rebuild — envelopment (something outside the frontal cone), an incident-specific backdrop (the room reacting to the incident, not just the timeline), true floor-plane perspective for the line and cards (vanishing point, floor contact, contact shadow), and a wash without slot seams (a single soft gradient, not a 32-slot pool). The hairline proved the timeline can be quiet; the next step is the room being a place, not a backdrop.
- **Cheapest spatial point on the board:** fix the wash seams (one gradient wash instead of stepped slots). It is the only visible glitch left in the key frames, and removing it is what the frames need most — more than any further line or card work.
