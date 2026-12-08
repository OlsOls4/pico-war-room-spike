# Loop 6 — Polish & Presentation judge (Build 14)

**Judge:** Polish judge, fresh — no Loops 1–5, no timeline panels. **Build scored:** Build 14, APK md5 `fb3a21a08c7a927af8b693393988c412`, 142/142 tests (claimed; no judge re-ran the suite). **Frames read directly, at full resolution, with crops and pixel sampling:** `~/workspace/pico-mac/b14-done.png` and `b14-mid.png` (both 2160×2158), plus `b13-done.png`, `b13-mid.png`, `b8-panel.png` for comparison. Loop 5 synthesis re-read. Nothing below is taken from design docs, code, or the implementation note — every claim cites a frame and a pixel region.

## Score

| Criterion | Score | Whose |
|---|---|---|
| Innovation & Creativity | 7.3 (carried, Loop 5 consensus) | not mine |
| Spatial Experience Design | 6.5 (carried, Loop 5 consensus) | not mine |
| Technical Implementation | 8 (carried, Loop 5 consensus) | not mine |
| **Polish & Presentation** | **7 / 10** | **mine — the only score in this report that is mine** |
| **Total** | **28.8 / 40 (≈29)** | carried + mine |

Loop 5 Polish was 6–7 (mean 6.3), total 27–29 (mean 28). Build 14 moves Polish to 7 — the top of Loop 5's range — and the total to ≈29. That is a real but small gain, and it is **not** 9. The Loop 5 bar ("one re-render with all six ribbon defects fixed simultaneously") has not been delivered: three of the six are fixed, one is half-fixed, one is untouched, and the new playhead introduces two fresh defects of its own (see §7).

## 1. Legibility pass/fail per element, both frames

### Main panel — PASS throughout, with one exception

- **Headline "200 lines → 3 causes" — PASS, both frames.** Crisp, full, large, at panel top (baseline y≈730). The "below the 128px system ActionBar" condition cannot be tested from these frames: **no system ActionBar is visible in either frame** — the panel floats in the room, top edge y≈570, headline ~160 px below that with clear space. Nothing clips or crowds it. (Verified at 2× zoom, `b14mid_panel_top` crop.)
- **Collapse accounting "⊙64 ⧉119 ◉9 ⊗8" — PASS (marginal), both frames.** Fully present at y≈890, glyphs small (~16 px) but legible at full resolution in both frames. A duplicate mini-pill "⊙64 ⧉119 ◉9 ⊗8" also appears on the floor strip in the mid frame (x≈1050–1150, y≈1920), legible.
- **Cause card C1 — PASS, both frames.** Mid: "#1 Payment gateway timeout / 87.5% / ✓7·✕0", evidence line "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s" (struck through, fully legible). Done: same card with "✓48·✕2", "GRABBED — FIX SELECTED", "+47 · 48", evidence line legible. GRAB button (mid) fully legible. RESET button (done) fully legible.
- **REJECT button — FAIL, mid frame.** Only the top half of the button and the tops of the letters "REJECT" are visible; the panel's bottom edge cuts it at y≈1515 (`b14mid_panelbottom` crop, 2×). Identical to the Loop 5 finding in B13 — **unchanged in B14**.
- **Service chain (panel) — PASS, both frames.** Mid: pay-gw (red ✕), checkout (amber ⚠), inventory (hollow ○), "crossed 2 of 6" right-aligned, "03:14:13", "L055 excluded" in amber — all legible. Done: all three with green ✓, "crossed 3 of 6", "03:21:30", "FIX VERIFIED 03:21" — all legible.

### The ribbon — three fixes land, two defects remain, one new collision

