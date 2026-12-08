# Vision Pro / Spatial UI Kit Overhaul — War-Room Adaptation (Loop 14 Design Sprint)

- **Prompt (Olly, 30 Nov 19:52):** "Do another UI/UX overhaul, this is the vision pro/spatial UI kit design language I want. (Maybe not black)" + reference image `~/workspace/user/files/14543_2_ydxm.jpg`.
- **Status:** the three glass concepts (Shelf / Threads / Baseline, presented 19:16) are **DEAD — superseded, do not build, no pick needed on them**. This overhaul replaces them.
- **Baseline:** Build 21, Loop 13 re-score 36.0/40 (Innovation 9.5, Spatial 8.5 ceiling, Technical 9.0, Polish 9.0).
- **Plates:** `plate-done.png` / `plate-mid.png` — the real Build 21 frames (`b21v-done.png` / `b21v-mid.png`, parent-verified 30 Nov ~19:03, done byte-identical to the coordinator's). All element bboxes were measured from the plates (scipy connected components, per `../glass-concepts/CONCEPTS.md`), not eyeballed.
- **NO implementation code in this sprint — Olly approves the adaptation first.** Renders are `render.py` (PIL) + `variant-*.html` (same geometry, real CSS blur). Nothing was built, no APK, no tests run.

## The reference, precisely

Olly's image is itself a mock of War-Room (it carries our exact content: INC-4815, seed 4815, 87.5%, 64/119/9/8, pay-gw/checkout/inventory, the agent trace). Its structure:

- A large dark-glass hero panel: headline "200 lines → 3 causes" (white, "3 causes" coral), subtitle "INC-4815 · seed 4815 · 03:14–03:16 UTC", NEW INCIDENT / RESET pill buttons top-right, a green status pill.
- Two columns inside: left, a hero #1 card ("#1 Payment gateway timeout") with a big glowing 87.5% ring gauge; right, a collapse histogram card (tally + bar chart + clock + scrubber + service chips) on top and an AGENT — LIVE trace card below.
- A slim vertical icon rail left of the panel (home, search, activity, bell, settings).
- A bottom glass pill bar housing the timeline (03:12 → 03:21:30, red FAULT wash, glass handle), with service chips hanging below it.

**Errors in the reference, corrected in the adaptation (never copied):** "FIX VERIFIED 02:21" → the real 03:21; 6 trace steps → the real 8; "do" in the bottom chips → db. The reference is near-black glass; Olly said "maybe not black" — both variants below are light glass.

## The adaptation — one layout, two tones

The reference's layout maps onto War-Room's real content with no invented numbers. The panel slab keeps its outer bbox (245,645,1895,1565) — no move. Its interior is re-laid-out as the reference's hero panel; the room keeps its geometry and gains the bottom pill bar.

### Variant A — warm paper glass (MAIN, recommended)

Paper `#F4EFE6` tint, ink text, signal red / amber / green accents only — our mission-control palette, now in the reference's language. `variant-a-done.png` + `variant-a-mid.png`.

### Variant B — lighter neutral glass (tone alternative)

Near-white cool tint `#F8F9F8`, same geometry, same text, same accents — closer to visionOS's actual light glass, airier over the dark wood. `variant-b-done.png` (done only — the pick is tone, not layout, so one frame shows it).

**Recommendation: Variant A.** It keeps the palette Olly approved in the v1 redesign (warm paper / ink / signal red) and reads as War-Room, not as a generic light theme. Variant B is the fallback if A reads too warm/heavy over the dark wood floor — the difference is visible in the renders but small, and the build can switch tint in one constant.

## Layout map (all px, measured from the plates)

**Hero panel (slab 245,645,1895,1565, unchanged).** Header row: headline "200 lines → **3 causes**" (60px bold, "3 causes" red) at y700, subtitle "INC-4815 · seed 4815 · 03:14–03:16 UTC" at y778; NEW INCIDENT + RESET as pill buttons top-right (1520–1710 / 1730–1855, y700–750); green "FIX VERIFIED 03:21" pill below them (done only); divider at y860.

- **Left — hero #1 card (285,880,1010,1545).** Header "GRABBED — FIX SELECTED" (done, red) / "TOP CAUSE" (mid, ink). Title "#1 Payment / gateway / timeout" (56px bold, 3 lines). **Ring gauge** centred (830,1245), r105, red arc 87.5% (315°) over an ink 15% track, soft red glow, "87.5%" (42px bold) inside — the share as a gauge, not a number in a corner. Tally "✓ 48 · × 2" (done) / "✓ 12 · × 0" (mid, live evidence at the scrub time) at y1385. Done: "Fix: error rate 61% → 9% in 90s" (the prepared fix, verbatim). Mid: the excluded star witness struck through ("L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s") + **GRAB / REJECT buttons** (y1470–1525). Done has no buttons — the action is complete.
- **Right, top — collapse histogram card (1040,880,1875,1230).** Tally with short labels: "○ 64 kept · ● 119 duplicate · ● 9 stale · ● 8 unrelated". **The histogram is real:** 19 bars, the per-30s log-line counts from `incident-4815.json` over 03:12:00–03:21:30 — [14,13,16,14,29,37,8,5,7,6,4,4,4,4,4,8,8,7,8], sum 200. Bars 4–5 (03:14:00–03:15:00) are red: they carry 25+26 of the bundle's 55 ERROR lines — the fault burst is the spike, not decoration. Clock "03:21:30" (done) / "03:14:18" (mid) + "crossed 3 of 6" / "crossed 2 of 6" + a **mini-scrubber** (ink line, red wash over 03:14–03:20, pill handle at the scrub position) + the three service chips with their real states (done: ✓ pay-gw / ✓ checkout / ✓ inventory; mid: × pay-gw / ! checkout / ○ inventory).
- **Right, bottom — AGENT — LIVE trace card (1040,1250,1875,1545).** Header "AGENT — LIVE" + red dot. **All 8 real steps** (done), 3 rows so far (mid, the rest of the card honestly empty — the rows append as the agent runs). Row text is the real trace (see "Real content" below); clocks are exactly as in Build 21.

**Icon rail (150,800,230,1150).** Slim glass pill left of the panel with exactly three real mappings: **+ NEW INCIDENT**, **↻ RESET**, **pulse = AGENT status** (red live dot while the agent runs). The reference's home / search / bell / settings have no War-Room destination and are NOT pictured — inventing dead navigation to fill a rail would be decoration. The rail duplicates the header buttons (the reference does the same); it is optional chrome — the layout loses nothing if Olly prefers it dropped, and the build can drop it in one deletion.

**Pill bar (140,1635,2130,1725).** The Hairline lives INSIDE it — see "Hairline reconciliation" below. Glass pill, radius 45. Contains: the thin white line (y1685, x153–2092) with its dark underlay, the red wash over 03:14–03:20 (x560–1782), tick marks (x241 / x1997), end pills "03:12" (left) and "03:21:30" (right, mid only — at rest the playhead pill IS the right end label, so the static pill is dropped in done to avoid printing "03:21:30" twice), FAULT (moved inside the bar, under the line at the fault point x1103), and the clock pill as playhead (opaque paper, see the pill rule).

**Room below the bar (unchanged positions).** Node chips hang below the bar on their existing stems (the stems now end at the bar's bottom edge, y1725 — they read as hanging from the bar). The verdict floor hangs from the bar on hairline stems (the Threads language, folded in): #1 at x378, #2/#3 share one column at x1729, done bar at x1103, tally (mid) at x1101. Every box is re-skinned in glass in place — same bboxes, same text. **The connection requirement from Olly's 19:05 feedback is met by construction:** line → pill bar (its housing) → stems → every box; nothing floats free.

## The glass material system (shared by both variants)

visionOS HIG, as built in this SDK:

- **Material:** translucent tint over a blurred backdrop — CSS `backdrop-filter: blur(16px) saturate(1.4)` in the HTML renders; in the build, `UnlitMaterial` with `BlendingMode.TRANSPARENT` + opacity, the same recipe as the existing `GlassPanel`.
- **Opacity ladder (measured in the renders):** hero panel slab 0.92 (A) / 0.90 (B) — the most opaque surface, as in the reference (you cannot see the room through its panel); inner cards 0.55; pill bar 0.68 (A) / 0.62 (B); rail 0.60; mirrors / chips / done bar / tally 0.50–0.55. The ladder is the system: the bigger the surface, the more opaque it reads.
- **Shape:** fully rounded (pill radius on chips/bar/rail, 24px on the inner cards, 40px on the slab).
- **Edge:** 1px white border (rgba(255,255,255,.7)) + 1px top highlight (`inset 0 1px 0 rgba(255,255,255,.85)`).
- **Shadow:** soft drop (`0 8px 24px rgba(0,0,0,.22)`).
- **Text:** ink `#1A1D21` on glass; signal red `#D93A1E` only for the #1 share / GRAB / FAULT / LIVE; amber `#D98E04` for #2/#3 shares; green for verified.
- **CAVEAT — true backdrop blur does NOT exist in PICO SDK 6.2.8** (verified live from `core-6.2.8.aar`: only `VideoBlurConfig`, video-related). Built glass is translucent tint + opacity, a half-step less frosted than the renders, which use real CSS blur. Over dark wood the built glass needs the higher opacities in the ladder above — at 0.50 the bar rendered as a muddy solid, not glass (same lesson as the Shelf sprint).
- **Pill rule (unchanged):** the clock pill IS the playhead and stays opaque paper where it crosses the line. A translucent pill would let the line show through it and the playhead would dissolve — the one place glass is forbidden. Only the CONFIRMING chip beside it goes translucent red.

## Hairline reconciliation (Olly's Loop 10 pick, kept)

The reference's bottom glass pill IS a timeline housing — so the Hairline lives inside it, rather than beside it. Nothing about the Hairline changes: thin white line, red wash behind it, clock pill as playhead, FAULT below the line, node chips hanging below. What changes is only the housing: a frosted glass pill around the line (y1635–1725), which gives the line a visible object to belong to and gives the hanging chips something to hang from. The alternative — keep the Hairline bare and put glass only on the boxes — was rejected: it would leave two visual systems again (a bare line + glass boxes), which is exactly the complaint that started this overhaul. The white line keeps its dark underlay (Build 18's recipe) — the underlay is what makes the white line read on light glass. The tick labels become small glass pills inside the bar at its ends.

## Real content (nothing invented)

- Headline "200 lines → 3 causes"; "INC-4815 · seed 4815 · 03:14–03:16 UTC" (the incident window from the bundle).
- Hero #1 "Payment gateway timeout" 87.5%; ring = the share. Tally done "✓ 48 · × 2", mid "✓ 12 · × 0" (live evidence at the scrub time, from the plates). Fix "error rate 61% → 9% in 90s" (the bundle's one prepared fix, verbatim).
- Histogram: the 19 per-30s counts above, from `incident-4815.json` (200 lines; 55 ERROR, 140 INFO, 5 WARN; services pay-gw 65, checkout 48, db 25, auth 22, inventory 20, shipping 20).
- Trace (done, clocks as in Build 21): 1. 03:21:30 SENSE — Working hypothesis: C1. 2. 03:21:30 PULLED — L055 was C3's evidence, not C1's. C3 reduced to 1.0%. 3. 03:14:00 TESTED — C2's evidence is real but weak: 4 lines, and db stayed ok. 4. 03:14:00 SCRUBBED — Causal order confirms C1: fault started at pay-gw. 5. 03:14:00 TESTED — The spike is real and attributed to C1's patterns. 6. 03:14:00 GRABBED — Root cause: Payment gateway timeout (C1). 7. 03:21:30 VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21. 8. 03:21:30 CONCLUDED — Investigation complete. (Mid: rows 1–3, row 3 stamped 03:14:20 as in the mid plate.)
- Mirrors #1 87.5% / #2 11.5% / #3 1.0%; done bar "FIX VERIFIED — CHECKOUT RECOVERING 03:21" + "200 lines → 1 decision"; tally "✓ 64 · 115 · 9 · 8" (mid).

## What stays vs. what changes

**Stays:** the Hairline timeline (line, wash, pill-as-playhead, node chips + stems, FAULT text); the scorer / collapse / triage logic (frozen files untouched); the room's closing mirrors + done bar + tally (same positions); the 8-step trace content; the headline / subtitle; NEW INCIDENT / RESET (moved to the header, same actions); the panel slab's outer bbox; the root top padding (never below dp(80f)).

**Changes:** the panel interior (two-column hero layout; #1 becomes the hero card with a ring gauge; histogram card with the real 19-bar chart; trace card); the panel's old scrub slider is deleted as a separate row — its function moves to the histogram card's mini-scrubber (same driver, same value); #2/#3 lose their panel cards (they live as room mirrors only — the hero card always shows the current leader with GRAB/REJECT, and rejecting re-ranks via the same scorer, so the interaction is preserved leader-only); FAULT moves inside the pill bar (y1783 → y1709); the bottom pill bar is a new glass entity housing the line; the icon rail is new chrome (3 real slots); every surface is re-skinned in glass on the opacity ladder above.

## Buildability

**BUILDABLE, medium-high effort.** The bulk is the panel interior — a rewrite of `WarRoomPanel.kt`'s layout, not its logic (it reads the same `RoomUiState`: ranking, tally, trace rows, scrub position). The new Compose work is two small Canvas pieces: the ring gauge (arc + glow) and the 19-bar histogram (real data, already in the bundle). The room changes are one new glass box (the pill bar, `GlassPanel` recipe) + four stems (the existing stem primitive) + FAULT repositioned (a constants change). No frozen-file changes are needed.

**Risks, stated plainly:**
1. **Depth stack of the pill bar.** The bar's glass must sit BEHIND the line (z −2.22), the wash (z −2.25) and the pill (z −2.2) — the line/wash/pill render in front of the frosted glass, as drawn. The bar is a new depth plane; the harness's off-plane error at z −2.2+ is 37–59px in Y, so the bar's screen position must be verified live, not trusted from the model.
2. **The disc (sofa button) crosses the bar in this boot.** The bar (y1635–1725) covers the disc's lower half (centre (1102,1614), bottom y1683) — in the renders it reads as the sofa behind frosted glass, which is honest, but the recording boot must be one where the bar is clear of it (the B19 geometry, line y~1291, proves such boots exist; the bar follows the line, so it clears with it).
3. **The hero panel is the most opaque surface.** At 0.92 the slab is nearly solid paper — the glass reads through its border/highlight/shadow, not its backdrop. That matches the reference, but the "frosted" feel lives mostly in the bar, rail and chips. If Olly wants the panel airier, the tint drops to ~0.75 and the old interior must be fully erased first (it is not, in the build, a problem — the build draws the panel, it does not cover an old one).
4. **FAULT contrast (measured, not guessed).** Moving FAULT inside the light pill bar makes the queued contrast problem WORSE: the plate's muted red (192,87,67) measures **1.78:1 on variant A's bar glass (177,160,152)** and **1.69:1 on B (170,156,153)** — down from 2.59:1 on the dark wood. The renders show it at 1.78:1 on purpose (the fix is not pictured). The fix, computed against both measured backgrounds: **#9E1B0F reaches 3.19:1 (A) / 3.03:1 (B)** — the shallowest red that clears 3:1 on both; #8F1D12 (3.55 / 3.37) is the safer margin if the live glass measures darker. Signal red #D93A1E is 1.83:1 on the bar — it does NOT clear the bar and must not be used for FAULT.

## What the renders do NOT show (queued work, not pictured)

The renders change layout + material only. They do not picture the queued Loop 14 items below, which ride with the redesign build unchanged (see "Queued work"). In particular: FAULT is shown at its current 1.78:1 muted red (the #9E1B0F fix is specified, not pictured); the trace clocks are shown as in Build 21 (03:21:30 / 03:14:xx non-monotonic — the coherence fix is not pictured); the disc overlaps the bar in this boot, as in Build 21 (boot geometry, not a build defect).

## Queued work — the original Loop 14 scope (QUEUED, not cancelled)

The Loop 14 build scope rides with the redesign build once Olly approves the adaptation. Per-item verdicts against this overhaul:

1. **FAULT contrast to ≥3:1** — CHANGED by the overhaul (the background is now the bar's glass, not dark wood). The old 2.59:1 number does not transfer. Fix: **#9E1B0F** (3.19:1 A / 3.03:1 B, measured in the renders); #8F1D12 if the live glass measures darker. The paper halo is irrelevant on glass.
2. **The done panel's #1 card back to full visibility WITHOUT losing the trace** — **RESOLVED BY THE LAYOUT, not by a reflow.** The hero #1 card IS the #1 card: it is the left column (285,880,1010,1545), fully visible by construction, and the 8-row trace lives in its own card beside it — nothing is below the fold. The build must verify the hero card's content fits above the slab's bottom edge (y1565) in the done frame.
3. **V-depth experiment for the garble** (Technical 9.5 gate): one isolation build slot — render the done-frame CollapseMirror at the mid-run transform (0, 0.40, −2.2) instead of (0, 0.30, −3.0). *Not invalidated: the collapse mirror is mid-run only, hidden on verify; the overhaul does not move it. Full research in `loop-12/garble-research.md`.*
4. **Trim the clip opening** (recording discipline — start after the agent has begun, ~8–10s in, or trim ~3s in post; the opening is the app's FRESH state, ~2–2.7s). *Not invalidated.*
5. **Clock coherence:** stamp trace steps with the investigation time they concern, not the scrub cursor at append time. *Not invalidated: the trace lives in its own card; no layout change touches it. The renders show Build 21's clocks.*
6. **Left tick mark's remaining ~21px** (Loop 13: left mark centre 241.5 vs label centre 220). *Changed in measurement, not in substance: the tick labels are now glass pills inside the bar, so the fix must be re-measured against the bar's label positions — the old 241.5/220 numbers do not transfer. The tick-mark formula itself is untouched.*
7. **Two doc nits** (`RoomUiState.kt:1126–1128` pill-starts-REST comment; `:249` and `:385` reset/re-roll land at `axisEnd`). *Not invalidated.*
8. **Recording-boot check on both axes:** the verification must be recorded in a boot where the timeline is visible AND the disc is clear; record the geometry (line y, panel bounds, disc bottom y). *Extended by the overhaul: the boot check must ALSO confirm the pill bar is clear of the disc (the bar follows the line, so it clears with it — B19 geometry proves such boots exist).*

## Files

- `OVERHAUL.md` (this file)
- `variant-a-done.png` (md5 `2550bc99f7edd8bc5392c36fe0a88e3a`) + `variant-a-done.html` — warm paper glass, done
- `variant-a-mid.png` (md5 `ea5ed0c9002714b20a87f3549a035fd4`) + `variant-a-mid.html` — warm paper glass, mid (03:14:18, CONFIRMING)
- `variant-b-done.png` (md5 `3ed758690d972c70137fa35264cad973`) + `variant-b-done.html` — lighter neutral glass, done
- `plate-done.png` / `plate-mid.png` — clean plates (copies of `b21v-done.png` / `b21v-mid.png`)
- `render.py` — the PIL render script (single source of truth for the PNGs; re-run to regenerate)
- `gen_html.py` — generates the three HTML files from the same layout constants as `render.py`

## Render method (honest)

The PNGs were rendered with PIL (`render.py`), not screenshotted from a browser: each glass element is a Gaussian-blurred crop of the underlying plate blended with the tint, plus a soft drop shadow, 1px border and top highlight; text is redrawn in DejaVu Sans (Noto Sans on this VM lacks ✓ U+2713, → U+2192 and ○ U+25CB — verified against the font cmap, which is why the first pass of the earlier sprint showed tofu boxes; "×" U+00D7 is used for the contradict mark). The `.html` files reproduce the same geometry with real CSS `backdrop-filter` blur and are the interactive render sources (validated well-formed, all absolute positions in-frame, 19 histogram bars, 8/3 trace rows). The PNGs are therefore a simulation of the built glass, not a screenshot of the build — and the built glass will be a half-step less frosted than either, per the caveat above. No code was written, no APK built, no tests run in this sprint.
