# 第 4 步：素材检查 + 高清化 + Android Studio 重构方案

## 1. 素材盘点（`unpacked/`）

### 1.1 `res/`（极小，几乎不用）

| 文件 | 格式 | 尺寸 | 说明 |
| --- | --- | --- | --- |
| `res/drawable-{ldpi,mdpi,hdpi}/ic_launcher.PNG` | PNG | 72×72 | 三个密度目录**完全相同**，只用于桌面图标 |
| `res/layout/main.xml` | 二进制 XML | — | 游戏实际用代码建布局，此文件未被使用 |

结论：游戏 UI 完全不走 Android `res`，全部画在 `assets` 的图片上。

### 1.2 `assets/`

| 类型 | 数量 | 大小 | 说明 |
| --- | --- | --- | --- |
| `.png` | 367 | 4.61 MB | 游戏全部图片；其中 `data/img` 285 张（4.4 MB） |
| 无扩展名（`spr_*`） | 172 | 193 KB | 精灵帧/动作元数据（大端 short 序列） |
| `.mid` | 60 | 410 KB | **不是 MIDI**：地图 37 + tile 模块 11 + 场景脚本 12 |
| `.cwa` | 155 | 48 KB | 数据表（英雄/敌人/物品/技能/任务/Buff/BOSS/路点） |
| `.mp3` | 49 | 5.38 MB | BGM 6 首（4.26 MB）+ 音效 43 个（0.87 MB） |
| `.xml` | 30 | 193 KB | 主要是 `mmiap` 计费配置（可删） |
| `.apk` | 2 | 4.07 MB | `7723box_pjz.apk` + `superPayTools.apk`（推广/破解，必删） |
| `.gif` / `.jpg` | 3 / 2 | 13 KB / 46 KB | 少量 UI 素材 |

### 1.3 `data/img` 图片格式统计（285 张）

| 色彩类型 | 数量 | 说明 |
| --- | --- | --- |
| 8-bit 调色板（colorType=3） | 239 | 典型 J2ME 索引色，体积小、颜色少 |
| 8-bit RGBA（colorType=6） | 36 | 带透明通道 |
| 8-bit RGB（colorType=2） | 2 | 背景大图 |
| 4-bit 调色板 | 3 | 小图标 |
| 2-bit 调色板 / 灰度 | 4 / 1 | 极小素材 |

- 总计 **7.48 百万像素**；最大 `img_802.png` 640×640、`img_800.png` 243×1190（UI 长条）、
  `img_801.png` 490×475、`img_41.png` 640×360（整屏背景）。
- 最小 `img_11.png` 25×26（234 B）。

### 1.4 渲染管线

```
逻辑分辨率 640×360（device.properties）
    ↓ CWAMap/CWASprite 以 40×40 tile、1:1 像素 drawRegion
离屏 Bitmap 640×360, RGB_565 (MainView)
    ↓ drawBitmap(..., paint{filterBitmap=true, antiAlias=true})
设备分辨率（例如 2400×1080），双线性拉伸
```

问题：
1. **RGB_565** 丢失 Alpha/色阶，半透明 UI 与渐变会有色带。
2. **双线性 + 非等比拉伸**：20:9 手机画面被横向拉扁/拉长，像素画发糊。
3. 背景原图只有 640×360，直接上 1080p/2K 必然模糊。
4. 320 张调色板 PNG 缺少 Alpha 边缘，AI 放大前需要先转 RGBA。

## 2. 画质高清化方案（三档，按投入排序）

### 方案 A：零改图，只改渲染（1–2 天，风险最低）

1. `MainView`：`Bitmap.Config.RGB_565` → `ARGB_8888`。
2. 等比缩放 + 黑边（fit-center），不再拉伸：
   `srcRect=整张 buffer`，`dstRect` 按 `min(sx, sy)` 计算并居中。
