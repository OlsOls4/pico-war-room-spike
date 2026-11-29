package com.pico.stagespike.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.containers.closeStage
import com.pico.stagespike.STAGE_ROOM_ID
import kotlinx.coroutines.launch

/**
 * Flat control panel (DefaultWindowContainer). One button opens the Stage;
 * the wavefront inside the Stage then sweeps on its own between two Vector3
 * positions so the movement is visible without any further input.
 */
@Composable
fun MainPanel(modifier: Modifier = Modifier) {
    val coroutine = rememberCoroutineScope()
    val spatialNavigator = LocalSpatialNavigator.current
    Column(modifier = modifier.padding(48.dp)) {
        Text(
            text = "STAGE SPIKE",
            fontSize = 40.sp,
            fontWeight = FontWeight(700),
            lineHeight = 44.sp,
        )
        Spacer(modifier = Modifier.size(16.dp))
        Text(
            text = "Tap ENTER THE ROOM. Inside the Stage a red boundary slab sweeps " +
                "between z = -1.2 m and z = -3.4 m every ~1.6 s, with a label " +
                "attached above it. That slab is the wavefront; the label is the " +
                "cause/service label mechanism.",
            fontSize = 20.sp,
            fontWeight = FontWeight(500),
            lineHeight = 28.sp,
        )
        Spacer(modifier = Modifier.size(32.dp))
        Button(
            onClick = {
                coroutine.launch {
                    spatialNavigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Full)
                }
            }
        ) {
            Text(text = "ENTER THE ROOM", fontSize = 24.sp, fontWeight = FontWeight(700))
        }
        Spacer(modifier = Modifier.size(16.dp))
        Button(
            onClick = {
                coroutine.launch { closeStage() }
            }
        ) {
            Text(text = "CLOSE STAGE", fontSize = 24.sp, fontWeight = FontWeight(700))
        }
    }
}
