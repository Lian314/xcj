# 03. 剧情脚本引擎、手机群聊系统与全数据驱动 Schema 规范

> **核心目标**：全面淘汰第一部不可读、改错一个字节就越界崩溃的 `.cwa` / `.mid` 二进制数据与 80 条裸数字 Opcode 脚本机。本作所有游戏内容均采用**语义化 JSON + Tiled `.tmj` 标准格式**，由 **Kotlin 协程剧本虚拟机** 执行，并由 **Gradle 编译期静态校验器** 在打包前 100% 拦截数据错误。
> **返回总索引**：[README.md](../../README.md) ｜ **上一篇**：[02_核心战斗数值与全系统工程设计.md](02_核心战斗数值与全系统工程设计.md)

---

## 一、全数据驱动资产目录规范（`app/src/main/assets/game_data/`）

```text
assets/game_data/
├── tables/
│   ├── heroes.json              # 6大主角成长、初始装备、10技能习得表
│   ├── xingxiu.json             # 完整28星宿档案、主动技、4阶真言、现世喜爱零食
│   ├── skills.json              # 144技能（主角60 + 合击12 + 星宿28 + 敌/BOSS 44）
│   ├── status_effects.json      # 112正向Buff/真言 + 18负面Debuff（含模板化文案！）
│   ├── items_weapons.json       # 48把武器（6类×8阶）强化与进阶树
│   ├── items_armors.json        # 20套防具饰品（100件 + 2件套/5件套特效）
│   ├── items_consumables.json   # 丹药、现代奶茶零食、锻造材料、关键剧情道具
│   ├── workshops.json           # 天机工坊炼丹/炼器/商店配方表
│   ├── enemies.json             # 36种普通怪 + 6×4动态成长模板与掉落表
│   ├── bosses.json              # 48场 BOSS 阶段状态机与 AI 行为树配置
│   ├── quests.json              # 52个任务定义（18主线 + 28支线 + 6日常）
│   └── glossary.json            # 新手友好「星辰手账」词条库（弹窗30字梗图释义）
├── maps/
│   ├── S00_R01_dorm404.tmj      # 76张 Tiled JSON 地图（含表界/里界双图层）
│   └── ...
├── scripts/
│   ├── M00_prologue.json        # 18章主线 + 28支线 + 8结局完整事件剧本
│   └── ...
└── chats/
    ├── chat_001_group_init.json # 60+幕手机「星宿互助群」实机群聊剧本
    └── ...
```

---

## 二、核心配置表 JSON Schema 规范（附实机样例）

### 1. 完整 28 星宿配置（`tables/xingxiu.json`）
```json
{
  "id": "XX00_FANG_RI_TU",
  "index": 0,
  "name": "房日兔",
  "palace": "EAST_QINGLONG",
  "legacySpriteId": "spr_157",
  "modernPortrait": "portraits/xx_fangritu.webp",
  "modernTitle": "售货机闯入者 / 群主兔大姐",
  "apCostPerBattle": 2,
  "activeSkillId": "SK_XX_00_XIAGUANG",
  "mantraIds": ["BF_SPD_1", "BF_POST_HEAL", "BF_SPD_3", "BF_MAXHP_2"],
  "favoriteSnacks": ["ITEM_CARROT_DRINK", "ITEM_MILKTEA_TARO"],
  "snackQuips": {
    "ITEM_CARROT_DRINK": "算你小子有良心！比星宿宫那帮老头子发的工作餐强一百倍！"
  },
  "acquireSource": { "type": "MAIN_QUEST", "questId": "M00" },
  "fallbackHint": "主线序章必得"
}
```

### 2. 任务状态机配置（`tables/quests.json` · 支持多阶段与零永久错过兜底）
```json
{
  "id": "SQ04_V_ME_50",
  "category": "SIDE",
  "title": "V我50，东山再起",
  "chapterUnlock": "M05",
  "isMissable": false,
  "fallbackRedirectScene": "S03_R01_NIGHT_MARKET",
  "summary": "老城古玩巷出现一名卖“修仙盲盒”的熟悉墨镜奸商，识破他的套路吧。",
  "stages": [
    { "stageId": 1, "objective": "前往老城古玩巷调查神秘盲盒摊", "tracker": { "mapId": "S03_R02", "x": 14, "y": 9 } },
    { "stageId": 2, "objective": "击败显露真身的氐土貉", "tracker": { "mapId": "S03_R02", "x": 14, "y": 9 } }
  ],
  "rewards": {
    "exp": 4500,
    "money": 2000,
    "starStone": 15,
    "unlockXingXiu": "XX05_DI_TU_HE",
    "items": [{ "itemId": "ACC_LUCKY_CHARM", "qty": 1 }]
  }
}
```

