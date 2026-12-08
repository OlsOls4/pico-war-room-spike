# Loop 5 — Spatial Experience Design Judge Report (Build 13)

- **Judge:** Fresh council judge, Loop 5. Not on Loops 1–4 or any timeline v1/v2/v3 panel. Scored independently from the live frames only.
- **Build judged:** Build 13 (APK md5 `cc334fbde6656f92acacee924c3cef35`, 13,255,201 bytes; 138/138 unit tests claimed — not verifiable from frames).
- **Frames read at full size (2160×2158) and measured in pixels:** `b13-done.png`, `b13-mid.png`, `b8-panel.png`, `b12-agent.png`. All coordinates below are in the 2160×2158 frame space. Pixel colours were sampled programmatically where a colour claim is made.

## Scores

| Criterion | Score | Basis |
|---|---|---|
| **Spatial Experience Design** | **7 / 10** | Frame-verified (see below) |
| Innovation | 7 / 10 | Not fully verifiable from frames; Loop 4 level held — frames confirm the agent runs to completion and the ribbon concept is present, but I cannot verify novelty against other entries from stills |
| Technical | 8 / 10 | Partly verifiable — frames confirm the app alive with the agent completed in both Build 13 frames; test count (138/138) and 0-FATAL claim taken from the brief, not verifiable from stills |
| Polish | 6 / 10 | Frame-verified — see clipped/occluded text defects below |
| **Total** | **28 / 40** | |

Loop 4 baseline was 27–29/40 (Spatial mean 6.3). My total sits inside that range: the ribbon is a real legibility gain, but the playhead defects cancel most of the lift.

## Verdict in one line

The Fault Ribbon as built is a **much more legible flat bar, not a walkable 3D time axis**. The binary green/red fault window now reads instantly at a glance — that is the genuine gain — but the playhead is spatially incoherent (a frozen grey disc at centre plus a black rule that teleports elsewhere), the FAULT label is off the ribbon face, the right-end labels are clipped and occluded, the node tie does not read, and the hollow nodes are faint scratches. **8 is not reached. 9 is not achievable on this architecture.**

## Frame evidence — the eight assigned questions

### 1. Playhead ring: GREY DISC, not a red ring — and it does not move

- `b13-done.png` and `b13-mid.png`, identical in both: a grey disc, grey RGB ≈ (145,144,142), with a white centre dot, spanning **x 1079–1128, y ~1588–1633** at its widest row (y=1610: grey x 1079–1128; y=1595: x 1086–1120). Centre ≈ (1104, 1612), ≈ 50 px wide × 45 px tall.
- There is **no red ring**: at y=1610 the red band (173,61,59) resumes immediately at x=1129, directly abutting the grey disc — no red annulus, no red outline. The disc's rim is a slightly darker grey, not red. The enlarged disc crop shows a flat grey disc with a white dot on the red band.
- The disc is **static**: its grey-pixel rows are pixel-identical between the mid-scrub frame (agent at 03:14:13) and the done frame (03:21:30). A playhead handle that does not move between two times 7 minutes apart is not a playhead — it is a centre decoration.
- It is **not occluded by the window** — the disc sits fully inside the red band vertically (band y ≈ 1575–1645; disc y 1588–1633) and the panel bottom edge is at y ≈ 1515, well above it. The problem is the opposite of occlusion: the disc never leaves the centre, so it cannot mark time.
- The "ink rule" is a **separate, detached element**: a black vertical bar below the ribbon at **x 582–599 in `b13-mid.png`** (119 px long run, y ≈ 1645–1764, i.e. the 03:14:13 position) and at **x 2049–2072 in `b13-done.png`** (106 px run, the 03:21:30 position). The rule moves ~1,470 px between frames; the disc moves 0 px. The two halves of the playhead disagree about where "now" is. I could not verify the claimed "whole playhead tops out at y 0.86 m" from stills — no metre scale is visible — but I can verify there is no rule or handle rising above the ribbon at the disc's x in either frame.

### 2. FAULT label: BELOW the ribbon face, not on it

