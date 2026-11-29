# Stage Spike — Route (a) Build Proof

**Date:** 29 Nov 2026 · **SDK:** PICO Spatial SDK 6.2.8 · **Built on:** Olly's MacBook Pro (M1 Pro, JDK 17, AGP 8.8.0 / Gradle 8.10.2)
**Verdict: PASS (build) — route (a) compiles and packages. Runtime behaviour still UNPROVEN (emulator verification pending).**

This spike answers the Wave 3 API spike's open question (`WAVE-3-SPIKE.md` §6, route (a)):
can a Stage host real ECS geometry that moves under app control, with an
`AttachmentPanel` label at a `Vector3` — i.e. is the full-Compose-rewrite room
buildable at all? The answer at build level is **yes**.

## What was built

A separate minimal project (War-Room source, WelcomeSpace sample, and all
frozen files untouched):

- VM source: `council-loops/loop-3/stage-spike/` (also the report's sibling dir)
- Mac source: `/Users/olly/pico-war-room/stage-spike/` (separate from `~/pico-war-room/war-room-src/`)
- Package `com.pico.stagespike`, 5 Kotlin files, no Koin, no navigation, no
  editor-asset module — WelcomeSpace structure stripped to the minimum:
  - `platform/SpatialApplication.kt` — `Application` calling `launch(::stageSpikeApp)`
  - `platform/LaunchActivity.kt` — `SpatialLaunchActivity` subclass
  - `Main.kt` — `DefaultWindowContainer` (control panel) + `Stage(id = "room",
    immersion = Immersion(default = 100, min = 0, max = 100))`
  - `ui/MainPanel.kt` — flat panel with "ENTER THE ROOM" (`LocalSpatialNavigator.openStage("room", StageStyle.Full)`) and "CLOSE STAGE"
  - `ui/StageRoom.kt` — the proof itself (see below)

### The two mechanisms, as built

1. **Wavefront (ECS geometry, moves under app control).** A red boundary slab
   built from primitives only — no model/asset file:
   `MeshResource.createBox(BoxOption(Vector3(2.0f, 0.06f, 0.6f)))` +
   `UnlitMaterial.create(BlendingMode.OPAQUE)` with `setBaseColor(Color4(1f, 0.25f, 0.2f, 1f))`,
   wrapped in `ModelEntity(mesh, material)`. Placed via
   `TransformComponent.setPosition(Vector3(0f, 1.2f, z))`. A `LaunchedEffect`
   timer flips `z` between **-1.2 m and -3.4 m every ~1.6 s**; `SpatialView`'s
   `update` lambda re-applies the position from Compose state — the same
   mechanism WelcomeSpace uses for scale/drag (`ItemDisplayVolume.kt`).
   API facts were verified against the real 6.2.8 AARs in the Mac Gradle cache
   (`javap` on `core-6.2.8.aar`): `MeshResource.createBox/createPlane`,
   `ModelComponent(MeshResource, Material)`, `ModelEntity(mesh, material)`,
   `UnlitMaterial.create(BlendingMode)`, `TransformComponent.setPosition`
   all exist as used. Note: `MeshResource.createPlane(float, float, float)`
   also exists but its parameter meanings were not documented on the PICO
   reference page, so the unambiguous `createBox(BoxOption(Vector3))` was used.
2. **Label (AttachmentPanel at a Vector3).** `AttachmentPanel(id = "wave_label")`
   rendering design `Text("C1 pay-gw · 82.9%")`, attached to the entity from
   `attachments.entity("wave_label")`, positioned at
   `Vector3(0f, 1.75f, z)` and re-positioned in `update` so it rides the slab.
   This mirrors `ItemDisplayVolume.kt:194–199, 237` exactly.

## Build outcome — PASS

- `./gradlew assembleDebug` on the Mac: **BUILD SUCCESSFUL** (first build
  29 Nov ~16:18; confirming re-run `BUILD SUCCESSFUL in 863ms`, 34 tasks up-to-date).
- No toolchain workarounds were needed: the Compose toolchain configured
  exactly as in WelcomeSpace (`buildFeatures { compose = true }`, compose
  compiler plugin, the `resolutionStrategy` exclusions of stock
  `androidx.compose.ui` ui/ui-graphics/ui-text/foundation) compiles cleanly.
- No API workarounds: every spatial API used compiled as the Wave 3 spike
  report claimed (`SpatialLaunchActivity`, `launch`, `DefaultWindowContainer`,
  `Stage`, `SpatialView` initial/update/attachments, `AttachmentPanel`,
  `TransformComponent.setPosition(Vector3)`).

## APK

- Mac: `/Users/olly/pico-war-room/stage-spike/app/build/outputs/apk/debug/app-debug.apk`
- VM copy: `council-loops/loop-3/stage-spike-debug.apk` (same file, md5 verified)
- **md5:** `136863390db6d92931269da0964d9481`
- **Size:** 12,931,016 bytes
- Verified inside the APK: `aapt2 dump badging` → `package: name='com.pico.stagespike'`,
  `application-label:'StageSpike'`; manifest xmltree → application
  `com.pico.stagespike.platform.SpatialApplication`, activity
  `com.pico.stagespike.platform.LaunchActivity`, `pico.spatial.windowcontainer.*`
  meta-data present; dex strings contain the compiled `StageRoomKt` code.

## What was proven

- The Compose toolchain + spatial shell (`SpatialLaunchActivity` /
  `Application.launch()` / `Stage`) builds on the Mac with SDK 6.2.8.
- ECS geometry can be created from primitives (no asset bundle, no .glb) and
  given a colour via `UnlitMaterial`.
- The code paths for moving an entity between two `Vector3` positions and for
  attaching a label at a `Vector3` compile against the real SDK.

## What remains UNPROVEN (emulator verification — parent's job)

Nothing in this spike was run. The following must be checked live on the
emulator (AVD SpaceProgram_Smoke, emulator 6.2.1) before route (a) is committed to:

1. App launches to the flat "STAGE SPIKE" panel; "ENTER THE ROOM" opens the Stage.
2. Inside the Stage, the **red slab is visible** at ~1.2 m height.
3. The slab **moves**: take screenshots ~2 s apart — it should alternate
   between near (z = -1.2 m) and far (z = -3.4 m). If it sits still, the
   `update`-from-Compose-state drive does not work as assumed and that is a
   FAIL of the wavefront mechanism (not of the build).
4. The label **"C1 pay-gw · 82.9%" is visible** above the slab and follows it.
5. "CLOSE STAGE" (or back) returns to the flat panel without crashing.

Also still unproven by design (out of scope for this spike): whether
`AttachmentPanel` content accepts input/grab, whether multiple labels along an
arc stay legible, and the spatial caption-bar behaviour.

## Verdict

**PASS at build level.** Route (a) is not dead on API/toolchain grounds — the
Stage + ECS-geometry + AttachmentPanel shape compiles and packages. Whether it
is *visible and moving* on the emulator is the remaining question, and it is
the only thing standing between this spike and a commit to the rewrite.
