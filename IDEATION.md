# Pico Space Program — Ideation Report (Phases 1–6)

Prepared 25 Nov 2026 by a 9-panel ideation run (6 round-1 judges + 3 round-2 adjudicators). No joining, registering, submitting, paying or spending was done. Nothing in this report is authorised beyond ideation.

## The pick

**WINNER: War-Room — a solo on-call engineer's first-10-minutes incident room.** A seeded incident's timeline, logs, metrics and traces hang in space around the engineer while an AI agent triages 200 log lines down to three candidate causes, each with its evidence pinned to it; the engineer grabs the right cause and the room re-arranges around the fix, with time as a walkable axis.

**Why it wins:** it is the only candidate where the emulator demo *is* the product. Technical score 9/10 (highest in the set), fully emulator-demoable with zero demo degradation, and the agent does visible cognitive work — triage — which matches the competition's agent direction (Meta's $25k Best Agentic Interaction precedent) and opens a second prize lane (Best Use of Agentic Workflow, $1,500, eligibility turning on the build process). Round-2 user/impact ranked it #1 once the emulator constraint was applied: it is the only idea where user value is real *and* verifiable by a judge in 60 seconds. Android track top prize $10,000; up to 5 submissions per entrant; 32 cash prizes total.

**60-second judge demo:** a seeded incident loads; the agent narrows 200 log lines to three causes, evidence pinned to each; the engineer reads the pinned evidence, grabs the right cause, and the room re-arranges around the fix; the engineer walks the time axis to watch the fault propagate. Everything the judge sees is the real product running on the emulator.

**Ambition claim (one line):** the first incident tool where triage is a place you walk through — time as an axis, evidence as objects — not a dashboard you scroll.

**Zero-cost proof:** PICO Spatial SDK, official emulator, Android Studio, GitHub, YouTube and Discord are all free; the only cloud cost is a handful of Gemini free-tier calls per demo session (draft-stated free tier ~15 req/min, 1,500 req/day — UNVERIFIED, must be checked at build start); no headset, no paid API, no travel required. The finale invitation is optional and does not affect judging.

## Runner-up and fallback

**Runner-up: I9 Low-Vision Reading Companion** (round-1 total 41/60, highest overall). A low-vision user points at any real-world text and the app magnifies it into a floating window, reads it aloud with word highlighting — hands-free, gaze-followed, fully on-device (ML Kit + Android TTS, no cloud, risk score 10/10). **Promotion condition:** verify before build start either (a) the Kotlin Spatial SDK exposes a camera/passthrough readback path (currently UNVERIFIED), or (b) a demo device is obtainable via Program registration at app.picospaceprogram.com in time to record hardware video. If either is verified, I9 becomes the winner — its human need is the strongest in the set and its impact story survives even when its efficacy cannot be shown on the emulator.

**Fallback: I3 Memory Palace** (tech 8, fully emulator-demoable). A frontier model turns pasted notes into a persistent 3D room you walk through; the most genuinely spatial of the emulator-demoable alternatives and the closest to the StanfordXR SoulSpace walk-through pattern. **Promotion condition:** if early emulator prototyping shows War-Room reading as "Grafana, but floating" — i.e. the walkable time axis does not land — pivot to I3 before investing in polish.

## Strongest objections (recorded dissent)

