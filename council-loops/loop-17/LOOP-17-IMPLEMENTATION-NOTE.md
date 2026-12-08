# Loop 17 — Implementation Note (Build 25)

**Build:** Build 25 (second build of the loop — the first, md5 `d5bca49b…`, was
verified live and then revised in a fix round; the delivered clean APK is the
second, md5 `b65a314ae7e66142a15977a31382db90`).
**APK:** `war-room-build25-clean-debug.apk` (13,584,079 bytes).
**Tests:** 195/195, 0 skipped, 0 failures, 0 errors (Build 24 baseline 185/185).
**Verified live:** 30 Nov 2026 ~23:55, MacBook Pro (M1 Pro, 16GB, macOS 26.6.2),
PICO Emulator 6.2.1, AVD `SpaceProgram_Smoke`, device `emulator-5554`,
pid 6626 alive at mid and done, 0 FATALs. Glide clip `b25b-glide.mp4` (34 MB,
valid MP4, recorded in the foreground). Frames `b25b-mid.png` / `b25b-done.png`
(2160×2158) in `~/workspace/pico-mac/`.
**Loop 17 runs no re-score.** The parent verifies live itself and decides.

**Binding target:** Olly's revised spec from the original UI model
(30 Nov 2026 ~23:18), `council-loops/loop-17/REVISED-SPEC-2026-11-30.md`,
written against `council-loops/loop-16/RENDERING-CONSTRAINTS.md`, plus the
reference image `~/workspace/user/files/14547_7_3jj7.jpg`.
**Loop 16 judge reports carried:** Innovation 8.5, Spatial 8.0, Polish 7.5
(the Loop 16 re-score was cancelled; no Technical report, no synthesis).

---

## 1. Image vs text conflicts — resolutions (binding)

