package com.example.data

import java.util.UUID
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

data class PlayerProgress(
    val id: String = LOCAL_PLAYER_ID,
    val displayName: String = "Gezgin",
    val level: Long = 1L,
    val xp: Long = 0L,
    val gold: Long = 250L,
    val echoEnergy: Long = 20L,
    val blueShards: Long = 0L,
    val amberShards: Long = 0L,
    val chests: Long = 1L,
    val runeStones: Long = 0L,
    val powerLevel: Long = 1L,
    val rangeLevel: Long = 1L,
    val speedLevel: Long = 1L,
    val luckLevel: Long = 1L,
    val currentWorldId: String = WorldId.FOREST.id,
    val unlockedWorlds: List<String> = listOf(WorldId.FOREST.id),
    val totalEchoes: Long = 0L,
    val totalDiscoveries: Long = 0L,
    val chestsOpened: Long = 0L,
    val forestDiscovered: Long = 0L,
    val crystalDiscovered: Long = 0L,
    val cityDiscovered: Long = 0L,
    val infiniteDiscovered: Long = 0L,
    val claimedAchievements: List<String> = emptyList(),
    val pendingIdleEnergy: Long = 0L,
    val lastActiveEpochMs: Long = System.currentTimeMillis(),
    val boostExpiresEpochMs: Long = 0L,
    // Dungeon RPG fields (Room v2)
    val inventoryItems: List<LootItem> = emptyList(),
    val equippedWeaponId: String? = null,
    val equippedArmorId: String? = null,
    val equippedRelicId: String? = null,
    val dungeonBestFloors: Map<String, Int> = emptyMap(),
    val totalMonstersDefeated: Long = 0L,
    val totalBossesDefeated: Long = 0L
) {
    fun discoveredInWorld(worldId: WorldId): Long = when (worldId) {
        WorldId.FOREST -> forestDiscovered
        WorldId.CRYSTAL -> crystalDiscovered
        WorldId.CITY -> cityDiscovered
        WorldId.INFINITE -> infiniteDiscovered
    }

    fun incrementWorldDiscovery(worldId: WorldId): PlayerProgress = when (worldId) {
        WorldId.FOREST -> copy(forestDiscovered = forestDiscovered + 1L)
        WorldId.CRYSTAL -> copy(crystalDiscovered = crystalDiscovered + 1L)
        WorldId.CITY -> copy(cityDiscovered = cityDiscovered + 1L)
        WorldId.INFINITE -> copy(infiniteDiscovered = infiniteDiscovered + 1L)
    }

    fun equippedItem(slot: ItemSlot): LootItem? {
        val targetId = when (slot) {
            ItemSlot.WEAPON -> equippedWeaponId
            ItemSlot.ARMOR -> equippedArmorId
            ItemSlot.RELIC -> equippedRelicId
        } ?: return null
        return inventoryItems.firstOrNull { it.id == targetId }
    }

    fun bestFloorFor(dungeon: DungeonId): Int = dungeonBestFloors[dungeon.id] ?: 0

    fun recordDungeonFloor(dungeon: DungeonId, floor: Int): PlayerProgress {
        val prev = dungeonBestFloors[dungeon.id] ?: 0
        if (floor <= prev) return this
        return copy(dungeonBestFloors = dungeonBestFloors + (dungeon.id to floor))
    }

    companion object {
        const val LOCAL_PLAYER_ID = "local_player"
    }
}

/**
 * 4 progressive Dungeons anchored to the 4 colored teleport portals on the
 * glowing stone rune ring in Yankı Meydanı.
 */
