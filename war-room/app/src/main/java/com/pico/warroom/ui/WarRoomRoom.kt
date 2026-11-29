package com.pico.warroom.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.BoxOption
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.SpatialViewAttachments
import com.pico.warroom.R
import com.pico.warroom.RankedCause
import com.pico.warroom.RoomPlacement
import com.pico.warroom.RoomUiState
import com.pico.warroom.ServiceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loop 3, Concept 1 (Olly's pick, 29 Nov) — the Stage room. Apple
 * Vision Pro language: the window IS the #1 verdict panel, so the room
 * fans only the #2/#3 causes left and right at greater depth (smaller,
 * dimmer — never a text blur), with a quiet timeline rail along the
 * bottom, the six services as a quiet row, and the collapse counts.
 *
 * - Wavefront slab: the proven mechanism, driven ONLY by the scrub
 *   cursor and the user-initiated verify animation — no free-running
 *   motion, no auto-sweep timer (the spike's timer is NOT in this app).
 *   Colour by the frontier service's state (green ahead / amber
 *   degraded / red down / teal recovering).
 * - Timeline rail: a thin track along the bottom (03:12 left,
 *   03:21:30 right) with a marker that rides the scrub position.
 *   Scrubbing the rail is the one spatial moment: the fault spreads.
 * - Closing frame (fix verified): green "FIX VERIFIED — CHECKOUT
 *   RECOVERING 03:21" centre-low, the #1 mirror dimmed lower-left,
 *   the other two dimmed lower-right, the six services green (their
 *   state at the scrub end).
 * - Build 7 lower fan: the cause arc and the verify/collapse panels
 *   sit BELOW the 1280x720dp window (the window occludes the central
 *   ±29.5° of the emulator's ~72° field of view at eye level, so the
 *   Build 6 eye-level arc showed only slivers). Every room panel now
 *   lives at screen y below the window's bottom edge.
 * - Build 7 background: the Stage is opened Mixed (see WarRoomPanel),
 *   so a real headset shows the real room through passthrough at
 *   immersion 0 — and the emulator shows its simulated living room
 *   (after-grab.png proves the emulator renders one around windows).
 *   No virtual backdrop is added: opaque boxes would hide that room.
 *   If live verification still shows black under Mixed, that is a
 *   finding to report, not something to paper over here.
 *
 * Frosted glass: every room panel is a translucent paper tint over
 * glass (never an opaque slab). True backdrop blur is NOT available in
 * this SDK's Compose fork (no blur/backdrop API in the design or
 * foundation AARs) — the fallback is translucent tint + soft shadow,
 * reported honestly in REWRITE-NOTE.md.
 *
 * The room's panels are READ-ONLY visual mirrors; all interaction
 * stays on the control panel.
 */
