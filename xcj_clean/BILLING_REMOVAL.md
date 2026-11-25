# 第 3 步：计费 / 广告 SDK 剥离记录

## 1. 原版中的 SDK 清单

| 包 / 文件 | 类型 | 作用 | 证据 |
| --- | --- | --- | --- |
| `mm.purchasesdk.*`（31 文件） | 中国移动 MM 应用内计费 | `Purchase.init/order`，计费点 `30000284172201..07` | `XCJActivity`、`IAPListener` |
| `safiap.framework.*`（50 文件） | 中国移动 SAF 支付/升级框架 | 插件下载、安装、通知 | Manifest 的 service/receiver/activity |
| `com.ccit.mmwlan.*`（45 文件） | 移动 WLAN 认证计费 | HTTP 登录/认证/证书 | `MMClientSDK_ForLogin` 等 |
| `com.cmcc.omp.*`（9 文件） | 移动 OMP 安全组件 | 加密/SSO/设备指纹 | `CmccOmpUtility` |
| `com.chinaMobile.*`（16 文件） | 移动 MobileAgent 统计 | 启动/页面/异常上报、反馈 | `MobileAgent.onResume/onPause` |
| `com.chinamoblieMM.*`（2 文件） | MM IAP 回调 | 支付结果 → `Sms.shoppingSuccess()` | `IAPListener` |
| `com.vicky.*`（34 文件） | 乐玩/7723 推广壳 | 启动广告、跳转、释放破解盒子 APK | LAUNCHER 是 `LewanPluginActivity` |
| `assets/mmiap/` | MM 计费资源 | 计费 UI 图片/配置 | 目录 |
| `assets/temp_dt/` | 推广壳资源 | 内含 `7723box_pjz.apk`（3.49 MB）等 | 目录 |
| `assets/superPayTools.apk` | 推广/支付工具 | 0.58 MB 预置 APK | 文件 |
| `assets/pay.data` | 加密计费数据 | 99 KB 二进制 | 文件 |
| `lib/armeabi|x86/*.so` | 计费 native | `libcmcc_haze/rusteze`、`libcasdkjni`、`libidentifyapp` | 仅 32 位，无游戏逻辑 |

Manifest 中相关声明：`mm.purchasesdk.iapservice.PurchaseService`、
`BillingLayoutActivity`、`safiap.framework.SafFrameworkManager`、`CheckUpdateReceiver`、
`UpdateHintActivity`、`LogreportHandler`，以及权限
`SEND_SMS / READ_PHONE_STATE / INTERNET / ACCESS_NETWORK_STATE / ACCESS_WIFI_STATE /
WRITE_EXTERNAL_STORAGE / READ_EXTERNAL_STORAGE / MOUNT_UNMOUNT_FILESYSTEMS`。

## 2. 实际代码调用点（剥离前）

1. `XCJActivity.onCreate()` → `Chinamolie_init()`
   - `Purchase.getInstance().setAppInfo("300002841722", "617AB5563A4CDB5B")`
   - `purchase.init(this, listener)`
   - `chinamobile_mm_Handler` 把 0..6 映射到计费点 `...01..07`，再 `purchase.order(...)`
2. `Sms.sendNow()` → `XCJActivity.chinamobile_mm_Handler.sendEmptyMessage(id)`
3. `IAPListener` 支付成功 → `Sms.shoppingSuccess()`；失败 → `Sms.shoppingFailed()`
4. `CwaActivity.onPause/onResume` → `MobileAgent.onPause/onResume`
5. `XCJActivity.onPause/onResume` → 同上（重复调用）
6. `CWAEventScript` 指令 41、`HeroControl.initHeroFly/checkBox`、
   `GameBattle` 失败/秒杀、`MenuUI` 金钱不足 → `Sms.checkPay()` / `Sms.interSmsPage()`

## 3. 已删除的内容

```
src/sources/mm/                 （31 个文件）
src/sources/safiap/             （50 个文件）
src/sources/com/ccit/           （45 个文件）
src/sources/com/cmcc/           （ 9 个文件）
src/sources/com/chinaMobile/    （16 个文件）
src/sources/com/chinamoblieMM/  （ 2 个文件）
src/sources/com/vicky/          （34 个文件 + 推广壳）
```

- 删除后源码从 **302 → 115** 个 `.java`（剩余全部是游戏、CWA2DAPI 引擎、J2ME 兼容层）。
- 全量检查：剩余文件对上述包的 `import` 为 **0**。
- 语法校验：115 个文件全部通过 `javalang` 解析（0 失败）。

## 4. 免费化改造

### 4.1 `XCJActivity`（`src/sources/com/cwa/xcj/fxsd/XCJActivity.java`）

- 去掉 `APPID/APPKEY/JIFEI/purchase/listener/ProgressDialog/Handler`
- 去掉 `Chinamolie_init()`、`chinamoblie_mm()`、`showProgressDialog()`、
  `dismissProgressDialog()`、`getProgressDialog()`
- 去掉 `onPause/onResume` 中的 `MobileAgent` 调用
- 仅保留：

```java
public class XCJActivity extends CwaActivity {
    public static XCJActivity instence = null;
    public static XCJActivity getInstence() { return instence; }
    public Context getContext() { return instence; }
    @Override public void onCreate(Bundle bundle) { instence = this; super.onCreate(bundle); }
}
```

