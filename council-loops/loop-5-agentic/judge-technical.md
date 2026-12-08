# Technical judge — Agentic design review (Loop 5)

**Judge:** Technical (fresh — not a judge in Loops 1–4). **Date:** 29 Nov 2026.
**Design reviewed:** `council-loops/loop-5-agentic/AGENTIC-DESIGN.md` (all sections).
**Background:** `council-loops/loop-4/SYNTHESIS.md`. **Build in scope:** Build 7
(APK md5 `70794550e74841b426c62c30d077b151`, 98/98 tests).
**Method:** every live-rules quotation re-checked against the live Devpost
pages myself (fetched 29 Nov 2026 ~18:43 UTC); every code claim checked
against the source; the scorer arithmetic re-computed independently with
an exact Python port of `Scorer.kt` run against the real
`spike-build/w1/incident-4815.json`.

## Scores

| Criterion | Score |
|---|---|
| **Technical credibility** | **6 / 10** |
| **Agentic-lane fit** | **9 / 10** |

(Innovation is the other judge's score; §(b) below gives the technical view
on what 9/10 Innovation would need.)

---

## 1. The §1 rules verdict — CONFIRMED, independently

Loop 4 was wrong. The design's verdict is correct, and I verified every
quotation it relies on against the live pages rather than trusting it.

**Live rules, §8 (Prizes)** — verbatim from
https://pico-space-program.devpost.com/rules:

> | Best Use of Agentic Workflow | $1,500 (USD) | 1 | **Submissions built through agentic AI development workflows, such as the PICO CLI with an AI coding agent** |

> | Best Use of Frontier Models | $1,500 (USD) | 1 | Submissions built with AI-assisted development workflows, such as the PICO CLI with an AI coding agent, **that integrate frontier AI models into the spatial experience** |

The contrast is in the organisers' own table: Frontier Models adds an
in-app requirement ("integrate … into the spatial experience"); Agentic
Workflow does not — it says "built through". The main page draws the same
contrast verbatim:

> - **Best Use of Frontier Models:** frontier AI models built into your app, powering what users see and do in the spatial experience.
> - **Best Use of Agentic Workflow:** your app built with an AI coding agent, for example the PICO CLI with Claude Code or Codex.

**Supporting passages, all verified verbatim on the live rules page:**

- §4, "What to Create": AI-assisted workflows "are highly encouraged and
  are required for the Best Use of Agentic Workflow and Best Use of
  Frontier Models categories".
- §4, "Development tools": "If AI tools were used, the text description
  must list the AI tools and models used, and Sponsor may request prompt
  logs or chat history as evidence. Entrants competing in those two
  categories must also explain in the demonstration video how they used
  the AI agent **to build the Project**."
- §4, submission validity: "using AI coding agents to build the Project
  is permitted and encouraged".
- §6, Stage One: "Stage One also checks that the Project was built with
  AI-assisted development workflows, such as the PICO CLI with an AI
  coding agent."
- §6, Stage Two, Technical Implementation (25%): "where used, effective
  use of AI-assisted workflows and the PICO CLI (highly encouraged for
  all Projects and required for the Best Use of Agentic Workflow and
  Best Use of Frontier Models categories)."

