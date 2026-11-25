# 星辰劫（com.cwa.xcj.fxsd）逆向与移植工作区

早期 J2ME 风格的单机安卓游戏《星辰劫》，已完成 APK 解包、jadx 反编译、
旧计费/推广 SDK 剥离，并整理了高清化与 Android 14+ 重构方案。

## 目录

| 路径 | 说明 |
| --- | --- |
| `com.cwa.xcj.fxsd.apk.1` / `.zip` | 原始 APK（两者相同） |
| `classes.dex` | 原始 dex（与 APK 内一致） |
| `unpacked/` | APK 原样解包（`assets`、`res`、`lib`、Manifest…） |
| `apk_decoded/` | jadx 解码出的可读 Manifest / res / assets |
| `src/sources/` | 反编译 Java 源码（已剥离计费，115 个文件） |
| `src/resources/` | 空（反编译时使用 `--no-res`） |
| `assets_clean/` | 清理后的 assets（去计费/推广，约 12 MB，新工程可直接使用） |
| `tools/` | jadx 1.5.6 + `decompile.sh` / `clean_assets.sh` / `check_java_syntax.py` |
| `DECOMPILE_NOTES.md` | 第 1 步：反编译记录（MD5、命令、质量） |
| `ANALYSIS.md` | 第 2 步：入口/主循环/战斗/剧情/存档梳理 |
| `BILLING_REMOVAL.md` | 第 3 步：计费/广告 SDK 剥离与免费化改造 |
| `REFACTOR_PLAN.md` | 第 4 步：素材格式、高清化、Android Studio 重构方案 |

## 当前状态

- [x] 第 1 步：解包 + jadx 反编译（302 个 Java 文件）
- [x] 第 2 步：核心逻辑梳理
- [x] 第 3 步：删除 7 个计费/推广包，改为纯单机免费（115 个文件，语法校验通过）
- [x] 第 4 步：素材盘点 + 高清化/重构方案（尚未生成 Gradle 工程）

## 关键结论

- 游戏本体是纯 Java，`lib/` 下的 4 个 `.so` 全部属于旧计费 SDK，可整体删除 →
  天然满足 64 位要求。
- 原版 Manifest 的 LAUNCHER 是乐玩/7723 推广壳，真实入口是
  `com.cwa.xcj.fxsd.XCJActivity`；重构时应把 LAUNCHER 改为后者。
- 美术资源全部在 `assets/data/img/*.png`（285 张，多为 8-bit 调色板），
  逻辑分辨率 640×360，tile 40×40；`res/` 只有 3 个 72×72 图标。
- 存档是 SQLite（库名 `XCJ`，4 条记录），格式中保留了 `smsMoney/smsIdIndex` 字段，
  免费化后仍需按原顺序读写以兼容旧存档。
