package com.pico.warroom.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Duration
import java.time.Instant
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.warroom.AgentAction
import com.pico.warroom.R
import com.pico.warroom.RankedCause
import com.pico.warroom.RoomUiState
import com.pico.warroom.STAGE_ROOM_ID
import com.pico.warroom.ServiceState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Loop 3 — the control panel (DefaultWindowContainer): the full triage
 * UI ported from MainActivity (Views) to Compose. Behaviour and state
 * calls are identical to the Views version; only the toolkit changed.
 *
 * Loop 14 (Olly's reference, 30 Nov 20:34 — LIGHT frosted glass,
 * ~/workspace/user/files/14547_4_jgus.jpg): the panel is the
 * reference's hero panel — headline + subtitle + Reset (glass) /
 * New Incident (white solid) top-right, green "✓ Fix Verified"
 * pill (done only), two-column body (hero #1 card with the ring
 * gauge left; collapse histogram + Agent trace right), a 5-icon
 * rail at the left edge, white text on light frosted glass. The
 * old #2/#3 panel cards are gone (room mirrors only — the hero
 * card always shows the current leader with GRAB/REJECT, and
 * rejecting re-ranks via the same scorer). The old standalone
 * scrub slider is gone as a row — its function lives in the
 * histogram card's mini-scrubber (same driver, same value).
 *
 * This is the interaction surface — adb tap is proven to work on it.
 * The room's panels are read-only mirrors; every control lives here.
 */
