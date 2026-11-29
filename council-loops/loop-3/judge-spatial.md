# Loop 3 re-score — Spatial judge (independent)

**Build scored:** Build 7 (fix round), APK md5 `70794550e74841b426c62c30d077b151`, 13,140,964 bytes, claimed 98/98 tests.
**Baseline (Loop 2):** Innovation 7–8, Spatial 4 (unanimous, FLAT — binding constraint), Technical 8, Polish 7, total 26–27/40.
**Target:** v2 concepts 04 (arc), 05 (minimum immersion), 06 (ending). v3 icon-led batch set aside, per brief.
**Judge lens:** Spatial Experience Design (primary); all four criteria scored.

## Headline finding (read first)

Build 7 is a genuine Wave 3 implementation and Spatial rises off the Loop 2 floor — but **Fix 3's headline claim does not survive geometry**. My independent projection (using the fix note's own measurements: 2160×2158 screenshot, window x 273–1929 / y 613–1544, camera centre (1100, 1095), focal ≈1468 px, eye ≈ window-centre height ≈1.4 m, window plane z −1.5 m) shows the middle four service chips — checkout, inventory, auth, db — project to screen x ≈ 513–1687, y ≈ 1462–1481, i.e. **inside the window rectangle and behind the window plane**. They are occluded by the window, not "readable in one sweep". Only pay-gw and shipping (outer two, ≈ px 199 / 2001 — matching the note's own measurements) sit in the visible side strips. The note measured only the outer two chips and asserted the rest. The same projection shows the rail's middle and the scrub marker's mid-travel also pass behind the window (rail y 0.85 m at z −2.2 m projects to screen y ≈ 1462, centre x). This is a derived finding, not a live screenshot — live verification could still surprise me (e.g. if the window renders translucent enough to read through, or the eye height differs) — but the margin is ~0.13 m of world height at the services' depth, and the note's own Build 6 account treats the window as occluding, so I score it as a real defect pending live disproof, not as a nitpick.

## Scores

### Innovation & Creativity — 7/10 (Loop 2: 7–8)
The concept is unchanged and still strong: 200 log lines collapse into a room that *is* the triage, the wavefront slab makes time a physical sweep, grab-to-interrogate and pull-the-pin (L055) are interactions that only make sense as objects in space, and the collapse-as-process staging is a genuinely original beat. But Build 7 adds no new creative move — it is a fix round (summaries, state words, tap hooks) — and the concept's boldest spatial gesture, the eye-level flanking arc of v2 04, was abandoned rather than solved. That is an engineering necessity, not a creative failure, but it is still a retreat from the idea as drawn. No deduction for the idea itself; no credit for new invention either.

### Spatial Experience Design — 6/10 (Loop 2: 4)
This is the criterion that moves, and the move is real but capped by two things: a compromise and a bug.

What genuinely works in principle: Build 6/7 is a real Stage + ECS space, not a flat panel. There is a depth gradient with meaning — window/verdict nearest (z −1.5 m), C2/C3 a step behind (z −1.9 m, scales 0.85/0.70), grabbed cause pulled nearer and larger (z −1.6 m, scale 1.0), rejected causes receding (z −2.3 m, scale 0.6), collapse far (z −2.6/−3.0 m), wavefront slab sweeping z −1.2 → −3.4 m. Grab re-arranges the room in depth and scale, which is the correct spatial vocabulary, and the scrub is a real spatial moment (the fault spreads through the room as you move). The lower fan itself is geometrically sound: C2/C3 at (±0.85, 0.62, −1.90) project to screen y ≈ 1698, below the window's bottom edge (1544) and inside the frame, and the verify (0, 0.55, −2.0) and collapse (0, 0.38, −2.6) panels clear the window the same way. The FOV reasoning checks out exactly (half-FOV 36.3°, window occludes central ±29.4°, side strips only ~6.9° wide, rail ±1.9 m at 40.8° was off-frame, ±1.45 m at 33.4° is in-frame; both arc/service circle checks verify).

What caps it: **(1) The lower fan is a compromise, not the v2 04 arc.** In v2 04 all three cause cards sit at eye level on one horizontal arc, C1 largest centre, C2/C3 flanking it — a curved wall of judgement you stand inside. In Build 7 the verdict sits above and the alternatives sit below it: a stacked hierarchy, a dashboard with a lower row, not an arc surrounding the user. It preserves one-eye-sweep readability (in principle), and the note is honest that it is "preserved in spirit", but spirit is doing heavy lifting — the spatial gesture changed from *flanking* to *stacking*. **(2) The services row fails its own brief** (see headline finding): four of six chips appear to sit behind the window. A core v2 04 element — six chips with name + dot + state word in one sweep — is not delivered. **(3) No envelopment.** Everything lives in the frontal ±36° cone; there is nothing to the sides or behind, no reason to turn your head, and the depth range that matters perceptually is compressed (the salient step, window → C2/C3, is 0.4 m). **(4) Minimum immersion is unproven live.** Mixed is sound in principle (see Technical), but whether the emulator actually shows the room under Mixed is unverified, and the room is half the spatial score. A 6 reflects a real 3D room with real depth behaviour, honestly above the flat-build ceiling of ~5 — but a room whose arc is a workaround and whose service row is (on current evidence) hidden cannot score higher.

### Technical Implementation — 8/10 (Loop 2: 8)
Careful, verifiable engineering. The APK I checked matches the claimed md5 and byte size exactly. The patch (read in full) contains every claimed change at the claimed values: lower-fan arc positions, service slots, rail ±1.45 m, centred frontier label, verify/collapse/top-mirror positions, `StageStyle.Mixed` at both open sites, bundle-true summaries, all-six state words, and the semantics/testTag/logged-bounds tap hooks (a thorough unblock of the interaction testing that was stuck in Build 6). The geometry the team asserts checks out: both arc-circle claims verify arithmetically, the FOV numbers reproduce exactly, and the word budget holds (49/50/49 ≤ 51) with summaries correctly dropped on receded mirrors. Frozen files untouched; `StageStyle.Mixed` is the right fix in principle for the black-background root cause (see below). Deductions: the services placement error is a technical miss of the exact class unit tests cannot catch (tests assert the intended values, not screen-space visibility — no projection/occlusion assertion exists), and the SDK doc wording for `StageStyle` was not independently confirmable by me from the public web in this session (plausible and consistent with the `SeeThrough needsPass=false` logcat evidence, but the quote itself is unverified). The 98/98 test run was not re-run by me (no Mac access). Holds at 8: strong scaffolding, one real placement bug.

### Polish & Presentation — 7/10 (Loop 2: 7)
The presentation design on paper is strong and faithful to v2: icon-led throughout, word budget held, cause-mirror summaries are near-verbatim log fragments (verified in the patch and its new test — no invented text), all six service chips carry state words, and the SDK's lack of true backdrop blur is reported honestly rather than faked. But there is **no live visual evidence for Build 7 at all** — no screenshot, no recording. Polish cannot be scored above the last seen frame, and the last seen frame (Build 6) had a black background and slivers for C2/C3. Two further deviations from v2 06 in the ending frame: Build 7 parks the dimmed C2/C3 side by side lower-right, where v2 06 stacks them on the right at eye level; and the "error rate 61% → 9% in 90s" line is deliberately kept out of the room verify mirror (it lives in the window's fix panel) — defensible for the word budget, but the v2 06 centre panel is text-richer than what the room now shows. Holds at 7 pending a live look.

