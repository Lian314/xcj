# 第 2 步：核心逻辑梳理

> 代码路径以 `src/sources/` 为根；行号基于当前反编译结果（`--no-replace-consts` 版）。

## 1. 启动链

```
AndroidManifest (LAUNCHER: com.vicky.gameplugin.LewanPluginActivity)   ← 推广壳，第 3 步已删除
        │  （真实游戏入口）
        ▼
com.cwa.xcj.fxsd.XCJActivity  extends  javax.microedition.lcdui.CwaActivity
        │  onCreate → CwaActivity.onCreate
        ▼
CwaActivity.onCreate()                       javax/microedition/lcdui/CwaActivity.java
   ├─ killBackgroundProcess()  （杀后台进程，Android 14 上建议删除）
   ├─ initLayout() / initActivity() / initDevice(device.properties)
   ├─ MIDletManager.requestMIDletLauncher()  → 读 assets/META-INF/MANIFEST.MF
   │        `MIDlet-1: Hello World,/icon.png,com.GameMIDLet`
   └─ setContentView(Display.getCanvas().getView())
                │
                ▼
com.GameMIDLet  (MIDlet)  →  new MainCanvas(...)  →  _thread.start()
                ▼
com.MainCanvas (Canvas, Runnable)  →  GameManager.getInstance().start()
```

- `GameMIDLet` 只负责创建 `MainCanvas`（`com/GameMIDLet.java`）。
- `MIDletManager` 用反射 `Class.forName("com.GameMIDLet").newInstance()` 启动，说明这套代码是
  J2ME MIDP 游戏 + Android 兼容层（`javax.microedition.*`、`com.CWA2DAPI`）。
- `CwaActivity` 同时是 J2ME `Display/Canvas` 与 Android `Activity/SurfaceView` 的桥。

## 2. 主循环

`com/MainCanvas.java`：

```java
public void run() {
    while (mgr.getState() > 1) {
        long t1 = System.currentTimeMillis();
        gameCount++;
        mgr.update();       // 逻辑
        repaint();          // 标记重绘
        serviceRepaints();  // 空实现，真正绘制在 SurfaceView 回调
        ...
        Thread.sleep(60ms - elapsed);   // CWACommon.setFPS(60) 是“每帧毫秒预算”
    }
    _midlet.destroyApp(true);
}
```

- **注意**：`CWACommon.setFPS(60)` 里的 60 是**毫秒/帧**，实际约 **16.7 帧/秒**，不是 60 FPS。
  若要 60 FPS，应把预算改为 16（并给常量改名）。
- 每帧末尾还会调用 `MenuUI.stoveUpdate(...)`（炼丹/炼器计时）并扫描
  `CWADataManager.taskComTime`（限时任务）。
- 绘制：`MainView.updateView()` 把 640×360 的离屏 `Bitmap(RGB_565)` 用
  `drawBitmap(..., paint)` 缩放到设备分辨率（`paint.setFilterBitmap(true)`，双线性，偏糊）。

## 3. 状态机（GameManager）

`com/GameManager.java` 的 `_gameState` + `update()` / `render()`：

| state | 含义 | update 做什么 |
| --- | --- | --- |
| 1 | 停止 | `MainCanvas` 循环退出 |
| 2 | 暂停 | 按键/触摸恢复 |
| 3 | 初始化 | `init()` 加载所有数据表，成功后进 6 |
| 6 | 标题/LOGO | 按键进 7，`initMenu()` |
| 7 | 进入主菜单 | 1 帧后切 8 |
| 8 | 主菜单 | `keyMenu()`（开始/读档/设置/帮助…） |
| 9/10 | 战斗 | `CWAEventScript.update()` + `GameBattle.update()` |
| 11 | 场景加载 | `gameLoading()` 分步加载（见下） |
| 12/13 | 厂商 LOGO | 显示 `/data/logo/02.png` 等 |
| 14/15 | 开场 CG | 文字滚动，可跳过 |
| 16/17 | 剧情/过场 | `MenuUI` + `Dialog` + `CWAEventScript` + `sceneUpdate()` |
| 19 | 自由行走 | `HeroControl.update()` + 跟随/寻路/碰撞 |
| 20 | 内置商店（原计费） | `Sms.update()`，第 3 步已改为免费领取 |
| 21 | 存/读档界面 | `rmsUpdate()` |
| 22 | 设置（音乐/音效） | `keySet()` |
| 23/24 | 帮助/关于 | `keyHelpAbout()` |
| 25 | 黑屏过场 | 仅渲染 |

