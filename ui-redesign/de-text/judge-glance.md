# Judge verdict — Glance Legibility + Polish / Spatial Identity (de-texted revision)

## Verdict: APPROVE WITH CHANGES

**Most consequential finding:** The 3-second glance test fails on exactly one of its four
questions — (c) "did the fault spread, and to what?" At the 03:21:30 end frame the chain
row is three identical green check-circles, and the narration strip that used to say
"fault crossed pay-gw, checkout, inventory" is dropped. The money shot no longer shows
the crossing at all. That is a Spatial Experience Design loss (25% of the judging) for a
fix that costs three words. Restore the spread fact before implementation (see change #1).

## 1. The 3-second glance test (mental, 50% scale, naive judge, end frame 03:21:30)

| # | Question | Result |
|---|---|---|
| (a) | Name the #1 cause and its share | **PASS.** `#1 Payment gateway timeout` 24sp bold + `82.9%` 28sp red + a 12dp near-full-width red bar + 16dp red edge-bar. Four redundant channels; any one survives compression. Strongest element on the frame. |
| (b) | Is the top evidence solid or contested? | **CONDITIONAL PASS.** `✓ 48 · ✕ 2` at 18sp bold plus a for/against bar that is ~96% rank-red: the *asymmetry* reads without any narration — a judge sees "overwhelmingly one-sided". What needs the narration line ("ticks agree, crosses argue") is only the *direction* of the mapping, and ✓=yes / ✕=no is a strong enough convention that most judges get it anyway. The bar is the real carrier here; the glyphs are confirmation. |
| (c) | Did the fault spread, and to what? | **FAIL.** Three green check-circles say "all fine now" — identical to a frame in which nothing ever happened. There is no crossed-vs-uncrossed contrast left (all three chain nodes are crossed), no spread sentence, and the SeekBar thumb at the far right only says "end of window". A judge who sees only this shot cannot state that the fault crossed three services. |
| (d) | How much of the 200 lines survived? | **PASS.** `200 lines → 3 causes` at 40sp bold is the single biggest thing on screen, and the collapse bar + four icon/number pairs confirm it (`64 kept`). The headline alone answers this question. |

**Fix for (c) (cheapest, unambiguous):** restore a crossed-count token in the clock row —
`03:21:30 · crossed 3 of 6` (4 words). It also restores the blast-radius denominator
(3 of 6, not 3 of 3) that the lamp drop silently deletes. Do not rely on the scrub
sequence to carry the spread: the end frame is the shot judges remember.

## 2. Mission-control identity — kept, with one narrowing

Kept intact: warm paper, ink, signal red reserved for #1 / GRAB / DOWN, amber for #2,
lamps (as chain state icons), edge-bars widened by rank, ranked GRAB (solid red #1 /
outlined amber #2 / outlined ink #3). The identity survives because the cuts are words,
not signals.

- **Dropped black WarRoom band — good cut, no identity damage.** DESIGN-SPEC §3 already
  forbids it; v2 was in spec violation. Removing it is spec compliance and frees the
  strip for the restored headline.
- **Dropped narration strip — acceptable only for the voiced cut.** The strip was the
  mission-control chatter, not the identity, but it was also the only place the crossing
  was *stated*. Its loss is exactly what fails test (c). Approved on condition that
  change #1 restores the spread fact visually, and the proposal's own rule stands: a
  silent/voiceless cut must restore the demoted narration (one visibility toggle).
- **Icon-only REJECT (✕) — NOT unambiguous; change it.** ✕ next to GRAB does read as
  dismiss/reject in isolation. The problem is on this card specifically: ✕ is already
  the disagree glyph in the tally (`✓ 48 · ✕ 2`) two lines above. Same glyph, two
  meanings, one card — a glancing judge can read the button as "2 lines disagree"
  bleed-over, or the tally as a reject affordance. One word is not worth a glyph
  collision. Restore `✕ REJECT` (icon + word) or text-only `REJECT`.
- **Dropped auth/db/shipping lamps — honest for this bundle, but a real spatial cost.**
  Verified bundle-specific (they never flip in `incident-4815.json`), and the proposal
  flags the caveat, so it is not a fabrication. But it shrinks the monitored world from
  six services to three and deletes the "blast radius was bounded" fact — part of the
  spatial story. Cheap mitigation: keep the three non-flipping services as small muted
  dots (no names, no words) in the chain row, so the frame still reads "3 of 6 crossed".
  If a future bundle flips db, db rejoins the chain as a state icon (proposal's caveat).

**Cuts that must NOT be made (none of them are in this proposal — keep it that way):**
the disagree count / for-against bar; the monospace evidence line with line ID +
timestamp; ranked GRAB and rank-width edge-bars; the share bar; the four collapse
numbers; the fix panel and its "Expected effect" line. Any of those would damage the
identity or the credibility, not just the look.

## 3. Are the icons self-evident at video distance?

- **Pass:** ✓/✕ (convention + bar redundancy), check-circle = OK / cross-circle = DOWN /
  warning triangle = DEGRADED (standard state iconography), download-arrow on GRAB
  (word `GRAB` sits next to it), layers `+47` / pin `48` (numbers carry the info;
  icons are decoration — the proposal's pin fallback to check-in-circle is endorsed).
- **Fail — clock = "stale" and slash-circle = "unrelated" are not self-evident.**
  A clock reads as "time / pending / in progress", not "stale"; a slash-circle reads
  as "blocked / excluded", not "unrelated". Check-circle = kept and copy = duplicate
  are fine (learned conventions, strong). The collapse row's *shape* (bar + four
  number pairs) is legible, but the category mapping for two of the four is not.
  **Fallback:** the video narration maps them once ("119 were duplicates, 9 stale,
  8 unrelated"); if the narration is ever cut, restore the four one-word labels
  (cost: 4 words — the frame would still be ~51 words, −56% vs v2).
- **Also not self-evident without narration:** the ✓/✕ mapping, as the proposal admits
  — but per §1(b) the bar asymmetry carries the solid/contested judgement regardless,
  so this is a conditional pass, not a fail. The proposal's fallback (`48 for · 2 against`)
  is the right one if the narration line is cut.
- **RECOVERING clock icon** (reused stale-clock path) is a stretch during scrub — clock
  reads "waiting", not "recovering". Minor; acceptable at 20dp beside a teal tint, but
  do not use the same clock glyph for two meanings (stale + recovering) in the same
  frame without the colour doing clearly different work. (In the end frame it never appears.)

## 4. Evidence line — ruling on the open question

**Rule for the credibility pick: C1 = trimmed L055, C2 = L133, C3 = trimmed L055.**
L058 restates the card title ("connect timeout") and adds nothing a judge doesn't
already know in 3 seconds; L055's `30s (expected 5s)` is the only fragment on the
screen that proves *why* #1 wins, and it is the one token a technical judge's eye
can catch at video distance. L076 is a reading (38/40), not harm; L133's `850ms wait`
is C2's only harm. C3 showing the same line as C1 is honest — its case *is* borrowed —
and the narration should say so once ("the bad-deploy theory reuses the gateway's own
evidence — and six lines argue against it"), turning the duplication into a judging
point rather than a perceived bug. Trim must stay deletion-only; keep ID + timestamp.

## 5. Scores — de-texted revision vs v2 baseline (official criteria, /10)

| Criterion | v2 | De-texted | Direction | Reason (one line) |
|---|---|---|---|---|
| Innovation & Creativity | 6 | 7 | **Up** | The for/against bar reveals something v2's sentence hid — C2/C3 are net-contested — which is a genuine information-design idea, not just fewer words. |
| Spatial Experience Design | 7 | 7 | **Stays** | Chain row + ranked bars read better at a glance, but the world shrinks 6→3 services and the end frame hides the crossing — gains and losses cancel until change #1 lands. |
| Technical Implementation | 8 | 7 | **Down** | One evidence line, no score, no narration strip: the screen alone proves less, and the score now rests on the L055 mechanism line plus narration. |
| Polish & Presentation | 6 | 8 | **Up** | 115→47 words, black band gone, ranked spine, spec-compliant frame — the single biggest visible improvement in the revision. |

No win probability is offered (not inferable from a UI revision).

## 6. Changes required before implementation

1. **Restore the spread fact in the clock row:** `03:21:30 · crossed 3 of 6` (4 words).
   Fixes glance-test (c); also restores the blast-radius denominator.
2. **REJECT must not be icon-only:** use `✕ REJECT` (icon + word) or text-only `REJECT`.
   ✕ collides with the disagree glyph in the tally on the same card.
3. **Evidence lines:** adopt the credibility pick — trimmed L055 (C1, C3), L133 (C2),
   deletion-only trim, ID + timestamp kept. Do not use the deterministic
   `livePinned.first()` rule (L058/L076/L055), which restates the title on C1 and
   shows a mere reading on C2.
4. **Collapse icons:** narration must map clock = stale and slash-circle = unrelated
   once; if narration is cut, restore the four one-word labels (cost 4 words).
5. **Count consistency:** the screen shows LIVE counts (48); the narration must not
   quote the total (49) in the same breath, or a careful judge spots the mismatch.
6. **Verification gate additions (emulator capture, before sign-off):** re-shoot at 50%
   scale and check ✓/✕ are not tofu boxes (else vector fallbacks); check the pin icon
   renders (else check-in-circle); check the chain row at a mid-incident scrub
   (03:14:07, DOWN state) as well as the all-OK end state; confirm the crossed-count
   token and the three muted dots (if added) read at video distance.

## 7. Notes for the coordinator

- The proposal's pinned-count resolution (live-only, one number per idea) is coherent
  and endorsed; the 48-vs-49 contradiction in v2 is properly closed by it.
- The glance specialist's `48 for · 2 against` fallback for the tally and the visual
  specialist's vector fallbacks for ✓/✕ and the pin are all endorsed as stated.
- The credibility specialist's "MUST NOT cut lamps + narration" is overruled in part:
  at the 03:21:30 end state the lamps carry zero information, and the chain row is a
  fair substitute during scrub. What that specialist is really protecting — the
  temporal proof — is preserved by changes #1 and #6, not by keeping six `· ok` labels.
