# Agentic flow — implementation plan (Loop 5)

**Date:** 29 Nov 2026. **Design reviewed:**
`AGENTIC-DESIGN.md` (same directory). **Judges:** innovation (8/10
Innovation, 8/10 Agentic-lane fit) and technical (6/10 Technical
credibility, 9/10 Agentic-lane fit) — reports in this directory.
**Build the plan targets:** Build 7 + the legibility round currently
being implemented by a separate coordinator. **Deadline:** 1 Feb 2027
12:00 PT.

**Status of this document:** this plan is the binding specification
for the implementation coordinator. Where it conflicts with
`AGENTIC-DESIGN.md`, **this plan wins** — the judges found errors in
the design (wrong numbers, a non-terminating policy, missing wiring),
and §1 below lists every correction. The design doc is left as the
reviewed artifact; do not edit it to match this plan.

## 0. What is being built (and what is not)

**Two independent workstreams, in order:**

- **Workstream A — Agentic-lane evidence package (no code).** The
  submission evidence that makes the $1,500 Best Use of Agentic
  Workflow lane winnable. Packaging only: description text, video
  beat, `AGENTIC-WORKFLOW.md`, prompt-log preservation. (§5.)
- **Workstream B — In-app Agent Investigator (code).** A deterministic
  agent that investigates the incident using the same tools the user
  has, with a visible reasoning trace. Lifts Innovation 7 → 8 for the
  Android $10,000 lane. (§2–§4.)

**Not in this round:** the Innovation-9 work (evidence fan made real
with the agent acting on it, second incident mode, a new spatial
capability) — that is a follow-up loop (§6). This round targets
Innovation 8, which both judges agree the agent (as corrected here)
earns.

