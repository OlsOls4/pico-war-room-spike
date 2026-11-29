# Glance legibility — War-Room v2 (de-text specialist)

Lens: GLANCE LEGIBILITY / VIDEO READABILITY. Source: `~/workspace/pico-mac/triage-v2.png`
(frame at 03:21:30, scrolled to top). Cross-checked against `MainActivity.kt` (v2, mission-control)
and `DESIGN-SPEC.md` v1.0. No code touched, no data invented.

Counting rule: one word = one whitespace-separated token. Hyphenated compounds
(`pay-gw`, `connect_timeout=30s`), IDs (`L055`), times (`03:21:30`), numbers and
percentages (`82.9%`, `79.78`) each count as one. `·`, `—`, `…` are separators, not words.

## 1. Word count — 115 words visible in this frame

| Element | Text counted | Words |
|---|---|---|
| Header band | `WarRoom` | 1 |
| Header meta | `INC-4815 · seed 4815 · 03:14–03:16 UTC` | 5 |
| Collapse chips | `KEPT 64` (2) + `DUPLICATE 119` (2) + `STALE 9` (2) + `UNRELATED 8` (2) | 8 |
| Time-axis narration | `03:21:30 — all services ok · fault crossed pay-gw, checkout, inventory · all recovered` | 11 |
| Lamp labels (6 lamps) | `pay-gw · ok`, `checkout · ok`, `inventory · ok`, `auth · ok`, `db · ok`, `shipping · ok` — 2 each | 12 |
| Card #1 title | `#1 Payment gateway timeout` | 4 |
| Card #1 share | `82.9% · score 79.78` | 3 |
| Card #1 support line | `support 48 of 48 lines live at 03:21:30 · contradicts 2 of 2 · pinned 48` | 14 |
| Card #1 evidence L055 | `L055 03:13:58 pay-gw deploy v2.14.3 finished; config drift detected: connect_timeout=30s (expected 5s) — upstream closes idle connections at 5s` | 18 |
| Card #1 evidence L058 | `L058 03:14:07 pay-gw connect timeout after 30s — first ERROR after deploy v2.14.3 (attempt 1/3)` | 14 |
| Card #1 overflow | `…and 47 more live evidence lines (49 pinned in total)` | 10 |
| Card #1 buttons | `GRAB — APPLY THE FIX` (4) + `REJECT THIS CAUSE` (3) | 7 |
| Card #2 title (partially visible) | `#2 Database connection pool exhausted` | 5 |
| Card #2 share (partially visible) | `10.9% · score 10.5` | 3 |
| **Total visible in frame** | | **115** |

Not in this frame (below the fold, not counted above): card #2 support/evidence/buttons,
all of card #3 (`Bad deploy v2.14.3`, 6.2%), and the footer
(`Deterministic triage — no cloud calls, no LLM. Scores from the log lines.`, 12 words).
The full scrollable screen is therefore materially heavier than 115 — roughly ~200 words
once #2/#3 evidence, buttons and footer are included. Any "half the words" target must be
judged on the frame the video actually shows, which is the 115 above.

Note: the black `WarRoom` header band is still present in v2 although DESIGN-SPEC §3 says
"No full black header band". It costs 1 word and, worse, a full-width black strip of vertical
space at the top of every shot.

## 2. Diagnosis — what a judge cannot read at video glance-distance

The video is <3 min, emulator-only, ~3 seconds per shot. In the capture the panel fills
~80% of frame width; in the headset-room video it will read smaller, and compression will
eat thin grey mono first. Only two elements survive that: the #1 title (24sp bold ink) and
the #1 share (28sp bold red). Everything at 13–14sp in muted ink or monospace is
below the glance threshold — present as texture, not as information.

Ranked worst offenders (severity = words × unreadability × redundancy):

1. **SEVERE — Card #1 evidence lines (32 words, 28% of the whole frame).** Two 14sp
   monospace log lines, one wrapping to two lines. At glance distance a judge sees grey
   static, not evidence. They also duplicate the card: L058 restates the title
   ("connect timeout") and L055's config-drift detail (`connect_timeout=30s (expected 5s)`)
   is voiceover material, not screen material. The verbatim log proves nothing in 3 seconds
   that one short pinned line would not prove.
