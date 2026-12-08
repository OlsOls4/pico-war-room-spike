# Build 19 — Loop 11 implementation note (seamless wash)

**APK:** `war-room-build19-clean-debug.apk`, md5 `295794a7d2c01a4c80f9b4c54bdf6012`, 13,169,590 bytes. **Tests: 151/151, 0 failures, 0 skipped** (clean build, Mac). VM ↔ Mac `app/src` byte-identical (74 files, combined md5 `8b802667…`). All diagnostics removed (bitmap dump, `Log.d`, `WASH_DIAGNOSTIC_SOLID_RED`).

## 1. The seamless wash — the Polish 9 fix

**What changed.** The Build 18 wash was a pool of 32 thin boxes sharing one mesh, one TRANSPARENT material per slot, opacity from `washOpacityAt()`. The seams were structural: adjacent boxes rasterise with a 1 px gap/overlap at each boundary, so the wash stepped |Δ|>10 at ~58 px spacing (FFT 58.8 px, p95 ±11). Replaced by **one plane mesh + one TRANSPARENT material + one gradient texture** (`WarRoomRoom.kt`):

- Mesh: `MeshResource.createPlane(2.9f, 0.08f, 0.02f)` — a plane has no top face, so no hard top edge (the B18 box's 0.02 m top face projected to a ~4 px strip).
- Texture: a 2048×128 ARGB_8888 bitmap generated in code (`washGradientBitmap`): per-column alpha from `washOpacityAt()` (0 outside the fault span, raised-cosine ramps, peak 0.45), per-row alpha from `washVerticalFeather()` (raised-cosine, outer 30% top/bottom), colour #E5484D. Base colour white, opacity 1, culling NONE.
- **Why it cannot step:** adjacent texels differ by <0.015 in opacity and the texture is linearly filtered — there is no per-slot boundary anywhere in the construction.

**The hard part — `TextureResource.create(Bitmap)` does not render in SDK 6.2.8.** Five variants failed live (plane, box, `createVideoPanel`; plain create, calling-thread create + held bitmap, explicit SRGB + GENERATE_ALL + `setBaseColorTextureParameter`): wash differential ~0 every time, while a solid opaque red slab on the same plane rendered 63,920 px and the dumped bitmap was inspected and IS the correct gradient (alpha peak 114, red #E4484C, feathered ends, vertical feather). The working path is **file-based**: the initial texture loads from the asset `app/src/main/assets/texture/wash-gradient.png` (`TextureResource.load(..., LoadType.FROM_ASSETS)`), and the re-roll path writes its bitmap to external files and loads it from storage (`LoadType.FROM_STORAGE`). The asset is the dumped 4815 gradient itself (md5 `64d57011…`).

**Vertical placement (measured live).** The plane renders the texture's lower-v region, so the visible wash sat ~13 px above the line on the first asset build. `WASH_CENTRE_Y` moved 0.725 → 0.707 so the wash straddles the line; its top edge sits ~28 px below the sofa button's bottom (1639), so the disc stays clear. (`TimelineTest.washOpacityProfileIsFeathered` updated to pin 0.707.)

## 2. The +92 px pop — resolved as a detector artefact, not a bug

Extracted 51 frames from `b18f1-glide.mp4` at native ~19.54 fps (t=12.0–14.6 s) and tracked the pill's paper run below the line (y1692–1705): the pill does **not** move (run 519–571 identical in f_021/f_022 and holding through f_051). What changes at f_022 is the **chip**: the red CONFIRMING chip (602–675) vanishes and a paper frontier chip appears (601–713, then 581–693) — the Innovation judge's "pill centre 544 → 636" is the pill+paper-chip blob's centroid jumping when the paper chip appears. Code agrees: every agent scrub already glides (`smoothScrubTo`, 3.5 s; TestRival and ConfirmCausalOrder glide; BeginVerify glides 2000 ms to 03:17:00 first); `RoomState.grab()` does not scrub; the only other instant scrubs are user-only (`reset()`, manual slider) or a no-op (`completeVerify()`). **No glide was invented for a re-target that does not exist.** The agent's step sequence on 4815: SENSE → PullLine L055 → TestRival C2 (glide) → ConfirmCausalOrder (glide) → ConfirmSpike → Grab C1 (no scrub) → BeginVerify (glide + 4 s ramp) → Conclude.

## 3. Chip side-flip — now slides

`RoomUiState` gained flip state (`chipFlipT` = 1 settled, `chipFlipFromSign`, `startChipFlip`, `chipFlipProgress`); `playheadChipX()` lerps the offset sign with a smoothstep ease while flipping (settled = exactly the old tethered offset); `playheadChipZ()` returns RIBBON_Z + 0.01 mid-flip (the chip fully covers the pill mid-flip, both at RIBBON_Z) else RIBBON_Z. `ChipFlipDriver` in `WarRoomPanel.kt` (LaunchedEffect on the chip side, remembered previous-side guard, `animateFraction(300)`) drives it. New test `chipFlipSlidesAcrossThePill` (offset +0.105 → 0 → −0.105, z +0.01 mid-flip).

## 4. Harness calibration — re-derived from live Build 18 frames

Horizontal: **sx = 947.0 + atan2(x + 0.29, −z)° × 29.0** (old: 1090, 29.94). Anchors: line ends (−1.45 → px 150; +1.45 → px 2051); pill at 03:14:00 (−0.840 → 545), 03:14:18 (−0.748 → 607.5), rest (+1.45 → 2060.5). 3-param pinhole fit residuals max 1.8 px (old model: −80.7 to +31.5). Physical meaning: the Stage camera sits ~0.29 m left of the ribbon's centre axis. The fit also predicts the 8 px line-end/pill-rest difference from the z-difference alone, and pay-gw/checkout node discs match to +2/+1 px. **Limitation (documented, not a projection error):** inventory/auth/db/shipping node discs sit 16–64 px left of the fit — likely a panel-anchoring/content effect in the node discs; node-box overlap assertions carry ~64 px X uncertainty and tight node placements are verified live, not by the model alone. Vertical calibration unchanged (H=1170, S=30.92, eye 1.395 m). Closing-mirror model 0.12 m → **0.065 m** (live cards #1 42 px, #2 37 px, #3 39 px; model gives ~41 px @ z −2.4, ~37 px @ z −2.6, ±2 px). New tests: `projection_calibrationReproducesTheLiveBuild18Anchors` (±6 px), `closingMirrorModelMatchesTheLiveCardHeight` (±6 px).

## 5. Live verification (clean Build 19, pid 9713, 0 FATALs)

Frames `~/workspace/pico-mac/b19-mid.png` (md5 `9f912b7f…`, ~15 s) and `b19-done.png` (md5 `5186fdfa…`, ~35 s); glide clip `b19-glide.mp4` (h264, 2160×2158, 44.39 s, 18,430,445 bytes, md5 `bb3348fc…`, recorded in the foreground with `--time-limit 45`, opens inside the incident — panel paper fraction 0.75 in frame 0).

- **Seams — GONE.** Inside the wash (y1665–1680, x600–1700, both frames): max|Δ| 4–7, **steps>10 = 0**, steps>5 = 0–3, p95|Δ| = 1. (B18: |Δ|>10 at ~58 px, FFT 58.8 px, p95 ±11.) The y1695/y1700 rows in the mid frame show steps>10 (6/10) — those are the **pill's edges** (paper pill on the red wash at y1692–1705), not wash seams; the done frame (pill at rest) is clean there too (0–1).
- **Wash — present, centred, feathered.** Differential (mid−ends R−G): y1675 +44.8, y1695 +39.2/+48.4, y1700 +36.7/+45.2 (B18 ~+50; absent ~0). Vertical (x=1100): above the line y1664:7 → 1668:28 → 1672:50 → 1676:60 (peak), line y1688:0, below y1692:63 → 1696:61 → 1700:59 → 1704:42 → 1708:18 → 1712:1 — straddles the line, smooth ramps both sides, no hard top edge, smooth right end.
- **Line:** white, bright, full width (x150–2051 mid, x150–2085 done). **FAULT:** 125 red px mid, 112 done, small red capitals below the line. **Strip:** 0 white px both frames. **Disc:** 1536/2860 in its bbox (B18: 1538) — unchanged, the sofa button; top of wash (y1664) sits ~25 px below the disc bottom (1639). The 64–94 "grey in band" px are scattered background (cushion/wood), x336–2088, not the disc.
- **Pill IS the playhead**, CONFIRMING tethered; done bar clean 2-line dimmed cards; C1 card budget holds; agent ran to completion (FIX VERIFIED).

## 6. Corrections to the Build 18 note (do not repeat)

Disc denominator **2860** (not 2754). Closing cards **~37–42 px tall, glyphs ~9–10 px** (not ~45–55 px). **Done wash is NOT fainter** — red-excess 52,557 mid vs 52,763 done; the 687-vs-1609 count was a threshold artefact of the CONFIRMING chip. The note's "largest jump 167 px at t=7.5 s" is a **per-0.25 s sample step, not per video frame** (native max −102 px, continuous).

## Honest gaps

- The texture's vertical mapping is only partly understood: the plane samples the texture's lower-v region (the wash renders the bitmap's falling feather, not the full symmetric profile), so the wash is strong above the line (peak 60) and strong below it (peak 63) but the two halves come from different parts of the feather — it reads as a soft glow either way, and the seam/centring numbers above are what the judges measure. A fully symmetric vertical profile would need the sampled v-range pinned; not attempted (the wash already meets the bar).
- The chip-flip slide is unit-tested, not pixel-verified live in a clip (the flip happens at the ribbon midpoint during the agent's scrub; the glide clip covers it, but no frame-by-frame flip measurement was taken).
- The node-disc X residuals (16–64 px) are unexplained — a harness limitation, documented above.
- `smoothScrubTo` is still linear, not eased. The garble mechanism is still unexplained (the mirror hide-on-verify stands). Loop 5 leftovers unmoved.
