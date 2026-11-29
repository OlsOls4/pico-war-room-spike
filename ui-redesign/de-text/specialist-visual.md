# Visual encoding — War-Room v2 (de-text specialist, VISUAL lens)

Lens: VISUAL ENCODING — make the ranking and evidence visual, not numeric.
Source: `~/workspace/pico-mac/triage-v2.png` (frame at 03:21:30, scrolled to top),
cross-checked against `MainActivity.kt` (v2, mission-control), `DESIGN-SPEC.md` v1.0,
`incident-4815.json`, `TimeAxis.kt`, `RoomState.kt`. No code touched, no data invented.
Frozen data used throughout: 200 lines → 3 causes; C1 Payment gateway timeout 82.9%
(48 support / 2 contradict); C2 DB pool exhausted 10.9% (4/5); C3 Bad deploy 6.2%
(2/6); collapse kept 64 / duplicate 119 / stale 9 / unrelated 8; axis 03:12:00–03:21:30.

Counting rule (same as the glance specialist, so counts compare): one word = one
whitespace-separated token. IDs (`L055`), times, numbers, percentages each count as
one. `·`, `—`, `…` are separators, not words. Icons count as zero words.
Baseline (glance specialist's count, verified against the same frame): **115 words
visible in the frame, ~200 across the full scrollable screen.**

## 1. Diagnosis — what the screenshot proves

In the frame, the ranking is carried by exactly one visual channel: red text
("82.9% · score 79.78"). The share bar underneath it reads as a red underline,
not a quantity — it is 8dp tall, sits below two lines of numbers, and at video
distance the eye takes the numbers, not the length. The #1 card is ~70 words:
title + share + a 14-word support sentence + two monospace log lines (one wrapping)
+ an overflow sentence + two buttons. A judge in 3 seconds gets the title and
the red percentage and nothing else. The 4 collapse chips are four boxes of
accounting; the lamp row is six identical green dots with six "· ok" labels
(they are all OK at 03:21:30 — the row carries zero information at this moment).
The masthead headline ("200 lines → 3 causes") is not visible in the frame at
all: the black `WarRoom` band sits on top instead, although DESIGN-SPEC §3 says
"no full black header band".

## 2. Element-by-element visual replacements

### (a) Ranking — length, size and position, not percentages

The share bar becomes the card's visual spine; the numbers become confirmation.

- Move the `ProgressBar` directly under the title (it currently sits under the
  share line). Thicken by rank: **#1 12dp, #2 8dp, #3 6dp** tall, `MATCH_PARENT`
  wide, track `#E3DCCB`, progress = rank colour (`#D93A1E` / `#D98E04` / `#1A1D21`).
  At 82.9 vs 10.9 vs 6.2 the lengths alone are ~8:1:0.6 — #1's bar runs nearly
  full width, #2's is a stub, #3's is a sliver. That ratio *is* the ranking.
- **Delete "score 79.78" / "score 10.5" everywhere.** Share % is the normalised
  score; the raw score adds a second, incommensurable number that a judge must
  reconcile ("82.9% vs 79.78 — which one is the ranking?"). The scorer still
  computes it; it just never reaches the screen. (Spec delta vs DESIGN-SPEC §5.)
- Keep the % as one large number, but only #1 stays large: **28sp / 22sp / 18sp**
  (already in the spec) in rank colour, placed at the *end* of the bar row is
  wrong — keep it above the bar, left-aligned, as now. The % is the caption to
  the bar, not the carrier.
- Edge-bar width by rank: **#1 16dp, #2 10dp, #3 6dp** (spec fixes 12dp for all;
  delta). Width + colour + title size (24/20/18sp) + bar thickness = four
  redundant channels all saying the same order. A judge who misses any three
  still gets the fourth.
- Card inner padding by rank: **#1 16dp, #2/#3 12dp**. Do NOT use proportional
  card heights or `layout_weight` on cards (spec §3 already forbids it; in a
  `ScrollView` it is unreliable). Position (rank order top-to-bottom) is
  unchanged and is itself the fifth channel.

### (b) Support / contradict — a for/against stacked bar + ✓/✕

