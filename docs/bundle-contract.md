# War-Room frozen bundle contract

The submitted War-Room build runs on one frozen incident bundle
(`incident-4815.json`, seed 4815, exactly 200 log lines). This page is
the contract the demo, the tests and the scorer all agree on, so a
change that moves any number below is a deliberate change, not drift.

## Collapse accounting

- 200 lines collapse to 3 causes.
- Kept: 64. Discarded: duplicate 119, stale 9, unrelated 8.
  (64 + 119 + 9 + 8 = 200 — every line is accounted for exactly once.)

## Ranking

| Rank | Cause | Share | Support | Contradicts |
| --- | --- | --- | --- | --- |
| 1 | Payment gateway timeout | 82.9% | 48 | 2 |
| 2 | Database connection pool exhausted | 10.9% | 4 | 5 |
| 3 | Bad deploy v2.14.3 | 6.2% | 2 | 6 |

Shares sum to 100.0%. Evidence counts (support / contradicts) are
full-bundle totals; during a time-axis scrub a card only counts lines
that have happened by the scrub time, reaching these totals at the
end of the axis.

## Invariants

- Rejecting a cause re-ranks the survivors with renormalised shares
  (rejecting rank 3 leaves 88.4% / 11.6%) and never rewrites the
  collapse accounting above. The last surviving cause cannot be
  rejected.
- Only the leading cause carries a prepared fix (four steps, expected
  effect "error rate 61% → 9% in 90s"). Grabbing a decoy cause
  re-arranges the room but invents no fix, and a grab is always a
  deliberate operator action, never auto-fired.
- The time axis runs 03:12:00 to 03:21:30. Service health is read off
  the bundle's own snapshots (pay-gw and checkout flip at 03:14,
  checkout worsens at 03:15, inventory degrades at 03:16; the
  wavefront is pay-gw → checkout → inventory), and "all recovered"
  at the end is read off the snapshots, never a hard-coded fix time.
- Scrubbing never changes the ranking, shares, grab or rejected set:
  the scorer scores the whole bundle; the axis only filters what is
  shown.

See the [demo arc checklist](demo-arc-checklist.md) for the same
numbers as a step-by-step walkthrough. The submitted build is
Build 28 (210/210 tests), entered on Devpost as
[War-Room](https://devpost.com/software/war-room-ujwx6t) with a
[demo video](https://youtu.be/-KHowpaCVFg).
