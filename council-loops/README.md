# Council Loops — War-Room

North Star: maximise the chance of winning cash. Stopping condition (Olly): council scoring 9/10 or higher on EVERY official criterion (Innovation & Creativity, Spatial Experience Design, Technical Implementation, Polish & Presentation — 25% each). Stop a loop early only if the council judges, with evidence, that 9/10 is not achievable in a given area and says why.

## Baseline (Loop 1 snapshot, 29 Nov 2026)

- Competition: Pico Space Program, $50,000 cash, 32 prizes, Android top $10,000. Deadline 1 Feb 2027 12:00 PT. Video <3 min, emulator-only, judges do not run the APK.
- Entry: War-Room (incident-room triage, 200 log lines → 3 causes). UI v3, de-texted mission-control (paper #F4EFE6, ink #1A1D21, signal red #D93A1E, amber #D98E04; icon-led, ~51 words in frame). Live screenshot: ~/workspace/pico-mac/triage-v3.png. Spec: ../ui-redesign/DESIGN-SPEC.md (v2.0).
- Code: ../spike-build/war-room/ (classic Android Views, NOT Compose). 55/55 tests pass. APK md5 a68d2ae33cf10e0a1f99bad095967bfe (v3, 11,553,053 bytes).
- Frozen: Scorer.kt, RoomState.kt, TimeAxis.kt, TriageState.kt, Model.kt, Json.kt, incident-4815.json. Do not touch; do not modify tests unless a feature genuinely requires it (say why).
- Prior council scores (de-text judges): Innovation 7, Spatial 7–8, Technical 7, Polish 8.
- Known gaps: headline CONFIRMED VISIBLE on the emulator (parent, 29 Nov): "200 lines → 3 causes" in large bold text with "3 causes" in red, at bounds [40,160][2160,267], below the 128px ActionBar — the ActionBar padding fix (root top padding dp(20f) → dp(80f)) works. HEADLINE GATE LIFTED — MainActivity.kt may now be edited, but NEVER reduce the root top padding below dp(80f) or the headline slides back under the ActionBar. All Wave 2 UI work must keep content below y=128. NO spatial room placement (tracking/sense linked but unused); grab does not work via adb tap; collapse-as-a-Process + fix-verified ending + config-change survival LANDED in Wave 2a (15:34, APK md5 e1aefac1); pull-the-pin + New incident button LANDED in Wave 2b (16:00, APK md5 e16e64b1, 79/79 tests). Loop 2 re-scoring DONE 29 Nov 16:06 — three fresh judges, consensus: Innovation 7–8, Spatial 4 (unanimous), Technical 8 (unanimous), Polish 7 (unanimous), total 26–27/40 (Loop 1: 23–25). Stopping condition (9/10 everywhere) NOT met on any criterion. Spatial is the binding constraint and 9/10 is not achievable without Wave 3 (spatial judge, explicit). NO demo video cut yet. Wave 2b caveats: only the displayed line per card is pullable by tap (L058 can't be pulled via UI); after the full gateway pull the headline reads "2 causes" while 3 cards still rank (C1 at 4.3%) — headline counts triage standing; generated-bundle kept-lines vary by template (61 on seed 2, not 4815's 64). L055 star-witness flaw still exists on 4815 (technical judge, verified in code) — fixed only for generated incidents. Parent's live emulator verification of Waves 2a/2b is still pending.
- Refined design: ../WAR-ROOM-REFINED-DESIGN.md (visible collapse, propagation wavefront, evidence at coordinates, room re-arranges, fix verified, re-rollability).

## Loop 1 panels (all spawned 29 Nov 2026, running in parallel)

| Panel | File |
|---|---|
| Judge — innovation lens | loop-1/judge-innovation.md |
| Judge — technical lens | loop-1/judge-technical.md |
| Judge — spatial/presentation lens | loop-1/judge-spatial.md |
| UI/UX specialist | loop-1/uiux-specialist.md |
| Research — rules + announcements | loop-1/research-rules.md |
| Research — previous winners/finalists | loop-1/research-winners.md |
| Research — current entries | loop-1/research-current.md |
| Proxy — experienced SRE | loop-1/proxy-sre.md |
| Proxy — first-time judge | loop-1/proxy-judge.md |
| Videographer | loop-1/videographer.md |
| Eng — architecture | loop-1/eng-architecture.md |
| Eng — code quality / claims | loop-1/eng-claims.md |
| Eng — reliability / tests / failure modes | loop-1/eng-reliability.md |

## Loop 1 scorecard (to fill from the three judges)

| Criterion | Judge A (innovation) | Judge B (technical) | Judge C (spatial) | Range |
|---|---|---|---|---|
| Innovation & Creativity | 6 | 6 | 6 | 6 |
| Spatial Experience Design | 5 | 5 | 4 | 4–5 |
| Technical Implementation | 7 | 6 | 7 | 6–7 |
| Polish & Presentation | 7 | 7 | 6 | 6–7 |

Judge A (innovation) total 25/40. Verdict: still "Grafana, but floating" — no differentiating mechanic exists in the snapshot. Top feature: "Pull the pin" (tap an evidence line to exclude it; scorer re-runs live, cards re-rank) — Innovation → 8 (9 with re-roll in-video).
Judge B (technical) total 24/40. Verdict: Technical 9 is a design score, not an artifact score; scorer has only ranked one hand-built incident, RULES hard-coded per cause-id, "seed 4815" is a label not a seed, L055 matches no C1 pattern (matches C3's). Top feature: generalised scorer + seeded generator + "New incident" re-roll — Technical 6→9, Innovation 6→7.
Judge C (spatial) total 23/40. Verdict: space is decoration — MainActivity.kt has zero PICO Spatial SDK imports; "re-arrange" is a list reorder; time axis is a flat SeekBar. Top feature: propagation wavefront (Spatial 4→8–9).

## Loop 1 feature ranking (to fill after synthesis)

| Rank | Feature | Moves | Effort | Source panel |
|---|---|---|---|---|
| 1 | Generalised scorer + seeded generator + re-roll | Technical 6→9, Innovation 6→7 | ~1–2 days | Judge B, eng-architecture | Wave 1 DONE 29 Nov 15:04 — 64/64 tests (JUnitCore), APK md5 75bd159e, copy-APK; official Gradle test task env-blocked, re-run in a quiet window |
| 2 | "Pull the pin" — exclude an evidence line, scorer re-runs live | Innovation 6→8 (9 with re-roll) | ~1–2 days | Judge A | Wave 2b DONE 29 Nov 16:00 — 79/79 tests (JUnitCore), APK md5 e16e64b1, 11,502,111 bytes; L055 pull reproduces C3 0.93/1.0%, full gateway pull flips to C2 #1 at 91.3% |
| 3 | Collapse-as-a-Process (~7s launch sequence) | Innovation 5→7, Polish + | Small | Videographer, proxy-judge | Wave 2a DONE 29 Nov 15:34 — ~6s sequence, 70/70 tests (JUnitCore), APK md5 e1aefac1, 11,403,814 bytes |
| 4 | "Apply the fix → Verify it" (fix-verified ending) | Polish most, Innovation + Technical | ~1–2 days | UI/UX, proxy-SRE | Wave 2a DONE 29 Nov 15:34 — APPLY FIX → 4s scrub 03:17→03:21:30 → "FIX VERIFIED — CHECKOUT RECOVERING 03:21" |
| 5 | Minimal real spatial room + propagation wavefront | Spatial 4–5→8–9, Polish 6→8 | ~1–2 days + half-day spike | Judge C, eng-claims | Wave 3 (spike first) |
| 6 | Demo state survives config change | Technical (reliability) | S–M | Eng-reliability | Wave 2a DONE 29 Nov 15:34 — RoomSnapshot (rejected ids, grabbed cause, scrub time) in onSaveInstanceState |

Full synthesis: loop-1/SYNTHESIS.md. Research: loop-1/research-rules.md, research-winners.md (PASS — no failed pick; DeepCube time-travel replay "not available yet" is the gap to own), research-current.md (gallery still unpublished, 497 participants, no visible conflict).