2. **SEVERE — Card #1 support line (14 words, 13sp muted).** `support 48 of 48 lines live
   at 03:21:30 · contradicts 2 of 2 · pinned 48` is accounting jargon in the smallest,
   lowest-contrast type on the card. It repeats numbers the chips (`KEPT 64`) and the share
   (`82.9%`) already imply, and repeats the clock the narration already shows. Three
   counts crammed into one sentence; none of them is individually legible.
3. **HIGH — `score 79.78` / `score 10.5` (3 tokens per card).** False precision that
   competes directly with the share % sitting next to it. A judge cannot use 79.78 in
   3 seconds, and rank is already encoded three ways (card size, edge-bar colour, #1/#2/#3).
   The score is the single most deletable number on the screen.
4. **HIGH — Lamp row (12 words, 6× `· ok`).** At 03:21:30 every lamp is green and every
   label says `ok` — six repetitions of a word the dot colour already says. The service
   names repeat the narration's `pay-gw, checkout, inventory`. The row reads as a
   sentence of "ok ok ok ok ok ok".
5. **MEDIUM — Narration (11 words).** `all services ok · fault crossed pay-gw, checkout,
   inventory · all recovered` is a full sentence doing the lamps' job (which services, what
   state) and the scrubber's job (where in time). Only the clock and the outcome need words.
6. **MEDIUM — Buttons (7 words on #1).** `GRAB — APPLY THE FIX` and `REJECT THIS CAUSE`
   spell out what the solid-red button, the card context and the voiceover already say.
   `THIS CAUSE` is pure filler; `APPLY THE FIX` restates the fix panel that appears on grab.
7. **MEDIUM — Header meta (5 words).** `INC-4815 · seed 4815 · 03:14–03:16 UTC` is
   provenance, not story. It is the first thing under the masthead and the least useful:
   no judge decision in 3 seconds turns on the seed number.
8. **LOW — Overflow line (10 words).** `…and 47 more live evidence lines (49 pinned in
   total)` restates the support line's `pinned 48` (and disagrees with it by one — 49 pinned
   in total vs 48 — which a careful judge will notice and a glancing judge cannot resolve).
9. **KEEP — Collapse chips (8 words).** The one dense element earning its words: four
   labels + four numbers *are* the 200→3 story in miniature. Do not cut these.
10. **KEEP — Titles + shares.** `#1 Payment gateway timeout` + `82.9%` is the whole
    verdict. These are the only words that must get bigger, not fewer.

What is doing work a visual could do: rank (already card size + edge-bar + GRAB style —
the `#1` prefix and the score are the 4th and 5th encodings); share (the progress bar's
length already shows it — the `%` number is the one textual anchor worth keeping, the
score is not); lamp state (dot colour = state, `ok` is redundant); support/contradict
(dot/tally icons + two numbers); evidence volume (one pinned line + a `+47` count, not
two verbatim lines); fault spread (lamp colours along the scrubber, not a list of names
in the narration).

## 3. Proposed de-texted revision (element-by-element)

Headline restored, per brief: **`200 lines → 3 causes`** — large ink type, `3 causes` in
signal red. It is the single bold headline, 4 tokens, and is NOT counted as part of the
text problem. Incident name (`Checkout failing — 03:14`) is NOT reintroduced.

| Element | CUT | Becomes VISUAL instead | Replacement wording (exact) | Words before → after |
|---|---|---|---|---|
| Black header band | `WarRoom` (band deleted outright; frees the strip for the headline) | — (entry name lives in narration) | — | 1 → 0 |
| Headline (restored) | — | — | `200 lines → 3 causes` | 0 → 4 |
| Header meta | `INC-4815 · seed 4815 · 03:14–03:16 UTC` entirely | Axis range shown by scrubber end ticks (below) | — | 5 → 0 |
| Collapse chips | Nothing | — (labels stay; numbers stay bold mono) | `KEPT 64 · DUPLICATE 119 · STALE 9 · UNRELATED 8` (unchanged) | 8 → 8 |
| Scrubber ends (new) | — | Position on the track | `03:12` … `03:21` (end labels only) | 0 → 2 |
| Narration | `all services ok · fault crossed pay-gw, checkout, inventory · all` | Lamp colours + scrubber position show which services and that the fault crossed | `03:21:30 — all recovered` | 11 → 3 |
| Lamp labels | All six `· ok` (6 words) | Dot colour IS the state (green = ok, red = down, amber/teal as before) | `pay-gw  checkout  inventory  auth  db  shipping` (names only) | 12 → 6 |
| #1 title | Nothing | — | `#1 Payment gateway timeout` (unchanged) | 4 → 4 |
| #1 share | `score 79.78` | Bar length + rank size/colour carry rank; `%` stays as the anchor | `82.9%` | 3 → 1 |
| #1 support line | Whole 14-word sentence | Tally icons under the bar: green ✓ count = support, red ✗ count = contradict | `✓48  ✗2` | 14 → 2 |
| #1 evidence | L055 line entirely (18 words); L058 trimmed to its gist | One pinned line proves pinning; volume shown by the count below | `L058 · 03:14:07 · pay-gw connect timeout after 30s` | 32 → 7 |
| #1 overflow | `…and 47 more live evidence lines (49 pinned in total)` | Count chip | `+47 more` | 10 → 2 |
| #1 GRAB | `— APPLY THE FIX` | Solid red button + fix panel on grab carry the meaning | `GRAB` | 4 → 1 |
| #1 REJECT | `THIS CAUSE` | Card context (button sits inside the cause card) | `REJECT` | 3 → 1 |
| #2 title/share (visible part) | `score 10.5` | As #1 | `#2 Database connection pool exhausted` + `10.9%` | 8 → 6 |
| #2/#3 below fold | Same pattern as #1 (support sentence → `✓n ✗n`; 2 evidence lines → 1 short line; overflow → `+N more`; `score` cut; buttons → `GRAB` / `REJECT`) | — | Per-card same templates | — |
| Footer | `Deterministic triage — no cloud calls, no LLM. Scores from the log lines.` entirely (12 words) | Claim moves to voiceover / video end card | — | 12 → 0 (off-frame) |
| Reset button (when shown) | `— restore all causes, release grab` | Button position + voiceover | `RESET` | 7 → 1 |
| Fix panel, grabbed state (not in this shot) | `— READY TO APPLY` (header) and `Expected effect:` label | Green tint block + green bold effect text are self-evident | Header `FIX`; effect line keeps its text, label cut | saves 5 per grab |
| Rejected card (not in this shot) | Nothing in the label (`REJECTED <title>` stays — it is the state) | Dimming + position already signal it | `RESTORE` (unchanged, 1 word) | — |

