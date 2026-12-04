package com.rama.riya

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.PI

/** One selectable colour theme. All colours are plain RGB triples so the drawable can build its shaders from them. */
class AppTheme(
    val id: String, val label: String,
    val base: IntArray,            // 3 background gradient colours (top, middle, bottom) packed as Color ints
    val glow: Array<IntArray>,     // 4 drifting light colours r,g,b
    val wave: Array<IntArray>,     // 3 wave colours r,g,b
    val particle: IntArray,        // r,g,b
    val edge: IntArray,            // glass border r,g,b
    val accent: IntArray,          // 3 button gradient colours (Color ints)
    val swatch: IntArray           // 3 preview colours (Color ints)
) {
    /** Main tint for links, nav and outline buttons. */
    val tint: Int get() = when (id) {
        "galaxy" -> Color.rgb(56, 189, 248)
        "violet" -> Color.rgb(191, 110, 255)
        "sunset" -> Color.rgb(255, 140, 60)
        "forest" -> Color.rgb(50, 215, 120)
        "amoled" -> Color.rgb(205, 205, 220)
        else -> Color.rgb(10, 132, 255)
    }
    /** Second highlight colour for titles and gradients. */
    val hi: Int get() = when (id) {
        "galaxy" -> Color.rgb(244, 63, 142)
        "violet" -> Color.rgb(255, 100, 200)
        "sunset" -> Color.rgb(255, 90, 100)
        "forest" -> Color.rgb(130, 225, 70)
        "amoled" -> Color.rgb(150, 150, 172)
        else -> Color.rgb(191, 90, 242)
    }
}

/** Decides whether the live background moves: off by the switch, in Battery Saver, or when the battery is 15% or less and not charging. */
object Motion {
    fun apply(ctx: android.content.Context) {
        val p = ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE)
        val saver = try { ctx.getSystemService(android.os.PowerManager::class.java)?.isPowerSaveMode ?: false } catch (e: Exception) { false }
        var low = false
        if (p.getBoolean("low_batt_still", true)) {
            try {
                val i = ctx.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
                if (i != null) {
                    val lv = i.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
                    val sc = i.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100)
                    val st = i.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1)
                    val charging = st == android.os.BatteryManager.BATTERY_STATUS_CHARGING || st == android.os.BatteryManager.BATTERY_STATUS_FULL
                    low = lv >= 0 && sc > 0 && lv * 100 / sc <= 15 && !charging
                }
            } catch (e: Exception) { }
        }
        AuroraDrawable.animate = p.getBoolean("bg_anim", true) && !saver && !low
    }
}

