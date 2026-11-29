# Step 0 Diagnosis — Emulator Boot Failure, Run #3 (26 Nov 2026)

Run: https://github.com/OlsOls4/pico-war-room-spike/actions/runs/45801515746
Commit 8c88875, macos-15 (Apple Silicon M1, 3 CPU / 7 GB RAM).
Verdict: run CANCELLED at the 6h job timeout (16:32:37 GMT). Stage A passed.
Stage B failed at "Start emulator and wait for boot". Stage C skipped.
w1-tests passed 11/11. No artifacts. `/tmp/emu-start.log` was never uploaded.

## Log confirmation (browser read of run #3, 26 Nov 16:46–16:53 GMT)

Confirmed, verbatim from step 14 ("Start emulator and wait for boot"):
- `macOS denied creation of the Hypervisor Framework VM. ... Do not retry in the same execution context; relaunch through an authorized host channel that preserves the original QEMU code identity.`
- `Evidence: failed to initialize HVF: Invalid argument` / `HVF error: HV_UNSUPPORTED` / `Failure reason: hypervisor_runtime_denied` / `Retry same context: no`
- `qemu-system-aarch64: failed to initialize HVF: Invalid argument` at 10:32:25 — the emulator died **instantly**, not after a slow TCG boot. Host was `macos-26 (arm64)`, Apple M4 Pro (10 cores), 24 GB (workflow asked for `macos-15`; GitHub served a macos-26 image).
- No "TCG", "HAXM", "WHPX", "acceleration" or "emulator: ERROR" anywhere in the job logs.

Diagnostics hang corrected: it was **`adb devices`** hanging ("List of devices attached" then `- waiting for device -`, no device, no further output — `adb logcat` and `tail` never produced anything), not `pico-cli emulator log`. The 6h timeout was consumed by a hung `adb devices` with no adb server/device present. Fix: never run bare `adb devices` in diagnostics; use `timeout 30 adb devices` / guards, and cap the Diagnostics step.

Consequence: the $0 macos-15 "extend the wait" probe is ruled out — the emulator fails instantly on hypervisor denial, so a longer wait changes nothing. The live routes are the Windows larger runner (needs Team plan) or a self-hosted runner on real hardware.

## What the API proves (jobs endpoint, read 26 Nov 16:39 UTC)

| Step | Time (UTC) | Result |
|---|---|---|
| 8 pico-cli setup (Cursor only) | 10:28:05–10:28:30 | success — the Cursor-only fix worked |
| 9 pico-cli doctor | 10:28:30–10:28:34 | success |
| 10 Emulator doctor/setup | 10:28:34–10:28:36 | success |
| 11 Install PICO emulator bundle | 10:28:36–10:32:05 | success (~3.5 min) |
| 12 Create AVD (SpaceProgram_Smoke) | 10:32:05–10:32:10 | success (5 s) |
| 13 Locate Android SDK and adb | 10:32:10–10:32:13 | success (step never fails; does NOT prove adb was found) |
| 14 Start emulator and wait for boot | 10:32:13–10:57:33 | **failure** (25m 20s = the 150×10s loop, run to completion) |
| 15–17 Clone / Build / Install+launch | — | skipped |
| 18 Diagnostics | 10:57:33–16:32:37 | **never finished** (in_progress at cancellation, ~5h 35m) |
| 19 Upload evidence | — | pending, never ran |

Run page annotations: only the 6h-timeout error, a Node 20 deprecation
warning, and "Due to capacity constraints, jobs targeting macOS arm64
runners may experience longer queue times."

## What I could NOT obtain

The step logs. `GET .../actions/jobs/139845646401/logs` returns **403
unauthenticated**; the run page text fetch shows annotations only, no log
lines. The decisive evidence — the `cat /tmp/emu-start.log` output printed
at the end of step 14, and the Diagnostics step's hung command — is only
readable by a browser task signed in as OlsOls4. Parent action: open the
run page, read step 14 ("Start emulator and wait for boot", tail) and step
18 ("Diagnostics", tail), and report the exact lines.

## Root cause (most likely): no hypervisor in the runner VM

**GitHub-hosted macOS runners are macOS VMs with no nested virtualization,
so Hypervisor.Framework is unavailable inside them and the Android-emulator-
based PICO emulator cannot run accelerated.** It then either falls back to
QEMU TCG software emulation (arm64 Android boot under TCG takes far longer
than the 25-min wait) or exits at once on a hypervisor error — the step-14
log is the only discriminator, but both stem from the same missing
hypervisor.

Sources (all checked 26 Nov 2026):
- GitHub Docs, "Larger runners reference": "Nested-virtualization is not
  supported due to the limitation of Apple's Virtualization Framework."
- GitHub Docs, "GitHub-hosted runners": "each GitHub-hosted runner is a new
  virtual machine (VM) hosted by GitHub" and "While nested virtualization is
  technically possible while using runners, it is not officially supported."
- WarpBuild macOS runners reference: "macOS runners do not support nested
  virtualization and cannot run Docker"; nested-virt matrix: "Cloud: macOS
  | No | Label is ignored".
- opentools.ai: "The runner documentation says nested virtualization is
  unavailable" (arm64 macOS runners).
- First-hand, Feb 2026 (tjmaher.com): "macOS GitHub runners don't support
  nested virtualization (HVF) for Android emulators. Had to switch to
  ubuntu-latest with KVM."
- ghostvm.org (Apple Silicon VMs): "Nested virtualization | Can't run VMs
  inside VMs (hardware limitation)."
- Symptom match: install + AVD create need no hypervisor and passed; only
  the boot step — the one step that needs the hypervisor — failed, silently,
  for the full 25-min window.

Note: the older android-emulator-runner README (Intel era, HAXM on bare-metal
Mac minis) says macOS runners have hardware acceleration. That is stale for
arm64 VM-based runners; the current docs above supersede it.

## Hypothesis assessment

- (a) No HVF / nested virt — STRONGLY SUPPORTED (see above).
- (b) x86_64-only emulator bundle — UNLIKELY as primary cause. Install +
  AVD create succeeded; the CLI ships darwin-arm64 pieces; an arch mismatch
  ("bad CPU type") fails fast, not silently over 25 min. Not fully excluded
  without the log.
- (c) Needs a GUI / WindowServer — WEAKENED. GitHub macOS runners have a
  GUI session, and a missing WindowServer would fail fast, not hang boot.
  Note: `pico-cli emulator start` has NO headless/no-window flag (help
  verified on CLI 0.7.0 locally) — the CLI decides how the emulator opens.
- (d) Wrong AVD image/config — RULED OUT as primary. `emulator create`
  succeeded in 5 s with PICO's own image; a wrong image fails at create.
- (e) adb never found / wrong adb — POSSIBLE, NOT EXCLUDED. Step 13 never
  fails, so its "success" proves nothing; if `adb` was absent, the wait loop
  would behave identically (stderr suppressed). The step-14 log (step-13
  echo + `cat /tmp/emu-start.log`) settles it. Mitigate in the fix
  regardless: fail fast if adb is missing.
- (f) 7 GB RAM too small — CONTRIBUTING AT MOST. RAM pressure slows boot
  or OOM-kills with visible errors; it does not produce a silent 25-min
  no-show. TCG + 7 GB together make a slow boot slower, but RAM is not
  the root cause.

## The 6-hour waste

Step 18 Diagnostics hung for ~5h 35m. Prime suspect: `pico-cli emulator log`
("Display a PICO emulator launch log" — help text gives no timeout; with no
launch ever recorded it plausibly waits indefinitely). `adb logcat -d`
errors fast with no device, `emulator status` is a quick probe, `tail` is
instant — so `emulator log` is the suspect, unproven without its log.
Prevention: wrap every diagnostics command in `timeout 60 ... || true`,
give the Diagnostics step `timeout-minutes: 10`, and cut the job timeout
from 360 to 120 minutes.

## Concrete fix (workflow changes)

Do NOT re-run the current workflow expecting a different result — the
hypervisor wall is environmental, not a flake. Two candidate next runs,
in order:

### Option 1 — Free experiment: long TCG boot wait (low odds, $0)

Keep `macos-15`. Changes to `step0-spike.yml`:
1. Diagnostics step: `timeout-minutes: 10`, and prefix every command with
   `timeout 60` (e.g. `timeout 60 pico-cli emulator log || true`).
2. Job: `timeout-minutes: 120` (was 360).
3. "Start emulator" step: before starting, fail fast on adb —
   `command -v adb || { echo "adb NOT FOUND"; exit 1; }` and
   `adb devices` printed once; also `pico-cli emulator status` after
   launching, printed, so the log shows whether a process exists.
