package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.DungeonId
import com.example.data.GameBalance
import com.example.game.DropKind
import com.example.game.DungeonMonster
import com.example.game.FloorDrop
import com.example.game.GameUiState
import com.example.game.MonsterKind
import com.example.ui.theme.CapeCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrystalViolet
import com.example.ui.theme.EchoCyan
import com.example.ui.theme.EchoCyanGlow
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.StarWhite
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameCanvas(
    state: GameUiState,
    onArenaTap: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeDungeon = state.activeDungeon
    // Keep Hub Courtyard locked tightly so the 4 rune-circle portals stay aligned on the stone glyphs!
    val parallaxX = if (activeDungeon == null) 0f else (0.5f - state.heroX) * 20f
    val parallaxY = if (activeDungeon == null) 0f else (0.56f - state.heroY) * 16f
    val shakeX = sin(state.animTimeSec * 65f) * state.screenShake * 13f
    val shakeY = cos(state.animTimeSec * 58f) * state.screenShake * 9f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NightIndigo)
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    if (size.width > 0 && size.height > 0) {
                        onArenaTap(
                            (pos.x / size.width.toFloat()).coerceIn(0f, 1f),
                            (pos.y / size.height.toFloat()).coerceIn(0f, 1f)
                        )
                    }
                }
            }
            .testTag("game_arena_canvas")
    ) {
        // Backdrop art
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (activeDungeon == null) 1.0f else 1.08f
                    scaleY = if (activeDungeon == null) 1.0f else 1.08f
                    translationX = parallaxX + shakeX
                    translationY = parallaxY + shakeY
                }
        ) {
            when (activeDungeon) {
                null -> Image(
                    painter = painterResource(R.drawable.img_world_forest),
                    contentDescription = stringResource(R.string.cd_world_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                DungeonId.MOSS_CRYPT -> Image(
                    painter = painterResource(R.drawable.img_world_forest),
                    contentDescription = stringResource(R.string.cd_world_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                DungeonId.EMBER_CATACOMB -> Image(
                    painter = painterResource(R.drawable.img_world_city),
                    contentDescription = stringResource(R.string.cd_world_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                DungeonId.CRYSTAL_ABYSS -> Image(
                    painter = painterResource(R.drawable.img_world_crystal),
                    contentDescription = stringResource(R.string.cd_world_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                DungeonId.SHADOW_CITADEL -> ShadowCitadelBackdrop(animTimeSec = state.animTimeSec)
            }
        }

        // Interactive World Layer
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = shakeX
                    translationY = shakeY
                }
        ) {
            val w = size.width
            val h = size.height
            val minDim = minOf(w, h)
            val heroPos = Offset(w * state.heroX, h * state.heroY)

            if (activeDungeon == null) {
                // =================== YANKI MEYDANI (PERMANENT HUB) ===================
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, NightIndigo.copy(alpha = 0.22f), NightIndigo.copy(alpha = 0.48f)),
                        center = Offset(w * 0.5f, h * 0.53f),
                        radius = minDim * 0.92f
                    ),
                    size = size
                )

                // Ambient courtyard fireflies
                for (i in 0 until 16) {
                    val seed = i * 1.83f
                    val fx = (sin(seed * 2.9f + state.animTimeSec * 0.2f) * 0.44f + 0.5f) * w
                    val fy = (cos(seed * 2.1f + state.animTimeSec * 0.16f) * 0.34f + 0.50f) * h
                    val tw = sin(state.animTimeSec * 2.5f + seed) * 0.5f + 0.5f
                    drawCircle(
                        color = Color(0xFFA7FFCE).copy(alpha = 0.22f + tw * 0.48f),
                        radius = (2f + (i % 3) * 1.2f) * density,
                        center = Offset(fx, fy)
                    )
                }

                // 4 COLORED TELEPORT PORTALS locked directly on the 4 rune symbols inside the stone circle!
                for (dungeon in DungeonId.entries) {
                    val unlocked = GameBalance.canEnterDungeon(state.progress, dungeon)
                    drawHubTeleportPortal(
                        dungeon = dungeon,
                        pos = Offset(w * dungeon.portalX, h * dungeon.portalY),
                        unlocked = unlocked,
                        timeSec = state.animTimeSec,
                        density = density
                    )
                }
            } else {
                // =================== PROGRESSIVE DUNGEON ROOM ===================
                val dColor = Color(activeDungeon.colorHex)
                val dGlow = Color(activeDungeon.glowColorHex)
                val isBossRoom = state.dungeonRoom % 3 == 0

                // Mood tint shifting slightly each room so progression is unmistakable!
                val roomHueShift = ((state.dungeonRoom - 1) % 4) * 0.06f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            NightIndigo.copy(alpha = 0.56f + roomHueShift),
                            dColor.copy(alpha = 0.14f),
                            NightIndigo.copy(alpha = 0.66f)
                        )
                    ),
                    size = size
                )

                // Procedural Stone Dungeon Room Arena Floor & Walls (shifts per roomThemeSeed!)
                drawDungeonRoomArchitecture(
                    dungeon = activeDungeon,
                    room = state.dungeonRoom,
                    seed = state.roomThemeSeed,
                    isBossRoom = isBossRoom,
                    timeSec = state.animTimeSec,
                    density = density
                )

                // Exit Gate / Next Room Portal at top of room
                drawExitGate(
                    pos = Offset(w * 0.50f, h * 0.215f),
                    unlocked = state.roomCleared,
                    color = if (state.roomCleared) CoinGold else dColor,
                    timeSec = state.animTimeSec,
                    density = density
                )

                // Subtle spotlight around hero
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, NightIndigo.copy(alpha = 0.34f)),
                        center = heroPos,
                        radius = minDim * 0.72f
                    ),
                    size = size
                )
            }

            // Tap-to-walk destination marker
            val tx = state.moveTargetX
            val ty = state.moveTargetY
            if (tx != null && ty != null) {
                val tPos = Offset(w * tx, h * ty)
                val pulse = sin(state.animTimeSec * 8f) * 0.5f + 0.5f
                drawOval(
                    color = EchoCyanGlow.copy(alpha = 0.5f + pulse * 0.3f),
                    topLeft = Offset(tPos.x - (14f + pulse * 5f) * density, tPos.y - (8f + pulse * 3f) * density),
                    size = Size((28f + pulse * 10f) * density, (16f + pulse * 6f) * density),
                    style = Stroke(width = 2f * density)
                )
            }

            // Footprints & Dash afterimages
            for (tr in state.trails) {
                val fade = (1f - tr.ageSec / tr.maxAgeSec).coerceIn(0f, 1f)
                val tp = Offset(w * tr.xNorm, h * tr.yNorm)
                if (tr.isDashGhost) {
                    drawCircle(
                        color = EchoCyanGlow.copy(alpha = fade * 0.45f),
                        radius = 18f * density * fade,
                        center = Offset(tp.x, tp.y - 22f * density)
                    )
                } else {
                    drawOval(
                        color = EchoCyan.copy(alpha = fade * 0.32f),
                        topLeft = Offset(tp.x - 6f * density, tp.y - 3f * density),
                        size = Size(12f * density, 6f * density)
                    )
                }
            }

            // Floor Drops (Coins, Energy, Health Potions, RPG Equipment Items!)
            for (drop in state.drops) {
                drawFloorDrop(drop, Offset(w * drop.xNorm, h * drop.yNorm), density, state.animTimeSec)
            }

            // Standing Echo Ring beneath hero
            val runePulse = sin(state.animTimeSec * 2.6f) * 0.5f + 0.5f
            val baseR = minDim * (0.095f + state.echoFlash * 0.02f)
            drawOval(
                color = (if (state.isInDungeon && state.resonanceCharge >= 0.99f) CoinGold else EchoCyanGlow)
                    .copy(alpha = 0.5f + runePulse * 0.25f),
                topLeft = Offset(heroPos.x - baseR, heroPos.y - baseR * 0.42f),
                size = Size(baseR * 2f, baseR * 0.84f),
                style = Stroke(width = 2.2f * density)
            )

            // Expanding Waves (Player Echoes + Enemy Boss Shockwaves!)
            for (wave in state.waves) {
                val wc = Offset(w * wave.xNorm, h * wave.yNorm)
                val rx = minDim * wave.radiusNorm
                val ry = rx * 0.74f
                val outerColor = when {
                    wave.isEnemyWave -> Color(0xFFFF3D5E)
                    wave.isResonance -> CoinGold
                    wave.superWave -> EchoCyanGlow
                    else -> EchoCyan
                }
                val innerColor = when {
                    wave.isEnemyWave -> Color(0xFFFFB0BC)
                    wave.isResonance -> Color(0xFFFFF4B8)
                    wave.superWave -> StarWhite
                    else -> EchoCyanGlow
                }
                drawOval(
                    color = outerColor.copy(alpha = wave.alpha * 0.32f),
                    topLeft = Offset(wc.x - rx, wc.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = (if (wave.isResonance) 18f else if (wave.isEnemyWave) 12f else 11f) * density)
                )
                drawOval(
                    color = innerColor.copy(alpha = wave.alpha * 0.92f),
                    topLeft = Offset(wc.x - rx, wc.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = (if (wave.isResonance) 4.2f else 2.8f) * density)
                )
            }

            // Dungeon Monsters & Bosses
            for (m in state.monsters) {
                drawDungeonMonster(m, Offset(w * m.xNorm, h * m.yNorm), density, minDim, state.animTimeSec)
            }

            // Explorer Hero
            val heroAlpha = if (state.invulnSec > 0f && ((state.animTimeSec * 14).toInt() % 2 == 0)) 0.58f else 1f
            drawExplorerHero(
                basePos = heroPos,
                scale = (minDim / 435f).coerceIn(0.8f, 1.3f),
                timeSec = state.animTimeSec,
                walkCycle = state.walkCycle,
                isMoving = state.isMoving,
                isDashing = state.dashActiveSec > 0f,
                echoFlash = state.echoFlash,
                facingX = state.heroFacingX,
                alpha = heroAlpha
            )

            // Particles
            for (p in state.particles) {
                val t = (p.life / p.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = 1f - t),
                    radius = p.sizeDp * density * (1f - t * 0.45f),
                    center = Offset(w * p.xNorm, h * p.yNorm)
                )
            }

            // Floating labels
            for (lbl in state.labels) {
                val a = (1f - lbl.ageSec / 1.15f).coerceIn(0f, 1f)
                val paint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 14f * density
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    color = android.graphics.Color.argb(
                        (a * 255).toInt(),
                        (lbl.color.red * 255).toInt(),
                        (lbl.color.green * 255).toInt(),
                        (lbl.color.blue * 255).toInt()
                    )
                    setShadowLayer(8f, 0f, 2f, android.graphics.Color.argb((a * 220).toInt(), 8, 16, 38))
                }
                drawContext.canvas.nativeCanvas.drawText(lbl.text, w * lbl.xNorm, h * lbl.yNorm, paint)
            }

            // Damage Flash
            if (state.damageFlash > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, CapeCrimson.copy(alpha = state.damageFlash * 0.48f)),
                        center = Offset(w / 2f, h / 2f),
                        radius = maxOf(w, h) * 0.68f
                    ),
                    size = size
                )
            }

            // Room warp transition curtain
            if (state.roomTransitionFlash > 0f) {
                val col = activeDungeon?.let { Color(it.colorHex) } ?: EchoCyan
                drawRect(color = col.copy(alpha = state.roomTransitionFlash * 0.55f), size = size)
            }
        }
    }
}