@Composable
fun WarRoomPanel(ui: RoomUiState, modifier: Modifier = Modifier) {
    // Subscribe: every mutation bumps ui.version, so the derived
    // getters below are re-read.
    @Suppress("UNUSED_VARIABLE")
    val version = ui.version

    val navigator = LocalSpatialNavigator.current
    val scope = rememberCoroutineScope()

    // Auto-open the Stage once per process; the ENTER THE ROOM button
    // below is the fallback if the auto-open fails.
    // Build 7: StageStyle.Mixed, NOT Full. Per the 6.2.8 SDK docs Full
    // means "App takeover all display, video passthrough will be
    // turned off" — that is why the Stage was a black void at
    // immersion 0 (logcat: SeeThrough needsPass=false). Mixed mixes
    // virtual content with video passthrough, and immersion 0 shows
    // the real room: on a real headset the user's room, in the
    // emulator the emulator's simulated living room.
    LaunchedEffect(Unit) {
        if (!ui.stageOpened) {
            try {
                navigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Mixed)
                // Loop 16 — only mark it opened on success: on
                // failure the footer ENTER THE ROOM button below is
                // the fallback, and it only shows while !stageOpened.
                ui.stageOpened = true
            } catch (e: Exception) {
                // Fallback button below re-opens it; never crash the panel.
            }
        }
    }

    // Collapse staging driver (~7s, Loop 1 Wave 2a, ported faithfully).
    StagingDriver(ui)

    // Agent Investigator driver (Loop 5, Workstream B).
    AgentDriver(ui)

    // Chip side-flip driver (Loop 11): the frontier/cursor chip
    // slides across the pill when it flips sides at the midpoint,
    // instead of popping in one frame.
    ChipFlipDriver(ui)

    // Agent Investigator auto-start (Loop 5 auto-start): the agent
    // investigates on its own once staging completes, no tap needed.
    AgentAutoStart(ui)

    // Fix-verification driver (4s scrub 03:17 → 03:21:30).
    LaunchedEffect(ui.verifyRunId) {
        if (!ui.fixApplying) return@LaunchedEffect
        try {
            animateFraction(4000) { ui.verifyProgress(it) }
            ui.completeVerify()
        } catch (e: CancellationException) {
            // User took over mid-flight; the state already reflects it.
        }
    }

    Column(
        modifier = modifier
            // Loop 17 — Apple Light-Mode glass: the slab is #F7F8FA
            // @80% (SlabLight), strictly rectangular (0dp — the
            // window is opaque, so rounded slab corners would
            // render black), a 1dp white @30% hairline border and a
            // 1dp white @85% specular top edge (drawn over the
            // border). The soft outer drop shadow the spec wants is
            // a window-level effect — not drawable from inside the
            // window's own content — so it is NOT attempted.
            // Root top padding 84dp (§1: clears the 128px system
            // ActionBar); never below dp(80f).
            // The exact budget (§3): 84 top + 88 header + 16 gap +
            // 588 bento + 24 bottom = 800dp, non-scrolling. The
            // verticalScroll below is a SAFETY NET only: the main
            // state fits exactly (scroll offset 0, verified live),
            // and it activates only in the manual-reject transient
            // state, where rejected cards would otherwise clip
            // below the fixed 800dp window.
            .background(SlabLight)
            .border(1.dp, White.copy(alpha = 0.30f))
            .drawBehind {
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(0f, 0.5f),
                    end = Offset(size.width, 0.5f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(start = 20.dp, top = PANEL_TOP_PADDING_DP.dp, end = 24.dp, bottom = 24.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        // Loop 17 — the header is a FIXED 88dp block (§3): left
        // "200 lines → 3 causes" (30sp Bold; "3 causes" in the
        // deep crimson→orange gradient #A81E12 → #9C3A0C, Loop 21) +
        // subtitle "INC-4815 · Seed 4815 · 03:14–03:16 UTC"
        // (13sp #52525B); right Reset (38dp light glass) + New
        // Incident (38dp solid #1C1C1E) on row 1, and the Fix
        // Verified badge (28dp opaque #1A6E36, white, 12sp
        // Medium, "✓ Fix Verified · 03:21") right-aligned 8dp
        // below on row 2. No divider (the spec has none) and no
        // status-text line (it would break the exact budget — the
        // state it carried is visible in the cards and trace).
        // NOTE: the rail is GONE from the panel — it is a 3D room
        // attachment now (the image governs: detached, floating
        // left of the window). The content area is the full width
        // the rail freed (bento 42/58 of 1236dp).
        Row(
            modifier = Modifier.fillMaxWidth().height(HEADER_HEIGHT_DP.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = collapseHeadline(ui.collapseLabelText),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                Text(
                    text = ui.incidentMetaText,
                    fontSize = 13.sp,
                    color = InkSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    WarButton(
                        text = "Reset",
                        onClick = { ui.reset() },
                        solidColor = ButtonLightGlass,
                        borderColor = ButtonBorder,
                        textColor = InkPrimary,
                        contentDescription = "RESET",
                        testTag = "reset",
                    )
                    WarButton(
                        text = "New Incident",
                        onClick = { ui.rerollIncident() },
                        solidColor = InkPrimary,
                        textColor = White,
                        topHighlight = true,
                        contentDescription = "NEW INCIDENT",
                        testTag = "new_incident",
                    )
                }
                if (ui.fixVerified) {
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .background(CheckGreen, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "✓ Fix Verified · ${ui.lastLineClock()}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = White,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        val staging = ui.staging
        if (staging != null) {
            StagingView(ui)
        } else {
            // Two-column body: hero #1 card left, histogram +
            // trace right, in a FIXED 588dp bento Row (§3). This
            // pins the ring: the hero card is always exactly
            // 588dp tall, so its bottom-anchored ring cannot drift
            // between the mid and done states (Loop 16: 70px).
            // #2/#3 have no panel cards (room mirrors only);
            // rejected causes render below. Columns 0.42f / 0.58f
            // of the 1236dp content area (the rail's 72dp freed).
            Row(modifier = Modifier.fillMaxWidth().height(BENTO_HEIGHT_DP.dp)) {
                val leader = ui.ranking.firstOrNull { it.causeId !in ui.rejectedIds }
                if (leader != null) {
                    Box(modifier = Modifier.weight(0.42f).fillMaxHeight()) {
                        HeroCauseCard(ui, leader)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(0.58f)) {
                    HistogramCard(ui)
                    Spacer(modifier = Modifier.height(16.dp))
                    AgentInvestigatorSection(ui)
                }
            }
            val rejected = ui.rejectedIds
            if (rejected.isNotEmpty()) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    for (causeId in rejected) {
                        val cause = ui.room.bundle.causes.first { it.id == causeId }
                        RejectedCard(ui, cause.title, cause.id)
                    }
                }
            }
        }

        // Loop 16 — the footer (caption + ENTER THE ROOM
        // fallback) shows ONLY when the Stage failed to
        // auto-open: the Stage auto-opens, so in the normal
        // run this is hidden — which also fixes the half-cut
        // button and frees ~80dp so the content fits without
        // scrolling. (The "deterministic · no LLM · no cloud"
        // differentiator no longer lives here — it is under the
        // Agent header now, visible in the done state.)
        if (!ui.stageOpened) {
            Text(
                text = "Deterministic · no cloud · no LLM",
                fontSize = 12.sp,
                color = InkSecondary,
                modifier = Modifier.padding(top = 16.dp),
            )
            WarButton(
                text = "Enter the Room",
                onClick = {
                    scope.launch {
                        try {
                            // Mixed, not Full (see the auto-open above):
                            // Full turns video passthrough off.
                            navigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Mixed)
                            ui.stageOpened = true
                        } catch (e: Exception) {
                            // The room is already open, or unavailable; ignore.
                        }
                    }
                },
                solidColor = ButtonLightGlass,
                borderColor = ButtonBorder,
                textColor = InkPrimary,
                contentDescription = "ENTER THE ROOM",
                testTag = "enter_the_room",
            )
        }
    }
}

/** Headline with the cause count in a gradient (Loop 17 — the revised spec's deep crimson→orange; Loop 21 darkened to #A81E12 → #9C3A0C from the spec's #C22014 → #CC4B14, NOT Loop 16's coral→amber). Internal so Loop17Test can pin the brush. */
internal fun collapseHeadline(label: String): AnnotatedString {
    val match = Regex("\\d+ causes?").find(label)
    return buildAnnotatedString {
        if (match == null) {
            append(label)
        } else {
            append(label.substring(0, match.range.first))
            withStyle(SpanStyle(brush = Brush.linearGradient(listOf(CausesGradientStart, CausesGradientEnd)))) {
                append(match.value)
            }
            append(label.substring(match.range.last + 1))
        }
    }
}

/** Loop 17 — the hero REVISION PILL's text: the pre-agent shares (scorer on the untouched bundle) → the current shares, in rank order, one decimal. Pre-agent in #52525B, the arrow + post-agent in #1C1C1E, tabular numerals. Internal so Loop17Test can pin the format. */
internal fun revisionPillText(pre: List<Double>, post: List<Double>): AnnotatedString {
    val fmt: (Double) -> String = { "%.1f".format(it) }
    return buildAnnotatedString {
        withStyle(SpanStyle(color = InkSecondary)) {
            append(pre.joinToString(" / ", transform = fmt))
        }
        withStyle(SpanStyle(color = InkPrimary)) {
            append(" → ")
            append(post.joinToString(" / ", transform = fmt))
        }
    }
}

/** Loop 17 — one agent trace row (§4E): "[#]. [HH:MM:SS]" in #52525B tnum + "[STAGE]" in #1C1C1E SemiBold + "— [summary]" in #1C1C1E. Internal so Loop17Test can pin the spans. */
internal fun traceRowText(step: com.pico.warroom.AgentStep): AnnotatedString {
    return buildAnnotatedString {
        withStyle(SpanStyle(color = InkSecondary, fontFeatureSettings = "tnum")) {
            append("${step.number}. ${step.clock} ")
        }
        withStyle(SpanStyle(color = InkPrimary, fontWeight = FontWeight.SemiBold)) {
            append(step.action.name)
        }
        withStyle(SpanStyle(color = InkPrimary)) {
            append(" — ${step.conclusion}")
        }
    }
}

// Loop 17 — the icon rail is GONE from the panel: it is a 3D
// ROOM ATTACHMENT now (NavRail in WarRoomRoom.kt), detached and
// floating left of the window — the image governs. The room rail
// is display-only (adb tap does not register on Stage panels);
// pause/resume lives in the trace card's buttons. Search, bell
// and settings stay UNMAPPED CHROME (they render as pictured
// but do nothing and have no destination — no pictured icon
// means "new incident" or "reset", so putting those actions on
// home/settings would invent a misleading affordance).

/**
 * Loop 14 — the hero #1 card: the current leader, always. Header
 * "FIX SELECTED" (done) / "TOP CAUSE" (mid); title; the ring gauge
 * (share as a coral arc + glow, "87.5%" + "Confidence" inside);
 * live tally; done: the prepared fix line, verbatim
 * ("error rate 61% → 9% in 90s"); mid: the displayed evidence
 * (struck through when pulled) + GRAB / REJECT. The #2/#3 cards
 * are gone — the hero always shows the current leader, and
 * rejecting re-ranks via the same scorer.
 */
@Composable
private fun HeroCauseCard(ui: RoomUiState, ranked: RankedCause) {
    val grabbed = ui.grabbedCauseId == ranked.causeId
    // Loop 17 — the revised spec's bento hero: light glass
    // (CardLight, #FFFFFF @66%), 20dp radius, 24dp padding, a
    // 1dp vertical-gradient border (white @90% top → black @8%
    // bottom, the top specular stroke) and a 6dp #000000 @6%
    // shadow. Title block top (eyebrow, headline, the verbatim
    // fix metric 8dp below the headline once verified); Spacer;
    // bottom Row with the left column (tally, evidence, buttons)
    // and the ring BOTTOM-RIGHT at 180dp — not centred; the
    // revision pill below it, full width. The card is exactly
    // 588dp tall (the fixed bento Row), so the ring is pinned.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
            .clip(RoundedCornerShape(20.dp))
            .background(CardLight, RoundedCornerShape(20.dp))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.90f), Color.Black.copy(alpha = 0.08f))), RoundedCornerShape(20.dp))
            .padding(24.dp),
    ) {
        Column {
            // Eyebrow: 11sp SemiBold, uppercase, +0.08em tracking
            // (0.88sp at 11sp), #52525B.
            Text(
                text = if (ui.fixVerified) "FIX SELECTED" else "TOP CAUSE",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkSecondary,
                style = TextStyle(letterSpacing = 0.88.sp),
            )
            // Headline: 34sp Bold, lineHeight 38sp, #1C1C1E,
            // multi-line (wraps to 2 lines).
            Text(
                text = "#${ranked.rank}  ${ranked.title}",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                maxLines = 2,
                modifier = Modifier.padding(top = 4.dp),
                style = TextStyle(lineHeight = 38.sp),
            )
            // Verbatim fix metric (§4C): "error rate 61% → 9% in
            // 90s", 15sp Medium, #A81E12, tnum, 8dp below the
            // headline — in the top block, not the bottom column.
            // (The "Fix: " prefix is dropped: the spec's verbatim
            // metric has none.)
            if (ui.fixVerified) {
                ui.fixPanel?.let { fix ->
                    Text(
                        text = fix.expectedEffect,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = CausesGradientStart,
                        modifier = Modifier.padding(top = 8.dp),
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                // Live for/against at the scrub moment — dark ink
                // on light glass: #1A6E36 ✓ + #1C1C1E number,
                // #52525B "· ✕", #1C1C1E number.
                val liveSupport = ui.liveSupportAtScrub(ranked.causeId)
                val liveContradict = ui.liveContradictAtScrub(ranked.causeId)
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = CheckGreen, fontWeight = FontWeight.Bold)) {
                            append("✓ ")
                        }
                        withStyle(SpanStyle(color = InkPrimary, fontWeight = FontWeight.Bold)) {
                            append("$liveSupport")
                        }
                        withStyle(SpanStyle(color = InkSecondary, fontWeight = FontWeight.Bold)) {
                            append(" · ✕ ")
                        }
                        withStyle(SpanStyle(color = InkPrimary, fontWeight = FontWeight.Bold)) {
                            append("$liveContradict")
                        }
                    },
                    fontSize = 18.sp,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                if (!ui.fixVerified) {
                    // Mid: the displayed evidence (struck through when
                    // the agent pulled it) + GRAB / REJECT. Loop 21:
                    // alpha 1.0 — the Loop 18 raise to 0.85 left the
                    // letter strokes at 2.24:1 effective mean, the
                    // weakest glyph in the build (Polish −0.5, Loop
                    // 20). The strikethrough still carries the
                    // "pulled" meaning, so the text can be full ink
                    // and read. Target: effective mean clears 3:1,
                    // cores over 4.5:1 (measured live, B28).
                    val evidence = ui.displayedEvidence(ranked.causeId)
                    if (evidence != null) {
                        Text(
                            text = evidence.text,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InkPrimary,
                            maxLines = 2,
                            textDecoration = if (evidence.pulled) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.Underline
                            },
                            modifier = Modifier
                                .padding(top = 8.dp, bottom = 4.dp)
                                .clickable { ui.togglePulledLine(evidence.lineId) }
                                .semantics { contentDescription = "Evidence ${evidence.lineId}" }
                                .testTag("evidence_${evidence.lineId.lowercase()}")
                                .tapBounds("Evidence ${evidence.lineId}"),
                        )
                    }
                    if (grabbed) {
                        Text(
                            text = "Applying fix…",
                            fontSize = 14.sp,
                            color = InkSecondary,
                            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                        )
                        WarButton(
                            text = "Release Grab",
                            onClick = { ui.releaseGrab() },
                            solidColor = ButtonLightGlass,
                            borderColor = ButtonBorder,
                            textColor = InkPrimary,
                            contentDescription = "RELEASE GRAB ${ranked.causeId}",
                            testTag = "release_grab_${ranked.causeId.lowercase()}",
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WarButton(
                                text = "Grab",
                                onClick = { ui.grab(ranked.causeId) },
                                solidColor = RingGradientStart,
                                textColor = White,
                                topHighlight = true,
                                iconRes = R.drawable.ic_download_tray,
                                iconTint = White,
                                contentDescription = "GRAB ${ranked.causeId}",
                                testTag = "grab_${ranked.causeId.lowercase()}",
                            )
                            WarButton(
                                text = "Reject",
                                onClick = { ui.reject(ranked.causeId) },
                                solidColor = ButtonLightGlass,
                                borderColor = ButtonBorder,
                                textColor = InkPrimary,
                                iconRes = R.drawable.ic_cross,
                                iconTint = InkPrimary,
                                contentDescription = "REJECT ${ranked.causeId}",
                                testTag = "reject_${ranked.causeId.lowercase()}",
                            )
                        }
                    }
                }
            }
            // Ring gauge, bottom-right at 180dp.
            RingGauge(ranked.sharePercent)
        }
        // Loop 17 — the REVISION PILL (§4C, the image doesn't show
        // it): the hypothesis revision, verbatim, in a compact
        // translucent inset pill (#000000 @5%, 12dp radius, 12dp
        // vertical padding) — "82.9 / 10.9 / 6.2 → 87.5 / 11.5 /
        // 1.0", pre-agent #52525B, arrow + post-agent #1C1C1E,
        // tnum. Data-driven (ui.revisionShares), never hardcoded.
        // It fills the hero's dead space (Loop 16: ~190px void).
        val (preShares, postShares) = ui.revisionShares()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .background(RevisionPillFill, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = revisionPillText(preShares, postShares),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }
    }
}

