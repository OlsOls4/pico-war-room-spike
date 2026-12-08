# Agentic flow for War-Room — design

**Date:** 29 Nov 2026. **Build the design targets:** Build 7 (APK md5
`70794550e74841b426c62c30d077b151`, 98/98 tests), plus the legibility +
auto-demo round currently being implemented by a separate coordinator.
**Loop 4 scores this design must lift:** Innovation 7, Spatial 6–7,
Technical 8, Polish 6–7, total 27–29/40. **Deadline:** 1 Feb 2027
12:00 PT. **Status:** RESEARCH + DESIGN + PLAN only — no app code was
modified, nothing was built on the Mac, no emulator was started.

## 0. The one-paragraph version

The Agentic Workflow lane does **not** require an agent inside the app.
Loop 4's headline finding on this point is wrong, and this document
proves it from the live rules. The lane rewards the *development*
workflow — War-Room was built through an orchestrated multi-agent
workflow (Muse + subagent teams + council loops + PICO CLI), which is
already done and only needs to be packaged as submission evidence.
Separately, and because it lifts Innovation for the Android $10,000
lane, this design adds a **real deterministic Agent Investigator inside
the app**: a goal-directed loop (sense → plan → act → observe →
revise) that investigates the incident using the same tools the user
has, tests each hypothesis against the evidence, and shows its reasoning
as a visible trace in the room. It is honest — deterministic, labelled
as such, never faking an LLM — and it needs no frozen-file changes.

## 1. STEP 1 — What the Agentic Workflow track actually rewards (LIVE, 29 Nov 2026)