**Full-text "agent" check (§1.3):** I ran a find for `agent` over the
whole live rules page. It returns **20** substring matches, not the 19
the design claims — a trivial count discrepancy, and the substance of
the claim survives it: every match is (i) an AI coding agent in
development, (ii) the legal "agents" of Promotion Entities (§3,
§9 — "Employees, representatives and agents", "Agents include
individuals or organizations that … are acting on behalf of … a
Promotion Entity"), or (iii) the category name itself. No passage
anywhere requires, rewards, or mentions an agent inside the app for
this lane. **I found no rule text contradicting the verdict.**

**One correction to the design's rhetoric (not its verdict):** §0/§1.4
say "The lane IS winnable as built, **on process evidence alone**".
That overstates it. The process evidence satisfies the *eligibility*
and the Stage One gate, but §6 states "The scores from the Judges will
determine the potential winners" — the Agentic lane is still decided on
the same four Stage Two criteria (Innovation / Spatial / Technical /
Polish, 25% each) against other agentic-built entries, and "effective
use" (not mere use) is what's scored. The design's own §1.5 table says
this correctly ("Built through … + Stage One gate + Stage Two scores");
the "process evidence alone" phrasing should be retired. Winnable as
built: yes. Won on process evidence alone: no.

## 2. The §3.4 tools table — VERIFIED (with two qualifications)

Every API in the table exists, is public, and has the signature the
design assumes. Source paths are under
`spike-build/war-room/app/src/main/java/com/pico/warroom/`.

| Tool (design) | Reality |
|---|---|
| `Scorer.scoreBundle(bundle, rejectedIds, excludedLineIds)` | ✓ `Scorer.kt:178`, exactly that signature |
| `Scorer.supportLines(bundle, causeId, excluded)` | ✓ `Scorer.kt:68` (param is named `excludedLineIds`, trivial) |
| `Scorer.contradictLines(bundle, causeId, excluded)` | ✓ `Scorer.kt:88` |
| `TimeAxis.causalOrder`, `flipTimes`, `stateAt`, `crossedAt` | ✓ `TimeAxis.kt:57,47,71,81` — all public |
| `RoomState.excludeLine / includeLine / toggleExcludedLine` | ✓ `RoomState.kt:65,71,78` |
| `RoomState.scrubTo` | ✓ `RoomState.kt:144` |
| `RoomState.grab / release` | ✓ `RoomState.kt:203,215` |
| `RoomState.reject / restore` | ✓ `RoomState.kt:226,231` |
| `RoomUiState.beginVerify / verifyProgress / completeVerify` | ✓ `RoomUiState.kt:309,326,336` |

Also verified: `Cause.supportPatterns` is a public field (`Model.kt`,
`Cause` data class); `RoomState.bundle` is a public val; `RoomUiState.displayedEvidence(causeId)` is public (`RoomUiState.kt:416`); `RankedCause.breakdown` (support/pinned/spike/contradict) is public (`Model.kt`); `RoomUiState.liveSupportAtScrub / liveContradictAtScrub / livePinnedShown` exist and are public; generated bundles do carry per-cause `supportPatterns` (`IncidentGenerator.kt:63,70,79,169`), so the agent's pattern logic works on generated incidents too, not just 4815.

**Qualification 1 — the table omits two things the policy needs, and
neither is a public API.** `Scorer.matches` is **private**
(`Scorer.kt:50`), and the error-rate computation is a **local function
inside `scoreBundle`** (`Scorer.kt:193`, `errorRate`). The agent therefore
cannot obtain (a) per-line pattern-match counts ("lowest pattern-match
strength", §3.3(b)) or (b) the linked service's in-window vs baseline
error rates (§3.3(d), §3.6 step 5) from any listed tool. It can recompute
both from public bundle data (`bundle.logLines`, `bundle.windowStart/End`,
`cause.supportPatterns`) — no frozen-file change is needed *if* the
implementer accepts duplicating private scorer logic in the new agent
file, with the drift risk that entails. The design never acknowledges
this duplication; its claim "every tool above is already public" is true
only of the tools it lists, not of everything the policy consumes.

**Qualification 2 — the ACT layer is mis-specified.** §3.3 says the agent
acts "through `RoomState`'s public API (`excludeLine`, `scrubTo`,
`grab`)". A direct `RoomState` call changes state **without** bumping
`RoomUiState.version`, so Compose never recomposes — the room would not
visibly respond. The agent must act through the `RoomUiState` wrappers
(`grab`, `scrubTo`, `reject`, `togglePulledLine`, `beginVerify`), which
bump the version. That is fine for grab/scrub/reject — but there is **no
`RoomUiState.excludeLine()`**: the only exclusion entry point is
`togglePulledLine` (`RoomUiState.kt:183`), whose **toggle** semantics are
hazardous for an agent that may re-test a line (second call *restores*
it). This is a small, non-frozen fix (add an idempotent `excludeLine`
to `RoomUiState`), but the design neither mentions it nor the layer rule,
and combined with defect §4.1 below it is a live foot-gun.

**"No frozen-file changes" — verdict: ACHIEVABLE, but not for free.**
No frozen file needs to change *provided* the agent reimplements
`matches` + `errorRate` from public data and the new `RoomUiState`
exclude wrapper is added (non-frozen). If the implementer instead wants
a single source of truth for matching or error rates, that *is* a frozen
`Scorer.kt` change. The design should state which side of that trade it
chooses; currently it asserts the conclusion without the trade-off.

## 3. The §3.3 star-witness test — COMPUTABLE, and the L055 claim is TRUE

L055's real message (`incident-4815.json`):

> `pay-gw deploy v2.14.3 finished; config drift detected: connect_timeout=30s (expected 5s) — upstream closes idle connections at 5s`

- C1 support patterns (`Model.kt:112`, via the `LEGACY_V1_PATTERNS` shim):
  `"connect timeout"`, `"upstream 504"`. L055 contains **neither**
  ("connect_timeout" has an underscore, not a space; "upstream closes…"
  is not "upstream 504"). My replication confirms `matches(L055, C1) = False`.
- C3 support patterns (`Model.kt:120`): `"config drift"`,
  `"first ERROR after deploy"`, `"finished;"`. L055 contains
  **"config drift"**. `matches(L055, C3) = True`.

The displayed-line premise also holds: `RoomUiState.displayedEvidence`
(`RoomUiState.kt:416`) returns the curated L055 line for **both** C1 and
C3 on INC-4815 (`curatedEvidence`, `RoomUiState.kt:362`), and the
Loop 1 star-witness flaw is real. The test is computable from public
APIs — *with two caveats*: (i) the agent must resolve the displayed
line's id back to the raw `LogLine.message` in `bundle.logLines`,
because `displayedEvidence` returns the **curated paraphrase**, not the
raw message (for L055 both strings happen to give the same match
verdict, which is luck, not design — the design never says which string
to match against); (ii) the test as written has no "not already
excluded" guard — see §4.1, the single biggest risk.

## 4. The §3.6 investigation table — headline number VERIFIED; the table as a whole does NOT follow from the policy

### 4.1 What verifies

I re-ran the scorer exactly (weights, floor, spike, attribution per
`Scorer.kt:45,48,193,230,234`) against the real bundle:

- **Baseline:** C1 79.78 / 82.9% (support 48, contradict 2; breakdown
  support 34.64, pinned 10.0, spike 38.14, contradict −3.0); C2 10.5 /
  10.9% (4 · 5); C3 5.93 / 6.2% (2 · 6; support 8.0, pinned 4.0, spike
  0.93, contradict −7.0). Step 1 of the table is exact.
- **After pulling L055:** C3 **5.93 → 0.93, share 6.2% → 1.0% — exact.**
  Mechanism: L055 is C3's *out-of-window* support line (03:13:58, window
  starts 03:14:00) and a pinned match, so the pull costs C3 3.0 of
  support (8.0 → 5.0) and 2.0 of pinned (4.0 → 2.0); spike unchanged
  (0.93); total 5.0 + 2.0 + 0.93 − 7.0 = 0.93. C1 is **unchanged at
  79.78** (L055 is in C1's pinned list but never matched a C1 pattern,
  so it contributed nothing to C1); C1's share rises to 87.5% and C2's
  to 11.5% on renormalisation. The design's step-2 conclusion — "C1's
  lead is real, not dependent on the star witness" — is substantively
  correct.

