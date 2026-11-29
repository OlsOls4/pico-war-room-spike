# War-Room — Loop 1, Principal Software Engineer (code quality + claims lens)

Snapshot v3, 29 Nov 2026. Reviewed by reading the code, not by re-running the app:
`spike-build/war-room/app/src/main/java/com/pico/warroom/` (`MainActivity.kt`,
`Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`, `Model.kt`, `Json.kt`),
`app/src/main/assets/incident-4815.json`, `app/build.gradle.kts`,
`app/src/main/AndroidManifest.xml`, and the four unit-test files. Test counts were
confirmed two ways: `@Test` grep (14 + 9 + 24 + 8 = 55) and the JUnit XMLs in
`app/build/test-results/testDebugUnitTest/` (29 Nov 2026 14:10:55, 0 failures,
0 errors, 0 skipped in all four suites). The Gradle suite was **not** re-run
here, and the emulator was **not** driven here — anything about on-screen
rendering is code-level, not live-observed.

## (a) Short verdict

**The state layer is honest and unusually well-tested; the spatial layer does
not exist.** The scorer, the time axis, the grab state machine and the reject
path all do what they claim *inside the 2D app*, with exact-value tests to
prove it. But the entry's two load-bearing spatial claims — "grab re-arranges
the room" and "time is a walkable axis" — are, in code, a button in a
`ScrollView` and a `SeekBar` under an icon row. There is not one
`com.pico.spatial.*` import in `main` source, `MainActivity` extends plain
`android.app.Activity`, and the Spatial SDK (BOM 6.2.8, tracking + sense
included) is linked but never called. For a Pico Space Program entry, where
the refined design itself names Spatial (5/10) the deciding weakness, that is
the gap a strong technical judge attacks first — and it is also the
highest-upside fix. Everything else in this report is second-order.

One correction to the brief's "known gaps": the `200 lines → 3 causes`
headline is **present** in this snapshot — `MainActivity.kt:296-300` sets it
from the first frame at 40sp, with `3 causes` in signal red
(`collapseLabelSpanned()`, L162-174). The 29 Nov redesign restored it. (Render
not re-verified live here.)

## (b) Claim-by-claim verification

