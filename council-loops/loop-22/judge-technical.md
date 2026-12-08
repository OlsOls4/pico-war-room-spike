# Loop 22 — Technical Implementation judge (Build 28)

**Judge:** Technical Implementation (fresh judge; scored only from the evidence below, not anchored on Loop 20).
**Build judged:** 28 (Loop 21 round). **Score: 9.5 / 10**
**One line:** Both Loop 20 open experiments are now run and the clamp interaction was fixed with unusual rigour; what remains is platform-capped or structurally unprovable, not untested.

## Materials read / viewed

- Loop 21 implementation note, read in full (`council-loops/loop-21/LOOP-21-IMPLEMENTATION-NOTE.md`).
- Loop 20 synthesis, read in full (Loop 20 Technical was 9.0; its 9.5 rule required any two 9.5 items with the V-depth/garble gate first, V-depth not run, re-roll only partly closed, `washGradientBitmap()` untested directly, `smoothScrubTo` linear).
- Frames viewed at 1×: `b28-mid.png`, `b28-done.png` (coordinator) and `b28v-mid.png`, `b28v-done.png` (parent-verified; content-identical, minor translucent-glass variance only — e.g. mid tally ✓10 vs ✓9 across the two captures, a live-timing difference, not a defect).
- Clip frames sampled: `b28-clip-frames/f_001`, `f_010`, `f_020`, `f_030`, `f_040` (5 of 40).

## What I verified in the frames

- **Done-state thumb clamped on the bar end.** In `b28-done.png` the white thumb disc sits at the bar's right end cap, not floating past it as in B27 (centre 2060, 27 px past the ~2033 bar end). The note's live measurement (centre 2024, range 2000–2039) matches what the frame shows. The "03:21:30" tick paper is clear of the disc's white core at 1×.
- **Lit pins mid, unlit done.** In `b28-mid.png` the tied pay-gw + checkout pair renders as two small stacked coral discs below the bar at the incident position; in `b28-done.png` all six pins are frosted with no coral. This is the Item 9 behaviour, visible in pixels, and it matches the note's 495 px coral mask / 0 px done measurement.
- **Trace card fits the shipped incident.** Done frame shows all 8 trace rows (SENSE … CONCLUDED, clocks 03:12:00–03:21:30, non-decreasing) inside the card with the revision pill "82.9 / 10.9 / 6.2 → 87.5 / 11.5 / 1.0" and fix line "error rate 61% → 9% in 90s" verbatim. Frozen content intact: "200 lines → 3 causes", tally ○64 ●119 ●9 ●8, "Deterministic · no LLM · no cloud", Fix Verified · 03:21.
- **Clip glide is continuous in the sampled frames.** f_001: thumb near the axis end, clock 03:21:30, step 1 SENSE. f_010: thumb back at the incident, clock 03:14:02, step 3 TESTED. f_020: thumb travelling forward near the right end, clock 03:21:15, step 6 GRABBED. f_030/f_040: thumb at the clamped done position, clock 03:21:30, all 8 steps, Fix Verified badge. Direction and sequencing are exactly the sweep the clip exists to prove (end → incident → forward → done); no teleport or discontinuity in the sampled frames. Caveat: I sampled 5 of 40 frames, so this is a continuity check, not a per-frame smoothness audit — the note's full-res trajectory (~1936 → ~542 → 2024) is consistent with what I saw.
- **Geometry held.** Ring centre identical mid→done in both frame pairs; bar/line relationship unchanged from B27 by the note's measurement (bar centre 1671.5, line 1671.0). Nothing in the frames contradicts it.

## What moved vs Loop 20's stated basis

Loop 20 held Technical at 9.0 on three specific debits. All three moved:

