# Loop 13 — Council Decision Panel (Build 20 → Build 21)

- **Baseline judged:** Build 20, Loop 12 re-score **35.5/40** — Innovation 9.0, Technical 9.0, Polish 9.0, Spatial 8.5 (ceiling, hold — **Spatial is NOT touched by any decision below**).
- **Panel:** three fresh judges (none from Loops 1–12) — Innovation (lead §1), Technical (lead §2, §3), Polish (weighs in §1–§2). Each judged ONLY their own criterion's question.
- **Sources read first:** `loop-12/SYNTHESIS.md`, `judge-innovation.md`, `judge-technical.md`, `judge-polish.md`, `loop-11/LOOP-12-IMPLEMENTATION-NOTE.md`, and the VM source copy at `spike-build/war-room/app/src/main/java/com/pico/warroom/` (read-only; no code changed, nothing built, Mac untouched).
- **Settled facts carried in (not re-litigated):** the 1× legibility question is settled — all 26 mid / 35 done words legible at 1× (Loop 12 Polish §6); the flip's slide *does* render in part (Technical's intermediates f186, f403–413) but the flip still pops twice per crossing via the settled-branch race; the disc overlaps the wash band by ~13–18 px in the f2 boot (boot geometry, not a build defect); the clip opens on the previous run's stale verdict state for ~3 s.
- **Decisions:** §1 **IMPLEMENT (a) full trace strip**; §2 **DOCUMENT-THE-CEILING** (no geometry change); §3 **IMPLEMENT the snapshot fix** for the flip race. Build order for the coordinator: §3 first (smallest, highest leverage), then §1, then §2's documentation only.

---

## 1. INVESTIGATIVE SURFACE — implement (a): the full 8-step trace in the live strip

**Verdict: implement (a) — show the whole agent trace in `AgentLiveStrip`. Reject (b) — live rival-elimination display — for this loop (kept as a possible second surface after (a) lands).**

### Reasoning (Innovation lead)

Loop 12's binding constraint on Innovation is unchanged from Loop 11: "the viewer still never sees the whole reasoning: only 2 of 8 trace rows are above the fold at any moment, and the rival elimination still happens off-screen in text" (Innovation §4). The legibility round made the arc easier to follow; it did not make it longer or more complete.

- **(a) shows the reasoning; (b) shows only an outcome.** The full trace is the sense → test → revise → conclude arc itself — every step's verb, clock, and conclusion, in order. (b) would show that two rivals lost, but not *why* — the why lives in the trace rows (PULLED: "L055 was C3's evidence, not C1's"; TESTED: "C2's evidence is real but weak: 4 lines, and db stayed ok"). A judge watching (a) sees the agent weigh alternatives; a judge watching (b) sees two cards get crossed out and must take the weighing on trust.
- **(a) reuses existing state with zero invention; (b) needs a new predicate.** The strip already reads `ui.agentSteps` (`WarRoomPanel.kt:684–685`); the full trace section already renders every row (`AgentInvestigatorSection`, `WarRoomPanel.kt:575–640`, `AgentTraceRow` `:642–682`). Expanding the strip is a view change over data that exists. (b) has no equivalent existing state: `wavefront.crossed` is **services crossed by time**, not causes eliminated by evidence (`TimeAxis.kt:81,107–114`; `RoomState.kt:119`), while the agent's elimination lives in `testedRivals` plus share drops (`AgentInvestigator.kt:48–49,233–235`). Turning that into a binary "eliminated" per cause needs a threshold somebody invents (tested AND share < 5%?), and the panel's `crossedText` ("crossed N of 6", `RoomUiState.kt:187–188`) counts services, so reusing it for causes would conflate two different things.
- **(a) is the lowest-risk 9.5 lever available; (b) touches the verdict cards.** (a) changes one panel function and zero room entities. (b) needs a new room overlay (strike/✕) on mirrors that move and rescale by placement (`causePlacements`, `RoomUiState.kt:710–758`; `topCausePlacement`, `:783–800`), risks z-fighting and a red ✕ reading as an error on the closing frame, and duplicates the crossed icons `ChainRow` already shows in the panel (`WarRoomPanel.kt:811–831`). The closing #2/#3 are already dimmed with low shares — they already read as eliminated; (b) adds noise to a frame that currently reads clean.
- **(a) is directly what Loop 12's Innovation 9.5 path asked for.** Loop 11/12: "either (a) the full 8-step trace visible, or (b) a live rival-elimination display … either one alone would put 9.5 in reach." (a) is the one that shows the *whole* arc; (b) is the weaker half of the same sentence.

