package com.example.suterazisi.ui.main

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ── Renk paleti ────────────────────────────────────────────────
private val WoodLight   = Color(0xFFB5843A)
private val WoodDark    = Color(0xFF6B4C1E)
private val WoodMid     = Color(0xFF8B6128)
private val WoodHighlight = Color(0xFFD4A855)

private val FluidAmber  = Color(0xFFE8A020)
private val FluidDeep   = Color(0xFFA05800)
private val FluidLight  = Color(0xFFFFC84A)

private val GlassTop    = Color(0x99FFFFFF)
private val GlassBottom = Color(0x22FFFFFF)
private val GlassBorder = Color(0x66FFFFFF)

private val BubbleWhite = Color(0xF0FFFFFF)
private val BubbleGlowAmber = Color(0x55FFD070)

private val MetalLight  = Color(0xFFD0D4D8)
private val MetalDark   = Color(0xFF6C7278)
private val MarkColor   = Color(0xFF2A1A00)

/**
 * Gerçek su terazisi görünümü.
 * Yatay cam tüp, ahşap/metal çerçeve, amber sıvı ve yüzen kabarcık.
 *
 * @param tiltX  Yatay eğim (-1..1)
 * @param isLevel Düzgün mü?
 */
@Composable
fun RealLevelCanvas(
    tiltX: Float,
    isLevel: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = 340.dp,
    height: Dp = 200.dp,
) {
    // Kabarcık smooth animasyonu — gerçek fizik hissi için bouncy spring
    val animX by animateFloatAsState(
        targetValue = tiltX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "realBubbleX",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(width, height),
    ) {
        // Glow blur katmanı
        Canvas(
            modifier = Modifier
                .size(width, height)
                .blur(18.dp),
        ) {
            val tubeRect = calcTubeRect(size.width, size.height)
            drawRoundRect(
                color = if (isLevel) Color(0x3300E5A0) else Color(0x33FFD070),
                topLeft = tubeRect.topLeft,
                size = tubeRect.size,
                cornerRadius = CornerRadius(tubeRect.height / 2f),
            )
        }

        Canvas(modifier = Modifier.size(width, height)) {
            val w = size.width
            val h = size.height

            // ── 1. Ahşap çerçeve (arka plan dikdörtgeni) ──────────
            drawWoodFrame(w, h)

            // ── 2. Metal vida detayları ────────────────────────────
            drawScrews(w, h)

            // ── 3. Tüp (cam + sıvı + kabarcık) ────────────────────
            val tubeRect = calcTubeRect(w, h)
            drawGlassTube(tubeRect, animX, isLevel)

            // ── 4. Tüp üzerinde ölçek çizgileri ───────────────────
            drawTubeMarks(tubeRect)

            // ── 5. Üst cam yansıma şeridi ─────────────────────────
            drawGlassReflection(tubeRect)
        }
    }
}

/** Tüp dikdörtgeni: ekranın ortasında yatay kapsül */
private fun calcTubeRect(w: Float, h: Float): Rect {
    val tubeH = h * 0.38f
    val tubeW = w * 0.80f
    val left  = (w - tubeW) / 2f
    val top   = (h - tubeH) / 2f
    return Rect(left, top, left + tubeW, top + tubeH)
}

// ── Yardımcı çizim fonksiyonları ───────────────────────────────

private fun DrawScope.drawWoodFrame(w: Float, h: Float) {
    // Arka plan ahşap gradyanı
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(WoodLight, WoodDark, WoodMid, WoodLight),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        ),
        cornerRadius = CornerRadius(24f),
        size = Size(w, h),
    )
    // İnce highlight şeridi (üst kenar)
    drawRoundRect(
        color = WoodHighlight.copy(alpha = 0.35f),
        topLeft = Offset(4f, 4f),
        size = Size(w - 8f, h * 0.18f),
        cornerRadius = CornerRadius(20f),
    )
    // Dış çerçeve çizgisi
    drawRoundRect(
        color = WoodDark.copy(alpha = 0.8f),
        cornerRadius = CornerRadius(24f),
        size = Size(w, h),
        style = Stroke(width = 3f),
    )
    // Ahşap doku çizgileri (ince yatay)
    for (i in 1..5) {
        val y = h * i / 6f
        drawLine(
            color = WoodDark.copy(alpha = 0.10f),
            start = Offset(12f, y),
            end = Offset(w - 12f, y),
            strokeWidth = 1f,
        )
    }
}

