package io.github.fbruxel.karoohello.extension

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.extension.DataTypeImpl
import io.hammerhead.karooext.internal.Emitter
import io.hammerhead.karooext.internal.ViewEmitter
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.StreamState
import io.hammerhead.karooext.models.UpdateGraphicConfig
import io.hammerhead.karooext.models.ViewConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Custom data type "hello-speed".
 *
 * - Stream: republishes the built-in SPEED stream under this type, so the
 *   field also has a plain numeric value.
 * - View: graphical field that renders "Hello World" plus the live speed.
 *
 * Note: Karoo delivers SPEED values in metres per second; the view converts
 * to km/h for display.
 */
@OptIn(ExperimentalGlanceRemoteViewsApi::class)
class HelloSpeedDataType(
    private val karooSystem: KarooSystemService,
    extension: String,
) : DataTypeImpl(extension, "hello-speed") {

    private val glance = GlanceRemoteViews()

    override fun startStream(emitter: Emitter<StreamState>) {
        val job = CoroutineScope(Dispatchers.IO).launch {
            karooSystem.streamDataFlow(DataType.Type.SPEED).collect { state ->
                when (state) {
                    is StreamState.Streaming -> {
                        val speed = state.dataPoint.singleValue
                        if (speed != null) {
                            emitter.onNext(
                                state.copy(
                                    dataPoint = state.dataPoint.copy(
                                        dataTypeId = dataTypeId,
                                        values = mapOf(DataType.Field.SINGLE to speed),
                                    ),
                                ),
                            )
                        } else {
                            emitter.onNext(StreamState.NotAvailable)
                        }
                    }
                    else -> emitter.onNext(state)
                }
            }
        }
        emitter.setCancellable { job.cancel() }
    }

    override fun startView(context: Context, config: ViewConfig, emitter: ViewEmitter) {
        val configJob = CoroutineScope(Dispatchers.IO).launch {
            // The underlying numeric formatting follows the built-in speed type
            // (so Karoo's unit preferences apply to the fallback rendering).
            emitter.onNext(UpdateGraphicConfig(formatDataTypeId = DataType.Type.SPEED))
        }
        val viewJob = CoroutineScope(Dispatchers.IO).launch {
            karooSystem.streamDataFlow(DataType.Type.SPEED).collect { state ->
                val speedMs = (state as? StreamState.Streaming)?.dataPoint?.singleValue
                val result = glance.compose(context, DpSize.Unspecified) {
                    HelloSpeed(speedMs = speedMs)
                }
                emitter.updateView(result.remoteViews)
            }
        }
        emitter.setCancellable {
            configJob.cancel()
            viewJob.cancel()
        }
    }
}
