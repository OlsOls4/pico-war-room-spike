package com.pico.warroom.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.pico.warroom.IncidentBundle
import com.pico.warroom.Json
import com.pico.warroom.JsonParser
import com.pico.warroom.RoomUiState
import com.pico.warroom.warRoomApp

/**
 * Loop 3 — the spatial shell's Application (mirrors the stage spike).
 * Loads the frozen incident-4815 bundle once per process and owns the
 * canonical [RoomUiState]; the ViewModel wraps this same instance, so
 * the demo state survives config changes either way.
 */
class SpatialApplication : Application() {

    lateinit var ui: RoomUiState
        private set

    override fun onCreate() {
        super.onCreate()
        val json = assets.open("incident-4815.json").readBytes().decodeToString()
        val bundle = IncidentBundle.fromJson(JsonParser.parse(json) as Json.Obj)
        ui = RoomUiState.fromBundle(bundle)
        launch(::warRoomApp)
    }
}
