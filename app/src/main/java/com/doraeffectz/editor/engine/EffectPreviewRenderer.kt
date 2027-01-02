package com.doraeffectz.editor.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.doraeffectz.editor.model.EffectType
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * CPU approximations of the GPU effects for small 80x45 library thumbnails.
 * The real render paths live in [ShaderEffect] / [EffectBuilder]; this renderer
 * only needs to convey the look quickly and never runs on exported frames.
 */
object EffectPreviewRenderer {

    fun renderPreview(source: Bitmap, effectType: EffectType): Bitmap? {
        if (effectType !in PREVIEWABLE_EFFECTS) return null
        colorMatrixForEffect(effectType)?.let { matrix ->
            val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(output)
            val paint = Paint().apply {
                colorFilter = ColorMatrixColorFilter(matrix)
            }
            canvas.drawBitmap(source, 0f, 0f, paint)
            return output
        }
        return renderPixelPreview(source, effectType)
    }

    fun colorMatrixForEffect(effectType: EffectType): ColorMatrix? = when (effectType) {
        EffectType.BRIGHTNESS -> ColorMatrix(floatArrayOf(
            1.2f, 0f, 0f, 0f, 20f,
            0f, 1.2f, 0f, 0f, 20f,
            0f, 0f, 1.2f, 0f, 20f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.CONTRAST -> ColorMatrix(floatArrayOf(
            1.5f, 0f, 0f, 0f, -64f,
            0f, 1.5f, 0f, 0f, -64f,
            0f, 0f, 1.5f, 0f, -64f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.SATURATION -> ColorMatrix().apply { setSaturation(1.5f) }
        EffectType.TEMPERATURE -> ColorMatrix(floatArrayOf(
            1.1f, 0f, 0f, 0f, 12f,
            0f, 1f, 0f, 0f, 2f,
            0f, 0f, 0.9f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.EXPOSURE -> ColorMatrix(floatArrayOf(
            1.3f, 0f, 0f, 0f, 10f,
            0f, 1.3f, 0f, 0f, 10f,
            0f, 0f, 1.3f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.TINT -> ColorMatrix(floatArrayOf(
            1f, 0f, 0f, 0f, 20f,
            0f, 1f, 0f, 0f, -10f,
            0f, 0f, 1f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.GAMMA -> ColorMatrix(floatArrayOf(
            0.8f, 0f, 0f, 0f, 30f,
            0f, 0.8f, 0f, 0f, 30f,
            0f, 0f, 0.8f, 0f, 30f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.VIBRANCE -> ColorMatrix().apply { setSaturation(1.8f) }
        EffectType.COOL_TONE -> ColorMatrix(floatArrayOf(
            0.9f, 0f, 0f, 0f, 0f,
            0f, 0.95f, 0f, 0f, 0f,
            0f, 0f, 1.1f, 0f, 15f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.WARM_TONE -> ColorMatrix(floatArrayOf(
            1.1f, 0f, 0f, 0f, 15f,
            0f, 1f, 0f, 0f, 5f,
            0f, 0f, 0.9f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.NOIR -> ColorMatrix().apply { setSaturation(0f) }
        EffectType.GRAYSCALE -> ColorMatrix().apply { setSaturation(0f) }
        EffectType.SEPIA -> ColorMatrix(floatArrayOf(
            0.393f, 0.769f, 0.189f, 0f, 0f,
            0.349f, 0.686f, 0.168f, 0f, 0f,
            0.272f, 0.534f, 0.131f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.INVERT -> ColorMatrix(floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.VINTAGE -> ColorMatrix(floatArrayOf(
            0.9f, 0.1f, 0.05f, 0f, 10f,
            0.05f, 0.85f, 0.1f, 0f, 5f,
            0.05f, 0.1f, 0.7f, 0f, 15f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.CYBERPUNK -> ColorMatrix(floatArrayOf(
            0.8f, 0.2f, 0f, 0f, 20f,
            0f, 0.7f, 0.3f, 0f, -10f,
            0.1f, 0f, 1.2f, 0f, 30f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.POSTERIZE -> ColorMatrix(floatArrayOf(
            2f, 0f, 0f, 0f, -128f,
            0f, 2f, 0f, 0f, -128f,
            0f, 0f, 2f, 0f, -128f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.HIGHLIGHTS -> ColorMatrix(floatArrayOf(
            1.1f, 0f, 0f, 0f, 15f,
            0f, 1.1f, 0f, 0f, 15f,
            0f, 0f, 1.1f, 0f, 15f,
            0f, 0f, 0f, 1f, 0f
        ))
        EffectType.SHADOWS -> ColorMatrix(floatArrayOf(
            0.9f, 0f, 0f, 0f, -15f,
            0f, 0.9f, 0f, 0f, -15f,
            0f, 0f, 0.9f, 0f, -15f,
            0f, 0f, 0f, 1f, 0f
        ))
        else -> null
    }

    private fun renderPixelPreview(source: Bitmap, effectType: EffectType): Bitmap? {
        val w = source.width
        val h = source.height
        if (w <= 0 || h <= 0) return null
        val src = IntArray(w * h)
        source.getPixels(src, 0, w, 0, 0, w, h)
        val out = IntArray(w * h)
        val cx = (w - 1) / 2f
        val cy = (h - 1) / 2f

        fun sample(x: Int, y: Int): Int =
            src[y.coerceIn(0, h - 1) * w + x.coerceIn(0, w - 1)]

        fun blurBox(radius: Int): IntArray {
            val result = IntArray(w * h)
            for (y in 0 until h) {
                for (x in 0 until w) {
                    var sr = 0
                    var sg = 0
                    var sb = 0
                    var sa = 0
                    var n = 0
                    for (dy in -radius..radius) {
                        for (dx in -radius..radius) {
                            val p = sample(x + dx, y + dy)
                            sr += red(p)
                            sg += green(p)
                            sb += blue(p)
                            sa += alpha(p)
                            n++
                        }
                    }
                    result[y * w + x] = argb(sr / n, sg / n, sb / n, sa / n)
                }
            }
            return result
        }

        when (effectType) {
            EffectType.VIGNETTE -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val dx = (x - cx) / maxOf(w / 2f, 1f)
                    val dy = (y - cy) / maxOf(h / 2f, 1f)
                    val d = sqrt(dx * dx + dy * dy).coerceAtMost(1f)
                    val f = 1f - 0.75f * smooth(0.35f, 1f, d)
                    out[y * w + x] = argb(
                        (red(p) * f).roundToInt(),
                        (green(p) * f).roundToInt(),
                        (blue(p) * f).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.SHARPEN -> {
                val s = 0.6f
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val n = sample(x - 1, y)
                    val ne = sample(x + 1, y)
                    val nw = sample(x, y - 1)
                    val ns = sample(x, y + 1)
                    out[y * w + x] = argb(
                        (red(p) * (1f + 4f * s) - (red(n) + red(ne) + red(nw) + red(ns)) * s).roundToInt(),
                        (green(p) * (1f + 4f * s) - (green(n) + green(ne) + green(nw) + green(ns)) * s).roundToInt(),
                        (blue(p) * (1f + 4f * s) - (blue(n) + blue(ne) + blue(nw) + blue(ns)) * s).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.FILM_GRAIN -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val noise = ((((x * 73856093) xor (y * 19349663)) and 0xFF) / 255f - 0.5f) * 38f
                    out[y * w + x] = argb(
                        (red(p) + noise).roundToInt(),
                        (green(p) + noise).roundToInt(),
                        (blue(p) + noise).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.GAUSSIAN_BLUR -> System.arraycopy(blurBox(2), 0, out, 0, out.size)
            EffectType.RADIAL_BLUR -> {
                for (y in 0 until h) for (x in 0 until w) {
                    var sr = 0f; var sg = 0f; var sb = 0f; var sa = 0f
                    for (k in 0..5) {
                        val t = k / 5f * 0.12f
                        val p = sample(
                            (x + (cx - x) * t).roundToInt(),
                            (y + (cy - y) * t).roundToInt()
                        )
                        sr += red(p); sg += green(p); sb += blue(p); sa += alpha(p)
                    }
                    out[y * w + x] = argb(
                        (sr / 6f).roundToInt(),
                        (sg / 6f).roundToInt(),
                        (sb / 6f).roundToInt(),
                        (sa / 6f).roundToInt()
                    )
                }
            }
            EffectType.MOTION_BLUR -> {
                for (y in 0 until h) for (x in 0 until w) {
                    var sr = 0; var sg = 0; var sb = 0; var sa = 0
                    for (k in -3..3) {
                        val p = sample(x + k, y)
                        sr += red(p); sg += green(p); sb += blue(p); sa += alpha(p)
                    }
                    out[y * w + x] = argb(sr / 7, sg / 7, sb / 7, sa / 7)
                }
            }
            EffectType.TILT_SHIFT -> {
                val blur = blurBox(2)
                for (y in 0 until h) for (x in 0 until w) {
                    val i = y * w + x
                    val p = src[i]
                    val b = blur[i]
                    val d = abs(y.toFloat() / h - 0.5f)
                    val m = smooth(0.12f, 0.42f, d)
                    out[i] = argb(
                        (red(p) + (red(b) - red(p)) * m).roundToInt(),
                        (green(p) + (green(b) - green(p)) * m).roundToInt(),
                        (blue(p) + (blue(b) - blue(p)) * m).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.MOSAIC, EffectType.PIXELATE -> {
                val block = if (effectType == EffectType.MOSAIC) 6 else 8
                for (y in 0 until h) for (x in 0 until w) {
                    val bx = (x / block) * block + block / 2
                    val by = (y / block) * block + block / 2
                    val p = sample(bx, by)
                    out[y * w + x] = argb(red(p), green(p), blue(p), alpha(sample(x, y)))
                }
            }
            EffectType.FISHEYE -> {
                val halfW = maxOf(w / 2f, 1f)
                val halfH = maxOf(h / 2f, 1f)
                for (y in 0 until h) for (x in 0 until w) {
                    val nx = (x - cx) / halfW
                    val ny = (y - cy) / halfH
                    val r = sqrt(nx * nx + ny * ny)
                    val nr = if (r > 0.0001f) r * (1f + 0.45f * r * r) else 0f
                    val scale = if (r > 0.0001f) nr / r else 1f
                    val p = sample((cx + nx * scale * halfW).roundToInt(), (cy + ny * scale * halfH).roundToInt())
                    out[y * w + x] = argb(red(p), green(p), blue(p), alpha(sample(x, y)))
                }
            }
            EffectType.MIRROR -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(w - 1 - x, y)
                    out[y * w + x] = p
                }
            }
            EffectType.GLITCH -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val rowNoise = (((y / 3) * 1103515245 + 12345) ushr 16 and 0xFF) / 255f
                    val shift = if (rowNoise > 0.68f) ((rowNoise - 0.68f) * 50f).roundToInt() - 2 else 0
                    val center = sample(x + shift, y)
                    val r = red(sample(x + shift + 2, y))
                    val g = green(center)
                    val b = blue(sample(x + shift - 2, y))
                    out[y * w + x] = argb(r, g, b, alpha(center))
                }
            }
            EffectType.WAVE -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val sx = x + sin(y * 0.45f) * 3f
                    val sy = y + cos(x * 0.35f) * 2f
                    val p = sample(sx.roundToInt(), sy.roundToInt())
                    out[y * w + x] = argb(red(p), green(p), blue(p), alpha(sample(x, y)))
                }
            }
            EffectType.CHROMATIC_ABERRATION -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val center = sample(x, y)
                    out[y * w + x] = argb(
                        red(sample(x + 2, y)),
                        green(center),
                        blue(sample(x - 2, y)),
                        alpha(center)
                    )
                }
            }
            EffectType.CHROMA_KEY -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val r = red(p); val g = green(p); val b = blue(p)
                    out[y * w + x] = if (g > 110 && g > r * 1.35f && g > b * 1.35f) {
                        argb(0, 0, 0, 0)
                    } else p
                }
            }
            EffectType.VHS_RETRO -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val rr = red(sample(x + 2, y))
                    val gg = green(p)
                    val bb = blue(sample(x - 2, y))
                    val luma = (rr * 0.2126f + gg * 0.7152f + bb * 0.0722f)
                    val scan = if (y % 3 == 0) 0.72f else 1f
                    out[y * w + x] = argb(
                        ((rr * 0.8f + luma * 0.2f) * 1.05f * scan).roundToInt(),
                        ((gg * 0.8f + luma * 0.2f) * scan).roundToInt(),
                        ((bb * 0.8f + luma * 0.2f) * 1.08f * scan).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.LIGHT_LEAK -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val dx = (x - w * 0.32f) / w
                    val dy = (y - h * 0.28f) / h
                    val glow = (1f - sqrt(dx * dx + dy * dy) * 1.8f).coerceIn(0f, 1f).let { it * it * 0.8f }
                    val lr = 255f * glow
                    val lg = 153f * glow
                    val lb = 51f * glow
                    out[y * w + x] = argb(
                        (255f - (255f - red(p)) * (255f - lr) / 255f).roundToInt(),
                        (255f - (255f - green(p)) * (255f - lg) / 255f).roundToInt(),
                        (255f - (255f - blue(p)) * (255f - lb) / 255f).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.GLOW -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    var sr = 0; var sg = 0; var sb = 0; var n = 0
                    for (dy in -1..1) for (dx in -1..1) {
                        val q = sample(x + dx * 2, y + dy * 2)
                        sr += (red(q) - 128).coerceAtLeast(0)
                        sg += (green(q) - 128).coerceAtLeast(0)
                        sb += (blue(q) - 128).coerceAtLeast(0)
                        n++
                    }
                    out[y * w + x] = argb(
                        red(p) + sr / n * 2,
                        green(p) + sg / n * 2,
                        blue(p) + sb / n * 2,
                        alpha(p)
                    )
                }
            }
            EffectType.BOKEH -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    var sr = 0; var sg = 0; var sb = 0
                    for (k in 0 until 8) {
                        val a = k * Math.PI.toFloat() / 4f
                        val radius = if (k % 2 == 0) 2f else 4f
                        val q = sample((x + cos(a) * radius).roundToInt(), (y + sin(a) * radius).roundToInt())
                        sr += red(q); sg += green(q); sb += blue(q)
                    }
                    val br = maxOf(red(p) * 0.92f, sr / 8f * 1.1f)
                    val bg = maxOf(green(p) * 0.92f, sg / 8f * 1.1f)
                    val bb = maxOf(blue(p) * 0.92f, sb / 8f * 1.1f)
                    out[y * w + x] = argb(
                        (red(p) + (br - red(p)) * 0.75f).roundToInt(),
                        (green(p) + (bg - green(p)) * 0.75f).roundToInt(),
                        (blue(p) + (bb - blue(p)) * 0.75f).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.KALEIDOSCOPE -> {
                val sector = (Math.PI * 2.0 / 6.0).toFloat()
                for (y in 0 until h) for (x in 0 until w) {
                    val ux = (x - cx) / h
                    val uy = (y - cy) / h
                    val r = sqrt(ux * ux + uy * uy)
                    var ang = atan2(uy, ux)
                    ang = abs(((ang % sector) + sector) % sector - sector * 0.5f)
                    val qx = cos(ang) * r
                    val qy = sin(ang) * r
                    val p = sample((cx + qx * h).roundToInt(), (cy + qy * h).roundToInt())
                    out[y * w + x] = argb(red(p), green(p), blue(p), alpha(sample(x, y)))
                }
            }
            EffectType.HALFTONE -> {
                val cell = 4
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val gx = (x % cell) - cell / 2f + 0.5f
                    val gy = (y % cell) - cell / 2f + 0.5f
                    val dist = sqrt(gx * gx + gy * gy) / (cell * 0.5f)
                    val l = luma(p) / 255f
                    val radius = ((1f - l) * 0.92f).coerceIn(0.05f, 0.98f)
                    val dot = 1f - smooth(radius - 0.12f, radius + 0.12f, dist)
                    val pr = 245f - (245f - red(p) * 0.45f) * dot
                    val pg = 245f - (245f - green(p) * 0.45f) * dot
                    val pb = 245f - (245f - blue(p) * 0.45f) * dot
                    out[y * w + x] = argb(
                        (red(p) + (pr - red(p)) * 0.7f).roundToInt(),
                        (green(p) + (pg - green(p)) * 0.7f).roundToInt(),
                        (blue(p) + (pb - blue(p)) * 0.7f).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.NEON -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val l = luma(p) / 255f
                    val lx = luma(sample(x + 1, y)) / 255f - luma(sample(x - 1, y)) / 255f
                    val ly = luma(sample(x, y + 1)) / 255f - luma(sample(x, y - 1)) / 255f
                    val edge = smooth(0.08f, 0.55f, (sqrt(lx * lx + ly * ly) * 2f).coerceIn(0f, 1f))
                    val t = (x.toFloat() / w * 0.7f + l * 0.3f).coerceIn(0f, 1f)
                    val nr = lerp(0f, 255f, t)
                    val ng = lerp(230f, 38f, t)
                    val nb = lerp(255f, 217f, t)
                    out[y * w + x] = argb(
                        (red(p) * 0.3f + nr * edge * 1.6f).roundToInt(),
                        (green(p) * 0.3f + ng * edge * 1.6f).roundToInt(),
                        (blue(p) * 0.3f + nb * edge * 1.6f).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.SKETCH -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val l = luma(p) / 255f
                    val lx = luma(sample(x + 1, y)) / 255f - luma(sample(x - 1, y)) / 255f
                    val ly = luma(sample(x, y + 1)) / 255f - luma(sample(x, y - 1)) / 255f
                    val edge = (sqrt(lx * lx + ly * ly) * 6f).coerceIn(0f, 1f)
                    val line = 1f - smooth(0.15f, 0.7f, edge)
                    val shade = 0.35f + 0.65f * line
                    val sr = 245f * shade
                    val sg = 242f * shade
                    val sb = 235f * shade
                    out[y * w + x] = argb(
                        (red(p) + (sr - red(p)) * 0.8f).roundToInt(),
                        (green(p) + (sg - green(p)) * 0.8f).roundToInt(),
                        (blue(p) + (sb - blue(p)) * 0.8f).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.DUOTONE -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val t = smooth(0f, 1f, luma(p) / 255f)
                    val dr = lerp(15f, 255f, t)
                    val dg = lerp(20f, 219f, t)
                    val db = lerp(61f, 158f, t)
                    out[y * w + x] = argb(
                        (red(p) + (dr - red(p)) * 0.7f).roundToInt(),
                        (green(p) + (dg - green(p)) * 0.7f).roundToInt(),
                        (blue(p) + (db - blue(p)) * 0.7f).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.OLD_FILM -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val yl = luma(p) / 255f
                    val dx = (x - cx) / maxOf(w / 2f, 1f)
                    val dy = (y - cy) / maxOf(h / 2f, 1f)
                    val vig = 1f - smooth(0.35f, 1f, sqrt(dx * dx + dy * dy).coerceAtMost(1f)) * 0.55f
                    val scratch = if (x % 37 == 0 && y % 3 == 0) 60f else 0f
                    val dust = if ((x * 13 + y * 7) % 97 == 0) 45f else 0f
                    val grain = ((((x * 73856093) xor (y * 19349663)) and 0xFF) / 255f - 0.5f) * 18f
                    out[y * w + x] = argb(
                        ((red(p) * 0.2f + yl * 255f * 1.08f * 0.8f) * vig + scratch + dust + grain).roundToInt(),
                        ((green(p) * 0.2f + yl * 255f * 0.92f * 0.8f) * vig + dust + grain).roundToInt(),
                        ((blue(p) * 0.2f + yl * 255f * 0.70f * 0.8f) * vig + dust + grain).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.SCANLINE -> {
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val m = if (y % 2 == 0) 0.62f else 1f
                    out[y * w + x] = argb(
                        (red(p) * 1.01f * m).roundToInt(),
                        (green(p) * m).roundToInt(),
                        (blue(p) * 0.98f * m).roundToInt(),
                        alpha(p)
                    )
                }
            }
            EffectType.LETTERBOX -> {
                val bar = (h * 0.12f).roundToInt()
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val inside = y >= bar && y < h - bar
                    out[y * w + x] = if (inside) p else argb(0, 0, 0, alpha(p))
                }
            }
            EffectType.POLAROID -> {
                val margin = (min(w, h) * 0.12f).roundToInt().coerceAtLeast(2)
                val bottom = (margin * 1.8f).roundToInt().coerceAtLeast(margin + 1)
                val innerW = w - margin * 2
                val innerH = h - margin - bottom
                for (y in 0 until h) for (x in 0 until w) {
                    val frameAlpha = alpha(sample(x, y))
                    val ix = x - margin
                    val iy = y - margin
                    if (innerW <= 0 || innerH <= 0 || ix < 0 || ix >= innerW || iy < 0 || iy >= innerH) {
                        out[y * w + x] = argb(245, 240, 224, frameAlpha)
                    } else {
                        val sx = (ix.toFloat() / innerW * w).roundToInt()
                        val sy = (iy.toFloat() / innerH * h).roundToInt()
                        val p = sample(sx, sy)
                        val yl = luma(p)
                        out[y * w + x] = argb(
                            (red(p) + (yl * 1.06f + 8f - red(p)) * 0.45f).roundToInt(),
                            (green(p) + (yl * 0.96f + 5f - green(p)) * 0.45f).roundToInt(),
                            (blue(p) + (yl * 0.82f - blue(p)) * 0.45f).roundToInt(),
                            alpha(p)
                        )
                    }
                }
            }
            EffectType.FILM_STRIP -> {
                val border = (w * 0.14f).roundToInt().coerceAtLeast(2)
                val period = maxOf(h / 8, 4)
                for (y in 0 until h) for (x in 0 until w) {
                    val p = sample(x, y)
                    val a = alpha(p)
                    val side = min(x, w - 1 - x)
                    if (side < border) {
                        val rel = side.toFloat() / border
                        val hole = abs((y % period).toFloat() / period - 0.5f) < 0.24f && rel > 0.25f && rel < 0.78f
                        val v = if (hole) 240 else 20
                        out[y * w + x] = argb(v, v, v, a)
                    } else {
                        val yl = luma(p)
                        out[y * w + x] = argb(
                            (red(p) * 0.75f + yl * 1.04f * 0.25f).roundToInt(),
                            (green(p) * 0.75f + yl * 0.98f * 0.25f).roundToInt(),
                            (blue(p) * 0.75f + yl * 0.90f * 0.25f).roundToInt(),
                            a
                        )
                    }
                }
            }
            else -> return null
        }

        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }

    val PREVIEWABLE_EFFECTS: Set<EffectType> = EffectType.entries.filterNot {
        it in setOf(
            EffectType.TRACKED_MOSAIC,
            EffectType.BG_REMOVAL,
            EffectType.SPEED,
            EffectType.REVERSE,
        )
    }.toSet()

    private fun alpha(p: Int) = (p ushr 24) and 0xFF
    private fun red(p: Int) = (p ushr 16) and 0xFF
    private fun green(p: Int) = (p ushr 8) and 0xFF
    private fun blue(p: Int) = p and 0xFF
    private fun luma(p: Int) = red(p) * 0.2126f + green(p) * 0.7152f + blue(p) * 0.0722f

    private fun argb(r: Int, g: Int, b: Int, a: Int): Int =
        (a.coerceIn(0, 255) shl 24) or
            (r.coerceIn(0, 255) shl 16) or
            (g.coerceIn(0, 255) shl 8) or
            b.coerceIn(0, 255)

    private fun smooth(e0: Float, e1: Float, x: Float): Float {
        val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
