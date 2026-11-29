// Minimal Stage spike: SpatialLaunchActivity + Application.launch() + Stage
// with ONE ECS geometry (red boundary slab) that sweeps between two Vector3
// positions under app control, and ONE AttachmentPanel label at a Vector3.
// Template: WelcomeSpace sample (PICO Spatial SDK 6.2.8). No Koin, no nav.
package com.pico.stagespike

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Immersion
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage
import com.pico.stagespike.ui.MainPanel
import com.pico.stagespike.ui.StageRoom

fun stageSpikeApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                MainPanel(Modifier.windowConstraints(width = 1280.dp, height = 720.dp))
            }
        }

        Stage(
            id = STAGE_ROOM_ID,
            immersion = Immersion(default = 100, min = 0, max = 100),
        ) {
            PicoTheme { StageRoom() }
        }
    }

const val STAGE_ROOM_ID = "room"
