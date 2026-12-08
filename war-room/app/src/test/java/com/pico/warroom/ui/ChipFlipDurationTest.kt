package com.pico.warroom.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Build 20 — the chip side-flip must SURVIVE the render cadence.
 * Loop 11 proved the 300 ms slide produces zero intermediate frames
 * in the recorded clip (Innovation: all 736 frames; Polish: 738
 * frames — single-frame side swaps, f358→f359, chip centre −104 px),
 * because the emulator's ~5.5 fps effective render cadence swallows
 * a 300 ms animation. A 700 ms slide spans ~4 rendered frames, so
 * intermediate chip positions must exist in the clip. This test pins
 * the duration floor (≥600 ms); the clip is the real verification —
 * a unit test cannot see the render cadence, so the Build 20
 * verification checks the flip frame-by-frame in b20-glide.mp4.
 */
class ChipFlipDurationTest {

    @Test
    fun chipFlipDurationSurvivesRenderCadence() {
        assertTrue("CHIP_FLIP_MS ($CHIP_FLIP_MS) must be ≥ 600 ms so the slide survives the ~5.5 fps render cadence", CHIP_FLIP_MS >= 600L)
    }
}
