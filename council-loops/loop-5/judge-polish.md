# Loop 5 — Judge: Polish & Presentation (fresh judge)

- **Build judged:** Build 13 (APK md5 `cc334fbde6656f92acacee924c3cef35`, 13,255,201 bytes, 138/138 unit tests — test count and md5 taken from the brief, **not** verifiable from frames)
- **Frames read by me, first-hand:** `~/workspace/pico-mac/b13-done.png`, `~/workspace/pico-mac/b13-mid.png`, `~/workspace/pico-mac/b8-panel.png`, `~/workspace/pico-mac/b12-agent.png` (all 2160×2158). I also read 3×/2× crops of the ribbon, playhead, both rail ends, cause card and floor strip of each frame, and sampled pixel colours.
- **I was not on Loops 1–4 or any timeline v1/v2/v3 panel. No prior judge report was reused or quoted.**
- **Method:** frames decide. Design-doc and code claims are treated as unverified unless a frame shows them.

## Scores

| Criterion | Score | What I could / could not verify |
|---|---|---|
| **Polish & Presentation (my criterion)** | **7 / 10** | Fully verified from the two Build 13 frames (see evidence below). |
| Innovation | 7 / 10 | Partially verified: the room-as-timeline + collapse-200→3 + agent-grab concept reads clearly in the frames. Novelty *versus other Pico entries* is not verifiable from frames — held at the Loop 4 level, not credited higher. |
| Spatial | 6 / 10 | Verified from frames: the ribbon is a strong spatial idea, but node placement, the right-edge framing and the unreadable floor strip all cost it (see Q3–Q5). |
| Technical | 7 / 10 | Partially verified: both frames show a completed run in a consistent state (GRABBED, FIX VERIFIED, crossed 3 of 6). The 138/138 tests, the 8-step trace and "0 FATALs / 30 s+" are **not** verifiable from two stills — I did not credit them, so this is held below Loop 4's 8 rather than confirmed at 8. |
| **Total** | **27 / 40** | 7 + 6 + 7 + 7. Same band as Loop 4 (27–29). No total progress on this build, for Polish reasons detailed below — not because the panel got worse. |

## Verdict on the 9/10 bar

**Not met. Not achievable on Build 13 as framed.** The bar requires (a) clean room text throughout, (b) the ending demonstrated, and (c) nothing a judge would trip over. (b) is met — the closing frame lands (see below). (a) and (c) are not: the main panel is clean, but the ribbon — the new hero element, occupying the full width of both frames — carries at least six visible defects in the exact area a judge's eye goes to (Q1–Q5 below, plus the bisected clock pill). A 9 would require a re-render in which the playhead assembly, the FAULT label, the right rail label and the node layer are all simultaneously clean in one live frame. That is achievable — it is a layout fix, not a concept fix — but it is not this build.

## What is genuinely good (frame evidence)

- **Main panel text is clean — the Loop 4 legibility pass held.** b13-done.png, x≈290–760, y≈690–760: "200 lines → 3 causes" large, high-contrast, fully in frame. Sub-line "INC-4815 · seed 4815 · 03:14–03:16 UTC" (y≈775) is fully readable. "FIX VERIFIED 03:21" (x≈290, y≈930, orange), "03:21:30" (x≈290, y≈985, bold) and "crossed 3 of 6" (x≈1770, y≈985, right-aligned) are all complete and unclipped in both frames. The service row (pay-gw / checkout / inventory with green ticks, x≈320–640, y≈1000–1075) is clean in both frames. "NEW INCIDENT" and "RESET" buttons are complete in b13-done.png.
- **Cause card #1 is readable when zoomed.** b13-done.png cause crop, x≈290–1900, y≈1200–1470: "GRABBED — FIX SELECTED", "#1 Payment gateway timeout", "87.5%", "✓48 · ×2" are all large and clean. b13-mid.png shows the same card at "✓7 · ×0" with the red GRAB button fully visible — the mid-run state reads.
- **The ending frame lands.** b13-done.png, x≈920–1240, y≈1880–1935: white pill, green bold "FIX VERIFIED — CHECKOUT RECOVERING 03:21" with "200 lines → 1 decision" beneath it, fully in frame, centred, readable at full-frame size without zooming. This is the one element that satisfies the Loop 4 condition ("the v2-06 ending demonstrated") outright.
- **The binary ribbon itself reads at a glance.** b13-done.png / b13-mid.png, y≈1560–1660, x≈120–2080: green (sampled RGB 93,170,126 at x=500 and x=1800, y=1615) with one solid red band (RGB 173,61,59 at x=950, y=1615) from x≈535 to x≈1770. Green/red/green is unmistakable even at thumbnail size. No curtain, no fault edge — confirmed in both frames.

