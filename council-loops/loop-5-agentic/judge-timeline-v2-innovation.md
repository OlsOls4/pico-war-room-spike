# Loop 5 — Revision 2 re-score: the Fault Ribbon (binary ribbon + fault edge)

**Judge:** Innovation (fresh — not a judge in Loops 1–4, and not the v1 judges). **Date:** 29 Nov 2026.
**Scored:** `TIMELINE-REDESIGN.md` Revision 2 (29 Nov 20:52, not implemented) + `TIMELINE-IMPLEMENTATION-PLAN.md` Revision 2.
**Baseline:** Loop 5 v1 — Innovation 8, Spatial 7. Loop 4 (Build 7) — Innovation 7, Spatial 6–7.

## Verdict

| Criterion | v1 | Revision 2 | Meaning |
|---|---|---|---|
| Innovation & Creativity | 8 | **8 / 10 — holds** | The binary ribbon + conditional edge fix Olly's complaint without adding or losing a creative idea. |
| Spatial Experience Design | 7 | **7 / 10 — holds, but a different 7** | v1's 7 was "good idea, broken geometry". Rev 2's 7 is "good idea, fixed geometry, unproven render". The lift to 8 is now verification-only, not redesign. |

**One line:** Revision 2 is a genuine improvement in legibility and honesty — it deletes the two elements Olly could not read and fixes v1's factual error by dissolving it — but it adds no new interaction and no new 3D-only capability, so Innovation stays at 8, and Spatial stays at 7 until a live frame proves the geometry, per the council's standing principle (Loop 3's lesson, cited by both v1 judges).

## 1. Verification — I recomputed the ribbon myself

From `incident-4815.json` `service_states`, worst-state rule DOWN > DEGRADED > RECOVERING > OK, axis 03:12:00–03:21:30 (570 s), `stateAt` = last snapshot at or before t, pre-03:14 baseline OK:

| Segment | Doc says | Recomputed | Width |
|---|---|---|---|
| 03:12–03:14 | green, 0.61 m | green (worst OK), **0.61 m ✓** | 0.61 m |
| 03:14–03:20 | red, 1.83 m | red (worst DOWN 03:14–03:17, DEGRADED 03:17–03:20), **1.83 m ✓** | 1.83 m |
| 03:20–03:21:30 | green, 0.46 m | green (worst RECOVERING → OK), **0.46 m ✓** | 0.46 m |

Flip times confirmed: pay-gw 03:14:00 down, checkout 03:14:00 degraded, inventory 03:16:00 degraded; db/auth/shipping never flip. Fault-edge visibility spot checks: false at 03:12:30 and 03:20:30/03:21:15, true at 03:14:30, 03:16:00, 03:18:00, 03:19:45. Red-band x-range −0.84 to +0.99, midpoint ≈ +0.07 (so the "FAULT" label sits at ≈03:17:30, **not** at the 03:14 start — see §4).

The doc's numbers are now **correct**, which matters: v1's headline claim was wrong in the middle third (omitted the 0.92 m amber band, called 03:17 the recovery start). Revision 2 does not correct that error by fixing the bands — it dissolves it by folding DEGRADED into red. The 03:17–03:20 stretch is now red, which is right: nothing was down, but the fault was unambiguously still active (checkout error rate 61% → 34% at 03:19:45, still throwing 502s).

## 2. Olly's test — does the encoding read WITHOUT explanation?

**The red band: PASS, cleanly.** A red band with "FAULT" printed on it in white bold, spanning the middle of a green rail with 03:12 / 03:21:30 ticks at the ends, needs no legend, no caption, no prior exposure. This is the strongest self-evidence in the design, and it is the element that matters most: at rest, the timeline now tells the story in words, not just colour. The two things Olly objected to are both gone — no gradient to decode, no curtain to interpret.

**The fault edge: PASS in motion, AMBIGUOUS in a still.** The appearing/vanishing is a real signal — scrub into the fault and a solid red block appears on the ribbon at the playhead; scrub out and it is gone. Watched in motion, a first-time viewer gets "the fault is here, now". But frozen in a single mid-scrub frame, the block can read as part of the playhead assembly (a chunky cursor) rather than as the fault's edge: it sits at exactly the playhead's x, next to the ink rule, the red ring handle and the clock pill — four elements stacked at one x, two of them red. The doc's justification ("it needs no label because it is the same red as the band") is the weakest link: same-red association works, but it is weaker than a word, and the "FAULT" label is up to ~0.9 m away from the block at the band's edges (it is centred at the band midpoint, ≈03:17:30), not "a few centimetres away" as the doc claims. **Overall verdict on Olly's test: passed where it counts** — the resting frame, which is what he was looking at, now reads without explanation. The edge's residual ambiguity only shows in a still mid-scrub frame, and it resolves itself in motion.

## 3. Honesty — is the binary fold fair?

**DEGRADED → red: fair, and more honest than v1's amber.** Amber said "less bad" while checkout was still failing at 61%. Red says "fault active", which is true for the whole 03:14–03:20 window. The doc is also careful to define red as fault-active, not down — the label "FAULT" does that work, so a viewer is not misled into thinking something was down for the full six minutes.

**RECOVERING → green: fair with a footnote.** By 03:20 the fault is over (pay-gw is healing, the fix is in) so "fault active" is false and green is defensible. But green reads as "healthy", and checkout was still erroring at 18% at 03:20:15 and 9% at 03:21:00, with a stale-retry 502 at 03:20:10 (L181). The ribbon slightly flatters the tail. The doc discloses the fold and parks the distinction in the node state words ("recovering") and evidence cards, so this is a declared simplification, not a misrepresentation — but it is a simplification, and it should stay declared in any narration of the video.

**What the binary ribbon loses:** one real piece of information — the easing. v1's amber band (03:17–03:20, 0.92 m, a third of the ribbon) showed the fault getting less severe before it ended; the binary ribbon cannot answer "was it getting better?" The recovery story itself is barely lost (v1's teal coda was only 0.31 m, and the verify sweep + node words + "all recovered" frontier label carry recovery better than the ribbon did). The easing story now lives only in the nodes' state words during the scrub beat. That is an acceptable trade for self-evidence, and the right call — but it is a trade, not a free win. (Unchanged caveat from v1: the green 03:12–03:14 baseline is "no snapshot yet → OK", an assumption, not measured health.)

