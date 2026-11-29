# De-texting — Specialist: Mission-Control Identity + Evidence Credibility

Lens: the card must still prove #1 at a glance. A judge who cannot see *why* #1
wins in ~5 seconds scores this as an unverified claim (Technical 25% + Polish 25%).
Every cut below is judged against that bar, not against word count alone.

Sources checked: `DESIGN-SPEC.md`, `triage-v2.png`, `MainActivity.kt` (card render,
ll. 434–487), `Scorer.kt` (rules + weights), `incident-4815.json` (pinned evidence,
verified line-by-line). No data invented; all counts below are the live bundle values.

## 0. The word budget (C1 card, end state 03:21:30)

| | Words/tokens |
|---|---|
| Current C1 card (title + share + support line + 2 evidence lines + overflow) | ~66 |
| Proposed C1 card (title + share + count line + 1 evidence line + overflow) | ~27 |
| Cut | ~60% |

Buttons excluded from both counts — they are actions, not prose, and stay as-is.

## 1. The line: essential vs expendable

### ESSENTIAL — cut any of these and the card stops being evidence

| Element | Why it is load-bearing |
|---|---|
| Rank + title (`#1 Payment gateway timeout`) | The claim itself. |
| Share % (`82.9%`) + rank-coloured share bar | The verdict at a glance; the bar is the visual ranking, the % is its number. |
| **Agree / disagree counts** (`48 agree · 2 disagree`) | The *basis* of the verdict. Without a count, 82.9% is an assertion. Without the disagree count, the agree count reads as marketing — showing the 2 against is what makes the 48 believable. |
| **One verbatim evidence line, with line ID + timestamp** (`L055 03:13:58 …`) | The anchor to reality. ID + timestamp is what makes it a log line rather than a slogan. A card with counts but no quoted line is a summary, not proof. |
| Overflow count (`+48 more lines`) | Proves the one shown line is not cherry-picked; the depth (49 pinned) is the weight behind the %. |
| Service lamps + timeline narration (above the cards) | The temporal proof: the fault visibly crosses services after the deploy. This is what lets the card drop its second evidence line. |

### EXPENDABLE — jargon, duplication, or scorer trivia

| Current wording | Verdict | Reason |
|---|---|---|
| `score 79.78` (and `score 10.5` on C2) | **CUT outright** | Raw scorer value, unitless, unbounded, unexplained. A judge cannot interpret it, and it actively harms credibility: C2 shows `10.9% · score 10.5` — two near-identical numbers that look like a rounding error. The share % already *is* the normalised score. Nothing is lost: the ranking, the bar and the % all derive from it. |
| `support … lines live at 03:21:30` | CUT the words, keep the numbers | "support" is scorer jargon; "live at 03:21:30" duplicates the clock already shown in the narration strip directly above the cards. |
| `contradicts` | REPLACE with `disagree` | Same fact, plain word. |
| `pinned 48` (in the support line) | CUT as a separate clause | Scorer trivia: pinned-matched (48) vs pinned-total (49) is a distinction no judge needs. The overflow count (`+48 more lines`) already implies 49 pinned. One number per idea. |
| `of 48` / `of 2` denominators | CUT | At the end state the denominator equals the total and adds nothing. During scrub the count climbing *is* the live/total story, and the narration clock shows the time. (If the coordinator wants the live/total distinction preserved, `48 of 48 agree` is the fallback — but it costs 4 words for a fact the scrubber already shows.) |
| `…and 47 more live evidence lines (49 pinned in total)` | SHORTEN to `+48 more lines` | "live evidence lines (N pinned in total)" is three ways of saying "more". Keep the number, drop the taxonomy. Count updates with the scrub: at 03:21:30 with 1 line shown it reads `+48 more lines`. |
| `live` (in the overflow line) | CUT at end state | Meaningful only mid-scrub; the scrubber + narration already carry "live". |

### Plain-word replacements (exact strings)