### Exact specification (for the coordinator)

**What it looks like in the room (panel, above the fold):**

- **Location:** `AgentLiveStrip`, `WarRoomPanel.kt:684–708`, called at `:222` in the panel `Column` after the scrub `Slider` — the strip the Loop 12 Innovation judge quoted from the video frames, at ~350 dp from the top, above the fold. No new composable, no new placement, no room entity.
- **Change:** `val steps = ui.agentSteps.takeLast(2)` (`:685`) becomes `val steps = ui.agentSteps` — all rows, in step order. Nothing else in the function changes.
- **Row format (unchanged):** one line per step — `"${step.number}. ${step.clock} ${step.action.name} — ${step.conclusion}"`, 13.sp Ink, `maxLines = 1`, `TextOverflow.Ellipsis`, 1 dp top padding (`:700–706`). Header `"AGENT — LIVE"` 12.sp SignalRed stays (`:693–698`). **The evidence line stays out of the strip** — it lives in the full trace below (`AgentTraceRow`, `WarRoomPanel.kt:642–682`); putting it in the strip would double the height and duplicate the trace.
- **What it shows at each agent step (4815 run):** the strip renders `ui.agentSteps` exactly as the driver appends them (`RoomUiState.kt:75`, `agentStep` `:348–349`; verbs `AgentActionVerb`, `AgentInvestigator.kt:549–552`). It **grows during the run** — 1 row at SENSE, accumulating to all 8 at CONCLUDED — and that accumulation is itself the arc. Observed endpoints from Loop 12 (Innovation §4): mid-run steps 2–3 (PULLED — "L055 was C3's evidence, not C1's. C3 reduced to 1.0%."; TESTED — "C2's evidence is real but weak: 4 lines, and db stayed ok."), done steps 7–8 (VERIFIED — "FIX VERIFIED — CHECKOUT RECOVERING 03:21."; CONCLUDED — "Investigation complete."). **Do NOT hardcode any step text** — the strip reads the live list; the middle rows (steps 4–6, TESTED / SCRUBBED / GRABBED in policy order (b)→(c)→(d)→(e), `AgentInvestigator.kt:130–205`) are whatever the 4815 run produces, up to the 8 observed. Hard cap is `MAX_STEPS = 12` (`AgentInvestigator.kt:40`); the strip must handle 12 rows without layout failure (12 × ~19 px + header ≈ 250 px in the scrolling panel — see risks).
- **Height budget:** 8 rows ≈ 170 px in the panel. The panel scrolls (`verticalScroll`, `WarRoomPanel.kt:143`); the strip grows downward inside it and never touches the room.

**What must NOT change:**

