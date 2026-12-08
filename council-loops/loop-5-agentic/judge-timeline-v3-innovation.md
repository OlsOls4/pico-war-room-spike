# Loop 5 — Revision 3 re-score: the Fault Ribbon (curtain / fault edge removed)

**Judge:** Innovation (fresh — not a judge in Loops 1–4, and not the v1 or v2 judges). **Date:** 29 Nov 2026.
**Scored:** Revision 3 = Revision 2 with exactly ONE change, ordered by Olly (29 Nov 20:57): the curtain is removed entirely, and NOT redesigned as a different wavefront. That also removes Revision 2's "fault edge" (a redesigned wavefront). There is no wavefront element at all beyond the playhead and the ribbon. Everything else in Revision 2 is unchanged.
**Baseline:** Revision 2 — Innovation 8, Spatial 7. Loop 5 v1 — Innovation 8, Spatial 7. Loop 4 (Build 7) — Innovation 7.

## Verdict

| Criterion | Rev 2 | Revision 3 | Meaning |
|---|---|---|---|
| Innovation & Creativity | 8 | **8 / 10 — holds, but thin** | The two load-bearing ideas survive; the small third idea is gone and the margin is spent. A weaker 8 than Rev 2, same number. |
| Spatial Experience Design | 7 | **7 / 10 — holds** | Ribbon, nodes and playhead unchanged; one occlusion risk removed with the edge, but the lift to 8 is still verification-only (no live frame). |

**One line:** removing the fault edge costs the design its only dynamic encoding and kills the sweeping moment as a designed moment — but it does not cost a point, because the 8 was earned by the ribbon-as-history and distance-as-delay, both of which survive intact, and the removal actually makes Olly's self-evidence test pass more cleanly. This is the thinnest possible 8: any further subtraction drops it.

## 1. Verification — I recomputed the ribbon myself

From `incident-4815.json` `service_states`, worst-state rule DOWN > DEGRADED > RECOVERING > OK, `stateAt` = last snapshot at or before t, pre-03:14 baseline OK, axis 03:12:00–03:21:30 (570 s). Recomputed with a script, not from the doc's numbers.

| Segment | Recomputed worst state | Colour | Width |
|---|---|---|---|
| 03:12–03:14 | OK | green | 0.61 m ✓ |
| 03:14–03:17 | DOWN (pay-gw down; checkout degraded→down) | red | 0.92 m |
| 03:17–03:20 | DEGRADED (pay-gw + checkout degraded) | red | 0.92 m |
| 03:20–03:21:30 | RECOVERING → OK | green | 0.46 m ✓ |

Merged binary ribbon: **green 03:12–03:14 (0.61 m) → red 03:14–03:20 (1.83 m) → green 03:20–03:21:30 (0.46 m)**. Matches the Rev 2 doc exactly. Red band x-range −0.84 to +0.99, midpoint ≈ +0.07 (≈03:17:30) — the "FAULT" label sits there, not at the 03:14 start.

Flip times confirmed: pay-gw 03:14:00 down, checkout 03:14:00 degraded, inventory 03:16:00 degraded; db/auth/shipping never flip. Node x: −0.84 (03:14), −0.23 (03:16) ✓.

**Fold honesty — unchanged from Rev 2, still fair with the same footnote.** DEGRADED → red is fair: 03:17–03:20 the fault was unambiguously still active (checkout error rate 61% → 34% at 03:19:45, still throwing 502s). RECOVERING → green is fair as "fault over" but flatters the tail: checkout was still erroring at 18% at 03:20:15 and 9% at 03:21:00, with a stale-retry 502 (L181) at 03:20:10. Declared simplification, parked in node state words and evidence cards — acceptable, must stay declared in any narration.

**One nuance the Rev 2 doc overstates:** inventory is degraded only 03:16–03:17, then OK from 03:17 — yet its node sits on red ground, and at scrub 03:18 its state word reads "ok" while standing on red. The "ground and node agree" claim is positional ("flipped during the fault"), not state-wise after 03:17. A viewer reading ground as *current* state could misread inventory as still faulty. Minor, and the node word corrects it — but the doc's claim is not literally true. (Unchanged caveat: green 03:12–03:14 is "no snapshot yet → OK", an assumption, not measured health.)

