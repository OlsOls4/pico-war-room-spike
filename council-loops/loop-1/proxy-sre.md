# War-Room — Simulated User Proxy: Senior SRE (Loop 1)

**Status: SIMULATED-PROXY OBSERVATION — not a real user interview, not real user data, not validation, not a completion rate or satisfaction score.** This is a role-played walkthrough by a simulated senior SRE persona, based only on the live screenshot `~/workspace/pico-mac/triage-v3.png` (snapshot v3, 29 Nov 2026) and the design spec. The proxy could not run the app — no interaction was possible; everything below is a reading of the static frame plus the spec's stated behaviour. No one was contacted, nothing was spent or submitted.

**Persona (simulated):** senior SRE, 8 years on call, paged at 03:14 for a checkout outage. 60 seconds to pick one of three causes to act on; blamed if wrong. Trusts evidence, not confidence scores. Daily tools: PagerDuty, Grafana, Datadog. Skeptical of AI triage that hides its working.

---

## (a) Verdict (short)

**I would act on #1 Payment gateway timeout — but I would not trust the screen, I would trust one line on it.** The decision is carried almost entirely by the single evidence line on card #1 (L055: config drift, `connect_timeout=30s` vs expected `5s`, upstream closes idle connections at 5s). That line is a mechanism, not a score, and it is the only thing in frame that tells me *why* checkout is failing rather than *how confident* something is. Everything else on the screen — the 82.9%, the 48/2 tally, the collapse numbers, the time axis — either needs decoding or is unreadable in this frame, and the #2 and #3 causes are effectively invisible (one truncated, one below the fold). The screen gets me to the right answer in 60 seconds, but by a thinner margin than it should: one line is doing the work of the whole room.

---

## (b) The 60-second task — steps, hesitation, misunderstanding, failure, recovery

**Clock started on the frame as shown.**

| Second | What I did / looked at | Result |
|---|---|---|
| 0–5 | Looked for the incident sentence: what is broken, since when. Found `INC-4815 · 03:14–03:16 UTC` and the clock `03:21:30`. No headline. | **Confusion 1:** the spec's headline `200 lines → 3 causes` is missing from the live screen, and the black `WarRoom` band the spec says was removed is still there. My first five seconds went to orienting instead of deciding — I had to infer "200 lines collapsed to 3 causes" from a thin bar and four bare numbers. |
| 5–12 | Read the collapse row: a stacked bar plus `64 · 119 · 9 · 8` with small icons. | **Hesitation 1:** I could not tell what any of the four numbers meant from the frame alone. I know from the spec they are kept 64 / duplicate 119 / stale 9 / unrelated 8, but on screen they are four unexplained counts under an unlabeled bar. At 3am, with no narration, I would guess the big number (119) is the important one — and it is the *discarded* one. The icon mapping (check = kept, copy = duplicate, clock = stale, slash = unrelated) is not self-evident; the clock icon for "stale" and the slash-circle for "unrelated" both read as generic decoration. |
| 12–18 | Read the time axis: `03:21:30`, `crossed 3 of 6`, three green check-circles on a line, labels reading `pa · che · inv`. | **Misunderstanding 1:** the chain labels are truncated to two letters (`pa`, `che`, `inv`). I guessed pay-gw / checkout / inventory, but I was guessing — `pa` could be anything. **Misunderstanding 2:** all three icons are green at 03:21:30, so the axis reads as "everything is fine now," which contradicts the fact that I am mid-incident. I did not know from this frame that the fault had already crossed and recovered, or that scrubbing back to ~03:14 would show a red DOWN icon — the fault-spread proof the spec promises only exists at a scrub time I cannot see. The `crossed 3 of 6` text helped slightly, but it is a count, not a story. |
| 18–35 | Read card #1: `#1 Payment gateway timeout`, `82.9%`, a long red bar, `✓ 48 · ✕ 2`, one evidence line (L055, config drift 30s vs 5s), `+48 · 49`, GRAB / REJECT buttons. | **Decision made here, on the evidence line alone.** The 30s-vs-5s mismatch plus "upstream closes idle connections at 5s" is a complete causal mechanism: deploy shipped a timeout the upstream cannot honour, so connections die. That is the kind of line I would paste into an incident channel. The 82.9% and the 48/2 tally *corroborated* it but did not cause the decision — see trust section. |
| 35–50 | Tried to check the alternatives before committing. Card #2 shows only `#2 Database connection pool exhausted` and `10.9%` — its evidence line, tally and buttons are cut off below the visible frame. Card #3 is not visible at all. | **Failure (unrecoverable in this frame):** I could not compare causes. I could not see C2's evidence (L133, pool wait 850ms — the only line showing harm) or its 4/5 tally, which per the spec is net-contested and should make me pause. I could not see C3 at all, so I could not see that C3 reuses the *same* L055 line as C1 — the shared-evidence ambiguity the refined design says must be displayed, not resolved silently. My "decision" was really "C1 looks strong and I have nothing to weigh it against." That is not a triage; that is a single-candidate pitch. |
| 50–60 | Looked for what happens next: what does GRAB do, and how do I know the fix worked? | **Hesitation 2:** GRAB and REJECT are clear as buttons, but there is no visible consequence in this frame — no fix panel, no "what changed after the fix" check, no before/after. I know from the spec that grabbing re-arranges the room and shows a fix panel, but on this screen GRAB is a leap of faith: I am being asked to commit to an action whose effect I cannot preview. At 3am I do not grab what I cannot see the other side of. |

