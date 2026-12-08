# Loop 13 — Technical judge (Build 21, flip-race fix round)

- **Build judged:** 21 (clean build), APK md5 `1eae64cef9b0bc2c15ef88662165ea49`, 13,286,625 bytes
- **Judge:** fresh (no earlier loop judged). Scoring ONLY Technical Implementation.
- **Method:** read code and tests only — no build, no emulator, no code changes, no SSH to the Mac. Every render claim below is my own pixel measurement (numpy/PIL) on `b21-mid.png` / `b21-done.png` (2160×2158), my own frame-by-frame pill/chip tracking of the flip windows of `b21-glide.mp4` (dense: clip frames n100–200, n400–440; sparse: every 10th frame, whole clip), and my own re-derivation of the tick-mark projection. No implementation-note, coordinator, or prior-judge number taken on trust. APK and clip md5-verified by me.
- **Verdict: Technical 9.0/10 — 9/10 IS MET AND HELD.** The flip-race fix is implemented exactly as designed and verified working in the clip: both flips slide with multiple intermediate frames, zero far-side frames, zero single-frame swaps — the Loop 12 headline defect is closed. The tick marks are fixed on the right and much improved on the left; the "#" margin code is as described; the garble doc is corrected. It does **not** rise to 9.5: the garble mechanism is still unproven (V-depth not run — the gate is partly met, not met), the re-roll path is still unproven and unguarded, `smoothScrubTo` is still linear, and the harness absolute-Y drift is still unbounded in number. One full 9.5 item (the flip) plus one partial (the garble) does not satisfy Loop 12's rule ("any two, with (1) first").

## Scores

| Criterion | Loop 12 | **Loop 13 (this judge)** |
|---|---|---|
| Technical | 9.0 | **9.0** (held) |

**Carried total: 35.5/40** — Technical 9.0 + Innovation 9.0 + Spatial 8.5 + Polish 9.0 carried at Loop 12 values. (The other three criteria may move on their own judges' readings; I carry them flat here.)

## 1. APK, frames, clip — md5 and size verified

- APK `council-loops/loop-12/war-room-build21-clean-debug.apk`: md5 `1eae64cef9b0bc2c15ef88662165ea49` ✓, 13,286,625 bytes ✓.
- Frames: `b21-mid.png` md5 `7273aeaf…` ✓, `b21-done.png` md5 `a20a1974…` ✓ (both match the note).
- Clip `b21-glide.mp4`: md5 `a9e67aa3741222f588ce5533eb16e192` ✓, 30,027,215 bytes, 44.57 s, **1301 frames**, avg 29.19 fps (ffprobe `avg_frame_rate=58545000/2005789`) ✓. Same clip the coordinator audited — the frame-number disagreement in §4 is a numbering/method difference, not a different clip.
- VM↔Mac tree sync not independently verified by me (no SSH to the Mac, per the brief); the APK copy in hand is the claimed build. 0 FATALs / run-to-completion is the coordinator's live-verification report (the parent's own live verification is pending — the Mac went to sleep); no judge had logcat access. The frames show the app alive at mid and done, and the clip runs to FIX VERIFIED.

## 2. Tests — 159 @Test annotations, pass-as-run UNVERIFIED

Counted **159 `@Test` annotations** (ScorerTest 9, TriageStateTest 8, RoomStateTest 14, TimeAxisTest 24, GeneratorTest 9, RoomSnapshotTest 6, Wave2bTest 9, RoomUiStateTest 31, AgentInvestigatorTest 10, PainterResourceDrawableTest 1, ForAgainstBarTest 6, TimelineTest **31** — up from 28 in Loop 12 — plus `ui/ChipFlipDurationTest.kt` with 1). Arithmetic checks: 156 + 3 new tests = 159 ✓, exactly as the note claims.

The three new tests I read and verified pin what the note says:

- `chipFlipHoldsOldSideUntilStartChipFlip` (`TimelineTest.kt:332–358`): scrubs 0.25 → settle → scrub 0.75 with NO `startChipFlip` call, asserts the offset stays +0.1245 and the chip z stays at `RIBBON_Z` (no premature mid-flip nudge), then flips and asserts the slide (0 at t=0.5, −0.1245 at t=1). **This test genuinely pins the race, and its "fails on old code" claim checks out by reading:** on the old code the settled branch returned the live `toSign`, so the bare scrub to 0.75 would flip the offset to −0.1245 and the second assertion would fail. It is a state-machine test of exactly the composition window that produced clip f178/f400 in B20.
- `chipFlipTargetSurvivesMidFlightRecross` (`:360–388`): establishes settled-left, flips toward the right, recrosses mid-flight (scrub 0.25, no new `startChipFlip`), asserts the slide still targets +1 (offset 0 at t=0.5, +0.1245 at t=1). Sound. Note the implemented test differs from the Decisions sketch (extra setup steps: scrub 0.25, settle, scrub 0.75, flip left, settle) — equivalent in what it pins, and stronger in one respect: it does not depend on the cursor's initial position.
- `tickMarkProjectsUnderItsLabel` (`:1103–1130`): asserts projected equality within 1 px for every tick and pins `tickMarkX(0) = −1.303`, `tickMarkX(1) = 1.348`. The projected-equality assertion is exact-by-construction (the formula inverts the projection — see §5), and the test's own comment says so honestly ("Exact by construction… the LIVE residual is the harness's own… and is verified live, not here"). Its real value is pinning the two x values so a future edit cannot silently change them. The live residual is mine to measure, and I did (§5).
- Updated: `chipFlipSlidesAcrossThePill` (`:292–330`) uses the new `startChipFlip(toSign)` signature; its first assertion now pins the hold (scrub to 0.75, offset still +0.1245 before the flip starts). `chipTethersToThePillEdge` (`:252–290`) simulates the driver (settles/flips before asserting the tether at each fraction) — sound; it is the correct way to test the tether under the new semantics, since a bare scrub no longer moves the chip.
- **The starting-state correction is sound.** The panel's two new tests assumed the chip starts settled on the RIGHT (+1); it starts on the LEFT (−1) because `RoomState.scrubTime` initialises to `timeAxis.axisEnd` (`RoomState.kt:40` — the cursor starts at REST, pill right, `playheadX() > 0f` → settled −1). Establishing the starting state explicitly in each test (`scrubToFraction(0.25f)` + `settleChipSide()`) is the right fix: it pins the behaviour without depending on construction order, and the design (initialise from the live side, never hardcoded) is preserved. The implementation's own note of this is accurate.

**The "159/159 pass, 0 failures" claim is UNVERIFIED as a run** — no judge executed the suite; it rests solely on the Mac build record. Same caveat as every prior loop. The count matches, the run does not.

## 3. THE FLIP RACE FIX — implemented exactly as designed; the invariant holds; no live-side leak

### Code verification (all cites in `RoomUiState.kt` unless noted)

| Change (Decisions §3) | Code | Verified |
|---|---|---|
| New `chipSettledSign` field, ONLY source of the settled side, initialised from the live side at construction | `:1129` (`var chipSettledSign by mutableStateOf(if (playheadX() > 0f) -1f else 1f)`) | ✓ |
| `playheadChipX()` reads only snapshot state; live `toSign` DELETED | `:1092–1103` — sign is `chipSettledSign` when settled, else smoothstep interpolation `chipFlipFromSign → chipSettledSign`; no `playheadX() > 0f` anywhere in the function | ✓ |
| `startChipFlip(toSign)` snapshots the current sign as from-side, records target | `:1146–1152` (`chipFlipFromSign = currentChipSign(); chipSettledSign = toSign; chipFlipT = 0f`) | ✓ |
| New `currentChipSign()` helper | `:1134–1139` | ✓ |
| New `settleChipSide()`, called from `reset()` and `rerollIncident()` | `:1157–1163`; calls at `:249` (reset) and `:385` (rerollIncident) | ✓ |
| `ChipFlipDriver` calls `startChipFlip(if (side) -1f else 1f)`; `fromSign` derivation deleted | `WarRoomPanel.kt:529–548`, call at `:543` | ✓ |
| `CHIP_FLIP_MS` unchanged (700 ms) | `WarRoomPanel.kt:502` (`internal const val CHIP_FLIP_MS = 700L`) | ✓ |

