# Garble root-cause research — Loop 12 (Build 20 code + B13/B14/B15 frames)

**Question:** why does the CollapseMirror render as a garbled/double-printed 94×18 px
strip at (1053–1137, 1703–1719) in the done frame, when it renders clean mid-run?
**Status: PARTLY PINNED.** The *identity* and the *position* of the artefact are now
settled by pixel evidence (it is one artefact, it is the CollapseMirror, the
frontier-label attribution is wrong). The *doubling mechanism itself* is narrowed to
one leading hypothesis with a concrete settling experiment — it is not proven in code
alone. The position half of the mystery shares a root cause with the cover depth miss.

All pixel numbers below are my own measurements on `~/workspace/pico-mac/b13-done.png`,
`b14-done.png`, `b15-done.png`, `b15-mid.png` (2160×2158), re-derived with the Loop 11
harness projection (`TimelineTest.kt:570–575`: `sx = 947 + atan2(x+0.29, −z)° × 29.0`,
`sy = 1170 − atan2(y−1.395, −z)° × 30.92`). No code changed, no builds, no Mac access.

## 1. Verdict up front

| Claim | Verdict |
|---|---|
| The strip and the Loop 7 "garbled pill" are one artefact | **YES** — same size (94×18 px), same centre (~(1095, 1711) vs (1103, 1711)), same done-only presence. |
| The artefact is the CollapseMirror | **YES** — content-identified by eye (see §2) and proven by isolation (see §3). |
| The artefact is / was the frontier label (stale, frozen mid-ramp) | **NO** — refuted three ways (§3, §4). The `RoomUiState.kt:1231–1239` comment is wrong and the Loop 7 fix built on it was a fix for the wrong entity. |
| The strip sits at the mirror's verified placement | **CONSISTENT, within the harness's known off-plane error** — x fits to 12 px, y is 79 px high, which is in-family with the documented drift (§5). It is *not* at the frontier label's slot under the current calibration (§4). |
| The doubling mechanism is pinned | **NO** — narrowed to texture minification at z −3.0 as the leading hypothesis (§6); the exact experiment that settles it is in §7. |
| Shared root cause with the cover depth miss | **YES, for the position/depth half** — one systematic off-plane vertical-model error, sign-flipping across z −2.2 (§8). |

## 2. What the strip actually shows (new pixel evidence)

Upscaling the B14 done-frame strip 8× (nearest-neighbour, so no invented detail) shows
the **collapse row itself, doubled**: `✓ 64 · [copy-icon] 119 · [amber clock] 9 ·
[slash-icon] 8` — the same four icon+number pairs, same values (64/119/9/8), as the
clean mid-run mirror in `b15-mid.png` (upscaled crop: identical row, single, legible).
Each glyph in the strip carries a faint ghost copy offset a few px to the right; the
whole row is smeared/doubled, not blank and not other text.

Measurements on the strip box (B14-done, x1053–1137 × y1703–1719):

- White px (R,G,B > 200): **1151 / 1428** — reproduces the Loop 7 count exactly.
  Median RGB **(225, 221, 213)**, mean (214, 210, 202). Only **25 dark px** (<100):
  the "text" is there but washed to light grey on near-white, i.e. extremely low
  contrast at native scale — that is what "garbled" looks like at 1×.
- B13 vs B14 strip: **byte-identical** (max abs diff 0). The artefact is perfectly
  deterministic across builds — a systematic render effect, not a transient or a
  race that sometimes lands differently.
- B15-mid, same box: **0 white px**, mean RGB (86, 64, 60) — the region is dark
  wash/wood mid-run. The strip exists only in the done frame.
- The mid-run mirror (b15-mid, x1042–1160 × y1900–1917, 119×18 px) shows the same
  row clean and single. Same content, same panel, different depth/state.