- **FAULT — PASS (FIXED vs B13).** White bold "FAULT" sits **on the red face**, immediately right of the grey disc (x≈1130–1200, y≈1600–1640), in both frames. Verified at 3× zoom (`b14done_disc`, `b14mid_disc`). Loop 5's defect #5 is closed.
- **Ticks "03:12" / "03:21:30" — PASS (FIXED vs B13).** Both fully in frame in both frames: "03:12" at x≈100–140 on the green left segment; "03:21:30" complete at x≈2050–2130 on the green right segment, right-aligned, nothing cut (`b14done_rightedge` crop, 3×). Loop 5's defect #6 is closed. The left tick remains small and tight to the frame's left edge (~100 px in), but it is complete.
- **Clock pill — PASS in mid, FAIL/UNVERIFIABLE in done.** Mid: "03:14:13" in a white pill at x≈740–800, y≈1760–1790, **below** the ribbon and clear of the ink rule — fully legible, no bisection (`b14mid_leftplayhead` crop, 3×). Loop 5's bisection defect is fixed in the mid frame. Done: the corresponding pill is not cleanly identifiable. A small white pill sits below the ribbon centre (x≈1050–1150, y≈1690–1730) whose text is **unreadable even at 3× zoom** (`b14done_clockpill` crop — blurred glyphs, possibly "…03:21:30" with an orange fragment; I cannot verify what it says). A separate legible "03:21:30" pill exists at the right end of the #2/#3 floor strip (x≈1950–2010, y≈1700–1730), but that is the strip's end label, not a clock pill tracking the playhead. No "all recovered" frontier label is discernible in either B14 frame.
- **Six node chips — PASS in done, FAIL in mid (pay-gw occluded).** Done: all six names legible — pay-gw (x≈540, y≈1690, stemmed, staggered above checkout at y≈1790), inventory (x≈950, y≈1690), auth / db / shipping (x≈1780/1900/2000, y≈1670, hollow paper-fill chips with green borders). Loop 5's defect #7 (one readable chip) and #8 (invisible hollow nodes) are fixed **in the done frame**. Mid: checkout, inventory, auth, db, shipping names legible — but **pay-gw's name is occluded by the red playhead box** (see §3): the box sits directly on top of the pay-gw pill (x≈520–600, y≈1633–1680 over the pill at y≈1687–1710), hiding its name line; only fragments of red text peek out at the pill's top edge. The second lines under all six chips ("ok" / "××"-style, ~8–10 px glyphs) are illegible at normal viewing distance in both frames — names pass, sub-lines do not.
- **Zone divider — present but still semantically empty (weak pass, unchanged).** The black slash at the red/green boundary (x≈2030–2050) is still there, still unlabelled, still reads as a crack in the band rather than a zone boundary.

### Closing frame — PASS

"FIX VERIFIED — CHECKOUT RECOVERING 03:21" / "200 lines → 1 decision" in a white pill centred on the floor (x≈950–1290, y≈1850–1930, done frame) — fully legible at 2× zoom (`b14done_floor` crop). The one clean, complete, well-composed element in the rest frame.

## 2. The grey disc — UNCHANGED, still the worst defect in the frame

The disc is **pixel-identical in B14-done, B14-mid, and B13-done**: grey run x1086–1119 on row y=1630 in all three frames; sampled grey RGB (143, 142, 139) at (1105, 1630); **zero near-red pixels** in the box x1000–1160, y1560–1700 in any frame. It sits at the centre of the red band in both B14 frames, same position mid and done, while the ink rule moves x≈615 → x≈2070 and the red box moves x≈560 → x≈2110. The implementation note's claim that "the ring entity is gone outright" is **false live** — the disc is still there, still grey, still stationary.

To a fresh viewer it reads as a rendering bug, not a deliberate element: it is a flat grey disc with a white centre dot, the only grey object on a red/green band, centred on the band for no visible reason, and — critically — it now competes with the *actual* playhead. There are two things on the ribbon that look like they could be "now": a grey disc that never moves, and a red box + black rule that do. A viewer who has never seen the code will read the disc as a stuck button, a loading artefact, or a misplaced handle — and will read the red box (which hangs *below* the ribbon, §3) as something else entirely. It undermines the frame's polish even without knowing what it is, because it is dead-centre in the hero element, the highest-contrast anomaly in the composition, and it is visibly inert while everything around it claims to move. **This single defect, untouched across B13→B14, is what caps Polish below 8 on its own.**

## 3. The red box playhead — it moves now, but it is sliced at rest and it eats a node mid-scrub

- **It does move.** Red pixels (162, 47, 32) at (2130, 1660) in B14-done; the same coordinates are wood/dark (73, 63, 52) in B14-mid and in B13-done. In the mid frame the box is at x≈520–600, y≈1633–1680 (from the 3× `b14mid_leftplayhead` crop). So the playhead now travels — a genuine fix vs the frozen disc.
- **At rest it is sliced off-frame — FAIL.** In the done frame the red rectangle sits at x≈2110–2160, y≈1630–1700: its right portion runs past the frame edge, and it floats in empty space to the *right* of the ribbon's green end, detached from the ribbon face (`b14done_rightedge` crop, 3×). The hero/rest shot — the frame the video will end on — has a stray red block half off the screen. The ribbon was supposedly inset ≥40 px; the playhead was not.
- **Mid-scrub it reads as a playhead — barely — and it occludes pay-gw — FAIL.** At x≈560 it hangs below the ribbon's bottom edge at the green/red boundary, aligned with the black ink rule (x≈600–630, extending down to y≈1790). It reads as a red tab/flag hanging off the ribbon's front edge — recognisable as a playhead marker, but crude: it is detached from the ribbon face, it is a solid block rather than a ring/handle, and it sits **directly on top of the pay-gw node chip**, hiding that node's name at the exact moment the agent is "CONFIRMING ORDER" about the pay-gw cause. The ink rule itself is also far thicker than a "rule" — a ~25 px black bar that in the done frame hangs below the ribbon and slices through the #2/#3 floor strip (x≈2070, down past y≈1730).
- Net: the playhead assembly is half-repaired. The moving part exists; its placement at both ends of its travel is wrong.