**Invariant audit — the chip's side is a function of (`chipSettledSign`, `chipFlipFromSign`, `chipFlipT`) only, and it changes only in `startChipFlip` or `settleChipSide`.** I grepped every writer of the three fields in `app/src/main`: the only assignments are in `startChipFlip` (`:1147–1149`), `settleChipSide` (`:1159–1161`), and `chipFlipProgress` (`:1167`, which writes only `chipFlipT`). The invariant comment above `playheadChipX` (`:1082–1089`) states it. The remaining reads of the live side (`playheadX() > 0f`) are: the two field initialisers (`:1118`, `:1129` — evaluated once at construction, intended), `settleChipSide` (`:1158` — discontinuous jumps, intended), and the driver's side detector (`WarRoomPanel.kt:530` — change detection only; it never feeds the render path directly). **No composition path can show the new side before `startChipFlip` runs.** The cancellation path is correct by construction: `chipFlipProgress(1f)` settles on `chipSettledSign`, which `startChipFlip` already set to the target. The mid-flight-recross case is handled: a second `startChipFlip` snapshots the interpolated `currentChipSign()` as the from-side, so there is no snap — exactly as the Decisions specified.

**Two doc nits (behaviour unaffected, same stale-comment family as Loop 12):**

1. `RoomUiState.kt:1126–1128` (the `chipSettledSign` doc): "the pill starts left of the midpoint, so +1" — **wrong premise.** The pill starts at REST (right), so the field initialises to **−1**. The code is right; the comment contradicts the note and the tests. Correct the comment, do not touch the code.
2. `RoomUiState.kt:249` and `:385` (the `settleChipSide()` call comments): both say the scrub "jumps to the axis start" — **wrong direction.** `RoomState.reset()` sets `scrubTime = timeAxis.axisEnd` (`RoomState.kt:238`), and a re-roll constructs a new `RoomState` whose `scrubTime` also initialises to `axisEnd` (`RoomState.kt:40`). The settle calls themselves are correct (they read the live side whatever it is); the comments misstate where the scrub lands.

## 4. THE FLIP IN THE CLIP — my own tracker: both flips slide, zero far-side frames, zero swaps

### Method

My own tracker on ffmpeg-extracted PNG frames (direct clip frame numbers, `-vsync 0`, no resampling). Shared offset definition: pill centre = dark time-text centroid; chip centre = red-chip centroid (`R>150, G<100, B<100` in the band y1655–1720); offset = chip − pill. I cross-checked the pill centre two ways — dark-text centroid vs paper-cap centroid — they agree within 0.5–2 px on settled frames (n120: text 1222.0 vs caps 1221.5; n410: 1118.6 vs 1116.5; n450: 1542.5 vs 1542.0), so I report the text centroid. Mid-flip the chip covers the pill's text, so the pill x across each slide window is interpolated (linear; the glide is smooth — see the caveat below). All frame numbers below are **clip frame numbers** (0-based, `ffprobe` 1301 frames); the coordinator's "f" numbers are indices into their own 1303-file extraction and do **not** equal clip frames — see "Reconciliation with the coordinator's audit" below.

### Flip 1 — pill gliding left, chip left → right (clip n100–200 tracked densely)

