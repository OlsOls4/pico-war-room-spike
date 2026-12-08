# Loop 8 — Spatial Experience Design Judge Report

**Judge:** Spatial (first-time judge; no involvement in Loops 1–7 or any timeline panel)
**Build judged:** Build 16 (clean build), APK md5 `f5b2b753edb4d88d90199eeea1748003`, 13,256,821 bytes, 146/146 tests (claimed)
**APK check:** md5 of the copy at `council-loops/loop-7/war-room-build16-clean-debug.apk` reproduces `f5b2b753edb4d88d90199eeea1748003` exactly. (Not run; no test run executed — Spatial does not score that.)
**Frames judged (read directly, 2160×2158 each):** `b16-mid.png` (03:14:15) and `b16-done.png` (03:21:30), compared against `b15-mid.png` / `b15-done.png`
**Method:** every render claim below is grounded in the frames themselves (visual inspection of 2–3× crops + pixel sampling with PIL/numpy). The parent's brief and the implementation note were treated as untrusted and checked, not believed. No code claim is made except where a grep I ran is cited.

## Verdict

| Criterion | Loop 7 | **Loop 8 (this report)** |
|---|---|---|
| Innovation (carried) | 8.5 | **8.5** |
| **Spatial (binding)** | **7** | **7.5 — UP HALF A POINT** |
| Technical (carried) | 8 | **8** |
| Polish (carried) | 7 | **7** |
| **Total /40 (by composition)** | **30.5** | **31** |

**One-line verdict:** Build 16 fixes four of the five things that held Spatial at 7 — the garbled strip is gone (not just cleaner), the red square is gone, the rest tick is legible again, and the C1 card is whole — and it halves the playhead's docking gap. What it does not do is remove the grey disc, which is still the highest-contrast element on the ribbon and still the pacing defect. **8/10 is NOT met. 9/10 is NOT met and remains not achievable on this architecture. Ceiling stays 8.**

## 1. The garbled strip — FIXED (gone, not cleaned)

