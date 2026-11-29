package com.pico.warroom.ui

import androidx.compose.ui.graphics.Color
import com.pico.warroom.R
import com.pico.warroom.ServiceState

/** Mission-control palette (DESIGN-SPEC §7) as Compose colours. */
val Paper = Color(0xFFF4EFE6)
val Ink = Color(0xFF1A1D21)
val MutedInk = Color(0xFF5C6470)
val CardBg = Color(0xFFFFFFFF)
val CardBorder = Color(0xFFD8D2C4)
val SignalRed = Color(0xFFD93A1E)
val Amber = Color(0xFFD98E04)
val FixTint = Color(0xFFE6F4EA)
val FixGreen = Color(0xFF1E7A3C)
val RejectedBg = Color(0xFFEDE8DB)
val TrackBg = Color(0xFFE3DCCB)

/**
 * Concept 1 — frosted glass. Warm paper as a tint over glass, NEVER an
 * opaque slab. True backdrop blur is unavailable in this SDK's Compose
 * fork (no blur/backdrop API in the design or foundation AARs), so the
 * honest fallback is translucent tint + soft shadow.
 */
val GlassPaper = Color(0xCCF4EFE6) // paper at 80%
val GlassWhite = Color(0xBFFFFFFF) // white at 75%
val GlassFixTint = Color(0xBFE6F4EA) // fix tint at 75%
val GlassRejected = Color(0xB3EDE8DB) // rejected bg at 70%

/** A service state's colour, from the bundle's own hex. */
fun stateColor(state: ServiceState): Color =
    Color(android.graphics.Color.parseColor(state.colorHex))

/** Rank colour: #1 signal red, #2 amber, #3 ink (DESIGN-SPEC §1/§3). */
fun rankColor(rank: Int): Color = when (rank) {
    1 -> SignalRed
    2 -> Amber
    else -> Ink
}

/** State icon for a crossed chain node (DESIGN-SPEC §6). */
fun stateIconRes(state: ServiceState): Int = when (state) {
    ServiceState.OK -> R.drawable.ic_check_circle
    ServiceState.DEGRADED -> R.drawable.ic_warning
    ServiceState.DOWN -> R.drawable.ic_cross_circle
    ServiceState.RECOVERING -> R.drawable.ic_clock
}