## 4. Word count — "51" is NOT verifiable from the frames, and the frames contradict it in both directions

The tests assert 51 mid-scrub / 49 at verified rest. I counted the legible tokens in the mid frame under a plain reading (each word/number/timestamp counted once):

- Panel alone is ≈51 tokens before the ribbon is counted at all: headline 4, subline 5, "NEW INCIDENT" 2, collapse numbers 4, "L055 excluded" 2, "03:14:13" 1, "crossed 2 of 6" 4, chain names 3, C1 title 4, "87.5%" 1, "✓7·✕0" 2, evidence line 15, "+6 · 7" 2, "GRAB" 1, "REJECT" 1. The ribbon (FAULT, ticks, clock pill, six node names, cursor) adds ~12 more; the floor strips add ~20 more legible tokens plus two sliced evidence lines.
- So "51" cannot be the total visible-word count under any counting rule reconstructable from the frames: it understates what is legible, while simultaneously overstating the *cleanly* visible text — because the count "includes node names for all six services", and **in the mid frame only five of the six names are legible** (pay-gw occluded, §3).

Clipped / truncated / overlapping text found in B14 (Loop 5 found ≥3; B14 still has **six instances**):

1. REJECT button half-clipped by the panel's bottom edge, mid frame (y≈1515).
2. pay-gw node name occluded by the red playhead box, mid frame (x≈520–600, y≈1687–1710).
3. #2 floor-strip evidence line sliced at the strip's bottom edge, mid frame (only glyph tops visible, y≈1955; `b14mid_floor_left` crop).
4. #3 floor-strip evidence line sliced at the strip's bottom edge, mid frame (same, y≈1955; `b14mid_floor` crop).
5. #2/#3 strip in the **done** frame (x≈1400–2010, y≈1690–1740): top line left-clipped and bottom line ("11.5%" / "1.0%") sliced at the strip's edges — worse than in the mid frame (`b14done_longstrip` crop, 3×).
6. Small white pill below the ribbon centre, done frame (x≈1050–1150, y≈1690–1730): text unreadable at 3× zoom.
7. (Partial) Node-chip second lines under all six chips, both frames: ~8–10 px glyphs, illegible at normal viewing distance.

Verdict: the word count is a test artifact, not a frame fact. Do not quote "51" / "49" in the submission narrative as if a viewer can verify it — a viewer counting what they can read will get a different number, and will notice the clipped lines first.

## 5. Video-readiness — two coherent shots, three things that would embarrass the entry on camera

**Hero shot (rest frame): coherent, with a sliced corner.** Headline, C1 grabbed at 87.5%, closing frame, FAULT on the red face, both ticks in frame — the story reads in one glance: 200 lines → 3 causes → 1 decision, fix verified. That is a real improvement on B13 and the frame is usable as the video's end card.

**Mid-incident shot: coherent, with the hero cause hidden.** Clock pill now readable ("03:14:13"), "CONFIRMING ORDER" legible in red on the sofa, checkout/inventory chips readable, the red tab visibly at the fault boundary — the agent-mid-scrub moment reads. But the playhead is sitting on pay-gw's label while the narration would be talking about pay-gw.

**What would still embarrass the entry on camera, in order of visibility:**

1. The grey disc, dead centre of the red band, in every shot, never moving — the first thing a judge's eye lands on after the headline.
2. The red box sliced off the right edge in the rest frame — the video ends on a half-off-screen red block.
3. The #2/#3 floor strips with visibly sliced text in both frames — the "3 causes" claim is undermined by two cause cards a judge cannot fully read.
4. The REJECT button half-clipped by the panel edge in the mid shot.
5. The black ink rule hanging below the ribbon like a pillar and crossing the floor strip at rest.