private fun DrawScope.drawScrews(w: Float, h: Float) {
    val positions = listOf(
        Offset(22f, 22f), Offset(w - 22f, 22f),
        Offset(22f, h - 22f), Offset(w - 22f, h - 22f),
    )
    for (pos in positions) {
        // Vida başı
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(MetalLight, MetalDark),
                center = pos,
                radius = 9f,
            ),
            radius = 9f,
            center = pos,
        )
        // Vida çentiği
        drawLine(
            color = MetalDark.copy(alpha = 0.6f),
            start = Offset(pos.x - 5f, pos.y),
            end = Offset(pos.x + 5f, pos.y),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = MetalDark.copy(alpha = 0.6f),
            start = Offset(pos.x, pos.y - 5f),
            end = Offset(pos.x, pos.y + 5f),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawGlassTube(tube: Rect, tiltX: Float, isLevel: Boolean) {
    val r = tube.height / 2f
    val tubePath = Path().apply {
        addRoundRect(
            RoundRect(
                left = tube.left, top = tube.top,
                right = tube.right, bottom = tube.bottom,
                cornerRadius = CornerRadius(r),
            ),
        )
    }

    clipPath(tubePath) {
        // Amber sıvı dolgu
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(FluidLight, FluidAmber, FluidDeep),
                startY = tube.top,
                endY = tube.bottom,
            ),
            topLeft = tube.topLeft,
            size = tube.size,
        )

        // Sıvı içinde hafif dalgalanma efekti (yatay degrade)
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    FluidLight.copy(alpha = 0.15f),
                    Color.Transparent,
                ),
                startX = tube.left,
                endX = tube.right,
            ),
            topLeft = tube.topLeft,
            size = tube.size,
        )

        // Kabarcık konumu
        val bubbleR = r * 0.52f
        val maxOffset = (tube.width / 2f) - bubbleR - 8f
        val bubbleX = tube.center.x + tiltX * maxOffset
        val bubbleY = tube.center.y

        // Kabarcık glow
        drawCircle(
            color = BubbleGlowAmber.copy(alpha = if (isLevel) 0.0f else 0.5f),
            radius = bubbleR * 1.8f,
            center = Offset(bubbleX, bubbleY),
        )

        // Kabarcık gövdesi
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BubbleWhite.copy(alpha = 0.95f),
                    BubbleWhite.copy(alpha = 0.55f),
                    Color.Transparent,
                ),
                center = Offset(bubbleX - bubbleR * 0.25f, bubbleY - bubbleR * 0.3f),
                radius = bubbleR,
            ),
            radius = bubbleR,
            center = Offset(bubbleX, bubbleY),
        )

        // Kabarcık üst highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.7f),
            radius = bubbleR * 0.28f,
            center = Offset(bubbleX - bubbleR * 0.2f, bubbleY - bubbleR * 0.3f),
        )

        // Kabarcık dış çizgisi
        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = bubbleR,
            center = Offset(bubbleX, bubbleY),
            style = Stroke(width = 1.5f),
        )
    }

    // Tüp dış çerçevesi
    drawRoundRect(
        color = GlassBorder,
        topLeft = tube.topLeft,
        size = tube.size,
        cornerRadius = CornerRadius(r),
        style = Stroke(width = 2f),
    )
}

private fun DrawScope.drawTubeMarks(tube: Rect) {
    val cx = tube.center.x
    val markPositions = listOf(0f, 0.15f, 0.30f, -0.15f, -0.30f)
    for (offset in markPositions) {
        val x = cx + offset * tube.width
        val isCentre = offset == 0f
        val markH = if (isCentre) tube.height * 0.85f else tube.height * 0.45f
        val markTop = tube.center.y - markH / 2f
        drawLine(
            color = if (isCentre) MarkColor.copy(alpha = 0.7f) else MarkColor.copy(alpha = 0.35f),
            start = Offset(x, markTop),
            end = Offset(x, markTop + markH),
            strokeWidth = if (isCentre) 2.5f else 1.5f,
            cap = StrokeCap.Round,
        )
    }
    // Merkez çift çizgi (klasik terazi görünümü)
    val gap = 6f
    val mH = tube.height * 0.6f
    val mTop = tube.center.y - mH / 2f
    drawLine(
        color = MarkColor.copy(alpha = 0.55f),
        start = Offset(cx - gap, mTop),
        end = Offset(cx - gap, mTop + mH),
        strokeWidth = 1.5f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = MarkColor.copy(alpha = 0.55f),
        start = Offset(cx + gap, mTop),
        end = Offset(cx + gap, mTop + mH),
        strokeWidth = 1.5f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawGlassReflection(tube: Rect) {
    val r = tube.height / 2f
    val reflectPath = Path().apply {
        addRoundRect(
            RoundRect(
                left = tube.left + 10f,
                top = tube.top + 6f,
                right = tube.right - 10f,
                bottom = tube.top + tube.height * 0.38f,
                cornerRadius = CornerRadius(r),
            ),
        )
    }
    drawPath(
        path = reflectPath,
        brush = Brush.verticalGradient(
            colors = listOf(GlassTop, GlassBottom),
            startY = tube.top,
            endY = tube.top + tube.height * 0.38f,
        ),
    )
}
