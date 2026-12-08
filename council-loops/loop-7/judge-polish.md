# Loop 7 — Polish & Presentation Judge Report

**Judge:** Polish (fresh judge; never judged Loops 1–6 or any timeline panel)
**Build:** 15 — APK md5 `6c21cf13dba8fda24becbba28c54b738`, 146/146 tests
**Frames judged (read directly, all 2160×2158):** `b15-done.png`, `b15-mid.png`, compared against `b14-done.png`, `b14-mid.png`
**Method:** visual inspection of all four frames plus pixel sampling (grey/red/black runs and bounding boxes) to verify every coordinate claim. No code claims trusted; no implementation-note claims trusted.

## Scores

| Criterion | Loop 6 | Loop 7 (Build 15) |
|---|---|---|
| Innovation & Creativity (carried estimate) | 8 | **8** |
| Spatial Experience Design (carried estimate) | 7 | **7** |
| Technical Implementation (carried estimate) | 8 | **8** |
| **Polish & Presentation (binding)** | 7 | **7** |
| **Total /40** | 30 | **30 — FLAT vs Loop 6** |

Polish is flat, not up: the genuine gains (LiveStrip above the fold; handle/rule unified; handle in-frame at rest) are cancelled by a failed headline fix that added a new artefact, plus a regression in the C1 card. Detail below.

## 1. The grey disc — suppression FAILED live; red square makes it worse

- **Disc still present, pixel-identical.** My independent sample of the disc bbox (x1077–1128 × y1587–1641, grey 138–152) reproduces the parent's numbers exactly: **b15-mid 1508/2754, b15-done 1508/2754, b14-done 1495/2754**. Measured disc bbox in b15-done: **x1079–1128, y1589–1639, centre ≈ (1103, 1614)**. In the zoomed crop the disc is a plain grey circle with a lighter centre dot, sitting **on the red face of the ribbon, dead centre, immediately left of "FAULT"**. It is unchanged from Build 14. The cover-box suppression **failed live**.
- **The red square is the cover box, ~90 px too low — confirmed.** Solid red rectangle measured at **x1106–1153, y≈1665–1715** in both B15 frames (red runs at y1670/1690/1700/1710 all read x1106–1153; no red there in either B14 frame — it is **new in B15**). The ribbon's bottom edge is y1642 and the disc's bottom is y1639; the square starts ~25 px below the ribbon and its centre (x≈1130) is 27 px right of the disc centre (x≈1103). It does not touch the disc at any point. It renders as a free-floating red block on the sofa.
- **Yes, it makes it worse.** There are now **two** unexplained artefacts in the same neighbourhood — the grey disc on the ribbon and a red block on the sofa beneath it — and the red block **occludes text** (see §6: it covers the right ~40% of the small white pill below the ribbon). A judge reads this as a rendering bug, not a design choice.
- **First thing the eye lands on?** After the panel headline ("200 lines → 3 causes"), the eye goes to the ribbon, and the disc is the highest-contrast element on it (grey circle on red, centre-frame). Yes — it is still the first thing the eye lands on after the headline, and now the red square underneath it is the second.

## 2. Handle at rest — in-frame, but the implementation note's coordinates are wrong and it still collides

- Measured red bbox in b15-done: **x2049–2095, y1603–1647**. Frame width is 2160, so the handle's right edge is **65 px inside the frame**. It is **fully in-frame at rest** — a real fix vs B14, where the handle measured **x2119–2159 (cut off at the frame edge, 2159 = last column)**.
- The note's claim ("in-frame at rest (1985–2018, 142 px inside)") is **wrong on the numbers**: the actual box is 2049–2095, i.e. ~55–75 px further right than claimed, and only 65 px inside, not 142 px. Substance (in-frame) correct, coordinates false — the note cannot be trusted on positions.
- **But it still collides:** the handle sits astride the ribbon's right end and **occludes the right tick label**. In the zoomed crop only "03:" is visible on the green ribbon, sliced by the red box; "03:21:30" is hidden behind it. (A duplicate "03:21:30" pill exists on the floor strip below, clean — but the ribbon's own tick is clipped.) In-frame is necessary, not sufficient.

## 3. Handle/rule agreement (mid) — fixed: one assembly now

