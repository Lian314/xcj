# 反编译记录（第 1 步）

## 1. 输入与校验

| 文件 | 大小 | MD5 |
| --- | --- | --- |
| `com.cwa.xcj.fxsd.apk.1` | 15,465,647 | `6c138d6024bcfb3beeab7c979f66349f` |
| `com.cwa.xcj.fxsd.apk.1.zip` | 15,465,647 | `6c138d6024bcfb3beeab7c979f66349f` |
| `classes.dex`（根目录） | 907,444 | `b8a22ad3ee5e8bb6332aeb50ea32f62a` |
| `unpacked/classes.dex` | 907,444 | `b8a22ad3ee5e8bb6332aeb50ea32f62a` |

说明：`.apk.1` 与 `.apk.1.zip` 是同一个 APK（MD5 相同）；APK 内的 `classes.dex` 与根目录的
`classes.dex` 完全一致，因此反编译任一份即可。

## 2. APK 解包

使用 Python `zipfile` 解包到 `unpacked/`（共 925 个条目）：

- `AndroidManifest.xml`、`resources.arsc`、`classes.dex`
- `assets/data/**/*.cwa`（游戏数据/剧情/关卡，自定义二进制格式）
- `assets/mmiap/`（移动 MM 计费 SDK 资源）、`assets/temp_dt/`（乐玩/7723 推广壳资源，内含预置 APK）
- `assets/META-INF/MANIFEST.MF`（J2ME MIDlet 描述文件）
- `lib/armeabi/`、`lib/x86/`（仅 `libcmcc_*`、`libcasdkjni`、`libidentifyapp` 等旧计费 SDK 的 .so）
- `res/drawable-{ldpi,mdpi,hdpi}`、`res/layout`

注：系统 `unzip` 在该 APK 上会卡住，故改用 Python 解包。

## 3. jadx

- 版本：**jadx 1.5.6**（官方 release，解压到 `tools/`，入口 `tools/bin/jadx`）
- 运行环境：OpenJDK 25
- 命令：

```bash
tools/bin/jadx -d src --no-res --no-debug-info --no-replace-consts unpacked/classes.dex
```

> 重要：必须加 `--no-replace-consts`。jadx 默认会把数字字面量替换成“同值的常量名”，
> 导致游戏代码里出现大量**虚假的** `PurchaseCode.*`、`ErrorCode.*`、`Constants.*`、
> `R.styleable.*` 引用（例如 `CWAImageManager.getImg(260)` 被写成
> `getImg(PurchaseCode.INVALID_SIDSIGN_ERR)`）。加上该参数后，核心游戏类不再引用任何计费 SDK。

- 附加产物（仅资源/清单，便于第 2、3 步分析）：

```bash
tools/bin/jadx --no-src -d apk_decoded game.apk   # game.apk 为 APK 的临时副本，已删除
```

`apk_decoded/resources/AndroidManifest.xml`、`res/values*/`、`assets/` 均为 jadx 解码后的可读版本。

## 4. 产物

```
src/
├── sources/                     # 302 个 .java（1.99 MB），jadx 标准布局
│   ├── com/                     # 游戏本体：GameMIDLet、MainCanvas、GameManager、GameWorld、
│   │                            #   GameBattle、MenuUI、HeroControl、Dialog、Sms、CWAEventScript、
│   │                            #   Sprite*，以及 CWA2DAPI 引擎
│   ├── javax/microedition/      # J2ME 兼容层（MIDlet/Display/Canvas/Graphics/Image/RMS）
│   ├── com/cwa/xcj/fxsd/        # Android 壳：XCJActivity、R、BuildConfig
│   ├── com/vicky/               # 乐玩/7723 推广壳（广告/推广，待剥离）
│   ├── mm/, safiap/, com/ccit/, com/cmcc/, com/chinaMobile/, com/chinamoblieMM/
│   │                            # 移动 MM / SAF / CMCC 计费 SDK（待剥离）
│   └── ...
└── resources/                   # 空（使用了 --no-res）
```

统计：jadx 载入 **356 个类 / 3223 个方法 / 207297 条指令**，输出 **302 个 .java**，无 0 字节文件。

## 5. 反编译质量

- 核心游戏类（`com.*`、`com.CWA2DAPI.*`、`javax.microedition.*`）**无方法级失败**，
  仅有 `Code duplicated` / `Type inference failed` 之类不影响阅读的 WARN。
- jadx 结束时 `errors count: 21`，全部集中在 3 个计费 SDK 类（字节码损坏/被保护）：
  - `com/ccit/mmwlan/httpClient/AuthFileHandler____.java`（5 个方法）
  - `com/ccit/mmwlan/httpClient/AuthFileHandler__.java`（3 个方法）
  - `com/cmcc/omp/security/CmccOmpUtility.java`（2 个方法）
  这些类在第 3 步会被整体删除，无需修复。

## 6. 入口链（第 2 步的起点）

1. `AndroidManifest.xml` 的 LAUNCHER 是 `com.vicky.gameplugin.LewanPluginActivity`
   （乐玩推广壳，会释放 `assets/temp_dt/7723box_pjz.apk` 等并跳转）。
2. 真正的游戏 Activity：`com.cwa.xcj.fxsd.XCJActivity extends javax.microedition.lcdui.CwaActivity`
   （`onCreate` 里初始化移动 MM 计费）。
3. `CwaActivity.onCreate()` → `MIDletManager.requestMIDletLauncher()` 读取
   `assets/META-INF/MANIFEST.MF`（`MIDlet-1: Hello World,/icon.png,com.GameMIDLet`）
   → 反射加载 `com.GameMIDLet`。
4. `GameMIDLet` 构造 `MainCanvas`：以 `CWACommon.getFPS()`（60 ms/帧，约 16.7 FPS）
   为预算的线程循环，调用 `GameManager.update()` / `render()`。
5. `GameManager` 持有 `GameWorld`/`GameBattle`/`MenuUI`/`HeroControl` 等，负责状态机、战斗、
   剧情脚本（`CWAEventScript` + `assets/data/*.cwa`）与存档（`javax.microedition.rms`）。

## 7. 复现

`tools/decompile.sh` 封装了下载 jadx、解包 APK、反编译三步，可直接重跑。

## 8. 后续处理

- 第 2 步的核心逻辑梳理见 `ANALYSIS.md`
- 第 3 步的计费/广告剥离见 `BILLING_REMOVAL.md`（剥离后剩余 115 个 Java 文件）
- 第 4 步的素材检查与重构方案见 `REFACTOR_PLAN.md`
