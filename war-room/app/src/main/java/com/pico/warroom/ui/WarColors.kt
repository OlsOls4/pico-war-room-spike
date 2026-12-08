package com.pico.warroom.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Color
import com.pico.warroom.R
import com.pico.warroom.ServiceState

/**
 * Loop 14 — LIGHT frosted glass (Olly's reference
 * ~/workspace/user/files/14547_4_jgus.jpg, 30 Nov 20:34; supersedes
 * the dark-glass brief). Light translucent grey-white glass, WHITE
 * text throughout.
 *
 * Loop 15 (Olly 30 Nov 21:19: "They still look very different. You
 * need to match this UI.") — Build 22's slab was #5A5A5A @82%, a
 * nearly opaque grey box (curtain-strip std 5.4 vs the reference's
 * 31.3; slab median 108 vs the reference's 179). The reference's
 * own measured structure (b23-gap.py, ~/workspace/pico-mac):
 * slab header (179,172,169) white 2.24:1, hero card (154,140,136)
 * 3.24:1, hist card (132,128,125) 3.91:1, trace card (101,95,92)
 * 6.28:1, rail (156,144,139), pill bar (149,116,115) — a luminance
 * GRADIENT, slab lightest, trace card darkest, texture surviving
 * everywhere (std 25–42). The Loop 15 palette reproduces that
 * gradient with two-layer sRGB blends over the measured emulator
 * room (wall (140,138,133) worst case, sofa (97,97,92)):
 * slab WHITE @33% → ~178 over wall (white 2.1:1, the reference's
 * own band — recorded, not claimed as passing 4.5:1); hero
 * #6B6B6B @40% → ~150 (3.0:1); hist #555555 @42% → ~139 (3.5:1);
 * trace #2E2E2E @55% → ~105 (5.4:1, clears 4.5:1); rail #6B6B6B
 * @33% → ~155; pill bar #C8C8C8 @42% over the wood floor.
 * White text on the slab/headline reads ~2.1–2.3:1 — the
 * reference's own value (2.24:1) — and is carried by the
 * [GlassTextShadow] halo (the reference's soft glow) plus size
 * (36sp headline). Body text lives on the CARDS, where the trace
 * card clears 4.5:1 and hero/hist sit at 3.0–3.9:1 (large/medium
 * text, shadow-assisted). Amber and GreenBright are NO LONGER
 * text colours on the light glass (amber 1.07:1, green 1.18:1 on
 * the slab — invisible); they survive as dots, pills, bars and
 * the ring. Coral "3 causes" stays coral (1.31:1 on the slab) —
 * the reference's own treatment (its coral reads 1.20:1), large
 * bold, hue-carried. True backdrop blur does NOT exist in PICO
 * SDK 6.2.8 — built glass is translucent tint + opacity
 * (UnlitMaterial TRANSPARENT / Compose alpha).
 *
 * Opacity ladder (bigger surface = more translucent now, as in the
 * reference): slab 33% < rail 33% < hero 40% < hist 42% < trace
 * 55% — the deeper the content, the darker the glass. Inner cards
 * sit ON the slab, so their backdrop is the slab's already-light
 * composite, not the raw room.
 *
 * Two greens, each used where it clears: GreenBright (#4CD964) for
 * green dots/icons on glass (never as text on the light slab);
 * FixGreen (#1E7A3C) as a pill BACKGROUND under white text (5.4:1
 * — white on the bright green would be 1.8:1).
 *
 * The ONE place ink text survives: the clock pill (playhead) and
 * the tick end pills are OPAQUE light (FrostWhite / Paper) with ink
 * text — the reference's own exception (its "03:12"/"03:21:30"
 * pills are dark text on light glass).
 *
 * Loop 16 (Olly's written spec, 30 Nov 21:53 — visionOS / Liquid
 * Glass): the inner bento cards go NEUTRAL — black @12%
 * ([GlassNeutralCard]), replacing the Loop 15 hero/hist/trace
 * tints (the trace card's #2E2E2E @55% was a muddy dark fill; the
 * spec forbids opaque #222/#333). The slab stays WHITE @33% and
 * the pill bar #C8C8C8 @42%. White text on the neutral cards reads
 * only ~2.8:1 over the wall / ~3.8:1 over the sofa (two-layer,
 * measured — see Loop14Test) and does NOT clear 4.5:1 anywhere;
 * it is carried by the text shadow + size, as the reference's own
 * glass is. The rail matches the slab glass now (WHITE @33%).
 * True backdrop blur still does NOT exist in PICO SDK 6.2.8.
 *
 * Loop 17 (Olly's REVISED SPEC, 30 Nov 23:18 — Apple Light-Mode
 * Translucent Glass with DARK CHARCOAL typography, written against
 * the rendering-constraints doc): the Loop 16 white-on-neutral-glass
 * strategy measured 1.12–1.35:1 live and is abandoned. The slab is
 * now #F7F8FA @80% ([SlabLight]), the inner cards #FFFFFF @66%
 * ([CardLight]), and ALL text is dark charcoal #1C1C1E (primary)
 * or #52525B (secondary) — the single contrast rule is dark ink on
 * light glass; white ink only on solid ≥85–100% dark/semantic
 * fills (New Incident #1C1C1E, badge #1A6E36 opaque, LIVE/Fault
 * #D93A1E @92%). The gradient "3 causes" is now deep crimson→
 * orange (#A81E12 → #9C3A0C — Loop 21 darkened from the spec's
 * #C22014 → #CC4B14), the ring gradient coral→amber
 * (#E8432E → #F59E0B) on a black-@10% track. The layout budget is
 * exact (84 top + 88 header + 16 gap + 588 bento + 24 bottom =
 * 800dp; the bento is hero 588 full height, right column telemetry
 * 216 + 16 + trace 356). The rail leaves the panel: it is a 3D
 * ROOM ATTACHMENT now (detached, floating left of the window —
 * the image governs), so RAIL_GAP_DP no longer applies. The room
 * mirrors keep their white-on-grey-glass treatment (they sit on
 * dark wood, where dark ink would not read — the revised spec's
 * "light glass + dark ink" for mirrors is a palette-continuity
 * suggestion, not a contrast requirement; legibility wins).
 */