private fun DrawScope.drawHubTeleportPortal(
    dungeon: DungeonId,
    pos: Offset,
    unlocked: Boolean,
    timeSec: Float,
    density: Float
) {
    val main = Color(dungeon.colorHex)
    val glow = Color(dungeon.glowColorHex)
    val pulse = sin(timeSec * 3.4f + dungeon.ordinal * 1.6f) * 0.5f + 0.5f
    val rx = (28f + pulse * 4f) * density
    val ry = (16f + pulse * 2.5f) * density

    // Soft ground glow beneath rune symbol
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(main.copy(alpha = if (unlocked) 0.72f else 0.38f), Color.Transparent),
            center = pos,
            radius = rx * 1.6f
        ),
        topLeft = Offset(pos.x - rx * 1.45f, pos.y - ry * 1.45f),
        size = Size(rx * 2.9f, ry * 2.9f)
    )

    // Vertical swirling portal pillar
    val beamH = (46f + pulse * 8f) * density
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, main.copy(alpha = if (unlocked) 0.32f else 0.14f), glow.copy(alpha = if (unlocked) 0.60f else 0.25f)),
            startY = pos.y - beamH,
            endY = pos.y
        ),
        topLeft = Offset(pos.x - rx * 0.58f, pos.y - beamH),
        size = Size(rx * 1.16f, beamH)
    )

    // Swirling vortex rings
    drawOval(
        color = main.copy(alpha = 0.92f),
        topLeft = Offset(pos.x - rx, pos.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 3.2f * density)
    )
    drawOval(
        color = glow.copy(alpha = 0.85f),
        topLeft = Offset(pos.x - rx * 0.62f, pos.y - ry * 0.62f),
        size = Size(rx * 1.24f, ry * 1.24f),
        style = Stroke(width = 2.0f * density)
    )
    // Orbiting spark
    val a = timeSec * (2.6f + dungeon.ordinal * 0.35f)
    drawCircle(
        color = StarWhite,
        radius = 2.8f * density,
        center = Offset(pos.x + cos(a) * rx * 0.85f, pos.y + sin(a) * ry * 0.85f)
    )

    // Crisp floating name badge pill
    val badgeText = if (unlocked) "${dungeon.shortLabel} • Lv.${dungeon.minLevel}" else "${dungeon.shortLabel} 🔒 Lv.${dungeon.minLevel}"
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = 10.5f * density
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        color = if (unlocked) android.graphics.Color.WHITE else android.graphics.Color.argb(215, 210, 220, 240)
    }
    val textW = paint.measureText(badgeText)
    val pillW = textW + 14f * density
    val pillH = 18f * density
    val labelY = pos.y - beamH * 0.72f
    drawRoundRect(
        color = Color(0xCC0A1328),
        topLeft = Offset(pos.x - pillW / 2f, labelY - pillH / 2f),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f)
    )
    drawRoundRect(
        color = main.copy(alpha = 0.85f),
        topLeft = Offset(pos.x - pillW / 2f, labelY - pillH / 2f),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
        style = Stroke(width = 1.2f * density)
    )
    drawContext.canvas.nativeCanvas.drawText(badgeText, pos.x, labelY + 3.6f * density, paint)
}

