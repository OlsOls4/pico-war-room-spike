# Loop 8 — Polish & Presentation Judge Report

**Judge:** Polish (fresh judge; never judged this entry before, including Loops 1–7)
**Build:** 16 (clean build) — APK md5 `f5b2b753edb4d88d90199eeea1748003`, 13,256,821 bytes, 146/146 tests (claimed)
**Frames judged (read directly, all 2160×2158):** `b16-mid.png` (03:14:15, agent mid-run) and `b16-done.png` (03:21:30, agent completed), compared against `b15-mid.png` / `b15-done.png`
**Method:** visual inspection of both frames plus zoomed crops and pixel sampling (PIL/numpy) for every geometric claim. No parent-brief or implementation-note pixel claim taken on trust. APK md5 verified by me: `f5b2b753edb4d88d90199eeea1748003` — matches the brief. I did not run the build, the emulator, or the test suite; the 146/146 claim is unverified by me. Code claims below are limited to a grep of the VM source copy (`spike-build/war-room/app/src/`).

## Score

| Criterion | Loop 7 | **Loop 8 (Build 16, Polish binding)** |
|---|---|---|
| Innovation & Creativity (carried) | 8.5 | **8.5** |
| Spatial Experience Design (carried) | 7 | **7** |
| Technical Implementation (carried) | 8 | **8** |
| **Polish & Presentation (binding)** | 7 | **8** |
| **Total /40** | 30.5 | **31.5** |

**Polish 8/10 — up one point from Loop 7. 9/10 is NOT met.**

Build 16 is the first build where the headline fixes actually land live: the garbled strip is gone (0 white px in both frames), the C1 card is fully restored, the rest tick is legible, and the red-square companion is gone. What keeps it at 8 is the disc — still visible, pixel-identical, centre-frame on the ribbon in both key frames — plus the still-sliced #2/#3 evidence lines in mid and a playhead that is closer together but still not one assembly.

## 1. Verified measurements (all mine, from these frames)

| Claim | Measured (B16) | Verdict |
|---|---|---|
| Strip white px, x1053–1136 × y1703–1719 (>200) | **0 in mid, 0 in done** (B15-done: 932; B14 baseline 1151) | **FIXED — confirmed.** Region now reads sofa fabric: mean RGB (65, 65, 61), median (65, 64, 61). Nothing occupies it. |
| Red px below ribbon, x900–1300 × y1650–1850 | **0 in both frames** (B15: 2304 in both) | **Red square GONE — confirmed.** Former square region (x1106–1153 × y1663–1710) mean RGB (76, 76, 72) — sofa, not red. |
| Disc grey 138–152, x1077–1128 × y1587–1641 | **1511/2754 in both frames** (B15 recount by me: 1512) | **Unchanged.** Disc bbox x1081–1127 × y1592–1638, centre (1104, 1615). |
| Rest handle | x2049–2095, y1603–1647; right edge **65 px inside** frame | In-frame — held from B15. |
| Mid handle / rule | Handle centre x593 (red y1643–1660, x571–615); rule x589–593 (black, 98/140 rows y1660–1800) | Split **~2 px** — unified, held. |
| Rest handle / rule | Handle centre x2072; rule x2066–2072 (90/140 rows) | Split **~3 px** — improved from Loop 7's ~11 px. |
| Right tick "03:21:30" (done, on green ribbon) | Fully legible; tick ends ~x2010, handle starts x2049 — **~39 px clear** | **FIXED — confirmed.** Loop 7 regression reversed. Left tick "03:12" legible in both frames. |
| Clock pill (mid) | "03:14:15" x649–702 × y1735–1759, centre (675, 1747) | Legible. Near edge 58 px from rule centre-line (~591); centre-to-centre **84 px** (Loop 7: ~185 px). |
| Cursor label (mid) | "CONFIRMING" x644–707 × y1670–1677, centre (675, 1673) | Legible. Centre-to-centre from handle (593): **82 px** (Loop 7: ~140 px); edge gap 29 px (was 64 px). |
| C1 card (mid) | GRAB solid red x300–468 × y1420–1479; REJECT outline button beside it, both fully legible; "✓9 · ✕0" + struck-through L055 line + "+8 · 9" all visible | **Restored — confirmed.** |
| C1 card (done) | "✓48 · ✕2" + L055 line + "+47 · 48" fully visible; "GRABBED — FIX SELECTED" header | **Restored — confirmed.** |
| AgentLiveStrip | Mid: steps 2–3 legible; done: steps 7–8 legible; "AGENT — LIVE" header | Held. |
| Collapse mirror (mid-run) | Small pill x1042–1159 × y1895–1917, "⊘64 ⧉115 ⊘9 ⊘8", single-printed, legible | Legible mid-run; hidden in done (see §2). |
| Zone divider | Black wedge x1740–1780 × y1580–1649, both frames | **Still an unlabelled black slash.** Unchanged. |
| #2 / #3 cards (mid) | White rows y1848–1920 (#2) / y1852–1916 (#3); ~70 px tall for 4 lines | Title / % / tally legible; **4th evidence line sliced at the card's bottom edge** in both (see §5, correction 1). |
| #2 / #3 cards (done) | Absent in both B15-done and B16-done (region mean RGB ~59–85 = wood floor) | Not a B16 change; see §5, correction 1. |
| Rest floor strip (done) | White bar y1735–1771; "03:21:30" pill at its right end legible | Clean. |
| Closing pill (done) | "FIX VERIFIED — CHECKOUT RECOVERING 03:21 / 200 lines → 1 decision", x916–1291 × y1850–1950 | Fully legible. |
| #1 pill (done) | x305–452 × y1797–1835, "#1 Payment gateway timeout / 87.5%" | Legible. |

