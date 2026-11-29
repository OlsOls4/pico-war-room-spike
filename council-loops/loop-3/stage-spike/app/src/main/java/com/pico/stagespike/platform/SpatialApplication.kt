package com.pico.stagespike.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.pico.stagespike.stageSpikeApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::stageSpikeApp)
    }
}