## The eight questions — forensic answers

### 1. Playhead ring: GREY DISC, not a red ring — and it does not move. DEFECT (confirmed)

- b13-done.png and b13-mid.png, x≈1080–1130, y≈1590–1640: a solid grey disc sits on the red band. Pixel sample at its centre (1085, 1615) is RGB **(144, 143, 141)** — neutral grey, zero red dominance. The ribbon immediately left/right of it at the same y is red (173,61,59). The 3× playhead crop shows a flat grey disc with a lighter grey centre dot and **no red ring, no red outline, no ring of any colour**.
- Worse: the disc is in the **identical position in all four frames I read** — b13-done (clock 03:21:30), b13-mid (clock 03:14:13), b8-panel and b12-agent (both 03:21:30). A playhead handle that does not move between 03:14:13 and 03:21:30 is not a playhead; it reads as a fixed centre rivet / decorative bolt. A judge watching the video will see the black ink rule travel (Q3) while this disc sits still — two competing "playheads", neither red.
- What *does* move is the black vertical ink rule (see Q3). So the design's "ink rule + red ring handle" has in practice become "black rule + stationary grey disc" — the ring part of the design is not on screen.

### 2. "FAULT" label: BELOW the ribbon, on the sofa — detached. DEFECT (confirmed)

- Both B13 frames, x≈1115–1160, y≈1685–1700: "FAULT" in small white bold capitals sits **below** the red band's bottom edge (ribbon bottom ≈ y=1660), on the grey sofa fabric — visible in the 3× playhead crop as white text on grey, clearly separated from the red by a gap. It is **not** white-on-red on the ribbon face, as the Revision 3 design specified.
- It is small (≈45 px wide in a 2160 px frame) and low-contrast against the mid-grey sofa; at full-frame size it is findable only because the red band draws the eye first. Detached labelling is exactly the kind of thing a judge reads as "label floating off its element". The red band itself is so legible that FAULT is redundant — but as drawn it weakens rather than strengthens the ribbon.

### 3. Rail end labels: left in frame but marginal; right CLIPPED in both frames; clock pill BISECTED in both frames. DEFECT (confirmed, worst cluster in the build)

- **Left "03:12":** b13-done.png / b13-mid.png, x≈40–90, y≈1665–1680 — fully in frame, but at the extreme left edge, small black text on the dark grey rug, low contrast at full-frame size. Readable in the 2× left crop; marginal in the full frame. (In b8-panel.png / b12-agent.png the same label sat in the same place and was equally marginal — no regression, no fix.)
- **Right "03:21:30":** b13-done.png, x≈2075–2160, y≈1665–1680 — the final digit(s) are **cut by the right frame edge**. The 2× right crop shows "03:21:3" with the last character sliced at x=2160. Same in b13-mid.png (right crop: "03:21:3" + cut edge). This is a **regression vs Build 8/12**, where "03:21:30" was fully in frame at x≈2030–2100 (b8-panel ribbon crop). The Revision 3 ribbon is wider than the frame's safe area.
- **Clock pill bisected — the single ugliest overlap:** in b13-done.png the clock pill "03:21:30" sits at x≈2050–2130, y≈1750–1795, and the thick black ink rule (x≈2090–2105) runs **vertically through its middle** — the right crop shows "03:  30" with the middle digits hidden behind the black bar. In b13-mid.png the same happens to "03:14:13" at x≈560–620, y≈1760–1800: the black rule at x≈580 splits it into "03  13". The pill is unreadable *at the exact moment it is supposed to tell the time*. A judge cannot miss this — the pill and its own rule collide in 2/2 frames.
- **Frontier label struck by the same rule:** b13-done.png, x≈1930–2060, y≈1665–1680: "all recovered" in small black text on the wood floor is crossed by the black rule — the right crop reads "all re[black bar]ored". In b13-mid.png the corresponding label at x≈560–640, y≈1695–1710 ("wavefront: checkout" — barely legible even in the 2× ribbon crop, small black on grey sofa) sits directly under the rule and is partly obscured by it. The frontier label is not clean in either frame.

### 4. Node tie-stagger: does NOT read — one node hidden; hollow never-flipped nodes: effectively invisible. DEFECT (confirmed, regression vs Build 8)