Code corroboration (VM source only, not the Mac build): `grep -rn "DISC_COVER|discCover|debugHide|warroom_hide"` over `spike-build/war-room/app/src/` returns **zero hits** — the cover-removal and debug-hook-removal claims are consistent with the source I can see. `CLOCK_PILL_OFFSET` / `clockPillX` present in `RoomUiState.kt` (5 mentions). I did not verify the Mac APK was built from this source.

## 2. The strip — fixed, and the mechanism is now proven, not just sidestepped

White px in the strip region is 0 in both B16 frames, against 932 in B15-done (cover-occluded) and the 1151 B14 baseline. The garbled small white pill below the ribbon centre is also gone: 0 white px in x1000–1200 × y1700–1760 in both frames (it was the double-printed garble in B15). The region is now bare sofa — no replacement artefact, no smear, no hole in the layout. The isolation result (collapse variant → 0; clock/frontier → 1151) is consistent with what the frames show, and the mid-run mirror is legible at the bottom centre, so the fix hides the mirror only once verified rather than deleting the accounting. One honest caveat, carried from the note: the *mechanism* of the verified-position garbling is still unexplained — hiding on verify sidesteps it. For Polish that does not matter: the visible defect is gone in both key frames. This is a genuine headline fix, the first of the two Loop 7 headline fixes to actually land live.

## 3. The disc — still visible, and no, "proven emulator artefact" does not change the Polish verdict

The disc is 1511/2754 grey px in both frames, bbox x1081–1127 × y1592–1638, centre (1104, 1615) — pixel-identical to B15 (my recount: 1512). In the zoomed crop it is a plain grey circle with a lighter centre dot, sitting on the red face of the ribbon, dead centre, immediately left of FAULT. It is still the highest-contrast element on the ribbon and the first thing the eye lands on after the headline — and because it is a circle on a timeline it still reads as a knob, a second playhead, a rendering bug. A judge watching the video cannot distinguish "emulator sofa button" from "app bug" from the frame alone; provenance is not visible. The identification is proven (I accept the isolation evidence) and it matters for *what to do next* — it means the fix is reframing/moving the ribbon, not deleting app geometry — but it does not change what the frame shows.

What *has* changed is the neighbourhood: the red-square companion is gone (0 red px below the ribbon), so the disc is now a single artefact instead of a stacked pair, and it no longer occludes any text. That is why this build goes up a point despite the disc surviving. But the disc is the pacing item for 9/10, exactly as Loop 7 said: a 9 requires a key frame with no visible glitch, and the disc is a visible glitch in both key frames. The team's decision was right — two failed cover placements, then removal per the 2-attempt rule, rather than a second unverified miss (which Loop 7 said would cap Polish at 8). Removal stopped the bleeding; it did not earn the point the cover was supposed to earn. The disc still caps the score — at 8, not 7, because everything around it is now clean.

