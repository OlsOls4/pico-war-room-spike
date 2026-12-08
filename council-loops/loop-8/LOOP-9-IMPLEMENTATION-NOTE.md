# Loop 9 implementation note — Build 17 (30 Nov 2026)

## Result

Build 17, APK md5 `3015d90f8a7a06e03ef310c2535f3775`, 13,157,560 bytes,
`council-loops/loop-8/war-room-build17-ribbon-debug.apk`
(Mac `~/pico-war-room/app-debug-v17-ribbon2.apk`). versionCode 2,
versionName 1.1. **146/146 tests pass** on the Mac
(`./gradlew testDebugUnitTest + assembleDebug`, BUILD SUCCESSFUL).
VM ↔ Mac `app/` trees byte-identical (rsync `--checksum` dry-run:
no differences).

## 1. Ribbon move / reframe (headline) — VERIFIED LIVE

`RAIL_Y` 0.85 → **0.72**, in two rounds. Round 1 (0.76) moved the
band only **58 px** live (harness model overestimates the shift:
it predicted 76–100 px for 0.09 m), leaving the disc's bottom 5 px
(**103 grey px**) grazing the band's top edge. Round 2 (0.72) moved
it another ~26 px. Final, pixel-sampled from the live done frame
`~/workspace/pico-mac/b17-done.png` (2160×2158):

- Band y **1659–1730** (green 93,170,126 / red 173,61,59).
- Disc grey y **1590–1639**, centre (1102, 1614) — unchanged.
- Gap disc-bottom → band-top: **20 px**.
- **Grey (138–152) strictly inside the band: 0 px** (full width
  x90–2090; 0 at the disc's x-range too). The disc is fully off the
  face — it still exists (1596/2860 grey in its bbox) but sits on
  the sofa above the ribbon.
- Strip 0 white px; red below the ribbon 0 px; rest handle in-frame
  (x2049–2095, y1690–1734); app alive (pid 30637), 0 FATALs.

The cover route was NOT retried (exhausted, removed per the
2-attempt rule). The UP move was impossible (system window bottom
fixed at y1546; the band would enter the window's occluded cone),
so the ribbon moved DOWN.

Cascade (all caught by the harness before any live check, all
fixed in the same pass): mid mirrors 0.62 → 0.49; frontier label
now derives from `RAIL_Y` (`RAIL_Y − 0.15` = 0.57); clock pill now
derives from `RAIL_Y` (`RAIL_Y − 0.27` = 0.45); closing mirrors
0.42 → 0.38. The three harness-caught collisions were: label vs db
disc at rest, pill vs shipping disc at rest, top_C1 mirror vs
checkout (tied) disc in the closing frame.

## 2. v1.1 + LEGACY_V1_PATTERNS deletion — DONE

Bundle migrated to format **1.1.0** with the patterns embedded
(both copies, values identical to the shim: C1/C2/C3 support +
contradict lists). `LEGACY_V1_PATTERNS` deleted from `Model.kt`
(map + both reads + docs); `Scorer.kt` / `Json.kt` comments
updated; `ScorerTest` asserts `"1.1.0"`. `IncidentGenerator`
already wrote 1.1.0. Scores byte-identical — proven by the suite
(ScorerTest still asserts C1 82.9% / 48 support, collapse
64/119/9/8). One test premise changed with the migration:
`GeneratorTest.unknownCauseIdDoesNotCrash` now strips C3's
patterns as well as renaming the id, because patterns travel with
the cause in the bundle (renaming alone still scores 5.93).

## 3. #2/#3 card depth — DONE (by dropping the 4th line)

Mid mirrors (scale 0.85 / 0.7) no longer show the summary line;
only full-scale (grabbed, 1.0) mirrors do. The sliced 4th line is
gone rather than deepened (the panel height is content-driven and
the mechanism capping it was not found — dropping is the fix the
brief offered). Word count is now **37** at rest / scrub start /
mid-scrub, **36** with the CONFIRMING cursor, **49** verified
(was 51 / 50 / 49); every counted word is now legible.

## 4. Glide clip — DONE

`~/workspace/pico-mac/b17-glide.mp4`, **44.55 s**, 21,004,727
bytes, recorded with `adb screenrecord` from launch through the
agent's completion (auto-start → FIX VERIFIED). Evidence for the
judges and material for the demo video. The glide is NOT claimed
from stills.

## 5. Playhead parenting — PARTIAL

The pill and label now derive from `RAIL_Y`, so the whole
playhead assembly moves as one unit with the ribbon (they are
anchored to it, not to fixed world-y values). No leader line /
shared chip / tether was added, and the ~80 px centre-to-centre
gaps were not closed to the judges' <40 px — that needs a layout
change, not another offset tweak, and it did not fit inside the
ribbon move's cascade. The parent's full verification will measure
the pill-to-rule and label-to-handle distances on the new frames.

## Honest gaps

- **Mirror garble mechanism (stretch) NOT explained.** The fix
  (hide the collapse mirror on verify) still stands; why it
  garbles at z −3.0 once verified is unknown.
- **Mid-frame NOT screenshot-verified by this round** (only the
  done frame + the glide clip, per the brief). The parent's full
  rest+mid verification is still to run.
- **Harness model still overestimates the ribbon shift**
  (58 px actual vs 76–100 px predicted for 0.09 m). It caught all
  three cascade collisions, but its vertical calibration is not
  re-derived for the new depth.
- Round-1 intermediate APK (md5 `76714363052ec2c89a233408ca053bce`,
  RAIL_Y 0.76, 103 grey px graze) is superseded; only the final
  Build 17 APK is kept.
- The round-2 watch cron `pico-build16-mac-resume-2` is still
  scheduled, but the `l8-build16-verified` marker now exists, so
  it self-removes on its next run instead of spawning a resume.
