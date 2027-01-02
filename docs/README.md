# War-Room docs

War-Room is a spatial incident room for the PICO Space Program: it
collapses 200 seeded log lines into three ranked causes, lets the
operator grab a cause to apply its prepared fix, and scrubs a walkable
time axis from fault to recovery. The submitted build is Build 28
(210/210 tests), entered on Devpost as
[War-Room](https://devpost.com/software/war-room-ujwx6t) with a
[demo video](https://youtu.be/-KHowpaCVFg).

Reproducing the demo:

- [Demo arc checklist](demo-arc-checklist.md) — the collapse, reject
  path, grab and time-axis scrub, step by step from the frozen
  bundle, with the exact numbers to expect at each beat.
- [Frozen bundle contract](bundle-contract.md) — the accounting,
  ranking and invariants the demo, tests and scorer all agree on.
- [Operator guide](operator-guide.md) — how an on-call operator
  reads the room: collapse, reject path, grab-to-fix, time-axis
  scrub, and what the room deliberately does not do.
- [Known limits](known-limits.md) — where the hackathon build
  deliberately stops: seeded bundle, prepared fixes, emulator-only
  layout verification, and what would come next.
- [Glossary](glossary.md) — frozen bundle, collapse, ranked cause,
  reject path, grab-to-fix and time axis, defined once so every doc
  means the same thing by them.
- [Judge FAQ](judge-faq.md) — short answers on the seeded bundle,
  three ranked causes, grab-to-fix, backdrop blur and layout
  verification, each linking to the longer doc.
- [Troubleshooting](troubleshooting.md) — when the demo surprises
  you: mismatched numbers, cramped-looking panels, missing frosted
  glass, and recovery that does not follow the fix.
- [One-minute tour](one-minute-tour.md) — the whole arc as a spoken
  script: collapse, reject path, grab and time axis, with the exact
  bundle numbers at each beat.
- [Evidence map](evidence-map.md) — every number the demo shows,
  mapped to the document that lets a judge or operator check it
  against the frozen bundle instead of taking it on trust.
- [Design principles](design-principles.md) — collapse first,
  show the rejected share, the operator commits, verification
  is a walk: the rules the build was held to.
- [Readability notes](readability-notes.md) — reading order,
  numbers before decoration, and verifying legibility by pixel
  measurement rather than by eye.
- [On-call handover](oncall-handover.md) — what the incoming
  operator reads out of the room first: ranking, reject path,
  fix state and time-axis position, before touching anything.
- [Incident timeline walkthrough](incident-timeline-walkthrough.md)
  — reading the 03:12–03:21 axis in thirty seconds: fault pins,
  the real 19-bar histogram, collapse counts and the verified fix.

- [Reading the contradict counts](contradict-counts.md) — why the
  leader still shows 2 contradicting lines, why both decoys argue
  against themselves, and how those counts drive the reject path.
- [Pre-flight checks](pre-flight-checks.md) — the one-minute
  checklist before a judge session: frozen-bundle accounting,
  ranking, time-axis scrub, reject renormalisation and the grab,
  in the order to verify them.
- [Reset and replay](reset-and-replay.md) — showing the room
  twice: what reset must clear, what replay must never change,
  and why a second run disagreeing with the first is stale state,
  not a new insight.
- [Reading the time axis](time-axis-reading.md) — scrubbing
  03:12:00 to 03:21:30 to check the ranking against the failure
  wavefront (pay-gw → checkout → inventory), with recovery read
  off the snapshots, never declared.
- [The second look](second-look.md) — checking the room against
  itself: shares against counts, ranking against the wavefront,
  and the verdict against the reject path.

Devlogs from the build:

- [Spatial UI without backdrop blur](devlog-spatial-ui-without-backdrop-blur.md)
  — what PICO SDK 6.2.8 does and does not give you for "glass" panels,
  and how War-Room's materials were tuned instead.
- [Verifying spatial layout with pixel measurements](devlog-verifying-spatial-layout.md)
  — why eyeballing emulator frames kept lying, and the measurement
  habits that replaced it.
