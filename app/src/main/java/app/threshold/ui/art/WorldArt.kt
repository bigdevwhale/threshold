package app.threshold.ui.art

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.runtime.withFrameMillis
import app.threshold.domain.World
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

object Art {
    /** Screenshots and renders want a still picture. */
    @Volatile var still = false
}

/** Seconds since the screen appeared, ticking every frame (frozen at 4 s when still). */
@Composable
fun rememberTime(): State<Float> {
    if (Art.still || LocalInspectionMode.current) return remember { mutableFloatStateOf(4f) }
    return produceState(0f) {
        val t0 = withFrameMillis { it }
        while (true) withFrameMillis { value = (it - t0) / 1000f }
    }
}

internal fun rnd(i: Int): Float {
    val x = sin(i * 127.1 + 311.7) * 43758.5453
    return (x - floor(x)).toFloat()
}

internal fun col(hex: Long, a: Float = 1f) = Color(hex).copy(alpha = a.coerceIn(0f, 1f))

private fun DrawScope.vgrad(w: Float, h: Float, vararg stops: Pair<Float, Color>, top: Float = 0f, bottom: Float = h) =
    drawRect(Brush.verticalGradient(*stops, startY = top, endY = bottom), Offset(0f, top), Size(w, bottom - top))

private fun DrawScope.stars(w: Float, h: Float, t: Float, n: Int, seed: Int, u: Float) {
    for (i in 0 until n) {
        val a = 0.35f + 0.45f * abs(sin(t * (0.5f + rnd(i + seed)) + i))
        drawRect(Color.White.copy(alpha = a), Offset(rnd(i + seed) * w, rnd(i + seed + 77) * h * 0.5f), Size(1.3f * u, 1.3f * u))
    }
}

private fun poly(vararg p: Float) = Path().apply {
    moveTo(p[0], p[1])
    var i = 2
    while (i < p.size) { lineTo(p[i], p[i + 1]); i += 2 }
    close()
}

/** Draws [world] into a w×h box at the origin; [u] is one prototype pixel. */
fun DrawScope.world(world: World, w: Float, h: Float, t: Float) {
    val u = w / 220f
    when (world) {
        World.NEWS -> news(w, h, t, u)
        World.MUSIC -> music(w, h, t, u)
        World.SPORT -> sport(w, h, t, u)
        World.RADIO -> radio(w, h, t, u)
        World.CINEMA -> cinema(w, h, t, u)
        World.GARDEN -> garden(w, h, t, u)
        World.LIBRARY -> library(w, h, t, u)
        World.KITCHEN -> kitchen(w, h, t, u)
        World.STATION -> station(w, h, t, u)
        World.WILD -> void(w, h, t, World.WILD.accent, 3f)
    }
}

private fun DrawScope.news(w: Float, h: Float, t: Float, u: Float) {
    vgrad(w, h, 0f to col(0xFF24305E), 0.55f to col(0xFFC8735A), 1f to col(0xFFF3B26B))
    drawCircle(col(0xFFFFE4AA, 0.9f), w * 0.09f, Offset(w * 0.3f, h * 0.6f))
    for (i in 0 until 11) {
        val bw = w * (0.07f + rnd(i) * 0.06f)
        val x = i * w / 10 - bw / 2 + rnd(i + 20) * 8 * u
        val bh = h * (0.22f + rnd(i + 40) * 0.42f)
        val y = h - bh
        val c = if (i % 2 == 1) col(0xFF1B1F3B) else col(0xFF252A52)
        drawRect(c, Offset(x, y), Size(bw, bh))
        drawPath(poly(x, y, x + bw / 2, y - bw * 0.9f, x + bw, y), c)
        for (r in 0 until 24) for (k in 0 until 2) {
            val wy = y + 8 * u + r * 11 * u
            if (wy < h - 4 * u && rnd(i * 50 + r * 3 + k) > 0.58f)
                drawRect(col(0xFFFFD27A), Offset(x + bw * (0.22f + k * 0.38f), wy), Size(maxOf(2 * u, bw * 0.14f), 4 * u))
        }
    }
    for (k in 0 until 9) {
        val sp = (12 + rnd(k) * 18) * u
        val bx = ((t * sp + rnd(k + 3) * w * 2) % (w + 60 * u)) - 30 * u
        val by = h * (0.1f + rnd(k + 7) * 0.38f) + sin(t * 1.5f + k) * 5 * u
        val f = (3 + 2.5f * sin(t * 9 + k * 2)) * u
        drawPath(Path().apply { moveTo(bx - 6 * u, by - f); lineTo(bx, by); lineTo(bx + 6 * u, by - f) }, col(0xFFFFF8EC), style = Stroke(1.4f * u))
    }
}