| Conflict | Governs | What was built |
|---|---|---|
| **Rail** | IMAGE (detached, floating left of the window) | A **3D ROOM ATTACHMENT** (like the timeline bar), NOT a second window and NOT the text's inset rail. 56dp wide in room units (Compose 112×680dp, icons 44dp, active Home in a solid #1C1C1E 80dp circle with white icon). The text's "inset" was the model's conservative answer to the window-placement constraint; a room attachment achieves the detached look without a second window. The inset fallback was NOT needed — the attachment placed cleanly. |
| **New Incident button** | TEXT (solid #1C1C1E, white text) | Solid #1C1C1E, white text. The image's white button does not distinguish the primary action. Measured 17.0:1 live. |
| **Sparkline bars** | TEXT (baseline #1C1C1E @28%, gradient spikes) | Baseline bars #1C1C1E @28% (constant, not height-scaled); spike bars (indices 4–5, the real fault-burst bars) vertical gradient #E8432E → #F59E0B. The image's light bars would be nearly invisible on a light card. |
| **Trace** | REAL content | 8 REAL rows with the real stage names (SENSE, PULLED, TESTED, SCRUBBED, TESTED, GRABBED, VERIFIED, CONCLUDED) and the real non-decreasing clocks (03:12:00, 03:13:58, 03:14:00×4, 03:21:30×2). The image's 6 rows and the text's APPLIED/MONITOR stage names do not exist in the run — no step renamed or dropped. Format per §4E. |
| **Fix Verified** | TEXT | "✓ Fix Verified · 03:21" (the text corrects the image's 02:21). |
| **Histogram** | REAL data | 19 REAL per-30s bars (the text says 22 — the model's count; the real data has 19). Spike bars = the real fault-burst bars (indices 4–5, 2 bars), gradient #E8432E → #F59E0B. |
| **Hero revision pill** | TEXT §4C — BUILT | "82.9 / 10.9 / 6.2 → 87.5 / 11.5 / 1.0", pre-agent #52525B, arrow + post-agent #1C1C1E, tnum, in the inset pill (#000000 @5%, 12dp radius). The image doesn't show it. It fills the hero's bottom. Data-driven via `revisionShares()` (pre-agent = `Scorer.scoreBundle(bundle)` with no exclusions; post-agent = the current ranking). |
| **Window** | TEXT (rectangular, 0dp) | Strictly rectangular, 0dp radius. The image's corners are the render's softness. |
| **Ring** | As specified (§4C) | 180dp, 14dp stroke, track #000000 @10%, gradient arc #E8432E → #F59E0B to 87.5%, "87.5%" 34sp Bold #1C1C1E over "Confidence" 13sp #52525B. |
| **Header** | As specified (§4B) | "200 lines → " 30sp Bold #1C1C1E + "3 causes" 30sp Bold gradient #C22014 → #CC4B14; subtitle 13sp #52525B tnum. |

---

## 2. Spec implementation (what was built)

**§1 Material.** Main window slab 1280×800dp, rectangular (0dp), fill #F7F8FA @80%
(0xCCF7F8FA), 1dp white @30% border, 1dp white @85% top highlight via drawBehind.
The outer drop shadow is NOT attempted (a window-level effect, not drawable from
inside the window's content). Root top padding **84dp** (never below dp(80f)).
Inner bento cards 20dp radius, fill #FFFFFF @66% (0xA8FFFFFF), 1dp vertical-gradient
border (white @90% top → black @8% bottom), 6dp black @6% shadow. Pre-baked
gradient textures on 3D room attachments are loaded from static files only (no
`TextureResource.create(Bitmap)` — unchanged from prior loops).

**§2 Text & contrast.** Single rule: dark charcoal ink on light glass; white ink
only on solid ≥85–100% dark/semantic fills. Primary #1C1C1E, secondary #52525B,
"3 causes" gradient #C22014 → #CC4B14, New Incident solid #1C1C1E (white text),
Reset light glass #FFFFFF @75% + 1dp #000000 @14% border + #1C1C1E text,
Verified badge solid Emerald #1E7E3E (white text), Live/Fault pill solid Signal
Red #D93A1E (white text), service pills light glass #FFFFFF @72% + #1E7E3E
checkmark + #1C1C1E text, canvas accents coral-to-amber #E8432E → #F59E0B.
**Two spec arithmetic errors found and handled by the build (contrast, not
opacity, governs):** the spec's 92% translucency drops the badge to 4.54:1
(below its own >5.1:1 claim; opaque is 5.11:1) and the • LIVE pill to 4.22:1
(below 4.5:1; opaque is 4.59:1). So the badge uses opaque `CheckGreen` and the
• LIVE pill uses opaque `SignalRed`. The Fault pill KEEPS its 92%
(`FaultRed92`) because it sits over dark wood, where it reads 5.03:1. Rule
applied: 92% only where the background is dark. The Grab/Run/Resume buttons
were also recolored: white on the old Coral #FF6B4A was 2.82:1 (below the 3:1
large-text floor) → now solid `RingGradientStart` #E8432E, white 3.98:1.

**§3 Layout budget (exact, verified by measurement).** Vertical 84 + 88 + 16 + 588
+ 24 = 800dp; horizontal 20 + 1236 content + 24 = 1280dp (the rail's 72dp freed
by moving it to a room attachment: 20 left pad + 1236 content + 24 right pad).
Bento columns 0.42f / 0.58f of the 1236dp content area (hero 492dp, right 656dp
after the 16dp gap). Right column: telemetry 216 + 16 gap + trace 356 = 588.
`fontFeatureSettings = "tnum"` on all numerics. The window measures 1676×1036px
live (x 257–1933, y 560–1596), i.e. 1.31 px/dp.

**§4A Rail (text version superseded — see §1).** Room attachment, 112×680dp,
white @58% + 1dp white @80% border, 5 icons 44dp #1C1C1E @75%, active Home in a
solid #1C1C1E 80dp circle with white icon. Display-only (adb tap does not
register on Stage panels); the pulse icon carries the agent-status dot
(signal red while the agent runs). The rail's pulse tap-to-pause is lost with
the move (pause/resume lives in the trace card buttons).

**§4B Header.** Fixed 88dp row. Reset 38dp capsule (light glass, #1C1C1E) +
10dp gap + New Incident 38dp capsule (solid #1C1C1E, white). Row 2,
right-aligned 8dp below: "✓ Fix Verified · 03:21" 28dp capsule, solid #1E7E3E,
white 12sp Medium tnum. Divider REMOVED (the spec has none); the `statusText`
line REMOVED (it would break the exact budget; the state is visible in the
cards/trace).

**§4C Hero card (492×588dp, 24dp padding).** Eyebrow FIX SELECTED (mid-state:
TOP CAUSE) 11sp SemiBold uppercase +0.08em tracking #52525B; headline "#1
Payment gateway timeout" 34sp Bold / 38sp line height #1C1C1E; fix metric
"error rate 61% → 9% in 90s" 15sp Medium #C22014 tnum 8dp below the headline
(just `fix.expectedEffect` — the "Fix: " prefix dropped per the spec's verbatim
metric); ring 180dp / 14dp stroke (see §1); bottom split footer with the
revision pill (see §1). Tally "✓ 48 · ✕ 2" (CheckGreen check, InkPrimary
numbers, "· ✕" InkSecondary). Evidence line InkPrimary monospace,
strikethrough/underline, alpha 0.55 when pulled. "Applying fix…" #52525B.
Release Grab / Reject = secondary style; Grab = solid #E8432E, white.

**§4D Telemetry card (656×216dp, 20dp padding).** Row 1: ○64 (#52525B ring),
●119 (#1E7E3E), ●9 (#E67E22), ●8 (#2563EB), 16sp SemiBold #1C1C1E tnum; right
Canvas sparkline, 19 real bars, baseline #1C1C1E @28%, spike bars (indices 4–5)
gradient #E8432E → #F59E0B. Row 2 (ONE row per §4D): clock 18sp SemiBold
#1C1C1E tnum | 8dp track (#000000 @10%) with horizontal gradient fill = the
live `scrubFraction` (data-driven, NOT the spec's fixed 50% — the image's 50%
is not the data's value) | "crossed 3 of 6" 13sp Medium #52525B tnum. Row 3:
three 32dp capsules (✓ pay-gw, ✓ checkout, ✓ inventory), #FFFFFF @72%,
#1E7E3E checkmarks, #1C1C1E 13sp Medium. The separate mini-scrubber Box was
removed (its content is row 2 now).

**§4E Agent trace card (656×356dp, 20dp padding).** Header "Agent" 17sp SemiBold
#1C1C1E + • LIVE 24dp capsule, opaque Signal Red, white 11sp Bold, on the
left; single 8dp #D93A1E status dot right. **Differentiator line under the
header (the chosen location): "Deterministic · no LLM · no cloud" 12sp
#52525B, always visible** — Loop 16 hid it in the footer, which is hidden
when the Stage opens; it appeared in no captured state. Buttons: Run
Investigation / Resume = solid #E8432E white; Pause / Stop = secondary style.
Trace rows: `traceRowText(step)` AnnotatedString — "[#]. [HH:MM:SS]"
#52525B tnum + "[STAGE]" #1C1C1E SemiBold + "— [summary]" #1C1C1E; 13sp,
28dp row pitch, maxLines 1, ellipsis. **Build 25b fix:** the pitch is pinned
by an explicit `height(28.dp)` on each row Text — the `lineHeight = 28.sp`
alone rendered a 23px pitch live (the PICO fork does not apply lineHeight to
a single-line Text's box height; the headline's multi-line 38sp did apply).
No text shadows anywhere in the panel (dark ink on light glass, white on
solid — neither needs the halo). `verticalScroll` is KEPT as a safety net only
(the main state fits exactly, scroll offset 0; it activates only in the
manual-reject transient state where rejected cards would otherwise clip below
the fixed 800dp window).

**§5 Room attachments.** Thumb **88dp** solid white disc + 1dp #000000 @18% ring
+ 8dp shadow, no text (was 44dp white @60% + white rim). Timeline bar ~36px
below the main window (measured: window bottom y1596, bar centre line y1694),
wider than the window (~1893px rendered); light translucent glass capsule
(#F7F8FA @80%, 1dp top specular border, soft drop shadow); endpoints 03:12
left / 03:21:30 right in #1C1C1E; scrubber track neutral #000000 @14% with
coral-to-amber fault gradient segment; thumb 88dp in room units (renders
44px / ~3.9% of frame height). **Filter row — Build 25b fix:** SIX separate
attachment panels, one per pill, evenly spaced across the bar (centres room x
−1.208, −0.725, −0.242, +0.242, +0.725, +1.208; screen ~300–1896), NOT one wide
Row — the single 2600dp Row rendered only ~650px live (1300dp rendered ~665px
in Build 24; doubling the dp changed nothing: the attachment caps a Row's
width at ~1300dp). Pills (✓ pay-gw, ✓ inventory, solid #D93A1E Fault, ✓ auth,
✓ db, ✓ shipping) with **40sp glyphs** (26sp rendered ~9px cap height live —
the spec's "~24–28sp → ≥14px" estimate does not reproduce at the room's
~0.49 px/dp font scale; 40sp gives ~15px cap height). Floor verdict mirrors
retained, light glass + dark ink. **Timeline pins (restored):** small frosted
discs (48dp, icon-only, no stem) on the timeline marking where each cause sits
in time, IN ADDITION to the filter row — 3 flipped at their flip-time x
(hanging just below the line, top at the line's bottom edge), 3 never-flipped
hollow in the right-end zone; the tied pin (checkout, same flip time as
pay-gw) drops 0.04m. `serviceNodePlacements()` / `faultChipPlacement()` stay
as model API only (unchanged).

**§6 Hands-free.** Zero interactive states (no hover/gaze/ripple/drag — the
emulator has no input attachment; the in-app agent drives it). Step cadence
≥250–350ms per step (ring sweep 350ms via `RING_SWEEP_MS`, stepped/eased
keyframes) so every beat reads at <30fps capture.

---

## 3. Loop 16 judge findings — fix list (all three judges)

| Judge finding | Status in Build 25 |
|---|---|
| **Legibility** — spec claims >10:1 primary / >5.5:1 secondary; measure rendered contrast directly | MEASURED live (direct pixels, §5 below). Headline 16.5:1, subtitle 5.7:1, trace rows 12.5–15.1:1 — the dark-on-light strategy clears its targets. Loop 16's white-on-glass measured 1.12–1.35:1 and its trace log 2.28:1; Build 25's trace log is ~13–15:1. |
| **Detach the rail for real** | DONE — room attachment, floating left of the window with room visible between. Measured: rail x 185–243, window left edge x 257 (14px of room between the rail's right edge and the window); rail centre y 1078 vs window centre y 1077 (1px). |
| **Thumb 88dp (~45px, ~3.9% of frame height); filter row ~2600dp, glyphs ≥14px** | Thumb 44×45px live, centre (2060, 1694) done. Filter row: six panels spanning 247–1951px (1704px, 88% of the ~1930px bar); Fault glyph 15px cap height (clears 14px). |
| **Pin the ring** (Loop 16 drifted 70px vertically mid→done) | PINNED — ring centre (816, 1350) in BOTH mid and done, drift 0px. The hero is a fixed 588dp column, so the ring cannot move. |
| **Restore "deterministic · no LLM · no cloud" visibly in the done state** | DONE — the differentiator line sits under the Agent header, visible in mid and done (measured 15.2:1). |
| **Restore a spatial pin for the causes on the time axis** | DONE — 6 timeline pins (5 visible live; shipping's pin is hidden behind the thumb / 03:21:30 tick at the right end in the done state). |
| **Sofa-disc tolerance** (keep the bar's centre-top edge free of labels/ticks/callouts) | No labels/ticks/callouts sit on the bar's centre-top edge. The room's own sofa tufting button (~28px disc at ~(1090, 1655), bottom ~1669) overlaps the bar's top edge in this boot — a per-session room feature, not a placed element; a clear-disc boot is still needed for the demo. |
| **Step cadence ≥250–350ms; zero interactive states** | Ring sweep 350ms; trace reveals, thumb advance and pill flips are stepped/eased; zero interactive states. |

---

## 4. Live verification (Build 25b, 30 Nov 2026 ~23:55)

**Boot geometry (this session).** Frame 2160×2158. Window x 257–1933, y 560–1596
(1676×1036px, 1.31 px/dp). Rail x 185–243, y 899–1257 (59×359px), centre
(214, 1078); window centre y 1077 — **centred within 1px** (the first Build 25
round measured the rail centred 140px below the window at NAV_RAIL_Y 1.44;
calibrated from the frame — bar y_room 0.726 → screen 1694, rail 1.44 → 1217:
26.4 px/degree, horizon screen y≈1248 — the window's centre is 6.48° above
the horizon → y_room 1.65; the fix round set NAV_RAIL_Y 1.65). Line y ~1694
(thumb centre); pill-bar light rows at x=1900 from y1684; bar spans roughly
y1655–1733 (78px). Disc (sofa tufting button) ~(1090, 1655), ~28px diameter,
bottom ~1669, overlapping the bar's top edge by ~29px in this boot. Thumb done
44×45px at (2060, 1694); mid thumb rides the playhead (at ~03:14:00 in the mid
frame, with the "wavefront: checkout" chip tethered). Filter pills: pay-gw
247–354, inventory 557–684, Fault 910–971 (red), auth 1222–1298, db 1552–1610,
shipping 1842–1951 — span 247–1951px. Pins: pay-gw + checkout (two discs at
x~530, y~1715 and ~1740 — the tied pin dropped), inventory (~1000), auth
(~1810), db (~1930); shipping hidden behind the thumb/tick. Ring centre
(816, 1350) mid and done (0px drift). Trace rows at 28dp pitch (37px):
1201, 1238, 1275, 1310, 1346, 1383, 1419, ~1456 — all 8 present, rows fill
the card (77px below row 8, vs ~180px before the pitch fix). Hero void 241px
(unchanged — see §6). No dead band: the bento fills the window to its bottom
edge (hero/trace card bottoms y~1595, window bottom y1596).

**States.** Mid (~15s): step 4 (SCRUBBED), clock 03:14:00, "crossed 2 of 6",
tally "✓ 0 · ✕ 0", Grab/Reject + Pause/Stop visible, 4 trace rows, ring
already 87.5% (revised after the L055 pull at step 2). Done (~35s): step 8
(CONCLUDED), clock 03:21:30, "crossed 3 of 6", tally "✓ 48 · ✕ 2", Fix
Verified badge, 8 trace rows, revision pill "82.9 / 10.9 / 6.2 → 87.5 / 11.5
/ 1.0". All 8 trace rows carry the real stages and non-decreasing clocks.
Fix line "error rate 61% → 9% in 90s" verbatim. Tally 64/119/9/8.

**Tests.** 195/195 on the Mac (185 Build 24 baseline − 10 Loop16Test +
14 Loop17Test + 6 net new Loop14Test contrast pins). Loop17Test pins: slab
0xCCF7F8FA, card 0xA8FFFFFF, budget 84+88+16+588+24=800, ring 180dp +
`RING_SWEEP_MS` 350 ≥250, thumb radius 0.044, six filter-pill placements
(evenly spaced, −1.208…+1.208, span 2.4167m, 40sp font), nav rail at
(−1.34, 1.65, RIBBON_Z), 6 pins (tied checkout exactly 0.04m lower, every
pin bottom ≥0.6225, `stemHeight` 0), revision shares ([82.9,10.9,6.2] both
sides at rest; after `excludeLine("L055")` post = [87.5,11.5,1.0]), revision
pill text + span boundaries, trace row spans (§4E), headline gradient brush,
`CheckGreen` 0xFF1E7E3E + `FaultRed92` 0xEBD93A1E, chip tether 0.1135m.

**Kept / frozen.** All functional work kept: V-depth fix (z −2.2, hide-on-verify),
clock coherence, Fault chip (model API), tick, real content (8 steps, 03:21,
tally 64/119/9/8, fix line verbatim, pre-agent 82.9/10.9/6.2 → post-agent
87.5/11.5/1.0). Frozen files untouched: Scorer.kt, TimeAxis.kt, TriageState.kt,
Model.kt, Json.kt, incident-4815.json, AgentInvestigator.kt policy. Root top
padding 84dp (never below dp(80f)).

---

## 5. Measured contrast (direct pixels, done frame, Build 25b)

Two-layer sRGB blend model (same as Loops 14–16) for the spec table; the
values below are DIRECT PIXEL measurements from `b25b-done.png`.

| Element | Measured | Target | Verdict |
|---|---|---|---|
| Headline #1C1C1E on card | **16.48:1** | >10:1 | ✓ clears |
| Subtitle #52525B on slab | **5.73:1** | >5.5:1 | ✓ clears (just) |
| "3 causes" crimson end #C22014 on slab | **4.60:1** | spec >4.8:1 | ✗ below the spec's claim; clears the 3:1 large-bold floor |
| "3 causes" orange end #CC4B14 on slab | **4.23:1** | spec >4.8:1 | ✗ below the spec's claim; clears 3:1 |
| Fix metric #C22014 on card | **5.71:1** | >4.5:1 | ✓ clears |
| Trace rows #1C1C1E on card (8 rows) | **12.54–15.08:1** | >4.5:1 | ✓ clears (Loop 16: 2.28:1) |
| Fix Verified badge, white on #1E7E3E | **4.83:1** (blended sample; pure opaque green models 5.11:1) | spec >5.1:1 | ~at the claim; clears 4.5:1 |
| • LIVE pill, white on #D93A1E | **4.69:1** | >4.5:1 | ✓ clears (just) |
| Revision pill: pre #52525B / post #1C1C1E on pill fill | **5.07:1 / 13.29:1** | — | ✓ |
| Differentiator "Deterministic · no LLM · no cloud" | **15.20:1** | — | ✓ |
| Ring "87.5%" #1C1C1E on card | **16.48:1** | — | ✓ |
| New Incident, white on #1C1C1E | **17.01:1** | >15:1 | ✓ clears |
| Reset, #1C1C1E on light glass | **16.17:1** | >10:1 | ✓ clears |
| Telemetry tally #1C1C1E on card | **15.64:1** | — | ✓ |
| Filter row: service name #1C1C1E on pill (over wood) | **9.79:1** (model) | >9:1 | ✓ clears |
| Filter row: checkmark #1E7E3E on pill | **2.94:1** (model) | 3:1 graphic floor | 0.06 below the floor; carried by the adjacent 9.79:1 name |
| Ring gradient: coral #E8432E / amber tail #F59E0B on card | **3.65:1 / 1.97:1** (model) | 3:1 graphic | Coral clears; the amber tail is a hue accent, not a contrast carrier |
| Secondary #52525B on slab over sofa | **5.48:1** (model) | >5.5:1 | 0.02 below; no slab text sits over the sofa |

The spec's >4.8:1 "3 causes" claim does NOT reproduce for either gradient end
(4.60 / 4.23 measured; the model said 4.61 / 3.53). Both clear the 3:1
large-bold floor. The badge's measured 4.83:1 is a blended sample (anti-aliased
white text lightens the green); the pure opaque green models 5.11:1.

---

## 6. Honest gaps (vs the revised spec + image)

1. **Hero void 241px persists.** The gap between the fix metric (ends y~996)
   and the ring top (y~1237) is 241px, identical to the first Build 25 round.
   The revision pill fills the hero's bottom, not its middle. This is the
   spec's own layout — the reference image has the same void (title top, ring
   bottom-right, empty middle) — so filling it would mean deviating from the
   spec (e.g. enlarging the 180dp ring or adding middle content). Reported,
   not silently "fixed".
2. **"3 causes" gradient below the spec's >4.8:1 claim** (4.60 / 4.23 measured).
   Both ends clear 3:1. The spec's number was computed from the crimson end
   alone and does not reproduce for the orange end.
3. **Fix Verified badge 4.83:1 measured** (blended sample) vs the spec's >5.1:1;
   the pure opaque green models 5.11:1. The badge is opaque, not the spec's
   92% (92% reads 4.54:1 — see §2).
4. **Filter-row checkmark 2.94:1** (0.06 below the 3:1 graphic floor at the
   spec's 72% pill). Carried by the adjacent 9.79:1 service name.
5. **Ring amber tail 1.97:1** (below 3:1 — a hue accent; the coral head at
   3.65:1 carries the arc).
6. **Secondary on slab over sofa 5.48:1** (0.02 below 5.5; no slab text sits
   over the sofa).
7. **Window→bar gap ~59px** (window bottom y1596, bar top ~1655 by the bar's
   centre geometry) vs the spec's ~36px nominal — the bar's height is a fixed
   room-geometry value (PILL_BAR_CENTRE_Y 0.726), not a panel-layout gap.
   No dead band: the bento fills the window to its bottom edge.
8. **Sofa disc overlaps the bar's centre-top edge in this boot** (~28px disc
   at ~(1090, 1655), bottom ~1669, overlapping the bar's top edge by ~29px).
   It is the room's sofa tufting button, not a placed label/tick/callout
   (none of those sit there). A clear-disc boot is still needed for the demo.
9. **Shipping's timeline pin is hidden** behind the thumb / 03:21:30 tick at
   the right end in the done state (5 of 6 pins visible; the pin exists and
   is placed at x_room 1.36).
10. **The spec's progress-fill 50% is not used** (the live `scrubFraction`
    drives the telemetry track instead — the image's 50% is not the data's
    value). The outer drop shadow is not attempted (window-level). The
    `verticalScroll` is kept as a safety net only. The rail's pulse tap is
    lost (display-only room rail; pause/resume lives in the trace card
    buttons). The thumb passes over the standard pins by design (it rides
    the line; the pins hang below it).
11. **Build 25b fix-round changes (from the first round's live measurement):**
    NAV_RAIL_Y 1.44 → 1.65 (rail was centred 140px below the window);
    filter row single 2600dp Row → six separate pill panels (the Row capped
    at ~650px); pill glyphs 26sp → 40sp (9px → 15px cap height); trace rows
    given an explicit 28dp height (pitch was 23px, now 37px). All four were
    measured live in the first round and re-verified in the second
    (b25b frames).

---

## 7. Files

- `council-loops/loop-17/war-room-build25-clean-debug.apk` (md5
  `b65a314ae7e66142a15977a31382db90`, 13,584,079 bytes)
- `council-loops/loop-17/LOOP-17-IMPLEMENTATION-NOTE.md` (this file)
- `~/workspace/pico-mac/b25b-mid.png`, `b25b-done.png`, `b25b-glide.mp4`
  (verification frames + clip; the first round's `b25-mid.png`,
  `b25-done.png`, `b25-glide.mp4` are kept alongside)
- `~/workspace/pico-mac/b25-measure.py`, `b25-measure2.py`,
  `b25-measure3.py`, `b25b-measure2.py` (measurement scripts)
- Code: `spike-build/war-room/app/src/main/java/com/pico/warroom/`
  (`ui/WarColors.kt`, `ui/WarRoomPanel.kt`, `ui/WarRoomRoom.kt`,
  `RoomUiState.kt`); tests `app/src/test/java/com/pico/warroom/`
  (`Loop14Test.kt`, `Loop17Test.kt`, `TimelineTest.kt`)
- `AGENTIC-WORKFLOW.md` updated to seventeen loops, fifty-one fresh
  scoring judges (48 through Loop 13 + 3 Loop 16 report-writers;
  Loops 14, 15 and 17 ran no re-score).