### Proposed frame total: 47 words (was 115)

Headline 4 + chips 8 + scrubber ends 2 + narration 3 + lamps 6 + #1 card 18
(title 4 + share 1 + tally 2 + evidence 7 + overflow 2 + GRAB 1 + REJECT 1) + #2 visible 6
(title 5 + share 1) = **47 words, 41% of the current 115** — meets the "roughly half or
fewer" target with the restored headline included. If the black `WarRoom` band were kept
it would be 48; deleting it is recommended (it also implements DESIGN-SPEC §3).

What must NOT be cut for truth: the four collapse numbers (64/119/9/8), the three shares
(82.9/10.9/6.2%), the support/contradict counts (48/2, 4/5, 2/6 — now as tallies), one
real pinned evidence line per card with its real ID and timestamp, and the axis range
(now as `03:12`/`03:21` end ticks + the narration clock). Nothing above changes a number.

## 4. Highest-upside recommendation + ranked fixes

**Highest upside: delete the #1 evidence block + support line as written (46 words, 40%
of the frame) and replace with one short pinned line + `✓48 ✗2` tally + the existing share
bar.** It is a single change, it removes the only grey-mono wall on the screen, and it is
what makes the #1 title + `82.9%` — the verdict — readable in the 3-second shot. Every
other cut is incremental; this one changes whether the shot works at all.

Ranked fixes, each with an observable acceptance condition (judge test: show the shot for
3 seconds, hide it, ask):

1. **Evidence + support → 1 line + tally (above).** *Accept:* judge names the #1 cause
   and its share (`Payment gateway timeout`, `82.9%`) within 3 seconds, and can point to
   one real pinned log line (ID + time) as proof it is evidence-backed.
2. **Cut `score` from every share line.** *Accept:* judge names the #1 share without
   hesitating between two numbers; no judge quotes `79.78` as the share.
3. **Restore `200 lines → 3 causes` as the masthead; delete the black `WarRoom` band and
   the meta line.** *Accept:* judge states the triage result (`200 → 3`) unprompted
   within 3 seconds of the opening shot; no judge mentions the seed or incident number.
4. **Cut all six `· ok` from lamps; keep names only.** *Accept:* judge can say which
   services are shown and that all are ok at 03:21:30 from dot colour alone, without
   reading the word `ok`.
5. **Shorten narration to clock + outcome (`03:21:30 — all recovered`).** *Accept:* judge
   can state the end time and that everything recovered, without recalling the crossed-
   service list from the narration (lamps/scrubber carry that).
6. **Buttons to single verbs (`GRAB` / `REJECT`, `RESET`).** *Accept:* judge can say what
   the red button does (`grab the fix`) from colour + position + the single word, in the
   grab shot.
7. **Delete the footer from the triage frame.** *Accept:* the triage shot contains no
   12sp text at all; the deterministic claim is heard in narration instead.
8. **Fix the overflow contradiction exposed by the count:** `pinned 48` (support line)
   vs `49 pinned in total` (overflow) disagree by one. Whichever tally survives, it must
   be one number, in one place. *Accept:* the frame contains exactly one pinned count
   for #1, and it matches the bundle (49 pinned in total per the overflow; 48 live at
   03:21:30 per the support line — do not conflate live vs total on screen).

## 5. Risks / what this lens does NOT cover

- One short evidence line proves pinning but hides the config-drift detail (`connect_timeout=30s
  (expected 5s)`) that makes C1 causally convincing; that detail must move to narration,
  or the C1 verdict rests on the title alone. This lens accepts that trade for the 3-second
  shot; the technical judge's need for mechanism is a narration problem now, not a screen one.
- Cutting `score` removes the only on-screen trace of the scorer's internal ranking signal.
  Rank is still triple-encoded (size, edge-bar, #N), so nothing about the verdict is lost —
  but if a judge asks "why #1 over #2", the answer is the tally + evidence, not a score.
- Lamp names alone (no state word) rely on the judge knowing green = ok. That is the
  standard convention and the dots are large (12dp), but at scrub moments where a lamp is
  red, the name + red dot must be big enough to pair at a glance — verify on the emulator
  capture at 03:14:00, not just at the all-green end state.
