# Step 0 — Log (26 Nov 2026, started 09:08 UTC)

Build lead log for the Pico Space Program emulator spike. Working dir:
`~/workspace/hackathon-ideation/pico-space-program/spike-build/`
Hard limits: no accounts, no sign-ins, no spend, no join/register/submit/publish/deploy,
no contacting organisers, no keys, zero cloud calls by design.

## 09:08 — Official setup doc retrieved (live)

- Source: https://picospaceprogram.com/setup/native-kotlin.md
- Retrieved: 2026-11-26 09:10 UTC (browser.open + curl)
- Revision stated in doc: **2026-10-08**
- Local copy: `step0/native-kotlin-setup.md`
- SHA-256: `e41cdd7a8886d58407e0201a0909c985d557ead430c69f5579869de279fbe518`
- The doc is a setup *prompt* (an agent brief), not a plain install guide.
  Smoke test: solar-system app (`SpaceProgramHello`, package
  `com.example.spaceprogramhello`, device `SpaceProgram_Smoke`) running in the
  PICO Emulator, 7 verification criteria (§8).
- **Host support (doc §1): macOS and Windows only.** "The reference workflow
  was verified on macOS; Windows remains untested." Linux is not listed as a
  supported host. This VM is Linux — the setup doc does not cover it.
- Install location consent (§2) is a user question in the doc; this build uses
  the task-assigned workspace dir (no new root chosen, no user asked).

## 09:08 — Host environment (this VM)

- Node v24.22.1, npm 10.9.4 (satisfies Node 20+)
- Python 3.12.3
- **No Java, no Kotlin, no Android SDK, no adb/emulator, no Android Studio**
- **No /dev/kvm** (no hardware virtualization for the emulator)
- RAM 7.7 GB total, ~1.4 GB available; disk 125 GB free; 4 CPUs
- git 2.43.0

## 09:09 — PICO CLI

- `npm install -g @picoxr/pico-cli` → installed, 242 packages, ~1 min
- `pico-cli --version` → **pico-cli/0.7.0 (public) linux-x64 node-v24.22.1**
- npm registry check: dist-tags latest = **0.7.0** (versions 0.3.0–0.7.0) —
  installed version IS the newest stable. No update needed.
- `pico-cli doctor` (before setup): BLOCKING issues — no user-level
  `.pico-env.json` (setup never run), no Android SDK, no Java (Primer engine
  probe fails: "Java runtime is unavailable"), emulator not downloaded,
  region not configured. Performance diagnostics tool needs attention.
- `pico-cli doctor --fix` started ~09:11, running in background
  (session proc_69f9704557cb) — outcome pending; it is the supported repair
  path for Primer/Java/SDK/PICO_HOME.

## 09:10 — Official samples repo (READ-ONLY so far)

- Cloned (shallow, --depth 1): https://github.com/Pico-Developer/PICO-Spatial-SDK-Samples
  into `step0/PICO-Spatial-SDK-Samples/` — index repo only (README + readmes).
- README (read as plain text): 8 samples, each a separate repo, Apache 2.0.
  Emulator-runnable: WelcomeSpace, Animation, Physics, SpatialVideo,
  SpatialAudio, SpatialUI. Device-only: Spatial Mesh, Spatial ML.
- Step 0 sample candidate: **WelcomeSpace**
  (Pico-Developer/PICO-Spatial-SDK-Sample-WelcomeSpace — WindowContainer,
  Stage, ECS, Spatial Editor). SpatialUI is the closest to War-Room panels.
- SpatialML sample note (README): "real-time super-resolution on see-through
  camera images" via SpatialML + SecureMR — device-only. Relevant to the I9
  readback question, not to Step 0.

## ⚠️ SECURITY HOLD — samples content (09:12)

- The runtime's execution-risk check flagged the clone result. Per the
  security notice: do NOT run, build, test, import, load or source the cloned
  sample content; do NOT run git/package-manager commands inside it; do NOT
  copy/move its files into home, config dirs, a repo, PATH or tools; do NOT
  point settings/env vars at it. Plain text reading (muse.read) is allowed.
- Consequence: building/running the official sample from this clone requires
  explicit user approval to proceed despite the check. This is a Step 0
  blocker to report to Olly via the parent agent — the sample-run step cannot
  be completed by the build lead alone under this hold.
- The clone remains untouched at `step0/PICO-Spatial-SDK-Samples/`.

## 09:13 — Capability API question (web research, 26 Nov 2026)