/** The ring gauge: coral→amber sweep-gradient arc over a black-@10% track + faint glow, share + "Confidence" inside. Loop 17 — 180dp (RING_GAUGE_SIZE_DP), bottom-right in the hero card; 14dp stroke (§4C); track #000000 @10%; gradient #E8432E → #F59E0B; "87.5%" 34sp Bold #1C1C1E over "Confidence" 13sp #52525B. The share SWEEPS over 350ms (RING_SWEEP_MS, §6's ≥250ms cadence) when it changes, so the 82.9% → 87.5% revision reads as a beat, not a jump. */
@Composable
private fun RingGauge(sharePercent: Double) {
    // Loop 17 (§6) — the sweep: the displayed share animates
    // from the old value to the new one over RING_SWEEP_MS.
    // First composition: displayed == target, no animation.
    var displayedShare by remember { mutableStateOf(sharePercent) }
    LaunchedEffect(sharePercent) {
        val from = displayedShare
        if (from == sharePercent) return@LaunchedEffect
        try {
            animateFraction(RING_SWEEP_MS) { fraction ->
                displayedShare = from + (sharePercent - from) * fraction
            }
        } catch (e: CancellationException) {
            displayedShare = sharePercent
        }
    }
    // NOTE: named gaugeSize, not size — a local `size` would shadow
    // DrawScope.size inside the Canvas lambda below.
    val gaugeSize = RING_GAUGE_SIZE_DP.dp
    Box(
        modifier = Modifier.size(gaugeSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(gaugeSize)) {
            val stroke = 14.dp.toPx()
            val glowStroke = 22.dp.toPx()
            val sweep = ringGaugeSweepDegrees(displayedShare)
            val diameter = size.minDimension - glowStroke
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f,
            )
            val arcSize = Size(diameter, diameter)
            drawArc(
                color = RingTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke),
            )
            drawArc(
                color = RingGradientStart.copy(alpha = 0.15f),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(glowStroke),
            )
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(RingGradientStart, RingGradientEnd),
                    center = Offset(size.width / 2f, size.height / 2f),
                ),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${"%.1f".format(displayedShare)}%",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            Text(
                text = "Confidence",
                fontSize = 13.sp,
                color = InkSecondary,
            )
        }
    }
}

