# I9 Readback Spike — Verdict: NO-GO (26 Nov 2026)

**Verdict: NO-GO.** No camera frame was obtained in-app and rendered magnified — the GO criterion was not met. But the reason matters: the readback API path is real and verified at code level for a physical device; the failure is environmental, not "API absent". Classification per the spike spec: **API present (device-only), emulator explicitly unsupported** — a documented device-only path, still not a pass without a device.

Time used: ~1h (docs + code search, complete). Steps 2–3 (minimal app build, emulator run) were not attempted: no JDK / Android SDK / Android Studio / adb / pico-cli in this VM, no `/dev/kvm` (hardware-accelerated emulator impossible), and PICO's own docs state the emulator does not support SpatialML at all — so no toolchain investment could have produced a passing emulator run. No account created, no sign-in, no spend, no contact with organisers, no submission. Nothing was built, run, installed or published from the cloned sample repos.

## 1. The readback path EXISTS — RelaxMR (device only)

PICO's official Kotlin sample repo (`Pico-Developer/PICO-Spatial-SDK-Sample-SpatialML`, Spatial SDK 6.2.8, 9 Kotlin apps) documents two modes, and only one returns images to the app:

- **SpatialML (SecureMR) mode:** images stay in the isolated SpatialML service and appear in a protected spatial window. The app cannot read them. PICO's SecureMR blog: the secure process "has access to the camera images but does not send any output back to the application process"; "the application can create and write to [tensors], but it cannot read back data from them."
- **RelaxMR mode:** returns camera images to the app. `SuperResolutionApp/README.md` (official sample): *"Requests camera permission and returns images to the app for display and optional cloud queries."* `MainContainer.kt` (same repo): *"In RelaxMR mode, the zoomed camera image will be returned to the app, allowing for better user interfaces, but will request the user to explicitly allow the app to access the camera data."* `CameraConfirm.kt`: *"RelaxMR mode will give the app permission to access the camera."*

### Exact API sequence (from `SrAlgorithmImpl.kt`, official sample)

1. `SpatialMLInstance.create(context)` → wait until `ready` → `createSession(InitInfo(imageWidth, imageHeight, containerWidth/Height/Depth))` — `useSecureMr = false` selects RelaxMR.
2. `session.newGlobalTensor(MultiDimensionalInitInfo(DataType.Image.R8G8B8A8_U_DYNAMIC, intArrayOf(512, 512)))` → `dynamicTexture` (a `GlobalTensor`).
3. Pipeline (no model needed for raw frames): `rectifiedVSTAccess(rightImageResult = ..., leftImageResult = null, timestampResult = null, cameraMatrixResult = null)` — the VST camera operator that yields rectified passthrough images as tensors — then `convertColor(RGB_TO_RGBA, ..., dynamicTexture)`. (The sample adds affine + Real-ESRGAN inference in between; a minimal frame-acquisition app omits the model.)
4. Readback: `dynamicTexture.readbackContentSuspend()` → `TensorContent` (byte buffer — decode to Bitmap and display magnified) or `dynamicTexture.readbackAsTextureResourceSuspend()` → `TextureResource` (bind via `material.setBaseColorTexture(...)`).
5. Requires Android CAMERA permission + the user's explicit in-app confirmation of RelaxMR mode.

### API inventory (all from PICO's own repo / docs)

- Packages: `com.pico.spatial.ml.securemr` (`SpatialMLInstance`, `SpatialMLSession`, `GlobalTensor`, `Pipeline`, `Tensor`), `com.pico.spatial.ml.readback` (`TensorContent`, `readbackContentSuspend`, `readbackAsTextureResourceSuspend`).
- Operators: `rectifiedVSTAccess` (RectifiedVstAccessOperator — "provides the camera images from the headset as result tensors", SecureMR blog).
- Artifacts: `com.pico.spatial:bom:6.2.8`, `com.pico.spatial.ml:securemr`, `com.pico.spatial.ml:readback` (`gradle/libs.versions.toml`).
- Numeric readback example: `SpatialMLHelloApp/.../ReadbackExample.kt` — `output.readbackContentSuspend()` then read floats from `content.buffer`.
- Related: `SpatialMLCapture` (PICO Store app, PICO 4 Ultra) records stereo RGB + depth to SpatialMP4 — proves the hardware exposes frames to *system* apps, but it is a store app, not an SDK readback API for third-party apps; not a path for I9.

### What does NOT work (ruled out)

- **Unity/OpenXR passthrough:** display-only. Official passthrough doc: *"The PICO system directly processes the passthrough images, so the app is unable to access any images or videos of users' surroundings."* (`EnableSeeThroughManual` / `PassthroughFeature` = on/off control, not frame access.) No-go criterion "only passthrough on/off/opacity control" applies to this path only — the Kotlin Spatial SDK has a separate, real readback path (RelaxMR above).
- **Android Camera2/CameraX:** no evidence the VST cameras are exposed as Android cameras; no source found claiming so. Not a verified path.
- **SecureMR detection tensors:** model outputs (face boxes, landmarks, poses) are readable as numbers, but they contain no pixels — no magnification possible. Not a path for I9.

## 2. The emulator cannot run this — PICO's own words