- Pill crosses the clock-midpoint (03:16:45, the model crossing) at ~n125–126. Chip holds LEFT (offset −92, range −86…−101) through n130.
- Slide n131–140 (linear-interp offsets): −69.7 → −56.8 → −34.0 → −17.5 → +3.5 → +21.2 → +44.1 → +63.9 → +80.7 → +97.2. With a quadratic pill interpolation the same frames read −53 → −44 → −25 → −12 → +5 → +18 → +37 → +52 → +64 → +76 — the interpolation method moves mid-slide offsets by up to ~16 px (my pill measurements carry ±10 px noise and the pill decelerates across the window), but under either method the chip passes through the centre with **5–6 frames at |offset| < 50 px**.
- Settled RIGHT (+93) from n141. **Zero far-side frames before the slide starts; zero single-frame side swaps.** Visually confirmed in the frame strip (n130 chip left of pill "03:16:21"; n133 chip overlapping the pill's left edge; n135 chip centred on the pill, pill hidden; n138 chip right of pill; n141 chip right of pill "03:15:21").
- The slide starts ~5 frames after the clock-midpoint crossing (chip holds the old side throughout — that is the fix working, not a defect; the driver's `LaunchedEffect` observes the side change a few compositions after the model crossing).

### Flip 2 — pill gliding right (re-target), chip right → left (clip n400–440 tracked densely)

- Pill crosses the clock-midpoint (03:16:45) at ~n412–413. Chip holds RIGHT (offset +97, range +91…+103) through n414.
- Slide n415–424 (linear-interp offsets): +73.7 → +54.7 → +28.3 → +7.2 → −7.8 → −29.3 → −55.8 → −72.3 → −87.8 → −92.2. Quadratic interpolation: +48 → +32 → +9 → −8 → −20 → −38 → −61 → −74. **4–5 frames at |offset| < 50 px** under either method.
- Settled LEFT (−95) from n425. **Zero far-side frames before the slide; zero single-frame swaps.** Visually confirmed (n414 chip "APPLYING FIX" right of pill; n417 chip centred/overlapping; n419 chip left-of-centre; n422 chip left of pill "3:17:21"; n425 chip left of pill "03:17:32").

### What did NOT happen (both flips)

- No frame shows the chip on the far side while settled on the old side (B20's f178/f400 signature is gone).
- No single-frame side swap anywhere in either window.
- Largest per-frame offset step in the slides: 23 px (flip 1) / 26 px (flip 2) — the glide sampled at the render cadence, not pops. Largest consecutive-frame pill step: 43.5 px (flip 1, n123→124 — adjacent steps are 0 px, so this is measurement noise in my paper-cap centroid, not a teleport; typical glide step ~20 px/frame).

### Reconciliation with the coordinator's audit — substance agrees, numbers differ, and I can say why

I read their audit scripts (`~/workspace/pico-mac/b21-flip-audit.py`, `b21-flip-audit2.py`) and re-ran audit2. Their numbers reproduce exactly from their files — but their "f" numbers are indices into their own `b21-flip/` extraction (1303 band-crop JPGs for a 1301-frame clip), not clip frame numbers, and the mapping drifts: by direct content matching (pill/chip positions within 3 px), their f0153 = my clip n131, their f0140 = my n122, their f0175 = my n149–150, their f0475 = my n405, their f0491 = my n418, their f0502 = my n425. So their flip-1 indices run ~+18–26 ahead of clip frames and their flip-2 indices ~+70–77 ahead — their extraction resampled/duplicated frames (their own output shows runs of identical values: f0140–142 all −82, f0156–159 all +6, f0491–493 all −2 — the same presented frame repeated). Consequences, each verified:

1. **Frame numbers:** cite clip frames (mine), not their "f" numbers. The note's "pill crosses the midpoint at f0143" is, in clip frames, ~n122–126 (flip 1) — the crossing itself is real, the index is extraction-relative.
2. **Settled offsets:** mine are ±92–95 by the shared definition (two independent pill methods agree); theirs are ±82–86. The gap is method: they take the **median** x of red pixels for the chip (vs my mean centroid) and a stricter red threshold (`R>180` vs my `R>150`), and their files are JPEGs (mine PNG). ~7–10 px of method difference on a ~90 px offset; the signs and the slide shapes are what the verdict rests on, and those agree.
3. **Intermediate counts:** flip 1, mine 5–6 frames at |offset| < 50 vs their 13 — theirs is inflated by duplicated frames in their extraction (the +6 ×4 run is one presented frame counted four times). Flip 2, mine 4–5 vs their 5 — agrees. Either way: the slide renders with multiple intermediates in both flips.
4. **"~5.5 distinct-fps render cadence" is wrong for this clip.** My direct extraction: 135 unique md5s out of 182 flip-window frames (26% duplicates, ~74% distinct). The heavy duplication lives in their extraction, not the clip. Their "per-distinct-frame steps (up to 62 px)" does not reproduce as a consecutive-frame step in my track (max 43.5 px pill, 26 px offset, both consistent with the ~20 px/frame glide sampled at the render cadence).

### Chip identity change (not a flip — flagging so it is not mistaken for one)

The red chip is absent for stretches where the label is paper, not red: n155–190 (red px 7; visually the paper "wavefront: checkout" chip right of the pill at n157) and n260–370 in the sparse track (visually pill "03:14:00" + paper "wavefront: checkout" at n300). The chip changes identity between agent steps (red cursor chip ↔ paper frontier label); a red-only tracker goes blind there. Not a defect, not a flip. One unexplained single frame: **n154, the red chip renders 134 px wide (1928 red px vs ~1100 normal, one contiguous run x684–817)** — visually a single "TESTING C2" chip, wider than usual, on the frame before the label swaps to paper. No side change, no pop; mechanism unexplained (a one-frame doubling/widening of the same family as the garble's smear is possible but unproven from one frame). Flagged, not scored.

## 5. TICK MARKS — math exact, test pins it, live result is fixed on the right, improved on the left

- **Math verified by re-derivation.** `tickMarkX` (`RoomUiState.kt:1272–1276`): with `TICK_MARK_Z = −2.209` (`:1524`), `RIBBON_Z_FRONT = −2.05` (`:1460`), `CAMERA_OFFSET_X_M = 0.29` (`:1528`), the mark needs `(labelX + 0.29) × (2.209/2.05) − 0.29` to project to the same screen x as its label — exact, because `atan2` equality reduces to ratio equality for positive denominators. Values reproduce: left −1.23 → −1.3029 (test pins −1.303), right 1.23 → 1.3479 (test pins 1.348). Both still on the rail (−1.45…1.45) ✓.
- **Live (b21-mid.png, measured, not the note's numbers).** Right mark: darkest line-band columns x1988–1990 vs label paper centre 1985 → **~4 px — FIXED.** Left mark: darkest line-band columns x240–243 vs label paper centre 220 → **~21 px — improved from ~70 px in B20, not directly above.** The mark sits just outside the label's right edge. The note's "left mark x~235 vs label centre x~230" does **not** reproduce (mark 241.5, label centre 220). The residual is the harness's off-plane X error differing by depth (mark at z −2.209, label at −2.05) — the same error family as the Y drift (§8). So: model-space fix is correct and complete; the live residual is ~21 px on the left, ~4 px on the right. A model-space fix cannot do better than the harness's own rail-end residual (~10–40 px, as the test's comment states). Visually confirmed in 4× crops: both marks straddle the line directly above their labels' right portion (left) / centre (right).
- **"#" margin — code verified, render is Polish's job.** `CauseMirrorDimmed` gains `padding(start = 8.dp)` (`WarRoomRoom.kt:940–967`, inset at `:948–952`: 16 + 8 = 24 dp, start-only, card height and harness model unchanged). The code change is exactly what the note says it is. (Stale comment still present at `:936–938`: "16dp puts it at 10–12 px" — the claim Loop 12 refuted; the new comment below it corrects the record.)

## 6. GARBLE (9.5 item 1 — the gate): partly met, not met

What Build 21 carries: the `frontierLabelText()` doc comment is rewritten to the corrected finding (`RoomUiState.kt:1309–1330` — cites the Build 16 isolation numbers, the Loop 11 recalibration fit, and names the V-depth experiment as the settling test). `collapsePanelPlacement()` is unchanged (`:1293–1295`: verified branch still `(0, 0.30, −3.0)`), correctly — the fix is conditional on V-depth, and V-depth was **not run** in this loop (no isolation variant in code; the note admits it).

Weighing honestly against the gate as written in Loop 10/12 — "explain the garble mechanism (or prove by construction it cannot recur)":

- **Settled since Loop 12:** identity (the CollapseMirror, content-identified + isolation-proven), position (x fits the verified placement to 12 px; the 79 px y-gap is in-family with the documented drift), and the frontier-label attribution refuted three ways. The `frontierLabelText()` doc correction closes the false-rationale half.
- **Still open:** the doubling mechanism itself. The research names one leading hypothesis (texture minification at z −3.0) and is explicit that it is **not proven** — the autocorrelation test was inconclusive (smear, not a discrete second copy; the clean control shows the same shape), and the SDK re-registration sub-case stays open as unexamined internals. The V-depth experiment is the settling test and it was not run.
- **Verdict on (1): PARTLY MET.** "Partly pinned" is real progress — the identity/position half is closed and the hypothesis is narrowed to one experiment — but it is not the gate. The gate needs the mechanism explained or proven non-recurrent, and the one experiment that settles it was not run. **Is "partly pinned" enough for item (1)? No.** The hide-on-verify already sidesteps the artefact in the shipped build (strip 0 white px in both B21 frames, verified by me), so nothing is broken live — but sidestepping is not explaining, and the Loop 10 gate was written precisely because five loops of sidestepping had not closed it. Item (1) still blocks 9.5; it is now one experiment away from closing.

## 7. STILL OPEN (weigh for 9.5) — all three untouched, verified in code

| Loop 12 open item | Build 21 status |
|---|---|
| Re-roll path unproven/unguarded | **Untouched.** Zero `try`/`catch` in `WarRoomRoom.kt` (grep count 0). `FROM_STORAGE` load at `:257` still used nowhere else and tested nowhere; `create(Bitmap)` diagnosis still comment-only (`:241–245`, `:341–361`). |
| `smoothScrubTo` linear, not eased | **Untouched.** `WarRoomPanel.kt:475–493`: `fraction = elapsed / durationMs`, linear, no easing. |
| Absolute-Y drift (37–59 px) unbounded | **Untouched in number.** Garble-research §8/§10 now explains it *in kind* (off-plane vertical-model error, sign-flipping across z −2.2: cover 73 px below model at z −1.7; stack 37–59 px above at z −2.4/−2.6; mirror 79 px above at z −3.0) — but there is still no refit, no tested drift bound, and no screen-space placement check. The tick-mark left residual (§5, ~21 px) is a live instance of the same off-plane error in x. |

## 8. HOLDS — my pixel measurements on the B21 frames

- **Wash seamless — HOLDS.** R−G adjacent steps, x700–1600: y1665 max|Δ| 5, 0 steps>10, p95 1.0, both frames. Every other step>10 is attributable, not a seam: y1675's 5 steps (x1083–1084, x1120–1122, identical in both frames) are the disc's edges; mid y1685/y1695 steps (x701–720) are the pill/chip edges. Done frame: 0 steps>10 at y1685/1695/1705. Wash profile identical to B19/B20 (R−G 24/58/61/36/9 at x900/1200/1300).
- **Line:** y1685, bright full-width x153–2049 mid / x153–2092 done ✓ (note's numbers reproduced exactly).
- **FAULT:** **145 strict-red px** (R>150, G<90, B<90) in both frames, x1135–1180, y1783–1793, 11 px glyphs. The note's 218 uses a looser threshold; by the strict method B20 also gives 145 — **FAULT is unchanged B20→B21**, not grown. Below the wash, on the line's axis ✓.
- **Strip:** 0 white px in the old strip box (x1053–1137, y1703–1720) in both frames ✓.
- **Disc — overlaps the wash in this boot (boot geometry, not a build defect).** 874 strict-grey px inside the wash rows at the disc's x-range (y1666–1707, x1050–1160); wash top y1666; button-grey present throughout the band at x1095–1110. The note's "disc bottom y1683" does not reproduce exactly under my threshold — the tufted button's lower edge is diffuse, so "bottom" is threshold-dependent — but the direction agrees: the disc overlaps the wash, and the demo video still needs a boot where the timeline is visible AND the disc is clear.
- **Clip opening — the note's correction is confirmed.** Sparse track: pill at REST (2060.5), no red chip, clip n0–80; red chip first appears ~n90. The clip opens on the app's fresh pre-agent state (cursor at REST), not a leftover — force-stop + relaunch cannot remove it, because there is no code path that puts the cursor at 03:12:00 on launch. Recording-discipline item (record after the agent has begun, or trim the first ~5 s), not a build defect.

## 9. What holds 9 / what would push to 9.5 / what would pull it back

- **Why 9 is held:** the flip race — the Loop 12 headline defect — is fixed in code exactly as designed (§3) and verified sliding in the clip with zero far-side frames (§4); the tick marks are fixed on the right and much improved on the left (§5); the "#" margin code and the garble doc correction are as described; the wash/line/FAULT/strip all hold (§8); the test count is exact and the three new tests genuinely pin the race (§2); nothing regressed.
- **Toward 9.5 (in order):** **(1) run the V-depth experiment** — one isolation build slot (done-frame mirror at the mid-run transform), one screenshot. If it confirms minification, apply the conditional fix (keep the mirror at z −2.2, or enlarge its content ~1.4×) and the garble gate closes; that plus the flip fix already landed = two items with (1) first → 9.5. The alternative second item is **(2) prove the re-roll path live** on a different seed, guard the write/load with try/catch plus a fallback (this also settles whether `create(Bitmap)` is genuinely broken). Both are achievable on this architecture; V-depth is the smaller one. The drift half of (3) (refit vertical with anchors below y1800, or document + test the drift bound) remains the third path.
- **What would pull it back to 8.5:** a next-loop change that relies on the harness's absolute placement (x or y) as sole verifier for a tight placement off the calibrated plane (the tick left residual shows the harness still errs ~21 px live at rail ends); a re-roll that ships a wrong/stale wash because the `FROM_STORAGE` path was never proven; a regression of the strip/wash/line fixes; or a new timeline element placed by model at a depth never checked live.

## 10. Corrections to the brief / note numbers (my measurements)

1. **Note §4 flip frame numbers are extraction-relative, not clip frames.** Their f0153 = clip n131, f0140 = n122, f0175 = n149–150, f0475 = n405, f0491 = n418, f0502 = n425 (verified by content matching, pill/chip within 3 px). Their indices run ~+18–26 ahead at flip 1 and ~+70–77 at flip 2 — their extraction resampled/duplicated frames. Cite clip frames.
2. **Settled offsets are ±92–95 px by the shared definition** (dark time-text centroid; paper-cap centroid agrees within 2 px), not the note's ±85 px. Method difference (their median-chip + stricter red threshold + JPEG files), but the note's value does not reproduce under the definition as stated.
3. **Intermediate counts:** flip 1, 5–6 frames at |offset| < 50 (mine) vs 13 (note — inflated by duplicated frames in their extraction: +6 ×4 is one presented frame counted four times). Flip 2, 4–5 vs 5 — agrees.
4. **"~5.5 distinct-fps render cadence" is wrong for this clip.** 135 unique of 182 flip-window frames (26% duplicates, ~74% distinct). The heavy duplication is an artefact of their extraction, not the clip. Max per-frame offset step 23 px (flip 1) / 26 px (flip 2); the note's "up to 62 px" does not reproduce as a consecutive-frame step.
5. **FAULT is 145 strict-red px in both frames** (same method as B20's 145) — unchanged B20→B21, not 218-vs-234. Threshold-dependent, as established; report with the method.
6. **Tick marks:** right mark ~4 px from label centre (fixed); left mark ~21 px (mark x240–243 vs label centre 220) — improved from ~70 px, not "directly above". The note's "left x~235 vs label centre x~230" reproduces on neither number.
7. **Disc bottom "y1683" is threshold-dependent** (button edge diffuse; my strict-grey reads button-grey through the wash band). Overlap confirmed; exact bottom varies with the net.
8. **`RoomUiState.kt:1126–1128` comment ("pill starts left of the midpoint, so +1") is wrong** — the pill starts at REST (right), so `chipSettledSign` initialises to −1. Code right, comment wrong.
9. **`RoomUiState.kt:249` and `:385` comments ("scrub jumps to the axis start") are wrong** — reset/re-roll land at `axisEnd` (`RoomState.kt:40,238`), not the axis start. The `settleChipSide()` calls are still correct.
10. **Clip opening is fresh pre-agent state** (pill at REST, no red chip, n0–80) — the note's correction to the brief's premise is confirmed by my sparse track.

## Caveats

- **"159/159 tests pass" is UNVERIFIED as a run** — I counted 159 `@Test` annotations and read the new/updated ones; no judge executed the suite (§2).
- 0 FATALs / run-to-completion is the coordinator's live-verification report (the parent's own live verification is pending — the Mac went to sleep); no judge had logcat access. The frames show the app alive at mid and done, and the clip runs to FIX VERIFIED.
- VM↔Mac tree sync not independently verified; the APK copy in hand matches the claimed md5 and size.
- Mid-slide offsets rest on pill-x interpolation across the window where the chip covers the pill's text. The pill's measured positions bracket the window and its motion is smooth; linear vs quadratic interpolation moves mid-slide offsets by up to ~16 px (flip 1) — the slide conclusion (multiple intermediates, monotonic crossing, no far-side frames) is robust to that error, but the exact intermediate values are ±10 px, not exact.
- The panel #1-card cut in the done frame (coordinator's reported regression from the 8-row strip) is panel UI, not room content, and the panel is not visible in the room frames — I verified the strip change in code (`WarRoomPanel.kt:696`, `takeLast` removed) but did not independently verify the panel cut. That is for the Innovation/Polish judges, who own the strip's presentation.
- My flip tracker is red-chip-only and goes blind where the label is paper (n155–190, n260–370); those stretches are the agent's label changing between steps, confirmed visually, not flips.

## Files

- `judge-technical.md` (this file)
- `scratch-tech/tech-frames.py`, `tech-frames2.py`, `tech-frames3.py` — wash/line/FAULT/strip/disc measurements on B21 frames
- `scratch-tech/tech-ticks.py`, `tick-left.png`, `tick-right.png` — tick-mark vs label measurements + 4× crops
- `scratch-tech/tech-flip2.py`, `tech-flip3.py`, `tech-flip5.py`, `tech-flip4.py` — pill/chip trackers (flip windows dense, whole clip sparse); outputs `flip-track.txt`, `flip-track2.txt`, `flip-track3.txt`, `flip-whole.txt`
- `scratch-tech/flip-strips.png` — visual contact sheet across both slides (n130/133/135/138/141, n414/417/419/422/425)
- `scratch-tech/anom-n154.png`, `anom-n157.png` — the one-frame red widening + paper-label swap
- `scratch-tech/gap-n300.png` — paper-label phase (pill "03:14:00" + "wavefront: checkout")
- `scratch-tech/f*.png` (clip n100–200, n440–520), `g*.png` (clip n400–440), `s*.png` (every 10th frame) — extracted clip frames used by the trackers