## 2. Q1 — Does removing the fault edge change Innovation from 8?

**No — but only just.** The reasoning, and the honest counter-argument:

- **What earned the 8.** The v1 innovation judge's own decomposition: genuinely new were (1) the rail is the incident's history and (2) distance is propagation delay. The curtain/playhead were "better renderings of things that already exist" — refinement. The Rev 2 judge called the fault edge "a small third idea" and "genuinely new as an encoding, modest as an idea". Both load-bearing ideas survive Revision 3 untouched. Losing a small third idea does not reverse a point earned by the first two.
- **Precedent inside this council.** v1 scored 8 with *no* fault edge and a curtain both judges treated as refinement, on a five-colour ribbon that was factually wrong in the middle third. Revision 3 has a correct binary ribbon with a printed "FAULT" label — a stronger encoding than v1's on the thing that matters most (self-evidence). Scoring Rev 3 below v1 would require claiming the binary ribbon is worth less than the edge, which is backwards.
- **The counter-argument, stated fairly:** the v1 spatial judge wrote that the 8 "rests on the pair (ribbon + curtain passing over nodes + time-as-distance), not on the colour alone; colour alone would be a 7". Applied literally, removing all wavefront embodiment drops it to 7. I do not apply it literally, because the v1 *innovation* judge — the judge whose score this is — attributed the +1 from Loop 4's 7 to the ribbon and the flip-time pinning, not to the curtain. But this is now a judgement call on a thin margin, not a comfortable hold.
- **Why not 7 on the merits:** a 7 would say Revision 3 is no more innovative than Build 7. Build 7 had none of these ideas — no history ribbon, no distance-as-delay, no labelled fault. That is false. The design is still a genuine reframe of the scrub rail, not a tweak.
- **Why not 9, and what the loss does cost:** the 8 is now thinner than Rev 2's. The design has *no dynamic encoding at all* — the ribbon is static history, the nodes are static pins, and the only thing that moves is a pre-existing cursor. The ceiling is lower: Rev 2's ceiling was "slightly lower than v1's"; Rev 3's is lower still. Any further subtraction — lose the flip-time pinning, or the label — drops it to 7. The margin is spent.

## 3. Q2 — Do the playhead + ribbon ALONE carry the wavefront?

**In motion, weakly. In a still, no. On video with the agent's discrete jumps, no.**

- What survives: the playhead (thin ink rule + red ring + clock pill) travels along the ribbon, crosses the red/green boundaries at 03:14 (x −0.84) and 03:20 (x +0.99), and the node state words flip as it passes each node, with the frontier label changing with it. A viewer watching a smooth sweep sees a cursor enter the fault, nodes go down in sequence, and the cursor leave as they recover. That is a real temporal reading — the playhead *is* the front, in the minimal sense.
- What dies: the sweeping *moment as a designed moment*. There is no front with width or presence passing *over* the nodes — only a 0.02 m line crossing a boundary. In a single still frame there is no wave at all, just a cursor position on a coloured bar — exactly what a flat Grafana timeline does. The curtain had volume; the edge had presence and conditional existence; the rule has neither.
- A correction to the brief's phrasing: it is not true that "the ribbon behind the playhead is red where the fault has passed, ahead is green where it has not". Ahead of the playhead *inside* the band is still red (e.g. playhead at 03:16, 03:16–03:20 ahead is red). The true reading is: the playhead divides past from future, and the red band's *extent* shows where the fault was. The sweep reads through the cursor's position relative to the band edges plus the flipping node words — not through the ribbon changing behind vs ahead of the cursor, because the ribbon never changes.
- **The smooth-scrub driver is now essential, not nice-to-have.** The agent's scrubs are discrete `scrubTo` jumps (03:21:30 → 03:15:40 → 03:14:07, backwards teleports). With the edge, a jump at least showed the block appearing/vanishing abruptly. Without it, a jump shows only a teleporting cursor and changing words — no sweep of any kind. Unless the ~3–4 s `scrubToFraction` ramp driver is built, the video's scrub beat does not exist in any form.

