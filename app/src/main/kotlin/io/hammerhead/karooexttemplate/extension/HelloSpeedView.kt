package io.github.fbruxel.karoohello.extension

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import kotlin.math.roundToInt

/**
 * The graphical data field: "Hello World" over the live speed in km/h.
 * [speedMs] is the raw Karoo speed value in metres per second,
 * or null when no speed is available yet.
 */
@Composable
fun HelloSpeed(speedMs: Double?) {
    val speedText = if (speedMs == null) {
        "-- km/h"
    } else {
        "${(speedMs * 3.6).roundToInt()} km/h"
    }
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
    ) {
        Text(
            text = "Hello World",
            style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp),
        )
        Text(
            text = speedText,
            style = TextStyle(fontSize = 14.sp),
            modifier = GlanceModifier.padding(top = 2.dp),
        )
    }
}
