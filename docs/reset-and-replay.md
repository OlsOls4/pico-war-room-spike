# Reset and replay: showing the room twice

A judge session rarely runs the demo once. Someone asks to see the
reject path again, or the grab was missed, and the room has to go
back to a known state without quietly keeping yesterday's verdict.
War-Room's answer is that reset is total, and replay is the same
frozen bundle every time — seeded demo data, never a live feed.

## What reset must clear

- **The ranking returns to its starting order.** Payment gateway
  timeout first at 82.9% (48 support, 2 contradict), database
  connection pool second at 10.9% (4 support, 5 contradict), bad
  deploy third at 6.2% (2 support, 6 contradict). If a replay
  starts from the renormalised 88.4% / 11.6% split, a rejection
  from the previous run has leaked into this one.
- **The collapse accounting returns to the full bundle.** 64 kept,
  119 duplicate, 9 stale and 8 unrelated out of the 200 seeded
  lines, adding up to exactly 200. A smaller total means the room
  is still scrubbed to an earlier point on the time axis.
- **No fix stays applied.** Only rank 1 carries a prepared fix,
  and grabbing it is the operator's commitment for that run.
  After reset, that commitment is gone: the next operator has to
  make it again, deliberately, rather than inheriting it.
- **The scrub position returns to the start.** The walkable axis
  runs 03:12:00 to 03:21:30; replay begins at the fault, not
  wherever the previous viewer stopped scrubbing.

## What replay must not change

Running the same beats twice should produce the same numbers
twice. Rejecting rank 3 renormalises the survivors to
88.4% / 11.6% on every run, and the last surviving cause can
never be rejected, so the room always leaves a verdict standing.
Scrubbing the axis counts only lines that have happened by the
scrub time and never changes the ranking, shares, grab or
rejected set.

If a second run disagrees with the first, that is a stale-state
bug, not a new insight — the [pre-flight checks](pre-flight-checks.md)
catch it in a minute, and [troubleshooting](troubleshooting.md)
covers the usual causes. The [evidence map](evidence-map.md)
ties each replayed number back to the document that lets a judge
verify it against the frozen bundle.