/** The 6 themes (Cosmic Galaxy is now the signature default). */
object Themes {
    val all = listOf(
        AppTheme("galaxy", "Cosmic Galaxy",
            intArrayOf(Color.rgb(4, 3, 16), Color.rgb(13, 8, 41), Color.rgb(22, 10, 54)),
            arrayOf(intArrayOf(157, 78, 221), intArrayOf(56, 189, 248), intArrayOf(244, 63, 142), intArrayOf(253, 230, 138)),
            arrayOf(intArrayOf(139, 92, 246), intArrayOf(56, 189, 248), intArrayOf(244, 63, 142)),
            intArrayOf(224, 242, 254), intArrayOf(167, 139, 250),
            intArrayOf(Color.rgb(56, 189, 248), Color.rgb(139, 92, 246), Color.rgb(244, 63, 142)),
            intArrayOf(Color.rgb(56, 189, 248), Color.rgb(157, 78, 221), Color.rgb(244, 63, 142))),
        AppTheme("ocean", "Ocean Night",
            intArrayOf(Color.rgb(3, 9, 20), Color.rgb(6, 20, 40), Color.rgb(2, 8, 18)),
            arrayOf(intArrayOf(0, 190, 255), intArrayOf(20, 235, 170), intArrayOf(45, 105, 255), intArrayOf(120, 245, 255)),
            arrayOf(intArrayOf(0, 200, 255), intArrayOf(20, 230, 175), intArrayOf(50, 110, 255)),
            intArrayOf(150, 235, 255), intArrayOf(120, 220, 255),
            intArrayOf(Color.rgb(0, 205, 190), Color.rgb(20, 140, 255), Color.rgb(85, 100, 255)),
            intArrayOf(Color.rgb(0, 190, 255), Color.rgb(20, 235, 170), Color.rgb(45, 105, 255))),
        AppTheme("violet", "Violet Dream",
            intArrayOf(Color.rgb(12, 4, 24), Color.rgb(26, 10, 48), Color.rgb(10, 3, 20)),
            arrayOf(intArrayOf(170, 80, 255), intArrayOf(255, 70, 190), intArrayOf(90, 90, 255), intArrayOf(230, 170, 255)),
            arrayOf(intArrayOf(180, 90, 255), intArrayOf(255, 80, 190), intArrayOf(100, 100, 255)),
            intArrayOf(235, 190, 255), intArrayOf(200, 140, 255),
            intArrayOf(Color.rgb(160, 80, 255), Color.rgb(230, 70, 200), Color.rgb(255, 110, 150)),
            intArrayOf(Color.rgb(170, 80, 255), Color.rgb(255, 70, 190), Color.rgb(90, 90, 255))),
        AppTheme("sunset", "Sunset Ember",
            intArrayOf(Color.rgb(22, 6, 6), Color.rgb(42, 14, 10), Color.rgb(16, 4, 4)),
            arrayOf(intArrayOf(255, 110, 40), intArrayOf(255, 60, 100), intArrayOf(255, 190, 60), intArrayOf(255, 170, 130)),
            arrayOf(intArrayOf(255, 120, 40), intArrayOf(255, 70, 100), intArrayOf(255, 190, 60)),
            intArrayOf(255, 210, 160), intArrayOf(255, 160, 100),
            intArrayOf(Color.rgb(255, 150, 30), Color.rgb(255, 80, 70), Color.rgb(230, 40, 120)),
            intArrayOf(Color.rgb(255, 110, 40), Color.rgb(255, 60, 100), Color.rgb(255, 190, 60))),
        AppTheme("forest", "Emerald Forest",
            intArrayOf(Color.rgb(2, 14, 8), Color.rgb(5, 30, 18), Color.rgb(2, 10, 6)),
            arrayOf(intArrayOf(30, 220, 120), intArrayOf(150, 235, 60), intArrayOf(0, 170, 140), intArrayOf(170, 255, 200)),
            arrayOf(intArrayOf(30, 220, 120), intArrayOf(0, 180, 150), intArrayOf(150, 230, 60)),
            intArrayOf(190, 255, 200), intArrayOf(110, 230, 160),
            intArrayOf(Color.rgb(30, 200, 110), Color.rgb(0, 170, 150), Color.rgb(110, 200, 60)),
            intArrayOf(Color.rgb(30, 220, 120), Color.rgb(150, 235, 60), Color.rgb(0, 170, 140))),
        AppTheme("amoled", "Pure Black",
            intArrayOf(Color.rgb(0, 0, 0), Color.rgb(6, 6, 8), Color.rgb(0, 0, 0)),
            arrayOf(intArrayOf(120, 120, 140), intArrayOf(80, 80, 100), intArrayOf(150, 150, 170), intArrayOf(200, 200, 215)),
            arrayOf(intArrayOf(110, 110, 130), intArrayOf(80, 80, 100), intArrayOf(140, 140, 160)),
            intArrayOf(210, 210, 225), intArrayOf(150, 150, 170),
            intArrayOf(Color.rgb(90, 90, 105), Color.rgb(120, 120, 140), Color.rgb(150, 150, 170)),
            intArrayOf(Color.rgb(0, 0, 0), Color.rgb(90, 90, 105), Color.rgb(200, 200, 215)))
    )

    @Volatile var index = 0
    /** Soft glow colour of the current theme with the given alpha (for shadows and thin borders). */
    fun glow(alpha: Int): Int = Color.argb(alpha, current.edge[0], current.edge[1], current.edge[2])
    val current: AppTheme get() = all[index.coerceIn(0, all.size - 1)]

    /** Reads the saved choice. Call at the start of every screen. */
    fun load(ctx: android.content.Context) {
        val sp = ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE)
        if (!sp.contains("galaxy_theme_v1")) {
            sp.edit().putString("theme", "galaxy").putBoolean("galaxy_theme_v1", true).apply()
        }
        val id = sp.getString("theme", "galaxy")
        index = all.indexOfFirst { it.id == id }.let { if (it < 0) 0 else it }
    }

    fun save(ctx: android.content.Context, i: Int) {
        index = i
        ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE).edit().putString("theme", all[i].id).apply()
    }
}