Current:
`support 48 of 48 lines live at 03:21:30 · contradicts 2 of 2 · pinned 48`

Proposed (all three cards, same pattern):
- C1: `48 agree · 2 disagree`
- C2: `4 agree · 5 disagree`
- C3: `2 agree · 6 disagree`

Note what the plain words reveal: on C2 and C3 the disagree count *exceeds or
equals* the agree count. That is itself the story of why they rank #2/#3 — the
counts alone justify the ranking, which is exactly what a judge needs at a glance.
"Agree / disagree" is mildly anthropomorphic (log lines don't agree); the honest
alternative is `48 back it · 2 against it`. I recommend `agree · disagree` —
shortest, instantly read, and the line ID below it makes clear these are log lines.

### Verdict on `score 79.78`

**It does not earn its place. Cut it from all three cards.** It is not the share,
not a percentage, not bounded 0–100, and no label on screen explains what it is.
A technical judge who notices it will ask what it means and find no answer; a
non-technical judge will read it as a second, conflicting percentage. The share %,
the bar, the agree/disagree counts and the quoted line together carry everything
the score was doing. `Scorer.kt` stays frozen — this is a display cut only, one
string in `MainActivity.kt` (l. 434).

## 2. The single most damning evidence line per card

Rule applied: delete words only, never reword; keep line ID + timestamp; the
trimmed line must be a faithful extract of the bundle line. Service-name prefix
(`pay-gw`, `db`) is dropped — the card title already names the service.

### C1 — L055 (the mechanism, not just the symptom)

Full bundle line:
`L055 03:13:58 pay-gw deploy v2.14.3 finished; config drift detected: connect_timeout=30s (expected 5s) — upstream closes idle connections at 5s`

Show:
> `L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s`

Why L055, not L058: L058 (`connect timeout after 30s — first ERROR after deploy`)
proves *that* it broke; L055 proves *why* — the 30s-vs-5s mismatch is the whole
case in one line, and it is the only line in the bundle containing both numbers.
A technical judge reads `30s (expected 5s)` and the verdict is already made.
Runner-up L058's content is not lost: the timeline narration shows the fault
crossing after the deploy, the `+48 more` count implies the 47 repeated timeouts,
and the fix panel restates the mechanism ("connect timeout back to 5s").

### C2 — L133 (the only line showing actual harm)

Full bundle line (already short, show verbatim except the dropped `db` prefix):
> `L133 03:15:40 connection wait 850ms (pool nearly full)`

Why L133, not L076/L097/L128 (`db pool 38/40 connections in use`): the 38/40
lines are readings, not failures — a pool at 38/40 can be healthy. L133 is the
only C2 line showing a user-visible effect (850ms wait). It is also the honest
choice: it shows C2's case at its strongest while the `4 agree · 5 disagree`
count next to it shows why it still loses.

### C3 — L055 (same line as C1 — and that *is* the point)

Show the same trimmed L055 as C1:
> `L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s`

C3's pinned evidence is only L055 + L058 — it has **no independent evidence**;
its entire case is borrowed from C1's lines. Showing the identical line on both
cards is honest and revealing, not a mistake: paired with `2 agree · 6 disagree`,
it tells the judge C3 is a shadow of C1 with six lines against it. Do not pick a
different line for C3 to manufacture variety — there is no other line to pick
from, and inventing one would be fabrication. Flag for the video narration: one
sentence ("the bad-deploy theory reuses the gateway's own evidence — and six
lines argue against it") turns this duplication into a judging point.

## 3. Identity check: cuts that must NOT be made

The mission-control identity survives this de-texting intact *because* the cuts
are words, not signals. These are load-bearing identity elements — cutting any of
them damages the entry, not just the look:

- **MUST NOT cut: the disagree count.** Hiding counter-evidence is the fastest
  way to lose Technical credibility. A card that only shows agreement is a claim;
  a card that shows `48 agree · 2 disagree` is a triage.
- **MUST NOT cut: monospace evidence + line ID + timestamp.** Monospace is the
  visual cue that says "this is a real log line". Reflowing evidence into
  proportional sans, or dropping the ID/time to save space, turns proof into copy.
- **MUST NOT cut: ranked GRAB (solid red #1 / outlined amber #2 / outlined ink #3)
  and the red/amber/ink edge-bars.** The action hierarchy matching the type
  hierarchy is the mission-control grammar. Equalising the buttons would flatten
  the ranking the whole screen exists to show.
- **MUST NOT cut: the share bar.** It is the at-a-glance verdict; the % is its
  label, not its replacement.
- **MUST NOT cut: lamps, timeline narration, collapse chips
  (`KEPT 64 / DUPLICATE 119 / STALE 9 / UNRELATED 8`), masthead
  (`200 lines → 3 causes`).** The chips are the triage proof (200→3 is otherwise
  an assertion); the lamps + narration are the temporal proof that lets the cards
  drop to one evidence line each. The header meta `seed 4815` is the one header
  token that *may* go — it is hackathon-internal jargon, no judge needs it — but
  it is 2 words in the header, not a card problem; cut only if space demands it.
- **MUST NOT cut: the fix panel or its "Expected effect" line** (`error rate
  61% → 9% in 90s`). It is the payoff of the whole triage and the second half of
  the credibility story (diagnosis → verifiable fix).
- **MUST NOT do: paraphrase evidence into plain English.** Plain words belong in
  the *labels around* the evidence (`agree/disagree`), never inside the quoted
  log line. A reworded log line is indistinguishable from an invented one.

## 4. Highest-upside recommendation + ranked fixes

**Highest upside: the "one line + one count" card.** Cut the score, collapse the
support line to `N agree · M disagree`, show exactly one trimmed evidence line,
shorten the overflow to `+N more lines`. It keeps every credibility load-bearing
element (verdict %, basis counts, quoted line with ID/time, depth count, ranked
action) while removing ~60% of card words. It is also the cheapest change: three
string edits in `MainActivity.kt`, no layout restructure, no frozen-file touch.

### Ranked fixes

1. **Cut `· score X` from the share line on all three cards.**
   Accept: no occurrence of the string `score` in any card screenshot at
   03:12:00, 03:16:00 and 03:21:30; ranking/bar/% unchanged.
2. **Replace the support line with `N agree · M disagree`** (C1 `48 agree ·
   2 disagree`, C2 `4 agree · 5 disagree`, C3 `2 agree · 6 disagree`).
   Accept: the line is ≤ 5 words on every card; disagree count visible on all
   three; counts match the bundle (48/2, 4/5, 2/6).
3. **One evidence line per card: trimmed L055 (C1, C3), L133 (C2), per §2.**
   Accept: exactly one monospace evidence line per card at 03:21:30; each line
   carries its ID + timestamp; each is a deletion-only extract of the bundle
   line (verify by diffing against `incident-4815.json`); no reworded text.
4. **Shorten overflow to `+N more lines`** (C1 `+48 more lines` at 03:21:30).
   Accept: overflow is ≤ 4 words; number equals pinned-total minus shown
   (49 − 1 = 48 for C1).
5. **(Optional, header only) Drop `seed 4815` from the header meta.**
   Accept: header reads `INC-4815 · 03:14–03:16 UTC`; nothing else changes.
   Do this last, only if the header needs the room.

### What this deliberately does NOT recommend

- Cutting to zero evidence lines on C2/C3 (tempting for symmetry — wrong: their
  disagree-heavy counts need the quoted line to be checkable, same as C1).
- Merging the agree/disagree counts into the share % (e.g. "82.9% (48–2)"):
  the counts deserve their own line at 13sp muted — burying them in the headline
  makes them unreadable in the video.
- Adding any new explanatory sentence to "compensate" for the cut words. The
  video narration carries the explanation; the screen carries the proof.