enum class DungeonId(
    val id: String,
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val bossName: String,
    val monsterName: String,
    val eliteName: String,
    val portalX: Float,
    val portalY: Float,
    val colorHex: Long,
    val glowColorHex: Long,
    val minLevel: Long,
    val entryGoldCost: Long,
    val durationSeconds: Int,
    val rewardMultiplier: Double,
    val baseMonsterHp: Int,
    val baseMonsterDmg: Int,
    val worldId: WorldId
) {
    MOSS_CRYPT(
        id = "moss_crypt",
        title = "Yosunlu Mahzen",
        shortLabel = "Mahzen",
        subtitle = "Zümrüt ışıklı kadim mezar odaları ve yosunlu bekçiler",
        bossName = "Yosun Devi",
        monsterName = "Zümrüt Balçık",
        eliteName = "Rünlü Muhafız",
        portalX = 0.50f,
        portalY = 0.422f,
        colorHex = 0xFF2ED88B,
        glowColorHex = 0xFF96FFD0,
        minLevel = 1L,
        entryGoldCost = 0L,
        durationSeconds = 95,
        rewardMultiplier = 1.0,
        baseMonsterHp = 34,
        baseMonsterDmg = 10,
        worldId = WorldId.FOREST
    ),
    EMBER_CATACOMB(
        id = "ember_catacomb",
        title = "Ateşli Katakomb",
        shortLabel = "Katakomb",
        subtitle = "Közlü tüneller, lav rünleri ve alev ruhlarıyla dolu dehlizler",
        bossName = "Köz Muhafızı",
        monsterName = "Köz İblisi",
        eliteName = "Lav Şövalyesi",
        portalX = 0.745f,
        portalY = 0.535f,
        colorHex = 0xFFFF8C2E,
        glowColorHex = 0xFFFFD17A,
        minLevel = 3L,
        entryGoldCost = 140L,
        durationSeconds = 115,
        rewardMultiplier = 2.0,
        baseMonsterHp = 64,
        baseMonsterDmg = 15,
        worldId = WorldId.CITY
    ),
    CRYSTAL_ABYSS(
        id = "crystal_abyss",
        title = "Kristal Çukuru",
        shortLabel = "Kristal",
        subtitle = "Derin safir mağaraları ve yankılanan kristal yaratıklar",
        bossName = "Kristal Golem",
        monsterName = "Safir Örümceği",
        eliteName = "Prizma Gözcüsü",
        portalX = 0.50f,
        portalY = 0.648f,
        colorHex = 0xFF2CCBFF,
        glowColorHex = 0xFF9CEEFF,
        minLevel = 5L,
        entryGoldCost = 360L,
        durationSeconds = 130,
        rewardMultiplier = 3.5,
        baseMonsterHp = 108,
        baseMonsterDmg = 21,
        worldId = WorldId.CRYSTAL
    ),
    SHADOW_CITADEL(
        id = "shadow_citadel",
        title = "Gölge Kalesi",
        shortLabel = "Gölge",
        subtitle = "Karanlık boyutun yüzen surları ve elit gölge ordusu",
        bossName = "Gölge Lordu",
        monsterName = "Gölge Süvarisi",
        eliteName = "Hiçlik Celladı",
        portalX = 0.255f,
        portalY = 0.535f,
        colorHex = 0xFFB44CFF,
        glowColorHex = 0xFFE3B0FF,
        minLevel = 8L,
        entryGoldCost = 820L,
        durationSeconds = 150,
        rewardMultiplier = 6.2,
        baseMonsterHp = 175,
        baseMonsterDmg = 28,
        worldId = WorldId.INFINITE
    );

    companion object {
        fun fromId(raw: String?): DungeonId = entries.firstOrNull { it.id == raw } ?: MOSS_CRYPT
    }
}

enum class ItemSlot(val label: String) {
    WEAPON("Asa"),
    ARMOR("Zırh"),
    RELIC("Tılsım");

    companion object {
        fun fromName(raw: String): ItemSlot = entries.firstOrNull { it.name == raw } ?: WEAPON
    }
}

enum class ItemRarity(val label: String, val colorHex: Long, val statScale: Double, val sellMult: Long) {
    COMMON("Sıradan", 0xFFCBD5E1, 1.0, 25L),
    UNCOMMON("Sıradışı", 0xFF34D399, 1.45, 55L),
    RARE("Nadir", 0xFF38BDF8, 2.0, 120L),
    EPIC("Epik", 0xFFC084FC, 2.8, 260L),
    LEGENDARY("Efsanevi", 0xFFFACC15, 4.0, 600L);

