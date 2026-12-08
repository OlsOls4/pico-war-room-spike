# War-Room UI — System Rendering Constraints (PICO SDK 6.2.8, Compose, emulator)

Self-contained brief for revising the design spec. Every limit below was
verified live on the emulator (2160×2158 framebuffer). The app is native
Compose on PICO SDK 6.2.8; the UI lives in one 2D window (the "panel") plus
3D room attachments (the timeline bar, floor mirrors, filter row) in a fixed
living-room backdrop. There is no web view and no CSS.

## The surface, measured

- Frame: 2160×2158 px. Main window: 1280×800dp = 1676×1031 px on screen
  (aspect 1.618, ~16:10), spanning x 256–1932, y 560–1596.
- Panel scale: ~1.31 px per dp. Room scale: ~0.5–0.75 px per dp at z −2.2
  (room elements render MUCH smaller than their dp size — see §3).
- The top 128 px of the frame is the system ActionBar. Panel content must
  start below it (root top padding ≥ dp(80f)) or the headline hides behind it.
- The panel is a scrolling Column: content taller than the window scrolls or
  gets cut (a card was half-cut at the panel's bottom edge in an earlier
  build). The footer is currently hidden when the 3D Stage opens to free
  ~80dp. Content must fit the 800dp height.

## HARD LIMITS — cannot be worked around

1. **No backdrop blur.** True backdrop blur does not exist in PICO SDK
   6.2.8 (verified from the SDK; only `VideoBlurConfig` exists, video only).
   There is no `backdrop-filter`, no blur(), no saturate(). Frosted glass
   is built as translucent tint + opacity only. Any design whose look
   depends on blur will not reproduce; design the glass as tint + opacity
   + a 1px specular top-edge border + a soft shadow.
2. **The main window must stay rectangular.** A corner radius on the window
   background shows black corners. Inner cards CAN be rounded (20dp lands),
   buttons and pills CAN be full capsule. Only the outer window is square.
3. **No precisely-placed separate floating windows.** The system places
   windows; a second window cannot be positioned to ~20 px. A "detached
   ornament with room showing through the gap" is NOT achievable as a
   window. Detached elements must be either (a) 3D room attachments — the
   timeline bar works this way (36 px of real room between window and bar,
   bar wider than the window, 1893 px) — or (b) a distinct pill INSIDE the
   window with a gap of slab glass between it and the content (this is what
   the left rail currently is; it reads as an inset sidebar, not a floating
   ornament).
4. **The room backdrop is fixed and bright, and cannot be changed.** The
   emulator living room (bright wall, mid-grey sofa, curtains, shelves, wood
   floor) is not customisable. The slab over the wall renders (222–233) —
   nearly white. White text on light glass therefore fails: measured
   1.12–1.35:1 (headline 1.35:1, subtitle 1.20:1, eyebrow 1.12:1). See the
   contrast budget in §4 — the design must use dark text on light glass,
   or dark/solid backgrounds behind white text. Do not design white text on
   translucent light glass and expect it to read.
5. **A sofa button sits on the timeline bar in most boots.** The emulator
   room's sofa has a centre tufting button (~48–50 px grey disc, centre
   ≈(1100, 1650)) that overlaps the bar's top edge by ~20 px and clears the
   hairline by ~3–8 px. It is a boot artefact, not part of the app; it does
   not move between reboots of the same room spawn, and a clear disc likely
   needs a different room spawn. Layouts must tolerate a ~50 px grey disc
   sitting on the bar at centre.
6. **No interaction on the emulator.** Tap, swipe, hover and gaze do NOT
   register on the 3D panels (the emulator's virtual input service fails to
   attach). Hover states and drag (thumb drag, slider drag) cannot be
   demonstrated or tested. The demo must run hands-free (an in-app agent
   auto-starts and drives it). Do not design interactions that need a hand.
7. **The camera is fixed frontal.** No parallax, no camera moves; the clip
   is a locked-off static shot (window and bar bboxes identical across a
   54 s clip). Depth must come from static overlap + translucency, not
   camera motion.
8. **Textures must be file-based.** `TextureResource.create(Bitmap)` does
   NOT render in SDK 6.2.8 (proven live, five variants). Any texture or
   gradient image in the room must be loaded from a file (assets or
   storage), not created from a bitmap at runtime.
9. **Render cadence is below 30 fps.** Measured ~74% distinct frames in a
   30 fps capture. Sub-300 ms animations may not read in the recorded clip.
   Design motion to be visible at ~200–300 ms per step or slower.
