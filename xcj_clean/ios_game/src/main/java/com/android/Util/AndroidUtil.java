package com.android.Util;

import com.ios.JsBridge;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.teavm.jso.typedarrays.Uint8Array;

public class AndroidUtil {
    public static float BASE_SCREEN_X = 640.0f;
    public static float FULL_SCREEN_X = 780.0f;
    public static final int ASSET_SCALE = 2;
    public static final int RENDER_SCALE = 2;
    public static int SAFE_INSET_LEFT = 22;
    public static int SAFE_INSET_TOP = 8;
    public static int SAFE_INSET_RIGHT = 22;
    public static int SAFE_INSET_BOTTOM = 10;
    public static float DM_X = 2796.0f;
    public static float DM_Y = 1290.0f;
    public static float J2ME_SCREEN_X = 780.0f;
    public static float J2ME_SCREEN_Y = 360.0f;
    public static float Scale_x = 1.0f;
    public static float Scale_y = 1.0f;
    public static int[] FONT_SIZE = {18, 20, 22};
    public static boolean showExit = false;
    private static int currentMusicLevel = 8;

    public static void updateSafeInsets(int cutoutL, int cutoutT, int cutoutR, int cutoutB, int cornerInsetX, int cornerInsetY) {
        SAFE_INSET_LEFT = Math.max(Math.max(22, cornerInsetX), cutoutL);
        SAFE_INSET_RIGHT = Math.max(Math.max(22, cornerInsetX), cutoutR);
        SAFE_INSET_TOP = Math.max(Math.max(8, cornerInsetY), cutoutT);
        SAFE_INSET_BOTTOM = Math.max(Math.max(10, cornerInsetY), cutoutB);
    }

    public static int getCornerSafeLeft(int screenW) {
        return screenW > (int) BASE_SCREEN_X ? SAFE_INSET_LEFT : 0;
    }

    public static int getCornerSafeRight(int screenW) {
        return screenW > (int) BASE_SCREEN_X ? SAFE_INSET_RIGHT : 0;
    }

    public static int getCornerSafeTop(int screenW) {
        return screenW > (int) BASE_SCREEN_X ? SAFE_INSET_TOP : 0;
    }

    public static int getCornerSafeBottom(int screenW) {
        return screenW > (int) BASE_SCREEN_X ? SAFE_INSET_BOTTOM : 0;
    }

    public static int getCurrentMusic(int i) {
        return currentMusicLevel;
    }

    public static void setMusic(int i) {
        currentMusicLevel = i;
        JsBridge.audioSetBgmVolume(Math.max(0.0f, Math.min(1.0f, i / 15.0f)));
    }

    public static void initSfx(int id) {
        JsBridge.audioInitSfx(id);
    }

    public static void playSfx(int id, int level) {
        float vol = Math.max(0.0f, Math.min(1.0f, level / 14.0f));
        JsBridge.audioPlaySfx(id, vol);
    }

    public static void releaseSfx() {
        JsBridge.audioReleaseSfx();
    }

    public static InputStream getResourceAsStream(String str) {
        if (str == null) {
            return null;
        }
        String norm = str.startsWith("/") ? str.substring(1) : str;
        Uint8Array u8 = JsBridge.readAssetUint8(norm);
        if (u8 == null) {
            JsBridge.log("Missing resource: " + norm);
            return null;
        }
        int len = u8.getLength();
        byte[] bytes = new byte[len];
        for (int i = 0; i < len; i++) {
            bytes[i] = (byte) u8.get(i);
        }
        return new ByteArrayInputStream(bytes);
    }
}
