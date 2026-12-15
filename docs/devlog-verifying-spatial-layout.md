# Devlog: verifying spatial layout with pixel measurements

Building War-Room for the PICO emulator, the most expensive bugs were
not crashes. They were layout claims that looked true in a screenshot
and were not. Three examples from the build:

## The occlusion that wasn't

One review round concluded that the middle four service chips were
hidden behind the incident window. It looked convincing in the frame.
The next round measured the actual pixels and disproved it: the chips
were visible, just dimmed by the panel tint. A screenshot is an
argument, not evidence — sampling the pixels is evidence.

## The playhead that was a sofa button

For several builds, a grey disc sitting on the fault ribbon was
read as the timeline playhead ring. It survived multiple design
rounds. The isolation test that finally settled it: the disc was
present with War-Room force-stopped and a different app in the
foreground. It was the emulator sofa's centre button, showing through
the translucent panel. If an element might belong to the environment,
prove it belongs to your app before you redesign around it.

## Collisions found by a projection harness

Eyeballing frames also missed real collisions. A small projection
harness that modelled where elements land on screen caught three
layout collisions — tied node discs, a clock pill against a frontier
label, a label against a database disc — before any live check did.
The model was not always right either (it once placed a cover 73 px
from where the live frame rendered it), which is why the harness and
the live frame check each other.

## Two emulator facts worth knowing

- `adb tap` does not register on Stage 3D panels in the emulator.
  That is an emulator limitation, not an app bug — do not chase it
  in your input handling.
- Because panels are translucent (no backdrop blur in SDK 6.2.8),
  environment objects show through your UI. Budget for that in both
  design and testing, or you will debug the sofa.

War-Room is entered in the PICO Space Program:
[Devpost](https://devpost.com/software/war-room-ujwx6t) ·
[demo](https://youtu.be/-KHowpaCVFg)