private fun DrawScope.music(w: Float, h: Float, t: Float, u: Float) {
    val y0 = h * 0.55f
    vgrad(w, h, 0f to col(0xFF0F0B26), 1f to col(0xFF3B2470), bottom = y0)
    stars(w, h, t, 40, 5, u)
    drawCircle(col(0xFFF4EAD5), w * 0.075f, Offset(w * 0.68f, h * 0.2f))
    drawRect(col(0xFF0C0A17), Offset(0f, y0), Size(w, h - y0))
    for (j in 0 until 28) {
        val p = j / 28f
        val y = y0 + p.pow(1.6f) * (h - y0)
        val path = Path()
        var x = 0f
        var first = true
        while (x <= w) {
            val yy = y + sin(x / u * 0.03f + t * 1.2f + j * 0.7f) * (1 + j * 0.15f) * u
            if (first) { path.moveTo(x, yy); first = false } else path.lineTo(x, yy)
            x += 5 * u
        }
        drawPath(path, Color(160, 130, 230).copy(alpha = 0.1f + 0.25f * p), style = Stroke(1f * u))
    }
    for (k in 0 until 12) {
        val ww = (8 + k * 2.4f) * u
        drawRect(col(0xFFF4EAD5, 0.55f - k * 0.04f), Offset(w * 0.68f - ww / 2 + sin(t * 2 + k) * 3 * u, y0 + (4 + k * k * 1.3f) * u), Size(ww, 1.6f * u))
    }
}

private fun sportAt(w: Float, h: Float, p: Float) = Offset(w * 0.55f + sin(p * Math.PI.toFloat() * 5) * w * 0.14f * (1 - p), h * 0.99f + (h * 0.31f - h * 0.99f) * p)

private fun DrawScope.sport(w: Float, h: Float, t: Float, u: Float) {
    vgrad(w, h, 0f to col(0xFF5B4B7A), 0.55f to col(0xFFE07A6E), 1f to col(0xFFF6C28B))
    drawCircle(col(0xFFFFE3B0), w * 0.08f, Offset(w * 0.78f, h * 0.36f))
    drawPath(poly(0f, h * 0.65f, w * 0.22f, h * 0.42f, w * 0.42f, h * 0.6f, w * 0.72f, h * 0.38f, w, h * 0.58f, w, h, 0f, h), col(0xFF6A5582))
    drawPath(poly(w * 0.02f, h, w * 0.55f, h * 0.28f, w * 1.05f, h), col(0xFF2F3A5C))
    drawPath(poly(w * 0.55f, h * 0.28f, w * 0.47f, h * 0.39f, w * 0.51f, h * 0.37f, w * 0.55f, h * 0.4f, w * 0.59f, h * 0.36f, w * 0.63f, h * 0.39f), col(0xFFECE8F4))
    val path = Path()
    for (i in 0..60) { val o = sportAt(w, h, i / 60f); if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y) }
    drawPath(path, col(0xFFF3D9B1), style = Stroke(2 * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2 * u, 3 * u))))
    val r = sportAt(w, h, (t * 0.045f) % 1f)
    drawCircle(col(0xFFFFF0D2, 0.35f), 6 * u, r)
    drawCircle(Color.White, 2.6f * u, r)
}