### 4.2 What does NOT follow — the table is not the policy's output

After step 2, the policy in §3.3, read literally, produces **none** of
steps 3–5:

- **(b) Weakest-link test — trigger fails.** After the pull, #2 (C2,
  11.5%) is ~76 points behind #1 (C1, 87.5%), not "within 15 percentage
  points"; C1's contradict (2) is nowhere near "half its support"
  (48). Step 3's stated trigger ("C2 is the remaining rival (10.9%)")
  is not the trigger §3.3(b) specifies. And step 3's *action* (scrub
  to L133 and check db's state) is not (b)'s action either (pull #1's
  weakest support line). The step is mislabelled as well as untriggered.
- **(c) Causal-order test — trigger fails.** The first-flipped service
  (pay-gw) **is** C1's linked service, so the condition "the
  first-flipped service is not the top cause's linked service" is
  false. Step 4 cannot fire.
- **(d) Spike test — trigger fails.** C1's spike component is 38.14,
  not 0. Step 5 cannot fire.
- **So the policy goes straight to (e) conclude after step 2.** The
  honest run on 4815 is ~5 steps (sense, pull L055, grab C1, verify,
  conclude), not the 8-step table. The table is a hand-written ideal
  investigation, not "what the policy *should* produce" — and the
  parenthetical in §3.6 ("the implementation test must assert it, step
  by step") means acceptance tests written from this table **will fail**
  against a faithful implementation of §3.3.

### 4.3 Step-by-step errors inside the table

- **Step 3, "C2's strongest support (L133)".** Undefined. All four C2
  support lines (L076, L097, L128, L133) match exactly **one** C2
  pattern each ("pool" for L076/L097/L128, "connection wait" for L133);
  no line matches both, so there is no "strongest" and no "weakest" by
  pattern-match strength anywhere on 4815 — the strength metric in
  §3.3(b) ties everywhere (same for C1: no line I found matches both
  C1 patterns). The (b) rule needs a defined tie-break (earliest wins
  is the only sensible one) and the "strongest support" wording must go.
- **Step 3's observation is true but the inference is a judgement call:**
  db *is* OK at 03:15:40 and never flips (all eight `service_states`
  snapshots for db are `ok`; db is not in `causalOrder`), which is
  checkable via `TimeAxis.stateAt` (`TimeAxis.kt:71`). But "the pool
  never actually exhausted" does not follow from db staying OK — the
  bundle's own evidence is "pool 38/40 in use", i.e. near-exhaustion;
  the design's conclusion is an interpretation, not a derivation.
- **Step 4, flip times are wrong.** The design says "pay-gw flipped
  first (03:14:07), then checkout (03:14:11), then inventory (03:16)".
  `TimeAxis.flipTimes` (`TimeAxis.kt:47`) is the first **non-OK
  snapshot**, and snapshots are minute-granular: pay-gw first non-OK at
  **03:14:00**, checkout first non-OK at **03:14:00** (degraded) — a
  **tie**, broken by first-ERROR time (pay-gw 03:14:07, checkout
  03:14:11) in `causalOrder` (`TimeAxis.kt:57`). So the *ordering*
  pay-gw → checkout → inventory (03:16:00) is right, but 03:14:07 and
  03:14:11 are **first-ERROR times** (`firstErrorTime`, `TimeAxis.kt:65`),
  not flip times. A literal implementation asserting
  `flipTimes["pay-gw"] == 03:14:07` fails its own test. The "scrub to
  03:14:07" action is still meaningful (at that instant pay-gw is down
  and checkout degraded), but the design's stated reason is the wrong
  mechanism.
