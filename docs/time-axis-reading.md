# Reading the time axis: fault to recovery

The walkable axis is the verification half of War-Room. The ranking
says what probably broke; scrubbing from 03:12:00 to 03:21:30 lets
the operator check that story against the order things actually
failed in, using the frozen bundle's own snapshots rather than a
narrated timeline.

## The wavefront to look for

- **03:14** — pay-gw and checkout flip first. That is the payment
  gateway timeout (rank 1, 82.9%, 48 support against 2 contradict)
  showing up in service health before its rivals can explain it.
- **03:15** — checkout worsens. A bad deploy (rank 3, 6.2%) would
  expect its own service to lead; instead the damage spreads
  downstream of the gateway.
- **03:16** — inventory degrades last, completing the wavefront
  pay-gw → checkout → inventory. The database pool (rank 2,
  10.9%) is a symptom in this order, not the origin.

If the flips arrived in a different order, the ranking would be
wrong however tidy the shares looked. That is why scrubbing never
changes the ranking, shares, grab or rejected set: the axis only
filters which lines have happened by the scrub time, and evidence
counts reach their full-bundle totals (48/2, 4/5, 2/6) only at the
end of the axis.

## Recovery is read, not declared

"All recovered" at the end of the axis is read off the bundle's
snapshots, never from a hard-coded fix time. Grabbing the leading
cause applies its prepared fix (expected effect "error rate
61% → 9% in 90s"), but the axis still has to show services
returning in the snapshots before the room claims recovery.
Rejecting a cause first — rank 3, say, renormalising the survivors
to 88.4% / 11.6% — changes the verdict on show, not the history
the axis replays.

See the [frozen bundle contract](bundle-contract.md) for the
accounting behind these numbers and
[reset and replay](reset-and-replay.md) for showing the same
scrub twice without leaking state between runs.