private fun DrawScope.drawDungeonRoomArchitecture(
    dungeon: DungeonId,
    room: Int,
    seed: Int,
    isBossRoom: Boolean,
    timeSec: Float,
    density: Float
) {
    val w = size.width
    val h = size.height
    val accent = Color(dungeon.colorHex)
    val floorLeft = w * 0.07f
    val floorTop = h * 0.17f
    val floorW = w * 0.86f
    val floorH = h * 0.65f

    // Stone border perimeter
    drawRoundRect(
        color = Color(0x550B1124),
        topLeft = Offset(floorLeft, floorTop),
        size = Size(floorW, floorH),
        cornerRadius = CornerRadius(24f * density, 24f * density)
    )
    drawRoundRect(
        color = (if (isBossRoom) Color(0xFFFF5A6E) else accent).copy(alpha = 0.42f),
        topLeft = Offset(floorLeft, floorTop),
        size = Size(floorW, floorH),
        cornerRadius = CornerRadius(24f * density, 24f * density),
        style = Stroke(width = 2.6f * density)
    )

    // Progressive floor grid tiles (subtle stone variations change per room!)
    val cols = 5
    val rows = 6
    val cw = floorW / cols
    val rh = floorH / rows
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if ((r + c + seed + room) % 3 == 0) {
                drawRect(
                    color = accent.copy(alpha = 0.07f),
                    topLeft = Offset(floorLeft + c * cw + 3f * density, floorTop + r * rh + 3f * density),
                    size = Size(cw - 6f * density, rh - 6f * density)
                )
            }
        }
    }

    // Center room sigil
    val cc = Offset(w * 0.50f, h * 0.50f)
    drawCircle(
        color = (if (isBossRoom) Color(0xFFFF5A6E) else accent).copy(alpha = 0.22f),
        radius = minOf(floorW, floorH) * (if (isBossRoom) 0.26f else 0.18f),
        center = cc,
        style = Stroke(width = 2.0f * density)
    )

    // Flickering corner braziers / torches
    val flicker = sin(timeSec * 9f + room) * 0.5f + 0.5f
    val torches = listOf(
        Offset(floorLeft + 18f * density, floorTop + 26f * density),
        Offset(floorLeft + floorW - 18f * density, floorTop + 26f * density),
        Offset(floorLeft + 18f * density, floorTop + floorH - 26f * density),
        Offset(floorLeft + floorW - 18f * density, floorTop + floorH - 26f * density)
    )
    for (t in torches) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.55f + flicker * 0.2f), accent.copy(alpha = 0.25f), Color.Transparent),
                center = t,
                radius = (26f + flicker * 6f) * density
            ),
            radius = (26f + flicker * 6f) * density,
            center = t
        )
        drawCircle(Color(0xFFFFB74D), 4.8f * density, t)
    }
}