val Ink = Color(0xFF1A1D21) // ink — only on opaque-light surfaces now
val White = Color(0xFFFFFFFF)
val MutedLight = Color(0xFFE8E8E8) // secondary white text on glass
val Coral = Color(0xFFFF6B4A) // "3 causes" / #1 share / GRAB / FAULT / LIVE
val AmberLight = Color(0xFFF5A623) // #2/#3 shares, stale tally dot
val GreenBright = Color(0xFF4CD964) // verified text/icons on glass
val FixGreen = Color(0xFF1E7A3C) // green pill background under white text (kept; the Fix Verified badge now uses FixVerifiedGlass)
val Emerald = Color(0xFF34C759) // spec emerald — checkmarks + the 119 tally dot + the filter-row checks
val BlueDot = Color(0xFF0A84FF) // unrelated tally dot (spec blue; replaces PurpleDot)
val SignalRed = Color(0xFFD93A1E) // Fault chip + agent-cursor chip background
val Charcoal = Color(0xFF1C1C1E) // dark text on the frosted-white New Incident button

/** Loop 16 — the spec's neutral translucent glass for the inner bento cards: black @12%. */
val GlassNeutralCard = Color(0x1F000000)
/** Loop 16 — the • LIVE pill: coral @35%. */
val LivePill = Color(0x59FF5550)
/** Loop 16 — the Fix Verified badge: emerald-to-teal @35% (rgba(52,199,89,0.35)). */
val FixVerifiedGlass = Color(0x5934C759)
/** Loop 16 — the room's circular playhead thumb: white @60%. */
val ThumbGlass = Color(0x99FFFFFF)

