package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.LootItem
import com.example.data.PlayerProgress
import com.example.data.WorldId

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: String = PlayerProgress.LOCAL_PLAYER_ID,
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
    val unlockedWorldsCsv: String = WorldId.FOREST.id,
    val totalEchoes: Long = 0L,
    val totalDiscoveries: Long = 0L,
    val chestsOpened: Long = 0L,
    val forestDiscovered: Long = 0L,
    val crystalDiscovered: Long = 0L,
    val cityDiscovered: Long = 0L,
    val infiniteDiscovered: Long = 0L,
    val claimedAchievementsCsv: String = "",
    val pendingIdleEnergy: Long = 0L,
    val lastActiveEpochMs: Long = System.currentTimeMillis(),
    val boostExpiresEpochMs: Long = 0L,
    // v2 Dungeon RPG fields
    val inventoryItemsCsv: String = "",
    val equippedWeaponId: String = "",
    val equippedArmorId: String = "",
    val equippedRelicId: String = "",
    val dungeonBestFloorsCsv: String = "",
    val totalMonstersDefeated: Long = 0L,
    val totalBossesDefeated: Long = 0L
) {
    fun toDomain(): PlayerProgress = PlayerProgress(
        id = id,
        displayName = displayName,
        level = level,
        xp = xp,
        gold = gold,
        echoEnergy = echoEnergy,
        blueShards = blueShards,
        amberShards = amberShards,
        chests = chests,
        runeStones = runeStones,
        powerLevel = powerLevel,
        rangeLevel = rangeLevel,
        speedLevel = speedLevel,
        luckLevel = luckLevel,
        currentWorldId = WorldId.fromId(currentWorldId).id,
        unlockedWorlds = unlockedWorldsCsv
            .split(",")
            .map { it.trim() }
            .filter { WorldId.isValid(it) }
            .distinct()
            .ifEmpty { listOf(WorldId.FOREST.id) },
        totalEchoes = totalEchoes,
        totalDiscoveries = totalDiscoveries,
        chestsOpened = chestsOpened,
        forestDiscovered = forestDiscovered,
        crystalDiscovered = crystalDiscovered,
        cityDiscovered = cityDiscovered,
        infiniteDiscovered = infiniteDiscovered,
        claimedAchievements = claimedAchievementsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct(),
        pendingIdleEnergy = pendingIdleEnergy,
        lastActiveEpochMs = lastActiveEpochMs,
        boostExpiresEpochMs = boostExpiresEpochMs,
        inventoryItems = LootItem.decodeList(inventoryItemsCsv),
        equippedWeaponId = equippedWeaponId.ifBlank { null },
        equippedArmorId = equippedArmorId.ifBlank { null },
        equippedRelicId = equippedRelicId.ifBlank { null },
        dungeonBestFloors = LootItem.decodeBestFloors(dungeonBestFloorsCsv),
        totalMonstersDefeated = totalMonstersDefeated,
        totalBossesDefeated = totalBossesDefeated
    )

    companion object {
        fun fromDomain(p: PlayerProgress, nowEpochMs: Long = System.currentTimeMillis()): PlayerProgressEntity =
            PlayerProgressEntity(
                id = PlayerProgress.LOCAL_PLAYER_ID,
                displayName = p.displayName.trim().ifBlank { "Gezgin" },
                level = p.level.coerceAtLeast(1L),
                xp = p.xp.coerceAtLeast(0L),
                gold = p.gold.coerceAtLeast(0L),
                echoEnergy = p.echoEnergy.coerceAtLeast(0L),
                blueShards = p.blueShards.coerceAtLeast(0L),
                amberShards = p.amberShards.coerceAtLeast(0L),
                chests = p.chests.coerceAtLeast(0L),
                runeStones = p.runeStones.coerceAtLeast(0L),
                powerLevel = p.powerLevel.coerceAtLeast(1L),
                rangeLevel = p.rangeLevel.coerceAtLeast(1L),
                speedLevel = p.speedLevel.coerceAtLeast(1L),
                luckLevel = p.luckLevel.coerceAtLeast(1L),
                currentWorldId = WorldId.fromId(p.currentWorldId).id,
                unlockedWorldsCsv = p.unlockedWorlds.filter { WorldId.isValid(it) }.distinct().ifEmpty { listOf(WorldId.FOREST.id) }.joinToString(","),
                totalEchoes = p.totalEchoes.coerceAtLeast(0L),
                totalDiscoveries = p.totalDiscoveries.coerceAtLeast(0L),
                chestsOpened = p.chestsOpened.coerceAtLeast(0L),
                forestDiscovered = p.forestDiscovered.coerceAtLeast(0L),
                crystalDiscovered = p.crystalDiscovered.coerceAtLeast(0L),
                cityDiscovered = p.cityDiscovered.coerceAtLeast(0L),
                infiniteDiscovered = p.infiniteDiscovered.coerceAtLeast(0L),
                claimedAchievementsCsv = p.claimedAchievements.distinct().joinToString(","),
                pendingIdleEnergy = p.pendingIdleEnergy.coerceAtLeast(0L),
                lastActiveEpochMs = nowEpochMs,
                boostExpiresEpochMs = p.boostExpiresEpochMs.coerceAtLeast(0L),
                inventoryItemsCsv = LootItem.encodeList(p.inventoryItems),
                equippedWeaponId = p.equippedWeaponId.orEmpty(),
                equippedArmorId = p.equippedArmorId.orEmpty(),
                equippedRelicId = p.equippedRelicId.orEmpty(),
                dungeonBestFloorsCsv = LootItem.encodeBestFloors(p.dungeonBestFloors),
                totalMonstersDefeated = p.totalMonstersDefeated.coerceAtLeast(0L),
                totalBossesDefeated = p.totalBossesDefeated.coerceAtLeast(0L)
            )
    }
}
