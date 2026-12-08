# How War-Room was built — agentic AI development workflow

> **Draft — finalise at submission time.** Model names and commit hashes
> must be re-verified before submission; drop any claim that cannot be
> verified. This file is the entry point if the sponsor requests prompt
> logs or chat history (Devpost rules §4).

## The workflow

War-Room was built entirely through an agentic AI development
workflow. The orchestrator is **Muse** (Meta's personal AI agent),
working with the **PICO CLI 0.7.0** for setup, emulator management and
APK install. Muse delegated the work to coordinated subagent teams:
independent council judges (twenty-two council loops, fifty-nine fresh judges),
researcher teams, principal software engineer teams, UI/UX
specialists, and implementation coordinators — each working in its own
session with a written brief, each verifying its own claims against
the live emulator or the code before reporting back. Second opinions
on the hardest calls were taken from **OpenAI's gpt-6.2** models via
the API (standing model gpt-6.2-sol; Astra 6.2 at extra-high effort
for endgame decisions).

Built through an agentic workflow: all application code produced by
agents under Muse's orchestration, reviewed by independent agent
panels, and verified live on the emulator.

## Effective use — the four facts

1. **Orchestration, not prompting.** Twenty-two council loops, fifty-nine fresh
   judges, researcher + principal-engineer teams, six-plus
   implementation coordinators — all in parallel, all with written
   briefs. See `council-loops/`.
2. **Independent verification caught real errors.** Loop 3's
   occlusion finding (middle four service chips hidden behind the
   window) was disproved live by Loop 4 with pixel measurements;
   Loop 1 caught the L055 star-witness flaw; Loop 5 (27–29/40,
   mean 28) caught the Fault Ribbon's broken playhead from live
   frames, and the Loop 6 projection harness caught three further
   layout collisions (tied node discs, clock pill vs frontier
   label, label vs db disc) before any live check. Loop 6
   (30/40 by composition, judge-carried totals 28–29) corrected
   Loop 5's headline: the grey disc on the ribbon was never the
   playhead ring — it is the emulator sofa's centre button, proven
   by isolation (present with War-Room force-stopped, a different
   app in the foreground). Loop 7 unified the playhead at one depth
   (screen-compensated handle, cursor label docked to it, sofa-button
   cover, live agent strip, rotation test) — and Loop 7's re-score
   (30.5/40 by composition, judge-carried totals 30–30.5; Innovation
   8.5, Spatial 7, Technical 8, Polish 7) caught the Loop 7 cover
   failing live: the cover was placed by the harness model, the model
   was 73 px out, and the live frame showed a floating red block.
   The Loop 8 fix tried the re-placement a second time (z −1.0) and it
   missed again — the cover rendered at the right x/y but occluded
   nothing, a depth miss — so the cover was removed entirely per the
   2-attempt rule (zero cover/hook references left in the source).
   The garbled strip was proven to be the CollapseMirror by
   three-variant isolation (clock → unchanged, frontier → unchanged,
   collapse → 0) and is now hidden once the fix is verified; the
   strip is 0 white px in both Build 16 frames. Loop 8 re-scored
   Build 16 32.5/40 by composition (Innovation 8.5, Spatial 7.5,
   Technical 8.5, Polish 8; judge-carried totals 30.5–31.5). Loop 9
   (Build 17, 30 Nov 2026) moved the ribbon down so its face clears
   the sofa button — verified live by pixel sampling (0 grey px
   inside the band, disc 20 px above it) — migrated the bundle to
   format 1.1.0 with the patterns embedded and deleted the
   LEGACY_V1_PATTERNS shim, and recorded a 44.5 s glide clip
   (`b17-glide.mp4`). 146/146 tests, APK md5
   `3015d90f8a7a06e03ef310c2535f3775`. Loop 9 re-scored Build 17
   34.5/40 by composition (Innovation 9.0, Spatial 8.0, Technical
   9.0, Polish 8.5; judge-carried totals 33.0) — the first loops to
   reach 9/10 on any criterion (Innovation and Technical); the glide
   clip proved two smooth eased ramps with one teleport at the
   grab→apply-fix transition, and the playhead is still not parented
   (the single biggest remaining defect). Loop 10 (Build 18, 30 Nov
   2026) implements Olly's pick — Concept 3 Hairline, with a thicker
   white line: the bar is gone, a 6 px white line runs the full width
   with a soft red wash behind it, the pill IS the playhead with the
   chip tethered to its edge, the rule/handle/zone divider are
   deleted, the re-target glides instead of teleporting, and the
   closing #2/#3 are 2-line dimmed cards. 147/147 tests, APK md5
   `85e18cfa1127c62e6c84cd2b5fb3ab3d`. Loop 10 re-scored Build 18
   35.0/40 by composition (Innovation 9.0, Spatial 8.5, Technical
   9.0, Polish 8.5; judge-carried totals 34.5–35.0) — Innovation and
   Technical hold their 9/10, Spatial's ceiling is revised upward
   from 8.0 to 8.5, and the one remaining defect of that class is the
   wash's slot seams. Loop 11 (Build 19, 30 Nov 2026) replaces the
   32-slot stepped wash pool with a single seamless FADE gradient
   wash (one plane + one TRANSPARENT material + one 2048×128 gradient
   texture, file-based: `TextureResource.create(Bitmap)` was proven
   not to render in SDK 6.2.8 in five variants, so the texture loads
   from an asset PNG), resolves the +92 px clip pop as a detector
   artefact, makes the chip side-flip slide (300 ms smoothstep),
   and re-derives the harness horizontal calibration from live line
   ends (sx = 947.0 + atan2(x + 0.29, −z)° × 29.0, max residual 1.8 px
   unrounded). 151/151 tests, APK md5
   `295794a7d2c01a4c80f9b4c54bdf6012`. Loop 11 re-scored Build 19
   35.5/40 by composition (Innovation 9.0, Spatial 8.5, Technical
   9.0, Polish 9.0; judge-carried totals 35.0–35.5) — three 9/10s
   for the first time; the wash seams are verified gone by all four
   judges (max|Δ| 4–6.5, steps>10: 0, FFT seam period gone), and
   Spatial's 8.5 is confirmed as the ceiling on this architecture.
   The chip side-flip is disputed in the render (two native-fps
   trackers say it still pops in the clip; the slide code is real
   and unit-tested), and four supplementary legibility audits in
   `loop-11/` flag native-scale typography (5–8 px glyphs,
   1.3–2.1:1 contrast) as the open question for the next loop. See
   `council-loops/loop-4/SYNTHESIS.md`,
   `council-loops/loop-5/SYNTHESIS.md`,
   `council-loops/loop-6/SYNTHESIS.md`,
   `council-loops/loop-7/SYNTHESIS.md`,
   `council-loops/loop-8/SYNTHESIS.md`,
   `council-loops/loop-9/SYNTHESIS.md`,
   `council-loops/loop-10/SYNTHESIS.md` and
   `council-loops/loop-11/SYNTHESIS.md`.
3. **The PICO CLI was the agent's hands.** Setup, emulator, AVD,
   install, screencap, logcat — all via `pico-cli` 0.7.0.
4. **Live verification, not builder reports.** Every build verified
   on the real emulator, md5-checked APKs, before being accepted.
   Build 14, md5 `fb3a21a08c7a927af8b693393988c412`, 142/142 tests,
   built 29 Nov 2026 — **verified live 29 Nov ~23:00** (agent ran
   to completion, "FIX VERIFIED 03:21", 0 FATALs, 30 s+ lifetime;
   screenshots `b14-mid.png` / `b14-done.png`). Loop 6 re-scored it
   30/40 by composition (Innovation 8, Spatial 7, Technical 8,
   Polish 7; judge-carried totals 28–29). **Build 15**, md5
   `6c21cf13dba8fda24becbba28c54b738`, 146/146 tests, built 29 Nov
   2026 ~23:57 (playhead unification, sofa-button cover, live agent
   strip, rotation test) — **verified live 30 Nov ~00:05** (agent ran
   to completion, "FIX VERIFIED 03:21", 0 FATALs, 30 s+ lifetime,
   AgentLiveStrip reading above the fold; screenshots `b15-mid.png` /
   `b15-done.png`). Loop 7 re-scored it 30.5/40 by composition
   (Innovation 8.5, Spatial 7, Technical 8, Polish 7; judge-carried
   totals 30–30.5). Latest: **Build 16** (clean), md5
   `f5b2b753edb4d88d90199eeea1748003`, 13,256,821 bytes, 146/146 tests,
   built 30 Nov 2026 ~12:36 (strip fix, cover removed, rest tick and
   C1 card restored, pill/label docked) — **verified live 30 Nov
   ~12:40** (agent ran to completion, "FIX VERIFIED 03:21", 0 FATALs,
   35 s+ lifetime, strip 0 white px in both frames; screenshots
   `b16-mid.png` / `b16-done.png`). Loop 8 re-scored it 32.5/40 by
   composition (Innovation 8.5, Spatial 7.5, Technical 8.5, Polish 8;
   judge-carried totals 30.5–31.5). Latest: **Build 17** (clean), md5
   `3015d90f8a7a06e03ef310c2535f3775`, 13,157,560 bytes, versionCode 2 /
   versionName 1.1, 146/146 tests, built 30 Nov 2026 ~13:26 (ribbon
   moved down so its face clears the sofa button, v1.1 + shim
   deletion, #2/#3 mirrors drop the 4th line, glide clip) —
   **verified live 30 Nov ~13:30** (agent ran to completion, "FIX
   VERIFIED 03:21", 0 FATALs, 35 s+ lifetime, 0 grey px inside the
   band in both frames, strip 0 white px; screenshots `b17-mid.png` /
   `b17-done.png`; glide clip `b17-glide.mp4`). Loop 9 re-scored it
   34.5/40 by composition (Innovation 9.0, Spatial 8.0, Technical
   9.0, Polish 8.5; judge-carried totals 33.0). Latest: **Build 18**
   (fix round), md5 `85e18cfa1127c62e6c84cd2b5fb3ab3d`, 13,157,560
   bytes, 147/147 tests, built 30 Nov 2026 ~14:33 (Apple Hairline
   timeline per Olly's pick — thicker white line, soft red wash,
   pill-as-playhead with tethered chip, rule/handle/divider deleted,
   glided re-target, closing #2/#3 as 2-line dimmed cards) —
   **verified live 30 Nov ~14:35** (agent ran to completion, "FIX
   VERIFIED 03:21", 0 FATALs, 35 s+ lifetime, white line full width
   in both frames, strip 0 white px, disc clear of the wash;
   screenshots `b18-mid.png` / `b18-done.png`; glide clip
   `b18f1-glide.mp4`). Loop 10 re-scored it 35.0/40 by composition
   (Innovation 9.0, Spatial 8.5, Technical 9.0, Polish 8.5;
   judge-carried totals 34.5–35.0). Latest: **Build 19** (clean), md5
   `295794a7d2c01a4c80f9b4c54bdf6012`, 13,169,590 bytes, 151/151 tests,
   built 30 Nov 2026 ~15:52 (seamless FADE gradient wash — one plane
   + one gradient texture, seams gone; +92 px pop resolved as a
   detector artefact; chip side-flip slides in code; harness
   horizontal calibration re-derived from live line ends) —
   **verified live 30 Nov ~15:56** (agent ran to completion, "FIX
   VERIFIED 03:21", 0 FATALs, 35 s+ lifetime, wash seam profile
   max|Δ| 2–3 with 0 steps>10 in both frames, strip 0 white px,
   disc clear of the wash; screenshots `b19-mid.png` /
   `b19-done.png`; glide clip `b19-glide.mp4`). Loop 11 re-scored it
   35.5/40 by composition (Innovation 9.0, Spatial 8.5, Technical
   9.0, Polish 9.0; judge-carried totals 35.0–35.5) — three 9/10s
   for the first time. Latest: **Build 20** (clean fix-round), md5
   `be7aefdedab82ab3ab874a2616eb4712`, 13,286,122 bytes, 156/156 tests,
   built 30 Nov 2026 ~16:54 (timeline legibility round — nodes 24sp
   Bold ink on opaque paper, shrink-to-fit mirrors, tick marks,
   FAULT 26sp with halo, chip flip 700 ms) — **verified live 30 Nov
   ~16:54 by the build coordinator** (agent ran to completion, "FIX
   VERIFIED 03:21", 0 FATALs, 35 s+ lifetime, wash seamless, strip 0
   white px; screenshots `b20-mid.png` / `b20-done.png`; glide clip
   `b20-glide.mp4`). Loop 12 re-scored it 35.5/40 by composition
   (Innovation 9.0, Spatial 8.5, Technical 9.0, Polish 9.0;
   judge-carried totals 35.5) — three 9/10s held under the 1×
   native-scale legibility standard (all 26 mid / 35 done words
   legible at 1×, hand-counted); Spatial's 8.5 ceiling re-confirmed
   for a second consecutive loop; the chip flip is disputed in the
   render (the slide renders in places, but it still pops via a
   settled-branch race identified in code). **Build 20 was also
   verified live by the parent agent on 30 Nov ~17:09** (Mac woke on
   the first watch probe, app pid 8033, alive 35 s, 0 FATALs; frames
   `b20v-mid.png` / `b20v-done.png`, the done frame byte-identical to
   the coordinator's). Latest: **Build 21**, md5
   `1eae64cef9b0bc2c15ef88662165ea49`, 13,286,625 bytes, 159/159 tests,
   built 30 Nov 2026 ~17:44 (flip settled-branch race fixed — the chip
   holds the previous side until `startChipFlip` runs; full 8-step
   agent trace visible in the live strip; tick marks placed under
   their labels; closing-mirror "#" margin to 10–12 px; stale comments
   corrected; 12 px glyphs documented as a ceiling, no geometry
   change) — **verified live 30 Nov ~17:48** (agent ran to completion,
   "FIX VERIFIED 03:21", 0 FATALs, 35 s+ lifetime; the shared
   frame-level flip audit shows both flips sliding continuously
   through intermediate offsets with zero single-frame side swaps;
   wash seamless, strip 0 white px, FAULT 218 red px below the line;
   screenshots `b21-mid.png` / `b21-done.png`; glide clip
   `b21-glide.mp4`). Known trade-off: the 8-row strip pushes the
   control panel's #1 card partly below the visible window in the done
   frame (the room's closing #1 mirror still carries the verdict in
   full); the disc overlaps the wash ~17 px in the B21 boot, which is
   boot geometry — three B21 boots share the same geometry, and the
   demo video must be recorded in a session whose boot has a visible
   timeline and a clear disc. Loop 13 re-scored it **36.0/40 by
   composition** (Innovation **9.5**, Spatial 8.5, Technical 9.0,
   Polish 9.0; judge-carried totals 35.5–36.0) — Innovation reaches
   9.5 for the first time, on the full 8-step trace visible above the
   fold; the flip race fix is verified sliding in the clip by three
   independent trackers (zero far-side frames, zero single-frame
   swaps); Spatial's 8.5 ceiling is confirmed for a third consecutive
   loop. The parent's own Build 21 live verification landed 30 Nov
   ~19:03: **PASS** (pid 6559, alive 35 s, 0 FATALs; done frame
   byte-identical to the coordinator's `b21-done.png`). Thirteen loops, **forty-eight fresh scoring judges**
   (verified by counting the judge reports: Loops 1–4 = 3 each,
   Loops 5–13 = 4 each; 12 + 36 = 48) — plus the Loop 13 decision
   panel (3 fresh judges) and garble researcher (1) as additional
   reviewers, whose reports live in `loop-12/`. On 30 Nov ~19:05 the
   entrant directed a redesign sprint (the room's floating boxes "don't
   appear to connect or relate to the timeline"; everything to adhere
   to the Apple glass language): three glass concepts, rendered in situ
   on the real Build 21 frames, live in
   `council-loops/loop-13/glass-concepts/` (`CONCEPTS.md` + renders +
   `render.py`). On 30 Nov 20:34 the entrant picked the LIGHT frosted-glass
   version ("More like this") — superseding the dark-glass brief — and
   **Loop 14 built it as Build 22: 172/172 tests, 0 failures**
   (APK md5 `d6c2647a6aa0de8b416b839435b486cb`), **verified live
   30 Nov ~21:06** on a fresh cold boot (mid frame CONFIRMING at
   ~15 s, done frame 03:21:30 at ~35 s, glide clip `b22-glide.mp4`
   24.49 s; line y1685, pill bar y1632–1711, wash seamless, strip 0,
   Fault chip 447 red px with white "Fault" text at 4.59:1 on the
   live bar background, all 8 trace rows with coherent clocks
   03:12:00–03:21:30, 0 FATALs). The V-depth experiment CONFIRMED
   minification at z −3.0 (done-frame mirror at −2.2 clean and
   single), so the verified collapse placement moved to −2.2 with
   hide-on-verify kept. Known gap: the disc overlaps the pill bar by
   ~108 px in both B22 boots (deterministic for this AVD) — the demo
   video still needs a boot where timeline, disc and bar are all
   clear. **The Loop 14 re-score was CANCELLED** — on 30 Nov ~21:19 the
   entrant rejected Build 22's look ("They still look very different. You
   need to match this UI.") and redirected the loop to a look match, so no
   Loop 14 score is claimed; **Loop 15 built it as Build 23: 175/175 tests,
   0 failures** (APK md5 `f2fd769accc9e622d406548d8bd10be8`), **verified live
   30 Nov ~21:47** (pid 3752, alive 35 s, 0 FATALs, done frame
   byte-identical across two captures; glide clip `b23-glide.mp4` 39.48 s):
   the glass is now highly translucent (slab WHITE @33%, hero #6B6B6B @40%,
   hist #555555 @42%, trace #2E2E2E @55%, pill bar #C8C8C8 @42%, room
   texture surviving through the slab at the edges, card gradient
   223 → 175 → 152 → 112 live), the hero card fills the column (hero
   bottom y1500 vs trace y1505, the 223 px dead band gone), thin skyline
   histogram bars (mean 18.2 px), a 9 px mini-scrubber track, no RUN
   INVESTIGATION button in the done card, white text with a soft dark halo
   (the PICO `Text` style parameter was verified to exist by `javap`).
   Known gap, stated plainly: the disc still overlaps the pill bar in
   this boot (one fresh emulator restart reproduced the same geometry, so
   no further reboots were attempted) — the demo video still needs a boot
   where timeline, disc and bar are all clear. **The Loop 15 re-score was
   CANCELLED** — on 30 Nov ~21:53 the entrant rejected Build 23 a third
   time ("It still looks completely different from the preferred concept")
   and sent a full written design spec (visionOS / Liquid Glass, sections
   1–6) as the binding target, superseding all image-only briefs; no Loop
   15 score is claimed. **Loop 16 built it as Build 24: 185/185 tests,
   0 failures** (APK md5 `91c90304d66a13f9d782aca7dfe357d0`), **verified live
   30 Nov ~22:21** (pid 16656 alive, 0 FATALs, done frame byte-identical
   across two captures 3 s apart; glide clip `b24-glide.mp4` 54.3 s): the
   window is now 1280×800dp (~16:10, aspect 1.61, clears the pill-bar top
   by ~42 px); inner cards are neutral translucent glass (black @12%, the
   #2E2E2E @55% trace card gone); the ring is 180dp, bottom-right of the
   hero card, coral-to-amber gradient arc with rounded caps, 22.6% of
   window height; "3 causes" is a coral-to-amber gradient; the clock pill
   is replaced by a circular frosted-glass thumb (44dp, no text); the
   hanging node/Fault chips are replaced by a service filter row below
   the bar (✓ pay-gw, ✓ inventory, Fault coral-tinted, ✓ auth, ✓ db,
   ✓ shipping); the verdict-floor stems are removed; the footer hides
   once the Stage opens. Known gaps, stated plainly: the filter row
   renders ~680 px wide (0.31 frame width), narrower than the spec's
   implied ribbon-wide row (the room's dp scale is ~0.5 px/dp vs the
   panel's ~1.3); ~180 px of dead slab band below the cards in done; the
   disc still overlaps the bar/wash by ~20 px in this boot (a clear boot
   is still needed for the demo recording); the done frame is
   content-identical but NOT pixel-identical across runs (the parent's
   Build 23 verification showed 664,163 px differ >10 across two runs —
   "deterministic final state" is a content claim, not a pixel claim).
   The Loop 16 re-score was CANCELLED — on 30 Nov ~22:41 the entrant
   rejected Build 24 a fourth time ("This looks atrocious") — but
   three judge reports landed anyway (Innovation 8.5, Spatial 8.0,
   Polish 7.5; no Technical report, no synthesis), so the count is
   now **fifty-one fresh scoring judges** (48 through Loop 13 + 3
   Loop 16 report-writers, stated plainly as report-writers, not as
   a Loop 16 total; Loops 14 and 15 ran no re-score and add none).
   Full record: `council-loops/loop-15/LOOP-16-IMPLEMENTATION-NOTE.md`.
   **Loop 17 built it as Build 25: 195/195 tests, 0 failures** (APK md5
   `b65a314ae7e66142a15977a31382db90`), **verified live 30 Nov ~23:55**
   (pid 6626 alive, 0 FATALs; glide clip `b25b-glide.mp4`): the revised
   spec from the original UI model (30 Nov ~23:18) is the binding
   target — Apple Light-Mode Translucent Glass with dark charcoal
   typography (slab #F7F8FA @80%, cards #FFFFFF @66%, ink #1C1C1E /
   #52525B, exact 800dp budget); the rail is a detached 3D room
   attachment floating left of the window (measured centred within
   1 px of the window's centre live); the thumb is a solid white
   88dp disc (44 px live); the filter row is six separate pill
   panels spanning the full bar width (247–1951 px live, 40sp glyphs
   reading 15 px — the single 2600dp Row rendered only ~650 px, the
   attachment caps a Row's width at ~1300dp); the timeline pins mark
   the causes in time; the hero revision pill shows the pre-agent →
   post-agent shares; the trace rows are the 8 REAL steps at a 28dp
   pitch (the PICO fork does not apply lineHeight to a single-line
   Text's box, so the pitch is pinned by an explicit height);
   direct-pixel contrast measures headline 16.5:1, trace rows
   12.5–15.1:1, Fix Verified badge 4.8:1, LIVE pill 4.7:1. Known
   gaps, stated plainly: the hero's middle void is 241 px (the
   spec's own layout — the reference image has the same void); the
   "3 causes" gradient reads 4.6:1 / 4.2:1 live, below the spec's
   >4.8:1 claim (it clears the 3:1 large-bold floor); the sofa disc
   still overlaps the bar's centre-top edge in this boot (a room
   feature, not a placed label — a clear boot is still needed for
   the demo recording). **Loop 17 runs no re-score.** Full record:
   `council-loops/loop-17/LOOP-17-IMPLEMENTATION-NOTE.md`.
   **Loop 18 (timeline-only, Olly 2 Dec 10:38: "Continue. The
   timeline could still do with some tweaks") built Build 26:
   198/198 tests, 0 failures** (APK md5
   `06cc613f9680330a9df4918ee786367e`), **verified live 2 Dec
   ~10:53** (pid 15037 alive, 0 FATALs): shipping's pin re-spaced
   out from behind the 03:21:30 tick label (zone [1.01, 1.13,
   1.25] — the first attempt at [0.98, 1.11, 1.24] failed the
   green-ground test and was corrected; shipping's pin now clears
   the label by 30 px live, all 6 pins visible); the "second white
   disc" on the bar investigated and identified as inventory's
   legitimate timeline pin (kept, not a duplicate thumb); the
   "•••" after the service pills removed (static, carried no
   information); the pulled evidence line raised from alpha 0.55
   to 0.85 (stroke cores 2.84:1 → 5.53:1, strikethrough kept);
   the filter row stretched to the bar's full width (156–2050 px,
   1894 px, up from 247–1951 px); the thumb rim strengthened
   (@18% → @30%, not measurable — the ring is sub-pixel); the
   window→bar gap (~56 px vs the spec's ~36 px) recorded as fixed
   room geometry; the sofa disc recorded (bottom y 1682, clears
   the line by 8 px this boot — a clear-disc boot is still needed
   for the demo). **Loop 18 runs no re-score; the judge count
   stays fifty-one.** Full record:
   `council-loops/loop-18/LOOP-18-IMPLEMENTATION-NOTE.md`.
   **Loop 19 (timeline-only, Olly 2 Dec 11:26: "the timeline line isn't
   vertically centered in it's grey background, plus it looks like it's
   trying to be 3d and failing so looks bad, maybe make it 2d like its bg")
   built Build 27: 201/201 tests, 0 failures** (APK md5
   `1c4c027c086e4d750fd2bda2d739772b`), **verified live 2 Dec ~11:40**
   (pid 22756 alive, 0 FATALs): the line is centred on the bar's grey
   background (re-measured with a robust detector — the Loop 18 note's
   bar extent was wrong, measured at a cushion-confused column; true bar
   1632–1711, centre 1671.5; the line was +16 px below it, and the wash
   band sat on the line with 36 px of grey above it and 5 px below — that
   is what read as off-centre; RAIL_Y 0.72 → 0.745 moved the line, thumb,
   pins and tick labels up as a unit; after: line centre 1671.0 vs bar
   centre 1671.5, offset 0.5 px) and the whole timeline assembly is
   flattened to 2D (the line's dark underlay deleted as an entity; the
   wash's vertical feather and end ramps removed — uniform band, R−G
   ~44–45 across, hard edges; thumb, tick-pill and frontier-chip shadows
   removed; the bar itself was already a flat grey plane). Honest gaps:
   the sofa disc now straddles the line's y on this boot (bottom 1682 vs
   line 1671.5) — the line still reads over it, but the demo still needs
   a clear-disc boot. **Loop 19 runs no re-score; the judge count stays
   fifty-one.** Full record:
   `council-loops/loop-19/LOOP-19-IMPLEMENTATION-NOTE.md`.
   **Loop 20 re-scored Build 27 35.0/40** (Innovation 9.0, Spatial 8.5,
   Technical 9.0, Polish 8.5 — down 1.0 from Loop 13's 36.0; the
   stopping condition of 9/10 everywhere was not met), and **Loop 21
   built Build 28 from its fix list: 210/210 tests, 0 failures** (APK
   md5 `dd28481abd47d80cf9a5d0a52306e4f5`), **verified live 8 Dec
   ~19:18** (pid 9266 alive, 0 FATALs): the pulled evidence line is
   full ink now (effective mean 2.24:1 → 2.47:1, stroke cores 5.78:1
   — the 3:1 mean target is not reachable by alpha alone, thin
   strokes edge-dilute it, but the line reads clearly at 1×); the
   trace-card void is cut from 98 px to 62 px (row pitch 28 → 32dp);
   the thumb is clamped inside the bar's end (centre 2060 → 2024,
   clearing the 03:21:30 tick paper by 10 px) with a visible 4dp
   rim; the "3 causes" gradient now clears 4.8:1 at both ends
   (6.50:1 / 6.21:1 live) and the filter-row checkmark clears 3:1
   (3.83:1); the timeline pins light coral mid-run (pay-gw +
   checkout, two stacked discs) and go dark once verified; the
   V-depth experiment re-ran on the current build (mirror at z −2.2
   renders clean and single in the done state) and a live re-roll
   (seed 1, INC-1, 86.0%) proved the wash stays flat — though the
   fault segment is fixed across seeds, so the guarded re-roll
   write+load path itself was never exercised live. A 39.5 s glide
   clip (`b28-glide.mp4`, recorded in the foreground) shows the
   playhead sweeping from the axis end back to the incident and then
   travelling forward to the clamped rest position; the camera stays
   locked-off because no camera move exists in PICO SDK 6.2.8.
   **Loop 21 runs no re-score; the judge count stays fifty-five.**
   Full record: `council-loops/loop-21/LOOP-21-IMPLEMENTATION-NOTE.md`.
   **Loop 22 re-scored Build 28 37.0/40** (Innovation 9.5, Spatial 9.0,
   Technical 9.5, Polish 9.0 — up 2.0 from Loop 20's 35.0, the highest
   total yet, above Loop 13's 36.0; the stopping condition of 9/10
   everywhere is MET for the first time, so the council loop series
   ends here by its own rule). Four fresh judges, none from Loop 20,
   scored from the evidence only — the first re-score with motion
   evidence, the 39.5 s foreground glide clip, which proved the sweep,
   the active pins and the live re-weighting. The parent independently
   re-verified the same clean APK ~19:40 (pid 14071 alive, 0 FATALs;
   parent frames content-identical to the coordinator's). **Loop 22
   brings the judge count to fifty-nine** (counted from the judge
   reports on disk: 59 main-line reports; 67 files in total including
   the 8 loop-5-agentic specialty reports). Full record:
   `council-loops/loop-22/SYNTHESIS.md`.

## How to verify

Clone this repo and read `council-loops/` — each loop has a
synthesis plus the independent judge reports. Check the commit
history: `6d68c65b` (first tracked snapshot, 29 Nov 14:51) and
`19882f75` (Waves 1/2a/2b + Wave 3 rewrite, 29 Nov 18:32). Builds
9–24 (Agent Investigator, auto-start, app-lifetime fixes, Fault
Ribbon, ribbon repair, playhead unification, Loop 8 fixes, Loop 9
ribbon move, Loop 10 Hairline timeline, Loop 11 seamless wash, Loop 12
timeline legibility, Loop 13 flip-race fix + full trace, Loop 14
light-glass redesign + Fault chip + clock coherence + V-depth fix,
Loop 15 translucent-glass look match + dead-band + thin histogram +
thin scrubber + done-state button removal, Loop 16 spec implementation:
16:10 window, neutral glass, bottom-right gradient ring, circular
thumb, filter row, stemless verdict floor, Loop 17 revised-spec
implementation: light-mode glass with dark charcoal ink, detached
room-attachment rail, 88dp solid thumb, six-panel filter row, timeline
pins, hero revision pill, 28dp trace pitch, Loop 18 timeline-only
fix round: pin-zone re-spacing, dots removal, evidence-line alpha,
full-width filter row, thumb rim) are in
the local tree and loop records (`council-loops/loop-5/`,
`loop-5-agentic/`, `loop-6/`, `loop-7/`, `loop-8/`, `loop-9/`,
`loop-10/`, `loop-11/`, `loop-12/`, `loop-13/`, `loop-14/` and
`loop-15/` — the Loop 13
decision panel, garble research and implementation note live in
`loop-12/`, the Loop 13 re-score synthesis and four judge reports
in `loop-13/`, and the Olly-directed glass design sprint
(`CONCEPTS.md` + renders) in `loop-13/glass-concepts/`; the Loop 15
implementation note and clean Build 23 APK live in `loop-14/`; the Loop 16
implementation note and clean Build 24 APK live in `loop-15/`; the Loop 17
implementation note and clean Build 25 APK live in `loop-17/`; the Loop 18
implementation note and clean Build 26 APK live in `loop-18/`); the follow-up GitHub
push carrying them is pending the build settling. The in-app Agent
Investigator (deterministic, labelled "no LLM, no cloud") is
documented in `council-loops/loop-5-agentic/`.

## Prompt logs / chat history

The rules (§4) name prompt logs or chat history as evidence the
sponsor may request. The full record is the Muse conversation for
this project (the Pico Space Program side chat), including every
coordinator brief and every judge report. It is exportable by the
entrant: Settings > Data Controls > "Download your agent data"
packages the chat transcript and workspace files. If the sponsor
requests it, the entrant will share a redacted export (credentials,
one-time codes and passwords removed) through the sponsor's own
channel. No raw chat transcripts, API keys, passwords or one-time
codes are in this repo or the submission.

## Framing

Part A clears eligibility and the Stage One gate; the lane is won on
the four Stage Two criteria against an almost-entirely-AI-built
field. The in-app Agent Investigator is a separate, deterministic
feature — it is not what this lane rewards.