private fun DrawScope.radio(w: Float, h: Float, t: Float, u: Float) {
    val hz = h * 0.66f
    vgrad(w, h, 0f to col(0xFF0A2F3A), 0.75f to col(0xFF2A7F86), 1f to col(0xFF9FD8C9), bottom = hz)
    drawRect(col(0xFF082028), Offset(0f, hz), Size(w, h - hz))
    for (k in 0 until 10) {
        val y = hz + (8 + k * k * 1.6f) * u
        val off = (t * 8 + k * 17) % 40 * u
        var x = -off
        while (x < w) { drawLine(Color(160, 230, 220).copy(alpha = 0.18f), Offset(x, y), Offset(x + 14 * u, y), u); x += 40 * u }
    }
    val isl = listOf(Triple(0.22f, 0.2f, 0.42f), Triple(0.62f, 0.24f, 0.5f), Triple(0.9f, 0.12f, 0.3f))
    isl.forEachIndexed { i, (ix, iw, mh) ->
        val x = w * ix; val y = hz + 2 * u
        drawArc(col(0xFF061A20), 180f, 180f, true, Offset(x - w * iw / 2, y - 10 * u), Size(w * iw, 20 * u))
        val top = y - h * mh
        val mast = col(0xFF04141A)
        drawLine(mast, Offset(x, y), Offset(x, top), 2 * u)
        for (k in 1 until 5) { val yy = y + (top - y) * k / 5f; val s = 9 * (1 - k / 6f) * u; drawLine(mast, Offset(x - s, yy), Offset(x + s, yy), u) }
        drawLine(mast, Offset(x - 10 * u, y), Offset(x, top + 20 * u), u); drawLine(mast, Offset(x, top + 20 * u), Offset(x + 10 * u, y), u)
        val on = sin(t * 3 + i * 2) > 0
        drawCircle(if (on) col(0xFFFF5A4F) else col(0xFF5A2020), 2.5f * u, Offset(x, top))
        for (k in 0 until 3) {
            val r = (t * 18 + k * 25 + i * 10) % 75
            drawCircle(Color(170, 240, 230).copy(alpha = (1 - r / 75) * 0.55f), r * u, Offset(x, top), style = Stroke(u))
        }
    }
}

private fun DrawScope.cinema(w: Float, h: Float, t: Float, u: Float) {
    vgrad(w, h, 0f to col(0xFF04050D), 1f to col(0xFF161B3A))
    stars(w, h, t, 45, 31, u)
    val sx = w * 0.14f; val sy = h * 0.2f; val sw = w * 0.72f; val sh = h * 0.3f
    val post = col(0xFF0A0B16)
    drawLine(post, Offset(sx + 6 * u, sy + sh), Offset(sx + 6 * u, h * 0.8f), 3 * u)
    drawLine(post, Offset(sx + sw - 6 * u, sy + sh), Offset(sx + sw - 6 * u, h * 0.8f), 3 * u)
    drawPath(poly(w * 0.5f, h * 0.93f, sx, sy, sx + sw, sy + sh), Color(200, 215, 255).copy(alpha = 0.08f))
    val b = 0.72f + 0.08f * sin(t * 17) + 0.05f * sin(t * 5.3f)
    drawRect(Brush.verticalGradient(listOf(Color(205, 220, 255).copy(alpha = b), Color(150, 170, 220).copy(alpha = b)), sy, sy + sh), Offset(sx, sy), Size(sw, sh))
    clipRect(sx, sy, sx + sw, sy + sh) {
        val hill = Path().apply {
            moveTo(sx, sy + sh * 0.75f)
            var x = 0f
            while (x <= sw) { lineTo(sx + x, sy + sh * (0.72f + 0.06f * sin(x / u * 0.05f))); x += 6 * u }
            lineTo(sx + sw, sy + sh); lineTo(sx, sy + sh); close()
        }
        val ink = Color(30, 35, 60).copy(alpha = 0.85f)
        drawPath(hill, ink)
        val bx = sx + ((t * 14 * u) % (sw + 30 * u)) - 15 * u
        val by = sy + sh * 0.66f - abs(sin(t * 4)) * 6 * u
        drawOval(ink, Offset(bx - 9 * u, by - 5 * u), Size(18 * u, 10 * u))
        drawRect(ink, Offset(bx + 6 * u, by - 9 * u), Size(3 * u, 7 * u))
    }
    drawRect(col(0xFF090A14), Offset(0f, h * 0.8f), Size(w, h * 0.2f))
    for (r in 0 until 2) for (i in 0 until 9) {
        val x = (i + 0.5f + r * 0.5f) * w / 9; val y = h * (0.86f + r * 0.07f); val rr = (7 + r) * u
        drawArc(col(0xFF02030A), 180f, 180f, true, Offset(x - rr, y - rr), Size(rr * 2, rr * 2))
        drawRect(col(0xFF02030A), Offset(x - rr - u, y), Size(rr * 2 + 2 * u, 10 * u))
    }
}