10. **SF Pro is unavailable.** The app uses the system sans font. Tabular
    numerals ARE available (`fontFeatureSettings = "tnum"`).

## SIZES — room vs panel (the most common trap)

Room attachments render at ~0.5–0.75 px/dp; the panel renders at ~1.31
px/dp. To get a given pixel size in the ROOM, size it ~2× in dp:

- Thumb: 44dp renders ~24–35 px (1.1–1.6% of frame height). The reference
  thumb is ~45 px in a 1143 px frame (3.9%). To reach ~3.9% in the room,
  size the thumb ~88dp.
- Filter row: 1300dp renders ~653–680 px (0.30–0.31 frame width), pills
  clustered in the centre third. To span the 1893 px bar, the row needs
  ~2600dp in room units, with glyphs ≥14 px to pass the 1× legibility bar
  (current filter-row glyphs are 9–12 px and fail it).
- Ring: 180dp renders ~219–233 px (22.6% of window height). The reference
  ring is 266 px (23.3% of frame height). 180dp is the largest that fits
  the hero card with its title + tally.

## CONTRAST BUDGET — measured on the real backdrop (direct pixels)

- White text on light slab: 1.12–1.35:1 — FAILS (reads only via drop shadow).
- White text on neutral card (black @12%): 2.28:1 — FAILS 3:1 and 4.5:1.
  (The previous dark trace card cleared 4.5:1; the neutral-glass trade
  cost it.)
- White text on solid SignalRed #D93A1E: 4.59:1 — PASSES.
- White text on • LIVE pill (coral @35%): 3.52:1 — passes 3:1.
- White text on translucent emerald @35%: 1.96:1 — FAILS. (The previous
  solid-green badge was 5.4:1.)
- Dark charcoal #1C1C1E on frosted white @90%: passes easily.
- Coral / amber / green as TEXT on light glass: 1.07–1.67:1 — invisible as
  text; they survive only as dots, pills, bars and the ring.
- Rule of thumb: white text needs a solid/dark background or a text
  shadow; light glass needs dark text. Translucent tints (@35%) do NOT
  give text contrast — use solid or @60%+ fills for badges and pills that
  carry text.

## WHAT WORKS — design toward these

- Translucent tint + opacity (real blending modes: TRANSPARENT, ADD, FADE;
  `setOpacity`). This is the glass.
- 1px specular top-edge borders + soft shadows. These are what make the
  glass read as glass.
- Canvas gradients: arcs with rounded caps, bars, progress fills — all
  landed (ring arc, sparkline spikes, progress track).
- Gradient text (linear-gradient Brush in an AnnotatedString) — landed.
- Text shadows (`TextStyle` shadow) — landed; currently what carries all
  white text.
- Tabular numerals — landed.
- Full-capsule pills/buttons, 20dp inner-card radii — landed.
- The timeline bar as a detached room object (36 px of room between window
  and bar, bar wider than the window) — landed, the strongest depth cue.
- Floating verdict mirrors on the floor plane at staggered depths — landed.
- The 16:10 window (1280×800dp) — landed.

## WHAT TO CHANGE IN THE SPEC (for the revising model)

1. Remove `backdrop-filter: blur()` entirely; specify glass as tint +
   opacity + specular border + shadow.
2. Make the main window rectangular; keep radii on inner cards (20dp) and
   pills (capsule) only.
3. Give the rail a real home: either a 3D room attachment to the left of
   the window with actual room showing through, or accept it as an inset
   pill inside the window (and stop calling it detached).
4. Choose ONE text strategy and hold it: dark text on light glass, OR
   white text on dark/solid glass. Do not mix white text onto translucent
   light glass. If a badge must carry white text, make its fill solid or
   @60%+ (translucent @35% fails).
5. Size every room element ~2× in dp (thumb ~88dp, filter row ~2600dp)
   and keep room glyphs ≥14 px.
6. Fill the 800dp window or shrink it: the current layout leaves ~192 px
   of empty slab below the cards and ~190 px empty inside the hero card.
   Put the slack into the spec's 24–28 px card padding instead.
7. Keep the timeline bar as the detached room object; keep the floor
   mirrors; tolerate the sofa disc on the bar.
8. Do not specify hover, drag or tap interactions — the demo runs
   hands-free.
9. Keep the real content: 8-step trace, 03:21 fix time (not 02:21), tally
   64/119/9/8, fix line "error rate 61% → 9% in 90s" verbatim, pre-agent
   split 82.9/10.9/6.2 revising to post-agent 87.5/11.5/1.0.