/**
 * Live Cosmic Galaxy background: deep space gradient, drifting multi-color nebula clouds,
 * 95 twinkling stars (with 4-point cross flares on bright stars), periodic shooting stars,
 * flowing cosmic ribbons along the bottom, and floating stardust particles.
 * Zero per-frame allocations, smooth ~30 fps animation that pauses cleanly when hidden.
 */
class AuroraDrawable(private val density: Float) : Drawable() {
    private val th = Themes.current
    companion object { @Volatile var animate = true }

    private class Glow(val shader: RadialGradient, val fx: Float, val fy: Float, val r: Float,
                       val ax: Float, val ay: Float, val sp: Float, val ph: Float, val alpha: Int)

    private var w = 0f
    private var h = 0f
    private var t = 5f
    private var t0 = 0L
    private var lastInv = 0L
    private var anim: android.animation.ValueAnimator? = null
    private var baseShader: LinearGradient? = null
    private var vignette: RadialGradient? = null
    private val waveShader = arrayOfNulls<LinearGradient>(3)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val screen = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
    private val path = Path()

    private fun unit(r: Int, g: Int, b: Int) = RadialGradient(0f, 0f, 1f,
        intArrayOf(Color.argb(255, r, g, b), Color.argb(115, r, g, b), Color.argb(0, r, g, b)), floatArrayOf(0f, 0.42f, 1f), Shader.TileMode.CLAMP)

    private val glows = listOf(
        Glow(unit(th.glow[0][0], th.glow[0][1], th.glow[0][2]), 0.18f, 0.14f, 0.95f, 0.11f, 0.06f, 0.18f, 0.0f, 135),
        Glow(unit(th.glow[1][0], th.glow[1][1], th.glow[1][2]), 0.88f, 0.42f, 0.85f, 0.09f, 0.07f, 0.15f, 2.1f, 115),
        Glow(unit(th.glow[2][0], th.glow[2][1], th.glow[2][2]), 0.28f, 0.82f, 0.95f, 0.10f, 0.06f, 0.20f, 4.0f, 125),
        Glow(unit(th.glow[3][0], th.glow[3][1], th.glow[3][2]), 0.68f, 0.22f, 0.42f, 0.14f, 0.07f, 0.26f, 1.2f, 75)
    )

    // 95 twinkling stars across the cosmos
    private val starRnd = java.util.Random(42L)
    private val starN = 95
    private val sx = FloatArray(starN) { starRnd.nextFloat() }
    private val sy = FloatArray(starN) { starRnd.nextFloat() * 0.92f }
    private val sr = FloatArray(starN) { (0.65f + starRnd.nextFloat() * 1.65f) * density }
    private val sph = FloatArray(starN) { starRnd.nextFloat() * 6.28f }
    private val ssp = FloatArray(starN) { 1.4f + starRnd.nextFloat() * 2.8f }
    private val scol = IntArray(starN) { i ->
        when (i % 5) {
            0 -> Color.rgb(125, 211, 252) // starlight cyan
            1 -> Color.rgb(216, 180, 254) // nebula violet
            2 -> Color.rgb(253, 230, 138) // warm gold
            3 -> Color.rgb(249, 168, 212) // pink star
            else -> Color.WHITE
        }
    }

    // floating stardust particles (fixed random layout, motion computed from time)
    private val rnd = java.util.Random(5L)
    private val partN = 44
    private val px = FloatArray(partN) { rnd.nextFloat() }
    private val pph = FloatArray(partN) { rnd.nextFloat() }
    private val psp = FloatArray(partN) { 0.014f + rnd.nextFloat() * 0.032f }
    private val pr = FloatArray(partN) { 0.9f + rnd.nextFloat() * 2.2f }
    private val psw = FloatArray(partN) { 7f + rnd.nextFloat() * 15f }