Replace the 14-word sentence
("support 48 of 48 lines live at 03:21:30 · contradicts 2 of 2 · pinned 48")
with a stacked bar and two numbers.

- Horizontal `LinearLayout`, height **8dp**, `MATCH_PARENT`, 4dp top margin:
  two plain `View`s with `layout_weight` = live support and live contradict
  (weights from `room.liveSupport()` / `room.liveContradict()`, which already
  exist). **For-segment = rank colour; against-segment = muted ink `#5C6470`.**
  Do NOT use red for "against": red-scarcity (§1 of the spec) reserves red for
  #1 / GRAB / DOWN lamps, and a red segment on #2/#3 would read as "fault".
- Under it, one 13sp muted-ink line: **`48 for · 2 against`** (C1),
  `4 for · 5 against` (C2), `2 for · 6 against` (C3). With the icon revision
  (§4) this becomes **`✓ 48 · ✕ 2`** — same numbers, zero words.
- This bar reveals something the sentence hides: **C2's against-segment is
  longer than its for-segment (5 > 4) and C3's is 3× its for-segment (6 vs 2).**
  At a glance #2/#3 look contested and #1 looks near-unanimous, which is the
  true state of the evidence. The sentence made all three look equivalent.
- The scrub clock (`live at 03:21:30`) and the pinned count leave this line:
  the clock lives once in the time-axis row (§2d); the pinned count lives on
  the evidence count line (§2e).
- Empty state (scrub before the fault, live total = 0): bar is full-width
  track `#E3DCCB` only, and the existing line "No evidence yet at HH:MM:SS —
  the fault hasn't reached this cause." stays (already one line).

### (c) Collapse accounting — one stacked bar + one short line

Replace the 4 chips ("KEPT 64 / DUPLICATE 119 / STALE 9 / UNRELATED 8") with:

- A horizontal `LinearLayout`, height **10dp**, `MATCH_PARENT`: four plain
  `View`s, `layout_weight` = 64 / 119 / 9 / 8, colours **kept `#1A1D21` ink,
  duplicate `#D8D2C4`, stale `#D98E04` amber, unrelated `#5C6470` muted**.
  Square ends are fine (it is a meter, not a card — no rounding needed, no
  wrapper drawable). The honest picture at a glance: the pale duplicate
  segment is ~60% of the bar — most of the 200 lines were duplicates.
- One 13sp muted-ink line under it (8dp top margin):
  **`64 kept · 119 duplicates · 9 stale · 8 unrelated`** (9 tokens, was 8
  tokens across 4 boxes — same words, but the bar now does the work and the
  four boxes and their borders are gone). With the icon revision (§4) the
  words go and this line becomes four icon + number pairs (§4).
- Staged reveal unchanged: bar + line appear when the counter lands (same
  600ms slot as the chips).

### (d) Time axis — clock + causal-chain dots, narration demoted

The narration sentence is the longest single sentence above the cards
(11 words at 03:21:30, longer mid-incident). The wavefront is a shape, not a
sentence. `TimeAxis.kt` already exposes everything needed: `wavefrontAt()`
(crossed list, frontier, next, `positionFraction`), `causalOrder`
(pay-gw → checkout → inventory, derived from flip times), and the scrub time.
`narrationAt()` itself is in a frozen file — its string is kept, only its
presentation changes.

- **Clock row (new):** left, **`03:21:30` 20sp bold ink**, from
  `room.scrubTime.toString().substring(11, 19)` — the exact expression
  `MainActivity` already uses for the evidence clock. Right-aligned in the
  same row, 13sp muted ink: **`3 of 3 crossed`** (from
  `wavefront.crossed.size` / `causalOrder.size`). One glance gives time +
  how far the fault got. With icons (§4) the "3 of 3 crossed" text is dropped
  — the three filled chain dots say it.
