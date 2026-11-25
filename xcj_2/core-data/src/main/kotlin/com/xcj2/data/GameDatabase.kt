package com.xcj2.data

import com.xcj2.model.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class ArmorTableFile(
    val sets: List<ArmorSetDefinition>,
    val pieces: List<ArmorPieceDefinition>
)

@Serializable
data class ConsumableAndMaterialFile(
    val consumables: List<ConsumableDefinition>,
    val materials: List<MaterialDefinition>
)

@Serializable
data class WorkshopAndShopFile(
    val recipes: List<WorkshopRecipe>,
    val shops: List<ShopDefinition>
)

@Serializable
data class BgmEntry(
    val id: String,
    val source: String,
    val assetPath: String,
    val mood: String
)

data class GameDatabase(
    val heroes: Map<String, HeroDefinition>,
    val xingXiu: Map<String, XingXiuDefinition>,
    val skills: Map<String, SkillDefinition>,
    val statusEffects: Map<String, StatusEffectDefinition>,
    val weapons: Map<String, WeaponDefinition>,
    val armorSets: Map<String, ArmorSetDefinition>,
    val armorPieces: Map<String, ArmorPieceDefinition>,
    val consumables: Map<String, ConsumableDefinition>,
    val materials: Map<String, MaterialDefinition>,
    val recipes: Map<String, WorkshopRecipe>,
    val shops: Map<String, ShopDefinition>,
    val enemies: Map<String, EnemyDefinition>,
    val bosses: Map<String, BossDefinition>,
    val quests: Map<String, QuestDefinition>,
    val glossary: Map<String, GlossaryTerm>,
    val rooms: Map<String, RoomDefinition>,
    val scripts: Map<String, ScriptDocument>,
    val chats: Map<String, PhoneChatDocument>,
    val bgmRegistry: Map<String, BgmEntry>
) {
    fun getArmorPiece(id: String): ArmorPieceDefinition? = armorPieces[id]
    fun getWeapon(id: String): WeaponDefinition? = weapons[id]

    fun createInitialWorldState(): WorldState {
        val initialHeroes = heroes.values.associate { def ->
            val unlocked = def.id == "fang" || def.id == "lu"
            val initWeapon = EquippedWeapon(def.defaultWeaponId, enhanceLevel = 0)
            val state = HeroRuntimeState(
                heroId = def.id,
                level = if (unlocked) 1 else when (def.id) {
                    "wanqing" -> 4
                    "muyunfeng" -> 20
                    "su" -> 26
                    "xiyu" -> 45
                    else -> 1
                },
                exp = 0L,
                currentHp = def.growth.baseHp,
                currentMp = def.growth.baseMp,
                unlocked = unlocked,
                equipment = EquipmentLoadout(
                    weapon = initWeapon,
                    armor = "ARM_SET00_ARMOR",
                    boots = "ARM_SET00_BOOTS"
                )
            )
            val stats = StatsRecomputer.recompute(def, state, this, FourSymbolAuraType.NONE)
            def.id to state.copy(currentHp = stats.maxHp, currentMp = stats.maxMp)
        }
        return WorldState(
            currentRoomId = "S00:R01",
            playerX = 6,
            playerY = 7,
            currentChapter = "M00",
            gold = 38L,
            starStone = 10,
            workshopLevel = 1,
            activePartyIds = listOf("fang", "lu"),
            reservePartyIds = emptyList(),
            heroes = initialHeroes,
            inventory = mapOf(
                "ITEM_SMALL_HP_PILL" to 5,
                "ITEM_ICED_AMERICANO" to 3,
                "ITEM_CARROT_DRINK" to 2,
                "ITEM_TANGHULU_BOX" to 1,
                "MAT_GOLD_1" to 4,
                "MAT_WOOD_1" to 4,
                "MAT_WATER_1" to 4,
                "MAT_FIRE_1" to 4,
                "MAT_EARTH_1" to 4
            ),
            questStages = mapOf("M00" to 1),
            unlockedAnchors = setOf("S00:R01")
        )
    }
}

