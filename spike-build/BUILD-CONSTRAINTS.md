# Build Constraints — FINAL PICK (26 Nov 2026, ~09:15 UTC)

Source: COUNCIL-DOWNSELECT-2026-11-26.md, FINAL VERDICT section.
Olly said "Start now" 26 Nov. This file is the binding constraint record for
W2–W4 (and the W1 handover notes). Step 0 / W1 scope unchanged.

## Pick: FINAL — War-Room (confirmed)

- Cold re-test (fresh tester, single 60s viewing, sound off, 1280×800):
  **4/4 PASS** — cause, evidence, fix ("roll back gateway config to v2.14.2,
  fail over to standby; 61% → 9% in 90s"), time-axis (fault spreads
  03:14→03:19 as a red wave, recedes after the 03:18 fix) all survived
  from memory.
- Per the promotion rule (D2 promotes only if D2 passes AND War-Room fails
  on element 4), **War-Room stays whatever D2 does**. No further pivot
  decision is pending. Refined scores: War-Room 32/40, D2 30/40.
- D2 Gridkeeper stays runner-up: conditional pass 3/4 — the reroute
  auto-fires in the demo, so the grab (the spatial beat the idea rests on)
  is never seen happening. Manual play proves the interaction works.
- **I9 Low-Vision: CLOSED (NO-GO).** RelaxMR readback is real, but PICO's
  own docs say the emulator does NOT support SpatialML — a physical PICO
  OS 6 device is required; plus under the emulator-only banner I9's core
  couldn't be shown in the submission anyway. Reopens only with a demo
  device in hand AND a rules clarification. Full write-up:
  I9-READBACK-SPIKE-2026-11-26.md. **No week-1 I9 spike work** — do not
  spend the ≤4h; that parallel track is cancelled.

## Re-test findings → W2–W4 constraints (binding)

1. **Cut ~20s of frozen screen.** The demo idles 0:15–0:25 and 0:30–0:40.
   Every beat must keep something moving (collapse streaming, card entry,
   wavefront motion). No static frames with only the caption changing.
2. **Fix the "0 log lines" wording.** It reads as "no logs". Counters must
   always read as remaining/discarded accounting (e.g. "200 lines → 3
   causes", discards labelled unrelated / duplicate / stale) — never a
   bare "0 log lines" state. Applies to W1 bundle accounting too.
3. **No layout jump ~0:45.** Banners vanishing mid-demo shift the layout.
   Keep the frame stable for the whole 60s; nothing may appear/disappear
   in a way that moves the timeline or cards.
4. **Timeline must stay in view at 800px height in MANUAL mode too.**
   The auto-demo fix (fit + scroll) does not cover manual play — the whole
   stage (fix box + timeline) fits 800px in both modes, no scrolling needed.
5. **Evidence text ≥ legible at YouTube compression.** 13–14px is
   borderline once compressed. Keep evidence type large; the narration
   strip carries the story — it must always be visible and accurate.
6. **The grab must be VISIBLE happening (D2's lesson).** D2 failed its
   re-test element because the reroute auto-fired invisibly. War-Room's
   grab (W3) must be an explicit visible action — card scales/moves,
   others recede, fix panel appears — never auto-fired or a border-colour
   change only. A judge watching once must see the operator do it.

## Standing constraints (unchanged)

- Deterministic-first / LLM-last; zero cloud calls by default; keyless.
- Gemini free-tier: old 15/min, 1,500/day figure is DEAD (retired models);
  current Flash free of charge but Google publishes no per-model limits —
  planning figure ~5/min, 20/day (third-party AI Studio readings, Oct 2026).
  No design may depend on any quota figure.
- Emulator-only build/record (main-page banner vs rules wording).
- Airplane-mode cold start 5/5 (spike plan §5) remains the acceptance gate.
