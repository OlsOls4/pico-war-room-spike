# Pico Space Program — Ideation Working Draft (Phase 1–3)

Prepared 25 Nov 2026. Coordinator working file; final report goes to IDEATION.md after Phase 5.

## Phase 1 — Frozen rules (read from the official rules page 25 Nov 2026)

**Hackathon:** Build with AI — Pico Space Program (PICO Space Program Developer Competition 2027).
**Rules URL:** https://pico-space-program.devpost.com/rules
**Sponsor/administrator:** XR Bootcamp GmbH (Potsdam, Germany). PICO is brand/hardware partner only, not sponsor/administrator.
**Prize total:** $50,000 USD cash, 32 prizes. Cash confirmed (USD).
- Best Android Track: $10,000 winner; $5,000 runner-up; 8× $1,000 honourable mentions (3rd–10th).
- Best Unity Track: $5,000 winner; $2,000 runner-up; 8× $1,000 honourable mentions.
- Best Use of Frontier Models: $1,500 winner; $1,000 runner-up.
- Best Use of Agentic Workflow: $1,500 winner; $1,000 runner-up.
- Best Mobile App Port: $1,500 winner; $1,000 runner-up.
- Best XR App Port: $1,500 winner; $1,000 runner-up.
- Most Viral on Social: 4× $500.
- Max 2 prizes per entrant, max 1 per track/category. Up to 5 submissions per entrant.
- Finale (San Jose, Feb 2027): up to 20 finalists invited, travel covered for one person per finalist; presenting does NOT affect judging; invitation can be declined/forfeited — no required-travel gate.
**Deadline:** Registration & submission 18 Nov 2026 06:00 PT – 1 Feb 2027 12:00 PT (20:00 GMT). Judging 1–15 Feb 2027. Winners ~25 Feb 2027.
**Build window:** ~10 weeks from ~2 Dec 2026 (after Olly's current load ends). New projects, or ports/significant updates built after 18 Nov 2026.
**Online/in-person:** Fully online build and submission; optional in-person finale (see above).
**Eligibility:** 18+ and age of majority; legal resident of US, Canada (excl. Quebec), EU/EEA member state, UK, Switzerland or Türkiye. UK: ELIGIBLE. Non-student: no student restriction (no student-only category). Solo allowed (individual entrant; teams also allowed). Free to enter.
**Binary gates:** Devpost account, PICO developer account (free), Discord account (must join official PICO Space Program Discord by submission). Registration at app.picospaceprogram.com is OPTIONAL for entry but required for Program benefits (curriculum, AI credits, demo-device access, finale invitation). No headset needed — app must run on the PICO Platform OR the official PICO emulator.
**Judging criteria (Stage 2, equally weighted, 25% each):**
1. Innovation & Creativity (25%): originality; use of PICO spatial capabilities (multi-window layouts, passthrough, hand/eye input, scene understanding).
2. Spatial Experience Design (25%): user journey quality; intuitive navigation, onboarding, interactions that make sense spatially, not flat-screen.
3. Technical Implementation (25%): reliability/performance on PICO platform or emulator; correct use of PICO Spatial SDK or engine integration; effective use of AI-assisted workflows and PICO CLI (encouraged for all, required for the two AI categories).
4. Polish & Presentation (25%): visual cohesion, sound, UI/UX, submission materials quality. Videos must show real captured gameplay, not AI-generated footage standing in for the app.
- Stage 1 is pass/fail (complete, runs as submitted, fits theme, applies required PICO tools; AI categories also check AI-assisted workflow was used).
**Submission requirements:** GitHub repo (public or private; if private, grant read access to @picospaceprogram-judge), installable APK as a repo release or download link, text description (incl. AI tools/models used and how, if any — required for the two AI categories), demo video <3 min showing the project running on the PICO Platform or official PICO emulator, publicly visible on YouTube. Track + award categories chosen on the form.
**IP terms:** Submissions remain the entrant's IP. Sponsor gets a non-exclusive licence to use submission materials (video, text, screenshots, name/logo) for judging/admin/marketing in perpetuity, and to access/download/build/install/run the project for judging and verification (incl. public demo at the finale). Non-public source code is NOT covered by the public-disclosure licence and may only be shared with judging/verification people under confidentiality. Entrant may contract third parties for technical assistance provided the work product is solely the entrant's.
**AI rules:** AI-assisted development workflows (e.g. PICO CLI with an AI coding agent) are highly encouraged and REQUIRED for Best Use of Agentic Workflow and Best Use of Frontier Models. If AI tools were used, the description must list the AI tools and models used; sponsor may request prompt logs or chat history as evidence. Entrants in those two categories must also explain in the video how they used the AI agent to build the project. "Access to the curriculum, AI credits, demo devices, developer tools and other benefits made available under the PICO Space Program does not constitute financial or preferential support."
**Most Viral on Social:** separate engagement-based prize (post on X/LinkedIn/Instagram/TikTok/YouTube tagging PICO + #PICOSpaceProgram, 18 Nov 2026–1 Feb 2027; engagement counted 2 Feb 2027).

**Zero-cost route (to be verified at build start):** PICO Spatial SDK free; official PICO emulator free; Android Studio free; Unity Personal free (revenue/funding under $100k); PICO CLI free; PICO developer account free; Discord/Devpost/YouTube/GitHub free. Frontier-model calls in-app: needs a free tier — candidates: Google AI Studio Gemini API free tier, Hugging Face Inference free tier; limits to be checked against the idea's actual call volume at build time. Program AI credits via app.picospaceprogram.com registration are a possible organiser-provided route (amount/limits UNVERIFIED — registration is optional for entry). Olly's OpenAI work-account credits are NOT a zero-cost route for this build (work account, and spend needs his approval) — do not assume them.

## Phase 2 — Previous-winner patterns

- This is the FIRST edition of this exact competition (opened 18 Nov 2026): no previous winners exist. Adjacent evidence:
  - **PICO Space Program 2026 China Developer Competition** (opened 29 Oct 2026, RMB 462,400+, tracks PICO Spatial / Unity Spatial / OpenXR) runs in parallel; no winners yet.
  - **Meta VR Start ($1M, closed 18 Nov 2026):** its one agent-themed award, $25,000 Best Agentic Interaction, is for apps with AI at their core — the industry direction is agent-built/agent-core XR, which this competition mirrors with its two AI categories.
  - **StanfordXR Immerse the Bay 2025 (PICO-supported):** rewarded projects were Glucose MR (privacy-first, real-time nutrition guidance for diabetes — Best SecureMR App), Spatial Canvas (the web as a 3D workspace), SoulSpace (journaling you walk through — Best Overall Design & Storytelling), SecureFab XR (privacy-first MR training for regulated manufacturing). Pattern: judges rewarded privacy-first design, real-world utility, and storytelling/design — not raw tech demos.
  - **VR.org analysis (Nov 2026):** Kotlin/Android top prize ($10,000) pays double Unity ($5,000) — the platform direction is native Android/Kotlin; the agentic-workflow category pays for the build process itself.
- Crowded-category warnings: language-learning apps, generic productivity dashboards, and "floating panels" ports of flat apps are the obvious entries; a flat app floating in space scores poorly on Spatial Experience Design (25%).

## Phase 3 — Ideas (all for the Android track unless noted; all solo-buildable)

### I1. ShelfScan XR — the shop shelf, in passthrough
- One sentence: A convenience-store owner wearing the headset walks their aisle in passthrough and sees each shelf overlaid with its live state (Full / Low / Gap) plus floating restock cards, the ShelfScan concept rebuilt as a spatial app.
- Wins on: Spatial Experience Design + Technical Implementation (scene understanding + camera on real shelves).
- 3-min demo: owner walks a real shelf row; gaps glow red in passthrough; tap a gap card to see the missing product count and confirm a restock; the shelf state flips to Full.
- Feasibility: medium-high. Reuses the ShelfScan detection logic (OpenCV on-device) ported to Kotlin; the hard part is stable anchoring of overlays to real shelves in passthrough.
- Zero-cost route: PICO Spatial SDK + emulator free; OpenCV open source; no cloud calls needed (on-device detection). Free-tier limit: none (fully on-device).
- Biggest risk: passthrough anchoring/scene understanding quality on the emulator (judges test on emulator or hardware; real-shelf anchoring may not reproduce in their environment).

### I2. Ghost of the Flat — "where are my keys?"
- One sentence: A home inventory that remembers where things are: scan rooms once, and later ask in passthrough "where are my keys?" and the app points at them with a glowing marker.
- Wins on: Innovation & Creativity + Spatial Experience Design (a genuinely spatial problem, not a flat app).
- 3-min demo: scan a living room, place three objects, leave, return, ask by voice where the keys are; a marker and path appear in passthrough; tap to mark found.
- Feasibility: medium. Object labelling via on-device detection + spatial anchors; voice via on-device or free-tier speech.
- Zero-cost route: on-device detection (open models); optional Gemini free tier for natural-language queries. Limit: Gemini free tier ~15 req/min, 1,500 req/day — far above demo needs.
- Biggest risk: object re-identification across sessions is genuinely hard; a demo that only works in the room it was scanned in looks like a trick.

### I3. The Memory Palace — walk through your notes
- One sentence: A note-taker that turns a text dump into a persistent 3D room you walk through — each memory is an object on a shelf, and a frontier model generates the room's layout from what you wrote.
- Wins on: Innovation & Creativity + Best Use of Frontier Models (model generates the spatial experience itself).
- 3-min demo: paste meeting notes; the room builds itself around the judge; walk to the "decisions" shelf, grab a card, hear it read aloud.
- Feasibility: medium. Room generation is procedural placement from model output (structured JSON), not free-form 3D generation — the model only decides layout, the app renders it.
- Zero-cost route: Gemini free tier for layout generation (a few calls per session); everything else on-device. Limit: as I2, well within free tier.
- Biggest risk: "AI generates a room" can look gimmicky if the layout is arbitrary; the spatial metaphor must genuinely help recall or it is a demo trick.

### I4. [MOONSHOT] Field Copilot — the hands-free technician
- One sentence: A field technician repairing real equipment sees step markers overlaid on the machine in passthrough while an AI agent talks them through the job, verifies each step with scene understanding, and refuses to advance until the step is actually done.
- Wins on: Innovation & Creativity + Technical Implementation (scene understanding as a verification loop, not a gimmick).
- 3-min demo: technician faces a (real or mock) control panel; the agent highlights the next switch, the technician flips it, the app verifies the state change visually and advances; one deliberate wrong move is caught and corrected.
- Feasibility: medium-low. Step verification via vision is the hard part; fallback is a guided checklist with manual confirmation if verification slips.
- Zero-cost route: on-device vision for verification; Gemini free tier for the agent's dialogue. Limit: a handful of calls per job — within free tier.
- Biggest risk: vision verification failing live makes the core loop look broken; the fallback (manual confirm) must be designed in from day one, not bolted on.

### I5. [MOONSHOT] Pair-Programmer in Space — the agent coding room
- One sentence: A code-review room where a pull request's files float as windows around the reviewer, an AI agent explains each diff out loud and proposes fixes, and the reviewer grabs windows, approves or rejects with hand gestures.
- Wins on: Innovation & Creativity + Best Use of Agentic Workflow (the app is an agent workflow, built by an agent workflow).
- 3-min demo: open a real PR; the agent walks through three diffs, flags one real bug, proposes a fix; reviewer accepts with a pinch; the fix lands.
- Feasibility: medium-low. Multi-window spatial layout is the SDK's home turf; the hard parts are a good code-rendering surface in VR and keeping the agent's explanations tight.
- Zero-cost route: GitHub API free tier (5,000 req/hr authenticated); Gemini free tier for diff summaries. Limit: well within both.
- Biggest risk: reading code in a headset is fatiguing and judges may find it a worse experience than a monitor — the spatial layout must earn its place (e.g. seeing the whole call graph at once), not just float a flat editor.

### I6. [MOONSHOT] The Interpreter's Market — learn a language by walking through it
- One sentence: A language learner walks through a virtual market where a frontier-model shopkeeper speaks only the target language, corrects the learner live, and every object can be grabbed, named and bought with play money.
- Wins on: Spatial Experience Design + Polish & Presentation (voice, embodiment, a complete little world).
- 3-min demo: learner enters the market, asks for bread in French, is corrected on pronunciation, buys it, and the shopkeeper switches to a harder negotiation.
- Feasibility: medium. Speech-to-text/text-to-speech via free tiers; the shopkeeper is a Gemini chat loop; the market is a small hand-built 3D scene.
- Zero-cost route: Gemini free tier for dialogue; free TTS/STT tiers (check limits at build: Gemini Live API free tier or Android on-device speech). Limit: a few minutes of dialogue per demo — within free tier if using text-based STT on-device.
- Biggest risk: language-learning apps are the most crowded XR category in existence; the agent must be visibly better than a phrasebook (live correction, adaptive difficulty) or it is baseline.

### I7. War-Room — the incident, as a place
- One sentence: An on-call engineer steps into a 3D war-room where the live incident's timeline, logs, metrics and traces hang in space around them, and an agent triages the noise into three candidate causes with evidence pinned to each.
- Wins on: Technical Implementation + Innovation (multi-window spatial layout used for a real sense-making task).
- 3-min demo: a real (seeded) incident unfolds; the agent narrows 200 log lines to three causes; the engineer grabs the right one and the room re-arranges around the fix.
- Feasibility: high. Multi-window layout + a log-ingest backend; the agent is a summariser over structured data, not free-form.
- Zero-cost route: seeded/demo log data (no live infra needed); Gemini free tier for triage summaries; static hosting free.
- Biggest risk: it can read as "Grafana, but floating" — the spatial arrangement must do work a dashboard cannot (e.g. time as a walkable axis).

### I8. The Shopkeeper's Dashboard — a small business, as a room
- One sentence: A small-shop owner stands in their shop and sees sales, stock and margins as 3D charts floating over the real shelves, asking the agent questions by voice and getting answers as charts.
- Wins on: Spatial Experience Design + Potential Impact (real user, real decisions, genuinely spatial anchoring).
- 3-min demo: owner asks "what's selling worst this week?"; a bar chart grows over the slow shelf; asks "what should I reorder?"; a restock list appears with margins.
- Feasibility: high. Charts in space + voice Q&A over a small seeded dataset; no live POS integration needed for the demo.
- Zero-cost route: fully on-device with seeded data; Gemini free tier for voice Q&A. Limit: a handful of calls per demo.
- Biggest risk: nearest neighbour to I1 (same user, same setting) and to every "dashboard in VR" entry; needs a distinct, memorable interaction (voice-to-chart) to stand out.

### I9. Low-Vision Reading Companion
- One sentence: A low-vision user points at any text in the real world and the app magnifies it into a floating window, reads it aloud, and highlights each word as it speaks, all in passthrough.
- Wins on: Spatial Experience Design + real impact (accessibility is a genuine spatial use: the window goes where the eyes are).
- 3-min demo: point at a medicine label and a bus timetable; both are read aloud with word highlighting; font size and contrast adjust by voice.
- Feasibility: high. OCR on-device (ML Kit free) + TTS on-device; no cloud needed.
- Zero-cost route: fully on-device (ML Kit Text Recognition + Android TTS are free, no quotas). Limit: none.
- Biggest risk: judges may see it as a utility rather than an innovation; the demo must show something a phone app cannot do (hands-free, gaze-followed, in the world).

### I10. [STRETCH] The Debate Chamber — argue with a frontier model, in space
- One sentence: A user debates a motion with a frontier-model opponent whose arguments appear as evidence cards around them; the user grabs cards, challenges them, and the model concedes or counters with sources.
- Wins on: Innovation & Creativity + Best Use of Frontier Models (the model is the experience, not a feature).
- 3-min demo: "Should cities ban cars from centres?" — the model argues for, the user argues against; each claim lands as a card with a source; the model concedes one point live.
- Feasibility: medium. Dialogue loop + card placement; the hard part is making concessions feel real rather than scripted.
- Zero-cost route: Gemini free tier for the debate loop (a few dozen calls per session — within 1,500/day).
- Biggest risk: pure conversation in a headset is a weak spatial case; the cards must be essential (e.g. you physically sort evidence into "proven / disputed" piles) or it is a chatbot with scenery.

## Phase 4 — Panel round 1 scores (all 0–10; weights are 25% each for Innovation, Spatial Design, Technical, Polish)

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
Top 3 by total: I9 (41), I4 (39), I1 (35).

**Decisive technical finding (round 1, technical judge, verified by web search 25 Nov 2026):** the official PICO emulator does NOT support real-world sensing — SpatialML inference is officially unsupported in the emulator / needs a PICO OS 6 device, and spatial-mesh scanning requires a headset; the emulator shows UI only, no real room scan. Sources (third-party field notes from emulator runs, NOT official PICO docs — strong but not official evidence): https://www.darkstring.com/pico-dev/spatial-ml and https://www.darkstring.com/pico-dev/spatial-mesh. PICO's own passthrough docs state the system processes passthrough images and "the app is unable to access any images or videos of users' surroundings" (Unity/OpenXR docs; whether the Kotlin Spatial SDK exposes the same restriction or a RelaxMR readback path is UNVERIFIED for this track). Consequence: any idea whose core needs camera frames (OpenCV/OCR/object re-ID/vision verification — I1, I2, I4, I9) cannot be assumed demoable on the emulator, and Olly has no headset to record a hardware video on. Judges test on the emulator or hardware, and may judge on video/description alone. The video must show real captured gameplay, not AI-generated footage standing in for the app.

- **QNX Global Hackathon** — $50,000 cash, deadline 15 Dec 2026 14:00 ET (19:00 GMT), online, UK eligible, solo OK. Grand $10,000; 5× $4,000 category winners; 5× $2,000 runners-up; 3× $1,000 honourable mentions; 2× $3,500 bonus. Judging: 4 criteria equally weighted (Tech Implementation, Design, Potential Impact, Innovation & AI Creativity). Free SDP 8.0 via QNX Everywhere (rules link). First edition — no previous winners. Fit issue: embedded/RTOS domain vs Olly's AI/agent strengths; best lane is Developer Tooling & Host Tools (a host-side tool) or Open-Source Contribution & Ports. Licence actually downloadable: UNVERIFIED (needs myQNX sign-in, human-only). Parked by silence earlier; included because the rules page now explicitly links free access — the licence check is the binary gate to clear first.
- **DeveloperWeek 2027 Hackathon** — cash is small: sponsor tracks $1,000–$1,500 each (Red Hat $1,000×2, MESCIUS $1,000×2, Descope $1,000, Nimble $1,000, Kilo $1,500 1st + $500 2nd); overall winner gets hardware/passes, not cash. Online 25 Jan–11 Feb 2027 (in-person awards Santa Clara, optional), 18+, any country, teams 1–5 (solo OK). Best lane: Kilo "For Devs, By Devs" (dev tools / coding agents) — strong skill fit, weak cash.
- **AWS MSP AI Hackathon** — KILLED. $64,000 cash, deadline 11 Dec 2026, but eligibility requires being employed by/authorized to act for an AWS Partner Network-registered organisation, with corporate email on the APN domain at registration. Olly's employer APN status is UNVERIFIED and authorisation is an employer decision — a binary gate he cannot clear alone. Also $200 promo credits expire 31 Dec 2026 and extra AWS charges are the entrant's responsibility (cost risk).
- **Kiroween 2026** — REJECTED. $100,000+, deadline 4 Dec 2026 14:00 PT — only ~2 days after Olly's current load ends (2 Dec); 17,000+ registrants; requires building a new app with Kiro (unfamiliar tool); not a genuine quick win.
- **NFL Big Data Bowl 2027** — also considered: $100,000, Kaggle, deadline 6 Jan 2027, solo, zero cost. Rejected: sports-analytics domain, previously assessed as weakest fit; no build, pure analysis competition.