private fun DrawScope.drawExitGate(
    pos: Offset,
    unlocked: Boolean,
    color: Color,
    timeSec: Float,
    density: Float
) {
    val pulse = sin(timeSec * 4.5f) * 0.5f + 0.5f
    val rx = 38f * density
    val ry = 22f * density
    drawRoundRect(
        color = Color(0xCC0D1730),
        topLeft = Offset(pos.x - rx, pos.y - ry * 1.4f),
        size = Size(rx * 2f, ry * 2.2f),
        cornerRadius = CornerRadius(rx * 0.65f, rx * 0.65f)
    )
    drawRoundRect(
        color = if (unlocked) color else Color(0xFF475569),
        topLeft = Offset(pos.x - rx, pos.y - ry * 1.4f),
        size = Size(rx * 2f, ry * 2.2f),
        cornerRadius = CornerRadius(rx * 0.65f, rx * 0.65f),
        style = Stroke(width = (if (unlocked) 3.4f else 2f) * density)
    )
    if (unlocked) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(StarWhite, color.copy(alpha = 0.72f + pulse * 0.25f), Color.Transparent),
                center = Offset(pos.x, pos.y - ry * 0.3f),
                radius = rx * 0.95f
            ),
            topLeft = Offset(pos.x - rx * 0.78f, pos.y - ry * 1.15f),
            size = Size(rx * 1.56f, ry * 1.7f)
        )
    }
    val txt = if (unlocked) "İLERİ →" else "KİLİTLİ"
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = 10.5f * density
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        this.color = if (unlocked) android.graphics.Color.rgb(255, 240, 170) else android.graphics.Color.rgb(160, 175, 200)
    }
    drawContext.canvas.nativeCanvas.drawText(txt, pos.x, pos.y + ry * 1.15f, paint)
}

