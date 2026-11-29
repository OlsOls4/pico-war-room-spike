# War-Room — W4: walkable time axis (W2 collapse + W3 grab kept)

War-Room is the **FINAL pick** for the Pico Space Program (confirmed
26 Nov 2026). W1 (frozen bundle + deterministic scorer) lives in
`../w1/`; this directory is the app. W2 (triage collapse) is done and
verified; W3 (grab + room re-arrange) is done and verified; W4 (the
time axis) is done and verified — the app is now feature-complete for
the 60s demo arc. No "fix verified" panel beyond the axis itself:
scrubbing to the end of the axis shows the recovery (all services ok,
narration "all recovered"), which is the before/after check, driven by
the bundle's own `service_states`.

## What it is

- `WarRoom`, Gradle 8.10.2, AGP 8.8.0, compileSdk 35, Kotlin 2.0.0,
  Spatial BOM 6.2.8 — the `../w2-spike/` setup reused verbatim
  (the spike proved this configuration builds on Linux; this project
  is the real app built on it, package `com.pico.warroom`).
- **SDK libraries only — no `com.pico.spatial.tools` plugin, no
  `:editor-asset` module, no `.spatialproject`, no editor assets.**
  That is what makes a Linux build possible at all (see
  `../STEP0-DIAGNOSIS-2026-11-26.md`: WelcomeSpace cannot build on
  Linux because its `:editor-asset` module applies the tools plugin,
  which demands a macOS/Windows Spatial Editor).
