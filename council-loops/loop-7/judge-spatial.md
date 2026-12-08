# Loop 7 — Spatial Experience Design Judge Report

**Judge:** Spatial (first-time judge; no involvement in Loops 1–6 or any timeline panel)
**Build judged:** Build 15, APK md5 `6c21cf13dba8fda24becbba28c54b738`, 146/146 tests
**Frames judged (read directly, 2160×2158 each):** `b15-done.png`, `b15-mid.png`, with `b14-done.png` / `b14-mid.png` as comparison
**Method:** every claim below is grounded in the frames themselves (visual inspection + pixel sampling with PIL). Code claims and the implementation note were treated as untrusted and checked, not believed.

## Verdict

| Criterion | Loop 6 | Loop 7 (this report) |
|---|---|---|
| Innovation (carried) | 8 | **8** |
| **Spatial (binding)** | **7** | **7 — HELD** |
| Technical (carried) | 8 | **8** |
| Polish (carried) | 7 | **7** |
| **Total /40 (by composition)** | **30** | **30 — FLAT** |

**One-line verdict:** Loop 7 fixed the playhead (handle/rule now agree; rest handle in-frame) but its headline goal — killing the grey disc — **failed live and added a new defect**: a red square floating on the sofa that misses the disc by ~72 px and occludes a node chip. Two real fixes, two new legibility defects: net zero. **8/10 was NOT reached. 9/10 remains not achievable on this architecture.**

---

## 1. The grey disc — suppression FAILED live

- **Disc still visible, both frames.** In `b15-mid.png` and `b15-done.png` the grey disc sits on the red FAULT face, left of the word FAULT, at centre ≈ (1102, 1614). Zoomed crop (x1000–1250, y1500–1820, 3×) shows it unmistakably: a grey circle with a lighter centre dot, high contrast against the red band. Pixel row y=1614 across x1050–1160 reads grey values 145–207 (e.g. (145,144,141), (207,206,205), (144,143,140)) — the disc is there, not covered.
- **Pixel count replicated exactly:** grey (138–152) in bbox x1077–1128, y1587–1641: **b15-mid = 1508/2754, b15-done = 1508/2754, b14-done = 1495/2754.** Unchanged from Build 14 (the +13 px, 0.5%, is noise). The count is identical in both B15 frames — the disc is frozen, as expected for a static backdrop element.
- **The red square is the cover box, and it misses.** Below-ribbon red pixels in both B15 frames form a solid square at **x1106–1153, y1663–1710** (48×48 px). Disc centre (1102, 1614) vs square centre (≈1130, 1686): **≈72 px too low, ≈28 px right — ≈77 px diagonal miss.** The square's top edge (y1663) starts 22 px *below* the disc bbox bottom (y1641). It does not touch the disc at all. The brief's "~90 px too low" is roughly right in spirit; measured vertical miss is ~72 px from disc centre.
- **The square is a new defect, not a neutral miss.** It is a flat, saturated-red square floating on the grey sofa with no label, no border, no function — it reads as a rendering bug. Worse, it **occludes a small white chip** below the ribbon (see §6): the chip at ≈x1030–1140, y1690–1730 has its right half and all its text hidden behind the square (zoomed crop shows only unreadable fragments "…1…2…" under it).
- **Eye-path impact:** yes, the disc is still the first thing a judge's eye lands on after the headline. Sequence in the frame: headline "200 lines → 3 causes" → red FAULT band → the grey disc (the only circle in the lower frame, maximum contrast against red) → the unexplained red square directly below it. The centre of the frame is now dominated by *two* artefacts stacked vertically, not by the incident.

## 2. The handle at rest — CORRECTION: it is fully in-frame (brief was wrong)

The brief stated the done frame shows "a red rectangle at approximately x≈2110, partially cut off at the frame edge". **That is not what the Build 15 frame shows.**

- Full-image scan of `b15-done.png`: **no red pixels exist at x>2100 anywhere in the frame.**
- The rest handle is a red block at **x2049–2095, y1603–1647** (n=2090 red px) — its right edge is **65 px clear of the 2160 frame edge**. Zoomed crop (x1950–2160, 3×) confirms it: the handle is whole, with wood floor visible to its right.
- The implementation note's exact numbers ("1985–2018, 142 px inside") are also wrong, but its substance — in-frame at rest — is **true**, and the brief's "partially cut off" describes **Build 14**, where the handle was at x2119–2159, y1645–1689 — genuinely clipped at the frame edge. **Loop 7 did fix the rest-handle clipping; the fix is real and visible.**
- **But it trades one defect for another:** the handle now **occludes the right tick label**. In the same right-end crop, the ribbon's right tick reads only "03:" — the rest of "03:21:30" is hidden behind the handle. The handle sits just past the green segment's end (green ends x2046; handle starts x2049), overlapping the black end-cap bar, with a thick black vertical bar descending from it to the strip below. It reads as a red block capping the ribbon end, not as a travelling marker that has arrived.

## 3. Handle/rule agreement at mid-scrub — FIXED (0 px split, within error)

