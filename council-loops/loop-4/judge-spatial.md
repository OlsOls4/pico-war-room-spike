# Loop 4 re-score — Spatial judge (independent, fresh)

**Build scored:** Build 7 (fix round), APK md5 `70794550e74841b426c62c30d077b151`, 13,140,964 bytes, claimed 98/98 tests.
**Baseline (Loop 3):** Innovation 7, Spatial 6, Technical 8, Polish 7, total 28/40.
**Target:** v2 concepts 04 (arc), 05 (minimum immersion), 06 (ending). v3 icon-led batch set aside, per brief.
**Judge lens:** Spatial Experience Design (primary); all four criteria scored.
**Evidence base:** the live Build 7 screenshot `~/workspace/pico-mac/b7-panel.png` (2160×2158, 29 Nov ~18:24), examined at native resolution with pixel measurement — not the brief's description of it — plus the source in `spike-build/war-room/` (`WarRoomRoom.kt`, `RoomUiState.kt`, `TimeAxis.kt`, `RoomState.kt`, `WarRoomPanel.kt`).

## Headline finding (read first)

**The Loop 3 spatial judge's headline finding is WRONG, and the live screenshot disproves it — but the disproof is not the whole story.**

Loop 3 (from geometry alone, no live frame) claimed the middle four service chips — checkout, inventory, auth, db — project inside the window rectangle and are occluded by the window. I measured the live frame pixel by pixel. All six chips are present and outside the window:

| chip | slot (x, z) | measured screen box (px, 2160×2158 frame) |
|---|---|---|
| pay-gw | (−1.35, −2.20) | x ≈ 177–260, y ≈ 1555–1590 — left of the window's bottom-left corner |
| checkout | (−0.80, −2.00) | x 475–551, y 1612–1651 — below the window |
| inventory | (−0.27, −1.90) | x 852–934, y 1645–1686 — below the window |
| auth | (+0.27, −1.90) | x 1289–1343, y 1645–1686 — below the window |
| db | (+0.80, −2.00) | x 1674–1713, y 1612–1651 — below the window |
| shipping | (+1.35, −2.20) | x ≈ 1910–2027, y ≈ 1555–1590 — right of the window's bottom-right corner |

Window bottom edge is at screen y ≈ 1592 (measured: cream → grey at y 1595 in three columns). The inner four chips sit 20–95 px below it; the outer two sit beside the window's rounded bottom corners, 30–40 px higher than the inner four (they are farther, z −2.20 vs −1.90, so they project higher — exactly as a pinhole model predicts). Loop 3's projection model was wrong by ~150–190 px vertically: it used focal ≈ 1468 px (25.6 px/deg vertical) and eye ≈ 1.4 m, predicting the row at y ≈ 1462–1481. My empirical calibration from known anchors in this frame — C2/C3 card centres (±0.85, 0.62, −1.90) at screen y ≈ 1890, rail marker (1.45, 0.85, −2.20) at ≈ (2070, 1612), window centre y ≈ 1078 — gives horizon ≈ y 1138 and ≈ 33.7 px/deg vertical, ≈ 27.6 px/deg horizontal. On that calibration the row lands where the pixels say it lands. Loop 3's caveat ("a derived finding, not a live screenshot — live verification could still surprise me") was the right hedge; the surprise arrived. **The services-row fix that Loop 3 recommended (move the row to y ≲ 0.70 m) was correctly cancelled — the row does not need moving.**

**But the live frame also reveals three defects Loop 3 could not see, and they are the reason Spatial does not jump further:**

