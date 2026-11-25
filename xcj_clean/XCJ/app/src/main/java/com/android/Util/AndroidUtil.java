package com.android.Util;

import android.content.res.AssetManager;
import android.media.AudioManager;
import android.media.SoundPool;
import android.util.Log;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import javax.microedition.lcdui.CwaActivity;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class AndroidUtil {
    public static float BASE_SCREEN_X = 640.0f;
    public static float FULL_SCREEN_X = 640.0f;
    public static final int ASSET_SCALE = 2;
    public static final int RENDER_SCALE = 2;
    public static int SAFE_INSET_LEFT = 22;
    public static int SAFE_INSET_TOP = 8;
    public static int SAFE_INSET_RIGHT = 22;
    public static int SAFE_INSET_BOTTOM = 10;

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
    public static float DM_X = 0.0f;
    public static float DM_Y = 0.0f;
    public static float J2ME_SCREEN_X = 0.0f;
    public static float J2ME_SCREEN_Y = 0.0f;
    private static final String LOG = "PIC_ERROR";
    public static float Scale_x;
    public static float Scale_y;
    private static AudioManager aManager;
    private static SoundPool sp;
    private static final HashMap<Integer, Integer> spMap = new HashMap<>();

    public static void initSfx(int id) {
        try {
            if (sp == null) {
                sp = new SoundPool(6, 3, 0);
            }
            spMap.put(Integer.valueOf(id), Integer.valueOf(sp.load(am.openFd("data/effect/" + id + ".mp3"), 1)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void playSfx(int id, int level) {
        if (sp == null) {
            return;
        }
        Integer soundId = spMap.get(Integer.valueOf(id));
        if (soundId != null) {
            sp.play(soundId.intValue(), level, level, 1, 0, 1.0f);
        }
    }

    public static void releaseSfx() {
        if (sp != null) {
            sp.release();
            sp = null;
        }
        spMap.clear();
    }
    public static AssetManager am = CwaActivity.getInstance().getAssets();
    public static int[] FONT_SIZE = new int[3];
    public static boolean showExit = true;

    public static int getCurrentMusic(int i) {
        if (CwaActivity.getContextInstance() == null) {
            return -1;
        }
        aManager = (AudioManager) CwaActivity.getContextInstance().getSystemService("audio");
        return aManager.getStreamVolume(3);
    }

    public static InputStream getResourceAsStream(String str) {
        InputStream inputStreamOpen = null;
        try {
            inputStreamOpen = str.indexOf(47) == 0 ? am.open(str.substring(1, str.length())) : am.open(str);
            if (inputStreamOpen == null) {
                Log.e("PIC_ERROR", String.valueOf(str) + " is not exist");
            }
        } catch (IOException e) {
            Log.e("PIC_ERROR", String.valueOf(str) + " is not exist,error");
            e.printStackTrace();
        }
        return inputStreamOpen;
    }

    public static void setMusic(int i) {
        if (CwaActivity.getContextInstance() != null) {
            aManager = (AudioManager) CwaActivity.getContextInstance().getSystemService("audio");
            aManager.setStreamVolume(3, i, 16);
        }
    }
}