/** Light frosted glass tints (hex consts pin the palette for tests). */
const val GlassLightSlabHex = "#FFFFFF"
const val GlassLightCardHex = "#6B6B6B"
const val GlassLightHistCardHex = "#555555"
const val GlassLightTraceCardHex = "#2E2E2E"
const val GlassLightBarHex = "#C8C8C8"
const val GlassLightChipHex = "#767676"
const val GlassNeutralCardHex = "#000000"
const val CoralHex = "#FF6B4A"
const val AmberLightHex = "#F5A623"
const val GreenBrightHex = "#4CD964"
const val FixGreenHex = "#1E7A3C"
const val EmeraldHex = "#34C759"
const val BlueDotHex = "#0A84FF"
const val LivePillHex = "#FF5550"
const val FixVerifiedGlassHex = "#34C759"
const val FaultChipRedHex = "#D93A1E" // white "Fault" text on it: 4.6:1
const val FaultDarkRedHex = "#9E1B0F" // shallowest red clearing 3:1 on the light bar

/** Loop 16 — ring gauge diameter: 180dp (spec §6, bottom-right hero ring). */
const val RING_GAUGE_SIZE_DP = 180
/** Loop 16 — the detached rail's gap from the main content: 20dp of slab glass. Loop 17: the rail is a room attachment now; this const is retained for the Loop 16 record only. */
const val RAIL_GAP_DP = 20

// ---- Loop 17 — Apple Light-Mode Translucent Glass, dark charcoal ink ----

/** Primary ink: dark charcoal #1C1C1E on light glass (>10:1 per the revised spec §2). */
val InkPrimary = Color(0xFF1C1C1E)
/** Secondary / metadata ink: #52525B on light glass (>5.5:1 per §2). */
val InkSecondary = Color(0xFF52525B)
/** The revised spec's "3 causes" gradient: deep crimson → orange. Loop 21 — both ends DARKENED: the spec's #C22014 → #CC4B14 read 4.60:1 / 4.23:1 live (B25), below the spec's own >4.8:1 claim (which was computed from the crimson end alone). #A81E12 → #9C3A0C model 5.66:1 / 5.35:1 over the wall, 5.21:1 / 4.92:1 over the sofa — both ends clear 4.8:1 on the header band. The hue sweep (crimson → burnt orange) is unchanged; only the depth moved. The fix metric and the closing-card gradient use the same start. */
val CausesGradientStart = Color(0xFFA81E12)
val CausesGradientEnd = Color(0xFF9C3A0C)
/** The ring's gradient arc: coral → amber. */
val RingGradientStart = Color(0xFFE8432E)
val RingGradientEnd = Color(0xFFF59E0B)
/** Main window slab: #F7F8FA at 80% (§1). */
val SlabLight = Color(0xCCF7F8FA)
/** Inner bento cards: #FFFFFF at 66% (§1). */
val CardLight = Color(0xA8FFFFFF)
/** Service pills / filter-row pills: #FFFFFF at 72% (§2). */
val PillLight = Color(0xB8FFFFFF)
/** Secondary (Reset / Reject / Pause) button fill: #FFFFFF at 75% (§2). */
val ButtonLightGlass = Color(0xBFFFFFFF)
/** Checkmark green (opaque #1A6E36): the tally ✓, the service-pill ✓, the ChainRow ✓ (§2, §4D) — and the Fix Verified badge fill (opaque, not the spec's 92%: at 92% over the light slab the OLD #1E7E3E badge read 4.54:1, below the spec's own >5.1:1 claim; opaque is 5.11:1 — see Loop14Test). Loop 21 — darkened #1E7E3E → #1A6E36: the filter-row checkmark read 2.94:1 on the pill (0.06 below the 3:1 graphic floor); the darker green models 3.63:1, and the opaque badge's white-on read improves 5.11:1 → 6.31:1. */
val CheckGreen = Color(0xFF1A6E36)
/** Fault pill (room filter row): signal red #D93A1E at 92% — over the DARK WOOD the translucency darkens the red, so white reads 5.03:1 (above the spec's 4.59:1 claim). The • LIVE pill, over the LIGHT card, uses opaque SignalRed instead: at 92% it reads 4.19:1, below 4.5:1; opaque is 4.59:1. The rule is the contrast, not the opacity: 92% only where the background is dark. */
val FaultRed92 = Color(0xEBD93A1E)
/** Telemetry tally dots: stale #E67E22, unrelated #2563EB (§4D). */
val TallyOrange = Color(0xFFE67E22)
val TallyBlue = Color(0xFF2563EB)
/** Ring track: #000000 at 10% (§4C). */
val RingTrack = Color(0x1A000000)
/** Border for secondary buttons on light glass: #000000 at 14% (§2). */
val ButtonBorder = Color(0x24000000)
/** Inset revision pill fill: #000000 at 5% (§4C). */
val RevisionPillFill = Color(0x0D000000)
/** Progress / sparkline track: #000000 at 10% (§4D). */
val TrackLight = Color(0x1A000000)