- **Tie at 03:14:00:** in both B13 ribbon crops, exactly **one** node chip is visible on the ribbon: a small white chip reading "checkout" (orange text) straddling the green/red boundary at x≈535–600, y≈1555–1575. No "pay-gw" chip is visible anywhere on the ribbon in either frame. The tie therefore reads as a single node, not two staggered nodes. (Contrast b8-panel.png / b12-agent.png ribbon crops, where six named white chips were visible below the rail — pay-gw at x≈180, checkout at x≈480, inventory at x≈830, auth at x≈1290, db at x≈1720, shipping at x≈1980 — all legible when zoomed. Build 13 moved nodes onto the ribbon and lost five of the six names.)
- **Hollow never-flipped nodes:** b13-done.png right crop, x≈1800–2050 on the green band: three very faint outline shapes are just discernible at the top edge of the green ribbon — light-green outlines on a green fill, no labels, no fill contrast. At full-frame size they are invisible; in the 2× crop they are only just detectable once you know to look. A node that cannot be read at a glance is, for presentation purposes, absent. The right-end zone has no label and no legend explaining the hollow marks.
- **Unexplained white dash:** both B13 frames, x≈900–990, y≈1575–1585: a short white horizontal dash sits on the red band, unlabelled. In the ribbon crop it reads as a stray mark / rendering artefact, not as an intentional element.

### 5. Zone divider at the red band's right edge: present but reads as a crack, not a divider. WEAK PASS / DEFECT

- Pixel scan along y=1615: red (173,61,59) runs to x≈1770, then near-black (6,8,10) at x≈1770–1785, then green (93,170,126) from x≈1785. So a divider **exists** — a ~15 px black vertical slash at the red/green boundary, visible in both ribbon crops as a diagonal black notch.
- But it has no label, no legend, and at full-frame size it reads as a rendering crack in the ribbon rather than a deliberate zone boundary. It does not continue below the ribbon (the black vertical at x≈2095 in b13-done.png is the ink rule, not the divider). Verdict: technically present, presentationally unconvincing — a judge would not infer "zone divider" from it unprompted.

### 6. Smooth scrub: a single still CANNOT prove motion — and these two stills mildly undermine the glide claim. UNVERIFIED

- What the frames establish: the black ink rule is at x≈580 in b13-mid.png (03:14:13) and at x≈2095 in b13-done.png (03:21:30) — a ~1,515 px displacement between the two sampled moments. That displacement is consistent with a smooth glide, a stepped jump, or a cut; a still cannot distinguish them. The ~3.5 s ramp claim is therefore **unverified by me** and must be evidenced from the video, not from these frames.
- What the frames do *not* support: the grey disc (Q1) is stationary across both moments, so the most handle-like object on screen does not glide at all. If the video's scrub reads as smooth, it will be because of the black rule — which is currently bisected-pill scenery (Q3) — not because of the disc. I cannot score motion from stills; I can score that the stills give a judge no reason to believe the scrub is smooth.

### 7. Word count 51 / clipping audit: count NOT verifiable from frames; clipping found in four places. PARTIAL FAIL

- **The "51" count cannot be verified from stills.** I cannot see the test's counting scope (panel only? panel + ribbon + floor + closing?), and a manual count of legible words in b13-done.png runs well past 51 once floor strips, node chips, tally pills and the closing frame are included. The count is a code claim, not a frame fact. What a judge sees is legibility, not a count — and several counted words are not legible at full-frame size (see below).
- **Full clipping/overflow audit, b13-done.png + b13-mid.png:**
  - *Clean:* main panel header, sub-line, buttons, service row, cause-card title/percentage/tally, closing pill — all complete (see "What is genuinely good").
  - *Clipped:* (i) right rail label "03:21:30" cut at x=2160 in both frames (Q3); (ii) **REJECT button sliced in b13-mid.png** — at x≈340–490, y≈1480, only the top half of the button is visible above the panel's bottom edge (the full button is visible in b8-panel.png, so this is a mid-run framing/clipping issue, and in the video the agent's decision buttons will be half-cut at the moment of the grab); (iii) **floor strips #2/#3 illegible** — b13-mid.png bottom crop, x≈120–950 and x≈1320–2080, y≈1840–1920: long white strips whose body text is ~8–10 px with the second line sliced at the strip's bottom edge (e.g. "#2 Database connection pool exhausted / 11.5% / ✓0·×0" with a cut-off line beneath; "#3 Bad deploy v2.14.3 / 1.0% / ✓1·×4" similarly truncated). At full-frame size these are unreadable white bars — decorative, not informative; (iv) **centre tally pill under the sofa** — b13-done.png, x≈1020–1120, y≈1740, a ~100 px pill whose text ("⊕64 · 119 · 9 · 8"-ish) is ~8 px and garbled even in the 2× bottom crop — not readable as text at any normal viewing distance.
  - *Struck-through look:* the L055 evidence line in the cause card (b13-done.png / b13-mid.png cause crops, y≈1410: "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s") has a horizontal line through its full length. In b13-mid.png this matches the orange "L055 excluded" note above it, so it may be intentional exclusion marking — but at full-frame size it reads as corrupted / struck-through text, and in b13-done.png the same line is struck through even though C1 has been grabbed on that evidence, which is confusing. Legible when zoomed; looks like a glitch at video distance.