- **Chain row (replaces the lamp row):** horizontal `LinearLayout`:
  dot — connector — dot — connector — dot. Dots are 16dp `ImageView`s using
  the state-icon vectors (§4): crossed services show their state icon filled
  in the state colour; not-yet-crossed show the pending drawable
  (`lamp_dot_pending.xml`, new: oval, fill `#E3DCCB`, 1dp `#5C6470` stroke).
  Connectors are plain `View`s, `layout_weight` 1, height 2dp, ink `#1A1D21`.
  Under it, a row of three 12sp ink labels, each `layout_weight` 1, centred
  under its dot: **`pay-gw` · `checkout` · `inventory`**.
- **Drop the six service lamps as text labels.** Verified from
  `incident-4815.json`: auth, db and shipping are `ok` at every snapshot
  03:14–03:21 — they never flip in this bundle, so their lamps are dead
  weight. (Caveat: this is bundle-specific. The chain row generalises because
  it is derived from `causalOrder`; the lamp drop does not — if a future
  bundle flips db, db must rejoin the chain row or the lamps must return.)
- **Narration:** keep the exact `narrationAt()` string, demoted to **14sp
  regular muted ink** (was 16sp bold ink), `maxLines = 2`,
  `ellipsize = END`, 4dp top margin. With icons (§4) the strip is dropped
  entirely — see §4 for why that is safe.
- **SeekBar:** unchanged (functional scrubber, red progress, ink track, red
  thumb). It is now the third wavefront channel (thumb position =
  `positionFraction`), sitting directly under the chain row so the two read
  as one track.

### (e) Evidence — ONE line per card + a count

Rule (deterministic, no curation, no scorer change): show
`livePinned.first()` only — the first live pinned line. In this bundle that
is the most damning line for every card:

- C1: **`L058 · 03:14:07 — pay-gw connect timeout after 30s — first ERROR
  after deploy v2.14.3 (attempt 1/3)`** (14 tokens). The second line, L059
  ("attempt 2/3"), is a verbatim repeat and is cut.