3. 像素风可选两种观感：
   - 清晰像素：`paint.setFilterBitmap(false)`（最近邻，整数倍缩放最佳）
   - 平滑：保留 `filterBitmap=true`，但先做 2× 超采样再缩回
4. 帧率：把 `CWACommon.setFPS(60)` 的“毫秒预算”改成 16 ms（真正 60 FPS），
   并在 `MainCanvas` 用固定步长累加器（避免高刷屏速度不一致）。
5. 字体：`javax.microedition.lcdui.Font` 改为系统 TTF（`Typeface.create("sans-serif", ...)`），
   按 `FONT_SIZE` 渲染；中文用 Noto Sans SC。
6. 音频：MP3 → OGG Vorbis（`ffmpeg -q:a 4`），预计 5.38 MB → ~2.5 MB。
7. 图标：生成 512×512 + Android 8+ 自适应图标（前景/背景两层）。

### 方案 B：2× 素材重制 + 渲染倍率（推荐，1–2 周）

目标：内部以 **1280×720** 渲染，逻辑坐标仍保持 640×360，所有玩法/碰撞/存档不变。

**核心技巧：只放大“源矩形”，不放大游戏坐标。**

1. 用 Real-ESRGAN（anime 模型）或 waifu2x 把 `data/img/*.png` 放大 2×：
   - 调色板 PNG 先转 RGBA8888（`PIL: convert("RGBA")`），否则 AI 放大后仍有色带；
   - 输出仍命名为 `img_<n>.png`，尺寸 ×2。
2. 精灵/地图元数据**保持原值**（`spr_*`、`mod_*`、`map_*` 不动），在渲染层做换算：
   ```java
   // Graphics.drawRegion(Image img, int sx, int sy, int sw, int sh, ...)
   int S = RenderConfig.ASSET_SCALE;   // 2
   sx *= S; sy *= S; sw *= S; sh *= S;
   // dest 坐标/尺寸不变，由 Canvas.scale(S, S) 统一放大
   ```
   `CWAMap.drawLayer*`、`CWASprite.drawModule` 都走 `drawRegion`，一处改动即可覆盖。
3. `Graphics.drawImage(...)`（整图 UI）也要按 `bitmap宽/S` 计算目标尺寸，避免画成 4×。
4. `MainView` 离屏 buffer 改为 `640*S × 360*S`，每帧开始 `canvas.scale(S, S)`，
   结束 blit 到屏幕（fit-center）。
5. 背景大图（`img_41/823/802/801`）优先用 AI 重绘/超分到 1280×720，收益最大。
6. 字体：位图字模在 2× 下会模糊，建议同时切换 TTF；或生成 2× 字模。
7. 需要回归测试的点：
   - `drawRegion` 的 8 种翻转/旋转（`transforms`）源矩形换算
   - 触摸坐标（仍按 640×360 映射，无需改）
   - 地图边缘裁剪、UI 9 宫格、字号换行（`MenuUI` 大量绝对坐标）
   - 存档不变

**交付物**：
- `tools/upscale.py`：批量转 RGBA + 2×/4× 放大 + 命名保持
- `RenderConfig.java`：`ASSET_SCALE` / `LOGICAL_W` / `LOGICAL_H` / `FILTER`
- 改动的 3 个文件：`Graphics.java`、`MainView.java`、`MainCanvas.java`

### 方案 C：引擎级重制（1–3 个月）

- 保留 `.cwa/.mid` 数据，重写渲染层（libGDX / SDL2 / Jetpack Compose + Canvas）。
- 优点：原生 60/120 FPS、宽屏适配、Shader 放大（xBRZ/FSR）、手柄/触屏手势。
- 风险：`GameBattle`/`MenuUI`/`CWAEventScript` 与渲染强耦合（绝对坐标），
  需要先做“坐标/绘制抽象层”，工作量远大于方案 B。