### 3. 富文本排版语法规范（彻底消灭第一部 `#RRGGBB` 吞字 Bug #25！）
第一部用裸 `#` 开头读取后 6 字符导致轩明子血书出现孤立 `#` 时直接吞掉 6 个汉字。本作采用 **严格闭合的标签语法（XML-lite RichText Parser）**，且在编译期强制校验闭合：
- `<em c="gold">二十八星宿</em>`：高亮关键词；
- `<thought>心想：这不会又是徐教授的陷阱吧？</thought>`：斜体浅蓝内心独白；
- `<term id="GL_SUOXINGSHI">索星石</term>`：自动绑定「星辰手账」新手气泡词条；
- `<shake>轰隆——！</shake>`：文本抖动微动效；
- 普通字符 `#`（如话题 `#疯狂星期四#`）按纯字面文本渲染，永不误解析！

---

## 三、协程剧本虚拟机（`ScriptRunner`）指令体系

告别第一部 `CWAEventScript.java` 的 80 条数字 Opcode + `mark[30]` 裸 `goto` 跳转！本作采用 **结构化 JSON AST + Kotlin `suspend` 协程解释器**，原生支持嵌套 `If / Switch / Choice / Parallel` 块，永不发生 `case 11 break` NPE 或标签越界！

### 1. 标准剧本 JSON 范例（对照序章 `M00` 售货机演出）
```json
{
  "scriptId": "S00_M00_VENDING_MACHINE",
  "trigger": {
    "type": "INTERACT_ACTOR",
    "actorId": "PROP_VENDING_MACHINE",
    "condition": "quest.M00.stage == 2 && !flags.metFangRiTu"
  },
  "steps": [
    { "op": "LOCK_INPUT" },
    { "op": "PLAY_SFX", "sfxId": "sfx_glitch_spark" },
    { "op": "SHADER_PULSE", "effect": "STAR_RIFT_GLITCH", "durationMs": 600 },
    {
      "op": "PARALLEL",
      "actions": [
        { "op": "CAM_SHAKE", "intensity": 8, "durationMs": 400 },
        { "op": "SPAWN_ACTOR", "actorId": "NPC_FANGRITU", "x": 12, "y": 8, "anim": "pop_out" }
      ]
    },
    {
      "op": "SAY",
      "speaker": "房日兔",
      "portrait": "fangritu",
      "emotion": "angry",
      "side": "RIGHT",
      "text": "呸呸呸！什么破时空通道！落点精度差了三公里，差点把本大姐卡在冰红茶货道里闷死！",
      "glossaryTags": ["GL_FANGRITU"]
    },
    {
      "op": "CHOICE",
      "prompt": "面对从自动售货机里蹦出来的墨镜兔子，你的第一反应是：",
      "options": [
        {
          "id": "opt_calm",
          "text": "兔大姐？！你怎么连两倍高清贴图都一起带过来了？",
          "effects": [{ "op": "ADD_STAT", "key": "humanity_spark", "delta": 2 }],
          "steps": [
            { "op": "SAY", "speaker": "房日兔", "portrait": "fangritu", "emotion": "smug", "side": "RIGHT", "text": "少贫嘴！惜雨在天上把星辰大阵掀了，二十八宿全掉你这儿啦！" }
          ]
        },
        {
          "id": "opt_worry",
          "text": "先别管冰红茶了！惜雨在星宿宫怎么样了？！",
          "effects": [{ "op": "ADD_BOND", "hero": "xiyu", "delta": 4 }],
          "steps": [
            { "op": "SAY", "speaker": "房日兔", "portrait": "fangritu", "emotion": "normal", "side": "RIGHT", "text": "放心，你家那只小狐狸可比你精明多了——她直接来了波删库跑路！" }
          ]
        }
      ]
    },
    { "op": "GRANT_XINGXIU", "xingXiuId": "XX00_FANG_RI_TU" },
    { "op": "START_BATTLE", "battleId": "BATTLE_M00_TUTORIAL", "allowFlee": false, "canLose": false },
    { "op": "SET_FLAG", "key": "metFangRiTu", "value": true },
    { "op": "ADVANCE_QUEST", "questId": "M00", "toStage": 3 },
    { "op": "TRIGGER_PHONE_CHAT", "chatId": "CHAT_001_GROUP_INIT", "mode": "NOTIFY_BADGE" },
    { "op": "UNLOCK_INPUT" }
  ]
}
```