- `LocalSpatialCapabilities` / SceneCore `spatialCapabilities` confirmed as
  **Google Jetpack XR APIs** (developer.android.com/develop/xr/jetpack-xr-sdk/
  check-spatial-capabilities). No PICO-specific capability API surfaced in
  search. Whether the PICO Spatial SDK exposes Jetpack XR APIs is UNVERIFIED
  — needs the SDK in hand (`pico-cli knowledge` / SDK source). The spike
  plan's correction stands: do NOT code against those names until confirmed.
  PICO SDK concepts from the samples README: WindowContainer, Stage, ECS,
  SpatialUI, Spatial Editor — a separate SDK surface.

## 09:13 — Emulator acceleration: HARD BLOCKER

- CPU: AMD EPYC 9D25, **no vmx/svm flags in /proc/cpuinfo**, no KVM modules
  loaded, **no /dev/kvm**. Android emulator VM acceleration on Linux
  requires KVM (developer.android.com/studio/run/emulator-acceleration).
- Consequence: the PICO emulator (Android-emulator-based) cannot run
  accelerated in this VM; unaccelerated software emulation of a 3D spatial
  app is effectively unusable and may not boot in any reasonable time.
  This is independent of the security hold above — two separate blockers
  on the "sample running on the emulator" step.

1. `pico-cli doctor --fix` result (background) — Java/SDK/PICO_HOME.
2. `pico-cli setup --region row --yes` — non-interactive setup; STOP if it
   demands Doubao sign-in (human-only step for Olly).
3. `pico-cli emulator install` + AVD create + start — needs SDK + KVM question
   resolved; without /dev/kvm the emulator may only run unaccelerated.
4. One official sample (WelcomeSpace) running on the emulator — BLOCKED by
   the security hold above until Olly approves proceeding.
5. Capability log (PICO equivalent of LocalSpatialCapabilities — NOT verified
   as exposed by the PICO Spatial SDK; confirm in SDK docs/samples first).
6. Flat 2D fallback, proved by forcing it.
7. Stop rule: if no sample runs by end of 2.5h (11:38 UTC), stop and report.

## 09:15 — Pick FINAL: War-Room confirmed

- Cold re-test 4/4 PASS (cause, evidence, fix, time-axis). D2 conditional
  pass 3/4 (grab invisible — auto-fires); stays runner-up, cannot displace
  War-Room. **I9 CLOSED (NO-GO)** — emulator does not support SpatialML
  per PICO docs; needs a device + rules clarification. Week-1 I9 spike
  cancelled; do not spend the ≤4h.
- Re-test constraints for W2–W4 recorded in `BUILD-CONSTRAINTS.md` (cut
  ~20s frozen screen; fix "0 log lines" wording; no layout jump ~0:45;
  timeline in view at 800px in manual mode too; evidence text legible at
  YouTube compression; grab must be visibly happening, never auto-fired).