- **Step 5, spike numbers are wrong.** The design claims C1's spike is
  "error rate 61% in-window vs ~9% baseline". The scorer's actual
  inputs for C1 (linked service pay-gw): in-window error rate **95.3%**
  (41 errors of 43 pay-gw lines in-window), baseline **0.0%** (the
  03:12–03:14 baseline contains only L055/L056/L057, no errors), giving
  spike 40 × 0.953 × attribution 1.0 = **38.14**. The "61% → 9%" figures
  are the **fix's expected effect on checkout** post-fix (Loop 4
  verified: 11/18 checkout errors in-window → 1/11 post-fix), quoted in
  the bundle's `fix.expected_effect` — a different service, a different
  comparison (post-fix, not baseline). The design conflates them. The
  sentence "Spike is the dominant component of C1's score" is true
  (38.14 of 79.78), but the numbers attached to it are not the spike's
  numbers. And, per §2, no public API returns those rates at all.
- **Step 2's conclusion overstates the elimination.** After the pull C3
  scores 0.93 — **not** the 0.5 floor — and the design's own reject
  rule (§3.4: reject only when "a cause's support drops to the floor
  AND its contradict exceeds its support") does **not** fire (support
  is 1, not the floor). C3 still ranks #3 at 1.0%. "C3 eliminated as a
  rival" is rhetoric, not a state change; the trace must not claim an
  elimination the room does not show. (Also note the reject restriction
  is a policy promise, not an API constraint — `RoomState.reject` is
  public and the agent *can* call it; the design's "ONLY when" needs a
  code-review check, not just prose.)
