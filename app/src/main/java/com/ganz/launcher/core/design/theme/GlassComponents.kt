package com.ganz.launcher.core.design.theme

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.roundToInt

val LocalBlurredWallpaper = staticCompositionLocalOf<ImageBitmap?> { null }

@SuppressLint("MissingPermission")
@Composable
fun FuturisticBackground(
    wallpaperUri: String = "",
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val colors = LocalCustomColors.current

    val wallpaperBitmaps by produceState<Pair<ImageBitmap?, ImageBitmap?>>(
        initialValue = null to null,
        key1 = wallpaperUri
    ) {
        withContext(Dispatchers.IO) {
            val loadedBmp: Bitmap? = if (wallpaperUri.equals("system", ignoreCase = true)) {
                try {
                    val wm = WallpaperManager.getInstance(context)
                    var bmp: Bitmap? = null

                    // 1. Try system wallpaper file descriptor (API 24+)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                        try {
                            wm.getWallpaperFile(WallpaperManager.FLAG_SYSTEM)?.use { pfd ->
                                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                                BitmapFactory.decodeFileDescriptor(pfd.fileDescriptor, null, options)
                                if (options.outWidth > 0 && options.outHeight > 0) {
                                    var sampleSize = 1
                                    val maxDim = 1080
                                    while (options.outWidth / sampleSize > maxDim || options.outHeight / sampleSize > maxDim) {
                                        sampleSize *= 2
                                    }
                                    val decodeOptions = BitmapFactory.Options().apply {
                                        inSampleSize = sampleSize
                                        inPreferredConfig = Bitmap.Config.ARGB_8888
                                    }
                                    wm.getWallpaperFile(WallpaperManager.FLAG_SYSTEM)?.use { pfd2 ->
                                        bmp = BitmapFactory.decodeFileDescriptor(pfd2.fileDescriptor, null, decodeOptions)
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            bmp = null
                        }
                    }

                    // 2. Fallback to drawable / peekDrawable / fastDrawable
                    if (bmp == null) {
                        val drawable = try {
                            wm.drawable ?: wm.peekDrawable() ?: wm.fastDrawable
                        } catch (e: Exception) {
                            try { wm.peekDrawable() ?: wm.fastDrawable } catch (e2: Exception) { null }
                        }
                        if (drawable != null) {
                            bmp = if (drawable is BitmapDrawable) {
                                drawable.bitmap
                            } else {
                                drawable.toBitmap(config = Bitmap.Config.ARGB_8888)
                            }
                        }
                    }

                    // Downsample if needed
                    val currBmp = bmp
                    if (currBmp != null && (currBmp.width > 1080 || currBmp.height > 1080)) {
                        val maxDim = 1080
                        val ratio = minOf(maxDim.toFloat() / currBmp.width, maxDim.toFloat() / currBmp.height)
                        val w = (currBmp.width * ratio).roundToInt().coerceAtLeast(1)
                        val h = (currBmp.height * ratio).roundToInt().coerceAtLeast(1)
                        Bitmap.createScaledBitmap(currBmp, w, h, true)
                    } else {
                        currBmp
                    }
                } catch (e: Exception) {
                    null
                }
            } else {
                try {
                    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.assets.open("bg.png").use { stream ->
                        BitmapFactory.decodeStream(stream, null, options)
                    }
                    var sampleSize = 1
                    val maxDim = 1080
                    while (options.outWidth / sampleSize > maxDim || options.outHeight / sampleSize > maxDim) {
                        sampleSize *= 2
                    }
                    val decodeOptions = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    context.assets.open("bg.png").use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOptions)
                    }
                } catch (e: Exception) {
                    null
                }
            }

            val rawImageBmp = loadedBmp?.asImageBitmap()
            val blurredImageBmp = loadedBmp?.let {
                try {
                    fastBlur(it, scale = 0.20f, radius = 18)?.asImageBitmap()
                } catch (e: Exception) {
                    null
                }
            }

            value = rawImageBmp to blurredImageBmp
        }
    }

    val (rawWallpaperImageBitmap, blurredWallpaperBitmap) = wallpaperBitmaps

    CompositionLocalProvider(LocalBlurredWallpaper provides blurredWallpaperBitmap) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    if (wallpaperUri.equals("system", ignoreCase = true)) Color.Transparent
                    else colors.mainBackground
                )
        ) {
            if (rawWallpaperImageBitmap != null) {
                Image(
                    bitmap = rawWallpaperImageBitmap,
                    contentDescription = "Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Dark translucent overlay for contrast & depth
            if (!wallpaperUri.equals("system", ignoreCase = true) || rawWallpaperImageBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.20f),
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.28f)
                                )
                            )
                        )
                )
            } else {
                // Subtle dark overlay when native system wallpaper is rendered behind the window
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.12f))
                )
            }

            content()
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    backgroundColor: Color = LocalCustomColors.current.glassPanel,
    borderColor: Color = LocalCustomColors.current.glassBorder,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val blurredWallpaper = LocalBlurredWallpaper.current

    Box(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = LocalCustomColors.current.primaryViolet.copy(alpha = 0.40f),
                spotColor = LocalCustomColors.current.electricBlue.copy(alpha = 0.50f)
            )
            .clip(shape)
    ) {
        // True Frosted Glass Blurred Wallpaper Layer (using matchParentSize to fit card bounds exactly)
        if (blurredWallpaper != null) {
            Image(
                bitmap = blurredWallpaper,
                contentDescription = "Blurred Glass Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }

        // Frosted Glass Tint & Specular Highlight Layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.25f),
                            backgroundColor.copy(alpha = 0.68f),
                            backgroundColor.copy(alpha = 0.85f),
                            Color.Black.copy(alpha = 0.40f)
                        )
                    )
                )
        )

        // Specular Rim Border Layer (Crisp Reflected Light Edge)
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.70f),
                            borderColor.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.50f)
                        )
                    ),
                    shape = shape
                )
        )

        // Content Layer (Unblurred text, icons, buttons)
        content()
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "glass_button_scale"
    )

    GlassCard(
        modifier = modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        cornerRadius = cornerRadius,
        content = content
    )
}