@Composable
fun WarRoomRoom(ui: RoomUiState) {
    // Subscribe: every mutation bumps ui.version, so the placements
    // and the slab below are re-read (and SpatialView.update re-runs).
    @Suppress("UNUSED_VARIABLE")
    val version = ui.version

    var slab by remember { mutableStateOf<ModelEntity?>(null) }
    var railTrack by remember { mutableStateOf<ModelEntity?>(null) }
    var railMarker by remember { mutableStateOf<ModelEntity?>(null) }
    var meshes by remember { mutableStateOf<List<MeshResource>>(emptyList()) }
    var materials by remember { mutableStateOf<List<UnlitMaterial>>(emptyList()) }
    var slabMaterial by remember { mutableStateOf<UnlitMaterial?>(null) }
    var lastSlabColor by remember { mutableStateOf<String?>(null) }
    // Attachment entities, by panel id (owned here; destroyed on dispose,
    // mirroring the spike). addedIds tracks the ones already in the content.
    val panelEntities = remember { mutableMapOf<String, Entity>() }
    val addedIds = remember { mutableSetOf<String>() }

    DisposableEffect(Unit) {
        onDispose {
            slab?.takeIf { it.valid }?.destroy()
            railTrack?.takeIf { it.valid }?.destroy()
            railMarker?.takeIf { it.valid }?.destroy()
            panelEntities.values.forEach { if (it.valid) it.destroy() }
            meshes.forEach { if (it.valid) it.close() }
            materials.forEach { if (it.valid) it.close() }
            slab = null
            railTrack = null
            railMarker = null
            panelEntities.clear()
            addedIds.clear()
            meshes = emptyList()
            materials = emptyList()
            slabMaterial = null
        }
    }

    val causePlacements = ui.causePlacements()
    val servicePlacements = ui.servicePlacements()
    val railLabels = ui.railLabelPlacements()
    val verifyPlacement = ui.verifyPanelPlacement()
    val topPlacement = ui.topCausePlacement()
    val collapsePlacement = ui.collapsePanelPlacement()
    val allPlacements = causePlacements + servicePlacements + railLabels +
        listOfNotNull(verifyPlacement, topPlacement, collapsePlacement)
    // The frontier label rides the slab, centred on it. Build 7: it
    // was at x −2.6m (37°+ off-axis — never in frame); at x 0 it reads
    // whenever the slab is below the window.
    val frontierPlacement = RoomPlacement(FRONTIER_ID, 0f, SLAB_Y, ui.wavefrontZ(), 1f)
    val desiredIds = (allPlacements.map { it.key } + FRONTIER_ID).toSet()

    SpatialView(
        initial = { content, attachments ->
            val slabMesh = withContext(Dispatchers.IO) {
                MeshResource.createBox(BoxOption(Vector3(2.0f, 0.06f, 0.6f)))
            }
            val railMesh = withContext(Dispatchers.IO) {
                MeshResource.createBox(BoxOption(Vector3(2.9f, 0.02f, 0.08f)))
            }
            val markerMesh = withContext(Dispatchers.IO) {
                MeshResource.createBox(BoxOption(Vector3(0.12f, 0.06f, 0.12f)))
            }
            val slabMat = withContext(Dispatchers.IO) {
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(hexToColor4(ui.wavefrontColorHex()))
                }
            }
            val railMat = withContext(Dispatchers.IO) {
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(hexToColor4("#8A8474"))
                }
            }
            val markerMat = withContext(Dispatchers.IO) {
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(hexToColor4("#D93A1E"))
                }
            }
            meshes = listOf(slabMesh, railMesh, markerMesh)
            materials = listOf(slabMat, railMat, markerMat)
            slabMaterial = slabMat
            lastSlabColor = ui.wavefrontColorHex()
            slab = ModelEntity(slabMesh, slabMat).apply {
                setPosition(Vector3(0f, SLAB_Y, ui.wavefrontZ()))
                content.addEntity(this)
            }
            railTrack = ModelEntity(railMesh, railMat).apply {
                setPosition(Vector3(0f, RAIL_Y, RAIL_Z))
                content.addEntity(this)
            }
            railMarker = ModelEntity(markerMesh, markerMat).apply {
                setPosition(Vector3(ui.railMarkerX(), RAIL_Y, RAIL_Z))
                content.addEntity(this)
            }
            for (placement in allPlacements) {
                placePanel(content, attachments, panelEntities, addedIds, placement)
            }
            placePanel(content, attachments, panelEntities, addedIds, frontierPlacement)
        },
        update = { content, attachments ->
            val colorHex = ui.wavefrontColorHex()
            if (colorHex != lastSlabColor) {
                slabMaterial?.setBaseColor(hexToColor4(colorHex))
                lastSlabColor = colorHex
            }
            slab?.setPosition(Vector3(0f, SLAB_Y, ui.wavefrontZ()))
            railMarker?.setPosition(Vector3(ui.railMarkerX(), RAIL_Y, RAIL_Z))
            // Drop entities whose panels are gone (reject / un-grab /
            // un-verify): a stale mirror must not linger in the room.
            val stale = panelEntities.keys - desiredIds
            for (id in stale) {
                panelEntities[id]?.let { if (it.valid) content.removeEntity(it) }
                panelEntities.remove(id)
                addedIds.remove(id)
            }
            for (placement in allPlacements) {
                placePanel(content, attachments, panelEntities, addedIds, placement)
            }
            placePanel(content, attachments, panelEntities, addedIds, frontierPlacement)
        },
        attachments = {
            for (placement in servicePlacements) {
                val service = placement.key.removePrefix("svc_")
                AttachmentPanel(id = placement.key) {
                    ServiceMirror(ui, service)
                }
            }
            val byRank = ui.ranking.associateBy { it.causeId }
            for (placement in causePlacements) {
                val ranked = byRank[placement.key] ?: continue
                AttachmentPanel(id = placement.key) {
                    CauseMirror(ui, ranked, placement.scale)
                }
            }
            topPlacement?.let { placement ->
                val ranked = byRank[placement.key.removePrefix("top_")]
                if (ranked != null) {
                    AttachmentPanel(id = placement.key) {
                        CauseMirrorDimmed(ranked)
                    }
                }
            }
            verifyPlacement?.let {
                AttachmentPanel(id = RoomUiState.VERIFY_PANEL_ID) {
                    VerifyMirror(ui)
                }
            }
            AttachmentPanel(id = RoomUiState.RAIL_START_ID) {
                RailLabel(ui.room.timeAxis.axisStart.toString().substring(11, 16))
            }
            AttachmentPanel(id = RoomUiState.RAIL_END_ID) {
                RailLabel(ui.room.timeAxis.axisEnd.toString().substring(11, 19))
            }
            AttachmentPanel(id = RoomUiState.COLLAPSE_PANEL_ID) {
                CollapseMirror(ui)
            }
            AttachmentPanel(id = FRONTIER_ID) {
                Text(
                    text = ui.frontierLabelText(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}

/** Position (and first-add) one attachment entity at its placement. */
private fun placePanel(
    content: SpatialViewContent,
    attachments: SpatialViewAttachments,
    panelEntities: MutableMap<String, Entity>,
    addedIds: MutableSet<String>,
    placement: RoomPlacement,
) {
    val entity = panelEntities.getOrPut(placement.key) {
        attachments.entity(placement.key) ?: return
    }
    entity.setPosition(Vector3(placement.x, placement.y, placement.z))
    // addEntity exactly once per id; later calls only re-position.
    if (addedIds.add(placement.key)) {
        content.addEntity(entity)
    }
}

/** Set (or create) this entity's TransformComponent position. */
private fun Entity.setPosition(position: Vector3) {
    val transform = components.get(TransformComponent::class.java)
        ?: TransformComponent(position, EulerAngles(0f, 0f, 0f), Vector3(1f)).also {
            components.set(it)
        }
    transform.setPosition(position)
}

/**
 * Frosted-glass panel: translucent paper tint + soft shadow. No opaque
 * slab anywhere in the room; no blur on text (depth is never on text).
 */
@Composable
private fun GlassPanel(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .background(GlassPaper, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        content()
    }
}

/** A service chip: state icon + name + state word (v2 04 — every one
 * of the six carries its state word, never colour alone). */
@Composable
private fun ServiceMirror(ui: RoomUiState, service: String) {
    val state = ui.serviceStatesAtScrub[service] ?: ServiceState.OK
    GlassPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(stateIconRes(state)),
                contentDescription = null,
                tint = stateColor(state),
                modifier = Modifier.size(20.dp).padding(end = 6.dp),
            )
            Text(
                text = service,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = stateColor(state),
            )
        }
        Text(
            text = state.displayName,
            fontSize = 14.sp,
            color = MutedInk,
        )
    }
}

