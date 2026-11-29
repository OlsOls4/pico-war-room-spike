package com.pico.stagespike.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The Stage room. Proves the two mechanisms route (a) needs:
 *
 * 1. Wavefront: a red boundary slab (thin box, 2.0 x 0.06 x 0.6 m, unlit red
 *    material) placed at a Vector3 via TransformComponent, then moved by the
 *    app between WAVE_NEAR (z = -1.2 m) and WAVE_FAR (z = -3.4 m) on a timer.
 *    The move is driven through SpatialView's `update` lambda, which reads
 *    Compose state — the same mechanism WelcomeSpace uses for scale/drag.
 * 2. Label: an AttachmentPanel ("C1 pay-gw · 82.9%") attached to an entity
 *    positioned at a Vector3 just above the slab, following it as it sweeps.
 */
@Composable
fun StageRoom() {
    var waveZ by remember { mutableStateOf(WAVE_NEAR) }
    var slab by remember { mutableStateOf<ModelEntity?>(null) }
    var labelEntity by remember { mutableStateOf<Entity?>(null) }
    var mesh by remember { mutableStateOf<MeshResource?>(null) }
    var material by remember { mutableStateOf<UnlitMaterial?>(null) }

    // Sweep the wavefront back and forth under app control.
    LaunchedEffect(Unit) {
        while (true) {
            delay(1600)
            waveZ = if (waveZ < -2f) WAVE_NEAR else WAVE_FAR
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            slab?.takeIf { it.valid }?.destroy()
            labelEntity?.takeIf { it.valid }?.destroy()
            mesh?.takeIf { it.valid }?.close()
            material?.takeIf { it.valid }?.close()
            slab = null
            labelEntity = null
            mesh = null
            material = null
        }
    }

    SpatialView(
        initial = { content, attachments ->
            val boxMesh = withContext(Dispatchers.IO) {
                MeshResource.createBox(BoxOption(Vector3(2.0f, 0.06f, 0.6f)))
            }
            val redMaterial = withContext(Dispatchers.IO) {
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(Color4(1f, 0.25f, 0.2f, 1f))
                }
            }
            mesh = boxMesh
            material = redMaterial
            slab = ModelEntity(boxMesh, redMaterial).apply {
                setPosition(Vector3(0f, WAVE_Y, waveZ))
                content.addEntity(this)
            }
            labelEntity = attachments.entity(LABEL_ID)?.apply {
                setPosition(Vector3(0f, LABEL_Y, waveZ))
                content.addEntity(this)
            }
        },
        update = { _, _ ->
            slab?.setPosition(Vector3(0f, WAVE_Y, waveZ))
            labelEntity?.setPosition(Vector3(0f, LABEL_Y, waveZ))
        },
        attachments = {
            AttachmentPanel(id = LABEL_ID) {
                Text(
                    text = "C1 pay-gw · 82.9%",
                    fontSize = 28.sp,
                    fontWeight = FontWeight(700),
                )
            }
        }
    )
}

/** Set (or create) this entity's TransformComponent position. */
private fun Entity.setPosition(position: Vector3) {
    val transform = components.get(TransformComponent::class.java)
        ?: TransformComponent(position, EulerAngles(0f, 0f, 0f), Vector3(1f)).also {
            components.set(it)
        }
    transform.setPosition(position)
}

private const val LABEL_ID = "wave_label"
private const val WAVE_Y = 1.2f
private const val LABEL_Y = 1.75f
private const val WAVE_NEAR = -1.2f
private const val WAVE_FAR = -3.4f