- `b15-mid.png`: the ink rule is a black vertical bar below the ribbon; darkest columns y1700–1800 are x606–610, centre ≈ **x608**. A black notch through the ribbon band at y=1585 spans x595–612, centre ≈ **x603**. Rule centre ≈ **x605 ± 3**.
- The handle is the darker-red rectangle overlapping the ribbon face at ≈x575–630 (zoomed crop x450–950, 2×), centre ≈ **x602**. It is the same red as the FAULT band on the face (173,61,59 at y=1600), so its edges are read from the crop, not from colour.
- **Split ≈ 0–5 px** — the "0 px split" claim holds within measurement error. The 40 px split of Build 14 is gone. At mid-scrub the rule and handle are now **one** "now" marker, down from two. The disc remains a second, frozen marker (see §1), so the playhead went from three competing markers to two — progress, not completion.

## 4. Cursor label — still detached, not a travelling assembly

- `b15-mid.png`: "CONFIRMING ORDER" red capitals on the sofa. Red glyph pixels: **x679–779, y1670–1677**.
- Handle right edge ≈x630 → **gap ≈ 49 px** edge-to-first-glyph. Handle centre ≈x602 → label start is **77 px** right of handle centre; label centre (≈x729) is **≈127 px** from handle centre. The note's "~55 px" is only true if measured edge-to-first-glyph; as a *distance between objects* it understates the separation.
- More importantly the label sits at a **different height** (y1670, on the sofa face, below the ribbon) with a band of bare grey sofa between it and the rule — it does not touch the handle, the rule, or the ribbon. It reads as a caption pasted on the sofa, not as part of a travelling assembly.
- The clock pill is further detached still: "03:14:17" white pill at ≈x745–830, y1785–1810 (zoomed crop) — **≈183 px right of the rule centre (x605)** and a full row below the label. So the mid-scrub playhead is three separate floating elements (handle+rule, label, pill) that happen to move together, not one parented assembly. The pill itself is clean and legible at mid-scrub.

## 5. AgentLiveStrip — legible, but flat panel text, not spatial

- Confirmed in both frames, inside the window panel: "AGENT — LIVE" + two trace rows. Done: "7. 03:21:30 VERIFIED — FIX VERIFIED — CHECKOUT RECOVERING 03:21." / "8. 03:21:30 CONCLUDED — Investigation complete." Mid: steps 2–3. Fully legible at 2× zoom; readable at full-frame size.
- **It does not sit in the room.** It is 2D text on the same flat plane as the rest of the window panel. It adds zero depth and reinforces the room's central spatial problem: the "room" is a flat dashboard pasted in front of a stock living-room photograph. Legibility gain (trace above the fold — real and welcome), spatial gain **nil**. Net for Spatial: neutral.

## 6. Rest pill / garbled strip — pill time clean, strip STILL garbled

- The "03:21:30" in the rest strip is **clean and legible** (tight 3× crop, x1400–2120, y1700–1800). The double-print is gone from the time itself.
- **But the strip carrying it is still garbled.** The same crop shows the #2 and #3 card texts **double-printed over each other** in the strip body: "#2 Database connection pool exhausted" superimposed on "#3 Bad deploy v2.14.3", with "✓0·✕0" / "✓1·✕4" lines overlapping — unreadable. The Loop 7 strip fix did not land visually.
- Explicitly on the brief's question: the red square does **not** obscure the strip — the strip (x1400+) is fully visible and verifiably still garbled. The square instead obscures the **centre chip** below the ribbon (§1): the small white chip at ≈x1030–1140, y1690–1730 is half-covered by the square, its text unreadable. So the strip fix is verifiable — and it failed — while a *different* region lost legibility to the square.

## 7. FAULT, ticks, nodes — held, with one new occlusion

- **FAULT:** white-on-red on the ribbon face, both frames — confirmed, reads clearly (zoomed crop). The disc sits immediately left of it, which slightly degrades it: the eye reads "grey target + FAULT" as one unit.
- **Ticks:** left "03:12" in-frame and legible in both frames (done crop x100–560: clean). Right "03:21:30" fully legible at mid-scrub — but **occluded by the handle at rest** (only "03:" visible, §2). So "both ticks in-frame" is true at mid, false at rest.
- **Nodes:** all six chips visible in both frames — pay-gw, checkout, inventory (left/centre), auth, db, shipping (right). Tie stagger reads: pay-gw above, checkout below-left, joined by a thin black leader line (mid crop). Hollow never-flipped nodes (auth/db/shipping, white chips with green outline) are visible; at full-frame size they are small (~40 px tall) but readable at zoom.
- **Zone divider:** still an unlabelled black slash at the red→green boundary (x≈1768–1782). Unchanged.
- **Walkable time axis? No.** The ribbon is a flat bar: constant height across the whole frame, no vanishing point, no floor contact, floating across the sofa with a visible gap. Its only depth cues are a bevelled left end and the black rule's descent. The nodes hang below it as flat chips; the floor cards (§9) are screen-parallel billboards. It reads as a timeline *graphic* pasted across a room photo, not as a time axis you could walk.