> 建议路线：**先做方案 A 保证可运行，再按方案 B 逐步替换素材**；
> 方案 C 只在准备商业重制时考虑。

## 3. 重构为最新 Android Studio 工程（64 位 / Android 14+）

### 3.1 64 位结论

- 游戏逻辑是**纯 Java**，`lib/` 里的 4 个 `.so`（armeabi/x86）全部属于计费 SDK，
  第 3 步已确认可整体删除。
- 删除后工程**不包含任何 native 库**，自然满足 Google Play 的 64 位要求，
  无需 `abiFilters`/`ndk` 配置。
- 若后续引入 native 库，必须同时提供 `arm64-v8a`（以及可选 `armeabi-v7a`）。

### 3.2 推荐工程参数

| 项 | 建议值 |
| --- | --- |
| Gradle | 8.9+（Kotlin DSL） |
| AGP | 8.7+（当前稳定版即可） |
| JDK | 17 |
| compileSdk / targetSdk | 35（Android 15；兼容 Android 14 API 34） |
| minSdk | 23（Cover 99%+；如需更老可 21） |
| 语言 | Java（保留反编译代码，便于逐步重构） |
| 方向 | landscape，`resizeableActivity=true` |
| 包名 | `com.cwa.xcj.fxsd`（保持存档/签名沿用） |

### 3.3 目录结构

```
XCJ/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/                 # 由 src/sources 拷贝或 sourceSets 指向
│       │   ├── com/…             # 游戏 + CWA2DAPI
│       │   └── javax/microedition/…
│       ├── assets/               # 瘦身后的 assets（见 3.5）
│       └── res/
│           ├── mipmap-anydpi-v26/ic_launcher.xml
│           ├── mipmap-*/ic_launcher.png
│           └── values/{strings,themes}.xml
```

`app/build.gradle.kts` 关键片段（可直接用 `sourceSets` 复用现有源码，避免复制）：

```kotlin
android {
    namespace = "com.cwa.xcj.fxsd"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cwa.xcj.fxsd"
        minSdk = 23
        targetSdk = 35
        versionCode = 3
        versionName = "2.0-free"
        // 无 native 代码，不需要 ndk/abiFilters
    }

    sourceSets["main"].java.srcDirs("../src/sources")
    sourceSets["main"].assets.srcDirs("../assets_clean")
    sourceSets["main"].res.srcDirs("src/main/res")

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging { resources.excludes += setOf("META-INF/*.SF", "META-INF/*.RSA", "META-INF/MANIFEST.MF") }
}
```

> 若不想依赖相对路径，把 `src/sources` 拷贝到 `app/src/main/java` 即可；
> 但必须删除反编译出的 `com/cwa/xcj/fxsd/R.java` 与 `BuildConfig.java`（aapt 会重新生成）。

### 3.4 `AndroidManifest.xml`（剥离后）

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:supportsRtl="false"
        android:theme="@style/Theme.XCJ"
        android:usesCleartextTraffic="false">

        <activity
            android:name="com.cwa.xcj.fxsd.XCJActivity"
            android:exported="true"
            android:screenOrientation="sensorLandscape"
            android:configChanges="orientation|screenSize|keyboardHidden|screenLayout|uiMode"
            android:launchMode="singleTask">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

- **不再声明任何权限**（原 INTERNET/SEND_SMS/READ_PHONE_STATE/存储权限全部去掉）。
- 不再有 `mm.purchasesdk.*` / `safiap.*` 的 service/receiver/activity。
- `Theme.XCJ`：`Theme.Material.NoActionBar.Fullscreen` + `windowLayoutInDisplayCutoutMode=shortEdges`
  （Android 15 强制 edge-to-edge，需在代码里处理 `WindowInsets`）。

### 3.5 `assets` 瘦身

新工程只拷贝：

```
assets/data/**            （保留全部游戏数据/图片/音频）
assets/device.properties
assets/META-INF/MANIFEST.MF
```

删除：