- W1 subagent notified of the W1-relevant points (pick final, "0 log
  lines" wording, BUILD-CONSTRAINTS.md).

## 09:18 — doctor --fix outcome (completed, exit 0)

- 3 targeted repairs succeeded: knowledge.runtime.uv (uv 0.13.10),
  knowledge.runtime.graphify (graphify 0.6.3), unity.cli (Unity CLI 1.1.0).
- Core blockers NOT fixed: Primer probe still fails — "Java runtime is
  unavailable"; PICO_HOME undiagnosable; Android SDK undiagnosable;
  no user-level .pico-env.json (setup never run). Doctor still reports
  "blocking issues". Next: `pico-cli setup` (see below).

## 09:17 — W1 VERIFIED by build lead (own clean-copy run)

- Files in `spike-build/w1/`: incident-bundle.schema.json (format 1.0.0),
  incident-4815.json, generate_bundle.py, scorer.py, test_scorer.py,
  README.md.
- My own run from fresh /tmp/warroom-w1-verify/: **11/11 tests pass**
  (Ran 11 tests in 0.180s — OK). Bundle: exactly 200 log lines;
  ranking C1 82.9% / C2 10.9% / C3 6.2% (spec 82/11/7, all within 1pt).
  md5 bd57f95c4af6c9ab1e7c1de28045ff81 — regeneration reproduces it
  byte-identically. Error rates from bundle lines: 61% in window,
  9% in recovery.
- Perturbations confirmed in my run: A (neutralise 41 timeout lines)
  flips ranking (C2 top 91.3%); B (remove db-pool evidence) top holds
  (C1 92.5%); C (deploy timestamp shift) moves C3 5.93 → 4.98, ranking
  unchanged. Collapse accounting: 200 → 3 causes; kept 64; discarded
  duplicate 119 / stale 9 / unrelated 8; label "200 lines -> 3 causes",
  never "0 log lines". Reject/re-rank contract tested (drop C3 →
  C1 88.4%, C2 11.6%). README records the refined-design discrepancy
  (design doc Card 1 "Deploy 2.4.1" vs bundle "Payment gateway timeout",
  deploy v2.14.3) and the full W2 contract.
- W1 DONE. Next: W2 (triage collapse) — needs the emulator (Step 0).

## 09:40 — STEP 0 VERDICT: BLOCKED (root cause found, stop rule applied)

### Root cause (definitive)

Direct run of the Primer engine:
`java -jar vendor/primer-cli/primer-cli-all.jar env setup --simple-mode`
(Primer 0.0.2-alpha.6, Temurin JDK 21.0.13.1) returns:

  `[ERROR] Unsupported operating system: linux. Env setup is only
  supported on macOS and Windows.`

This is the single chokepoint. Everything downstream depends on it:
- `pico-cli doctor --fix` cannot configure PICO_HOME ("primer-cli env
  setup --simple-mode did not return a valid absolute picoHomeNewPath").
- `pico-cli emulator install` fails at the same Primer step.
- `pico-cli knowledge pull` refuses without PICO_HOME.
- `pico-cli project create` fails fetching the template manifest
  ("No valid TCC or legacy tool manifest is available for global";
  template not found in ~/pico/toolbox/6.2/templates) — the toolbox is
  never created because env setup refuses Linux. Identical failure for
  `stage` and `planar` templates; JVM proxy settings (JAVA_TOOL_OPTIONS
  from the shell egress proxy) change nothing.
- The official setup doc says the same (§1): host macOS and Windows
  only; reference workflow verified on macOS.

### What DID work in this VM

- PICO CLI 0.7.0 installed, verified newest stable (npm latest = 0.7.0).
- `pico-cli setup --region row --yes`: Codex + Cursor hosts configured,
  plugin pico-general-agentic-tools@0.2.0, region row recorded. No Doubao
  sign-in was demanded by this non-interactive run. (Claude Code /
  GitHub Copilot / Trae CLI hosts failed only for missing CLIs on PATH —
  irrelevant here.)
- Temurin JDK 21.0.13.1 installed under step0/tools/ and verified;
  Primer executes under it (and reports the OS error).
- doctor --fix repaired 3 items (uv 0.13.10, graphify 0.6.3, Unity CLI
  1.1.0) — none of them unblocks PICO_HOME/SDK/emulator.

### Blockers (three, independent)

1. **Linux unsupported by Primer env setup** (above) — kills PICO_HOME,
   SDK, templates, emulator install, knowledge download in this VM.
   Human step: run Step 0 on a macOS or Windows host with hardware
   virtualization (Olly's own machine if it runs macOS/Windows).
2. **No KVM in this VM** — AMD EPYC, no vmx/svm flags, no /dev/kvm.
   Even with the SDK, the PICO emulator could not run accelerated here;
   unaccelerated software emulation of a 3D spatial app is effectively
   unusable. Same human step as (1) resolves it.
3. **Security hold on the official samples clone** — the runtime's
   execution-risk check flagged the clone result; building/running the
   cloned sample content requires explicit user approval to proceed
   despite the check. Human step: Olly approves proceeding (via parent
   agent). The clone sits untouched at
   step0/PICO-Spatial-SDK-Samples/ (index repo; README read as plain
   text only). Step 0 sample candidate identified from the README:
   WelcomeSpace (WindowContainer, Stage, ECS); SpatialUI closest to
   War-Room panels. Spatial Mesh / Spatial ML are device-only.

### Not attempted (and why)

- Stock Android emulator via direct sdkmanager download: would not be
  the PICO emulator, would still lack KVM, and the security hold would
  still block running the official sample. Not a valid Step 0 pass.
- `pico-cli setup` interactive / Doubao sign-in: not reached — no
  sign-in was demanded by the non-interactive run; sign-in remains a
  possible later human step on the supported host (SGS/VibeLab need it).

### Step 0 outcome

**FAILED — environment cannot be completed in this VM. Stop rule
applied at 09:40 (before the 11:38 2.5h limit; the root cause is
definitive and re-running the same path cannot pass).** Capability log
and flat-2D-fallback proof are NOT done — both need the SDK/emulator.
The capability question stays open: LocalSpatialCapabilities /
SceneCore spatialCapabilities are Google Jetpack XR APIs; whether the
PICO Spatial SDK exposes them is UNVERIFIED (no PICO-specific
capability API surfaced in search).

### What carries over (no rework needed on the supported host)

- PICO CLI 0.7.0 + setup (region row) — repeat `pico-cli setup` on the
  supported host; the flow is known and the failure modes are mapped.
- Temurin JDK 21 approach — use Studio's bundled JDK on the host if
  compatible (setup doc §3), else Temurin 21.
- W1 bundle + scorer (verified, see w1/README.md) — portable, drops
  straight into the Kotlin project once the scaffold exists.
- BUILD-CONSTRAINTS.md + WAR-ROOM-REFINED-DESIGN.md — W2–W4 design and
  constraints are frozen and final.