## Total — 28/40 (Loop 2: 26–27/40)

| Criterion | Loop 2 | Loop 3 (Build 7) |
|---|---|---|
| Innovation & Creativity | 7–8 | 7 |
| Spatial Experience Design | 4 | 6 |
| Technical Implementation | 8 | 8 |
| Polish & Presentation | 7 | 7 |
| **Total** | **26–27** | **28** |

A modest gain, driven entirely by Spatial 4 → 6. The Wave 3 implementation is real; it does not yet deliver the room it promises.

## Is 9/10 achievable, and what would it take?

- **Innovation — yes, narrowly.** The concept is already near the bar. What is missing is one more inventive move that only works in 3D — e.g. the room itself responding to the verdict (services physically re-ordering around the grabbed cause, or the wavefront leaving a visible "scar" on the timeline). As built, the idea is strong but static in its novelty; nothing in Build 7 extends it.
- **Spatial — not yet; ceiling after fixes is 7–8.** Three things are needed, in order: (1) the services row actually visible (see below); (2) a genuine arc or an honest alternative to it — either a narrower/shorter window that frees eye-level flanks, or C2/C3 placed in the ~7° side strips at reduced scale, rather than stacked below; (3) live proof the room shows under Mixed, plus at least one element outside the frontal cone so the room is inhabited rather than faced. 9/10 would additionally need envelopment (content that rewards turning) — a bigger redesign.
- **Technical — yes.** Close the live-verification loop (screenshots proving every claimed-visible panel), and add the missing test class: project every placement to screen space in unit tests and assert in-frame and not-occluded-by-window. That single test would have caught the services bug before build. Then 9 is reachable.
- **Polish — yes.** Needs live screenshots showing the v2 look landed (room visible, translucent glass over a real room, all panels legible in one frame) and the ending frame matching v2 06's arrangement. Until a live frame exists, polish is capped at 7 regardless of code quality.

