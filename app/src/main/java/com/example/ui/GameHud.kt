package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameBalance
import com.example.data.NodeType
import com.example.game.ActiveOverlay
import com.example.game.GameUiState
import com.example.ui.theme.CapeCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrystalViolet
import com.example.ui.theme.EchoBlueDeep
import com.example.ui.theme.EchoCyan
import com.example.ui.theme.EchoCyanGlow
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.StarWhite
import com.example.ui.theme.SurfaceTwilight
import kotlin.math.hypot

@Composable
fun GameHud(
    state: GameUiState,
    onJoystickChange: (Float, Float) -> Unit,
    onEchoClick: () -> Unit,
    onDashClick: () -> Unit,
    onPauseClick: () -> Unit,
    onBagClick: () -> Unit,
    onMapClick: () -> Unit,
    onIdleClick: () -> Unit,
    onSoundToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val p = state.progress
    val xpReq = GameBalance.xpForNextLevel(p.level).coerceAtLeast(1L)
    val xpFraction = (p.xp.toFloat() / xpReq.toFloat()).coerceIn(0f, 1f)
    val activeDungeon = state.activeDungeon
    val boostRemainingSec = ((p.boostExpiresEpochMs - state.nowEpochMs) / 1000L).coerceAtLeast(0L)
    val hasHubBadge = GameBalance.hasAffordableUpgrade(p) ||
        GameBalance.hasClaimableAchievement(p) ||
        p.chests > 0L
    val hasIdleReady = p.pendingIdleEnergy >= 5L
    val resonanceReady = state.isInDungeon && state.resonanceCharge >= 0.99f
    val dashReady = state.dashCooldownSec <= 0f
    val dashCooldownFraction = (1f - state.dashCooldownSec / state.dashMaxCooldownSec).coerceIn(0f, 1f)

    val pulseInf = rememberInfiniteTransition(label = "echo_btn_pulse")
    val pulse by pulseInf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "echo_ring"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Pause + Level XP Ring
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onPauseClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NightIndigo.copy(alpha = 0.72f))
                        .border(1.2.dp, EchoCyan.copy(alpha = 0.55f), CircleShape)
                        .testTag("pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = stringResource(R.string.cd_menu_button),
                        tint = StarWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NightIndigo.copy(alpha = 0.80f))
                        .clickable { onBagClick() }
                        .testTag("level_badge"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                        drawArc(
                            color = Color(0x4438D9FF),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(EchoCyan, CrystalViolet, EchoCyan)),
                            startAngle = -90f,
                            sweepAngle = xpFraction * 360f,
                            useCenter = false,
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${p.level}",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 15.sp),
                            color = StarWhite
                        )
                        Text(
                            text = "LV",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 8.sp),
                            color = EchoCyanGlow
                        )
                    }
                }
            }

            // Center: Hub Title OR Dungeon Room + Timer + Hero HP + Boss Bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                if (activeDungeon == null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(NightIndigo.copy(alpha = 0.82f))
                            .border(1.dp, Color(0x667CEAFF), RoundedCornerShape(16.dp))
                            .clickable { onMapClick() }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Yankı Meydanı",
                            style = MaterialTheme.typography.labelMedium,
                            color = StarWhite
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(NightIndigo.copy(alpha = 0.78f))
                            .border(1.dp, EchoCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ATK ${GameBalance.heroAttackPower(p)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CoinGold
                        )
                        Text(
                            text = "HP ${state.heroMaxHp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestEmerald
                        )
                    }
                } else {
                    val accent = Color(activeDungeon.colorHex)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(NightIndigo.copy(alpha = 0.86f))
                            .border(1.2.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${activeDungeon.shortLabel} • Oda ${state.dungeonRoom}",
                            style = MaterialTheme.typography.labelMedium,
                            color = StarWhite
                        )
                    }

                    // Timer + Remaining Monsters pill
                    val secLeft = state.dungeonTimeLeftSec.toLong().coerceAtLeast(0L)
                    val timerColor = when {
                        secLeft <= 18L -> Color(0xFFFF6B6B)
                        secLeft <= 35L -> CoinGold
                        else -> EchoCyanGlow
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(NightIndigo.copy(alpha = 0.82f))
                            .border(1.dp, timerColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(13.dp))
                        Text(
                            text = GameBalance.formatDuration(secLeft),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = timerColor
                        )
                        Text(
                            text = if (state.roomCleared) "Kapı Açık!" else "Düşman: ${state.monsters.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.roomCleared) CoinGold else StarWhite
                        )
                    }

                    // Compact Hero HP Bar
                    val hpFrac = (state.heroHp.toFloat() / state.heroMaxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(NightIndigo.copy(alpha = 0.82f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CapeCrimson, modifier = Modifier.size(12.dp))
                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF281828))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(hpFrac)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (hpFrac < 0.3f) Color(0xFFFF4D6D) else ForestEmerald)
                            )
                        }
                        Text(
                            text = "${state.heroHp}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = StarWhite
                        )
                    }

                    // BOSS HP BAR (appears in Boss rooms!)
                    val boss = state.activeBoss
                    if (boss != null) {
                        val bFrac = (boss.hp.toFloat() / boss.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xDD1C0C1E))
                                .border(1.dp, Color(0xFFFF5A6E), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "👑 ${boss.name} (${boss.hp}/${boss.maxHp})",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                color = CoinGold
                            )
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFF3B1224))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(bFrac)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF3D5E), Color(0xFFFFB74D))))
                                )
                            }
                        }
                    }
                }

                if (boostRemainingSec > 0L) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CrystalViolet.copy(alpha = 0.92f))
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "2x ${GameBalance.formatDuration(boostRemainingSec)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarWhite
                        )
                    }
                }
            }

            // Right: Currency Pills + Idle Vault + Sound Toggle
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                CurrencyPill(GameBalance.formatCompact(p.gold), CoinGold, NodeType.COIN, Modifier.testTag("gold_counter"))
                CurrencyPill(GameBalance.formatCompact(p.echoEnergy), CrystalViolet, NodeType.ENERGY_CRYSTAL, Modifier.testTag("energy_counter"))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (hasIdleReady) Color(0xCC123836) else NightIndigo.copy(alpha = 0.72f))
                            .border(1.dp, if (hasIdleReady) ForestEmerald else EchoCyan.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                            .clickable { onIdleClick() }
                            .padding(horizontal = 10.dp)
                            .testTag("idle_vault_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = stringResource(R.string.cd_idle_button),
                                tint = if (hasIdleReady) ForestEmerald else EchoCyanGlow,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = "+${GameBalance.formatCompact(p.pendingIdleEnergy)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarWhite
                            )
                        }
                    }

                    IconButton(
                        onClick = onSoundToggle,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(NightIndigo.copy(alpha = 0.72f))
                            .border(1.dp, EchoCyan.copy(alpha = 0.4f), CircleShape)
                            .testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            tint = if (state.soundEnabled) EchoCyanGlow else Color(0xFF7D90B5),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Room Banner / Toast Banner
        AnimatedVisibility(
            visible = (state.roomBannerText != null || state.toastMessage != null) && state.overlay == ActiveOverlay.NONE,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (state.activeBoss != null) 146.dp else 118.dp)
        ) {
            val isRoom = state.roomBannerText != null
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isRoom) Color(0xE62E2004) else SurfaceTwilight.copy(alpha = 0.94f))
                    .border(1.2.dp, if (isRoom) CoinGold else EchoCyan.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    text = state.roomBannerText ?: state.toastMessage.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isRoom) CoinGold else StarWhite
                )
            }
        }

        // Mid-Right Shortcut Stack: Bag & Dungeon List
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 132.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                IconButton(
                    onClick = onBagClick,
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(8.dp, CircleShape, ambientColor = EchoCyan, spotColor = EchoCyan)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF20386B), NightIndigo.copy(alpha = 0.94f))))
                        .border(1.4.dp, EchoCyan.copy(alpha = 0.65f), CircleShape)
                        .testTag("bag_hub_button")
                ) {
                    Icon(Icons.Rounded.Backpack, stringResource(R.string.cd_bag_button), tint = StarWhite, modifier = Modifier.size(24.dp))
                }
                if (hasHubBadge) {
                    Box(
                        modifier = Modifier
                            .offset(x = (-2).dp, y = 2.dp)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(CoinGold)
                            .border(1.5.dp, NightIndigo, CircleShape)
                    )
                }
            }

            IconButton(
                onClick = onMapClick,
                modifier = Modifier
                    .size(52.dp)
                    .shadow(8.dp, CircleShape, ambientColor = CrystalViolet, spotColor = CrystalViolet)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFF2B2E6B), NightIndigo.copy(alpha = 0.94f))))
                    .border(1.4.dp, EchoCyan.copy(alpha = 0.65f), CircleShape)
                    .testTag("world_map_button")
            ) {
                Icon(Icons.Rounded.LocationOn, stringResource(R.string.cd_map_button), tint = StarWhite, modifier = Modifier.size(24.dp))
            }
        }

        // BOTTOM CONTROLS: Virtual Joystick (Left) + Dash & Echo Attack Button (Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp, start = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            VirtualJoystick(
                onInput = onJoystickChange,
                modifier = Modifier.testTag("virtual_joystick")
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dash Button
                Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color(0x4438D9FF),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (dashReady) ForestEmerald else EchoCyan,
                            startAngle = -90f,
                            sweepAngle = dashCooldownFraction * 360f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                if (dashReady) Brush.radialGradient(listOf(ForestEmerald, Color(0xFF156657)))
                                else Brush.radialGradient(listOf(Color(0xFF28375A), NightIndigo))
                            )
                            .border(1.5.dp, if (dashReady) StarWhite.copy(alpha = 0.8f) else EchoCyan.copy(alpha = 0.35f), CircleShape)
                            .clickable(enabled = dashReady) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDashClick()
                            }
                            .testTag("dash_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Hızlı atılma",
                            tint = StarWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Giant Echo / Super Resonance Attack Button
                Box(modifier = Modifier.size(102.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = (size.minDimension * 0.38f) + pulse * (size.minDimension * 0.13f)
                        drawCircle(
                            color = (if (resonanceReady) CoinGold else EchoCyanGlow).copy(alpha = (1f - pulse) * 0.65f),
                            radius = r,
                            style = Stroke(width = (if (resonanceReady) 3.2.dp else 2.4.dp).toPx())
                        )
                        drawArc(
                            color = Color(0x33FFFFFF),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (resonanceReady) CoinGold else EchoCyanGlow,
                            startAngle = -90f,
                            sweepAngle = (if (state.isInDungeon) state.resonanceCharge else 0f).coerceIn(0f, 1f) * 360f,
                            useCenter = false,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .shadow(
                                18.dp,
                                CircleShape,
                                ambientColor = if (resonanceReady) CoinGold else EchoCyan,
                                spotColor = if (resonanceReady) CoinGold else EchoCyanGlow
                            )
                            .clip(CircleShape)
                            .background(
                                if (resonanceReady) {
                                    Brush.radialGradient(listOf(Color(0xFFFFF1A8), CoinGold, Color(0xFFD98A1A)))
                                } else {
                                    Brush.radialGradient(listOf(EchoCyanGlow, EchoCyan, EchoBlueDeep))
                                }
                            )
                            .border(2.5.dp, StarWhite.copy(alpha = 0.9f), CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onEchoClick()
                            }
                            .testTag("echo_pulse_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.WifiTethering,
                                contentDescription = stringResource(R.string.cd_echo_button),
                                tint = if (resonanceReady) NightIndigo else StarWhite,
                                modifier = Modifier.size(36.dp)
                            )
                            if (resonanceReady) {
                                Text(
                                    text = "SÜPER!",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = NightIndigo
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    onInput: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusDp = 36.dp

    Box(
        modifier = modifier
            .size(112.dp)
            .clip(CircleShape)
            .background(NightIndigo.copy(alpha = 0.36f))
            .border(1.5.dp, EchoCyan.copy(alpha = 0.45f), CircleShape)
            .pointerInput(Unit) {
                val maxPx = maxRadiusDp.toPx()
                detectDragGestures(
                    onDragStart = { start ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = start - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxPx) delta * (maxPx / dist) else delta
                        knobOffset = clamped
                        onInput(clamped.x / maxPx, clamped.y / maxPx)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = change.position - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxPx) delta * (maxPx / dist) else delta
                        knobOffset = clamped
                        onInput(clamped.x / maxPx, clamped.y / maxPx)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onInput(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onInput(0f, 0f)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.34f
            drawCircle(
                color = EchoCyanGlow.copy(alpha = 0.16f),
                radius = r,
                center = c,
                style = Stroke(width = 1.dp.toPx())
            )
            val knobPos = c + knobOffset
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EchoCyanGlow.copy(alpha = 0.92f), EchoCyan.copy(alpha = 0.58f)),
                    center = knobPos,
                    radius = 24.dp.toPx()
                ),
                radius = 22.dp.toPx(),
                center = knobPos
            )
            drawCircle(
                color = StarWhite.copy(alpha = 0.78f),
                radius = 22.dp.toPx(),
                center = knobPos,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
    }
}

@Composable
private fun CurrencyPill(
    amountText: String,
    accentColor: Color,
    iconType: NodeType,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(NightIndigo.copy(alpha = 0.80f))
            .border(1.2.dp, accentColor.copy(alpha = 0.62f), RoundedCornerShape(20.dp))
            .padding(start = 6.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        ResourceIconCanvas(type = iconType, modifier = Modifier.size(20.dp))
        Text(
            text = amountText,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = StarWhite
        )
    }
}