4. Extend the boot wait to 90 min (540×10 s) and add a mid-wait probe:
   every 10th iteration print `adb devices` + `pico-cli emulator status`.
   If the emulator is alive under TCG it may eventually boot; if
   `emu-start.log` shows an instant hypervisor error, stop — Option 1 is
   dead and the log proves it.
5. Upload `/tmp/emu-start.log` as an artifact on failure (add a step with
   `if: failure()` + `actions/upload-artifact`), so the next diagnosis
   does not need a browser read.

Odds: low. A 3D spatial emulator under TCG on 3 CPUs / 7 GB is unlikely to
boot usefully, and even a booted emulator would be too slow for Smart View
recording. Treat as one cheap probe, not the plan.

### Option 2 — Recommended: Windows larger runner (billed, needs probe)

`runs-on` for the step0 job becomes a Windows larger runner
(e.g. `windows-11` larger / the 4-vCPU Windows larger label). Rationale:
PICO's toolchain supports Windows (setup doc §1); GitHub's Feb 2023
changelog announced hardware-accelerated Android virtualization on larger
Windows (and Linux) runners; WHPX provides the hypervisor the emulator
needs. Linux is NOT an option — Primer refuses Linux outright, and KVM on
a Linux runner cannot help a toolchain that won't install there.
`macos-15-intel` is NOT an option either — same nested-virt wall, plus the
PICO sample is arm64-only.

Required workflow changes: rewrite the step0 job's shell steps for
PowerShell (setup-node/setup-java actions are cross-platform; `npm i -g
@picoxr/pico-cli`, `pico-cli setup --region row --yes --agent-tool cursor`,
and the emulator commands are the same; replace `find`/`grep`/`timeout`
with PowerShell equivalents, use `$env:PICO_HOME`, `adb` from the SDK path
the CLI reports). Keep the same staged structure, the 25-min boot wait,
and the Option-1 hardening (fail-fast adb check, Diagnostics timeouts,
upload `emu-start.log` on failure, job timeout 120).

