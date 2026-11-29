package com.pico.warroom.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.Slider
import com.pico.spatial.ui.design.SliderDefaults
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.containers.StageStyle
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
            ui.stageOpened = true
            try {
                navigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Mixed)
            } catch (e: Exception) {
                // Fallback button below re-opens it; never crash the panel.
            }
        }
    }

    // Collapse staging driver (~7s, Loop 1 Wave 2a, ported faithfully).
    StagingDriver(ui)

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
            // Concept 1 — frosted glass: translucent paper tint over the
            // shell's material, never an opaque slab. Top padding 80dp
            // (the Views headline rule) — generous even with no ActionBar.
            .background(GlassPaper)
            .padding(start = 20.dp, top = 80.dp, end = 20.dp, bottom = 20.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        // Headline: `200 lines → 3 causes`, count phrase in signal red.
        Text(
            text = collapseHeadline(ui.collapseLabelText),
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            maxLines = 1,
        )
        Text(
            text = ui.incidentMetaText,
            fontSize = 14.sp,
            color = MutedInk,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 12.dp)
                .height(2.dp)
                .background(Ink),
        )

        WarButton(
            text = "NEW INCIDENT",
            onClick = { ui.rerollIncident() },
            outlineColor = Ink,
            textColor = Ink,
            contentDescription = "NEW INCIDENT",
            testTag = "new_incident",
        )

        if (ui.collapseVisible) {
            CollapseAccounting(ui)
        }

        if (ui.statusText.isNotEmpty()) {
            Text(
                text = ui.statusText,
                fontSize = 14.sp,
                color = Amber,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        // Clock row: scrub time left, crossed count right.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = ui.clockText, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(modifier = Modifier.weight(1f))
            Text(text = ui.crossedText, fontSize = 13.sp, color = MutedInk)
        }

        ChainRow(ui)

        // The floor timeline scrubber, under the chain row (one track).
        Slider(
            value = ui.scrubFraction,
            onValueChange = { ui.scrubToFraction(it) },
            valueRange = 0f..1f,
            colors = SliderDefaults.sliderColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp),
        )

        if (ui.resetVisible) {
            WarButton(
                text = "RESET",
                onClick = { ui.reset() },
                outlineColor = MutedInk,
                textColor = MutedInk,
                contentDescription = "RESET",
                testTag = "reset",
            )
        }

        Column(modifier = Modifier.padding(top = 12.dp)) {
            val staging = ui.staging
            if (staging != null) {
                StagingView(ui)
            } else {
                val byRank = ui.ranking.associateBy { it.causeId }
                for (placed in ui.arrangement) {
                    val ranked = byRank[placed.causeId]
                    if (ranked != null) {
                        CauseCard(ui, ranked)
                    } else {
                        val cause = ui.room.bundle.causes.first { it.id == placed.causeId }
                        RejectedCard(ui, cause.title, cause.id)
                    }
                }
            }
        }

        Text(
            text = "Deterministic · no cloud · no LLM",
            fontSize = 12.sp,
            color = MutedInk,
            modifier = Modifier.padding(top = 16.dp),
        )
        WarButton(
            text = "ENTER THE ROOM",
            onClick = {
                scope.launch {
                    try {
                        // Mixed, not Full (see the auto-open above):
                        // Full turns video passthrough off.
                        navigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Mixed)
                    } catch (e: Exception) {
                        // The room is already open, or unavailable; ignore.
                    }
                }
            },
            outlineColor = MutedInk,
            textColor = MutedInk,
            contentDescription = "ENTER THE ROOM",
            testTag = "enter_the_room",
        )
    }
}

