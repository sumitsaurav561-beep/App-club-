package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.util.Base64
import com.example.model.AppCustomization
import com.example.model.IconFrame
import com.example.model.IconPack
import com.example.model.IconShape
import com.example.model.IconSourceType
import java.io.ByteArrayOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object IconBitmapRenderer {

    fun render(
        customization: AppCustomization,
        originalAppIcon: Bitmap?,
        sizePx: Int = 256
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val size = sizePx.toFloat()
        val inset = size * 0.06f
        val rect = RectF(inset, inset, size - inset, size - inset)
        val shape = IconShape.fromId(customization.shapeId)
        val frame = IconFrame.fromId(customization.frameId)
        val pack = IconPack.fromId(customization.packId)
        val sourceType = IconSourceType.fromId(customization.sourceType)

        val clipPath = buildShapePath(shape, rect)

        // Outer neon ambient glow behind shape if Neon Glow frame selected
        if (frame == IconFrame.NEON_GLOW) {
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = size * 0.048f
                color = adjustAlpha(customization.bgEndColor.toInt(), 110)
            }
            canvas.drawPath(clipPath, glowPaint)
        }

        // Clip interior of shape
        canvas.save()
        canvas.clipPath(clipPath)

        // 1. Base Gradient Background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                customization.bgStartColor.toInt(),
                customization.bgEndColor.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, bgPaint)

        // 2. Pack-specific artistic surface finish
        drawPackFinish(canvas, pack, rect, customization)

        // 3. Foreground Content
        val scale = customization.iconScale.toFloat().coerceIn(0.4f, 1.2f)
        when (sourceType) {
            IconSourceType.PHOTO -> {
                val photoBitmap = decodeBase64Bitmap(customization.photoBase64)
                if (photoBitmap != null) {
                    drawCenterCroppedBitmap(canvas, photoBitmap, rect)
                } else {
                    drawMonogram(canvas, customization.customLabel.take(2).uppercase(), rect, customization.foregroundTint.toInt(), scale)
                }
            }
            IconSourceType.ORIGINAL -> {
                if (originalAppIcon != null) {
                    val fgSize = rect.width() * 0.72f * scale
                    val fgLeft = rect.centerX() - fgSize / 2f
                    val fgTop = rect.centerY() - fgSize / 2f
                    val dst = RectF(fgLeft, fgTop, fgLeft + fgSize, fgTop + fgSize)
                    val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                        val tint = customization.foregroundTint
                        if (tint != 0L) {
                            colorFilter = PorterDuffColorFilter(tint.toInt(), PorterDuff.Mode.SRC_IN)
                        }
                    }
                    canvas.drawBitmap(originalAppIcon, null, dst, iconPaint)
                } else {
                    drawMonogram(canvas, customization.customLabel.take(2).uppercase(), rect, effectiveTint(customization), scale)
                }
            }
            IconSourceType.GLYPH -> {
                val fgSize = rect.width() * 0.66f * scale
                val fgBounds = RectF(
                    rect.centerX() - fgSize / 2f,
                    rect.centerY() - fgSize / 2f,
                    rect.centerX() + fgSize / 2f,
                    rect.centerY() + fgSize / 2f
                )
                val glyphId = customization.glyphId.ifBlank { "spark" }
                GlyphPathDrawer.drawGlyph(canvas, glyphId, fgBounds, effectiveTint(customization))
            }
            IconSourceType.MONOGRAM -> {
                val text = customization.monogramText
                    .ifBlank { customization.customLabel.take(2) }
                    .uppercase()
                    .take(3)
                drawMonogram(canvas, text, rect, effectiveTint(customization), scale)
            }
        }

        // Subtle glass specular highlight over photo/foreground when Crystal Glass pack
        if (pack == IconPack.GLASS) {
            val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    rect.left, rect.top, rect.centerX(), rect.centerY(),
                    Color.argb(95, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(RectF(rect.left, rect.top, rect.right, rect.centerY() + rect.height() * 0.08f), sheen)
        }

        canvas.restore()

        // 4. Decorative Frame Overlay
        drawFrame(canvas, shape, frame, rect, size, customization)

        return bitmap
    }

    private fun effectiveTint(customization: AppCustomization): Int =
        if (customization.foregroundTint == 0L) Color.WHITE else customization.foregroundTint.toInt()

    private fun drawPackFinish(canvas: Canvas, pack: IconPack, rect: RectF, c: AppCustomization) {
        when (pack) {
            IconPack.NEON -> {
                val radial = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        rect.centerX(), rect.centerY(), rect.width() * 0.55f,
                        adjustAlpha(c.bgEndColor.toInt(), 90),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(rect, radial)
            }
            IconPack.GOLD -> {
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        intArrayOf(
                            Color.argb(40, 255, 240, 180),
                            Color.argb(12, 255, 215, 100),
                            Color.argb(65, 255, 245, 200),
                            Color.argb(0, 255, 215, 100)
                        ),
                        floatArrayOf(0f, 0.35f, 0.65f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(rect, sheen)
            }
            IconPack.RETRO -> {
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(28, 0, 0, 0)
                    strokeWidth = rect.height() * 0.018f
                }
                var y = rect.top + rect.height() * 0.08f
                while (y < rect.bottom) {
                    canvas.drawLine(rect.left, y, rect.right, y, linePaint)
                    y += rect.height() * 0.085f
                }
            }
            IconPack.GLASS -> {
                val orb = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        rect.left + rect.width() * 0.25f,
                        rect.top + rect.height() * 0.2f,
                        rect.width() * 0.65f,
                        Color.argb(105, 255, 255, 255),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(rect, orb)
            }
            else -> Unit
        }
    }

    private fun drawFrame(
        canvas: Canvas,
        shape: IconShape,
        frame: IconFrame,
        rect: RectF,
        size: Float,
        c: AppCustomization
    ) {
        if (frame == IconFrame.NONE) return
        val strokeW = size * 0.032f
        val innerRect = RectF(
            rect.left + strokeW * 0.5f,
            rect.top + strokeW * 0.5f,
            rect.right - strokeW * 0.5f,
            rect.bottom - strokeW * 0.5f
        )
        val path = buildShapePath(shape, innerRect)

        when (frame) {
            IconFrame.NEON_GLOW -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 1.15f
                    color = if (c.foregroundTint != 0L) c.foregroundTint.toInt() else Color.CYAN
                }
                canvas.drawPath(path, p)
            }
            IconFrame.DOUBLE_RING -> {
                val outer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 0.85f
                    color = Color.argb(220, 255, 255, 255)
                }
                canvas.drawPath(path, outer)
                val secondInset = strokeW * 2.1f
                val inner2 = RectF(
                    innerRect.left + secondInset,
                    innerRect.top + secondInset,
                    innerRect.right - secondInset,
                    innerRect.bottom - secondInset
                )
                val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 0.55f
                    color = Color.argb(150, 255, 255, 255)
                }
                canvas.drawPath(buildShapePath(shape, inner2), innerPaint)
            }
            IconFrame.GOLD_TRIM -> {
                val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 1.35f
                    shader = LinearGradient(
                        innerRect.left, innerRect.top, innerRect.right, innerRect.bottom,
                        intArrayOf(0xFFFFF1B8.toInt(), 0xFFD4AF37.toInt(), 0xFFFFE082.toInt(), 0xFF9E7415.toInt()),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawPath(path, gold)
            }
            IconFrame.GLASS_BEVEL -> {
                val bevel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 1.15f
                    shader = LinearGradient(
                        innerRect.left, innerRect.top, innerRect.right, innerRect.bottom,
                        Color.argb(220, 255, 255, 255),
                        Color.argb(70, 255, 255, 255),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawPath(path, bevel)
            }
            IconFrame.RETRO_PIXEL -> {
                val pixel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 1.4f
                    color = Color.argb(235, 255, 245, 190)
                }
                canvas.drawPath(path, pixel)
                val innerInset = strokeW * 1.6f
                val inner2 = RectF(
                    innerRect.left + innerInset,
                    innerRect.top + innerInset,
                    innerRect.right - innerInset,
                    innerRect.bottom - innerInset
                )
                val darkBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 0.7f
                    color = Color.argb(190, 20, 12, 40)
                }
                canvas.drawPath(buildShapePath(shape, inner2), darkBorder)
            }
            IconFrame.DASHED -> {
                val dash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 0.95f
                    color = Color.argb(215, 255, 255, 255)
                    pathEffect = DashPathEffect(floatArrayOf(size * 0.06f, size * 0.04f), 0f)
                }
                canvas.drawPath(path, dash)
            }
            IconFrame.NONE -> Unit
        }
    }

    private fun drawMonogram(canvas: Canvas, text: String, rect: RectF, colorInt: Int, scale: Float) {
        val label = text.ifBlank { "IC" }
        val textSizeFactor = when (label.length) {
            1 -> 0.52f
            2 -> 0.42f
            else -> 0.32f
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorInt
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = rect.width() * textSizeFactor * scale
        }
        val fm = paint.fontMetrics
        val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
        canvas.drawText(label, rect.centerX(), baseline, paint)
    }

    private fun drawCenterCroppedBitmap(canvas: Canvas, source: Bitmap, dst: RectF) {
        val srcW = source.width
        val srcH = source.height
        val side = min(srcW, srcH)
        val left = (srcW - side) / 2
        val top = (srcH - side) / 2
        val srcRect = Rect(left, top, left + side, top + side)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, srcRect, dst, paint)
    }

    fun buildShapePath(shape: IconShape, rect: RectF): Path {
        val path = Path()
        val w = rect.width()
        val h = rect.height()
        val cx = rect.centerX()
        val cy = rect.centerY()

        when (shape) {
            IconShape.SQUIRCLE -> {
                val r = w * 0.30f
                path.addRoundRect(rect, r, r, Path.Direction.CW)
            }
            IconShape.CIRCLE -> {
                path.addOval(rect, Path.Direction.CW)
            }
            IconShape.ROUNDED -> {
                val r = w * 0.17f
                path.addRoundRect(rect, r, r, Path.Direction.CW)
            }
            IconShape.HEXAGON -> {
                val radius = min(w, h) * 0.5f
                for (i in 0 until 6) {
                    val angle = (PI / 3.0 * i) - PI / 2.0
                    val x = cx + (radius * cos(angle)).toFloat()
                    val y = cy + (radius * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            IconShape.TEARDROP -> {
                val radii = floatArrayOf(
                    w * 0.5f, h * 0.5f,
                    w * 0.5f, h * 0.5f,
                    w * 0.14f, h * 0.14f,
                    w * 0.5f, h * 0.5f
                )
                path.addRoundRect(rect, radii, Path.Direction.CW)
            }
            IconShape.DIAMOND -> {
                path.moveTo(cx, rect.top)
                path.lineTo(rect.right, cy)
                path.lineTo(cx, rect.bottom)
                path.lineTo(rect.left, cy)
                path.close()
            }
            IconShape.SHIELD -> {
                path.moveTo(cx, rect.top)
                path.lineTo(rect.right, rect.top + h * 0.22f)
                path.lineTo(rect.right - w * 0.06f, rect.top + h * 0.62f)
                path.cubicTo(
                    rect.right - w * 0.12f, rect.bottom - h * 0.12f,
                    cx + w * 0.15f, rect.bottom - h * 0.02f,
                    cx, rect.bottom
                )
                path.cubicTo(
                    cx - w * 0.15f, rect.bottom - h * 0.02f,
                    rect.left + w * 0.12f, rect.bottom - h * 0.12f,
                    rect.left + w * 0.06f, rect.top + h * 0.62f
                )
                path.lineTo(rect.left, rect.top + h * 0.22f)
                path.close()
            }
        }
        return path
    }

    fun decodeBase64Bitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    fun encodeUriToPhotoBase64(context: Context, uri: Uri): String? {
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val decoded = input.use { BitmapFactory.decodeStream(it) } ?: return null
            val side = min(decoded.width, decoded.height)
            val cropped = Bitmap.createBitmap(
                decoded,
                (decoded.width - side) / 2,
                (decoded.height - side) / 2,
                side,
                side
            )
            val scaled = Bitmap.createScaledBitmap(cropped, 144, 144, true)
            if (cropped !== decoded && cropped !== scaled) cropped.recycle()
            if (decoded !== scaled) decoded.recycle()

            val out = ByteArrayOutputStream()
            var quality = 82
            var encoded = ""
            while (quality >= 40) {
                out.reset()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (encoded.length <= 55000) break
                quality -= 12
            }
            scaled.recycle()
            encoded.takeIf { it.isNotBlank() && it.length <= 58000 }
        } catch (_: Exception) {
            null
        }
    }

    private fun adjustAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
