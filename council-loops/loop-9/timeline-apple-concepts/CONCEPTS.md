# Timeline redesign — Apple design language (design sprint, Loop 9)

**The brief.** Olly on Build 17 (30 Nov 13:36): *"That timeline is very blocky
and doesn't adhere to the apple design language."* He is right. The ribbon as
built is a flat opaque bar: box meshes, sharp corners, hard edges, flat fills
(green `#4CC38A` / red `#E5484D` / green), FAULT stamped in white bold on the
red face.

**Context.** Loop 9 re-scored Build 17 at **34.5/40** (judge-carried 33.0):
Innovation **9.0 MET**, Technical **9.0 MET**, Spatial 8.0 (architecture ceiling
reached), Polish **8.5** (9 achievable as layout work). The single biggest
remaining defect is the playhead: still not parented, and stretched. This
sprint targets Polish 9 and the playhead defect directly. The accepted
direction is the v2 Vision Pro set (`concepts-visionpro-v2/`, esp. 04-the-arc)
and the mission-control palette (`ui-redesign/DESIGN-SPEC.md` v2.0): warm paper
`#F4EFE6`, ink `#1A1D21`, signal red `#D93A1E`, amber `#D98E04`.

**How the renders were made.** Each image is the real Build 17 mid frame
(`b17-mid.png`, 03:14:14) with the timeline assembly erased to a clean plate
(`plate-mid.png`) and the new timeline drawn over it in HTML/CSS (sources kept
as `concept-N.html`, rendered with headless Chromium at 2160×2158). What Olly
sees is his actual app with only the timeline changed — same living room, same
control panel, same disc on the sofa above the band. **One honest caveat:**
the renders use real CSS `backdrop-filter` blur. The PICO SDK has no
backdrop-blur API (see Buildability), so the built glass will be translucent
tint + opacity, not true blur — like the existing `GlassPanel` (paper at 80%),
which already looks good in the frames. The renders show the design intent;
the build will be a half-step less frosted.

**What all three keep (functional requirements).** Readable axis 03:12–03:21:30;
fault band 03:14–03:20; two ticks; FAULT label; six service nodes (pay-gw /
checkout tied and staggered, inventory, auth / db / shipping hollow);
travelling playhead with clock pill + CONFIRMING label; the grey disc (sofa
button, centre ≈ (1102, 1614)) stays off the ribbon face — the band stays at
y1659–1730, disc bottom 1639, 20 px gap, in all three. Word budget unchanged:
the timeline carries the same ~21 words in every concept, room total stays 37
at rest.

## Concept 1 — Frosted Pill (`concept-1.png`)

**The idea.** One continuous frosted-glass pill instead of a bar. The track is
a single capsule: fully rounded ends (36 px radius at this scale), translucent
paper-white tint, a 1 px hairline highlight on its top edge, and a soft drop
shadow that lifts it off the table. The fault is not a red rectangle — it is a
translucent red wash *inside* the pill, feathered to transparent at both ends,
with a soft red glow blooming behind the pill. FAULT stays white bold, but now
it sits on a glow, not a stamp. The ticks sit on the clear glass at the ends.

**Materials.** Pill: white/paper tint at ~70% opacity over the room, blur 20 px
(in the render; tint-only in the build), 1 px white border at 65%, shadow
0 14 px 44 px black at 28%. Fault wash: signal red `#D93A1E` at 50–72% opacity
inside the pill, fading to 0 at both ends; glow behind: radial red at 45%,
blurred 24 px. Handle: a white glass capsule straddling the pill with a 6 px
red core down its centre — the red core *is* the "now" marker.

**Playhead / pill / label.** One travelling assembly at last. The glass
capsule handle rides the pill; a 2 px ink hairline runs from the handle down
to the clock pill; a 2 px horizontal connector joins the rule to the clock
pill's left edge; the CONFIRMING chip is attached to the clock pill's right
edge. Handle → rule → connector → clock → label: nothing floats free. The
clock pill is docked to the *side* of the rule (as today) because the tied
checkout node occupies the space directly below the handle — the connector is
what makes the offset read as parenting instead of drift.

**Nodes.** Frosted glass chips on 2 px hairline stems, dot + name + state word;
never-flipped nodes are hollow (transparent fill, 2 px state-colour border,
darkened state word so it reads on wood). Tie stagger reads downward, as today.

**What changes vs the current bar.** The bar becomes a pill; the fault becomes
a glow; the handle becomes glass with a red core; the playhead becomes one
connected assembly (the Loop 8 "no visual tether" defect, fixed).