/**
 * Loop 14 — the collapse histogram card: the tally with the
 * reference's dot mapping (kept = hollow white, duplicate = green,
 * stale = amber, unrelated = purple), the REAL 19-bar per-30s chart
 * (bars 4–5 red = the fault burst), clock + "crossed N of 6", the
 * mini-scrubber (the old Slider row's function, same driver) and
 * the service chips (ChainRow). The old CollapseAccounting
 * (stacked bar + icon pairs) is replaced by this card's tally row —
 * same numbers, no duplication.
 */
@Composable
private fun HistogramCard(ui: RoomUiState) {
    val collapse = ui.collapse
    // Loop 17 — CardLight (#FFFFFF @66%), 20dp radius, 20dp
    // padding, the 1dp vertical-gradient border and 6dp
    // #000000 @6% shadow (as the hero). FIXED 216dp tall (§3:
    // the right column is telemetry 216 + 16 gap + trace 356).
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(TELEMETRY_HEIGHT_DP.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
            .clip(RoundedCornerShape(20.dp))
            .background(CardLight, RoundedCornerShape(20.dp))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.90f), Color.Black.copy(alpha = 0.08f))), RoundedCornerShape(20.dp))
            .padding(20.dp),
    ) {
        // Telemetry row: dots + NUMBERS ONLY, no words ("kept" etc.
        // are gone — the spec's tally is bare numbers). Hollow
        // #52525B ring + 64, #1A6E36 dot + 119, #E67E22 dot + 9,
        // #2563EB dot + 8 — 16sp SemiBold #1C1C1E, tnum (§4D).
        Row(verticalAlignment = Alignment.CenterVertically) {
            TallyDot(hollow = true, color = InkSecondary)
            Text(text = " ${collapse.keptLines}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary, style = TextStyle(fontFeatureSettings = "tnum"))
            Spacer(modifier = Modifier.width(10.dp))
            TallyDot(hollow = false, color = CheckGreen)
            Text(text = " ${collapse.discardedDuplicate}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary, style = TextStyle(fontFeatureSettings = "tnum"))
            Spacer(modifier = Modifier.width(10.dp))
            TallyDot(hollow = false, color = TallyOrange)
            Text(text = " ${collapse.discardedStale}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary, style = TextStyle(fontFeatureSettings = "tnum"))
            Spacer(modifier = Modifier.width(10.dp))
            TallyDot(hollow = false, color = TallyBlue)
            Text(text = " ${collapse.discardedUnrelated}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary, style = TextStyle(fontFeatureSettings = "tnum"))
        }
        // The histogram: 19 REAL per-30s bars (§4D — the text
        // says 22, the model's count; the real data has 19).
        // Rounded top caps (4dp); baseline bars are #1C1C1E at
        // 28% (the text governs — the image's light bars would be
        // nearly invisible on a light card); the 2 fault-burst
        // bars (indices 4–5, the only data-true anomaly) are a
        // vertical amber→coral gradient (#F59E0B → #E8432E).
        // (The sparkline box is 72dp, not 80dp: the card is a
        // FIXED 216dp (§3) and the rows + 20dp padding sum to
        // 171dp at 72dp — 5dp of slack. At 80dp it overflowed.)
        val counts = ui.logLinesPer30s()
        val max = (counts.maxOrNull() ?: 1).coerceAtLeast(1)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(top = 10.dp),
        ) {
            val pitch = maxWidth / 19
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(pitch * 0.55f),
                verticalAlignment = Alignment.Bottom,
            ) {
                counts.forEachIndexed { index, count ->
                    val barShape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                    Box(
                        modifier = Modifier
                            .width(pitch * 0.45f)
                            .height((count.toFloat() / max * 60f).dp)
                            .then(
                                if (index == 4 || index == 5) {
                                    Modifier.background(
                                        Brush.verticalGradient(listOf(RingGradientEnd, RingGradientStart)),
                                        barShape,
                                    )
                                } else {
                                    Modifier.background(
                                        InkPrimary.copy(alpha = 0.28f),
                                        barShape,
                                    )
                                },
                            ),
                    )
                }
            }
        }
        // Row 2 (§4D): clock left (03:21:30, 18sp SemiBold
        // #1C1C1E, tnum), centre 8dp capsule track (#000000 @10%)
        // with a coral→amber gradient fill, right "crossed 3 of
        // 6" (13sp Medium #52525B, tnum). The fill is the LIVE
        // scrubFraction (data-driven, not the spec's fixed 50% —
        // the image's 50% is not the data's value).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = ui.clockText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary, style = TextStyle(fontFeatureSettings = "tnum"))
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(TrackLight),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ui.scrubFraction)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(listOf(RingGradientStart, RingGradientEnd)),
                            RoundedCornerShape(50),
                        ),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = ui.crossedText, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = InkSecondary, style = TextStyle(fontFeatureSettings = "tnum"))
        }
        ChainRow(ui)
    }
}