## Single most important thing (moves the lowest score)

**Fix the services row occlusion — verify live whether checkout/inventory/auth/db are hidden behind the window, and if so move the row below the window's bottom edge.** On the note's own geometry the row needs y ≲ 0.70 m at z ≈ −2.0 m (the occlusion boundary there is y ≈ 0.77 m; the row sits at 0.90 m). That is a one-line placement change per slot, it unblocks the v2 04 "six chips in one sweep" element, and it is the difference between Spatial 6 and 7. While there, apply the same projection check to the rail (its middle and the scrub marker's mid-travel sit behind the window at y 0.85 m) — the timeline's centre should not disappear mid-scrub.

## What I verified vs what is still unverified

**Verified by me (code / files / arithmetic, this session):**
- APK `war-room-fix-debug.apk` exists in `council-loops/loop-3/`, md5 `70794550e74841b426c62c30d077b151`, 13,140,964 bytes — matches the fix note exactly.
- Patch `wr7_patch.py` read in full: all claimed positions are actually in it — arc no-grab (±0.85, 0.62, −1.90), grabbed decoy (±0.55, 0.70, −1.60), recede (±1.15, 0.55, −2.30), verify (0, 0.55, −2.00), collapse (0, 0.38, −2.60) / verified (0, 0.30, −3.00), dimmed top (−1.15, 0.50, −2.40), dimmed others (1.05/1.45, 0.42, −2.60), services (±1.35/±0.80/±0.27, y 0.9), rail labels/marker ±1.45 m, frontier label x 0, `StageStyle.Mixed` at both open sites, summaries, all-six state words, tap hooks.
- FOV arithmetic reproduces exactly: half-FOV 36.3°, window half-angle 29.4°, side strips ~6.9°, rail ±1.9 m = 40.8° (off-frame), ±1.45 m = 33.4° (in-frame).
- Circle checks verify: arc centre (0, −2.60 m) r 1.10 m; services centre (0, −4.97 m) r 3.08 m.
- Projection (note's own numbers): C2/C3, verify, collapse project below the window and in-frame; outer services at ≈ px 199/2001 match the note; middle four services and the rail centre project inside the window rect and behind the window plane.
- v2 images viewed: 01-the-scrub, 04-the-arc, 05-minimum-immersion, 06-the-ending. (02-the-grab-expanded and 03-pull-the-pin not viewed; grab/pull-the-pin judged from patch + notes.)
- v2 04 confirms the brief's framing: C2/C3 at eye level flanking C1; Build 7's below-window fan is a departure from that framing, not a realisation of it.

**NOT verified (explicitly unverified — no credit taken):**
- No live emulator run or screenshot of Build 7 exists yet. Room visible under Mixed, actual legibility, actual panel widths and edge margins, and the services occlusion finding itself are all pending live confirmation by the parent.
- The `StageStyle` SDK wording ("Full … video passthrough will be turned off" / "Mixed … with video passthrough") could not be independently confirmed from the public PICO docs by web search in this session. The fix is sound in principle — *if* Full disables passthrough, Mixed is the correct remedy, and it is consistent with the Build 6 logcat evidence (`SeeThrough needsPass=false`) — but the quoted doc text is taken on trust, and whether the emulator's simulated living room actually reaches a Stage under Mixed is unknown until live check.
- 98/98 tests not re-run by me (no Mac access from this session); the patch's test edits are consistent with the claimed values (word counts 49/50/49, placements, summary fragments).
- Cause-mirror physical widths are not stated in the patch or notes, so C2/C3 outer-edge margins are estimated, not measured.
