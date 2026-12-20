package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DungeonId
import com.example.data.GameBalance
import com.example.data.ItemSlot
import com.example.data.LootItem
import com.example.data.NodeType
import com.example.data.PlayerProgress
import com.example.data.UpgradeType
import com.example.game.DungeonRunSummary
import com.example.game.GameUiState
import com.example.game.HubTab
import com.example.ui.theme.AmberShardColor
import com.example.ui.theme.CapeCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CrystalViolet
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EchoBlueDeep
import com.example.ui.theme.EchoCyan
import com.example.ui.theme.EchoCyanGlow
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.StarWhite
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceTwilight

@Composable
fun OverlayScrim(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightIndigo.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .clickable(enabled = false) {}
        ) {
            content()
        }
    }
}

@Composable
private fun OverlayCardShell(
    title: String,
    accent: Color,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(listOf(SurfaceTwilight, DeepNavy))
            )
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(accent.copy(alpha = 0.85f), SurfaceBorder)),
                RoundedCornerShape(26.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = StarWhite
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SurfaceElevated)
                    .testTag("overlay_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.btn_close),
                    tint = StarWhite
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
fun HubOverlay(
    state: GameUiState,
    onSelectTab: (HubTab) -> Unit,
    onUpgrade: (UpgradeType) -> Unit,
    onEquipItem: (LootItem) -> Unit,
    onSellItem: (LootItem) -> Unit,
    onOpenChest: () -> Unit,
    onUseRune: () -> Unit,
    onConvertShard: (Boolean) -> Unit,
    onClaimAchievement: (String) -> Unit,
    onClose: () -> Unit
) {
    val p = state.progress
    OverlayScrim(onDismiss = onClose) {
        OverlayCardShell(
            title = state.hubTab.label,
            accent = EchoCyan,
            onClose = onClose
        ) {
            // Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NightIndigo.copy(alpha = 0.7f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HubTab.entries.forEach { tab ->
                    val selected = tab == state.hubTab
                    val badge = when (tab) {
                        HubTab.UPGRADES -> GameBalance.hasAffordableUpgrade(p)
                        HubTab.INVENTORY -> p.chests > 0L
                        HubTab.ACHIEVEMENTS -> GameBalance.hasClaimableAchievement(p)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) EchoCyan.copy(alpha = 0.22f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (selected) EchoCyan else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectTab(tab) }
                            .testTag("hub_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) EchoCyanGlow else MistSilver,
                                maxLines = 1
                            )
                            if (badge) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(CoinGold)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Resource Quick Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NightIndigo.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniResourceBadge(NodeType.COIN, GameBalance.formatCompact(p.gold))
                MiniResourceBadge(NodeType.ENERGY_CRYSTAL, GameBalance.formatCompact(p.echoEnergy))
                MiniResourceBadge(NodeType.BLUE_SHARD, "${p.blueShards}")
                MiniResourceBadge(NodeType.AMBER_SHARD, "${p.amberShards}")
            }

            Spacer(Modifier.height(12.dp))

            // Tab Content
            Box(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                when (state.hubTab) {
                    HubTab.UPGRADES -> UpgradesTabContent(p, onUpgrade)
                    HubTab.INVENTORY -> InventoryTabContent(p, onEquipItem, onSellItem, onOpenChest, onUseRune, onConvertShard)
                    HubTab.ACHIEVEMENTS -> AchievementsTabContent(p, onClaimAchievement)
                }
            }

            if (state.toastMessage != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = state.toastMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = EchoCyanGlow,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun UpgradesTabContent(
    p: PlayerProgress,
    onUpgrade: (UpgradeType) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Header Nexus Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(listOf(EchoBlueDeep.copy(alpha = 0.55f), Color(0xFF3E2278)))
                    )
                    .border(1.dp, EchoCyan.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ResourceIconCanvas(NodeType.BLUE_SHARD, Modifier.size(46.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Yankı Çekirdeği • Lv.${p.level}",
                        style = MaterialTheme.typography.titleMedium,
                        color = StarWhite
                    )
                    Text(
                        text = "Saatlik üretim: +${GameBalance.formatCompact(GameBalance.hourlyIdleEnergy(p))} enerji",
                        style = MaterialTheme.typography.bodySmall,
                        color = EchoCyanGlow
                    )
                }
            }
        }

        items(UpgradeType.entries) { type ->
            val lv = GameBalance.upgradeLevel(p, type)
            val goldCost = GameBalance.upgradeGoldCost(type, lv)
            val energyCost = GameBalance.upgradeEnergyCost(type, lv)
            val affordable = GameBalance.canAffordUpgrade(p, type)
            val icon = when (type) {
                UpgradeType.POWER -> Icons.Rounded.WifiTethering
                UpgradeType.RANGE -> Icons.Rounded.Radar
                UpgradeType.SPEED -> Icons.Rounded.Speed
                UpgradeType.LUCK -> Icons.Rounded.AutoAwesome
            }
            val accent = when (type) {
                UpgradeType.POWER -> EchoCyan
                UpgradeType.RANGE -> CrystalViolet
                UpgradeType.SPEED -> ForestEmerald
                UpgradeType.LUCK -> CoinGold
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceElevated.copy(alpha = 0.9f))
                    .border(1.dp, if (affordable) accent.copy(alpha = 0.65f) else SurfaceBorder, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(type.title, style = MaterialTheme.typography.titleSmall, color = StarWhite)
                        Text(
                            text = "Lv.$lv",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(type.description, style = MaterialTheme.typography.bodySmall, color = MistSilver)
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniResourceBadge(NodeType.COIN, GameBalance.formatCompact(goldCost))
                        MiniResourceBadge(NodeType.ENERGY_CRYSTAL, GameBalance.formatCompact(energyCost))
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onUpgrade(type) },
                    enabled = affordable,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoinGold,
                        contentColor = NightIndigo,
                        disabledContainerColor = SurfaceBorder,
                        disabledContentColor = MistSilver
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("upgrade_btn_${type.name.lowercase()}")
                ) {
                    Text(stringResource(R.string.btn_upgrade), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun InventoryTabContent(
    p: PlayerProgress,
    onEquipItem: (LootItem) -> Unit,
    onSellItem: (LootItem) -> Unit,
    onOpenChest: () -> Unit,
    onUseRune: () -> Unit,
    onConvertShard: (Boolean) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Total Hero Stats + Equipped 3 Slots Summary
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF13294B), Color(0xFF28194E))))
                    .border(1.dp, EchoCyan.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kuşanılan Ekipmanlar", style = MaterialTheme.typography.titleSmall, color = StarWhite)
                    Text(
                        text = "ATK ${GameBalance.heroAttackPower(p)} • HP ${GameBalance.heroMaxHp(p)} • Şans +${GameBalance.heroLuckBonus(p)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoinGold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ItemSlot.entries.forEach { slot ->
                        val eq = p.equippedItem(slot)
                        val borderCol = eq?.let { Color(it.rarity.colorHex) } ?: SurfaceBorder
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NightIndigo.copy(alpha = 0.72f))
                                .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(slot.label, style = MaterialTheme.typography.labelSmall, color = MistSilver)
                            Text(
                                text = eq?.name?.split(" ")?.lastOrNull() ?: "Boş",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (eq != null) Color(eq.rarity.colorHex) else Color(0xFF64748B),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Looted RPG Items list
        if (p.inventoryItems.isNotEmpty()) {
            item {
                Text(
                    text = "Zindan Eşyaları (${p.inventoryItems.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = EchoCyanGlow,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(p.inventoryItems, key = { it.id }) { item ->
                val equipped = p.equippedItem(item.slot)?.id == item.id
                val rarityColor = Color(item.rarity.colorHex)
                val statText = buildList {
                    if (item.atkBonus > 0) add("+${item.atkBonus} ATK")
                    if (item.hpBonus > 0) add("+${item.hpBonus} HP")
                    if (item.luckBonus > 0) add("+${item.luckBonus} Şans")
                }.joinToString(" • ")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceElevated.copy(alpha = 0.94f))
                        .border(if (equipped) 1.6.dp else 1.dp, rarityColor.copy(alpha = if (equipped) 0.95f else 0.45f), RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(rarityColor.copy(alpha = 0.16f))
                            .border(1.dp, rarityColor, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (item.slot) {
                                ItemSlot.WEAPON -> Icons.Rounded.WifiTethering
                                ItemSlot.ARMOR -> Icons.Rounded.Shield
                                ItemSlot.RELIC -> Icons.Rounded.AutoAwesome
                            },
                            contentDescription = item.slot.label,
                            tint = rarityColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = rarityColor, maxLines = 1)
                        Text("${item.rarity.label} ${item.slot.label} • $statText", style = MaterialTheme.typography.bodySmall, color = MistSilver)
                    }
                    Spacer(Modifier.width(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.End) {
                        Button(
                            onClick = { onEquipItem(item) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (equipped) ForestEmerald else rarityColor,
                                contentColor = NightIndigo
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(if (equipped) "Çıkar" else "Kuşan", style = MaterialTheme.typography.labelSmall)
                        }
                        if (!equipped) {
                            Text(
                                text = "Sat (+${item.sellGold})",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CoinGold,
                                modifier = Modifier
                                    .clickable { onSellItem(item) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NightIndigo.copy(alpha = 0.5f))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Zindanlardaki yaratık ve bosslardan ekipman düşür!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSilver,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Consumables / Shards
        item {
            InventoryActionCard(
                type = NodeType.CHEST,
                title = "Hazine Sandığı",
                count = p.chests,
                subtitle = "Rastgele ekipman, altın ve enerji çıkar",
                actionLabel = "Aç",
                accent = CoinGold,
                onClick = onOpenChest,
                tag = "open_chest_button"
            )
        }
        item {
            InventoryActionCard(
                type = NodeType.RUNE_STONE,
                title = "Kadim Rün Taşı",
                count = p.runeStones,
                subtitle = "3 dakika boyunca 2x ganimet ve hasar bonusu",
                actionLabel = "Kullan",
                accent = CrystalViolet,
                onClick = onUseRune,
                tag = "use_rune_button"
            )
        }
        item {
            InventoryActionCard(
                type = NodeType.BLUE_SHARD,
                title = "Mavi Kristal",
                count = p.blueShards,
                subtitle = "Dönüştür: +120 altın, +22 enerji",
                actionLabel = "Dönüştür",
                accent = EchoCyan,
                onClick = { onConvertShard(false) },
                tag = "convert_blue_button"
            )
        }
        item {
            InventoryActionCard(
                type = NodeType.AMBER_SHARD,
                title = "Kehribar Kristali",
                count = p.amberShards,
                subtitle = "Dönüştür: +260 altın, +45 enerji",
                actionLabel = "Dönüştür",
                accent = AmberShardColor,
                onClick = { onConvertShard(true) },
                tag = "convert_amber_button"
            )
        }
    }
}

@Composable
private fun InventoryActionCard(
    type: NodeType,
    title: String,
    count: Long,
    subtitle: String,
    actionLabel: String,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceElevated.copy(alpha = 0.92f))
            .border(1.dp, accent.copy(alpha = if (count > 0L) 0.7f else 0.25f), RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NightIndigo.copy(alpha = 0.7f))
                .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            ResourceIconCanvas(type, Modifier.size(38.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = StarWhite)
                Text(
                    text = "x$count",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MistSilver)
        }
        Spacer(Modifier.width(8.dp))
        Button(
            onClick = onClick,
            enabled = count > 0L,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = NightIndigo,
                disabledContainerColor = SurfaceBorder,
                disabledContentColor = MistSilver
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier.height(48.dp).testTag(tag)
        ) {
            Text(actionLabel, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun AchievementsTabContent(
    p: PlayerProgress,
    onClaim: (String) -> Unit
) {
    val claimedCount = p.claimedAchievements.size
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(listOf(CoinGoldDeep.copy(alpha = 0.45f), SurfaceElevated))
                    )
                    .border(1.dp, CoinGold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = CoinGold,
                    modifier = Modifier.size(44.dp)
                )
                Column {
                    Text("Keşif Başarımları", style = MaterialTheme.typography.titleMedium, color = StarWhite)
                    Text(
                        text = "$claimedCount / ${GameBalance.achievements.size} tamamlandı",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoinGold
                    )
                }
            }
        }

        items(GameBalance.achievements) { def ->
            val current = def.progressSelector(p).coerceAtMost(def.target)
            val fraction = (current.toFloat() / def.target.toFloat()).coerceIn(0f, 1f)
            val isClaimed = def.id in p.claimedAchievements
            val canClaim = !isClaimed && current >= def.target

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceElevated.copy(alpha = 0.92f))
                    .border(
                        1.dp,
                        when {
                            canClaim -> CoinGold
                            isClaimed -> ForestEmerald.copy(alpha = 0.5f)
                            else -> SurfaceBorder
                        },
                        RoundedCornerShape(18.dp)
                    )
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(def.title, style = MaterialTheme.typography.titleSmall, color = StarWhite)
                        Text(def.description, style = MaterialTheme.typography.bodySmall, color = MistSilver)
                    }
                    when {
                        isClaimed -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = ForestEmerald, modifier = Modifier.size(20.dp))
                                Text("Alındı", style = MaterialTheme.typography.labelMedium, color = ForestEmerald)
                            }
                        }
                        canClaim -> {
                            Button(
                                onClick = { onClaim(def.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = NightIndigo),
                                modifier = Modifier.height(48.dp).testTag("claim_ach_${def.id}")
                            ) {
                                Text(stringResource(R.string.btn_claim), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        else -> {
                            Text(
                                text = "$current/${def.target}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EchoCyanGlow
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isClaimed) ForestEmerald else if (canClaim) CoinGold else EchoCyan,
                    trackColor = NightIndigo,
                    strokeCap = StrokeCap.Round
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MiniResourceBadge(NodeType.COIN, "+${GameBalance.formatCompact(def.rewardGold)}")
                    MiniResourceBadge(NodeType.ENERGY_CRYSTAL, "+${GameBalance.formatCompact(def.rewardEnergy)}")
                }
            }
        }
    }
}

@Composable
fun WorldMapOverlay(
    state: GameUiState,
    onSelectDungeon: (DungeonId) -> Unit,
    onClose: () -> Unit
) {
    val p = state.progress
    OverlayScrim(onDismiss = onClose) {
        OverlayCardShell(
            title = "Zindan Geçitleri",
            accent = CrystalViolet,
            onClose = onClose
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(430.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(DungeonId.entries) { dungeon ->
                    val canEnter = GameBalance.canEnterDungeon(p, dungeon)
                    val accent = Color(dungeon.colorHex)
                    val bestFloor = p.bestFloorFor(dungeon)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.4.dp, accent.copy(alpha = if (canEnter) 0.85f else 0.35f), RoundedCornerShape(20.dp))
                            .clickable { onSelectDungeon(dungeon) }
                            .testTag("dungeon_card_${dungeon.id}")
                    ) {
                        when (dungeon) {
                            DungeonId.MOSS_CRYPT -> Image(
                                painter = painterResource(R.drawable.img_world_forest),
                                contentDescription = dungeon.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            DungeonId.CRYSTAL_ABYSS -> Image(
                                painter = painterResource(R.drawable.img_world_crystal),
                                contentDescription = dungeon.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            DungeonId.EMBER_CATACOMB -> Image(
                                painter = painterResource(R.drawable.img_world_city),
                                contentDescription = dungeon.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            DungeonId.SHADOW_CITADEL -> Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.linearGradient(listOf(Color(0xFF170B3B), Color(0xFF431E85), Color(0xFF0E1A42))))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(NightIndigo.copy(alpha = 0.90f), NightIndigo.copy(alpha = 0.48f))))
                        )
                        Row(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(dungeon.title, style = MaterialTheme.typography.titleMedium, color = StarWhite)
                                    Text(
                                        text = "x${String.format("%.1f", dungeon.rewardMultiplier)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CoinGold
                                    )
                                }
                                Text(dungeon.subtitle, style = MaterialTheme.typography.bodySmall, color = MistSilver, maxLines = 2)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Lv.${dungeon.minLevel}+", style = MaterialTheme.typography.labelSmall, color = if (p.level >= dungeon.minLevel) ForestEmerald else CapeCrimson)
                                    Text("⏱ ${GameBalance.formatDuration(dungeon.durationSeconds.toLong())}", style = MaterialTheme.typography.labelSmall, color = EchoCyanGlow)
                                    if (bestFloor > 0) {
                                        Text("En İyi: Oda $bestFloor", style = MaterialTheme.typography.labelSmall, color = CoinGold)
                                    }
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Button(
                                onClick = { onSelectDungeon(dungeon) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (canEnter) accent else SurfaceBorder, contentColor = NightIndigo),
                                modifier = Modifier.height(48.dp)
                            ) {
                                if (!canEnter) {
                                    Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(if (canEnter) "Gir" else "Kilitli", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DungeonGateOverlay(
    state: GameUiState,
    dungeon: DungeonId,
    onEnter: (DungeonId) -> Unit,
    onClose: () -> Unit
) {
    val p = state.progress
    val accent = Color(dungeon.colorHex)
    val levelOk = p.level >= dungeon.minLevel
    val goldOk = p.gold >= dungeon.entryGoldCost
    val canEnter = levelOk && goldOk

    OverlayScrim(onDismiss = onClose) {
        OverlayCardShell(title = dungeon.title, accent = accent, onClose = onClose) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(dungeon.subtitle, style = MaterialTheme.typography.bodyMedium, color = MistSilver)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NightIndigo.copy(alpha = 0.72f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Giriş Şartları", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                        Text(
                            text = "Seviye: Lv.${dungeon.minLevel} ${if (levelOk) "✓" else "✗"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (levelOk) ForestEmerald else CapeCrimson
                        )
                        Text(
                            text = if (dungeon.entryGoldCost == 0L) "Ücret: Ücretsiz ✓"
                            else "Ücret: ${GameBalance.formatCompact(dungeon.entryGoldCost)} Altın ${if (goldOk) "✓" else "✗"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (goldOk) ForestEmerald else CapeCrimson
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Timer, null, tint = EchoCyanGlow, modifier = Modifier.size(16.dp))
                            Text(
                                text = GameBalance.formatDuration(dungeon.durationSeconds.toLong()),
                                style = MaterialTheme.typography.titleMedium,
                                color = EchoCyanGlow
                            )
                        }
                        Text("Boss: ${dungeon.bossName}", style = MaterialTheme.typography.labelSmall, color = CoinGold)
                        Text("En İyi: Oda ${p.bestFloorFor(dungeon).coerceAtLeast(0)}", style = MaterialTheme.typography.labelSmall, color = StarWhite)
                    }
                }

                Text(
                    text = "Her 3. odada ${dungeon.bossName} çıkar ve nadir eşya + sandık düşürür. Süre dolduğunda topladığın her şeyle meydana dönersin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSilver
                )

                Button(
                    onClick = { onEnter(dungeon) },
                    enabled = canEnter,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = NightIndigo,
                        disabledContainerColor = SurfaceBorder,
                        disabledContentColor = MistSilver
                    ),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("enter_dungeon_button")
                ) {
                    Icon(if (canEnter) Icons.Rounded.PlayArrow else Icons.Rounded.Lock, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (canEnter) "Zindana Gir" else "Şartlar Yetersiz", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun DungeonSummaryOverlay(
    summary: DungeonRunSummary,
    onReturnHub: () -> Unit
) {
    val accent = Color(summary.dungeon.colorHex)
    OverlayScrim(onDismiss = onReturnHub) {
        OverlayCardShell(title = summary.reasonTitle, accent = accent, onClose = onReturnHub) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(summary.reasonSubtitle, style = MaterialTheme.typography.bodyMedium, color = MistSilver, textAlign = TextAlign.Center)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NightIndigo.copy(alpha = 0.72f))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Oda ${summary.highestRoom}", style = MaterialTheme.typography.titleMedium, color = StarWhite)
                        Text("Ulaşılan", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${summary.monstersKilled}", style = MaterialTheme.typography.titleMedium, color = EchoCyanGlow)
                        Text("Yaratık", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${summary.bossesKilled}", style = MaterialTheme.typography.titleMedium, color = CoinGold)
                        Text("Boss", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MiniResourceBadge(NodeType.COIN, "+${GameBalance.formatCompact(summary.goldEarned)}")
                    MiniResourceBadge(NodeType.ENERGY_CRYSTAL, "+${GameBalance.formatCompact(summary.energyEarned)}")
                }
                if (summary.itemsFound.isNotEmpty()) {
                    Text(
                        text = "Kazanılan Eşyalar (${summary.itemsFound.size}): ${summary.itemsFound.take(3).joinToString { it.name }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoinGold,
                        textAlign = TextAlign.Center
                    )
                }
                Button(
                    onClick = onReturnHub,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NightIndigo),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("summary_return_hub_button")
                ) {
                    Text("Meydana Dön", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun IdleOverlay(
    state: GameUiState,
    isOfflineWelcome: Boolean,
    onCollect: () -> Unit,
    onUpgradeSpeed: () -> Unit,
    onClose: () -> Unit
) {
    val p = state.progress
    val hourly = GameBalance.hourlyIdleEnergy(p)
    val elapsedSec = if (isOfflineWelcome) state.offlineSecondsAway else ((state.nowEpochMs - p.lastActiveEpochMs) / 1000L).coerceAtLeast(0L)
    val canCollect = p.pendingIdleEnergy > 0L

    OverlayScrim(onDismiss = onClose) {
        OverlayCardShell(
            title = if (isOfflineWelcome) "Hoş Geldin Kaşif!" else "Idle Sistem",
            accent = ForestEmerald,
            onClose = onClose
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF0E294D), Color(0xFF123F3B)))
                        )
                        .border(1.dp, ForestEmerald.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ResourceIconCanvas(NodeType.BLUE_SHARD, Modifier.size(48.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = ForestEmerald, modifier = Modifier.size(16.dp))
                                Text("Çalışıyor", style = MaterialTheme.typography.labelMedium, color = ForestEmerald)
                            }
                            Text(
                                text = "Saatlik Üretim",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSilver
                            )
                            Text(
                                text = "+${GameBalance.formatCompact(hourly)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = StarWhite
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Çevrimdışı Süre",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSilver
                        )
                        Text(
                            text = GameBalance.formatDuration(elapsedSec),
                            style = MaterialTheme.typography.titleMedium,
                            color = EchoCyanGlow
                        )
                    }
                }

                // Accumulated Energy Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NightIndigo.copy(alpha = 0.72f))
                        .border(1.dp, CrystalViolet.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Bolt, null, tint = CoinGold, modifier = Modifier.size(18.dp))
                        Text("Biriken Enerji", style = MaterialTheme.typography.titleSmall, color = MistSilver)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ResourceIconCanvas(NodeType.ENERGY_CRYSTAL, Modifier.size(28.dp))
                        Text(
                            text = GameBalance.formatCompact(p.pendingIdleEnergy),
                            style = MaterialTheme.typography.displayMedium,
                            color = StarWhite
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Toplarken +${GameBalance.formatCompact(p.pendingIdleEnergy * 2L)} bonus altın kazanırsın!",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoinGold
                    )
                }

                Button(
                    onClick = onCollect,
                    enabled = canCollect,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestEmerald,
                        contentColor = NightIndigo,
                        disabledContainerColor = SurfaceBorder,
                        disabledContentColor = MistSilver
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("collect_idle_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_collect_idle), style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onUpgradeSpeed,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Speed, null, tint = EchoCyanGlow, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Üretim Hızını Geliştir", color = EchoCyanGlow, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    state: GameUiState,
    onResume: () -> Unit,
    onReturnHub: () -> Unit,
    onToggleSound: () -> Unit,
    onResetProgress: () -> Unit
) {
    val p = state.progress
    OverlayScrim(onDismiss = onResume) {
        OverlayCardShell(
            title = "Duraklatıldı",
            accent = EchoCyan,
            onClose = onResume
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceElevated)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(p.displayName, style = MaterialTheme.typography.titleMedium, color = StarWhite)
                        Text(
                            "Lv.${p.level} • ${p.totalMonstersDefeated} yaratık • ${p.totalBossesDefeated} boss",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSilver
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Yerel SQLite Kaydı • Girişsiz Test Modu",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestEmerald
                        )
                    }
                    Icon(Icons.Rounded.Star, null, tint = CoinGold, modifier = Modifier.size(28.dp))
                }

                Button(
                    onClick = onResume,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EchoCyan, contentColor = NightIndigo),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("resume_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.labelLarge)
                }

                if (state.isInDungeon) {
                    OutlinedButton(
                        onClick = onReturnHub,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("return_hub_button")
                    ) {
                        Icon(Icons.Rounded.ExitToApp, null, tint = CoinGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Meydana Dön", color = CoinGold)
                    }
                }

                OutlinedButton(
                    onClick = onToggleSound,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(
                        if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        null,
                        tint = StarWhite
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (state.soundEnabled) "Ses Efektleri: Açık" else "Ses Efektleri: Kapalı",
                        color = StarWhite
                    )
                }

                OutlinedButton(
                    onClick = onResetProgress,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_progress_button")
                ) {
                    Icon(Icons.Rounded.Refresh, null, tint = CapeCrimson)
                    Spacer(Modifier.width(8.dp))
                    Text("İlerlemeyi Sıfırla", color = CapeCrimson)
                }
            }
        }
    }
}

@Composable
private fun MiniResourceBadge(type: NodeType, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ResourceIconCanvas(type, Modifier.size(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = StarWhite
        )
    }
}