    override fun onBoundsChange(b: Rect) {
        w = b.width().toFloat()
        h = b.height().toFloat()
        if (w <= 0f || h <= 0f) { baseShader = null; vignette = null; return }
        baseShader = LinearGradient(0f, 0f, w * 0.35f, h,
            th.base, floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        vignette = RadialGradient(w * 0.5f, h * 0.5f, hypot(w.toDouble(), h.toDouble()).toFloat() * 0.65f,
            intArrayOf(Color.argb(0, 0, 0, 0), Color.argb(0, 0, 0, 0), Color.argb(135, 2, 1, 10)), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        val top = h * 0.58f
        val cols = th.wave
        for (i in 0..2) {
            val c = cols[i]
            waveShader[i] = LinearGradient(0f, top, 0f, h,
                intArrayOf(Color.argb(105 - i * 16, c[0], c[1], c[2]), Color.argb(10, c[0], c[1], c[2])), null, Shader.TileMode.CLAMP)
        }
    }

    // ---------------------------------------------------------------- animation clock
    override fun setVisible(visible: Boolean, restart: Boolean): Boolean {
        val changed = super.setVisible(visible, restart)
        if (visible) startAnim() else stopAnim()
        return changed
    }

    private fun startAnim() {
        if (!animate || anim != null) return
        val a = android.animation.ValueAnimator.ofFloat(0f, 1f)
        a.duration = 1000L
        a.repeatCount = android.animation.ValueAnimator.INFINITE
        a.interpolator = android.view.animation.LinearInterpolator()
        t0 = android.os.SystemClock.uptimeMillis() - (t * 1000f).toLong()
        a.addUpdateListener {
            if (!animate) { stopAnim(); invalidateSelf() }
            else {
                val now = android.os.SystemClock.uptimeMillis()
                if (now - lastInv >= 33L) { lastInv = now; t = (now - t0) / 1000f; invalidateSelf() }
            }
        }
        anim = a
        a.start()
    }

    private fun stopAnim() { anim?.cancel(); anim = null }

    // ---------------------------------------------------------------- frame
    override fun draw(canvas: Canvas) {
        if (w <= 0f || h <= 0f) return
        val tt = t
        // 1) deep space cosmic base
        paint.xfermode = null
        paint.shader = baseShader
        paint.alpha = 255
        canvas.drawRect(0f, 0f, w, h, paint)

        // 2) twinkling starfield + 4-point cross flares on bright stars
        starPaint.shader = null
        for (i in 0 until starN) {
            val tw = 0.5f + 0.5f * sin((tt * ssp[i] + sph[i]).toDouble()).toFloat()
            val alpha = (75 + 180 * tw).toInt().coerceIn(0, 255)
            val x = sx[i] * w
            val y = sy[i] * h
            val rad = sr[i] * (0.85f + 0.3f * tw)
            starPaint.color = scol[i]
            starPaint.alpha = alpha
            canvas.drawCircle(x, y, rad, starPaint)
            if (i < 14 && tw > 0.55f) {
                val flare = rad * 3.4f * tw
                starPaint.alpha = (alpha * 0.65f).toInt()
                starPaint.strokeWidth = 1.1f * density
                canvas.drawLine(x - flare, y, x + flare, y, starPaint)
                canvas.drawLine(x, y - flare, x, y + flare, starPaint)
            }
        }

        // 3) drifting multi-color nebula clouds
        paint.xfermode = screen
        val big = max(w, h)
        for (g in glows) {
            val cx = w * (g.fx + g.ax * sin((tt * g.sp + g.ph).toDouble()).toFloat())
            val cy = h * (g.fy + g.ay * cos((tt * g.sp * 0.9f + g.ph).toDouble()).toFloat())
            val r = g.r * big
            canvas.save()
            canvas.translate(cx, cy)
            canvas.scale(r, r)
            paint.shader = g.shader
            paint.alpha = g.alpha
            canvas.drawCircle(0f, 0f, 1f, paint)
            canvas.restore()
        }

        // 4) periodic shooting star streak across upper sky
        val cycle = tt % 5.2f
        if (cycle < 0.75f) {
            val prog = cycle / 0.75f
            val ease = 1f - (1f - prog) * (1f - prog)
            val startX = w * (0.88f - 0.68f * ease)
            val startY = h * (0.07f + 0.24f * ease)
            val tailLen = w * 0.16f * sin((prog * PI).toDouble()).toFloat()
            val fade = (230 * sin((prog * PI).toDouble())).toInt().coerceIn(0, 255)
            streakPaint.color = Color.argb(fade, 186, 230, 253)
            streakPaint.strokeWidth = 2.0f * density
            canvas.drawLine(startX, startY, startX + tailLen, startY - tailLen * 0.42f, streakPaint)
            starPaint.color = Color.argb(fade, 255, 255, 255)
            canvas.drawCircle(startX, startY, 2.3f * density, starPaint)
        }

        // 5) three layers of flowing cosmic plasma waves
        for (i in 0..2) {
            val baseY = h * (0.72f + 0.065f * i)
            val amp = h * (0.024f + 0.008f * i)
            val k = (2.0 * PI / (w * (1.00f - 0.18f * i))).toFloat()
            val sp = 0.52f + 0.24f * i
            val ph = i * 1.7f
            path.reset()
            path.moveTo(0f, h)
            var x = 0f
            val step = max(8f, w / 36f)
            while (x <= w + step) {
                val y = baseY + amp * sin((k * x + tt * sp + ph).toDouble()).toFloat() +
                    amp * 0.5f * sin((k * 1.9f * x - tt * sp * 0.7f).toDouble()).toFloat()
                path.lineTo(x, y)
                x += step
            }
            path.lineTo(w + step, h)
            path.close()
            paint.shader = waveShader[i]
            paint.alpha = 255
            canvas.drawPath(path, paint)
        }

        // 6) glowing stardust rising upward
        paint.shader = null
        for (i in 0 until partN) {
            val f = (tt * psp[i] + pph[i]) % 1f
            val y = h * (1.05f - 1.1f * f)
            val x = px[i] * w + sin((tt * 0.6f + pph[i] * 6.28f).toDouble()).toFloat() * psw[i] * density
            val fade = sin((f * PI)).toFloat()
            paint.color = Color.argb((170 * fade).toInt().coerceIn(0, 255), th.particle[0], th.particle[1], th.particle[2])
            canvas.drawCircle(x, y, pr[i] * density, paint)
        }

        // 7) soft cosmic edge vignette
        paint.xfermode = null
        paint.shader = vignette
        paint.alpha = 255
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}

/** Glass, inset and neon-accent surfaces used by every screen. */
object Fx {
    val cyan: Int get() = Color.rgb(
        (Themes.current.edge[0] - 15).coerceIn(0, 255),
        (Themes.current.edge[1] - 5).coerceIn(0, 255),
        Themes.current.edge[2].coerceIn(0, 255)
    )

    /** Frosted cosmic glass card: deep translucent indigo gradient with a glowing starlight border. */
    fun glass(radius: Float, density: Float): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.argb(74, 34, 22, 76), Color.argb(38, 14, 11, 38))
        ).apply {
            cornerRadius = radius
            setStroke(maxOf(1, (density * 1.4f).toInt()), Color.argb(145, Themes.current.edge[0], Themes.current.edge[1], Themes.current.edge[2]))
        }

    /** Recessed cosmic field / unselected control. */
    fun inset(radius: Float): GradientDrawable = GradientDrawable().apply {
        setColor(Color.argb(56, 26, 18, 60))
        cornerRadius = radius
        setStroke(1, Color.argb(55, 167, 139, 250))
    }

    /** Primary button: Starlight Cyan -> Cosmic Violet -> Nova Magenta gradient. */
    fun accent(radius: Float): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            Themes.current.accent).apply {
            cornerRadius = radius
            setStroke(1, Color.argb(130, 255, 255, 255))
        }
}

