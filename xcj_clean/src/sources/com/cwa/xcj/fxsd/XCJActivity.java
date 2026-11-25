package com.cwa.xcj.fxsd;

import android.content.Context;
import android.os.Bundle;
import javax.microedition.lcdui.CwaActivity;

/**
 * 游戏入口 Activity。
 *
 * 原版在这里初始化中国移动 MM 计费（Purchase / IAPListener / MobileAgent），
 * 并保留一个 ProgressDialog。现已整体剥离为纯单机免费版本：
 * 不再申请任何计费服务，也不再联网校验。
 */
/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class XCJActivity extends CwaActivity {
    public static XCJActivity instence = null;

    public static XCJActivity getInstence() {
        return instence;
    }

    public Context getContext() {
        return instence;
    }

    @Override // javax.microedition.lcdui.CwaActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        instence = this;
        super.onCreate(bundle);
    }

    @Override // javax.microedition.lcdui.CwaActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
    }
}
