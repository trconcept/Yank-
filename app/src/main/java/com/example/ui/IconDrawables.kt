package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.NodeType
import com.example.ui.theme.AmberShardColor
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CrystalPurpleDeep
import com.example.ui.theme.CrystalViolet
import com.example.ui.theme.EchoBlueDeep
import com.example.ui.theme.EchoCyan
import com.example.ui.theme.EchoCyanGlow
import com.example.ui.theme.StarWhite

@Composable
fun ResourceIconCanvas(
    type: NodeType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (type) {
            NodeType.COIN -> drawGoldCoin(center, size.minDimension * 0.44f)
            NodeType.ENERGY_CRYSTAL -> drawCrystalGem(
                center, size.minDimension * 0.45f,
                CrystalViolet, CrystalPurpleDeep, Color(0xFFE7C2FF)
            )
            NodeType.BLUE_SHARD -> drawCrystalGem(
                center, size.minDimension * 0.45f,
                EchoCyan, EchoBlueDeep, EchoCyanGlow
            )
            NodeType.AMBER_SHARD -> drawCrystalGem(
                center, size.minDimension * 0.45f,
                AmberShardColor, Color(0xFFB34700), Color(0xFFFFD580)
            )
            NodeType.CHEST -> drawTreasureChest(center, size.minDimension * 0.86f)
            NodeType.RUNE_STONE -> drawRuneStone(center, size.minDimension * 0.82f)
        }
    }
}

fun DrawScope.drawGoldCoin(center: Offset, radius: Float, alpha: Float = 1f) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFEA8A).copy(alpha = alpha), CoinGold.copy(alpha = alpha), CoinGoldDeep.copy(alpha = alpha)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color(0xFFFFF3B8).copy(alpha = alpha * 0.85f),
        radius = radius * 0.72f,
        center = center,
        style = Stroke(width = radius * 0.14f)
    )
    // Inner star/diamond gleam
    val s = radius * 0.36f
    val path = Path().apply {
        moveTo(center.x, center.y - s)
        lineTo(center.x + s * 0.32f, center.y - s * 0.32f)
        lineTo(center.x + s, center.y)
        lineTo(center.x + s * 0.32f, center.y + s * 0.32f)
        lineTo(center.x, center.y + s)
        lineTo(center.x - s * 0.32f, center.y + s * 0.32f)
        lineTo(center.x - s, center.y)
        lineTo(center.x - s * 0.32f, center.y - s * 0.32f)
        close()
    }
    drawPath(path, Color(0xFFFFF7D1).copy(alpha = alpha))
}

fun DrawScope.drawCrystalGem(
    center: Offset,
    radius: Float,
    midColor: Color,
    darkColor: Color,
    highlightColor: Color,
    alpha: Float = 1f
) {
    val w = radius * 0.72f
    val h = radius * 1.08f
    val outer = Path().apply {
        moveTo(center.x, center.y - h)
        lineTo(center.x + w, center.y - h * 0.22f)
        lineTo(center.x + w * 0.72f, center.y + h * 0.56f)
        lineTo(center.x, center.y + h)
        lineTo(center.x - w * 0.72f, center.y + h * 0.56f)
        lineTo(center.x - w, center.y - h * 0.22f)
        close()
    }
    drawPath(
        path = outer,
        brush = Brush.linearGradient(
            colors = listOf(highlightColor.copy(alpha = alpha), midColor.copy(alpha = alpha), darkColor.copy(alpha = alpha)),
            start = Offset(center.x - w, center.y - h),
            end = Offset(center.x + w, center.y + h)
        )
    )
    // Left bright facet
    val leftFacet = Path().apply {
        moveTo(center.x, center.y - h)
        lineTo(center.x, center.y + h)
        lineTo(center.x - w * 0.72f, center.y + h * 0.56f)
        lineTo(center.x - w, center.y - h * 0.22f)
        close()
    }
    drawPath(leftFacet, highlightColor.copy(alpha = alpha * 0.34f))
    // Specular edge
    val topFacet = Path().apply {
        moveTo(center.x, center.y - h)
        lineTo(center.x + w * 0.42f, center.y - h * 0.14f)
        lineTo(center.x, center.y + h * 0.16f)
        lineTo(center.x - w * 0.42f, center.y - h * 0.14f)
        close()
    }
    drawPath(topFacet, StarWhite.copy(alpha = alpha * 0.55f))
    drawPath(outer, StarWhite.copy(alpha = alpha * 0.65f), style = Stroke(width = (radius * 0.08f).coerceAtLeast(1.2f)))
}

