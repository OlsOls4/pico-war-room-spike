# Pre-flight checks before a judge session

War-Room's demo is only convincing if every number on screen can be
checked against the frozen bundle. Before showing the room to a
judge, run through this short list — it takes a minute and catches
the failures that look like bugs but are really stale state.

1. **Start from the frozen bundle, not a scrubbed room.** Reset so
   the collapse accounting reads 64 kept, 119 duplicate, 9 stale
   and 8 unrelated out of the 200 seeded lines. If those four
   numbers do not add up to 200, you are not looking at the
   submitted bundle.
2. **Check the ranking before touching anything.** Rank 1 should
   be the payment gateway timeout at 82.9% (48 support,
   2 contradict), then the database connection pool at 10.9%
   (4 support, 5 contradict), then the bad deploy at 6.2%
   (2 support, 6 contradict). A different order means the room
   has already been rearranged.
3. **Scrub the time axis end to end.** From 03:12:00 to 03:21:30
   the cards should only count lines that have happened by the
   scrub time, reaching the totals above at the end. Scrubbing
   must never change the ranking, shares, grab or rejected set —
   if it does, stop and reset rather than explaining it away.
4. **Reject rank 3 and confirm the renormalisation.** The two
   survivors should read 88.4% / 11.6%, with the collapse
   accounting unchanged. The last surviving cause can never be
   rejected, so the room always leaves a verdict standing.
5. **Grab the leading cause last.** Only rank 1 carries a
   prepared fix; grabbing a decoy re-arranges the room but
   invents no fix. Do the grab after the reject-path beat, so
   the operator's commitment is the final state a judge sees.

If any check fails, the [troubleshooting guide](troubleshooting.md)
covers the usual causes, and the
[evidence map](evidence-map.md) ties each number back to the
document that lets you verify it. Seeded demo data throughout;
no production logs are used.