    companion object {
        fun fromName(raw: String): ItemRarity = entries.firstOrNull { it.name == raw } ?: COMMON
    }
}

data class LootItem(
    val id: String,
    val name: String,
    val slot: ItemSlot,
    val rarity: ItemRarity,
    val atkBonus: Int = 0,
    val hpBonus: Int = 0,
    val luckBonus: Int = 0,
    val sellGold: Long = 25L,
    val dungeonSourceId: String = DungeonId.MOSS_CRYPT.id
) {
    val powerScore: Int get() = atkBonus * 3 + hpBonus / 3 + luckBonus * 2

    fun toSerialized(): String {
        val safeName = name.replace("|", " ").replace(";", " ")
        return listOf(
            id,
            safeName,
            slot.name,
            rarity.name,
            atkBonus.toString(),
            hpBonus.toString(),
            luckBonus.toString(),
            sellGold.toString(),
            dungeonSourceId
        ).joinToString("|")
    }

    companion object {
        fun fromSerialized(raw: String): LootItem? {
            val parts = raw.split("|")
            if (parts.size < 9) return null
            return runCatching {
                LootItem(
                    id = parts[0],
                    name = parts[1],
                    slot = ItemSlot.fromName(parts[2]),
                    rarity = ItemRarity.fromName(parts[3]),
                    atkBonus = parts[4].toInt().coerceAtLeast(0),
                    hpBonus = parts[5].toInt().coerceAtLeast(0),
                    luckBonus = parts[6].toInt().coerceAtLeast(0),
                    sellGold = parts[7].toLong().coerceAtLeast(5L),
                    dungeonSourceId = parts[8]
                )
            }.getOrNull()
        }

        fun encodeList(items: List<LootItem>): String =
            items.take(40).joinToString(";") { it.toSerialized() }

        fun decodeList(raw: String): List<LootItem> {
            if (raw.isBlank()) return emptyList()
            return raw.split(";").mapNotNull { fromSerialized(it) }
        }

        fun encodeBestFloors(map: Map<String, Int>): String =
            map.entries.joinToString(",") { "${it.key}:${it.value}" }

        fun decodeBestFloors(raw: String): Map<String, Int> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(",").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size != 2) return@mapNotNull null
                val floor = parts[1].toIntOrNull() ?: return@mapNotNull null
                parts[0] to floor
            }.toMap()
        }
    }
}

enum class WorldId(
    val id: String,
    val title: String,
    val subtitle: String,
    val rewardMultiplier: Double,
    val unlockGoldCost: Long,
    val unlockEnergyCost: Long,
    val goalDiscoveries: Long
) {
    FOREST(
        id = "forest",
        title = "Yankı Meydanı",
        subtitle = "Zindan geçitlerinin birleştiği kadim başlangıç meydanı",
        rewardMultiplier = 1.0,
        unlockGoldCost = 0L,
        unlockEnergyCost = 0L,
        goalDiscoveries = 15L
    ),
    CRYSTAL(
        id = "crystal",
        title = "Kristal Çukuru",
        subtitle = "Yankılanan safir ve ametist kristaller",
        rewardMultiplier = 2.4,
        unlockGoldCost = 850L,
        unlockEnergyCost = 120L,
        goalDiscoveries = 25L
    ),
    CITY(
        id = "city",
        title = "Ateşli Katakomb",
        subtitle = "Gün batımında parlayan kadim köz tünelleri",
        rewardMultiplier = 5.2,
        unlockGoldCost = 3200L,
        unlockEnergyCost = 420L,
        goalDiscoveries = 35L
    ),
    INFINITE(
        id = "infinite",
        title = "Gölge Kalesi",
        subtitle = "Yıldızların ötesindeki karanlık surlar",
        rewardMultiplier = 11.5,
        unlockGoldCost = 9500L,
        unlockEnergyCost = 1200L,
        goalDiscoveries = 50L
    );

    companion object {
        fun fromId(raw: String?): WorldId = entries.firstOrNull { it.id == raw } ?: FOREST
        fun isValid(raw: String?): Boolean = entries.any { it.id == raw }
    }
}

