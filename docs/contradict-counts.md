# Reading the contradict counts

Every ranked cause card in War-Room shows two evidence numbers:
support and contradicts, counted over the full frozen bundle. They
are easy to skim past, but they are what makes the ranking honest.

| Rank | Cause | Share | Support | Contradicts |
| --- | --- | --- | --- | --- |
| 1 | Payment gateway timeout | 82.9% | 48 | 2 |
| 2 | Database connection pool exhausted | 10.9% | 4 | 5 |
| 3 | Bad deploy v2.14.3 | 6.2% | 2 | 6 |

Three things to notice:

1. **The leader is not unanimous.** Rank 1 still carries 2
   contradicting lines. War-Room shows them rather than rounding the
   verdict up to certainty — an operator deciding whether to grab
   the prepared fix should see that the room is confident, not
   infallible.
2. **The decoys argue against themselves.** Ranks 2 and 3 each have
   more contradicting lines than supporting ones (4 vs 5, and 2 vs
   6). That is the tell that they are plausible-sounding but wrong:
   the bundle mentions them, then the timeline undermines them.
   Grabbing either one re-arranges the room but invents no fix,
   because only the leading cause carries a prepared fix.
3. **Rejecting uses these numbers.** Rejecting rank 3 renormalises
   the survivors to 88.4% / 11.6% without rewriting the collapse
   accounting (64 kept, 119 duplicate, 9 stale, 8 unrelated). The
   contradict counts are why an operator might reject at all — and
   the last surviving cause can never be rejected, so the room
   always leaves a verdict standing.

During a time-axis scrub (03:12:00 to 03:21:30) a card only counts
lines that have happened by the scrub time, reaching the totals
above at the end of the axis. Scrubbing never changes the ranking,
shares, grab or rejected set.

Seeded demo data throughout; no production logs are used. See the
[frozen bundle contract](bundle-contract.md) for the full accounting.
