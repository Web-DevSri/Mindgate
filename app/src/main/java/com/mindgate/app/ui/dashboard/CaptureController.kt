package com.mindgate.app.ui.dashboard

import android.graphics.Bitmap
import android.graphics.Picture
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.nativeCanvas

/**
 * Records the drawing of a composable into an Android [Picture] every frame,
 * so it can be exported to a [Bitmap] on demand (e.g. for sharing). This is
 * the pre-graphicsLayer capture approach, compatible with Compose 1.6 /
 * minSdk 26.
 */
class CaptureController {
    private val picture = Picture()

    internal fun record(): Picture = picture

    /** Snapshot the last drawn frame as a bitmap, or null if not yet laid out. */
    fun toBitmap(): Bitmap? {
        val w = picture.width
        val h = picture.height
        if (w <= 0 || h <= 0) return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Bitmap.createBitmap(picture)
        } else {
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            android.graphics.Canvas(bmp).drawPicture(picture)
            bmp
        }
    }
}

@Composable
fun rememberCaptureController(): CaptureController = remember { CaptureController() }

/**
 * Apply to the composable you want to be shareable. Its drawn output is
 * mirrored into [controller]'s picture so [CaptureController.toBitmap] returns
 * exactly what's on screen.
 */
fun Modifier.capturable(controller: CaptureController): Modifier = this.drawWithCache {
    val width = size.width.toInt().coerceAtLeast(1)
    val height = size.height.toInt().coerceAtLeast(1)
    onDrawWithContent {
        val picture = controller.record()
        val pictureCanvas = Canvas(picture.beginRecording(width, height))
        CanvasDrawScope().draw(this, layoutDirection, pictureCanvas, size) {
            this@onDrawWithContent.drawContent()
        }
        picture.endRecording()
        drawContext.canvas.nativeCanvas.drawPicture(picture)
    }
}