/** Loop 17 hex consts (pin the palette for tests). */
const val SlabLightHex = "#F7F8FA"
const val CardLightHex = "#FFFFFF"
const val InkPrimaryHex = "#1C1C1E"
const val InkSecondaryHex = "#52525B"
const val CausesGradientStartHex = "#A81E12" // Loop 21 — was #C22014 (4.60:1 live, below the spec's >4.8:1 claim)
const val CausesGradientEndHex = "#9C3A0C" // Loop 21 — was #CC4B14 (4.23:1 live)
const val RingGradientStartHex = "#E8432E"
const val RingGradientEndHex = "#F59E0B"
const val BadgeGreenHex = "#1A6E36" // Loop 21 — was #1E7E3E (filter checkmark 2.94:1)
const val TallyOrangeHex = "#E67E22"
const val TallyBlueHex = "#2563EB"

/** Loop 17 — the exact layout budget (§3): 84 top + 88 header + 16 gap + 588 bento + 24 bottom = 800dp. */
const val PANEL_TOP_PADDING_DP = 84
const val HEADER_HEIGHT_DP = 88
const val BENTO_HEIGHT_DP = 588
const val TELEMETRY_HEIGHT_DP = 216
const val TRACE_HEIGHT_DP = 356
/** Loop 21 — trace-row pitch 32dp (was 28dp): the done card's inner height is 316dp (356 − 2×20 padding); fixed overhead is ~50dp (header ~22 + differentiator ~20 + 8 top pad), so 8 rows at 32dp fit at 306dp with 10dp slack, and the mid-state max (6 rows + ~58dp buttons) at 300dp. The 28dp pitch left ~98px of void below row 8; 32dp is the largest pitch that still fits — it shrinks the void by ~42px. Pinned by Loop21Test.traceRowPitchFillsCard. */
const val TRACE_ROW_PITCH_DP = 32
/** Loop 17 (§6) — the confidence ring sweeps from the old share to the new one over 350ms (≥250ms cadence), so the 82.9% → 87.5% revision reads as a beat, not a jump. */
const val RING_SWEEP_MS = 350L

/** Loop 15 — the reference's luminance gradient, as two-layer blends. */
val GlassLightSlab = Color(0x54FFFFFF) // WHITE at 33% — hero panel slab
val GlassLightCard = Color(0x666B6B6B) // #6B6B6B at 40% — hero card (Loop 15; Loop 16 hero/hist/trace use GlassNeutralCard)
val GlassLightHistCard = Color(0x6B555555) // #555555 at 42% — histogram card (Loop 15; superseded by GlassNeutralCard in Loop 16)
val GlassLightTraceCard = Color(0x8C2E2E2E) // #2E2E2E at 55% — trace card (Loop 15; superseded by GlassNeutralCard in Loop 16)
val GlassLightBar = Color(0x6BC8C8C8) // #C8C8C8 at 42% — pill bar (light)
val GlassLightRail = Color(0x54FFFFFF) // Loop 16 — WHITE at 33%: the rail matches the main window's frosted material (was #6B6B6B @33%)
val GlassLightChip = Color(0x8C767676) // #767676 at 55% — mirrors/chips
val FrostWhite = Color(0xEBFFFFFF) // clock pill: white at 92%, opaque

