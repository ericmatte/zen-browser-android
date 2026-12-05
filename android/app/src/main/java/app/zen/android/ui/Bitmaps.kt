package app.zen.android.ui

import android.graphics.Bitmap

/** Hardware bitmaps live on the GPU and cannot be read pixel by pixel; this returns one that can. */
fun Bitmap.readable(): Bitmap = if (config == Bitmap.Config.HARDWARE) copy(Bitmap.Config.ARGB_8888, false) else this
