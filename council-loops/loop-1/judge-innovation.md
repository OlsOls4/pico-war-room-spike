# Loop 1 — Judge: Innovation / Domain-Value Lens

**Judge:** independent, innovation lens. Scored from the v3 snapshot artifacts only
(screenshot `~/workspace/pico-mac/triage-v3.png`, `DESIGN-SPEC.md`,
`WAR-ROOM-REFINED-DESIGN.md`, down-select + ideation, `spike-build/war-room/` code).
I additionally re-ran the shipped Python scorer (`spike-build/w1/scorer.py`) against
`incident-4815.json` to test counterfactuals before proposing a feature — see §3.
No contact, no spend, no submission. No competitor facts or win probabilities claimed.

## (a) Verdict

**Most consequential finding first: the entry as built is still "Grafana, but floating" —
not because the concept is weak, but because none of the concept's differentiating
mechanics exist in the snapshot.** The refined design's reframe ("forensic reconstruction
built for one decision", elimination as the product, time as the material) is genuine and
is the right answer to the Immersive APM collision. But the screenshot shows one flat
panel floating in a stock living room: a ranked list, percentages, a SeekBar. The collapse
is a static bar, the wavefront is three tiny icons, the room does not re-arrange in any
visible way, there is no spatial placement, and the grab — the demo's climax — does not
work via adb tap. A judge scoring the *artifact* cannot award the *design document's*
scores. Total **25/40** (Innovation 6, Spatial 5, Technical 7, Polish 7), vs the refined
design's 32/40 and the current internal ~29–30/40. The stopping condition (9/10 on every
criterion) is not met anywhere; Spatial is furthest away. The gap is execution, not idea:
everything that would earn the higher scores is designed, specified, and unbuilt.

Second finding, and the hopeful one: the triage logic itself is real. I perturbed the
bundle through the real scorer and the ranking responds correctly and dramatically
(§3 table) — the "agent" is not theatre at the scorer level. That is the foundation the
whole entry stands on, and it is the one thing in the snapshot that is genuinely
differentiated from a dashboard. The highest-upside move is to make that responsiveness
*visible and touchable* (§3), not to add another panel.

## (b) Scores

### Innovation & Creativity — 6/10 (internal: 7 — disagree, down)

*For the concept:* 8. "Elimination as the product" is a real reframe of observability:
the unit is a verdict, not a view; counter-evidence is shown, not hidden; C3 is
honestly a shadow of C1 (same L055 line on both cards, 2 agree / 6 disagree) rather
than a manufactured third suspect. That honesty — showing the verdict's weak points —
is the most original thing in the entry, and neither a Grafana dashboard nor a live
APM mirror does it. The 60-second arc (collapse → verdict → grab → wavefront → verified
fix) is a coherent, ownable story.

*For the artifact:* 5. In the screenshot, none of the above is legible as innovation.
What a judge sees is three ranked cards with percentages and a scrubber — a triage
*report*, not a forensic reconstruction. The collapse (the opening shot, the thing that
proves "the agent does visible cognitive work") is a static stacked bar with four
numbers. The wavefront is a SeekBar. There is no re-roll, so the single seeded incident
reads as a canned animation — exactly the "scripted demo" objection the refined design
warns about. Innovation 7 would require at least one differentiating mechanic to be
*seen working* in the artifact; right now all of them are in the design doc.

*Confidence:* high on the concept assessment, medium-high on the 6 — the score moves
to 7 the moment the collapse or the wavefront is visible in motion, and to 8–9 only
with the §3 feature (a mechanic no observability tool has).

### Spatial Experience Design — 5/10 (internal: 7–8 — disagree strongly, down)

This is the largest gap between the internal score and the evidence. The screenshot
shows **one flat 2D panel** floating in a stock room. No multi-window layout, no room
placement, no evidence at coordinates, no teleport/walk, no hand or eye input
demonstrated. Tracking/sense are linked but unused (per the task brief and confirmed:
`MainActivity` is a single `setContentView`, no Spatial SDK placement calls; the
"room arrangement" is a re-ordering of cards inside one scrolling panel). The time axis
is a horizontal SeekBar with three 20dp icons whose labels clip to "pa / che / inv"
in the capture. **The shuffle test fails outright:** move the panel anywhere in the
room and nothing about the argument changes — space is decoration, not load-bearing.
Against the rubric's own words ("multi-window layouts, passthrough, hand/eye input,
scene understanding"), the snapshot demonstrates approximately none of them. 5 is for a
clean, well-composed floating panel with a real sense of place in the room render — the
baseline, not a spatial experience. The refined design's 8 describes the *planned*
wavefront corridor; it cannot be scored until it exists. Note also the earlier 4/4 cold
re-test was a prototype/spike staging, not this APK — it does not transfer.

*Confidence:* high — the screenshot is direct evidence.

### Technical Implementation — 7/10 (internal: 7 — agree)

