package com.xcj2.data

/**
 * Single source of truth mapping portrait keys, phone-chat senders, XingXiu IDs,
 * battle backdrops, and enemy/boss spriteIds to real files inside `app/src/main/assets/`.
 * Shared by `:app` UI rendering AND `:tools:content-validator` compile-time LINT-11 verification.
 */
object AssetPortraitResolver {

    /**
     * Resolves any portrait key used in `scripts/`, `heroes.json`, `xingxiu.json`, or `phone_chats.json`
     * to a concrete relative asset path under `app/src/main/assets/`.
     */
    fun resolvePortraitPath(portraitKey: String?): String? {
        if (portraitKey.isNullOrBlank()) return null
        val key = portraitKey.trim()
        if (key.startsWith("legacy_ported/")) {
            return key
        }
        if (key.startsWith("art_generated/")) {
            val fileName = key.removePrefix("art_generated/").lowercase()
            if (fileName in setOf(
                    "hero_lu.png",
                    "hero_muyunfeng.png",
                    "hero_su.png",
                    "npc_xu.png",
                    "npc_ling.png",
                    "npc_suxinglan.png",
                    "npc_guci.png",
                    "npc_xingnian.png",
                    "npc_wangruoli.png",
                    "npc_laolu.png",
                    "npc_yanluo.png",
                    "npc_foxking.png",
                    "xx_xx14.png",
                    "xx_xx15.png",
                    "xx_xx16.png",
                    "xx_xx17.png",
                    "xx_xx18.png",
                    "xx_xx19.png",
                    "xx_xx20.png",
                    "xx_xx21.png",
                    "xx_xx22.png",
                    "xx_xx23.png",
                    "xx_xx24.png",
                    "xx_xx25.png",
                    "xx_xx26.png",
                    "xx_xx27.png",
                    "title_starfall_bg.jpg",
                    "bg_battle_urban.jpg",
                    "bg_battle_night_market.jpg",
                    "bg_battle_rift.jpg",
                    "bg_battle_cyber.jpg",
                    "bg_battle_celestial.jpg",
                    "bg_ending_reunion.jpg",
                    "bg_ending_reunion_v2.jpg"
                )
            ) {
                return key
            }
        }
        val normalized = key.removePrefix("art_generated/").substringBefore(".")
        return when (normalized.lowercase()) {
            // 6 Playable Heroes: 100% distinct transparent RGBA PNG cutouts (3 Part 1 HD + 3 Part 2 AI cutouts)
            "hero_fang", "fang" -> "legacy_ported/sprites/spr_139_f0.png"
            "hero_wanqing", "wanqing" -> "legacy_ported/sprites/spr_149_f0.png"
            "hero_xiyu", "xiyu" -> "legacy_ported/sprites/spr_148_f0.png"
            "hero_lu", "lu" -> "art_generated/hero_lu.png"
            "hero_muyunfeng", "muyunfeng" -> "art_generated/hero_muyunfeng.png"
            "hero_su", "su" -> "art_generated/hero_su.png"

            // Major NPCs, Antagonists & Supporting Cast -> Bespoke transparent PNG cutouts + matched Part 1 HD cutouts
            "npc_xu", "xu", "prof_xu" -> "art_generated/npc_xu.png"
            "npc_ling", "ling", "lingshuanghua" -> "art_generated/npc_ling.png"
            "npc_suxinglan", "suxinglan" -> "art_generated/npc_suxinglan.png"
            "npc_guci", "guci" -> "art_generated/npc_guci.png"
            "npc_emperor", "emperor", "xiandi" -> "legacy_ported/sprites/spr_151_f0.png"
            "npc_queen", "queen", "xiwangmu" -> "legacy_ported/sprites/spr_155_f0.png"
            "npc_qingning", "qingning", "huqingning" -> "legacy_ported/sprites/spr_154_f0.png"
            "npc_wangruoli", "wangruoli" -> "art_generated/npc_wangruoli.png"
            "npc_qiuyuelan", "qiuyuelan" -> "legacy_ported/sprites/spr_156_f0.png"
            "npc_xuanmingzi", "xuanmingzi" -> "legacy_ported/sprites/spr_152_f0.png"
            "npc_laolu", "laolu" -> "art_generated/npc_laolu.png"
            "foxking", "npc_foxking" -> "art_generated/npc_foxking.png"
            "yanluo", "npc_yanluo" -> "art_generated/npc_yanluo.png"
            "npc_clerk", "clerk", "npc_lurenjia", "lurenjia" -> "legacy_ported/sprites/spr_153_f0.png"
            "npc_xingnian", "xingnian" -> "art_generated/npc_xingnian.png"

            // Classic 14 XingXiu (East Qinglong + West Baihu): XX00..XX13 -> legacy HD sprites
            "xx_xx00", "xx00", "xx_00", "fangritu" -> "legacy_ported/sprites/spr_157_f0.png"
            "xx_xx01", "xx01", "xx_01", "loujingou" -> "legacy_ported/sprites/spr_158_f0.png"
            "xx_xx02", "xx02", "xx_02", "biyuewu" -> "legacy_ported/sprites/spr_159_f0.png"
            "xx_xx03", "xx03", "xx_03", "jishuibao" -> "legacy_ported/sprites/spr_160_f0.png"
            "xx_xx04", "xx04", "xx_04", "weihuohu" -> "legacy_ported/sprites/spr_161_f0.png"
            "xx_xx05", "xx05", "xx_05", "dituhe" -> "legacy_ported/sprites/spr_162_f0.png"
            "xx_xx06", "xx06", "xx_06", "shenshuiyuan" -> "legacy_ported/sprites/spr_163_f0.png"
            "xx_xx07", "xx07", "xx_07", "maoriji" -> "legacy_ported/sprites/spr_164_f0.png"
            "xx_xx08", "xx08", "xx_08", "xinyuehu" -> "legacy_ported/sprites/spr_165_f0.png"
            "xx_xx09", "xx09", "xx_09", "zuihuohou" -> "legacy_ported/sprites/spr_166_f0.png"
            "xx_xx10", "xx10", "xx_10", "kangjinlong" -> "legacy_ported/sprites/spr_167_f0.png"
            "xx_xx11", "xx11", "xx_11", "kuimulang" -> "legacy_ported/sprites/spr_168_f0.png"
            "xx_xx12", "xx12", "xx_12", "weituzhi" -> "legacy_ported/sprites/spr_169_f0.png"
            "xx_xx13", "xx13", "xx_13", "jiaomujiao" -> "legacy_ported/sprites/spr_170_f0.png"

            // New 14 XingXiu (South Zhuque + North Xuanwu): 100% bespoke transparent PNG cutouts (XX14..XX27)
            "xx_xx14", "xx14", "xx_14", "weiyueyan" -> "art_generated/xx_xx14.png"
            "xx_xx15", "xx15", "xx_15", "jingmuan" -> "art_generated/xx_xx15.png"
            "xx_xx16", "xx16", "xx_16", "shihuozhu" -> "art_generated/xx_xx16.png"
            "xx_xx17", "xx17", "xx_17", "yihuoshe" -> "art_generated/xx_xx17.png"
            "xx_xx18", "xx18", "xx_18", "doumuxie" -> "art_generated/xx_xx18.png"
            "xx_xx19", "xx19", "xx_19", "xingrima" -> "art_generated/xx_xx19.png"
            "xx_xx20", "xx20", "xx_20", "zhangyuelu" -> "art_generated/xx_xx20.png"
            "xx_xx21", "xx21", "xx_21", "xurishu" -> "art_generated/xx_xx21.png"
            "xx_xx22", "xx22", "xx_22", "bishuiyu" -> "art_generated/xx_xx22.png"
            "xx_xx23", "xx23", "xx_23", "liutuzhang" -> "art_generated/xx_xx23.png"
            "xx_xx24", "xx24", "xx_24", "niujinniu" -> "art_generated/xx_xx24.png"
            "xx_xx25", "xx25", "xx_25", "guijinyang" -> "art_generated/xx_xx25.png"
            "xx_xx26", "xx26", "xx_26", "nutufu" -> "art_generated/xx_xx26.png"
            "xx_xx27", "xx27", "xx_27", "zhenshuiyin" -> "art_generated/xx_xx27.png"

            else -> null
        }
    }