```
assets/mmiap/**           （计费 UI/配置）
assets/temp_dt/**         （7723 推广壳，含 3.49 MB APK）
assets/superPayTools.apk  （0.58 MB）
assets/pay.data            （加密的计费数据，已删除）
assets/version.xml 等计费配置（如有）
```

已在工作区生成 `assets_clean/`（约 12 MB，726 个文件），可直接作为新工程的 assets 源目录。

体积：原始 `assets/` 15.07 MB → `assets_clean/` 约 12 MB（主要删掉两个预置 APK）；
再把 49 个 MP3 转 OGG 可降到 **约 7 MB**。

### 3.6 Android 14 / 15 适配清单

| 问题 | 处理 |
| --- | --- |
| API 31+ 组件必须显式 `android:exported` | 已加 |
| Android 14 前台服务类型 | 无 Service，无需处理 |
| `PendingIntent` 可变性 | 无（推广/更新代码已删） |
| 存储权限/分区存储 | 游戏不写外部存储（存档在 SQLite），无需权限 |
| 通知权限 | 无通知，无需 `POST_NOTIFICATIONS` |
| Android 15 edge-to-edge | `WindowCompat.setDecorFitsSystemWindows(window,false)` + `WindowInsets` 安全区 |
| 16 KB page size | 无 native 库，无需处理 |
| `ActivityManager.killBackgroundProcess` | **删除**（Android 14 上无意义且不礼貌） |
| `onDestroy` 里 `System.exit(0)`/`killProcess` | **删除**（会让系统回收异常） |
| `SurfaceHolder.setType(SURFACE_TYPE_GPU)` | 已废弃，改为默认 `SURFACE_TYPE_HARDWARE` 或去掉 |
| `getWindow().setFlags(1024,1024)` | 改用 `WindowInsetsControllerCompat` 沉浸式 |
| 返回键 | 用 `OnBackPressedCallback` 替代 `onBackPressed`（API 33+） |
| 屏幕方向 | 大屏 Android 14 可能忽略锁定，需支持 `resizeableActivity` 与等比黑边 |

## 4. 实施步骤（建议顺序）

| 阶段 | 内容 | 产出 / 验收 |
| --- | --- | --- |
| 0. 工程骨架 | Gradle KTS + Manifest + 复制 `src/sources` + `assets_clean` + 图标/主题 | `assembleDebug` 成功，安装启动到标题画面 |
| 1. 免费版收尾 | 删除 `R.java/BuildConfig.java`、清理 Manifest/权限/assets/lib、`XCJActivity` 作为 LAUNCHER | 无任何联网/短信权限；能新建游戏、读旧档 |
| 2. 渲染修复 | ARGB_8888、等比 fit-center、去除拉伸、沉浸式、60 FPS 固定步长、TTF 字体 | 20:9 屏幕不变形；帧率稳定；文字清晰 |
| 3. 素材 2× | `tools/upscale.py` 批量转 RGBA + AI 2×；`Graphics.drawRegion` 源矩形 ×2；离屏 1280×720 | 角色/地图边缘明显更清晰；坐标/碰撞/存档不变 |
| 4. 体验优化 | 宽屏适配、黑边/背景填充、手柄/多点触控、音频焦点、存档云备份（可选） | 回归测试通过 |

### 关键改动文件（方案 B）

1. `javax/microedition/lcdui/Graphics.java`
   - `drawRegion`：`sx/sy/sw/sh *= RenderConfig.ASSET_SCALE`
   - `drawRegion` 的 transform 分支同样换算
   - `drawImage`：按 `bitmap.getWidth()/ASSET_SCALE` 计算目标尺寸
2. `javax/microedition/lcdui/MainView.java`
   - buffer 尺寸 `640*S × 360*S`，`ARGB_8888`
   - 每帧 `c.save(); c.scale(S, S); ... c.restore();`
   - blit 用 fit-center + 可选 `FILTER_BITMAP_FLAG`