/** Headline with the cause count in signal red. */
private fun collapseHeadline(label: String): AnnotatedString {
    val match = Regex("\\d+ causes?").find(label)
    return buildAnnotatedString {
        if (match == null) {
            append(label)
        } else {
            append(label.substring(0, match.range.first))
            withStyle(SpanStyle(color = SignalRed)) {
                append(match.value)
            }
            append(label.substring(match.range.last + 1))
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

/** Collapse accounting: 10dp stacked bar + icon/number pairs (zero words). */
@Composable
private fun CollapseAccounting(ui: RoomUiState) {
    val collapse = ui.collapse
    Column(modifier = Modifier.padding(top = 12.dp)) {
        Row(modifier = Modifier.fillMaxWidth().height(10.dp)) {
            val weights = listOf(
                collapse.keptLines.toFloat(),
                collapse.discardedDuplicate.toFloat(),
                collapse.discardedStale.toFloat(),
                collapse.discardedUnrelated.toFloat(),
            )
            val colors = listOf(Ink, CardBorder, Amber, MutedInk)
            weights.forEachIndexed { index, weight ->
                Box(
                    modifier = Modifier
                        .weight(weight)
                        .fillMaxHeight()
                        .background(colors[index]),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val pairs = listOf(
                R.drawable.ic_check_circle to Ink,
                R.drawable.ic_copy to Ink,
                R.drawable.ic_clock to Amber,
                R.drawable.ic_slash_circle to Ink,
            )
            val values = listOf(
                collapse.keptLines,
                collapse.discardedDuplicate,
                collapse.discardedStale,
                collapse.discardedUnrelated,
            )
            pairs.forEachIndexed { index, (resId, tint) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = if (index == pairs.lastIndex) 0.dp else 8.dp),
                ) {
                    Icon(
                        painter = painterResource(resId),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(16.dp).padding(end = 4.dp),
                    )
                    Text(
                        text = values[index].toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Ink,
                    )
                }
            }
        }
    }
}

/** Chain row: causal-chain nodes + three muted dots for the unreached. */
@Composable
private fun ChainRow(ui: RoomUiState) {
    val states = ui.serviceStatesAtScrub
    val crossed = ui.wavefront.crossed.toSet()
    val causalOrder = ui.room.timeAxis.causalOrder
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        causalOrder.forEachIndexed { index, service ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .background(Ink),
                )
            }
            val state = states[service]!!
            Column(
                modifier = Modifier.width(76.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (service in crossed) {
                    Icon(
                        painter = painterResource(stateIconRes(state)),
                        contentDescription = "$service ${state.displayName}",
                        tint = stateColor(state),
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.lamp_dot_pending),
                        contentDescription = "$service pending",
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = service,
                    fontSize = 12.sp,
                    color = Ink,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
        val unreached = (states.keys - causalOrder.toSet()).sorted()
        if (unreached.isNotEmpty()) {
            Row(
                modifier = Modifier.padding(start = 12.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                unreached.forEachIndexed { dotIndex, _ ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(CardBorder, RoundedCornerShape(50)),
                    )
                    if (dotIndex != unreached.lastIndex) {
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
            }
        }
    }
}

/** The staging view: pager card, falling counter, log strips, discard piles. */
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
                .shadow(8.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(GlassWhite),
        ) {
            Box(modifier = Modifier.width(16.dp).fillMaxHeight().background(SignalRed))
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "PAGER — ${ui.room.bundle.incidentId}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SignalRed,
                )
                Text(
                    text = ui.pagerSubtitle(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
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
                color = Ink,
            )
            Text(
                text = " lines",
                fontSize = 20.sp,
                color = MutedInk,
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
                    color = MutedInk,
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
                        color = MutedInk,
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
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** A cause card: rank edge-bar, title, share, for/against, evidence, fix, GRAB/REJECT. */
@Composable
private fun CauseCard(ui: RoomUiState, ranked: RankedCause) {
    val grabbed = ui.grabbedCauseId == ranked.causeId
    val receded = ui.grabbedCauseId != null && !grabbed
    val edgeBarColor = if (grabbed) FixGreen else rankColor(ranked.rank)
    // Outer wrapper carries the 12dp bottom gap (and the 24dp recede
    // indent); the card itself is exactly its white background.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .then(if (receded) Modifier.padding(start = 24.dp) else Modifier),
    ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(GlassWhite)
            .then(if (receded) Modifier.alpha(0.75f) else Modifier),
    ) {
        Box(
            modifier = Modifier
                .width(edgeBarWidth(ranked.rank).dp)
                .fillMaxHeight()
                .background(edgeBarColor),
        )
        Column(modifier = Modifier.weight(1f).padding(cardPadding(ranked.rank).dp)) {
            if (grabbed) {
                Text(
                    text = "GRABBED — FIX SELECTED",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SignalRed,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            Text(
                text = "#${ranked.rank}  ${ranked.title}",
                fontSize = titleSize(ranked.rank).sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Text(
                text = "${ranked.sharePercent}%",
                fontSize = shareSize(ranked.rank).sp,
                fontWeight = FontWeight.Bold,
                color = rankColor(ranked.rank),
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
            )
            // Share bar.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight(ranked.rank).dp)
                    .background(TrackBg),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((ranked.sharePercent / 100.0).toFloat().coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(rankColor(ranked.rank)),
                )
            }
            // Live for/against at the scrub moment.
            val liveSupport = ui.liveSupportAtScrub(ranked.causeId)
            val liveContradict = ui.liveContradictAtScrub(ranked.causeId)
            val liveTotal = liveSupport + liveContradict
            Row(modifier = Modifier.fillMaxWidth().height(8.dp).padding(top = 4.dp)) {
                if (liveTotal == 0) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(TrackBg))
                } else {
                    Box(
                        modifier = Modifier
                            .weight(liveSupport.toFloat())
                            .fillMaxHeight()
                            .background(rankColor(ranked.rank)),
                    )
                    Box(
                        modifier = Modifier
                            .weight(liveContradict.toFloat())
                            .fillMaxHeight()
                            .background(MutedInk),
                    )
                }
            }
            Row(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = "✓ $liveSupport",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = rankColor(ranked.rank),
                )
                Text(
                    text = " · ✕ $liveContradict",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedInk,
                )
            }
            // Evidence: exactly one line (or "No evidence yet").
            val evidence = ui.displayedEvidence(ranked.causeId)
            if (evidence != null) {
                val livePinnedShown = ui.livePinnedShown(ranked.causeId)
                Text(
                    text = evidence.text,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Ink,
                    maxLines = 2,
                    textDecoration = if (evidence.pulled) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.Underline
                    },
                    modifier = Modifier
                        .padding(top = 2.dp, bottom = 2.dp)
                        .then(if (evidence.pulled) Modifier.alpha(0.55f) else Modifier)
                        .clickable { ui.togglePulledLine(evidence.lineId) }
                        .semantics { contentDescription = "Evidence ${evidence.lineId}" }
                        .testTag("evidence_${evidence.lineId.lowercase()}")
                        .tapBounds("Evidence ${evidence.lineId}"),
                )
                if (livePinnedShown.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clickable { ui.togglePulledLine(evidence.lineId) },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_layers),
                            contentDescription = null,
                            tint = MutedInk,
                            modifier = Modifier.size(14.dp).padding(end = 4.dp),
                        )
                        Text(text = "+${livePinnedShown.size - 1}", fontSize = 13.sp, color = MutedInk)
                        Text(text = " · ", fontSize = 13.sp, color = MutedInk)
                        Icon(
                            painter = painterResource(R.drawable.ic_pin),
                            contentDescription = null,
                            tint = MutedInk,
                            modifier = Modifier.size(14.dp).padding(end = 4.dp),
                        )
                        Text(text = "${livePinnedShown.size}", fontSize = 13.sp, color = MutedInk)
                    }
                }
            } else {
                // Icon-led: a clock icon + a short label, never a sentence.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_clock),
                        contentDescription = null,
                        tint = MutedInk,
                        modifier = Modifier.size(14.dp).padding(end = 4.dp),
                    )
                    Text(
                        text = "No evidence yet",
                        fontSize = 14.sp,
                        color = MutedInk,
                    )
                }
            }
            // Fix panel (grabbed cause only).
            val fix = if (grabbed) ui.fixPanel else null
            if (fix != null) {
                FixPanel(ui, fix)
            } else if (grabbed) {
                // Icon-led: a short label, never a sentence.
                Text(
                    text = "No fix for this cause",
                    fontSize = 14.sp,
                    color = MutedInk,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            if (grabbed) {
                WarButton(
                    text = "RELEASE GRAB",
                    onClick = { ui.releaseGrab() },
                    outlineColor = Ink,
                    textColor = Ink,
                    contentDescription = "RELEASE GRAB ${ranked.causeId}",
                    testTag = "release_grab_${ranked.causeId.lowercase()}",
                )
            } else {
                val (solidColor, outlineColor, grabColor) = when (ranked.rank) {
                    1 -> Triple(SignalRed, null, Color.White)
                    2 -> Triple(null, Amber, Amber)
                    else -> Triple(null, Ink, Ink)
                }
                WarButton(
                    text = "GRAB",
                    onClick = { ui.grab(ranked.causeId) },
                    solidColor = solidColor,
                    outlineColor = outlineColor,
                    textColor = grabColor,
                    iconRes = R.drawable.ic_download_tray,
                    iconTint = grabColor,
                    contentDescription = "GRAB ${ranked.causeId}",
                    testTag = "grab_${ranked.causeId.lowercase()}",
                )
                WarButton(
                    text = "REJECT",
                    onClick = { ui.reject(ranked.causeId) },
                    outlineColor = MutedInk,
                    textColor = MutedInk,
                    iconRes = R.drawable.ic_cross,
                    iconTint = MutedInk,
                    contentDescription = "REJECT ${ranked.causeId}",
                    testTag = "reject_${ranked.causeId.lowercase()}",
                )
            }
        }
    }
    }
}

/** The fix panel inside the grabbed card (Loop 1 Wave 2a). */
@Composable
private fun FixPanel(ui: RoomUiState, fix: com.pico.warroom.Fix) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .background(GlassFixTint, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Text(
            text = if (ui.fixVerified) "FIX — APPLIED" else "FIX — READY TO APPLY",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = FixGreen,
            modifier = Modifier.padding(bottom = 2.dp),
        )
        Text(text = fix.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        for (step in fix.steps) {
            Text(
                text = "–  $step",
                fontSize = 16.sp,
                color = Ink,
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp),
            )
        }
        Text(
            text = "Expected effect (forecast): ${fix.expectedEffect}",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = FixGreen,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (ui.fixVerified) {
            VerifyPanel(ui, fix)
            WarButton(
                text = "FIX APPLIED ✓",
                onClick = {},
                solidColor = FixGreen,
                textColor = Color.White,
                enabled = false,
                contentDescription = "FIX APPLIED",
                testTag = "fix_applied",
            )
        } else {
            WarButton(
                text = "APPLY FIX",
                onClick = { ui.beginVerify() },
                solidColor = FixGreen,
                textColor = Color.White,
                iconRes = R.drawable.ic_check,
                iconTint = Color.White,
                enabled = !ui.fixApplying,
                contentDescription = "APPLY FIX",
                testTag = "apply_fix",
            )
        }
    }
}

/** The verification end-frame, inside the grabbed card's fix panel. */
@Composable
private fun VerifyPanel(ui: RoomUiState, fix: com.pico.warroom.Fix) {
    Column(modifier = Modifier.padding(top = 10.dp)) {
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Ink))
        Text(
            text = "FIX VERIFIED — CHECKOUT RECOVERING ${ui.lastLineClock()}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = FixGreen,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "${ui.room.bundle.logLines.size} lines → 1 decision",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
        )
        Text(
            text = "Expected (forecast): ${fix.expectedEffect}",
            fontSize = 14.sp,
            color = Ink,
            modifier = Modifier.padding(bottom = 2.dp),
        )
        Text(
            text = "Observed:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            modifier = Modifier.padding(top = 4.dp),
        )
        for (line in ui.observedRecoveryLines()) {
            Text(
                text = "✓  $line",
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                color = Ink,
                maxLines = 2,
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp),
            )
        }
    }
}

