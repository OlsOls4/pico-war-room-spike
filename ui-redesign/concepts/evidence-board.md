# Evidence Board — triage screen concept

![Evidence board triage screen](sandbox://workspace/hackathon-ideation/pico-space-program/ui-redesign/concepts/evidence-board.png)

## What it is

A detective's forensic corkboard replaces the terminal. The whole triage screen *is* the board: a kraft-paper header ("200 lines -> 3 causes", kept 64 · duplicate 119 · stale 9 · unrelated 8) stamped TRIAGED; three manila cause cards pinned at slight angles, each physically strung with red thread to its pinned evidence slips; rubber stamps do the verdicts (CONFIRMED on #1 Payment gateway timeout 82.9%, WEAKENS on #3 Bad deploy v2.14.3 6.2%); GRAB is a solid red button, REJECT an outlined one. The time axis is a tape-measure ruler along the bottom (03:12:00–03:21:30) with service tags hanging from it on thread — pay-gw, checkout, inventory in red (fault crossed them), auth, db, shipping in cream with ticks — and a pinned FIX note: "error rate 61% → 9% in 90s". Warm, tactile, human: the opposite of a glowing terminal. Every number and log line is the fixed content, unchanged.

## Why it would win

- **Innovation & Creativity (25%):** the metaphor *is* the product idea made visible — triage as detective work, evidence physically connected to its conclusion. No other entry will look like this; it is instantly memorable in a judging queue of dark dashboards.
- **Spatial Experience Design (25%):** a board is a spatial object by nature — cards at angles, thread in depth, tags hanging below the ruler. It justifies VR instead of merely occupying it, and the grab/reject interaction (take a card off the board / stamp-and-slide it aside) maps naturally onto the existing grab mechanic.
- **Polish & Presentation (25%):** reads at a glance with sound off. One warm palette, one huge hierarchy (header → 82.9% → evidence), stamps as instant verdicts. A judge pausing the <3 min video at any second can parse the whole state in ~2 seconds.
- **Technical Implementation (25%):** neutral-to-positive — it needs no new tech, only art direction (see below), so it cannot break the working build.

## What it costs to implement (Android Views)

**Effort: Medium** — no new screens, no new logic, no Compose; purely reskin + a few custom drawables. Roughly a day of focused work, most of it drawable assets.

- **Colours:** cork `#8A6D4B`/`#7A5C3E` board, kraft `#E8DCC3` / manila `#F2E8CF` cards, ink `#2B2118`, thread/stamp red `#B3271E`, GRAB solid red `#B3271E` with white text, REJECT outlined red. Replace `#101418` background and `#4CC38A` accent wholesale.
- **Type:** monospace for everything (evidence + body) — Android's built-in `monospace` / `Typeface.MONOSPACE` is enough; bold monospace for the header and percentages. No custom font download needed (a typewriter font like Courier Prime would be a nice-to-have, not a requirement).
- **Drawables:** (1) cork texture — a tiled 9-patch / repeating bitmap or a flat brown with noise drawable; (2) torn-paper card edges — a 9-patch with a rough edge, or plain rounded-rect with a slight rotation (`android:rotation="-1.5"`) for the pinned feel; (3) push-pins — small circle drawables (red/blue/brass) as `ImageView`s; (4) red thread — a thin `View` line or a custom `onDraw` line between card and evidence slip (simplest: a 2dp red `View` rotated to the angle, or a `ShapeDrawable` line); (5) rubber stamps — rotated `TextView`s with a red stroke border, letter-spacing, and ~15° rotation, shown/hidden by state; (6) tape-measure ruler — a horizontal `SeekBar` restyled with a tick-mark drawable + cream track, service tags as small `TextView`s with red/cream backgrounds hanging below it.
- **Layout changes:** keep the existing `LinearLayout` structure (header → cards → timeline); add rotation to cards, swap card backgrounds to kraft drawables, move evidence lines into smaller "slip" sub-cards inside each cause card, restyle GRAB/REJECT buttons (solid vs outlined red). The fix panel becomes a small pinned note `TextView`. Reject animation: stamp appears + card translates/slides aside — both are plain `ViewPropertyAnimator` calls.
- **No-goes avoided:** no shaders, no Compose, no physical-device features; all of the above runs in the emulator.

## Risks

- **Texture noise vs legibility:** cork grain behind text can muddy small typewriter lines at video resolution. Mitigation: keep the grain only on the board background, never under text — all text sits on solid kraft slips. If the emulator renders the texture too busy, fall back to flat cork brown.
- **Rotation + small text:** tilted cards look great but tilted *evidence* text hurts readability. Mitigation: rotate the card container by ≤2°, keep evidence slips themselves upright (or rotate ≤1°).
- **Red overload:** red thread + red stamps + red GRAB + red tags can bleed into one red mass, especially under video compression. Mitigation: one red per element type (thread thin, stamp outlined, GRAB solid) and keep everything else warm neutrals; test a still frame from the actual emulator capture before committing.
- **Thread lines in code:** connecting thread between card and slip is the fiddliest piece — a rotated `View` needs manual positioning per screen size. Mitigation: keep threads short and near-vertical (slip directly below its card, as in the mockup); if alignment proves fragile, drop the literal thread and keep pins + stamps, which carry 80% of the look.
- **Known mockup flaw:** in the generated hero image one evidence line renders "connect_tionect=30s" (garbled "connect_timeout=30s") — a generation artefact, not a design choice; the real UI uses the correct fixed text.

## Verdict

Highest-differentiation direction of the set: it turns the app's core verb (pin evidence to a cause) into its visual identity, reads instantly on muted video, and costs a reskin rather than a rebuild.