object GameDataLoader {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = false
    }

    fun loadFromReader(readText: (String) -> String, listDir: (String) -> List<String>): GameDatabase {
        val heroes = json.decodeFromString<List<HeroDefinition>>(readText("tables/heroes.json"))
            .associateBy { it.id }
        val xingXiu = json.decodeFromString<List<XingXiuDefinition>>(readText("tables/xingxiu.json"))
            .associateBy { it.id }
        val skills = json.decodeFromString<List<SkillDefinition>>(readText("tables/skills.json"))
            .associateBy { it.id }
        val statusEffects = json.decodeFromString<List<StatusEffectDefinition>>(readText("tables/status_effects.json"))
            .associateBy { it.id }
        val weapons = json.decodeFromString<List<WeaponDefinition>>(readText("tables/items_weapons.json"))
            .associateBy { it.id }
        val armorFile = json.decodeFromString<ArmorTableFile>(readText("tables/items_armors.json"))
        val cmFile = json.decodeFromString<ConsumableAndMaterialFile>(readText("tables/items_consumables.json"))
        val wsFile = json.decodeFromString<WorkshopAndShopFile>(readText("tables/workshops.json"))
        val enemies = json.decodeFromString<List<EnemyDefinition>>(readText("tables/enemies.json"))
            .associateBy { it.id }
        val bosses = json.decodeFromString<List<BossDefinition>>(readText("tables/bosses.json"))
            .associateBy { it.id }
        val quests = json.decodeFromString<List<QuestDefinition>>(readText("tables/quests.json"))
            .associateBy { it.id }
        val glossary = json.decodeFromString<List<GlossaryTerm>>(readText("tables/glossary.json"))
            .associateBy { it.id }
        val rooms = json.decodeFromString<List<RoomDefinition>>(readText("tables/world_rooms.json"))
            .associateBy { it.roomId }
        val bgm = json.decodeFromString<List<BgmEntry>>(readText("tables/bgm_registry.json"))
            .associateBy { it.id }

        val scripts = buildMap {
            for (fileName in listDir("scripts").filter { it.endsWith(".json") }.sorted()) {
                val content = readText("scripts/$fileName")
                val docs = if (content.trimStart().startsWith("[")) {
                    json.decodeFromString<List<ScriptDocument>>(content)
                } else {
                    listOf(json.decodeFromString<ScriptDocument>(content))
                }
                docs.forEach { put(it.scriptId, it) }
            }
        }

        val chats = buildMap {
            for (fileName in listDir("chats").filter { it.endsWith(".json") }.sorted()) {
                val content = readText("chats/$fileName")
                val docs = if (content.trimStart().startsWith("[")) {
                    json.decodeFromString<List<PhoneChatDocument>>(content)
                } else {
                    listOf(json.decodeFromString<PhoneChatDocument>(content))
                }
                docs.forEach { put(it.chatId, it) }
            }
        }

        return GameDatabase(
            heroes = heroes,
            xingXiu = xingXiu,
            skills = skills,
            statusEffects = statusEffects,
            weapons = weapons,
            armorSets = armorFile.sets.associateBy { it.id },
            armorPieces = armorFile.pieces.associateBy { it.id },
            consumables = cmFile.consumables.associateBy { it.id },
            materials = cmFile.materials.associateBy { it.id },
            recipes = wsFile.recipes.associateBy { it.id },
            shops = wsFile.shops.associateBy { it.id },
            enemies = enemies,
            bosses = bosses,
            quests = quests,
            glossary = glossary,
            rooms = rooms,
            scripts = scripts,
            chats = chats,
            bgmRegistry = bgm
        )
    }

    fun loadFromDirectory(rootDir: File): GameDatabase = loadFromReader(
        readText = { rel -> File(rootDir, rel).readText(Charsets.UTF_8) },
        listDir = { rel ->
            val dir = File(rootDir, rel)
            if (dir.exists() && dir.isDirectory) dir.list()?.toList().orEmpty() else emptyList()
        }
    )
}
