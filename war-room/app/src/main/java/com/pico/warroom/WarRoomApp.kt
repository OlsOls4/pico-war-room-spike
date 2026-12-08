package com.pico.warroom

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Immersion
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage
import com.pico.warroom.platform.SpatialApplication
import com.pico.warroom.ui.WarRoomPanel
import com.pico.warroom.ui.WarRoomRoom

/**
 * Loop 3 — the app entry (mirrors the stage spike's shape exactly):
 * a DefaultWindowContainer holding the full triage control panel, plus
 * a Stage holding the 3D room. All interaction lives on the control
 * panel; the room's panels are read-only visual mirrors.
 */
fun warRoomApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                // rememberWarRoomUi() is @Composable, so it is called
                // inside the container lambdas (same instance either way).
                // Loop 16 — TRY 800dp (the spec's ~16:10 aspect, up
                // from 720dp). Verify live: revert to 720dp if the
                // window is clamped or overlaps the room's timeline bar.
                WarRoomPanel(
                    rememberWarRoomUi(),
                    Modifier.windowConstraints(width = 1280.dp, height = 800.dp),
                )
            }
        }

        // Concept 5 — minimum immersion: the verdict panel lives in
        // the user's real room, NOT a blacked-out void. Immersion 0
        // means full passthrough — but only under StageStyle.Mixed:
        // Build 6 opened the Stage with StageStyle.Full, which per the
        // 6.2.8 SDK docs turns video passthrough OFF ("App takeover
        // all display"), so the Stage was a black void at immersion 0
        // (logcat: SeeThrough needsPass=false). WarRoomPanel now opens
        // it Mixed; on a real headset the user's real room shows, in
        // the emulator the emulator's simulated living room.
        Stage(
            id = STAGE_ROOM_ID,
            immersion = Immersion(default = 0, min = 0, max = 100),
        ) {
            PicoTheme { WarRoomRoom(rememberWarRoomUi()) }
        }
    }

/**
 * The RoomUiState for this composition: the ViewModel's instance when
 * the spatial host provides a ViewModelStoreOwner, else the
 * Application's canonical instance (same object — the factory wraps
 * app.ui — so the two paths can never disagree).
 */
@Composable
private fun rememberWarRoomUi(): RoomUiState {
    val app = LocalContext.current.applicationContext as SpatialApplication
    return if (LocalViewModelStoreOwner.current != null) {
        val vm: WarRoomViewModel = viewModel(factory = WarRoomViewModel.Factory(app.ui))
        vm.ui
    } else {
        app.ui
    }
}

const val STAGE_ROOM_ID = "room"