## 4. Is the fault edge genuinely new, or the old slab with less height?

**Genuinely new as an encoding, modest as an idea.** Three real differences from the old slab, not just height: (a) **conditional existence** — appearing/vanishing *is* the information, where the slab was always present and therefore could signal nothing by being there; (b) **it moves in x (time), not z (causal fraction)** — it encodes position in time, where the slab encoded chain position; (c) **opaque solid, not translucent sheet** — a block means something is *there*, a see-through sheet meant nothing. That is a new encoding mechanism for this entry, and it is the correct answer to the curtain's failure.

But two honest limits. First, it is still a box on a rail at the playhead — the same spatial vocabulary as the old marker and slab, and it is **not a new interaction**: the scrub is unchanged, and a 2D timeline could do "highlight appears when the cursor is over a fault region" (Grafana annotations do). Second, it is **less spatially ambitious than the curtain it replaces**: the curtain at least swept through the room's depth and over the nodes; the edge lives flat on the ribbon. The design trades spatial ambition for legibility, correctly — but the trade means Revision 2's innovation ceiling is, if anything, slightly lower than v1's. That is why Innovation holds at 8 rather than moving: the ribbon-as-history and distance-as-delay (the two ideas the v1 innovation judge called genuinely new) survive intact, the edge adds a small third idea, and the deleted curtain was classified as refinement anyway — so the 8 survives the deletion. Nothing here earns a 9.

