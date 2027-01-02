# The second look: checking the room against itself

War-Room's first read is the collapse: one leading cause, its share,
and the rejected alternatives still on show. The second look is
slower and less flattering — it checks whether the room's own
evidence agrees with that verdict, in three passes that use only
the frozen bundle.

## Pass 1: shares against counts

Rank 1 (payment gateway timeout) holds 82.9% with 48 support
against 2 contradict. Rank 2 (database pool, 10.9%) and rank 3
(bad deploy, 6.2%) carry 4/5 and 2/6. If a share ever looked
stronger than its counts, the ranking would be decoration; here
the order of the shares matches the order of the evidence, and
the two contradicting lines against the leader stay visible
rather than being averaged away.

## Pass 2: ranking against the wavefront

Scrubbing 03:12:00 to 03:21:30 should show pay-gw and checkout
flipping first at 03:14, checkout worsening at 03:15, and
inventory degrading last at 03:16. That order is what a gateway
timeout predicts and what a bad deploy does not. A second look
that found inventory first would not be a nuance — it would mean
the verdict was wrong, however tidy the percentages looked.

## Pass 3: verdict against the reject path

Rejecting a cause renormalises the survivors — dropping rank 3
leaves 88.4% / 11.6% — without touching the history the axis
replays. The grab then applies the leader's prepared fix
(expected effect "error rate 61% → 9% in 90s"), and recovery is
read off the snapshots, never declared from the fix time. If any
of those three disagreed, the room would be telling two stories;
the second look exists to catch exactly that.

See [reading the time axis](time-axis-reading.md) for the scrub
itself and the [frozen bundle contract](bundle-contract.md) for
the accounting all three passes rely on.