1. **V-depth experiment — RUN, gate closed in substance.** The mirror at z −2.2 renders clean and single in the done state (one tally strip, one "FIX VERIFIED" chip, no doubling/garble). The literal "0 white px" strip target was not met as written (73 white px), but the note proves with pixel-level evidence that all 73 lie within a 5 px radius of the timeline pin's centre dot at (1103, 1710) — a ~15-level translucent-rendering difference straddling the >200 threshold (same pixel reads [126,127,126] on B27 vs [205,204,202] on B28). The check as specified cannot distinguish mirror doubling from the pin dot; the substance of the check — no doubling at −2.2 — is confirmed. This is honest reporting of a confounded metric, not a waived failure. Gate 1 of Loop 20's 9.5 rule is closed.
2. **Re-roll — RUN live, closed as far as live verification can go.** Seed 1 produced a genuinely new incident (INC-1, 86.0% vs 87.5%, tally ✓49 · ✕2), the agent auto-started on it, and the wash is flat for the new fault span (R-G median 45, 93.6% of lit columns within ±10 of median; wash-band pixels identical between frames, mean|Δ| = 0.00). The try/catch guard + fallback and the pure-function extraction (`washBandColAlpha`, `washBandPixels`, `writeWashBitmap`) are in place with direct unit tests (`washBandProfileIsFlatStep`, `washBandPixelsAreUniformDownHeight`). The remaining gap is real but structural: the fault segment is fixed across seeds, so `LaunchedEffect(faultSegment)` correctly early-returns and no live re-roll can ever exercise the guarded write+load path. The guard is covered by unit tests + inspection only — the maximum achievable by live means, and the note says so plainly instead of claiming a live proof it does not have.
3. **Clamp interaction — the strongest single piece of engineering in this loop.** The thumb clamp (`PLAYHEAD_MAX_X_M = 1.41f` in `playheadX()`, chip following through `playheadChipX()`) created a real interaction with the 03:21:30 tick label, caught by **4 failing TimelineTest tests that were fixed, not waived**. Better still, the fix exposed a harness error: the projection overstates the right tick's right edge by ~28 px, and the team corrected the check against the live-measured box (paper x1961–2010, not projected 1975–2038) while keeping the projected rect where relative clearance is what the model can speak to. The live result (thumb centre 2024, white core clearing the paper by 10 px) matches the frame I viewed. Fixing the test harness against live measurement, rather than tuning the build to a wrong model, is exactly the principled behaviour this criterion rewards.

Plus, all of Loop 20's items 5–6 in full: `RAIL_Y` duplicate-const sync test (`Loop21Test.railYSyncs`, 0.745f), hooks removed and grep-verified 0 hits (`warroom_vdepth|warroom_reroll|vDepthExperiment` in `app/src/main/` and `app/src/test/`, both trees), clean rebuild + retest **210/210, 0 failures** (201 + 9 new Loop21Test), clean APK md5 `dd28481abd47d80cf9a5d0a52306e4f5`, parent pid 14071 alive, 0 FATALs, frozen files untouched. The V-depth-run ring variance (44 px lower coral bbox in the hook boot) is recorded as unexplained rendering variance with the clean build matching B27 exactly — disclosed, not hidden.

## What still holds the score back (why not 10)

- **Re-roll guard unproven live.** The try/catch write+load path has never run on-device. This is structural (no seed changes the fault segment), but it is still an unproven fallback in shipped code. It is the one Loop 21 item that cannot be fully closed as specified.
- **`smoothScrubTo` still linear.** Unchanged from Loop 20; a minor motion-quality debit, not a correctness one.
- **Latent 9-step trace overflow.** Seed 1's agent took 9 steps and row 9 half-clips by the trace card. The shipped 4815 incident has 8 steps and fits, so this is a latent edge in the re-roll path, not a shipped defect — but it was discovered by this loop's own experiment and left unfixed.
- **Thumb rim grazes the tick paper's corner.** White core clears by 10 px, but dark rim pixels resolve at x2012–2018, y1660–1664 inside the paper's x-range (above its top edge). Cosmetic; the disc reads correctly at 1×.
- **Platform caps (not debited heavily, but they bound the ceiling):** no true backdrop blur exists in SDK 6.2.8, and camera movement is impossible (read-only `State<ViewPoint>`, 4-way enum) — the locked-off clip is honest, not a choice. These are SDK facts, not engineering failures.

## Could a Loop 23 build raise Technical?

Only marginally, and only on real work — **9.5 is effectively the ceiling for this build's technical story**:

- **Make the re-roll guard live-provable (+small, only real route):** vary the fault segment per seed in the generator (or add a test-only seed path that changes the 03:14–03:16 window) so a live re-roll actually exercises the guarded write+load path. Without a generator change, no further live work can prove the guard — do not re-run the same experiment expecting a different result.
- **Fix the 9-step trace overflow (+small):** cap the trace card at 8 visible rows with scroll/clamp, or shrink row pitch when step count exceeds 8, so a re-rolled 9-step incident cannot half-clip. This converts a discovered latent edge into a closed item.
- **Ease `smoothScrubTo` (+negligible):** an ease-in-out curve is a one-line change; it would remove the last named Loop 20 debit but moves almost nothing on its own.
- **Do not chase:** true backdrop blur and camera movement are SDK-impossible; the V-depth strip check cannot be made to read 0 white px without moving the timeline pin; re-running the V-depth or re-roll experiments unchanged proves nothing new.

## Verdict

**Technical Implementation: 9.5 / 10.** Build 28 closes Loop 20's two open experiments and handles a real clamp/harness interaction with exemplary rigour; the residuals are a structurally unprovable guard, a latent re-roll edge, linear scrub, and SDK caps.