/** Shown once per app launch. */
object Boot { @Volatile var shown = false }

/**
 * Galaxy Orbital Microphone Button.
 * Counter-rotating cosmic plasma rings, pulsing nebula halo, and crisp mic icon.
 */
class NeonMicView(ctx: android.content.Context) : android.view.View(ctx) {
    @Volatile var mode = "stopped"       // stopped | idle | listening | thinking | speaking
        set(v) { if (field != v) { field = v; if (v == "stopped") stopLoop() else startLoop(); invalidate() } }

    private val d = resources.displayMetrics.density
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3.4f * d; strokeCap = Paint.Cap.ROUND }
    private val innerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f * d; strokeCap = Paint.Cap.ROUND }
    private val disk = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.argb(185, 11, 7, 34) }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val icon = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.6f * d; strokeCap = Paint.Cap.ROUND }
    private val star = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val body = RectF()
    private val cup = RectF()
    private var sweep: SweepGradient? = null
    private var innerSweep: SweepGradient? = null
    private var haze: RadialGradient? = null
    private var angle = 0f
    private var pulseT = 0f
    private var last = 0L
    private var looping = false
    private val frame = object : Runnable {
        override fun run() {
            if (!looping) return
            val now = System.nanoTime()
            if (last != 0L) {
                val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
                val spd = when (mode) { "listening" -> 140f; "thinking" -> 95f; "speaking" -> 75f; else -> 28f }
                angle = (angle + dt * spd) % 360f
                pulseT += dt * (if (mode == "listening") 4.2f else 2.0f)
            }
            last = now
            invalidate()
            postOnAnimation(this)
        }
    }

    private fun startLoop() { if (looping || windowVisibility != VISIBLE || !isAttachedToWindow) return; looping = true; last = 0L; postOnAnimation(frame) }
    private fun stopLoop() { looping = false; removeCallbacks(frame) }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); if (mode != "stopped") startLoop() }
    override fun onDetachedFromWindow() { stopLoop(); super.onDetachedFromWindow() }
    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) { if (mode != "stopped") startLoop() } else stopLoop()
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val cx = w / 2f; val cy = h / 2f
        val acc = Themes.current.accent
        sweep = SweepGradient(cx, cy, intArrayOf(acc[0], acc[1], acc[2], Color.rgb(253, 230, 138), acc[0]), null)
        innerSweep = SweepGradient(cx, cy, intArrayOf(Color.argb(180, 56, 189, 248), Color.argb(40, 139, 92, 246), Color.argb(180, 244, 63, 142), Color.argb(180, 56, 189, 248)), null)
        haze = RadialGradient(cx, cy, minOf(w, h) / 2f,
            intArrayOf(Color.argb(165, 139, 92, 246), Color.argb(95, 56, 189, 248), Color.argb(0, 139, 92, 246)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        val pulse = if (mode == "stopped") 0f else (sin(pulseT.toDouble()).toFloat() * 2.5f * d)
        val r = minOf(w, h) / 2f - 9f * d + pulse * 0.45f
        val on = mode != "stopped"
        if (on) {
            glow.shader = haze
            canvas.drawCircle(cx, cy, minOf(w, h) / 2f, glow)
        }
        canvas.drawCircle(cx, cy, r, disk)
        if (on) {
            ring.shader = sweep
            canvas.save(); canvas.rotate(angle, cx, cy); canvas.drawCircle(cx, cy, r, ring); canvas.restore()

            innerRing.shader = innerSweep
            canvas.save(); canvas.rotate(-angle * 0.7f, cx, cy); canvas.drawCircle(cx, cy, r - 5.5f * d, innerRing); canvas.restore()

            // Orbiting starlight dot on the outer ring
            val rad = Math.toRadians(angle.toDouble())
            val ox = cx + r * cos(rad).toFloat()
            val oy = cy + r * sin(rad).toFloat()
            star.color = Color.rgb(253, 230, 138)
            canvas.drawCircle(ox, oy, 2.8f * d, star)
        } else {
            ring.shader = null; ring.color = Color.argb(120, 142, 142, 165)
            canvas.drawCircle(cx, cy, r, ring)
        }
        icon.color = if (on) Color.WHITE else Color.rgb(152, 152, 175)
        val u = r / 10f
        body.set(cx - 2.4f * u, cy - 5.6f * u, cx + 2.4f * u, cy + 1.6f * u)
        canvas.drawRoundRect(body, 2.4f * u, 2.4f * u, icon)
        cup.set(cx - 4.4f * u, cy - 3.2f * u, cx + 4.4f * u, cy + 3.8f * u)
        canvas.drawArc(cup, 0f, 180f, false, icon)
        canvas.drawLine(cx, cy + 3.8f * u, cx, cy + 6.2f * u, icon)
        canvas.drawLine(cx - 2.2f * u, cy + 6.2f * u, cx + 2.2f * u, cy + 6.2f * u, icon)
    }
}