**Sequencing (binding):** do NOT start Workstream B until the Loop 4
legibility pass is verified live by the parent. Legibility is a gate,
not a parallel track (technical judge demand #6). Workstream A
(evidence package) may be drafted in parallel with the legibility
round — it touches no app code — but its final text is only settled at
submission time.

**Reconciliation with the legibility round's auto-demo (binding):**
before writing any code, the implementation coordinator must check
whether the legibility round shipped a scripted auto-demo. If it has
not: build the agent as the auto-demo (do not build a scripted one).
If it has: replace the script with the agent loop; the trigger surface
stays the same (one button, same place). One mechanism, not two.
(Technical judge note: at the time of review, no auto-demo existed in
the app source, so the "replace it" branch is moot unless the
legibility round ships one first.)

## 1. Corrections to the design (binding — the plan overrides the design)

The judges found the following errors. Each is corrected here; the
implementation coordinator must implement the corrected version, not
the design's version.

### 1.1 The policy does not terminate (both judges' single biggest risk)

**Defect:** `RoomUiState.displayedEvidence` ignores exclusion — a
pulled line "stays on screen, struck through" — and `TimeAxis.livePinned`
has no exclusion filter. After the agent pulls L055, C1's displayed
line is still L055, still matching no C1 pattern and matching C3's, so
rule (a) fires again on the next iteration, and the next, until the
12-step cap. A literal implementation burns all 12 steps re-pulling
one line and stops with "hypothesis unchanged — stopping, not
concluding", never grabbing, never verifying.

**Correction (binding):** the agent keeps a **tested-set** — the set of
line ids it has already pulled, and the set of checks it has already
run. Rule (a) skips any line already in the tested-set. Rules (c) and
(d) are marked done once each and never re-fire. "No rule fires" means
**conclude** (go to (e)), not loop. The 12-step cap is a safety bound,
not the termination mechanism. The regression test (§4.3) must assert
the agent concludes on 4815 (grabs + verifies) and never re-tests an
excluded line.

### 1.2 The policy does not produce the §3.6 table (both judges)

**Defect:** after the star-witness pull, rules (b), (c) and (d) as
written in the design can never fire on 4815 (C2 is 76pp behind, not
within 15pp; the first-flipped service IS C1's linked service; C1's
spike is 38.14, not 0). The honest run is ~5 steps, not the 8-step
table. The table is a hand-written ideal, not the policy's output.

**Correction (binding):** rewrite the policy as a **thorough
investigator** — rules (b), (c) and (d) become **unconditional
confirmatory checks** that always run once each and report, not
conditional tests that silently skip. The revised policy (§2.2) genuinely
generates the 8-step run on 4815. The table in §2.4 (below) is the
policy's actual output, with corrected numbers — the implementation
test must assert it step by step, and it will pass.

### 1.3 Wrong numbers in §3.6 (technical judge §4.3)

| Design claim | Corrected value (verified by the technical judge against the real bundle) |
|---|---|
| Step 4: "pay-gw flipped first (03:14:07), then checkout (03:14:11)" | **Flip times are 03:14:00 for both** (minute-granular `service_states` snapshots; a tie). The *ordering* pay-gw → checkout → inventory (03:16:00) is right, but 03:14:07 / 03:14:11 are **first-ERROR times** (`TimeAxis.firstErrorTime`), not flip times. The agent scrubs to 03:14:07 (meaningful: at that instant pay-gw is down and checkout degraded) but the trace must say "first error", not "flipped". |
| Step 5: "C1's spike is error rate 61% in-window vs ~9% baseline" | **Wrong.** C1's linked service is pay-gw: in-window error rate **95.3%** (41 errors of 43 pay-gw lines in-window), baseline **0.0%** (the 03:12–03:14 baseline contains only L055/L056/L057, no errors). Spike component = 40 × 0.953 × attribution 1.0 = **38.14**. The "61% → 9%" figures are the **fix's expected effect on checkout post-fix** (11/18 checkout errors in-window → 1/11 post-fix), quoted in `fix.expected_effect` — a different service, a different comparison. Delete the "61% vs ~9%" attribution from the spike step. |
| Step 3: "C2's strongest support (L133)" / §3.3(b) "weakest support line" | **Undefined.** All four C2 support lines (L076, L097, L128, L133) match exactly **one** C2 pattern each ("pool" for L076/L097/L128, "connection wait" for L133). No line matches both, so there is no "strongest" or "weakest" by pattern-match strength anywhere on 4815. Delete "strongest support" wording. **Tie-break (binding): earliest support line wins** (chronologically first). |
| Step 2 conclusion: "C3 eliminated as a rival" | **Overstatement.** After the pull C3 scores 0.93 — not the 0.5 floor — and the design's reject rule does not fire (support is 1, not the floor). C3 still ranks #3 at 1.0%. Soften to **"C3 reduced to 1.0%, no longer a rival"**. The trace must not claim an elimination the room does not show. |
| "8 steps, ~10 s at 1.2 s/step" | **Inconsistent.** The verify alone is a 4 s animation. A run including verify is **~13 s minimum**. Re-time the video beat to ~13 s. |
| Step 3 inference: "the pool never actually exhausted" (from db staying OK) | **Judgement call, not a derivation.** db IS OK at 03:15:40 and never flips (all eight db `service_states` snapshots are `ok`; db is not in `causalOrder`) — that is checkable. But the bundle's own evidence is "pool 38/40 in use", i.e. near-exhaustion. The trace must say **"db stayed OK — pool pressure never became an outage"**, not "the pool never exhausted". |
| "19 matches" for "agent" (§1.3) | **20** substring matches on the live rules page. Substance unaffected. |

### 1.4 "Winnable" rhetoric (both judges)

**Defect:** the design says "The lane IS winnable as built, on process
evidence alone" (§0/§1.4) and "the cheapest $1,500 in the competition:
it is won on evidence War-Room already has" (§1.5). Both overstate it.
§6 decides the lane by Stage Two scores among eligible submissions,
and the eligible pool is likely most of the serious field (the whole
competition is "build with your AI agent").

**Correction (binding):** retire "on process evidence alone" and "won
on evidence War-Room already has". The honest framing, everywhere
(description, video, `AGENTIC-WORKFLOW.md`): **"Part A clears
eligibility and the Stage One gate; the lane is won on the four Stage
Two criteria against an almost-entirely-AI-built field, so the $1,500
depends on the same Innovation/Spatial/Technical/Polish scores as the
Android lane."**

### 1.5 "No code was written by hand" (both judges)

**Defect:** §2.2's draft — "No code was written by hand: every file in
this repository was produced by an agent" — is absolute, unverified
from the repo, and probably false as written (PICO sample content,
config files, any hand edit by Olly would falsify it). It must not
reach the submission description unproven.

**Correction (binding):** soften to a verifiable claim — **"Built
through an agentic workflow: all application code produced by agents
under Muse's orchestration, reviewed by independent agent panels, and
verified live on the emulator."** Before submission, the parent must
verify the claim (check whether Olly or anyone wrote code by hand in
the repo; check the PICO sample content attribution). If any part is
unverifiable, drop that part rather than risk a false sentence to the
sponsor.

### 1.6 Other corrections

- **Commit `1ed5da76`** (§2.4 of the design): appears only in the
  design doc; not corroborated in the workspace or memory (contrast
  `6d68c65b`, `19882f75`, which are). **Verify before citing to a
  sponsor; drop it if unverifiable.**
- **"The agent never reads `groundTruthCauseId`"** (§3.4 of the
  design): a design intent, not a verified fact (the field is public
  on the bundle). The implementation must include a grep/code-review
  check that `AgentInvestigator.kt` contains no reference to
  `groundTruth` (§4.3).
- **Auto-grab tension:** the user taps RUN once, the agent grabs
  minutes later without a per-grab tap. The existing rule ("only an
  explicit grab re-arranges the room") is preserved in letter (one
  explicit run authorises it) but stretched in spirit. **The video
  narration must not claim the user grabbed C1** — it must say the
  agent grabbed it on the user's instruction.
- **§3.7 generated-incident claims** ("on a `BAD_DEPLOY` incident the
  top cause IS C3"): untested, not verified. The property test (§4.3)
  is the proof; it does not exist yet. Do not assert generated-incident
  behaviour until the property test passes.

## 2. Workstream B — the Agent Investigator (revised policy v2)

### 2.1 What it is (unchanged from the design)

A deterministic agent that investigates the incident using the same
tools the user has, with a visible reasoning trace. Goal-directed
("Find the root cause and verify the fix"), tool-using (only the
existing public APIs, §2.5), self-revising (each step re-scores and
updates the working hypothesis), observable (every step in the trace).
Labelled "Agent Investigator — deterministic, no LLM, no cloud."
No LLM call, no API key, no cloud, no local model — by design.

### 2.2 The revised policy (binding — replaces design §3.3)

The loop runs one step at a time, ~1.2 s per step. A full
investigation is ~8 steps, ~13 s including the 4 s verify. The user
can pause, resume, or stop at any time; stopping leaves the room
exactly where the agent left it.

**State the agent keeps:** the tested-set (line ids already pulled;
checks already run), the step list, the working hypothesis (current
#1 cause id), and flags for whether the causal-order check and the
spike check have run. **Termination rule (binding):** a rule never
re-fires once its guard is set; "no rule fires" means **conclude**,
not loop. The 12-step cap is a safety bound only.

Each iteration, in priority order (first match wins):

1. **SENSE.** Read the current ranking (`Scorer.scoreBundle` with the
   current rejected/excluded sets), the top cause's breakdown, and the
   live evidence counts at the scrub time.
2. **PLAN — rule (a) Star-witness test (conditional).** If the top
   cause's *displayed* evidence line (resolved to its raw
   `LogLine.message` in `bundle.logLines` — NOT the curated
   paraphrase returned by `displayedEvidence`, which may differ) matches
   NO support pattern for that cause, but matches a RIVAL cause's
   support patterns, AND that line id is not in the tested-set —
   test it: pull the pin on that line and re-score. Add the line id
   to the tested-set.
3. **PLAN — rule (b) Rival elimination (unconditional, once per
   rival).** For each surviving rival in rank order (excluding the
   top cause), if that rival has not yet been tested: test it. The
   test is: scrub to the rival's earliest support line's timestamp
   and check its linked service's state at that time
   (`TimeAxis.stateAt`); then report the rival's support/contradict
   counts and whether its linked service ever flipped
   (`causalOrder` membership). Mark the rival tested. (Note: the
   test is a *check*, not a pull — the agent does not pull a rival's
   line unless rule (a) fires for it. The earliest-support-line
   tie-break is defined in §1.3.)
4. **PLAN — rule (c) Causal-order confirmation (unconditional, once).**
   Scrub to the first flip time (`TimeAxis.flipTimes` — the first
   non-OK snapshot; minute-granular, ties broken by first-ERROR time
   in `causalOrder`). Confirm whether the first-flipped service is
   the top cause's linked service. Report the causal chain
   (first-flipped → next → next) with the correct times (flip times
   from `flipTimes`, first-ERROR times from `firstErrorTime` — label
   each correctly, never conflate them). Mark (c) done.
5. **PLAN — rule (d) Spike confirmation (unconditional, once).**
   Read the top cause's spike component from its score breakdown
   (`RankedCause.breakdown.spike`). Report the linked service's
   in-window vs baseline error rates (recomputed by the agent — see
   §2.5 on the duplication trade-off) and whether the spike is the
   dominant component. Mark (d) done.
6. **PLAN — rule (e) Conclude.** If no rule above fires (all
   applicable tests done, or no test applies), grab the top cause (if
   not already grabbed) and proceed to fix-verify.
7. **ACT.** Perform the chosen action through the `RoomUiState`
   wrappers (§2.6) — never direct `RoomState` calls (they skip the
   Compose version bump; see §2.6).
8. **OBSERVE.** Re-score. Read the new ranking and the delta.
9. **REVISE.** Append a reasoning step to the trace (action, evidence
   observed as numbers, one-line conclusion). Update the working
   hypothesis.

**Termination:** the loop ends when (i) the fix is verified (goal
achieved), or (ii) rule (e) has run and the fix is verified, or (iii)
the step cap (12) is reached — in which case the trace says so
honestly ("12 steps, hypothesis unchanged — stopping, not
concluding") and the agent stops without grabbing. The agent never
loops forever and never concludes on weak evidence (it only grabs
when the hypothesis is stable after all applicable tests have run).

### 2.3 The reasoning trace (UI — unchanged from design §3.5, with two additions)

- A scrollable list in the control panel, below the cause cards. Each
  row: step number + scrub clock, action (icon + verb: TESTED, PULLED,
  SCRUBBED, GRABBED, VERIFIED, CONCLUDED), evidence as numbers, one
  short conclusion line (≤ 12 words per row).
- Header: **"Agent Investigator — deterministic, no LLM, no cloud."**
- Controls: **RUN INVESTIGATION** (becomes PAUSE while running, RESUME
  when paused, STOP ends it and leaves the room as-is). **The RUN
  button is disabled until `collapseStaged` is true** (the agent does
  not start during the ~7 s collapse staging; see §2.7).
- **Addition 1 (innovation judge demand #3 — non-scriptedness proof):**
  the trace records considered-and-rejected options. When a rule is
  evaluated and does NOT fire, the trace gains a short row: e.g.
  "C2 within 15pp? No — 76pp gap" (only when a rule is actually
  evaluated; do not spam the trace with every non-firing rule on
  every step — one row per rule evaluation, at most). This is what
  lets a video judge see the agent reasoning rather than playing a
  tape.
- **Addition 2:** the trace persists after the run ends (scrollable
  history); NEW INCIDENT clears it.
- Word budget: the trace is in the window, not the room —
  `roomWordCount()` is unaffected (verified by the technical judge:
  `roomVisibleWords` counts room placements only).

### 2.4 The investigation on INC-4815 (the policy's actual output — corrected numbers)

This table is what revised policy v2 **actually generates** on 4815.
The implementation test must assert it step by step, with these
numbers (all verified by the technical judge against the real bundle
via an independent Python port of `Scorer.kt`):

| Step | Agent action | Observation (numbers from `Scorer` / `TimeAxis`) | Conclusion |
|---|---|---|---|
| 1 | SENSE — read ranking | C1 82.9% (48 for · 2 against; breakdown support 34.64, pinned 10.0, spike 38.14, contradict −3.0), C2 10.9% (4 · 5), C3 6.2% (2 · 6; support 8.0, pinned 4.0, spike 0.93, contradict −7.0). Collapse 64/119/9/8. | Working hypothesis: C1. |
| 2 | Rule (a) — C1's displayed line L055 matches no C1 pattern ("connect timeout", "upstream 504") but matches C3's "config drift". ACT: pull L055. | Re-score: C3 5.93 → 0.93, share 6.2% → 1.0%. C1 unchanged at 79.78 (L055 never matched a C1 pattern, so it contributed nothing to C1); C1's share rises to 87.5%, C2's to 11.5% on renormalisation. Mechanism: L055 is C3's out-of-window support line (03:13:58, window starts 03:14:00) and a pinned match — pull costs C3 3.0 support (8.0 → 5.0) and 2.0 pinned (4.0 → 2.0); spike unchanged (0.93). | "L055 was C3's evidence, not C1's. C3 reduced to 1.0%, no longer a rival." |
| 3 | Rule (b) — test rival C2. ACT: scrub to L133 (03:15:40, C2's earliest support line) and check db's state. | db is OK at 03:15:40 and never flips (all eight db `service_states` snapshots are `ok`; db is not in `causalOrder`). C2's evidence: 4 support lines, 5 contradict. | "C2's evidence is real but weak: 4 lines, and db stayed OK — pool pressure never became an outage." |
| 4 | Rule (c) — causal-order confirmation. ACT: scrub to the first flip (03:14:00; pay-gw and checkout tie on flip time, ordered by first ERROR pay-gw 03:14:07, checkout 03:14:11; inventory flips 03:16:00). | The fault started at pay-gw (first in `causalOrder`) and spread pay-gw → checkout → inventory. pay-gw is C1's linked service. | "Causal order confirms C1: the fault started at the gateway." |
| 5 | Rule (d) — spike confirmation. ACT: read C1's breakdown. | C1 spike component 38.14 (dominant of 79.78). pay-gw error rate 95.3% in-window (41 of 43 pay-gw lines) vs 0.0% baseline (03:12–03:14 baseline contains only L055/L056/L057, no errors). Attribution 1.0. | "The spike is real and attributed to C1's patterns." |
| 6 | Rule (e) — hypothesis stable, all tests done. ACT: grab C1. | Room re-arranges around C1; fix panel appears. | "Root cause: Payment gateway timeout (C1)." |
| 7 | ACT: APPLY FIX → 4 s verify scrub 03:17 → 03:21:30. | Services recover; checkout 200s return. | "FIX VERIFIED — CHECKOUT RECOVERING 03:21." |
| 8 | CONCLUDE. | "Root cause C1, fix verified. C3 reduced to 1.0% (its star witness was its own evidence). C2 noted as a minor contributor." | Investigation complete. |

8 steps, ~13 s at 1.2 s/step including the 4 s verify. Every number
comes from `Scorer` / `TimeAxis` at the moment the agent reads it.

### 2.5 The agent's tools and the duplication trade-off (binding decision)

**Decision (binding): the agent DUPLICATES `Scorer.matches` and the
error-rate computation from public bundle data, in the new agent file.
No frozen file changes.** Rationale: it preserves the frozen-file
guarantee (the scorer is the single source of truth for *scoring*;
the agent's copies are read-only *queries* for its own tests, not a
second scorer). The drift risk is pinned by the parity tests (§4.3):
the agent's matcher must agree with `Scorer` on all 200 lines × all
causes on 4815, and its error-rate computation must reproduce C1's
spike component (38.14) exactly.

Why duplication is needed (technical judge §2, qualification 1):
`Scorer.matches` is **private** (`Scorer.kt:50`) and the error-rate
computation is a **local function inside `scoreBundle`**
(`Scorer.kt:193`, `errorRate`). The agent cannot obtain per-line
pattern-match counts or the linked service's in-window vs baseline
error rates from any public API. It recomputes both from public bundle
data (`bundle.logLines`, `bundle.windowStart/End`,
`cause.supportPatterns`). If a future implementer prefers a single
source of truth, that is a frozen `Scorer.kt` change and requires the
parent's explicit approval — do not do it silently.

**Tools table (all verified by the technical judge against the code):**

| Tool | Location | Notes |
|---|---|---|
| `Scorer.scoreBundle(bundle, rejectedIds, excludedLineIds)` | `Scorer.kt:178` | Full ranking + breakdowns |
| `Scorer.supportLines(bundle, causeId, excludedLineIds)` | `Scorer.kt:68` | Param named `excludedLineIds` |
| `Scorer.contradictLines(bundle, causeId, excludedLineIds)` | `Scorer.kt:88` | |
| `TimeAxis.causalOrder`, `flipTimes`, `stateAt`, `crossedAt`, `firstErrorTime` | `TimeAxis.kt:57,47,71,81,65` | All public. Note `flipTimes` are first non-OK *snapshots* (minute-granular); `firstErrorTime` is the first ERROR line. Label each correctly. |
| `RoomState.excludeLine / includeLine / toggleExcludedLine` | `RoomState.kt:65,71,78` | Via `RoomUiState` wrappers (§2.6), never directly |
| `RoomState.scrubTo` | `RoomState.kt:144` | Via `RoomUiState.scrubTo` |
| `RoomState.grab / release` | `RoomState.kt:203,215` | Via `RoomUiState.grab` |
| `RoomState.reject / restore` | `RoomState.kt:226,231` | Via `RoomUiState.reject` — agent uses reject ONLY when a cause's support drops to the floor AND its contradict exceeds its support after a pull (design §3.4 rule). On 4815 this never fires (C3 stays at 0.93). This is a policy promise enforced by code review, not an API constraint. |
| `RoomUiState.beginVerify / verifyProgress / completeVerify` | `RoomUiState.kt:309,326,336` | Via the existing verify driver (§2.7) |
| `RoomUiState.displayedEvidence(causeId)` | `RoomUiState.kt:416` | Returns the **curated paraphrase**, not the raw message. The agent must resolve the displayed line's id back to the raw `LogLine.message` in `bundle.logLines` for pattern matching. (For L055 both strings give the same verdict — luck, not design.) |
| `Cause.supportPatterns`, `RoomState.bundle`, `RankedCause.breakdown` | `Model.kt` | All public fields |
| `RoomUiState.liveSupportAtScrub / liveContradictAtScrub / livePinnedShown` | `RoomUiState.kt` | Public; used for live counts |

**The agent never reads `groundTruthCauseId`.** Enforced by a
grep/code-review check at implementation time (§4.3) — the field is
public on the bundle, so the check is necessary.

### 2.6 The ACT layer (binding — fixes the technical judge's qualification 2)

**Rule (binding): the agent acts ONLY through `RoomUiState` wrappers,
never through direct `RoomState` calls.** A direct `RoomState` call
changes state without bumping `RoomUiState.version`, so Compose never
recomposes and the room would not visibly respond.

- `grab` → `RoomUiState.grab(causeId)` (exists, bumps version).
- `scrubTo` → `RoomUiState.scrubTo(time)` (exists, bumps version).
- `reject` → `RoomUiState.reject(causeId)` (exists, bumps version).
- `excludeLine` → **NEW `RoomUiState.excludeLine(lineId)` (idempotent,
  non-frozen addition — see §3.2).** There is currently NO
  `RoomUiState.excludeLine()`; the only exclusion entry point is
  `togglePulledLine` (`RoomUiState.kt:183`), whose **toggle** semantics
  are hazardous for an agent that may re-test a line (a second call
  *restores* it — and combined with the termination bug it would flap
  L055 in and out of exclusion). The new wrapper calls
  `room.excludeLine` (idempotent: returns false if already excluded)
  and bumps the version. It must NOT call `toggleExcludedLine`.

### 2.7 Driver, pacing, and concurrency (binding)

**Driver shape:** copy `StagingDriver` (`WarRoomPanel.kt:269–310`) —
a `LaunchedEffect` keyed on a run id (`agentRunId`), a delay loop with
run-id guard checks, `CancellationException` handling. The verify
driver (`WarRoomPanel.kt:103–110`, keyed on `verifyRunId`, 4 s
`animateFraction` then `completeVerify`) is the second template.

**Pacing:** ~1.2 s per agent step (delay between steps). The verify
step is different: when the agent calls `beginVerify`, the driver
**waits** for `fixVerified` (it does not step on a timer during the
4 s verify) and only then appends the CONCLUDE step. The agent must
not call `scrubTo` / `grab` / `togglePulledLine` / `excludeLine`
while `fixApplying` — every one of those calls `cancelVerify()`
(`RoomUiState.kt:135,183,211`), so an agent step landing mid-verify
kills the verify it just started.

**Staging collision:** the RUN button is disabled until
`collapseStaged` is true. The agent never starts during the ~7 s
collapse staging and never cancels it.

**Rotation mid-run:** agent state lives in `RoomUiState` (which
survives rotation via `WarRoomViewModel` — the same instance held by
the Application). An in-flight agent run **pauses** on rotation (the
`LaunchedEffect` driver is cancelled; the state persists) and the user
resumes it. An in-flight verify cancels on rotation (documented
behaviour, `RoomUiState.kt:24–26`); if the agent was mid-verify, the
run pauses and the user re-taps RESUME (which re-runs `beginVerify`).

**State holder:** the agent's state (steps, tested-set, flags,
running/paused/done, run id) lives in `RoomUiState` as mutable state
(so Compose recomposes on each step and rotation preserves it).
`rerollIncident()` clears the agent state alongside the room state.
The **policy itself** is a pure, headless class
(`AgentInvestigator`, §3.1) operating on `RoomState` snapshots — not
logic embedded in a Composable `LaunchedEffect` — so the property test
(§4.3) can run without Compose.

## 3. Files to change (and frozen files)

### 3.1 NEW files

| File | Contents |
|---|---|
| `app/src/main/java/com/pico/warroom/AgentInvestigator.kt` | **The agent (pure Kotlin, no Android/Compose deps).** `AgentStep` data class (step number, clock, action enum, evidence text, conclusion text). `AgentInvestigator` class: the tested-set, the per-check done flags, the working hypothesis, the step list, and the pure policy function `nextAction(snapshot) -> AgentAction?` where `snapshot` is a plain data holder (ranking, breakdowns, displayed evidence ids, causal order, flip times, service states at scrub time, excluded ids). The duplicated `matches` + `errorRate` helpers (from public bundle data only — see §2.5). No reference to `groundTruthCauseId` anywhere (enforced by grep, §4.3). No Compose, no `LaunchedEffect`, no Android imports. |
| `app/src/test/java/com/pico/warroom/AgentInvestigatorTest.kt` | The test list in §4.3 (determinism, 4815 step-by-step with corrected numbers, termination regression, property test on all three templates, matcher parity, error-rate parity, step cap). |

### 3.2 MODIFY (non-frozen)

| File | Changes |
|---|---|
| `RoomUiState.kt` (NOT frozen) | (1) Add idempotent `excludeLine(lineId)` wrapper (§2.6). (2) Add agent state: `agentSteps: List<AgentStep>`, `agentRunning`, `agentPaused`, `agentDone`, `agentRunId` (all `mutableStateOf`, so Compose recomposes). (3) Add actions `startAgent()`, `pauseAgent()`, `resumeAgent()`, `stopAgent()`, `agentStep(action)` — each bumps `version`. (4) `rerollIncident()` clears agent state. (5) `startAgent()` is a no-op (button disabled) until `collapseStaged` is true. |
| `ui/WarRoomPanel.kt` (NOT frozen) | (1) `AgentDriver` Composable copying `StagingDriver`'s shape (keyed on `agentRunId`, delay loop, run-id guards, waits while `fixApplying`). (2) Reasoning trace UI below the cause cards + RUN INVESTIGATION / PAUSE / RESUME / STOP button (disabled until `collapseStaged`). (3) Trace rows ≤ 12 words each. |
| `ui/WarRoomRoom.kt` (NOT frozen) | **No changes required for this round.** The agent's work is visible through existing room responses (cards re-rank, wavefront moves, room re-arranges on grab). Do not add room UI for the agent in this round. |

### 3.3 FROZEN — do not touch

`Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`,
`Model.kt`, `Json.kt`, `incident-4815.json`. **No frozen-file changes
are needed** under the duplication decision (§2.5) and the
`RoomUiState.excludeLine` wrapper (§2.6). If the implementation
coordinator believes a frozen-file change is required, it must stop
and report back to the parent with the exact change and why — do not
make it silently.

### 3.4 Root top padding

**Never reduce the root top padding below `dp(80f)`** in the panel
layout (the headline must stay below the 128px system ActionBar).
This constraint applies to the trace UI as well — the trace goes
below the cause cards, never above the headline.

## 4. Test plan (binding)

### 4.1 Where tests live

- `AgentInvestigatorTest.kt` (new) — policy tests, headless, no
  Compose, no emulator.
- `RoomUiStateTest.kt` (extend) — agent wiring tests (actions, version
  bumps, re-roll clearing, exclude idempotency).

### 4.2 Test list — `AgentInvestigatorTest.kt`

| # | Test | Asserts |
|---|---|---|
| 1 | Determinism | Same bundle (4815) run twice → identical step lists (same actions, same numbers, same order). |
| 2 | 4815 step-by-step | The exact 8 steps of §2.4, with the corrected numbers: C3 5.93 → 0.93, share 6.2% → 1.0%; C1 spike 38.14; pay-gw flip 03:14:00; first ERROR pay-gw 03:14:07, checkout 03:14:11; inventory flip 03:16:00; db OK at 03:15:40; pay-gw 95.3% vs 0.0% baseline. Each step's action, evidence, and conclusion. |
| 3 | Termination regression (the §1.1 bug) | Agent concludes on 4815 (grabs C1 and reaches the verify step) within the 12-step cap; L055 is pulled exactly once; rule (a) never re-fires after the pull. This test must FAIL against the design's §3.3 policy (no tested-set) and PASS against revised policy v2. |
| 4 | **Property test (the load-bearing proof)** | For each of the three generator templates (`UPSTREAM_TIMEOUT`, `DB_POOL_EXHAUSTION`, `BAD_DEPLOY`), generate an incident with a fixed seed, run the agent headlessly to completion, and assert it concludes with the true cause (`TRUE_CAUSE_FOR_TEMPLATE`) as #1. The agent never reads `groundTruthCauseId` — assert by grep that `AgentInvestigator.kt` contains no reference to `groundTruth` (run as a test that reads the source file). Use at least 3 seeds per template (9 incidents). |
| 5 | Matcher parity | The agent's duplicated `matches` agrees with `Scorer` on all 200 lines × all causes on 4815 (compare against `Scorer.supportLines` / `contradictLines` membership). Any disagreement fails the test. |
| 6 | Error-rate parity | The agent's duplicated error-rate computation reproduces C1's spike component (38.14) and C3's (0.93) exactly on 4815. |
| 7 | Step cap | On a synthetic bundle where no rule fires and the hypothesis is already stable (construct one by taking 4815 and pre-excluding L055 + pre-marking all checks done — or a minimal hand-built bundle), the agent stops at the cap with "hypothesis unchanged — stopping, not concluding" and does not grab. |
| 8 | Rival elimination order | On 4815, rule (b) tests rivals in rank order (C2 before C3 — C3 is already reduced to 1.0% by rule (a) but is still tested as a rival if not yet marked tested; assert the order). |
| 9 | No-ground-truth grep | `AgentInvestigator.kt` source contains no occurrence of `groundTruth` (case-insensitive). |

### 4.3 Test list — `RoomUiStateTest.kt` (additions)

| # | Test | Asserts |
|---|---|---|
| 10 | Agent actions | `startAgent()` → running, `pauseAgent()` → paused, `resumeAgent()` → running, `stopAgent()` → not running; steps append in order; `version` bumps on each. |
| 11 | excludeLine idempotent | Calling `excludeLine("L055")` twice leaves L055 excluded (does not toggle back). Contrast with `togglePulledLine` (which would restore it). |
| 12 | Re-roll clears agent | After `rerollIncident()`, agent steps are empty, running is false, tested-set is empty. |
| 13 | Agent waits for staging | `startAgent()` is a no-op (or the button state is disabled) while `collapseStaged` is false. |
| 14 | Room word count unaffected | `roomWordCount()` stays ≤ 51 with the agent trace present (the trace is in the panel, not the room). |

### 4.4 Canonical test run

Run `./gradlew testDebugUnitTest` on the Mac (canonical task — it
passed on the Mac in 8 s for Build 6 and 11 s for Build 7; it wedges on
the 1.5-CPU VM). **Target: all tests pass, including the 9 new agent
tests + 5 new RoomUiState tests (112+ total).** Report the exact
count and the APK md5 + byte size. Sync the built source back to the
VM copy (`spike-build/war-room/`) byte-for-byte (md5) before handing
off.

## 5. Workstream A — Agentic-lane evidence package (implementation steps)

No code. Produce these before the 1 Feb 2027 deadline, as part of the
Devpost submission. The parent (not the implementation coordinator)
owns the final submission text — this section specifies what to
produce so the parent can finalise it.

### 5.1 `AGENTIC-WORKFLOW.md` (repo root — write at submission time)

One page: the tools and models used (§5.2); the orchestration shape
(one orchestrator → subagent teams → independent verification); the
four "effective use" facts (§5.3) with links to the underlying
records; a "how to verify" section (clone the repo, read
`council-loops/loop-4/SYNTHESIS.md` for the disproof story, check the
commit history). This file is the sponsor's entry point if they
request prompt logs / chat history.

### 5.2 Tools-and-models list (Devpost description)

Use the draft in design §2.2, **with the §1.5 correction applied**
("Built through an agentic workflow: all application code produced by
agents under Muse's orchestration, reviewed by independent agent
panels, and verified live on the emulator" — NOT "No code was written
by hand"). Verify every model name at submission time (gpt-6.2-sol
standing, Astra 6.2 extra-high — both recorded in MEMORY.md; drop any
name that cannot be verified). Verify commit `1ed5da76` before citing
it; drop it if unverifiable (contrast `6d68c65b`, `19882f75`, which
are verified).

### 5.3 The four "effective use" facts (for the description / video)

1. Orchestration, not prompting (4 council loops, 12 fresh judges,
   researcher + principal-engineer teams, 6+ implementation
   coordinators — all in parallel, all with written briefs).
2. Independent verification caught real errors (Loop 3's occlusion
   finding disproved live by Loop 4 with pixel measurements; Loop 1's
   L055 star-witness flaw).
3. The PICO CLI was the agent's hands (setup, emulator, AVD, install,
   screencap, logcat — all via `pico-cli` 0.7.0).
4. Live verification, not builder reports (every build verified on
   the real emulator, md5-checked APKs, before being accepted).

### 5.4 Video beat (Agentic lane, ~20 s of the <3 min video)

Required by §4: "explain in the demonstration video how they used the
AI agent to build the Project." Suggested narration (Paloma, speed
100):

> "War-Room wasn't written by hand. It was built by an AI agent —
> Muse — working with the PICO CLI: one orchestrator directing teams
> of specialist agents, four rounds of independent judging, and every
> build verified live on the emulator before it was kept. The council
> caught real mistakes a single prompt would have shipped — including
> one it had to disprove with a screenshot."

Show, while this plays: the council-loops directory / a judge report /
the b7-panel.png live frame. **Note the narration says "wasn't written
by hand" — this is the §1.5 claim in spoken form. Before recording,
the parent must verify it (see §1.5); if unverifiable, change the
line to "War-Room was built by an AI agent — Muse — working with the
PICO CLI" and drop the "wasn't written by hand" clause.**

### 5.5 Prompt-log preservation plan (binding — fixes the judges' gap)

The rules name "prompt logs or chat history" as the evidence the
sponsor may request. Council-loop records are reports *about* the
workflow, not prompt logs. Before submission, the parent must
establish concretely:

1. **What exists:** the Muse conversation history for this chat
   (the Pico Space Program side chat), including every coordinator
   brief and every judge report. Determine whether it is exportable
   by the entrant (check the app's export function; if it is not
   exportable, record that fact).
2. **Where it lives:** note the location (chat id, export file path)
   in `AGENTIC-WORKFLOW.md`.
3. **How it reaches the sponsor:** if exportable, keep a redacted
   export (credentials, one-time codes, passwords removed) ready to
   share through the sponsor's own channel. If not exportable, state
   in `AGENTIC-WORKFLOW.md` that the council-loop records +
   `AGENTIC-WORKFLOW.md` are the substitute evidence, and that the
   chat history is available for the sponsor to inspect via the
   entrant's account on request.
4. **Do not** put raw chat transcripts, API keys, passwords, or
   one-time codes in the repo or the submission.

This plan must be completed (not deferred) before the submission is
finalised — it is a known gap, and the sponsor may ask.

### 5.6 Honest framing (binding — applies to description, video, and `AGENTIC-WORKFLOW.md`)

Everywhere, use the §1.4 corrected framing: **"Part A clears
eligibility and the Stage One gate; the lane is won on the four Stage
Two criteria against an almost-entirely-AI-built field."** Do not use
"winnable on process evidence alone" or "the cheapest $1,500 … won on
evidence War-Room already has" anywhere in submission materials.

## 6. What this round does NOT do (Innovation 9 — follow-up loop)

Both judges agree Innovation 9 needs more than this round. The
follow-up loop (after this round is verified live) should pick at
least the first item, plus one of the rest:

1. **Evidence fan made real (v2-03) with the agent acting on it.**
   Evidence as fanned cards in space; the agent (or user) pulls a
   card out of the fan, and the re-score is visible on the room
   mirrors. This fuses the agent with a genuinely spatial interaction.
2. **Or a second incident mode:** two re-rolled incidents side by
   side, the agent investigating one while the user works the other.
3. **Non-scriptedness proof on camera:** run the agent in the video
   on a freshly generated incident (NEW INCIDENT → RUN INVESTIGATION
   on an unseen seed), and show the trace recording
   considered-and-rejected options — so a judge can see it reasoning
   rather than playing a tape. (The trace already records rejected
   options per §2.3 addition 1; the video must show it on a fresh
   seed.)
4. **One new spatial capability** Build 7 doesn't already use
   (hand/eye input, a panel outside the frontal cone, multi-window
   layout) as part of the investigation.

Do not claim Innovation 9 for this round. The target is 8.

## 7. Implementation sequence (for the coordinator)

1. **Gate check:** confirm the Loop 4 legibility pass is verified live
   by the parent. If not, stop — do not start Workstream B.
2. **Auto-demo reconciliation:** check whether the legibility round
   shipped a scripted auto-demo (§0). Decide: build the agent as the
   auto-demo, or replace the script.
3. **Pure policy first:** write `AgentInvestigator.kt` + `AgentInvestigatorTest.kt`
   (tests 1–9). Run the headless tests. Do not touch UI until the
   policy passes, including the property test on all three templates.
4. **Wiring:** `RoomUiState.excludeLine` + agent state + actions;
   `WarRoomPanel` driver + trace UI. Extend `RoomUiStateTest` (tests
   10–14).
5. **Canonical test run on the Mac** (`./gradlew testDebugUnitTest`).
   Target: all tests pass (112+). Report the exact count, APK md5,
   byte size.
6. **Sync to the VM** byte-for-byte (md5) and write the implementation
   note in this directory (`IMPLEMENTATION-NOTE.md`): what changed,
   test results, APK md5, and any honest gaps.
7. **Hand off to the parent** for live verification, then a Loop 5
   re-score (fresh judges) on the built agent.

**Do NOT:** modify frozen files; start the emulator or take
screenshots (the parent verifies live); build the Innovation-9 items
(§6) in this round; put raw chat transcripts or credentials in the
repo.

## 8. Judge scores (for the record)

| Judge | Criterion | Score |
|---|---|---|
| Innovation | Innovation (design) | **8 / 10** |
| Innovation | Agentic-lane fit | **8 / 10** |
| Technical | Technical credibility | **6 / 10** |
| Technical | Agentic-lane fit | **9 / 10** |

**Consensus:** §1 verdict correct (Loop 4 was wrong on the Agentic
lane); Part A is the right packaging and should be done regardless of
Part B; the in-app agent lifts Innovation 7 → 8 (not 9) once the
policy is corrected as specified above; the single biggest risk was
the non-terminating policy (§1.1), now fixed by the tested-set +
"no rule fires = conclude" rule.

## 9. Sources

- Design: `AGENTIC-DESIGN.md` (same directory).
- Judge reports: `judge-innovation.md`, `judge-technical.md` (same
  directory).
- Loop 4 synthesis: `council-loops/loop-4/SYNTHESIS.md`.
- Devpost rules (live, crawled 29 Nov 2026 18:40 UTC):
  https://pico-space-program.devpost.com/rules (§8 prize table; §4
  Project Requirements, Development tools, submission validity; §6
  Stage One, Stage Two). Main page (same crawl):
  https://pico-space-program.devpost.com/ (Award Categories).
- App source: `spike-build/war-room/app/src/main/java/com/pico/warroom/`
  — `Scorer.kt`, `RoomState.kt`, `RoomUiState.kt`, `TimeAxis.kt`,
  `TriageState.kt`, `Model.kt`, `WarRoomApp.kt`,
  `WarRoomViewModel.kt`, `ui/WarRoomPanel.kt`, `ui/WarRoomRoom.kt`,
  `IncidentGenerator.kt`. Bundle:
  `spike-build/w1/incident-4815.json`.