`setState(byte)` 会按状态切换输入监听者：19 → `HeroControl`，17 → `CWAEventScript`，
10 → `GameBattle`，20 → `Sms`。

### 场景加载（state 11，`GameManager.gameLoading()`）

按 `_GMCount` 分步执行，避免单帧卡顿：

1. 停音乐 → 读档/新游戏初始化
2. `GameWorld.loadRoomEnemyID()`（`/data/sEenemyID/<scene>/<room>.cwa`）
3. `GameWorld.loadTrackerData()`（`/data/t/<scene>/<room>.cwa`，任务箭头路径点）
4. `CWADataManager.loadRoomEvent(scene, room, "/data/world/Scenes/")`
5. `GameWorld.loadWorldActorSprite()` 按 `roomActor[i][0]` 实例化
   `SpriteNpc/SpriteDoor/SpriteEnemy/SpriteProp/SpriteHero/SpriteBiuld/SpriteTrigger`
6. `eventDataCheck()` 预处理事件（选项、标记、条件 NPC）
7. 预加载 `MenuUI` 资源、控制 UI、初始化寻路 `CWAAStar`、`setSenceColData()` 重建碰撞图
8. `CWAEventScript.checkGameMode()` → 切 17/19

## 4. 世界/场景

- `com/GameWorld.java`：静态数据加载器 + 房间进入/离开 + 屏幕渐暗转场
  （`openShutter/closeShutter/setScreenDark`）。
- `CWAMap`（`com/CWA2DAPI/cwabase2d/CWAMap.java`）：
  - `/data/map/map_<id>.mid`：版本、modId、地图宽高（格）、**tileWidth=40**、层数、每层 tile 索引
  - `/data/mod/mod_<id>.mid`：tile 模块表（每项 5 个 short：图集索引、srcX、srcY、w、h）
  - 绘制走 `graphics.drawRegion(...)`，支持 8 种翻转/旋转（`transforms`）
  - 相机 `CWACamera` 跟随主角，`CWAMap.setScreen()` 维护可视区域
- `CWADataManager`：全局运行时数据（`worldSprite`、`roomEvent`、`roomActor`、
  `objectSpriteIndex`、`taskInfo`、`skill`、`gameItem`、`XingXiuPro`…）。
- 精灵：`CWASprite` + `CWASpDataManager`
  - `/data/spr/spr_<i>`：大端 short 序列（modules / frames / actions / beattData / attData / viewRect）
  - `/data/img/img_<n>.png`：图集（285 张，8-bit 调色板为主）
  - `drawModule()` → `graphics.drawRegion(img, srcX, srcY, srcW, srcH, transform, dstX, dstY, 20)`
  - 深度排序：`GameManager.spriteSort()` 按 actorY 排序后绘制

## 5. 战斗（GameBattle）

`com/GameBattle.java`（4170 行）是回合制战斗核心：

- 战斗实体：`maxHero` 个英雄 + `maxEnemy` 个敌人，统一编号
  （0..maxHero-1 英雄，maxHero.. 敌人）。
- 行动队列：`sprAct[n][4]`，按 `spriteSpeed`（速度）排序决定出手顺序；
  `fightLogic()` 按 `atkType` 分派：物理攻击 / 法术 / 使用丹药 / 逃跑 / 合击等。
- 战斗子状态 `curState`（`FIGHT_*` 常量）：
  `FIGHT_WAIT=-1, HERO=0, CONSOLE=1, ENEMY=2, SKILL=3, ITEM=5, SHOP=6, FIGHT=7,
  ESC=10, WIN=11, LOST=12, KILLALL=13, LOADING=14, RUN=15, LOSE_PRO=16,
  KILL_PRO=17, TRIGXX_SKILL=18`。
- 伤害/命中：`getATKType`、`getAtkVal`、`getHeroAtkVal`、`getEnemyAtkVal`、
  `isMiss`、`isImmunoHurt`、`checkBuff`。
