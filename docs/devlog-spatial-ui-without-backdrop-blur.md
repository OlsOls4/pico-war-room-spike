# Devlog: spatial UI without backdrop blur (PICO SDK 6.2.8)

War-Room's design called for frosted-glass panels floating in the
room — the familiar visionOS look. The first thing the build taught
us is that **true backdrop blur does not exist in PICO SDK 6.2.8**.
There is no material that blurs whatever is behind a panel. If your
mock-up assumes one, the mock-up is wrong, not the SDK.

## What we did instead

The "glass" in War-Room is built from translucent tint plus opacity:
a dark, slightly blue panel fill at partial opacity, a brighter edge
line to separate the panel from the room behind it, and text colours
chosen against the *tinted* result rather than against the raw room.
That last part matters. With no blur, whatever is behind the panel —
a bright wall, the emulator's sofa, a red fault ribbon — shows
through at reduced strength, so contrast is a range, not a number.

Two concrete consequences:

1. **Measure contrast against the worst background, not the average.**
   War-Room's evidence lines sit on the panel tint over a moving
   scene, so their effective contrast is measurement-dependent
   (roughly 2.5–3.5 in our checks). That is a known gap we would
   rather state than hide: the fix is a more opaque evidence band,
   not a different font.
2. **Status colours need their own contrast budget.** The FAULT
   light-bar uses `#9E1B0F`, which clears 3:1 on both panel variants.
   The brighter Signal red `#D93A1E` looks better in a design tool
   and fails that bar in the headset, so it is used for accents only,
   never for the fault state itself.

## The honest-materials rule

The general lesson: in spatial UI, materials are a contract with the
room. A panel that pretends to blur will look broken the moment a
bright object passes behind it. A panel that is honestly a tinted
sheet — consistent opacity, deliberate edge, text budgeted for the
worst case — reads as intentional from every angle. War-Room's final
look came from accepting the SDK's materials and designing inside
them, not from simulating a material that is not there.

War-Room is entered in the PICO Space Program:
[Devpost](https://devpost.com/software/war-room-ujwx6t) ·
[demo](https://youtu.be/-KHowpaCVFg)
