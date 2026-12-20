# Glossary

The terms War-Room uses, in one place, so the demo, the docs and the
Devpost entry all mean the same thing by them.

- **Frozen bundle** — the fixed set of 200 seeded log lines the room
  runs on. Frozen means the collapse and ranking are reproducible:
  the same bundle always produces the same room. See the
  [frozen bundle contract](bundle-contract.md).
- **Collapse** — reducing those 200 lines to the small set of
  candidate causes worth an operator's attention, instead of showing
  the raw stream in space.
- **Ranked cause** — one of the three candidate causes the collapse
  surfaces, ordered by the bundle's deterministic ranking. A ranked
  cause is a hypothesis to inspect, not a proven root cause (see
  [known limits](known-limits.md)).
- **Reject path** — the lines the collapse deliberately does not
  promote to a cause. It stays visible and accounted for, so an
  operator can check what was set aside and why, rather than
  trusting a silent filter.
- **Grab-to-fix** — taking hold of a ranked cause in the room to
  apply the fix prepared for it in the bundle. It demonstrates the
  interaction; it does not change anything outside the room.
- **Time axis** — the walkable scrub from fault to recovery. Moving
  along it replays how the incident unfolded, so cause and effect
  can be read in order rather than inferred from a static summary.
- **Operator** — the on-call person reading the room. The
  [operator guide](operator-guide.md) covers how they move through
  collapse, reject path, grab-to-fix and the time axis.