The spine is genuinely solid: deterministic scorer (pure, ground-truth-free, exact
Kotlin/Python parity claimed and consistent with my re-run), 55/55 tests, seeded bundle,
zero cloud calls, emulator-native, classic Views with no exotic dependencies. I verified
the scorer is *sensitive to its input*, which is the load-bearing technical claim:
excluding C1's support lines flips the ranking (C2 #1 at 91.3%); excluding in-window
pay-gw ERRORs drops C1 79.78 → 20.23 and tightens the race visibly. That is a real agent
spine, not a baked answer.

Capped at 7 by three gaps: (1) single canned incident — no re-roll, so the "theatre"
objection stands at the product level even though the scorer is real; (2) the grab, the
demo's climax, does not work via adb tap — the core interaction is unproven in the
harness the video will be shot in (it may be a harness artifact, not an app bug, but
unproven is unproven); (3) no Spatial SDK calls yet — the technical story is "good
Android app", not yet "good spatial app". No fix-verified ending with real metrics yet.

*Confidence:* high on the scorer (verified by computation); medium on the grab (unknown
whether adb-tap failure is harness or app).

### Polish & Presentation — 7/10 (internal: 8 — disagree, down)

The *design language* is an 8: warm paper/ink/signal-red, red scarcity, icon-led,
~51 words in frame, rank-sized cards — a coherent, distinctive visual identity that
would read well on flat video. The *captured artifact* is a 7, because it violates its
own spec in the one screenshot the judges would see: the black `WarRoom` header band is
still present (spec §3: removed); the headline `200 lines → 3 causes` — the single most
important line in the entry — is **absent** from the frame; chain labels clip to
"pa/che/inv"; card #2 is cut at the fold. And there is no video cut yet: Polish &
Presentation is 25% of the score and the video *is* the submission vehicle (judges do
not run the APK), so a third of this criterion is currently unscored territory. 7 with
a clear, short path to 8–9: spec-compliant capture + a cut video.

*Confidence:* high.

**Total: 25/40.** Stopping condition (9/10 everywhere): not met on any criterion.

## (c) Highest-upside NEW feature: "Pull the pin" — interrogate the verdict

**The feature.** Every pinned evidence line is a removable pin. Tap a pinned line (or
its pin icon) to exclude it from the bundle; the deterministic scorer re-runs live and
all three cards re-rank in front of the viewer — shares, tallies and order visibly
moving, with a one-line caption of what changed. A second control, "exclude this
class", excludes a whole evidence class (e.g. all gateway-error lines) in one tap.
Release restores. This is *cross-examination of the verdict*, not another view of it.

**Why this is the highest-upside move (Innovation → 9).** It is the one mechanic that
is simultaneously (i) impossible on a dashboard (Grafana shows you a verdict; it does
not let you attack it and watch it defend itself), (ii) absent from Immersive APM
(a live mirror has no verdict to interrogate), and (iii) the direct answer to the
entry's sharpest objection — "is the agent theatre?" A canned animation cannot survive
being interrogated; a real scorer can, and this one does. It also turns the entry's
most honest design decision (visible counter-evidence, the C3 shadow) into an
*interaction*: the judge does not have to take the entry's word that the evidence
matters — they watch the verdict depend on it. The 60-second video beat writes itself:
pull L055 and the bad-deploy theory dies on screen; exclude the gateway errors and the
runner-up takes the lead. That is a demo moment no competitor can copy by re-skinning
a dashboard, because it requires a real, sensitive scorer underneath — which this entry
already has and its rivals (presumably) do not.

**Verified with the real scorer — the numbers move dramatically (computed 29 Nov
against `incident-4815.json` via `spike-build/w1/scorer.py`, baseline C1 79.78/82.9%,
C2 10.5/10.9%, C3 5.93/6.2%):**

| Exclusion | Result |
|---|---|
| Pull L055 only (one line) | C3 5.93 → **0.93**, share 6.2% → **1.0%**; C1 unchanged. The bad-deploy theory rests on one borrowed line — pull it and it dies. |
| Pull L055 + L058 | C3 → floor 0.5 (0.6%). |
| Exclude all in-window pay-gw ERRORs (41 lines) | C1 79.78 → **20.23**, share 82.9% → 64.8%; C2 rises to 33.6%. The race visibly tightens; C1 still leads. |
| Exclude all C1 support lines (48 lines) | **Ranking flips: C2 #1 at 91.3%**, C1 → floor 0.5 (4.3%). |

Two honest nuances the feature must show, not hide: (1) pulling a *single* line barely
moves C1 — its verdict is robust to any one line, which is itself a trust story
("no single log line decides this"); (2) C1's linchpin is the error *class*, not a line.
The UI should surface both: per-line effect for the linchpin lines, class exclusion for
the robust ones. Do not script the flip — compute it live; the table above is the
prediction to verify in-app, not a canned animation.

**Criterion moved:** Innovation & Creativity (6 → 8, and 9 if the video beat lands
cold); secondary lift to Technical (7 → 8, because it *proves* the scorer is live in
a way no test count can) and to Spatial (if the pulled pin is shown flying back to its
place in the room/time axis — optional, not required).