/**
 * Loop 15 — the reference's soft glow: a dark halo behind white
 * text on the translucent glass, keeping it readable over the room
 * (the reference's white headline reads only 2.24:1 on its own
 * glass). Applied via TextStyle(shadow = ...) on the panel's white
 * texts; the PICO design Text accepts a style parameter.
 */
val GlassTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.45f),
    offset = Offset(0f, 2f),
    blurRadius = 8f,
)

/** Legacy names, re-pointed at the light glass (call sites unchanged). */
val Paper = Color(0xFFF4EFE6) // opaque light — tick pills only now
val MutedInk = MutedLight
val CardBg = Color(0xFFFFFFFF)
val CardBorder = Color(0x66FFFFFF) // white at 40% — dots / bar segments
val Amber = AmberLight
val FixTint = Color(0xFFE6F4EA)
val RejectedBg = Color(0xFFEDE8DB)
val TrackBg = Color(0x4DFFFFFF) // white at 30% — for/against track on glass
val GlassPaper = GlassLightSlab
val GlassWhite = GlassLightCard
val GlassFixTint = GlassLightCard
val GlassRejected = GlassLightCard

/** A service state's colour, from the bundle's own hex. */
fun stateColor(state: ServiceState): Color =
    Color(android.graphics.Color.parseColor(state.colorHex))

/** Rank colour: #1 coral, #2 amber, #3 white (Loop 14 light glass). */
fun rankColor(rank: Int): Color = when (rank) {
    1 -> Coral
    2 -> AmberLight
    else -> White
}

/** State icon for a crossed chain node (DESIGN-SPEC §6). */
fun stateIconRes(state: ServiceState): Int = when (state) {
    ServiceState.OK -> R.drawable.ic_check_circle
    ServiceState.DEGRADED -> R.drawable.ic_warning
    ServiceState.DOWN -> R.drawable.ic_cross_circle
    ServiceState.RECOVERING -> R.drawable.ic_clock
}

/**
 * For/against bar segments for a cause card / room mirror. Returns the
 * (weight, isSupport) pairs to render — only sides with live lines.
 * Compose `Modifier.weight(0f)` throws IllegalArgumentException, so a
 * side with zero live lines must be OMITTED, not rendered at weight 0.
 * Build 10 crashed at WarRoomPanel.kt:865 the first time the agent
 * scrubbed back (step 3, 03:14:20, L055 excluded): C1 had 14 live
 * support and 0 live contradict, C2 had 1 and 0 — the contradict Box
 * was built with weight(0f). At rest (03:21:30) every cause has both
 * sides > 0, so the crash hid until the first scrub. Empty when there
 * are no live lines at all (caller renders the TrackBg fallback).
 */
fun forAgainstSegments(liveSupport: Int, liveContradict: Int): List<Pair<Float, Boolean>> {
    val segments = ArrayList<Pair<Float, Boolean>>(2)
    if (liveSupport > 0) segments += liveSupport.toFloat() to true
    if (liveContradict > 0) segments += liveContradict.toFloat() to false
    return segments
}

/**
 * Ring-gauge sweep for a share: 87.5% → 315°. Pure function (Loop 14
 * test pins it); the gauge draws [ringGaugeSweepDegrees] from the top.
 */
fun ringGaugeSweepDegrees(sharePercent: Double): Float =
    (sharePercent / 100.0 * 360.0).toFloat().coerceIn(0f, 360f)