private fun DrawScope.drawDungeonMonster(
    m: DungeonMonster,
    pos: Offset,
    density: Float,
    minDim: Float,
    timeSec: Float
) {
    val bob = sin(timeSec * 4.5f + m.phase) * 4f * density
    val c = Offset(pos.x, pos.y - 10f * density + bob)
    val r = m.radiusNorm * minDim * 0.85f
    val bodyColor = if (m.hitFlashSec > 0f) StarWhite else m.color

    // Boss red telegraph circle right before shockwave!
    if (m.kind == MonsterKind.BOSS && m.telegraphSec > 0f) {
        val warn = sin(timeSec * 22f) * 0.5f + 0.5f
        drawCircle(
            color = Color(0xFFFF3D5E).copy(alpha = 0.25f + warn * 0.35f),
            radius = r * (1.8f + (1f - m.telegraphSec / 0.85f) * 1.4f),
            center = c,
            style = Stroke(width = 3.5f * density)
        )
    }

    // Aura & shadow
    drawOval(
        color = Color(0x66060D20),
        topLeft = Offset(pos.x - r * 0.9f, pos.y + 2f * density),
        size = Size(r * 1.8f, r * 0.55f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(m.accentColor.copy(alpha = 0.42f), Color.Transparent),
            center = c,
            radius = r * 1.65f
        ),
        radius = r * 1.65f,
        center = c
    )

    // Monster body
    drawCircle(bodyColor, r, c)
    drawCircle(m.accentColor, r, c, style = Stroke(width = (if (m.kind == MonsterKind.BOSS) 3.2f else 2f) * density))

    // Horns / Crown for Elite & Boss
    if (m.kind != MonsterKind.NORMAL) {
        val crown = Path().apply {
            moveTo(c.x - r * 0.55f, c.y - r * 0.65f)
            lineTo(c.x - r * 0.72f, c.y - r * 1.25f)
            lineTo(c.x - r * 0.18f, c.y - r * 0.9f)
            lineTo(c.x, c.y - r * 1.38f)
            lineTo(c.x + r * 0.18f, c.y - r * 0.9f)
            lineTo(c.x + r * 0.72f, c.y - r * 1.25f)
            lineTo(c.x + r * 0.55f, c.y - r * 0.65f)
            close()
        }
        drawPath(crown, if (m.kind == MonsterKind.BOSS) CoinGold else Color(0xFFFFD17A))
    }

    // Glowing menacing eyes
    val eyeOffX = r * 0.32f
    val eyeR = (if (m.kind == MonsterKind.BOSS) 4.4f else 2.8f) * density
    drawCircle(Color(0xFF1A081E), eyeR * 1.4f, Offset(c.x - eyeOffX, c.y - r * 0.08f))
    drawCircle(Color(0xFF1A081E), eyeR * 1.4f, Offset(c.x + eyeOffX, c.y - r * 0.08f))
    drawCircle(Color(0xFFFFEE58), eyeR * 0.75f, Offset(c.x - eyeOffX, c.y - r * 0.08f))
    drawCircle(Color(0xFFFFEE58), eyeR * 0.75f, Offset(c.x + eyeOffX, c.y - r * 0.08f))

    // HP Bar above non-boss monsters when damaged
    if (m.kind != MonsterKind.BOSS && m.hp < m.maxHp) {
        val bw = r * 1.9f
        val bh = 4.5f * density
        val frac = (m.hp.toFloat() / m.maxHp.toFloat()).coerceIn(0f, 1f)
        drawRoundRect(
            color = Color(0xCC0B132B),
            topLeft = Offset(c.x - bw / 2f, c.y - r - 12f * density),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(2f * density, 2f * density)
        )
        drawRoundRect(
            color = if (m.kind == MonsterKind.ELITE) CoinGold else Color(0xFFFF5A6E),
            topLeft = Offset(c.x - bw / 2f, c.y - r - 12f * density),
            size = Size(bw * frac, bh),
            cornerRadius = CornerRadius(2f * density, 2f * density)
        )
    }
}