### 2. 剧本核心指令总目录（精确 42 条高内聚指令，覆盖第一部全部 80 指令并大幅扩展！）

| 类别 | 指令名（`op`） | 数量 | 语义说明 |
| :--- | :--- | :---: | :--- |
| **演出与对话** | `SAY` / `NARRATOR` / `ROLL_CREDITS` / `SHOW_CG` / `SHOW_BANNER` | 5 | 支持双侧立绘、8 种表情差分、打字机加速、手账词条气泡、高清 CG 插画与片尾滚屏 |
| **分支与流控** | `LOCK_INPUT` / `UNLOCK_INPUT` / `CHOICE` / `IF` / `SWITCH` / `CALL_SCRIPT` / `PARALLEL` / `WAIT` | 8 | 玩家输入锁与结构化块级控制流 + 并发时间轴演出（移动+震屏+特效同步触发） |
| **镜头与特效** | `CAM_MOVE` / `CAM_FOLLOW` / `CAM_SHAKE` / `FADE_SCREEN` / `SHADER_PULSE` / `TOGGLE_RIFT_LAYER` | 6 | 完整支持现世表界 ↔ 星隙里界强制切换与赛博星光滤镜 |
| **实体与地图** | `SPAWN_ACTOR` / `DESPAWN_ACTOR` / `MOVE_ACTOR` / `PLAY_ANIM` / `CHANGE_MAP` | 5 | 自动 A* 寻路移动、多精灵并行编排、安全无闪烁切图 |
| **音频控制** | `PLAY_BGM` / `STOP_BGM` / `PLAY_SFX` | 3 | 带 800ms Crossfade 淡入淡出，彻底废除第一部“用越界 BGM 6 充当静音”的怪癖 |
| **RPG 系统操作** | `ADD_HERO` / `REMOVE_HERO` / `SET_HERO_MIN_LV` / `GRANT_XINGXIU` / `GRANT_REWARD` / `CONSUME_ITEM` / `START_BATTLE` / `OPEN_SHOP` / `OPEN_WORKSHOP` | 9 | 全部经过事务化领域服务执行，自动刷新属性面板与任务追踪 |
| **剧情状态与社交** | `SET_FLAG` / `ADD_BOND` / `ADD_STAT` / `ADVANCE_QUEST` / `TRIGGER_PHONE_CHAT` / `UNLOCK_ENDING` | 6 | 驱动双女主好感、双姝同心度、理念轴、手机群聊推送与 8 大结局画廊解锁 |

### 3. 安全条件表达式引擎（`ConditionEvaluator`）
使用轻量化纯 Kotlin 递归下降表达式解析器（零反射、零 JavaScript 引擎开销），支持：
- 变量命名空间：
  - `quest.<id>.stage`、`party.has('<heroId>')`、`item.count('<id>')`、`ending.unlocked('<id>')`
  - `xingxiu.count`、`xingxiu.has('<id>')`
  - `bond.<wanqing|xiyu|team|lu|muyunfeng|su>`
  - `stats.<humanity_spark|celestial_order|dual_harmony>`
  - `flags.<key>`（含 8 结局核心布尔标志：`accepted_tianshu_m12`、`lingshuanghua_alive`、`balance_covenant`、`fengdu_reincarnated`、`startup_pact`、`beat_B20`）
- 运算符：`&&`、`||`、`!`、`==`、`!=`、`>`、`>=`、`<`、`<=`、`+`、`-` 及括号分组。

---

## 四、手机「星宿互助群（PhoneChat）」专用 Schema 与交互引擎

手机群聊不仅是大段玩梗日常的载体，更是低侵入式的**支线派发器与新人科普窗**：