| # | Claim | Verdict | File/line evidence |
|---|-------|---------|-------------------|
| 1a | Triage: 200 seeded log lines → 3 candidate causes | **VERIFIED** | `Scorer.kt:160` `scoreBundle()` derives C1 79.78 / 82.9%, C2 10.5 / 10.9%, C3 5.93 / 6.2% from the bundle; `ScorerTest.kt:rankingMatchesPythonScorerExactly` asserts those exact values; `collapseAccounting()` (`Scorer.kt:110`) gives kept 64 / duplicate 119 / stale 9 / unrelated 8, summing to 200 (`ScorerTest.kt:collapseAccountingAddsUpTo200`). Bundle is 200 lines / 3 causes / seed 4815 (asset + `ScorerTest.kt:bundleParsesWith200LinesAnd3Causes`). |
| 1b | "AI" triages | **UNSUPPORTED** (wording) | There is no model, no inference, no LLM anywhere in the code. The scorer is a hand-weighted deterministic substring ruleset (`Scorer.kt:46-60` `RULES`, weights L27-37). The app's own footer says it plainly: "Deterministic triage — no cloud calls, no LLM." (`MainActivity.kt:494`). The triage is real; calling it "AI" is not. |
| 1c | …with evidence pinned | **PARTIAL** | Pinned evidence is real in the state layer: `Cause.pinnedEvidence` lists in the bundle are counted only when the line exists *and* matches a support pattern (`Scorer.kt:193` `pinnedMatched`: 48/4/2), and `TimeAxis.livePinned()` (`TimeAxis.kt:123`) filters them by timestamp (49 pinned ids for C1 at end, `TimeAxisTest.kt:livePinnedIsInTimeOrder`). **But** the one evidence line actually displayed on each card is a hard-coded string in the UI, not read from the bundle: `MainActivity.kt:103-107` `curatedEvidence` maps C1/C2/C3 to literal strings, and C1 and C3 display the *identical* L055 line. If the bundle changed, the display would be silently wrong. Also C1 has 49 pinned ids but only 48 support lines — L055 is pinned yet matches no C1 support pattern (its message matches C3's "config drift" pattern instead). |
| 2 | Deterministic scorer derives the correct cause, never hard-codes ground truth | **VERIFIED** (for this bundle; see caveats) | `Model.kt:11-12`: `ground_truth_cause_id` is deliberately not modelled; `IncidentBundle.fromJson()` never reads that key. `ScorerTest.kt:scorerNeverReadsGroundTruth` proves it: flipping the field C1→C3 and deleting it entirely both leave the ranking identical. Two caveats: (i) the answer **is** shipped in the asset — `incident-4815.json:1732` `"ground_truth_cause_id": "C1"` — the parser ignores it, but anyone unzipping the APK can read it; (ii) "derives" is proven on n=1 only. `RULES` is keyed by literal cause ids C1/C2/C3 with incident-specific substrings (`Scorer.kt:46-60`), and `scoreBundle()` throws `error("no scorer rules for cause …")` for any other id (`Scorer.kt:180`). A second incident with different cause ids cannot be scored without a code change. The two perturbation tests (`ScorerTest.kt:neutralisingTimeoutLinesFlipsRanking`, `removingDbPoolEvidenceKeepsTopCause`) prove the scorer *responds to evidence within this bundle* — they do not prove it generalises to a new incident. |
| 3a | Scrubbing filters live evidence counts to lines ≤ scrub time, without changing triage | **VERIFIED** | `TimeAxis.liveSupport/livePinned/liveContradict` (`TimeAxis.kt:119-135`) filter the scorer's own pattern lists by `timestamp <= t`; `RoomState.scrubTo()` (`RoomState.kt:83`) clamps to the axis and touches only the cursor. `TimeAxisTest.kt:liveSupportGrowsAsTheFaultHappens` asserts exact counts (e.g. C1 0 at 03:13:00, 1 at 03:14:07, 24 at 03:14:30, 48 at 03:16:00); `scrubbingDoesNotChangeTheRanking` asserts shares stay 82.9/10.9/6.2 after scrubbing to 03:12:00. UI wiring is real: `SeekBar` listener (`MainActivity.kt:444`) calls `room.scrubTo()` then `updateTimeline()` + `renderCards()`; each card's tally and for/against bar read `room.liveSupport/liveContradict` at the scrub moment. |
| 3b | Scrubbing moves a propagation wavefront; time is a walkable axis | **PARTIAL** | The wavefront state machine is genuine: `flipTimes`/`causalOrder` (`TimeAxis.kt:47-57`) derive pay-gw → checkout → inventory from `service_states`, `stateAt()` (L71) is a step function over bundle snapshots, and the chain row re-colours per scrub (`MainActivity.kt:rebuildChain`). **But** (i) the wavefront moves in 3 discrete jumps, not a sweep: pay-gw and checkout flip in the *same* minute (03:14:00), so `positionFraction` jumps 0 → 2/3 in one frame, and checkout worsening degraded→down at 03:15 moves nothing (`TimeAxisTest.kt:wavefrontCrossesPayGwAndCheckoutInTheSameMinute` documents this); (ii) there is no walkable axis — the "floor timeline" is a 2D `SeekBar`, the "room" is a horizontal icon row, no spatial placement exists (see claim 4); (iii) the crossed-count label is inconsistent with the wavefront: `MainActivity.kt:513-514` prints `"crossed X of ${serviceStatesAtScrub.size}"` — denominator 6 (all services) — so the end state reads "crossed 3 of 6" while the wavefront is 3 of 3 (`positionFraction` 1.0) and the narration says "all recovered". |
| 4a | Grab re-arranges the room around the fix | **PARTIAL** — state **VERIFIED**, spatial **UNSUPPORTED** | State: `RoomState.grab()` (`RoomState.kt:142`) + `arrangement` (L110) derive CENTRE / RECEDED / REJECTED_DIMMED deterministically from (rejected set, grabbed cause); `fixCauseId` is the *ranked* #1, not hard-coded C1 (L44); `fixPanel` is the bundle's fix verbatim or null (L101). 14 `RoomStateTest` tests cover grab, re-grab, decoy grab, release, reset. UI renders in arrangement order with the grabbed card enlarged, green edge, others dimmed/indented (`MainActivity.kt:683-692`). Spatial: **no room exists.** Zero `com.pico.spatial.*` imports in `main` (grep: none); `MainActivity : Activity()` (`MainActivity.kt:75`) is a plain 2D activity; cards are a vertical `LinearLayout` inside a `ScrollView`; "CENTRE" means first in a list and "recede" means `alpha = 0.75f` + 24dp left margin. The Spatial SDK, tracking and sense are linked in `app/build.gradle.kts` but no code calls them (the gradle comment itself says "the collapse UI does not call them yet"). |
| 4b | Only an explicit grab re-arranges, never auto-grab | **VERIFIED** (state layer) | Exactly one call site invokes `room.grab()`: the GRAB button's `OnClickListener` (`MainActivity.kt:848-870`, comment: "only this button calls room.grab()"). No call in `onCreate`, `stageCollapse()`, scrub, or reject paths. `RoomState.grab()` refuses rejected causes, unknown ids, and re-grabs (L142-150). |
| 4c | Grab shows the fix | **PARTIAL** | Works for the original #1: grabbing C1 shows the bundle's fix verbatim (4 steps, "error rate 61% → 9% in 90s", `RoomStateTest.kt:grabC1SelectsTheFix`). **Dead end:** the bundle carries exactly one prepared fix, for the original #1. Grab a decoy → `fixPanel == null` and the card says "No prepared fix for this cause". Worse, reject C1 first, then grab the new #1 (C2) → still no fix (`RoomStateTest.kt:rejectTopCauseThenGrabDecoyHasNoFixPanel`). If a judge's first instinct is to reject the top cause and grab the new leader, the demo's climax shows a shrug. The "61% → 9% in 90s" expected effect is also a bundle string, never verified against anything — the bundle *does* contain recovery snapshots from 03:20 (`TimeAxis.recoveryStart()`), but nothing links the fix to them. |
| 5 | Reject re-ranks via the same scorer | **VERIFIED** | `TriageState.reject()` (`TriageState.kt:37`) adds to the rejected set; `ranking` re-runs the identical `Scorer.scoreBundle(bundle, rejected)` and renormalises shares (`Scorer.kt:160`). Asserted exactly: drop C3 → C1 88.4 / C2 11.6; drop C1 → C2 63.9 / C3 36.1; drop to one → 100% (`ScorerTest.kt:rejectReranksSurvivorsWithRenormalisedShares`, `TriageStateTest.kt:rejectC1PromotesC2ToTop`, `rejectDownToOneCauseGives100Percent`). UI: REJECT button (`MainActivity.kt:879`) → `room.reject()` → `renderCards()` + status line with the new shares. Guardrails are sane: grabbed cause and last surviving cause cannot be rejected (`RoomState.kt:165`, `TriageState.kt:39`). One observed inconsistency (by design, but a judge will notice): after a reject the headline reads "200 lines → 2 causes" while the collapse accounting and stacked bar stay at the original "200 lines → 3 causes" / 64/119/9/8 (`TriageState.kt:collapse` is the full-bundle accounting; `MainActivity.setAccounting()` uses `room.collapse`). |
| 6 | Keyless by design, zero cloud calls by default | **VERIFIED** (source level) | No `INTERNET` permission in `AndroidManifest.xml`; no network/HTTP/LLM imports or dependencies — `app/build.gradle.kts` declares only the Spatial BOM, `androidx.core-ktx`, and JUnit; the bundle is loaded from local assets (`MainActivity.kt:112`); parsing is a hand-written stdlib JSON parser (`Json.kt`). There is no LLM code path at all, so "by default" understates it: it is zero, period. Caveat: the Spatial SDK AARs are closed-source binaries — their runtime network behaviour cannot be audited from source here, and tracking/sense are linked but never called (dead weight in the APK). The airplane-mode cold-start gate cited in `BUILD-CONSTRAINTS.md` was not re-run in this review. |

## (c) Most consequential gap

**There is no spatial implementation.** Claims 3b and 4a — the two claims that
make this a *Space Program* entry rather than a dashboard — have no code
behind their spatial half. A strong technical judge will open the repo (or
just watch the video) and see a flat 2D Android list app: `MainActivity`
extends `android.app.Activity`, zero Spatial SDK calls, grab = a `Button`,
wavefront = an icon row, "room" = a `LinearLayout`. The refined design itself
names the exposure: Spatial 5/10 is the deciding weakness and "Grafana, but
floating" is the genre risk — except this snapshot is not even floating. The
scorer work is genuinely good (exact-value tests, ground-truth-blindness
proven, perturbation tests), but it answers a question the competition is not
asking: the program scores space, and space is currently 0% of the
implementation. The "AI" wording (claim 1b) and the n=1 scorer (claim 2) are
real attacks too, but both are survivable with honest relabelling and a second
incident; a flat app in a spatial competition is not survivable by relabelling.

What closes it: the improvement in (d) — real Spatial panels in the emulator,
with the GRAB button kept as the click fallback (the refined design's own
requirement, §"What still needs proving" #3). Until at least one cause card
exists as a positioned Spatial panel, every spatial sentence in the submission
should be treated as an unproven claim.

## (d) Highest-upside engineering improvement

**Minimal real spatial room: place the three cause cards as Spatial panels
along the time axis in the emulator, driven by the existing state layer.**

- **What:** Keep every state class untouched (`RoomState`/`TimeAxis`/`Scorer`
  already expose everything needed: `arrangement`, `wavefront`, `statesAt`,
  `liveSupport`). Add a spatial scene (Views on the Spatial SDK) in which the
  three cause cards are panels positioned along the time axis in causal order
  (pay-gw → checkout → inventory), each panel's state colour driven by
  `TimeAxis.stateAt(service, scrubTime)`. Scrubbing the existing `SeekBar`
  moves the wavefront *through the panels in space* (colour/state change by
  position, not just an icon row). Grab moves the grabbed panel to centre and
  recedes the others in 3D; the GRAB button stays as the click fallback so
  the demo never depends on a hand/controller grab working in the emulator.
  The 2D `ScrollView` layout remains as the flat fallback for recording
  close-ups.
- **Criterion it moves:** Spatial Experience Design (refined design: 5 → 8
  target; Spatial + Innovation are ~50% of the score). It is the only change
  that attacks the deciding weakness. Second-order: it also makes claims 3b
  and 4a literally true, which is what the technical judge checks.
- **Effort:** ~1–2 days after a half-day API spike. State layer: zero changes
  (already decoupled). UI: one new spatial scene + panel bindings; the
  existing `renderCards()` logic becomes the panel-content builder.
- **Dependencies / risks:** (1) The Spatial SDK Views panel API must be
  confirmed first — no code in this repo calls it, so the spike must prove
  that `com.pico.spatial.ui.*` (already in the BOM) can host the existing
  Views cards as panels and position them in the emulator; if it cannot, this
  improvement is blocked and the entry should be reframed honestly as a 2D
  triage tool, not a spatial room. (2) Emulator input: mouse/keyboard must be
  able to scrub and tap GRAB — the button fallback covers this. Note:
  "emulator does not support SpatialML" (`BUILD-CONSTRAINTS.md`) is about ML,
  not panels — do not conflate the two. (3) The 60s video must still read
  with sound off — keep the on-screen timeline graphic.
- **Observable acceptance conditions (all checkable in the emulator):**
  1. APK launches and three cause panels are visible positioned in 3D space
     (not a flat list) — screenshotable.
  2. Scrubbing the timeline visibly moves the wavefront across the panels in
     order pay-gw → checkout → inventory, with panel colours matching
     `stateAt()` at that scrub time.
  3. Tapping GRAB (button fallback) moves the grabbed panel to centre in 3D
     and recedes the others; the fix panel appears for C1.
  4. All 55 existing unit tests still pass (state layer untouched).
  5. A cold 60s viewing (sound off) still narrates cause → propagation →
     fix, as in the 26 Nov 4/4 re-test.

**Runner-up (do second, not instead):** a second incident bundle proving the
scorer generalises. Note it is *not* a seed re-run: `spike-build/w1/
generate_bundle.py` is a hand-written explicit-line generator hard-coded to
seed 4815 and ground truth C1, and `RULES` is keyed to C1/C2/C3 — so this
needs a second authored incident *plus* generalising the scorer (e.g. moving
per-cause patterns into the bundle) and a re-roll control. ~1 day. It moves
Technical Credibility and defuses the "hand-tuned to one incident" attack, but
it does not touch the Spatial score, which is why it ranks second.

## (e) Verified defects vs opinions

### Verified defects (observed in the code; line-cited above)

1. **No spatial code at all** — zero `com.pico.spatial.*` imports in `main`;
   `MainActivity : Activity()`; tracking/sense linked but never called.
2. **Ground truth shipped in the asset** — `incident-4815.json:1732`
   `"ground_truth_cause_id": "C1"`. The scorer never reads it (proven by
   test), but the answer sits in the APK. Strip it from the shipped asset;
   keep it only in the test copy.
3. **Displayed evidence is hard-coded, not from the bundle** —
   `MainActivity.kt:103-107` `curatedEvidence`; C1 and C3 show the identical
   L055 string. The live *counts* are bundle-derived; the displayed *line*
   is not.
4. **Crossed-count label denominator wrong/misleading** —
   `MainActivity.kt:513-514`: "crossed 3 of 6" at end state vs wavefront
   3 of 3. Should be `causalOrder.size`, not `serviceStatesAtScrub.size`.
5. **Narration strip hidden, contradicting a binding constraint** —
   `MainActivity.kt:425-433` sets it `GONE`, while `BUILD-CONSTRAINTS.md`
   #5 says the narration strip "must always be visible and accurate".
   The string is still computed (`MainActivity.kt:507`), so this is a
   one-visibility-toggle fix.
6. **Fix dead-end after rejecting the top cause** — grab the new #1 after
   rejecting C1 and there is no prepared fix (`RoomState.kt:101`,
   `RoomStateTest.kt:rejectTopCauseThenGrabDecoyHasNoFixPanel`). Same for
   any decoy grab.
7. **Wavefront jumps, doesn't sweep** — 0 → 2/3 in one frame at 03:14:00;
   checkout's degraded→down transition at 03:15 moves nothing
   (`TimeAxis.kt:47-57`, `TimeAxisTest.kt:wavefrontCrosses…`).
8. **Scorer cannot score a new incident without a code change** —
   `RULES` keyed by cause id; unknown id throws (`Scorer.kt:180`).
9. **Two collapse labels diverge after reject** — headline "→ 2 causes"
   vs accounting/bar still "→ 3 causes" / 64/119/9/8 (by design, but
   visibly inconsistent on screen).
10. **C1 pinned/support count mismatch** — 49 pinned ids vs 48 support
    lines (L055 pinned but matches no C1 pattern); the card's evidence
    count row (`+${livePinnedSize - 1}` / `$livePinnedSize`) therefore
    reads "+48 · pin 49" against a ✓48 tally.

### Opinions (judgement, not observed defects)

- Relabel "AI triage" as deterministic triage everywhere in the submission;
  the current wording invites a judge to ask which model, and there is none.
- The "fix verified" ending from the refined design (§"What changed after the
  fix") is absent — but the recovery data to build it already exists in the
  bundle (`service_states` from 03:20); it is a small, high-legibility add
  once the spatial room lands, not a prerequisite for it.
- The single-incident scorer is *honest* (perturbation tests, exact-value
  assertions, ground-truth blindness proven) — its weakness is n=1, not
  dishonesty. A second incident is the right credibility spend after the
  spatial room, not before it.
- Not verified in this review (no emulator run, no Gradle re-run): on-screen
  rendering at 800px height, the airplane-mode cold-start gate, and any
  runtime behaviour of the closed-source Spatial SDK binaries. The 55/55
  claim rests on the 29 Nov 14:10 JUnit XMLs, which I read but did not
  reproduce.