private fun DrawScope.drawFloorDrop(drop: FloorDrop, pos: Offset, density: Float, timeSec: Float) {
    val bob = sin(timeSec * 4.5f + drop.pulsePhase) * 3.5f * density
    val c = Offset(pos.x, pos.y + bob)
    when (drop.kind) {
        DropKind.GOLD -> drawGoldCoin(c, 8.5f * density, 1f)
        DropKind.ENERGY -> drawCrystalGem(c, 9f * density, CrystalViolet, Color(0xFF6B2EC5), Color(0xFFE9CCFF), 1f)
        DropKind.POTION -> {
            drawCircle(ForestEmerald.copy(alpha = 0.35f), 14f * density, c)
            drawCircle(ForestEmerald, 8.5f * density, c)
            drawLine(StarWhite, Offset(c.x - 4f * density, c.y), Offset(c.x + 4f * density, c.y), strokeWidth = 2.2f * density)
            drawLine(StarWhite, Offset(c.x, c.y - 4f * density), Offset(c.x, c.y + 4f * density), strokeWidth = 2.2f * density)
        }
        DropKind.ITEM -> {
            val col = drop.item?.let { Color(it.rarity.colorHex) } ?: CoinGold
            // Tall rarity light beam!
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, col.copy(alpha = 0.55f), col.copy(alpha = 0.9f)),
                    startY = c.y - 54f * density,
                    endY = c.y
                ),
                topLeft = Offset(c.x - 7f * density, c.y - 54f * density),
                size = Size(14f * density, 54f * density)
            )
            drawCircle(col.copy(alpha = 0.45f), 16f * density, c)
            drawRoundRect(
                color = col,
                topLeft = Offset(c.x - 8f * density, c.y - 8f * density),
                size = Size(16f * density, 16f * density),
                cornerRadius = CornerRadius(4f * density, 4f * density)
            )
            drawRoundRect(
                color = StarWhite,
                topLeft = Offset(c.x - 8f * density, c.y - 8f * density),
                size = Size(16f * density, 16f * density),
                cornerRadius = CornerRadius(4f * density, 4f * density),
                style = Stroke(width = 1.6f * density)
            )
        }
    }
}