- `samples/readmes/SpatialML_en.md` (PICO's own repo): **"PICO Emulator DOES NOT support SpatialML features, so a PICO device with PICO OS 6 is required."**
- Root `README.md`: *"A physical PICO headset with compatible PICO OS 6 SpatialML services and USB debugging enabled. Camera inference and headset alignment require device testing."*
- `FaceLandmarkerApp/README.md`: *"The emulator cannot validate camera inference or face alignment."*
- `SpatialMLHelloApp/README.md`: *"requires a physical PICO headset with compatible PICO OS 6 services for live camera input."*
- Third-party field notes agree (darkstring.com/pico-dev/spatial-ml, Spatial SDK 0.10.7): "Entry UI only on emulator; inference needs a PICO OS 6 device", "ML is officially unsupported in emulator", "RelaxMR can read it back as TensorContent or TextureResource for UI and VQA" — but this is secondary evidence; the verdict above rests on PICO's own repo, not on it.

## 3. Steps 2–3: not run — setup blockers (precise)

- **No toolchain in this VM:** no JDK (`/usr/lib/jvm` absent), no Android SDK, no Android Studio, no `adb`, no `pico-cli`. Requirements per the sample repo: Android Studio, JDK 21, Android SDK 35, Git LFS.
- **No `/dev/kvm`:** hardware-accelerated Android/PICO emulator is impossible in this VM. (4 vCPU, ~1 GB RAM free — software emulation of an OS 6 system image is not viable here either.)
- **Decisive:** even with a perfect toolchain, step 3's only passing outcome ("API present, synthetic feed returned" in the emulator) is ruled out by §2. Installing the toolchain would not have changed the verdict, so no time was spent on it.
- **Minimal app (not compiled, not run):** the call sequence in §1 is the complete minimal-app design. A device run would be: RelaxMR session → `rectifiedVSTAccess` → `convertColor` into a `GlobalTensor` → `readbackContentSuspend()` → decode RGBA bytes to Bitmap → display magnified, logging success/error at each step. No OCR, TTS, or gaze. Estimated ~1.5h on a machine with the toolchain + a device. This code was NOT written out as a buildable project here (no toolchain to verify it against) — the sequence above is the spec for that later step.

## 4. What could still re-open I9

1. **A physical PICO headset with PICO OS 6 SpatialML services in hand.** That is the only environment where the RelaxMR readback path can be executed and a frame rendered magnified. Open question: exactly which models qualify — the samples say "PICO OS 6" (Space Pro is the OS 6 device; PICO 4 Ultra runs OS 5.x, where SecureMR exists from 5.13+ but the Spatial SDK 6.2.8 samples demand OS 6 services). Verify the model/OS combination before buying or borrowing anything.
2. **A Program demo device** (promotion condition (b)) — Mission Control registration was still "coming soon" on 26 Nov; demo devices are limited, in-person only, no guarantee. Still not actionable.
3. **Nothing in the emulator route can re-open it.** The emulator limitation is a vendor statement, not a gap in this spike.

## 5. Second, independent blocker for I9 in this competition

Even if (1) verified a frame readback on a device, I9 still cannot be *submitted* as a working entry: the competition's main page says emulator-only submissions, with in-headset files/videos disqualified — while the rules say Platform-or-emulator. An I9 entry's core (real-world text through the camera) cannot be demonstrated on the emulator at all, and hardware video is the disqualified form. So a device-verified readback would re-open I9 as a *technical possibility* only; it would not make it submittable under the emulator-only banner. This needs a rules clarification before any I9 build time is spent, even with a device in hand.

## Sources (all accessed 26 Nov 2026)

- `https://github.com/Pico-Developer/PICO-Spatial-SDK-Sample-SpatialML` — root README, `SuperResolutionApp/README.md`, `SuperResolutionPipelineApp/README.md`, `SpatialMLHelloApp/README.md`, `FaceLandmarkerApp/README.md`, `SrAlgorithmImpl.kt` (SuperResolutionApp + PipelineApp), `MainContainer.kt`, `CameraConfirm.kt`, `ReadbackExample.kt`, `gradle/libs.versions.toml` (cloned 26 Nov 2026; read only, nothing built/run from it).
- `https://github.com/Pico-Developer/PICO-Spatial-SDK-Samples` — `readmes/SpatialML_en.md` (emulator statement).
- `https://developer.picoxr.com/blog/introducing-securemr/` — SecureMR: no output back to the app; tensors write-only for the app; `RectifiedVstAccessOperator`.
- `https://developer.picoxr.com/document/unity-openxr/passthrough/` — "the app is unable to access any images or videos of users' surroundings" (Unity/OpenXR passthrough only).
- `https://developer.picoxr.com/document/unity/spatialmlcapture/` — SpatialMLCapture store app (system-level recording, not an SDK API).
- `https://www.darkstring.com/pico-dev/spatial-ml` — secondary field notes (emulator run, SDK 0.10.7); corroborating only.
- `https://huggingface.co/picoxr/face-mediapipe-pipeline` — `SpatialMLSession.loadPipelinePackageFromAssets`, `com.pico.spatial.ml.securemr.*` imports.