- Buff/Debuff：`buff_Hero`、`buff_Enemy`，常量覆盖五行增伤/免疫/反弹、
  连击、吸血吸蓝、减速、封印、睡眠、灼烧等（`BUFF_*` / `DEBUFF_*`）。
- 星宿系统：`HeroControl.heroXXID`、`CWADataManager.XingXiuPro`、
  `initHeroXXSkill()` 在每回合按概率自动释放星宿法术。
- 结算：`initFightWin()` 发经验/金钱/掉落；`keyLost()` 处理失败/复活。
- 战斗入口：剧情指令 `_type=42`（BOSS 战）→ `setState(10)`；
  普通遇敌由 `SpriteEnemy` 碰撞触发。

## 6. 剧情/任务/对话

- `com/CWAEventScript.java`（约 1200 行）是一个**脚本虚拟机**：
  `update()` 里 `while (runScript)` 按 `eventItem[_type]` 解释指令，约 70 种：
  - 9：对话（`Dialog.initDialog`）
  - 11/13/14：选项、跳转标记
  - 4/5：镜头移动/跟随
  - 8：结束剧情，回到自由行走（state 19）
  - 25：任务状态更新
  - 39：切换场景/房间（`sceneID/roomID/nextSceneX/nextSceneY`）
  - 40：获得奖励（`Dialog.initGetPrise`）
  - 41：原“正版验证”门禁（第 3 步已改为永远通过）
  - 42：进入 BOSS 战
  - 46/47：触发器开关；48：好感度；49：NPC 动作
  - 18/20/21/22/23/24：NPC 移动、等待、雾/表情特效
- 房间事件来自 `/data/world/Scenes/scene_<n>.mid`，由
  `CWADataManager.loadRoomEvent()` 解析成 `CWAEventStruct[]`。
- 对话框 `com/Dialog.java`：`Dialog_NOM/Mid/Task/SYS_ONE/SYS_Double/Prise/Exp/Save`
  8 种类型，支持逐字滚动、选项、奖励展示。
- 任务：`CWADataManager.taskInfo`（short[]，字段含义见 `GameWorld.loadTaskData`）、
  `HeroControl.updateTaskState/recordTaskTime`、限时任务 `taskComTime`。
- 任务指引：`GameWorld.loadTrackerData` + `GameManager.drawTracker` +
  `CWAAStar` A* 寻路（`initPathFind/setMap`）。

## 7. 存档

- 底层：`javax.microedition.rms.RecordStore` 被重写为 **Android SQLite**
  （`openOrCreateDatabase(name)`，表 `_id integer primary key autoincrement, content blob`）。
- 封装：`com/CWA2DAPI/cwabase2d/CWARms.java`
  - 数据库名 **`XCJ`**，4 条记录（`new CWARms("XCJ", 4)`）
  - 记录 1..3 = 3 个存档位（`rmsIndex 0..2`）
  - 记录 4 = 全局元数据（`setRecordID(3)`）
  - 每条记录首字节是“是否有存档”标志（`1` = 有，`0` = 空）
- 写档：`GameManager.saveGameRMS()`
  - `DataOutputStream` 依次写：是否御剑、主角动作、坐标、金钱/星石、跟随人数、
    3 个英雄的星宿/等级/经验/属性加点/装备/装备 BUFF/最终属性/面板属性、
    场景/房间、星宿 BUFF、任务表、炼丹炉状态、背包、星宿 AP、宝箱/触发器开启时间、
    跑/飞速度、好感度、限时任务、当前任务、星宿 BUFF 索引、免费标志、`flyClic`、
    提示计数、音乐索引
  - 再调用 `saveRMSData(false)` 写元数据（`newIndex`、`smsMoney`、3×7 存档摘要、`smsIdIndex[16]`）
- 读档：`GameManager.loadGameRMS()` / `init()` 里的 `loadRMSData()`
- 删档：`deleteGameRMS(i)` → 写空记录 + `removeRecord()`
- **兼容性提示**：`smsMoney`（short）与 `smsIdIndex`（16 byte）仍保留在存档格式里，
  免费版不再使用其计费含义，但字段必须保留，否则旧存档读取会错位。

## 8. 数据表 / 资源清单