- **To the winner (I7 War-Room):** Innovation 4/10 and Spatial Design 4/10 in round 1 — the draft's own warning is "Grafana, but floating." The spatial arrangement must do work a dashboard cannot; if the walkable time axis is claimed rather than built, judges score a competent dashboard-in-VR below a memorable experience. The demoability adjudicator's dissent: I7 is weakest on the two criteria that decide winning, and the pick should be revisited if the Kotlin readback path or a demo device is verified.
- **To the runner-up (I9):** its core (OCR on real text through the camera) cannot be verified by judges on the emulator; on the emulator the video shows a text magnifier reading a canned image, and its "something a phone app cannot do" claim collapses with the passthrough claim. Novelty 5/10 — a relocation of a solved phone utility, not an invention.
- **To I4 Field Copilot (round-1 #2, 39/60):** the user/impact adjudicator dissents most strongly against it as a finalist. Technical score 2/10: vision verification of a real step change will false-positive/false-negative live, and on the emulator the verification is indistinguishable from a script trigger. A finalist pick built on an unverifiable, safety-critical claim — where being wrong is worse than having no verification — is the riskiest bet of the six, not the strongest user story.
- **To I1 ShelfScan XR (round-1 #3, 35/60):** derivative — a port of Olly's own ShelfScan, innovation 5/10; on the emulator it is a stock-management diorama with canned data, and judges testing the APK exercise none of the pitched detection/anchoring.

## Phase 1 — Frozen rules (official rules page read 25 Nov 2026)

**Hackathon:** Build with AI — Pico Space Program (PICO Space Program Developer Competition 2027).
**Rules:** https://pico-space-program.devpost.com/rules
**Sponsor/administrator:** XR Bootcamp GmbH (Potsdam, Germany). PICO is brand/hardware partner only.
**Prizes:** $50,000 USD cash, 32 prizes. Best Android Track $10,000 winner / $5,000 runner-up / 8× $1,000 honourable mentions (3rd–10th); Best Unity Track $5,000 / $2,000 / 8× $1,000; Best Use of Frontier Models $1,500 / $1,000; Best Use of Agentic Workflow $1,500 / $1,000; Best Mobile App Port $1,500 / $1,000; Best XR App Port $1,500 / $1,000; Most Viral on Social 4× $500. Max 2 prizes per entrant, max 1 per track/category. Up to 5 submissions per entrant.
**Deadline:** registration & submission 18 Nov 2026 06:00 PT – 1 Feb 2027 12:00 PT (20:00 GMT). Judging 1–15 Feb 2027. Winners ~25 Feb 2027.
**Build window:** ~10 weeks from ~2 Dec 2026. New projects, or ports/significant updates built after 18 Nov 2026.
**Online/in-person:** fully online; optional finale in San Jose, Feb 2027 (up to 20 finalists invited, travel covered for one person per finalist; presenting does NOT affect judging; invitation can be declined — no required-travel gate).
**Eligibility:** 18+ and age of majority; legal resident of US, Canada (excl. Quebec), EU/EEA, UK, Switzerland or Türkiye. UK: ELIGIBLE. No student restriction. Solo allowed. Free to enter.
**Binary gates:** Devpost account, PICO developer account (free), Discord account (join official PICO Space Program Discord by submission). Registration at app.picospaceprogram.com OPTIONAL for entry, required for Program benefits (curriculum, AI credits, demo-device access, finale invitation). No headset needed — app must run on the PICO Platform OR the official PICO emulator.
**Judging (Stage 2, 25% each):** (1) Innovation & Creativity — originality and use of PICO spatial capabilities (multi-window layouts, passthrough, hand/eye input, scene understanding); (2) Spatial Experience Design — user journey, intuitive navigation, interactions that make sense spatially; (3) Technical Implementation — reliability/performance on PICO platform or emulator, correct SDK/engine use, effective AI-assisted workflows and PICO CLI (encouraged for all, required for the two AI categories); (4) Polish & Presentation — visual cohesion, sound, UI/UX, submission materials; videos must show real captured gameplay, not AI-generated footage standing in for the app. Stage 1 is pass/fail (complete, runs as submitted, fits theme, applies required PICO tools; AI categories also check AI-assisted workflow was used).
**Submission:** GitHub repo (public or private; if private, read access to @picospaceprogram-judge), installable APK as repo release or download link, text description (AI tools/models used and how, if any — required for the two AI categories), demo video <3 min showing the project running on the PICO Platform or official PICO emulator, public on YouTube.
**IP:** submissions remain the entrant's IP. Sponsor gets a non-exclusive licence to submission materials (video, text, screenshots, name/logo) for judging/admin/marketing in perpetuity, and to access/build/install/run the project for judging and verification. Non-public source code is NOT covered by the public-disclosure licence.
**AI rules:** AI-assisted workflows (e.g. PICO CLI with an AI coding agent) highly encouraged and REQUIRED for Best Use of Agentic Workflow and Best Use of Frontier Models. Description must list AI tools/models used; sponsor may request prompt logs or chat history. Those two categories must also explain AI use in the video. Program AI credits do not count as prohibited financial support.

## Phase 2 — Previous-winner patterns

- First edition of this exact competition (opened 18 Nov 2026): no previous winners. Adjacent evidence:
  - PICO Space Program 2026 China Developer Competition (opened 29 Oct 2026, RMB 462,400+, tracks PICO Spatial / Unity Spatial / OpenXR) runs in parallel; no winners yet.
  - Meta VR Start ($1M, closed 18 Nov 2026): its one agent-themed award, $25,000 Best Agentic Interaction, is for apps with AI at their core — the industry direction is agent-built/agent-core XR, which this competition mirrors with its two AI categories.
  - StanfordXR Immerse the Bay 2025 (PICO-supported): Glucose MR (privacy-first, real-time nutrition guidance for diabetes — Best SecureMR App), Spatial Canvas (the web as a 3D workspace), SoulSpace (journaling you walk through — Best Overall Design & Storytelling), SecureFab XR (privacy-first MR training for regulated manufacturing). Pattern: judges rewarded privacy-first design, real-world utility, and storytelling/design — not raw tech demos.
  - VR.org analysis (Nov 2026): Kotlin/Android top prize ($10,000) pays double Unity ($5,000) — platform direction is native Android/Kotlin; the agentic-workflow category pays for the build process itself.
- Crowded categories: language-learning apps, generic productivity dashboards, flat-app ports floating in space.

## Phase 3 — Ideas generated (10; moonshots I4, I5, I6; stretch I10)

| ID | Idea | Wins on | Biggest risk |
|---|---|---|---|
| I1 | ShelfScan XR — shelf states overlaid in passthrough | Spatial Design + Technical | Passthrough anchoring unreproducible on emulator |
| I2 | Ghost of the Flat — "where are my keys?" spatial memory | Innovation + Spatial Design | Cross-session object re-ID is research-grade |
| I3 | Memory Palace — notes become a walkable 3D room | Innovation + Frontier Models | Layout arbitrariness; recall benefit UNVERIFIED |
| I4 | Field Copilot — hands-free technician, vision-verified steps | Innovation + Technical | Vision verification false-positives/negatives live |
| I5 | Pair-Programmer in Space — PR review room with agent | Agentic Workflow | Reading code in a headset is worse than a monitor |
| I6 | Interpreter's Market — language learning in a virtual market | Spatial Design + Polish | Most crowded XR category; STT/pronunciation UNVERIFIED |
| I7 | War-Room — incident triage as a walkable room | Technical + Innovation | "Grafana, but floating" if the spatial axis doesn't land |
| I8 | Shopkeeper's Dashboard — sales/stock charts over real shelves | Spatial Design | Same user/setting as I1; seeded data, no live POS |
| I9 | Low-Vision Reading Companion — point, magnify, read aloud | Spatial Design + impact | Needs camera frames passthrough does not expose |
| I10 | Debate Chamber — argue with a frontier model, evidence as cards | Innovation + Frontier Models | Chatbot with scenery unless card-sorting is essential |

Zero-cost routes per idea are in the working draft (IDEATION-DRAFT.md in this folder). All routes are free tiers / on-device / open source; the only cloud dependency anywhere is the Gemini free tier (UNVERIFIED limits).

## Phase 4 — Panel round 1 (scores 0–10; weights 25/25/25/25)

| Idea | Tech | Innov | Biz | User | UI/UX | Risk | Total /60 |
|---|---|---|---|---|---|---|---|
| I1 ShelfScan XR | 4 | 5 | 5 | 4 | 8 | 9 | 35 |
| I2 Ghost of the Flat | 3 | 7 | 3 | 3 | 9 | 8 | 33 |
| I3 Memory Palace | 8 | 5 | 3 | 3 | 6 | 7 | 32 |
| I4 Field Copilot | 2 | 7 | 8 | 6 | 9 | 7 | 39 |
| I5 Pair-Programmer | 6 | 4 | 2 | 2 | 3 | 7 | 24 |
| I6 Interpreter's Market | 5 | 3 | 3 | 4 | 7 | 6 | 28 |
| I7 War-Room | 9 | 4 | 4 | 3 | 4 | 8 | 32 |
| I8 Shopkeeper's Dashboard | 7 | 3 | 4 | 4 | 5 | 8 | 31 |
| I9 Low-Vision Reading Companion | 5 | 5 | 7 | 6 | 8 | 10 | 41 |
| I10 Debate Chamber | 8 | 6 | 2 | 2 | 3 | 7 | 28 |

Panel top 3s: Technical: I7, I3, I10. Innovation: I2, I4, I10. Business: I4, I9, I1. User: I4, I9, I1. UI/UX: I2, I4, I9. Risk: I9, I1, I7.

**Decisive technical finding (round 1):** the official PICO emulator does NOT support real-world sensing — SpatialML inference is officially unsupported in the emulator / needs a PICO OS 6 device, and spatial-mesh scanning requires a headset; the emulator shows UI only, no real room scan. Sources (third-party field notes from emulator runs, NOT official PICO docs — strong but not official evidence): https://www.darkstring.com/pico-dev/spatial-ml and https://www.darkstring.com/pico-dev/spatial-mesh. PICO's own passthrough docs state the system processes passthrough images and "the app is unable to access any images or videos of users' surroundings" (Unity/OpenXR docs; whether the Kotlin Spatial SDK exposes the same restriction or a RelaxMR readback path is UNVERIFIED for this track). Consequence: any idea whose core needs camera frames (I1, I2, I4, I9) cannot be assumed demoable on the emulator, and Olly has no headset to record hardware video on.

## Phase 5 — Shortlist, critique, round 2

Shortlist by round-1 total: I9 (41), I4 (39), I1 (35). Round-2 adjudicators (demoability, innovation, user/impact) tested them against the emulator finding and the previous-winner patterns:

- **Demoability:** all three FAIL. I9 least-bad (its OCR+TTS pipeline at least runs on canned input); I4 hardest (verification becomes tautological on a virtual panel); I1 becomes a stock-management diorama. Replacement ranking: I7, I3, I10. Recommended pick: I7.
- **Innovation:** ranked I4, I3, I10, I9, I1, I7 — but the strongest objection to I4 is that its memorable core may be unshowable; I9 filed as "seen it before" (worthy, safe, forgettable as an idea); I7 ranked last as "Grafana, but floating."
- **User/impact (emulator-constrained):** ranked I7, I9, I1, I4, I3, I10. The emulator flips I4 from 2nd to 4th and lifts I7 from joint-last to 1st. I7 is the only idea where user value is real and verifiable by the judge in 60 seconds; I3 and I10 could not be rescued by any reframe.
- **Multi-pass check on the winner (I7):** crowded-category lens — FAILS unless the walkable time axis is genuinely built (the "Grafana, but floating" risk is the build's central task); feasibility lens — PASSES (tech 9, most reliable agent pattern, deterministic seeded demo); demoability lens — PASSES (the only candidate where the emulator demo is the product); ambition bar — CONDITIONAL PASS (ambitious only if time-as-axis and evidence-in-space do real work; a re-skinned dashboard fails it); zero-cost bar — PASSES (seeded data + Gemini free tier, limits UNVERIFIED).
- **Dissent recorded:** the demoability adjudicator notes the pick should be revisited if the Kotlin readback path or a Program demo device is verified (resurrecting I9); the innovation adjudicator ranks I7 last on novelty; the user/impact adjudicator dissents most strongly against I4 as a finalist.

## Risks and honest gaps

- No pilot, user, buyer conversation or measured outcome exists for any idea. Nothing about time saved, accuracy or willingness to pay is validated.
- Gemini free-tier limits (~15 req/min, 1,500 req/day as stated in the working draft) are UNVERIFIED — must be checked at build start; if the free tier is lower or requires a billing account, the zero-cost route for the agent loop must be re-proven (local model or pre-generated summaries).
- Kotlin/XR is a new stack for Olly; the build's risk is layout/UX quality in a first-time 3D environment, not an unsolved sensing problem — but the learning curve is real in a 10-week window.
- The emulator finding rests on third-party field notes, not official PICO docs; the Kotlin readback question is UNVERIFIED. If it turns out a readback path exists, I9 should be revisited as the pick.
- War-Room's innovation case depends entirely on executing the walkable time axis and evidence-in-space well; a competent-but-flat implementation scores a dashboard-in-VR and loses.
- PICO Space Program is a first edition run by a German training company (XR Bootcamp GmbH), not PICO itself — prize fulfilment rests with the sponsor; no track record for this competition exists.

## Next step needing Olly's approval

Pick Pico Space Program + War-Room (or promote I9/I3 per the conditions above). Nothing beyond ideation is authorised. After his pick, the human-only first steps are: create a free PICO developer account, join the official PICO Space Program Discord, and verify the Gemini free tier and the Kotlin camera-readback question at build start.

## Shortlist — the other two hackathons (ranked)

1. **QNX Global Hackathon** — $50,000 cash; deadline 15 Dec 2026 19:00 GMT; online, UK-eligible, solo OK; grand $10,000, 5× $4,000 category winners, 5× $2,000 runners-up, 3× $1,000 honourable mentions, 2× $3,500 bonus. Best lane: Developer Tooling & Host Tools (a host-side AI-assisted dev tool) or Open-Source Contribution & Ports. Binary gate to clear first: the free SDP 8.0 licence must actually be downloadable from QNX Everywhere (UNVERIFIED — needs myQNX sign-in, human-only). First edition, no previous winners; domain fit is weaker (embedded/RTOS vs Olly's AI strengths). Idea seed: an AI-assisted QNX build/test companion that turns a failing QNX boot log into a diagnosed fix.
2. **DeveloperWeek 2027 Hackathon** — small cash (~$9,000 across sponsor tracks: Kilo $1,500 1st / $500 2nd, Red Hat $1,000×2, MESCIUS $1,000×2, Descope $1,000, Nimble $1,000; overall winner gets hardware/passes, not cash); online 25 Jan–11 Feb 2027 (in-person awards Santa Clara optional); 18+, any country, teams 1–5, solo OK. Best lane: Kilo "For Devs, By Devs" (dev tools / coding agents) — strong skill fit, weak cash. Idea seed: a coding-agent plugin that turns a repo's failing CI into a verified fix with a replayable proof run.

## Rejected (with reasons)

- **AWS MSP AI Hackathon** ($64,000, deadline 11 Dec 2026) — KILLED by a binary gate: entrants must be employed by/authorized to act for an AWS Partner Network-registered organisation, with a corporate email on the APN domain at registration. Olly's employer APN status is UNVERIFIED and authorisation is an employer decision. Also $200 promo credits expire 31 Dec 2026 and extra AWS charges are the entrant's responsibility.
- **Kiroween 2026** ($100,000+, deadline 4 Dec 2026) — deadline is ~2 days after Olly's current load ends; 17,000+ registrants; requires building a new app with Kiro (unfamiliar tool); not a genuine quick win.
- **#BuildHybridAI 2026** ($30,000, deadline 30 Nov 2026) — already asked about 24 Nov, unanswered; deadline has effectively passed for a new build; no new angle found.
- **NFL Big Data Bowl 2027** ($100,000, Kaggle, deadline 6 Jan 2027) — sports-analytics domain, previously assessed as weakest fit; pure analysis competition, no build.
- **HackOut! 2027 / AI for Human Impact (BASIS)** — student-only; excluded.
- **LaunchPad Hacks** — student-only; excluded.

## Sources

- Pico rules: https://pico-space-program.devpost.com/rules
- Pico Devpost page: https://pico-space-program.devpost.com/
- VR.org on the Pico competition: https://vr.org/articles/pico-space-program-build-with-ai-50000-kotlin-double-unity-2026
- Emulator sensing limits (third-party field notes): https://www.darkstring.com/pico-dev/spatial-ml and https://www.darkstring.com/pico-dev/spatial-mesh
- PICO passthrough docs: https://developer.picoxr.com/document/unity-openxr/passthrough/
- StanfordXR Immerse the Bay 2025 (PICO projects): https://developer.picoxr.com/blog/pico-developers-represent-at-stanfordxr-immersive-the-bay-2025/
- PICO Space Program 2026 China competition: https://developer-cn.picoxr.com/en/blog/pico-space-program-CN-is-now-live/
- Open hackathon landscape (21 Nov 2026): https://www.agenthustles.com/answers/ai-hackathons-with-cash-prizes/
- QNX rules: https://qnx.devpost.com/rules
- DeveloperWeek 2027 rules: https://developerweek-2027-hackathon.devpost.com/rules
- AWS MSP rules: https://aws-agentic-msp.devpost.com/rules
