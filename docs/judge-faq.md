# Judge FAQ

Short answers to the questions War-Room usually raises, with links to
the longer docs.

**Is the incident real?**
No. The room runs on a frozen bundle of 200 seeded log lines, so the
collapse and ranking are reproducible and testable. Nothing in the
submitted build tails a live log stream. See
[known limits](known-limits.md).

**Why only three causes?**
The collapse reduces 200 lines to three ranked candidate causes an
operator can actually inspect in space. The rest is not hidden: the
reject path stays visible and accounted for. See the
[frozen bundle contract](bundle-contract.md).

**Does grab-to-fix change anything real?**
No. Each ranked cause carries a prepared fix in the bundle, and the
gesture demonstrates the interaction inside the room only. See the
[operator guide](operator-guide.md).

**Why do the panels not look like frosted glass?**
PICO SDK 6.2.8 does not provide true backdrop blur, so the materials
were tuned for legibility instead. See
[spatial UI without backdrop blur](devlog-spatial-ui-without-backdrop-blur.md).

**How was the layout verified?**
With pixel measurements on emulator frames, not by eyeballing
screenshots — eyeballing kept lying. Comfort and reach on physical
hardware are not yet measured. See
[verifying spatial layout](devlog-verifying-spatial-layout.md).

**How do I reproduce the demo?**
Follow the [demo arc checklist](demo-arc-checklist.md): collapse,
reject path, grab-to-fix and the time-axis scrub, with the exact
numbers to expect at each beat.