- **Timing is inconsistent.** "8 steps, ~10 s at 1.2 s/step" — but
  step 7's verify alone is a 4 s animation (`beginVerify`,
  `RoomUiState.kt:309`; driver `WarRoomPanel.kt:103`). A run that
  includes verify is ~13 s minimum, not ~10 s. Minor, but the video
  plan will be timed off this.

### 4.4 The single biggest risk (also §(c) below)

**The policy as specified does not terminate correctly on 4815.**
`displayedEvidence` ignores exclusion: a pulled line "stays on screen,
struck through" (`RoomUiState.kt:416` and its doc comment), and
`livePinned` (`TimeAxis.kt:123`) has no exclusion filter. So after step
2 pulls L055, C1's displayed line is **still L055**, still matching no
C1 pattern and matching C3's — so rule (a) fires again on the next
iteration, and the next, until the 12-step cap. The policy has no
tested-set, no visited-lines, no "already excluded" guard, and the same
hole applies to (c) (scrubbing doesn't change the causal order) and (d).
A literal implementation burns all 12 steps re-pulling L055 and stops
with "hypothesis unchanged — stopping, not concluding", **never
grabbing, never verifying**. The 8-step table silently assumes a guard
the specification never states. The fix is small (skip excluded lines;
mark (c)/(d) done once; treat "no rule fires" as conclude) — but it is
a *specification* fix, and until it lands the design is not
implementable as written. Any implementation coordinator must be told
this first.

## 5. Driver pattern, pacing, integration risks

**A reusable driver pattern exists.** `StagingDriver`
(`WarRoomPanel.kt:269–310`) is the template: a `LaunchedEffect` keyed
on a run id, a delay loop with run-id guard checks, `CancellationException`
handling, and a child job for the stream. The verify driver
(`WarRoomPanel.kt:103–110`, keyed on `verifyRunId`, 4 s `animateFraction`
then `completeVerify`) is the second template. The agent's driver should
copy this shape — but **the design never specifies it**: no driver, no
run-id key, no cancellation semantics, no statement of where agent state
(trace list, step index, running/paused) lives. `RoomUiState` survives
rotation via `WarRoomViewModel` (`WarRoomViewModel.kt`, 23 lines; the
instance is the Application's canonical one), but a new agent holder
would need the same treatment — undesigned. Pause/resume/stop controls
are specified as behaviour with no mechanism.

**Real integration risks the design does not address:**

1. **Verify handoff.** `beginVerify` hands control to the existing
   verify driver; the agent must *wait* for `fixVerified` before its
   CONCLUDE step, and must not call `scrubTo`/`grab`/`togglePulledLine`
   while `fixApplying` — every one of those calls `cancelVerify()`
   (`RoomUiState.kt:135,183,211` all call `cancelStaging()` +
   `cancelVerify()`), so an agent step landing mid-verify kills the
   verify it just started. The design's "~1.2 s/step" pacing has no
   slot for a 4 s verify.
2. **Staging collision.** If RUN INVESTIGATION is tapped during the ~7 s
   collapse staging, the agent's first UI action cancels staging
   (renders the room immediately). Acceptable, but the design never
   says whether the agent waits for `collapseStaged` or cancels it.
3. **Rotation mid-run.** An in-flight verify cancels on rotation
   (documented, `RoomUiState.kt:24–26`); an in-flight agent run has no
   specified behaviour at all.
4. **Trace state vs re-roll.** "NEW INCIDENT clears it" requires the
   agent state to reset alongside `rerollIncident()` — trivial, but
   only if the agent state lives where the re-roll can reach it.
5. **The toggle hazard** (§2, qualification 2): with
   `togglePulledLine` as the only exclusion path, the §4.4 re-fire bug
   would not merely waste steps — it would flap L055 in and out of
   exclusion.

**What is sound:** the agent's actions are all normal user actions, so
intermediate states are always valid; the step cap bounds the worst
case; the trace lives in the panel, so `roomWordCount()` is genuinely
unaffected (I checked `roomVisibleWords` — it counts room placements
only, `RoomUiState.kt:724`).

## 6. Missing implementation plan — dangling references

The design cites an implementation section that does not exist:

- §3.4: "The agent is a new file plus wiring in two non-frozen files
  **(§4)**." Design §4 is "What the judges are asked to score" — it
  contains no file names, no wiring, no state-holder design.
- §3.7: "the property test **(§4.4)** asserts the agent concludes with
  the true cause on all three [templates]". There is no §4.4, and no
  test list anywhere in the document.

This matters beyond pedantry: the property test is the load-bearing
proof for the whole in-app agent (concludes with ground truth on all
three templates without reading it), and it is only runnable if the
policy is a **pure, headless** class operating on `RoomState`/`RoomUiState`,
not logic embedded in a Composable `LaunchedEffect`. The design never
specifies that separation, so a coordinator could build an untestable
agent and discover it only when the property test cannot be written.
Before implementation, the design needs a real §4: agent file name and
class shape (pure policy + thin Compose driver), the `RoomUiState`
exclude wrapper, the visited-guard, the verify-wait, and the test list
(including the per-step 4815 assertions with the *corrected* numbers
from §4.2–4.3 above).

## 7. The three statements

### (a) Would the design make the Agentic lane winnable?

**Yes — because of Part A, not Part B.** The §1 verdict is correct on
the live rules (§8, §4, §6, main page — all verified verbatim above),
and the Part A evidence package (tools/models list in the description,
producible prompt logs / chat history, the ~20 s video beat explaining
how the AI agent built the project, plus `AGENTIC-WORKFLOW.md` as the
entry point) satisfies every obligation the rules actually impose. The
lane is winnable as built: War-Room was built through an orchestrated
multi-agent workflow with the PICO CLI, and the paper trail
(`council-loops/`, commit history) already exists. The in-app Agent
Investigator is **irrelevant** to this lane — correctly so, per the
design's own §1 — and must not be sold to judges as the reason the lane
is won. Caveats: "winnable" means eligible and credible, not won —
Stage Two scores still decide among agentic-built entries, and
"effective use" is a judged criterion, so the narrative in §2.3 has to
persuade, not merely list; and the package is only as good as its
delivery (description text, video beat, and `AGENTIC-WORKFLOW.md` must
actually be produced before 1 Feb 2027 — none exists yet).

### (b) What would get Innovation to 9/10, from a technical standpoint?

Loop 4's bar is "one more genuinely new interaction that only works in
3D". The agent as designed does not clear it: it drives the *existing*
actions (pull, scrub, grab) from a trace list *in the flat window* —
the novelty is an autonomous actor, but the user watches it in the
panel, not in the room. Three things would have to be true:

1. **The agent's work must be visible in space, not in a log.** The
   strongest form is Loop 4's own candidate made real — the v2-03
   evidence fan: evidence as fanned cards in space that the agent
   pulls, with the re-score visible on the room mirrors, and the
   agent's attention (a focus marker / highlight) moving through the
   room as it tests. A trace in the window is a log viewer with a
   button; a trace *in the room* is the 3D interaction.
2. **The policy must actually work, and be shown working.** A
   deterministic policy that terminates and concludes with the true
   cause on all three templates (the §4.4 property test, once it
   exists), demonstrated live on video — this is also the only route to
   finally showing pull-the-pin, the entry's most inventive interaction,
   which no judge has ever seen demonstrated.
3. **Legibility first.** Loop 4's precondition stands: no new
   interaction survives being demonstrated in a frame where C3's card
   runs off the edge and the C2/C3 summaries clip. The legibility pass
   is a gate, not a parallel track.

**Hardest implementation risk:** the policy's termination and
correctness (§4.4) — a headless, deterministic policy that concludes
with ground truth on all three generated templates without reading
ground truth, while surviving the verify/staging concurrency in §5 —
*plus* making its reasoning legible in 3D rather than in a panel list.
The first half is a small state-machine problem once the visited-guard
is specified; the second half (spatialising the trace) is the real
design work, and it is not in this document at all.

### (c) Single biggest risk

**The policy as specified does not terminate correctly on the shipped
incident.** Because `displayedEvidence` still returns L055 after it is
pulled (struck through) and rule (a) has no already-tested guard, a
literal implementation re-fires the star-witness test every iteration,
burns the 12-step cap re-pulling one line, and stops without ever
grabbing or verifying — while the §3.6 table it is supposed to satisfy
describes an 8-step run the policy cannot generate. Everything else in
the design is fixable polish; this is a wrong central loop, and it is
exactly the kind of defect that only shows up when the acceptance test
is run — which is why the §3.6 table must be corrected *before* the
implementation coordinator starts, not asserted step-by-step
afterwards.

## 8. Unverified claims found (complete list, including minor)

1. **"19 matches" for "agent" (§1.3)** — I count **20** substring
   matches on the live rules page. Substance unaffected.
2. **Commit `1ed5da76` (§2.4)** — appears only in the design doc; not
   corroborated in the workspace or memory (contrast `6d68c65b`,
   `19882f75`, which are). Verify before citing to a sponsor.
3. **"No code was written by hand: every file in this repository was
   produced by an agent" (§2.2)** — absolute, unverified from the repo;
   do not put this sentence in a submission description without proof.
   (The design rightly flags the OpenAI model names as
   verify-or-drop; this sentence needs the same treatment.)
4. **§3.7 generated-incident claims** — "on a `BAD_DEPLOY` incident the
   top cause IS C3" and the ranking behaviour on generated incidents
   generally: I did not execute the generator, so the claim that the
   policy concludes with the true cause on all three templates is
   **untested**, not verified. The property test is the proof; it does
   not exist yet.
5. **"8 steps, ~10 s" (§3.6)** — inconsistent with the 4 s verify
   (see §4.3); a run including verify is ~13 s minimum.
6. **"C3 eliminated as a rival" (§3.6 step 2)** — overstatement; C3
   remains ranked at 0.93 / 1.0% and the reject rule does not fire.
7. **"The agent never reads `groundTruthCauseId`" (§3.4)** — a design
   intent, not a verified fact; needs a code-review/grep check at
   implementation time (the field is public on the bundle).
8. **"No auto-grab on load … the agent's grab is an explicit
   user-initiated run" (§3.9)** — tension: the user taps RUN once, the
   agent grabs minutes later without a per-grab tap. The existing rule
   ("only an explicit grab re-arranges the room") is preserved in
   letter (one explicit run authorises it) but stretched in spirit;
   the video narration should not claim the user grabbed C1.
9. **"C2's strongest support" / "weakest support line" (§3.3(b),
   §3.6 step 3)** — undefined on 4815; every support line matches
   exactly one pattern (see §4.3).
10. **Trace persistence, pause/resume, NEW INCIDENT clearing (§3.5)**
    — specified behaviour with no specified state holder or mechanism.
11. **§2.3 fact 2's "Loop 1 caught the L055 star-witness flaw"** —
    corroborated (Loop 4 synthesis says the same). Listed only for
    completeness: verified.
12. **Step 7 "checkout 200s return" (§3.6)** — consistent with the
    bundle's recovery snapshots (pay-gw recovering 03:20, ok 03:21)
    and the fix's expected effect; verified in outline, not
    line-by-line.

## 9. Changes I would demand before implementation

1. **Fix the policy's termination.** Add to §3.3: a tested-set (never
   re-test an excluded line; mark causal-order and spike tests done
   once each); define "no rule fires" as conclude, not loop. Rewrite
   §3.6 as the policy's *actual* output on 4815 (~5 steps), with the
   corrected numbers from §4 above.
2. **Correct the numbers.** Flip times: pay-gw 03:14:00, checkout
   03:14:00 (tie, ordered by first ERROR 03:14:07 / 03:14:11),
   inventory 03:16:00. Spike: pay-gw 95.3% in-window vs 0.0% baseline,
   component 38.14; delete the "61% vs ~9%" attribution (those are the
   fix's checkout post-fix figures). Delete "strongest support";
   define the (b) tie-break (earliest wins). Soften "C3 eliminated"
   to "C3 reduced to 1.0%, no longer a rival".
3. **Write the missing §4 (implementation plan).** Agent file + class
   shape with the policy **pure and headless** (testable without
   Compose) plus a thin `AgentDriver` Composable copied from
   `StagingDriver`; the `RoomUiState.excludeLine` wrapper (non-frozen);
   the verify-wait (agent pauses while `fixApplying`, resumes on
   `fixVerified`); staging/rotation behaviour; and the test list
   including the §4.4 property test on all three templates.
4. **State the duplication trade-off.** Either the agent reimplements
   `matches` + `errorRate` from public bundle data (drift risk, must
   be pinned by a test that asserts parity with `Scorer` on 4815), or
   a public accessor is added to frozen `Scorer.kt` — pick one
   explicitly; do not leave "every tool is already public" standing
   unqualified.
5. **Fix the §1 rhetoric.** Replace "winnable as built, on process
   evidence alone" with the §1.5 formulation (eligibility + gate +
   Stage Two scores). Drop or prove the "no code was written by hand"
   sentence and verify commit `1ed5da76` before citing it.
6. **Sequence it after legibility.** Do not build the agent until the
   Loop 4 legibility pass is verified live; and reconcile with the
   legibility round's auto-demo first (per §3.8 — currently no
   auto-demo exists in the app source, so the "replace it" branch is
   moot unless that round ships one first).

## 10. What the design gets right (preserved dissent, not a rebuttal)

- The §1 verdict is correct and important: Loop 4's Agentic-lane
  finding is overturned on the organisers' own words, and the lane is
  the cheapest $1,500 in the competition because the evidence already
  exists. Part A should be done regardless of Part B.
- The headline L055 mechanism verifies exactly, and turning the Loop 1
  star-witness flaw into an agent behaviour is a genuinely good idea.
- The honesty posture (deterministic, labelled "no LLM, no cloud", no
  fake reasoning) is the entry's actual strength and the design
  protects it.
- The tools table is accurate for what it lists, and no frozen-file
  change is needed on the happy path.

*End of technical judge report.*