/** A cause card mirror: rank, title, big share, for/against bar +
 * tally, plus a one-line bundle-true summary (v2 04) at readable
 * scales. Receded/dimmed mirrors (scale < 0.7) stay name + % + tally,
 * like the dimmed cards in v2 06. */
@Composable
private fun CauseMirror(ui: RoomUiState, ranked: RankedCause, scale: Float) {
    val titleSize = when {
        scale >= 1.0f -> 24.sp
        scale >= 0.8f -> 20.sp
        else -> 16.sp
    }
    val shareSize = when {
        scale >= 1.0f -> 30.sp
        scale >= 0.8f -> 26.sp
        else -> 18.sp
    }
    // Fanned at depth: smaller + dimmer, never a text blur.
    val dim = if (scale < 1.0f) 0.75f else 1f
    val liveSupport = ui.liveSupportAtScrub(ranked.causeId)
    val liveContradict = ui.liveContradictAtScrub(ranked.causeId)
    val liveTotal = liveSupport + liveContradict
    GlassPanel {
        Column(modifier = Modifier.alpha(dim)) {
            Text(
                text = "#${ranked.rank}  ${ranked.title}",
                fontSize = titleSize,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Text(
                text = "${ranked.sharePercent}%",
                fontSize = shareSize,
                fontWeight = FontWeight.Bold,
                color = rankColor(ranked.rank),
            )
            // For/against stacked bar.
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
            // V2 — a one-line summary under the tally (bundle-true
            // text, see RoomUiState.causeSummary). Only at readable
            // scales; receded/dimmed mirrors drop it.
            if (scale >= 0.7f) {
                ui.causeSummary(ranked.causeId)?.let { summary ->
                    Text(
                        text = summary,
                        fontSize = 13.sp,
                        color = MutedInk,
                        maxLines = 2,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

/** The closing frame's dimmed #1 mirror, to the side. */
@Composable
private fun CauseMirrorDimmed(ranked: RankedCause) {
    GlassPanel {
        Column(modifier = Modifier.alpha(0.55f)) {
            Text(
                text = "#${ranked.rank}  ${ranked.title}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Text(
                text = "${ranked.sharePercent}%",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = rankColor(ranked.rank),
            )
        }
    }
}

/** The closing frame's centre panel: green FIX VERIFIED. */
@Composable
private fun VerifyMirror(ui: RoomUiState) {
    GlassPanel {
        Text(
            text = "FIX VERIFIED — CHECKOUT RECOVERING ${ui.lastLineClock()}",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = FixGreen,
        )
        Text(
            text = "${ui.room.bundle.logLines.size} lines → 1 decision",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
        )
    }
}

/** One end label of the timeline rail ("03:12" / "03:21:30"). */
@Composable
private fun RailLabel(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MutedInk,
    )
}

/** The collapse counts as a stacked icon bar: icon + number, no words. */
@Composable
private fun CollapseMirror(ui: RoomUiState) {
    val collapse = ui.collapse
    GlassPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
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

/** "#RRGGBB" → Color4 (opaque). */
private fun hexToColor4(hex: String): Color4 {
    val clean = hex.removePrefix("#")
    val value = clean.toLong(16)
    val r = ((value shr 16) and 0xFF) / 255f
    val g = ((value shr 8) and 0xFF) / 255f
    val b = (value and 0xFF) / 255f
    return Color4(r, g, b, 1f)
}

private const val FRONTIER_ID = "wave_frontier"
private const val SLAB_Y = 1.1f
private const val RAIL_Y = 0.85f
private const val RAIL_Z = -2.2f
