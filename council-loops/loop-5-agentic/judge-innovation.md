# Loop 5 (Agentic) — Innovation judge report

**Judge:** Innovation (fresh — not a judge in Loops 1–4). **Date:** 29 Nov 2026.
**Scored:** the DESIGN in `AGENTIC-DESIGN.md` (research + design + plan only), not the artifact.
**Baseline:** Loop 4 (Build 7, live frame) — Innovation 7, Spatial 6–7, Technical 8, Polish 6–7, total 27–29/40.
**Verification done by this judge:** read the design doc in full; read Loop 4 synthesis; read the live
Devpost rules (https://pico-space-program.devpost.com/rules) and live main page
(https://pico-space-program.devpost.com/) myself — both crawled 29 Nov 2026 18:40 UTC — and checked every
quotation in §1 against them. I did not trust the doc's quotations.

## Scores

| Criterion | Score | Meaning |
|---|---|---|
| Innovation (design) | **8 / 10** | Lifts 7 → 8. A real new behaviour, not a 9. |
| Agentic-lane fit | **8 / 10** | §1 verdict fully correct; Part A package is strong but oversells "winnable". |

## 1. Rules verification — §1 verdict CONFIRMED (and Loop 4 was wrong)

I checked each quoted passage against the live rules. All quotations are verbatim. The verdict is correct.

**The decisive text — Rules §8 (Prizes), prize table:**

> "Best Use of Agentic Workflow | $1,500 (USD) | 1 | Submissions built through agentic AI development workflows, such as the PICO CLI with an AI coding agent"

"Built through" — the workflow that built the submission. The Frontier Models row in the same table draws
the contrast the design claims:

> "Best Use of Frontier Models | $1,500 (USD) | 1 | Submissions built with AI-assisted development workflows, such as the PICO CLI with an AI coding agent, **that integrate frontier AI models into the spatial experience**"

Only the Frontier lane requires anything inside the app. The Agentic lane does not.

**Main page, Award Categories — the organisers draw the same contrast in one paragraph:**

> - "Best Use of Frontier Models: frontier AI models built into your app, powering what users see and do in the spatial experience."
> - "Best Use of Agentic Workflow: your app built with an AI coding agent, for example the PICO CLI with Claude Code or Codex."

**Supporting passages — all verified verbatim:**

- §4, "What to Create": "AI-assisted development workflows, such as the PICO CLI with an AI coding agent, are highly encouraged and **are required for the Best Use of Agentic Workflow and Best Use of Frontier Models categories**".
- §4, "Development tools": "If AI tools were used, the text description must list the AI tools and models used, and Sponsor may request prompt logs or chat history as evidence. Entrants competing in those two categories must also explain in the demonstration video how they used the AI agent **to build the Project**."
- §6, Stage One: "For the Best Use of Agentic Workflow and Best Use of Frontier Models categories, Stage One also checks that **the Project was built with AI-assisted development workflows**, such as the PICO CLI with an AI coding agent."
- §6, Stage Two, Technical Implementation (25%): "where used, **effective use of AI-assisted workflows and the PICO CLI** (highly encouraged for all Projects and required for the Best Use of Agentic Workflow and Best Use of Frontier Models categories)."
- §4, submission validity: "using AI coding agents to build the Project is permitted and encouraged".

**Full-text check:** I searched the live rules for "agent" (20 matches). Every occurrence is (i) an AI
coding agent in development, (ii) the legal definition of "agents" of Promotion Entities (§3, §9), or
(iii) the category name itself. **No passage anywhere requires, rewards, or mentions an agent, agentic loop,
or autonomous behaviour inside the submitted app for this lane.** (The design says "19 matches"; the
crawler returns 20 including the page title and the appendix line. Trivial count difference; the substance
is confirmed.)

**Loop 4's finding is therefore wrong as stated.** Its sentence — "The Best Use of Agentic Workflow
($1,500) lane is not winnable as built — there is no agent and no agentic workflow in the app" — is
accurate as a description of the app and wrong as a conclusion about the lane, because the lane never
required an in-app agent. The design's correction stands. **No rule text contradicts it; I found none.**

## 2. Innovation — 8/10: a real new behaviour, but not the 3D interaction Loop 4 asked for

### What the design genuinely delivers

- **A goal-directed autonomous behaviour with a visible trace.** "Find the root cause and verify the fix",
  executed by a fixed policy, with each test and its numeric result shown live. That is a real product
  behaviour War-Room does not have today, and it is the first beat in the demo that is agentic in the
  product sense. The star-witness test (§3.3a) is the cleverest move in the design: it turns Loop 1's
  caught flaw (L055 matches no C1 pattern, matches C3's "config drift") into agent behaviour. That is
  honest invention, not decoration.
- **It solves a real, documented problem.** Pull-the-pin is Loop 4's unanimous "most inventive interaction"
  and has never been demonstrated live (adb tap dead on this emulator, tap hook silent in uiautomator).
  The agent pulls the pin itself, on camera, with the re-score visible. That unblocks the 60 s video cut.
  This alone is worth +1 Innovation.
- **The honesty is a strength, not a hedge.** "Deterministic, no LLM, no cloud" in the trace header, no
  anthropomorphic prose, no fake reasoning, never reads ground truth. After Loop 4's "'AI triages' is not
  supportable wording" finding, this discipline protects credibility.

### Why it is not a 9 — and why "possibly 9" in §3.1 is not earned

Loop 4's 9/10 path for Innovation was explicit: "**one more genuinely new interaction that only works in
3D** (strongest candidate: the v2-03 evidence fan made real — evidence as fanned cards in space you pull
out, with the re-score visible on the room mirrors — or a second incident mode with two re-rolled incidents
side by side), plus a live demonstration of pull-the-pin, plus an honest decision on the agentic lane."

The design delivers two of the three (pull-the-pin demo, honest agentic decision) and **substitutes the
agent for the third rather than delivering it**. §3.1 claims "The Agent Investigator is that interaction,
made concrete." It is not. I dissent from that premise, on the design's own terms:

- **The agent drives only existing interactions.** Its tools (§3.4) are `excludeLine`, `scrubTo`, `grab`,
  `beginVerify` — the exact controls a user already taps in the flat window. An automated user is not a
  new interaction; it is a macro over old ones.
- **The trace lives in the window, not the room.** §3.5 is explicit: the reasoning trace is "a scrollable
  list in the control panel" and "the room's ≤51-word budget is unaffected". The new UI surface is a flat
  list. The "spatial payoff" (§3.5) is inherited from pre-existing room responses (cards re-rank,
  wavefront moves), not created by the agent.
- **It uses no spatial capability Build 7 doesn't already use.** The Innovation criterion asks "how well
  it uses PICO's spatial capabilities (multi-window spatial layouts, passthrough, hand and eye input, scene
  understanding)". The agent adds none of these. No evidence fan (v2-03 is named and then not built), no
  second incident mode, no panel outside the frontal cone, no hand/eye input.
- **To a video judge it is, literally, a log viewer with a button.** The judge watches a flat panel
  auto-play while a text list fills in. The design's own §3.8 concedes the point structurally: the agent
  "subsumes" the scripted auto-demo, keeps "the same trigger surface (one button, same place)", and the
  video plan "does not change — only the driver behind it changes from a canned script to the agent's
  policy." A judge who cannot see the driver cannot credit the difference. The innovation credit depends
  entirely on the judge believing the trace is live reasoning — and the trace's own honesty label
  ("deterministic, no LLM") invites the reading "so it's a script".

**Verdict on Innovation: 8/10.** The design earns the lift from 7 to 8 (new autonomous behaviour +
demonstrable pull-the-pin + honest determinism), but it does not reach 9 because it contains no genuinely
new interaction that only works in 3D. A design that is merely competent automation of existing controls
is a 7–8, not a 9.

## 3. Agentic-lane fit — 8/10: verdict correct, package strong, "winnable" oversold

### What is right

- The §1 verdict is correct (verified above, passage by passage).
- Part A is a complete, honest checklist: the three §4 evidence obligations, the tools-and-models draft,
  the four "effective use" facts (each verifiable in the repo, including the Loop 3 occlusion disproof —
  a genuinely good effectiveness story), the evidence-file table, the one-page `AGENTIC-WORKFLOW.md`
  entry point, and the ~20 s video beat with the correct narration focus. The cautions are good: don't
  invent model names, don't put raw transcripts/credentials in the repo.
- War-Room's process evidence is unusually strong for this lane: Muse orchestration, 4 council loops with
  12 fresh judges, PICO CLI used throughout (setup, emulator, install, screencap, logcat). The
  "PICO CLI with an AI coding agent" pattern the rules name is documented, not asserted.

### Why it is not a 9 or 10 — three qualifications the design understates

1. **"Winnable" is the wrong word for what Part A achieves; eligibility is a gate, not a win.**
   §6 is explicit: "The Entrant(s) … whose Submissions earn the highest overall scores based on the
   applicable Judging Criteria, will become potential winners of that Prize." The Agentic lane is still
   decided by the same four 25% criteria (Innovation, Spatial, Technical, Polish) among eligible
   submissions. And the eligible pool is likely *most of the serious field*: the entire competition is
   titled "Build with AI", the main page says "Start with one prompt, build … with your AI coding agent",
   and AI-assisted workflows are "highly encouraged" for everyone. Part A clears the Stage One gate and
   evidences the Technical Implementation sub-criterion. It does not move the odds beyond that — a 28/40
   entry still has to outscore every other AI-built entry. §1.5's "the cheapest $1,500 in the competition:
   it is won on evidence War-Room already has" contradicts the design's own §1.5 table, which correctly
   lists "Stage Two scores" as a deciding factor. The lane is winnable *in the sense of eligible*, and
   the design should say exactly that.
2. **"No code was written by hand: every file in this repository was produced by an agent" (§2.2) is
   unverifiable and probably false as written.** PICO sample content, config files, and any hand edit by
   Olly would falsify it — and it sits in the draft submission description, where a false sentence costs
   credibility with the sponsor. The design flags the model-name risk but not this one. It must be
   softened to a verifiable claim (e.g. "built through an agentic workflow; all application code produced
   by agents under Muse's orchestration and verified live") before submission.
3. **The prompt-log gap is real and undealt with.** The named evidence is "prompt logs or chat history"
   (§4). The design's answer is `AGENTIC-WORKFLOW.md` pointing at council-loop records — which are
   *reports about* the workflow, not prompt logs. No prompt-log export exists, and the design defers
   production to "shared through the sponsor's own channel, redacted" if requested. If the sponsor asks,
   is there anything to hand over? The Muse chat history is not obviously exportable by the entrant. This
   needs a concrete plan before submission, not a deferral.

**Verdict on Agentic-lane fit: 8/10.** The verdict is 10/10 correct; the package is 8/10 — thorough,
honest, and sufficient for eligibility, but it overstates the win and leaves the prompt-log evidence
unproduced.

## 4. The three required statements

### (a) Would the design make the Agentic lane winnable?

**Yes, in the eligibility sense; no, not in the sense the design claims.** The lane rewards the
development workflow, not an in-app agent — confirmed verbatim from Rules §8, §4, and §6 and the main
page (see §1 above). War-Room was built through exactly the workflow the rules name (Muse + subagent
teams + PICO CLI 0.7.0), and Part A packages that evidence correctly. So the lane **is** winnable as
built — Loop 4 was wrong, and Part A is the right packaging. But "winnable" here means *eligible to win*:
the winner is still the highest-scoring eligible submission on the four criteria (§6), against a field
that is almost entirely AI-built. Part A does not, by itself, make War-Room the winner. The in-app Agent
Investigator is irrelevant to this lane (and the design is right to say so) — it matters only for the
Android $10,000 lane.

### (b) What would get Innovation to 9/10?

Four specific things, in order of value. The design needs at least the first, plus one of the rest:

1. **Build the evidence fan for real (v2-03) and let the agent act on it.** Evidence as fanned cards in
   space; the agent (or user) pulls a card out of the fan, and the re-score is visible on the room
   mirrors. This fuses the agent with a genuinely spatial interaction — the agent's test becomes something
   you can only do in 3D. Without this, the agent is automation of window buttons.
2. **Or a second incident mode:** two re-rolled incidents side by side, the agent investigating one while
   the user works the other — a comparison only space allows.
3. **Prove the agent is a policy, not a script, on camera.** Run it in the video on a freshly generated
   incident (NEW INCIDENT → RUN INVESTIGATION on an unseen seed), and show the trace recording
   considered-and-rejected options ("C2 within 15pp? No — 72pp gap"), so a judge can see it reasoning
   rather than playing a tape. A canned-looking demo caps Innovation at 8 no matter what the code does.
4. **Use one spatial capability Build 7 doesn't already use** — hand/eye input, a panel outside the
   frontal cone, or multi-window layout — as part of the investigation. The current design adds zero.

### (c) Single biggest risk

**The investigation as designed cannot be delivered as written — its showcase script contradicts its own
policy, so the demo will be either an anticlimax or a de facto script.** Worked through on INC-4815
(§3.6, step 2 leaves C1 82.9%, C2 10.9%, C3 ~1.0%):

- Rule (b) cannot fire: #2 is 72pp behind #1 (threshold 15pp), and C1's contradict (2) is nowhere near
  half its support (48).
- Rule (c) cannot fire: the first-flipped service (pay-gw, 03:14:07) *is* C1's linked service — the
  causal order agrees with the ranking.
- Rule (d) cannot fire: C1's spike is non-zero — the design itself calls it "the dominant component of
  C1's score".

So after the star-witness pull, rule (e) fires immediately: grab C1, verify, conclude. The real run is
~5 steps in ~6 seconds, not the 8 steps / ~10 seconds in the table — and the table's steps 3–5 (the
weakest-link scrub, the causal-order scrub, the spike check) never happen. Step 3 doesn't even match rule
(b)'s prescribed action: (b) says *pull* the weakest support line; the table says *scrub* to L133.
The design's own instruction — "the implementation test must assert it, step by step" — would fail
against the stated policy.

The implementation coordinator therefore faces a forced choice the design never acknowledges: follow the
policy (a 5-step run that ends almost as soon as it starts, and the video's agentic beat evaporates) or
follow the table (a hand-written sequence — exactly the canned auto-demo the agent claims to replace, and
indistinguishable from one to any video judge). Either way, the Innovation lift this design promises rests
on a demo that will not survive contact with implementation — and a judge who watches a flat panel
auto-play with a text log scores it as a log viewer with a button, and Innovation stays at 7.

## 5. Changes I would demand before implementation

1. **Reconcile the policy with the worked example — before any code.** Either rewrite the policy so it
   actually produces the 8 steps (e.g. make (b)/(c)/(d) unconditional confirmatory checks that run and
   report, not conditional tests that silently skip), or rewrite the table to the 4–5 steps the policy
   produces and re-time the video beat to ~6 s. Do not leave a spec whose own acceptance test would fail.
2. **Put at least one agent action in 3D space** (fan a card / move a panel / place the trace where the
   room can see it), or drop every "only works in 3D" claim from the design and score the agent honestly
   as automation of existing controls (Innovation 8 ceiling).
3. **Add a non-scriptedness proof to the video plan:** run the agent on a freshly generated incident in
   the video, and show rejected options in the trace. Without this, the agent and the canned auto-demo
   are the same artefact to a judge.
4. **Soften §2.2's "no code was written by hand"** to a verifiable claim before it reaches the submission
   description; verify every model name at submission time (the design already flags this — extend the
   same discipline to the hand-written-code claim).
5. **Produce the prompt-log plan now, not "on request":** what exists, where it lives, how it reaches the
   sponsor, redacted for credentials. If Muse chat history cannot be exported, say so in the report and
   decide what the council-loop records plus `AGENTIC-WORKFLOW.md` can honestly substitute for.
6. **Fix §1.5's framing:** replace "cheapest $1,500 … won on evidence War-Room already has" with the
   honest version — Part A clears eligibility; the lane is won on the four criteria against an
   almost-entirely-AI-built field, so the $1,500 depends on the same Innovation/Spatial/Technical/Polish
   scores as the Android lane.
7. **Decide the auto-demo question explicitly (§3.8):** if the legibility round has already shipped a
   scripted auto-demo, the "replace the script with the agent" instruction needs a named owner and a
   decision point — otherwise the entry ships both mechanisms, which is exactly what §3.8 forbids.

## 6. Dissent preserved

- I disagree with §3.1's premise that the Agent Investigator "is that interaction, made concrete" (the
  evidence-fan substitute). Automating existing window controls is not a new spatial interaction, and no
  amount of trace UI changes that. The design is stronger when it admits this and lets the agent earn its
  keep as the pull-the-pin demonstrator.
- I disagree with "possibly 9" (§3.1). On this design as written, 8 is the ceiling; 9 requires §4(b)
  items 1 or 2 above.
- I agree with the design's central correction (Loop 4 was wrong on the Agentic lane) and with its
  honesty discipline (deterministic, labelled, no fake LLM). Those are the two best things in it.
