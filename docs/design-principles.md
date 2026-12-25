# War-Room design principles

War-Room is a spatial incident room, but the spatial part is not
the point. These are the principles the build was held to, and
the ones a live-data version would have to keep.

## Collapse first, detail on demand

An operator in an incident does not need 200 log lines; they
need the three causes those lines collapse into, ranked, with
the accounting shown. Detail stays reachable — the reject path
is visible, not hidden — but it never leads. If a panel cannot
say which ranked cause it serves, it does not belong in the
room.

## Show the rejected share

88.4% accounted for means 11.6% rejected, and the room says so.
A ranking that hides what it threw away asks for trust it has
not earned. The rejected share is the honesty check: if it
looks wrong, distrust the ranking before applying any fix.
See the [operator guide](operator-guide.md) for how to read
that split.

## The operator commits, the room proposes

Nothing is applied automatically. Each ranked cause carries a
prepared fix, and grabbing the cause is the deliberate gesture
that commits to it. Spatial interaction earns its place here:
a grab is harder to do by accident than a click, and the
commitment should feel like one.

## Verification is a walk, not a status light

After the fix, the walkable time axis from fault to recovery
is the check. Recovery either follows the fix on the axis or
it does not — and if it does not, the cause was wrong, however
confident the ranking looked. A green tick would hide that;
the axis cannot.

## Numbers trace to a source

Every figure in the demo traces to the frozen bundle, and the
[evidence map](evidence-map.md) says where to check each one.
A live version would owe the same traceability to its
ingestion pipeline: no number in the room without a document
or a query behind it.

## State the limits in the room, not in a footnote

Seeded bundle, prepared fixes, emulator-verified layout —
the [known limits](known-limits.md) are part of the product
story, not an apology after it. A triage surface that
overstates its evidence is worse than a slower one that
does not.