@Composable
private fun ShadowCitadelBackdrop(animTimeSec: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0A051D), Color(0xFF1F0E42), Color(0xFF150A2B), Color(0xFF080714))
            ),
            size = size
        )
        for (i in 0 until 70) {
            val sx = ((i * 73 % 100) / 100f) * w
            val sy = ((i * 41 % 100) / 100f) * h
            val tw = sin(animTimeSec * (1.2f + (i % 5) * 0.4f) + i) * 0.5f + 0.5f
            drawCircle(
                color = Color(0xFFE5B8FF).copy(alpha = 0.22f + tw * 0.55f),
                radius = (1f + (i % 3) * 0.7f) * density,
                center = Offset(sx, sy)
            )
        }
    }
}

private fun DrawScope.drawExplorerHero(
    basePos: Offset,
    scale: Float,
    timeSec: Float,
    walkCycle: Float,
    isMoving: Boolean,
    isDashing: Boolean,
    echoFlash: Float,
    facingX: Float,
    alpha: Float
) {
    val bob = if (isMoving) kotlin.math.abs(sin(walkCycle)) * -5.5f * scale else sin(timeSec * 3.1f) * 2.5f * scale
    val stride = if (isMoving) sin(walkCycle) * 7.5f * scale else 0f
    val sway = sin(timeSec * 2.6f) * 5f * scale - facingX * (if (isMoving) 16f else 4f) * scale
    val cx = basePos.x
    val footY = basePos.y + bob

    drawOval(
        color = Color(0x66060D20).copy(alpha = 0.55f * alpha),
        topLeft = Offset(cx - 22f * scale, basePos.y - 7f * scale),
        size = Size(44f * scale, 14f * scale)
    )

    val capeWave = 14f * scale + (if (isDashing) 14f else echoFlash * 8f) * scale
    val capePath = Path().apply {
        moveTo(cx - 10f * scale, footY - 46f * scale)
        lineTo(cx + 10f * scale, footY - 46f * scale)
        cubicTo(
            cx + 22f * scale + sway * 0.6f, footY - 26f * scale,
            cx + 26f * scale + sway, footY - 12f * scale,
            cx + 14f * scale + capeWave * 0.5f + sway, footY - 4f * scale
        )
        lineTo(cx + sway * 0.5f, footY - 12f * scale)
        lineTo(cx - 14f * scale + sway * 0.4f, footY - 6f * scale)
        cubicTo(
            cx - 20f * scale + sway * 0.3f, footY - 20f * scale,
            cx - 16f * scale, footY - 36f * scale,
            cx - 10f * scale, footY - 46f * scale
        )
        close()
    }
    drawPath(
        path = capePath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFF5A5A).copy(alpha = alpha), CapeCrimson.copy(alpha = alpha), Color(0xFF9E1F28).copy(alpha = alpha)),
            start = Offset(cx, footY - 48f * scale),
            end = Offset(cx + 22f * scale, footY - 4f * scale)
        )
    )

    drawRoundRect(
        color = Color(0xFF3E2723).copy(alpha = alpha),
        topLeft = Offset(cx - 10f * scale, footY - 16f * scale + stride * 0.6f),
        size = Size(8f * scale, 16f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    drawRoundRect(
        color = Color(0xFF3E2723).copy(alpha = alpha),
        topLeft = Offset(cx + 2f * scale, footY - 16f * scale - stride * 0.6f),
        size = Size(8f * scale, 16f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )

    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF3D7BD9).copy(alpha = alpha), Color(0xFF1E448A).copy(alpha = alpha)),
            startY = footY - 46f * scale,
            endY = footY - 14f * scale
        ),
        topLeft = Offset(cx - 13f * scale, footY - 44f * scale),
        size = Size(26f * scale, 30f * scale),
        cornerRadius = CornerRadius(8f * scale, 8f * scale)
    )

    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF9C5B34).copy(alpha = alpha), Color(0xFF5F3219).copy(alpha = alpha)),
            startY = footY - 42f * scale,
            endY = footY - 18f * scale
        ),
        topLeft = Offset(cx - 11f * scale, footY - 42f * scale),
        size = Size(22f * scale, 22f * scale),
        cornerRadius = CornerRadius(6f * scale, 6f * scale)
    )
    drawRect(
        color = CoinGold.copy(alpha = alpha),
        topLeft = Offset(cx - 3f * scale, footY - 33f * scale),
        size = Size(6f * scale, 5f * scale)
    )

    drawRoundRect(
        color = CapeCrimson.copy(alpha = alpha),
        topLeft = Offset(cx - 14f * scale, footY - 49f * scale),
        size = Size(28f * scale, 8f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )

    val side = if (facingX < -0.15f) -1f else 1f
    val staffX = cx + 19f * scale * side
    drawLine(
        color = Color(0xFF7D4927).copy(alpha = alpha),
        start = Offset(staffX, footY - 4f * scale),
        end = Offset(staffX + 3f * scale * side, footY - 62f * scale),
        strokeWidth = 3.6f * scale
    )
    val orbPos = Offset(staffX + 3.5f * scale * side, footY - 66f * scale)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(EchoCyanGlow.copy(alpha = (0.85f + echoFlash * 0.15f) * alpha), EchoCyan.copy(alpha = 0.25f * alpha), Color.Transparent),
            center = orbPos,
            radius = (11f + echoFlash * 10f) * scale
        ),
        radius = (11f + echoFlash * 10f) * scale,
        center = orbPos
    )
    drawCircle(StarWhite.copy(alpha = alpha), (3.8f + echoFlash * 1.6f) * scale, orbPos)

    val headCenter = Offset(cx, footY - 60f * scale)
    drawCircle(Color(0xFFF6C7A3).copy(alpha = alpha), 13f * scale, headCenter)
    val hairPath = Path().apply {
        moveTo(headCenter.x - 15f * scale, headCenter.y + 3f * scale)
        cubicTo(
            headCenter.x - 20f * scale, headCenter.y - 14f * scale,
            headCenter.x - 6f * scale, headCenter.y - 22f * scale,
            headCenter.x + 2f * scale, headCenter.y - 19f * scale
        )
        lineTo(headCenter.x + 8f * scale, headCenter.y - 22f * scale)
        lineTo(headCenter.x + 12f * scale, headCenter.y - 16f * scale)
        cubicTo(
            headCenter.x + 20f * scale, headCenter.y - 12f * scale,
            headCenter.x + 18f * scale, headCenter.y + 2f * scale,
            headCenter.x + 13f * scale, headCenter.y + 6f * scale
        )
        lineTo(headCenter.x - 12f * scale, headCenter.y + 6f * scale)
        close()
    }
    drawPath(
        path = hairPath,
        brush = Brush.verticalGradient(
            listOf(Color(0xFF7B4A2E).copy(alpha = alpha), Color(0xFF3E2212).copy(alpha = alpha)),
            startY = headCenter.y - 22f * scale,
            endY = headCenter.y + 6f * scale
        )
    )
}
