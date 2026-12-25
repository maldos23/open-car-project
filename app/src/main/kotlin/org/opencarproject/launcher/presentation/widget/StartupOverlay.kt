package org.opencarproject.launcher.presentation.widget

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.PixelFormat
import android.graphics.Point
import android.graphics.SurfaceTexture
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.MediaPlayer
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.StartupAnimation
import org.opencarproject.launcher.core.pure.StartupMath
import org.opencarproject.launcher.data.source.StartupMediaSource
import org.opencarproject.launcher.data.source.VehicleSignals
import org.opencarproject.launcher.presentation.common.localized
import java.io.File

/** Video and settings thumbnail of each built-in animation (made in `tools/startup-animations`). */
internal val StartupAnimation.video: Int?
    @RawRes get() = when (this) {
        StartupAnimation.OFF, StartupAnimation.CUSTOM -> null
        StartupAnimation.KIA_GT_LINE -> R.raw.startup_kia_gt_line
        StartupAnimation.KIA -> R.raw.startup_kia
        StartupAnimation.JEEP -> R.raw.startup_jeep
        StartupAnimation.CHEVROLET -> R.raw.startup_chevrolet
        StartupAnimation.FORD -> R.raw.startup_ford
        StartupAnimation.TOYOTA -> R.raw.startup_toyota
        StartupAnimation.NISSAN -> R.raw.startup_nissan
        StartupAnimation.SUZUKI -> R.raw.startup_suzuki
        StartupAnimation.HONDA -> R.raw.startup_honda
    }

internal val StartupAnimation.thumbnail: Int?
    @DrawableRes get() = when (this) {
        StartupAnimation.OFF, StartupAnimation.CUSTOM -> null
        StartupAnimation.KIA_GT_LINE -> R.drawable.startup_kia_gt_line
        StartupAnimation.KIA -> R.drawable.startup_kia
        StartupAnimation.JEEP -> R.drawable.startup_jeep
        StartupAnimation.CHEVROLET -> R.drawable.startup_chevrolet
        StartupAnimation.FORD -> R.drawable.startup_ford
        StartupAnimation.TOYOTA -> R.drawable.startup_toyota
        StartupAnimation.NISSAN -> R.drawable.startup_nissan
        StartupAnimation.SUZUKI -> R.drawable.startup_suzuki
        StartupAnimation.HONDA -> R.drawable.startup_honda
    }

/**
 * Full-screen animation when the car turns on. Head units sleep with the ignition instead of
 * shutting down, so it follows the screen: going off leaves a black cover ready (the last app is
 * never seen on waking) and coming back on plays the animation. Also plays on a real boot.
 * It never stands in the way: a tap, a key, reverse gear or a time limit remove it.
 */
// Holds only windows built on the application context, removed when the animation ends.
@SuppressLint("StaticFieldLeak")
object StartupOverlay {

    private const val TAG = "StartupOverlay"
    /** Removes the cover if the screen never reports coming back on. */
    private const val COVER_LIMIT_MS = 30_000L
    /** Longest animation, whatever the driver's own video lasts. */
    private const val PLAY_LIMIT_MS = 10_000L
    private const val PICTURE_MS = 3_500L
    private const val FADE_MS = 350L

    private var settings = LauncherSettings()
    private var receiver: BroadcastReceiver? = null
    private var root: FrameLayout? = null
    private var player: MediaPlayer? = null
    /** Lives as long as the window: time limit, reverse watch and picture loading. */
    private var scope: CoroutineScope? = null
    private var started = false

    private val _covering = MutableStateFlow(false)
    /** The animation has the whole screen: windows above it (the navigation bar) give way. */
    val covering: StateFlow<Boolean> = _covering