## 4. Loop 5's 7 conditions — re-audited from B16 frames

| Loop 5 condition | Loop 7 | **Loop 8 (B16)** |
|---|---|---|
| Delete/recolour disc | Not done | **Not done** — 1511 px, unchanged (§3) |
| Inset rest position | Half (in-frame, occludes tick) | **Done** — in-frame (65 px margin) AND tick fully legible, ~39 px clear; rest split ~3 px |
| Route clear of node chips | Done | **Done — held** (rule x589–593 passes clear of pay-gw/checkout) |
| Give strips room | Not done | **Half** — C1 card budget restored (§1); but #2/#3 cards still overflow: 4th line sliced at card bottom in mid, and both cards are mostly empty white space |
| Un-clip REJECT | Not done — worse | **Done** — GRAB + REJECT side-by-side fully legible in mid; evidence line fully visible in done |
| Surface 2–3 trace rows | Done | **Done — held** (steps 2–3 mid, 7–8 done) |
| Dock cursor label / fix rest-pill garble | Not done | **Half** — garble FIXED (strip 0 px, pill gone); docking much improved but not docked (see §5) |

4 done, 2 half, 1 not done — against Loop 7's 2 done, 1 half, 4 not done (plus 1 regression, now reversed). That is the substance of the +1.

## 5. Playhead docking — halved distances, still not one assembly

The numbers moved a lot: pill centre-to-rule 185 px → 84 px; label centre-to-handle 140 px → 82 px (edge gap 64 px → 29 px). The pill "03:14:15" and the label "CONFIRMING" are both legible and both now sit in the handle's neighbourhood rather than floating far down the sofa. Credit where due — this is a real improvement, and the note's predicted geometry checks out (pill centre ~85 px from rule; label ~80 px centre-to-centre — both confirmed, see §7).

But "docked" is still not the word. There is no leader, no shared container, no shared baseline: the label is red text sitting directly on grey sofa fabric, the pill is a white chip ~58 px (near edge) from the rule with nothing connecting it, and the handle+rule is a third element. At mid-scrub the playhead reads as three separate floating elements that happen to be near each other, not one travelling assembly — plus the frozen disc at x1104 still reads as a competing second "now" marker. Down from Loop 7's "two markers plus a detached pill" to "one assembly plus two near neighbours plus the disc" — better, not solved.

## 6. Word count 50/51 — NOT supported from the frames (again)

The note claims a mid word count of 50 (was 51), cap 51. I do not endorse a count from these frames. Clipped, sliced, or cut-off text visible in the frames:

- **Mid, #2 card:** 4th evidence line sliced mid-glyph at the card's bottom edge (card ends y~1920).
- **Mid, #3 card:** same, 4th line sliced at the card's bottom edge.
- **Both frames, node chips:** the second lines of pay-gw, checkout, inventory (mid) and auth, db, shipping (done) are half-height glyphs sliced at the chip bottom — legible as labels, not as text.
- **Both frames:** the small black dash/tab on the ribbon's top edge near the handle (mid: x~590–615, y~1607–1617) — unexplained, no readable meaning.
- **Both frames:** the panel's middle is still a large empty cream expanse, which reads as unfinished whitespace.

That is at least five clipped text elements in mid, more in done. The count is a test artefact, not a frame fact — same conclusion as Loop 7, for the same reasons. The full 8-step trace is also still below the fold (only the last 2 rows surface via the strip); the strip compensates for the video's legibility, but it does not make the full trace present.

## 7. Corrections to the parent's brief

The brief is accurate on the headline numbers — I reproduce the strip (0/0), red-below-ribbon (0), disc (1511), handle, tick, and C1 claims exactly. Three corrections, one material:

