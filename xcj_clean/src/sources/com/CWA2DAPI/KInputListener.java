package com.CWA2DAPI;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface KInputListener {
    public static final int KEY_AFFIRM = 131072;
    public static final int KEY_BACK = 262144;
    public static final int KEY_CANCEL = 524288;
    public static final int KEY_DOWN = 8192;
    public static final int KEY_FIRE = 65536;
    public static final int KEY_LEFT = 16384;
    public static final int KEY_MAX = 20;
    public static final int KEY_NONE = 0;
    public static final int KEY_NUM0 = 1;
    public static final int KEY_NUM1 = 2;
    public static final int KEY_NUM2 = 4;
    public static final int KEY_NUM3 = 8;
    public static final int KEY_NUM4 = 16;
    public static final int KEY_NUM5 = 32;
    public static final int KEY_NUM6 = 64;
    public static final int KEY_NUM7 = 128;
    public static final int KEY_NUM8 = 256;
    public static final int KEY_NUM9 = 512;
    public static final int KEY_POUND = 2048;
    public static final int KEY_RIGHT = 32768;
    public static final int KEY_STAR = 1024;
    public static final int KEY_UP = 4096;

    void clearKey();

    int getKeyValue(int i);

    void keyPressed(int i);

    void keyReleased(int i);

    void onListen(boolean z);

    void pointerDragged(int i, int i2);

    void pointerPressed(int i, int i2);

    void pointerReleased(int i, int i2);
}
