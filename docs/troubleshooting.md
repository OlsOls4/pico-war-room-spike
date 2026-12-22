# Troubleshooting the demo

If War-Room does not behave the way the
[demo arc checklist](demo-arc-checklist.md) says it should, work
through these in order. Most surprises trace back to one of three
places: the frozen bundle, the emulator, or expectations the build
never claimed to meet (see [known limits](known-limits.md)).

## The numbers do not match the checklist

The demo runs on a frozen bundle of 200 seeded log lines, and the
accounting is fixed by the
[frozen bundle contract](bundle-contract.md): three ranked causes,
88.4% of lines accounted for, 11.6% on the reject path. If your run
shows different figures, you are not looking at the submitted
bundle — check you are on Build 28 before debugging anything else.
The ranking is deterministic, so a mismatch is a version problem,
not a flaky run.

## A panel looks wrong or unreadable

Layout was verified with pixel measurements on emulator frames, not
by eye (see
[verifying spatial layout](devlog-verifying-spatial-layout.md)).
If a panel looks cramped in a screenshot, measure it before
concluding it is broken: emulator frames compress depth, and panels
that read clearly in the headset can look crowded flattened.
Comfort and readability on physical PICO hardware are not yet
measured, so treat on-device impressions as new data, not a
regression.

## Panels are not frosted glass

That is expected. PICO SDK 6.2.8 does not provide backdrop blur, so
the materials were tuned for legibility instead (see
[spatial UI without backdrop blur](devlog-spatial-ui-without-backdrop-blur.md)).
Solid, readable panels are the submitted design, not a missing
effect.

## Grabbing a cause does not fix a real system

It is not meant to. Each cause carries a prepared fix in the
bundle, and grabbing it applies that fix inside the room only. The
gesture demonstrates the interaction; nothing outside the room is
changed, nobody is paged, and no ticket is opened. The operator
guide covers what the room deliberately does not do.

## Recovery does not follow the fix

Scrub the time axis again from fault to recovery. If the incident
state does not improve after the fix, the ranked cause you grabbed
was the wrong one — that is the room working as designed. Go back
to the reject path: if the rejected 11.6% looks like cause rather
than consequence, distrust the ranking before applying anything
else.
