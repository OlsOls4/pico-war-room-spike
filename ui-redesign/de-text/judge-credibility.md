# Judge verdict — de-texted revision (lens: EVIDENCE CREDIBILITY + TECHNICAL)

**Verdict: APPROVE WITH CHANGES.**

**Single most consequential finding: the pinned-count resolution is wrong and must
not ship as written.** The proposal's count line `+47 · 48` is built on a false
premise: live pinned at 03:21:30 is **49, not 48**. Verified against the frozen
bundle (`incident-4815.json`) and `TimeAxis.kt`: C1 has 49 pinned lines, the
latest timestamped 03:15:05, so all 49 are live at 03:21:30. The "48" the
proposal treats as a live count is `pinnedMatched` — the 48 pinned lines matching
the scorer's support patterns (L055, a WARN deploy line, does not match) — a
static bundle property, not a live count. And "+47" is the v2 overflow number
(49 − 2 shown) carried over without adjusting for showing one line instead of
two. The correct live line is **`+48 · 49`**. Shipping `+47 · 48` would understate
the pinned total by one and present three different quantities as if they were
one — exactly the discrepancy the resolution claims to fix, in a new form. A
technical judge who checks the bundle (or who saw v2's "49 pinned in total")
catches it. Fix: `+48 · 49`, or `+48` alone if the second number is dropped.

## 1. Does the verdict stay grounded?

Yes — with the count fix above, the de-texted card grounds the verdict *better*
than v2, not worse.

- **For/against bar + ✓/✕ tally: carries the basis, and improves on v2.** The
  v2 sentence hid the real story; the bar reveals it at a glance: C1 is ~96%
  for (48/2), C2 is net-contested (4 for / 5 against — against-segment longer
  than for-segment), C3 is 3-to-1 against (2/6). A judge can now see *why* #1
  wins and why #2/#3 lose without reading a word. Showing the 2 against is what
  makes the 48 believable; hiding counter-evidence would have been the
  credibility failure. The one dependency is the narration line "ticks agree,
  crosses argue" once, early — the proposal already carries this, with the
  text-only `48 for · 2 against` fallback if the line is cut. Both are
  acceptable; the fallback must actually be wired in, not just noted.
- **Single evidence line per card: sufficient, provided the line is the right
  one (see §2).** One verbatim line with ID + timestamp is the anchor to
  reality; two lines were never both read in a 3-second shot, and the second
  C1 line (L059, "attempt 2/3") was a verbatim repeat. Depth is carried by the
  count line (once corrected). No card may drop to zero lines — C2/C3 need
  their quoted line *more* than C1, because their disagree-heavy tallies need
  to be checkable.
- **Dropped narration strip: acceptable, but it moves a burden to the video.**
  The clock, chain icons and SeekBar thumb now jointly carry time + spread +
  position, which is enough — *if* the video shows a mid-incident scrub. At
  03:21:30 all three chain icons are green check-circles ("all recovered"); the
  "fault crossed pay-gw → checkout → inventory" proof is only visible on screen
  at a mid-incident scrub time (e.g. 03:14:07, pay-gw DOWN). If the video never
  scrubs, the temporal proof exists only in narration. Required: at least one
  scrub shot showing a red DOWN chain icon. The "next: inventory" look-ahead
  and "recovering:" list are legitimately voiceover-only.
- **Dropped "score": correct.** `79.78` is unitless, unbounded and unexplained;
  C2's `10.9% · score 10.5` reads as a rounding error. The share % *is* the
  normalised score; the bar, the tally and the quoted line carry everything the
  score was doing. `Scorer.kt` stays frozen and still computes it; this is a
  display cut only. One gap it leaves: the shortened footer no longer says
  scores come from the log lines. Put "scores from the log lines" in the
  narration (one clause) so a technical judge hears the provenance claim
  somewhere.

## 2. Evidence-line ruling — AGREE with the coordinator, with one correction

**Ruled lines: C1 = trimmed L055 · C2 = L133 · C3 = trimmed L055.** I agree with
the coordinator's lean (L055/L133/L055) and overturn the glance/visual
dissent (L058/L076/L055) — but the dissent's reasoning contains a factual error
worth recording, because it changes what the "deterministic rule" actually is.

**Correction to the dissent:** `livePinned()` in `TimeAxis.kt` sorts by
timestamp (`sortedBy { it.timestamp }`), so `livePinned.first()` does **not**
give L058 for C1. It gives **L055 (03:13:58) for C1, L076 (03:14:20) for C2,
L055 for C3** — i.e. the deterministic rule agrees with the coordinator on C1
and C3 and disagrees only on C2. The visual specialist's claim that first()
yields L058 confuses bundle list order (where L055 sits last in C1's pinned
list) with the timestamp sort the code actually applies.

Per-card reasons:

- **C1 = trimmed L055 (agree).** Verified bundle line: `L055 03:13:58 pay-gw
  deploy v2.14.3 finished; config drift detected: connect_timeout=30s
  (expected 5s) — upstream closes idle connections at 5s`. The 30s-vs-5s
  mechanism is the whole case in one line and the only line containing both
  numbers; a technical judge reads it and the verdict is made. L058 proves
  *that* it broke and restates the card title ("connect timeout"). The trim
  (drop `pay-gw` prefix, `finished`, `detected`; punctuation normalised) is a
  faithful deletion-only extract — but the exact displayed string must be
  diffed against the bundle before implementation, and the narration must carry
  L058's "first ERROR after deploy" point, since it no longer appears on
  screen.
- **C2 = L133 (agree; overturns L076).** Verified: `L133 03:15:40 db connection
  wait 850ms (pool nearly full)` — the only C2 pinned line showing user-visible
  harm. L076/L097/L128 (`db pool 38/40 connections in use`) are readings, not
  failures; a pool at 38/40 can be healthy. With a 4-for/5-against tally, a
  mere reading as the sole evidence line would leave C2 looking like it has no
  case at all. L133 shows C2 at its strongest while the tally shows why it
  still loses — that is the honest presentation. Same word count as L076 (7
  tokens), so no glance cost. **Consequence:** L133 is the *last* live pinned
  line for C2 by timestamp, so this pick is curation, not `livePinned.first()`.
  Implement it as an explicit per-card evidence choice in `MainActivity`
  (curated map, deletion-only trims, verified against the bundle), and never
  describe it in narration or docs as "the first pinned line". Curation of
  *which* real line to display is legitimate; misdescribing the selection rule
  is not.
- **C3 = trimmed L055 (agree).** Verified: C3's pinned evidence is exactly
  [L055, L058] — both borrowed from C1; it has no independent evidence. Showing
  the identical line on C1 and C3, paired with `2 agree · 6 disagree`, is honest
  and revealing: it tells the judge C3 is a shadow of C1 with six lines against
  it. Do not manufacture variety. The narration should say so in one sentence
  ("the bad-deploy theory reuses the gateway's own evidence — and six lines
  argue against it"), turning the duplication into a judging point.

## 3. Pinned-count resolution — NOT HONEST AS WRITTEN

See the headline finding. Verified numbers at 03:21:30, C1:

| Quantity | Value | Source |
|---|---|---|
| Pinned total | 49 | `pinnedEvidence.size` |
| Live pinned | 49 | `livePinned()` — latest pinned ts 03:15:05 |
| Live support (✓) | 48 | `liveSupport()` — support-pattern matches |
| Live contradict (✕) | 2 | `liveContradict()` |
| Pinned matching support | 48 | `pinnedMatched` — L055 does not match |

The v2 discrepancy (support line "pinned 48" vs overflow "49 pinned in total")
was never a live-vs-total distinction: it was `pinnedMatched` (48) vs
`pinnedEvidence.size` (49), two different static quantities shown side by side.
The proposal's "live counts only" resolution misdiagnoses it and reproduces it
(`+47 · 48` implies a pinned total of 48). **Required fix: the count line is
`+48 · 49` at end state** (49 live pinned − 1 shown = 48 more; 49 pinned).
During scrub both numbers must update from `livePinned().size`, not from
`pinnedMatched`. Do not show `pinnedMatched` anywhere on screen.

## 4. Scores — de-texted revision vs v2 baseline (/10)

| Criterion (25% each) | v2 | De-texted | Move | Reason (one line) |
|---|---|---|---|---|
| Innovation & Creativity | 7 | 7 | stays | Same triage concept; the change is presentation, not a new capability. |
| Spatial Experience Design | 6 | 8 | **up** | Rank, spread and contest are now spatial (bars, chain icons, ranked spines) instead of sentences. |
| Technical Implementation | 7 | 7 | stays | No scorer change, frozen files untouched, all numbers from existing `live*()` functions — conditional on the §3 count fix; shipped as `+47 · 48` this drops. |
| Polish & Presentation | 5 | 8 | **up** | 115 → 47 words in frame, headline restored, black band removed per spec §3; the frame is now glanceable in 3 seconds. |

No win probability is claimed or implied. The revision's gains are all in
Spatial and Polish; Technical is a wash (simpler display code, same engine),
and Innovation is untouched by a reskin.

## 5. Changes required before implementation

1. **Fix the count line to `+48 · 49`** (C1, end state), computed from
   `livePinned().size` at scrub time; never display `pinnedMatched` on screen.
   Re-verify C2 (`+3 · 4`) and C3 (`+1 · 2`) the same way — those two happen to
   be correct already, since for C2/C3 pinned total equals live pinned.
2. **Implement evidence lines as an explicit curated per-card choice**
   (C1 trimmed L055, C2 L133, C3 trimmed L055); do not implement via
   `livePinned.first()` and do not call the shown line "first" anywhere.
   Diff each displayed string against `incident-4815.json` before build.
3. **Video must include a mid-incident scrub shot** (e.g. 03:14:07) showing a
   red DOWN chain icon; otherwise the fault-spread proof never appears on
   screen after the narration strip is dropped.
4. **Narration must carry, once each:** "ticks agree, crosses argue"; the
   "scores from the log lines" provenance clause; L058's "first ERROR after
   deploy" point; and the C3 shadow sentence (§2). If the "ticks/crosses" line
   is cut, fall back to text-only `48 for · 2 against`.
5. **Verify on the emulator capture before calling this done:** ✓/✕ glyphs
   render (no tofu boxes — else vector fallbacks); the pin icon renders (else
   check-in-circle fallback); every icon legible at 50% scale; the for/against
   bar shows C2's against-segment longer than its for-segment and C3's ~3×.

## 6. What was verified (not taken on trust)

Bundle lines L055/L058/L059/L076/L097/L128/L133 read verbatim from
`incident-4815.json`; C1 pinned = 49 lines (L055 last in bundle order, first by
timestamp), C2 pinned = [L076, L097, L128, L133], C3 pinned = [L055, L058];
support/contradict counts 48/2, 4/5, 2/6 confirmed in the bundle;
`TimeAxis.livePinned()` sorts by timestamp; `MainActivity` ll. 453–487 confirm
v2's "pinned 48" is `pinnedMatched` and the overflow's 49 is
`pinnedEvidence.size`; collapse 64/119/9/8 confirmed in `RoomState.kt`.