/** A rejected cause card: dimmed, with RESTORE. */
@Composable
private fun RejectedCard(ui: RoomUiState, title: String, causeId: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .background(GlassRejected, RoundedCornerShape(16.dp))
            .alpha(0.55f)
            .padding(16.dp),
    ) {
        Text(
            text = "REJECTED  $title",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MutedInk,
        )
        WarButton(
            text = "RESTORE",
            onClick = { ui.restore(causeId) },
            outlineColor = MutedInk,
            textColor = MutedInk,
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
 * taps. Neither changes layout or behaviour. */
@Composable
private fun WarButton(
    text: String,
    onClick: () -> Unit,
    solidColor: Color? = null,
    outlineColor: Color? = null,
    textColor: Color,
    iconRes: Int? = null,
    iconTint: Color = textColor,
    enabled: Boolean = true,
    contentDescription: String? = null,
    testTag: String? = null,
) {
    var modifier = Modifier
        .padding(top = 8.dp)
        .clickable(enabled = enabled, onClick = onClick)
        .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .then(if (contentDescription != null) Modifier.tapBounds(contentDescription) else Modifier)
    if (solidColor != null) {
        modifier = modifier.background(solidColor, RoundedCornerShape(12.dp))
    } else if (outlineColor != null) {
        modifier = modifier.border(1.dp, outlineColor, RoundedCornerShape(12.dp))
    }
    modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp)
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

/** Rank type sizes: title 24/20/18sp, share 28/22/18sp (DESIGN-SPEC §2). */
private fun titleSize(rank: Int): Float = when (rank) {
    1 -> 24f
    2 -> 20f
    else -> 18f
}

private fun shareSize(rank: Int): Float = when (rank) {
    1 -> 28f
    2 -> 22f
    else -> 18f
}

/** Left edge-bar width by rank: 16/10/6dp (DESIGN-SPEC §3). */
private fun edgeBarWidth(rank: Int): Int = when (rank) {
    1 -> 16
    2 -> 10
    else -> 6
}

/** Share-bar thickness by rank: 12/8/6dp (DESIGN-SPEC §3). */
private fun barHeight(rank: Int): Int = when (rank) {
    1 -> 12
    2 -> 8
    else -> 6
}

/** Card inner padding by rank: 16dp (#1) / 12dp (#2/#3) (DESIGN-SPEC §3). */
private fun cardPadding(rank: Int): Float = if (rank == 1) 16f else 12f