- Both frames: the red band's bottom edge is at y ≈ 1645 (sampled at x=1000: red 173,61,59 through y=1640, sofa grey ≈ (84,83,79) from y=1650). The white "FAULT" glyphs measure **x 1138–1177, y 1647–1657** — entirely below the band's bottom edge, sitting on the grey sofa fabric, offset right of the disc centre.
- The enlarged disc crop confirms it visually: white bold FAULT on grey sofa, under the red band, not on red. The design spec (white bold on the red face) is **not what was built**, as rendered. It is still readable (white on mid-grey sofa, ~10 px tall), but it reads as a caption under the ribbon, not a label on the fault itself — and it is anchored to the disc's x rather than centred on the red band (band spans x 531–1769; FAULT at x 1138–1177 sits near the disc, not the band centre ≈ 1150 — coincidentally near centre, but attached to nothing).

### 3. Rail end labels: left OK, right clipped and occluded

- **Left "03:12": fully in-frame and readable** in both frames. Enlarged left-end crop: black "03:12" on the dark rug at approximately x 35–105, y ≈ 1655–1675, clear of the ribbon's left end (x=116). Small but legible.
- **Right "03:21:30": clipped at the frame edge in both frames.** Enlarged right-end crop (`b13-mid.png`, x 1900–2160): the label reads "03:21:3" with the final character(s) cut by the right frame edge at x=2160. It is not fully in-frame.
- **Worse in the done frame:** the same crop shows a second label, "all recovered", at approximately x 1950–2070, y ≈ 1660, whose middle is **occluded by the black playhead rule** (x 2049–2072) — it reads "all re[black bar]ored". Directly below, the clock pill "03:21:30" (white pill, y ≈ 1720–1770, x ≈ 1980–2110) is **bisected by its own rule**: the black bar passes through the pill's centre, hiding the middle characters ("03:__30" legible). The same bisection happens in the mid frame: the "03:14:13" pill (x ≈ 540–650, y ≈ 1700–1760) is split by the rule at x 582–599, reading "03:__13" with the colon region hidden (see tie crop). A clock pill that its own playhead rule cuts in half is a legibility defect in both frames, not a one-off.

### 4. Node tie-stagger and hollow never-flipped nodes: neither reads

- **Tie (pay-gw / checkout at the same x): does not read.** Enlarged tie crop (`b13-mid.png`, x 480–700): exactly **one** node pill is visible on the ribbon — a white pill with amber "checkout" text and a warning triangle, straddling the green/red boundary at **x ≈ 520–610, y ≈ 1555–1585**, sitting on the ribbon's top edge. There is no second, y-staggered pay-gw disc or pill anywhere near that x on the ribbon. Below the ribbon at the same x there is small dark text ("wavefront / checkout", y ≈ 1660) partly hidden behind the black rule, but that is a floor label, not a second node — and it names checkout again, not pay-gw. Whether pay-gw is hidden behind the checkout pill or rendered with a stem too compressed to see, the frame evidence is the same: **one node visible where the design says two are tied**. The claimed +0.12 m y-stagger is not visible in either frame.
- **Hollow never-flipped nodes: present as faint marks, illegible as nodes.** Enlarged right-green crop (`b13-mid.png`, x 1780–2100, y 1500–1660): on the top edge of the right green segment there are three shallow, pale inverted-U outlines at approximately x ≈ 1860, 1960, 2050, each only ~8–10 px tall, in a slightly lighter green than the band (93,170,126). No discs, no stems, no labels. At full-frame viewing distance they read as scratches or rendering artefacts on the band's top edge, not as service nodes. A viewer cannot identify them as "never-flipped services" without being told.
- Comparison with `b12-agent.png`: in Build 12 the nodes sat **below** the (thin grey) rail with readable labels — pay-gw, checkout, inventory, auth, db, shipping all legible on the sofa. Build 13 moved the nodes onto the ribbon and made all but checkout unreadable. That is a spatial regression for the node layer, even as the fault window itself improved.

### 5. Zone divider at the red band's right edge: reads, but as a slash, not a divider