/** One tally dot: hollow (kept) or a solid state colour. The hollow ring's colour is the caller's (Loop 17: #52525B on light glass). */
@Composable
private fun TallyDot(hollow: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .then(
                if (hollow) Modifier.border(2.dp, color, RoundedCornerShape(50))
                else Modifier.background(color, RoundedCornerShape(50)),
            ),
    )
}

/**
 * The Agent Investigator section (Loop 5), as the reference's
 * trace card: "Agent" + "• LIVE" pill, live dot top-right,
 * RUN / PAUSE / RESUME / STOP controls, and ALL 8 trace rows (one
 * line each: number + clock + verb + conclusion — the old
 * AgentLiveStrip's row format). Mid-run the rows so far show and
 * the rest of the card is honestly empty. The old full 3-line
 * trace section and the standalone strip are both replaced by
 * this card (same ui.agentSteps list — never rendered twice).
 */
@Composable
private fun AgentInvestigatorSection(ui: RoomUiState) {
    // Loop 17 — CardLight (#FFFFFF @66%), 20dp radius, 20dp
    // padding, the 1dp vertical-gradient border and 6dp
    // #000000 @6% shadow (as the hero). FIXED 356dp tall (§3).
    // Fits: header ~22 + differentiator ~20 + buttons ~58
    // (mid-run only) + 8 rows × 28dp pitch = 224 + 8 top pad
    // = 344dp at the tightest (7 rows + buttons, before the
    // VERIFIED step hides them) and 314dp done (8 rows, no
    // buttons) — both under 356dp with the 40dp padding.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(TRACE_HEIGHT_DP.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
            .clip(RoundedCornerShape(20.dp))
            .background(CardLight, RoundedCornerShape(20.dp))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.90f), Color.Black.copy(alpha = 0.08f))), RoundedCornerShape(20.dp))
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Agent",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            // Loop 17 — the • LIVE pill is OPAQUE signal red
            // (#D93A1E, white 11sp Bold) — the spec's 92% reads
            // 4.19:1 over the light card, below 4.5:1; opaque is
            // 4.59:1, the spec's claimed value (see WarColors).
            Box(
                modifier = Modifier
                    .background(SignalRed, RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "• LIVE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            // A single subtle 8dp signal-red status dot far right.
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(SignalRed, RoundedCornerShape(50)),
            )
        }
        // Loop 17 — the differentiator, VISIBLE in the done state
        // (Loop 16 hid it in the footer, which is hidden when the
        // Stage opens — it appeared in no captured state): one
        // line under the Agent header, 12sp #52525B.
        Text(
            text = "Deterministic · no LLM · no cloud",
            fontSize = 12.sp,
            color = InkSecondary,
            modifier = Modifier.padding(top = 4.dp),
        )
        // Loop 15 — no button once the fix is verified: the
        // reference's trace card has no button, just the list,
        // and B22's big coral RUN INVESTIGATION in the done card
        // read wrong. The button stays at rest and while running
        // (RUN / PAUSE / RESUME / STOP) — only the done state
        // drops it.
        if (!ui.fixVerified) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    !ui.agentRunning -> WarButton(
                        text = "Run Investigation",
                        onClick = { ui.startAgent() },
                        solidColor = RingGradientStart,
                        textColor = White,
                        contentDescription = "RUN INVESTIGATION",
                        testTag = "run_investigation",
                        enabled = ui.collapseStaged,
                    )
                    ui.agentPaused -> WarButton(
                        text = "Resume",
                        onClick = { ui.resumeAgent() },
                        solidColor = RingGradientStart,
                        textColor = White,
                        contentDescription = "RESUME INVESTIGATION",
                        testTag = "resume_investigation",
                    )
                    else -> WarButton(
                        text = "Pause",
                        onClick = { ui.pauseAgent() },
                        solidColor = ButtonLightGlass,
                        borderColor = ButtonBorder,
                        textColor = InkPrimary,
                        contentDescription = "PAUSE INVESTIGATION",
                        testTag = "pause_investigation",
                    )
                }
                if (ui.agentRunning) {
                    Spacer(modifier = Modifier.width(12.dp))
                    WarButton(
                        text = "Stop",
                        onClick = { ui.stopAgent() },
                        solidColor = ButtonLightGlass,
                        borderColor = ButtonBorder,
                        textColor = InkPrimary,
                        contentDescription = "STOP INVESTIGATION",
                        testTag = "stop_investigation",
                    )
                }
            }
        }
        if (ui.agentSteps.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                for (step in ui.agentSteps) {
                    // Loop 21 (§4E) — trace rows: 13sp Regular,
                    // 32dp row pitch (TRACE_ROW_PITCH_DP): fills
                    // the card (done fit 50 + 8×32 = 306 ≤ 316dp
                    // inner; mid max 6 rows + buttons 300 ≤ 316).
                    // Format "[#]. [HH:MM:SS]" #52525B tnum +
                    // "[STAGE]" #1C1C1E SemiBold + "— [summary]"
                    // #1C1C1E. REAL content governs: the 8 real
                    // steps with the real stage names (SENSE,
                    // PULLED, TESTED, SCRUBBED, TESTED, GRABBED,
                    // VERIFIED, CONCLUDED) and the real
                    // non-decreasing clocks — never the image's 6
                    // rows or the text's APPLIED/MONITOR names.
                    // Build 25b — EXPLICIT height: the lineHeight
                    // alone rendered a 23px pitch live (the PICO
                    // fork does not apply lineHeight to a
                    // single-line Text's box height — the
                    // headline's multi-line 38sp did apply). The
                    // explicit height IS the pitch.
                    Text(
                        text = traceRowText(step),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.height(TRACE_ROW_PITCH_DP.dp),
                        style = TextStyle(lineHeight = TRACE_ROW_PITCH_DP.sp),
                    )
                }
            }
        }
    }
}

/**
 * The collapse-staging driver. Keyed on [RoomUiState.stagingRunId] so
 * a re-roll starts a fresh session; a config change mid-staging
 * restarts the effect with stagingDriven == true and cancels to the
 * final render (same as a user takeover).
 */
