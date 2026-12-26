# War-Room readability notes

A spatial room only helps an operator if it can be read at a
glance, under incident pressure, without leaning in. These are
the readability checks the War-Room layout was held to, and the
ones to repeat first if the room ever moves to live data.

## Three causes, not thirty panels

The collapse exists so the room has one obvious reading order:
three ranked causes, then the reject path, then the time axis.
If a new panel cannot say which of those it serves, it competes
with the ranking instead of supporting it. See the
[design principles](design-principles.md).

## Numbers before decoration

Every panel leads with its figure — the accounted share, the
rejected 11.6%, the cause ranking — because the operator's
first question is always "how much, and how sure". Decoration
that delays that answer, including frosted-glass effects the
SDK does not really provide, was cut rather than faked; see
[spatial UI without backdrop blur](devlog-spatial-ui-without-backdrop-blur.md).

## Verify by measurement, not by eye

Emulator frames flattered the layout more than once during the
build. Panel sizes and text legibility were checked with pixel
measurements instead of screenshots judged by eye, as described
in [verifying spatial layout](devlog-verifying-spatial-layout.md).
Any future panel should pass the same measurement pass before
it is called readable.

## Honest limits stay visible

Seeded bundle, prepared fixes and emulator-only verification
are stated in the [known limits](known-limits.md) and in the
room's own framing, not buried. A readable room that overstates
its evidence is worse than a plainer one that does not.