**Two small defects in the spec, both fixable in one line:**
- **The top-edge claim is overstated.** The doc says the fault edge top (y 0.90) "stays below the window's bottom edge (≈0.87–0.93 m) at every scrub position" — but 0.90 is *not* below 0.87, the low end of the v1 spatial judge's own calibration range. If the true threshold is 0.87, the top 0.03 m of the edge (and of the frontier label, anchored at the same y ≈ 0.90) is hidden at central scrub positions. The body of the block (0.76–0.87) still reads, so this is a sliver, not v1's whole-element occlusion — but the doc asserts what its own numbers don't prove. Fix: cap the edge top at 0.88 (flush with the ribbon top) or prove 0.90 with the plan's projection test; do not assert it.
- **The word budget is still over at scrub start.** Revision 2 is word-neutral vs v1 (drops the 03:14 tick, adds "FAULT"), so the count is unchanged: 51 at rest, **52 at scrub start** — one over the 51 cap ("before the fault" is 3 words vs "all recovered" 2). The fix is specified ("fault ahead") but not adopted; it is deferred to implementation. Do not raise the cap silently.

## 5. Scores — why Innovation holds at 8 and Spatial holds at 7

**Innovation 8 (holds).** The creative core is unchanged and still earns it: the rail is the incident's history, distance is propagation delay, and now the encoding is self-evident without a legend — which is creative discipline, not just simplification. The conditional edge is a new encoding trick. Against 9: no new interaction, no 3D-only capability, core still portable to 2D.

**Spatial 7 (holds — but the blocker has changed).** The v1 spatial judge's conditions for 8 were: (i) amber band corrected — **dissolved** by the binary fold, verified correct above; (ii) verticals re-dimensioned to survive projection — **done on paper** (playhead capped 0.95, curtain deleted, edge top 0.90), subject to the 0.03 m top-edge caveat in §4; (iii) tie y-stagger + never-flipped zone divider/hollow nodes — **unchanged from v1, present**; (iv) word budget ≤ 51 at *every* scrub position — **still unmet** (52 at scrub start). And the frame still does not exist: ribbon legibility at 0.06 m tall from 2.2 m is unverified, and the plan's projection test is specified but not run. Per the council's standing principle — do not score geometry without a frame (Loop 3's lesson, invoked by both v1 judges) — I do not award the 8 yet. **The difference from v1: the lift to 8 is now verification-only, not redesign.** One build, one B9 frame at rest *and* at 03:14, one `roomWordCount()` run at both scrub positions, and the 8 is there. No further redesign is needed for it.

## 6. What still blocks 9 — and is the v1 path to Innovation 9 still right?

**Yes, the v1 path is still the right path, and Revision 2 makes it slightly more natural.** Loop 4's condition stands: one more genuinely new interaction that only works in 3D, demonstrated live. Grabbing a service node and pulling it off the ribbon to open its evidence — marrying pull-the-pin (the entry's most inventive interaction) to the timeline — is still the credible route. Revision 2 helps it: the nodes are now pinned on a labelled fault band, so "pull the pin out of the fault" reads even better than it did on the five-colour ribbon. What would *not* count: dragging the fault edge by hand along the ribbon — that is the same scrub by a different input, not a new interaction. Also unchanged: the video still needs the smooth-scrub driver (the agent's discrete `scrubTo` jumps show the edge appearing/vanishing abruptly; a ~3–4 s `scrubToFraction` ramp shows it properly), and Spatial 9 still needs envelopment — content outside the frontal cone — which nothing in this design touches.

## 7. What I did NOT verify

- No live build or frame of Revision 2 exists (not implemented) — all spatial claims are design + projection, not observation; I did not build on the Mac, start the emulator, or take screenshots.
- I did not run `roomWordCount()` — the 51/52 counts are the v1 spatial judge's hand-count, carried forward as word-neutral per the doc's own accounting.
- The window-bottom threshold (0.87–0.93 m) is taken from the v1 spatial judge's B8 calibration, not re-derived.
- Generated incidents not checked: the binary fold, the "FAULT" label width threshold (≥ 0.4 m) and the conditional edge were verified only on INC-4815.
- Node disc/stem geometry, tie-stagger readability and ribbon legibility at 0.06 m tall remain unverified — they need the B9 live frame.