@Composable
private fun StagingDriver(ui: RoomUiState) {
    LaunchedEffect(ui.stagingRunId) {
        val runId = ui.stagingRunId
        if (ui.staging == null) {
            if (!ui.shouldStage) return@LaunchedEffect
            ui.startStaging()
        }
        if (ui.stagingDriven) {
            ui.cancelStaging()
            return@LaunchedEffect
        }
        ui.stagingDriven = true
        val totalLines = ui.room.bundle.logLines.size
        val causes = ui.room.collapse.causes
        val streamJob = launch {
            while (ui.staging != null && ui.stagingRunId == runId) {
                delay(180)
                ui.stagingNextStreamLine()
            }
        }
        try {
            delay(1200)
            if (ui.staging == null || ui.stagingRunId != runId) return@LaunchedEffect
            counterLeg(ui, totalLines, 87, runId)
            if (ui.staging == null || ui.stagingRunId != runId) return@LaunchedEffect
            ui.stagingRevealPile(0)
            counterLeg(ui, 87, 31, runId)
            if (ui.staging == null || ui.stagingRunId != runId) return@LaunchedEffect
            ui.stagingRevealPile(1)
            ui.stagingRevealPile(2)
            counterLeg(ui, 31, causes, runId)
            if (ui.staging == null || ui.stagingRunId != runId) return@LaunchedEffect
            ui.finishStaging()
        } finally {
            streamJob.cancel()
        }
    }
}

/**
 * The Agent Investigator driver (Loop 5, Workstream B). Copies
 * StagingDriver's shape: a LaunchedEffect keyed on a run id, a delay
 * loop with run-id guards, CancellationException handling. ~1.2 s per
 * step. When the agent calls beginVerify, the driver WAITS for
 * fixVerified (it does not step on a timer during the 4 s verify) and
 * only then appends the VERIFIED step. The agent must not call
 * scrubTo / grab / excludeLine while fixApplying — every one of those
 * cancels the verify.
 *
 * Keyed on (agentRunId, agentPaused): a pause/resume restarts the
 * effect, and a new run (new run id) restarts it too. A resume skips
 * the SENSE step (the investigator's trace is non-empty) and
 * continues from the persisted state. Rotation cancels the effect;
 * the catch pauses the run so the user resumes explicitly.
 */
@Composable
private fun AgentDriver(ui: RoomUiState) {
    LaunchedEffect(ui.agentRunId, ui.agentPaused) {
        val runId = ui.agentRunId
        if (!ui.agentRunning || ui.agentPaused) return@LaunchedEffect
        val agent = ui.agentInvestigator
        try {
            // Step 1: SENSE — only on a fresh run (a resume skips it).
            if (agent.steps.isEmpty()) {
                val sense = agent.begin(ui.agentSnapshot())
                ui.agentStep(sense)
            }
            while (!agent.done && ui.agentRunning && !ui.agentPaused && ui.agentRunId == runId) {
                delay(1200)
                if (!ui.agentRunning || ui.agentPaused || ui.agentRunId != runId) return@LaunchedEffect
                if (agent.done) break
                val before = ui.agentSnapshot()
                val action = agent.nextAction(before)
                when (action) {
                    is AgentAction.PullLine -> ui.excludeLine(action.lineId)
                    is AgentAction.ConsideredStarWitness -> { /* no state change */ }
                    // The agent's scrub steps glide (smoothScrubTo,
                    // ~3.5 s) instead of jumping: with no wavefront
                    // object, a discrete jump shows only a teleporting
                    // cursor — the video's scrub beat does not exist.
                    // Loop 6 — the agent cursor: the label is set
                    // before the glide and cleared when the step lands,
                    // so the room shows the agent's live reasoning on
                    // the ribbon itself (red, riding the playhead) for
                    // the whole scrub — the travelling label makes the
                    // glide visible even in a still.
                    is AgentAction.TestRival -> {
                        ui.setAgentCursor("TESTING ${action.causeId}")
                        smoothScrubTo(ui, action.scrubTime, runId)
                    }
                    is AgentAction.ConfirmCausalOrder -> {
                        ui.setAgentCursor("CONFIRMING")
                        smoothScrubTo(ui, action.scrubTime, runId)
                    }
                    is AgentAction.ConfirmSpike -> { /* no state change */ }
                    is AgentAction.Grab -> ui.grab(action.causeId)
                    AgentAction.BeginVerify -> {
                        // Loop 10 — glide the fix-application re-target:
                        // the grab leaves the playhead at the cause's
                        // flip time (03:14:00) and beginVerify() jumps
                        // it to the verify start (03:17:00) — a +612 px
                        // teleport in one frame (Loop 9 judges). Glide
                        // there first (~2 s), so beginVerify()'s
                        // internal scrubTo is a no-op; the cursor reads
                        // "APPLYING FIX" for the whole glide and stays
                        // set through the verify (this branch
                        // `continue`s past the clear below). Manual
                        // VERIFY taps keep the jump (user-initiated).
                        val verifyStart = ui.room.timeAxis.axisStart.plus(Duration.ofMinutes(5))
                        ui.setAgentCursor("APPLYING FIX")
                        smoothScrubTo(ui, verifyStart, runId, VERIFY_RETARGET_MS)
                        val span = ui.beginVerify()
                        if (span == null) {
                            // No fix to verify (the state changed under
                            // us): re-evaluate instead of recording a
                            // verify that never ran.
                            continue
                        }
                        // Wait for the verify driver (4 s). Do not step
                        // on a timer during the verify.
                        while (ui.fixApplying && ui.agentRunning && !ui.agentPaused && ui.agentRunId == runId) {
                            delay(200)
                        }
                        if (!ui.agentRunning || ui.agentPaused || ui.agentRunId != runId) return@LaunchedEffect
                        val step = agent.observe(before, ui.agentSnapshot(), action)
                        ui.agentStep(step)
                        continue
                    }
                    AgentAction.Conclude, AgentAction.StopNoConclusion -> { /* no state change */ }
                }
                val step = agent.observe(before, ui.agentSnapshot(), action)
                ui.agentStep(step)
                // The scrub step has landed: the cursor label clears
                // (the frontier label returns). No-op when no scrub
                // ran — the label is only ever set by the two scrub
                // branches above.
                ui.setAgentCursor(null)
            }
            if (ui.agentRunId == runId && agent.done) ui.stopAgent()
        } catch (e: CancellationException) {
            // Rotation (or a new run): the state persists. If the agent
            // was running and not already paused, pause it so the user
            // resumes explicitly (an in-flight verify cancels on
            // rotation; RESUME re-runs beginVerify).
            if (ui.agentRunning && !ui.agentPaused) ui.pauseAgent()
        }
    }
}