## Concept 2 — Floating Segments (`concept-2.png`)

**The idea.** The track breaks into three floating glass pills with real gaps
between them — green / red fault / green — each with its own soft shadow, so
the timeline reads as objects floating in the room rather than a bar painted
on it. The fault segment is larger and sits slightly closer, with a red glow
shadow under it. The gaps at 03:14 and 03:20 *are* the fault boundaries: the
fault starts and ends visibly, in space, not just in colour.

**Materials.** Each segment: frosted glass pill (32 px radius; fault 38 px),
white 1 px border, shadow 0 14–18 px 30–44 px black at 25–30%. Green segments
carry a green tint wash (25–34% `#4CC38A`); the fault segment carries a red
wash (50–62% `#D93A1E`) plus a red glow shadow (0 0 70 px red at 50%). Ticks
sit on the end segments.

**Playhead / pill / label.** A floating glass disc (64 px) with a red core,
riding the track; the CONFIRMING chip floats above it on a 2 px tether; a
2 px rule drops from the disc to the clock pill, joined by a horizontal
connector. Disc → tether → label above, disc → rule → connector → clock
below: the playhead is one assembly with the label riding it.

**Nodes.** Glass orbs (46 px circles) with the state colour inside, name +
state in a small glass chip below; the tied checkout orb staggers diagonally
down-right so it clears the clock pill. Hollow orbs for auth / db / shipping.

**What changes vs the current bar.** One bar becomes three floating objects;
the fault gains depth and a glow; the playhead becomes a disc; the nodes
become orbs. The most spatial of the three — and the most new geometry.

## Concept 3 — Hairline (`concept-3.png`)

**The idea.** The most Apple-like in its restraint: no bar at all. A 2 px
hairline track (ink at 45%) with minute ticks; the fault is a soft red wash
behind the line — a blurred radial glow, no hard edges anywhere; FAULT is
small red capitals *below* the line (clear of the sofa button, which sits
above the track); the playhead is the clock pill itself, a frosted capsule
straddling the hairline, with the CONFIRMING chip attached to its right edge.
The room does the talking; the timeline whispers.

**Materials.** Hairline: 2 px ink at 45%, minute ticks 1 px at 30%. Wash:
radial red, 42% at centre fading to 0 at 75%, blurred 18 px. Clock pill:
frosted glass, 23 px radius, shadow 0 8 px 24 px black at 22%. CONFIRMING
chip: signal red at 88%, white text. Node dots: 16 px frosted circles with a
state-colour centre, hanging below the line on 1 px hairlines.

**Playhead / pill / label.** The pill *is* the playhead — the hairline
disappears behind it and reappears on either side, which reads as "now"
without any marker. The CONFIRMING chip touches the pill's right edge. No
rule, no handle, no connector needed: two pieces, touching, travelling
together. The tied checkout label stacks below pay-gw's, as today.

**Nodes.** Tiny glass dots on 1 px stems, name (18 px bold ink) + state
(13 px muted) below. The quietest node treatment of the three; the state
words are the smallest text in the frame and the lowest-contrast — the one
legibility risk in this concept.

**What changes vs the current bar.** The bar disappears entirely; the fault
becomes a glow; the playhead becomes a pill; the nodes become dots. The
lowest-risk build and the calmest frame.

## Buildability — verified against the PICO Spatial SDK 6.2.8

Probed live from `core-6.2.8.aar` on the Mac (`javap` on the extracted
classes). All three concepts are buildable; they differ in effort and in how
many unproven visuals they carry.

**What the SDK can do (verified).**
- `BlendingMode`: OPAQUE, **TRANSPARENT**, ADD, FADE, MASKED, UNKNOWN.
- `UnlitMaterial`: `setBlendingMode()`, **`setOpacity(float)`**,
  `setDepthTest()`, `setDepthWrite()`, `setCullingMode()`,
  `setOpacityThreshold()`. Translucency is a real, currently unused
  capability — every material in the app today is OPAQUE.
- `MeshResource.Companion`: `createBox(BoxOption)`,
  **`createBox(Vector3, float)`** (second parameter unverified — almost
  certainly corner radius; confirm at implementation time),
  **`createCapsule(float, float)`** + `createCapsule(CapsuleOption)`,
  `createCylinder`, `createSphere`, `createPlane`, `createCone`,
  `createTorus`, `createVideoPanel`, `createWithRawMesh(RawMesh)`,
  `createWithMeshModel`.