1. **C2 and C3's summary lines are half-clipped by their own cards' bottom edges.** Both cause cards are ~88 px tall in frame (C2: x 40–839, y 1841–1928; C3: x 1370–2159, y 1846–1923). The last line — "pool 38/40 in use · connection wait 850ms" (C2) and "deploy finished clean · health checks 3/3 passing" (C3) — is sliced through the middle of its glyphs by the card's bottom edge. Only the tops of the letters render. The content overflows the attachment's height. Title, %, bar and tally are fully readable; the summary (the v2 04 "bundle-true" line) is not.
2. **The collapse mirror is an illegible speck.** The collapse panel at (0, 0.38, −2.6) renders as a 74×16 px pill at (1061–1134, 1768–1783) — icons + numbers ~8 px tall, unreadable. The 64/119/9/8 accounting survives only because the window's own collapse bar shows it legibly. The room mirror adds nothing a viewer can read.
3. **The timeline does not read spatially at rest.** The rail end labels "03:12" / "03:21:30" at (±1.45, 0.85, −2.2) are nowhere in the frame — I checked both predicted positions at 3× zoom: floorboards and sofa, no text. The rail track itself renders as a wide grey bar (y ≈ 1595–1625, x ≈ 170–2000; its #8A8474 top face), the scrub marker is a red wedge at the right end (x 2011–2132, y 1575–1650), but without its labels the wedge reads as an unexplained red block. And the wavefront slab is invisible in this resting frame: at scrub 03:21:30, crossed = 3/6, so `positionFraction` = 0.5 and the slab sits at (0, 1.1, −2.3), which projects to ≈ (430–1730, 1388) — squarely inside the window rectangle, behind the window plane. The frontier label ("all recovered", same anchor) is behind the window too. The slab is only visible near scrub start (z → −1.2), i.e. before the fault — the signature spatial moment is hidden in the end state the video rests on.

So: the row Loop 3 thought was missing is present; the text Loop 3 thought was readable is clipped; the timeline Loop 3 thought was in-frame is labelless. Net movement is +1 on Spatial, not more.

## Scores

### Innovation & Creativity — 7/10 (Loop 3: 7)
Unchanged, and nothing in this loop changes it. The concept is still strong: 200 log lines collapse into a room that *is* the triage, the wavefront makes time a physical sweep, grab-to-interrogate and pull-the-pin are interactions that only make sense as objects in space, and collapse-as-process is a genuinely original beat. But Build 7 is a fix round — it adds no new creative move — and the boldest spatial gesture of v2 04 (the eye-level flanking arc) remains abandoned rather than solved. No deduction for the idea; no credit for new invention.

### Spatial Experience Design — 7/10 (Loop 3: 6)
The move is real and it is earned by the live frame, not by argument.

What genuinely works, now seen live rather than derived: Build 7 is a real Stage + ECS space. The room **is** visible under `StageStyle.Mixed` — the emulator's simulated living room (curtains, floor lamp, sofa, shelves, plant, wood floor, ceiling) reads clearly around the window; the black-background bug is fixed, confirmed by my own eyes on the screenshot. All six service chips are in-frame and name-legible in one eye-sweep, spread across the full width with the outer two tucked beside the window corners — the v2 04 "six in one sweep" element is delivered, in a lower register than drawn but delivered. C2/C3 are readable in one sweep in the lower fan (rank, title, %, tally all legible; C2 fully in-frame, C3's card runs ~10 px off the right edge — only its rounded corner is cut, content intact). The depth vocabulary exists in code and is coherent: window nearest, C2/C3 a step behind (z −1.9, scales 0.85/0.70), grabbed cause nearer/larger (z −1.6, scale 1.0), rejected receding (z −2.3, scale 0.6), collapse far (z −2.6), slab sweeping z −1.2 → −3.4.

What caps it at 7: **(1) The lower fan is still a stacked dashboard, not the v2 04 arc.** C2/C3 sit at identical depth (z −1.90) and height (y 0.62), side by side below the verdict — a lower row, not a fan in depth and not flanking at eye level. The services "arc" has a depth range of 0.3 m over 2.7 m of width — nearly flat. **(2) The legibility defects above are in the hero frame.** Clipped summaries on both cause cards, an unreadable collapse speck, invisible rail labels, an invisible wavefront at rest. Each is small; together they mean the room's secondary surfaces don't survive a viewer's first look. **(3) Still no envelopment.** Everything lives in the frontal cone; nothing at the sides or behind, no reason to turn your head, and the room itself is the emulator's stock living room — a backdrop, not an incident room. Minimum immersion (v2 05) is achieved in the narrow sense (the real room shows through) and not in the sense Olly asked for ("the room must feel like a real 3D incident room, not a flat panel"). A 7 reflects a real 3D room with its main elements present and readable, honestly above the flat-build ceiling of ~5 and above Loop 3's 6 — but a room whose text clips, whose timeline is labelless, and which you never need to turn inside cannot score higher.