@Composable
fun AppIconBox(
    iconBitmap: ImageBitmap?,
    label: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color = Color.Unspecified,
    colors: CustomLauncherColors = LocalCustomColors.current,
    contentPadding: Dp = 8.dp,
    fallbackFontSize: TextUnit = 20.sp
) {
    val actualBgColor = if (backgroundColor != Color.Unspecified) backgroundColor else colors.secondaryBackground.copy(alpha = 0.85f)
    Box(
        modifier = modifier
            .clip(shape)
            .background(actualBgColor)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = label,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = label.take(1),
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = fallbackFontSize
            )
        }
    }
}

/**
 * Applies hardware RenderEffect blur on Android 12+ (API 31+) with safe no-op fallback on older versions.
 */
fun Modifier.backdropBlurCompat(radius: Dp): Modifier {
    return if (radius > 0.dp && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        this.blur(radius = radius, edgeTreatment = BlurredEdgeTreatment.Unbounded)
    } else {
        this
    }
}

/**
 * Sleek modern frosted-glass blur surface that preserves the active GABUT launcher theme colors.
 */
@Composable
fun ModernBlurPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    tintAlpha: Float = 0.56f,
    highlightBorder: Boolean = false,
    accentColor: Color = LocalCustomColors.current.primaryViolet,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalCustomColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val blurredWallpaper = LocalBlurredWallpaper.current

    Box(
        modifier = modifier
            .shadow(
                elevation = if (highlightBorder) 20.dp else 12.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = if (highlightBorder) 0.45f else 0.25f),
                spotColor = colors.electricBlue.copy(alpha = if (highlightBorder) 0.50f else 0.30f)
            )
            .clip(shape)
    ) {
        if (blurredWallpaper != null) {
            Image(
                bitmap = blurredWallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.16f),
                            colors.glassPanel.copy(alpha = tintAlpha),
                            colors.secondaryBackground.copy(alpha = (tintAlpha + 0.18f).coerceAtMost(0.92f))
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = if (highlightBorder) 1.5.dp else 1.dp,
                    brush = Brush.linearGradient(
                        colors = if (highlightBorder) {
                            listOf(
                                colors.accentCyan.copy(alpha = 0.90f),
                                accentColor.copy(alpha = 0.85f),
                                colors.electricBlue.copy(alpha = 0.80f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.45f),
                                colors.glassBorder.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.35f)
                            )
                        }
                    ),
                    shape = shape
                )
        )

        content()
    }
}

