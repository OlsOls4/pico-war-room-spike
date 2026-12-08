# Loop 9 — Technical judge (Build 17)

- **Build judged:** 17, APK md5 `3015d90f8a7a06e03ef310c2535f3775`, 13,157,560 bytes, versionCode 2 / versionName 1.1
- **Judge:** fresh (no earlier loop judged). Scoring ONLY Technical Implementation.
- **Method:** read code and tests only — no build, no emulator, no code changes. Every render claim below is my own pixel measurement (PIL/numpy) on `b17-mid.png` / `b17-done.png` (2160×2158); no implementation-note or parent number taken on trust. APK md5-verified by me.
- **Verdict: Technical 9.0/10 — 9/10 IS MET**, by the bar Loop 8 itself set: "(1)+(2) alone would reach 9". Both are done and independently verified (see §1–2). Three of Loop 8's four items are met; the fourth (garble mechanism) is not, and the score sits exactly at 9.0, not above it, because of the two still-unexplained render behaviours and the now-measurably-stale harness calibration (§7).

## Scores

| Criterion | Loop 8 | **Loop 9 (this judge)** |
|---|---|---|
| Technical | 8.5 | **9.0** (+0.5) |

**Carried total (conservative reading): 33.0/40** — Technical 9.0 + Innovation 8.5 + Spatial 7.5 + Polish 8.0 carried as Loop 8. (Spatial and Polish may move on their own judges' readings — the disc leaving the ribbon face is their headline too — but I carry them flat here.)

## 1. v1.1 + LEGACY_V1_PATTERNS deletion — DONE, fully verified

- **Shim gone from code.** Grep of the whole `app/src` tree finds `LEGACY_V1_PATTERNS` only in two *comments*: `Model.kt:19` ("identical values to the deleted LEGACY_V1_PATTERNS shim") and `Model.kt:125` ("the LEGACY_V1_PATTERNS shim is deleted"). No map, no reads, no other reference. Zero `DISC_COVER` / `discCover` / `debugHide` / `warroom_hide` references either (cover removal from Loop 8 still holds).
- **Bundle migrated, both copies identical.** `app/src/main/assets/incident-4815.json` and `app/src/test/resources/incident-4815.json` both carry `format_version: 1.1.0`, patterns embedded per cause (C1: 2 support / 1 contradict; C2: 2/1; C3: 3/4), and are byte-identical as parsed JSON (verified with Python `json.load` comparison).
- **Comments updated.** `Scorer.kt:23` ("migrated from 1.0.0 to 1.1.0 … the Model.kt migration shim deleted"), `Json.kt:7` ("format 1.1.0"), `Model.kt:6–21` (rewritten 1.1.0 doc). `IncidentGenerator.kt:176` writes `"1.1.0"`.
- **Scores byte-identical in the assertions.** `ScorerTest.kt:35` asserts `"1.1.0"`; `:50–51` C1 82.9% / 48 support; `:80–83` collapse 64/119/9/8. All still asserted exactly as Loop 8.
- **Version.** `app/build.gradle.kts:15–16`: `versionCode = 2`, `versionName = "1.1"` ✓.
- This was the smallest item, unmoved through Loops 5–8 ("now the largest block"). It is now done, cleanly, with no score drift in any assertion I read.

## 2. Ribbon move / disc off the face — DONE, verified by my own pixel sampling

- **Constants and derivations, all in code.** `RoomUiState.kt:1318` `RAIL_Y = 0.72f` (was 0.85); `WarRoomRoom.kt:749` keeps its own copy at 0.72f, comment noting it tracks the state-side value. Frontier label `RoomUiState.kt:1119`: `RAIL_Y - 0.15f` = 0.57 ✓. Clock pill `RoomUiState.kt:1136`: `RAIL_Y - 0.27f` = 0.45 ✓. Mid mirrors `RoomUiState.kt:746–747`: y 0.49 (comment: 0.62 → 0.53 → 0.49) ✓. Closing mirrors `RoomUiState.kt:724, 727, 782`: 0.38 (was 0.42) ✓. The three harness-caught cascade collisions are documented in the code comments (label vs db disc, pill vs shipping disc, top_C1 vs tied checkout disc — `RoomUiState.kt:1108–1136`).
- **Live frames, my measurements** (grey = all channels within ±3, value 138–152; band y1659–1730 per the note, confirmed: green/red band rows start at y1659 in both frames):
  - Grey strictly inside the band (x90–2090, y1659–1730): **0 px in both frames** ✓.
  - Disc bbox (x1077–1128, y1587–1641, 2860 px): **1587 grey px in both frames** — the disc is unchanged in position (centre ≈(1102, 1614), grey y-range 1590–1639), now fully above the band with a ~20 px gap. (Correction to the note's 1596: see §8.)
  - Strip (x1053–1136, y1703–1719): **0 white px both frames** ✓ (fix from Loop 8 holds).
  - Rest handle: red present in x2049–2095 × y1659–1730 in done (73 px) ✓; absent there in mid, as expected (handle at mid-scrub position).
- The cover route was correctly not retried. The disc leaves by moving the ribbon, exactly as all four Loop 8 judges asked — and the move is verified from the live frame, not from the model.

## 3. GeneratorTest premise change — SOUND, not a weakening

`GeneratorTest.kt:229–280` (`unknownCauseIdDoesNotCrash`): the parse-path half now renames C3 → C9 **and** strips its patterns (both `support_patterns` and `contradict_patterns` replaced with `[]`), then asserts the renamed cause scores at the floor (0.5) with C1 still first.

- **Sound.** In v1.1, identity is id + patterns; a "genuinely unknown cause" is one with no patterns. Renaming alone keeps C3's patterns, and `ScorerTest.kt:68` asserts C3 scores 5.93 — so without the strip the test would assert 0.5 against a cause that legitimately scores 5.93. The strip is required for the test to mean what it claims.
- **Nothing is lost.** The first half still exercises a pattern-carrying unknown id (mystery C9 with `supportPatterns = ["mystery-token"]`, no crash, appears in the ranking, 4 causes). Pattern-driven scoring of a renamed id is covered by ScorerTest's C3 assertions themselves.
- **Brittleness check.** I verified the three literal strings the test `.replace()`s exist verbatim in the bundle text (id, support block, contradict block all present). A future bundle reformat would fail the test loudly on the 0.5 assertion, not silently pass — acceptable.
- One residual nit: no assertion that a renamed-id-with-patterns still scores 5.93 through the parse path — but that is ScorerTest's job, and it does it.

## 4. #2/#3 card depth — DONE (by dropping the 4th line, as the brief allowed)

- `WarRoomRoom.kt:631–634`: "The mid mirrors (scale 0.85 / 0.7) now drop the summary entirely; only full-scale [scale ≥ 1.0] mirrors do" — `if (scale >= 1.0f)` guards the summary at `:634`.
- `RoomUiState.kt:1242` mirrors the condition in the word counter ("Loop 9: mirrors the CauseMirror display condition (mid mirrors drop the summary)"), and `:1240` applies the same `scale >= 1.0f` gate.
- Word-count tests updated to match: `TimelineTest.kt:402, 408, 412, 425` assert 37 (was 51); `:431` asserts 49 verified; `:445–447` assert 37/36 with cursors. The sliced 4th line is gone by construction (no summary rendered at the scales that sliced it), not by deepening a panel whose height cap was never found — the note is honest about that trade, and it is the fix the brief offered.

## 5. APK — md5 and size verified

`council-loops/loop-8/war-room-build17-ribbon-debug.apk`: md5 `3015d90f8a7a06e03ef310c2535f3775` ✓, 13,157,560 bytes ✓. VM↔Mac sync: no cheap local check exists beyond the APK itself (I did not SSH to the Mac, per the brief); the note's rsync `--checksum` claim is unverified by me, but the APK copy in hand is the claimed build.

## 6. Glide clip — artefact exists as claimed

`~/workspace/pico-mac/b17-glide.mp4`: ffprobe — h264, 2160×2158, duration **44.5527 s**, 21,004,727 bytes ✓ (note: 44.55 s, 21 MB). I did not judge its content — whether the glide is actually smooth is Innovation's job, and stills cannot settle it. The Technical item ("a video clip of the glide") is met as an artefact.

## 7. Still unexplained — no movement

- **Verified-depth mirror garble.** Hide-on-verify is still in place: `WarRoomRoom.kt:203` (`collapsePlacementOrNull = if (!ui.fixVerified) collapsePlacement else null`) and `:389–390`. But the mechanism is **no closer to explained**: the comment at `:198–201` still only describes the symptom ("at its verified depth (z −3.0) it renders as a garbled strip at (1053–1136, 1703–1719) — proven by isolation"). The fix continues to sidestep it. Loop 8 item (3) NOT met.
- **Cover depth miss (z −1.0 rendered at the right x/y but occluded nothing).** Still no root cause anywhere in the tree; the cover is gone and the route is exhausted, so this is now a closed historical unknown rather than a live defect — but it remains unexplained, and it is the reason I would not trust overlay placement by model at any new depth without a live check.
- **Harness calibration is stale — confirmed, and now measurably so.** `TimelineTest.kt:457–493`: `project()` still uses centre 1090, 29.94 px/deg horizontal (Loop 8 recalibration), vertical **33.7 px/deg, horizon 1138, unchanged since the Build 8 frame**. The comment honestly documents residual error up to ~44 px and states "The model must never again be the sole verifier for a placement whose margin is smaller than its error." The ribbon move proved the point live: the model predicted 76–100 px for 0.09 m and the band moved 58 px (documented in the `RAIL_Y` comment, `RoomUiState.kt:1300–1312`). It still caught all three cascade collisions this loop, so the harness remains useful — but its vertical calibration was NOT re-derived for the new depth, as the note admits.
- **Handle/rule ≤5 px assertion still tautological.** `TimelineTest.kt:576–585`: both the handle rect and the rule rect are computed through the same `project()`, and `playheadHandleX()` is defined in production code as `playheadX() × (RIBBON_Z_FRONT / RIBBON_Z)` (`RoomUiState.kt:1020–1021`) precisely so the projection agrees. The assertion verifies the inverse-projection algebra, not the live render. It is disclaimed in the `project()` comment (model is not the sole verifier), as Loop 8 noted — but the assertion itself is still model-only, and the live handle/rule split still rests on pixel sampling of frames, not on the suite.

## 8. Corrections to the brief / note numbers (my measurements)

1. **Disc bbox grey is 1587/2860 by my method, not 1596.** Method: per-channel spread ≤3, value 138–152, inclusive bbox (55×52 = 2860). The 9 px gap is counting-method noise, not a real discrepancy — but note the Loop 8 count in the same bbox was 1508. The rise is expected, not a disc change: in Build 16 the band still covered the disc's lower rows inside the bbox; now the full sofa button shows. Future notes should state the counting method alongside the number (as Loop 8's synthesis asked).
2. **"Red below ribbon 0" is true for cover-red only, not literally.** Under a loose red tolerance I find 253 px below y1731 in mid — that is the red/orange **"CONFIRMING" cursor label** at (x642–705, y1789–1796), legitimate UI text, not cover residue (verified by viewing the crop). In done there are 3 px at (2095, 1731–1734): the handle's bottom edge extends 4 px below the note's own 1730 band bottom (the note itself gives the handle as y1690–1734). Substance correct (no cover), letter wrong.
3. **Green extends below the band in mid** (381 px, y1739–1777, x942–2031) — node-chip green state text, not the band; the band itself is y1659–1730 as claimed.
4. **Note's "mid mirrors 0.62 → 0.49"** elides an intermediate step: the code comment says 0.62 → 0.53 → 0.49 (`RoomUiState.kt:747`). Final value correct.

## 9. Loop 5 9-conditions — status

| Condition (Loop 5) | Status |
|---|---|
| v1.1 migration + shim deletion | **DONE this loop** (§1) |
| Add the remaining generator templates | **NOT done** — still exactly 3 (`FaultTemplate`: UPSTREAM_TIMEOUT, DB_POOL_EXHAUSTION, BAD_DEPLOY; `IncidentGenerator.kt:38–47`, `TEMPLATES = FaultTemplate.values()`) |
| Close the rotation edge | **PARTIAL (code only), unchanged since Loop 7** — the 2 tests (`RoomUiStateTest.kt:443–511`) still drive `pauseAgent()` / `cancelVerify()` directly; the real config-change wiring is still untested, and in-flight verify still does not survive rotation (documented) |
| Explain or replace the tap hook | **PARTIAL (explained), unchanged** — `tapBounds` logcat hook retained (`WarRoomPanel.kt:1270–1303`); the need for a tap is explained away by auto-start; tap behaviour still not verifiable from stills |

## 10. Loop 8's four items for 9 — audit

| Item | Status |
|---|---|
| (1) v1.1 + shim deletion | **MET** (§1) |
| (2) Disc — reframe/move ribbon | **MET** (§2, my own pixel sampling) |
| (3) Explain the verified-depth mirror garble | **NOT met** (§7) |
| (4) Video clip of the glide | **MET as artefact** (§6; smooth-motion content is Innovation's call) |

Three of four met; Loop 8's bar said "(1)+(2) alone would reach 9". Both are met. Hence **9.0/10**.

## 11. What would get it higher / what would pull it back

- **To hold 9:** re-derive the harness vertical calibration from a live Build 17 frame (the 58-vs-76–100 px miss is now a known, quantified error — leaving it means the next placement the harness "catches" may be a false pass or a false fail), and keep the hide-on-verify fix intact.
- **Toward 9.5+:** explain the garble mechanism (why z −3.0 verified garbles but z −2.2 mid-run does not) or prove by construction it cannot recur — e.g. a test that the collapse mirror is never placed at the verified depth in any state; and close one Loop 5 leftover (a real config-change rotation test, or a fourth generator template). The rotation test is the smaller of the two.
- **What would pull it back to 8.5:** any next-loop change that relies on the uncalibrated harness as sole verifier for a tight placement, or a regression of the strip/handle fixes. The score is at the bar's edge, not comfortably above it.

## Caveats

- **"146/146 tests pass, 0 failures, 0 skipped" is UNVERIFIED as a run** — no judge executed the suite. I counted **146 `@Test` annotations** (ScorerTest 9, TriageStateTest 8, RoomStateTest 14, TimeAxisTest 24, GeneratorTest 9, RoomSnapshotTest 6, Wave2bTest 9, RoomUiStateTest 31, AgentInvestigatorTest 10, PainterResourceDrawableTest 1, ForAgainstBarTest 6, TimelineTest 19) and verified the ones I read assert what the note says (ScorerTest, GeneratorTest, TimelineTest word counts). Same caveat as every prior loop.
- 0 FATALs / 35 s+ lifetime is the parent's live-verification report; no judge had logcat access. The frames show the app alive at mid and done.
- The glide clip's content (smooth vs stepped motion) was not judged by me.
- VM↔Mac tree sync (rsync `--checksum` claim) not independently verified; the APK copy in hand matches the claimed md5 and size.