None of these is a concept failure. All five are layout/rendering. But a judge watches the video, not the test suite, and all five are visible in the first viewing.

## 6. Trace rows — still below the fold, still hurts the story

No SENSE → CONCLUDED step rows are visible in either frame. The panel's visible content ends at the REJECT/GRAB area (mid) and the C1 card (done); nothing below the fold is shown. The agent's *effects* are visible (pull, grab, verify, room re-arranging, closing frame) but its *reasoning* is not.

The new agent cursor ("CONFIRMING ORDER" in red on the sofa below the ribbon, mid frame, x≈700–850, y≈1700 — legible at 3×) partially compensates: it puts one live step label on the ribbon, which is exactly the Loop 5 innovation suggestion in miniature. But it is one transient label, not the trace — and only one variant is verifiable from these frames ("CONFIRMING ORDER"; "TESTING C3" appears in no supplied frame). On video, the viewer would never see the trace rows unless the video deliberately scrolls the panel — the default framing hides them entirely. As presentation, this caps the video's strongest evidence for the agentic claim: the entry asks judges to believe an agent reasoned, and shows them only that things moved. The cursor helps; it does not close the gap.

## 7. 9/10 achievability — NOT delivered; the "one re-render" did not happen

Loop 5's condition for Polish 9 was: one live frame showing, simultaneously, a red ring handle that has moved with the rule, FAULT on the red face, "03:21:30" fully in frame, the clock pill clear of the rule, both tie nodes readable, the hollow nodes visible, and the trace rows (or at least 2–3 of them) above the fold. Audit against B14:

| Loop 5 condition | B14 status |
|---|---|
| Red ring handle moved with the rule | **NOT done — replaced, not fixed.** No red ring exists; the grey disc is still there, still stationary. A red *box* now moves instead, but it is sliced off-frame at rest and occludes pay-gw mid-scrub. |
| FAULT on the red face | **DONE.** White bold on the red face, both frames. |
| "03:21:30" fully in frame | **DONE.** Complete at x≈2050–2130, both frames. |
| Clock pill clear of the rule | **HALF done.** Clear and legible mid-scrub ("03:14:13"); murky/unreadable pill below the ribbon centre at rest. |
| Both tie nodes readable | **HALF done.** Both readable in the done frame; pay-gw occluded by the playhead in the mid frame. |
| Hollow nodes visible | **DONE.** auth/db/shipping as paper-fill chips with green borders, names legible, both frames. |
| Trace rows above the fold | **NOT done.** No trace rows visible in either frame. |

Three done, two half, two not done. The remaining defects are **all layout** — no concept rethink is needed: delete or recolour the disc (or parent a real red ring to the rule), inset the playhead's rest position inside the frame, route the playhead's path clear of the node chips (nodes hang below the ribbon exactly where the box travels), give the #2/#3 strips room for their full text, un-clip REJECT, and surface 2–3 trace rows. That is one more careful re-render, not a redesign — Loop 5's "achievable as a layout fix" verdict stands. But it is a *further* re-render: B14 is not it. Polish 9 remains achievable and unmet.

## 8. What changed vs B13 (for the synthesis)

Fixed in B14: FAULT on the red face; both end ticks fully in frame; clock pill no longer bisected (mid); all six node names legible in the done frame; hollow nodes visible as chips; agent cursor legible ("CONFIRMING ORDER"); the playhead now has a part that moves (red box, x≈560 → x≈2110).

Unchanged from B13: the grey disc (identical pixels, all three frames sampled); REJECT half-clipped; #2/#3 strip evidence lines sliced; zone divider an unlabelled crack; no trace rows visible; no "all recovered" frontier label discernible.

New in B14: red box playhead sliced off-frame at rest; red box occluding pay-gw mid-scrub; #2/#3 strip *worse* in the done frame (top line left-clipped, bottom line sliced); illegible small pill below the ribbon centre at rest; black ink rule crossing the floor strip at rest.

## Bottom line

Build 14 is visibly cleaner than Build 13 — four of Loop 5's six ribbon defects are fixed or half-fixed, and the rest frame is nearly a usable hero shot. But the single most visible defect (the grey disc, dead centre, in every frame) was not touched, and the new playhead brings two fresh defects to the two moments the video cares about most (rest and mid-scrub). Polish **7/10**. Total with Loop 5 consensus carried: **28.8/40 (≈29)**. The 9/10 bar is still a layout fix away — one more re-render, with the disc deleted and the playhead's path and rest position fixed, plus the strips given room and 2–3 trace rows surfaced, would clear it. Nothing here requires rethinking the ribbon.
