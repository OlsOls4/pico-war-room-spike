# Loop 12 — Technical judge (Build 20, legibility round)

- **Build judged:** 20 (clean fix-round build), APK md5 `be7aefdedab82ab3ab874a2616eb4712`, 13,286,122 bytes
- **Judge:** fresh (no earlier loop judged). Scoring ONLY Technical Implementation.
- **Method:** read code and tests only — no build, no emulator, no code changes, no SSH to the Mac. Every render claim below is my own pixel measurement (numpy/PIL/scipy) on `b20-mid.png` / `b20-done.png` (2160×2158), my own frame-by-frame pill/chip tracking of all 874 frames of `b20-glide.mp4`, and my own re-derivation of the harness projection and the closing-mirror model in Python. No implementation-note, coordinator, or prior-judge number taken on trust. APK md5-verified by me.
- **Verdict: Technical 9.0/10 — 9/10 IS MET AND HELD.** The legibility round is implemented as described and verified live; the seamless wash holds; the tests grew by exactly the five claimed; the clip opens with the timeline at frame 0; nothing regressed. It does **not** rise to 9.5: the garble is still unexplained (Loop 10's stated gate, now five loops running), the re-roll path is still unproven and unguarded, the harness absolute-Y drift is reproduced unchanged at 37–59 px, and the flip — the headline Loop 11 defect — now renders its slide but still pops, through a race I identify in code (§4). The FAULT fix round is a new instance of the same untested-geometry class of defect (§6).

## Scores

| Criterion | Loop 11 | **Loop 12 (this judge)** |
|---|---|---|
| Technical | 9.0 | **9.0** (held) |

**Carried total: 35.5/40** — Technical 9.0 + Innovation 9.0 + Spatial 8.5 + Polish 9.0 carried at Loop 11 values. Arithmetic: 9.0 + 9.0 + 8.5 + 9.0 = **35.5**. (The other three criteria may move on their own judges' readings; I carry them flat here. One flag for the Polish judge: my §8 confirms the 12 px glyph targets are NOT met at 1× — nodes/ticks/closing titles 8–9 px — which is the evidence the Loop 11 synthesis left open. Whether that moves Polish is that judge's call, not mine.)

## 1. APK and frames — md5 and size verified

`council-loops/loop-11/war-room-build20-clean-debug.apk`: md5 `be7aefdedab82ab3ab874a2616eb4712` ✓, 13,286,122 bytes ✓. Frame md5s: `b20-mid.png` `83974732…` ✓, `b20-done.png` `3bd688ce…` ✓ (both match the note). Clip `b20-glide.mp4` md5 `320782ad…`, 23,047,948 bytes, 44.39 s, **874 frames** (the note does not state a frame count; nominal 19.7 fps). VM↔Mac tree sync not independently verified by me (no SSH to the Mac, per the brief); the APK copy in hand is the claimed build.

## 2. Tests — 156 @Test annotations, pass-as-run UNVERIFIED

Counted **156 `@Test` annotations** (ScorerTest 9, TriageStateTest 8, RoomStateTest 14, TimeAxisTest 24, GeneratorTest 9, RoomSnapshotTest 6, Wave2bTest 9, RoomUiStateTest 31, AgentInvestigatorTest 10, PainterResourceDrawableTest 1, ForAgainstBarTest 6, TimelineTest **28** — up from 24 in Loop 11 — plus the new `ui/ChipFlipDurationTest.kt` with 1). Arithmetic checks: 151 + 4 new TimelineTest guards + 1 ChipFlipDurationTest = 156 ✓, exactly as the note claims.

The four new tests I read and verified pin what the note says — and all four are **model checks** (the harness's projection), not live-frame checks, as the test file itself states (`TimelineTest.kt:934–937`: "All four are model checks… the live frame adjudicates the real clearances"):

- `nodeDiscHeightGrowsDownwardNotUpward` (`:938–959`): disc tops pinned at 0.6895 (standard/hollow) and 0.6145 (tied checkout), tie gap 0.013 m. Matches the note's "~9 px tie gap".
- `pillHeightGrowthIsDownwardLimited` (`:961–971`): asserts `RAIL_Y − 0.02 − 0.6895 ≥ 0.008` (0.0105 ≥ 0.008 ✓ arithmetically). Pins the pill box at 0.11 × 0.04 m.
- `closingMirrorGlyphHeightTracksFontSize` (`:973–991`): stack card ≥48 px at z −2.6. The model gives 48.9 px (§6) — a **0.9 px margin**. The test's own comment admits the audit's ≥60 px target is not met.
- `tickHeightStaysClearOfTheChip` (`:993–1031`): where chip and tick boxes overlap in x, tick top must clear chip bottom by ≥2 px; otherwise horizontal clearance. The 2 px margin is asserted in **model space**, where the harness's own vertical residuals run to ~15 px (Loop 10 anchors) and the stack drift is 37–59 px (§6) — so the test pins the model, not the live clearance. It is safe in this instance only because the model boxes overestimate the live elements (tick box 0.045 m vs live backing ~0.032 m; the note says the live elements clear by ~16 px). The test is sound as a model guard; it cannot adjudicate a live 2 px clearance, and its margin is finer than the harness's proven accuracy. Flagged, not failed.
- `chipFlipDurationSurvivesRenderCadence` (`ChipFlipDurationTest.kt:20–23`): pins `CHIP_FLIP_MS >= 600`. It tests a constant, not the render — the test's own docstring says so ("a unit test cannot see the render cadence, so the Build 20 verification checks the flip frame-by-frame in b20-glide.mp4"). Honest. The clip is the real verification, and I did it (§4).
- Updated pins verified: chip centre-to-centre bound 110→130 px (`TimelineTest.kt:699–707`, justified by the 19-char "wavefront: checkout" tethering ~121 px); closing-mirror model 0.065→0.087 m with expectations 54.0/49.0 ±6 (`:905–932`); tick box height 0.045 m (`:725–732`, `:1014`); word counts re-pinned 31→27 / 30→26 / 35 unchanged (`:456`, `:477`, `:501`); `nodeDiscWidth` rate 0.011→0.0147 m/char (`:624`); chip half-width rate 0.0076→0.0095 m/char (`RoomUiState.kt:1056`).

**The "156/156 pass, 0 failures" claim is UNVERIFIED as a run** — no judge executed the suite; it rests solely on the Mac build record. Same caveat as every prior loop. Say it plainly: the count matches, the run does not. (One arithmetic check I can do: the closing-mirror test expects 54.0/49.0 px; my independent projection gives 54.5/48.9 px — inside its ±6 px tolerance, so the test's expectations are consistent with its own model. That is not a pass.)

## 3. The Build 20 changes — implemented as described, verified in code and live

| Change (note) | Code | Live |
|---|---|---|
| Node name 18→24sp Bold, Ink, opaque Paper; icon 24dp; padding 8/4dp | `WarRoomRoom.kt:812–814` (24.sp, Bold, Ink); `:701`, `:715–719` (PaperPanel, opaque Paper); `RoomUiState.kt:1426` (`NODE_DISC_HEIGHT_M = 0.062`) | Nodes 65×21 / 77×20 / 79×21 / 44×18 / 34×18 / 70×18 px (my comps, §8) — match the coordinator to ±2 px; bold ink on opaque paper confirmed visually |
| Closing-mirror model 0.065→0.087 m; CauseMirrorDimmed 28/34sp, 16dp padding | `WarRoomRoom.kt:936–943` (28/34sp); `TimelineTest.kt:905–932` (0.087 m, 54/49 px) | Live #1 206×53, #2 ~254×50, #3 ~252×49 vs model 54.5/48.9 px — **within 1.5 px** (§6). The first (wrong) 0.087 m pin's correction is real: the model now matches live |
| CauseMirror shrink-to-fit | `WarRoomRoom.kt:848–852` (`width(IntrinsicSize.Max)`) | Mid #2 **301×59 px** (was 802 px) ✓ — shrink-to-fit worked. Mid #3 145×50 ✓ |
| Pill time 20→26sp Bold; half-width 0.045→0.055 m; height unchanged | `WarRoomRoom.kt:545–547` (26.sp, Bold, Ink); `RoomUiState.kt:1468` (`CLOCK_PILL_HALF_M = 0.055`) | Pill "03:14:16" ~80 px wide, 25 px tall; glyphs ~9–11 px (§8) |
| CONFIRMING 20→24sp; chip half-width rate 0.0095 | `WarRoomRoom.kt:575` (24.sp); `RoomUiState.kt:1056` (0.0095/char) | Chip ~90 px wide, white glyphs ~8–9 px; tethered to pill edge, gap ~8–9 px live |
| Tick paper backing + tick marks; TICK_RENDER_DROP 0.03→0.04 m | `WarRoomRoom.kt:502–515` (Paper backing, 20.sp Bold Ink); `:1406` (`TICK_RENDER_DROP = 0.04`); tick-mark boxes 0.002×0.016 m in `initial()` (`:404–414`) | Ticks "03:12" 35×18, "03:21:30" 53×17 px ✓. Tick marks present but thin — the left mark reads as a ~5 px dash above the line, 1.3 px wide, partially washed out by the line's brightness at the crossing (coordinator's reading confirmed visually) |
| FAULT 18→26sp Bold, letterSpacing 2sp, paper halo; FAULT_RENDER_DROP 0.041→0.060 m; FAULT_BELOW_LINE_M 0.054→0.12 m (fix round) | `WarRoomRoom.kt:528–532` (26.sp, Bold, letterSpacing 2.sp, `Shadow(Paper, blurRadius 12f)`); `RoomUiState.kt:1402` (0.060), `:1404` (0.12) | **234 red px** (5 clusters, x1135–1180, y1783–1793, **11 px glyphs**), ~76 px below the wash bottom (y1707) in this boot ✓. Was 112 red px in B19. FAULT is clear of the wash in the delivered build |
| Word count 31→27 / 30→26 / 35 | `TimelineTest.kt:456,477,501` | Not re-counted by hand (test names + the tally deletion in code); the mid #2 mirror has no tally live ✓ |

No Build 20 change touched `RAIL_Y`, the wash plane/texture/centre, or `WASH_HALF_HEIGHT_M` — the audit's vetoes were respected (verified by grep: `RAIL_Y` still 0.72, wash constants unchanged from Loop 11).

## 4. THE FLIP — the slide renders now, but the flip still pops: a race, not a cadence problem

This is the loop's most important technical finding, and it **corrects the implementation note**.

### What the clip shows (my frame-by-frame track, all 874 frames)

I tracked pill and chip centres in every frame (paper/red runs in the pill band, rows y1682–1706 excluding the line). Settled offsets are ±82–83 px for "TESTING C2" (flip 1) and ±88–90 px for the re-target flip (flip 2). Two crossings, same signature at both:

**Flip 1 (pill gliding left, t≈9.0–9.7 s):** chip LEFT (−81.5) through f177 → **RIGHT (+83.0) f178–180** → **LEFT (−63.5) f181–185** → centred (−0.5) f186 → +20.5 f187–188 → +73.0 f189 → +81.5 f190 → +82.5 settled f191+. Visually confirmed: f0170 chip left of pill; f0178 chip right ("03:16:46" + "TESTING C2"); f0181 chip left again ("03:16:30"); f0186 chip centred on the pill, covering it; f0189 chip right ("03:15:17").

**Flip 2 (re-target glide right, t≈20.3–21.0 s):** chip RIGHT (+88.0) through f399 → **LEFT (−88.5) f400** → **RIGHT (+90.0) f401–402** → slide +80.5 f403 → +53.5 f404 → +41.5 f405–406 → +7.0 f407 → −9.0 f408 → −38.5 f409 → −56.5 f410–411 → −78.5 f412 → −87.5 f413 settled left.

### Two corrections to the note

1. **"No intermediate chip position in any recorded frame" is WRONG.** The note's window (t≈8.5–9.3 s) stops at f183 — just before the slide renders. The intermediates are unambiguous: f186 offset −0.5 (chip centred on the pill, covering it — I viewed the frame), f187 +20.5, f189 +73.0; and in flip 2 a full smoothstep progression f403–413 (+80.5 → +53.5 → +41.5 → +7 → −9 → −38.5 → −56.5 → −78.5 → −87.5). The 700 ms slide **does render** as a slide. The note's "five distinct frames" also misreads f181–185 (−63.5) as "fully LEFT": settled is −82.5, so −63.5 is already 19 px into the slide (smoothstep e≈0.11, chipFlipT≈0.2).
2. **But the flip still pops — twice per crossing, before the slide.** At each crossing the chip spends 1–3 presented frames on the FAR side (f178–180, f400), then snaps BACK to the near side (f181–185, f401–402), and only then slides across. A viewer sees: jump across, jump back, slide across. The slide rendering is real progress over Loop 11 (zero intermediates); the pop is not gone, it changed shape.

### The mechanism, in code (the open question from the note, answered)

The note asks "whether the SpatialView update re-runs on chipFlipT-driven version bumps at presentation rate, or the slide's intermediate states are never presented." The answer is: **the update path works — the slide's intermediates ARE presented (f186, f403–413 prove it). The pop comes from a different mechanism: a settled-branch race.**

- `playheadChipX()` (`RoomUiState.kt:1073–1081`): when settled (`chipFlipT >= 1f`) it returns the **live** `toSign` (`if (playheadX() > 0f) -1f else 1f`, recomputed every composition). The moment the pill crosses the midpoint, `toSign` flips — but `chipFlipT` is still 1 (settled from before), because `startChipFlip` has not run yet. So the very first recomposition after the crossing draws the chip on the **new** side. That is the single far-side frame (f178, f400).
- Only then does the driver's `LaunchedEffect(side)` fire (`WarRoomPanel.kt:529–548`): `startChipFlip(fromSign)` sets `chipFlipT = 0f` (`RoomUiState.kt:1101–1105`), snapping the chip back to the OLD side — the snap-back frames (f181–185, f401–402) — and `animateFraction(CHIP_FLIP_MS)` (`:541`, `:728–739`, 16 ms loop, `chipFlipProgress` → `chipFlipT` + `bump()`) drives the slide, which renders progressively.
- The presentation path itself is sound: `version` is `mutableStateOf` (`RoomUiState.kt:34`), `WarRoomRoom` reads it (`WarRoomRoom.kt:139–142`, "SpatialView.update re-runs"), `placePanel` re-positions on every `update` (`:631–643`, `setPosition` every call, `addEntity` once). The 700 ms slide spans ~8 presented frames at the clip's effective ~11.5 distinct fps (510 unique of 874; 364 exact-duplicate consecutive frames, 42% — same duplication class as Loop 11), and the intermediates land on presented frames. The cadence is not the problem anymore; the ordering is.

**Fix (concrete, achievable on this architecture):** make the settled branch not snap to the new side before the animation starts — e.g. hold the previous `toSign` until `startChipFlip` runs (snapshot the side at the crossing inside the state, not recompute it live in `playheadChipX`), or start the flip synchronously with the side change so `chipFlipT` is 0 before the next presentation. Either removes the far-side frame and the snap-back, leaving the slide that already renders. This is a small state-machine fix, not an architecture change — and it is now the single highest-leverage Technical item for the next loop. Until it lands, "the flip slides" must still not be carried as a clean rendered fact: it slides *after* two pops.

The `chipFlipSlidesAcrossThePill` unit test (`TimelineTest.kt:282–308`) tests the state machine only (offset +0.105 → 0 at t=0.5 → −0.105 at t=1) — it cannot see the settled-branch race, because the race is in the composition ordering between `playheadChipX`'s settled branch and the driver's effect launch. No test covers it. A test that would: assert `playheadChipX` does not change sides in the composition immediately following a `playheadX` sign change until `startChipFlip` is called — i.e. pin the pre-animation value, not just the interpolated one.

### Glides (no teleport)

Whole-clip pill track (158 distinct pill states): largest distinct-frame step **110.5 px** (f199, f292 — both at glide-leg boundaries where the run shape also changes, and distinct frames can span 0.2–0.3 s of app time at ~11.5 distinct fps); no 600-px-class jump anywhere; pill range 545–2060.5 px. Both glides are smooth monotonic ramps within their legs. Loop 9's +612 px teleport is gone and stays gone. Clip opens with the timeline on screen at frame 0 (f0001: line luminance mean 208, max 243 at y1687; wash R−G mean 52.2) — the B19 f0–f1 pop wart is gone.

## 5. Wash, line, FAULT, strip, disc — holds, with one correction

- **Wash seamless — HOLDS.** R−G adjacent steps, x600–1700: y1665 max|Δ| 5 / 0 steps>10; y1710 3 / 0, both frames. The larger maxima at y1670 (19), y1675 (29), y1680 (22), y1700 mid (52) are **all** at the disc button's edges (x1080–1125) and the pill/chip edges (x633–640, x725–727) — not wash seams. Away from the disc and the pill/chip, max|Δ| ≤3, steps>10: 0, p95 |Δ| = 1.0. The wash profile at x900/1000/1200/1300 is identical to B19 (R−G 13/40/58/45 above the line, 61/59/36/7 below; top y1667, bottom y1707) — the wash construction is unchanged B19→B20.
- **Line:** y1687, bright runs x150–2051 mid / x150–2093 done ✓ (coordinator's numbers reproduced exactly).
- **FAULT:** 234 red px in both frames, x1135–1180, y1783–1793, 11 px glyphs (5 comps, all h=11) ✓. Wash bottom y1707 → **76 px clear** (the coordinator's "~63 px below the wash bottom (~1720)" uses a looser wash-bottom threshold; by R−G>20 the clearance is 76 px).
- **Strip:** 0 white px in both frames (y1700–1725, x1000–1150) ✓.
- **Disc — CORRECTION to the coordinator's "~12 px clear".** In the judged frames the disc button **overlaps the wash**: the button (darker grey, R~93–156) spans x~1085–1130 down to y~1680, while the wash top is y1667 — the button occludes the wash's upper part (R−G ≈ 0–2 at x1100, y1665–1680, where x900/1200 show 40–59). The button overlaps the wash band by **~13 px** at its x-range; it is not 12 px clear of it. The note's "wash top 1680" appears to be the wash top measured *at the button's x* (where the button occludes it), not the true wash top (y1667, measured away from the button). The old B19 disc bbox holds only 59/2860 strict-grey px in B20 — the button has moved with the boot geometry. Visually it still reads as sofa furniture in front of the wash (confirmed in the clip frames), and the disc is not an app element, so this is not a code regression — but the "disc clear of wash" property the entry held in B18/B19 (28 px, then 20 px) does **not** hold in this boot, and the clearance is boot-dependent. It bears on §6, not on the score by itself.

## 6. Harness — closing-mirror model fixed, absolute-Y drift reproduced, geometry variance assessed

- **Closing-mirror model: FIXED and verified.** The corrected 0.087 m model projects to 54.5 px @ z −2.4 and 48.9 px @ z −2.6 (my independent projection). Live: #1 206×53, #2 ~254×50, #3 ~252×49 — **within 1.5 px**. The note's account (first 0.087 m pin wrong by hand arithmetic, corrected from failing tests) is borne out by the numbers. Loop 11's height finding is closed.
- **Absolute-Y drift: REPRODUCED UNCHANGED.** Live card tops sit above the model's absolute prediction by the same amounts as Loop 11: #1 live top 1814 vs model 1851.4 (**37 px** high); #2 live 1865 vs model 1908.6 (**44 px**); #3 live 1850 vs model 1908.6 (**59 px**). Loop 11 measured 39/59/60 px. The test asserts only heights, never absolute y — so it passes while the absolute placement is off by up to ~60 px, exactly as in Loop 11. No refit, no bound-test, no test added.
- **Does per-boot geometry explain the drift? Only half.** The environment finding is real — I verified it from the probe frames: line y1291 in the first-Build-20 / fix-round-probe boots (`b20-probe1/2/3`, `b20-probe-fresh`, `b20f1-mid`) vs line y1687–1690 after reboot (`b20-probe-reboot`, `b20-mid/done`), a ~400 px shift with the same code, and the panel's screen position moves with it. A harness calibrated in one boot cannot pin absolute positions in another — cross-boot, the drift is explained. **But the Loop 11 drift is within-boot:** B18, B19 and B20-f2 all share the line at y1687, the harness's vertical anchors (y1545–1729) still fit there, and the stack (y1814–1996) still sits 37–59 px high. That is a model extrapolation error below the calibrated band, not boot geometry. The note's "the drift is now partly explained" is accurate only in the cross-boot sense; the within-boot finding stands unclosed.
- **The FAULT fix round is a new instance of the same class — and it proves the gap matters.** The first Build 20 APK landed FAULT ON the wash because `FAULT_BELOW_LINE_M` 0.054 m (40 px clear in B19's geometry) was not enough in the compressed boot geometry (glyph centre 11 px below the wash). No test caught it: the tests assert metres, and the px-per-metre mapping varies per boot. The fix (0.054→0.12 m) is verified only in the f2 boot — in a more compressed boot the margin (76 px clear here) could shrink again, and no test would catch that either. Model-space tests cannot verify screen-space placement when the mapping is per-boot. This is the same untested-geometry class as the Loop 11 drift, now with a live failure-and-fix-round as evidence. It does not pull the score below 9 (the delivered build is correct in its boot, and the fix round is how the process is supposed to work), but it is the reason the drift item cannot be treated as closed by the geometry finding.
- **Node-disc X residuals** (Loop 11: inventory −44, auth −64, db −43, shipping −16) were not re-derived this loop — the node discs are pixel-identical in position to B19 by the same method (my node comps match the coordinator's B20 numbers, and the B19/B20 frames share the line position). The documented limitation stands.

## 7. Loop 11 open items — all untouched, one stale comment partially fixed

| Loop 11 open item | Build 20 status |
|---|---|
| Garble mechanism unexplained (gate for beyond-9) | **Untouched.** `WarRoomRoom.kt:306` still only describes the symptom ("renders as a garbled strip… — proven by isolation"); hide-on-verify still sidesteps it. Five loops running. The cover depth miss (z −1.0) is likewise still without a root cause |
| Re-roll path never executed live, no test | **Untouched.** `LaunchedEffect(faultSegment)` (`:215–249`) unchanged; `FROM_STORAGE` form still used nowhere else and tested nowhere; only `FROM_ASSETS` is proven live |
| No try/catch in `WarRoomRoom.kt` | **Untouched.** Zero `try`/`catch` in the file. Missing asset = no fallback; failed external-files write = likely crash mid-session; silently invalid re-roll texture = swapped in |
| `create(Bitmap)` diagnosis comment-only | **Untouched.** Still only comments (`:222–226, 322–330, 343–350`), with the same unexamined confound (a 0f corner-radius plane rendered nothing in the same build) |
| `smoothScrubTo` linear, not eased | **Untouched** (`WarRoomPanel.kt:484–488`, `fraction = elapsed / durationMs`) |
| Loop 5 leftovers | **Unmoved.** Still exactly 3 generator templates (`IncidentGenerator.kt:39–41`); rotation tests still drive `pauseAgent()`/`cancelVerify()` directly; tap hook unchanged |
| Asset 1 LSB off the generator | **Untouched.** Asset md5 unchanged (`64d57011…`); `#E4484C` vs `#E5484D` |
| Stale comments | **Partially fixed.** `RoomUiState.kt:720–726` now acknowledges the Loop 11 staleness — but it quotes B19's live numbers ("live 37–38 px, top 1856") without B20's (53/50/49 px, tops 1814/1865/1850), so it is stale again in the same place. `WarRoomRoom.kt:64–72` header still says the disc is "20 px clear" of the wash — wrong in this boot (§5). `RoomUiState.kt:1467` (`CLOCK_PILL_HALF_M` comment) says the 26sp text renders "~64 px" and the "model 0.11 m ~71 px" — my measurement is 80–81 px for both the text and the model (0.11 m ≈ 81 px at the pill's depth by the harness's own projection). The model is right; the comment's arithmetic is wrong. All doc nits, not render defects |

## 8. Glyph targets — confirmed NOT met at 1× (evidence for the Polish judge; geometry cap confirmed)

My measurements (ink components + bboxes, 1× native scale): nodes 8–9 px glyphs (pay-gw/checkout/inventory/auth), ticks 8–9 px, closing titles 8–9 px, pill time ~9–11 px, CONFIRMING white glyphs ~8–9 px (median 8), FAULT 11 px, mid-mirror titles ~7–11 px. Closing cards 50–55 px tall (target 60). The coordinator's numbers are reproduced to ±1 px. The 12 px targets are **not met** anywhere except FAULT-adjacent elements — and the note is honest about it. The cause is the geometry cap the audit predicted: px-per-sp ≈ 0.31, so 12 px glyphs need ~36–40 sp fonts, beyond the disc-height cap (0.062 m, tie stagger — the tie gap is 0.013 m ≈ 9 px, pinned by the new test) and the mirror model. This is a Loop 13 geometry re-think (bigger discs / re-stagger), not another font bump — and not an implementation failure in this build. The build did grow the type (+2–4 px), made it bold ink on opaque paper, and raised contrast; it simply cannot reach 12 px inside the current geometry. For Technical, that is a constraint correctly respected (the audit's vetoes were followed), not a defect.

## 9. What holds 9 / what would push beyond / what would pull it back

- **Why 9 is held:** the seamless wash is measured gone and unchanged (§5); the Build 20 changes are implemented as described and verified live (§3); the closing-mirror model is corrected to within ±1.5 px (§6); the test count is exact and the five new tests are on-point (§2); the clip opens on the timeline at frame 0 and both glides are smooth with no teleport (§4); no Loop 11 fix regressed (§5, §7); and the flip's slide now renders in the clip, which is genuine progress on the Loop 11 headline defect (§4).
- **Toward 9.5 (in order):** **(1) explain the garble mechanism** (or prove by construction it cannot recur — e.g. a test that no panel is ever placed at an unverified depth) — still the gating item, five loops running; **(2) prove the re-roll path live** on a different seed, guard the write/load with try/catch plus a fallback (this also settles whether `create(Bitmap)` is genuinely broken); **(3) fix the flip's settled-branch race** (§4 — hold the old side until `startChipFlip` runs, so the slide is the whole flip, not the tail of two pops) and **close or bound-test the harness's absolute-Y drift** (re-fit vertical with anchors below y1800, or document + test the drift bound the way the node-disc X residual is documented — and add a screen-space placement check that survives a boot change, since the FAULT fix round proved model-space tests cannot catch per-boot vertical failures). Any two, with (1) first, would lift this past 9. (3)'s flip half is the smallest item on the board; (1) is still the long pole.
- **What would pull it back to 8.5:** a next-loop change that relies on the harness's absolute placement (x or y) as sole verifier for a tight placement below y1800 or for a node disc; a re-roll that ships a wrong/stale wash because the `FROM_STORAGE` path was never proven; a regression of the strip/disc-clear/wash fixes; or a new timeline element placed by model at a depth never checked live.

## 10. Corrections to the brief / note numbers (my measurements)

1. **Note §2 "no intermediate chip position in any recorded frame" — wrong.** Intermediates exist: flip 1 f186 (−0.5), f187 (+20.5), f189 (+73.0); flip 2 f403–413 (full smoothstep progression). The note's window (t≈8.5–9.3 s) stops just before the slide renders. The slide renders; the pop persists via the settled-branch race (§4).
2. **Note §2 "chip fully LEFT" (f181–185) — imprecise.** Offset −63.5 vs settled −82.5: already 19 px into the slide.
3. **Coordinator "Disc: ~12 px clear of the wash" — wrong in this boot.** The button overlaps the wash by ~13 px at its x-range (button bottom ~y1680, wash top y1667). The note's "wash top 1680" is the wash top at the button's x, where the button occludes it.
4. **Coordinator "FAULT ~63 px below the wash bottom (~1720)"** — by R−G>20 the wash bottom is y1707, so the clearance is 76 px. Same direction, looser threshold.
5. **Note §4 "px-per-sp ~0.31"** — consistent (24sp→8–9 px, 26sp→~11 px, 28sp→8–9 px titles); the "12 px needs ~36–40 sp" arithmetic follows.
6. **`RoomUiState.kt:1467` comment "~64 px text / model 0.11 m ~71 px" — wrong.** Both are ~80–81 px live and by the harness's own projection. The model is right; the comment is not.
7. **Closing-mirror model 54.5/48.9 px** — confirmed against live 53/50/49 px (within 1.5 px). The corrected pin is right.
8. **Clip: 874 frames, 364 exact-duplicate consecutive (42%), 510 unique, ~11.5 distinct fps** (nominal 19.7). Same duplication class as Loop 11.
9. **Mid-frame line gap x639–727 is the red chip**, not the pill — the pill is paper and merges with the line in a bright-pixel detector. (Method note for future judges.)

## Caveats

- **"156/156 tests pass" is UNVERIFIED as a run** — I counted 156 `@Test` annotations and read the five new ones; no judge executed the suite (§2).
- 0 FATALs / run-to-completion is the coordinator's live-verification report (the parent's own live verification is pending — the Mac went to sleep); no judge had logcat access. The frames show the app alive at mid and done, and the clip runs 44.39 s to FIX VERIFIED.
- VM↔Mac tree sync not independently verified; the APK copy in hand matches the claimed md5 and size.
- Glyph heights by ink-component analysis fragment bold glyphs at this size; the reported 8–9 px figures are the full-glyph components (max per glyph) cross-checked against bboxes and the coordinator's numbers, not medians of fragments.
- Pill centres in the clip track use the stadium-sliver paper run (width underestimated ~67 px vs true ~80 px); centres are symmetric and accurate to a few px, which is what the offset signs and the slide progression rest on. The flip verdict also rests on direct visual inspection of f0170/f0178/f0181/f0186/f0189.
- The loop-12 `scratch/` directory is shared with sibling judges (their `clip20/`, `measure1–3.py`, crops); my evidence is in my own prefixed files (`tech-measure*.py`, `clip/`, `track3.py`, `clip/track.json`) and I did not rely on theirs.

## Files

- `judge-technical.md` (this file)
- `scratch/tech-measure1.py` — wash/line/FAULT/strip/disc on B20 + B19 frames
- `scratch/tech-measure2.py` — wash-step attribution, wash top/bottom edges vs x, disc location
- `scratch/tech-measure3.py` — disc-region map, button extent
- `scratch/tech-measure4.py` — paper-component bboxes (nodes/ticks/mirrors/pill zone)
- `scratch/tech-measure5.py` — glyph row-spans, closing-mirror model projection
- `scratch/tech-measure6.py` — glyph heights by ink components, FAULT comps
- `scratch/tech-measure7.py` — probe-frame geometries (line y1291 vs y1687–1690)
- `scratch/track3.py`, `scratch/clip/track.json` — whole-clip pill/chip offset track (874 frames)
- `scratch/clip/f*.jpg` — clip frames cropped to the timeline band (y1560–1900)
- `scratch/tech-pill-mid-crop.png` — mid-frame pill + CONFIRMING chip, 2×