| 路径 | 内容 | 加载代码 |
| --- | --- | --- |
| `/data/d/HeroPro.cwa` | 英雄基础属性/名字 | `GameWorld.loadHeroInfo` |
| `/data/d/heroRatio.cwa` | 英雄成长系数 | `loadHeroRatio` |
| `/data/d/enemy.cwa` / `enemyRatio.cwa` | 敌人属性/成长 | `loadEnemyData/loadEnemyRatio` |
| `/data/d/item.cwa` | 物品表（装备/丹药/材料） | `loadGameItem` |
| `/data/d/skill.cwa` | 技能表 | `loadSkillData` |
| `/data/d/task.cwa` | 任务表 | `loadTaskData` |
| `/data/d/buff.cwa` / `debuff.cwa` | Buff/Debuff | `loadBUFFData/loadDEBUFFData` |
| `/data/d/shop.cwa` | 商店 | `loadShopData` |
| `/data/d/XingXiu.cwa` | 星宿 | `loadXingXiuData` |
| `/data/boss/<id>.cwa` | BOSS 名字/属性 | `GameBattle.loadBossData` |
| `/data/t/<scene>/<room>.cwa` | 任务箭头路径点 | `GameWorld.loadTrackerData` |
| `/data/sEenemyID/<scene>/<room>.cwa` | 房间敌人 ID | `GameWorld.loadRoomEnemyID` |
| `/data/map/map_<n>.mid` | 地图 | `CWAMap._loadMap` |
| `/data/mod/mod_<n>.mid` | tile 图集索引 | `CWAMap._loadMod` |
| `/data/spr/spr_<n>` | 精灵帧/动作/模块元数据 | `CWASpDataManager.getSpriteData` |
| `/data/img/img_<n>.png` | 图集 | `CWAImageManager.getImg` |
| `/data/world/Scenes/scene_<n>.mid` | 房间事件脚本 | `CWADataManager.loadRoomEvent` |
| `/data/world/actimage.mid` | actor→sprite 映射 | `CWADataManager.loadObjectSpriteIndex` |
| `/data/mod/modInfo.mid` | mod→图集映射 | `CWADataManager._loadModImage` |

## 9. 输入 / 分辨率 / 音频

- `device.properties`：`screen.width=640`、`screen.height=360`，横屏；
  字体 18/20/22；按键映射（数字键/方向/SOFT1/SOFT2…）。
- `Canvas` 把触摸坐标除以 `DM_X/J2ME_SCREEN_X`，所以逻辑坐标始终是 640×360；
  键盘由 `Canvas.KeyListener` 映射。
- `KInput` / `KInputListener`：按键状态机（`isKeyDown/isKeyHold/isTouchUp/...`）。
- 音频：
  - `CWAMediaControl`（`com/CWA2DAPI/cwaEX/`）播放 `/data/med/*.mp3`（6 首 BGM，4.26 MB）
  - `CWAMusicEffect` 播放 `/data/effect/*.mp3`（43 个音效，0.87 MB）
  - `AndroidUtil.getCurrentMusic/setMusic` 直接操作 `AudioManager` 的 STREAM_MUSIC

## 10. 关键类索引

| 类 | 作用 |
| --- | --- |
| `com.GameMIDLet` | MIDlet 入口 |
| `com.MainCanvas` | 主循环 / SurfaceView 桥 |
| `com.GameManager` | 状态机、加载、渲染、存档、设置 |
| `com.GameWorld` | 数据加载、房间切换、转场 |
| `com.GameBattle` | 回合制战斗 |
| `com.MenuUI` | 全部菜单/背包/炼丹/商店/任务 UI（5000+ 行） |
| `com.HeroControl` | 主角控制、背包、装备、金钱、任务 |
| `com.CWAEventScript` | 剧情脚本 VM |
| `com.Dialog` | 对话框/选项/奖励 |
| `com.Sms` | 原计费商店（已改免费领取） |
| `com.CWAAStar` | A* 寻路 |
| `com.CWACollision` | 碰撞/门 |
| `com.Sprite*` | 场景实体 |
| `com.CWA2DAPI.*` | 2D 引擎（绘制、精灵、地图、相机、音频、RMS） |
| `javax.microedition.*` | J2ME 兼容层（Activity/Canvas/Graphics/Image/RMS） |

