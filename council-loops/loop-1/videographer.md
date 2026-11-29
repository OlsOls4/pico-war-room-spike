# Videographer — Loop 1 review

**Entry:** War-Room, Pico Space Program. **Date:** 29 Nov 2026.
**Sources actually checked:** `WAR-ROOM-REFINED-DESIGN.md` (§1 plan),
`ui-redesign/DESIGN-SPEC.md`, `spike-build/war-room/app/src/main/java/com/pico/warroom/`
(`MainActivity.kt` 924 lines, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`),
`incident-4815.json`, screenshots `~/workspace/pico-mac/triage-v3.png` (14:13, latest)
and `after-grab.png` (13:38, pre-redesign), and frames extracted from
`~/workspace/pico-mac/warroom-demo.mp4` (59.6s, 2160×2158, h264).

## (a) Verdict

**The §1 plan is not filmable today. Only 2 of 7 beats exist in a filmable form;
the opening 10 seconds — the whole claim — do not exist at all.**

What exists is a good static triage panel: three ranked cards with real scores,
a working reject/re-rank, a working grab that re-orders the list and reveals a
real fix panel, and a working scrubber that re-colours three chain icons and
filters evidence by time. What does not exist is any of the *motion* the plan
sells: no live collapse, no wavefront, no room re-arrangement in space, no
fix-verified ending, no re-roll, no pager opening. The old video proves the
failure mode: frames at 0s and 50s are the same static wide shot of the
pre-redesign dark UI — a dashboard screenshot with a 60-second runtime.

The single most damaging fact for the video: **the app opens on the answer.**
Launch lands straight on the finished triage (scrub cursor starts at the end
of the axis, `RoomState.kt`: "Starts at the end of the axis — the full
incident"). A judge watching the first 10 seconds sees a finished panel, not
an agent doing work. Everything else in the plan is downstream of fixing that.

**Score implication (my lens only):** as filmed today the video caps at
Innovation ~5, Spatial ~5 — "Grafana, but floating", exactly the refined
design's own diagnosis. The fix in §(d) lifts the opening to Innovation ~7
and Polish ~8; Spatial stays capped until the wavefront lands (runner-up, §e).

### Observed defects in the latest capture (not invented — visible in `triage-v3.png`)

1. **Headline missing.** The spec says `200 lines → 3 causes` (40sp, `3 causes`
   red) is the first element. The screenshot shows no headline at all — black
   `WarRoom` band, then `INC-4815 · 03:14–03:16 UTC`, then the collapse bar.
   Note the discrepancy: `MainActivity.kt` buildLayout *does* set the headline
   at creation ("the headline renders even if that callback is missed"). So
   either the installed APK on the Mac predates that code or the headline is
   being hidden/scrolled off. **Do not film until the installed APK is
   re-verified against current source.** The brief says this is being fixed
   separately — it is a precondition for every shot below, not a detail.
2. **Chain labels clipped.** The chain row reads `pa / che / inv`, not
   `pay-gw / checkout / inventory` — labels are truncated by the
   dot-connector layout. On YouTube at small size this is illegible and it
   breaks the 40–55s beat, whose entire point is naming which service the
   fault has reached.
3. **Black `WarRoom` band still present** in v3, although DESIGN-SPEC §3 says
   it is removed. Same APK-vs-source question as (1).
4. **Cards do not fit one frame.** The vertical scroll shows #1 fully and only
   the header of #2; #3 is below the fold. Any shot claiming "three cards land"
   needs either a scroll (bad — motion without meaning) or close-up cuts
   (the plan's own rule, and the right one).
5. **Capture is near-square (2160×2158).** YouTube is 16:9. A wide establishing
   shot wastes roughly half the frame on empty living-room ceiling/floor (the
   emulator's default environment, not the app). Frame tight on the panel;
   use one wide shot only, for 2–3 seconds, to establish "this is a room".

## (b) Beat-by-beat filmability audit

Live numbers/titles used below are the **actual** ones, not the refined
design's: C1 "Payment gateway timeout" 82.9% (✓48 · ✕2, L055), C2 "Database
connection pool exhausted" 10.9% (4/5, L133), C3 "Bad deploy v2.14.3" 6.2%
(2/6, shares L055 with C1). The refined design's titles ("Deploy 2.4.1 broke
payment auth", "4 support, 1 contradicts") do not match the bundle — do not
narrate them.

| Beat | §1 asks for | Exists today? | Verdict |
|---|---|---|---|
| 0–3s | Black. Pager alert. Huge: "Checkout failing — 03:14" + live counter "200 log lines". | **No.** No pager, no alert, no incident-name line anywhere in the app (spec explicitly forbids reintroducing it). Launch goes straight to the finished triage. Headline "200 lines → 3 causes" exists in source but is absent from the latest screenshot (see defect 1). | **NEEDS NEW FEATURE** (in-app launch overlay; §d covers the collapse half, the 0–3s pager card is the same overlay). |
| 3–10s | 200 lines as a wall/cloud; live collapse streaming into 3 piles; counter falling 200 → 87 → 31 → 3; one-word discard reasons. | **No.** `stageCollapse()` (`MainActivity.kt:600`) is a 600ms delayed reveal: headline + accounting bar appear in one jump, cards land at 900/1300/1700ms. There is no count-up, no 200→87→31→3 intermediate (those numbers appear nowhere in code), no streaming lines, no wall/cloud, no discard reasons on screen. The accounting that does exist is static: stacked bar 64 kept / 119 duplicate / 9 stale / 8 unrelated + four icon+number pairs, appearing all at once. | **NEEDS NEW FEATURE** — this is the §(d) pick. The staged card landing is real and filmable, but it is a reveal, not a collapse. Do not film the 600ms jump and call it the collapse; a judge will read it as a loading screen. |
| 10–20s | Three large cause cards land, each with 2–3 pinned evidence lines physically attached, hanging to positions in the wall. | **Partial.** Cards do land one by one (900/1300/1700ms) with real rank sizing, share bars, for/against bars and tallies. But: exactly **one** evidence line per card (spec §5, curated), no pinned lines hanging anywhere, no wall to hang them from, no spatial positions. Cards don't fit one frame (defect 4) — this beat only works as three close-up cuts, not one wide. | **FILMABLE AS CLOSE-UPS ONLY.** Wide "three cards land" shot is not filmable. The evidence-at-coordinates claim is not filmable in any form. |
| 20–30s | Close-up on Card 1: contradicting line shown ("auth errors pre-date deploy by 6 min"); engineer rejects Card 3; agent re-ranks, Card 1 confidence recalculates. | **Half.** Reject + re-rank **works**: `TriageState.reject()` + renormalised shares + status line ("C3 rejected — re-ranked 2 causes…"), rejected card dims to the bottom with RESTORE. That is filmable. But **no contradicting line is ever displayed**: the scorer computes contradict lines (`Scorer.contradictLines`, `Model.contradictingEvidence`) and the UI renders only the count (✕2 / ✕5 / ✕6). There is no "auth errors pre-date deploy" line in the bundle as a displayed string — the refined design's example sentence is illustrative, not a bundle line. The "confidence recalculates" is a share renormalisation, visible only if the camera is on the share %s. | **PARTIAL — NEEDS A SMALL ADDITION** to show one contradict line per card (data already exists; one TextView). Without it, film the reject + the share numbers changing, and carry the "why" in the caption — do not claim the line was shown. |
| 30–40s | Engineer grabs Card 1; **room re-arranges around the fix**; payment-auth service moves to centre; fix panel appears — "Roll back deploy 2.14.1" + "Rollback ready". | **App logic yes, filming no, spatial no.** The GRAB button path exists and is correct: `RoomState.grab()` → grabbed card first, others recede (alpha 0.75, 24dp indent), fix panel appears inside the grabbed card with the real bundle fix ("Roll back gateway config to v2.14.2 and fail over to standby gateway (pay-gw-2)", 4 steps, "Expected effect: error rate 61% → 9% in 90s"). But (i) the re-arrangement is a **re-order of a vertical list**, not a room re-arranging — no service moves to centre, nothing changes position in space; (ii) the brief reports **grab does not work via adb tap**, so the tap cannot currently be captured — this is a capture blocker, not a missing app feature (GRAB is a standard Button with an onClick listener; the failure is in the input route, untested by me). | **NEEDS CAPTURE FIX, NOT A NEW APP FEATURE** for the button version; the spatial re-arrangement itself **needs a new feature** and is out of scope for this loop — film the list re-order + fix panel honestly and do not describe it as the room moving. |
| 40–55s | Floor timeline scrub; **colour wave sweeps the room**, services flip green → amber → red in causal order; on-screen timeline graphic mirrors the axis. | **Scrub yes, wave no.** Scrubbing works: `SeekBar` (0–1000) → `RoomState.scrubTo()` → clock, "crossed N of 6", chain icons and live evidence all update from `TimeAxis` (real wavefront data: pay-gw 03:14:07 → checkout 03:14:11 → inventory 03:16; `wavefrontAt`, `crossedAt`). But visually it is **three 20dp icons flipping colour** plus numbers changing in a scrolling panel — there is no floor, no wave sweeping a room, no spatial sweep a camera can follow, and no on-screen timeline graphic (the SeekBar *is* the timeline, and it is thin, red-on-ink, mid-panel). At YouTube size this reads as "someone drags a slider", not a wavefront. The spec's own §7 note concedes the proof only appears at a mid-incident scrub (03:14:07 shows a red DOWN icon; at 03:21:30 all are green). | **PARTIAL — FILMABLE AS A SCRUB, NOT AS A WAVE.** This is the weakest beat and the biggest Spatial risk. Needs the runner-up feature (§e) to become a wave; until then, film it as a tight close-up on the chain row + clock and do not oversell it. |
| 55–60s | "What changed after the fix": error rate falling, checkout recovering, before/after split, "Checkout recovering — 03:21". End frame: three cards, chosen one marked, "200 lines → 1 decision". | **No.** There is no fix-verified view. The closest real things: the fix panel's *promise* ("Expected effect: error rate 61% → 9% in 90s" — a forecast, not a measurement), scrubbing to the axis end (03:21:30, all services OK, "crossed 3 of 6"), and the hidden narration string ("all services ok · fault crossed pay-gw, checkout, inventory · all recovered" — `narrationAt()`, visibility GONE per spec §3). No error-rate chart, no before/after split, no "1 decision" end frame (headline says "→ 3 causes"; after rejecting C3 it says "→ 2 causes"). | **NEEDS NEW FEATURE** (small — see §e). Filming the scrub-to-end and calling it "fix verified" would be dishonest: the recovery shown is the bundle's recorded history, not a measurement of the fix's effect. |

Also **not filmable, whole-video level:** **re-roll.** There is no "New incident"
control, no incident generator in the app, and a single static bundle
(`incident-4815.json`, seed 4815). The refined design's §3 re-rollability is
design only. Do not claim re-rollability in the video or description until a
second seed exists and is filmed. (Second-highest-value feature after the
collapse if the judges' trust objection is pressed — but it cannot be the
60-second video's job; the video gets one incident.)

## (c) The 60-second shot list

**Principles:** sound-off first (burned-in captions carry every claim — the
narration strip is GONE, so nothing on screen explains itself); visible proof
over feature list (one incident, one decision, in order); close-ups over wides
(the panel is unreadable wide at YouTube size); every caption states a number
the screen actually shows; nothing is filmed that the app cannot do.
**★ = needs the §(d) collapse feature. † = needs the small contradict-line /
verified-strip additions named in §(b)/(e).** Shoot order = story order; do
not shoot out of order and re-cut — the collapse timing is launch-triggered.

| Time | Shot (camera) | On screen | Caption / narration (sound-off text, burned in) | Acceptance criteria |
|---|---|---|---|---|
| 0–3s | Tight on panel, static. App launches. ★ (in-app launch overlay) | Black overlay card: pager glyph + "CHECKOUT FAILING — 03:14" + counter "200 log lines". No dashboard, no menu. | Caption: "3:14am. Checkout is failing. 200 log lines." Narration (Paloma, speed 100): same sentence. | Cold viewer can repeat back the incident + the number 200 after one viewing. No other text on screen. |
| 3–10s | Same tight framing, no cut. ★ | **Live collapse:** lines stream from a dense stack into three piles; counter falls 200 → 87 → 31 → 3 in visible steps; each discard pile labels itself in one word (duplicate / stale / unrelated); final accounting bar lands 64 / 119 / 9 / 8. | Caption: "The agent reads all 200 — and throws most away." Narration: "Two hundred lines in. Three causes out." | Counter visibly passes through at least two intermediate values (not a jump cut); the three piles and the 64/119/9/8 accounting are legible in a 640px-wide frame; a cold viewer says "it filtered" unprompted. **If the counter jumps 200→3, the shot fails — reshoot, do not cut around it.** |
| 10–14s | Cut to close-up, Card 1 fills frame. | #1 "Payment gateway timeout", 82.9%, share bar, ✓48 · ✕2, evidence L055: "deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s". | Caption: "Cause 1: the gateway waited 30 seconds. Upstream gives up at 5." Narration: "Forty-eight lines agree. Two argue." | Title, 82.9% and the 30s-vs-5s numbers all readable at 50% scale; the evidence line is not truncated mid-number. |
| 14–18s | Cut to close-up, Card 2. | #2 "Database connection pool exhausted", 10.9%, ✓4 · ✕5 (against bar longer than for bar), L133 "connection wait 850ms (pool nearly full)". | Caption: "Cause 2: the pool is nearly full — but more lines argue against it." | The for/against bar visibly shows against > for; a cold viewer ranks this below #1 without being told. |
| 18–22s | Cut to close-up, Card 3. | #3 "Bad deploy v2.14.3", 6.2%, ✓2 · ✕6, same L055 evidence as Card 1. | Caption: "Cause 3 reuses Cause 1's own evidence — and six lines argue against it." | Viewer notices the evidence line is identical to Card 1's (hold the shot 1s longer than feels necessary — the realisation needs time). |
| 22–30s | Close-up, Card 3, then cut to the three share %s. † (contradict line) | REJECT tapped on Card 3; card dims, slides to the bottom, "REJECTED"; remaining shares re-normalise on screen; † one contradicting line shown on Card 1 (data exists, needs one TextView). | Caption: "Not that one. The room re-ranks." Narration: "Reject it, and the ranking moves." | Reject tap is visible (button press, not a jump cut to the result); shares visibly change value; rejected card is visibly dimmed, not deleted. **If the re-rank is only in the status line, the shot fails** — the status line is 14sp and unreadable on video. |
| 30–38s | Close-up on Card 1's GRAB, then widen slightly to show the re-order. | GRAB tapped (red solid button); Card 1 moves to top with "GRABBED — FIX SELECTED", others recede (dimmed, indented); fix panel opens inside Card 1: "FIX — READY TO APPLY / Roll back gateway config to v2.14.2 and fail over to standby gateway (pay-gw-2)" + steps + "Expected effect: error rate 61% → 9% in 90s". | Caption: "Grab the cause. The fix is right there." Narration: "One grab. The fix is ready." | The tap, the re-order and the fix panel are three visible beats, not one cut; fix title and "61% → 9%" readable. **Do not narrate "the room re-arranges"** — what the camera shows is a list re-ordering; say what is shown. |
| 38–50s | Tight close-up on clock + chain row + SeekBar; slow drag, no cuts. | Scrub from 03:21:30 back to 03:14:07, then forward to 03:21:30. Clock runs; "crossed 0 → 1 → 2 → 3 of 6"; chain icons flip green → red DOWN (pay-gw at 03:14:07) → teal recovering → green; evidence counts on the cards fall and rise with the cursor. In-edit bottom timeline graphic mirroring scrub position (flag: confirm this overlay is within "real capture only" — see §e; if in doubt, build the strip into the app). | Caption: "Scrub time. Watch the fault cross the room: gateway, checkout, inventory." Narration: "The fault crossed three services in two minutes." | At 03:14:07 at least one red DOWN icon is unmistakable at 640px; the crossed count increments visibly; a cold viewer can name the crossing order (pay-gw → checkout → inventory) after one viewing. **If it reads as "a slider moving", the shot fails the Spatial test** — that is the signal to build the wavefront (§e), not to add music. |
| 50–57s | Close-up on fix panel + clock at 03:21:30. † (verified strip) | † "Fix verified" strip: before/after — error rate 61% → 9%, checkout recovering; all chain icons green; clock 03:21:30. Until † lands, film scrub-to-end + fix panel expected-effect text and caption it as the plan, not the proof (see below). | Caption: "After the fix: errors falling, checkout recovering." | The strip shows two measured states (before vs after), not just the forecast text. Forecast-only ("Expected effect") does **not** pass this shot. |
| 57–60s | Hold on end frame, static. ★/† | End card (in-app if possible, else clean edit card): "200 lines → 1 decision" + #1 marked chosen + "INC-4815 · deterministic triage — no cloud calls". | Caption: "200 lines. One decision." Narration: "Two hundred lines. One decision." | The final frame is readable as a still (it will be the YouTube thumbnail and the paused frame); "1 decision" is on screen, not only in narration. |

**Edit rules:** cuts only on state changes (collapse → cards → reject → grab →
scrub → verified); no Ken Burns, no zoom-to-hide-illegibility, no B-roll, no
stock; captions burned in, max ~8 words each, on screen long enough to read
twice; total runtime 58–60s (leave headroom under the 3-minute cap — do not
fill it); export 1080p from the 2160×2158 capture with the panel cropped
centre, not scaled-to-fit with black bars.

**What this structure deliberately drops:** the pager-to-dashboard tour, any
second incident, the "New incident" button, voice input, settings, and the
wide living-room establishing shot beyond 2–3s. The video is one incident,
one decision, in order — cause, challenge, choice, propagation, proof.

## (d) Highest-upside NEW FEATURE — the live collapse as the opening shot

**Name: Collapse-as-a-Process (in-app launch sequence).**

**What it is.** Replace the 600ms jump-reveal in `stageCollapse()` with a
~7-second staged sequence that plays automatically on launch, in the app
itself (so the capture stays "real emulator gameplay only" — no edit trickery):
1. 0–3s: pager card ("CHECKOUT FAILING — 03:14", counter "200 log lines").
2. 3–10s: a dense stack of log-line strips visibly streams into three piles
   while a large counter falls in steps — 200 → 87 → 31 → 3 — landing on the
   existing accounting (stacked bar 64 kept / 119 duplicate / 9 stale /
   8 unrelated, with the one-word labels duplicate / stale / unrelated spoken
   and captioned). The three piles then become the three cards, landing in
   rank order as today (900/1300/1700ms stagger kept).

**Why this one, not the wavefront or the fix-verified ending.** The collapse
is the product's only claim a dashboard cannot make ("elimination is the
product"), it is the first 10 seconds (judges decide in the first 10), and it
is the only missing beat whose absence poisons every later beat: without it
the video opens on a finished answer and the next 50 seconds are a tour of a
static panel. The wavefront is the Spatial mechanic but it pays off at 40s,
after the verdict; the fix-verified ending closes the loop but there is no
loop to close if the opening never shows work being done. Ranked:
1. live collapse (unlocks the opening + Innovation), 2. wavefront
(unlocks Spatial — see §e), 3. fix-verified strip (smallest, closes Polish).

**Criterion moved:** Innovation & Creativity (5 → 7: the agent's visible
cognitive work is the reframe the refined design claims but the build doesn't
show) and Polish (the opening shot stops being a loading screen). It does not
by itself move Spatial — say so plainly; Spatial needs the wavefront.

**Effort:** small. One overlay sequence in `MainActivity` (Android Views
only, no new dependencies, no Compose, no shaders): a `ValueAnimator`/
`Handler` counter stepping through the existing `room.collapse` accounting,
log-line strips as lightweight `View`s animated with `ViewPropertyAnimator`
into three pile targets, reusing the existing staged card landing. **No frozen
files change** — `Scorer.kt`, `RoomState.kt`, `TimeAxis.kt`, `TriageState.kt`,
`Model.kt`, the bundle and all 55 tests stay untouched (DESIGN-SPEC §0);
the numbers shown (64/119/9/8, 82.9/10.9/6.2) are already computed, only
their *presentation over time* is new. Estimate: a single focused build
session, plus one emulator capture pass. No PICO Spatial SDK tracking, no
physics, no new data pipeline.

**Dependencies (in order):** (1) headline fix lands and the installed APK is
re-verified against source (defect 1 — the collapse opens on the headline);
(2) chain-label clipping fixed (defect 2 — the same capture pass verifies
both); (3) adb-tap diagnosis for the grab beat (independent — does not block
the collapse, which is launch-triggered and needs no input).

**Observable acceptance conditions (all checkable on the emulator capture,
no judgement calls):**
1. On launch, the counter shows at least two intermediate values between 200
   and 3 (e.g. 200 → 87 → 31 → 3) — a frame-by-frame check, not a feeling.
2. The final accounting matches the bundle exactly: 64 kept, 119 duplicate,
   9 stale, 8 unrelated.
3. The three piles land as the three ranked cards with the live titles and
   shares (82.9 / 10.9 / 6.2) — no hard-coded numbers in the animation.
4. A cold viewer, shown only 0–10s with sound off, says "it filtered 200
   lines down to 3 causes" without prompting.
5. The sequence is skippable/replayable from a cold launch (relaunch the app,
   it plays again — no one-shot state), and the whole launch-to-cards time
   stays under ~12s so the 60s budget survives.

## (e) Unknowns / open questions

1. **Installed APK vs source (defect 1).** The v3 screenshot contradicts
   `MainActivity.kt` on the headline and the black band. Which is newer — the
   screenshot or the source? Nothing in the video plan is safe to lock until
   the Mac build is rebuilt from current source and re-screenshotted.
2. **adb tap failure for GRAB.** Reported, not diagnosed by me. Is it
   coordinate mapping (panel scroll position), emulator input focus, or the
   spatial layer swallowing the tap? The fix differs completely by cause.
   A click fallback already exists in-app (the GRAB button); the question is
   purely how to drive it during capture — e.g. `adb input tap` at the
   button's on-screen coordinates after scrolling it into view, or a
   scripted `performClick()` via a demo harness. Do not re-film the grab
   until the input route is proven in a dry run.
3. **"Real captured emulator gameplay only" — where is the edit line?**
   The plan needs (i) burned-in captions, (ii) an on-screen timeline graphic
   for the scrub beat, (iii) a "200 lines → 1 decision" end frame. Are
   captions/cuts allowed but overlays/end-cards not? Safest reading: build
   (i)–(iii) into the app where possible (launch overlay, in-app timeline
   strip, in-app end state) and keep the edit to cuts + captions. Needs a
   ruling from the competition rules / coordinator before the edit — a
   disqualified video is worse than a plainer one.
4. **Runner-up feature — the wavefront.** If a second feature is funded: turn
   the scrub from "three icons flip" into a visible sweep — a full-width
   in-app timeline strip under the chain row whose fill advances with the
   scrub cursor, with the chain icons sitting *on* the strip so the red
   boundary visibly travels left-to-right through the services in causal
   order, plus a brief camera push-in on the strip during 38–50s. All data
   exists (`TimeAxis.wavefrontAt`, `crossedAt`, `positionFraction`); it is a
   presentation layer on the existing SeekBar. Acceptance: the cold-viewer
   crossing-order test in §(c) 38–50s passes. This is what lifts Spatial
   5 → 8; without it, cap the Spatial claim in the submission text.
5. **Fix-verified strip (small).** The bundle's recorded history already
   contains the recovery (service_states RECOVERING → OK, last line
   "checkout recovering — 03:21", fix expected effect "61% → 9% in 90s").
   A before/after strip drawn from those recorded states is honest; a
   simulated falling error-rate chart would not be. Needs a decision: is
   "show the recorded recovery as the verification" acceptable, or does
   verification require applying the fix and measuring? The video cannot
   claim the second — the app has no apply-and-measure path.
6. **Chain-label fix scope.** Are `pay-gw / checkout / inventory` truncated
   by the connector layout (fixable by shortening to `pay / out / inv` with a
   legend, or by stacking labels under dots) or by the emulator window width?
   Untested — needs one capture at the fixed layout.
7. **Cold-test protocol.** The acceptance tests above assume a fresh viewer
   with no explanation. Who is the cold viewer, and is there time for one
   before submission? Without it, the 40–55s wavefront judgement is a guess.