### 8. Agent trace rows below the fold: CONFIRMED ABSENT from both frames — presentation gap, not an agent failure. NOTED

- No trace rows are visible in either Build 13 frame. The panel's visible bottom is the cause card (b13-mid.png) / the grabbed card (b13-done.png); below it is the ribbon, then the floor. The 8-step SENSE → CONCLUDED trace, the C1 82.9% → 87.5% pull and the C3 6.2% → 1.0% pull are **not on screen** in either still.
- I score this as a presentation gap, per the brief: the video's strongest evidence for the agentic claim (the agent reasoning, step by step) is not visible to a judge in these frames. The agent demonstrably completed — "GRABBED — FIX SELECTED", "FIX VERIFIED 03:21", "crossed 3 of 6" all read cleanly — so this is not a failure of the agent. It is a failure of *staging*: the thing that distinguishes "war-room with an agent" from "war-room with a static triage card" is below the fold. A judge who only sees these frames cannot tell the agent reasoned; they can only tell it finished. That caps Polish even though the panel is clean, because presentation is about what the judge can see, and the agentic evidence is not among it.

## Comparison with Build 8 / Build 12 (what changed, from the frames)

- **Better in Build 13:** the ribbon is bolder and more legible as a timeline than Build 8/12's thin grey rail with a red tip (b8-panel.png ribbon crop: grey rail, red block only at the far right, nodes as small chips on the sofa below). The closing pill is present in Build 12 too and equally clean — no change there. The main panel is essentially unchanged and equally clean across B8/B12/B13.
- **Worse in Build 13:** node names (6 named chips in B8/B12 → 1 named chip + 3 invisible hollow outlines in B13); the right rail label (fully in frame in B8/B12 → clipped at x=2160 in B13); the clock pill (fully readable white pill below the sofa in B8/B12 at x≈1040–1120 — itself tiny — → bisected by its own rule in B13). The grey disc is unchanged across all four frames — it was never a red ring, in any build I read.

## Whether 9/10 is achievable on Polish, and what would get there

Yes, achievable — the concept is not the blocker, the layout is. A single re-render that simultaneously shows, in one live frame: (1) a red ring handle that visibly sits on the ink rule and has moved with it, (2) "FAULT" in white bold **on** the red face, (3) "03:21:30" fully in frame with ≥40 px clearance from the right edge, (4) the clock pill docked clear of the rule (above the ribbon, not under it), (5) both tie nodes readable (staggered, not coincident) and the hollow nodes filled/labelled enough to see at a glance, and (6) the trace rows (or at least 2–3 of them) visible above the fold — would clear the bar. Items (1)–(4) are one assembly fix (see below); (5) is a node-layer fix; (6) is a staging fix. All three are small, none requires rethinking the ribbon. But until a live frame shows all of them at once, Polish stays at 7: the panel and the ending are 9-level work sitting next to a ribbon that is not.

## Single highest-leverage next fix for Polish

**Repair the playhead assembly as one unit — red ring + ink rule + clock pill + end labels — instead of fixing any one of its defects in isolation.** Concretely: make the ring actually red and parent it to the ink rule so the two travel together (killing the stationary-grey-disc confusion); dock the clock pill *above* the ribbon, offset to the side of the rule so the rule can never bisect it; and inset the whole ribbon ≥40 px from the frame edges so "03:21:30" is never sliced. That one assembly rework clears Q1, the pill half of Q3, the frontier-label collision, and the disc-stationarity problem in a single change — four of the six ribbon defects — and it is the first thing a judge's eye lands on after the panel. Second priority (separate fix): put "FAULT" on the red face and stagger/label the tie + hollow nodes so the ribbon's data layer reads at a glance.

## Limits of this judgement (stated plainly)

- I judged from two stills, not from the video: motion (Q6), the 30 s+ alive claim, 0 FATALs, auto-start timing and the full demo arc (pager → collapse → grab → re-arrange) are **not** verifiable from these frames and I did not credit them.
- I did not read code or tests; the 138/138, 51-word and md5 claims are taken from the brief only.
- Pixel coordinates are approximate (±10 px) from 2160×2158 frames and their crops; colour samples are exact pixel reads at the stated coordinates.