- At y=1610 the colour transitions are: green from x=116, red from x=531, a black "other" segment at **x 1769–1782**, green again from x=1782 to x=2088. So the divider exists as a **13 px-wide black diagonal slash** on the ribbon face at the red/green boundary, visible in the ribbon crops of both frames.
- It reads as a cut/scar in the band rather than a labelled zone boundary: it has no label, no tick, and no continuation below the ribbon (the black bar below the ribbon in the done frame is the playhead rule at x 2049–2072, not the divider). A viewer sees "the red stops here" — which the colour change already says — but nothing that says "zone boundary". Weak pass: present and visible, semantically empty.

### 6. Smooth scrub glide: a single still cannot prove motion — and these two stills argue against a coherent glide

- What the frames establish: the black rule is at x ≈ 590 at 03:14:13 and x ≈ 2060 at 03:21:30 — it tracks time. The disc does not move. The ribbon itself is equally readable at the mid-scrub position (red band, checkout pill, FAULT all legible in `b13-mid.png`), so mid-scrub readability is fine.
- What they do **not** establish: any glide. There is no motion blur, no trail, no intermediate position, and the only moving element (the rule) jumps 1,470 px between the two sampled times with no handle attached to it. If the ~3.5 s ramp exists in code, the frames cannot confirm it, and the frozen disc actively contradicts the impression of a gliding playhead. Judged on the frames: **no glide evidence; the playhead reads as a teleporting rule plus a static disc**.

### 7. Word count (51 at rest / scrub start / mid-scrub): not supported by the live frames as a clean count

- I cannot verify a 51-word count from stills alone — several texts are too small to transcribe reliably at this resolution (notably the lower-fan cards). What I **can** verify is that the frames contain **clipped or occluded text in at least three places**, which is inconsistent with a clean word-count assertion:
  - Right-end "03:21:30" clipped at x=2160 (Q3).
  - "all recovered" and the "03:21:30" / "03:14:13" clock pills bisected by the black rule (Q3).
  - Lower fan: in `b13-done.png` the #2 card (x ≈ 120–900, y ≈ 1720–1810) shows its title, "11.5%", and a line of tiny text that is cut at the card's bottom edge; the #3 card (x ≈ 1400–2070) similarly shows a truncated second line. The centre pill ("64 · 119 · 9 · 8", x ≈ 1050–1200, y ≈ 1755) is legible but tiny.
  - In `b13-mid.png` the REJECT button is **half-clipped by the panel's bottom edge** (panel white ends y ≈ 1515; the REJECT pill is visible only as a partial outline below GRAB). Content is being cut by its container, not merely small.
- The main panel's own text (200 lines → 3 causes, FIX VERIFIED, C1 87.5%, L055 line) is fully readable in both frames with no clipping. The word-count problem is confined to the ribbon's satellite labels and the lower fan — but those are exactly the spatial elements under judgement.

### 8. Agent trace rows below the fold: confirmed spatial/layout gap

- In both frames the panel (white card, y ≈ 590–1515) shows only the summary layer: header, "crossed 2 of 6" / "crossed 3 of 6", the three node checks (pay-gw / checkout / inventory + "···"), and the #1 cause card. **No SENSE → CONCLUDED step rows are visible in either frame.** In `b13-mid.png` the GRAB button sits at y ≈ 1400–1450 and REJECT is cut at the panel bottom edge — the panel's content demonstrably overflows its visible area. The agent's work is proven by its outcome (FIX VERIFIED 03:21, C1 GRABBED 87.5% in `b13-done.png`), not by any visible trace. This is a layout/space-planning failure, not an agent failure: the panel is too short for its content, and the most spatially interesting evidence — the agent's step-by-step path — is the part that is hidden. I do not penalise the agent; I penalise the room for hiding it.

## The key spatial question: flat bar or walkable time axis?

**Still a flat bar with coloured segments — a much better flat bar, but a flat bar.**

What the ribbon does spatially (credit where due):
- The binary green/red split (green x 116–531, red x 531–1769, green x 1782–2088 at y=1610) makes the fault window **instantly** readable at a glance, from any frame. Against `b12-agent.png`'s thin grey rail with a small red arrow at the far right, this is a large step up in spatial legibility: time now has a visible, coloured extent in the room. The ribbon spans nearly the full frame width (116–2088 of 2160) and sits in front of the sofa, in the same plane as the panel, so the eye connects panel → ribbon → lower fan as one vertical stack.
- The ribbon has weak perspective cues: chamfered ends (left end starts x=116 with a slanted top corner; right end chamfers at x≈2088) and a slight top-face highlight. These read as "a long object receding slightly", not as a flat 2D overlay.