Note on judge descriptions: Polish ("glyphs from two lines printed on top of each
other") and Spatial ("#2/#3 texts superimposed") describe *other* garbled regions
(the #2/#3 closing mirrors' floor strips at x1400+, and the small white pill below
the ribbon centre) — not this 94×18 box. The Loop 7 reports conflate at least two
distinct double-print defects under "garbled strip". This file is only about the
94×18 box. The #2/#3 floor-strip overlap is a separate (also real) defect, likely
the same "two panels at nearly the same place" family, but it is not this artefact
and nothing here explains it.

## 3. Isolation already proved the entity — and rules out the frontier label

From the Loop 8 implementation note (Build 16 isolation build, APK
`08e9b369…`, 146/146 tests): three hide-variants, done-state white-px count in the
strip box — clock → 1151 (unchanged), frontier → **1151 (unchanged)**,
collapse → **0**. The flag channel was validated by the clock variant (its diff vs
baseline is exactly the pill region, 444 px), so the two negatives are real.

Consequences:

- The strip's pixels come from the collapse attachment. Hiding the frontier panel
  from launch (placement + attachment both gated, so the entity never exists) leaves
  the strip untouched at 1151 — the strip **cannot** be the frontier label in any
  form: not the live entity, not a stale copy of it, not its texture on another
  entity. (A stale copy needs a live original to go stale from; the variant never
  creates one.)
- The Loop 7 "fix" — `frontierLabelText()` returning null while `fixApplying`
  (`RoomUiState.kt:1231`, `if (fixVerified || fixApplying) return null`) — was built
  on the wrong diagnosis. The Loop 7 judges already recorded that the live frame
  falsifies it (strip persists in B15-done with the label suppressed); the isolation
  result now explains *why* it could never have worked.
- The `RoomUiState.kt:1231–1239` comment ("a stale copy of it froze mid-ramp in every
  closing frame since Build 12 … sits exactly on the label's slot at the ramp's
  03:17:44 point") is **wrong and should be corrected** (see §9). It is the one
  place in the codebase that still asserts the frontier attribution.

## 4. The frontier-slot match was a stale-calibration coincidence

The Loop 8 note's position claim — "its position matches the FRONTIER label's
ramp-midpoint slot (world ≈0.02, 0.72, −2.2 → screen (1094, 1711))" — was computed
with the **Loop 8 horizontal calibration** (centre 1090, no camera offset). Loop 11
recalibrated horizontal from live Build 18 anchors and proved that calibration wrong
by 80–117 px at the pill (`TimelineTest.kt:544–568`: C=947, S=29.0, camera offset
cx=−0.29; the old model put the pill ~80 px left of live).

Recomputed with the current harness:

| World point | Model screen | vs strip centre (1095, 1711) |
|---|---|---|
| Collapse, verified placement (0, 0.30, −3.0) (`RoomUiState.kt:1215`) | (1107, 1790) | Δx −12, Δy −79 |
| Collapse, mid placement (0, 0.40, −2.2) (`:1216`) | (1165, 1922) | Δx −70, Δy −211 |
| Frontier label slot, Loop 8 claim (0.02, 0.72, −2.2) | (1180, 1697) | Δx −85, Δy +14 |
| Frontier chip at the alleged freeze point 03:17:44 (chipX ≈ 0.133, 0.72, −2.2) | (1263, 1697) | Δx −168, Δy +14 |
| Rail centre (0, 0.72, −2.22) | (1163, 1693) | Δx −68, Δy +18 |

(ChipX at 03:17:44: scrub fraction 344/570 = 0.604 → playheadX 0.30 → chip tethered
left by magnitude 0.167 (`RoomUiState.kt:1073–1081` + `CLOCK_PILL_HALF_M` 0.055 +
chip half-width) → 0.133. The verify ramp itself runs 03:17 → 03:21:30
(`beginVerify`, `:492–507`), so 03:17:44 is 44 s into a 270 s ramp, fraction 0.163
of the ramp — not its midpoint; the "mid-ramp" label in the comment is itself off.)

The frontier attribution survives **only** on the y-coordinate (rail height, Δy 14)
and only under the stale x-calibration. Under the current calibration its x is off
by 85–168 px, while the collapse verified placement fits x to 12 px — inside the
harness's own documented node-disc X residuals (16–64 px, `TimelineTest.kt:559–568`).
The "sits exactly on the label's slot" claim does not survive recalibration: any
rail-height artefact inverts through the old model to "the frontier slot", because
the label travels the rail. That is not identification, it is a tautology of the
rail's geometry.

The remaining 79 px y-gap for the collapse placement is addressed in §5.

## 5. Position: consistent with the verified placement, given the harness's error bars

- **Scale fits the verified depth.** Mid-run mirror at z −2.2: 119 px wide (measured
  b15-mid). Strip: 94 px wide. Ratio 0.79; the depth ratio 2.2/3.0 = 0.73. The
  strip is a z −3.0-scale render (Loop 8 note's 92×18 prediction), not a z −2.2
  render (125×25). A frontier chip at z −2.2 would be ~100×25 px — the strip's
  18 px height rules it out.
- **x fits the verified placement** (Δ12 px, §4).
- **y is 79 px above the model** (strip centre 1711 vs model 1790). That is *not* a
  refutation: the harness's vertical model is documented to drift live-above-model
  below its calibrated band (y1545–1729, z −2.2 anchors) — the closing stack sits
  37–59 px high within-boot (Loop 12 Technical §6), and the collapse mirror at
  z −3.0 is deeper than any calibrated anchor, where the error is extrapolated and
  unbounded by any test. 79 px is the same direction, same order, one step further
  out. See §8 for the pattern across depths.
- **The mid-position white in done frames is the verify panel, not evidence the
  mirror stayed.** The done-frame white rows y1866–1905 span ~376 px wide with
  green text at y1877–1887, x923–1281 ("FIX VERIFIED…") — the verify panel's
  box (`verifyPanelPlacement`, `RoomUiState.kt:766–767`: (0, 0.55, −2.0)), which
  covers the old mirror box in screen space (the verify panel at z −2.0 sits
  in front of the mirror's z −2.2, so it would occlude a mirror left behind).
  So the mid-position white proves nothing about the mirror either way: it
  may have moved, or it may sit occluded behind the verify panel — the frames
  cannot tell. What the frames *do* prove is that the strip is not the
  unmoved mid-position render: that would be 119 px wide at y~1908, and the
  strip is 94 px wide at y~1711. The "stale entity never re-positioned" story
  is refuted as an explanation of the *strip*; the mirror's exact disposition
  at its old position is masked, not resolved.

So: the strip is the collapse mirror rendered at (approximately) its verified
placement's scale and x, displaced ~79 px up from the model y — i.e. the entity
*moves* on verify as coded, and the model, not the entity, is wrong about where
that lands. The "wrong position" half of the mystery is a harness error, not a
stale entity.

## 6. Hypothesis scorecard — the doubling mechanism

### (a) Two entities rendering the same text at nearly the same position — RULED OUT (as a second collapse entity)

- One placement: `collapsePanelPlacement()` (`RoomUiState.kt:1214–1216`) returns a
  single `RoomPlacement(COLLAPSE_PANEL_ID, …)` per state. One attachment:
  `AttachmentPanel(id = RoomUiState.COLLAPSE_PANEL_ID) { CollapseMirror(ui) }`
  (`WarRoomRoom.kt:553–557`, gated on `!ui.fixVerified` since Build 16).
- `placePanel` (`WarRoomRoom.kt:640–654`) keys entities by id in `panelEntities`
  (`getOrPut`) and adds to content exactly once per id (`addedIds`). No code path
  creates a second collapse entity, and the stale-removal pass in `update()`
  (`:601–611`) removes by id from the same map.
- Two coincident entities would also render *coincident* (same placement), not
  offset by a few px. A 3–4 px ghost offset would need a second quad at a
  slightly different transform, for which there is no placement in code.
- The one uncloseable sub-case: the attachments lambda re-runs on every
  recomposition (`ui.version` is read at the top of `WarRoomRoom`, `:139–142`),
  and what the SDK does when `AttachmentPanel` is re-declared for an id whose
  entity already exists (re-register? duplicate surface?) is **not visible from
  the VM** — the SDK AARs are in the Gradle cache
  (`com.pico.spatial.* 6.2.8`) but behaviour is not inferable from signatures.
  This stays open as a mechanism only in the weak sense that SDK internals are
  unexamined; there is no positive evidence for it, and the clean mid-run render
  (which goes through the same re-registration path on every version bump)
  argues against it: if re-registration duplicated panels, the mid-run mirror
  would double too.

### (b) A text-rendering issue with the mirror's content — LEADING HYPOTHESIS (minification at z −3.0)

- `CollapseMirror` (`WarRoomRoom.kt:977–1024`): one `Row` of four icon+number
  pairs — 24 dp vector icons (`ic_check_circle`, `ic_copy`, `ic_clock`,
  `ic_slash_circle`) + 20 sp monospace bold numbers — inside `GlassPanel`
  (translucent paper + 8 dp shadow, `:701–719`). Nothing in the content is
  duplicated in code: each pair appears once, each value once
  (`collapse.keptLines/discardedDuplicate/discardedStale/discardedUnrelated`).
- At z −2.2 the row renders 119 px wide, clean and single (b15-mid crop). At
  z −3.0 it renders 94 px wide — a 0.73× minification of the same attachment
  texture. The row's strokes are ~1–2 px in the texture; minified without
  adequate filtering they smear into doubled-looking ghosts. The ghost offset
  is small (~3–4 px at native scale, from the 8× crop) and uniform across the
  row — consistent with a sampling/filtering artefact, not with two panels.
- The separators are not the issue: there are no separator glyphs in the row
  (pairs are spaced by 8 dp padding, `:998`); the "double" is in the icons and
  digits themselves.
- Against it: an ink-mask autocorrelation of the strip's content band shows no
  clean single ghost offset (overlap decays monotonically, then rises slightly
  at shifts 6–8 — but the clean mid-mirror control shows the same shape, so
  that rise is glyph periodicity, e.g. repeated digits, not a ghost). The
  doubling is therefore better described as a *smear* than as a discrete second
  copy at one fixed offset. That weakens "two copies" further and is neutral-to-
  supportive for a filtering smear, but it is not proof: the mask is binary and
  the glyphs are only ~4–6 px tall, so the test is crude.
- **Not proven.** It is the best fit to the visual evidence and to the
  depth-dependence (clean at −2.2, doubled at −3.0), and it is the only
  hypothesis that predicts the doubling tracks depth rather than state. The
  experiment in §7 discriminates it directly.

### (c) Z-fighting / overlap with another panel — RULED OUT (as the doubling cause)

- At the strip's implied transform (~(0, 0.45, −3.0) by the harness, §5) there is
  no coplanar neighbour: the wash plane is at z −2.25 but the sight-line to the
  strip's position passes *below* the wash plane's bottom edge (y 0.667) — the
  mirror is seen under the wash, not through it (verified by ray: camera eye
  1.395 m, ray to (0, 0.30, −3.0) crosses z −2.25 at y ≈ 0.57). So the wash
  cannot double or tint it — and indeed the strip measures near-white
  (225, 221, 213), not wash-pink (~227, 154, 152 expected through 0.45 red).
- Nearest other panels: verify panel (~100 px below on screen), FAULT label
  (~85 px right), closing #2/#3 (x ~1787). None overlaps the strip box.
- The tick-mark boxes are explicitly placed 1 mm proud of the line to avoid
  coplanar faces (`WarRoomRoom.kt:417–424`) — the codebase already avoids
  z-fighting where it matters, and no coplanar pair exists at the strip.
- (The *depth-model* failure behind the cover miss is real — §8 — but it is a
  placement error, not a z-fight, and it does not produce doubled glyphs.)

### (d) Content changing mid-frame — RULED OUT

- The collapse counts are immutable after staging: `ui.collapse` is
  `room.collapse` (`RoomUiState.kt:154`), set at bundle load; the verify ramp
  (`verifyProgress`, `:510–519`) only calls `room.scrubTo` + `bump()`. Nothing
  mutates `keptLines` / `discarded*` during verify, and the strip is
  byte-identical across B13/B14 (and B15 modulo the cover occlusion) — a
  mid-frame race would not reproduce bit-identically across builds and boots.
- The only state change at the transition is the placement itself
  (y 0.40→0.30, z −2.2→−3.0) plus `fixVerified` flipping — which is the depth
  change in (b), not a content change.

## 7. The experiment that settles the doubling

One isolation-build variant, no new code paths beyond the existing hide-hook
pattern (Loop 8 hook: flag file gating placement + attachment):

> **Variant V-depth:** keep the collapse mirror visible in the *done* state
> (i.e. defeat the hide-on-verify gate for this variant only) **and** place it
> at its *mid-run* transform (0, 0.40, −2.2) instead of the verified transform
> (0, 0.30, −3.0). Screenshot the done frame, crop the mirror, compare with
> the B15-mid clean render and the B14 strip.
>
> - **If the done-frame mirror at z −2.2 renders clean and single** → the
>   doubling tracks *depth*, not the verify transition: hypothesis (b)
>   (minification at −3.0) is confirmed. Fix: do not place text panels at
>   z −3.0 — keep the mirror at −2.2 (or enlarge its content ~1.4× so its
>   strokes survive the minification). The hide-on-verify already sidesteps
>   it in the shipped build, so this also closes the gate.
> - **If it still doubles at z −2.2 in the done frame** → the doubling tracks
>   the *verify transition* (state/recomposition), not depth: (b) is out, and
>   the next suspect is the attachments re-registration path (§6a, SDK
>   internals) — the follow-up is a frame capture *during* the 4 s ramp plus
>   a log of attachment entity creation, not more stills.

A cheaper first step, if a build slot is scarce: the same variant but only
changing the *content size* (numbers 20 sp → 28 sp, icons 24 dp → 32 dp) at the
verified z −3.0 placement. Clean render ⇒ resolution/minification confirmed;
still doubled ⇒ duplicate-entity/transition cause. Either variant is one
screenshot; do not run another loop of stills-only judging on this — the
mechanism needs the depth/state separation, which only a variant gives.

## 8. Shared root cause with the cover depth miss (position/depth half) — YES

The cover and the mirror are two measurements of one systematic error: **the
harness's pinhole vertical model is wrong off the calibrated z −2.2 plane, with
error growing with |Δz| and flipping sign across the plane** (live renders
compressed toward the horizon relative to the model):

| Measurement | Depth | Model-vs-live vertical error |
|---|---|---|
| Cover vs disc (Loop 7): cover placed from the model landed 73 px *below* the disc centre | z −1.7 (0.5 m in front of calibration) | live **below** model, 73 px |
| Closing stack (Loop 12 Technical §6): card tops live above model | z −2.4/−2.6 (0.2–0.4 m behind) | live **above** model, 37–59 px |
| Collapse mirror (this file, §5): strip 79 px above model position | z −3.0 (0.8 m behind) | live **above** model, 79 px |

One effect, one sign flip, magnitude growing with distance from the calibrated
plane. That is why the model-based cover placements missed twice (z −1.7, then
z −1.0 — the z −1.0 values were derived from the same broken model) and why the
mirror's "wrong position" is a model error, not a stale entity. The Loop 8
decision to remove the cover after two failed attempts, and to verify placements
live by pixel sampling rather than by the model, remains the right call; the
model should not be used to place anything whose margin is smaller than this
error at its depth, and no test should assert containment/placement at an
off-plane depth from the model alone (the Loop 8 note already removed the
model-based cover containment assertions for exactly this reason).

The *occlusion* half of the cover miss is adjacent but distinct: the z −1.0
cover rendered at the right x/y yet occluded nothing. An opaque quad at the
disc's screen position that does not hide the disc means the disc surface is
*closer than z −1.0* along that ray (or the emulator backdrop is drawn on top
regardless of depth). Either way the app has no depth model of the room itself —
the sofa button's depth is unknown and unmodeled — which is the same family
(unmodeled off-plane depth), different symptom. No experiment in this pass can
separate "button closer than −1.0" from "backdrop drawn on top"; a depth probe
(place an opaque quad at several z values across the disc and record which
occludes it) would.

## 9. Corrections to carry (do not repeat the old claims)

1. **`RoomUiState.kt:1231–1239` (frontierLabelText doc) is wrong.** The strip is
   not a stale frontier label, not frozen mid-ramp, and does not sit "exactly on
   the label's slot". The comment should be rewritten to the collapse-mirror
   finding (or deleted — the `fixApplying` null-guard itself is harmless and can
   stay; its *rationale* is false). The Loop 7 fix it motivated is a fix for the
   wrong entity and should not be cited as strip evidence.
2. **Loop 8 note §5's "position matches the FRONTIER label's ramp-midpoint
   slot"** used the stale Loop 8 horizontal calibration; under the Loop 11
   calibration the match fails by 85–168 px in x (§4). The note's size argument
   (94×18 ≈ z −3.0 scale) and its isolation conclusion stand; the position
   argument does not.
3. **"The strip shows #2/#3 texts" (Loop 7 Spatial) is a different region.**
   The 94×18 box shows the collapse row only (§2). Do not carry the #2/#3
   reading as evidence about this artefact.
4. **"The strip is the mirror failing to move" is refuted — but the mirror's
   exact done-frame disposition at its old position is masked, not resolved.**
   The strip (94 px wide, y~1711) cannot be the unmoved mid-position render
   (119 px wide, y~1908), and the white at the old position in done frames is
   the verify panel (§5), which would occlude a mirror left behind it. So the
   strip is not a stale unmoved copy; whether a second (occluded) copy also
   sits at the old position cannot be told from these frames.
5. **The strip is byte-identical B13→B14** (max abs diff 0) and the mid-position
   white count is identical (1774) — the artefact is deterministic, which is
   consistent with a render/minification effect and inconsistent with a race.

## 10. Related items (noted, not pursued — per brief)

- **Re-roll path** (`WarRoomRoom.kt:215–249`): unchanged since Loop 12 Technical
  §7 — `LaunchedEffect(faultSegment)`, `FROM_STORAGE` form used nowhere else,
  tested nowhere, no try/catch anywhere in `WarRoomRoom.kt`. Still unproven and
  unguarded. The `create(Bitmap)` diagnosis remains comment-only
  (`:222–226, 322–330, 343–350`).
- **Harness absolute-Y drift** (37–59 px at the closing stack, within-boot):
  now *partly explained* — it is the off-plane vertical-model error of §8, not
  a placement bug: the stack sits at z −2.4/−2.6, off the calibrated plane, and
  its drift (live above model, growing with depth) is the same signature as the
  cover (73 px, opposite sign in front of the plane) and the mirror (79 px).
  What is still missing is a refit (anchors below y1800 / at z ≠ −2.2) or a
  documented + tested drift bound — the drift is explained in kind, not bounded
  in number.

## 11. Exact fix — conditional on §7

- **If V-depth confirms minification (b):** in `WarRoomRoom.kt`, do not move the
  collapse mirror to z −3.0 on verify — keep it at z −2.2 (change
  `collapsePanelPlacement()`, `RoomUiState.kt:1214–1216`, verified branch to
  `(0f, 0.30f, -2.2f, 1f)`), or keep the depth and enlarge the content
  (numbers 20 sp → 28 sp, icons 24 dp → 32 dp in `CollapseMirror`,
  `WarRoomRoom.kt:977–1024`) so strokes survive the 0.73× minification. Either
  is a one-line-class change. The current hide-on-verify already sidesteps the
  artefact in the shipped build, so this fix is about closing the gate, not
  about un-breaking the submission.
- **If V-depth refutes (b) (still doubles at −2.2 in done):** do not touch the
  content size — the cause is in the verify-transition/recomposition path and
  the next step is a ramp frame-capture plus SDK attachment-entity logging,
  not a placement tweak.
- **Regardless:** correct the `frontierLabelText()` doc comment
  (`RoomUiState.kt:1231–1239`) — it asserts a falsified mechanism and will
  mislead the next loop.

## Files / evidence

- This file: `council-loops/loop-12/garble-research.md`
- Frames measured: `~/workspace/pico-mac/b13-done.png`, `b14-done.png`,
  `b15-done.png`, `b15-mid.png` (white-px definition R,G,B > 200, as in
  `~/workspace/pico-mac/l8-sample.py:24`)
- Key code cites: `WarRoomRoom.kt:139–142` (version subscription),
  `:553–557` (collapse attachment), `:601–611` (stale-entity pass),
  `:640–654` (placePanel), `:977–1024` (CollapseMirror),
  `:215–249` (re-roll effect); `RoomUiState.kt:1214–1216`
  (collapse placements), `:1231–1239` (frontier doc — wrong),
  `:1073–1081` (chip x), `:766–767` (verify placement);
  `TimelineTest.kt:570–575` (projection), `:544–568` (calibration history)
- Prior records relied on: Loop 7 `judge-technical.md` §6, `judge-spatial.md`
  §6, `judge-polish.md` §6, `SYNTHESIS.md` §§44/47; Loop 8 implementation note
  §5 + isolation results; Loop 12 `judge-technical.md` §§7/9, `SYNTHESIS.md`
  §"Technical — 9.5 not met"
