# Loop 2 — Judge (Technical Credibility lens) — 29 Nov 2026

Fresh judge; did not judge Loop 1. Scored the current build (Waves 1 + 2a + 2b,
APK md5 `e16e64b18e9911007d30706b47696c43`) from code, implementation notes and
test evidence only. **No fresh emulator screenshots exist** — the only screenshot
(`~/workspace/pico-mac/triage-v3.png`) is the pre-wave v3 UI — so every new
feature below is scored from its implementation, not from seeing it run. The
parent is verifying the new features live separately.

## Scorecard

| Criterion | Loop 1 | Loop 2 (this judge) |
|---|---|---|
| Innovation & Creativity | 6 | **7** |
| Spatial Experience Design | 4–5 | **4** |
| Technical Implementation | 6–7 | **8** |
| Polish & Presentation | 6–7 | **7** |
| **Total /40** | **23–25** | **26** |

Stopping condition (9/10 everywhere) NOT met on any criterion.

## Technical Implementation — 8/10 (primary lens)

The Loop 1 verdict — "Technical 9 is a design score, not an artifact score" —
is now mostly answered, but not fully. The scorer is genuinely general for
v1.1 bundles: `Scorer.kt` holds no per-cause-id table (I grepped; `RULES` is
gone), scoring reads `supportPatterns`/`contradictPatterns` from the bundle,
unknown cause ids score at the floor instead of crashing via `error()`, and
`IncidentGenerator` (seeded `Random`, 3 templates) produces a different correct
#1 per seed (seed 1 → C1 86.0%, seed 2 → C2 69.5%) with a 39.4pp minimum decoy
margin over 20 seeds and 4815 parity exact (C1 79.78/82.9%, C3 5.93/6.2%).
Pull-the-pin is real engineering, not a UI trick: `scoreBundle` gains
`excludedLineIds`, the line is removed from the scorer's whole view including
the error-rate spike (the narrow support-only reading demonstrably fails to
reproduce the flip — C1 stays #1 at 76.2%), and the acceptance numbers
reproduce exactly (L055 pull → C3 0.93/1.0%; gateway pull → C2 #1 at 91.3%).
`RoomSnapshot` round-trips rejects, grab, scrub time and exclusions, and
`expectedEffect` is computed from generated lines and labelled "(forecast)".
79/79 tests pass — but only via direct JUnitCore; the canonical Gradle
`testDebugUnitTest` has now wedged on VM infrastructure in all three waves,
which is itself a verification gap.

What keeps it below 9: (1) the demo incident still scores through a
hard-coded table — `LEGACY_V1_PATTERNS` in `Model.kt:111` is the old
`RULES` map moved, not deleted, and the frozen 4815 bundle (v1.0) depends on
it; (2) the L055 star-witness flaw is unrepaired on 4815 (see below);
(3) no canonical Gradle green run and no live verification of the new UI
paths; (4) mid-verify rotation restores scrub position but loses the
end-frame. To reach 9: migrate `incident-4815.json` itself to v1.1 (patterns
in the bundle, curated line fixed), delete the shim, and get one quiet-window
canonical Gradle green plus a live emulator pass over re-roll, pull-the-pin
and fix-verify.

## Innovation & Creativity — 7/10

Two genuinely new mechanics land: re-roll (a fresh incident with a different
correct cause on the second tap — seed 2 → C2) and pull-the-pin (live
interrogation of the verdict with the ranking re-computed on screen, a move
few triage demos offer). The collapse-as-process staging and the
fix-verified ending close the demo loop that Loop 1 found missing. But the
spatial half of the innovation — the wavefront, the room re-arranging around
the fix — is still design-only (Wave 3 not attempted), re-roll covers only
3 of the design's 5 templates, and there is still no model anywhere in the
app, so the "AI" in "AI triages" remains a deterministic scorer. To reach 9:
land the spatial room + wavefront, add a fourth/fifth fault template, and
either integrate a real model layer or stop claiming AI triage in the pitch.

## Spatial Experience Design — 4/10

Unchanged since Loop 1, because nothing spatial was built in Waves 1/2a/2b:
zero `com.pico.spatial.*` imports, `MainActivity` still extends plain
`android.app.Activity`, the "room" is still a reordered list and the
"walkable axis" still a flat SeekBar. The state layer the spatial room
would drive (`arrangement`, `wavefront`, `stateAt`) is untouched. To reach 9:
Rank 5 must land — three cause cards as Spatial panels along the time axis,
services on an arc, the scrub sweeping a visible green→amber→red boundary —
and pass the shuffle test (randomised layout must destroy the argument).

## Polish & Presentation — 7/10

Real gains in the artifact: the demo now ends on "FIX VERIFIED — CHECKOUT
RECOVERING 03:21" instead of stopping at fix selection; the collapse is a
~6s staged sequence (200→87→31→3, real log strips, 64/119/9/8 accounting);
the "1 causes" grammar bug is fixed at source, chain labels read in full
("pay-gw / checkout / inventory"), the C2 self-contradiction is fixed, and
state survives config change. But none of this has been seen on screen —
no fresh screenshots, no 60s video cut yet — and the black ActionBar band
is not addressed in any wave note. To reach 9: a clean 60s video cut landing
on the new build, the ActionBar themed away, and the mid-verify rotation
gap closed so the end-frame survives.

## Verification answers (from the artifacts)

- **(a) Is the scorer genuinely general?** Yes for v1.1 bundles, no for the
  shipped demo. `Scorer.kt` has no cause-id-keyed table and derives
  everything from bundle patterns; unknown ids floor at 0.5, never crash.
  But `LEGACY_V1_PATTERNS` (`Model.kt:111–125`) is the old `RULES` map
  relocated, and incident-4815 — the incident every judge sees first —
  still scores through it. The generator's per-template pattern specs are
  legitimate (they author the bundle; the scorer never sees them).
- **(b) Is "AI triages" supported?** No. Still a deterministic substring
  scorer (weights, sqrt support, spike attribution) with no model; the
  app's own footer is honest about it (`MainActivity.kt:728`:
  "Deterministic triage — no cloud calls, no LLM"). The pitch/description
  must not claim LLM or AI triage; the Agentic Workflow lane is about an
  AI agent *building* the project, not in-app AI.
- **(c) Does the L055 flaw still exist on 4815?** Yes, on the default
  incident. I read the bundle: L055 ("config drift detected:
  `connect_timeout=30s`…") contains `connect_timeout` (underscore), which
  does not match C1's pattern "connect timeout" (space); it matches C3's
  "config drift" and "finished;". C1's pinned list still contains L055
  (48 of 49 pinned match; L055 is the one that doesn't), and
  `MainActivity.kt:176–178` still displays the identical L055 string as
  the curated star-witness line on both the C1 and C3 cards. Fixed only
  for generated incidents, where `pinnedIds` is computed from
  pattern-matching lines (`IncidentGenerator.kt:434–435`). The frozen
  bundle and its curated lines were never touched.
- **(d) Is ground truth truly never read by the scorer?** Yes. No
  `groundTruth` reference exists in `Scorer.kt`; the field is stored in
  `Model.kt` and set by the generator only. `GeneratorTest` flips/deletes
  it (including in serialised JSON) with the ranking identical, and the
  JSON round-trip preserves the bundle exactly.

## Flags / cannot-verify

- No emulator evidence for: collapse timing on screen, pull-the-pin tap
  behaviour and struck-through rendering, NEW INCIDENT button placement,
  fix-verified teal transition, rotation after a pull or re-roll.
- Canonical Gradle `testDebugUnitTest` has never completed (3 waves);
  79/79 is JUnitCore over Gradle-compiled classes, 2.2s. Needs one quiet
  run before the score is treated as fully verified.
- DB-template seeds floor the deploy decoy at 0.4% (score 0.5) — that
  decoy is ruled out, not beaten; the 39.4pp minimum margin is against
  the upstream decoy, not all decoys.
- Only the displayed evidence line per card is pullable by tap; an
  undisplayed pinned line (e.g. L058) cannot be pulled from the UI —
  the multi-line exclusion exists only at scorer/test level.
- Collapse waypoints 200→87→31→3 are presentation steps, not data
  (stated in the Wave 2a note); the accounting numbers are the bundle's.
