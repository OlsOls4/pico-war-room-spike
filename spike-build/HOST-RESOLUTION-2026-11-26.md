# Host Resolution — Pico Space Program Step 0 (26 Nov 2026)

## Authorisations (recorded)

Olly, 26 Nov 2026, in the Pico chat: **"You do everything without my input."**
Recorded in `~/MEMORY.md` the same day as standing authorisation for the Pico
build. It covers:

- (a) Proceeding with the official PICO sample content despite the runtime
  execution-risk hold on the local clone of `PICO-Spatial-SDK-Samples`.
- (b) Choosing and attempting a host route autonomously — zero spend, no new
  accounts, no sign-ins as Olly.

## State before this task

- War-Room is the FINAL pick (cold re-test 4/4). W1 (incident bundle +
  deterministic scorer) DONE, 11/11 tests, md5 `bd57f95c…`, portable.
- Step 0 BLOCKED: Primer refuses Linux outright; this VM has no KVM.
  PICO CLI 0.7.0 installs fine; `pico-cli setup --region row` worked with
  no sign-in demanded.

## Route chosen: GitHub Actions on a standard macOS runner

Why: the only zero-cost macOS/Windows host available without a new account
or Olly's machine. Verified from primary sources, 26 Nov 2026:

- docs.github.com, "Choosing the runner for a job" (crawled 26 Nov 09:28
  UTC): *"Use of the standard GitHub-hosted runners is free and unlimited
  on public repositories."* Standard macOS labels: `macos-15` / `macos-26`
  arm64, 3 M1 CPUs, 7 GB RAM, 14 GB SSD; `macos-15-intel` / `macos-26-intel`
  x64, 4 CPUs, 14 GB RAM. Larger-runner labels are billed even on public
  repos — the workflow uses only `macos-15`.
- PICO side: PDC requirements list macOS Intel + Apple Silicon; the
  WelcomeSpace sample is `arm64-v8a`-only (NDK abiFilters), compileSdk 35,
  AGP 8.8.0, Kotlin 2.0.0, Gradle 8.10.2, Spatial BOM 6.2.8, all
  dependencies public (google(), mavenCentral(), ByteDance Volcengine repo)
  — no credentials needed. Package
  `com.pico.spatial.sample.welcomespace`, launcher
  `.platform.LaunchActivity`.
- `pico-cli --help` (installed 0.7.0, this VM): `emulator install [version]`,
  `emulator create --avd <name>`, `emulator start [avd]` (waits for adb
  readiness), `project create --template planar|stage` all confirmed.
- Open question, not resolved by research: which architecture the PICO
  emulator bundle is for the host (the CLI's dependency surface includes
  darwin-arm64 pieces, but that is not proof about the emulator bundle
  itself). The workflow run is the test for it. Apple Silicon (`macos-15`)
  is the first attempt because the sample is arm64-only.

## What was attempted, step by step

1. Confirmed GitHub identity via the connected connector: `OlsOls4`
   (account_id `8c92bca0…`), `gh` CLI not logged in — MCP connector is the
   only authenticated route.
2. `create_repository` (`pico-war-room-spike`, public, autoInit) via the
   connector → **403 "Resource not accessible by integration"**.
   The GitHub App token cannot create repositories (GitHub Apps cannot
   POST /user/repos; that needs a user OAuth token).
3. `fork_repository` on `Pico-Developer/PICO-Spatial-SDK-Samples` →
   **same 403**. Same cause.
4. Listed Olly's repos (24 public). No scratch/pico repo exists;
   `is-it-working` is a real Next.js app, not a scratch repo — repurposing
   a real project repo was rejected as a bigger deviation than reporting
   the blocker.
5. Verified the Actions API is readable unauthenticated for public repos
   (200 on `OlsOls4/traptest/actions/runs`), so run monitoring will work
   once the repo exists.
6. Prepared the full repo contents locally, ready to push (see below).
   Validated: workflow YAML parses (18 steps in `step0`, plus a `w1-tests`
   job); W1 tests in the staging copy pass 11/11 (`Ran 11 tests… OK`,
   md5 matches).

## Prepared (not yet pushed) — `spike-build/github-actions/`

- `README.md` — repo readme (purpose, $0 cost, status, the repo-creation
  blocker).
- `.github/workflows/step0-spike.yml` — staged probe: (A) CLI install +
  setup + doctor; (B) emulator install / create / start + adb boot check;
  (C) WelcomeSpace clone → `./gradlew assembleDebug` → install → launch
  → `pidof` + screencap artifact. Always-on diagnostics step. Triggers on
  push to the workflow file and on `workflow_dispatch`. Job timeout 360 min.
- `w1/` — copy of the verified W1 bundle + scorer + tests.

## Outcome: NO WORKFLOW RUN YET

The workflow was **not** run. There is no repo and no run log to read.
The single blocker is repo creation, which needs a browser step.

## Remaining blocker — exact step (for the parent agent)

Create the empty public repo **`pico-war-room-spike`** under **`OlsOls4`**
via the browser: github.com/new → owner OlsOls4, name `pico-war-room-spike`,
Public, no README/gitignore/license (content is prepared locally). That is a
browser task, not a user-input step — Olly's GitHub session in the browser
is enough, and Olly has already authorised doing everything without his
input. Once the repo exists, push the contents of
`spike-build/github-actions/` to `main` (bulk `push_files`; the workflow
file push triggers the run) and monitor via the public Actions API — no
further input needed.

Alternative if the browser route is unavailable: the App token can write
to repos it is installed on, so the workflow could run from a branch of an
existing repo — not recommended (pollutes a real project; the clean repo is
a 30-second browser step).

## Next for W2–W4 (once a run passes)

- If Stage B passes (emulator boots): Step 0 is unblocked; W2 (triage
  collapse) can start on the runner, using the same macOS job shape.
- If the emulator install fails on arm64 with an architecture error:
  retry the same workflow on `macos-15-intel`.
- If the emulator cannot run on either standard runner (e.g. needs a GPU
  or a GUI session GitHub runners cannot provide): report that with the
  logs, and the cheapest real alternative is a pay-as-you-go macOS cloud
  host (to be priced then — no spend authorised now).
- If any step demands a Doubao sign-in: stop and report it as the one
  remaining human step.
