# War-Room UI — Design Spec: Mission-control, de-texted ("Flight Strip" v2.0)

Winner of the council redesign (29 Nov 2026), de-texted per Olly ("The UI is very
text heavy" + "Show don't tell, icons etc."). See `SCORECARD.md` (v1.0 judging) and
`de-text/` (specialist findings + judge verdicts) for the record.
This spec is the single source of truth for the implementation. Do not guess — if a
value is not here, ask the coordinator, do not invent it.

## 0. What does NOT change

- **Data, scorer, collapse accounting:** untouched. `Scorer.kt`, `RoomState.kt`,
  `TimeAxis.kt`, `TriageState.kt`, `Model.kt`, `Json.kt` must not be modified. The
  incident bundle (`incident-4815.json`), the 200→3 collapse (kept 64 / duplicate
  119 / stale 9 / unrelated 8), the ranking (C1 82.9% 48/2, C2 10.9% 4/5, C3 6.2%
  2/6), the fix panel content, and all 55 tests stay exactly as they are.
- **Behaviour / state machine:** identical. Staged collapse (counter → accounting →
  cards land one by one), reject re-ranks, grab re-arranges (grabbed first/centre,
  others recede, rejected dimmed last), release restores, scrub filters evidence
  and re-colours services, reset restores all. Only the visual language changes.
- **Layout structure:** same vertical scroll: headline → meta → collapse →
  clock/chain → SeekBar → reset button → cards → footer. Same view hierarchy
  (LinearLayout/TextView/Button/SeekBar/ProgressBar/ImageView). This is a reskin
  + de-texting, not a restructure.
- **Tech:** classic Android Views only. No Compose, no custom shaders, no new
  dependencies, no bundled font, no physical-device-only features. Must work in
  the PICO emulator.

## 1. Palette (hex, exact) — unchanged from v1.0

| Token | Hex | Use |
|---|---|---|
| Paper (panel bg) | `#F4EFE6` | Root background. Fallback if it blooms on emulator capture: `#EDE6D6`. |
| Ink (primary text, borders) | `#1A1D21` | Headlines, card titles, ink border, #3 edge-bar, #3 GRAB outline. |
| Muted ink (secondary text) | `#5C6470` | Meta, count lines, tally "against", footer, REJECT text. |
| Card bg | `#FFFFFF` | Cause cards. 1dp hairline border `#D8D2C4`. |
| Signal red (fault / #1) | `#D93A1E` | #1 edge-bar, #1 share %, #1 solid GRAB, fault lamps, `3 causes` in headline. |
| Amber (degraded / #2) | `#D98E04` | #2 edge-bar, #2 share %, #2 outlined GRAB, stale segment. |
| Fix tint (grabbed fix block) | `#E6F4EA` | Background of the fix panel inside the grabbed card. |
| Fix green (fix text) | `#1E7A3C` | "FIX — READY TO APPLY" label + expected-effect text. |
| Service state colours | *unchanged from `Model.kt`* | State icons use `ServiceState.colorHex` as-is (OK `#4CC38A`, DEGRADED `#E8B93E`, DOWN `#E5484D`, RECOVERING `#3EC6E8`). Do NOT change `Model.kt`. |
| Rejected card bg | `#EDE8DB` | Dimmed rejected card (alpha 0.55 on top, as before). |
| Collapse bar colours | kept `#1A1D21` ink, duplicate `#D8D2C4`, stale `#D98E04` amber, unrelated `#5C6470` muted | Stacked collapse bar segments, in that order. |

Red-scarcity rule: signal red appears ONLY on the #1 cause, its GRAB button, the
`3 causes` in the headline, and fault (DOWN) lamps. Nothing else is red. The
"against" segment of the for/against bar is muted ink, NEVER red.

## 2. Type scale (sp, exact)

System fonts only. Display = `Typeface.DEFAULT_BOLD` (sans-serif bold).
Data/evidence = `Typeface.MONOSPACE`. Icons = vector drawables (see §6); the
✓/✕ tally glyphs are text (U+2713 / U+2715) in `TextView`s.

| Element | Size | Style | Colour |
|---|---|---|---|
| Headline "200 lines → 3 causes" | 40sp | bold, sans | Ink, with `3 causes` in signal red (SpannableString) |
| Meta "INC-4815 · 03:14–03:16 UTC" | 14sp | regular, sans | Muted ink |
| Collapse numbers (icon pairs) | 14sp | bold, monospace | Ink |
| Clock "03:21:30" | 20sp | bold, sans | Ink |
| Crossed count "crossed 3 of 6" | 13sp | regular, sans | Muted ink |
| Chain service names | 12sp | regular, sans | Ink |
| Card #1 title ("#1 Payment gateway timeout") | 24sp | bold, sans | Ink |
| Card #2 title | 20sp | bold, sans | Ink |
| Card #3 title | 18sp | bold, sans | Ink |
| Share % (#1 / #2 / #3) | 28sp / 22sp / 18sp | bold, sans | Red / Amber / Ink (by rank) |
| For/against tally "✓ 48 · ✕ 2" | 18sp | bold, sans | ✓ rank colour, ✕ muted ink |
| Evidence line | 14sp | monospace | Ink |
| Evidence count "+48 · 49" | 13sp | regular, sans | Muted ink |
| Fix header "FIX — READY TO APPLY" | 16sp | bold, sans | Fix green |
| Fix title / steps / expected effect | 16sp | bold title, regular steps, bold effect | Ink / Ink / Fix green |
| "GRABBED — FIX SELECTED" label | 16sp | bold, sans | Signal red |
| "REJECTED" label | 18sp | bold, sans | Muted ink |
| Buttons (GRAB / REJECT / Release / Restore / Reset) | 16sp | bold, sans, ALL CAPS | Per button style below |
| Footer method note | 12sp | regular, sans | Muted ink |

## 3. Layout & spacing (dp, exact)

- Root: paper `#F4EFE6`, padding 20dp all round, 2dp ink border + elevation 4dp.
- **Headline (restored, first element):** `200 lines → 3 causes`, 40sp bold,
  one `TextView` with a `SpannableString`: `200 lines → ` in ink `#1A1D21`,
  `3 causes` in signal red `#D93A1E` (`ForegroundColorSpan`). During the
  count-up the label stays single-colour ink; the red span is applied only to
  the final text. Do NOT reintroduce the incident name ("Checkout failing —
  03:14"). The black `WarRoom` header band is REMOVED (v1.0 §3 already forbade
  it; v2 was in violation).
- **Meta:** `INC-4815 · 03:14–03:16 UTC`, 14sp muted ink, below the headline.
  The seed (`seed 4815`) is dropped. Then a 2dp ink hairline rule (full width)
  with 12dp space below.
- **Collapse accounting:** a 10dp stacked bar (`LinearLayout`, `MATCH_PARENT`,
  four plain `View`s, `layout_weight` = 64 / 119 / 9 / 8, colours ink /
  `#D8D2C4` / amber / muted, square ends) + one row of four icon+number pairs
  below it (8dp top margin, 8dp gaps): 16dp icon + 14sp bold mono number each.
  Icons: kept = check-in-circle (ink), duplicate = copy (ink), stale = clock
  (amber), unrelated = slash-circle (ink). **Zero words, four numbers.** Staged
  reveal unchanged (bar + row appear when the counter lands, same 600ms slot
  as the old chips). The four outlined chips are gone.
- **Clock row:** left, `03:21:30` 20sp bold ink (from
  `room.scrubTime.toString().substring(11, 19)` — the exact expression
  `MainActivity` already uses); right, `crossed 3 of 6` 13sp muted ink (from
  `wavefront.crossed.size` / total services = 6). This token restores the
  fault-spread fact on the end frame (judge requirement).
- **Chain row (replaces the six-lamp row):** horizontal `LinearLayout`:
  dot — connector — dot — connector — dot. Dots are 20dp `ImageView`s using
  the state-icon vectors (§6), tinted in code to the state colour at scrub
  time (exactly the way `lamp_dot` is tinted today). Connectors are plain
  `View`s, `layout_weight` 1, height 2dp, ink `#1A1D21`. Under each dot a 12sp
  ink label, centred: `pay-gw` · `checkout` · `inventory`. After the three
  chain nodes, three small muted dots (8dp, fill `#D8D2C4`, no labels, no
  words) representing auth / db / shipping — the world is six services, not
  three (judge requirement; they never flip in this bundle, so they are dots,
  not lamps). Caveat: bundle-specific — if a future bundle flips db, db
  rejoins the chain as a state icon.
- **Narration strip: DROPPED** (visibility `GONE`). The clock, chain icons and
  SeekBar thumb now jointly carry time + spread + position. Restore condition:
  if the video is ever cut without a voiceover, restore the demoted narration
  (14sp regular muted ink, `maxLines = 2`, `ellipsize = END`) — one visibility
  toggle, not a redesign. The `narrationAt()` string itself is in a frozen
  file; its presentation only is dropped.
- **SeekBar:** unchanged (functional scrubber, red progress, ink track, red
  thumb). It sits directly under the chain row so the two read as one track.
- Reset button: as before (hidden until a reject or grab). Text shortened to
  `RESET` (was "Reset — restore all causes, release grab").
- **Cards:** white bg, 1dp hairline border `#D8D2C4`, coloured left edge-bar
  (a `View`, width by rank — see below), 16dp padding (#1) / 12dp (#2/#3),
  12dp bottom margin.
  - Rank sizing: #1 largest (24sp title / 28sp share), #2 medium (20sp /
    22sp), #3 smallest (18sp / 18sp). `WRAP_CONTENT` heights; no
    `layout_weight` on cards.
  - Left edge-bar: #1 16dp signal red, #2 10dp amber, #3 6dp ink.
  - **Share bar (the rank spine):** `ProgressBar` directly under the title,
    thickened by rank — #1 12dp, #2 8dp, #3 6dp, `MATCH_PARENT` wide, track
    `#E3DCCB`, progress = rank colour. Keep `max = 100`,
    `progress = sharePercent`. The share % (28/22/18sp bold, rank colour)
    sits above the bar, left-aligned. The `score` is DELETED from every card
    (share % is the normalised score; the raw scorer value never reaches the
    screen).
  - **For/against bar:** horizontal `LinearLayout`, height 8dp,
    `MATCH_PARENT`, 4dp top margin: two plain `View`s with `layout_weight` =
    live support and live contradict (from `room.liveSupport()` /
    `room.liveContradict()`, which already exist). For-segment = rank colour;
    against-segment = muted ink `#5C6470` (never red). Under it, one 18sp
    bold tally line: `✓ 48 · ✕ 2` (C1), `4`/`5` (C2), `2`/`6` (C3) — glyphs
    U+2713/U+2715 in `TextView`s, ✓ in rank colour, ✕ in muted ink. Vector
    fallbacks (`ic_check`, `ic_cross`) if the emulator shows tofu. This bar
    reveals C2 net-contested (against longer than for) and C3 3-to-1 against.
    Empty state (scrub before the fault, live total = 0): bar is full-width
    track `#E3DCCB` only, and the existing line "No evidence yet at HH:MM:SS
    — the fault hasn't reached this cause." stays.
  - **Evidence: exactly ONE line per card** (curated per-card choice — see
    §5). One `TextView`, 14sp monospace ink, `maxLines = 2`,
    `ellipsize = END`, 2dp vertical padding.
  - **Evidence count:** one 13sp muted-ink line with two 14dp icons:
    layers-icon `+48` · pin-icon `49` (C1), `+3 · 4` (C2), `+1 · 2` (C3).
    Numbers come from `livePinned().size` at scrub time (shown = 1, so
    "+N" = live pinned − 1; second number = live pinned). **Never display
    `pinnedMatched` on screen** (judge correction: live pinned at 03:21:30
    is 49, not 48; `pinnedMatched` = 48 is a static bundle property because
    L055 does not match the scorer's support patterns).
  - Support/contradict sentence, the `score`, the second evidence line and
    the overflow sentence are all gone.
- Grabbed card: left edge-bar turns fix green `#1E7A3C`; a "GRABBED — FIX
  SELECTED" label (16sp bold signal red) sits above the title; the fix panel
  appears inside the card as a block with fix-tint bg `#E6F4EA`, 12dp padding,
  12dp top margin. The other surviving cards recede (alpha 0.75, 24dp left
  indent) as before.
- Rejected card: bg `#EDE8DB`, alpha 0.55, "REJECTED" label 18sp bold muted
  ink + Restore button.
- Footer: `Deterministic triage — no cloud calls, no LLM.` 12sp muted ink,
  16dp top padding. ("Scores from the log lines." deleted — the for/against
  bar and the share bar show the scoring; the provenance clause moves to
  narration, see §7.)

## 4. Buttons (exact)

All buttons are 16sp bold ALL CAPS, 12dp vertical / 20dp horizontal padding,
8dp top margin, 4dp corner radius (rounded-rect drawable, not the default
Android button). Icon + text share the button's colour.

| Button | Style |
|---|---|
| GRAB on #1 | Solid signal red `#D93A1E` bg, white text, download-arrow icon (20dp) left of the word. Text: `GRAB`. |
| GRAB on #2 | Outlined amber: transparent bg, 2dp amber `#D98E04` border, amber text + arrow icon. Text: `GRAB`. |
| GRAB on #3 | Outlined ink: transparent bg, 2dp ink `#1A1D21` border, ink text + arrow icon. Text: `GRAB`. |
| REJECT (all cards) | Outlined muted: transparent bg, 1dp muted-ink `#5C6470` border, muted-ink ✕ icon + text. Text: `✕ REJECT`. NOT icon-only (✕ alone collides with the disagree glyph in the tally on the same card). `contentDescription = "Reject this cause"`. |
| Release grab | Outlined ink (same as #3 GRAB). Text: `RELEASE GRAB`. |
| Restore (rejected card) | Outlined muted. Text: `RESTORE`. |
| Reset (top) | Outlined muted. Text: `RESET`. |

The ranked GRAB treatment is mandatory: the action hierarchy must match the
type hierarchy. Do NOT give all three cards an identical solid GRAB.

## 5. Evidence lines — curated per-card choice (exact strings)

Implement as an explicit per-card map in `MainActivity` (not via
`livePinned.first()` — the picks below are curation, and must never be
described in code, docs or narration as "the first pinned line"). Each string
is a deletion-only trim of the bundle line (drop the service-name prefix, which
the card title already carries); diff each displayed string against
`incident-4815.json` before building. Keep line ID + timestamp on every line.

- **C1 — trimmed L055** (the mechanism, not just the symptom):
  `L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s`
  Why: the only line containing both numbers (30s vs 5s); a technical judge
  reads it and the verdict is made. L058 proves *that* it broke and restates
  the title; its "first ERROR after deploy" point moves to narration (§7).
- **C2 — L133** (the only line showing harm):
  `L133 03:15:40 connection wait 850ms (pool nearly full)`
  Why: L076/L097/L128 (`db pool 38/40 connections in use`) are readings, not
  failures. L133 is the last live pinned line for C2 by timestamp, so this
  pick is curation, not `first()`.
- **C3 — trimmed L055** (same line as C1 — and that IS the point):
  same string as C1. C3's pinned evidence is only L055 + L058, both borrowed
  from C1; it has no independent evidence. Paired with `2 agree · 6 disagree`,
  the shared line reveals C3 as C1's shadow. Do not manufacture variety.
  Narration says so in one sentence (§7).

## 6. Drawables to create (res/drawable/)

Existing (v1.0): `card_bg.xml`, `chip_outline.xml` (now unused — the chips are
gone; keep the file, do not delete), `lamp_dot.xml`, `btn_solid_red.xml`,
`btn_outline_amber.xml`, `btn_outline_ink.xml`, `btn_outline_muted.xml`,
`seek_thumb.xml`, `root_bg.xml`.

New (all `<vector>` 24×24 viewport, `<path>` stroke 2, round caps/joins, no
fill unless stated; tinted in code where the colour varies):

- `ic_check_circle.xml` — circle + check (kept; service OK). Path: circle
  `M12,21 C7,21 3,17 3,12 C3,7 7,3 12,3 C17,3 21,7 21,12 C21,17 17,21 12,21 Z`
  + `M8,12 L11,15 L16,9`.
- `ic_copy.xml` — two overlapping rects (duplicate). `M4,4 H15 V9 H4 Z M9,9 H20 V20 H9 Z`.
- `ic_clock.xml` — circle + hands (stale; RECOVERING state). Circle as above
  + `M12,7 L12,12 L15.5,14`.
- `ic_slash_circle.xml` — circle + slash (unrelated). Circle as above +
  `M6,6 L18,18`.
- `ic_check.xml` — vector fallback for ✓. `M5,12 L10,17 L19,7`.
- `ic_cross.xml` — vector fallback for ✕. `M6,6 L18,18 M18,6 L6,18`.
- `ic_warning.xml` — triangle + bar + dot (DEGRADED). `M12,4 L21,20 L3,20 Z`
  + `M12,10 L12,14` + dot `M12,17.2 L12,17.2`.
- `ic_cross_circle.xml` — circle + cross (DOWN). Circle as above +
  `M9,9 L15,15 M15,9 L9,15`.
- `ic_layers.xml` — stacked layers (more evidence). `M12,3 L21,8 L12,13 L3,8 Z
  M3.5,12.5 L12,17 L20.5,12.5 M3.5,16 L12,20.5 L20.5,16`.
- `ic_pin.xml` — map pin (pinned count). `M12,21 C12,21 5.5,15 5.5,9.5
  A6.5,6.5 0 1,1 18.5,9.5 C18.5,15 12,21 12,21 Z` + inner circle
  `M12,12.5 C10.6,12.5 9.5,11.4 9.5,10 C9.5,8.6 10.6,7.5 12,7.5 C13.4,7.5
  14.5,8.6 14.5,10 C14.5,11.4 13.4,12.5 12,12.5 Z`. Riskiest path (only arc
  command); if it renders badly, fall back to check-in-circle.
- `ic_download_tray.xml` — arrow down into tray (GRAB). `M12,3 L12,14 M7,9
  L12,14 L17,9 M4,16 V20 H20 V16`.
- `lamp_dot_pending.xml` — oval, fill `#E3DCCB`, 1dp `#5C6470` stroke
  (not-yet-crossed chain node).

Not buildable — do NOT propose: grabbing-hand pictogram, per-service
pictograms, donut/pie/sparkline, 48-dot strips, SeekBar tick marks,
emoji-as-icons, icon-only GRAB.

Accessibility: `contentDescription` on REJECT (`"Reject this cause"`) and on
each chain state icon (e.g. `"pay-gw down"`, `"checkout ok"` — service name +
`state.displayName`, both already in code). Decorative icons (layers, pin,
collapse icons) get `contentDescription = null` / `importantForAccessibility
= NO` so TalkBack reads the adjacent number, not the icon.

## 7. Video-script notes (NOT screen elements — for the video narration)

The screen is now icon-led; these clauses must be spoken once in the video
narration, or the corresponding screen element loses its meaning:

1. `"ticks agree, crosses argue"` — maps the ✓/✕ tally. Fallback if cut:
   the tally becomes text-only `48 for · 2 against`.
2. `"scores from the log lines"` — provenance clause (was in the footer).
3. L058's point: `"first ERROR after deploy"` — no longer on screen.
4. C3 shadow sentence: `"the bad-deploy theory reuses the gateway's own
   evidence — and six lines argue against it"`.
5. Collapse icon mapping: `"119 were duplicates, 9 stale, 8 unrelated"` —
   the clock (= stale) and slash-circle (= unrelated) icons are not
   self-evident. If narration is cut, restore the four one-word labels
   (cost: 4 words; frame still ~51 words, −56% vs v2).
6. The video MUST include a mid-incident scrub shot (e.g. 03:14:07) showing
   a red DOWN chain icon — after the narration strip is dropped, the
   fault-spread proof only appears on screen at a mid-incident scrub time.
   At 03:21:30 all chain icons are green.

## 8. Verification gate (emulator capture, before sign-off)

Capture the panel on the emulator at 03:12:00, 03:14:07, 03:16:00 and 03:21:30
and check:
1. Paper does not bloom/wash out (fallback `#EDE6D6` if it does).
2. Headline `200 lines → 3 causes` is the first element, 40sp, `3 causes` red;
   black `WarRoom` band absent; no incident name.
3. Count line reads `+48 · 49` (C1, end state), `+3 · 4` (C2), `+1 · 2`
   (C3); no `pinnedMatched` anywhere; no `score` string on any card.
4. Evidence lines are exactly the §5 strings (diffed against the bundle);
   one line per card; C1 and C3 show the same L055.
5. For/against bar: C1 ~96% rank colour; C2 against-segment visibly longer
   than for-segment; C3 against-segment ~3× for-segment.
6. Clock row reads `03:21:30 · crossed 3 of 6`; chain row shows three state
   icons + three muted dots.
7. At 03:14:07 the chain shows a red DOWN icon (pay-gw); at 03:21:30 all
   three are green check-circles.
8. ✓/✕ are not tofu boxes (else vector fallbacks); pin icon renders (else
   check-in-circle); every icon legible at 50% scale.
9. GRAB is arrow-icon + `GRAB`; REJECT is `✕ REJECT` (not icon-only).

## 9. Word budget (for the record)

v2 frame 115 words → de-texted frame ~51 words (headline 5 + meta 3 + collapse
4 numbers + clock/crossed 5 + chain names 3 + #1 card ~24 + #2 visible 6 ≈ 50;
exact count depends on the evidence line). Full screen ~93 words (was ~200).
Largest remaining block is the single evidence line (L055, ~16 words on C1/C3)
— that is the floor unless the ID + timestamp prefix is cut, which is NOT
recommended (the ID + timestamp is the pin reference the narrator cites).
