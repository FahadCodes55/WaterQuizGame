package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Keeps only the current zone background image and the next zone background image
 * in memory at sharp native resolution (inScaled = false, ARGB_8888), releasing
 * all other zone images so low-end devices do not run out of memory.
 */
object ZoneBackgroundCache {
    private val activeBitmaps = LinkedHashMap<Int, ImageBitmap>(3)

    @Synchronized
    fun getCached(@DrawableRes resId: Int): ImageBitmap? {
        return activeBitmaps[resId]
    }

    @Synchronized
    fun retainOnly(@DrawableRes primaryResId: Int, @DrawableRes secondaryResId: Int) {
        val iterator = activeBitmaps.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key != primaryResId && entry.key != secondaryResId) {
                iterator.remove()
            }
        }
    }

    fun getOrLoad(context: Context, @DrawableRes resId: Int): ImageBitmap? {
        getCached(resId)?.let { return it }

        val options = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeResource(context.resources, resId, options) ?: return null
        val imageBitmap = decoded.asImageBitmap()
        synchronized(this) {
            activeBitmaps[resId] = imageBitmap
        }
        return imageBitmap
    }
}

@Composable
fun rememberZoneImageBitmap(
    @DrawableRes resId: Int,
    @DrawableRes preloadNextResId: Int
): ImageBitmap? {
    val context = LocalContext.current
    var bitmap by remember(resId) {
        mutableStateOf(
            ZoneBackgroundCache.getOrLoad(context, resId).also {
                ZoneBackgroundCache.retainOnly(resId, preloadNextResId)
            }
        )
    }

    LaunchedEffect(resId, preloadNextResId) {
        if (bitmap == null) {
            val loaded = withContext(Dispatchers.IO) {
                ZoneBackgroundCache.getOrLoad(context, resId)
            }
            bitmap = loaded
        }
        if (preloadNextResId != resId) {
            withContext(Dispatchers.IO) {
                ZoneBackgroundCache.getOrLoad(context, preloadNextResId)
            }
        }
        ZoneBackgroundCache.retainOnly(resId, preloadNextResId)
    }

    return bitmap
}