enum class UpgradeType(val title: String, val description: String) {
    POWER("Yankı Gücü", "Her yankı darbesinin saldırı hasarını artırır"),
    RANGE("Menzil", "Yankı dalgasının vurduğu alanı genişletir"),
    SPEED("Hız ve Can", "Hareket/otomatik yankı hızı ve üretim artışı"),
    LUCK("Ganimet Şansı", "Nadir, epik ve efsanevi eşya düşme şansı")
}

enum class NodeType(
    val displayName: String,
    val baseGold: Long,
    val baseEnergy: Long,
    val xpReward: Long
) {
    COIN("Altın Kesesi", 18L, 2L, 8L),
    ENERGY_CRYSTAL("Yankı Kristali", 12L, 6L, 12L),
    BLUE_SHARD("Mavi Kristal", 28L, 8L, 16L),
    AMBER_SHARD("Kehribar Kristali", 55L, 14L, 22L),
    CHEST("Hazine Sandığı", 85L, 24L, 35L),
    RUNE_STONE("Kadim Rün Taşı", 40L, 30L, 42L)
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Long,
    val rewardGold: Long,
    val rewardEnergy: Long,
    val progressSelector: (PlayerProgress) -> Long
)

object GameBalance {
    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "first_echo",
            title = "İlk Yankı",
            description = "5 kez yankı saldırısı gönder",
            target = 5L,
            rewardGold = 180L,
            rewardEnergy = 30L,
            progressSelector = { it.totalEchoes }
        ),
        AchievementDef(
            id = "explorer_master",
            title = "Zindan Avcısı",
            description = "15 zindan yaratığı yok et",
            target = 15L,
            rewardGold = 450L,
            rewardEnergy = 80L,
            progressSelector = { it.totalMonstersDefeated }
        ),
        AchievementDef(
            id = "chest_hunter",
            title = "Hazine Avcısı",
            description = "3 hazine sandığı aç",
            target = 3L,
            rewardGold = 700L,
            rewardEnergy = 120L,
            progressSelector = { it.chestsOpened }
        ),
        AchievementDef(
            id = "crystal_collector",
            title = "Boss Katili",
            description = "3 zindan bossu mağlup et",
            target = 3L,
            rewardGold = 1600L,
            rewardEnergy = 260L,
            progressSelector = { it.totalBossesDefeated }
        ),
        AchievementDef(
            id = "world_traveler",
            title = "Koleksiyoncu",
            description = "Envanterinde 6 eşya topla",
            target = 6L,
            rewardGold = 1200L,
            rewardEnergy = 200L,
            progressSelector = { it.inventoryItems.size.toLong() }
        ),
        AchievementDef(
            id = "echo_sage",
            title = "Yankı Bilgesi",
            description = "10. kaşif seviyesine ulaş",
            target = 10L,
            rewardGold = 3500L,
            rewardEnergy = 600L,
            progressSelector = { it.level }
        ),
        AchievementDef(
            id = "all_realms",
            title = "Gölge Fatihi",
            description = "Gölge Kalesi'nde en az 3. odaya ulaş",
            target = 3L,
            rewardGold = 8000L,
            rewardEnergy = 1500L,
            progressSelector = { it.bestFloorFor(DungeonId.SHADOW_CITADEL).toLong() }
        )
    )

    fun heroMaxHp(p: PlayerProgress): Int {
        val armorBonus = p.equippedItem(ItemSlot.ARMOR)?.hpBonus ?: 0
        val relicBonus = p.equippedItem(ItemSlot.RELIC)?.hpBonus ?: 0
        return (100 + (p.level.toInt() - 1) * 16 + (p.speedLevel.toInt() - 1) * 8 + armorBonus + relicBonus).coerceAtLeast(100)
    }

    fun heroAttackPower(p: PlayerProgress): Int {
        val weaponBonus = p.equippedItem(ItemSlot.WEAPON)?.atkBonus ?: 0
        val relicBonus = p.equippedItem(ItemSlot.RELIC)?.atkBonus ?: 0
        return (18 + (p.level.toInt() - 1) * 4 + (p.powerLevel.toInt() - 1) * 7 + weaponBonus + relicBonus).coerceAtLeast(18)
    }

    fun heroLuckBonus(p: PlayerProgress): Int {
        val relicBonus = p.equippedItem(ItemSlot.RELIC)?.luckBonus ?: 0
        return ((p.luckLevel.toInt() - 1) * 3 + relicBonus).coerceAtLeast(0)
    }

    fun generateLootItem(
        dungeon: DungeonId,
        room: Int,
        isBoss: Boolean,
        isElite: Boolean,
        luckBonus: Int
    ): LootItem {
        val roll = Random.nextInt(100) + luckBonus.coerceAtMost(28) + (if (isBoss) 32 else if (isElite) 14 else 0)
        val rarity = when {
            roll >= 112 -> ItemRarity.LEGENDARY
            roll >= 90 -> ItemRarity.EPIC
            roll >= 66 -> ItemRarity.RARE
            roll >= 38 -> ItemRarity.UNCOMMON
            else -> ItemRarity.COMMON
        }
        val slot = ItemSlot.entries.random()
        val tierScale = dungeon.rewardMultiplier * (1.0 + (room - 1).coerceAtLeast(0) * 0.16) * rarity.statScale

        val (atk, hp, luck) = when (slot) {
            ItemSlot.WEAPON -> Triple((8 * tierScale).roundToInt().coerceAtLeast(4), 0, (1 * rarity.ordinal).coerceAtLeast(0))
            ItemSlot.ARMOR -> Triple(0, (32 * tierScale).roundToInt().coerceAtLeast(15), 0)
            ItemSlot.RELIC -> Triple(
                (4 * tierScale).roundToInt().coerceAtLeast(2),
                (14 * tierScale).roundToInt().coerceAtLeast(8),
                (2 + (rarity.ordinal * 2) + dungeon.ordinal)
            )
        }

        val prefix = when (dungeon) {
            DungeonId.MOSS_CRYPT -> listOf("Yosunlu", "Orman", "Zümrüt").random()
            DungeonId.EMBER_CATACOMB -> listOf("Közlü", "Alev", "Volkan").random()
            DungeonId.CRYSTAL_ABYSS -> listOf("Safir", "Kristal", "Prizma").random()
            DungeonId.SHADOW_CITADEL -> listOf("Gölge", "Hiçlik", "Karanlık").random()
        }
        val baseName = when (slot) {
            ItemSlot.WEAPON -> listOf("Asa", "Mızrak", "Yankı Çubuğu", "Kılıç").random()
            ItemSlot.ARMOR -> listOf("Pelerin", "Zırh", "Kaftan", "Cübbe").random()
            ItemSlot.RELIC -> listOf("Yüzük", "Tılsım", "Madalyon", "Kolye").random()
        }
        val sellGold = (rarity.sellMult * dungeon.rewardMultiplier * (1.0 + room * 0.1)).roundToLong().coerceAtLeast(15L)
        return LootItem(
            id = "itm_${UUID.randomUUID().toString().take(8)}",
            name = "$prefix $baseName",
            slot = slot,
            rarity = rarity,
            atkBonus = atk,
            hpBonus = hp,
            luckBonus = luck,
            sellGold = sellGold,
            dungeonSourceId = dungeon.id
        )
    }

    fun canEnterDungeon(p: PlayerProgress, dungeon: DungeonId): Boolean =
        p.level >= dungeon.minLevel && p.gold >= dungeon.entryGoldCost

    fun xpForNextLevel(level: Long): Long = (60L + (level - 1L) * 45L + (level * level) * 4L)

    fun upgradeLevel(p: PlayerProgress, type: UpgradeType): Long = when (type) {
        UpgradeType.POWER -> p.powerLevel
        UpgradeType.RANGE -> p.rangeLevel
        UpgradeType.SPEED -> p.speedLevel
        UpgradeType.LUCK -> p.luckLevel
    }

    fun upgradeGoldCost(type: UpgradeType, currentLevel: Long): Long {
        val base = when (type) {
            UpgradeType.POWER -> 140.0
            UpgradeType.RANGE -> 180.0
            UpgradeType.SPEED -> 220.0
            UpgradeType.LUCK -> 260.0
        }
        return (base * 1.48.pow((currentLevel - 1L).coerceAtLeast(0L).toDouble())).roundToLong()
    }

    fun upgradeEnergyCost(type: UpgradeType, currentLevel: Long): Long {
        val base = when (type) {
            UpgradeType.POWER -> 15.0
            UpgradeType.RANGE -> 20.0
            UpgradeType.SPEED -> 28.0
            UpgradeType.LUCK -> 35.0
        }
        return (base * 1.42.pow((currentLevel - 1L).coerceAtLeast(0L).toDouble())).roundToLong()
    }

    fun canAffordUpgrade(p: PlayerProgress, type: UpgradeType): Boolean {
        val lv = upgradeLevel(p, type)
        if (lv >= 500L) return false
        return p.gold >= upgradeGoldCost(type, lv) && p.echoEnergy >= upgradeEnergyCost(type, lv)
    }

    fun echoMaxRadiusNorm(rangeLevel: Long): Float =
        (0.28f + (rangeLevel - 1L) * 0.028f).coerceAtMost(0.58f)

    fun autoEchoIntervalSec(speedLevel: Long): Float =
        (5.0f - (speedLevel - 1L) * 0.30f).coerceAtLeast(1.8f)

    fun hourlyIdleEnergy(p: PlayerProgress): Long {
        val base = 180.0 + (p.speedLevel - 1L) * 145.0 + (p.powerLevel - 1L) * 35.0 + (p.level - 1L) * 28.0
        return base.roundToLong()
    }

    fun rewardMultiplier(p: PlayerProgress, nowEpochMs: Long): Double {
        val powerMult = 1.0 + (p.powerLevel - 1L) * 0.25
        val boostMult = if (p.boostExpiresEpochMs > nowEpochMs) 2.0 else 1.0
        return powerMult * boostMult
    }

    fun applyXp(progress: PlayerProgress, gainedXp: Long): Pair<PlayerProgress, Boolean> {
        var curXp = progress.xp + gainedXp
        var curLevel = progress.level
        var leveledUp = false
        while (curLevel < 999L && curXp >= xpForNextLevel(curLevel)) {
            curXp -= xpForNextLevel(curLevel)
            curLevel += 1L
            leveledUp = true
        }
        return progress.copy(xp = curXp, level = curLevel) to leveledUp
    }

    fun hasClaimableAchievement(p: PlayerProgress): Boolean =
        achievements.any { def ->
            def.id !in p.claimedAchievements && def.progressSelector(p) >= def.target
        }

    fun hasAffordableUpgrade(p: PlayerProgress): Boolean =
        UpgradeType.entries.any { canAffordUpgrade(p, it) }

    fun formatCompact(value: Long): String {
        val abs = kotlin.math.abs(value)
        return when {
            abs >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0).replace('.', ',')
            abs >= 10_000L -> {
                val thousands = value / 1_000L
                val rem = (abs % 1_000L) / 100L
                if (rem > 0) "${thousands},${rem}B" else "${thousands}B"
            }
            else -> String.format("%,d", value).replace(',', '.')
        }
    }

    fun formatDuration(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val mins = (safe % 3600L) / 60L
        val secs = safe % 60L
        return if (hours > 0L) {
            String.format("%02d:%02d", hours, mins)
        } else {
            String.format("%02d:%02d", mins, secs)
        }
    }
}