    /** Follows the settings: called on every change from process start. */
    fun apply(context: Context, next: LauncherSettings) {
        val app = context.applicationContext
        settings = next
        val first = !started
        started = true
        if (next.startupAnimation == StartupAnimation.OFF) {
            receiver?.let { app.unregisterReceiver(it) }
            receiver = null
            dismiss()
            return
        }
        if (receiver != null) return
        receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_SCREEN_OFF) cover(app) else play(app, settings.startupAnimation)
            }
        }.also {
            val filter = IntentFilter(Intent.ACTION_SCREEN_ON).apply { addAction(Intent.ACTION_SCREEN_OFF) }
            ContextCompat.registerReceiver(app, it, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        }
        if (first && StartupMath.isBoot(SystemClock.elapsedRealtime())) play(app, next.startupAnimation)
    }

    /** Settings "Test" button. */
    fun preview(context: Context) = play(context.applicationContext, settings.startupAnimation)

    private fun cover(app: Context) {
        dismiss()
        if (open(app)) limit(COVER_LIMIT_MS)
    }

    private fun play(app: Context, animation: StartupAnimation) {
        // A fresh window each time also ends an animation that was still running.
        if (root == null || player != null) {
            dismiss()
            if (!open(app)) return
        }
        limit(PLAY_LIMIT_MS)
        val custom = if (animation == StartupAnimation.CUSTOM) StartupMediaSource.current(app) else null
        val video = animation.video
        when {
            video != null -> playVideo(app) { setDataSource(app, "android.resource://${app.packageName}/$video".toUri()) }
            custom == null -> dismiss()
            custom.isVideo -> playVideo(app) { setDataSource(custom.file.path) }
            else -> showPicture(app, custom.file)
        }
    }

    /** Black window over everything, system bars included; false if it can't be shown. */
    @Suppress("DEPRECATION") // The insets controller needs API 30; head units run older versions.
    private fun open(app: Context): Boolean {
        if (!Settings.canDrawOverlays(app)) return false
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            // Focusable on purpose: only the focused window can hide the system bars.
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT, // Fades out over what's behind.
        ).apply {
            // From the top corner, so the extra height of coverDisplay goes down over the climate bar's strip.
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) fitInsetsTypes = 0
            coverDisplay(app)
        }
        val view = object : FrameLayout(app) {
            override fun onConfigurationChanged(newConfig: Configuration) {
                super.onConfigurationChanged(newConfig)
                params.coverDisplay(app)
                if (root === this) runCatching { windowManager(app).updateViewLayout(this, params) }
            }

            override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
                dismiss()
                return true
            }
        }.apply {
            setBackgroundColor(Color.BLACK)
            contentDescription = app.localized(settings.appLanguage).getString(R.string.startup_skip)
            setOnClickListener { dismiss() }
            systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
        if (runCatching { windowManager(app).addView(view, params) }.isFailure) return false
        root = view
        _covering.value = true
        return true
    }

    /**
     * MATCH_PARENT ends above the overscan strip that [ClimateOverlay] reserves for the docked bar, leaving
     * it uncovered. The real display size includes the strip, whatever its height or the resolution.
     * Android 11 removed overscan, so there MATCH_PARENT already covers everything.
     */
    @Suppress("DEPRECATION") // Its replacement needs API 30.
    private fun WindowManager.LayoutParams.coverDisplay(app: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) return
        val display = Point().also { windowManager(app).defaultDisplay.getRealSize(it) }
        width = display.x
        height = display.y
    }

    /** (Re)starts the window's time limit and keeps it away from the reverse camera. */
    private fun limit(ms: Long) {
        scope?.cancel()
        scope = MainScope().apply {
            launch { delay(ms); dismiss() }
            launch { VehicleSignals.observe().first { it.reverse }; dismiss() }
        }
    }

    private fun playVideo(app: Context, source: MediaPlayer.() -> Unit) {
        val window = root ?: return
        val texture = TextureView(app)
        val media = MediaPlayer().also { player = it }
        // A listener of a player already replaced must not touch the current window.
        fun current() = player === media
        media.setOnVideoSizeChangedListener { _, w, h ->
            val (fitW, fitH) = StartupMath.fitInside(w, h, window.width, window.height)
            if (current() && fitW > 0) texture.layoutParams = FrameLayout.LayoutParams(fitW, fitH, Gravity.CENTER)
        }
        media.setOnPreparedListener { if (current()) it.start() }
        media.setOnCompletionListener { if (current()) fadeOut() }
        media.setOnErrorListener { _, what, extra ->
            Log.w(TAG, "can't play the startup animation ($what, $extra)")
            if (current()) dismiss()
            true
        }
        texture.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                if (!current()) return
                runCatching {
                    media.source()
                    Surface(surface).let { media.setSurface(it); it.release() }
                    media.prepareAsync()
                }.onFailure { Log.w(TAG, "can't open the startup animation", it); dismiss() }
            }
            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) = Unit
            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture) = true
            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
        }
        window.addView(texture, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
    }

    private fun showPicture(app: Context, file: File) {
        scope?.launch {
            val picture = withContext(Dispatchers.IO) { runCatching { decode(app, file) }.getOrNull() }
            val window = root
            if (picture == null || window == null) return@launch dismiss()
            window.addView(ImageView(app).apply { setImageDrawable(picture); alpha = 0f; animate().alpha(1f).duration = FADE_MS })
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && picture is AnimatedImageDrawable) picture.start()
            delay(PICTURE_MS)
            fadeOut()
        }
    }

    /** Decodes near the screen size (camera photos are far larger); animated GIF/WebP from Android 9. */
    private fun decode(app: Context, file: File): Drawable {
        val screen = app.resources.displayMetrics.run { maxOf(widthPixels, heightPixels) }
        fun sample(w: Int, h: Int) = (maxOf(w, h) / screen).coerceAtLeast(1)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return ImageDecoder.decodeDrawable(ImageDecoder.createSource(file)) { decoder, info, _ ->
                decoder.setTargetSampleSize(sample(info.size.width, info.size.height))
            }
        }
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, options)
        options.inSampleSize = sample(options.outWidth, options.outHeight)
        options.inJustDecodeBounds = false
        return BitmapDrawable(app.resources, BitmapFactory.decodeFile(file.path, options))
    }

    private fun fadeOut() {
        val window = root ?: return
        window.animate().alpha(0f).setDuration(FADE_MS).withEndAction { if (root === window) dismiss() }
    }

    private fun dismiss() {
        scope?.cancel(); scope = null
        player?.release(); player = null
        root?.let { runCatching { windowManager(it.context).removeViewImmediate(it) } }
        root = null
        _covering.value = false
    }

    private fun windowManager(context: Context) = context.getSystemService(WindowManager::class.java)
}