What it does not do — and why it is not a walkable axis:
- **No vanishing point, no scale gradient, no floor contact.** The band is ~65–70 px tall (y ≈ 1575–1645) at every x from 116 to 2088 — it does not narrow with distance, and it floats in mid-air across the sofa front, anchored to nothing in the room (no legs, no floor shadow that belongs to it, no wall contact at either end — both ends stop in empty space over rug/floor). A time axis you can walk along needs to recede; this one is parallel to the picture plane.
- **No depth layering along its length.** The nodes that should give the axis its 3D texture (the tie, the hollow nodes) are either invisible or reduced to top-edge scratches (Q4). The only depth cue is the black rule dropping below the band — and that rule is detached from the handle (Q1).
- **Everything remains in the frontal cone.** The room behind is the same stock living room as in `b8-panel.png` and `b12-agent.png` (curtains left, shelves right, plant, floor lamp, sofa, coffee table) — nothing in it is incident-specific, nothing sits to the sides or behind the viewer, and the lower fan is still a stack of flat horizontal strips lying on the table (in `b13-mid.png` the #2/#3 cards are flat white rectangles with tiny text, readable only as "cards on a table", not as objects in the room). The ribbon is the sole depth element, and it is frontal.
- The panel itself is a flat card floating in the same frontal plane; the "room closing frame" (FIX VERIFIED — CHECKOUT RECOVERING 03:21, "200 lines → 1 decision", x ≈ 920–1240, y ≈ 1830–1870 on the table) is a nice touch — a label placed *on* the table surface rather than floating — but it is the only element that uses the room's horizontal surfaces, and it is small.

## Is 9/10 achievable on Spatial? No — and 8 needs the playhead fixed first

- **8 is reachable, but not with this build.** 8 = the ribbon reads as a coherent 3D time axis with a working playhead. That requires: (a) one playhead — the disc rides the black rule at the current time, with a genuinely red ring; (b) FAULT on the red face; (c) end labels pulled inside the frame with the clock pill offset so the rule never bisects it; (d) the tie rendered as two visibly staggered nodes and the hollow nodes as actual discs with labels. All four are legibility fixes on the existing architecture — the design judges' "8 reachable once fixed/verified" is consistent with what I see, but none of the four is fixed in these frames, so I score 7, not 8.
- **9 is not achievable on this architecture.** Loop 4's verdict stands and nothing in Build 13 addresses it: 9 needs **envelopment** (content outside the frontal cone — side walls, periphery, behind-viewer cues) and the **stock living-room backdrop becoming incident-specific** (the room itself responding to the incident — e.g. the payment-gateway/checkout zones made manifest in the space, not just labelled on a bar). The ribbon, however polished, is one frontal object in a generic room. Fixing every label on it caps the score at 8. Reaching 9 is an architectural change — a walkable axis with floor anchoring and vanishing perspective, plus incident-specific room dressing — not a polish pass. I see no evidence in any of the four frames that this change has been started.

## Single highest-leverage next fix for Spatial

**Unify the playhead into one moving object: put the (red-ringed) disc ON the black rule at the current time, and move the clock pill off the rule's path.**

Everything else on the ribbon is a label fix; this is the fix that changes what the ribbon *is*. Today the ribbon has two competing "now" markers that disagree by up to ~1,470 px, which is why it reads as a coloured bar with decorations rather than a time axis: a time axis is defined by a single moving "now". Attach the disc to the rule (disc centre = rule x, disc straddling the band, red ring so it reads against both green and red), place the clock pill beside the rule instead of centred on it, and the scrub instantly becomes a glide the eye can follow — and the FAULT-on-face, end-label and tie fixes then land on a coherent object instead of a broken one. If only one change ships before submission, ship this one; the end-label clipping (pull "03:21:30" inside x<2100) is the second fix, not the first.
