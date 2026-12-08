package com.example.engine

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object GlyphPathDrawer {

    fun drawGlyph(canvas: Canvas, glyphId: String, bounds: RectF, colorInt: Int) {
        val w = bounds.width()
        val h = bounds.height()
        val cx = bounds.centerX()
        val cy = bounds.centerY()
        val r = minOf(w, h) * 0.44f

        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorInt
            style = Paint.Style.FILL
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorInt
            style = Paint.Style.STROKE
            strokeWidth = r * 0.22f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        when (glyphId) {
            "spark" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    quadTo(cx, cy, cx + r, cy)
                    quadTo(cx, cy, cx, cy + r)
                    quadTo(cx, cy, cx - r, cy)
                    quadTo(cx, cy, cx, cy - r)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "star" -> drawStar(canvas, cx, cy, r, r * 0.45f, 5, fill)
            "heart" -> {
                val p = Path().apply {
                    moveTo(cx, cy + r * 0.85f)
                    cubicTo(cx - r * 1.15f, cy + r * 0.15f, cx - r * 0.95f, cy - r * 0.95f, cx, cy - r * 0.3f)
                    cubicTo(cx + r * 0.95f, cy - r * 0.95f, cx + r * 1.15f, cy + r * 0.15f, cx, cy + r * 0.85f)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "bolt" -> {
                val p = Path().apply {
                    moveTo(cx + r * 0.15f, cy - r)
                    lineTo(cx - r * 0.58f, cy + r * 0.08f)
                    lineTo(cx + r * 0.04f, cy + r * 0.08f)
                    lineTo(cx - r * 0.18f, cy + r)
                    lineTo(cx + r * 0.58f, cy - r * 0.12f)
                    lineTo(cx - r * 0.04f, cy - r * 0.12f)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "crown" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.85f, cy + r * 0.65f)
                    lineTo(cx - r * 0.95f, cy - r * 0.35f)
                    lineTo(cx - r * 0.35f, cy + r * 0.12f)
                    lineTo(cx, cy - r * 0.72f)
                    lineTo(cx + r * 0.35f, cy + r * 0.12f)
                    lineTo(cx + r * 0.95f, cy - r * 0.35f)
                    lineTo(cx + r * 0.85f, cy + r * 0.65f)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "flame" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    cubicTo(cx + r * 0.8f, cy - r * 0.25f, cx + r * 0.9f, cy + r * 0.75f, cx, cy + r)
                    cubicTo(cx - r * 0.9f, cy + r * 0.75f, cx - r * 0.85f, cy - r * 0.15f, cx - r * 0.2f, cy - r * 0.45f)
                    cubicTo(cx - r * 0.22f, cy - r * 0.05f, cx + r * 0.15f, cy - r * 0.25f, cx, cy - r)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "diamond" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.55f, cy - r * 0.75f)
                    lineTo(cx + r * 0.55f, cy - r * 0.75f)
                    lineTo(cx + r * 0.95f, cy - r * 0.15f)
                    lineTo(cx, cy + r * 0.9f)
                    lineTo(cx - r * 0.95f, cy - r * 0.15f)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "rocket" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    cubicTo(cx + r * 0.65f, cy - r * 0.3f, cx + r * 0.6f, cy + r * 0.45f, cx + r * 0.25f, cy + r * 0.65f)
                    lineTo(cx - r * 0.25f, cy + r * 0.65f)
                    cubicTo(cx - r * 0.6f, cy + r * 0.45f, cx - r * 0.65f, cy - r * 0.3f, cx, cy - r)
                    close()
                }
                canvas.drawPath(p, fill)
                canvas.drawLine(cx - r * 0.45f, cy + r * 0.45f, cx - r * 0.85f, cy + r * 0.85f, stroke)
                canvas.drawLine(cx + r * 0.45f, cy + r * 0.45f, cx + r * 0.85f, cy + r * 0.85f, stroke)
                canvas.drawLine(cx, cy + r * 0.72f, cx, cy + r, stroke)
            }
            "chat" -> {
                val bubble = RectF(cx - r * 0.92f, cy - r * 0.78f, cx + r * 0.92f, cy + r * 0.52f)
                canvas.drawRoundRect(bubble, r * 0.45f, r * 0.45f, fill)
                val tail = Path().apply {
                    moveTo(cx - r * 0.45f, cy + r * 0.45f)
                    lineTo(cx - r * 0.75f, cy + r * 0.9f)
                    lineTo(cx - r * 0.05f, cy + r * 0.45f)
                    close()
                }
                canvas.drawPath(tail, fill)
            }
            "phone" -> {
                val body = RectF(cx - r * 0.55f, cy - r * 0.92f, cx + r * 0.55f, cy + r * 0.92f)
                canvas.drawRoundRect(body, r * 0.22f, r * 0.22f, stroke)
                canvas.drawCircle(cx, cy + r * 0.62f, r * 0.1f, fill)
            }
            "mail" -> {
                val box = RectF(cx - r * 0.9f, cy - r * 0.62f, cx + r * 0.9f, cy + r * 0.62f)
                canvas.drawRoundRect(box, r * 0.18f, r * 0.18f, stroke)
                val flap = Path().apply {
                    moveTo(cx - r * 0.82f, cy - r * 0.52f)
                    lineTo(cx, cy + r * 0.12f)
                    lineTo(cx + r * 0.82f, cy - r * 0.52f)
                }
                canvas.drawPath(flap, stroke)
            }
            "globe" -> {
                canvas.drawCircle(cx, cy, r * 0.85f, stroke)
                canvas.drawOval(RectF(cx - r * 0.42f, cy - r * 0.85f, cx + r * 0.42f, cy + r * 0.85f), stroke)
                canvas.drawLine(cx - r * 0.85f, cy, cx + r * 0.85f, cy, stroke)
            }
            "share" -> {
                canvas.drawCircle(cx - r * 0.6f, cy, r * 0.24f, fill)
                canvas.drawCircle(cx + r * 0.58f, cy - r * 0.58f, r * 0.24f, fill)
                canvas.drawCircle(cx + r * 0.58f, cy + r * 0.58f, r * 0.24f, fill)
                canvas.drawLine(cx - r * 0.45f, cy - r * 0.08f, cx + r * 0.45f, cy - r * 0.5f, stroke)
                canvas.drawLine(cx - r * 0.45f, cy + r * 0.08f, cx + r * 0.45f, cy + r * 0.5f, stroke)
            }
            "bell" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.72f, cy + r * 0.48f)
                    lineTo(cx - r * 0.55f, cy - r * 0.15f)
                    cubicTo(cx - r * 0.55f, cy - r * 0.85f, cx + r * 0.55f, cy - r * 0.85f, cx + r * 0.55f, cy - r * 0.15f)
                    lineTo(cx + r * 0.72f, cy + r * 0.48f)
                    close()
                }
                canvas.drawPath(p, fill)
                canvas.drawCircle(cx, cy + r * 0.75f, r * 0.2f, fill)
            }
            "person" -> {
                canvas.drawCircle(cx, cy - r * 0.42f, r * 0.36f, fill)
                val arc = Path().apply {
                    moveTo(cx - r * 0.78f, cy + r * 0.85f)
                    cubicTo(cx - r * 0.75f, cy + r * 0.08f, cx + r * 0.75f, cy + r * 0.08f, cx + r * 0.78f, cy + r * 0.85f)
                    close()
                }
                canvas.drawPath(arc, fill)
            }
            "group" -> {
                canvas.drawCircle(cx - r * 0.35f, cy - r * 0.38f, r * 0.28f, fill)
                canvas.drawCircle(cx + r * 0.42f, cy - r * 0.28f, r * 0.24f, fill)
                val leftArc = RectF(cx - r * 0.95f, cy + r * 0.05f, cx + r * 0.25f, cy + r * 1.15f)
                canvas.drawArc(leftArc, 180f, 180f, true, fill)
                val rightArc = RectF(cx - r * 0.05f, cy + r * 0.15f, cx + r * 0.95f, cy + r * 1.15f)
                canvas.drawArc(rightArc, 180f, 180f, true, fill)
            }
            "camera" -> {
                val body = RectF(cx - r * 0.9f, cy - r * 0.55f, cx + r * 0.9f, cy + r * 0.72f)
                canvas.drawRoundRect(body, r * 0.25f, r * 0.25f, stroke)
                val top = RectF(cx - r * 0.35f, cy - r * 0.82f, cx + r * 0.35f, cy - r * 0.52f)
                canvas.drawRoundRect(top, r * 0.12f, r * 0.12f, fill)
                canvas.drawCircle(cx, cy + r * 0.08f, r * 0.34f, stroke)
            }
            "music" -> {
                canvas.drawCircle(cx - r * 0.48f, cy + r * 0.58f, r * 0.26f, fill)
                canvas.drawCircle(cx + r * 0.48f, cy + r * 0.42f, r * 0.26f, fill)
                canvas.drawLine(cx - r * 0.26f, cy + r * 0.55f, cx - r * 0.26f, cy - r * 0.65f, stroke)
                canvas.drawLine(cx + r * 0.7f, cy + r * 0.4f, cx + r * 0.7f, cy - r * 0.82f, stroke)
                canvas.drawLine(cx - r * 0.26f, cy - r * 0.65f, cx + r * 0.7f, cy - r * 0.82f, stroke)
            }
            "play" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.52f, cy - r * 0.78f)
                    lineTo(cx + r * 0.82f, cy)
                    lineTo(cx - r * 0.52f, cy + r * 0.78f)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "headphones" -> {
                val arc = RectF(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f)
                canvas.drawArc(arc, 180f, 180f, false, stroke)
                canvas.drawRoundRect(RectF(cx - r * 0.92f, cy - r * 0.05f, cx - r * 0.52f, cy + r * 0.72f), r * 0.2f, r * 0.2f, fill)
                canvas.drawRoundRect(RectF(cx + r * 0.52f, cy - r * 0.05f, cx + r * 0.92f, cy + r * 0.72f), r * 0.2f, r * 0.2f, fill)
            }
            "mic" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.34f, cy - r * 0.88f, cx + r * 0.34f, cy + r * 0.12f), r * 0.34f, r * 0.34f, fill)
                canvas.drawArc(RectF(cx - r * 0.65f, cy - r * 0.35f, cx + r * 0.65f, cy + r * 0.52f), 0f, 180f, false, stroke)
                canvas.drawLine(cx, cy + r * 0.55f, cx, cy + r * 0.88f, stroke)
                canvas.drawLine(cx - r * 0.38f, cy + r * 0.88f, cx + r * 0.38f, cy + r * 0.88f, stroke)
            }
            "tv" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.9f, cy - r * 0.62f, cx + r * 0.9f, cy + r * 0.52f), r * 0.2f, r * 0.2f, stroke)
                canvas.drawLine(cx - r * 0.38f, cy + r * 0.82f, cx + r * 0.38f, cy + r * 0.82f, stroke)
                canvas.drawLine(cx, cy + r * 0.52f, cx, cy + r * 0.82f, stroke)
            }
            "radio" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.9f, cy - r * 0.45f, cx + r * 0.9f, cy + r * 0.72f), r * 0.2f, r * 0.2f, stroke)
                canvas.drawLine(cx - r * 0.5f, cy - r * 0.45f, cx + r * 0.45f, cy - r * 0.88f, stroke)
                canvas.drawCircle(cx - r * 0.38f, cy + r * 0.14f, r * 0.24f, fill)
                canvas.drawLine(cx + r * 0.15f, cy + r * 0.02f, cx + r * 0.6f, cy + r * 0.02f, stroke)
                canvas.drawLine(cx + r * 0.15f, cy + r * 0.3f, cx + r * 0.6f, cy + r * 0.3f, stroke)
            }
            "palette" -> {
                canvas.drawCircle(cx, cy, r * 0.82f, stroke)
                canvas.drawCircle(cx - r * 0.32f, cy - r * 0.28f, r * 0.14f, fill)
                canvas.drawCircle(cx + r * 0.24f, cy - r * 0.34f, r * 0.14f, fill)
                canvas.drawCircle(cx - r * 0.36f, cy + r * 0.22f, r * 0.14f, fill)
                canvas.drawCircle(cx + r * 0.35f, cy + r * 0.18f, r * 0.2f, fill)
            }
            "game" -> {
                val pad = RectF(cx - r * 0.92f, cy - r * 0.48f, cx + r * 0.92f, cy + r * 0.56f)
                canvas.drawRoundRect(pad, r * 0.45f, r * 0.45f, stroke)
                canvas.drawLine(cx - r * 0.55f, cy + r * 0.04f, cx - r * 0.25f, cy + r * 0.04f, stroke)
                canvas.drawLine(cx - r * 0.4f, cy - r * 0.11f, cx - r * 0.4f, cy + r * 0.19f, stroke)
                canvas.drawCircle(cx + r * 0.32f, cy - r * 0.08f, r * 0.11f, fill)
                canvas.drawCircle(cx + r * 0.54f, cy + r * 0.14f, r * 0.11f, fill)
            }
            "trophy" -> {
                val cup = Path().apply {
                    moveTo(cx - r * 0.6f, cy - r * 0.8f)
                    lineTo(cx + r * 0.6f, cy - r * 0.8f)
                    cubicTo(cx + r * 0.6f, cy + r * 0.18f, cx - r * 0.6f, cy + r * 0.18f, cx - r * 0.6f, cy - r * 0.8f)
                    close()
                }
                canvas.drawPath(cup, fill)
                canvas.drawLine(cx, cy + r * 0.08f, cx, cy + r * 0.72f, stroke)
                canvas.drawLine(cx - r * 0.45f, cy + r * 0.78f, cx + r * 0.45f, cy + r * 0.78f, stroke)
            }
            "dice" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f), r * 0.26f, r * 0.26f, stroke)
                canvas.drawCircle(cx - r * 0.32f, cy - r * 0.32f, r * 0.13f, fill)
                canvas.drawCircle(cx + r * 0.32f, cy + r * 0.32f, r * 0.13f, fill)
                canvas.drawCircle(cx, cy, r * 0.13f, fill)
            }
            "target" -> {
                canvas.drawCircle(cx, cy, r * 0.84f, stroke)
                canvas.drawCircle(cx, cy, r * 0.46f, stroke)
                canvas.drawCircle(cx, cy, r * 0.18f, fill)
            }
            "ghost" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.72f, cy + r * 0.8f)
                    lineTo(cx - r * 0.72f, cy - r * 0.12f)
                    cubicTo(cx - r * 0.72f, cy - r * 0.95f, cx + r * 0.72f, cy - r * 0.95f, cx + r * 0.72f, cy - r * 0.12f)
                    lineTo(cx + r * 0.72f, cy + r * 0.8f)
                    lineTo(cx + r * 0.36f, cy + r * 0.55f)
                    lineTo(cx, cy + r * 0.8f)
                    lineTo(cx - r * 0.36f, cy + r * 0.55f)
                    close()
                }
                canvas.drawPath(p, stroke)
                canvas.drawCircle(cx - r * 0.25f, cy - r * 0.15f, r * 0.12f, fill)
                canvas.drawCircle(cx + r * 0.25f, cy - r * 0.15f, r * 0.12f, fill)
            }
            "ticket" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.92f, cy - r * 0.55f, cx + r * 0.92f, cy + r * 0.55f), r * 0.2f, r * 0.2f, stroke)
                canvas.drawLine(cx - r * 0.18f, cy - r * 0.45f, cx - r * 0.18f, cy + r * 0.45f, stroke)
            }
            "gift" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.78f, cy - r * 0.32f, cx + r * 0.78f, cy + r * 0.82f), r * 0.16f, r * 0.16f, stroke)
                canvas.drawLine(cx, cy - r * 0.32f, cx, cy + r * 0.82f, stroke)
                canvas.drawLine(cx - r * 0.78f, cy + r * 0.15f, cx + r * 0.78f, cy + r * 0.15f, stroke)
                canvas.drawCircle(cx - r * 0.26f, cy - r * 0.54f, r * 0.22f, stroke)
                canvas.drawCircle(cx + r * 0.26f, cy - r * 0.54f, r * 0.22f, stroke)
            }
            "paw" -> {
                canvas.drawOval(RectF(cx - r * 0.48f, cy + r * 0.02f, cx + r * 0.48f, cy + r * 0.78f), fill)
                canvas.drawCircle(cx - r * 0.58f, cy - r * 0.18f, r * 0.2f, fill)
                canvas.drawCircle(cx - r * 0.2f, cy - r * 0.55f, r * 0.2f, fill)
                canvas.drawCircle(cx + r * 0.2f, cy - r * 0.55f, r * 0.2f, fill)
                canvas.drawCircle(cx + r * 0.58f, cy - r * 0.18f, r * 0.2f, fill)
            }
            "wallet" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.88f, cy - r * 0.62f, cx + r * 0.88f, cy + r * 0.68f), r * 0.24f, r * 0.24f, stroke)
                canvas.drawCircle(cx + r * 0.42f, cy + r * 0.04f, r * 0.16f, fill)
            }
            "bag" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.76f, cy - r * 0.25f, cx + r * 0.76f, cy + r * 0.85f), r * 0.2f, r * 0.2f, stroke)
                canvas.drawArc(RectF(cx - r * 0.42f, cy - r * 0.85f, cx + r * 0.42f, cy + r * 0.1f), 180f, 180f, false, stroke)
            }
            "card" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.9f, cy - r * 0.58f, cx + r * 0.9f, cy + r * 0.58f), r * 0.2f, r * 0.2f, stroke)
                canvas.drawLine(cx - r * 0.88f, cy - r * 0.16f, cx + r * 0.88f, cy - r * 0.16f, stroke)
                canvas.drawLine(cx - r * 0.55f, cy + r * 0.25f, cx - r * 0.12f, cy + r * 0.25f, stroke)
            }
            "chart" -> {
                canvas.drawLine(cx - r * 0.75f, cy + r * 0.72f, cx + r * 0.78f, cy + r * 0.72f, stroke)
                val p = Path().apply {
                    moveTo(cx - r * 0.68f, cy + r * 0.35f)
                    lineTo(cx - r * 0.2f, cy - r * 0.15f)
                    lineTo(cx + r * 0.15f, cy + r * 0.15f)
                    lineTo(cx + r * 0.72f, cy - r * 0.62f)
                }
                canvas.drawPath(p, stroke)
            }
            "coin" -> {
                canvas.drawCircle(cx, cy, r * 0.82f, stroke)
                canvas.drawCircle(cx, cy, r * 0.38f, fill)
            }
            "tag" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.75f, cy - r * 0.75f)
                    lineTo(cx + r * 0.05f, cy - r * 0.75f)
                    lineTo(cx + r * 0.82f, cy + r * 0.05f)
                    lineTo(cx + r * 0.05f, cy + r * 0.82f)
                    lineTo(cx - r * 0.75f, cy + r * 0.05f)
                    close()
                }
                canvas.drawPath(p, stroke)
                canvas.drawCircle(cx - r * 0.32f, cy - r * 0.32f, r * 0.14f, fill)
            }
            "bank" -> {
                val roof = Path().apply {
                    moveTo(cx - r * 0.88f, cy - r * 0.28f)
                    lineTo(cx, cy - r * 0.85f)
                    lineTo(cx + r * 0.88f, cy - r * 0.28f)
                    close()
                }
                canvas.drawPath(roof, fill)
                canvas.drawLine(cx - r * 0.62f, cy - r * 0.12f, cx - r * 0.62f, cy + r * 0.65f, stroke)
                canvas.drawLine(cx, cy - r * 0.12f, cx, cy + r * 0.65f, stroke)
                canvas.drawLine(cx + r * 0.62f, cy - r * 0.12f, cx + r * 0.62f, cy + r * 0.65f, stroke)
                canvas.drawLine(cx - r * 0.85f, cy + r * 0.75f, cx + r * 0.85f, cy + r * 0.75f, stroke)
            }
            "percent" -> {
                canvas.drawLine(cx - r * 0.68f, cy + r * 0.68f, cx + r * 0.68f, cy - r * 0.68f, stroke)
                canvas.drawCircle(cx - r * 0.48f, cy - r * 0.48f, r * 0.22f, stroke)
                canvas.drawCircle(cx + r * 0.48f, cy + r * 0.48f, r * 0.22f, stroke)
            }
            "settings" -> {
                canvas.drawCircle(cx, cy, r * 0.44f, stroke)
                for (i in 0 until 8) {
                    val angle = i * PI / 4.0
                    val x1 = cx + (r * 0.56f * cos(angle)).toFloat()
                    val y1 = cy + (r * 0.56f * sin(angle)).toFloat()
                    val x2 = cx + (r * 0.88f * cos(angle)).toFloat()
                    val y2 = cy + (r * 0.88f * sin(angle)).toFloat()
                    canvas.drawLine(x1, y1, x2, y2, stroke)
                }
            }
            "search" -> {
                canvas.drawCircle(cx - r * 0.18f, cy - r * 0.18f, r * 0.58f, stroke)
                canvas.drawLine(cx + r * 0.28f, cy + r * 0.28f, cx + r * 0.82f, cy + r * 0.82f, stroke)
            }
            "clock" -> {
                canvas.drawCircle(cx, cy, r * 0.84f, stroke)
                canvas.drawLine(cx, cy, cx, cy - r * 0.48f, stroke)
                canvas.drawLine(cx, cy, cx + r * 0.38f, cy + r * 0.2f, stroke)
            }
            "calendar" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.84f, cy - r * 0.62f, cx + r * 0.84f, cy + r * 0.82f), r * 0.2f, r * 0.2f, stroke)
                canvas.drawLine(cx - r * 0.82f, cy - r * 0.16f, cx + r * 0.82f, cy - r * 0.16f, stroke)
                canvas.drawLine(cx - r * 0.4f, cy - r * 0.85f, cx - r * 0.4f, cy - r * 0.48f, stroke)
                canvas.drawLine(cx + r * 0.4f, cy - r * 0.85f, cx + r * 0.4f, cy - r * 0.48f, stroke)
            }
            "folder" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.88f, cy - r * 0.62f)
                    lineTo(cx - r * 0.15f, cy - r * 0.62f)
                    lineTo(cx + r * 0.05f, cy - r * 0.35f)
                    lineTo(cx + r * 0.88f, cy - r * 0.35f)
                    lineTo(cx + r * 0.88f, cy + r * 0.68f)
                    lineTo(cx - r * 0.88f, cy + r * 0.68f)
                    close()
                }
                canvas.drawPath(p, stroke)
            }
            "lock" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.72f, cy - r * 0.15f, cx + r * 0.72f, cy + r * 0.85f), r * 0.22f, r * 0.22f, fill)
                canvas.drawArc(RectF(cx - r * 0.45f, cy - r * 0.88f, cx + r * 0.45f, cy + r * 0.15f), 180f, 180f, false, stroke)
            }
            "shield" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r * 0.92f)
                    lineTo(cx + r * 0.8f, cy - r * 0.55f)
                    lineTo(cx + r * 0.72f, cy + r * 0.18f)
                    cubicTo(cx + r * 0.65f, cy + r * 0.65f, cx + r * 0.2f, cy + r * 0.85f, cx, cy + r * 0.95f)
                    cubicTo(cx - r * 0.2f, cy + r * 0.85f, cx - r * 0.65f, cy + r * 0.65f, cx - r * 0.72f, cy + r * 0.18f)
                    lineTo(cx - r * 0.8f, cy - r * 0.55f)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "code" -> {
                val left = Path().apply {
                    moveTo(cx - r * 0.35f, cy - r * 0.52f)
                    lineTo(cx - r * 0.85f, cy)
                    lineTo(cx - r * 0.35f, cy + r * 0.52f)
                }
                val right = Path().apply {
                    moveTo(cx + r * 0.35f, cy - r * 0.52f)
                    lineTo(cx + r * 0.85f, cy)
                    lineTo(cx + r * 0.35f, cy + r * 0.52f)
                }
                canvas.drawPath(left, stroke)
                canvas.drawPath(right, stroke)
                canvas.drawLine(cx + r * 0.12f, cy - r * 0.68f, cx - r * 0.12f, cy + r * 0.68f, stroke)
            }
            "compass" -> {
                canvas.drawCircle(cx, cy, r * 0.84f, stroke)
                val needle = Path().apply {
                    moveTo(cx + r * 0.44f, cy - r * 0.44f)
                    lineTo(cx + r * 0.12f, cy + r * 0.12f)
                    lineTo(cx - r * 0.44f, cy + r * 0.44f)
                    lineTo(cx - r * 0.12f, cy - r * 0.12f)
                    close()
                }
                canvas.drawPath(needle, fill)
            }
            "pin" -> {
                val p = Path().apply {
                    moveTo(cx, cy + r * 0.92f)
                    cubicTo(cx + r * 0.75f, cy + r * 0.2f, cx + r * 0.72f, cy - r * 0.85f, cx, cy - r * 0.85f)
                    cubicTo(cx - r * 0.72f, cy - r * 0.85f, cx - r * 0.75f, cy + r * 0.2f, cx, cy + r * 0.92f)
                    close()
                }
                canvas.drawPath(p, stroke)
                canvas.drawCircle(cx, cy - r * 0.2f, r * 0.24f, fill)
            }
            "plane" -> {
                val p = Path().apply {
                    moveTo(cx + r * 0.85f, cy - r * 0.85f)
                    lineTo(cx - r * 0.88f, cy - r * 0.08f)
                    lineTo(cx - r * 0.12f, cy + r * 0.12f)
                    lineTo(cx + r * 0.08f, cy + r * 0.88f)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "car" -> {
                val body = RectF(cx - r * 0.88f, cy - r * 0.12f, cx + r * 0.88f, cy + r * 0.52f)
                canvas.drawRoundRect(body, r * 0.22f, r * 0.22f, stroke)
                val roof = Path().apply {
                    moveTo(cx - r * 0.62f, cy - r * 0.12f)
                    lineTo(cx - r * 0.35f, cy - r * 0.62f)
                    lineTo(cx + r * 0.35f, cy - r * 0.62f)
                    lineTo(cx + r * 0.62f, cy - r * 0.12f)
                }
                canvas.drawPath(roof, stroke)
                canvas.drawCircle(cx - r * 0.48f, cy + r * 0.58f, r * 0.2f, fill)
                canvas.drawCircle(cx + r * 0.48f, cy + r * 0.58f, r * 0.2f, fill)
            }
            "sun" -> {
                canvas.drawCircle(cx, cy, r * 0.44f, fill)
                for (i in 0 until 8) {
                    val angle = i * PI / 4.0
                    canvas.drawLine(
                        cx + (r * 0.64f * cos(angle)).toFloat(),
                        cy + (r * 0.64f * sin(angle)).toFloat(),
                        cx + (r * 0.92f * cos(angle)).toFloat(),
                        cy + (r * 0.92f * sin(angle)).toFloat(),
                        stroke
                    )
                }
            }
            "moon" -> {
                val p = Path().apply {
                    addArc(RectF(cx - r * 0.8f, cy - r * 0.8f, cx + r * 0.8f, cy + r * 0.8f), 40f, 260f)
                    cubicTo(cx - r * 0.1f, cy - r * 0.35f, cx - r * 0.1f, cy + r * 0.35f, cx + r * 0.61f, cy + r * 0.52f)
                    close()
                }
                canvas.drawPath(p, fill)
            }
            "cloud" -> {
                canvas.drawCircle(cx - r * 0.38f, cy + r * 0.12f, r * 0.36f, fill)
                canvas.drawCircle(cx + r * 0.35f, cy + r * 0.16f, r * 0.32f, fill)
                canvas.drawCircle(cx - r * 0.02f, cy - r * 0.16f, r * 0.44f, fill)
                canvas.drawRoundRect(RectF(cx - r * 0.72f, cy + r * 0.02f, cx + r * 0.68f, cy + r * 0.48f), r * 0.24f, r * 0.24f, fill)
            }
            "leaf" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.72f, cy + r * 0.72f)
                    cubicTo(cx - r * 0.82f, cy - r * 0.55f, cx + r * 0.15f, cy - r * 0.88f, cx + r * 0.82f, cy - r * 0.78f)
                    cubicTo(cx + r * 0.88f, cy + r * 0.15f, cx + r * 0.22f, cy + r * 0.85f, cx - r * 0.72f, cy + r * 0.72f)
                    close()
                }
                canvas.drawPath(p, stroke)
                canvas.drawLine(cx - r * 0.72f, cy + r * 0.72f, cx + r * 0.25f, cy - r * 0.25f, stroke)
            }
            "coffee" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.75f, cy - r * 0.35f, cx + r * 0.42f, cy + r * 0.68f), r * 0.22f, r * 0.22f, stroke)
                canvas.drawArc(RectF(cx + r * 0.18f, cy - r * 0.22f, cx + r * 0.84f, cy + r * 0.38f), -90f, 180f, false, stroke)
                canvas.drawLine(cx - r * 0.78f, cy + r * 0.86f, cx + r * 0.55f, cy + r * 0.86f, stroke)
            }
            "book" -> {
                canvas.drawRoundRect(RectF(cx - r * 0.78f, cy - r * 0.68f, cx + r * 0.78f, cy + r * 0.72f), r * 0.16f, r * 0.16f, stroke)
                canvas.drawLine(cx, cy - r * 0.65f, cx, cy + r * 0.7f, stroke)
            }
            "key" -> {
                canvas.drawCircle(cx - r * 0.42f, cy - r * 0.12f, r * 0.38f, stroke)
                canvas.drawLine(cx - r * 0.04f, cy - r * 0.12f, cx + r * 0.85f, cy - r * 0.12f, stroke)
                canvas.drawLine(cx + r * 0.52f, cy - r * 0.12f, cx + r * 0.52f, cy + r * 0.28f, stroke)
                canvas.drawLine(cx + r * 0.82f, cy - r * 0.12f, cx + r * 0.82f, cy + r * 0.35f, stroke)
            }
            "infinity" -> {
                canvas.drawCircle(cx - r * 0.42f, cy, r * 0.38f, stroke)
                canvas.drawCircle(cx + r * 0.42f, cy, r * 0.38f, stroke)
            }
            else -> drawStar(canvas, cx, cy, r, r * 0.45f, 5, fill)
        }
    }

    private fun drawStar(canvas: Canvas, cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int, paint: Paint) {
        val path = Path()
        val angleStep = PI / points
        var angle = -PI / 2.0
        for (i in 0 until points * 2) {
            val radius = if (i % 2 == 0) outerR else innerR
            val x = cx + (radius * cos(angle)).toFloat()
            val y = cy + (radius * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            angle += angleStep
        }
        path.close()
        canvas.drawPath(path, paint)
    }
}