### Technical Implementation — 8/10 (Loop 3: 8)
Holds. Verified this session: APK md5 `70794550e74841b426c62c30d077b151` and 13,140,964 bytes match the claim exactly; 98 `@Test` annotations counted across the 8 test files (9+6+14+19+9+24+8+9 = 98), matching the claimed 98/98 count; `StageStyle.Mixed` at both open sites in `WarRoomPanel.kt`; root top padding `80.dp` still in place (lines 116–119); service slots, cause fan positions, rail labels/marker ±1.45 m, collapse (0, 0.38, −2.6), verify (0, 0.55, −2.0) and slab/rail constants all present in `RoomUiState.kt`/`WarRoomRoom.kt` at the claimed values; `wavefrontAt` derives `positionFraction` = crossed/causalOrder (3/6 = 0.5 here → slab z −2.3, behind the window — the code and the screenshot agree). Deductions: the missing test class Loop 3 called for — project every placement to screen space and assert in-frame, not occluded, text not clipped — is still absent, and the defects it would have caught are now real and visible (clipped summaries, off-frame card edge, invisible rail labels; the occlusion it was built to catch turned out to be a false alarm, but the class of bug is vindicated). The tap hook still does not work as claimed (uiautomator shows only "all recovered", WarRoomTap log empty — per the brief; I did not re-verify logcat myself). The 98/98 pass itself was not re-run by me (no Mac access from this session).

### Polish & Presentation — 7/10 (Loop 3: 7)
Holds, now grounded in a live frame instead of pending one. The window — the main presentation surface — is excellent: headline, collapse bar, time axis, C1 card with evidence line, GRAB/REJECT all clean and legible, icon-led, word budget honoured. The room's glass panels look right (frosted paper over a real room reads well). But the room surfaces carry three visible flaws in the very frame the video will show: clipped summary text on both C2/C3 cards, the collapse speck, and the unexplained red wedge at the right edge (the rail marker with no label). The ending frame (v2 06) is still code-only: it needs grab + APPLY FIX, which cannot be demonstrated on this emulator (adb tap does not register — an emulator limitation, judged as such, not an app bug), so the "FIX VERIFIED" beat remains unverified live, same as Loop 3. Polish stays at 7 until a live frame shows the room's text clean and the ending reachable.

## Total — 29/40 (Loop 3: 28/40)

| Criterion | Loop 3 | Loop 4 (Build 7, live frame) |
|---|---|---|
| Innovation & Creativity | 7 | 7 |
| Spatial Experience Design | 6 | 7 |
| Technical Implementation | 8 | 8 |
| Polish & Presentation | 7 | 7 |
| **Total** | **28** | **29** |

One point of movement, all of it Spatial, all of it from the live disproof of the occlusion finding — partly given back by the legibility defects the same frame exposes.

## Is 9/10 achievable, and what would it take?

- **Innovation — yes, narrowly.** Same as Loop 3: one more inventive move that only works in 3D — e.g. the room itself responding to the verdict (services physically re-ordering around the grabbed cause, or the wavefront leaving a visible "scar" on the timeline). As built, the idea is strong but static in its novelty.
- **Spatial — not yet; ceiling after legibility fixes is 8.** Three things, in order: (1) the legibility pass below (clipped summaries, collapse size, rail labels, wavefront-at-rest) — that is worth +1; (2) a genuine arc or an honest alternative — a narrower/shorter window freeing eye-level flanks, or C2/C3 in the ~7° side strips at reduced scale, rather than stacked below; (3) at least one element outside the frontal cone so the room is inhabited rather than faced. 9/10 additionally needs envelopment (content that rewards turning the head) — a bigger redesign than a placement tweak, and the stock living-room backdrop would need to become incident-specific for the room to feel like an incident room rather than a dashboard in a lounge.
- **Technical — yes.** Add the missing test class: project every placement to screen space in unit tests and assert in-frame, not occluded by the window, and text not clipped — the clipped summaries and invisible rail labels are exactly what it would have caught. Fix or replace the tap hook with an in-app debug trigger so grab/fix/pull-the-pin can be demonstrated on the emulator. Then 9 is reachable.
- **Polish — yes.** Needs the legibility pass verified live in a fresh screenshot, plus the ending frame demonstrated (which needs the interaction route fixed first). Until a live frame shows clean room text and the v2 06 ending, polish is capped at 7–8 regardless of code quality.

## Single most important thing (moves the lowest scores)