@Composable
fun GlassActionPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    accentColor: Color = Color.Unspecified,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalCustomColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "glass_pill_scale"
    )
    val effectiveAccent = if (accentColor != Color.Unspecified) accentColor else colors.primaryViolet
    val isTinted = accentColor != Color.Unspecified

    ModernBlurPanel(
        modifier = modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        cornerRadius = cornerRadius,
        tintAlpha = if (isTinted) 0.38f else 0.54f,
        highlightBorder = isTinted,
        accentColor = effectiveAccent
    ) {
        if (isTinted) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(effectiveAccent.copy(alpha = 0.28f))
            )
        }
        content()
    }
}

/**
 * Fast Stack Blur Algorithm for true cross-version hardware & software wallpaper blur.
 */
private fun fastBlur(sentBitmap: Bitmap, scale: Float, radius: Int): Bitmap? {
    var bitmap = sentBitmap
    val width = (bitmap.width * scale).roundToInt()
    val height = (bitmap.height * scale).roundToInt()
    if (width < 1 || height < 1) return null
    bitmap = Bitmap.createScaledBitmap(bitmap, width, height, false)

    val w = bitmap.width
    val h = bitmap.height
    val pix = IntArray(w * h)
    bitmap.getPixels(pix, 0, w, 0, 0, w, h)

    val wm = w - 1
    val hm = h - 1
    val wh = w * h
    val div = radius + radius + 1

    val r = IntArray(wh)
    val g = IntArray(wh)
    val b = IntArray(wh)
    var rsum: Int
    var gsum: Int
    var bsum: Int
    var x: Int
    var y: Int
    var i: Int
    var p: Int
    var yp: Int
    var yi: Int
    var yw: Int
    val vmin = IntArray(Math.max(w, h))

    var divsum = div + 1 shr 1
    divsum *= divsum
    val dv = IntArray(256 * divsum)
    i = 0
    while (i < 256 * divsum) {
        dv[i] = i / divsum
        i++
    }

    yi = 0
    yw = 0

    val stack = Array(div) { IntArray(3) }
    var stackpointer: Int
    var stackstart: Int
    var rbs: Int
    val r1 = radius + 1
    var rsumin: Int
    var gsumin: Int
    var bsumin: Int
    var rsumout: Int
    var gsumout: Int
    var bsumout: Int

    y = 0
    while (y < h) {
        bsum = 0
        gsum = bsum
        rsum = gsum
        bsumin = rsum
        gsumin = bsumin
        rsumin = gsumin
        bsumout = rsumin
        gsumout = bsumout
        rsumout = gsumout
        i = -radius
        while (i <= radius) {
            p = pix[yi + Math.min(wm, Math.max(i, 0))]
            val sir = stack[i + radius]
            sir[0] = p and 0xff0000 shr 16
            sir[1] = p and 0x00ff00 shr 8
            sir[2] = p and 0x0000ff
            rbs = r1 - Math.abs(i)
            rsum += sir[0] * rbs
            gsum += sir[1] * rbs
            bsum += sir[2] * rbs
            if (i > 0) {
                rsumin += sir[0]
                gsumin += sir[1]
                bsumin += sir[2]
            } else {
                rsumout += sir[0]
                gsumout += sir[1]
                bsumout += sir[2]
            }
            i++
        }
        stackpointer = radius

        x = 0
        while (x < w) {
            r[yi] = dv[rsum]
            g[yi] = dv[gsum]
            b[yi] = dv[bsum]

            rsum -= rsumout
            gsum -= gsumout
            bsum -= bsumout

            stackstart = stackpointer - radius + div
            val sir = stack[stackstart % div]

            rsumout -= sir[0]
            gsumout -= sir[1]
            bsumout -= sir[2]

            if (y == 0) {
                vmin[x] = Math.min(x + radius + 1, wm)
            }
            p = pix[yw + vmin[x]]

            sir[0] = p and 0xff0000 shr 16
            sir[1] = p and 0x00ff00 shr 8
            sir[2] = p and 0x0000ff

            rsumin += sir[0]
            gsumin += sir[1]
            bsumin += sir[2]

            rsum += rsumin
            gsum += gsumin
            bsum += bsumin

            stackpointer = (stackpointer + 1) % div
            val sir2 = stack[stackpointer % div]

            rsumout += sir2[0]
            gsumout += sir2[1]
            bsumout += sir2[2]

            rsumin -= sir2[0]
            gsumin -= sir2[1]
            bsumin -= sir2[2]

            yi++
            x++
        }
        yw += w
        y++
    }
    x = 0
    while (x < w) {
        bsum = 0
        gsum = bsum
        rsum = gsum
        bsumin = rsum
        gsumin = bsumin
        rsumin = gsumin
        bsumout = rsumin
        gsumout = bsumout
        rsumout = gsumout
        val yp2 = -radius * w
        i = -radius
        yp = yp2
        while (i <= radius) {
            yi = Math.max(0, yp) + x
            val sir = stack[i + radius]
            sir[0] = r[yi]
            sir[1] = g[yi]
            sir[2] = b[yi]
            rbs = r1 - Math.abs(i)
            rsum += r[yi] * rbs
            gsum += g[yi] * rbs
            bsum += b[yi] * rbs
            if (i > 0) {
                rsumin += sir[0]
                gsumin += sir[1]
                bsumin += sir[2]
            } else {
                rsumout += sir[0]
                gsumout += sir[1]
                bsumout += sir[2]
            }
            if (i < hm) {
                yp += w
            }
            i++
        }
        yi = x
        stackpointer = radius
        y = 0
        while (y < h) {
            pix[yi] = -0x1000000 and pix[yi] or (dv[rsum] shl 16) or (dv[gsum] shl 8) or dv[bsum]
            rsum -= rsumout
            gsum -= gsumout
            bsum -= bsumout

            stackstart = stackpointer - radius + div
            val sir = stack[stackstart % div]

            rsumout -= sir[0]
            gsumout -= sir[1]
            bsumout -= sir[2]

            if (x == 0) {
                vmin[y] = Math.min(y + r1, hm) * w
            }
            p = x + vmin[y]

            sir[0] = r[p]
            sir[1] = g[p]
            sir[2] = b[p]

            rsumin += sir[0]
            gsumin += sir[1]
            bsumin += sir[2]

            rsum += rsumin
            gsum += gsumin
            bsum += bsumin

            stackpointer = (stackpointer + 1) % div
            val sir2 = stack[stackpointer % div]

            rsumout += sir2[0]
            gsumout += sir2[1]
            bsumout += sir2[2]

            rsumin -= sir2[0]
            gsumin -= sir2[1]
            bsumin -= sir2[2]

            yi += w
            y++
        }
        x++
    }
    return Bitmap.createBitmap(pix, w, h, Bitmap.Config.ARGB_8888)
}