All quotations below are verbatim from the live Devpost rules
(https://pico-space-program.devpost.com/rules, crawled 29 Nov 2026
18:40 UTC) and the live main page
(https://pico-space-program.devpost.com/, crawled the same minute).
Section numbers are the rules' own.

### 1.1 The verdict

**The lane rewards (a) the DEVELOPMENT process — building the app
through an agentic AI development workflow. It does NOT require (b) an
agentic flow inside the app. Not (c) both. Only (a).**

The prize-table description is the most direct statement. Rules §8
(Prizes):

> | Best Use of Agentic Workflow | $1,500 (USD) | 1 | **Submissions
> built through agentic AI development workflows, such as the PICO CLI
> with an AI coding agent** |
>
> | Runner-Up: Best Use of Agentic Workflow | $1,000 (USD) | 1 |
> **Submissions built through agentic AI development workflows, such
> as the PICO CLI with an AI coding agent** |

"Built through" — the workflow that built the submission. Nothing
about what the app does at runtime.

The main page states the same contrast explicitly, and it is the
clearest proof the two categories are different things:

> - **Best Use of Frontier Models:** frontier AI models built into
> your app, powering what users see and do in the spatial experience.
> - **Best Use of Agentic Workflow:** your app built with an AI coding
> agent, for example the PICO CLI with Claude Code or Codex.

Frontier Models = a model built INTO the app. Agentic Workflow = the
app BUILT WITH an AI coding agent. The distinction is drawn by the
organisers themselves, in one paragraph.

### 1.2 The five supporting rule passages

**Rules §4, Project Requirements — "What to Create":**

> Entrants must create a working spatial application for PICO's new XR
> platform … (AI-assisted development workflows, such as the PICO CLI
> with an AI coding agent, are highly encouraged and **are required for
> the Best Use of Agentic Workflow and Best Use of Frontier Models
> categories**), that runs on the PICO Platform or the official PICO
> emulator…

**Rules §4, Development tools:**

> AI-assisted development workflows, such as the PICO CLI with an AI
> coding agent, are highly encouraged and are required for the Best Use
> of Agentic Workflow and Best Use of Frontier Models categories. **If
> AI tools were used, the text description must list the AI tools and
> models used, and Sponsor may request prompt logs or chat history as
> evidence. Entrants competing in those two categories must also explain
> in the demonstration video how they used the AI agent to build the
> Project.** The Entrant remains responsible for all submitted code and
> content.

Three evidence obligations follow from this passage, and only these
three: (1) the text description lists the AI tools and models used;
(2) prompt logs or chat history must be producible on request; (3) the
demo video must explain how the AI agent was used to build the project.
Note the verb: "how they used the AI agent **to build the Project**" —
again, the build, not the runtime.

**Rules §6, Stage One (pass/fail gate):**

> For the Best Use of Agentic Workflow and Best Use of Frontier Models
> categories, Stage One also checks that **the Project was built with
> AI-assisted development workflows, such as the PICO CLI with an AI
> coding agent**.

Stage One is a pass/fail viability gate. For this lane it checks the
build workflow. An entry that was built with an AI coding agent passes;
one that was not, fails. Nothing in Stage One examines the app for an
in-app agent.

**Rules §6, Stage Two — Technical Implementation (25%):**

> 3. Technical Implementation (25%): Reliability and performance on the
> PICO Platform or emulator, correct use of the PICO Spatial SDK or game
> engine integration, and, **where used, effective use of AI-assisted
> workflows and the PICO CLI (highly encouraged for all Projects and
> required for the Best Use of Agentic Workflow and Best Use of Frontier
> Models categories).**

"Effective use of AI-assisted workflows" is a Technical Implementation
criterion — it scores how well the workflow was used, not whether the
app contains an agent.

**Rules §4, submission validity:**

> Submissions that are incomplete, late, obscene, offensive, generated
> by automated means (for example, bots or scripts that create
> submissions or activity in bulk; **using AI coding agents to build
> the Project is permitted and encouraged**), or submitted by anyone
> other than the Entrant or its Representative are void.

Using AI coding agents to build is "permitted and encouraged" — the
rules affirmatively bless the workflow War-Room used.

### 1.3 What the rules never say

A full-text search of the rules for "agent" (19 matches) finds every
occurrence is either (i) an AI coding agent in development, (ii) the
legal definition of "agents" of Promotion Entities (§3), or (iii) the
category name itself. **No passage anywhere in the rules requires,
rewards, or even mentions an agent, agentic loop, or autonomous
behaviour inside the submitted app for the Agentic Workflow lane.**
The only category that requires anything inside the app is Frontier
Models ("integrate frontier AI models into the spatial experience",
§8) — and War-Room does not chase that lane (no frontier model is
integrated, by design: keyless, zero cloud calls).

### 1.4 Loop 4 was wrong — and why it matters

Loop 4's synthesis states:

> "The Best Use of Agentic Workflow ($1,500) lane is not winnable as
> built — there is no agent and no agentic workflow in the app;
> 'deterministic-first/LLM-last' currently means the LLM never runs.
> Either build a real agentic loop or stop aiming at that lane."

That finding assumed reading (b) — that the lane rewards an in-app
agent. The live rules prove reading (a). **The lane IS winnable as
built**, on process evidence alone, because War-Room was built through
an agentic AI development workflow:

- **Muse** (Meta's personal AI agent) orchestrated the build from the
  first prompt ("Start now", 26 Nov) through every wave, loop and fix
  round, delegating to subagent teams.
- **Coordinated subagent panels** did the work: council judges
  (4 loops, 12 fresh judges), researcher teams, principal software
  engineer teams, UI/UX specialists, implementation coordinators
  (Waves 1/2a/2b, Wave 3 rewrite, fix round, legibility round).
- **The PICO CLI** (`pico-cli` 0.7.0) was used throughout: setup,
  emulator install, AVD creation, emulator start, APK install — the
  exact "PICO CLI with an AI coding agent" pattern the rules name.
- **The evidence trail is already in the repo:** `council-loops/`
  (Loop 1/2/3/4 syntheses, judge reports, wave notes, spike reports),
  `ui-redesign/` (concept judging + de-text records), `spike-build/`
  (STEP0-DIAGNOSIS, OVHCLOUD-ROUTE), and the GitHub commit history
  (commits `6d68c65b`, `19882f75`).

The correction does not make the in-app agent pointless — it changes
*why* we build it. The in-app Agent Investigator (§3) is justified
by the Android $10,000 lane (Innovation, currently 7), not by the
Agentic lane. And it gives the video a second agentic beat, which
strengthens the Agentic-lane story without being required for it.

### 1.5 The cash at stake

| Prize | Amount | What decides it |
|---|---|---|
| Best Android Track Submission | $10,000 | Stage Two scores (Innovation 25%, Spatial 25%, Technical 25%, Polish 25%) |
| Runner-Up: Best Android | $5,000 | Same |
| Honourable Mentions: Best Android (3rd–10th) | $1,000 × 8 | Same |
| Best Use of Agentic Workflow | $1,500 | Built through an agentic AI development workflow (§8) + Stage One gate (§6) + Stage Two scores |
| Runner-Up: Best Use of Agentic Workflow | $1,000 | Same |
| Most Viral on Social | $500 × 4 | Public engagement (separate) |

Max two prizes per entrant, max one per track/category (§8). So the
realistic ceiling for War-Room is **Android $10,000 + Agentic $1,500
= $11,500**, or Android $5,000 + Agentic $1,500, or an Android
Honourable Mention $1,000 + Agentic $1,500. The Agentic lane is the
cheapest $1,500 in the competition: it is won on evidence War-Room
already has, not on a feature it must still build.

## 2. Part A — The Agentic-lane evidence package (no code)

This is the submission evidence that makes the Agentic Workflow lane
winnable. It is packaging, not engineering. It must be produced before
the 1 Feb 2027 deadline as part of the Devpost submission, and it is
independent of the in-app agent (§3).

### 2.1 What the rules require (checklist)

- [ ] **Text description lists the AI tools and models used** (§4
      Development tools — mandatory for this lane).
- [ ] **Prompt logs / chat history producible on request** (§4 —
      "Sponsor may request prompt logs or chat history as evidence").
- [ ] **Demo video explains how the AI agent was used to build the
      project** (§4 — mandatory for this lane).
- [ ] **Stage One gate**: the project was built with AI-assisted
      development workflows (§6) — satisfied by the evidence below.
- [ ] **Technical Implementation**: "effective use of AI-assisted
      workflows and the PICO CLI" (§6) — the workflow narrative must
      show effectiveness, not just use (see §2.3).

### 2.2 The tools-and-models list (Devpost description)

Draft text for the submission description (to be finalised at
submission time; model names only as verified — do not invent any):

> War-Room was built entirely through an agentic AI development
> workflow. The orchestrator is **Muse** (Meta's personal AI agent),
> working with the **PICO CLI 0.7.0** for setup, emulator management
> and APK install. Muse delegated the work to coordinated subagent
> teams: independent council judges (four scoring loops, twelve fresh
> judges), researcher teams, principal software engineer teams, UI/UX
> specialists, and implementation coordinators — each working in its
> own session with a written brief, each verifying its own claims
> against the live emulator or the code before reporting back. Second
> opinions on the hardest calls were taken from **OpenAI's gpt-6.2**
> models via the API (standing model gpt-6.2-sol; Astra 6.2 at
> extra-high effort for endgame decisions). No code was written by
> hand: every file in this repository was produced by an agent under
> Muse's orchestration, reviewed by an independent agent panel, and
> verified live on the PICO emulator before being kept.

Caution: the OpenAI second-opinion models are named here because they
are recorded in MEMORY.md (gpt-6.2-sol standing, Astra 6.2 extra-high
authorised 24 Nov). If the parent cannot verify a model name at
submission time, drop that sentence rather than risk an inaccurate
claim. The Muse + PICO CLI + subagent-teams claim is the load-bearing
one and is fully verifiable from the repo.

### 2.3 The workflow narrative (what "effective use" means)

The judges score "effective use of AI-assisted workflows", not mere
use. The narrative must show the workflow *did work that a single
prompt could not*. Four facts, each verifiable in the repo:

1. **Orchestration, not prompting.** One orchestrator (Muse) ran
   4 council loops, ~12 fresh judges, researcher and principal-engineer
   teams, and 6+ implementation coordinators — all in parallel,
   all with written briefs, all reporting back for synthesis. The
   repo's `council-loops/` directory is the paper trail.
2. **Independent verification caught real errors.** Loop 3's
   occlusion finding (middle four service chips hidden behind the
   window) was derived from geometry and stated as a fix; live
   verification on the emulator (Loop 4) disproved it with pixel
   measurements, and the fix was cancelled. Loop 1 caught the L055
   star-witness flaw (C1's displayed line matched no C1 support
   pattern). A single-agent build would have shipped both errors.
3. **The PICO CLI was the agent's hands.** Every emulator operation
   (setup, install, AVD create, start, APK install, screencap, logcat)
   was driven by the agent through `pico-cli` 0.7.0 — the exact
   "PICO CLI with an AI coding agent" pattern the rules name.
4. **Live verification, not builder reports.** Every build was
   verified by an independent pass on the real emulator (screenshots
   in `~/workspace/pico-mac/`, md5-checked APKs) before being
   accepted. The workflow's discipline is itself the evidence of
   effectiveness.

### 2.4 The evidence files (what to point the sponsor at)

| Evidence | Location | What it proves |
|---|---|---|
| Council loop records (syntheses, judge reports, wave notes, spike reports) | `council-loops/loop-1/` … `loop-4/` (+ `loop-5-agentic/` for this design) | Multi-agent orchestration with independent judging |
| UI redesign records (concept judging, de-text) | `ui-redesign/` | Agent-led design iteration with judging |
| Technical log | `spike-build/STEP0-DIAGNOSIS-2026-11-26.md` | Agent-driven infrastructure work (OVHcloud, Mac, emulator) |
| GitHub history | https://github.com/OlsOls4/pico-war-room-spike (commits `1ed5da76`, `6d68c65b`, `19882f75`) | The build's progression, all agent-produced |
| Workflow summary | **NEW: `AGENTIC-WORKFLOW.md` at the repo root** (to be written at submission time; see §2.5) | One-page summary tying the above together for a judge who will not read 40 files |

### 2.5 New file: `AGENTIC-WORKFLOW.md` (repo root, at submission time)

A one-page summary (not a dump) with: the tools and models used; the
orchestration shape (one orchestrator → subagent teams → independent
verification); the four effectiveness facts (§2.3) with links to the
underlying records; and a short "how to verify" section (clone the
repo, read `council-loops/loop-4/SYNTHESIS.md` for the disproof story,
check the commit history). This file is the sponsor's entry point if
they request prompt logs / chat history — it tells them where the
evidence lives instead of handing them a raw chat export.

**Do not** include raw chat transcripts, API keys, passwords, or
one-time codes in the repo or the submission. Prompt logs, if
requested, are shared through the sponsor's own channel, redacted for
credentials.

### 2.6 The video beat (Agentic lane, ~20 seconds of the <3 min video)

Required by §4: "explain in the demonstration video how they used the
AI agent to build the Project." Suggested beat (narration, Paloma,
speed 100, per the standing TTS rule):

> "War-Room wasn't written by hand. It was built by an AI agent —
> Muse — working with the PICO CLI: one orchestrator directing teams
> of specialist agents, four rounds of independent judging, and every
> build verified live on the emulator before it was kept. The council
> caught real mistakes a single prompt would have shipped — including
> one it had to disprove with a screenshot."

Show, while this plays: the council-loops directory / a judge report /
the b7-panel.png live frame. Keep it to ~20s — the video's job is the
app, not the process.

## 3. Part B — The in-app Agent Investigator (Android lane, Innovation)

### 3.1 Why build it (the honest justification)

The Agentic lane does not need it (§1). It is built because it lifts
the Android $10,000 lane:

- **Innovation (7 → 8, possibly 9):** Loop 4's 9/10 achievability
  says Innovation needs "one more genuinely new interaction that only
  works in 3D" and names as the strongest candidate "the v2-03
  evidence fan made real — evidence as fanned cards in space you pull
  out, with the re-score visible on the room mirrors — or a second
  incident mode". The Agent Investigator is that interaction, made
  concrete: the user watches an investigator work the evidence in the
  room, and the room re-arranges around its conclusions. It is also
  the first beat in the demo that is *agentic* in the product sense —
  the app does something on its own, for a reason, with a visible
  trace — which is exactly what "Innovation & Creativity" rewards.
- **It makes pull-the-pin demonstrable.** Pull-the-pin is the most
  inventive interaction War-Room has (Loop 4, unanimous) and it has
  never been demonstrated live — adb tap is dead on this emulator and
  the tap hook does not surface. The agent *is* the demonstration: it
  pulls the pin itself, on camera, with the re-score visible. The
  video can finally show the entry's best beat.
- **It subsumes the scripted auto-demo.** The legibility round is
  adding a "debug trigger / scripted auto-demo" to unblock the video.
  A canned script and an agent are two mechanisms for the same job.
  The agent replaces the script: the auto-demo *is* the agent running
  its investigation. One mechanism, not two (see §3.8).

### 3.2 What it is

A **deterministic agent** that investigates the incident on the user's
behalf, using the same tools the user has, and shows its reasoning as
it works. It implements the agentic pattern honestly:

- **Goal-directed:** its goal is stated up front — "Find the root
  cause and verify the fix."
- **Tool-using:** its only tools are the existing public APIs of the
  frozen scorer and state machine (§3.4). It cannot invent evidence,
  read ground truth, or touch anything the user cannot touch.
- **Self-revising:** each step ends by re-scoring and updating its
  working hypothesis; a test that changes the ranking changes the
  plan.
- **Observable:** every step is written to a reasoning trace the user
  watches in real time (§3.5).

It is **not** an LLM. There is no model call, no API key, no cloud,
no local model in the emulator — by design (the app is keyless, zero
cloud calls by default, and must work offline in the emulator). The
trace header says so: "Agent Investigator — deterministic, no LLM, no
cloud." The honesty is the point: a deterministic agent that shows its
work is more credible than a fake LLM that pretends to think.

### 3.3 The agent loop (sense → plan → act → observe → revise)

The loop runs one step at a time, ~1.2 s per step (watchable pace;
the video can show it, a human can follow it). A full investigation
is ~8–12 steps, ~10–15 s. The user can pause, resume, or stop at any
time; stopping leaves the room exactly where the agent left it (every
agent action is a normal user action, so the state is always valid).

Each iteration:

1. **SENSE.** Read the current ranking (`Scorer.scoreBundle` with the
   current rejected/excluded sets), the top cause's score breakdown
   (support / pinned / spike / contradict), and the live evidence
   counts at the scrub time.
2. **PLAN.** Pick the highest-information next test, by a fixed
   deterministic policy (priority order — first match wins):
   - **(a) Star-witness test.** If the top cause's *displayed*
     evidence line matches NO support pattern for that cause, but
     matches a RIVAL cause's support patterns — test it: pull the pin
     on that line and re-score. (This is the Loop 1 star-witness
     flaw made into an agent behaviour. On INC-4815 the displayed
     line is L055; it matches no C1 pattern and matches C3's
     "config drift".)
   - **(b) Weakest-link test.** Else, if the #2 cause is within 15
     percentage points of #1, or the #1 cause's contradict count
     exceeds half its support count — test the #1 cause's weakest
     support line (the earliest support line with the lowest
     pattern-match strength, i.e. the one matching the fewest
     patterns): pull it and re-score.
   - **(c) Causal-order test.** Else, if the causal chain
     (`TimeAxis.causalOrder`) contradicts the ranking — i.e. the
     first-flipped service is not the top cause's linked service —
     scrub to that service's flip time and check what evidence was
     live then.
   - **(d) Spike test.** Else, if the top cause's spike component is
     0 (no error-rate spike on its linked service), check the linked
     service's error rate in-window vs baseline and report it.
   - **(e) Conclude.** Else the hypothesis is stable: grab the top
     cause (if not already grabbed) and proceed to fix-verify.
3. **ACT.** Perform the chosen action through `RoomState`'s public
   API (`excludeLine`, `scrubTo`, `grab`) or `RoomUiState`'s
   (`beginVerify`). The action is identical to the user tapping the
   same control — the room responds the same way (cards re-rank,
   wavefront moves, room re-arranges).
4. **OBSERVE.** Re-score. Read the new ranking and the delta
   (which cause moved, by how much, and why — the breakdown
   component that changed).
5. **REVISE.** Append a reasoning step to the trace (what it did,
   what it observed, what it concluded). Update the working
   hypothesis. If the ranking is stable and the top cause's evidence
   is strong (support >> contradict, spike > 0), move to CONCLUDE.

Termination: the loop ends when (i) the fix is verified (the goal is
achieved), or (ii) no policy rule matches and the hypothesis is
stable (conclude with the current #1), or (iii) the step cap (12
steps) is reached — in which case the trace says so honestly ("12
steps, hypothesis unchanged — stopping, not concluding") and the agent
stops without grabbing. The agent never loops forever and never
concludes on weak evidence.

### 3.4 The agent's tools (all existing, all public, all deterministic)

| Tool | Source | What it returns / does |
|---|---|---|
| `Scorer.scoreBundle(bundle, rejectedIds, excludedLineIds)` | `Scorer.kt` (frozen) | Full ranking + per-cause breakdown (support / pinned / spike / contradict) + collapse accounting |
| `Scorer.supportLines(bundle, causeId, excluded)` | `Scorer.kt` (frozen) | A cause's support lines, earliest first |
| `Scorer.contradictLines(bundle, causeId, excluded)` | `Scorer.kt` (frozen) | A cause's contradicting lines, earliest first |
| `TimeAxis.causalOrder`, `flipTimes`, `stateAt`, `crossedAt` | `TimeAxis.kt` (frozen) | The causal chain, flip times, service state at any time |
| `RoomState.excludeLine / includeLine / toggleExcludedLine` | `RoomState.kt` (frozen) | Pull the pin on a line (the agent's hypothesis test) |
| `RoomState.scrubTo` | `RoomState.kt` (frozen) | Move the replay cursor (the agent's time-travel test) |
| `RoomState.grab / release` | `RoomState.kt` (frozen) | Commit to a cause (the agent's conclusion) |
| `RoomState.reject / restore` | `RoomState.kt` (frozen) | Eliminate a cause — the agent uses this ONLY when a test is decisive (a cause's support drops to the floor AND its contradict exceeds its support after a pull); otherwise it leaves rejection to the user |
| `RoomUiState.beginVerify / verifyProgress / completeVerify` | `RoomUiState.kt` (not frozen) | Apply + verify the fix (the agent's final act) |

**The agent never reads `groundTruthCauseId`.** It is not in the
agent's inputs. The generator stores it for tests; the agent's
conclusion is checked *against* it by tests, which is verification,
not cheating.

**No frozen file changes.** The agent is a new file plus wiring in
two non-frozen files (§4). The design genuinely does not require
touching `Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`,
`TriageState.kt`, `Model.kt`, `Json.kt`, or `incident-4815.json` —
every tool above is already public.

### 3.5 The reasoning trace (UI)

A scrollable list in the control panel, below the cause cards (above
the fix panel when it appears). Each step is one row:

- **Step number + clock** — the scrub clock at the time of the step
  (e.g. "03:21:30").
- **Action** — icon + short verb, never a sentence: TESTED, PULLED,
  SCRUBBED, GRABBED, VERIFIED, CONCLUDED.
- **Evidence observed** — numbers, never prose: "C3 5.93 → 0.93",
  "L055 matches C3 patterns, not C1", "pay-gw flipped first 03:14:07".
- **Conclusion** — one short line: "C3 eliminated as the star
  witness", "C1 confirmed #1".

Header (always visible when the trace is present):

> **Agent Investigator — deterministic, no LLM, no cloud.**

Controls: **RUN INVESTIGATION** starts it (button becomes PAUSE while
running, RESUME when paused, STOP ends it and leaves the room as-is).
The trace persists after the run ends (scrollable history); NEW
INCIDENT clears it (a new incident is a new investigation).

Word budget: the trace is in the *window* (the control panel), not the
room — the room's ≤51-word budget (`roomWordCount()`) is unaffected.
Keep each trace row to ≤ 12 words so the panel stays scannable.

The room mirrors the agent: when the agent pulls a line, the card's
tally updates; when it scrubs, the wavefront moves; when it grabs,
the room re-arranges. The user watches the room respond to the agent —
that is the spatial payoff, and it is what makes this an Innovation
feature rather than a log viewer.

### 3.6 The investigation on INC-4815 (the deterministic script the policy produces)

Worked through from the real bundle numbers (all verified against
`Scorer` — the implementation coordinator must re-verify each number
in a test, not trust this document):

| Step | Agent action | Observation | Conclusion |
|---|---|---|---|
| 1 | SENSE — read ranking | C1 82.9% (48 for · 2 against), C2 10.9% (4 · 5), C3 6.2% (2 · 6). Collapse 64/119/9/8. | Working hypothesis: C1. |
| 2 | PLAN (a) — C1's displayed line L055 matches no C1 pattern ("connect timeout", "upstream 504") but matches C3's "config drift". ACT: pull L055. | Re-score: C3 5.93 → 0.93, share 6.2% → 1.0%. C1 stays #1. | "L055 was C3's evidence, not C1's. C3 eliminated as a rival; C1's lead is real, not dependent on the star witness." |
| 3 | PLAN (b) — C2 is the remaining rival (10.9%). ACT: scrub to L133 (03:15:40, C2's strongest support, "connection wait 850ms") and check db's state. | db is OK at 03:15:40 — and never flips (not in the causal chain). | "C2's evidence is real but weak: 4 lines, and the pool never actually exhausted — db stayed healthy." |
| 4 | PLAN (c) — causal order: pay-gw flipped first (03:14:07), then checkout (03:14:11), then inventory (03:16). ACT: scrub to 03:14:07. | The fault started at pay-gw and spread downstream. pay-gw is C1's linked service. | "Causal order confirms C1: the fault started at the gateway." |
| 5 | PLAN (d) — C1's spike: pay-gw error rate in-window vs baseline. ACT: read the breakdown. | Spike is the dominant component of C1's score (error rate 61% in-window vs ~9% baseline — the same numbers the fix's expected effect quotes). | "The spike is real and attributed to C1's patterns." |
| 6 | PLAN (e) — hypothesis stable. ACT: grab C1. | Room re-arranges around C1; fix panel appears. | "Root cause: Payment gateway timeout (C1)." |
| 7 | ACT: APPLY FIX → 4 s verify scrub 03:17 → 03:21:30. | Services recover; checkout 200s return. | "FIX VERIFIED — CHECKOUT RECOVERING 03:21." |
| 8 | CONCLUDE. | "Root cause C1, fix verified. C3 eliminated (its star witness was its own evidence). C2 noted as a minor contributor." | Investigation complete. |

8 steps, ~10 s at 1.2 s/step. Every number in the trace comes from
`Scorer` / `TimeAxis` at the moment the agent reads it — nothing is
pre-written. (The table above is what the policy *should* produce on
4815; the implementation test must assert it, step by step.)

### 3.7 Generated incidents (all three templates)

The policy is template-agnostic — it never hard-codes L055, C1, or
4815. On a generated incident it does the same thing: test the top
cause's displayed line, test the #2 rival, check the causal order
against the ranking, check the spike, conclude. The three templates
(`UPSTREAM_TIMEOUT` → C1, `DB_POOL_EXHAUSTION` → C2, `BAD_DEPLOY` →
C3) each give the agent a different true cause, and the property test
(§4.4) asserts the agent concludes with the true cause on all three
without ever reading ground truth.

One known asymmetry: on a `BAD_DEPLOY` incident the top cause IS C3,
and C3's displayed line is L055-equivalent — but on a generated
incident the displayed line is the earliest live support line, not a
curated one, so the star-witness test (a) may not fire. The agent
then proceeds through (b)–(e) and concludes on the spike + causal
order. That is correct behaviour, not a gap: the policy tests what is
testable on the incident in front of it.

### 3.8 Relationship to the legibility round's auto-demo

A separate coordinator is currently implementing Loop 4's second
recommendation: "in-app debug trigger / scripted auto-demo" (a timed
auto-play or button stepping through grab → fix-verify → pull-the-pin
→ re-roll without adb tap). **The Agent Investigator subsumes it.**
A canned script and an agent are two mechanisms for the same job
(unblocking the video + proving the interactions work). The
implementation coordinator for this design must reconcile with
whatever the legibility round shipped:

- If the legibility round has NOT yet shipped its auto-demo: do not
  build it. Build the agent instead; the agent IS the auto-demo.
- If it HAS shipped a scripted auto-demo: replace the script with the
  agent loop. The "AUTO-DEMO" button becomes "RUN INVESTIGATION".
  Keep the same trigger surface (one button, same place) so the video
  plan does not change — only the driver behind it changes from a
  canned script to the agent's policy.

One mechanism, not two. Do not ship both.

### 3.9 What the design deliberately does NOT do

- **No LLM call in the app.** Not practical (no API key, no local
  model in the emulator) and not needed — the deterministic agent is
  the honest implementation of the pattern, and the Agentic lane does
  not require a model (see §1; the Frontier Models lane is the one
  that requires a model in the app, and War-Room does not chase it).
- **No fake reasoning.** The trace shows tests and numbers, not
  anthropomorphic prose. The agent never says "I think" or "I
  believe" — it says "TESTED L055", "C3 5.93 → 0.93", "CONCLUDED C1".
- **No auto-grab on load.** The agent only runs when the user taps
  RUN INVESTIGATION. The existing rule (only an explicit grab
  re-arranges the room, never auto-grab) is preserved — the agent's
  grab is an explicit user-initiated run, not a background behaviour.
- **No change to the scorer, the ranking, or the collapse.** The agent
  reads the scorer and drives the state machine; it does not change
  how either works. The 4815 numbers (C1 82.9%, C2 10.9%, C3 6.2%;
  collapse 64/119/9/8) are unchanged.
- **No new prize lane chased.** The design does not attempt Frontier
  Models (would need a real model integrated into the app — out of
  scope, keyless by design).

## 4. What the judges are asked to score

Two fresh judges (innovation + technical, neither from Loops 1–4)
score this design — not the artifact, the *design* — on:

1. **Innovation** (/10): does the Agent Investigator lift Innovation
   from 7 toward 9? Is it a genuinely new interaction that only works
   in 3D, or a log viewer with a button?
2. **Agentic-lane fit** (/10): is the §1 rules verdict correct, and
   does the Part A evidence package make the $1,500 lane winnable?
   (A judge who disagrees with the verdict must cite the rule text
   that contradicts it.)
3. **Technical credibility** (/10): is the design implementable as
   specified — no frozen-file changes, deterministic, testable — or
   does it hand-wave over a real implementation problem?

Each judge also states: whether the design would make the Agentic lane
winnable, what would get Innovation to 9/10, and the single biggest
risk in the design.

## 5. Evidence and sources

- Devpost rules, live: https://pico-space-program.devpost.com/rules
  (crawled 29 Nov 2026 18:40 UTC). Prize table §8; Project
  Requirements §4; Development tools §4; Judges & Criteria §6.
- Devpost main page, live:
  https://pico-space-program.devpost.com/ (crawled 29 Nov 2026
  18:40 UTC). Award Categories; "Build with your AI agent".
- Loop 4 synthesis:
  `council-loops/loop-4/SYNTHESIS.md` (scores, the incorrect
  Agentic-lane finding, 9/10 achievability).
- App source (all read for this design):
  `spike-build/war-room/app/src/main/java/com/pico/warroom/` —
  `Scorer.kt`, `RoomState.kt`, `RoomUiState.kt`, `TimeAxis.kt`,
  `TriageState.kt`, `Model.kt`, `WarRoomApp.kt`,
  `WarRoomViewModel.kt`, `ui/WarRoomPanel.kt`, `ui/WarRoomRoom.kt`,
  `IncidentGenerator.kt`.
- Live frame: `~/workspace/pico-mac/b7-panel.png` (Build 7, 29 Nov
  ~18:24).