1. **"C2/C3 mirror evidence lines are cut at the frame bottom in the mid frame" — WRONG, and the wording matters.** The #2/#3 cards end at y~1920; the frame is 2158 tall. The 4th lines are sliced at the **cards' own bottom edge**, ~238 px above the frame bottom. And in the done frame the #2/#3 cards are **absent entirely** (wood floor, mean RGB ~59–85) — in B15-done as well as B16-done, pixel-identical — so the claim does not apply to done at all. (Loop 7's "same strips in done" was the same error.) The defect is real in mid; its location is the card edge, not the frame edge, and the fix is ~15 px of card depth or dropping the 4th line, not a reframe.
2. **Strip before/after precision.** The strip only ever appeared in the *done* frame: B15-mid already has 0 white px in the strip region (my measurement), as does B16-mid. The before/after is B15-done 932 (cover-occluded) / B14 1151 → B16-done 0. The brief's "0 in BOTH frames" is true of B16; the comparison is done-vs-done.
3. **Disc count, immaterial.** My B15 recount gives 1512 grey px, not the 1508 in the Loop 7 reports — a 4 px threshold difference. The disc is unchanged either way; no conclusion changes.
4. **Rest handle/rule split.** I measure ~3 px at rest (handle centre 2072, rule ~2069), not the brief's "~2 px" — and Loop 7's ~11 px. Improved either way; the brief's number is within a pixel or two of mine.

## 8. New defects — none introduced by Build 16

I looked for them and found none new. The remaining defects are all pre-existing, carried from B15 unchanged (verified identical in the B15 frames where checkable):

- The rest rule's black bar punches through the floor strip and continues ~130 px below it, ending mid-air over the rug at y~1902 (black runs y1650–1749, then y1830–1902; identical runs in B15-done). At mid-scrub the rule ends cleanly at ~y1757; at rest it reads as a heavy black slab hanging off the frame's right edge.
- The zone divider is still an unlabelled black slash (x1740–1780).
- The ribbon is still a flat bar with no floor contact and the stock living room behind it (Spatial's concern, noted here only as polish context).

## 9. Is 9/10 met? No. What would get there, and is it achievable?

**9/10 is NOT met.** The disc alone blocks it: a 9/10 Polish frame has no visible glitch in its key shots, and the disc is a visible glitch in both. The #2/#3 slicing and the undocked playhead would also each need fixing for a 9, but the disc is the gate.

**9 is achievable, as layout work — no architecture change, no new renderer:**

1. **Disc (pacing item): move the ribbon, don't cover the disc.** The cover route is exhausted — two failed placements at two depths, and the projection model cannot place a cover at any depth tried. The disc's position is fixed and known to the pixel (x1081–1127 × y1592–1638), so shift/resize the ribbon (or reframe the shot) so the sofa button falls behind app geometry or out of shot, and verify by pixel sampling the disc bbox from a live frame. If the ribbon cannot move, crop the video frame to exclude that ribbon segment.
2. **#2/#3 cards:** deepen each card ~15 px or drop the 4th evidence line so no text is sliced at the card edge; the mostly-empty white space wants either the evidence line given room or the card shortened.
3. **Parent the playhead:** a leader line or a shared chip joining handle+rule+pill+label, or at minimum centre-to-centre distances under ~40 px — the current ~82–84 px still reads as "nearby", not "attached".
4. **Label the zone divider or delete the black slash;** enlarge the node chips or drop their sliced second lines; end the rest rule at the floor strip instead of letting it hang to y~1902.

Items 2–4 are each a small layout change. Item 1 is the only one with a failed history behind it, but it is a reframing problem now, not a projection problem, and reframing is squarely achievable.

## Bottom line

- **Polish 8/10, carried total 31.5/40** (Innovation 8.5 + Spatial 7 + Technical 8 + Polish 8).
- Build 16 fixes what Build 15 only claimed: the strip is genuinely gone (0 white px, both frames), the C1 card is fully restored in both frames, the rest tick is legible, the red square is gone, and the pill/label are roughly twice as close to the handle as they were. No new defects.
- **Do not let the disc block shipping the video, but do not call the frames clean either:** the disc is still the first thing the eye lands on after the headline in both key frames. If the video ships as-is, it ships with one visible, unexplained grey circle on the ribbon — everything else in the frame is now clean.
- **Highest-leverage next step:** reframe or shift the ribbon so the sofa button (x1081–1127 × y1592–1638) is not on its face, verified by pixel sampling; in the same pass, give the #2/#3 cards ~15 px so their evidence lines are not sliced.