- **White px in the strip region (x1053–1136, y1703–1719, all channels >200): B16-mid = 0, B16-done = 0.** Baseline replicated: B15-done = 932, B14-done = 1151 (see "Corrections" — the parent's "1151 in B14/B15" conflates the two), B15-mid = 0 (the strip only ever appeared in the verified/done state).
- The strip-region pixel at (1094, 1711) in `b16-done.png` is (65, 64, 61) — dark sofa. There is nothing there now. The rest strip below carries a clean white bar (x1400–2064, y1734–1771) with "03:21:30" legible.
- The CollapseMirror pill ("✓64 · 115 · 9 · 8") is still present and fully legible at mid-run (~(1080, 1960)) and hidden once verified — the hide-on-verify behaviour is visible in the frames, and it is the right spatial outcome even though the garbling mechanism remains unexplained (that is a Technical matter; spatially the frame is clean).
- Loop 6's strip condition for 8 is now **met in the strong sense**: the defect is eliminated, not mitigated.

## 2. The red square — GONE, and nothing replaced it

- **Red px below the ribbon (x900–1300, y1650–1850, R>150, G<110, B<110): B16-mid = 0, B16-done = 0.** B15 both frames = 2304 (bbox x1106–1153, y1663–1710). The 3× disc crop shows clean grey sofa below the ribbon in both frames.
- The small white chip below the ribbon centre that the square occluded in B15 is no longer occluded (its text is still small at full-frame size, as in B14 — no worse).
- Removing the cover after two failed placements was the right call spatially: the frame is back to one artefact (the disc) instead of two stacked vertically.

## 3. The grey disc — UNCHANGED, and this is the score's pacing item

- **Grey (138–152) in bbox x1077–1128, y1587–1641: B16-mid = 1508, B16-done = 1508** (strict tolerance, matching Loop 7's 1508 exactly); 1511 with a looser blue-channel tolerance (see "Corrections"). B15 both frames = 1508–1509. Centroid (1103.9, 1614.3), identical in both frames. The disc is pixel-frozen, as expected for a static backdrop element.
- The 3× crop (x950–1250, y1500–1800) shows it unmistakably: a grey circle with a lighter centre dot on the red face, immediately left of FAULT. It is still the first thing the eye lands on after the headline, still the only circle in the lower frame, still the maximum-contrast element on the ribbon.
- Loop 6's disc condition for 8 ("removed or parented") is **not met**.

### Does "accepted as a proven emulator artefact" change the Spatial score? — No, directly answered

Spatial scores the rendered frame as a viewer experiences it. Provenance is a Technical fact: it changes the *fix strategy* and it excuses the team, but it cannot change what is on screen. A competition judge watching the video does not know the grey circle is the sofa's tufting button, and would have no reason to care if told — it still reads as a target/node sitting on the timeline face, still degrades FAULT ("grey target + FAULT" as one visual unit). The artefact finding does two things for Spatial: it correctly removes the red-square companion from B16's debit column (that fix is real and credited in §2), and it redirects the path to 8 — patching failed at two depths and the projection model cannot place a cover, so the disc can only leave this architecture by moving/re-seating the ribbon or reframing so it does not cross the button. But until the disc is actually gone from the frame, it caps the score exactly as a rendering bug would. Accepting its cause is not the same as accepting its presence.

## 4. Rest handle vs right tick — FIXED (the Loop 7 regression is reversed)

- **Rest handle: x2049–2095, y1603–1647** (dark-red (162,47,32) bbox, n≈2059–2098), right edge 65 px inside the 2160 frame edge. Held from B15.
- **Right tick "03:21:30" is fully legible** on the green ribbon in the 3× right-end crop, sitting left of the handle with clear space between the last glyph and the handle's left edge. In B15-done only "03:" was visible. (A glyph-threshold measurement was polluted by the green band itself summing under the threshold, so this rests on the unambiguous visual read of the 3× crop plus the measured handle bbox — the handle cannot be occluding text that sits entirely left of x2049.)
- **Rest handle/rule split improved: ~4–5 px** (handle centre 2072; rule's darkest core x2066–2071, centre ~2068), down from Loop 7's ~11 px, and inside the harness's ≤5 px tolerance — just. (See "Corrections": the parent's "~2 px" is optimistic.)
- The rest strip time "03:21:30" in the white bar below is also clean and legible.

## 5. Handle/rule agreement at mid-scrub — HELD

- Mid handle (dark-red (162,47,32)): x570–615, y1602–1648, centre ~592.5. Rule's darkest core (y1700–1800): x587–605, centre ~596. **Split ~3–4 px**, consistent with Loop 7's ~0–5 px. The handle and rule remain one "now" marker at mid-scrub.
- The disc remains a second, frozen marker — so the playhead is still two competing markers, not one. But the red square no longer adds a third.

## 6. Playhead docking — MATERIALLY IMPROVED, still not one assembly

Measured at mid-scrub (`b16-mid.png`):

| Element | B15 (Loop 7) | **B16 (measured)** |
|---|---|---|
| Clock pill centre | x≈788, ~183 px right of rule | **x≈676 (pill x648–704, y1732–1758, centre ~(676, 1745)); ~80 px centre-to-centre from rule centre (~596); near edge ~43 px from rule's right edge** |
| Cursor label | "CONFIRMING ORDER" x679–779, centre ~729, ~127 px centre-to-centre from handle | **"CONFIRMING" x644–707, y1670–1677, centre ~(675, 1673); ~75–82 px centre-to-centre from handle centre (~593–600); edge gap ~29 px (handle right edge ~615 → label left 644)** |

- The pill moved ~110 px closer to the rule and the label ~50 px closer to the handle; the label is also shorter (10 chars vs 16). Both now sit in the same x-band (~644–707), stacked vertically below the ribbon — the playhead's parts are converging on a common column instead of being scattered across 130–180 px.
- **But it is still not one travelling assembly.** The pill and label ride ~80 px right of the handle/rule, at different heights (label y1670 on the sofa, pill y1745 on the floor edge), with bare sofa/floor between them and the rule and no visual tether — no shared baseline, no connector, no bracket. At full-frame size they still read as a caption and a clock that happen to move together, not as riders on the rule. The Loop 6 assembly condition is half-met at best: the parts are closer, they are not parented.

## 7. C1 card budget — RESTORED in both frames

- **Mid:** GRAB (red) + REJECT (outlined) side by side in one row, both fully visible, with "✓9 · ✕0" and the L055 line legible above them. In B15-mid GRAB was a sliver and REJECT invisible.
- **Done:** "GRABBED — FIX SELECTED", "#1 Payment gateway timeout", "87.5%", "✓48 · ✕2", L055 line, "+47 · 48" — all fully visible. In B15-done the evidence line was sliced at the card's bottom edge.
- This was a Loop 7 regression; it is fully reversed.

## 8. What is still broken (spatial only)

- **Grey disc** (§3) — unchanged, pacing item.
- **Playhead not one assembly** (§6) — closer, not docked.
- **C2/C3 evidence lines still clipped in mid.** The floor cards' bottom evidence lines ("pool drill error…" / "deploy failed at clear…") are sliced mid-glyph at the cards' bottom edges (cards end ~y1920). Unchanged from B15. (See "Corrections": this is card-bottom clipping, not frame-bottom clipping.)
- **Ribbon still a flat bar.** Band y1576–1642 (67 px) constant at x200, x1100, x1500 — no vanishing point, no floor contact, floating across the sofa. Its only depth cues are the bevelled left end and the black rule's descent.
- **Zone divider still an unlabelled black slash** at the red→green boundary (x≈1760–1782). Semantically empty, unchanged.
- **No envelopment; backdrop still stock.** Everything sits on the frontal plane; side walls, curtains, lamp, plant and shelves are empty backdrop. Nothing incident-specific anywhere in the room. Unchanged.
- **AgentLiveStrip: legible, but flat panel text, not spatial.** Loop 7 §5 stands verbatim — it adds zero depth and reinforces the room's central problem (a flat dashboard pasted in front of a stock living-room photograph). Spatial gain nil.
- **Floor cards are screen-parallel billboards**, not floor-plane objects — wide, mostly empty white space, text not foreshortened. Unchanged.
- **Smooth scrub NOT verifiable from stills** — unchanged; the frames prove the handle moved (x≈593 → x≈2072) and the steps advance, nothing about glide or easing. Needs video.

## 9. Held from Loop 7

- **FAULT** white-on-red on the ribbon face, both frames, reads clearly (degraded only by the disc sitting immediately left of it).
- **Left tick "03:12"** in-frame and legible in both frames; **right tick "03:21:30"** legible at mid-scrub and now at rest too (§4).
- **All six node chips visible** in both frames — pay-gw, checkout, inventory, auth, db, shipping — with the tie stagger reading (pay-gw above, checkout below-left, thin black leader line). Hollow never-flipped nodes visible.
- **AgentLiveStrip steps 2–3 mid / 7–8 done** above the fold (parent's live report; consistent with the frames — the strip content is legible panel text, see §8).

## 10. Spatial 8/10 and 9/10 — NOT met; ceiling revisited

Loop 6's three legibility conditions for 8, re-scored on Build 16:

| Condition for 8 | Loop 7 | **Loop 8** |
|---|---|---|
| Handle on the ribbon, in-frame at rest | met | **met (held, + tick no longer occluded)** |
| Disc removed or parented | not met | **not met (unchanged, §3)** |
| Rest pill/strip un-garbled | not met (time clean, strip body double-printed) | **met — strip eliminated (0 white px), rest pill clean** |

- **8 NOT reached.** Two of three conditions are now met (up from one), both Loop 7 regressions are fixed, and the C1 card is whole — but the disc condition fails, and the disc is the single most prominent legibility defect in the frame. Loop 7's own bar for 8 was explicit: "reachable only once the disc is actually gone, the strip is clean, and the right tick survives the handle's arrival." The strip is clean and the tick survives; the disc is not gone. A full point to 8 would assert a legibility the frames do not show.
- **Why 7.5 and not a hold at 7:** holding at 7 would say "net zero vs Loop 7." That is false. Loop 7's score was set by one met condition plus two *new* defects; Build 16 removes both new defects, meets a second condition outright, restores the card, and halves the docking gap. The frame is materially cleaner and more legible than B15's in four independently measured respects. The half point prices exactly that: more than half the gap to 8 closed, with the pacing defect still standing in the way.
- **9 NOT met, and I confirm with fresh evidence that it is not achievable on this architecture.** Nothing in Build 16 moves toward envelopment, an incident-specific backdrop, true floor-plane perspective, or a parented playhead. The docking improvement (§6) is a step toward the assembly but stops at ~80 px detachment; the ribbon is measurably flat (67 px constant); the backdrop is the same stock living room. 9 needs a room rebuild, not a patch.
- **Ceiling on this architecture stays 8.** Build 16 refines *how* 8 is reached rather than moving it: the cover route is exhausted (two depths failed, the model cannot place it), so the disc must leave by re-seating/reframing the ribbon — a bigger change than a patch, still short of a room rebuild. 8 is reachable on this architecture; 9 is not.

## What would move Spatial (highest leverage, spatial only)

1. **Get the disc off the ribbon face — by moving the ribbon, not by patching.** Re-seat or reframe the timeline so it does not cross the sofa button (shift the ribbon's vertical band, or shift the camera/framing). Do not attempt a third cover placement. Verify by pixel-sampling the disc bbox from a live frame at two scrub positions: grey count must drop to ~0 *because the ribbon moved*, not because something covers it.
2. **Parent the playhead into one travelling assembly:** handle + rule + cursor label + clock pill sharing one x with fixed, touching offsets — a visible tether (bracket/connector) or direct adjacency, so the label and pill read as riders on the rule instead of captions ~80 px away on the sofa/floor.
3. **Give the C2/C3 cards room for their evidence lines** (shorten card content or extend the cards) so no text is sliced mid-glyph at a card bottom.
4. **For 9 (architectural, not a Loop 9 patch):** envelopment + incident-specific backdrop + floor-plane perspective on the floor cards. Weigh against the prize before attempting; it is a room rebuild.

## Corrections to the parent's brief (measured, not assumed)

1. **Strip baseline attribution.** "White px … 0 in BOTH frames (was 1151 in B14/B15)": 1151 was **B14-done**; B15-done was **932** (replicated exactly), and B15-mid was already **0**. The fix's delta is 932 → 0 in the done frame. Minor; the conclusion (strip fixed) stands.
2. **"C2/C3 mirror evidence lines are cut at the frame bottom in the mid frame" — imprecise in two ways.** They are the C2/C3 floor cards' *own* evidence lines (the CollapseMirror pill "✓64 · 115 · 9 · 8" at mid is fully visible), and they are clipped at the **cards' bottom edges** (cards end ~y1920), ~238 px above the frame bottom (y2158) — not frame-bottom clipping.
3. **Rest handle/rule split "~2 px" — measured ~4–5 px** (handle centre 2072, rule core centre ~2068); mid split ~3–4 px. Improved from Loop 7's ~11 px and inside the ≤5 px tolerance, but "~2 px" is optimistic.
4. **Disc count "1511/2754".** Threshold-dependent: 1508 with the strict tolerance Loop 7 used (matches Loop 7 exactly), 1511 with a looser blue-channel tolerance. The material fact — unchanged from B15 — is confirmed either way; this is measurement noise, not a brief error of substance.
5. **Pill "~60 px from the rule".** Measured centre-to-centre ~80 px, near-edge ~43 px; "~60 px" sits between the two measures and is roughly right as an order of magnitude. Precise numbers are now in §6.
6. **Label "~80 px centre-to-centre" — confirmed** (measured ~75–82 px). **"Handle/rule split ~2 px at rest (was ~11 px)"** — the "was ~11 px" is right; the "~2 px" is corrected in (3) above.

## Carried scores (for the coordinator's total)

- **Innovation 8.5 (carried):** the ribbon concept is unchanged by Build 16; no new idea is in the frames. No evidence to move it.
- **Technical 8 (carried, with flags for the technical judge):** the strip source was *identified* by isolation (collapse variant → 0) and the mirror is hidden on verify — that is a genuine Technical advance, but the garbling mechanism is still unexplained and the fix is a hide, not an explanation; the cover failed at a second depth and was removed, which is honest but leaves the placement model unproven. I do not move the score; I flag the evidence. Code corroboration (from the parallel Loop 8 Polish judge's grep, consistent with the implementation note): zero `DISC_COVER` / `discCover` / `debugHide` / `warroom_hide` references in `spike-build/war-room/app/src/` — the removal claim is consistent with the VM source. I did not verify the Mac APK was built from that source.
- **Polish 7 (carried):** the strip fix, square removal, tick fix and card restoration argue up; the disc still dominating the ribbon, the still-clipped C2/C3 lines and the undocked playhead argue down. Net hold — the frame is cleaner but its single worst blemish is untouched.

**Total: 31/40 by composition — up half a point on Loop 7 (30.5), carried by Spatial 7.5.**
