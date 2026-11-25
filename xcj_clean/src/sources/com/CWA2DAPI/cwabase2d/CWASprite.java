package com.CWA2DAPI.cwabase2d;

import com.CWA2DAPI.CWAGlobal;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class CWASprite implements CWAGlobal {
    protected short action;
    private byte animeMode;
    protected int curFrame;
    private int delay;
    private int delayPos;
    private int delayPosCount;
    private Image[] img;
    private int[] imgIndex;
    protected int maxFrame;
    protected int[] sndEffectFrame;
    public CWASpriteStruct sprData;
    public int sprIndex;
    public static final int[] TRANSTODG = {0, 5, 3, 6, 2, 4, 1, 7};
    public static final int[] TRANSTODG_R = {2, 4, 1, 7, 0, 5, 3, 6};
    public static final int[] TRANSTODG_DR = {3, 6, 0, 5, 1, 7, 2, 4};
    public static final int[] TRANSTODG_D = {1, 7, 2, 4, 3, 6, 0, 5};

    private int[] getModuleWH(int i, int i2, int i3, int i4, int i5, int[] iArr) {
        if (this.sprData.frames[i3][i + 3] % 2 == 1) {
            iArr[1] = (this.sprData.frames[i3][i + 2] - i5) + this.sprData.modules[(i2 * 5) + 3];
            iArr[0] = (this.sprData.frames[i3][i + 1] - i4) + this.sprData.modules[(i2 * 5) + 4];
        } else {
            iArr[0] = (this.sprData.frames[i3][i + 1] - i4) + this.sprData.modules[(i2 * 5) + 3];
            iArr[1] = (this.sprData.frames[i3][i + 2] - i5) + this.sprData.modules[(i2 * 5) + 4];
        }
        return iArr;
    }

    public void changeImage(int i, int i2, boolean z) {
        this.img[i] = null;
        if (z) {
            CWAImageManager.releaseImg(this.imgIndex[i]);
        } else {
            CWAImageManager.removeImg(this.imgIndex[i]);
        }
        this.imgIndex[i] = i2;
        this.img[i] = CWAImageManager.getImg(this.imgIndex[i2]);
    }

    public void changeSprite(int i, boolean z) {
        this.sprData = null;
        if (z) {
            CWASpDataManager.releaseSpriteData(this.sprIndex);
        } else {
            CWASpDataManager.removeSpriteData(this.sprIndex);
        }
        this.sprIndex = i;
        this.sprData = CWASpDataManager.getSpriteData(CWADataManager.objectSpriteIndex[i][0]);
    }

    public void drawFrame(Graphics graphics, int i, int i2, int i3, byte b, int i4) {
        if (this.sprData.frames[i].length <= 0) {
        }
        switch (b) {
            case 0:
                for (int i5 = 0; i5 < this.sprData.frames[i].length; i5 += 4) {
                    drawModule(graphics, this.sprData.frames[i][i5], i2 + this.sprData.frames[i][i5 + 1], i3 + this.sprData.frames[i][i5 + 2], TRANSTODG[this.sprData.frames[i][i5 + 3]], i4);
                }
                break;
            case 1:
                for (int i6 = 0; i6 < this.sprData.frames[i].length; i6 += 4) {
                    if (this.sprData.frames[i][i6 + 3] % 2 == 1) {
                        drawModule(graphics, this.sprData.frames[i][i6], (i2 - this.sprData.frames[i][i6 + 1]) - this.sprData.modules[(this.sprData.frames[i][i6] * 5) + 4], i3 + this.sprData.frames[i][i6 + 2], TRANSTODG_R[this.sprData.frames[i][i6 + 3]], i4);
                    } else {
                        drawModule(graphics, this.sprData.frames[i][i6], (i2 - this.sprData.frames[i][i6 + 1]) - this.sprData.modules[(this.sprData.frames[i][i6] * 5) + 3], i3 + this.sprData.frames[i][i6 + 2], TRANSTODG_R[this.sprData.frames[i][i6 + 3]], i4);
                    }
                }
                break;
            case 3:
                for (int i7 = 0; i7 < this.sprData.frames[i].length; i7 += 4) {
                    if (this.sprData.frames[i][i7 + 3] % 2 == 1) {
                        drawModule(graphics, this.sprData.frames[i][i7], (i2 - this.sprData.frames[i][i7 + 1]) - this.sprData.modules[(this.sprData.frames[i][i7] * 5) + 4], (i3 - this.sprData.frames[i][i7 + 2]) - this.sprData.modules[(this.sprData.frames[i][i7] * 5) + 3], TRANSTODG_DR[this.sprData.frames[i][i7 + 3]], i4);
                    } else {
                        drawModule(graphics, this.sprData.frames[i][i7], (i2 - this.sprData.frames[i][i7 + 1]) - this.sprData.modules[(this.sprData.frames[i][i7] * 5) + 3], (i3 - this.sprData.frames[i][i7 + 2]) - this.sprData.modules[(this.sprData.frames[i][i7] * 5) + 4], TRANSTODG_DR[this.sprData.frames[i][i7 + 3]], i4);
                    }
                }
                break;
            case 4:
                for (int i8 = 0; i8 < this.sprData.frames[i].length; i8 += 4) {
                    if (this.sprData.frames[i][i8 + 3] % 2 == 1) {
                        drawModule(graphics, this.sprData.frames[i][i8], i2 + this.sprData.frames[i][i8 + 1], (i3 - this.sprData.frames[i][i8 + 2]) - this.sprData.modules[(this.sprData.frames[i][i8] * 5) + 3], TRANSTODG_D[this.sprData.frames[i][i8 + 3]], i4);
                    } else {
                        drawModule(graphics, this.sprData.frames[i][i8], i2 + this.sprData.frames[i][i8 + 1], (i3 - this.sprData.frames[i][i8 + 2]) - this.sprData.modules[(this.sprData.frames[i][i8] * 5) + 4], TRANSTODG_D[this.sprData.frames[i][i8 + 3]], i4);
                    }
                }
                break;
        }
    }

    public void drawModule(Graphics graphics, int i, int i2, int i3, int i4, int i5) {
        try {
            graphics.drawRegion(this.img[this.sprData.modules[i * 5]], this.sprData.modules[(i * 5) + 1], this.sprData.modules[(i * 5) + 2], this.sprData.modules[(i * 5) + 3], this.sprData.modules[(i * 5) + 4], i4, i2, i3, i5);
        } catch (Exception e) {
            System.out.println(String.valueOf(this.sprIndex) + "__________绘制出错啦！~____");
            System.out.println(String.valueOf(this.img[this.sprData.modules[i * 5]].getWidth()) + " || " + this.img[this.sprData.modules[i * 5]].getHeight());
            System.out.println(String.valueOf((int) this.sprData.modules[(i * 5) + 1]) + " | " + ((int) this.sprData.modules[(i * 5) + 2]));
            System.out.println(String.valueOf((int) this.sprData.modules[(i * 5) + 3]) + " | " + ((int) this.sprData.modules[(i * 5) + 4]));
            e.printStackTrace();
        }
    }

    public void drawSprite(Graphics graphics, int i, int i2, byte b) {
        if (this.sprData.isSpeedSprint) {
            drawFrame(graphics, this.sprData.actions[this.action][(this.curFrame * 4) + 1], i, i2, b, 20);
        } else {
            drawFrame(graphics, this.sprData.actions[this.action][(this.curFrame * 2) + 1], i, i2, b, 20);
        }
    }

    public short getAction() {
        return this.action;
    }

    public int[] getActionImgWH(int i, byte b) {
        if (i < 0 || i >= this.sprData.actions.length) {
            return null;
        }
        int[] frameImgWH = getFrameImgWH(this.sprData.actions[i][1], b);
        int i2 = frameImgWH[0];
        int i3 = frameImgWH[0] + frameImgWH[2];
        int i4 = frameImgWH[1];
        int i5 = frameImgWH[1] + frameImgWH[3];
        if (this.sprData.isSpeedSprint) {
            for (int i6 = 1; i6 != this.sprData.actions[i].length / 4; i6++) {
                int[] frameImgWH2 = getFrameImgWH(this.sprData.actions[i][(i6 * 4) + 1], b);
                if (frameImgWH2 != null) {
                    if (i2 > frameImgWH2[0]) {
                        i2 = frameImgWH2[0];
                    }
                    if (i3 < frameImgWH2[0] + frameImgWH2[2]) {
                        i3 = frameImgWH2[0] + frameImgWH2[2];
                    }
                    if (i4 > frameImgWH2[1]) {
                        i4 = frameImgWH2[1];
                    }
                    if (i5 < frameImgWH2[1] + frameImgWH2[3]) {
                        i5 = frameImgWH2[1] + frameImgWH2[3];
                    }
                }
            }
        } else {
            for (int i7 = 1; i7 != this.sprData.actions[i].length / 2; i7++) {
                int[] frameImgWH3 = getFrameImgWH(this.sprData.actions[i][(i7 * 2) + 1], b);
                if (frameImgWH3 != null) {
                    if (i2 > frameImgWH3[0]) {
                        i2 = frameImgWH3[0];
                    }
                    if (i3 < frameImgWH3[0] + frameImgWH3[2]) {
                        i3 = frameImgWH3[0] + frameImgWH3[2];
                    }
                    if (i4 > frameImgWH3[1]) {
                        i4 = frameImgWH3[1];
                    }
                    if (i5 < frameImgWH3[1] + frameImgWH3[3]) {
                        i5 = frameImgWH3[1] + frameImgWH3[3];
                    }
                }
            }
        }
        return new int[]{i2, i4, i3 - i2, i5 - i4};
    }

    public short[] getAttData() {
        if (this.sprData.attData == null) {
            return null;
        }
        return this.sprData.isSpeedSprint ? this.sprData.attData[this.sprData.actions[this.action][(this.curFrame * 4) + 1]] : this.sprData.attData[this.sprData.actions[this.action][(this.curFrame * 2) + 1]];
    }

    public int getCurFrame() {
        return this.curFrame;
    }

    public int getDelay() {
        return this.delay;
    }

    public int getDelayPosCount() {
        return this.delayPosCount;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v214, types: [int[]] */
    /* JADX WARN: Type inference failed for: r10v0, types: [com.CWA2DAPI.cwabase2d.CWASprite] */
    /* JADX WARN: Type inference failed for: r5v1, types: [int] */
    /* JADX WARN: Type inference failed for: r5v11 */
    /* JADX WARN: Type inference failed for: r5v12, types: [int] */
    /* JADX WARN: Type inference failed for: r5v13 */
    /* JADX WARN: Type inference failed for: r5v14, types: [int] */
    /* JADX WARN: Type inference failed for: r5v16 */
    /* JADX WARN: Type inference failed for: r5v17 */
    /* JADX WARN: Type inference failed for: r5v18, types: [short] */
    /* JADX WARN: Type inference failed for: r5v19 */
    /* JADX WARN: Type inference failed for: r5v20 */
    /* JADX WARN: Type inference failed for: r5v23 */
    /* JADX WARN: Type inference failed for: r5v24 */
    /* JADX WARN: Type inference failed for: r5v27 */
    /* JADX WARN: Type inference failed for: r5v28 */
    /* JADX WARN: Type inference failed for: r5v4 */
    /* JADX WARN: Type inference failed for: r5v5, types: [int] */
    /* JADX WARN: Type inference failed for: r5v6 */
    /* JADX WARN: Type inference failed for: r5v7, types: [int] */
    public int[] getFrameImgWH(int i, byte b) {
        int i2;
        int i3;
        int i4;
        int i5;
        if (this.sprData.frames[i].length <= 0) {
            return null;
        }
        short s = this.sprData.frames[i][0];
        int i6 = 0;
        int i7 = this.sprData.frames[i][1];
        short s2 = this.sprData.frames[i][2];
        while (i6 < this.sprData.frames[i].length) {
            s = this.sprData.frames[i][i6];
            if (this.sprData.frames[i][i6 + 1] < i7) {
                i5 = i7;
                i5 = this.sprData.frames[i][i6 + 1];
            }
            i5 = i7;
            if (this.sprData.frames[i][i6 + 2] < s2) {
                s2 = this.sprData.frames[i][i6 + 2];
            }
            i6 += 4;
            i7 = i5;
            s2 = s2;
        }
        int[] moduleWH = getModuleWH(0, s, i, i7, s2, new int[2]);
        int i8 = moduleWH[0];
        int i9 = moduleWH[1];
        for (int i10 = 0; i10 < this.sprData.frames[i].length; i10 += 4) {
            moduleWH = getModuleWH(i10, this.sprData.frames[i][i10], i, i7, s2, moduleWH);
            if (moduleWH[0] > i8) {
                i8 = moduleWH[0];
            }
            if (moduleWH[1] > i9) {
                i9 = moduleWH[1];
            }
        }
        switch (b) {
            case 1:
                short s3 = this.sprData.frames[i][0];
                int i11 = 0;
                i7 = this.sprData.frames[i][3] % 2 == 1 ? (-this.sprData.frames[i][1]) - this.sprData.modules[(s3 * 5) + 4] : (-this.sprData.frames[i][1]) - this.sprData.modules[(s3 * 5) + 3];
                while (i11 < this.sprData.frames[i].length) {
                    short s4 = this.sprData.frames[i][i11];
                    if (this.sprData.frames[i][i11 + 3] % 2 == 1) {
                        if ((-this.sprData.frames[i][i11 + 1]) - this.sprData.modules[(s4 * 5) + 4] < i7) {
                            i7 = (-this.sprData.frames[i][i11 + 1]) - this.sprData.modules[(s4 * 5) + 4];
                        }
                    } else if ((-this.sprData.frames[i][i11 + 1]) - this.sprData.modules[(s4 * 5) + 3] < i7) {
                        i7 = (-this.sprData.frames[i][i11 + 1]) - this.sprData.modules[(s4 * 5) + 3];
                    }
                    i11 += 4;
                    i7 = i7;
                }
                break;
            case 3:
                short s5 = this.sprData.frames[i][0];
                if (this.sprData.frames[i][3] % 2 == 1) {
                    i3 = (-this.sprData.frames[i][1]) - this.sprData.modules[(s5 * 5) + 4];
                    i2 = (-this.sprData.frames[i][2]) - this.sprData.modules[(s5 * 5) + 3];
                } else {
                    i3 = (-this.sprData.frames[i][1]) - this.sprData.modules[(s5 * 5) + 3];
                    i2 = (-this.sprData.frames[i][2]) - this.sprData.modules[(s5 * 5) + 4];
                }
                int i12 = 0;
                i7 = i3;
                s2 = i2;
                while (i12 < this.sprData.frames[i].length) {
                    short s6 = this.sprData.frames[i][i12];
                    if (this.sprData.frames[i][i12 + 3] % 2 == 1) {
                        if ((-this.sprData.frames[i][i12 + 1]) - this.sprData.modules[(s6 * 5) + 4] < i7) {
                            i4 = i7;
                            i4 = (-this.sprData.frames[i][i12 + 1]) - this.sprData.modules[(s6 * 5) + 4];
                        }
                        i4 = i7;
                        if ((-this.sprData.frames[i][i12 + 2]) - this.sprData.modules[(s6 * 5) + 3] < s2) {
                            s2 = (-this.sprData.frames[i][i12 + 2]) - this.sprData.modules[(s6 * 5) + 3];
                        }
                    } else {
                        if ((-this.sprData.frames[i][i12 + 1]) - this.sprData.modules[(s6 * 5) + 3] < i7) {
                            i4 = i7;
                            i4 = (-this.sprData.frames[i][i12 + 1]) - this.sprData.modules[(s6 * 5) + 3];
                        }
                        i4 = i7;
                        if ((-this.sprData.frames[i][i12 + 2]) - this.sprData.modules[(s6 * 5) + 4] < s2) {
                            s2 = (-this.sprData.frames[i][i12 + 2]) - this.sprData.modules[(s6 * 5) + 4];
                        }
                    }
                    i12 += 4;
                    i7 = i4;
                    s2 = s2;
                }
                break;
            case 4:
                short s7 = this.sprData.frames[i][0];
                int i13 = 0;
                s2 = this.sprData.frames[i][3] % 2 == 1 ? (-this.sprData.frames[i][2]) - this.sprData.modules[(s7 * 5) + 3] : (-this.sprData.frames[i][2]) - this.sprData.modules[(s7 * 5) + 4];
                while (i13 < this.sprData.frames[i].length) {
                    short s8 = this.sprData.frames[i][i13];
                    if (this.sprData.frames[i][i13 + 3] % 2 == 1) {
                        if ((-this.sprData.frames[i][i13 + 2]) - this.sprData.modules[(s8 * 5) + 3] < s2) {
                            s2 = (-this.sprData.frames[i][i13 + 2]) - this.sprData.modules[(s8 * 5) + 3];
                        }
                    } else if ((-this.sprData.frames[i][i13 + 2]) - this.sprData.modules[(s8 * 5) + 4] < s2) {
                        s2 = (-this.sprData.frames[i][i13 + 2]) - this.sprData.modules[(s8 * 5) + 4];
                    }
                    i13 += 4;
                    s2 = s2;
                }
                break;
        }
        return new int[]{i7, s2, i8, i9};
    }

    public int getMaxFrame() {
        return this.maxFrame;
    }

    public short[] getbeattData() {
        if (this.sprData.beattData == null) {
            return null;
        }
        return this.sprData.isSpeedSprint ? this.sprData.beattData[this.sprData.actions[this.action][(this.curFrame * 4) + 1]] : this.sprData.beattData[this.sprData.actions[this.action][(this.curFrame * 2) + 1]];
    }

    public boolean initSprite(int i, boolean z) {
        this.imgIndex = new int[CWADataManager.objectSpriteIndex[i].length - 1];
        this.img = new Image[CWADataManager.objectSpriteIndex[i].length - 1];
        for (int i2 = 0; i2 < this.img.length; i2++) {
            this.imgIndex[i2] = CWADataManager.objectSpriteIndex[i][i2 + 1];
            this.img[i2] = CWAImageManager.getImg(this.imgIndex[i2]);
        }
        this.sprIndex = i;
        this.sndEffectFrame = new int[]{1, 0, 1};
        this.sprData = CWASpDataManager.getSpriteData(CWADataManager.objectSpriteIndex[i][0]);
        this.sprData.isSpeedSprint = z;
        setCurFrame(0);
        return true;
    }

    public boolean isCheckFrame(int i) {
        return this.curFrame == i;
    }

    public boolean isEndFrame() {
        return this.curFrame >= this.maxFrame + (-1);
    }

    public void releaseSprite() {
        for (int i = 0; i < this.imgIndex.length; i++) {
            this.img[i] = null;
            CWAImageManager.releaseImg(this.imgIndex[i]);
        }
        this.imgIndex = null;
        this.sprData = null;
        CWASpDataManager.releaseSpriteData(this.sprIndex);
    }

    public void removeSprite() {
        for (int i = 0; i < this.imgIndex.length; i++) {
            this.img[i] = null;
            CWAImageManager.removeImg(this.imgIndex[i]);
        }
        this.imgIndex = null;
        this.sprData = null;
        CWASpDataManager.removeSpriteData(this.sprIndex);
    }

    public void setAction(byte b, byte b2) {
        this.action = b;
        this.animeMode = b2;
    }

    public boolean setAction(short s, byte b, boolean z) {
        if (this.action != s || z) {
            this.action = s;
            setCurFrame(0);
        } else {
            this.action = s;
        }
        this.animeMode = b;
        return true;
    }

    public void setAnimeMode(byte b) {
        this.animeMode = b;
    }

    public void setCurFrame(int i) {
        this.curFrame = i;
        if (this.sprData.actions == null) {
            return;
        }
        if (this.sprData.isSpeedSprint) {
            this.delay = this.sprData.actions[this.action][this.curFrame * 4];
            this.maxFrame = this.sprData.actions[this.action].length / 4;
        } else {
            this.delay = this.sprData.actions[this.action][this.curFrame * 2];
            this.maxFrame = this.sprData.actions[this.action].length / 2;
        }
        this.delayPosCount = this.delayPos;
        if (this.delay > 0) {
            this.delay--;
        } else if (this.delayPosCount > 0) {
            this.delayPosCount--;
        }
    }

    public void setdelayPos(int i) {
        this.delayPos = i;
        this.delayPosCount = i;
    }

    public boolean updateAction() {
        if (this.delay > 0) {
            this.delay--;
        } else if (this.delayPosCount > 0) {
            this.delayPosCount--;
        } else {
            this.curFrame++;
            if (this.curFrame >= this.maxFrame) {
                if (this.animeMode >= 0) {
                    setAction(this.animeMode, (byte) -1, true);
                    return true;
                }
                if (this.animeMode == -2) {
                    this.curFrame--;
                    setCurFrame(this.curFrame);
                    return true;
                }
                if (this.animeMode != -1) {
                    return true;
                }
                setCurFrame(0);
                return true;
            }
            setCurFrame(this.curFrame);
        }
        return false;
    }
}