- Deps: BOM 6.2.8 + `core`, `foundation`, `ui:foundation`,
  `ui:platform`, `ui:design` (as in the spike) **plus `tracking` and
  `sense`** — they were NOT in the spike subset and are proven here
  the same way (plain AAR resolution on Linux). No code calls them
  yet; their first real use is the spatial room placement (a later
  step, not W4 — W4's time axis is pure state + UI).
- Zero cloud calls by default, keyless, deterministic-first. The app
  ships the frozen bundle `app/src/main/assets/incident-4815.json`
  (seed 4815, exactly 200 log lines) and scores it locally.

## The collapse (W1 contract — bundle titles/counts, not the design doc's)

`WAR-ROOM-REFINED-DESIGN.md` §1 shows Card 1 as "Deploy 2.4.1 broke
payment auth" — that is the cold-tested *web prototype's* incident.
The frozen bundle follows the task spec instead, and W2 uses the
bundle's titles/counts:

| Rank | Cause | Share | Support | Contradicts |
|---|---|---|---|---|
| 1 | Payment gateway timeout (C1) | 82.9% | 48 | 2 |
| 2 | Database connection pool exhausted (C2) | 10.9% | 4 | 5 |
| 3 | Bad deploy v2.14.3 (C3) | 6.2% | 2 | 6 |

Collapse accounting (binding constraint, BUILD-CONSTRAINTS.md #2):
`200 lines -> 3 causes`, kept 64, discarded duplicate 119 / stale 9 /
unrelated 8 — **never a bare "0 log lines" state**. The Kotlin scorer
(`Scorer.kt`, a faithful port of `../w1/scorer.py`) reproduces the
Python numbers exactly; `ScorerTest` asserts them.

## The reject path

Tapping **Reject** on a card removes that cause and re-ranks the
survivors with shares renormalised — the re-rank is computed by the
same deterministic scorer, not hard-coded. Per the W1 contract,
dropping C3 gives C1 88.4%, C2 11.6% (asserted in tests). The rejected
card drops to the bottom, dimmed, with a **Restore** button; **Reset**
restores all causes. The last surviving cause cannot be rejected.
The collapse accounting describes the original collapse and is not
rewritten by a rejection; the header label counts surviving causes
(e.g. "200 lines -> 2 causes").

## The screen

On launch the collapse is staged, not frozen (BUILD-CONSTRAINTS.md:
every beat keeps something moving): the counter lands on
"200 lines -> 3 causes", the accounting line appears, then the three
cards land one by one. Each card shows rank, title, share % with a
share bar, support / contradict / pinned counts, and the first three
pinned evidence lines (real bundle lines, with ids and timestamps).
Evidence type is 16sp — the 13–14px size in the web prototype was
borderline at YouTube compression.

## The grab + room re-arrange (W3)

`RoomState` wraps the untouched W2 `TriageState` and adds the
operator's grab — the demo's climax (refined design §1, 30–40s).
The grab is a **visible, deliberate action, never auto-fired**
(BUILD-CONSTRAINTS.md #6, D2's lesson): only the card's **"Grab —
apply the fix"** button calls `RoomState.grab()`. There is no
auto-grab on load, on collapse, or on reject. On grab the room
re-arranges around the chosen cause: its card moves to the top,
grows (22sp title, green-tinted background, "GRABBED — FIX
SELECTED" header), the other surviving cards recede (smaller,
dimmed, indented), and the fix panel appears inside the grabbed
card — the bundle's fix verbatim (title, 4 steps, expected effect
"error rate 61% → 9% in 90s"). The status line narrates the grab.
The grabbed card shows **Release** instead of Reject; **Reset**
restores all causes and releases any grab.

Rules (all asserted in `RoomStateTest`, 14 tests):

- Grab any surviving cause; grabbing a different cause re-arranges
  around the new choice. The arrangement is a pure derivation of
  (rejected set, grabbed cause) — same inputs, same arrangement.
- **Rejected causes cannot be grabbed**; unknown ids are a no-op;
  re-grabbing the same cause changes nothing.
- **The grabbed cause cannot be rejected** — release first.
- The bundle carries ONE prepared fix, for the incident's leading
  cause (the original #1 ranking, C1). The fix panel shows only
  when the grabbed cause is that cause. Grabbing a decoy still
  re-arranges the room, but no fix is invented for it (fixPanel
  null; the card says so). Rejecting C1 then grabbing C2 likewise
  shows no fix panel.
- The grab is a selection, not a re-score: shares are unchanged by
  it (C1 stays 82.9% after being grabbed).

New files: `RoomState.kt` (+ `ArrangedCause` / `RoomPosition`),
`RoomStateTest.kt`. `MainActivity` now holds a `RoomState` and
renders cards in arrangement order; `TriageState` is untouched.

## The time axis (W4)

`TimeAxis` turns the bundle's `service_states` (one snapshot per
minute per service, 03:14–03:21) and log-line timestamps into a replay
cursor — the floor timeline the operator scrubs (refined design §2,
the propagation wavefront). The axis runs from the first log line
(03:12:00) to the last (03:21:30, "checkout recovering — 03:21").
Scrubbing is a **genuine state change**, not a cosmetic slider:

- **Services re-colour.** A service's state at the scrub time is the
  latest snapshot at or before it (OK before the first snapshot — the
  pre-incident baseline). Green ahead of the wavefront, amber as the
  fault reaches a service, red behind it, teal as the fix takes
  effect (recovering 03:20, ok 03:21).
- **The wavefront is the causal chain.** Services ordered by the
  moment they first went non-OK, tie-broken by first ERROR line.
  Honest data, not the prototype's clean sequence: **pay-gw and
  checkout flip in the same minute** (03:14:00 — pay-gw DOWN,
  checkout DEGRADED), so at 03:14:30 the wavefront has already
  crossed 2 of 3; checkout worsens to DOWN at 03:15; inventory
  degrades at 03:16. The chain is pay-gw → checkout → inventory.
  db, auth and shipping never flip — an ERROR line alone does not
  flip a service (auth has two ERROR lines at 03:13 and stays OK;
  inventory flips at 03:16 with zero ERROR lines). Only
  `service_states` flips a service.
- **Evidence goes live as it happens.** Each card's support /
  contradict / pinned counts are filtered to lines with timestamps
  at or before the scrub time, through the scorer's own pattern
  lists — the live counts and the ranking can never disagree about
  what counts. At 03:12 no cause has any evidence; at 03:13:58 only
  C3 does (the deploy line L055); at 03:14:07 C1's first timeout
  lands (and C3's count rises to 2 — L058 is shared: it is both a
  timeout and the "first ERROR after deploy", so it shows on both
  cards, per the design's shared-line rule). At the end of the axis
  live counts equal the full totals (48 / 4 / 2).
- **Scrubbing never changes the triage.** The ranking, shares,
  grab and rejected set are untouched by the cursor — the scorer
  scores the whole bundle; the axis only filters what is *shown*.
  Grab/reject state survives scrubbing (a C1 grab persists at
  03:12, before its evidence exists; a C3 reject persists too).
  `reset()` returns the cursor to the end of the axis.
- **Recovery is data, not a caption.** First RECOVERING snapshot is
  03:20:00 (pay-gw + checkout); at 03:21:30 every service is OK and
  the narration reads "all services ok · fault crossed pay-gw,
  checkout, inventory · all recovered". The fix time itself
  (03:19:30 in the W1 notes) is NOT in the bundle and is never
  shown — recovery is read off the snapshots.

The UI: a timeline section **above the cards** (so it stays in view
at 800px, BUILD-CONSTRAINTS.md #4) — a narration strip ("03:14:30 —
wavefront at checkout: degraded · crossed pay-gw, checkout (2 of 3) ·
next: inventory 03:16:00"), a SeekBar (0–1000 over the axis), and a
row of service chips coloured by state at the scrub moment. The
scrubber starts at the end (the full incident), so the initial screen
is exactly the W2/W3 view. Cards show live counts ("support 24 of 48
lines live at 03:14:30") and only the pinned lines that have happened;
a card with no live evidence yet says so ("No evidence yet at
03:13:00 — the fault hasn't reached this cause"), never a bare count.

New files: `TimeAxis.kt` (+ `Wavefront`), `TimeAxisTest.kt`.
`Scorer` gained two public helpers (`supportLines`,
`contradictLines`) that `scoreBundle` now uses internally — one
source of truth for what counts as evidence; the scorer's numbers
are unchanged (ScorerTest still 9/9). `Model` gained `ServiceState`
+ `ServiceSnapshot` and `IncidentBundle.serviceStates` (parsed from
the bundle's `service_states`).

```
  app/src/main/java/com/pico/warroom/
    ... (W2/W3 files unchanged, plus:)
    TimeAxis.kt      (W4: wavefront, live evidence, narration)
  app/src/test/java/com/pico/warroom/
    ... (W2/W3 tests unchanged, plus:)
    TimeAxisTest.kt  (W4: 24 tests — states, wavefront, live counts,
                      implicated causes, recovery, scrub integration)
```

```
war-room/
  build.gradle.kts / settings.gradle.kts / gradle.properties  (from w2-spike)
  gradle/  (wrapper 8.10.2, libs.versions.toml)
  app/
    build.gradle.kts  (namespace com.pico.warroom, tracking+sense+junit)
    src/main/AndroidManifest.xml
    src/main/assets/incident-4815.json   (frozen W1 bundle, seed 4815)
    src/main/java/com/pico/warroom/
      Json.kt        (stdlib-only JSON parser — org.json is stubbed on the JVM)
      Model.kt       (bundle + ranking model; ground truth is NOT modelled)
      Scorer.kt      (faithful port of ../w1/scorer.py)
      TriageState.kt (bundle + rejected set + re-ranked survivors)
      RoomState.kt   (W3: grab + room arrangement + fix panel rule)
      TimeAxis.kt    (W4: wavefront, live evidence, narration)
      MainActivity.kt (collapse screen: staged reveal, cards, reject path, grab)
    src/test/java/com/pico/warroom/
      ScorerTest.kt      (ranking == Python scorer, accounting, perturbation flip)
      TriageStateTest.kt (reject / restore / reset transitions)
      RoomStateTest.kt   (W3: grab / release / re-arrange / fix-panel rule)
      TimeAxisTest.kt    (W4: states / wavefront / live evidence / scrub integration)
    src/test/resources/incident-4815.json  (same frozen bundle, for tests)
```

## How to build + test (Linux, this VM)

```bash
SB=~/workspace/hackathon-ideation/pico-space-program/spike-build
export JAVA_HOME="$SB/step0/tools/jdk-21.0.13.1+2"   # Temurin 21, Hatch CA imported
export ANDROID_HOME="$SB/step0/tools/android-sdk"
export GRADLE_USER_HOME="$SB/step0/tools/gradle-home"  # workspace Gradle home (see below)
export JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true -Djava.io.tmpdir=$SB/step0/tools/tmp -Dhttp.proxyHost=198.19.0.1 -Dhttp.proxyPort=3128 -Dhttps.proxyHost=198.19.0.1 -Dhttps.proxyPort=3128"
cd "$SB/war-room"
./gradlew testDebugUnitTest assembleDebug
```

Environment notes (all from the w2-spike proof; see the diagnosis
file's "Environment fixes" section):
- The egress proxy MITMs TLS — the Hatch CA is imported into the
  Temurin cacerts; curl works because it uses the system CA bundle.
- Java must prefer the IPv4 proxy (`198.19.0.1:3128`); Gradle strips
  `-Djava.net.preferIPv4Stack` from `org.gradle.jvmargs`, so it goes
  via `JAVA_TOOL_OPTIONS` (the only way onto the daemon JVM).
- Gradle user home is **`step0/tools/gradle-home` (in the workspace),
  via `GRADLE_USER_HOME`** — NOT `/root/.gradle`. The runtime restart
  on 26 Nov ~18:30 wiped `/root/.gradle` (caches, `gradle.properties`,
  wrapper dist), which killed the first W2 build mid-run; the
  workspace home survives restarts. The Gradle 8.10.2 distribution
  zip was re-fetched with curl and SHA-256-verified
  (`31c55713e40233a8303827ceb42ca48a47267a0ad4bab9177123121e71524c26`)
  before being placed in the wrapper dist dir.
- **Hatch CA rotated:** the Temurin cacerts held a stale
  `hatch-egress-ca` (SHA-256 `78:25:78:13…`, imported in the morning);
  the live proxy CA is `5D:C3:48:D6:…`, matching
  `/usr/local/share/ca-certificates/hatch-egress-ca.crt`. Java
  handshakes to `dl.google.com` (MITM'd by the proxy) failed with
  `PKIX path validation failed: signature check failed`, so Gradle
  could not resolve the AGP plugin at all — while `repo.maven.apache.org`
  (not MITM'd, real Let's Encrypt cert) worked, which made the
  failure look like a Gradle/repo problem. Fix: delete + re-import the
  alias from the system CA file, then `./gradlew --stop` (the old
  daemon held the stale trust store). Verified with a Java
  `HttpsURLConnection` probe: `dl.google.com` and `services.gradle.org`
  both HTTP 200 afterwards. If a build ever fails to resolve Google
  artifacts again, check the live CA fingerprint first
  (`openssl s_client -proxy 198.19.0.1:3128 -connect dl.google.com:443
  -showcerts`).
- `/tmp` is a 512 MB tmpfs — `java.io.tmpdir` points at
  `step0/tools/tmp`, never `/tmp`.
- Do NOT set `org.gradle.jvmargs` in the project's
  `gradle.properties` (project properties would override the
  user-home ones that carry the proxy + tmpdir).

## Verification (W4 clean copy, 26 Nov 2026 ~19:02–19:04 UTC)

W4 verified by Muse from the files, not from a builder's report:

- **Main build:** `./gradlew testDebugUnitTest assembleDebug` →
  **BUILD SUCCESSFUL in 14s** (warm cache).
- **Unit tests: 55/55 pass, 0 failures** — `TimeAxisTest` 24/24
  (new), `RoomStateTest` 14/14, `ScorerTest` 9/9, `TriageStateTest`
  8/8 (all unchanged, still passing — W2/W3 behaviour preserved,
  including the exact ranking 82.9 / 10.9 / 6.2).
- **APK (in-place build):** `app/build/outputs/apk/debug/app-debug.apk`,
  **11,399,639 bytes**, md5 `f1ac339fb812d42feffa3249d2c702d0`.
  Contains `TimeAxis` in `classes3.dex`.
- **Clean copy:** fresh copy of the project (no `build/`, no
  `.gradle`) at `/tmp/war-room-w4-clean` →
  **BUILD SUCCESSFUL in 53s, 40/40 tasks executed, exit 0**,
  55/55 tests pass, APK **11,358,274 bytes**, md5
  `5e3d4fc2232aca6c52d637cb48f20aa7`, sha256
  `cee74aa3a1d9c261f6e4ea18d2c89f6acda6e35e7627343995678ec75d00db44`.
  The two APKs' md5 differ only in zip packaging — **all 155 zip
  entries are byte-identical** (verified per-entry md5). The build
  is reproducible in content.
- **Two test failures on the first W4 run were wrong expectations
  in my tests, not code bugs** (the code derives everything from
  the bundle): (1) I assumed the wavefront crosses one service at a
  time — the bundle flips pay-gw AND checkout at 03:14:00, so at
  03:14:30 it has crossed 2 of 3; (2) I wrote C1's pinned total as
  48 — it is 49 (41 timeouts + 7 checkout 504s + shared L055; the
  ranking's support total 48 excludes L055, which matches no C1
  support pattern). Both corrected to the bundle's values and the
  narration now names the crossed services.

## Verification (clean copy, 26 Nov 2026 ~18:53–18:55 UTC)

W3 verified by Muse from the files, not from a builder's report:

- **Main build:** `./gradlew testDebugUnitTest assembleDebug` →
  **BUILD SUCCESSFUL in 38s** (warm cache).
- **Unit tests: 31/31 pass, 0 failures** — `RoomStateTest` 14/14
  (new), `ScorerTest` 9/9, `TriageStateTest` 8/8 (both unchanged,
  still passing — W2 behaviour preserved).
- **APK (in-place build):** `app/build/outputs/apk/debug/app-debug.apk`,
  **11,384,977 bytes**, md5 `2228e6e834cb244f43fe60406c5c3591`,
  sha256 `a47446e0dcdbfdff…`. Contains `RoomState` in `classes3.dex`.
- **Clean copy:** fresh copy of the project (no `build/`, no
  `.gradle`) at `/tmp/war-room-w3-clean` →
  **BUILD SUCCESSFUL in 57s, 40/40 tasks executed, exit 0**,
  31/31 tests pass, APK **11,341,890 bytes**, md5
  `ed1a9db2e44d40e6386eb27bbfc480f0`, sha256
  `8feb167b5906d2045c77ad6f0a0289a9a4a2ff4e69294fec56935f30f4ffa34a`.
  The two APKs' md5 differ only because AGP orders the
  `classes3.dex` / `classes4.dex` zip entries differently between
  an incremental and a full build — **every entry inside both APKs
  is byte-identical** (verified per-entry md5). The build is
  reproducible in content.

## Verification (W2 clean copy, 26 Nov 2026 ~18:45–18:48 UTC)

Verified by Muse from the files, not from a builder's report:

- **Main build:** `./gradlew testDebugUnitTest assembleDebug` →
  **BUILD SUCCESSFUL in 22s** (warm cache; first cold-cache build took
  9m 40s and failed on one test — see below — then passed).
- **Unit tests: 17/17 pass, 0 failures** — `ScorerTest` 9/9,
  `TriageStateTest` 8/8. The Kotlin ranking reproduces the Python
  scorer exactly (C1 79.78/82.9%, C2 10.5/10.9%, C3 5.93/6.2%);
  collapse accounting 64 kept / 119 duplicate / 9 stale / 8 unrelated;
  perturbation A flips the ranking (C2 top 91.3%), perturbation B
  holds C1 top (92.5%); reject C3 → C1 88.4% / C2 11.6%.
  One test initially failed (`neutralisingTimeoutLinesFlipsRanking`):
  my first port neutralised the timeout lines' *message* only, while
  the Python perturbation also flips their *level* to INFO — without
  that, the lines never counted as contradicting evidence and C1
  stayed top. Fixed by porting the perturbation exactly
  (message → `pay-gw ok 200 36ms` **and** level → INFO, n == 41
  asserted); perturbation B added as well. The scorer itself was
  never wrong — only the test's copy of the perturbation.
- **APK:** `app/build/outputs/apk/debug/app-debug.apk`,
  **11,341,890 bytes**, md5 `9b52f32db4f50c1a130a20c0b7a9c6c4`, sha256
  `29500d9c542ea979a17b3b111fff46f2420353afe2422ef7453a9c22595cc214`.
  Contains the tracking + sense classes in dex
  (`com.pico.spatial.tracking.DataProvider$State`,
  `com.pico.spatial.sense.base.Anchor`) and the frozen bundle at
  `assets/incident-4815.json` (md5 `bd57f95c4af6c9ab1e7c1de28045ff81`,
  identical to `../w1/incident-4815.json`).
- **Clean copy:** fresh copy of the project (no `build/`, no
  `.gradle`) at `/tmp/war-room-clean-copy` →
  **BUILD SUCCESSFUL in 1m 14s, 40/40 tasks executed, exit 0**,
  17/17 tests pass, APK md5 identical (`9b52f32d…`) — the build is
  reproducible.
- **tracking + sense: PROVEN on Linux.** `tracking-6.2.8.aar` and
  `sense-6.2.8.aar` resolved from the Volcengine Maven repo as plain
  AARs and are linked into the APK. This closes the "not proven" item
  from the W2 spike.

## What is still unproven

- **No device/emulator run yet.** The APK has never run anywhere —
  no emulator in this VM (TCG probe run #2 pending separately), no
  PICO device. The UI has only been verified by unit tests + build.
- The staged reveal, card layout, grab re-arrange, fix panel and now
  the floor timeline have not been seen on a screen; the 60s cold
  test on the emulator recording is a later step.
- `tracking` and `sense` resolve and link, but no code calls them
  yet — W4's time axis is pure state + UI and did not need them
  (the README's earlier note that W4 would be their first use was
  wrong). Their first real use is the spatial room placement, which
  is a later step, not W4.
- The time axis is W4 (`service_states` in the bundle is its input).