**Buildability (Android Views + PICO Spatial SDK, emulator only): YES.**
No new SDK surface, no physical-device-only feature, no new dependencies, no LLM.
The scorer already accepts an exclusion set: `Scorer.scoreBundle(bundle, rejectedIds)`
excludes causes before scoring; this adds the symmetric `excludedLineIds` parameter
(filter `bundle.logLines` before scoring — the same filter the collapse accounting
already runs over). The scorer is a pure function over ~200 lines, so re-running per
tap is trivially cheap. UI is existing Views: a tap handler on the evidence line /
pin icon, the existing re-rank + re-arrange derivation (`RoomState.arrangement` is
already a pure function of inputs), and the existing staged-reveal animation for the
share bars. The exclusion must also flow through the scrub-time path
(`liveSupport`/`liveContradict`/`livePinned` in `TimeAxis`) so a pulled pin stays
pulled while scrubbing — that is the one non-trivial wiring point. All of it is
unit-testable with the existing harness (add exclusion cases to the 55 tests).

**Effort:** small–medium, ~1–2 focused days: scorer parameter + tests (half a day),
tap-to-exclude UI + re-rank animation (half a day), scrub-time wiring + video beat
(half a day). No new asset, no new bundle format (exclusion is runtime state, not
bundle data).

**Dependencies:** none new. Requires only the existing scorer, bundle and Views
stack. Does *not* depend on the spatial room placement, the grab-via-hand fix, or
re-roll — it works on the flat panel today, which is also why it is the right next
move while those land.

**Observable acceptance conditions (all must pass):**
1. Pull L055 in the running app: C3's share visibly falls 6.2% → ~1.0% and C3 drops
   to last; C1's share rises by renormalisation (~87.5%). Numbers match the scorer
   table above, not a scripted value.
2. "Exclude gateway errors": C2 becomes #1 (~91%) with C1 at the floor — the
   ranking flip happens live, in-app, from the tap.
3. A cold viewer shown the 15-second pull-the-pin clip with no explanation can
   narrate back: "removing that evidence changed the verdict, so the verdict comes
   from the evidence" (the theatre objection answered in one beat).
4. Unit tests: exclusion of an arbitrary line set reproduces the Python scorer's
   ranking exactly (Kotlin/Python parity preserved); exclusion never invents a fix
   (fix panel still only appears for the bundle's fix cause).
5. Release/restore returns the exact baseline ranking (82.9 / 10.9 / 6.2) — the
   interrogation leaves no residue.

**What I did NOT pick, and why.** Re-roll (a fresh seeded incident in front of the
judge) is the biggest *credibility* gap and remains a must-do — but it is already in
the refined design (§3), so proposing it adds nothing new; do it alongside this
feature, not instead of it. The fix-verified ending is likewise already planned. A
devil's-advocate second agent was considered and rejected: LLM-dependent, risks
confusing the 60-second demo, and reads as theatre unless its arguments move the
ranking — at which point it *is* this feature with extra narration.

## (d) Disagreements, unknowns, what would change my assessment

**Disagreements with the internal scores:** Spatial 7–8 → 5 (the planned wavefront
corridor is being scored as if built; the screenshot is one flat panel and the shuffle
test fails). Innovation 7 → 6 (the design earns 7–8, the artifact earns 5–6; I score
the artifact). Polish 8 → 7 (spec violations in the capture + no video yet). Technical
7 — agree.

**Unknowns:**
- Whether the adb-tap grab failure is a harness artifact or an app bug. If the grab
  works fine with real emulator mouse/hand input, Technical is unaffected and the
  demo's climax is intact; if the GRAB button itself is broken, Technical drops to 6.
- Whether the wavefront reads cold on flat video in *this* APK. The 4/4 cold re-test
  was prototype staging, not this build — it does not transfer, and the current
  wavefront is a SeekBar.
- Whether any current competitor has a comparable interrogation mechanic — I claim
  none on the basis of the genre (dashboards/APM mirrors), not on a survey of entries;
  the Devpost gallery is unpublished, so this is a reasoned claim, not a verified one.
- D2 Gridkeeper's current state — not re-scored here; nothing in this verdict promotes
  or demotes it.

**What would change my assessment:**
- *Innovation 6 → 8:* the §3 feature built + the pull-the-pin clip reading cold.
  *→ 9:* that plus re-roll shown in-video (two seeds, two different winners).
- *Spatial 5 → 7:* cause cards as separate spatial panels placed along the time axis
  (evidence at its service × time coordinate), with the wavefront visible as a colour
  boundary in space rather than a SeekBar. *→ 8–9:* that plus the grab re-arranging
  the room in space, shown in the video.
- *Polish 7 → 9:* spec-compliant capture (headline present, black band gone, chain
  labels unclipped) + a cut <3-min video that reads with the sound off.
- *Technical 7 → 9:* re-roll + proven grab + a Spatial SDK call in the critical path.
- A cold-viewer test of the *current APK's* video failing to convey cause → evidence →
  fix would drop Spatial to 4 and Innovation to 5, and would reopen the D2
  promotion question on its merits.
