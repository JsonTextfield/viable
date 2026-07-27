package com.jsontextfield.viable.ui.previews.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.jsontextfield.viable.ui.components.StopsList
import com.jsontextfield.viable.ui.model.Stop

@Preview
@Composable
private fun StopListPreview() {
    StopsList(
        stops = (1 until 10).map {
            Stop(code = "$it", name = "Stop $it", eta = "${it * 7}m")
        },
    )
}