private fun DrawScope.garden(w: Float, h: Float, t: Float, u: Float) {
    vgrad(w, h, 0f to col(0xFFE3EFE1), 0.5f to col(0xFF9CC2A2), 1f to col(0xFF5C8A6C))
    for (k in 0 until 3) drawPath(poly(w * (0.05f + k * 0.15f), 0f, w * (0.2f + k * 0.15f), 0f, w * (0.7f + k * 0.15f), h, w * (0.45f + k * 0.15f), h), Color(255, 255, 240).copy(alpha = 0.12f))
    for (i in 0 until 8) {
        val x = rnd(i) * w; val y = h * (0.45f + rnd(i + 5) * 0.25f); val r = w * (0.1f + rnd(i + 9) * 0.1f)
        drawRect(col(0xFF3A5A44), Offset(x - 2 * u, y), Size(4 * u, h - y))
        val leaf = Color(47, 90, 66).copy(alpha = 0.45f + rnd(i + 2) * 0.35f)
        drawCircle(leaf, r, Offset(x, y)); drawCircle(leaf, r * 0.7f, Offset(x + r * 0.5f, y + r * 0.2f))
    }
    for (k in 0 until 6) {
        val y = h * (0.25f + k * 0.14f)
        val span = w * 2
        val raw = t * 7 * u * (if (k % 2 == 1) 1 else -1) + k * 90 * u
        val x = ((raw % span) + span) % span - w * 0.5f
        drawOval(Color.White.copy(alpha = 0.2f), Offset(x - w * 0.7f, y - 14 * u), Size(w * 1.4f, 28 * u))
    }
}

private fun DrawScope.cloud(x: Float, y: Float, s: Float, c: Color) {
    drawCircle(c, 13 * s, Offset(x - 20 * s, y)); drawCircle(c, 19 * s, Offset(x, y - 7 * s)); drawCircle(c, 14 * s, Offset(x + 21 * s, y - 1 * s))
    drawRect(c, Offset(x - 20 * s, y - 2 * s), Size(41 * s, 15 * s))
}

/** A row of clouds shoulder to shoulder from edge to edge, solid below. */
private fun DrawScope.cloudBank(w: Float, h: Float, y: Float, seed: Int, u: Float, drift: Float, c: Color) {
    for (i in -1..9) drawCircle(c, (17 + rnd(i + seed) * 15) * u, Offset(i * w / 8 + drift + rnd(i + seed + 30) * 8 * u, y + rnd(i + seed + 60) * 8 * u))
    drawRect(c, Offset(0f, y + 6 * u), Size(w, h - y))
}

private val spines = longArrayOf(0xFFB4566B, 0xFF4F6D8F, 0xFFD9A35B, 0xFF6C8A6B, 0xFF7C5A86, 0xFFE3CFA6, 0xFF9C4A3C)

/** A bookcase standing at [x], its foot at [foot]. */
private fun DrawScope.bookcase(x: Float, top: Float, bw: Float, foot: Float, seed: Int, u: Float) {
    drawRect(col(0xFF5A3B3A), Offset(x, top), Size(bw, foot - top))
    drawRect(col(0xFF74504A), Offset(x - 3 * u, top - 4 * u), Size(bw + 6 * u, 5 * u))
    val sh = 25 * u
    var y = top + 4 * u; var row = 0
    while (y < foot) {
        drawRect(col(0xFF38232A), Offset(x + 3 * u, y), Size(bw - 6 * u, sh - 4 * u))
        var bx = x + 4 * u; var i = 0
        while (true) {
            val k = seed * 97 + row * 13 + i
            val sw = (3.5f + rnd(k) * 3.5f) * u
            if (bx + sw > x + bw - 4 * u) break
            val bh = (12 + rnd(k + 5) * 7) * u
            if (rnd(k + 9) > 0.1f) {
                drawRect(col(spines[(rnd(k + 2) * spines.size).toInt().coerceAtMost(spines.size - 1)]), Offset(bx, y + sh - 4 * u - bh), Size(sw - 0.7f * u, bh))
                drawRect(col(0xFFFFF1D6, 0.45f), Offset(bx, y + sh - 4 * u - bh * 0.75f), Size(sw - 0.7f * u, 1.2f * u))
            }
            bx += sw; i++
        }
        y += sh; row++
    }
}

