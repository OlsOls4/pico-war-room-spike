# Loop 6 — Spatial Experience Design judge report (Build 14)

**Judge:** Spatial (fresh — did not judge Loops 1–5 or any timeline panel).
**Build scored:** Build 14, APK md5 `fb3a21a08c7a927af8b693393988c412`, 142/142 tests (taken from the task brief; no judge re-ran the suite).
**Frames read directly and pixel-measured:** `~/workspace/pico-mac/b14-mid.png` and `~/workspace/pico-mac/b14-done.png` (both 2160×2158), plus `b13-mid.png`, `b13-done.png`, and `b8-panel.png` for comparison. Nothing in this report comes from design docs, code, or the implementation note — every claim is from a frame, and the implementation note is wrong in one place (Q1).
**Loop 5 baseline re-scored against:** Spatial 6–7 (mean 6.5); total 27–29/40 (mean 28).

## Score

| Criterion | Score | Whose |
|---|---|---|
| Innovation & Creativity | 7.3 | Loop 5 consensus (carried) |
| **Spatial Experience Design** | **7** | **Mine — this report** |
| Technical Implementation | 8 | Loop 5 consensus (carried) |
| Polish & Presentation | 6.3 | Loop 5 consensus (carried) |
| **Total** | **28.6 / 40** | Only the Spatial 7 is mine; the total is comparable to Loop 5's mean of 28, not a fresh four-judge total |

**Verdict in one line:** Build 14 fixes four of Loop 5's seven ribbon legibility defects (FAULT, ticks, nodes, mid-scrub pill) and is a real half-step up from 6.5 — but the playhead assembly, the single highest-leverage fix Loop 5 named, is still broken in both frames and fails outright at rest, so 8 is not reached. 9 remains not achievable on this architecture (Q8).

## Q1 — The grey disc: STILL THERE, still stationary. Implementation note is FALSE.

- Grey disc, centre ≈ **(1105, 1613)**, ~48 px tall (grey runs y1589–1637 at x1105, y1597–1629 at x1085, white centre dot y1607–1619), grey RGB ≈ (145–157, 144–156, 141–154), no red in it.
- **Identical in `b14-mid.png` and `b14-done.png`** — same grey runs at the same x/y in both frames, at the centre of the red band (world x≈0), while the scrub position moves 03:14:13 → 03:21:30.
- It is also in the same place in `b13-mid.png`, `b13-done.png`, and `b8-panel.png` (which predates the ring entirely). It is the old marker cube, not the ring, and it has never moved in any build.
- The implementation note's claim that "the ring entity is gone outright" is **false on the live frames**. The playhead still has two competing "now" markers: the stationary grey disc at x≈1105 and the moving rule/box (Q2).

## Q2 — The red box playhead: it moves, but it FAILS at rest.

- **Mid frame (`b14-mid.png`, 03:14:13):** thin red box **x528–571, y1585–1688** — straddles the ribbon face and hangs ~47 px below it. The black ink rule is at **x585–590, y1643–1754**, i.e. ~14 px right of the box's right edge. They read as one assembly, roughly aligned. **This half works.**
- **Done frame (`b14-done.png`, 03:21:30):** the box is at **x2119–2159+** (red pixels y1660 and y1680 run to the frame edge, x=2160; nothing red at y1640 or y1700 in that column). Only ~41 px of a 44 px-wide box is visible — **the right edge is sliced by the frame**. Worse, the ink rule at rest is at **x2060–2070, y1644–1748** — the box sits **~50 px to the right of the rule**, and entirely **beyond the ribbon's right end** (green segment ends x≈2090), floating over the wood floor, detached from the ribbon it is supposed to mark.
- Net: the box travels ~1,550 px (571 → 2119), so the playhead does move — but at rest the two halves of the assembly disagree by ~50 px and the handle is clipped and off the ribbon. Loop 5's "repair the playhead as one unit" is half-delivered: it holds mid-scrub and breaks at rest.

## Q3 — FAULT on the red face? YES — fixed.

