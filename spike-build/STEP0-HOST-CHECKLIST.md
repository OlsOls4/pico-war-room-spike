# Step 0 — Host Checklist (for Olly's macOS / Windows machine)

Why this exists: Step 0 FAILED in the Linux VM on 26 Nov 2026 — the PICO toolchain (Primer engine) refuses Linux outright ("Unsupported operating system: linux. Env setup is only supported on macOS and Windows"), and the VM has no KVM. The PICO build cannot run on Linux at all. Full log: `step0/STEP0-LOG.md`. W1 (incident bundle + scorer) is DONE and verified — it drops straight into the Kotlin scaffold once it exists.

## Host requirements

- macOS (reference workflow verified on macOS) or Windows (per the setup doc, Windows remains untested). Linux will not work.
- Hardware virtualization enabled (needed for the emulator).
- Node 20+, Git.

## Steps

1. `npm install -g @picoxr/pico-cli` — 0.7.0 is current (verified 26 Nov).
2. `pico-cli setup --region row` — configures the coding-agent hosts. A Doubao sign-in may be demanded (needed for SGS asset generation / VibeLab); that is a human step.
3. JDK: use Android Studio's bundled JDK if compatible, else Temurin 21.
4. `pico-cli doctor --fix` — repairs what it can (uv, graphify, Unity CLI in the VM run).
5. `pico-cli emulator install`, create an AVD, start the emulator.
6. Smoke test (setup doc §8): solar-system app `SpaceProgramHello`, package `com.example.spaceprogramhello`, device `SpaceProgram_Smoke` — 7 verification criteria in the doc. Setup doc (revision 2026-10-08) is saved at `step0/native-kotlin-setup.md`.
7. Run one official sample on the emulator — candidate **WelcomeSpace** (Stage/ECS). **SpatialUI** is closest to War-Room's panels. (Spatial Mesh / Spatial ML are device-only.)
8. Capability log: confirm what the PICO Spatial SDK exposes — `LocalSpatialCapabilities` / SceneCore `spatialCapabilities` are Google Jetpack XR APIs and whether PICO exposes them is UNVERIFIED. Do not code against those names until confirmed in the SDK.
9. Flat 2D fallback: same data/actions, never crash/blank — prove it by forcing it.
10. Then W2–W4 per `SPIKE-PLAN-2026-11-26.md`, dropping in `w1/` (bundle + scorer, 11/11 tests, md5 bd57f95c…).

## Approvals / decisions needed from Olly

- **Sample content:** the official samples clone in this VM is under a runtime execution-risk hold — building/running it needs Olly's explicit approval to proceed despite the check.
- **Host:** which macOS/Windows machine runs Step 0, or a cloud Mac/Windows host instead.