fun DrawScope.drawTreasureChest(center: Offset, boxSize: Float, alpha: Float = 1f) {
    val w = boxSize * 0.88f
    val h = boxSize * 0.72f
    val left = center.x - w / 2f
    val top = center.y - h / 2f
    // Glow beneath
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(CoinGold.copy(alpha = 0.45f * alpha), Color.Transparent),
            center = center,
            radius = boxSize * 0.65f
        ),
        radius = boxSize * 0.65f,
        center = center
    )
    // Base body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFA0522D).copy(alpha = alpha), Color(0xFF5D2A10).copy(alpha = alpha)),
            startY = top,
            endY = top + h
        ),
        topLeft = Offset(left, top + h * 0.12f),
        size = Size(w, h * 0.88f),
        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
    )
    // Lid highlight
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFC46D35).copy(alpha = alpha), Color(0xFF7A3A18).copy(alpha = alpha)),
            startY = top,
            endY = top + h * 0.48f
        ),
        topLeft = Offset(left - w * 0.03f, top),
        size = Size(w * 1.06f, h * 0.46f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
    )
    // Gold straps
    val strapW = w * 0.13f
    drawRect(CoinGold.copy(alpha = alpha), Offset(left + w * 0.16f, top), Size(strapW, h))
    drawRect(CoinGold.copy(alpha = alpha), Offset(left + w * 0.71f, top), Size(strapW, h))
    // Outer trim
    drawRoundRect(
        color = CoinGold.copy(alpha = alpha * 0.9f),
        topLeft = Offset(left, top + h * 0.42f),
        size = Size(w, h * 0.1f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    // Clasp
    drawRoundRect(
        color = Color(0xFFFFEE9C).copy(alpha = alpha),
        topLeft = Offset(center.x - w * 0.11f, center.y - h * 0.12f),
        size = Size(w * 0.22f, h * 0.24f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}

fun DrawScope.drawRuneStone(center: Offset, boxSize: Float, alpha: Float = 1f) {
    val w = boxSize * 0.68f
    val h = boxSize * 0.92f
    val path = Path().apply {
        moveTo(center.x, center.y - h * 0.5f)
        lineTo(center.x + w * 0.48f, center.y - h * 0.24f)
        lineTo(center.x + w * 0.42f, center.y + h * 0.44f)
        lineTo(center.x, center.y + h * 0.52f)
        lineTo(center.x - w * 0.42f, center.y + h * 0.44f)
        lineTo(center.x - w * 0.48f, center.y - h * 0.24f)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF4F4680).copy(alpha = alpha), Color(0xFF221F3E).copy(alpha = alpha)),
            startY = center.y - h * 0.5f,
            endY = center.y + h * 0.5f
        )
    )
    drawPath(path, CrystalViolet.copy(alpha = alpha * 0.85f), style = Stroke(width = (boxSize * 0.055f).coerceAtLeast(1.5f)))
    // Glowing rune symbol inside
    drawCircle(
        color = Color(0xFFE1B8FF).copy(alpha = alpha),
        radius = boxSize * 0.16f,
        center = Offset(center.x, center.y - h * 0.04f),
        style = Stroke(width = (boxSize * 0.055f).coerceAtLeast(1.5f))
    )
    drawLine(
        color = EchoCyanGlow.copy(alpha = alpha),
        start = Offset(center.x, center.y - h * 0.28f),
        end = Offset(center.x, center.y + h * 0.22f),
        strokeWidth = (boxSize * 0.05f).coerceAtLeast(1.5f)
    )
}
