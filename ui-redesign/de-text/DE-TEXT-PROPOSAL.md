# De-texted revision — reconciled proposal (for judges)

Synthesis of the three de-text specialists (glance, visual, credibility) + Olly's
"Show don't tell, icons etc." direction. All three specialists agree on: cut `score`,
one evidence line per card + a count, restore the `200 lines → 3 causes` headline,
delete the black WarRoom band, no incident name, plain/visual support counts.
Disagreements are flagged below for the judges to rule on.

## Baseline (v2, mission-control)
115 words visible in the 03:21:30 frame, ~200 across the full scroll. Source:
`~/workspace/pico-mac/triage-v2.png`. Spec: `DESIGN-SPEC.md` v1.0.

## Proposed de-texted revision (icon-led)

| Element | v2 | De-texted | Words |
|---|---|---|---|
| Header band | Black `WarRoom` band | REMOVED | 1 → 0 |
| Headline (restored) | absent | `200 lines → 3 causes`, 40sp bold, `3 causes` in signal red `#D93A1E` (SpannableString) | 0 → 5 |
| Meta | `INC-4815 · seed 4815 · 03:14–03:16 UTC` | `INC-4815 · 03:14–03:16 UTC` (seed dropped) | 5 → 3 |
| Collapse | 4 outlined chips `KEPT 64 / DUPLICATE 119 / STALE 9 / UNRELATED 8` | 10dp stacked bar (weights 64/119/9/8; ink / `#D8D2C4` / amber / muted) + 4 icon+number pairs (check-circle 64, copy 119, clock 9, slash-circle 8), 14sp bold mono numbers | 8 → 4 (numbers only) |
| Time axis | 11-word narration sentence + 6 lamps with `· ok` | Clock row `03:21:30` 20sp bold ink (left); chain row: 3 state icons 20dp (pay-gw, checkout, inventory) + 12sp names + 2dp connectors; narration strip DROPPED; SeekBar unchanged | 23 → 4 |
| Card title | `#1 Payment gateway timeout` 24sp | unchanged | 4 → 4 |
| Share | `82.9% · score 79.78` | `82.9%` only (score deleted) | 3 → 1 |
| Share bar | 8dp under share line | Moved under title, thickened by rank: #1 12dp, #2 8dp, #3 6dp; track `#E3DCCB`, progress rank colour | 0 → 0 |
| Edge-bar | 12dp all ranks | Widened by rank: #1 16dp, #2 10dp, #3 6dp | 0 → 0 |
| Support line | `support 48 of 48 lines live at 03:21:30 · contradicts 2 of 2 · pinned 48` (14 words) | For/against stacked bar 8dp (weights = liveSupport/liveContradict; for = rank colour, against = muted ink) + glyph tally `✓ 48 · ✕ 2` (18sp bold; ✓ rank colour, ✕ muted) | 14 → 2 |
| Evidence | 2 monospace lines (L055 18w + L058 14w) | Exactly ONE line per card (see below) + count line | 32 → ~16 |
| Evidence count | `…and 47 more live evidence lines (49 pinned in total)` (10 words) | Layers-icon `+47` · pin-icon `48` (live counts at scrub time: live pinned 48 − 1 shown) | 10 → 2 |
| GRAB | `GRAB — APPLY THE FIX` solid red | Arrow-icon + `GRAB` (solid red #1, outlined amber #2, outlined ink #3) | 4 → 1 |
| REJECT | `REJECT THIS CAUSE` outlined | Icon-only ✕ ImageButton, 24dp icon, 48dp touch target, contentDescription "Reject this cause" | 3 → 0 |
| Footer | `Deterministic triage — no cloud calls, no LLM. Scores from the log lines.` (12 words) | `Deterministic triage — no cloud calls, no LLM.` | 12 → 6 |
| Fix panel / grabbed / rejected | unchanged | unchanged (fix panel keeps "Expected effect" line) | — |

**Frame total: ~47 words** (was 115, −59%). **Full screen: ~93 words** (was ~200, −54%).
Largest remaining block is the single evidence line (L055, ~16 words on C1/C3).

## Evidence line per card — OPEN QUESTION for judges

- **Credibility specialist's pick (recommended by coordinator):** C1 = trimmed L055
  (the mechanism: `deploy v2.14.3: config drift — connect_timeout=30s (expected 5s);
  upstream closes idle connections at 5s` — deletion-only trim, ID + timestamp kept);
  C2 = L133 (`connection wait 850ms (pool nearly full)` — the only C2 line showing harm);
  C3 = trimmed L055 again (C3's evidence is only L055+L058 borrowed from C1; showing
  the same line paired with `2 agree · 6 disagree` reveals it is a shadow of C1).
  Reasoning: L055 proves WHY #1 wins (the 30s-vs-5s mechanism); L058 only proves THAT
  it broke, and restates the title.
- **Glance + visual specialists' pick (dissent):** deterministic rule `livePinned.first()`:
  C1 = L058 (`pay-gw connect timeout after 30s — first ERROR after deploy v2.14.3`),
  C2 = L076 (`db pool 38/40 connections in use`), C3 = L055. Shorter, no curation,
  but L058 restates the title and L076 is a reading, not harm.
- Judges: rule on which single line per card best grounds the verdict at a glance
  without losing the WHY. The coordinator leans L055/L133/L055 (credibility) but will
  follow the judges if they find L058/L076/L055 reads better at video distance.

## Pinned-count resolution (glance flagged 48 vs 49)
Support line said `pinned 48`, overflow said `49 pinned in total`. Resolution: the
screen shows LIVE counts at the scrub time only — live pinned at 03:21:30 is 48, so
the count line is `+47 · 48` (48 live − 1 shown). The "49 total" scorer distinction
never reaches the screen. One number per idea.

## Icons (Olly: "show don't tell")
Vector drawables in `res/drawable/` (24×24 viewport, stroke 2, round caps/joins),
per `specialist-visual.md` §4.1: `ic_check_circle`, `ic_copy`, `ic_clock`,
`ic_slash_circle`, `ic_check`, `ic_cross`, `ic_warning`, `ic_cross_circle`,
`ic_layers`, `ic_pin`, `ic_download_tray`, `lamp_dot_pending`. ✓/✕ are text glyphs
U+2713/U+2715 (18sp bold) with vector fallbacks if the emulator shows tofu.
Grabbing-hand pictogram, per-service pictograms, donut/sparkline, emoji-as-icons:
NOT buildable / dropped (see visual §4.5). Icon-only GRAB dropped (ambiguous);
only REJECT goes fully icon-only. `contentDescription` on REJECT and chain icons.

## Video narration note (not a screen element)
The ✓/✕ mapping is the one icon whose meaning is conventional, not self-evident.
The video narration should say "ticks agree, crosses argue" once, early. If that
line is cut, fall back to the text-only `48 for · 2 against`. If the video is ever
cut without voiceover, restore the demoted narration strip (one visibility toggle).

## Constraints (unchanged)
Classic Android Views only. Frozen: Scorer.kt, RoomState.kt, TimeAxis.kt,
TriageState.kt, Model.kt, Json.kt, incident-4815.json. No tests modified. Fixed data:
200→3, C1 82.9% (48/2), C2 10.9% (4/5), C3 6.2% (2/6), collapse 64/119/9/8,
axis 03:12:00–03:21:30. Mission-control identity kept (paper, ink, signal red,
amber, lamps, edge-bars, ranked GRAB). No incident name.
