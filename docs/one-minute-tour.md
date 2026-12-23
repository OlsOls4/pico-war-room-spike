# War-Room in one minute

A spoken tour of the submitted build, beat by beat, using only the
numbers the frozen bundle (`incident-4815.json`, seed 4815) produces.
For the hands-on version, see the
[demo arc checklist](demo-arc-checklist.md).

## 0:00 — The collapse

"An incident starts as noise: 200 log lines. War-Room collapses
them into three ranked causes, and shows its working — 64 lines
kept, 119 duplicates, 9 stale and 8 unrelated discarded. The
leading cause, a payment gateway timeout, holds 82.9% of the
evidence: 48 supporting lines against 2 contradicting ones."

## 0:20 — The reject path

"The operator stays in charge. Reject the weakest cause — a bad
deploy at 6.2% — and the survivors re-rank honestly: 88.4% against
11.6%, with the original accounting left untouched. The last
surviving cause can never be rejected away."

## 0:35 — The grab

"Grab the leading cause to apply its prepared fix: four steps,
expected effect an error rate falling from 61% to 9% in 90 seconds.
The grab is always a deliberate operator action — the room never
fires a fix on its own, and grabbing a decoy cause invents no fix."

## 0:50 — The time axis

"Finally, scrub the walkable time axis from 03:12 to 03:21. The
failure wavefront is visible — pay-gw, then checkout, then
inventory — evidence counts only include lines that have happened
by the scrub time, and at the end every service reads OK: all
recovered, read off the bundle's own snapshots."

## Notes

- Scrubbing never changes the ranking, shares, grab or rejected
  set; the axis only filters what is shown.
- The submitted build is Build 28 (210/210 tests), entered on
  Devpost as [War-Room](https://devpost.com/software/war-room-ujwx6t)
  with a [demo video](https://youtu.be/-KHowpaCVFg).