private fun DrawScope.library(w: Float, h: Float, t: Float, u: Float) {
    vgrad(w, h, 0f to col(0xFF6F86B8), 0.5f to col(0xFFEDB4BE), 1f to col(0xFFFFE6CC))
    val sun = Offset(w * 0.5f, h * 0.5f)
    drawCircle(Brush.radialGradient(listOf(col(0xFFFFF4D8, 0.9f), Color.Transparent), sun, w * 0.45f), w * 0.45f, sun)
    drawCircle(col(0xFFFFF8E6), w * 0.075f, sun)
    cloud((t * 3 * u + w * 0.3f) % (w * 1.4f) - w * 0.2f, h * 0.13f, u * 0.8f, Color.White.copy(alpha = 0.5f))
    cloud((t * 2 * u + w * 1.1f) % (w * 1.4f) - w * 0.2f, h * 0.27f, u * 0.55f, Color.White.copy(alpha = 0.4f))
    // Far bookcases, half lost in the haze.
    bookcase(w * 0.3f, h * 0.45f, w * 0.12f, h * 0.72f, 3, u * 0.6f)
    bookcase(w * 0.6f, h * 0.42f, w * 0.12f, h * 0.72f, 4, u * 0.6f)
    drawRect(col(0xFFF3C3C4, 0.45f), Offset(w * 0.28f, h * 0.4f), Size(w * 0.46f, h * 0.32f))
    cloudBank(w, h, h * 0.69f, 11, u, sin(t * 0.3f) * 4 * u, col(0xFFF6D3D3))
    // Near ones: tall on the left with a ladder, shorter on the right.
    bookcase(w * 0.03f, h * 0.2f, w * 0.25f, h * 0.84f, 1, u)
    bookcase(w * 0.74f, h * 0.33f, w * 0.23f, h * 0.84f, 2, u)
    val rail = col(0xFFC99A62)
    val a = Offset(w * 0.38f, h * 0.82f); val b = Offset(w * 0.24f, h * 0.27f); val gap = 11 * u
    drawLine(rail, a, b, 2 * u); drawLine(rail, Offset(a.x + gap, a.y), Offset(b.x + gap, b.y), 2 * u)
    for (k in 1 until 15) { val p = k / 15f; val x = a.x + (b.x - a.x) * p; val y = a.y + (b.y - a.y) * p; drawLine(rail, Offset(x, y), Offset(x + gap, y), 1.6f * u) }
    cloudBank(w, h, h * 0.83f, 21, u, sin(t * 0.4f + 1) * 5 * u, col(0xFFFFF3EC))
    // Open books on the wing.
    for (k in 0 until 5) {
        val sp = (9 + rnd(k + 2) * 9) * u
        val x = (t * sp + rnd(k + 6) * w * 1.4f) % (w * 1.3f) - w * 0.15f
        val y = h * (0.16f + k * 0.09f) + sin(t * 1.3f + k * 2) * 6 * u
        val s = (6 + rnd(k) * 4) * u
        val f = (0.55f + 0.35f * sin(t * 5 + k * 1.7f)) * s
        drawPath(poly(x, y + 1.5f * u, x - s * 1.4f, y - f + 1.5f * u, x - s * 1.4f, y - f + s, x, y + s * 0.9f + 1.5f * u, x + s * 1.4f, y - f + s, x + s * 1.4f, y - f + 1.5f * u), col(spines[k]))
        drawPath(poly(x, y, x - s * 1.2f, y - f, x - s * 1.2f, y - f + s * 0.8f, x, y + s * 0.8f), col(0xFFFFFBF0))
        drawPath(poly(x, y, x + s * 1.2f, y - f, x + s * 1.2f, y - f + s * 0.8f, x, y + s * 0.8f), col(0xFFF1E6D2))
    }
}