```json
{
  "chatId": "CHAT_024_CRAZY_THURSDAY",
  "channel": "XINGXIU_GROUP",
  "unlockCondition": "quest.M08.stage >= 3",
  "messages": [
    { "type": "SYSTEM", "text": "星君已离线(信号1G) 已改名为 胡惜雨(现世5G满格)" },
    { "type": "MSG", "sender": "xiyu", "delayMs": 900, "text": "另有一事请教。方才路过酒肆见招牌写着“疯狂星期四，V我50”，此乃何种献祭仪式？" },
    { "type": "MSG", "sender": "fang", "delayMs": 700, "text": "……噗！！刚喝进嘴里的可乐全喷在阿远屏幕上了！！" },
    { "type": "STICKER", "sender": "fangritu", "stickerId": "stk_rabbit_laugh" },
    { "type": "VOICE_TO_TEXT", "sender": "muyunfeng", "durationSec": 6, "text": "各喂盗友，请问老抽和生抽哪个更适合滋养剑灵？" },
    {
      "type": "PLAYER_REPLY",
      "options": [
        { "text": "别听氐土貉瞎忽悠！今晚我请全员吃原味鸡！", "bondDelta": { "xiyu": 3, "wanqing": 2 }, "replyChain": [ "..." ] },
        { "text": "慕兄先把老抽放下，那玩意儿倒剑上要生锈的！", "bondDelta": { "muyunfeng": 4 }, "replyChain": [ "..." ] }
      ]
    }
  ]
}
```
- **用户体验细节**：收到新群聊时仅在探索界面的手机图标亮起**红点气泡（不强行打断跑图/战斗！）**，玩家随时点开即可像刷真实群消息一样按打字气泡节拍阅读、发回复、收藏表情包，全部历史群聊永久保留可随时回味！

---

## 五、Tiled `.tmj` 地图双界标准约定

使用开源免费编辑器 **Tiled Map Editor** 制作全部 76 张房间地图，统一遵循以下图层规范：
1. `Tile Layer: real_ground` / `real_decor`（现世地面与装饰）
2. `Tile Layer: rift_ground` / `rift_decor`（星隙覆盖层，开星瞳时渲染）
3. `Tile Layer: overhead`（屋顶/树冠/路灯顶部遮挡层，高于角色头顶）
4. `Tile Layer: collision_real` & `collision_rift`（0=可通行，1=阻挡，2=仅御剑飞行可越过）
5. `Object Layer: entities`（按标准属性配置）：
   - `Door`：`targetMapId`, `targetSpawnId`, `requireRift`（是否仅在星隙可见的隐藏门！）
   - `Chest`：`chestId`（全局唯一语义串）, `tier`（普通/极品/星隙隐藏）, `lootId`
   - `Npc`：`npcId`, `spriteId`, `scriptId`, `showCondition`
   - `TriggerZone`：`triggerId`, `scriptId`, `once`
   - `EnemySpawn`：`encounterPoolId`, `minLv`, `maxLv`, `riftOnly`

---

## 六、Gradle 编译期静态内容校验器（`:tools:content-validator`）

为了将第一部那种“发包上线后才发现 `PRISE(13)` 领不到奖、`boxID` 冲突、`#` 吞字、死锁无法进真结局”的事故降为 **0%**，我们在 Gradle 中注册强制校验任务 `./gradlew validateGameContent`（绑定至 `preBuild` 与 `check`）：

| 校验规则编号 | 检查内容 | 拦截的历史典型 Bug |
| :---: | :--- | :--- |
| `LINT-01` | JSON Schema 严格反序列化与字段范围校验 | 数值越界、必填字段缺失 |
| `LINT-02` | 全表外键引用完整性（`skillId`/`itemId`/`xingXiuId`/`mapId`/`portraitId`/`bgmId` 必须真实存在） | 第一部 `T35 PRISE(13)` 无效类别 |
| `LINT-03` | 全世界 76 张地图中 `chestId`、`triggerId`、`doorTarget` 全局唯一且双向连通 | 第一部 `boxID 157~160` 重复冲突 |
| `LINT-04` | 所有 28 星宿均存在至少 1 条有效 `GRANT_XINGXIU` 路径且 `isMissable == false` | 防止 28 星宿收集断链 |
| `LINT-05` | 富文本标签闭合性与词条 ID (`<term id="...">`) 存在性校验 | 第一部轩明子血书 `#` 吞字 |
| `LINT-06` | 所有 `ConditionEvaluator` 条件表达式静态语法与变量名校验 | 拼写错误导致分支永远进不去 |
| `LINT-07` | 技能/Buff 文案模板参数一致性检查 | 第一部 `物伤5` 写 100% 实为 50% |
| `LINT-08` | **静态可达性图验证（Graph Reachability Test）**：模拟探索从 `M00` 出发，自动验证全部 **52 个任务** 与 **8 大结局** 在数学上均可合法达成，无死锁孤岛！ | 防止高复杂度多分支出现逻辑死胡同 |