- C2: **`L076 · 03:14:20 — db pool 38/40 connections in use`** (7 tokens).
- C3: **`L055 · 03:13:58 — pay-gw deploy v2.14.3 finished; config drift
  detected: connect_timeout=30s (expected 5s) — upstream closes idle
  connections at 5s`** (18 tokens — the longest remaining line on screen;
  it is C3's whole case, so it stays).

Spec: one `TextView`, 14sp monospace ink, `maxLines = 2`,
`ellipsize = END`, 2dp vertical padding. Then one 13sp muted-ink count line:
**`…and 47 more · 48 pinned`** (C1), `…and 3 more · 4 pinned` (C2),
`…and 1 more · 2 pinned` (C3) — from `livePinned.size - 1` and
`pinnedEvidence.size`. With icons (§4) this becomes `+47 · 48` with two
small icons. (Spec delta: DESIGN-SPEC §3 allows max 2 evidence lines; this
is 1. The `livePinned.first()` rule needs the pinned list to stay in its
current order — L058 first for C1, L076 first for C2, L055 first for C3 —
which is true in the bundle as shipped; if the bundle is ever re-ordered,
the rule must be re-checked, not the code.)

### Headline — restored, two-colour

The masthead is the single bold headline, first element on screen, above the
meta line and the ink hairline rule. Final text (after the staged counter
lands): **`200 lines → 3 causes`**, 40sp bold, rendered as one `TextView`
with a `SpannableString`: `200 lines → ` in ink `#1A1D21`,
**`3 causes` in signal red `#D93A1E`** (`ForegroundColorSpan` — plain
`android.text` API, no new dependency). During the count-up the label stays
single-colour ink; the red span is applied only to the final text. Do NOT
reintroduce the incident name ("Checkout failing — 03:14"). The black
`WarRoom` header band visible in the v2 capture is removed (DESIGN-SPEC §3
already says so — the capture shows the spec was not applied here).

## 3. Exact buildable spec (text-only revision)

| Element | Layout / size | Colour | Exact remaining words |
|---|---|---|---|
| Headline | 40sp bold, `SpannableString` (§2) | ink + red `3 causes` | `200 lines → 3 causes` |
| Meta | 14sp regular muted, unchanged | `#5C6470` | `INC-4815 · seed 4815 · 03:14–03:16 UTC` |
| Collapse bar | 4 `View`s, 10dp h, weights 64/119/9/8 | ink / `#D8D2C4` / amber / muted | — |
| Collapse line | 13sp muted, 8dp top margin | `#5C6470` | `64 kept · 119 duplicates · 9 stale · 8 unrelated` |
| Clock row | 20sp bold left + 13sp muted right | ink / muted | `03:21:30` + `3 of 3 crossed` |
| Chain row | 3 × 16dp dots, 2dp connectors, 12sp labels | state colours (from `Model.kt`) | `pay-gw checkout inventory` |
| Narration | 14sp regular muted, maxLines 2, END | `#5C6470` | exact `narrationAt()` string, demoted |
| SeekBar | unchanged | red progress / ink track | — |
| Card title | 24/20/18sp bold ink | `#1A1D21` | `#1 Payment gateway timeout` etc. |
| Share % | 28/22/18sp bold, rank colour | red / amber / ink | `82.9%` (score deleted) |
| Share bar | `ProgressBar`, 12/8/6dp h, under title | track `#E3DCCB`, progress rank colour | — |
| Edge-bar | `View`, 16/10/6dp wide | rank colour | — |
| For/against bar | 2 `View`s, 8dp h, weights = live counts | rank colour / `#5C6470` | — |
| For/against line | 13sp muted | `#5C6470` | `48 for · 2 against` |
| Evidence | 14sp mono, maxLines 2, END | ink | first live pinned line (§2e) |
| Evidence count | 13sp muted | `#5C6470` | `…and 47 more · 48 pinned` |
| GRAB / REJECT | unchanged (DESIGN-SPEC §4) | ranked as specified | `GRAB — APPLY THE FIX` / `GRAB` / `REJECT THIS CAUSE` |
| Footer | 12sp muted, unchanged | `#5C6470` | `Deterministic triage — no cloud calls, no LLM. Scores from the log lines.` |

Frame total for the text-only revision: **~79 words** (was 115, −31%).
Full screen: **~145 words** (was ~200, −28%). The residual bulk is the
evidence lines themselves (L055 alone is 18 words) and the narration —
which is why the icon revision in §4 goes further.

New drawables: `lamp_dot_pending.xml` only (oval, fill `#E3DCCB`, 1dp
`#5C6470` stroke). Everything else reuses `card_bg`, `lamp_dot`,
`seek_thumb`, the four button drawables and `ProgressBar` tinting already
in `MainActivity`.

## 4. Icon-led revision — "show don't tell" (Olly's direction)

Folded in after the text-only revision above. The headline stays the one
bold line and the mission-control identity (paper `#F4EFE6`, ink, signal red
reserved for #1 / GRAB / DOWN) is unchanged. Icons replace text labels
wherever the meaning can be carried visually; words survive only where an
icon would be ambiguous (card titles, the evidence line, the headline).

### 4.1 Icon inventory (all buildable in classic Views)

Icons are `VectorDrawable`s in `res/drawable/` (`<vector>` 24×24 viewport,
`<path>` with stroke, no fill) shown in `ImageView`s — a built-in Android
API, no dependency, no bundled font, works in the PICO emulator. Tinting is
`ImageView.setColorFilter()` / `android:tint` for state-varying icons;
fixed-colour icons bake the colour into `strokeColor`. Two exceptions use
plain text glyphs instead of vectors (see ✓/✕ below).

| Meaning | Icon | Size | Colour | Vector pathData (24×24 viewport, stroke 2, round caps/joins) |
|---|---|---|---|---|
| Agree / support | ✓ check | 18sp glyph in `TextView` (U+2713) — **not** a vector; Roboto carries it. Verify on emulator capture; fallback is the vector check below | rank colour | vector fallback: `M5,12 L10,17 L19,7` |
| Disagree / contradict | ✕ cross | 18sp glyph in `TextView` (U+2715), same fallback rule | muted ink `#5C6470` — **never red** (red-scarcity) | vector fallback: `M6,6 L18,18 M18,6 L6,18` |
| Kept | check in circle | 16dp `ImageView` | ink `#1A1D21` | circle `M12,21 C7,21 3,17 3,12 C3,7 7,3 12,3 C17,3 21,7 21,12 C21,17 17,21 12,21 Z` + `M8,12 L11,15 L16,9` |
| Duplicate | copy (two overlapping rects) | 16dp | ink | `M4,4 H15 V9 H4 Z M9,9 H20 V20 H9 Z` |
| Stale | clock | 16dp | amber `#D98E04` | circle as above + `M12,7 L12,12 L15.5,14` |
| Unrelated | circle with slash | 16dp | ink | circle as above + `M6,6 L18,18` |
| Service OK | check in circle | 20dp | OK green `#4CC38A` (from `Model.kt`) | as "kept" |
| Service DEGRADED | warning triangle | 20dp | DEGRADED `#E8B93E` | `M12,4 L21,20 L3,20 Z` + `M12,10 L12,14` + dot `M12,17.2 L12,17.2` (round cap renders the dot) |
| Service DOWN | cross in circle | 20dp | DOWN `#E5484D` | circle as above + `M9,9 L15,15 M15,9 L9,15` |
| Service RECOVERING | clock | 20dp | RECOVERING teal `#3EC6E8` | as "stale" — reuses that path, so **no new path to author**; "in progress" reads correctly |
| More evidence | stacked layers | 14dp | muted ink | `M12,3 L21,8 L12,13 L3,8 Z M3.5,12.5 L12,17 L20.5,12.5 M3.5,16 L12,20.5 L20.5,16` |
| Pinned | map pin | 14dp | muted ink | `M12,21 C12,21 5.5,15 5.5,9.5 A6.5,6.5 0 1,1 18.5,9.5 C18.5,15 12,21 12,21 Z` + inner circle `M12,12.5 C10.6,12.5 9.5,11.4 9.5,10 C9.5,8.6 10.6,7.5 12,7.5 C13.4,7.5 14.5,8.6 14.5,10 C14.5,11.4 13.4,12.5 12,12.5 Z` — the most complex path here; if it renders badly, fall back to the check-in-circle (a pinned line is a kept line) |
| GRAB | arrow down into tray | 20dp, inside the button, left of the word | white on #1, amber on #2, ink on #3 | `M12,3 L12,14 M7,9 L12,14 L17,9 M4,16 V20 H20 V16` |
| REJECT | ✕ cross (icon-only button) | 24dp icon, 48dp touch target | muted ink, outlined muted button | as "disagree" vector |

All icon paths use straight lines and cubic curves only — no arc (`A`)
commands except the pin's, which is the single riskiest path. Keep stroke
width 2 at 24×24 viewport; at 16–20dp display that reads as a clean pictogram,
not a hairline.

### 4.2 What changes vs the text-only revision (§3)

- **Collapse:** the one-line legend goes. Each of the four numbers is now
  preceded by its 16dp icon, laid out as four icon + bold-number pairs in one
  horizontal row, 8dp gaps, numbers 14sp bold ink monospace. Words: **4
  numbers, 0 words** (was 9 tokens). The stacked bar above is unchanged —
  icon shape and bar colour now say the same thing twice.
- **Service lamps → chain nodes with state icons.** Each chain dot becomes a
  20dp state icon (§4.1) in the state colour at scrub time, tinted in code
  exactly the way `lamp_dot` is tinted today (`backgroundTintList` pattern →
  `setColorFilter`). The 12sp service names stay underneath (pay-gw /
  checkout / inventory are already near-minimal). The per-lamp "· ok" /
  "· down" text is gone — the icon *is* the state.
- **Agree/disagree:** `48 for · 2 against` becomes **`✓ 48 · ✕ 2`** —
  18sp bold glyphs in rank colour (✓) and muted ink (✕), flanking the
  for/against bar. Same numbers, zero words. The bar segments use the same
  two colours, so glyph and bar reinforce each other; if a judge misses the
  glyphs, the bar still says it.
- **Narration strip: dropped entirely.** This is safe only because three
  things now carry what the sentence carried: the clock (`03:21:30`), the
  chain icons (which service is down *now*), and the SeekBar thumb (where in
  the incident). What is lost is the "next: inventory 03:16:00" look-ahead
  and the "recovering: …" list — both are voiceover material in a <3 min
  video with narration, not screen material. If the video is ever cut without
  a voiceover, restore the demoted narration from §3 instead.
- **Clock row:** `3 of 3 crossed` text is dropped — three filled chain icons
  say it. The clock `03:21:30` stays (20sp bold ink).
- **GRAB:** #1 becomes arrow-icon + **`GRAB`** (the words "— APPLY THE FIX"
  are deleted; the fix panel header `FIX — READY TO APPLY` already says it,
  inside the grabbed card). #2/#3: arrow-icon + `GRAB`, outlined as specified.
  Icon and text share the button's colour (white / amber / ink).
- **REJECT:** becomes an **icon-only `ImageButton`** — 24dp ✕, outlined muted
  (`btn_outline_muted`), 48dp minimum touch target (padding, not a bigger
  icon), `contentDescription = "Reject this cause"`. ✕ next to GRAB reads as
  dismiss/reject without words; TalkBack users get the description.
- **Evidence count:** `…and 47 more · 48 pinned` becomes
  **[layers icon] `+47` · [pin icon] `48`** — 14dp icons, 13sp numbers,
  muted ink. Two numbers, zero words.
- **Meta line:** `seed 4815` is dropped (meaningless to a judge):
  **`INC-4815 · 03:14–03:16 UTC`** (3 tokens). The seed stays in the bundle
  and the tests; it just never reaches the screen.
- **Footer:** shortened to **`Deterministic triage — no cloud calls, no LLM.`**
  (6 tokens; "Scores from the log lines." deleted — the for/against bar and
  the share bar *show* the scoring).

### 4.3 Re-done word count (icon-led)

Same counting rule. Frame at 03:21:30 (what the video actually shows):

| Element | Icon-led frame | Words |
|---|---|---|
| Headline | `200 lines → 3 causes` | 5 |
| Meta | `INC-4815 · 03:14–03:16 UTC` | 3 |
| Collapse | 4 icon + number pairs | 4 (numbers only) |
| Clock row | `03:21:30` | 1 |
| Chain row | 3 state icons + names | 3 |
| Card #1 | title 4 + `82.9%` 1 + `✓ 48 · ✕ 2` 2 + L058 14 + `+47 · 48` 2 + `GRAB` 1 + REJECT 0 | 24 |
| Card #2 (title + share visible) | title 5 + `10.9%` 1 | 6 |
| **Icon-led frame total** | | **47** |
| v2 frame (baseline) | | 115 |
| Text-only revision (§3) frame | | ~79 |

Full scrollable screen, icon-led: **~93 words** (v2 ~200; text-only ~145).
So icons take the frame from 115 → 47 (**−59%** vs v2, **−41%** further than
the text-only revision) and the full screen from ~200 → ~93 (**−54%**).
The largest remaining block is now the single evidence line itself (L055,
18 words on C3) — that is the floor unless the evidence line is also cut to
message-only (dropping the `L055 · 03:13:58` prefix saves 2 tokens per card;
not recommended — the ID + timestamp is the pin reference the narrator cites).

### 4.4 Three-second glance test (icon-led)

Procedure: freeze the emulator frame at 03:21:30, show it to a viewer who
has not seen the app, for 3 seconds, at 50% scale (a proxy for video
compression + headset-room distance). Ask four questions; pass = 4/4.

1. Which cause wins, and by roughly how much? — Red #1, bar ~8× #2, 28sp `82.9%`.
2. Is the top evidence solid or contested? — `✓ 48` vs `✕ 2`, for-segment ~96% of the bar.
3. Did the fault spread, and to what? — Three filled chain icons, pay-gw → checkout → inventory.
4. How much of the 200 lines survived? — Stacked bar + 4 icon/number pairs; kept 64.

**Verdict: passes, conditionally.** The condition is one spoken line in the
video narration, once, early: *"ticks agree, crosses argue"* (or the
equivalent in the script). The ✓/✕ mapping is the only icon whose meaning is
conventional rather than self-evident; everything else is redundant (glyph +
bar colour, icon + number, dot + name). If that line is cut, the fallback is
the text-only `48 for · 2 against` from §3 — the bar still carries the
meaning, the words just return. Fail conditions that must be checked on the
emulator capture, not assumed: any ✓/✕ rendering as a tofu box (→ use the
vector fallbacks); any icon illegible at 50% scale (→ bump that icon one size
step, 16dp → 20dp); the pin icon rendering as a blob (→ fall back to
check-in-circle).

### 4.5 Icons: what is NOT buildable — flagged, not fudged

- **A hand / grab pictogram.** A recognisable grabbing hand needs many
  curves and reads as a blob at 20dp. **Dropped.** Replaced by the
  download-arrow-into-tray (§4.1), which reads as "take / apply this".
- **Per-service pictograms** (card for pay-gw, cart for checkout, box for
  inventory). Each is drawable in isolation, but at 12–16dp beside a state
  icon they are ambiguous (is that a card or a rectangle?) and they would
  fight the state icon for attention. **Dropped.** Service names stay as
  12sp text; the state icon carries the visual meaning.
- **Donut / pie share chart, sparkline of error rate, curved wavefront
  path, gradient fills.** Need a custom `View` with `onDraw` / shaders.
  Technically possible in Views, but out of scope for this reskin, untested
  in the emulator, and unnecessary — the horizontal bars already encode the
  same quantities. **Dropped.**
- **48-dot count strips** (one dot per supporting line). 144 tiny views,
  unreadable at card width, heavy to lay out. **Dropped** — the stacked bar
  is the proportional encoding.
- **Tick marks / labelled axis on the SeekBar.** No API for it; overlaying
  positioned views inside a `ScrollView` is fragile. **Dropped** — the chain
  row above the SeekBar is the labelled track.
- **Emoji as icons** (📌, ✅, ❌ in a `TextView`). Renders from the system
  font with no new files, but emoji style varies by emulator image, clashes
  with the mission-control palette (a yellow ✅ breaks red-scarcity), and is
  unreadable if the font lacks the glyph. **Not used.** Vector drawables or
  the ✓/✕ text glyphs only.
- **Icon-only GRAB.** The download arrow alone does not say "grab this
  cause and apply its fix" — it could read as "download". The single word
  `GRAB` stays. Only REJECT goes fully icon-only, because ✕ beside GRAB is
  unambiguous and rejection is the secondary action.

Accessibility note (applies to every icon-only element): `contentDescription`
on the REJECT `ImageButton` and on each chain state icon (e.g. "pay-gw down",
"checkout ok" — built from service name + `state.displayName`, both already
in code). Decorative icons (`layers`, `pin`, collapse icons) get
`contentDescription = null` / `importantForAccessibility = NO` so TalkBack
reads the adjacent number, not the icon.

## 5. Highest-upside recommendation + ranked fixes

**Highest upside — the for/against stacked bar with ✓/✕ (§2b + §4.2).**
It is the only encoding here that reveals something the numbers hide: C2 is
net-contested (5 against > 4 for) and C3 is 3-to-1 against, while C1 is
near-unanimous. No percentage says that. It also kills the longest sentence
on every card and it re-renders for free on scrub/reject (the weights come
from `liveSupport()` / `liveContradict()`). Everything else in this report is
presentation; this one changes what a judge *learns* in 3 seconds.

| # | Fix | Observable acceptance condition (emulator capture at 03:21:30) |
|---|---|---|
| 1 | For/against bar + ✓/✕ (§2b, §4.2) | C1 bar ~96% rank-red, `✓ 48 · ✕ 2`; C2 against-segment visibly longer than for-segment; C3 against-segment ~3× for-segment; support sentence gone from all cards. |
| 2 | One-line evidence + icon count (§2e, §4.2) | #1 card shows exactly one evidence line (L058) + `[layers] +47 · [pin] 48`; L059 and the overflow sentence gone; no card shows 2 evidence lines. |
| 3 | Headline restored, two-colour (§2 headline) | First element on screen is `200 lines → 3 causes`, 40sp, `3 causes` in `#D93A1E`; black `WarRoom` band absent; no incident name anywhere. |
| 4 | Collapse stacked bar + icon/number pairs (§2c, §4.2) | One 10dp bar, pale duplicate segment ~60% of width; four icon + number pairs, zero words; the four chips gone. |
| 5 | Rank spine: bar under title, thickened by rank, score deleted, edge-bar widened (§2a) | #1 bar 12dp nearly full-width, #2 8dp stub, #3 6dp sliver; no "score" string on any card; edge-bars 16/10/6dp. |
| 6 | Time axis: clock + chain state icons, narration dropped (§2d, §4.2) | Clock `03:21:30` 20sp bold; three state icons pay-gw → checkout → inventory (DOWN icon red at 03:14:07 scrub, all-OK check-circles at 03:21:30); no narration sentence; no six-lamp "· ok" row. |
| 7 | Icon-led GRAB / REJECT (§4.2) | #1 GRAB is solid red, arrow icon + `GRAB` only; REJECT is a 48dp icon-only ✕ button with contentDescription; "— APPLY THE FIX" and "REJECT THIS CAUSE" strings gone. |

## 6. Risks / what this lens does NOT cover

- **Glyph risk:** ✓ (U+2713) / ✕ (U+2715) are assumed present in the emulator's
  Roboto. If the capture shows tofu boxes, swap to the vector fallbacks in
  §4.1 — same sizes, same colours, one extra drawable each.
- **Pin risk:** the pin path (§4.1) is the only path with an arc command; if
  it renders wrong, use check-in-circle. The count line still works — the
  number 48 is the information, the pin is decoration.
- **Narration drop (§4.2) assumes a voiced video.** A silent cut needs the
  demoted narration from §3 restored. The code change is one `TextView`
  visibility toggle, not a redesign.
- **Lamp drop is bundle-specific** (§2d): auth/db/shipping never flip in
  `incident-4815.json`. A future bundle that flips db must put db back in
  the chain row.
- **`livePinned.first()` ordering** (§2e): true for the bundle as shipped
  (L058 / L076 / L055 first). Re-check if the bundle is ever re-ordered.
- **Score deletion** (§2a) removes the only on-screen trace of the raw
  scorer output. The scorer still computes it and the tests still assert it;
  if a technical judge asks for it, it belongs in the video voiceover or the
  footer, not on the card.
- This lens does not cover video scripting, the staged-reveal timing, or
  whether the emulator capture blooms the paper — those belong to the
  glance / credibility lenses and DESIGN-SPEC §8's verification gate.

## 7. Spec deltas vs DESIGN-SPEC v1.0 (for the coordinator)

1. §5 share line `"82.9% · score 79.78"` → `"82.9%"` only (score deleted).
2. §3 edge-bar fixed 12dp → 16/10/6dp by rank; share bar fixed 8dp → 12/8/6dp by rank.
3. §3 evidence max 2 lines → exactly 1 line (`livePinned.first()`).
4. §3 collapse 4 outlined chips → 10dp stacked bar + one line (§3) or icon/number pairs (§4).
5. §3 lamp row (6 lamps with "· ok" labels) → 3-node causal chain with state icons; non-flipping services dropped.
6. §3 narration 16sp bold → 14sp regular muted (§3) or dropped (§4).
7. §4 GRAB #1 text `"GRAB — APPLY THE FIX"` → icon + `"GRAB"`; REJECT text → icon-only.
8. §3 masthead single-colour ink → two-colour `SpannableString` (`3 causes` red).
9. New drawables: `lamp_dot_pending.xml` (§3) + icon vectors in §4.1
   (`ic_check_circle`, `ic_copy`, `ic_clock`, `ic_slash_circle`,
   `ic_check`, `ic_cross`, `ic_warning`, `ic_cross_circle`, `ic_layers`,
   `ic_pin`, `ic_download_tray`). All plain `<vector>` + stroke; no new
   dependencies, no bundled font, no custom `View`, no shaders.
10. Meta line: `seed 4815` dropped (§4.2); footer shortened (§4.2).