**Do the room legibility pass — one layout-values change, three visible defects fixed.** (a) Give the cause-mirror attachments enough height (or drop the summary to a shorter fragment) so the C2/C3 summary line is not sliced by the card's bottom edge; (b) enlarge the collapse mirror to a readable size (it is 74×16 px; it needs to be several times that, or move the accounting into the rail as labelled text); (c) make the rail end labels actually render — bigger, higher-contrast, and offset from the rail band so they are not swallowed by it — and park the wavefront slab (or a visible remnant of it) below the window at the end state so the resting frame shows the sweep's result. This is cheap, it is all in placement/font values, it fixes what a judge will literally see in the video's hero frame, and it is worth +1 Spatial and +1 Polish. Envelopment is the bigger prize but it is a redesign; this is the next move.

## What I verified vs what is still unverified

**Verified by me (code / files / arithmetic / screenshot, this session):**
- APK `war-room-fix-debug.apk` in `council-loops/loop-3/`: md5 `70794550e74841b426c62c30d077b151`, 13,140,964 bytes — matches the claim exactly.
- Screenshot `~/workspace/pico-mac/b7-panel.png` (2160×2158) read at native resolution with pixel measurement: window x 257–1939, bottom edge y ≈ 1592; room visible under Mixed (curtains, lamp, sofa, shelves, plant, floor — not black); all six service chips present with measured boxes (see table above); C2 card x 40–839, y 1841–1928; C3 card x 1370–2159, y 1846–1923 (runs ~10 px off the right edge); collapse pill 74×16 px at (1061–1134, 1768–1783); rail grey bar y ≈ 1595–1625, x ≈ 170–2000; red rail marker x 2011–2132, y 1575–1650; rail end labels absent at both predicted positions (3× crops); no wavefront slab or frontier label visible in-frame.
- Pixel proof the Loop 3 occlusion finding is disproved: bright-blob and green-text scans plus native-resolution crops of both window-bottom corners show pay-gw (x ≈ 177–260, y ≈ 1555–1590) and shipping (x ≈ 1910–2027, y ≈ 1555–1590) fully visible beside the window corners, and the middle four below the window bottom edge. Empirical projection calibration from this frame: horizon ≈ y 1138, ≈ 33.7 px/deg vertical, ≈ 27.6 px/deg horizontal — Loop 3's model (focal ≈ 1468 px, 25.6 px/deg vertical) under-predicts the row's drop by ~150–190 px, which is why it placed the row inside the window.
- Code read in full/part: `RoomUiState.kt` (placements, wavefrontZ, rail ±1.45 m, collapse/verify positions, summaries, state words), `WarRoomRoom.kt` (StageStyle.Mixed via `WarRoomPanel.kt`, slab 2.0×0.06×0.6, rail 2.9×0.02×0.08, marker 0.12³, SLAB_Y 1.1, RAIL_Y 0.85, RAIL_Z −2.2), `TimeAxis.kt` (`positionFraction` = crossed/causalOrder = 3/6 = 0.5 at scrub 03:21:30 → slab z −2.3, behind the window — code and screenshot agree), `WarRoomPanel.kt` (top padding `80.dp`, lines 116–119).
- Test count: 98 `@Test` annotations across 8 test files (9+6+14+19+9+24+8+9) — the count matches the claimed 98/98.
- Loop 3 `judge-spatial.md` read for comparison; its projection and its own caveat are quoted accurately above.

**NOT verified (explicitly unverified — no credit taken):**
- The 98/98 test *pass* was not re-run by me (no Mac access from this session); only the annotation count was verified.
- Frozen files (`Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`, `Model.kt`, `Json.kt`, `incident-4815.json`) could not be diffed against a baseline: `spike-build/war-room/` is not a git repository in this VM. I read the behaviour-bearing parts and they match the described behaviour, but "unchanged" is unverified here.
- The interaction blocker (adb tap not registering, SELinux denial on `/dev/uinput`, tap hook not working) is taken from the brief; I did not inspect logcat or uiautomator output myself. The grab/fix/pull-the-pin beats and the v2 06 ending frame are therefore still unverified live — judged from code only.
- The wavefront slab's visibility mid-scrub (near z −1.2) was not observed — only its invisibility in the end-state frame. Whether it reads well while sweeping is unverified.
- The word budget (Loop 3: 49/50/49 ≤ 51) was not re-executed by me this loop; the counting code in `roomVisibleWords()` was read and matches the described logic.
- No emulator was started and no new screenshot taken (per the brief); all visual evidence is the single supplied `b7-panel.png` frame. Any behaviour outside this frame (staging animation, re-roll, verify animation) is unverified live.