- `RawMesh.create(RawMeshDescriptor)` + `replaceWithRawMesh` — a fully
  custom rounded-rect mesh is possible if the factories fall short.
- **What it cannot do:** true backdrop blur / vibrancy. The only blur class
  in the core AAR is `VideoBlurConfig` (video-related). The `WarRoomRoom.kt`
  header already records this: no blur/backdrop API in the design or
  foundation AARs; the fallback is translucent tint + soft shadow. The
  existing `GlassPanel` (Compose, paper at 80% + 8 dp shadow + 16 dp radius)
  is the proven approximation.
- True drop shadows on mesh entities: **not verified** — no shadow-casting
  API was found. Fallback is a larger, dark, low-opacity plane behind the
  object (FADE blending, ~25% black), offset down — the classic fake shadow.

**Per-concept verdict.**
- **Concept 1 — BUILDABLE, one open question.** The pill: a capsule mesh
  (`createCapsule`, rotated to lie horizontally) with TRANSPARENT + ~0.8
  paper tint — a capsule *is* a pill, no custom geometry. Or
  `createBox(Vector3, float)` if the float is corner radius (verify first).
  Or rebuild the ribbon as a wide Compose `GlassPanel` attachment (proven
  rounded + translucent + shadow — but a 2.9 m-wide attachment's dp↔world
  mapping is unverified; panels today are ~500 dp wide). The fault wash:
  a second translucent red capsule inside the fault span + a larger
  low-opacity red capsule behind it for the glow (FADE). The feathered
  ends: stepped gradient via the existing 32-slot segment pool (each slot a
  slightly different red opacity), or two overlapping FADE capsules.
  Fallback if the capsule route fails: keep the box-mesh pool, switch the
  materials to TRANSPARENT + opacity, and fake rounded ends with
  half-cylinders (`createCylinder` rotated 90°) at each end. The handle,
  rule, connector and chips are all proven shapes (thin boxes, GlassPanel).
- **Concept 2 — BUILDABLE, highest effort.** Each segment is a capsule or
  rounded box at its own depth (z stagger is just a different `RAIL_Z` per
  entity — the system already positions entities independently). The fault
  glow: a larger translucent red capsule behind the fault segment (FADE).
  The drop shadows: unverified — use the fake-shadow plane fallback.
  The disc playhead: a flattened sphere (`createSphere`) or a short
  cylinder facing the viewer, TRANSPARENT tint + red core sphere.
  Fallback for the disc: the existing box handle with rounded corners via
  `createBox(Vector3, float)`.
- **Concept 3 — BUILDABLE, lowest risk.** The hairline is a thin box
  (already proven — the ink rule is exactly this). The wash: a plane
  (`createPlane`) with FADE blending + red opacity ~0.35. Its soft edge is
  the one unproven visual — a flat-opacity plane has a hard boundary, so
  the fallback is a flattened translucent red sphere (a sphere has no
  edges by construction; scaled flat it reads as a soft blob), or three
  concentric FADE planes of decreasing opacity. The clock pill, CONFIRMING
  chip and node dots are the existing `GlassPanel` / small-sphere shapes —
  no new mesh work at all.

**What stays the same in every build.** The ribbon geometry (x90–2090,
y1659–1730, RAIL_Y 0.72), the time mapping (03:12–03:21:30, fault 03:14–03:20),
the node flip positions, the scrub driver, the zone divider stays deleted
(Loop 9 already removed it). No frozen files change. The segment pool's
recolour-on-reroll logic is reused in Concepts 1 and 2 (per-segment tint);
Concept 3 replaces the pool with a plane + wash.

## Recommendation

**Concept 1** is the pick: closest to the current architecture (same
single-track geometry, same segment-pool shape, same node layout), the
playhead fix the judges asked for is built into it (one connected assembly,
not three floating pieces), and the capsule route is one API call. Concept 3
is the low-risk alternative if the capsule or wash proves awkward in the
build — it needs almost no new geometry and is the calmest frame. Concept 2
is the most spatial but carries the most new code (three depth planes,
fake shadows, disc playhead) for a gain that is mostly depth theatre on a
frontal cone.

## Files

- `concept-1.png` / `concept-1.html` — Frosted Pill
- `concept-2.png` / `concept-2.html` — Floating Segments
- `concept-3.png` / `concept-3.html` — Hairline
- `plate-mid.png` — clean plate (B17 mid frame, timeline erased)
- `CONCEPTS.md` — this file
