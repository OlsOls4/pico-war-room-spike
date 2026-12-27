# War-Room on-call handover

Incidents outlast shifts. This is what the incoming operator
should read out of the room — in this order — before touching
anything, so the handover carries the state of the incident
rather than one person's summary of it.

## Start with the ranking, not the story

The three ranked causes are the handover. They say what the
collapse of the 200 seeded log lines currently believes, in
order, with each cause's accounted share. If the ranking has
changed since the last shift, that change is the first thing
to say out loud; if it has not, say that too. See the
[operator guide](operator-guide.md).

## Hand over the reject path explicitly

The 11.6% reject path is the part most easily lost between
shifts: the lines the collapse refused to attribute. An
incoming operator who only hears the three causes will
over-trust them. Name the rejected share, and whether anyone
has looked at what is in it. See the
[frozen bundle contract](bundle-contract.md).

## State the fix state, not just the fix

Grab-to-fix means a cause can be untouched, grabbed, or
already fixed and recovering. Hand over which state each
ranked cause is in, and what recovery should look like if a
prepared fix has been applied — so the next operator does
not re-apply a fix that is already working, or wait for one
nobody started. See the [demo arc checklist](demo-arc-checklist.md).

## Leave the time axis where you left it

The walkable time axis scrubs from fault to recovery. Where
the outgoing operator left it — and what they were looking at
there — is context the next operator cannot reconstruct from
the ranking alone. Note the position before handing over.

## Keep the limits in the handover

Seeded bundle, prepared fixes, emulator-only layout
verification: the [known limits](known-limits.md) belong in
every handover, not just the first one. A room that reads
clearly can still overstate its evidence, and shift change
is exactly when that overstatement creeps in.
