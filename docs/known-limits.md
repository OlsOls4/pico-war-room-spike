# Known limits

War-Room is a hackathon build, and it is honest about where it stops.
These are the limits a judge or operator should know before reading
anything into the demo.

- **Seeded incident, not a live feed.** The room runs on a frozen
  bundle of 200 seeded log lines. That is deliberate — the collapse,
  ranking and reject path are reproducible and testable — but nothing
  in the submitted build tails a real log stream.
- **Three ranked causes, not a root-cause oracle.** The ranking is
  deterministic over the bundle (see the
  [frozen bundle contract](bundle-contract.md)). It shows how a
  spatial room can present ranked hypotheses; it does not claim the
  ranking generalises to arbitrary incidents.
- **Grab-to-fix applies a prepared fix.** Each cause carries its fix
  in the bundle. The gesture demonstrates the interaction, not an
  autonomous remediation engine, and nothing outside the room is
  changed.
- **Emulator-verified layout.** Spatial layout was verified with
  pixel measurements on emulator frames (see
  [verifying spatial layout](devlog-verifying-spatial-layout.md)).
  Comfort, reach and readability on physical PICO hardware are not
  yet measured.
- **No backdrop blur.** PICO SDK 6.2.8 does not provide the "glass"
  panel effect the design first assumed, so materials were tuned
  instead (see
  [spatial UI without backdrop blur](devlog-spatial-ui-without-backdrop-blur.md)).
  Panels are legible, but they are not frosted glass.

What would come next, in order: a live log adapter behind the same
bundle contract, on-device comfort testing, and only then any claim
about real incidents.
