package com.mindgate.app.ui.dashboard

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Saves [bitmap] to a FileProvider-shared cache file and launches the system
 * share sheet, which surfaces WhatsApp, Instagram, etc.
 */
fun shareBitmap(context: Context, bitmap: Bitmap) {
    val dir = File(context.cacheDir, "shared_images").apply { mkdirs() }
    val file = File(dir, "mindgate_progress.png")
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "My progress on MindGate ✦")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(
        Intent.createChooser(send, "Share your progress")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}
