package com.ganz.launcher.core.platform

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

class AppIconCache {

    private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSize = (maxMemory / 8).coerceAtLeast(1024)

    private val iconCache = object : LruCache<String, ImageBitmap>(cacheSize) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return (value.width * value.height * 4) / 1024
        }
    }

    fun getIcon(packageName: String): ImageBitmap? {
        return iconCache.get(packageName)
    }

    fun putIcon(packageName: String, bitmap: ImageBitmap) {
        iconCache.put(packageName, bitmap)
    }

    fun getOrLoadIcon(context: Context, packageName: String, drawableSupplier: () -> Drawable?): ImageBitmap? {
        iconCache.get(packageName)?.let { return it }

        val drawable = drawableSupplier() ?: return null
        val bitmap = try {
            drawable.toBitmap(width = 96, height = 96, config = Bitmap.Config.ARGB_8888).asImageBitmap()
        } catch (e: Exception) {
            null
        }
        if (bitmap != null) {
            iconCache.put(packageName, bitmap)
        }
        return bitmap
    }

    fun clear() {
        iconCache.evictAll()
    }
}