## 4. Q3 — Does the encoding still read without explanation (Olly's test)?

**PASS — and more cleanly than Revision 2.** The test as Olly set it was about the red band and the wavefront element. With the wavefront element gone, the test reduces to the red band, and the red band passes outright: a green rail with one red band labelled "FAULT" in white bold, 03:12 / 03:21:30 ticks at the ends, flipped nodes pinned on the red, hollow never-flipped nodes on the green at the right end. A viewer who has never seen the app understands it on first sight, with no caption and no legend. Nothing is left to misread — and Revision 3 *removes* the one element the Rev 2 judge flagged as ambiguous in a still (the edge reading as a chunky cursor stacked with the ring and clock pill at one x). Deleting the ambiguous element is a genuine improvement in self-evidence, and it is the one respect in which Revision 3 is better than Revision 2, not worse.

Residuals, both small: green's meaning ("clear / no fault") is inferred from the red band + label rather than stated — that inference is safe. And the inventory ground nuance (§1): red ground means "flipped during the fault", not "currently faulty" — a viewer could misread it at 03:18, corrected by the node's own "ok" word.

## 5. Q4 — What now blocks 9? Is the v1 path still the right path?

**Yes, the v1 path is still the right path — and Revision 3 makes it more necessary, not less.** Loop 4's condition stands: one more genuinely new interaction that only works in 3D, demonstrated live. Grabbing a service node and pulling it off the ribbon to open its evidence — marrying pull-the-pin (the entry's most inventive interaction) to the timeline — is still the credible route. Revision 3 helps it slightly: the nodes are now pinned on a labelled fault band, so "pull the pin out of the fault" reads even better than on the five-colour ribbon.

What would *not* count: dragging the playhead by hand along the ribbon — that is the same scrub by a different input, not a new interaction. What else blocks 9:

1. **No new interaction at all in this design.** The scrub is pre-existing; the ribbon is a static representation. Nothing here is a new capability.
2. **The core is portable to 2D.** A flat timeline can do a binary band, markers at event times and a cursor. The remaining 3D staging — nodes as pins, a vertical rule — is shallow: one z-plane, frontal cone, no depth play left now the curtain/edge are gone.
3. **No live demonstration.** Design only; no B9 frame, no `roomWordCount()` run, no smooth-scrub driver. A 9 cannot be awarded to an unbuilt interaction in any case.
4. **Spatial 9 still needs envelopment** (content outside the frontal cone), which nothing in this design touches.

**Spatial 7 — what still blocks 8:** unchanged from Rev 2. One build, one B9 frame at rest *and* at 03:14, one `roomWordCount()` run at both scrub positions. The word budget is still **51 at rest, 52 at scrub start** — one over the cap ("before the fault" is 3 words vs "all recovered" 2); the fix ("fault ahead") is specified but not adopted. Do not raise the cap silently. One caveat from Rev 2 *is* retired with the edge: the overstated top-edge claim (edge top y 0.90 vs window-bottom threshold 0.87–0.93 m). But the same caveat survives for the frontier label, still anchored at y ≈ 0.90 — the plan's projection test must prove it or cap it.

## 6. What I did NOT verify

- No live build or frame of Revision 3 exists (not implemented) — all spatial claims are design + projection, not observation; I did not build on the Mac, start the emulator, or take screenshots.
- I did not run `roomWordCount()` — the 51/52 counts are the v1 spatial judge's hand-count, carried forward as word-neutral per the doc's own accounting.
- The window-bottom threshold (0.87–0.93 m) is taken from the v1 spatial judge's B8 calibration, not re-derived.
- Generated incidents not checked: the binary fold and the "FAULT" label width threshold (≥ 0.4 m) were verified only on INC-4815.
- Node disc/stem geometry, tie-stagger readability and ribbon legibility at 0.06 m tall remain unverified — they need the B9 live frame.
