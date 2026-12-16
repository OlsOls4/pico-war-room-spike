# War-Room demo arc checklist

A short, repeatable walkthrough of the submitted War-Room build, for
anyone reproducing the demo from the frozen incident bundle
(`incident-4815.json`, seed 4815, exactly 200 log lines). Everything
below is driven by the bundle and the deterministic scorer — no cloud
calls, no invented numbers.

## 1. The collapse

- Launch the app and let the staged reveal finish: the counter lands
  on "200 lines -> 3 causes" and the accounting line appears
  (kept 64, discarded duplicate 119 / stale 9 / unrelated 8).
- Check the ranking matches the bundle contract:
  1. Payment gateway timeout — 82.9% (support 48, contradicts 2)
  2. Database connection pool exhausted — 10.9% (support 4,
     contradicts 5)
  3. Bad deploy v2.14.3 — 6.2% (support 2, contradicts 6)

## 2. The reject path

- Reject the third cause. The survivors re-rank with renormalised
  shares (88.4% / 11.6%) and the header counts two causes; the
  original collapse accounting is not rewritten.
- Restore it, or press Reset, before continuing. The last surviving
  cause cannot be rejected.

## 3. The grab

- Press "Grab — apply the fix" on the leading cause. The grab is a
  deliberate operator action, never auto-fired: the card moves to
  the top, grows, and shows the bundle's prepared fix (four steps,
  expected effect "error rate 61% → 9% in 90s") while the other
  cards recede.
- Grabbing a decoy cause re-arranges the room but invents no fix —
  the bundle carries one prepared fix, for the leading cause only.

## 4. The time axis

- Scrub the timeline from 03:12:00 towards 03:21:30. Service chips
  re-colour from the bundle's own snapshots: pay-gw and checkout
  flip in the same minute (03:14), checkout worsens at 03:15,
  inventory degrades at 03:16 — the wavefront is
  pay-gw → checkout → inventory.
- Evidence counts on each card only include lines that have
  happened by the scrub time; at the end of the axis they equal the
  full totals (48 / 4 / 2).
- Scrub to the end: every service is OK again and the narration
  reads "all recovered". Recovery is read off the snapshots, never
  from a hard-coded fix time.
- Reset returns the cursor to the end of the axis and releases any
  grab.

## Notes

- Scrubbing never changes the ranking, shares, grab or rejected
  set — the scorer scores the whole bundle; the axis only filters
  what is shown.
- The submitted build is Build 28 (210/210 tests), entered on
  Devpost as [War-Room](https://devpost.com/software/war-room-ujwx6t)
  with a [demo video](https://youtu.be/-KHowpaCVFg).