- **Frozen files:** `AgentInvestigator.kt` (agent logic), `TimeAxis.kt`, the bundle — the strip is a pure view over `agentSteps`; no policy, ranking, or evidence text changes.
- **Word budget:** zero room words added. `roomWordCount()` counts room placements only; the strip is panel text, and `roomWordCountUnaffectedByAgentTrace` (`RoomUiStateTest.kt:673–697`) already pins 27 with a full trace present. The counts stay 27 rest / 26 CONFIRMING / 35 verified.
- **C1 card budget:** room `CauseMirror` / `CauseMirrorDimmed` untouched — GRAB + REJECT in mid, ✓48 · ✕2 + evidence line in done.
- **Strip 0:** the collapse mirror stays hidden once verified; the room is untouched, so wash, line, disc, FAULT, and strip are all unaffected by construction.
- **Full trace below:** `AgentInvestigatorSection` stays exactly as is — it is the evidence record; the strip is its mirror, not a replacement (same rule as Loop 7's strip, `WarRoomPanel.kt:216–221`).
- **Recording note (not a code change):** the strip starts empty on a fresh run because `agentSteps` is cleared on reset / re-roll (`RoomUiState.kt:293,376`), but the *closing mirrors* still show the previous run's stale verdict for ~3 s at clip start (Loop 12 Innovation §7). Reset before recording, or cut the first ~3 s — do not "fix" this by touching the strip.

### Risks to the three 9.0s

| Criterion | Risk | Mitigation (in the spec) |
|---|---|---|
| Innovation 9.0 → 9.5 | **Positive, the intended gain.** The missing surface lands; the arc becomes whole on screen. Residual risk: 8 single-line truncated conclusions may still read as fragments if the conclusions alone don't carry the reasoning — but the verbs + clocks + conclusions are the trace's own summary form, and the evidence stays one scroll away in the panel. | None needed beyond the spec; judge on the Build 21 clip. |
| Technical 9.0 | **Near zero.** One function, existing state, no new entities, depths, or drivers. Existing tests still pass (room word count pinned unchanged; no ChipFlip / TimelineTest geometry touched). | If the strip ever needs the evidence line, that is a new decision — not this build. |
| Polish 9.0 | **Low.** 13.sp panel type is already proven legible in the video frames (the Loop 12 judges read the strip from them). The one real risk is panel crowding: 8 rows push the panel's cause cards further down the scroll, out of the visible panel window — but the panel cards are the control UI, not the judged room content, and the room's legibility is untouched. | Keep rows single-line truncated (`maxLines = 1`, Ellipsis); do not raise the strip font size to "match" the room work — panel type and room type are different scales. |
| Spatial 8.5 | **Zero.** No room change of any kind. | — |

---

## 2. GEOMETRY RE-THINK FOR 12 px GLYPHS — DOCUMENT-THE-CEILING (no geometry change)

**Verdict: DOCUMENT-THE-CEILING. Do NOT implement bigger discs, a bigger tie stagger, a moved closing stack, a raised ribbon, or any other geometry change. The 12 px glyph target is not achievable on this geometry, and the attempt would spend the last verifiable clearance to buy comfort the entry no longer needs.**

### Reasoning (Technical lead; Polish concurs on legibility)

**The measured ceiling (Loop 12, all judges, 1× native):**

| Element | Font | Glyphs live | Target |
|---|---|---|---|
| Node names | 24.sp Bold (`WarRoomRoom.kt:812–814`) | 8–9 px | ≥12 px |
| Ticks | 20.sp (`WarRoomRoom.kt:502–515`) | 8–9 px | ≥12 px |
| Closing titles | 28.sp (`WarRoomRoom.kt:936–942`) | 8–9 px | ≥12 px |
| Pill time | 26.sp Bold (`WarRoomRoom.kt:545–547`) | 10–11 px | ≥10 px (MET) |
| FAULT | 26.sp Bold (`WarRoomRoom.kt:528–532`) | 11 px | ≥12 px |
| Closing cards | 28/34.sp, 16 dp padding | 50–55 px tall | ≥60 px |

Px-per-sp is ≈ 0.31 in every boot seen (Technical §8; note §5) — so **12 px glyphs need ≈ 36–40 sp fonts**. That is the arithmetic every option below has to survive.

**Why the disc cannot grow — the tie-stagger cascade (worked, not asserted):**

- The cap is structural, not a font choice. `NODE_DISC_HEIGHT_M = 0.062` (`RoomUiState.kt:1426`) holds the 24.sp name + 8/4 dp padding. The tie step — `STEM_RENDER_TIED_M 0.102 − STEM_RENDER_STANDARD_M 0.027 = 0.075 m` (`RoomUiState.kt:1424–1426`, comment: "the step MUST exceed the disc height … leaves a 0.015 m (≈13 px) gap") — must exceed the disc height plus the gap, or the two tied discs (pay-gw / checkout, same flip time, `checkout.x = −0.84`, `TimeAxisTest.kt:172`) overlap. The tops are pinned at 0.6895 (standard) / 0.6145 (tied) by `nodeDiscHeightGrowsDownwardNotUpward` (`TimelineTest.kt:938–959`), so a taller disc grows **downward only**.
- Scaling the font 24 → ~39.sp (×1.63) takes the disc to **≈ 0.09–0.10 m** and forces the tie step to **0.103–0.113 m** (disc + 0.013 gap), i.e. the tied stem to **0.130–0.140 m** and the tied disc's top down to 0.577–0.587 and its bottom to **0.477–0.497**.
- The tied disc's bottom is the binding clearance, against the closing #1 mirror (`topCausePlacement`, `RoomUiState.kt:783–800`: centre (−1.20, 0.38, −2.4), height 0.087 m, top 0.4235). The tied disc overlaps that card horizontally — checkout spans x −0.924…−0.756 (`nodeDiscWidth`, `TimelineTest.kt:624`: 0.050 + 0.0147 × 8 chars) against the card's x −1.515…−0.885 — so vertical clearance is the *only* separator. By the harness projection (`TimelineTest.kt:570–576`: H = 1170, S = 30.92 px/deg vertical; C = 947, S = 29.0 px/deg horizontal, residuals ≤ 1.8 px horizontal, ≤ 15 px vertical in the calibrated band):

| | Tied-disc bottom (screen y) | Closing #1 top (screen y) | Model gap |
|---|---|---|---|
| Today (disc 0.062 m) | 1818 | 1851 | **33 px** |
| Enlarged (disc 0.098 m) | 1843 | 1851 | **8 px** |

- **8 px is not a clearance, it is noise.** The harness's own calibrated vertical residual is up to 15 px (`TimelineTest.kt:540–543`), and below y1800 — exactly where this clearance sits — the absolute-Y drift is **37–59 px, unclosed** (Technical §6: live card tops sit 37/59 px above the model). Worse, the *live* closing #1 top was measured at **1814** (Technical §6), 37 px above its model 1851 — so the enlarged disc's live gap is ~0–9 px before drift is even counted, and the disc's own live bottom is estimated, not measured (the model disc box, 0.062 m ≈ 45 px by the harness, renders only 18–21 px live — the constant is a conservative model box, so live headroom exists but **cannot be verified pre-live**, and the harness is the only pre-live verifier).
- **The "move the closing stack down" rescue fails on its own terms.** Moving `topCausePlacement` y 0.38 → 0.30 buys ~50 px of model gap (top 1851 → 1901) and the stack #2/#3 y 0.20/0.02 → 0.12/−0.06 puts stack #3's bottom at screen y ≈ 2096 (62 px from the frame bottom, 2158). But the closing cards themselves need the same ~39.sp for 12 px titles — `CauseMirrorDimmed` 28/34.sp → ~39/47.sp grows the card 0.087 → ~0.12 m, consuming ~20 px of the bought clearance and pushing #3's bottom toward ~2115 — and the whole move still rests on model-space clearances below y1800, where the harness drifts 37–59 px. That is the exact failure class the Build 20 FAULT fix round proved live: a model-clear placement (0.054 m, 40 px clear in B19's geometry) landed **on** the wash in a compressed boot, and only a fix round saved it. A coordinated four-constant move (disc + stem + stack + card heights) whose only verifier is a drifting harness, validated in a single boot, is how Technical 9.0 becomes 8.5 — Technical §9 names exactly this ("a next-loop change that relies on the harness's absolute placement as sole verifier for a tight placement below y1800") as the pull-back condition.
- **The other geometries are worse.** Raising `RAIL_Y` (0.72, `RoomUiState.kt:1379`) is blocked twice over: the window's bottom edge leaves ~98 px in the f2 boot (panel 658–1589, line y1687), and moving the wash up drives it into the disc, which already overlaps the wash by 13–18 px in that boot — and per-boot geometry swings ~400 px (line y1291 vs y1687, note §4) make any up-move boot-fragile. Staggering *all* flipped nodes in a cascade grows the total vertical span further (the tied disc is already the lowest element); there is no free band above the line (window occlusion, Loop 6) or below the stack (frame bottom). FAULT is already at its limit too: 26.sp is 11 px, and `FAULT_BELOW_LINE_M = 0.12` (`RoomUiState.kt:1404`) holds only 76 px below the wash with 61 px to the collapse mirror — growing it eats that.

**Why the ceiling costs comfort, not the 9.0 (Polish concurs):** the 12 px targets were set on the assumption that contrast would stay poor ("a 12 px glyph at 1.3:1 is still a pale glyph"). That assumption is now false — node/tick contrast is 3.4–5.1:1 by the audit's median method, 9–14:1 on core strokes (Polish §2), and Loop 12 verified every counted word legible at 1×. The smallest words need a beat of attention rather than reading at a glance; that is a narrow hold, not a failed one. Spending the last verifiable clearance to turn "legible, not effortless" into "effortless" — while risking a visible disc/card collision in the verified frame, the frame the judges scrutinise most — is the wrong trade on every criterion.

### The documented ceiling (carry forward; do not re-propose without a scene rebuild)

- **Ceiling:** on this geometry the largest safe timeline type is 24.sp nodes (8–9 px glyphs), 26.sp pill (10–11 px, target met), 26.sp FAULT (11 px), 28.sp closing titles (8–9 px), closing cards 50–55 px tall. 12 px glyphs need ~36–40.sp and a disc of ~0.09–0.10 m with a tie step of ~0.103–0.113 m; that puts the tied disc's bottom 8 px (model) / ~0 px (live) from the closing #1 mirror's top — below the harness's 15 px residual and inside its 37–59 px drift. **No font bump and no disc/stem/stack move is safe within this architecture.**
- **What would change the ceiling:** a scene rebuild (new ribbon height, new closing-stack home, or a second node row) — which is Spatial's 9-path, already ruled a ceiling hold at 8.5 because it risks the three 9.0s. Do not re-open it from the typography side.
- **Small print for the next loop:** the "#" margin (6–9 px, not the note's 10–12 px — Polish §3.4) and FAULT contrast (2.59:1, below the 3:1 large-text floor — Polish §4) remain the cheap Polish 9.5 items, but neither is a geometry change and neither is decided here.

### Risks (of implementing — which is why the verdict is ceiling, not build)

- **Polish 9.0 → 8.5:** a disc/mirror collision in the verified frame, or a stack pushed to the frame bottom in a compressed boot, is a visible defect in the money frame — worse than small-but-legible type.
- **Technical 9.0 → 8.5:** re-pinning the clearance tests (`TimelineTest.kt:905–932, 993–1031`) to an 8 px model gap the harness cannot certify, and shipping a placement whose only verification is one boot's live frame, repeats the FAULT-round failure class with no fix-round budget left.
- **Innovation / Spatial:** no gain (typography, not concept or space) and no change — but a collision would drag the whole entry's presentation down with it.

---

## 3. FLIP-RACE FIX DESIGN — implement the snapshot fix (hold the previous side)

**Verdict: CONFIRMED — Technical's race mechanism is correct, and the fix is (i) hold the previous side in state until `startChipFlip` runs. Reject (ii) starting the flip synchronously with the side change. Implement exactly as specified below, with the new test.**

### Confirmation of the mechanism (Technical lead)

The race is confirmed in code and in the clip, and the synthesis's reading stands:

- `playheadChipX()` (`RoomUiState.kt:1073–1081`): the settled branch (`chipFlipT >= 1f`) returns the **live** `toSign = if (playheadX() > 0f) -1f else 1f`, recomputed every composition. The moment the pill crosses the midpoint, `toSign` flips — but `chipFlipT` is still 1 (settled from before), because `startChipFlip` has not run yet. So the first recomposition after the crossing draws the chip on the **new** side: the far-side frames f178–180 and f400 (Technical §4).
- Only then does `ChipFlipDriver` (`WarRoomPanel.kt:529–548`) fire: its `LaunchedEffect(side)` runs *after* composition, calls `startChipFlip(fromSign)` (`:539`), which sets `chipFlipT = 0f` (`RoomUiState.kt:1101–1105`), snapping the chip back to the old side — the snap-back frames f181–185, f401–402 — and `animateFraction(CHIP_FLIP_MS)` (`:541`, `:728–739`) drives the slide, which renders progressively (intermediates f186, f187, f189; f403–413).
- The presentation path itself is sound (`version` is `mutableStateOf`, `RoomUiState.kt:34`; `WarRoomRoom` re-runs `update` on it, `WarRoomRoom.kt:139–142`; `placePanel` re-positions on every `update`, `:631–643`). The 700 ms slide spans ~8 presented frames at the clip's ~11.5 distinct fps and its intermediates land on presented frames. **The cadence is not the problem anymore; the ordering is.** Lengthening the slide again (300 → 700 ms changed nothing about the pops) is explicitly ruled out.
- The existing test cannot see the race, as stated: `chipFlipSlidesAcrossThePill` (`TimelineTest.kt:282–308`) calls `startChipFlip` explicitly before asserting anything — it tests the state machine *after* the flip has started, never the composition between the sign change and the flip start. The new test below closes exactly that gap.

### Why (i) and not (ii)

- **(i) Hold the previous side:** the side becomes state, set only by the flip lifecycle. One field, one invariant, no new detection path, no coupling between the scrub driver and the chip driver. The crossing is still detected exactly once, by `ChipFlipDriver`'s existing `LaunchedEffect(side)`.
- **(ii) Start the flip synchronously with the side change:** rejected. The side change is driven by scrub updates (`scrubToFraction`, `RoomUiState.kt:402–411`; `verifyProgress`, `:509`; the agent driver, `WarRoomPanel.kt:364–430`), which would each need crossing detection duplicated into the scrub path — two detectors that can disagree — plus a call into the chip animation from a non-Compose path. More invasive, more surface, same result. (i) achieves the identical ordering guarantee ("`chipFlipT` is effectively 0 before the next presentation shows the new side") by making the *settled* branch unable to show the new side at all.

### Exact state-machine change

**New field** (in `RoomUiState`, beside `chipFlipT` `:1093` and `chipFlipFromSign` `:1097`):

```kotlin
/** The chip offset's sign as last settled (+1 = right, −1 = left).
 *  The ONLY source of the settled side. playheadChipX() never reads
 *  the live playhead side; this changes only in startChipFlip() (to
 *  the flip's target) or settleChipSide() (discontinuous jumps). */
var chipSettledSign by mutableStateOf(1f) // initialised from the live side at construction — see below
    private set
```

**`playheadChipX(text)` (`RoomUiState.kt:1073–1081`) — rewrite the sign computation, keep the magnitude:**

```kotlin
fun playheadChipX(text: String): Float {
    val magnitude = CLOCK_PILL_HALF_M + CHIP_GAP_M + playheadChipHalfWidth(text)
    // NEW: the side is snapshotted state, never the live playhead side.
    // Settled (chipFlipT >= 1) the chip sits on chipSettledSign; in
    // flight it interpolates chipFlipFromSign -> chipSettledSign.
    val sign = if (chipFlipT >= 1f) chipSettledSign else {
        val e = chipFlipT * chipFlipT * (3f - 2f * chipFlipT) // smoothstep, unchanged
        chipFlipFromSign + (chipSettledSign - chipFlipFromSign) * e
    }
    return playheadX() + sign * magnitude
}
```

The live `toSign` expression (`if (playheadX() > 0f) -1f else 1f`) is **deleted from `playheadChipX` entirely** — both the settled branch *and* the interpolation target. The magnitude still uses `playheadX()` (the pill moves; only the side is snapshotted). `playheadChipZ()` (`:1090`, `RIBBON_Z + 0.01f` while `chipFlipT < 1f`) is unchanged — with the fix it cannot fire early, because `chipFlipT` is 1 until the flip starts.

**`startChipFlip` — change of signature and semantics** (`RoomUiState.kt:1101–1105`):

```kotlin
/** Start a chip side-flip toward [toSign] (+1 = right, −1 = left).
 *  Snapshots the chip's CURRENT sign as the from-side (so a flip
 *  started mid-flight begins where the chip visually is, with no
 *  snap), records [toSign] as the settled side, and starts the slide.
 *  Between a midpoint crossing and this call, playheadChipX() keeps
 *  returning the old settled side — that is the race fix. */
fun startChipFlip(toSign: Float) {
    chipFlipFromSign = currentChipSign()
    chipSettledSign = toSign
    chipFlipT = 0f
    bump()
}
```

with a helper (same file, beside it):

```kotlin
/** The offset sign playheadChipX() is using right now: the settled
 *  side when settled, the interpolated sign mid-flight. */
fun currentChipSign(): Float =
    if (chipFlipT >= 1f) chipSettledSign else {
        val e = chipFlipT * chipFlipT * (3f - 2f * chipFlipT)
        chipFlipFromSign + (chipSettledSign - chipFlipFromSign) * e
    }
```

**`ChipFlipDriver` (`WarRoomPanel.kt:529–548`) — one call-site change:**

```kotlin
LaunchedEffect(side) {
    val prev = prevSide
    prevSide = side
    if (prev == null || prev == side) return@LaunchedEffect
    // The chip flipped sides: the target is the side toward the
    // ribbon centre (playheadX > 0 → chip on the left, sign −1).
    // startChipFlip snapshots the current sign as the from-side.
    ui.startChipFlip(if (side) -1f else 1f)
    try {
        animateFraction(CHIP_FLIP_MS) { ui.chipFlipProgress(it) }
    } catch (e: CancellationException) {
        // Rotation / new run: settle on the current side at once.
        ui.chipFlipProgress(1f)
    }
}
```

The driver's `fromSign` derivation (`:535–538`) is deleted; `prevSide` stays (change detection only). The cancellation path is unchanged and now correct by construction: `chipFlipProgress(1f)` settles on `chipSettledSign`, which `startChipFlip` already set to the target.

**Initialisation and discontinuous jumps:**

- Initialise `chipSettledSign` **and** `chipFlipFromSign` from the live side at construction (`if (playheadX() > 0f) -1f else 1f` — the same expression, evaluated once at init, never hardcoded to −1f), with `chipFlipT = 1f`. The first composition is then identical to today's.
- Add `settleChipSide()`: `chipFlipFromSign = chipSettledSign = <live toSign>; chipFlipT = 1f; bump()` — and call it from `reset()` (`RoomUiState.kt:245`) and `rerollIncident()` (`:371`), the two places `scrubTime` jumps discontinuously. This is belt-and-braces (the driver would fire a flip on a side-changing jump anyway), but it guarantees a stale settled side can never survive a detached driver. It is the only addition to those two functions.
- `chipFlipProgress` (`:1108–1111`) is unchanged. `CHIP_FLIP_MS = 700L` (`WarRoomPanel.kt:502`) and `ChipFlipDurationTest` are unchanged — the duration is not the problem and the slide already renders.

**The new invariant (state it in a comment above `playheadChipX`):** *the chip's side is a function of (`chipSettledSign`, `chipFlipFromSign`, `chipFlipT`) only. It changes only in `startChipFlip` or `settleChipSide`. No composition between a midpoint crossing and `startChipFlip` can show the new side; no composition mid-flight can retarget the slide.*

### The test that pins it (new, `TimelineTest.kt`, immediately after `chipFlipSlidesAcrossThePill`, `:282–308`)

The existing test must also be updated to the new `startChipFlip(toSign)` signature (`startChipFlip(fromSign = 1f)` → `startChipFlip(toSign = -1f)` — same flip, right → left; its assertions are unchanged).

```kotlin
@Test
fun chipFlipHoldsOldSideUntilStartChipFlip() {
    // Loop 13 — the settled-branch race (Loop 12 Technical §4):
    // playheadChipX()'s settled branch used to return the LIVE side,
    // so the composition immediately after a midpoint crossing drew
    // the chip on the far side (clip f178, f400) before the driver
    // started the slide. The side is now snapshotted state: scrubbing
    // across the midpoint must NOT move the chip until startChipFlip
    // runs. This test FAILS on the old code (offset flips to −0.1245
    // on the scrub alone) and PASSES on the fix.
    ui.scrubToFraction(0.25f) // pill left of the midpoint
    assertEquals(0.1245f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f)
    ui.scrubToFraction(0.75f) // pill crosses the midpoint; NO startChipFlip call
    assertEquals(0.1245f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f) // still the old side
    assertEquals(RoomUiState.RIBBON_Z, ui.playheadChipZ(), 0.001f) // no premature mid-flip nudge
    ui.startChipFlip(toSign = -1f)
    assertEquals(0.1245f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f) // t=0: still old side
    ui.chipFlipProgress(0.5f)
    assertEquals(0f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f)
    ui.chipFlipProgress(1f)
    assertEquals(-0.1245f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f)
}

@Test
fun chipFlipTargetSurvivesMidFlightRecross() {
    // The interpolation target is snapshotted too: crossing back
    // mid-flight must not retarget the slide live (old code: the
    // live toSign inside the interpolation flipped the target, so
    // the chip slid toward the wrong side).
    ui.scrubToFraction(0.75f)
    assertEquals(-0.1245f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f)
    ui.startChipFlip(toSign = 1f)
    ui.chipFlipProgress(0.5f)
    assertEquals(0f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f)
    ui.scrubToFraction(0.25f) // pill crosses back mid-flight; no new startChipFlip
    assertEquals(0f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f) // still sliding to +1
    ui.chipFlipProgress(1f)
    assertEquals(0.1245f, ui.playheadChipX("CONFIRMING") - ui.playheadX(), 0.001f)
}
```

Notes on the tests: `scrubToFraction` is synchronous (`RoomUiState.kt:402–411` — sets `scrubTime`, `bump()`), so the test reproduces the race window exactly: a composition after a crossing with no `startChipFlip` call is precisely what the clip's far-side frames were. The driver (`ChipFlipDriver`) is Compose-only and has no unit-test double — the test simulates its absence, which is the point. The `0.1245f` magnitude is the existing tethered offset for "CONFIRMING" (`CLOCK_PILL_HALF_M 0.055 + CHIP_GAP_M 0.008 + half-width 0.0615`, `RoomUiState.kt:1468,1470,1056`).

### Risks and verification criteria

- **Risk of the change itself: low.** Three functions touched (`playheadChipX`, `startChipFlip`, the driver call site) plus one field and one settle call in two jump sites. No animation, duration, depth, or placement constant changes. The settled-at-rest behaviour is byte-identical (same offset, same z). The one behavioural change *by design*: a discontinuous jump that used to show the chip sliding from the logical old side now slides from its *visual* current sign — strictly more correct.
- **Residual the fix does NOT close:** a double crossing inside one 700 ms slide (pill crosses, crosses back before the slide lands) now starts the second flip from the chip's current visual position — no snap — but the two `LaunchedEffect` restarts still cancel and restart the animation; the chip will slide back, correctly, just later. That is acceptable and is not the observed bug (the observed crossings are single, seconds apart).
- **Render proof is still pending — do not claim the fix works until the clip shows it.** The race explains the two pops per crossing, but Loop 12's judges disagreed on whether intermediates render at all (Innovation/Polish censuses: 0/279 chip frames mid-transit; Technical: intermediates at f186, f403–413). The fix removes the pops; it does not by itself prove the slide presents. **Build 21 verification criterion:** the Build 21 clip must show ≥ 1 intermediate chip position per flip (offset |x| < 50 px from the pill centre) under a **shared offset definition agreed before judging** (one frame list, one pill-centre method — Loop 12 synthesis's open item), not four independent trackers. If the clip still shows zero intermediates after the race fix, the next loop investigates the presentation path (whether `SpatialView.update` re-runs on `version` bumps at presentation rate) — it does **not** lengthen the slide again and does **not** re-open the duration.
- **Effect on the scores if it lands:** this is the whole distance from Polish 9 to 9.5 (Loop 12 synthesis: "the only motion defect left") and the smallest item on Technical's 9.5 board. If the Build 21 clip shows the slide with no far-side frames, Polish 9.5's item (1) is met and Technical's item (3) is met; combined with §1, Innovation 9.5 is in reach.

---

## Build order and what NOT to do

1. **§3 first** (flip race) — smallest change, highest leverage, unblocks the Polish 9.5 item; run the two new tests plus the updated `chipFlipSlidesAcrossThePill`.
2. **§1 second** (full trace strip) — one function; verify in the Build 21 clip that all 8 rows are visible above the fold at done, and that `roomWordCount()` is still 27 / 26 / 35.
3. **§2 is documentation only** — record the ceiling above in the build note; do not implement any geometry change from it.
4. **Do NOT:** touch Spatial (ceiling 8.5, hold); lengthen `CHIP_FLIP_MS` again; bump any font size as a "quick" legibility win; move `RAIL_Y`, the wash, or the closing stack; hardcode trace text in the strip; add a rival-elimination overlay; change `AgentInvestigator.kt`, `TimeAxis.kt`, or the bundle.
5. **Recording discipline for Build 21 (not code):** record in a boot where the timeline is visible **and** the disc is clear of the wash (B19's geometry had both); reset before recording (or cut the first ~3 s of stale verdict state); judge the flip with the shared offset definition from §3.
