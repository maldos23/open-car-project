package org.opencarproject.launcher.core.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.TypedValue
import androidx.core.app.NotificationManagerCompat
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toBitmap

/**
 * Utilities and extensions reused across the app.
 * Kept free of business rules: only conversions and platform adaptations.
 */

/** Converts dp to pixels (Float). */
fun Context.dp(value: Float): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

/** Converts dp to pixels (Int). */
fun Context.dpInt(value: Float): Int = dp(value).toInt()

/** Renders a [Drawable] (e.g. an app icon) into a square [ImageBitmap]. */
fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
    val bitmap = createBitmap(sizePx, sizePx)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, sizePx, sizePx)
    draw(canvas)
    return bitmap.asImageBitmap()
}

/**
 * Renders a [Drawable] into an [ImageBitmap] of the given size, preserving its aspect
 * ratio (centered). Useful for widget previews, which are not square.
 */
fun Drawable.toImageBitmapAspect(widthPx: Int, heightPx: Int): ImageBitmap {
    val intrinsicW = intrinsicWidth.coerceAtLeast(1)
    val intrinsicH = intrinsicHeight.coerceAtLeast(1)
    val scale = minOf(widthPx.toFloat() / intrinsicW, heightPx.toFloat() / intrinsicH)
    val w = (intrinsicW * scale).toInt().coerceAtLeast(1)
    val h = (intrinsicH * scale).toInt().coerceAtLeast(1)
    val bitmap = createBitmap(widthPx, heightPx)
    val canvas = Canvas(bitmap)
    val left = (widthPx - w) / 2
    val top = (heightPx - h) / 2
    setBounds(left, top, left + w, top + h)
    draw(canvas)
    return bitmap.asImageBitmap()
}

/**
 * Renders a [Drawable] no larger than [maxPx] on its longest side, preserving its aspect ratio.
 * Notification icons can be full-size photos: decoding them as is wastes megabytes per card.
 */
fun Drawable.toBoundedImageBitmap(maxPx: Int): ImageBitmap {
    val w = intrinsicWidth.takeIf { it > 0 } ?: maxPx
    val h = intrinsicHeight.takeIf { it > 0 } ?: maxPx
    val scale = minOf(1f, maxPx.toFloat() / maxOf(w, h))
    return toBitmap((w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1)).asImageBitmap()
}

/** The app's name, or its package name if it can't be read (e.g. just uninstalled). */
fun Context.appLabel(packageName: String): String = runCatching {
    packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
}.getOrDefault(packageName)

/** The app's icon at [sizeDp], or `null` if it can't be read. */
fun Context.appIcon(packageName: String, sizeDp: Float): ImageBitmap? = runCatching {
    packageManager.getApplicationIcon(packageName).toImageBitmap(dpInt(sizeDp))
}.getOrNull()

/** Opens the system uninstall confirmation for [packageName] (no-op if there is no installer UI). */
fun Context.requestUninstall(packageName: String) {
    runCatching { startActivity(Intent(Intent.ACTION_DELETE, Uri.fromParts("package", packageName, null))) }
}

/** The default music app, or the system's chooser between several. */
private fun musicAppIntent(): Intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)

/** `true` if [openMusicApp] has something to open. */
fun Context.hasMusicApp(): Boolean =
    musicAppIntent().selector?.let { packageManager.resolveActivity(it, PackageManager.MATCH_DEFAULT_ONLY) } != null

fun Context.openMusicApp() {
    runCatching { startActivity(musicAppIntent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

/** `true` if the user granted notification access (also required to read MediaSessions). */
fun Context.hasNotificationAccess(): Boolean =
    NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)

private const val GOOGLE_APP_PACKAGE = "com.google.android.googlequicksearchbox"

/** Opens the voice assistant over whatever is in front; `false` if there is none. */
fun Context.openAssistant(): Boolean {
    // VOICE_COMMAND targeted at the Google app opens the Assistant session, listening (same as
    // "Ok Google"). Plain ACTION_ASSIST opens the Google app on its search screen, so it's only
    // kept as a fallback.
    val voice = Intent(Intent.ACTION_VOICE_COMMAND).setPackage(GOOGLE_APP_PACKAGE)
    return sequenceOf(voice, Intent(Intent.ACTION_ASSIST)).any { intent ->
        runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
    }
}