- In both B14 frames, "FAULT" is white bold on the red band: white glyph bbox **x1140–1176, y1608–1617**, sitting on red (173,61,59), immediately right of the grey disc. Ribbon face at that x spans y1577–1641, so the text is ~30 px inside the face, not below it.
- Loop 5 (B13) had it ~55 px below the bottom edge, on the sofa — confirmed in `b13-done.png` where FAULT sits at y≈1647–1719 on the grey sofa. **Fixed.**

## Q4 — Ticks in-frame? YES, both, both frames — fixed.

- "03:12" at the left green segment (x≈120–160, y≈1600–1640) and "03:21:30" at the right green segment (x≈2035–2090) are **fully in-frame and readable in both B14 frames** (verified in the enlarged ribbon crops).
- Loop 5 (B13) had "03:21:3…" clipped at x=2160 — confirmed in `b13-done.png`, where the right label is cut at the frame edge. **Regression reversed; fixed.**

## Q5 — Nodes: all six read — fixed, with one new collision.

- **Both frames:** pay-gw and checkout below the ribbon at the left (pay-gw upper, checkout staggered lower — the tie stagger reads), inventory mid-ribbon, auth / db / shipping at the right. Six labelled chips, all visible — vs B13's single visible `checkout` chip.
- **Hollow never-flipped nodes:** auth/db/shipping now render as **white chips with green text** (e.g. `b14-done.png` right side, x≈1700–2030, y≈1680–1740), clearly visible and labelled — no longer the faint ~8–10 px outlines that read as scratches in B13. Caveat: to my eye they are **not visually distinguishable as "hollow"** from the flipped nodes' chips (pay-gw/checkout/inventory are also white chips with green text at rest); the hollow/filled distinction is not legible from the frames, only the presence and labels are. That is a pass on visibility, not on semantics.
- **New collision (mid frame only):** the red playhead box **covers the pay-gw chip** at 03:14:13 — enlarged zoom shows the box (x528–571) sitting on top of the chip, its name line half-hidden ("pay-gw" partly visible in red-on-white, second line "03:…" partly visible). The chip is present but its label is occluded at exactly the moment the playhead is at its position. In the done frame pay-gw is fully clear. Minor, but it is a fresh occlusion the repair introduced.

## Q6 — Zone divider: still reads as an unlabelled crack.

- Black slash at the red band's right edge, **x1770–1785, y1577–1641** (near-black RGB 6,8,10 at y1610), ~15 px wide, with no label and no continuation below the ribbon. It is present and visible, and it does mark the red/green boundary — but it still reads as a cut/scar in the band rather than a deliberate zone boundary. **Unchanged from Loop 5** (unlabelled by design in Build 14, for word budget). Weak pass, semantically empty.

## Q7 — Clock pill: FIXED mid-scrub, STILL BROKEN at rest — new finding.

