# D2 Gridkeeper / Blackout — Refined Design (26 Nov 2026)

Judges + UI/UX panel refinement of the council runner-up. Concept: city grid at night; a fault cascades visibly across substations; you are the operator, the AI agent is your co-operator predicting the cascade's next hop and suggesting reroutes; you grab a feed and reroute it in space; lights come back. Deterministic sim, emulator-native, no cloud dependency. All scenario figures below are fictional scenario constants (the sim's own display values), not real-world data. Scores are internal diagnostics, not judge scores.

## 1. The one cascade scenario — "Night Shift, Storm Load"

**Scenario 04 — Night shift, 02:14, storm load.** Six substations, seven feeds, one normally-open tie. Topology (single corridor, left to right): Northgate — Riverside — Market — Hillcrest, with Harbour feeding Market from below and Depot feeding Hillcrest from below.

- Northgate: 40 MW capacity, 32 MW load (transformer T1).
- Riverside: 30 MW capacity, 24 MW load.
- Market: 25 MW capacity, 18 MW load.
- Hillcrest: 20 MW capacity, 12 MW load.
- Harbour: 35 MW capacity, 20 MW load (15 MW spare).
- Depot: 15 MW capacity, 12 MW load (3 MW spare).
- Tie feeds: Harbour–Market (normally open, viable), Depot–Market (normally open, NOT viable — see below).

**Fault origin:** Northgate transformer T1 insulation failure under storm load, 02:14. Northgate trips instantly; its 32 MW load redistributes to its only neighbour, Riverside.

**Exact cascade sequence (deterministic):**
1. Northgate trips (fault). Load shifts to Riverside: 24 → 56 MW against 30 MW capacity.
2. Riverside overloads and trips after an 8-second delay (thermal trip — the delay is what makes the prediction visible). Its load shifts to Market: 18 → 42 MW against 25 MW capacity.
3. Market overloads and would trip after a further 8 seconds, shedding Market and then Hillcrest.
4. **The one reroute that fixes it:** close the Harbour–Market tie before Market trips. Harbour has 15 MW spare; Market's post-trip load is covered, Market holds at 24 MW, cascade stops. Riverside's load then falls back below capacity and it auto-recloses, restoring its district. Final state: whole grid lit except Northgate, isolated for crew.

**The distractor (proves the agent is computing, not scripting):** the Depot–Market tie is also available, but Depot has only 3 MW spare — closing it would overload Depot and extend the cascade. The agent shows both options with reasons: Harbour–Market "viable, 15 MW spare"; Depot–Market "rejected, 3 MW spare — would trip Depot". The operator can try the wrong one and watch it fail in the sim.

## 2. The 60-second judge demo, second by second

- **0–5s:** Night grid from a tilted top-down view, all districts lit warm amber. Top bar: "TRAINING SCENARIO 04 — NIGHT SHIFT, STORM LOAD". One line of narration: "You are the night operator. One fault is about to cascade."
- **5–10s:** Northgate flashes red, alarm tone (single, calm). Banner: "FAULT — Northgate transformer T1, 02:14". Agent: "Northgate is down. Its load is moving to Riverside."
- **10–18s:** Riverside's load figure climbs on its label (24 → 56 MW, capacity 30 MW shown beside it). Agent: "Riverside will overload in about 8 seconds." An amber pulsing ring + "NEXT" label + countdown appears on Riverside BEFORE it trips — the prediction marker.
- **18–26s:** Riverside trips; its district goes dark in a visible wave. Agent: "Riverside is down. Market is next — 8 seconds." The NEXT marker moves to Market; Market's load climbs (18 → 42 MW).
- **26–35s:** Agent suggests: "Close the Harbour–Market tie. Harbour has 15 MW spare — Market holds." A dashed green ghost line appears from Harbour to Market, and Market's district shows a faint "would stay lit" preview. The rejected Depot option is shown greyed with "3 MW spare — would trip Depot".
- **35–45s:** The operator grabs the Harbour–Market tie feed (large grab target; click-to-select then click-to-connect as a mouse fallback) and connects it to Market. The tie closes with a visible snap; Market's load figure drops to 24 MW; the NEXT marker clears.
- **45–55s:** Market's lights stay on; Riverside's load falls below capacity and it auto-recloses — its district relights in a wave. Banner: "CASCADE CONTAINED — Market saved, Riverside restored."
- **55–60s:** Final state: grid lit except Northgate, shown isolated in red with "CREW DISPATCHED". Outcome line: "Fault isolated. 2 districts saved. Time to contain: 41 seconds." (A training metric from the sim, not a score.)

## 3. Cold-viewer narration test

After watching once, a cold viewer should be able to say: *"A transformer failed at Northgate, the overload spread to Riverside and was heading for Market, the operator rerouted Market's feed from Harbour, and the lights came back."*

Cues that make that possible:
- **One-line cause banner** that never leaves the top of the screen ("FAULT — Northgate transformer T1").
- **Prediction marker before the event:** the amber NEXT ring + countdown on the substation that is ABOUT to trip, so the viewer sees the agent predict, then sees it happen — prediction is proven, not claimed.
- **Numbers on the labels:** load vs capacity on each substation (e.g. "56 / 30 MW"), so the overload is arithmetic the viewer can read, not a colour they must interpret.
- **Ghost preview of the fix:** dashed green tie + "would stay lit" highlight BEFORE the grab, so the viewer knows what the intervention is meant to do before it happens.
- **Outcome banner + before/after:** "CASCADE CONTAINED" plus the final lit grid with only Northgate dark — the result is visible without narration.
- **Colour language, fixed throughout:** lit = warm amber; at-risk = pulsing amber ring; tripped = dark + red outline; restored = brief green flash, then amber. No other colours carry meaning.