### 4.2 `CwaActivity`（`javax/microedition/lcdui/CwaActivity.java`）

- 删除 `import com.chinaMobile.MobileAgent;`
- `onPause/onResume` 只保留 `jam.notifyPaused()/notifyResumed()`

### 4.3 `Sms`（`com/Sms.java`）——原计费商店改为免费领取

| 编号 | 原商品 | 免费版行为 | 是否可重复 |
| --- | --- | --- | --- |
| 0 | 正版激活 / 剧情解锁 | `checkPay(0)` 恒为 true，剧情门禁直接通过 | 一次性 |
| 1 | 御剑飞行 | `checkPay(1)` 恒 true，`HeroControl.initHeroFly()` 直接可用 | 一次性 |
| 2 | 极品宝箱 | `checkPay(2)` 恒 true，宝箱可开 | 一次性 |
| 3 | 连升 5 级 | 直接给 3 名角色 +5 级、重算属性、回满 HP/MP | 可重复领取 |
| 4 | 金石大礼包 | +50000 金钱、+500 星石、材料/丹药各 +1 | 可重复领取 |
| 5 | 翻天覆地（807） | 直接给 2 个 807 | 可重复领取 |
| 6 | 原地复活（823） | 直接给 2 个 823 | 可重复领取 |

实现要点：

```java
public static final boolean FREE_MODE = true;

public static boolean checkPay(int i) {
    return FREE_MODE || smsIdIndex[i] < -99;
}

private void sendNow() {          // 原：XCJActivity.chinamobile_mm_Handler.sendEmptyMessage(...)
    shoppingSuccess();            // 现：直接发放
}

public void shoppingSuccess() {   // 原：MM 支付成功回调
    smsState = -2;
    int id = smsArray[smsArrayIndex];
    if (id == 0 || id == 1 || id == 2) {      // 一次性解锁
        if (smsIdIndex[id] > -99) {
            smsIdIndex[id] = -100;
            if (id == 1) HeroControl.flyClic = 0;
        }
    } else if (id == 3) { ... }               // 可重复奖励
    ...
}
```

- `Sms.update()` 的选择分支改为：0~2 显示“已开启”，3~6 直接 `shoppingSuccess()`。
- 文案：`正版激活`→`剧情全解锁`，`购买成功/失败/中`→`领取成功/失败/中`，
  `无需重复购买`→`无需重复领取`，商品描述去掉价格。
- `smsMoney` 不再累加，但字段保留（存档格式兼容）。
- 存档中的 `smsIdIndex[16]` 保留：一次性解锁会写 `-100`，读档后仍然生效。

### 4.4 `MenuUI`

- `case 3`（御剑飞行）：`Sms.smsMoney >= 8` → 去掉金额条件，直接 `!Sms.freeFlink`
- `case 4`（朱雀套装）：`Sms.smsMoney >= 15` → 去掉金额条件，直接 `!Sms.freePackege`
- `menuStr` 里两条“消费金额不足 8/15 元”改为“免费获得 500 星石 / 极品朱雀套装”

## 5. 验证

```bash
# 计费包引用（应为 0，注释除外）
grep -rn 'import \(mm\|safiap\|com\.ccit\|com\.cmcc\|com\.chinaMobile\|com\.chinamoblieMM\|com\.vicky\)\.' src/sources

# 剩余文件数
find src -name '*.java' | wc -l      # 115

# 语法解析（javalang，需先 pip install javalang）
python3 tools/check_java_syntax.py      # parsed: 115, failed: 0
```

目前仅剩的“购买”字样都是**游戏内金币商店**（`GameBattle`/`MenuUI` 的 金钱/灵石 交易），
与原计费无关。

### 保留但未使用的 J2ME 通信层

- `javax/wireless/messaging/util/AndroidMessageConnection` 仍保留 `SmsManager` 代码，
  `javax/microedition/io/Connector` 仍支持 `sms:// / http:// / socket://`。
- 游戏逻辑已无任何调用点（`MIDletManager` 只保存一个 `SMSReceiverListener` 引用），
  新 Manifest 也不再申请 `SEND_SMS` / `INTERNET`。
- 若需要“绝对干净”的离线包，可进一步删除整个 `javax/wireless/` 与
  `Connector` 中的短信/HTTP 分支；当前保留是为了不破坏 J2ME 兼容层。
- `com/nokia/mid/ui/DirectGraphics` 只是绘图兼容类，不属于计费/广告 SDK，保留。

## 6. 留给第 4 步的清理项

1. `AndroidManifest.xml`：删除 MM/SAF 的 service/receiver/activity、`MOBILE_APPKEY`、
   `SEND_SMS/READ_PHONE_STATE/INTERNET/...` 权限；LAUNCHER 改为 `XCJActivity`；
   所有组件补 `android:exported`。
2. `assets/mmiap/`、`assets/temp_dt/`、`assets/superPayTools.apk`、`assets/pay.data`
   不进入新工程（已生成清理后的 `assets_clean/`）。
3. `lib/` 整个不进入新工程（游戏无 native 代码）。
4. `com/cwa/xcj/fxsd/R.java`、`BuildConfig.java` 由 aapt 重新生成，源码里应删除，
   避免与 Gradle 生成的 R 冲突。