3. `com/MainCanvas.java`
   - `CWACommon.setScreen(640, 360)` 保持不变
   - 固定步长循环（16 ms 逻辑步进），渲染可插值
4. `com/CWA2DAPI/CWAUIFonts.java`（可选）
   - 位图字模 → TTF，保留 `getFontWidth/Height` 接口

## 5. 回归测试清单

- [ ] 冷启动 → 标题 → 新游戏 → 开场 CG → 第一场战斗
- [ ] 旧存档读取（字段顺序、`smsIdIndex` 兼容）
- [ ] 剧情指令 41（原付费门禁）直接通过
- [ ] 御剑飞行、开宝箱、丹药复活、秒杀（免费逻辑）
- [ ] 商店 0~6 项：0~2 显示已解锁，3~6 每次可领取
- [ ] 炼丹/炼器计时（`stoveUpdate`）与限时任务
- [ ] 20:9 / 16:9 / 平板 三种比例不变形
- [ ] 息屏/来电/切后台后音乐与画面恢复
- [ ] 无网络、无 SIM 卡、飞行模式下完整通关

## 6. 风险与对策

| 风险 | 说明 | 对策 |
| --- | --- | --- |
| jadx 反编译瑕疵 | `Code duplicated` / 类型推断警告；个别 SDK 类字节码损坏（已删） | 核心类已无失败；剩余警告不影响语义，编译时逐个修 |
| 绝对坐标 UI | `MenuUI` 大量 640×360 硬编码 | 方案 A 保持逻辑分辨率不变；方案 B 用 canvas 缩放而非改坐标 |
| 元数据与图片不同步 | `spr/mod/map` 中的矩形是按 1× 写死的 | 采用“源矩形 ×S”方案，不改元数据 |
| 调色板 PNG 无 Alpha | AI 放大后边缘发灰 | 先 `convert("RGBA")`，再做超分 |
| 字体模糊 | 位图字模在 2× 下被放大 | 换 TTF 或生成 2× 字模 |
| 存档兼容 | 原 SQLite `XCJ` 数据库 | 保持包名/数据库名/字段顺序；提供迁移测试 |
| 老 Android 兼容 | minSdk 23 以下设备 | 如需支持 4.x，需要额外处理 `WindowInsets`/`Typeface` 兼容 |

## 7. 可执行的素材处理命令

```bash
# 1) 调色板 PNG -> RGBA（保持尺寸）
python3 - <<'PY'
from PIL import Image
import glob, os
for p in glob.glob("unpacked/assets/data/img/*.png"):
    im = Image.open(p).convert("RGBA")
    im.save(p.replace("unpacked/", "assets_clean/"))
PY

# 2) Real-ESRGAN 2x（需自行下载 realesrgan-ncnn-vulkan 与 anime 模型）
realesrgan-ncnn-vulkan -i assets_clean/data/img -o assets_clean/data/img_2x -s 2 -n realesr-animevideov3

# 3) 音频转 OGG
for f in unpacked/assets/data/med/*.mp3 unpacked/assets/data/effect/*.mp3; do
  ffmpeg -y -i "$f" -c:a libvorbis -q:a 4 "assets_clean/${f#unpacked/assets/}"
done
```

## 8. 结论

- **可运行性**：删除 7 个计费/推广包与全部 `.so` 后，工程是纯 Java，
  64 位与 Android 14+ 兼容问题主要是 Manifest/生命周期/edge-to-edge，而不是 ABI。
- **高清化性价比最高的路径**：方案 A（渲染层）+ 关键背景/立绘的方案 B 超分；
  全量 2× 重制建议分阶段做，先保证存档与坐标体系不变。
- **最大工作量**在 `MenuUI`（5000+ 行、绝对坐标 UI）和 `GameBattle`（4170 行）的回归测试，
  而不是素材转换本身。


