# War-Room — Refined Design (Council Refinement Panel, 26 Nov 2026)

Panel: judges + UI/UX lens. Sources: IDEATION.md, COUNCIL-DOWNSELECT-2026-11-26.md.
Status: War-Room is the spike-gated pick. Deciding weakness: Innovation 5 + Spatial 5 (50% of score), "Grafana, but floating." Genre risk: Immersive APM already does spatial observability + an AI assistant ("Tessa").

Core reframe that beats the objection: **Immersive APM is a mirror — it shows a live system in space. War-Room is a forensic reconstruction built for one decision.** Its unit is not a view, it is a verdict: which of three causes do you act on, and what evidence justifies it. Time is the material, not a chart. The agent's job is elimination (200 lines → 3 causes), and the room exists to make that elimination checkable by a human at 3am.

## 1. The 60-second judge demo, second by second

Emulator, mouse/keyboard. No headset. One incident, one sentence, agent already working. All type large; small text appears only on the three cause cards after the collapse. A judge may never run the APK (rules §4), so the video must read with the sound off — every beat below has a visible, silent-readable state.

| Time | What the judge sees | What it proves |
|---|---|---|
| 0–3s | Black. Pager alert. One line, huge: **"Checkout failing — 03:14"** + live counter **"200 log lines"**. No dashboard, no menu, no onboarding. | One incident, one sentence. The product starts at the decision, not at a home screen. |
| 3–10s | The 200 lines appear as a dense wall/cloud around the engineer — then the agent starts collapsing them **live and visibly**: lines stream into three piles, counter falling 200 → 87 → 31 → 3. A thin "agent working" trace shows each discard reason in one word (unrelated / duplicate / stale). | The agent does visible cognitive work. The collapse is the opening shot, not a loading screen. |
| 10–20s | Three large cause cards land in front of the engineer, each with 2–3 pinned evidence lines physically attached to it (a line hangs from the card to its log line's position in the wall). Card 1 (top): "Deploy 2.4.1 broke payment auth" — 4 support, 1 contradicts. Card 2: "Database connection pool exhausted" — 3 support, 2 contradict. Card 3: "Upstream payments API degraded" — 2 support, 2 contradict. | Evidence is objects, not footnotes. The judge can read the verdict and its justification in one glance. |
| 20–30s | Close-up on Card 1: the contradicting line is shown, not hidden ("auth errors pre-date deploy by 6 min — weakens this cause"). The engineer rejects Card 3 with one grab — it dims, slides aside, and the agent re-ranks: Card 1 stays top, its confidence visibly recalculates. | Trust, not theatre. The agent shows its working and survives being challenged. |
| 30–40s | The engineer grabs Card 1. **The room re-arranges around the fix**: the other cards recede, the payment-auth service moves to centre, and a fix panel appears — "Roll back deploy 2.4.1" + "Rollback ready" — one grab away. | The grab is the climax and it changes the room's state. A dashboard cannot do this; a dashboard changes a selection highlight. |
| 40–55s | The floor timeline: the engineer scrubs (or teleports along) the time axis. A **colour wave** sweeps the room as the fault propagates — services flip green → amber → red in causal order along the axis. The judge sees the fault cross from deploy to auth to checkout as a visible wavefront moving through space. On-screen timeline graphic mirrors the axis so it reads on flat video. | Time-as-axis, made visible. This is the spatial mechanic (see §2). |
| 55–60s | "What changed after the fix" check: error rate falling, checkout recovering — before/after split, one line: **"Checkout recovering — 03:21"**. End frame: the three cards, the chosen one marked, the counter "200 lines → 1 decision". | The loop closes. The demo ends on the outcome, not on a feature list. |

Video rules applied throughout: real captured emulator gameplay only; close-up cuts to each cause card (a single wide 3D shot is unreadable); on-screen timeline graphic so the axis reads on a flat screen.

## 2. How the time axis does work a dashboard cannot

**Named spatial mechanic: the propagation wavefront.** The room is a corridor along time. Services are arranged along the axis in causal order, and each service's state is a physical property of its position in the room — not a row in a table. A visible boundary (the wavefront) moves through the space as the fault propagates: behind it the room is red, ahead of it still green. You can stand at the exact point where the wavefront starts and see the cause sitting there. Scrubbing the floor timeline moves the wavefront; teleporting along the axis moves you to a different moment, and the whole room's state changes around you.

What a flat version of the same demo loses:

- **Simultaneity.** A dashboard can show a timeline chart *or* a service map. In the room you see all services' states at one moment *and* the causal chain between them in a single glance — you are standing inside the moment the fault crossed from deploy to auth.
- **The crossing point.** On a dashboard, "fault propagated" is a timestamp on a chart. In the room it is a place: the point in space where green becomes red, with the cause card sitting at it. The engineer walks to the crossing, not to a row.
- **Evidence at its coordinates.** Each pinned log line hangs at its service × time coordinate. The evidence for a cause is a visible cluster converging on one point in space. Shuffle the layout and the argument disappears — which is the test that the space is load-bearing, not decorative. (If positions were shuffled randomly and nothing were lost, the layout would be decoration. It must fail that test.)

This is also the differentiation from Immersive APM: APM renders a system's live state around you; War-Room renders a *causal reconstruction of one incident's history* that you can walk through and interrogate. APM answers "what is happening?"; War-Room answers "which of these three things caused it, and prove it."

## 3. Re-rollability design

A judge who can only ever triage the demo incident will (rightly) read the agent as a scripted animation. Design:

- **Seeded incident generator, not a canned incident.** Parameterised incident templates: fault type (bad deploy / pool exhaustion / upstream degradation / config drift / certificate expiry), affected service, timing offsets, and noise volume. A seed (integer, shown on screen, e.g. "Incident #4815") drives a seeded RNG that fills the template: which service, which timestamps, which log lines are the true evidence, which lines are decoys.
- **Same triage path for every seed.** Deterministic scorer (timestamp correlation, error-rate spike, keyword scoring) ranks causes from the generated bundle; the LLM, if called, only drafts wording. Ground truth lives in the bundle, but the scorer must derive it — the correct cause is never hard-coded into the output.
- **Decoy design.** Every incident has one true cause and two plausible decoys that share surface symptoms (e.g. auth errors appear in both a bad deploy and an upstream outage). The triage cannot be guessed from the symptom alone; only the pinned evidence discriminates. This is what makes a fresh incident a real test rather than a re-skin.
- **Judge control.** A visible "New incident" control re-rolls a fresh seed in front of the judge. Acceptance: two different seeds produce a different correct cause, different pinned evidence lines, and the same three-card structure — and a perturbed log line demonstrably moves the ranking.
- **Honesty rule.** The UI/repo must state exactly how triage works (deterministic scoring + optional LLM phrasing). No "thinking…" animation over a baked answer; no decorative LLM whose output doesn't affect ranking.

## 4. The 3am engineer's trust requirements

- **Confidence + counter-evidence on every card.** Each card shows support and contradict counts ("4 support, 1 contradicts") with the contradicting line visible on the card, not buried. A cause with no visible counter-evidence is not trusted — it is suspected.
- **Reject path.** Grab a card and throw it aside: it dims, slides out, and the agent re-ranks the remaining evidence, showing what changed (confidence recalculated, evidence re-pinned). Rejecting must be a first-class action, not a dead end — the engineer at 3am needs to be able to say "not that one" and have the room respond.
- **"What changed after the fix" check.** After the grab, a verification panel shows the fix's effect: error rate falling, checkout recovering, before/after split. The demo does not end on "fix selected" — it ends on "fix verified." The runbook/rollback sits one grab away from the chosen card.
- **No false confidence.** If two causes share a log line, the shared line is shown on both cards with a visible link — the ambiguity is displayed, not resolved silently.

## 5. What to CUT

- Live log tailing (the incident is a frozen, seeded reconstruction — tailing adds a backend and proves nothing).
- Multiple simultaneous incidents (one incident, one decision; a second incident is a second demo).
- Metrics backend / live data source (seeded bundle only).
- Custom shaders, free-form 3D, physics/animation engine (room re-arrangement is 2–3 pre-defined layout presets swapped by a state machine).
- Trace waterfall detail view, settings menus, onboarding flow, voice input, multiplayer.
- Second incident-type variety beyond the template set (depth on five templates beats breadth on fifteen).
- Any feature whose only job is to look impressive on a screenshot rather than to serve the 60-second decision.

**Single highest-upside change vs the current design:** stage the triage as a visible collapse with the wavefront as its payoff — 200 lines → 3 piles → 3 cards (opening 10 seconds), then the grab, then scrubbing the floor timeline to watch the fault propagate as a colour wave. That one sequence is the whole spatial argument: it is the thing a dashboard cannot do, the thing Immersive APM does not do, and the thing the video can show with the sound off. Without it, there is no reason this isn't Grafana. With it, the entry's claim is legible in the first 20 seconds.

## 6. Honest re-score (official rubric, /10 each; internal diagnostic, not a judge score)

| Criterion | Before | Refined | Rationale |
|---|---|---|---|
| Innovation & Creativity | 5 | **7** | "Forensic reconstruction built for one decision" + elimination-as-product + visible wavefront is a genuine reframe of the observability genre; still not a new capability (triage itself is solved), so not higher. |
| Spatial Experience Design | 5 | **8** | The wavefront + evidence-at-coordinates + room re-arranging around the fix make space load-bearing by the shuffle test; emulator mouse/keyboard scrub/teleport keeps it usable without walking. |
| Technical Implementation | 9 | **9** | Unchanged: deterministic-first, seeded, emulator-native, keyless. Re-rollability adds real work (generator + decoy design + scorer tests) but no new unsolved problem. |
| Polish & Presentation | 7 | **8** | One incident, one sentence, large type only, sound-off legibility, close-up card cuts — a coherent visual language with a clear video plan. |
| **Total /40** | **26** | **32** | |

## What still needs proving in the spike

1. **Time-axis legibility, tested cold:** can a fresh viewer, shown the 40–55s segment with no explanation, narrate back cause → propagation → intervention → outcome? If the wavefront reads as a camera pan or a pretty light show, the Spatial 8 is unearned and D2 Gridkeeper should be promoted per the down-select condition.
2. **Collapse readability on flat video:** do the 200→3 collapse and the three cards read on a YouTube-sized frame, or does the wall of lines become visual noise? Large type only, close-up cuts — verify by recording, not by assumption.
3. **Grab interaction on emulator mouse/keyboard:** if the judge cannot grab the cause card, the demo's climax never happens. The grab must also have a click fallback — walking/grabbing alone cannot be the only path.
4. **Re-roll correctness:** two fresh seeds produce different correct causes with different pinned evidence, and a perturbed log line moves the ranking. If the scorer is insensitive to its input, the "agent" is theatre and Technical collapses.
5. **Decoy strength:** do the two decoy causes actually survive a first glance, or is the true cause obvious from the symptom? If obvious, the triage is not a decision.
