package com.ios;

import com.android.Util.AndroidUtil;
import com.android.Util.SpecialKey;
import java.io.InputStream;
import java.util.Properties;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDletManager;

public final class IosMain {

    private static void initDeviceProperties() {
        try {
            Properties props = new Properties();
            InputStream in = AndroidUtil.getResourceAsStream("device.properties");
            if (in != null) {
                props.load(in);
                in.close();
            }
            if (props.containsKey("font.size.small")) {
                AndroidUtil.FONT_SIZE[0] = Integer.parseInt(props.getProperty("font.size.small").trim());
            } else {
                AndroidUtil.FONT_SIZE[0] = 18;
            }
            if (props.containsKey("font.size.medium")) {
                AndroidUtil.FONT_SIZE[1] = Integer.parseInt(props.getProperty("font.size.medium").trim());
            } else {
                AndroidUtil.FONT_SIZE[1] = 20;
            }
            if (props.containsKey("font.size.large")) {
                AndroidUtil.FONT_SIZE[2] = Integer.parseInt(props.getProperty("font.size.large").trim());
            } else {
                AndroidUtil.FONT_SIZE[2] = 22;
            }
            for (Object obj : props.keySet()) {
                String k = (String) obj;
                System.setProperty(k, props.getProperty(k));
            }
            for (int i = 0; i < 10; i++) {
                String key = "key." + i;
                if (props.containsKey(key)) {
                    SpecialKey.KEY_NAME_AND_CODE.put("NUM_" + i, Integer.valueOf(Integer.parseInt(props.getProperty(key).trim())));
                }
            }
            for (int i = 0; i < SpecialKey.NAME_KEYS.length; i++) {
                String key = "key." + SpecialKey.NAME_KEYS[i];
                if (props.containsKey(key)) {
                    SpecialKey.KEY_NAME_AND_CODE.put(SpecialKey.NAME_KEYS[i], Integer.valueOf(Integer.parseInt(props.getProperty(key).trim())));
                }
            }
            for (int i = 0; i < SpecialKey.SPECIAL_KEYS.length; i++) {
                String key = "key." + SpecialKey.SPECIAL_KEYS[i];
                if (props.containsKey(key)) {
                    SpecialKey.KEY_NAME_AND_CODE.put(SpecialKey.SPECIAL_KEYS[i], Integer.valueOf(Integer.parseInt(props.getProperty(key).trim())));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            AndroidUtil.FONT_SIZE[0] = 18;
            AndroidUtil.FONT_SIZE[1] = 20;
            AndroidUtil.FONT_SIZE[2] = 22;
        }
    }

    public static void main(String[] args) {
        initDeviceProperties();

        int wideW = JsBridge.getInitialMetric(0);
        int baseH = JsBridge.getInitialMetric(1);
        if (wideW < 640) {
            wideW = 640;
        }
        wideW = (wideW + 1) & ~1;
        if (baseH <= 0) {
            baseH = 360;
        }
        AndroidUtil.BASE_SCREEN_X = 640.0f;
        AndroidUtil.FULL_SCREEN_X = wideW;
        AndroidUtil.J2ME_SCREEN_X = wideW;
        AndroidUtil.J2ME_SCREEN_Y = baseH;
        AndroidUtil.DM_X = JsBridge.getInitialMetric(6);
        AndroidUtil.DM_Y = JsBridge.getInitialMetric(7);
        AndroidUtil.SAFE_INSET_LEFT = Math.max(22, JsBridge.getInitialMetric(2));
        AndroidUtil.SAFE_INSET_TOP = Math.max(8, JsBridge.getInitialMetric(3));
        AndroidUtil.SAFE_INSET_RIGHT = Math.max(22, JsBridge.getInitialMetric(4));
        AndroidUtil.SAFE_INSET_BOTTOM = Math.max(10, JsBridge.getInitialMetric(5));

        JsBridge.registerHandlers(
            new JsBridge.JsPointerHandler() {
                @Override
                public void onPointer(int kind, int x, int y) {
                    Canvas c = Display.getCanvas();
                    if (c != null) {
                        c.dispatchPointer(kind, x, y);
                    }
                }
            },
            new JsBridge.JsKeyHandler() {
                @Override
                public void onKey(int isDown, int keyCode) {
                    Canvas c = Display.getCanvas();
                    if (c != null) {
                        c.dispatchNativeKey(isDown != 0, keyCode);
                    }
                }
            },
            new JsBridge.JsVoidHandler() {
                @Override
                public void run() {
                    MIDletManager.getInstance().notifyPaused();
                }
            },
            new JsBridge.JsVoidHandler() {
                @Override
                public void run() {
                    MIDletManager.getInstance().notifyResumed();
                }
            },
            new JsBridge.JsSafeAreaHandler() {
                @Override
                public void onUpdate(int fullW, int fullH, int sL, int sT, int sR, int sB) {
                    AndroidUtil.updateSafeInsets(sL, sT, sR, sB, sL, sT);
                }
            }
        );

        MIDletManager.getInstance().requestMIDletLauncher();
    }
}
