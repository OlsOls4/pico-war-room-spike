# Loop 6 — Build 14: Fault Ribbon repair

**29 Nov 2026 ~23:00. APK md5 `fb3a21a08c7a927af8b693393988c412`, 13,256,318 bytes** (`war-room-ribbon-repair-debug.apk`, this folder). **142/142 unit tests pass** on the Mac (canonical `./gradlew testDebugUnitTest`; was 138/138 in Build 13). VM source tree verified byte-for-byte identical to the Mac build tree. **Live verification PENDING — parent verifies rest + 03:14 frames.**

## What changed (all six Loop 5 fixes)

1. **Playhead assembly, one unit.** The Build 13 ring was a cylinder at `RAIL_Z` — geometrically buried inside the 0.10 m ribbon slab, invisible. Replaced by a thin red box (0.06×0.06×0.01, SignalRed) at the ribbon's front edge (`z −2.05`), created exactly like the ink rule (`setPosition`, no explicit TransformComponent), sharing the rule's x by construction — the two cannot disagree again. Clock pill + frontier/cursor label ride 0.28 m to the side of the rule (flips side at the midpoint), so the rule can never bisect them. Pill moved 0.68 → 0.64, label anchor 0.78 → 0.75 (see below).
2. **FAULT on the red face.** Bare-Text glyphs render ~0.055 m below their anchor (measured live); the anchor is raised by exactly that, so the glyphs land centred on the band. Ticks inset 0.12 m from the ribbon ends and raised 0.03 m (their own measured drop) — `03:21:30` no longer slices at the frame edge.
3. **Nodes hang below the ribbon.** Discs now hang from the band's bottom edge (stems above the disc) instead of rising above it, where the control panel occluded them. Hollow never-flipped nodes have a paper fill + 3 dp state-colour border (Build 13's border-only form read as scratches). The tie stagger reads downward. Divider kept as-is (ribbon-height bar, no text label — a label costs 2 words against the 51 cap, and the zone is too narrow for a hanging divider).
4. **Projection harness → rendered extents.** Now asserts screen boxes (not anchor points) for handle, pill, frontier/cursor label, FAULT, ticks, node discs, divider and cause mirrors — in-frame, below the B7 window bottom, pairwise non-overlapping — at rest, central scrub (03:14), mid-scrub with the agent cursor, and the verified closing frame. Mirror boxes use the measured base card (0.90×0.10 m) × placement scale.
5. **Agent cursor on the ribbon.** The driver sets `TESTING C3` / `CONFIRMING ORDER` (red, same slot as the frontier label, 2 words so the count holds at 51 mid-scrub) before each scrub glide and clears it when the step lands. The travelling label makes the glide visible even in a still.
6. **AGENTIC-WORKFLOW.md** updated to Build 14 (142/142, Loop 5 scores 27–29/40, five loops / sixteen judges), live verification marked PENDING.

## What the harness caught (the build's own fixes, before any live check)

- The first tied-stem step (0.046 m) was shorter than the disc height (0.06 m): the two tie discs overlapped by 11 px. Stem grew to 0.102 m (89 dp), closing #1 mirror moved to (−1.20, 0.42) to keep its clearance.
- The pill/label boxes overlapped by 8 px → pill 0.64, label anchor 0.75.
- The rest label sat squarely on the db disc (label x 1.17 = db's x) → the label's move to 0.75 clears it by ~32 px.
- The flat mirror box overstated the dimmed mirrors (scale 0.55 ignored) → boxes now scale with the placement.

## Bugs fixed en route (pre-existing, in the VM copy)

- `RAIL_Y` was referenced by `RoomUiState` but defined only in `WarRoomRoom.kt` — added to the companion (the `minus` ambiguities were a cascade of that one error).
- `setAgentCursorLabel` clashed with the property's generated JVM setter — renamed `setAgentCursor`.
- `fixVerified` is `private set` — tests now drive `grab → beginVerify → completeVerify`.

## Honest gaps — live frame adjudicates

- **Grey disc identity unresolved.** The Build 13 ring is gone outright, so if the disc disappears it was the ring; if it persists it is a separate stale/emulator artefact. No claim either way until the frame.
- **FAULT / tick corrections are empirical constants** (0.055 m / 0.03 m drops measured from Loop 5 pixel sampling). If a live frame shows either label off the band again, adjust the constant, not the anchor logic.
- **Divider has no text label by design** (word budget). Loop 6 judges may still want one.
- **Mirror box heights are modelled, not measured** (translucent panel edges don't pixel-sample). The tied-disc vs closing-mirror clearance is ~50 px on the model; the real number is the live frame's.
- Word count: 51 at rest / scrub-start / mid-scrub (51 with cursor), **49 at verified rest** (frontier hidden — the verify panel carries the message).
- Frozen files untouched; `dp(80f)` root top padding untouched; all Waves 1/2a/2b, Build 8 legibility, Agent Investigator + auto-start, Build 12 lifetime fixes retained.