**Recovery:** none was needed for the pick itself — L055 is strong enough that C1 survives even a hostile reading. But the recovery path for the *comparison* step does not exist in this frame: scrolling (if it works) is the only way to see C2/C3, and nothing in the frame tells me there is more below. A tired engineer who stops at card #1 never learns C2 is contested or C3 is C1's shadow.

**What I misunderstood, in one line each:**
- I first read the collapse numbers as *evidence counts for the causes*, not *discard accounting for the 200 lines*.
- I read the all-green time axis as "incident over / nothing to see" rather than "end state after recovery."
- I assumed `82.9%` was a confidence score (see below) — it is not labelled as anything on screen.
- I assumed C2 and C3 had been *ruled out* by the system, because they were barely visible — in fact they were just below the fold.

---

## (c) Trust requirements — what I would need to act on #1 at 3am

These are stated as requirements from the simulated persona, not as verified facts about the product.

1. **Show me the 2 lines that disagree — not just the count.** `✓ 48 · ✕ 2` tells me two lines argue against C1. At 3am, those two lines are the whole risk: if one of them says "gateway timeouts pre-date the deploy by 6 minutes," C1 is wrong and I am about to roll back a healthy deploy. The refined design (§4) requires the contradicting line visible on the card; this frame shows only the tally. A count of counter-evidence I cannot read is worse than no count — it tells me doubt exists and then hides it.
2. **Label what 82.9% is.** Confidence? Share of supporting evidence? Probability the cause is correct? I read it as confidence, which made me *distrust* it — 82.9% looks like a model output, and models are confidently wrong at 3am. If it is the share of pinned evidence, say so ("82.9% of pinned evidence"), and put the raw tally next to it. A number with no unit is a claim, not evidence.
3. **Show the shared evidence between C1 and C3.** C3's only evidence is L055 and L058 — both borrowed from C1. If I cannot see that on screen, I cannot tell whether C3 is an independent hypothesis or C1's shadow, and I cannot tell whether the 48/2 and 2/6 tallies are counting the same lines twice. A visible link ("also cited by #3") on the shared line is the difference between a real ranking and double-counting.
4. **A fix preview before I grab, and a verification after.** Before GRAB: one line saying what the fix *is* ("revert connect_timeout to 5s" / "roll back v2.14.3") and what it is expected to do. After GRAB: the "what changed after the fix" check — error rate falling, checkout recovering, before/after. Right now the demo ends at "fix selected." An on-call engineer is judged on recovery, not selection; a tool that stops at selection has done the easy half.
5. **Make the collapse legible without narration.** Either four one-word labels under the numbers (cost: 4 words, per the spec's own fallback) or a single line "200 lines → 64 kept, 119 duplicates, 9 stale, 8 unrelated." The video has narration; the product at 3am does not. If the discard accounting needs a voiceover to be understood, it is not on the screen yet.
6. **Fix the truncated chain labels and the missing headline.** `pa / che / inv` is not a service map, it is a guessing game, and the missing `200 lines → 3 causes` headline removes the one sentence that frames the whole screen. Both are spec violations visible in this exact screenshot (black `WarRoom` band still present; headline absent), not polish notes.

---

## (d) Highest-upside NEW FEATURE — "Fix verified" check (close the loop)

**Proposal: after GRAB, show a live before/after verification panel — "What changed after the fix" — as a first-class screen state, not an ending caption.**

Concretely: once the engineer grabs C1, the room shows the fix applied (e.g. `connect_timeout` reverted to 5s / rollback of v2.14.3) and then, on the same time axis, the next 60–90 seconds of *fresh* seeded lines: gateway timeouts falling, checkout success recovering, the three chain icons flipping back green in reverse causal order. One line at the end: `Checkout recovering — 03:21` (or, if the fix were wrong, `No recovery — re-rank`, which is itself the honest outcome). The panel answers the only question the incident commander will ask in the debrief: "how did you know it worked?"

**Why this is the highest-upside feature from the SRE's perspective:**
- **It converts triage into resolution.** Every APM/Grafana/Datadog surface I already use can rank a likely cause. None of them closes the loop in the same room. The 60-second decision is not the hard part of my night — the hard part is the 20 minutes after I act, watching to see whether I made it worse. A tool that verifies its own recommendation earns trust that no confidence score can buy, and it is the feature I would actually open at 3am instead of my existing dashboards.
- **It makes a wrong pick recoverable, which is what makes a right pick safe to make.** If the verification shows no recovery, the room re-ranks automatically — the reject path and the fix check become one mechanism. That directly answers my biggest fear in (c): acting on a plausible-but-wrong #1. Without it, GRAB is a one-way door; with it, GRAB is a testable hypothesis.
- **It is the strongest differentiator against the stated genre risk.** The refined design names the objection: "Grafana, but floating." A visible collapse plus a verification loop is the thing Grafana does not do in one place — Grafana shows the cause ranking *or* the recovery chart, in different views, minutes apart. War-Room showing both, in one room, on one axis, is the spatial argument made concrete.
- **It reuses everything already built.** The time axis, the chain icons, the seeded bundle, the scorer — the verification state is a second seeded window on the same machinery (fresh lines after the fix timestamp, same collapse, same chain flip in reverse). No new backend, no live data source, no LLM call. It is the cheapest big feature on the table.

**Runner-up considered and set aside:** a re-roll / "New incident" control (fresh seed, different correct cause). It is the right answer to "is this scripted?" and the judges will rightly ask for it, but from the on-call engineer's chair it proves the *demo*, not the *decision*. The fix-verified check proves the decision. If only one new feature ships, it is the verification loop; re-roll is second.

---

## Notes for the council (simulated-proxy framing, read as role-play, not evidence)

- The single strongest element in frame is the curated L055 evidence line — it alone carries the decision. Protect it; do not let de-texting cut the ID + timestamp prefix, which is the pin reference.
- The single weakest element in frame is the invisibility of C2/C3 and of counter-evidence. The screen currently persuades rather than letting the engineer check — which is exactly what a skeptical SRE will punish.
- Two spec violations are visible in this screenshot and should be fixed before any new feature: (1) headline `200 lines → 3 causes` absent, black `WarRoom` band present; (2) chain labels truncated to `pa / che / inv`.
- No interaction was possible from this proxy (static screenshot only; grab does not work via adb tap per the brief). Whether GRAB/REJECT actually re-rank and re-arrange the room as specified is unverified by this proxy and must be confirmed from a live run, not from this report.