## 8. Envelopment — none; backdrop still stock

- **No content outside the frontal cone.** Everything — panel, ribbon, nodes, floor cards, strip — sits on the frontal plane. The side walls, curtains, lamp, plant and shelves at the frame edges are empty backdrop.
- **Backdrop is the stock living room, unchanged.** Nothing in it is incident-specific: no logs, alerts, service map, or on-call paraphernalia on any wall or surface. The room could be any living room; the incident lives entirely in the floating panel. This is unchanged from Build 14 and is the core blocker for Spatial 9 (see §10).

## 9. Word count — NOT supported by the frames

The tests assert 51 words mid-scrub / 49 at verified rest. The frames contradict the "no clipped text, no overflow" premise in at least four places, so I **cannot verify the counts from stills** and the counts are not credible as frame facts:

1. **Done:** the #1 card's bottom evidence line is cut at the panel's bottom edge (only a sliver of "✓…" visible below the red bar).
2. **Mid:** both floor cards' bottom evidence lines are clipped mid-glyph at the card bottoms ("pool drill error…" / "deploy failed at clear…" cut off; 2× crop x100–2120, y1850–2050).
3. **Done:** right tick "03:21:30" occluded by the handle (§2); centre chip text occluded by the red square (§1).
4. **Done:** rest strip text double-printed/overlapping (§6) — words present twice in the same pixels cannot be counted once.
5. The floor cards are also badly composed spatially: very wide, mostly empty white space, with screen-parallel text that is not foreshortened to the floor plane — they read as banners, not floor objects.

Exact word counts are not determinable from stills; what is determinable is that clipped/occluded/double-printed text is present in both frames.

## 10. Smooth scrub — explicitly NOT verifiable from stills

Two stills cannot establish a glide. Nothing in `b15-mid.png` / `b15-done.png` proves or disproves smooth scrubbing; the smooth-scrub driver remains unverified. This needs video. (The mid and done frames do show the playhead at two different positions, which is consistent with travel but proves nothing about smoothness.)

---

## Spatial 9/10 achievability — CONFIRMED: not achievable on this architecture

Loop 6 held that 9 is not achievable and 8 is reachable, with 8 turning on legibility (disc removed or parented, box on the ribbon and in-frame at the right end, rest pill un-garbled). Build 15:

- **8 NOT reached.** Only one of the three legibility conditions is met: the handle is on the ribbon and in-frame at rest (§2). The disc is **not** removed or parented (§1 — it is still there, and now has a red-square companion). The rest pill/strip is **not** un-garbled (§6 — time clean, strip body still double-printed). Two of three conditions fail, and two *new* legibility defects appeared (square occluding a chip; handle occluding the right tick).
- **9 remains not achievable, and I confirm Loop 6's verdict with fresh evidence.** 9 needs envelopment + an incident-specific backdrop. Build 15 has neither: zero content outside the frontal cone (§8), a stock living room with nothing incident-specific, a flat bar for a ribbon (§7), screen-parallel floor billboards (§9), and a playhead whose three parts (handle/rule, label, pill) still do not travel as one assembly (§§3–4). None of those is a legibility fix; all of them need a rebuilt room — a different camera/space treatment, a backdrop that belongs to the incident, true floor-plane perspective, and a parented playhead. No Build 15 change moves toward any of them.
- **Ceiling on this architecture stays 8** (reachable only once the disc is actually gone, the strip is clean, and the right tick survives the handle's arrival).

## What would move Spatial (highest leverage, spatial only)

1. **Remove the disc properly — do not patch over it.** The cover-box approach failed by ~72 px and created a worse artefact. Either re-seat the ribbon so it does not cross the sofa button, or suppress the button at its source (different camera angle / backdrop). A second patch box risks a third artefact.
2. **Parent the playhead into one travelling assembly:** handle + rule + cursor label + clock pill sharing one x with fixed offsets, so the label and pill visibly ride the rule instead of floating 49–183 px away on the sofa/floor.
3. **Give the handle a parking bay at the right end** so it does not eat the "03:21:30" tick — inset the ribbon end or dock the handle short of the tick.
4. **Clean the rest strip** (single-printed #2/#3 text) — the time is already clean; the body is not.
5. **For 9 (architectural):** envelopment + incident-specific backdrop + floor-plane perspective on the floor cards. None of these is a Loop 8 patch; they are a room rebuild, and should be weighed against the prize against that cost.

## Carried scores (for the coordinator's total)

- **Innovation 8 (carried):** the ribbon concept is unchanged by Build 15; no new idea is in the frames. No evidence to move it.
- **Technical 8 (carried, with a flag for the technical judge):** the harness-asserted 0 px handle/rule split holds live (§3), which supports 8 — but the cover box missing by ~72 px and the strip still garbled despite its fix are live-vs-claim gaps the technical judge should weigh. I do not move the score; I flag the evidence.
- **Polish 7 (carried):** the handle/rule fix and in-frame handle argue up; the new red square, the occluded tick, and the still-garbled strip argue down. Net hold.

**Total: 30/40 by composition — flat vs Loop 6.**