    /**
     * Resolves an enemy or boss combatant to a concrete visual sprite/portrait asset path.
     */
    fun resolveEnemyOrBossSpritePath(bossId: String?, enemyId: String?, spriteId: String?): String {
        if (!bossId.isNullOrBlank()) {
            return when (bossId.uppercase()) {
                "B00" -> "legacy_ported/sprites/spr_100_f0.png"
                "B01" -> "legacy_ported/sprites/spr_158_f0.png"
                "B02" -> "legacy_ported/sprites/spr_96_f0.png"
                "B03", "B11" -> "legacy_ported/sprites/spr_114_f0.png"
                "B04" -> "legacy_ported/sprites/spr_120_f0.png"
                "B05" -> "legacy_ported/sprites/spr_93_f0.png"
                "B06" -> "legacy_ported/sprites/spr_107_f0.png"
                "B07" -> "legacy_ported/sprites/spr_102_f0.png"
                "B08" -> "legacy_ported/sprites/spr_106_f0.png"
                "B09" -> "legacy_ported/sprites/spr_107_f0.png"
                "B10" -> "legacy_ported/sprites/spr_121_f0.png"
                "B12", "B18", "B19" -> "legacy_ported/sprites/spr_122_f0.png"
                "B13" -> "legacy_ported/sprites/spr_102_f0.png"
                "B14" -> "legacy_ported/sprites/spr_106_f0.png"
                "B15" -> "legacy_ported/sprites/spr_64_f0.png"
                "B16" -> "legacy_ported/sprites/spr_107_f0.png"
                "B17" -> "legacy_ported/sprites/spr_119_f0.png"
                "B20" -> "legacy_ported/sprites/spr_118_f0.png"
                "B47" -> "legacy_ported/sprites/spr_117_f0.png"
                else -> {
                    val idx = bossId.removePrefix("B").toIntOrNull() ?: 0
                    val bossPool = listOf(
                        "legacy_ported/sprites/spr_106_f0.png",
                        "legacy_ported/sprites/spr_107_f0.png",
                        "legacy_ported/sprites/spr_114_f0.png",
                        "legacy_ported/sprites/spr_115_f0.png",
                        "legacy_ported/sprites/spr_116_f0.png",
                        "legacy_ported/sprites/spr_117_f0.png",
                        "legacy_ported/sprites/spr_118_f0.png",
                        "legacy_ported/sprites/spr_119_f0.png",
                        "legacy_ported/sprites/spr_120_f0.png",
                        "legacy_ported/sprites/spr_121_f0.png",
                        "legacy_ported/sprites/spr_122_f0.png",
                        "legacy_ported/sprites/spr_95_f0.png",
                        "legacy_ported/sprites/spr_96_f0.png",
                        "legacy_ported/sprites/spr_97_f0.png"
                    )
                    bossPool[idx % bossPool.size]
                }
            }
        }
        val eIdx = enemyId?.removePrefix("E")?.toIntOrNull()
            ?: spriteId?.filter { it.isDigit() }?.toIntOrNull()
            ?: 0
        val enemyPool = listOf(
            "legacy_ported/sprites/spr_99_f0.png",
            "legacy_ported/sprites/spr_100_f0.png",
            "legacy_ported/sprites/spr_101_f0.png",
            "legacy_ported/sprites/spr_102_f0.png",
            "legacy_ported/sprites/spr_103_f0.png",
            "legacy_ported/sprites/spr_104_f0.png",
            "legacy_ported/sprites/spr_105_f0.png",
            "legacy_ported/sprites/spr_87_f0.png",
            "legacy_ported/sprites/spr_88_f0.png",
            "legacy_ported/sprites/spr_89_f0.png",
            "legacy_ported/sprites/spr_90_f0.png",
            "legacy_ported/sprites/spr_91_f0.png",
            "legacy_ported/sprites/spr_92_f0.png",
            "legacy_ported/sprites/spr_93_f0.png",
            "legacy_ported/sprites/spr_95_f0.png",
            "legacy_ported/sprites/spr_96_f0.png",
            "legacy_ported/sprites/spr_97_f0.png",
            "legacy_ported/sprites/spr_98_f0.png",
            "legacy_ported/sprites/spr_108_f0.png",
            "legacy_ported/sprites/spr_109_f0.png",
            "legacy_ported/sprites/spr_110_f0.png",
            "legacy_ported/sprites/spr_111_f0.png",
            "legacy_ported/sprites/spr_112_f0.png",
            "legacy_ported/sprites/spr_113_f0.png"
        )
        return enemyPool[eIdx % enemyPool.size]
    }

    /**
     * Selects a themed 16:9 battle backdrop from the current sceneId / rift mode / boss context.
     */
    fun resolveBattleBackdrop(sceneId: String?, isRift: Boolean, isBoss: Boolean): String = when {
        sceneId in setOf("S12", "S13", "S14", "S15") -> "art_generated/bg_battle_celestial.jpg"
        sceneId in setOf("S05", "S06", "S11") -> "art_generated/bg_battle_cyber.jpg"
        sceneId == "S02" || isRift -> "art_generated/bg_battle_rift.jpg"
        sceneId in setOf("S01", "S03") -> "art_generated/bg_battle_night_market.jpg"
        sceneId in setOf("S07", "S08", "S09", "S10") && isBoss -> "art_generated/bg_battle_celestial.jpg"
        else -> "art_generated/bg_battle_urban.jpg"
    }
}