- **Mid frame:** pill "03:14:13" is clean and fully legible, white pill at **x≈700–800, y≈1735–1775**, well clear of the ink rule (x585–590). **Not bisected — fixed** (Loop 5 had the rule passing through the pill's centre in both frames).
- **Done frame:** the pill is at the rest position, **x≈1030–1130, y≈1710–1745**, and the rule (x2060) is nowhere near it — so it is not bisected either. **But its text is garbled: two strings superimposed/overlapping, illegible.** Native-resolution zoom shows doubled glyphs with an orange fragment; no clean time can be read from it. The crop is **pixel-identical between `b13-done.png` and `b14-done.png`** (same SHA-256 of the cropped region) — this defect is carried over unchanged from Build 13, not introduced by Loop 6. Loop 5 described the done pill as "bisected"; what the frames actually show at rest is overlapping/double-printed text. Either way: **at rest, the clock is unreadable.** The mid-scrub fix is real; the rest-position pill still fails, for a different reason than Loop 5 named.

## Q8 — Envelopment / depth: unchanged. 9 still not achievable; this decides 8 vs 9.

- The ribbon is still a flat bar of **constant 65 px height at every x** (measured y1577–1641 at x=300, 1000, 1500, 1900 — no scale gradient, no vanishing point, no floor contact, ends floating in empty space). Segment boundaries are unchanged from Loop 5's B13 measurement (green x≈115–535, red x535–1770, green x1785–2090 at y1610).
- The room is still the stock living room — curtains, floor lamp, sofa, rug, plant, shelves — with **nothing incident-specific** in it, and the main panel is still a flat frontal card. No content exists outside the frontal cone.
- The one genuine spatial addition is the agent cursor ("CONFIRMING ORDER" in red below the ribbon at x≈740–830, y≈1700 in the mid frame) — the agent travelling the ribbon is now visible, which is a real spatial-idea gain, but it is a label on the same flat bar, not envelopment.
- **9 remains not achievable on this architecture** (needs envelopment + an incident-specific backdrop, per Loop 5). The 8 question turns on legibility, and the legibility fixes have not all landed (Q1, Q2-rest, Q7-rest).

## Q9 — Word count 51 / 49: NOT supported by the live frames.

The count is a test claim, not a frame fact, and the frames still show clipped/occluded text in at least four places:

1. **Rest clock pill garbled** (Q7) — its text is unreadable, so whatever words it contains do not count as visible text.
2. **pay-gw label occluded by the red playhead box** in the mid frame (Q5).
3. **Red playhead box sliced by the frame edge** at rest (Q2).
4. **#2 / #3 floor strips' second lines sliced** at the strip's bottom edge in both frames (e.g. `b14-done.png` bottom-left "#1 Payment gateway timeout / 87.5%" strip and bottom-right "#3 Bad deploy" strip), and the **REJECT button half-clipped by the main panel's bottom edge** in `b14-mid.png` (panel white ends y≈1515).
- The main panel's own text is fully readable in both frames. The word-count problem is confined to the ribbon's satellite labels and the lower fan — but those are exactly the spatial elements under judgement. I cannot verify 51/49 from the frames; the visible text is less than the asserted count.

## What changed vs Build 13 (comparison)

| Loop 5 defect (B13) | Build 14 |
|---|---|
| Grey disc stationary, no red ring | **NOT fixed** — disc identical, same position, both frames (Q1) |
| Ink rule disagrees with disc by ~1,470 px | **Unchanged** — rule moves 585 → 2065, disc never moves |
| Clock pill bisected by rule | **Fixed mid-scrub** (clean "03:14:13"); **still unreadable at rest** (garbled double-print, Q7) |
| FAULT below ribbon on sofa | **Fixed** — white on red face (Q3) |
| Right tick "03:21:30" clipped | **Fixed** — fully in-frame (Q4) |
| Only one node chip readable | **Fixed** — all six visible and labelled, tie stagger reads (Q5) |
| Hollow nodes invisible (scratches) | **Fixed as visibility** — white chips, labelled; hollow-vs-filled distinction not legible (Q5) |
| Zone divider reads as crack | **Unchanged** — still unlabelled slash (Q6) |
| Smooth scrub not verifiable from stills | **Partially improved** — agent cursor "CONFIRMING ORDER" on the ribbon makes the agent's position visible in a still; the glide itself still needs video |
| Trace rows below the fold | **Unchanged** — no SENSE → CONCLUDED rows visible in either frame (noted, not scored here) |

## Why 7, not 8

Loop 5 set the bar: 8 is reachable "once legibility fixes land". Four of the seven land in Build 14 (FAULT, ticks, nodes, mid pill) plus the agent cursor — that is real progress and earns the half-step from 6.5 to **7**. But the three that do not land are the load-bearing ones: the grey disc still sits at the centre of the red band in both frames (the implementation note claims it is gone — it is not), the red-box handle is clipped and detached from its own rule at rest, and the clock is unreadable at rest. A timeline whose "now" is marked three different ways — a stationary grey disc, a rule, and a box that disagrees with the rule by ~50 px at rest — is a legible timeline with a broken playhead, not a finished one. Fixing the playhead as one unit (remove the disc or parent it to the rule; keep the box on the ribbon and in-frame at the right end; un-garble the rest pill) is still the single highest-leverage fix, and it is still undone. The ribbon reads clearly now; the playhead does not.