/**
 * Loop 5 timeline — the smooth-scrub driver. The Agent Investigator's
 * scrubs are discrete `scrubTo` jumps; with no wavefront object, a
 * jump shows only a teleporting cursor and changing words — the
 * video's scrub beat does not exist. So the agent's scrub steps glide
 * instead: a ~3.5 s `scrubToFraction` ramp from the current position
 * to the target, so the playhead sweeps along the ribbon and the
 * nodes flip as it passes them.
 *
 * Decision (implementation coordinator): the agent's steps use the
 * smooth ramp — there is NO separate video/demo mode. The video
 * captures the agent's own investigation, so the sweep it shows must
 * be the sweep the agent does; a second driver would duplicate the
 * AgentDriver and could diverge from it. Manual slider scrub stays
 * direct (user-driven), and the verify animation keeps its own 4 s
 * ramp. The ramp aborts at once on pause / stop / a new run (the
 * driver re-checks its guards every frame); a rotation cancels it
 * via CancellationException, like every other driver step.
 */
private suspend fun smoothScrubTo(ui: RoomUiState, target: Instant, runId: Int, durationMs: Long = SMOOTH_SCRUB_MS) {
    val axis = ui.room.timeAxis
    val duration = Duration.between(axis.axisStart, axis.axisEnd).toMillis()
    if (duration <= 0) return
    val targetFraction =
        (Duration.between(axis.axisStart, target).toMillis().toDouble() / duration)
            .toFloat().coerceIn(0f, 1f)
    val startFraction = ui.scrubFraction
    if (startFraction == targetFraction) return
    val startMs = System.currentTimeMillis()
    while (true) {
        if (!ui.agentRunning || ui.agentPaused || ui.agentRunId != runId) return
        val elapsed = System.currentTimeMillis() - startMs
        val fraction = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)
        ui.scrubToFraction(startFraction + (targetFraction - startFraction) * fraction)
        if (fraction >= 1f) return
        delay(16)
    }
}

/** Smooth-scrub ramp length: the playhead glides for ~3.5 s per agent scrub step. */
private const val SMOOTH_SCRUB_MS = 3500L

/** Fix-application re-target glide (Loop 10): 03:14:00 → 03:17:00 in ~2 s — a smooth ramp, not the +612 px teleport Loop 9 measured. */
private const val VERIFY_RETARGET_MS = 2000L

/** Chip side-flip slide length (Build 20: 700 ms across the pill — Loop 11 proved the 300 ms slide produces zero intermediate frames in the recorded clip: the ~5.5 fps render cadence swallows it, so the chip pops (single-frame side swaps, f358→f359, −104 px). 700 ms must survive the cadence and render as a slide IN THE CLIP — verified frame-by-frame, not just by unit test). Internal (not private) so ChipFlipDurationTest can pin it. */
internal const val CHIP_FLIP_MS = 700L

/**
 * Loop 11 — the chip side-flip SLIDES instead of popping. The
 * frontier/cursor chip tethers to the pill's edge toward the ribbon
 * centre, so it flips sides as the pill crosses the midpoint (Loop
 * 10 Polish: the red chip popped from one side of the pill to the
 * other in a single frame, t≈18.75–19.0 in the Build 18 clip).
 * This driver watches the side and, on a flip, animates the chip's
 * offset across the pill over 700 ms (smoothstep) instead of
 * teleporting. The pill itself never stops; the chip sweeps across
 * its face (nudged 0.01m forward mid-flip by playheadChipZ() so it
 * cannot z-fight the pill — both are attachment panels at
 * RIBBON_Z). The first composition records the side without
 * animating (no spurious flip on launch); a rotation or a new run
 * cancels the slide and settles the chip on the current side at
 * once. NOTE: the Build 18 note's "+92 px pop at t≈13.07" is NOT a
 * dwell re-target and is NOT fixed here — it was proven a detector
 * artefact (the pill is stable at 519–571; the red CONFIRMING chip
 * vanishes and a paper frontier chip appears — see the Loop 11
 * note). Every agent scrub already glides (smoothScrubTo); there
 * is no instant dwell re-target to glide. Loop 11 correction: the
 * 300 ms slide was code-true but render-disputed — in the clip the
 * chip still popped (single-frame swaps, zero intermediate frames);
 * do not claim the flip slides until a clip shows it.
 */
@Composable
private fun ChipFlipDriver(ui: RoomUiState) {
    val side = ui.playheadX() > 0f
    var prevSide by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(side) {
        val prev = prevSide
        prevSide = side
        if (prev == null || prev == side) return@LaunchedEffect
        // The chip flipped sides: the target is the side toward the
        // ribbon centre (playheadX > 0 → chip on the left, sign −1).
        // startChipFlip snapshots the current sign as the from-side
        // (Loop 13 — the settled-branch race fix: the old call passed
        // fromSign and the settled branch read the live side, so the
        // composition after a crossing drew the chip on the far side
        // before this effect ran).
        ui.startChipFlip(if (side) -1f else 1f)
        try {
            animateFraction(CHIP_FLIP_MS) { ui.chipFlipProgress(it) }
        } catch (e: CancellationException) {
            // Rotation / new run: settle on the current side at once.
            ui.chipFlipProgress(1f)
        }
    }
}

/**
 * Auto-start (Loop 5): after the collapse staging completes, start
 * the investigation automatically after a short delay (~1.5 s), so
 * the agent investigates on its own with no tap on RUN — a tap
 * cannot reach the Stage's 3D panels on the PICO emulator, and it is
 * awkward for the 60 s demo video. Guarded by
 * [RoomUiState.tryAutoStartAgent]: fires once per incident, never
 * after a manual STOP, re-armed by re-roll. RUN / PAUSE / RESUME /
 * STOP keep working for manual control.
 */
@Composable
private fun AgentAutoStart(ui: RoomUiState) {
    LaunchedEffect(ui.collapseStaged) {
        if (!ui.collapseStaged) return@LaunchedEffect
        delay(1500)
        ui.tryAutoStartAgent()
    }
}

/** One leg of the falling counter, 200→87, 87→31 or 31→3. */
private suspend fun counterLeg(ui: RoomUiState, from: Int, to: Int, runId: Int) {
    try {
        animateFraction(1000) { fraction ->
            if (ui.stagingRunId == runId) {
                ui.stagingCounterTo((from + (to - from) * fraction).toInt())
            }
        }
    } catch (e: CancellationException) {
        // Staging cancelled mid-leg; the state already reflects it.
    }
}

/**
 * Drive a 0→1 fraction over [durationMs] (~60fps steps). A manual loop
 * instead of Animatable: the same visual result with no animation-API
 * surface to get wrong on this SDK fork.
 */
private suspend fun animateFraction(durationMs: Long, onFrame: (Float) -> Unit) {
    val startMs = System.currentTimeMillis()
    while (true) {
        val elapsed = System.currentTimeMillis() - startMs
        val fraction = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)
        onFrame(fraction)
        if (fraction >= 1f) break
        delay(16)
    }
}