- Mid frame: handle red box ≈ x562–617 (bottom y≈1647, just below the ribbon's bottom edge y1642); the ink rule is a solid black bar **x595–612** (106–107 of 150 sampled rows black, y1650–1800), dropping from within the handle's footprint straight to the floor. Rule centre (≈603) vs handle centre (≈590): ~13 px offset, inside the box. **No visible split** — this is a genuine fix vs Loop 6's 40–77 px disagreement.
- **But it is still not ONE "now" marker.** The playhead now reads as **two** competing markers, not three: (a) the handle+rule assembly at x≈590, and (b) the frozen grey disc at x≈1103 on the ribbon face — a grey circle a judge can read as a knob or second playhead. Plus the clock pill "03:14:17" floats detached at x≈760–810, y≈1745–1770, ~160 px right of the rule, with nothing connecting it to the handle. Down from three markers to two, plus a detached pill.

## 4. Cursor label — still a caption on the sofa, not riding the handle

- "CONFIRMING ORDER" (red text) measured at **x681–778, y≈1670–1700** in b15-mid. Handle right edge ≈ x617. Gap from handle edge to label start ≈ **64 px**; handle centre (≈590) to label centre (≈730) ≈ **140 px**. The label sits on the grey sofa fabric below the ribbon, with no visual connection to the handle — no leader, no shared baseline, no shared container. It reads as a caption on the sofa, exactly as in Loop 6. The `cursorLabelX()` docking did not close the distance on screen. ("TESTING C3" appears in neither frame, as in Loop 6.)

## 5. AgentLiveStrip — genuine improvement; the one clear win of Build 15

- Present and legible in **both** frames, inside the main panel, typographically consistent with the panel (red "AGENT — LIVE" label, same cream ground): mid shows steps **2–3** ("PULLED — L055 was C3's evidence, not C1's…" / "TESTED — C2's evidence is real but weak…"), done shows steps **7–8** ("VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21." / "CONCLUDED — Investigation complete."). Both rows fully readable at a glance.
- It looks **designed-in, not bolted on** — it sits in the panel's own layout grid. This is the first build where the trace reads above the fold, and it materially helps the video: a judge can see the agent working without the APK.
- **Cost (see §8):** the strip consumed vertical budget and pushed the C1 card down, clipping the card's bottom content in both frames. The win is real; it was paid for with a regression elsewhere.

## 6. Rest pill / garbled strip — NOT fixed; cannot be verified as fixed because the garble is still visible and now occluded

- The main rest clock pill **is** clean: "03:21:30" on the floor strip's right end (x≈1940–2015, y≈1745–1770) is legible in b15-done.
- But the small white pill **below the ribbon centre** (x≈1065–1160, y≈1715–1740) still shows **double-printed, overlapping, unreadable text** in the zoomed crop — glyphs from two lines printed on top of each other. And the red cover square now covers its right ~40%. So the garble fix is **not verifiable as fixed: the garbled text is still visible in the done frame**, and the region is additionally obscured by the red square. The `frontierLabelText()` null-while-fixApplying change did not remove the visible garble at rest.

## 7. FAULT, ticks, nodes, divider

- **FAULT:** white bold on the red ribbon face, centre, both frames — reads clearly. ✓ Held.
- **Ticks:** left "03:12" in-frame and legible in both frames. ✓ Right "03:21:30" on the ribbon: legible in mid; **clipped by the handle at rest** (only "03:" visible, §2). ✗ at rest.
- **Nodes:** all six chips visible in both frames — pay-gw / checkout staggered downward at left, inventory centre, auth / db / shipping at right. Tie stagger reads. Hollow never-flipped nodes (auth/db/shipping) visible as small white pills with green text. ✓ Held, and the handle/rule no longer occludes pay-gw in mid (rule passes clear, x595–612 vs chips ending x≈557). ✓ (Loop 6's "route clear of node chips" is now met.)
- **Zone divider:** still an **unlabelled black slash** — a black diagonal wedge at the red→green join on the right (x≈1760). No label, no meaning a judge can read. ✗ Unchanged.
- Minor: a small unexplained **black dash sits on the ribbon's top edge near the handle** in both frames (mid: x≈595–615, y≈1607–1617 on the red face; done: a black tab at the top edge just left of the handle). It has no readable meaning.

## 8. Word count — the frames do NOT support 51 mid / 49 rest

Clipped, garbled, or cut-off text visible in the frames (each verified visually):

- **Mid, C1 card:** the GRAB button is reduced to a **red sliver** at the card's bottom edge — button text not visible; **REJECT is entirely below the fold**. Worse than B14-mid, where GRAB was fully visible and REJECT half-clipped. (Regression — the AgentLiveStrip pushed the card down.)
- **Done, C1 card:** the evidence line "✓48 · ✕2" is **sliced at the card's bottom edge** — only glyph tops peek out; the L055 line and "+47 · 48" that were fully visible in B14-done are gone. (Regression.)
- **Both frames, #2/#3 floor strips:** the strips overflow their containers — first lines clipped at the top edge and last lines sliced mid-glyph at the bottom edge (mid: "#2 Database connection pool exhausted / 11.5% / ✓0·✕0" with a 4th line cut at the strip bottom; "#3 Bad deploy v2.14.3 / 1.0% / ✓1·✕4" likewise; done: same strips with top lines cut and bottom lines sliced). The strips are also mostly empty white space, reading as unfinished.
- **Done:** garbled pill below ribbon centre (§6); ribbon right tick clipped (§2).
- **Both frames:** node-chip sub-lines are tiny and partially sliced (e.g. pay-gw/checkout second lines); the panel's middle is a large empty cream expanse, which reads as unfinished whitespace.
- I do **not** endorse a word count from these frames. The test assertion (51 mid / 49 rest) is a test artefact, not a frame fact: at least **five** text elements are clipped or garbled in each frame.

## 9. The ending — narratively satisfying, visually undermined

- What works: "FIX VERIFIED — CHECKOUT RECOVERING 03:21" + "200 lines → 1 decision" pill is clean, centred, legible; "GRABBED — FIX SELECTED / #1 Payment gateway timeout / 87.5%" reads; RESET is visible. The story lands: 200 lines → one decision, verified. As a closing beat for the video, the **narrative** is satisfying.
- What undermines it in the same frame: the grey disc on the ribbon + the red square on the sofa + the garbled pill it half-covers (§1, §6); the clipped right tick (§2); the sliced evidence line in the C1 card (§8); and the thick black rule bar dropping from the handle through the floor strip, reading as a heavy black slab at the frame's right edge. A judge's last impression is a good ending **with visible glitches in the same shot**.

## 10. Smooth scrub — stills cannot prove it

- **Explicitly: the stills cannot establish whether the scrub glides smoothly.** Smoothness is motion; two stills show two positions, not the movement between them. That needs the video.
- What the mid frame **does** establish: it is a coherent mid-scrub moment for the video — 03:14:17, "crossed 2 of 6", C1 at 87.5% with live evidence "✓11 · ✕0", L055 excluded (struck through), cursor "CONFIRMING ORDER", pill legible, handle+rule in one place. It reads as a genuine in-progress moment, not a staged mock. So the video has a usable mid-scrub beat; it just can't prove the glide from stills.

## Polish 9/10 achievability

Loop 6 held Polish 9 as achievable as a layout fix. **That is still my assessment — but Build 15 cleared fewer of Loop 5's 7 conditions than it claims, and the disc fix has now failed on its first live attempt.**

| Loop 5 condition | Build 15 status (from frames) |
|---|---|
| Delete/recolour disc | **Not done** — suppression missed entirely (§1); disc pixel-identical |
| Inset playhead's rest position | **Half done** — handle in-frame (2049–2095, 65 px margin) but occludes the right tick |
| Route path clear of node chips | **Done** — rule passes clear of pay-gw/checkout in mid |
| Give strips room | **Not done** — #2/#3 strips still overflow; C1 card bottom now clipped in both frames (regression) |
| Un-clip REJECT | **Not done — worse** — GRAB a sliver, REJECT invisible (mid); evidence line sliced (done) |
| Surface 2–3 trace rows | **Done** — AgentLiveStrip, legible, designed-in (§5) |
| Dock cursor label / fix rest-pill garble | **Not done** — label still ~140 px from handle; garble still visible, now occluded |

So of the remaining defects, Build 15 clears 2, halves 1, leaves 4 (and regresses 1). Every remaining defect is still **layout, not architecture**: a correctly placed cover (or a ribbon shift so the button falls behind app geometry), a shorter rest stop so the handle clears the tick, vertical budget for the card/strips, cursor docking, a divider label. Nothing here needs a new renderer or a new concept.

The disc is the pacing item, and the honest caveat: it is a **non-app artefact** (emulator sofa button), so "delete the disc" is not a code fix, and the first suppression attempt missed by ~25 px vertically and ~27 px horizontally. The evidence it is fixable: the disc's position is fixed and known to the pixel (x1079–1128, y1589–1639, identical across four builds), so a cover placed on those exact coordinates — **verified live by pixel sampling before claiming** — can work. But a second unverified attempt that misses again would be evidence the team cannot land this fix by trial, and would cap Polish at 8. **Polish 9 remains achievable; it is not achieved, and the disc is the proof item.**

## Carried estimates (not my binding scores)

- **Innovation 8** — unchanged by Build 15; the LiveStrip marginally strengthens the "agent at work" story, but nothing about the concept moved. No evidence for 9 (the ribbon/agent-on-ribbon idea is the same).
- **Spatial 7** — unchanged; the trace is now above the fold, but the ribbon composition is still broken by the disc, the floating red square, and the detached pill/label. No evidence for 9 on this architecture.
- **Technical 8** — unchanged; 146/146 tests and an extended harness, but the live frames contradict the implementation note on its two headline claims (disc suppression failed; handle coordinates wrong). That live-vs-claimed gap is itself a credibility ding a technical judge would notice.

## Bottom line for the coordinator

- **Polish 7/10, total 30/40 — flat vs Loop 6.** Build 15's one clear win (AgentLiveStrip) is offset by a failed disc suppression that added a new red artefact, and by a C1-card clipping regression in both frames.
- **Do not ship a video from these frames without fixing:** the red square (delete it or place it correctly — it currently advertises the miss), the card-bottom clipping, and the garbled pill. Those three are all visible in the video's key frames.
- **Highest-leverage next step:** re-place the cover on the measured disc bbox (x1079–1128, y1589–1639) and verify by pixel sampling from a live frame before claiming anything; in the same pass, give the C1 card its vertical budget back and stop the rest handle short of the tick label.