Price (GitHub list, Nov 2026, multiple sources incl. runs-on.com and
GitHub's pricing reference): Windows 2-core larger runner **$0.010/min**,
Windows 4-core **$0.022/min**. A 60-min probe run on 2-core ≈ **$0.60**;
a 30-min run ≈ $0.30. Billed per minute even on public repos.

CAVEATS, both load-bearing:
- Larger runners require a **GitHub Team or Enterprise Cloud plan**
  (GitHub Docs, "GitHub-hosted runners": larger runners are provisioned
  "if you are on the GitHub Team or GitHub Enterprise Cloud plan").
  Olly's account is a personal Free account — confirm the plan situation
  before assuming a larger runner can even queue. (Team is $4/user/month.)
- PICO-on-Windows + WHPX is UNPROVEN for this emulator. The $0.60 probe
  run is the test; if the emulator still fails to boot there, the
  fallback is a self-hosted runner on a real Mac/Windows machine.

### $0 fallback if both fail: self-hosted runner

A self-hosted GitHub runner on a real Mac (Apple Silicon, HVF works on
bare metal) or a real Windows PC (Hyper-V/WHPX) costs $0 in GitHub fees.
Unknown whether Olly has such a machine (he is a Linux user). If he does,
register the repo's self-hosted runner there and run the same workflow
with `runs-on: self-hosted`. Next-cheapest managed Mac: AWS EC2 Mac
(mac1/m2, bare metal, HVF works) ~$0.65/hr on-demand with a 24h minimum
allocation (~$15.60 per allocation) — far dearer than the Windows larger
runner for occasional probes.

## Bottom line

Standard GitHub macOS runners cannot boot the PICO emulator: they are VMs
without nested virtualization, and the emulator needs a hypervisor. Do not
spend more free runs on `macos-15`. Next step is the Windows larger-runner
probe (~$0.60 + possible Team plan) or a self-hosted runner on real
hardware — after reading the step-14 log via browser to confirm no
instant hypervisor error is hiding behind the 25-min silence.

## Free routes (26 Nov 2026, ~17:30–18:00 UTC — free-route investigation)

Olly 26 Nov 17:29: "find a free route that doesn't involve me". Zero
spend, no new accounts, no sign-ins as Olly, no Doubao sign-in.
Investigated and attempted in priority order; outcome per route below.

### Route 1 — Linux APK build in this VM (no Primer): BLOCKED by security check

The WelcomeSpace sample is a standard Android app (Gradle 8.10.2, AGP
8.8.0, compileSdk 35, Spatial BOM 6.2.8, deps from google() /
mavenCentral() / ByteDance Volcengine — no credentials), so in principle
it builds with stock Gradle + Android SDK, no Primer needed. Verified
ready: Temurin JDK 21.0.13.1 at `step0/tools/jdk-21.0.13.1+2`;
dl.google.com reachable; sample repo URL
`Pico-Developer/PICO-Spatial-SDK-Sample-WelcomeSpace.git` (HEAD
6259f4473f255a99dbdd5ca7a02bc52c5be06011, verified live 26 Nov).

**Blocked, not failed:** the fresh `git clone` of the WelcomeSpace repo
triggered a runtime execution-risk check (26 Nov ~17:35) — the check
forbids running, building, extracting or otherwise processing the cloned
content, and requires the user to be asked in plain words whether to go
ahead, and to wait. The clone was killed mid-index-pack; no usable clone
contents remain in the VM. The earlier blanket authorisation ("proceed
with official sample content despite the hold", Olly 26 Nov) was for the
index-repo clone; this fresh check demands a fresh ask. **Exact human
step needed:** Olly says in plain words "go ahead and build the
WelcomeSpace sample despite the execution-risk check". Then resume with
exactly: `git clone --depth 1
https://github.com/Pico-Developer/PICO-Spatial-SDK-Sample-WelcomeSpace.git
step0/WelcomeSpace`, install Android SDK cmdline tools
(`tools/android-sdk/cmdline-tools`, build 13114758 from
dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip),
`sdkmanager "platform-tools" "platforms;android-35"
"build-tools;35.0.0"`, then with `JAVA_HOME=step0/tools/jdk-21.0.13.1+2`
and `ANDROID_HOME=step0/tools/android-sdk`: `cd step0/WelcomeSpace &&
./gradlew assembleDebug`. If the APK builds, W2–W4 app development
unblocks on Linux (build + unit tests, no emulator) — that was the prize.
Note: the `tools/android-sdk` download never happened (killed with the
clone command); nothing of the SDK is on disk.

### Route 2 — Other free CI with real Mac hardware: Azure yes (prepare), GitLab no, Cirrus dead

**Azure DevOps — VIABLE, prepared.** Microsoft Learn (Android
ecosystem doc, primary source): "If you're using a Microsoft-hosted
agent, use the macOS agent image with the Android emulator. Current
Android emulators require hardware acceleration to start. Azure DevOps
hosted Ubuntu agents do not support hardware acceleration." Free tier
(Microsoft Learn, "Microsoft-hosted agents"): **public project — 10
free Microsoft-hosted parallel jobs, up to 360 min each, NO overall
monthly time limit**; private project — 1 free job, 60 min each,
1,800 min/month. This repo is public, so $0. BUT the ARM64 caveat:
actions/runner-images#9472 shows macos-13-arm64 failing with
`HV_UNSUPPORTED` on Azure DevOps too (same runner-images as GitHub).
The Intel macOS images are where the Android emulator is reported
working (physical Mac Pros, HVF available). Current Intel image is
`macOS-26` (macOS-14 was removed 23 Nov 2026; `macOS-latest` is ARM64).
CAVEAT: the PICO emulator is an aarch64 guest and HVF on an Intel host
only accelerates x86_64 guests — so on Azure Intel it still runs under
TCG, same as the GitHub probe. Prepared: `spike-build/azure-pipelines.yml`
(YAML validated; jobs `apk_build` on ubuntu-latest — Gradle-only APK
build — and `step0_tcg` on `macOS-26` — full Step 0 with `-accel off`,
90-min boot wait, hardened diagnostics, job timeout 120 min).
**Exact human step:** create the Azure DevOps organisation + public
project and connect this repo, then create the pipeline from that file
(~5 min, one-time; sign-in can use a Microsoft account or GitHub
OlsOls4). No spend, no card required for the public free tier.

**GitLab.com — NOT VIABLE (three independent reasons).** (1) GitLab's
own docs: SaaS macOS jobs run in "a newly provisioned VM" (on AWS Mac
hardware / MacStadium Orka) — VMs, so the same nested-virtualisation /
HVF wall as GitHub. (2) Hosted macOS runners are beta and reported as
limited to Premium/Ultimate plans — Free may not get them at all.
(3) Free tier is 400 compute min/month per namespace with cost factors
(macOS M1 medium 6x, M2 Pro large 12x) → ~66 min/month on M1, and using
free minutes requires credit-card validation (a $1 authorisation) —
Olly's card, i.e. it involves him. No `.gitlab-ci.yml` prepared; the
route fails the brief.

**Cirrus CI — DEAD.** Free for OSS (50 compute credits/month = 500
macOS minutes), but its `macos_instance`s are VMs (Tart / Apple
Virtualization.framework) — same nested-virt wall — and Cirrus was
acquired by OpenAI and is shutting down 1 June 2026. Not prepared.

### Route 3 — Software-emulation (TCG) probe on the existing GitHub runner: PREPARED

`pico-cli emulator start` has **no flag** to pass extra emulator args
(help verified on CLI 0.7.0, reinstalled in the VM 26 Nov) — the CLI
cannot force TCG. But the emulator binary itself is a fork of the stock
Android emulator (run #3 logs show qemu-system-aarch64,
EmulatorContainer, EmulatorQtWindow), and the stock binary accepts
`-accel off`. Precedent: agtom-fn/Ollidar hit the identical
`HV_UNSUPPORTED` on macos-latest and booted an arm64-v8a AVD with
`-accel off` (TCG, arm64 guest on arm64 host — slower, but it boots).
Prepared, YAML-validated:
`spike-build/github-actions/.github/workflows/step0-tcg-probe.yml`
(15 steps, job timeout 120 min): CLI install, Cursor-only setup,
emulator install/create, fail-fast locate of the emulator binary
(`$HOME/.pico/emulator/emulator`) and adb, direct binary start with
`-accel off -no-window -no-snapshot -no-audio -gpu swiftshader_indirect
-memory 4096`, 90-min boot wait with mid-wait probes, WelcomeSpace
build/install/launch if boot passes, Diagnostics capped at 10 min with
every command under `timeout 60`, emulator log uploaded as an artifact
on failure. Success criterion is `sys.boot_completed` = 1 only — no
frame-rate requirement. **Remaining step (parent agent, browser
upload — no Olly input):** upload this one file to
`.github/workflows/` in OlsOls4/pico-war-room-spike; the push triggers
the probe run. Whether the PICO binary accepts `-accel off` is
unverified locally (no bundle on Linux); the probe run is the test, and
a flag rejection shows in the log as a fast, legible failure.

### Route 4 — PICO cloud build/emulator service: NONE EXISTS

PICO offers no cloud emulator or remote device-testing service.
developer.picoxr.com lists PICO Developer Center (a local desktop tool
for Windows/macOS that requires a physical headset over USB), the PICO
Emulator ("simulating PICO 4 series hardware... allowing developers to
work without physical devices" — on their own PC/Mac), SDKs and docs.
"App Testing" appears as a resource label with no cloud service behind
it. No free PICO-hosted route exists; do not chase one.

### Bottom line for the parent

- **Best no-Olly route available right now: the TCG probe** (prepared
  file above; parent uploads it, run is free, no Olly input). If
  `-accel off` boots the emulator, W2–W4 can proceed on the runner
  (slowly); if the binary rejects the flag, that is a fast, legible
  dead end.
- **Second route: Azure DevOps** (prepared file above) — same TCG
  physics on Intel macOS, plus a Linux APK-build job; needs one ~5-min
  human step (create the org/project). Worth doing only if the GitHub
  TCG probe fails or for the APK-build job.
- **Route 1 (Linux APK build) is the highest-value unblock for W2–W4
  but is gated on Olly's fresh go-ahead** for the execution-risk check
  on the WelcomeSpace clone — ask him in plain words.
- GitLab and Cirrus are out; no PICO cloud service exists.

## Linux APK build — ATTEMPTED 26 Nov ~18:00 UTC, FAILED (fundamental, macOS/Windows-only tool)

Olly gave the plain-words go-ahead 26 Nov ~17:46 ("Go ahead and build the
WelcomeSpace sample despite the execution-risk check"). Build agent ran
~17:47–18:10 UTC. Clone + SDK + dependency resolution ALL WORKED. The
build then failed at configuration on a PICO tool that exists only for
macOS/Windows. **No APK was produced** (`app/build/outputs/apk/debug/`
does not exist; the build died before compilation).

### What worked (verified)

- Clone: `git clone --depth 1
  https://github.com/Pico-Developer/PICO-Spatial-SDK-Sample-WelcomeSpace.git
  step0/WelcomeSpace` — HEAD `6259f4473f255a99dbdd5ca7a02bc52c5be06011`
  (matches the live HEAD verified 26 Nov), 172 files, ~981 MB on disk
  (took ~7 min on this network).
- Android SDK under `step0/tools/android-sdk/`: cmdline tools build
  13114758 (`commandlinetools-linux-13114758_latest.zip`, sha256
  `7ec96528…`), licences accepted, `sdkmanager "platform-tools"
  "platforms;android-35" "build-tools;35.0.0"` → platform-tools r37.0.3,
  platform-35 r02, build-tools r35. Install exit 0.
- Gradle 8.10.2 wrapper downloaded; `./gradlew assembleDebug
  --refresh-dependencies` ran 4m 17s and resolved AGP 8.8.0, Kotlin
  2.0.0, Spatial BOM 6.2.8 and all app dependencies (~257 MB in the
  module cache). Zero "Connection reset" in the final run.

### Environment fixes that made Java/Gradle work through the egress proxy (reusable)

All three were needed; each fixed a distinct failure:
1. **`-Djava.net.preferIPv4Stack=true`** — the proxy hostname
   `hatch-egress-proxy` resolves IPv6-first (`fd8b:4f84:7d32:99::1`) to
   an endpoint that drops/empties Java CONNECTs (HttpURLConnection:
   `NoSuchElementException` at `doTunneling0`; HttpClient: "Connection
   reset" / "failed to respond with a valid HTTP response"). The IPv4
   proxy `198.19.0.1:3128` answers CONNECT with `200 Connection
   Established` (verified by raw socket, with and without auth).
   Proven by A/B: identical HttpClient request fails without the flag,
   succeeds with it — even with a literal IPv4 proxy address (Java
   opens IPv6-mapped sockets without the flag).
2. **Hatch Egress CA into the Temurin cacerts** — the proxy MITMs TLS
   (`CN = Hatch Sandbox Egress CA, O = Hatch`); Java's trust store
   lacked it (`PKIX path building failed`). Imported
   `/usr/local/share/ca-certificates/hatch-egress-ca.crt` into
   `step0/tools/jdk-21.0.13.1+2/lib/security/cacerts` (alias
   `hatch-egress-ca`, SHA-256 fingerprint starts `78:25:78:13…`).
   curl worked throughout because it uses the system CA bundle.
3. **Gradle user home is `/root/.gradle`, NOT `~/.gradle`** — the exec
   shell runs as root, so `user.home` is `/root`; `gradle.properties`
   written to `/home/hatch/.gradle/` was silently never read. The
   working file is `/root/.gradle/gradle.properties` (proxyHost
   `198.19.0.1`, `systemProp.java.net.preferIPv4Stack=true`).
   **Gradle strips `-Djava.net.preferIPv4Stack` from
   `org.gradle.jvmargs` and from `GRADLE_OPTS` when launching the
   daemon** (verified in the daemon's `/proc/<pid>/cmdline`: tmpdir
   forwarded, preferIPv4Stack dropped) — the only way to get it onto
   the daemon JVM is `JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true
   -Djava.io.tmpdir=<workspace tmp>"` (no secrets in it).
   Working build command: `JAVA_HOME=<temurin21>
   ANDROID_HOME=<step0/tools/android-sdk> JAVA_TOOL_OPTIONS="..."
   ./gradlew assembleDebug --refresh-dependencies`.
- Also: `/tmp` (512 MB tmpfs) was 100% full from a stale
  `/tmp/pico-cli-install` (487 MB, from the morning) — deleted it;
  `java.io.tmpdir` pointed at `step0/tools/tmp` for all JVMs.

### The fatal error (exact)

```
FAILURE: Build failed with an exception.
* What went wrong:
Failed to notify build listener.
> Spatial Tools is not installed. Please install it by navigating to:
  Settings -> Languages & Frameworks -> PICO Spatial Tools -> Spatial
  Editor to install it.
* Exception is:
org.gradle.internal.event.ListenerNotificationException: Failed to notify build listener.
Caused by: java.lang.Exception: Spatial Tools is not installed. ...
    at com.pico.spatial.tools.tool.PackExt.throwSpatialToolsDirNotAvailableException(PackExt.kt:45)
    at com.pico.spatial.tools.tool.PluginExt.getSpatialEditHome(PluginExt.kt:557)
    at com.pico.spatial.tools.tool.PluginExt.getRealSpatialEditorVersion(PluginExt.kt:613)
    at com.pico.spatial.tools.SpatialPackPlugin$apply$1.invoke(SpatialPackPlugin.kt:83)
```

Cause: the `:editor-asset` module applies `id
'com.pico.spatial.tools' version '6.2.2'` (`spatial {
spatialToolsVersion = 6.2 }`). On apply, the plugin demands a Spatial
Editor ("Spatial Tools") install — resolved from DSL
`spatialEditorDirectory`, `spatial.tools.dir` in `local.properties`,
or `PICO_HOME` — and validates it contains a `spatialbundle` binary.
There is no Linux install to point it at:
- `pico-cli editor doctor`: "Host platform: Spatial Editor is
  supported only on macOS and Windows."
- `pico-cli editor install -y`: "Error: Spatial Editor lifecycle
  supports macOS and Windows only. Current platform: linux."
- The plugin's own strings (PackExt): "…is not supported by Spatial
  Pack Plugin. Only macOS and Windows are supported."

### Verdict

**FUNDAMENTAL, not fixable on Linux.** The WelcomeSpace sample as-is
cannot be built on Linux (or on any Linux CI, including the Azure
`apk_build` job on ubuntu-latest as currently prepared — that job will
fail at the same check; the APK build belongs on the macOS job, or the
pipeline needs rethinking). No missing package, no network issue, no
speculative fix remains: the pack step needs a macOS/Windows Spatial
Editor binary, and PICO ships none for Linux.

### What this does NOT block

The failure is specific to the sample's `:editor-asset` module and the
`com.pico.spatial.tools` plugin. The Spatial SDK *libraries*
(`com.pico.spatial:bom` 6.2.8, core/foundation/tracking/sense/ui)
resolved and downloaded fine as plain Maven artifacts. A War-Room
Gradle project that uses only the SDK libraries — no `spatial.tools`
plugin, no `.spatialproject` editor assets — has no known Linux
blocker from this attempt (UNVERIFIED: needs a W2 spike project to
prove). If War-Room needs 3D editor assets, they must be packaged on
macOS/Windows (or pre-packaged bundles committed to the repo).

Artifacts left on disk for reuse: the WelcomeSpace clone
(`step0/WelcomeSpace`, 981 MB), the SDK (`step0/tools/android-sdk`,
456 MB), the Temurin JDK with the Hatch CA imported, and the Gradle
module cache under `/root/.gradle/caches` (~257 MB+ of resolved deps).
Build logs: `step0/tools/tmp/gradle-build6.log` (the 4m17s run),
`gradle-build-info4.log` (HttpClient resets before the fix).

---

## W2 spike — War-Room-style app builds on Linux WITHOUT the Spatial Editor: PROVEN (26 Nov 2026, ~18:15–18:20 UTC)

**Verdict: YES, it builds. W2 app development is unblocked on Linux.**

Minimal spike project `spike-build/w2-spike/` (`WarRoomSpike`, Gradle
8.10.2, AGP 8.8.0, compileSdk 35, Kotlin 2.0.0, Spatial BOM 6.2.8, one
trivial `Activity` with a TextView — plain Android, no spatial scene;
the point was the BUILD): `./gradlew assembleDebug` → **BUILD
SUCCESSFUL in 5m 26s, 34 tasks, exit 0**.

APK: `w2-spike/app/build/outputs/apk/debug/app-debug.apk`,
**11,222,987 bytes**, md5
`afdc9dfd33ca9497f412da8e4859d4b5`, sha256
`17c17680127cd575642eb1abdff316f7b065f3849f18f7b9eedd0725561254c9`.
The APK contains the PICO libraries (META-INF version markers
`com.pico.spatial.ui.foundation_foundation.version`,
`com.pico.spatial.ui_ui.version`, etc. — the SDK code is in the APK,
not just on the classpath).

### What the spike uses (and deliberately does NOT)

- SDK libraries only: `platform(com.pico.spatial:bom)` 6.2.8 +
  `com.pico.spatial.core:core`, `com.pico.spatial.foundation:foundation`,
  `com.pico.spatial.ui:foundation`, `com.pico.spatial.ui:platform`,
  `com.pico.spatial.ui:design` — all resolved as plain AARs from the
  ByteDance Volcengine Maven repo
  (`https://artifact.bytedance.com/repository/Volcengine`, no
  credentials), now cached under `/root/.gradle/caches/modules-2/`
  (e.g. `core-6.2.8.aar`, `foundation-6.2.8.aar`,
  `platform-6.2.8.aar`, `design-6.2.8.aar`, plus transitive Compose UI
  AARs). Repos mirror the sample: google() / mavenCentral() /
  Volcengine; `repositoriesMode FAIL_ON_PROJECT_REPOS`.
- NO `com.pico.spatial.tools` plugin, NO `:editor-asset` module, NO
  `.spatialproject`, NO editor assets. That is the whole difference
  from WelcomeSpace — and the build passes without any of it.
- One warning only: `stripDebugDebugSymbols` could not strip
  `libandroidx.graphics.path.so` ("packaging them as they are") —
  cosmetic, does not fail the build.

### Correction to the earlier record

The "Linux APK build" section above says the Spatial SDK libraries
"resolved and downloaded fine as plain Maven artifacts" during the
WelcomeSpace attempt. That was WRONG: cache inspection during the
spike showed only the `com.pico.spatial.tools` plugin jar (196 KB)
had ever been cached — the WelcomeSpace build died at configuration
before dependency resolution, so the SDK libraries were never
resolved then. **This spike is the first actual resolution of the
SDK libraries on Linux**, and it succeeded. The earlier verdict
(WelcomeSpace cannot build on Linux) stands unchanged; only the
claim about the libraries was premature.

### Environment (reused, not rediscovered)

Same as the WelcomeSpace attempt: `JAVA_HOME` = Temurin 21 at
`step0/tools/jdk-21.0.13.1+2` (Hatch CA imported), `ANDROID_HOME` =
`step0/tools/android-sdk`, `JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true
-Djava.io.tmpdir=<step0/tools/tmp>"`, Gradle user home `/root/.gradle`
(proxy in `/root/.gradle/gradle.properties`). The spike's own
`gradle.properties` deliberately does NOT set `org.gradle.jvmargs`
(project properties would override the user-home ones). Build log:
`step0/tools/tmp/w2-spike-build.log` (46 lines, tail only — the full
run was captured by the exec session).

### What this unblocks / does not

- W2 (triage collapse UI), W3, W4 app code can now be written, built
  and unit-tested on Linux in this VM with no emulator and no macOS
  host. The emulator is still needed only for the final demo
  recording / interaction verification (TCG probe run #2 pending).
- NOT proven: `tracking` and `sense` libraries (not in the spike's
  subset — add them to the spike deps and rebuild if War-Room needs
  them); any `.spatialproject` / editor-asset content (still needs a
  macOS/Windows Spatial Editor to produce — pre-package on macOS or
  avoid); running the APK anywhere (no device/emulator in this VM).
- Azure: `spike-build/azure-pipelines.yml` fixed in the same session
  — ubuntu `apk_build` job REMOVED (it would fail at the same Spatial
  Tools check), APK build moved onto the `macOS-26` job with a
  `pico-cli editor install -y` step first (plain download per CLI
  help, no sign-in flags; UNPROVEN in CI), and the macOS locate step
  got the same recursive/symlink-tolerant fix as the GitHub TCG probe
  (run #1 died there in 1 s). YAML parses: 1 job (`step0_tcg`),
  16 steps, no top-level pool. If the War-Room project stays
  libraries-only, a Linux job can be re-added for THAT project —
  never for WelcomeSpace.

---

## TCG probe run #1 — FAILED FAST at the locate step (26 Nov 2026, 17:40–17:44 GMT)

Run: https://github.com/OlsOls4/pico-war-room-spike/actions/runs/45869716309 (commit deae112, job 140081660174). Concluded **failure** in ~4 min. Verified from the public jobs-list API (one call; log downloads need auth and 403):

- Steps 1–9 all **success**: checkout, Node 20, JDK 21, CLI install, Cursor-only setup, doctor, emulator bundle install (~2.5 min), AVD creation (4 s).
- Step 10, **"Locate emulator binary and adb (fail fast if missing)", failed in 1 second** (17:44:11–17:44:12). Steps 11–14 (TCG boot, WelcomeSpace clone/build/install) skipped; Diagnostics and evidence upload succeeded.
- The exact failing sub-check (emulator binary vs adb) is **not visible** — step logs need auth. The run-page text fetch also failed at the tool level, so no log text was recovered.

**What the 1-second failure means:** the old step's `find "$HOME/.pico" -maxdepth 3 -name emulator -type f` returned empty almost instantly, right after the bundle install and AVD creation had succeeded. The install layout was never actually observed on a runner, so the assumed path (`$HOME/.pico/emulator/emulator`) was a guess. Local inspection of the installed CLI 0.7.0 bundle (this VM, `/usr/lib/node_modules/@picoxr/pico-cli/dist`) confirms the layout is `PICO_HOME/<version>/emulator` with PICO_HOME defaulting to `~/.pico` — but the binary may sit deeper (e.g. inside an `.app` bundle), be a symlink (which `-type f` misses), or be named `emulator-*`. The TCG hypothesis (`-accel off` boots the emulator) is **still untested** — the boot step never ran.

**Fix applied (same file, locate step only — timeouts, 90-min boot wait, diagnostics caps untouched):**

- Prints `HOME`, `PICO_HOME`, `ANDROID_HOME`/`ANDROID_SDK_ROOT`, then a bounded listing of the `$HOME/.pico` tree (first 80 lines) and the `$PICO_HOME` tree if it differs — so the next log shows where things actually landed.
- Prints what the CLI itself sees (`pico-cli emulator list`, `pico-cli emulator status`, both `|| true`).
- Emulator search: recursive `find` with **no maxdepth cap** over `$HOME/.pico`, `$PICO_HOME`, `$HOME/.picoxr`; accepts regular files **and symlinks**; prefers **executable** files; exact name `emulator` first, then `emulator-*` (excluding `*.json`/`*.log` state files). Only fails after printing all of that, naming every root searched.
- adb search: `command -v adb` first, then `$HOME/.pico`, `$PICO_HOME`, `$HOME/Library/Android/sdk`, `$ANDROID_HOME`, `$ANDROID_SDK_ROOT`, `/usr/local/share/android-sdk` (accepting symlinks too); fails only after printing the full search list.
- Step outputs unchanged (`emu` path in `GITHUB_OUTPUT`, adb dir on `GITHUB_PATH`), so the rest of the workflow is untouched.

**Validation:** YAML parses (15 steps, trigger still push-on-own-path + workflow_dispatch); the locate script passes `bash -n`; boot timeout 100 min, job timeout 120 min, Diagnostics cap 10 min all unchanged.

**Remaining step (parent agent, browser upload — no Olly input):** upload the fixed `step0-tcg-probe.yml` to `.github/workflows/` in OlsOls4/pico-war-room-spike; the push triggers run #2. The watch cron `pico-tcg-probe-watch` (every 15 min) is still active and will report run #2's outcome; note it was watching run #1 and should have reported its failure — if it did not, check its run history before trusting it for run #2.

## TCG probe run #2 — log evidence: the cause was the install path, not depth/symlink/name (26 Nov 2026, ~18:08 GMT, logs read 18:23–18:29 GMT)

Run #2 concluded **failure** in ~6 min — same stage, "Locate emulator binary and adb", failed in 2 s (18:08:43–18:08:45). Verified from the public jobs API (steps 1–9 all passed, step 10 failed) and then the **step logs read in full via browser** (26 Nov 18:23–18:29 GMT). The cause is now KNOWN, not guessed:

- **Install path:** "Installing emulator version 6.2.1 from global to /Users/runner/Library/PICO/sdk", "Target Path: /Users/runner/Library/PICO/sdk/6.2/emulator", "Successfully installed emulator to /Users/runner/Library/PICO/sdk/6.2/emulator" (2.75 GB download, checksum verified). The bundle is **never under $HOME/.pico**.
- **The .pico tree proves it:** printed in full (40 entries) — no file or directory named `emulator*` anywhere under `$HOME/.pico`.
- **PICO_HOME configured but not exported:** setup said "PICO_HOME configured at /Users/runner/Library/PICO/sdk", "PICO_HOME: ready", but the locate step printed `PICO_HOME=<unset>`. Doctor warned: "PICO_HOME is configured via /Users/runner/.pico/config.json, but is not exported in the current shell. next: export PICO_HOME='/Users/runner/Library/PICO/sdk'".
- **Why the search failed:** the locate step searched only `$HOME/.pico`, `$PICO_HOME` (unset) and `$HOME/.picoxr` — never `/Users/runner/Library/PICO/sdk`.
- **AVD confirmed:** `pico-cli emulator list` — "SpaceProgram_Smoke | PICO Emulator 6.2.1, managed: yes".
- **Not a blocker (do not chase):** `ANDROID_HOME=/Users/runner/Library/Android/sdk`; doctor reported "Android SDK: Platform 35 or Sources for Android 35 is missing". It did NOT block the install or AVD creation, so leave it alone unless a later step fails on it.

**Correction to the run #1 record:** the "likely cause" there (binary sits deeper than 3 levels / is a symlink / is named `emulator-*`) was **WRONG**. The binary was never under `.pico` at all, so the recursive, symlink-tolerant search fixed nothing — it searched the wrong roots. The fix is the roots and the export, not the search depth. The recursive/symlink-tolerant search is kept (harmless, and it still guards against a layout change), but it is no longer the fix.

**Fix applied (locate step only, both files — timeouts, 90-min boot wait, diagnostics caps untouched):**

- At the top of the locate step: `export PICO_HOME="$HOME/Library/PICO/sdk"` when it is unset, persisted for later steps — via `$GITHUB_ENV` on GitHub, via `##vso[task.setvariable variable=PICO_HOME]` on Azure — so the TCG start and Diagnostics steps see it too. (Install/create succeeded without it — the CLI reads config.json itself — so no earlier step needed the export.)
- `$HOME/Library/PICO/sdk` (and `$PICO_HOME` once set) added to the emulator search roots in both the exact-name and `emulator-*` passes; candidates under it printed; failure message names all four roots.
- Bounded tree of `$HOME/Library/PICO/sdk` (first 80 lines) printed alongside the `.pico` tree; the separate `PICO_HOME` tree print now skips when it would duplicate the Library tree.
- Step outputs unchanged (`emu` in `GITHUB_OUTPUT` / `##vso[task.setvariable variable=EMU]`, adb dir on `GITHUB_PATH` / `##vso[task.prependpath]`).

**Validation:** both YAML files parse (GitHub 15 steps, trigger still push-on-own-path + workflow_dispatch, job timeout 120, boot timeout 100; Azure 16 steps, job timeout 120); both changed locate scripts pass `bash -n` (extracted from the YAML and checked); all other timeouts byte-identical to before.

**Remaining step (parent agent, browser upload — no Olly input):** upload the fixed `step0-tcg-probe.yml` to `.github/workflows/` in OlsOls4/pico-war-room-spike; the push triggers run #3. Note: the watch cron `pico-tcg-probe-watch` reported run #2's failure and removed itself, so it must be re-created for run #3 (same 15-min cadence, same "silent until concluded" body). The Azure pipeline file is fixed in the same way but stays inert until the Azure org/project human step happens.

---

## W2 — War-Room app: triage collapse + 3 cause cards + reject path: DONE + verified from clean copy (26 Nov 2026, ~18:21–18:48 UTC)

**Verdict: W2 is built and green.** Project `spike-build/war-room/`
(`WarRoom`, package `com.pico.warroom`, Gradle 8.10.2 / AGP 8.8.0 /
compileSdk 35 / Kotlin 2.0.0 / Spatial BOM 6.2.8 — the w2-spike setup
reused verbatim; w2-spike itself untouched). Full write-up:
`war-room/README.md`.

- **What it does:** staged collapse reveal (`200 lines -> 3 causes`,
  kept 64, discarded duplicate 119 / stale 9 / unrelated 8 — never
  "0 log lines"), three cause cards with bundle titles/counts
  (C1 Payment gateway timeout 82.9% / 48 support / 2 contradict,
  C2 DB pool exhausted 10.9% / 4 / 5, C3 Bad deploy v2.14.3 6.2% /
  2 / 6 — NOT the refined-design doc's stale "Deploy 2.4.1"),
  first three pinned evidence lines per card, and a reject path:
  Reject re-ranks survivors with shares renormalised (dropping C3
  gives C1 88.4%, C2 11.6%), rejected card drops dimmed with Restore,
  Reset restores all, last cause cannot be rejected. The Kotlin
  scorer (`Scorer.kt`) is a faithful port of `w1/scorer.py` and
  reproduces its numbers exactly.
- **Tests: 17/17 pass, 0 failures** (ScorerTest 9, TriageStateTest 8).
  Includes both Python perturbations ported exactly (A flips the
  ranking, C2 top 91.3%; B holds C1 top 92.5%) and the ground-truth
  independence check. One test initially failed — the first port of
  perturbation A neutralised the timeout lines' message only; Python
  also flips their level to INFO (without that they never count as
  contradicting evidence). Fixed in the test; the scorer was never
  wrong.
- **APK: 11,341,890 bytes**, md5 `9b52f32db4f50c1a130a20c0b7a9c6c4`,
  sha256 `29500d9c542ea979a17b3b111fff46f2420353afe2422ef7453a9c22595cc214`.
  Contains tracking + sense classes in dex and the frozen bundle at
  `assets/incident-4815.json` (md5 `bd57f95c…`, identical to w1).
- **Clean copy: BUILD SUCCESSFUL in 1m 14s, 40/40 tasks, exit 0**,
  17/17 tests pass, APK md5 byte-identical — reproducible.
- **tracking + sense: PROVEN on Linux.** `tracking-6.2.8.aar` and
  `sense-6.2.8.aar` resolved from the Volcengine repo as plain AARs
  and linked into the APK. Closes the "not proven" item from the W2
  spike. (The collapse UI does not call them yet — first real use is
  W3/W4.)

### Environment recovery during the W2 build (recorded so it is not rediscovered)

1. **Runtime restart ~18:30 wiped `/root/.gradle`** (caches,
   `gradle.properties`, wrapper dist). The first W2 build died with it
   (no confirmed result; no APK, no test output — verified from the
   empty exec log). **Gradle home is now `step0/tools/gradle-home`
   in the workspace, via `GRADLE_USER_HOME`** — it survives restarts.
   Gradle 8.10.2 was re-fetched with curl and SHA-256-verified
   (`31c55713…`) before being placed in the wrapper dist dir. The
   "Gradle user home is /root/.gradle" line in the env-fixes section
   above is SUPERSEDED — do not go back to /root.
2. **Hatch CA rotated.** The Temurin cacerts held a stale
   `hatch-egress-ca` (SHA-256 `78:25:78:13…`, imported in the morning);
   the live proxy CA is `5D:C3:48:D6:…`, matching
   `/usr/local/share/ca-certificates/hatch-egress-ca.crt`. Java
   handshakes to `dl.google.com` (MITM'd) failed with `PKIX path
   validation failed: signature check failed`, so Gradle could not
   resolve the AGP plugin — while `repo.maven.apache.org` (not
   MITM'd) worked, which disguised the failure as a repo problem.
   Fix: delete + re-import the alias from the system CA file, then
   `./gradlew --stop` (old daemon held the stale trust store).
   Verified with a Java `HttpsURLConnection` probe (both
   `dl.google.com` and `services.gradle.org` HTTP 200). Probe source
   kept at `step0/tools/tmp/HttpsProbe.java`. If Google artifacts ever
   fail to resolve again, check the live CA fingerprint first
   (`openssl s_client -proxy 198.19.0.1:3128 -connect dl.google.com:443
   -showcerts`).

### What is still unproven (unchanged from the README)

- No device/emulator run yet — the APK has never run anywhere (TCG
  probe run #2 pending separately). The staged reveal and card layout
  have not been seen on a screen.
- The fix panel is W3; the time axis is W4.

## W3 — War-Room app: grab + room re-arrange: DONE + verified from clean copy (26 Nov 2026, ~18:49–18:55 UTC)

Built in `war-room/` on top of the verified W2 app (no `w2-spike`
changes). The grab is the demo's climax and the lesson of D2's
cold-test failure (BUILD-CONSTRAINTS.md #6): a visible, deliberate
action, never auto-fired.

What was built:

- `RoomState.kt` — wraps the untouched W2 `TriageState`. Only an
  explicit `grab()` call (the UI's GRAB button) creates a grab; no
  auto-grab on load, collapse, or reject. Arrangement is a pure
  derivation of (rejected set, grabbed cause): grabbed cause CENTRE
  first, other survivors RECEDED in rank order, rejected causes
  REJECTED_DIMMED last. Grabbed cause cannot be rejected; rejected
  causes cannot be grabbed; unknown ids and re-grabs are no-ops;
  release returns to the triage layout; reset clears grab + rejects.
- Fix-panel rule (honest, no invented data): the bundle carries ONE
  prepared fix, for the incident's leading cause (original #1, C1:
  roll back gateway config to v2.14.2, fail over to pay-gw-2,
  "error rate 61% → 9% in 90s"). The panel shows only when the
  grabbed cause is that cause; a decoy grab re-arranges the room
  but shows no fix panel. Grab is a selection, not a re-score
  (shares unchanged).
- `MainActivity` — "Grab — apply the fix" button on every surviving
  card (the click fallback for the spatial grab, refined design
  §"What still needs proving" #3); grabbed card moves to the top,
  grows (22sp title, green tint, "GRABBED — FIX SELECTED" header)
  with the fix panel inside it; receded cards shrink, dim, indent;
  status line narrates the grab. Rejected cards have no grab button.
- `RoomStateTest.kt` — 14 tests (grab selects the fix; decoy grab
  re-arranges but has no fix panel; determinism across re-grabs and
  fresh states; rejected/unknown/idempotent grabs; cannot reject
  grabbed cause; grab survives another cause's reject; release;
  reset; reject-C1-then-grab-C2 has no fix panel).

Verification (clean copy, verified from the files):

- Main build: `./gradlew testDebugUnitTest assembleDebug` →
  **BUILD SUCCESSFUL in 38s**. **31/31 tests pass, 0 failures**
  (RoomStateTest 14/14 new, ScorerTest 9/9, TriageStateTest 8/8 —
  W2 behaviour preserved). APK 11,384,977 bytes, md5
  `2228e6e834cb244f43fe60406c5c3591`.
- Clean copy at `/tmp/war-room-w3-clean` (no `build/`, no `.gradle`):
  **BUILD SUCCESSFUL in 57s, 40/40 tasks, exit 0**, 31/31 tests
  pass, APK 11,341,890 bytes, md5
  `ed1a9db2e44d40e6386eb27bbfc480f0`. APK md5 differs from the
  in-place build only because AGP orders the `classes3.dex` /
  `classes4.dex` zip entries differently between incremental and
  full builds — every entry inside both APKs is byte-identical
  (verified per-entry md5); `RoomState` is present in `classes3.dex`
  in both. Content-reproducible.

Still unproven: no device/emulator run (TCG probe run #2 pending
separately); the grab re-arrange and fix panel have not been seen on
a screen; `tracking`/`sense` still uncalled by any code. Next: W4
(time axis / floor-timeline scrub).

## W4 — the walkable time axis (DONE, verified from a clean copy, 26 Nov 2026 ~19:02–19:04 UTC)

`spike-build/war-room/` is now feature-complete for the 60s demo arc
(W2 collapse + W3 grab + W4 time axis). New: `TimeAxis.kt`
(+ `Wavefront`), `TimeAxisTest.kt` (24 tests); `Scorer` gained
public `supportLines` / `contradictLines` helpers that `scoreBundle`
now uses internally (one source of truth for what counts as evidence;
scorer numbers unchanged, ScorerTest still 9/9); `Model` gained
`ServiceState` + `ServiceSnapshot` and `IncidentBundle.serviceStates`
parsed from the bundle.

- The axis runs from the first log line (03:12:00) to the last
  (03:21:30). Scrubbing is a genuine state change: services re-colour
  from the `service_states` snapshots (step function; OK before the
  first snapshot), each card's support / contradict / pinned counts
  filter to lines that have happened by the scrub time (scorer
  patterns), and the narration strip reads the wavefront.
- Honest data, not the prototype's clean sequence: **pay-gw and
  checkout flip in the same minute** (03:14:00 — pay-gw DOWN,
  checkout DEGRADED), so at 03:14:30 the wavefront has crossed 2 of
  3; checkout worsens to DOWN at 03:15; inventory degrades at 03:16.
  Causal chain: pay-gw → checkout → inventory (tie broken by first
  ERROR: pay-gw 03:14:07 before checkout 03:14:11). db/auth/shipping
  never flip — only `service_states` flips a service (auth has two
  ERROR lines at 03:13 and stays OK; inventory flips at 03:16 with
  zero ERROR lines).
- Live evidence, exact: at 03:12 no cause has any; 03:13:58 only C3
  (deploy line L055); 03:14:07 C1 1 / C3 2 (L058 is shared — a
  timeout AND the "first ERROR after deploy", shown on both cards);
  03:14:30 C1 24 / C2 1 / C3 2; end of axis 48 / 4 / 2 (= full
  totals). C1 has 49 pinned ids (41 timeouts + 7 checkout 504s +
  shared L055); its support total is 48 because L055 matches no C1
  support pattern. Recovery is data: first RECOVERING snapshot
  03:20:00; at 03:21:30 all services OK, narration "all recovered".
  The fix time (03:19:30 in the W1 notes) is NOT in the bundle and
  is never shown.
- Scrubbing never changes the ranking, grab or rejected set; grab /
  reject survive scrubbing; `reset()` returns the cursor to the end
  of the axis. The timeline (narration strip + SeekBar + service
  chips) sits above the cards so it stays in view at 800px
  (BUILD-CONSTRAINTS.md #4); the scrubber starts at the end, so the
  initial screen is exactly the W2/W3 view.
- Two first-run test failures were wrong expectations in the tests,
  not code bugs (wavefront crossing two services at once; C1 pinned
  total 49 not 48); both corrected to the bundle's values, and the
  narration now names the crossed services.

Verification (clean copy, verified from the files):

- Main build: `./gradlew testDebugUnitTest assembleDebug` →
  **BUILD SUCCESSFUL in 14s**. **55/55 tests pass, 0 failures**
  (TimeAxisTest 24/24 new, RoomStateTest 14/14, ScorerTest 9/9,
  TriageStateTest 8/8 — W2/W3 behaviour preserved, ranking still
  82.9 / 10.9 / 6.2). APK 11,399,639 bytes, md5
  `f1ac339fb812d42feffa3249d2c702d0`.
- Clean copy at `/tmp/war-room-w4-clean` (no `build/`, no `.gradle`):
  **BUILD SUCCESSFUL in 53s, 40/40 tasks, exit 0**, 55/55 tests
  pass, APK 11,358,274 bytes, md5
  `5e3d4fc2232aca6c52d637cb48f20aa7`, sha256
  `cee74aa3a1d9c261f6e4ea18d2c89f6acda6e35e7627343995678ec75d00db44`.
  APK md5 differs from the in-place build only in zip packaging —
  **all 155 zip entries are byte-identical** (verified per-entry
  md5); `TimeAxis` is present in `classes3.dex` in both.
  Content-reproducible.

Still unproven: no device/emulator run (TCG probe run #2 pending
separately); the timeline, grab re-arrange and fix panel have not
been seen on a screen; `tracking`/`sense` still uncalled by any code
(W4's time axis is pure state + UI and did not need them — their
first real use is the spatial room placement, a later step). Next:
the silent 60s cold test on the emulator recording, then the full
build. No demo video work, recording, or Devpost content started
(W4 scope only, per the task).

---

## Windows runner probe (step0-windows-probe.yml) — run #1 FAILED 27 Nov 2026, v2 prepared, NOT yet re-run

**Why:** the macOS routes are dead (HVF denied on standard runners; TCG
never booted in 90 min), and the OVHcloud Windows VM route is blocked on
access (no admin password anywhere; VNC host refuses connections from the
cloud browser). The remaining free route is a standard GitHub-hosted
Windows runner (windows-latest, 4 vCPU / 16 GB, free for public repos),
which the Android emulator community runs emulators on.

**Workflow file:** `spike-build/step0-windows-probe.yml` (v2: 425 lines, 16 steps).
Trigger `workflow_dispatch` only; `runs-on: windows-latest`; job timeout
120 min. v1 validated 27 Nov 2026 by Muse from the file: YAML parses
(PyYAML; the bare `on:` key reads as boolean True under YAML 1.1 — the
standard GitHub quirk, file is correct as written), all 5 bash blocks pass
`bash -n`, every key string present. v2 re-validated 27 Nov 2026 the same
way (YAML parses, 16 steps, all 5 bash blocks pass `bash -n`; PowerShell
blocks checked for balanced braces/parens — the one apparent odd
double-quote count is the literal `\"` in `"$SDK\cmdline-tools\latest\"`,
which is a valid PowerShell string, not an escape). NOT pushed — the parent
uploads it via the browser (connector push 403s) and triggers it via
workflow_dispatch.

**PICO CLI Windows install source (verified 27 Nov 2026):**
developer.picoxr.com "Install and initialize PICO CLI" — npm only, no
installer exe, no zip: `npm install -g @picoxr/pico-cli` (Node 20+), then
`pico-cli setup`. CLI 0.7.0 verified by a local npm install in the VM
(pico-cli/0.7.0 linux-x64 node-v24.22.1). Emulator subcommands verified
from `pico-cli emulator --help`: create, delete, delete-image, doctor,
dump-logs, install, log, setup, start, status, stop. `emulator install` /
`create` take `-y` and `--version`; `emulator start` takes `--avd`, `-y`,
`--version`, `--watch` and has NO headless/no-window flag and NO flag
passthrough (same as macOS). `pico-cli emulator doctor` includes a
Windows virtualization check on Windows (on Linux it reports "[skip]
Windows virtualization: not applicable") — the workflow runs it as a
first WHPX signal. Launcher activity verified from the manifest:
`com.pico.warroom/.MainActivity`.

**Exact steps (16, v2):**
1. Check out (actions/checkout@v4).
2. Set up Node 20 (actions/setup-node@v4).
3. Set up JDK 21 Temurin (actions/setup-java@v4).
4. Install PICO CLI: `npm install -g @picoxr/pico-cli`, `pico-cli --version`
   (PowerShell, default shell).
5. `pico-cli setup --region row --yes --agent-tool cursor`, timeout 10 min,
   continue-on-error (Cursor is not installed on the runner; setup is about
   agent plugins, not the emulator — the critical path does not depend on it).
6. **NEW in v2 — Install Android SDK Platform 35 (and sources)**
   (PowerShell, timeout 30 min): resolves the preinstalled SDK
   (`$env:ANDROID_HOME`, else `$env:ANDROID_SDK_ROOT`, else
   `C:\Android\android-sdk`; persists ANDROID_HOME via `$GITHUB_ENV` if it
   was unset); finds `sdkmanager.bat` at
   `$ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat` (fallback: any
   versioned `cmdline-tools\<version>\bin\sdkmanager.bat`); if cmdline-tools
   is absent entirely, installs it from Google's official zip
   (`commandlinetools-win-13114758_latest.zip`, build 13114758 — the same
   build verified for the Linux SDK in this project). Accepts licences
   non-interactively (50 piped y's), then installs
   `"platforms;android-35" "sources;android-35"` via sdkmanager. **Fails
   the job if either package is not on disk afterwards** (checks
   `platforms\android-35\android.jar` and `sources\android-35`), then
   prints the installed android-35 packages.
7. `pico-cli doctor` — **v2: FAILS the job if doctor fails** (was
   continue-on-error in v1).
8. `pico-cli emulator doctor` + `pico-cli emulator setup` — **v2: FAILS the
   job if either fails** (was continue-on-error in v1). Setup rides in the
   same step because it is part of establishing the emulator's SDK state.
9. `pico-cli emulator install -y`, timeout 60 min.
10. `pico-cli emulator create --avd SpaceProgram_Smoke -y`, timeout 30 min.
11. Locate emulator binary and adb — FAIL FAST if missing (Git Bash).
    Searches `$HOME/.pico`, `$HOME/Library/PICO/sdk`, `$HOME/AppData/Local/PICO/sdk`,
    `$HOME/AppData/Roaming/PICO/sdk`, `$PICO_HOME` for `emulator.exe` then
    `emulator-*.exe` / `qemu-system-*.exe`; exports PICO_HOME from the first
    candidate root that holds a bundle and persists it via `$GITHUB_ENV`
    (same trap as macOS: PICO_HOME was configured but not exported). Finds
    adb via PATH, `$ANDROID_HOME`, `$ANDROID_SDK_ROOT`,
    `/c/Android/android-sdk`, `$HOME/AppData/Local/Android/Sdk`, `$HOME/.pico`,
    `$PICO_HOME`. Ends with `"$EMU" -accel-check` — the key WHPX diagnostic,
    recorded before any boot attempt.
12. Start emulator with WHPX and wait for boot (Git Bash, timeout 45 min):
    `"$EMU" -avd SpaceProgram_Smoke -no-snapshot -no-window -no-audio
    -accel on -gpu swiftshader_indirect -memory 4096 -logfile <absolute
    Windows-form path>` in the background, stdout/stderr redirected to a
    SEPARATE absolute-path file (`emu-win-stdout.log`); polls `adb shell
    getprop sys.boot_completed` every 10 s for up to 30 min; status probes
    every 10 min. **v2 log fix:** the emulator's own `-logfile`
    (`emu-win.log`, absolute path via `cygpath -w` — the emulator is a
    native binary and must not receive a `/d/...` MSYS path) plus the
    process redirect; a `tail_both` helper tails both files at every
    checkpoint and on failure, printing an explicit "EMPTY or MISSING"
    line for either file instead of a silent blank tail. `-accel on`
    FAILS FAST if WHPX is unavailable instead of silently falling back to
    TCG. `-gpu swiftshader_indirect`: the runner has no GPU (PICO's FAQ
    wants 8 GB GPU memory); software rendering is slow but sufficient for
    a boot + screenshot probe.
13. Download War-Room APK (Git Bash, timeout 10 min): the verified W4 APK
    from https://muse.ai/files/1454266777763756/1167376662419153/bjhksxk50xuytzb6q90sbm1s/app-debug.apk
    — verifies size 11,399,639 bytes AND md5
    `f1ac339fb812d42feffa3249d2c702d0` after download. **NOTE: this link
    expires 28 Nov 2026 23:35 UTC — the probe MUST run before then, or the
    APK must be re-hosted and the URL updated.**
14. Install and launch War-Room (Git Bash, timeout 30 min): `adb install -r`,
    `adb shell am start -n com.pico.warroom/.MainActivity`, sleep 60 s,
    `pidof com.pico.warroom`, `adb exec-out screencap -p > war-room.png`.
15. Diagnostics (`if: always()`, timeout 10 min, Git Bash): emulator status,
    `adb devices`, `adb logcat -d -t 300`, tail -60 of BOTH log files with
    explicit empty-file notices, plus a bounded search for any other
    emulator/avd `*.log` under `$HOME/.android` / `$HOME/.pico` (first 3
    files, tail -20 each) — every command timeout-wrapped at 60 s (the
    macOS run #3 hung 5h35m on a bare `adb devices`; never repeat that).
16. Upload evidence (`if: always()`): `war-room.png` + `emu-win.log` +
    `emu-win-stdout.log` (v2 adds the stdout file) as artifact
    `step0-windows-evidence`.

**Success criterion:** `adb shell getprop sys.boot_completed` = 1 within
30 min (Stage B), then Stage C confirms the War-Room app opens
(`pidof` + screenshot). If it boots, the emulator path works for
install/launch/Smart View recording. If it fails, read the step logs via
the browser before any run #2 — do not guess-fix again.

**Open risks (recorded honestly, 27 Nov 2026):**
1. **WHPX on standard windows-latest is CONTESTED.** GitHub's Feb 2023
   changelog announced hardware-accelerated Android virtualization on
   LARGER runners only; WarpBuild's nested-virt matrix (2026-08-13) says
   Cloud Windows = No; a Jul 2026 QEMU issue states windows-latest "do[es]
   not support nested virtualization / Hyper-V"; android-emulator-runner
   documents Linux + macOS only. BUT a first-hand Nov 2026 report (agemu
   project) says the stock Android emulator "starts under nested WHPX" on
   hosted windows-latest (2026-11) and reaches boot completion in ~4 min —
   then guest system services fail binder calls (DeadObjectException), so
   on-device automation fails. Boot may succeed while the guest is too
   unstable to use; the workflow captures the failure signature
   (accel-check, emulator log, logcat) so "booted but broken" is legible.
2. **PICO system-image architecture on Windows is UNVERIFIED.** The macOS
   bundle is aarch64 (qemu-system-aarch64). WHPX accelerates x86_64 guests
   only; if the Windows bundle ships an arm64 image, WHPX cannot
   accelerate it and the emulator needs TCG arm64-on-x86_64 (not a viable
   demo path). The `-accel-check` output and emulator log reveal the image
   architecture and accelerator in use.
3. **Cursor-only setup is unproven on Windows** (Cursor not installed on
   the runner; macOS run #2 failed configuring missing agent CLIs) —
   mitigated with continue-on-error; it does not gate the emulator path.
4. **Git Bash resolution of `pico-cli`:** npm's Windows shim is
   `pico-cli.cmd` plus an extensionless shell script; Git Bash should
   resolve it, but if it does not, the locate step fails fast with a clear
   error (fail-fast step, not a silent hang).
5. **APK link expiry:** 28 Nov 2026 23:35 UTC (see step 12).
6. **No GPU on the runner:** `-gpu swiftshader_indirect` is software
   rendering; boot is the criterion, not frame rate. Smart View recording
   quality on a software-rendered emulator is unproven until Stage C runs.

**Run #1 (45916355182) — CONCLUDED 27 Nov 2026 ~00:59 UTC, FAILURE at
step 12 (timeout, NOT fail-fast).** The boot step ran the full 30-minute
wait: the emulator process stayed alive, but no device ever appeared in
`adb devices` and `sys.boot_completed` never reached 1. WHPX was reported
installed and usable — doctor: "Windows virtualization prerequisites are
ready"; emulator-check: "WHPX(10.0.26100) is installed and usable". No
hypervisor error and no architecture error anywhere in the run. The
emulator log file was EMPTY — `tail` printed nothing at every checkpoint
and in Diagnostics, so there is no underlying emulator error message at
all. The ONE concrete error in the whole run: doctor steps 7-8 exited 1
with "Android SDK: Android SDK is installed, but Platform 35 or Sources
for Android 35 is missing." — and the workflow continued past them anyway,
burning the 30-minute wait on a broken SDK state. That is the only
actionable lead, and v2 acts on exactly it.

Note on the Platform 35 lead: the current Windows 2025 image readme
(win25/20261030.317, published 2026-11-02) lists `android-35 (rev 2)`
among its preinstalled Android SDK Platforms — so the doctor's "Platform
35 or Sources" check is evidently about the **Sources** package (never
preinstalled on the image), or about a different SDK location than the
image's `C:\Android\android-sdk`. v2 installs BOTH packages explicitly
into the SDK the workflow uses and verifies them on disk, so either
reading is covered; if the doctor still fails, it fails fast with the
mismatch visible in the log instead of burning the boot wait.

**v2 changes (27 Nov 2026, NOT yet re-run):**
1. New step 6 installs `platforms;android-35` + `sources;android-35`
   via the preinstalled SDK's sdkmanager (path verified from the
   runner-images Windows docs: `$ANDROID_HOME\cmdline-tools\latest\bin\
   sdkmanager.bat`, `ANDROID_HOME` = `C:\Android\android-sdk`; versioned
   fallback + cmdline-tools zip install if absent). Licences accepted
   non-interactively; the step FAILS the job if either package is not on
   disk afterwards.
2. Doctor steps (7-8) no longer continue-on-error: if `pico-cli doctor`,
   `pico-cli emulator doctor`, or `pico-cli emulator setup` fails after
   the platform install, the job fails in minutes instead of burning the
   30-min boot wait.
3. Emulator log capture fixed: `-logfile` with an absolute Windows-form
   path (`cygpath -w`) plus a separate stdout/stderr redirect file
   (`emu-win-stdout.log`); both tailed at every checkpoint and in
   Diagnostics with explicit "EMPTY or MISSING" notices, and both
   uploaded as artifacts. Diagnostics also lists any other emulator/avd
   `*.log` under `$HOME/.android` / `$HOME/.pico`.
4. Everything else identical: WHPX via `-accel on`, 30-min boot wait,
   APK stage, artifact upload, 120-min job timeout. Step count 15 → 16.

**What v2 will prove:** whether the missing Platform 35 / Sources was
the actual boot blocker (v2 boots → yes, and the probe proceeds to the
APK stage), or whether the emulator genuinely never surfaces a device
under WHPX on windows-latest despite a satisfied SDK (v2 fails at the
doctor in minutes with a legible cause, or times out again at the boot
step — but this time with a real `-logfile` to read instead of an empty
file). Either outcome is decisive for the Windows route.
