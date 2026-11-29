# Pico Space Program — Council Down-Select (26 Nov 2026)

5 panels run in parallel off IDEATION.md (25 Nov). No joining, registering, submitting, paying or spending.

## Pick: War-Room (I7) — spike-gated

Solo on-call engineer incident room; AI agent triages 200 seeded log lines to 3 causes with pinned evidence; walkable time axis; room re-arranges around the fix. Lanes: Android top $10,000 + Best Use of Agentic Workflow $1,500 (build with PICO CLI + AI coding agent, keep prompt logs). Frontier Models $1,500 also open if triage runs a frontier model live in the experience.

Why it wins: only candidate whose core claim a judge can verify live in 60s on the emulator; highest technical feasibility (judges 9/10); engineers unanimous I7 > I3 > I9; UI/video panel: only fully real demo. Researchers: no collision with any previous winner or visible current entry; DevOps/SRE lane empty. Rules re-verified live 26 Nov: $50k / 32 prizes, deadline 1 Feb 2027 12:00 PT, UK eligible, solo, 25% x 4 criteria — no material change.

## New material facts (26 Nov)

- Main page now says emulator-only submissions (in-headset files/videos disqualified); rules still say Platform OR emulator. Safe course: build + record emulator-only. Strengthens War-Room, kills any I9 hardware-video route.
- Judges need not test the APK (rules §4) — video + description must carry the whole case.
- Social post ambiguous: main page says a public post is needed to enter; rules treat it as Most Viral only. Safe course: publish at least one eligible post anyway.
- Genre risk found: Immersive APM (Steam) already does spatial observability + AI assistant ("Tessa"). War-Room collides head-on if built as floating Grafana panels; differentiation exists ONLY if triage-collapse + walkable time axis are the product.
- PICO CLI 0.7.0: agent-generated 3D assets + Smart View agent-recorded demo video (emulator only); hand tracking now works in emulator via webcam.
- Devpost gallery still unpublished; ~420 registered participants (researchers). Empty gallery is NOT proof of no competitors. Re-check gallery Dec/Jan; Meta VR Start 2026 winners ~11 Dec (esp. $25k Accessibility — an Echo Eyes win would make I9's collision fatal); PICO China winners 26 Dec.

## Runner-up: D2 Gridkeeper / Blackout (fresh, judges' idea)

City grid at night, fault cascades visibly across substations, agent co-pilot predicts next hop, operator reroutes in space, lights return. Judges 28/40 — highest total (Innovation 7, Spatial 8, Technical 7, Polish 6) vs War-Room 26/40 (5/5/9/7). Highest ceiling; unproven legibility; "tool or game?" framing risk.

**Promotion condition (exact):** before committing the build, run a time-boxed 1–2 day spike on D2's cascade legibility AND War-Room's walkable time axis, tested cold. If the cascade reads clearly in 60 seconds AND the time axis reads flat ("Grafana, but floating"), promote D2 to the pick.

## Other conditions

- **I9 Low-Vision (22/40, third):** promotes ONLY if, before build start, the Kotlin camera-readback path is verified OR a Program demo device is in hand — and on a proven magnification/gaze interaction, not the OCR-read-aloud story alone (Echo Eyes + Iris already did that core; it did not win). Mission Control registration still "coming soon"; demo devices limited, in-person only, no guarantee.
- **I3 Memory Palace (26/40, tied with War-Room):** fallback if the War-Room spike shows the time axis does not land AND D2 also fails legibility. Then build with a rule-based layout grammar first (chronology = corridor, hierarchy = rooms, links = doorways), judge-supplied notes as demo input. SoulSpace precedent caps its originality; lead with verifiable recall, not walkability.
- **D1 The Hearing (27/40):** highest novelty (argument-as-space, verdict flips when a card moves) but verdict credibility is the hardest problem in the set; not the pick — deterministic verdict model unproven.

## Biggest risk (War-Room)

"Grafana, but floating." Innovation + Spatial Design are 50% of the score and War-Room is weakest there (5+5). The time axis must be a genuine state change (room re-arranges as the fault propagates, scrub-able floor timeline, colour-wave propagation), not a scrubbed slider — and the triage collapse (200 lines → 3 piles → 3 large cause cards) must be the opening shot, with large type only. A judge on video may never run the APK, so the video must show the collapse and the axis with the sound off.

## What must be verified / built first (before committing)

1. 1–2 day spike: War-Room time-axis legibility + D2 cascade legibility, tested cold (can a fresh viewer narrate cause → intervention → outcome in 60s?).
2. Week-1 I9 readback spike in parallel (hours): minimal Kotlin Spatial SDK app attempting one camera/passthrough frame — go/no-go gate for I9 only.
3. Build deterministic-first, LLM-last: frozen versioned incident-bundle schema; deterministic scorer as spine (perturbed log line must move the ranking); pre-generated summaries as JSON assets; APK makes zero cloud calls by default; Gemini only as optional phrasing layer with short timeout + silent fallback. Keyless by design — never ship a key in the APK.
4. Re-rollability: agent must triage a fresh seeded incident live, re-rollable by the judge — not only the canned demo incident — or Technical collapses as theatre.
5. Load-bearing test: airplane-mode cold start, 5/5 runs — install, launch, triage completes with exactly 3 causes + pinned evidence, grab works, room re-arranges, time axis walks.
6. Gemini free-tier limits still UNVERIFIED — check at build start; no design above depends on any quota figure.

## Panel agreement

- Rules verifier: confirmed, no material change (emulator-only banner + social-post ambiguity flagged).
- Researchers: no failed pick; I7 clearest lane, I9 closest to failed on novelty, I3 weakest differentiation.
- Judges: War-Room pick on risk-adjusted grounds; D2 highest ceiling.
- Engineers: unanimous War-Room.
- UI/UX + user + video: War-Room wins on legibility/video; I3 second; I9 last as a submission.

## FINAL VERDICT (26 Nov, after refinement + cold re-tests)

**Pick CONFIRMED: War-Room.** Cold re-test (fresh tester, single 60s viewing, sound off, 1280×800): **4/4 PASS** — cause, evidence, fix ("roll back gateway config to v2.14.2, fail over to standby; 61% → 9% in 90s"), and time-axis (fault spreads 03:14→03:19 as a red wave, recedes after the 03:18 fix) all survived from memory. Per the engineers' promotion rule (D2 promotes only if D2 passes AND War-Room fails on element 4), War-Room stays whatever D2 does. Refined scores: War-Room 32/40, D2 30/40.

**D2 Gridkeeper: CONDITIONAL PASS (3/4).** Fault start, direction, and lights-returning all read; but the operator's action FAILS as watched — the reroute auto-fires in the demo, so the grab (the spatial beat the whole idea rests on) is never seen happening. Manual play proves the interaction works. D2 stays runner-up; it would need the grab shown explicitly in the real video to pass cleanly. Its "tool or game?" framing is still thin (no debrief/scoring in the prototype).

**I9 Low-Vision: CLOSED (NO-GO, 26 Nov).** RelaxMR readback path is real (returns camera images to the app), but PICO's own docs say the emulator does NOT support SpatialML — a physical PICO OS 6 device is required. Second blocker: under the emulator-only banner, I9's core couldn't be shown in the submission anyway (in-headset video is the disqualified form). Reopens only with a demo device in hand AND a rules clarification. Full write-up: I9-READBACK-SPIKE-2026-11-26.md.

**First-round cold tests (both 2/4) were prototype staging bugs, fixed and re-verified:** War-Room fix box + timeline were below the fold (20/20 self-test after fix); Gridkeeper auto-reroute fired at 30s after the cascade had already blacked out (19/19 after fix).

**Video notes for the real build (from the War-Room re-test):** cut ~20s of frozen screen (demo idles 0:15–0:25 and 0:30–0:40); fix "0 log lines" wording (reads as no logs); watch the layout jump when banners vanish ~0:45 and the timeline falling below the fold in manual mode at 800px height; evidence text ~13–14px is borderline once compressed to YouTube — the narration strip carries the story.

**Build started 26 Nov on Olly's "Start now":** emulator spike Step 0 + War-Room W1 running in spike-build/; I9 spike done (above). Gemini free-tier corrected: old 15/min, 1,500/day figure is dead (retired models); current Flash is free of charge but Google publishes no per-model limits — planning figure ~5/min, 20/day (third-party AI Studio readings, Oct 2026). Deterministic-first, zero live calls in the shipped app, is now hard-confirmed.
