# Loop 3 — Wave 3 spatial room + re-score (29 Nov 2026)

**Bar (Loop 2):** Innovation 7–8, Spatial 4 (unanimous, flat — binding constraint), Technical 8, Polish 7, total 26–27/40. Stopping condition 9/10 everywhere, not met anywhere.
**Olly's directive (29 Nov 16:11):** "Definitely keen to significantly improve spacial, it looks very boring at the moment."

## Spike results (parent-verified live)
- **Views-panel route FAIL** — no Views-as-panels API, no curved-panel API in PICO 6.2.8. See `WAVE-3-SPIKE.md`.
- **Stage spike (route a) — wavefront mechanism WORKS.** Red slab toggles visible (near, z=-1.2m) / hidden behind the control panel (far, z=-3.4m) across 6 screenshots, consistent with the ~1.6s flip. See `STAGE-SPIKE.md`; spike source in `stage-spike/`; APK md5 `136863390db6d92931269da0964d9481`.
- **Label NOT confirmed** — "C1 pay-gw · 82.9%" not visible in any spike screenshot; almost certainly occluded by the control panel. Rewrite layout constraint: labels must be placed where they are visible, never behind the control panel.

## Work in progress
- **Full Compose rewrite (route a): BUILD 6 LANDED 29 Nov ~16:54** — APK `war-room-rewrite-debug.apk`, md5 `9093c36949138f85f596093c0679e66b`, 13,140,964 bytes. Tests **97/97, 0 failures** — canonical `./gradlew testDebugUnitTest` PASSED on the Mac in 8s (first time the canonical task has completed). Room words 32 initial / 33 before-fault / 46 verified (≤51, asserted in tests); window hand-count ~105 (evidence lines 40 of those — required pull targets; sentences all cut). Arc geometry, immersion default 0, icon-led room mirrors, `MainActivity.kt` deleted, frozen files untouched. Evidence: `REWRITE-NOTE.md`. **Awaiting parent's live emulator verification** (top risk: real room visible at immersion 0, not a black void).
- **Direction (Olly, 29 Nov): 4/5/6 + icon-led (evolution of Concept 1).** Shallow curved arc — C1 centre nearest, C2/C3 further along it at greater depth, six services as a matching curved row, readable in one eye-sweep. Minimum immersion — verdict panel in the user's real room, world-anchored, NOT a blacked-out void (low Stage immersion; parent's screenshots must show the real room, not black). Green ending: FIX VERIFIED centre, C1 dimmed to the side, six services green. ICON-LED throughout: verdict from big number + icons + for/against bar; evidence as ✓/✕ tallies + stacked bar; services as lamp rows; fault path as a chain of service icons; 64/119/9/8 as a stacked icon bar; only essential words (cause name, big %, clock, one or two short labels); words/frame at or below the flat UI's ~51. Third concept sprint (6 further images, icon-led 4/5/6) pending — parent to share when it lands; do not wait for it.
- **Loop 3 re-score:** fresh judges, after the rewrite is verified live on the emulator. 60s video cut only after the spatial room lands cleanly.

## Files
- `WAVE-3-SPIKE.md` — Views-panel spike (FAIL)
- `STAGE-SPIKE.md` — Stage spike (PASS build, wavefront mechanism verified live by parent)
- `stage-spike/` — spike source + `stage-spike-debug.apk`
- `REWRITE-BRIEF.md` — the rewrite design brief
- `REWRITE-NOTE.md` — implementer's rewrite note (when written)
- `SYNTHESIS.md` — Loop 3 re-score synthesis (when written)