private fun DrawScope.kitchen(w: Float, h: Float, t: Float, u: Float) {
    vgrad(w, h, 0f to col(0xFF7A4630), 1f to col(0xFFB9744A))
    // The window, tall as a cathedral, with morning hills behind it.
    val wx = w * 0.12f; val wy = h * 0.08f; val ww = w * 0.76f; val wh = h * 0.44f
    drawRect(col(0xFF4E2A1E), Offset(wx - 7 * u, wy - 7 * u), Size(ww + 14 * u, wh + 14 * u))
    drawRect(Brush.verticalGradient(listOf(col(0xFF9CC7DC), col(0xFFFFE3AE)), wy, wy + wh), Offset(wx, wy), Size(ww, wh))
    clipRect(wx, wy, wx + ww, wy + wh) {
        drawCircle(col(0xFFFFF3CF), w * 0.08f, Offset(w * 0.68f, h * 0.27f))
        cloud((t * 2.5f * u + w * 0.4f) % (w * 1.4f) - w * 0.2f, h * 0.16f, u * 0.7f, Color.White.copy(alpha = 0.75f))
        drawOval(col(0xFF9DB878), Offset(w * 0.3f, h * 0.42f), Size(w * 0.9f, h * 0.3f))
        drawOval(col(0xFF7E9F62), Offset(-w * 0.2f, h * 0.45f), Size(w * 0.85f, h * 0.3f))
    }
    val bar = col(0xFF5F3626)
    drawRect(bar, Offset(w * 0.5f - 3 * u, wy), Size(6 * u, wh)); drawRect(bar, Offset(wx, wy + wh * 0.45f), Size(ww, 5 * u))
    drawRect(col(0xFF6B3E2B), Offset(wx - 13 * u, wy + wh + 5 * u), Size(ww + 26 * u, 9 * u))
    // The table top.
    val ty = h * 0.76f
    vgrad(w, h, 0f to col(0xFFD79A5E), 0.12f to col(0xFFC08048), 1f to col(0xFF8A5230), top = ty)
    drawRect(col(0xFFF0BE84), Offset(0f, ty), Size(w, 2.5f * u))
    for (k in 1 until 5) drawLine(col(0xFF7A4628, 0.35f), Offset(0f, ty + k * k * 4 * u), Offset(w, ty + k * k * 4.2f * u), u)
    // A cup the size of a house.
    val cx = w * 0.29f; val cw = w * 0.36f; val top = h * 0.5f; val foot = ty + 10 * u
    drawOval(Color.Black.copy(alpha = 0.18f), Offset(cx - cw * 0.55f, foot - 7 * u), Size(cw * 1.35f, 14 * u))
    drawArc(col(0xFFE9E2D2), -80f, 170f, false, Offset(cx + cw * 0.28f, top + 14 * u), Size(cw * 0.45f, (foot - top) * 0.55f), style = Stroke(7 * u))
    val cup = Path().apply {
        moveTo(cx - cw / 2, top); lineTo(cx - cw * 0.44f, foot - 9 * u); quadraticTo(cx - cw * 0.42f, foot, cx - cw * 0.3f, foot)
        lineTo(cx + cw * 0.3f, foot); quadraticTo(cx + cw * 0.42f, foot, cx + cw * 0.44f, foot - 9 * u); lineTo(cx + cw / 2, top); close()
    }
    drawPath(cup, Brush.horizontalGradient(listOf(col(0xFFFFF8E8), col(0xFFDDD2BC)), cx - cw / 2, cx + cw / 2))
    drawRect(col(0xFF5B86A6), Offset(cx - cw * 0.465f, top + (foot - top) * 0.38f), Size(cw * 0.93f, 7 * u))
    drawOval(col(0xFFEFE6D3), Offset(cx - cw / 2, top - 7 * u), Size(cw, 14 * u))
    drawOval(col(0xFF6B3A20), Offset(cx - cw * 0.44f, top - 4.5f * u), Size(cw * 0.88f, 10 * u))
    for (k in 0 until 3) {
        val p = Path()
        for (i in 0..14) {
            val q = i / 14f
            val x = cx + (k - 1) * 17 * u + sin(q * 6 - t * 1.6f + k) * (2 + q * 6) * u; val y = top - 6 * u - q * 62 * u
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        drawPath(p, Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.55f)), top - 68 * u, top - 6 * u), style = Stroke(4 * u, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
    // Pancakes, with butter sliding off.
    val px = w * 0.73f; val pw = w * 0.42f
    drawOval(Color.Black.copy(alpha = 0.18f), Offset(px - pw * 0.6f, foot - 4 * u), Size(pw * 1.2f, 15 * u))
    drawOval(col(0xFFF4EDE0), Offset(px - pw * 0.58f, foot - 8 * u), Size(pw * 1.16f, 15 * u))
    for (k in 0 until 7) {
        val y = foot - 12 * u - k * 8 * u; val off = (rnd(k + 3) - 0.5f) * 7 * u; val r = pw * (0.94f - k * 0.015f)
        drawOval(col(0xFFA9622B), Offset(px - r / 2 + off, y + 3 * u), Size(r, 12 * u))
        drawOval(col(if (k % 2 == 0) 0xFFE9B063 else 0xFFDFA052), Offset(px - r / 2 + off, y), Size(r, 12 * u))
    }
    val by = foot - 61 * u
    drawPath(Path().apply { moveTo(px - 12 * u, by + 5 * u); quadraticTo(px - 20 * u, by + 22 * u, px - 15 * u, by + 27 * u); quadraticTo(px - 8 * u, by + 22 * u, px + 2 * u, by + 5 * u); close() }, col(0xFFFFE07A, 0.9f))
    drawPath(poly(px - 11 * u, by, px + 2 * u, by - 5 * u, px + 13 * u, by, px + 1 * u, by + 6 * u), col(0xFFFFEFA6))
    drawPath(poly(px - 11 * u, by, px + 1 * u, by + 6 * u, px + 1 * u, by + 11 * u, px - 11 * u, by + 5 * u), col(0xFFF3CE5E))
    drawPath(poly(px + 13 * u, by, px + 1 * u, by + 6 * u, px + 1 * u, by + 11 * u, px + 13 * u, by + 5 * u), col(0xFFE2B946))
    // Someone very small, with a lantern, crossing the table.
    val mx = (t * 5 * u + w * 0.42f) % (w + 30 * u) - 15 * u; val my = h * 0.91f - abs(sin(t * 5)) * 1.2f * u
    val ink = col(0xFF3A2018)
    drawCircle(col(0xFFFFE6A0, 0.28f), 13 * u, Offset(mx + 6 * u, my - 6 * u))
    drawRect(ink, Offset(mx - 2 * u, my - 9 * u), Size(4 * u, 7 * u)); drawCircle(ink, 2.4f * u, Offset(mx, my - 11 * u))
    val leg = sin(t * 7) * 2 * u
    drawLine(ink, Offset(mx, my - 3 * u), Offset(mx + leg, my + 2 * u), 1.4f * u); drawLine(ink, Offset(mx, my - 3 * u), Offset(mx - leg, my + 2 * u), 1.4f * u)
    drawLine(ink, Offset(mx + 1 * u, my - 7.5f * u), Offset(mx + 6 * u, my - 8 * u), 1.2f * u); drawCircle(col(0xFFFFE28A), 1.9f * u, Offset(mx + 6 * u, my - 6 * u))
}

private fun DrawScope.station(w: Float, h: Float, t: Float, u: Float) {
    vgrad(w, h, 0f to col(0xFF070A1C), 0.6f to col(0xFF1A2250), 1f to col(0xFF32407E))
    stars(w, h, t, 70, 51, u)
    for (i in 0 until 26) drawRect(Color.White.copy(alpha = 0.4f), Offset(rnd(i + 300) * w, h * (0.5f + rnd(i + 340) * 0.3f)), Size(1.2f * u, 1.2f * u))
    // A ringed planet far away.
    val p = Offset(w * 0.77f, h * 0.17f); val pr = w * 0.1f
    val ring = Size(pr * 4.2f, pr * 1.05f); val ro = Offset(p.x - ring.width / 2, p.y - ring.height / 2)
    rotate(-18f, p) {
        drawArc(col(0xFFE8CFA0, 0.75f), 180f, 180f, false, ro, ring, style = Stroke(3 * u))
        drawCircle(Brush.linearGradient(listOf(col(0xFFF2C58F), col(0xFFA8624F)), Offset(p.x - pr, p.y - pr), Offset(p.x + pr, p.y + pr)), pr, p)
        drawArc(col(0xFFE8CFA0), 0f, 180f, false, ro, ring, style = Stroke(3 * u))
    }
    // The planet below, with its thin air.
    val g = Offset(w * 0.4f, h * 0.84f + w * 0.95f)
    drawCircle(col(0xFF7FC3FF, 0.16f), w * 0.99f, g); drawCircle(col(0xFF9BD6FF, 0.35f), w * 0.965f, g)
    drawCircle(Brush.verticalGradient(listOf(col(0xFF3F82B8), col(0xFF16305C)), g.y - w * 0.95f, h), w * 0.95f, g)
    drawOval(col(0xFF6FA57A), Offset(w * 0.12f, h * 0.88f), Size(w * 0.34f, h * 0.05f)); drawOval(col(0xFF6FA57A), Offset(w * 0.58f, h * 0.93f), Size(w * 0.3f, h * 0.05f))
    drawOval(Color.White.copy(alpha = 0.35f), Offset(w * 0.3f + sin(t * 0.2f) * 6 * u, h * 0.905f), Size(w * 0.4f, 5 * u))
    // The station: a wheel turning round its hub.
    val c = Offset(w * 0.44f, h * 0.5f); val r = w * 0.27f
    val hull = col(0xFFC9D3E6); val dark = col(0xFF6C7A9C)
    drawRect(dark, Offset(c.x - 3 * u, c.y - r * 1.55f), Size(6 * u, r * 3.1f))
    for (s in listOf(-1f, 1f)) {
        val y = c.y + s * r * 1.42f
        for (d in listOf(-1f, 1f)) {
            val x0 = if (d < 0) c.x - 44 * u else c.x + 6 * u
            drawRect(col(0xFF2F4C96), Offset(x0, y - 7 * u), Size(38 * u, 14 * u))
            for (k in 1 until 4) drawLine(col(0xFF7E9BE0), Offset(x0 + k * 9.5f * u, y - 7 * u), Offset(x0 + k * 9.5f * u, y + 7 * u), 0.8f * u)
            drawLine(col(0xFF7E9BE0), Offset(x0, y), Offset(x0 + 38 * u, y), 0.8f * u)
        }
    }
    rotate(t * 5, c) {
        for (k in 0 until 3) { val a = k * Math.PI.toFloat() / 3; val dx = kotlin.math.cos(a) * r; val dy = sin(a) * r; drawLine(dark, Offset(c.x - dx, c.y - dy), Offset(c.x + dx, c.y + dy), 5 * u) }
        drawCircle(dark, r, c, style = Stroke(17 * u)); drawCircle(hull, r, c, style = Stroke(14 * u))
        for (k in 0 until 24) {
            val a = k * Math.PI.toFloat() / 12
            drawCircle(if (rnd(k + 70) > 0.25f) col(0xFFFFD98A) else col(0xFF4A5678), 2.6f * u, Offset(c.x + kotlin.math.cos(a) * r, c.y + sin(a) * r))
        }
    }
    drawCircle(dark, 17 * u, c); drawCircle(hull, 14.5f * u, c); drawCircle(col(0xFF6FA8FF), 7 * u, c); drawCircle(col(0xFFD6E8FF, 0.8f), 2.4f * u, Offset(c.x - 2 * u, c.y - 2 * u))
    // A ship on its way in.
    val q = (t * 0.06f + 0.55f) % 1f
    val s = Offset(w * (1.1f - q * 1.2f), h * (0.72f - q * 0.36f))
    rotate(-60f, s) {
        drawPath(poly(s.x - 3 * u, s.y + 8 * u, s.x + 3 * u, s.y + 8 * u, s.x, s.y + (17 + 4 * sin(t * 20)) * u), col(0xFFFFB05A))
        drawPath(poly(s.x - 8 * u, s.y + 9 * u, s.x - 3 * u, s.y, s.x + 3 * u, s.y, s.x + 8 * u, s.y + 9 * u), col(0xFFD9584A))
        drawOval(col(0xFFF3F1EA), Offset(s.x - 5 * u, s.y - 14 * u), Size(10 * u, 24 * u)); drawCircle(col(0xFF5B8FD0), 2.4f * u, Offset(s.x, s.y - 4 * u))
    }
}

/** The bricked-up portal of a day without an alarm. */
fun DrawScope.stones(w: Float, h: Float) {
    val u = w / 220f
    drawRect(col(0xFF2B2833), Offset.Zero, Size(w, h))
    var y = 0f; var row = 0
    while (y < h) {
        var x = if (row % 2 == 1) -18 * u else -4 * u
        var i = 0
        while (x < w) {
            val bw = (30 + rnd(row * 31 + i) * 16) * u
            val s = rnd(row * 7 + i * 3)
            drawRect(Color((70 + s * 20).toInt(), (66 + s * 18).toInt(), (78 + s * 16).toInt()), Offset(x + u, y + u), Size(bw - 2 * u, 16 * u))
            if (rnd(row * 13 + i * 5) > 0.55f) for (m in 0 until 6)
                drawRect(Color(110, 150, 80).copy(alpha = 0.8f), Offset(x + rnd(row + i + m * 9) * bw, y + (12 + rnd(m + i) * 5) * u), Size(2.5f * u, 2.5f * u))
            x += bw; i++
        }
        y += 18 * u; row++
    }
}

/** The swirling dark of a closed portal, tinted by the world waiting behind it. */
fun DrawScope.void(w: Float, h: Float, t: Float, accent: Long, glow: Float = 1f) {
    val u = w / 220f
    drawRect(col(0xFF08070F), Offset.Zero, Size(w, h))
    val cx = w / 2; val cy = h / 2; val m = kotlin.math.hypot(w, h) / 2
    val a = Color(accent)
    for (i in 0 until 28) {
        val r = 6 * u + rnd(i + 4) * m
        val start = t * (0.25f + rnd(i + 1) * 0.5f) * (if (i % 2 == 1) 1 else -1) + i
        val sweep = 1.2f + rnd(i) * 1.5f
        drawArc(a.copy(alpha = ((0.04f + 0.07f * rnd(i)) * glow).coerceAtMost(1f)), Math.toDegrees(start.toDouble()).toFloat(), Math.toDegrees(sweep.toDouble()).toFloat(), false,
            Offset(cx - r, cy - r), Size(r * 2, r * 2), style = Stroke(1.5f * u))
    }
}
