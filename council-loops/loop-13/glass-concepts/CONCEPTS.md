# Glass Concepts — Connecting Every Room Element to the Timeline (Loop 14 Design Sprint)

- **Prompt (Olly, 30 Nov 19:05):** "I don't like the random disjointed event boxes, they don't appear to connect or relate to the timeline in any way. Also make everything adhere to the apple glass design language (i.e. slight translucency, etc)."
- **Baseline:** Build 21, Loop 13 re-score 36.0/40 (Innovation 9.5, Spatial 8.5 ceiling, Technical 9.0, Polish 9.0).
- **Plates:** `plate-done.png` / `plate-mid.png` — the real Build 21 frames (`b21v-done.png` / `b21v-mid.png`, parent-verified 30 Nov ~19:03, done byte-identical to the coordinator's). All element bboxes were measured from the plates (scipy connected components), not eyeballed: line y1685; disc centre (1102, 1614), bottom y1683; FAULT x1135–1180, y1783–1793; closing mirrors #1 (273–483, 1814–1866), #2 (1602–1856, 1850–1898), #3 (1655–1802, 1949–1997); done bar (915–1291, 1865–1914); tally pill, mid only (1042–1160, 1894–1917); node chips pay-gw (513–577, 1753–1773), checkout (507–583, 1820–1839), inventory (910–988, 1753–1773), auth (1755–1797, 1747–1763), db (1872–1904, 1747–1763), shipping (1967–2035, 1747–1763); panel slab (245–1895, 645–1565); panel slider track centre y1140, x300–1800.
- **The timeline itself stays Hairline** (Olly's pick, Loop 10). The glass work is about the boxes, cards, chips and panel around it. No timeline geometry changes in any concept.
- **NO implementation code in this sprint — Olly picks first.** Renders are `render.py` (PIL) + `concept-N.html` (same geometry, real CSS blur). Nothing was built, no APK, no tests run.

## The complaint, precisely

The room has two visual systems that do not talk to each other. The timeline (hairline + wash + pill at y1685) is one object. Below it, at y1814–2015, sit the verdict floor: closing mirrors #1/#2/#3, the done bar, and (mid-run) the tally pill — five boxes at three different x positions, three different y positions, three different sizes, with no shared baseline, no stems, and no visible thread to the line. Only the node chips connect (they hang from the line on 2dp stems). The control panel is a third system: a big frosted slab upper-left, connected to the timeline only through its scrub slider. The renders below give every box a visible tie to the line, and put every box in one material.

## The glass material system (shared by all three concepts)

visionOS HIG, as built in this SDK:

- **Material:** translucent warm-paper tint over a blurred backdrop — CSS `backdrop-filter: blur(16px) saturate(1.4)` in the renders; in the build, `UnlitMaterial` with `BlendingMode.TRANSPARENT` + opacity, the same recipe as the existing `GlassPanel`.
- **Shape:** fully rounded corners (pill radius on chips, 12px on cards, 28px on the shelf, 40px on the panel).
- **Edge:** 1px white border (rgba(255,255,255,.7)) + 1px top highlight (`inset 0 1px 0 rgba(255,255,255,.85)`).
- **Shadow:** soft drop (`0 8px 24px rgba(0,0,0,.22)`); the shelf gets a deeper one (`0 12px 32px`).
- **Text:** ink `#1A1D21` on glass; signal red `#D93A1E` only for the #1 share / GRAB / FAULT; amber `#D98E04` for #2/#3 shares; green for the verified bar.
- **CAVEAT — true backdrop blur does NOT exist in PICO SDK 6.2.8** (verified live from `core-6.2.8.aar`: only `VideoBlurConfig`, video-related). Built glass is translucent tint + opacity, a half-step less frosted than the renders, which use real CSS blur. The renders are therefore slightly more frosted than the build will be. Over dark wood the built glass needs a higher paper opacity to read as paper at all — the shelf render already uses 0.70 tint for exactly this reason (at 0.50 it rendered as a muddy solid tray, not glass; that failure is recorded in `render.py`).

## The pill rule (all concepts)

**The clock pill IS the playhead and must keep occluding the line: the pill stays opaque paper where it crosses the line.** A translucent pill would let the line show through it and the playhead would dissolve — the one place glass is forbidden. Everything else may go glass: the CONFIRMING chip beside the pill (it does not cross the line), the node chips (they hang below it), the mirrors, the done bar, the tally pill, the panel. In the renders the pill is untouched; only the red CONFIRMING chip is re-skinned as translucent red glass (rgba(217,58,30,.82) over blur, white text).

## Concept 1 — The Shelf (`concept-1.png`, `concept-1.html`)

**One shared glass tray hung from the timeline; the whole verdict lives inside it as compartments.**

- A single frosted tray, x250–1900, y1800–2015, radius 28, tint 0.70 (see caveat above), hung from the line by three 2px stems at x300 (left end), x1103 (centre, through the fault point), x1850 (right end), each with an anchor dot on the line.
- Inside it, unchanged positions: #1 (left), #2 (right-top), #3 (right-bottom), done bar (centre) — now glass cells with dividers implied by their own borders. The tally pill (mid) sits on the shelf the same way.
- The node chips hang in front of the shelf's top edge (they are at z −2.2, the shelf at z −2.4): pay-gw / inventory / auth / db / shipping above the edge, checkout overlapping it — the checkout chip reads as pinned to the shelf, which is a happy accident of the depth order.
- **What it answers:** the boxes stop being five objects and become one object. One baseline (the tray's top edge), one material, one shadow, three visible hangers.
- **What it costs:** the tray is the biggest new object in the room — a 1650×215px slab. It is honest about that weight: it reads heavier than the other two concepts, and it repeats the "big bar under the line" shape Olly called blocky in the ribbon (Loop 10). It also competes with the node chips for the y1800–1840 band; the checkout overlap is only saved by depth ordering.
- **Buildability: BUILDABLE, medium effort.** One new glass box entity (`createBox` + TRANSPARENT material, the existing GlassPanel recipe) + three stem entities (the node-stem primitive, reused). No placement moves for any existing element. Risk: the tray's top edge at y1800 sits 7px below FAULT (y1783–1793) and the shelf must sit at z −2.4 or deeper so the node chips stay in front — a depth the harness has not calibrated (off-plane error at z −2.4 is 37–59px in Y; the tray's screen position must be verified live, not trusted from the model).

## Concept 2 — The Threads (`concept-2.png`, `concept-2-mid.png`, `concept-2.html`, `concept-2-mid.html`)

**Nothing moves; every box gets its own hairline stem up to the line above it — the node chips' own language, extended to the verdict.**

- #1 hangs from the line at x378 (its centre) — stem y1690→1814.
- #2 and #3 share one column stem at x1729 (their shared centre): y1690→1850 (#2's top), then a connector y1898→1949 (#2's bottom to #3's top). The two right-hand mirrors read as one hanging column.
- The done bar hangs from the centre stem at x1103, y1690→1865 (through the fault point, 32px left of FAULT — clear of it).
- Mid-run: the tally pill hangs from the centre stem at x1101, y1690→1894; #2 hangs at x650 (right of its span, clear of the pay-gw chip); #3 at x1692. The centre stem serves the tally in mid and the done bar in done — one stem, two states.
- Every box is re-skinned in glass in place (same bboxes, same text). The node chips keep their existing stems and gain the glass skin. The CONFIRMING chip becomes translucent red glass; the pill stays opaque.
- The panel gets the same treatment: a 1px top highlight + border on its slab, and its scrub slider restyled as a miniature of the room hairline — ink line, soft red wash over the fault span (x615–1560), pill handle at the scrub position (x1790 done / x663 mid). The panel and the room now read as one system with two timelines, not two unrelated objects.
- **What it answers:** the complaint literally — every box now has a visible tie to the line, in the exact visual language the room already uses for the node chips. No box floats free; no layout moves; no new large object.
- **What it costs:** four thin stems in the lower half. At 2px and 35% ink they are quiet, but they are new verticals crossing the wash and the wood — the done-bar stem passes through the wash glow, the #2/#3 column passes 26px left of the auth chip. The stems must be placed from live measurement (the harness's off-plane X error is ~10–40px at the rail ends; the Loop 13 tick-mark residual was 21px on the left).
- **Buildability: BUILDABLE, lowest effort, lowest risk.** Stems reuse the existing tick-mark/node-stem primitive (thin boxes at the line's z, ink material); glass re-skins reuse `GlassPanel` / the pill's opaque panel. No placement moves, no new depth plane, no new entity type. The only new geometry is four thin boxes and the panel slider restyle (a Compose change, not a room change).

## Concept 3 — The Baseline (`concept-3.png`, `concept-3.html`)

**The verdict gets its own second hairline: a slim glass rail at y1798–1808, hung from the main line, with every box hanging from the rail by a short connector.**

- The rail is a 10px-tall glass bar, x250–1900, radius 5 — thin enough to rhyme with the hairline, thick enough to show frost, highlight and shadow. It is hung from the main line by three stems (x300, x1103, x1850, y1690→1798).
- The boxes hang from the rail at varied drops: #1 by a 6px stub (its top is 6px below the rail), #2 by 42px, the done bar by 57px, #3 by the #2 column (51px below #2). The varied drops read as pendants on a rail, not as scattered boxes.
- The rail sits in the only clear horizontal slot in the lower band: 5px below FAULT (bottom y1793) and 6px above #1's top (y1814), passing between the two node rows (upper row y1747–1773, checkout y1820–1839).
- **What it answers:** the verdict gets a shared baseline without a big container. The rail is the lightest of the three connection moves, and it gives the lower half a horizontal order the current frame lacks — the eye reads line, then rail, then boxes, in that order.
- **What it costs:** the rail is subtle at 10px — at a glance it can read as just another line, and its connection job depends on the viewer noticing the short connectors. The 5–6px clearances to FAULT and #1 are tight: in a compressed boot (line y1291 geometry) the rail's screen position shifts with the line, but FAULT and #1 shift with it (all derive from RAIL_Y), so the gaps hold by construction — the same derivation that saved the pill/label in Build 17. The rail adds a second horizontal that could compete with the hairline if its highlight is too strong; the render keeps its border at 0.75 alpha for that reason.
- **Buildability: BUILDABLE, low-medium effort.** One thin glass box + three stems + four short connectors — all existing primitives. No placement moves. Risk: the tight clearances (5–6px) must be verified live in the build boot; if the rail lands on FAULT in a compressed geometry, the fix is a 2px rail shift, not a redesign.

## Recommendation — Concept 2 (The Threads)

**Pick Concept 2.** It answers Olly's exact complaint with the least new geometry: every box gets a visible tie to the line, in a language the room already proves (the node stems), with no layout moves and no new large object. It is the only concept that changes nothing about where anything sits — so it cannot regress the three 9.0s the way a tray or a rail could if its geometry lands wrong. The glass re-skin is the same work in all three concepts; Concept 2 pairs it with the smallest connection move.

Runner-up: Concept 3 (The Baseline) — the most Apple-like in restraint, and the best horizontal order — but its whole effect rests on a 10px rail and 5–6px clearances, and it reads as "another line" if the connectors are missed. Concept 1 (The Shelf) is the strongest unification and the heaviest object; it is the right answer if Olly wants the verdict to read as one thing, but it reintroduces a big bar under the line — the shape he called blocky — and it fights the node chips for the y1800–1840 band.

## What the renders do NOT show (queued work, not pictured)

The renders change connection + glass only. They do not picture the queued Loop 14 items below, which ride with the redesign build unchanged (see "Queued work"). In particular: FAULT is shown at its current 2.59:1 red (the contrast fix is not pictured); the panel's #1 card is shown sliced at the panel's bottom edge in the done frame, exactly as in Build 21 (the reflow is not pictured); the trace clocks are shown as in Build 21 (03:21:30 / 03:14:xx non-monotonic). The disc (sofa button) overlaps the wash in this boot, as in Build 21 — boot geometry, not a build defect; the demo video is recorded in a clear-disc session.

## Build notes for the picked concept (whichever it is)

- **Pill rule restated for the builder:** the clock pill stays opaque paper (`PillPanel`, solid `#F4EFE6`) — it must occlude the line. Only the CONFIRMING chip goes translucent red. If a concept ever puts glass over the line, the build must keep an opaque core behind the pill's text.
- **Glass over dark wood needs higher opacity** (Concept 1's 0.70 lesson): the built glass recipe should take a per-background opacity — paper tint 0.55–0.70 over wood, 0.45–0.55 over the light wall/panel. Verify live; do not trust the model.
- **Stems are thin boxes, not lines:** the node-stem primitive is a 2dp box at the line's z with an ink material; the new stems reuse it. Their screen x must be verified live (harness off-plane X error ~10–40px at the rail ends).
- **Panel slider restyle is Compose, not room:** the mini-timeline (ink line + red wash + pill handle) replaces the `Slider` track drawing in `WarRoomPanel.kt`; the slider's value/ thumb behaviour is unchanged.
- **Frozen files still frozen** (`Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`, `Model.kt`, `Json.kt`, `incident-4815.json`, `AgentInvestigator.kt` unless the V-depth fix genuinely requires it). Never reduce the root top padding below dp(80f).
- **Verification for the build:** record in a boot where the timeline is visible AND the disc is clear; record line y, panel bounds, disc bottom y. The clip opening must be trimmed to the agent start (~2–2.7s of pre-agent state).

## Queued work — the original Loop 14 scope (QUEUED, not cancelled)

The Loop 14 build scope (FAULT contrast, card reflow, V-depth, clip trim, clock coherence, tick 21px, doc nits, boot check) is queued behind Olly's pick. It rides with the redesign build once the pick lands. **No queued item is invalidated by any of the three concepts** — the redesign changes connection + material, not the items below:

1. **FAULT contrast to ≥3:1** (currently 2.59:1, text [192,87,67] on bg [68,54,42]; the paper halo adds +5–20 lum, invisible). Fix properly: a brighter red, or a halo that actually lifts. Rides with the build in all three concepts. *Not invalidated: FAULT's position and text are unchanged by every concept.*
2. **The done panel's #1 card back to full visibility WITHOUT losing the trace** — the 8-row strip stays above the fold; the card ("GRABBED — FIX SELECTED / #1 Payment gateway timeout / 87.5%" + tally/evidence) must be fully visible in the done frame. Panel reflow (or a capped strip with a scroll/fade cue that keeps all 8 rows — the brief forbids losing the trace). Rides with the build. *Not invalidated: the panel is re-skinned, not re-laid-out, by every concept; the reflow is a separate layout change inside the panel.*
3. **V-depth experiment for the garble** (Technical 9.5 gate): one isolation build slot — render the done-frame CollapseMirror at the mid-run transform (0, 0.40, −2.2) instead of the verified (0, 0.30, −3.0). If the doubling disappears at −2.2, minification at z −3.0 is confirmed; apply the conditional fix (keep the mirror at z −2.2, or enlarge its content ~1.4×). If it does not, record the non-finding honestly. Background: the strip and the Loop 7 "garbled pill" are ONE artefact (the CollapseMirror, content-identified; doubling is a minification smear at z −3.0, unproven); frontier-label attribution refuted three ways; hide-on-verify already sidesteps it. Full research in `loop-12/garble-research.md`. *Not invalidated: the collapse mirror exists in all three concepts (hidden on verify, visible mid-run); the V-depth fix changes its verified placement, which is independent of the glass/connection work. In Concept 1 the mirror renders on the shelf in the isolation variant — the experiment still separates depth from state.*
4. **Trim the clip opening** (recording discipline, not code — start recording after the agent has begun, ~8–10s in, or trim the first ~3s in post; the opening lasts ~2–2.7s, not ~5s; the clip opens on the app's FRESH state — scrubTime initialises to axisEnd, cursor starts at REST — so "reset before recording" alone does not remove it). *Not invalidated.*
5. **Clock coherence:** stamp trace steps with the investigation time they concern, not the scrub cursor at append time (rows 1–2, 7–8 stamped 03:21:30 while rows 3–6 are at 03:14:xx — non-monotonic). *Not invalidated: the trace lives in the panel; no concept touches it.*
6. **Left tick mark's remaining ~21px** (Loop 13: left mark centre 241.5 vs label centre 220; right mark ~3.5–4px off and fine). *Not invalidated: the tick marks and their formula are untouched by every concept.*
7. **Two doc nits** (Technical): `RoomUiState.kt:1126–1128` comment ("pill starts left… so +1") is wrong — the pill starts at REST (right), `chipSettledSign` initialises to −1; `RoomUiState.kt:249` and `:385` comments ("scrub jumps to the axis start") are wrong — reset/re-roll land at `axisEnd`. (Also `WarRoomRoom.kt:936–938` "16dp puts it at 10–12 px" claim, Loop 12-refuted.) *Not invalidated.*
8. **Recording-boot check on both axes:** the verification must be recorded in a boot where the timeline is visible AND the disc is clear; record the geometry (line y, panel bounds, disc bottom y). Geometry varies per session but NOT on reboot within a session (B21 boots 1–3 identical: line y1685, disc bottom y1683); the B19 boot proved a clear-disc geometry exists. *Not invalidated.*

## Files

- `CONCEPTS.md` (this file)
- `concept-1.png` (md5 `673611d82c8a3210dcdb342f760a09c4`) + `concept-1.html` — The Shelf, done
- `concept-2.png` (md5 `9f93945d5c56746403dc9ee89d256a7f`) + `concept-2.html` — The Threads, done
- `concept-2-mid.png` (md5 `c6b91d2d5f982eff001eb250e06394d9`) + `concept-2-mid.html` — The Threads, mid (03:14:18, CONFIRMING)
- `concept-3.png` (md5 `2780ca50d0fe5dd643c2d46c40c01b50`) + `concept-3.html` — The Baseline, done
- `plate-done.png` / `plate-mid.png` — clean plates (copies of `b21v-done.png` / `b21v-mid.png`)
- `render.py` — the PIL render script (single source of truth for the PNGs; re-run to regenerate)

## Render method (honest)

The PNGs were rendered with PIL (`render.py`), not screenshotted from a browser: each glass element is a Gaussian-blurred crop of the underlying plate blended with the paper tint, plus a soft shadow, 1px border and top highlight; text is redrawn in DejaVu Sans (Noto Sans on this VM lacks ✓ U+2713, → U+2192 and ○ U+25CB — verified against the font cmap, which is why the first render pass showed tofu boxes). The `.html` files reproduce the same geometry with real CSS `backdrop-filter` blur and are the interactive render sources. The PNGs are therefore a simulation of the built glass, not a screenshot of the build — and the built glass will be a half-step less frosted than either, per the caveat above. No code was written, no APK built, no tests run in this sprint.
