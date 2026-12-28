# Reading the incident timeline

War-Room's bottom timeline is the incident in miniature: 03:12:00 to
03:21:30, with the pager at 03:14 and the verified fix at 03:21.

How to read it in thirty seconds:

1. **Fault pins** mark where each ranked cause first appears in the
   seeded bundle — payment gateway timeout, database pool pressure,
   and the bad deploy.
2. **The histogram** is real, not decorative: 19 bars counted from the
   bundle's 200 log lines, so a spike you can see is a spike in the data.
3. **Collapse counts** sit above the axis — 64 kept, 119 duplicate,
   9 stale, 8 unrelated — so the timeline only ever shows evidence
   that survived deduplication.
4. **Fix verified 03:21** closes the arc: error rate 61% → 9% in 90s,
   checked against the same bundle, not asserted.

The point of putting this on a spatial axis rather than in a list is
that cause, evidence and fix stay in one glanceable place while the
main window carries the ranked verdict (87.5% / 11.5% / 1.0% after the
deterministic investigator revises the pre-agent ranking).

Seeded demo data throughout; no production logs are used.