## 4. Tool-vs-game framing

Position as a training simulator for control-room operators (StanfordXR SecureFab precedent: MR training for regulated operations). Copy, video, and demo language:
- **Use:** "training simulator", "scenario", "drill", "trainee", "instructor", "debrief", "switching procedure", "containment", "crew dispatch", "time to contain" (a training metric).
- **Avoid:** "level", "score", "win/lose", "game over", points, leaderboards, lives, countdown-as-score, arcade sound effects, "challenge" framing, "play". No star ratings, no combo text.
- **Video:** calm control-room ambience, procedural narration ("isolate the fault, reroute the load, restore the district"), a debrief screen at the end (what happened, what the trainee did, what would have happened without the reroute — shown as the sim's own counterfactual run). The counterfactual is the training payoff: the video shows the cascade completing without intervention for 5 seconds, so the value of the intervention is visible.
- **Submission copy:** lead with who trains on it and what procedure it teaches (cascade containment / load transfer under overload), not with the visuals. Name the sim's simplification honestly: "simplified DC load-flow training model" in the description.

## 5. Sim-depth calibration

**Deep enough (ship):** 6 substations with capacity/load/status; 7 feeds with flow; one deterministic redistribution rule (tripped node's load moves to neighbours by fixed weights); thermal-trip delay; one-step lookahead (the agent runs the same sim one step ahead — that IS the prediction, inspectable, not LLM vibes); tie switching with viability check; auto-reclose when load falls below capacity; 3 seeded scenarios on the same engine (so a judge can re-run a different one and the sim must genuinely re-run, not replay); the LLM, if used at all, only narrates the agent's lines from sim state.

**CUT:** voltage/reactive power, weather model, multiple simultaneous faults, crew-dispatch simulation, economic cost model, free-form grid editing, random events, day/night cycle, more than 6 substations, more than 3 scenarios, multiplayer/instructor mode (note as future work only), any sound beyond calm ambience + one alarm tone.

**Why this depth:** a power engineer can read the load arithmetic and see it is a real (if simplified) model; a non-expert can follow six nodes and one corridor in 60 seconds. Any deeper and the 60-second read collapses; any shallower and it is a toy with a light switch.

## 6. Biggest risks + mitigations

1. **Legibility (biggest):** a judge cannot follow the cascade in 60s — too many nodes, too fast, or the 3D view hides the topology. Mitigation: 6 nodes max, one corridor, staged 8-second hops, prediction marker, ghost preview, mostly tilted top-down view with close-up cuts on video; the cold-narration test in §3 is the spike acceptance criterion.
2. **Sim credibility:** "too simple reads as a game/toy"; a technically strong judge spots the simplified load-flow. Mitigation: disclose the simplified model in the description; show the MW arithmetic on the labels; the agent's prediction is the same sim run one step ahead (a judge can verify it by letting the cascade run unopposed and comparing); the distractor tie proves the suggestion is computed.
3. **Agent-suggestion trust:** the agent looks like a narrator reading a script. Mitigation: the agent must show its reasoning before the operator acts (predicted next hop + predicted outcome of the suggested reroute, with MW figures); the operator can try the wrong reroute and watch it fail; the agent never acts on its own — it suggests, the operator decides.
4. **Emulator grab interaction:** dragging a feed on mouse input may be fiddly and the demo's climax never happens. Mitigation: large grab targets, click-to-select then click-to-connect as well as drag, keyboard fallback; the tie-closing action must work with a single click.
5. **Video legibility:** a 3D grid on flat video reads as a camera pan. Mitigation: tilted top-down framing, on-screen labels and counters, close-ups of the two substations that matter, outcome banner; the cascade must read with the sound off.

**Single highest-upside change:** the agent's prediction marker + ghost preview of the reroute outcome, shown BEFORE the operator acts. It does double duty: it makes the cascade legible to a cold viewer, and it is the moment that proves the agent is a co-operator running a real lookahead rather than a narrator reading a script. Without it, D2 is a light-switch demo; with it, it is a training simulator with an agent at its core.

## 7. Honest re-score (official rubric, /10 each)

| Criterion | Score | Rationale |
|---|---|---|
| Innovation & Creativity | 7 | Unchanged from 28/40 round. Simulation + agent co-pilot in space is a real combination; training-simulator precedent caps novelty — it is a new application of a known pattern, not a new pattern. |
| Spatial Experience Design | 8 | Unchanged. Topology IS the system — rerouting in space changes the sim outcome. The corridor layout and the grab-to-reroute interaction are load-bearing, not decorative. |
| Technical Implementation | 8 | Up from 7. Deterministic sim + inspectable one-step lookahead + 3 seeded scenarios + zero cloud dependency is a stronger, more honest technical story than the sketch; capped at 8 by first-time-XR build risk and the grab interaction. |
| Polish & Presentation | 7 | Up from 6. Strong visual payoff (lights dying/returning), fixed colour language, and a debrief/counterfactual ending give the video a clear arc; capped by the residual game-read risk in copy and visuals. |
| **Total** | **30/40** | Up from 28/40. The refinement raises Technical and Polish by one each; Innovation and Spatial are unchanged because the concept is the same, only executed more clearly. |

**Standing of the score:** internal diagnostic only — no pilot, user, or measured data exists. This refinement raises D2's paper ceiling; it does NOT by itself promote D2 over War-Room (26/40). Promotion still requires the spike evidence from COUNCIL-DOWNSELECT-2026-11-26: a 1–2 day cold legibility test showing the cascade reads in 60 seconds AND War-Room's time axis reads flat. War-Room keeps the higher floor (Technical 9, fully verifiable triage, Agentic Workflow lane); D2 keeps the higher ceiling on the two criteria that are 50% of the score.