/** Chain row (Loop 14): causal-chain nodes — now the histogram card's chips row. Loop 17 — crossed services render as LIGHT glass capsule pills (PillLight, #FFFFFF @72%) with a #1A6E36 ✓ + #1C1C1E name (13sp Medium, 32dp); the state icon drops from the panel's chain row (per-service states now live in the trace + the crossed count). Loop 18 — the unreached services' dots are GONE: they were always exactly three muted dots (auth, db, shipping — the services never in the causal order), so they carried no information and read as stray "•••" punctuation after the pills; the spec's Row 3 is exactly the three capsules and nothing else. The unreached services are still named in the filter row below the bar, and "crossed N of 6" gives the count. */
@Composable
private fun ChainRow(ui: RoomUiState) {
    val crossed = ui.wavefront.crossed.toSet()
    val causalOrder = ui.room.timeAxis.causalOrder
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        causalOrder.forEachIndexed { index, service ->
            if (service in crossed) {
                if (index > 0) Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .background(PillLight, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "✓ ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CheckGreen,
                        )
                        Text(
                            text = service,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkPrimary,
                        )
                    }
                }
            }
        }
    }
}

/** The staging view: pager card, falling counter, log strips, discard piles (Loop 17: light glass, dark charcoal text — the Loop 14 white-on-glass staging is gone with the white-on-glass panel). */
@Composable
private fun StagingView(ui: RoomUiState) {
    val staging = ui.staging ?: return
    val collapse = ui.collapse
    Column {
        // Pager card.
        Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
                .clip(RoundedCornerShape(20.dp))
                .background(CardLight),
        ) {
            Box(modifier = Modifier.width(16.dp).fillMaxHeight().background(RingGradientStart))
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "PAGER — ${ui.room.bundle.incidentId}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CausesGradientStart,
                )
                Text(
                    text = ui.pagerSubtitle(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        }
        // Falling counter.
        Row(
            modifier = Modifier.padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = staging.counter.toString(),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = InkPrimary,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            Text(
                text = " lines",
                fontSize = 20.sp,
                color = InkSecondary,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        // Stream area: real log-line strips.
        Column(modifier = Modifier.padding(top = 8.dp)) {
            for (line in staging.streamLines) {
                Text(
                    text = line,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkSecondary,
                    maxLines = 1,
                )
            }
        }
        // Discard piles, revealed one waypoint at a time.
        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            val piles = listOf(
                "DUPLICATE" to collapse.discardedDuplicate,
                "STALE" to collapse.discardedStale,
                "UNRELATED" to collapse.discardedUnrelated,
            )
            piles.forEachIndexed { index, (label, count) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = if (staging.pilesRevealed.getOrNull(index) == true) {
                            count.toString()
                        } else {
                            "–"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = InkPrimary,
                        textAlign = TextAlign.Center,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }
        }
    }
}

/** A rejected cause card: dimmed, with RESTORE (Loop 17: light glass, dark charcoal text). */
@Composable
private fun RejectedCard(ui: RoomUiState, title: String, causeId: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
            .background(CardLight, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(
            text = "REJECTED  $title",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
        )
        WarButton(
            text = "Restore",
            onClick = { ui.restore(causeId) },
            solidColor = ButtonLightGlass,
            borderColor = ButtonBorder,
            textColor = InkPrimary,
            contentDescription = "RESTORE $causeId",
            testTag = "restore_${causeId.lowercase()}",
        )
    }
    }
}

/**
 * Build 7 — debug affordance: log this control's bounds in the
 * window's 1280x720dp space (Logcat tag "WarRoomTap") so the parent can
 * tap it via adb without guessing, and cross-check the semantics hook.
 * Logs on every layout pass (including scroll); grep logcat for the tag.
 */
private fun Modifier.tapBounds(tag: String): Modifier =
    onGloballyPositioned { coords ->
        Log.d("WarRoomTap", "$tag boundsInWindow=${coords.boundsInWindow()}")
    }

/** 16sp bold button in one of the spec's four styles (DESIGN-SPEC §4).
 * Build 7 — every button carries a contentDescription + testTag so
 * uiautomator can find it by name (three GRAB/REJECT buttons share
 * one text; the description names the cause), and logs its exact
 * bounds in the 1280x720dp window (Logcat tag "WarRoomTap") for adb
 * taps. Neither changes layout or behaviour.
 * Loop 17 — [borderColor] is the secondary-button style: a light
 * glass fill ([solidColor]) PLUS a 1dp dark border (the revised
 * spec's Reset / Reject / Pause / Stop). [solidColor] alone is a
 * solid fill; [outlineColor] alone is a border-only button. The
 * text shadow is GONE (Loop 17): text is dark on light glass or
 * white on a solid fill — both clear their backgrounds without it. */
@Composable
private fun WarButton(
    text: String,
    onClick: () -> Unit,
    solidColor: Color? = null,
    outlineColor: Color? = null,
    borderColor: Color? = null,
    textColor: Color,
    iconRes: Int? = null,
    iconTint: Color = textColor,
    enabled: Boolean = true,
    contentDescription: String? = null,
    testTag: String? = null,
    /** Loop 16 — a 1dp white @60% line along the top inside the
     * pill (the spec's 1px top-edge highlight for the glass Reset
     * button), drawn inset from the rounded corners. */
    topHighlight: Boolean = false,
) {
    var modifier = Modifier
        .padding(top = 8.dp)
        .clickable(enabled = enabled, onClick = onClick)
        .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .then(if (contentDescription != null) Modifier.tapBounds(contentDescription) else Modifier)
    if (solidColor != null) {
        // Loop 16 — buttons/pills are full capsule (RoundedCornerShape(50)).
        modifier = modifier.background(solidColor, RoundedCornerShape(50))
    }
    if (borderColor != null) {
        modifier = modifier.border(1.dp, borderColor, RoundedCornerShape(50))
    } else if (solidColor == null && outlineColor != null) {
        modifier = modifier.border(1.dp, outlineColor, RoundedCornerShape(50))
    }
    if (topHighlight) {
        modifier = modifier.drawBehind {
            val y = 1.dp.toPx()
            drawLine(
                color = Color.White.copy(alpha = 0.60f),
                start = Offset(16.dp.toPx(), y),
                end = Offset(size.width - 16.dp.toPx(), y),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
    modifier = modifier.padding(horizontal = 20.dp, vertical = 10.dp)
    if (!enabled) modifier = modifier.alpha(0.5f)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp).padding(end = 8.dp),
                )
            }
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
            )
        }
    }
}
