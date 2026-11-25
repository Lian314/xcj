package com.nokia.mid.ui;

import android.util.Log;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class DirectGraphics {
    public static final int FLIP_HORIZONTAL = 8192;
    public static final int FLIP_VERTICAL = 16384;
    public static final int ROTATE_180 = 180;
    public static final int ROTATE_270 = 270;
    public static final int ROTATE_90 = 90;
    public static final int TYPE_BYTE_1_GRAY = 1;
    public static final int TYPE_BYTE_1_GRAY_VERTICAL = -1;
    public static final int TYPE_BYTE_2_GRAY = 2;
    public static final int TYPE_BYTE_332_RGB = 332;
    public static final int TYPE_BYTE_4_GRAY = 4;
    public static final int TYPE_BYTE_8_GRAY = 8;
    public static final int TYPE_INT_8888_ARGB = 8888;
    public static final int TYPE_INT_888_RGB = 888;
    public static final int TYPE_USHORT_1555_ARGB = 1555;
    public static final int TYPE_USHORT_4444_ARGB = 4444;
    public static final int TYPE_USHORT_444_RGB = 444;
    public static final int TYPE_USHORT_555_RGB = 555;
    public static final int TYPE_USHORT_565_RGB = 565;
    static int[] transA = {0, 6, 3, 5, 2, 4, 1, 7};
    static int[] transB = {1, 7, 2, 4};
    Graphics g;

    protected DirectGraphics() {
    }

    public void drawImage(Image image, int i, int i2, int i3, int i4) {
        int i5;
        if ((i4 & 8192) != 0) {
            i5 = transA[((i4 - 8192) / 90) + 4];
        } else {
            i5 = (i4 & 16384) != 0 ? transB[(i4 - 16384) / 90] : transA[i4 / 90];
        }
        this.g.drawRegion(image, 0, 0, image.getWidth(), image.getHeight(), i5, i, i2, i3);
    }

    public void drawPixels(byte[] bArr, byte[] bArr2, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
    }

    public void drawPixels(int[] iArr, boolean z, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        this.g.drawRGB(iArr, i, i2, i3, i4, i5, i6, z);
    }

    public void drawPixels(short[] sArr, boolean z, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        int[] iArr = new int[0];
        for (int i9 = 0; i9 < sArr.length; i9++) {
            iArr[i9] = sArr[i9];
        }
        this.g.drawRGB(iArr, i, i2, i3, i4, i5, i6, z);
    }

    public void drawTriangle(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        this.g.setColor(i7);
        this.g.drawLine(i, i2, i3, i4);
        this.g.drawLine(i3, i4, i5, i6);
        this.g.drawLine(i, i2, i5, i6);
    }

    public void fillPolygon(int[] iArr, int i, int[] iArr2, int i2, int i3, int i4) {
        this.g.setColor(i4);
        this.g.fillTriangle(iArr[0], iArr2[0], iArr[1], iArr2[1], iArr[2], iArr2[2]);
        this.g.fillTriangle(iArr[0], iArr2[0], iArr[3], iArr2[3], iArr[2], iArr2[2]);
    }

    public void fillTriangle(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        this.g.setColor(i7);
        this.g.fillTriangle(i, i2, i3, i4, i5, i6);
    }

    public void getPixels(byte[] bArr, byte[] bArr2, int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        Log.d("DirectGraphics", "getPixels byte[]");
    }

    public void getPixels(int[] iArr, int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        if (iArr == null) {
            throw new NullPointerException("array_int getPixels");
        }
        if (i < 0 || iArr.length < i5 * i6) {
            throw new ArrayIndexOutOfBoundsException("array_int getPixels");
        }
        switch (i7) {
            case 888:
                for (int i8 = i3; i8 < i3 + i5; i8++) {
                    for (int i9 = i4; i9 < i4 + i6; i9++) {
                        iArr[i + i8 + (i9 * i2)] = iArr[i + i8 + (i9 * i2)] & 16777215;
                    }
                }
                return;
            case 8888:
                return;
            default:
                throw new IllegalArgumentException("array_int getPixels");
        }
    }

    public void getPixels(short[] sArr, int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        Log.d("DirectGraphics", "getPixels short[]");
    }

    public void setARGBColor(int i) {
        this.g.setColor(i);
    }
}
