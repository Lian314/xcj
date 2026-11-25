package com;

import com.CWA2DAPI.CWACommon;
import com.CWA2DAPI.CWADraw;
import com.CWA2DAPI.CWAGlobal;
import com.CWA2DAPI.CWATools;
import com.CWA2DAPI.cwabase2d.CWADataManager;
import com.android.Util.AndroidUtil;
import java.io.DataInputStream;
import java.lang.reflect.Array;
import javax.microedition.lcdui.Graphics;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class GameWorld implements CWAGlobal {
    private static int gotoState;
    public static short[][] trackerXY;
    private static GameWorld world;
    private static int tileWidth = 0;
    public static boolean isScreenDark = false;
    private static int[] screenDarkArg = new int[5];
    public static final short[] TAN = {0, 17, 35, 53, 71, 89, 107, 125, 143, 162, 180, 199, 217, 236, 255, 274, 293, 313, 332, 352, 372, 393, 413, 434, 455, 477, 499, 521, 544, 567, 591, 615, 639, 664, 690, 717, 743, 771, 800, 829, 859, 890, 922, 954, 988, 1024};
    public static final int[] SIN = {0, 17, 35, 53, 71, 89, 107, 124, 142, 160, 177, 195, 212, 230, 247, 265, 282, 299, 316, 333, 350, 366, 383, 400, 416, 432, 448, 464, 480, 496, 511, 527, 542, 557, 572, 587, 601, 616, 630, 644, 658, 671, 685, 698, 711, 724, 736, 748, 760, 772, 784, 795, 806, 817, 828, 838, 848, 858, 868, 877, 886, 895, 904, 912, 920, 928, 935, 942, 949, 955, 962, 968, 973, 979, 984, 989, 993, 997, 1001, 1005, 1008, 1011, 1014, 1016, 1018, 1020, 1021, 1022, 1023, 1023, 1024};

    public static void closeShutter(int i) {
        setScreenDark(1);
        GameManager.getInstance().setState((byte) i);
    }

    public static void drawDark(Graphics graphics) {
        if (isScreenDark) {
            CWADraw.SetClip(graphics);
            graphics.setColor(0);
            int i = 0;
            for (int i2 = 0; i2 < tileWidth; i2++) {
                for (int i3 = 0; i3 < screenDarkArg[1]; i3++) {
                    switch (screenDarkArg[2]) {
                        case -1:
                            i = 0;
                            break;
                        case 1:
                            i = screenDarkArg[0];
                            break;
                    }
                    switch (screenDarkArg[3]) {
                        case 0:
                            i += (i3 - screenDarkArg[4]) * screenDarkArg[2];
                            if (i < 0) {
                                i = 0;
                            } else if (i > screenDarkArg[0]) {
                                i = screenDarkArg[0];
                            }
                            break;
                        case 1:
                            i += ((screenDarkArg[1] - i3) - screenDarkArg[4]) * screenDarkArg[2];
                            if (i < 0) {
                                i = 0;
                            } else if (i > screenDarkArg[0]) {
                                i = screenDarkArg[0];
                            }
                            break;
                        case 2:
                            i += (i2 - screenDarkArg[4]) * screenDarkArg[2];
                            if (i < 0) {
                                i = 0;
                            } else if (i > screenDarkArg[0]) {
                                i = screenDarkArg[0];
                            }
                            break;
                        case 3:
                            i += ((8 - i2) - screenDarkArg[4]) * screenDarkArg[2];
                            if (i < 0) {
                                i = 0;
                            } else if (i > screenDarkArg[0]) {
                                i = screenDarkArg[0];
                            }
                            break;
                        case 4:
                            i += (((i2 + i3) >> 1) - screenDarkArg[4]) * screenDarkArg[2];
                            if (i < 0) {
                                i = 0;
                            } else if (i > screenDarkArg[0]) {
                                i = screenDarkArg[0];
                            }
                            break;
                        case 5:
                            i += ((((8 - i2) + i3) >> 1) - screenDarkArg[4]) * screenDarkArg[2];
                            if (i < 0) {
                                i = 0;
                            } else if (i > screenDarkArg[0]) {
                                i = screenDarkArg[0];
                            }
                            break;
                        case 6:
                            i += ((((screenDarkArg[1] + i2) - i3) >> 1) - screenDarkArg[4]) * screenDarkArg[2];
                            if (i < 0) {
                                i = 0;
                            } else if (i > screenDarkArg[0]) {
                                i = screenDarkArg[0];
                            }
                            break;
                        case 7:
                            i += (((((8 - i2) + screenDarkArg[1]) - i3) >> 1) - screenDarkArg[4]) * screenDarkArg[2];
                            if (i < 0) {
                                i = 0;
                            } else if (i > screenDarkArg[0]) {
                                i = screenDarkArg[0];
                            }
                            break;
                    }
                    graphics.fillRect((screenDarkArg[0] * i2) + ((screenDarkArg[0] - i) >> 1), (screenDarkArg[0] * i3) + ((screenDarkArg[0] - i) >> 1), i, i);
                }
            }
            int[] iArr = screenDarkArg;
            iArr[4] = iArr[4] + 2;
            if (screenDarkArg[4] > 40) {
                isScreenDark = false;
                if (screenDarkArg[2] == -1) {
                    GameManager.getInstance().setState((byte) gotoState);
                }
            }
        }
    }

    public static int getDegree(int i, int i2) {
        int i3;
        int iAbs = Math.abs(i);
        int iAbs2 = Math.abs(i2);
        if (iAbs < iAbs2) {
            i3 = (iAbs << 10) / iAbs2;
            for (byte b = 6; b >= 0; b = (byte) (b - 1)) {
                if (i3 >= TAN[b * 6]) {
                    for (int i4 = b * 6; i4 < 46; i4++) {
                        if (i3 < TAN[i4]) {
                            i3 = 90 - i4;
                            break;
                        }
                    }
                    break;
                }
            }
        } else if (iAbs > iAbs2) {
            i3 = (iAbs2 << 10) / iAbs;
            for (byte b2 = 6; b2 >= 0; b2 = (byte) (b2 - 1)) {
                if (i3 >= TAN[b2 * 6]) {
                    for (int i5 = b2 * 6; i5 < 46; i5++) {
                        if (i3 < TAN[i5]) {
                            i3 = i5;
                            break;
                        }
                    }
                    break;
                }
            }
        } else {
            i3 = 45;
        }
        if (i >= 0) {
            return i2 < 0 ? 360 - i3 : i3;
        }
        return i2 >= 0 ? 180 - i3 : i3 + 180;
    }

    public static GameWorld getInstance() {
        if (world == null) {
            world = new GameWorld();
        }
        return world;
    }

    public static void initNewGameData() {
        loadXingXiuData();
        loadHeroInfo();
        loadTaskData();
        MenuUI.initStove();
        HeroControl.heroLv = new short[]{1, 10, 5};
        HeroControl.initHeroXXEqu();
        HeroControl.initHeroEquBuff();
        HeroControl.initBag();
        HeroControl.initHeroPro();
        HeroControl.initControlHero(0);
        HeroControl.initHeroEqu(HeroControl.initEqu);
        HeroControl.isHeroFly = false;
        HeroControl.heroMoney = 500;
        HeroControl.flintMoney = 0;
        GameManager.sceneID = 7;
        GameManager.roomID = 0;
        SpriteProp.nowBoxOpen = new long[20];
        SpriteTrigger.nowTriggerOpen = new long[20];
        HeroControl.initHeroXXEqu();
        HeroControl.heroCurExp = new short[3];
        SpriteHero.feelValuse = new int[3];
        HeroControl.heroProAdd = (short[][]) Array.newInstance((Class<?>) Short.TYPE, 3, 6);
        HeroControl.runSpeed = (byte) 7;
        HeroControl.flySpeed = (byte) 14;
        GameManager.nextSceneX = -1;
        GameManager.nextSceneY = -1;
        GameManager.doorID = -1;
    }

    public static void loadBUFFData() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/buff.cwa"));
            int i = dataInputStream.readShort();
            CWADataManager.buffPro = new short[i][];
            CWADataManager.buffName = (String[][]) Array.newInstance((Class<?>) String.class, i, 2);
            for (int i2 = 0; i2 < CWADataManager.buffPro.length; i2++) {
                CWADataManager.buffPro[i2] = new short[dataInputStream.readShort()];
                for (int i3 = 0; i3 < CWADataManager.buffPro[i2].length; i3++) {
                    CWADataManager.buffPro[i2][i3] = dataInputStream.readShort();
                }
            }
            for (int i4 = 0; i4 < CWADataManager.buffName.length; i4++) {
                CWADataManager.buffName[i4][0] = dataInputStream.readUTF();
                CWADataManager.buffName[i4][1] = dataInputStream.readUTF();
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadDEBUFFData() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/debuff.cwa"));
            int i = dataInputStream.readShort();
            CWADataManager.debuffPro = new short[i][];
            CWADataManager.debuffName = (String[][]) Array.newInstance((Class<?>) String.class, i, 2);
            for (int i2 = 0; i2 < CWADataManager.debuffPro.length; i2++) {
                CWADataManager.debuffPro[i2] = new short[dataInputStream.readShort()];
                for (int i3 = 0; i3 < CWADataManager.debuffPro[i2].length; i3++) {
                    CWADataManager.debuffPro[i2][i3] = dataInputStream.readShort();
                }
            }
            for (int i4 = 0; i4 < CWADataManager.debuffName.length; i4++) {
                CWADataManager.debuffName[i4][0] = dataInputStream.readUTF();
                CWADataManager.debuffName[i4][1] = dataInputStream.readUTF();
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadEnemyData() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/enemy.cwa"));
            int i = dataInputStream.readShort();
            CWADataManager.enemyName = new String[i];
            CWADataManager.enemyPro = new short[i][];
            for (int i2 = 0; i2 < i; i2++) {
                CWADataManager.enemyPro[i2] = new short[dataInputStream.readShort()];
                for (int i3 = 0; i3 < CWADataManager.enemyPro[i2].length; i3++) {
                    CWADataManager.enemyPro[i2][i3] = dataInputStream.readShort();
                }
            }
            for (int i4 = 0; i4 < CWADataManager.enemyName.length; i4++) {
                CWADataManager.enemyName[i4] = dataInputStream.readUTF();
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadEnemyRatio() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/enemyRatio.cwa"));
            HeroControl.enemyRatio = new int[dataInputStream.readShort()][];
            for (int i = 0; i < HeroControl.enemyRatio.length; i++) {
                HeroControl.enemyRatio[i] = new int[dataInputStream.readShort()];
                for (int i2 = 0; i2 < HeroControl.enemyRatio[i].length; i2++) {
                    HeroControl.enemyRatio[i][i2] = dataInputStream.readShort();
                }
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadGameItem() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/item.cwa"));
            int i = dataInputStream.readShort();
            CWADataManager.gameItem = new short[i][][];
            CWADataManager.itemName = new String[i][][];
            for (int i2 = 0; i2 < CWADataManager.gameItem.length; i2++) {
                CWADataManager.gameItem[i2] = new short[dataInputStream.readShort()][];
                for (int i3 = 0; i3 < CWADataManager.gameItem[i2].length; i3++) {
                    CWADataManager.gameItem[i2][i3] = new short[dataInputStream.readShort()];
                    for (int i4 = 0; i4 < CWADataManager.gameItem[i2][i3].length; i4++) {
                        CWADataManager.gameItem[i2][i3][i4] = dataInputStream.readShort();
                    }
                }
            }
            for (int i5 = 0; i5 < CWADataManager.itemName.length; i5++) {
                CWADataManager.itemName[i5] = (String[][]) Array.newInstance((Class<?>) String.class, dataInputStream.readShort(), 2);
                for (int i6 = 0; i6 < CWADataManager.itemName[i5].length; i6++) {
                    CWADataManager.itemName[i5][i6][0] = dataInputStream.readUTF();
                    CWADataManager.itemName[i5][i6][1] = dataInputStream.readUTF();
                }
            }
            int i7 = dataInputStream.readShort();
            HeroControl.equPackageBuff = new short[i7];
            HeroControl.equBuffStr = new String[i7];
            for (int i8 = 0; i8 < i7; i8++) {
                HeroControl.equPackageBuff[i8] = dataInputStream.readShort();
            }
            for (int i9 = 0; i9 < i7; i9++) {
                HeroControl.equBuffStr[i9] = dataInputStream.readUTF();
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadHeroInfo() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/HeroPro.cwa"));
            HeroControl.heroName = new String[dataInputStream.readShort()];
            for (int i = 0; i < HeroControl.heroName.length; i++) {
                HeroControl.heroName[i] = dataInputStream.readUTF();
            }
            HeroControl.f_heroPro = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, dataInputStream.readShort(), dataInputStream.readShort());
            HeroControl.n_heroPro = new int[HeroControl.f_heroPro.length][];
            for (int i2 = 0; i2 < HeroControl.f_heroPro.length; i2++) {
                HeroControl.n_heroPro[i2] = new int[HeroControl.f_heroPro[i2].length];
                for (int i3 = 0; i3 < HeroControl.f_heroPro[i2].length; i3++) {
                    HeroControl.f_heroPro[i2][i3] = dataInputStream.readShort();
                    HeroControl.n_heroPro[i2][i3] = HeroControl.f_heroPro[i2][i3];
                }
            }
            HeroControl.initEqu = (short[][]) Array.newInstance((Class<?>) Short.TYPE, dataInputStream.readShort(), dataInputStream.readShort());
            for (int i4 = 0; i4 < HeroControl.initEqu.length; i4++) {
                for (int i5 = 0; i5 < HeroControl.initEqu[i4].length; i5++) {
                    HeroControl.initEqu[i4][i5] = dataInputStream.readShort();
                }
            }
            HeroControl.skillLearnLv = (short[][]) Array.newInstance((Class<?>) Short.TYPE, dataInputStream.readShort(), dataInputStream.readShort());
            for (int i6 = 0; i6 < HeroControl.skillLearnLv.length; i6++) {
                for (int i7 = 0; i7 < HeroControl.skillLearnLv[i6].length; i7++) {
                    HeroControl.skillLearnLv[i6][i7] = dataInputStream.readShort();
                }
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadHeroRatio() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/heroRatio.cwa"));
            HeroControl.heroRatio = new int[dataInputStream.readShort()][];
            for (int i = 0; i < HeroControl.heroRatio.length; i++) {
                HeroControl.heroRatio[i] = new int[dataInputStream.readShort()];
                for (int i2 = 0; i2 < HeroControl.heroRatio[i].length; i2++) {
                    HeroControl.heroRatio[i][i2] = dataInputStream.readShort();
                }
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadRoomEnemyID() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/sEenemyID/" + GameManager.sceneID + "/" + GameManager.roomID + ".cwa"));
            CWADataManager.enemyID = new short[dataInputStream.readInt()];
            for (int i = 0; i < CWADataManager.enemyID.length; i++) {
                CWADataManager.enemyID[i] = dataInputStream.readShort();
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadShopData() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/shop.cwa"));
            CWADataManager.shopItem = new short[dataInputStream.readInt()][];
            for (int i = 0; i < CWADataManager.shopItem.length; i++) {
                CWADataManager.shopItem[i] = new short[dataInputStream.readInt()];
                for (int i2 = 0; i2 < CWADataManager.shopItem[i].length; i2++) {
                    CWADataManager.shopItem[i][i2] = dataInputStream.readShort();
                }
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadSkillData() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/skill.cwa"));
            int i = dataInputStream.readShort();
            CWADataManager.skill = new short[i][];
            CWADataManager.skillName = (String[][]) Array.newInstance((Class<?>) String.class, i, 2);
            for (int i2 = 0; i2 < CWADataManager.skillName.length; i2++) {
                CWADataManager.skillName[i2][0] = dataInputStream.readUTF();
                CWADataManager.skillName[i2][1] = dataInputStream.readUTF();
            }
            for (int i3 = 0; i3 < CWADataManager.skill.length; i3++) {
                CWADataManager.skill[i3] = new short[dataInputStream.readShort()];
                for (int i4 = 0; i4 < CWADataManager.skill[i3].length; i4++) {
                    CWADataManager.skill[i3][i4] = dataInputStream.readShort();
                }
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadTaskData() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/task.cwa"));
            int i = dataInputStream.readShort();
            CWADataManager.taskInfo = new short[i][];
            CWADataManager.taskStr = (String[][]) Array.newInstance((Class<?>) String.class, i, 2);
            short[][] sArr = new short[i][];
            for (int i2 = 0; i2 < sArr.length; i2++) {
                sArr[i2] = new short[dataInputStream.readShort()];
                for (int i3 = 0; i3 < sArr[i2].length; i3++) {
                    sArr[i2][i3] = dataInputStream.readShort();
                }
            }
            for (int i4 = 0; i4 < sArr.length; i4++) {
                CWADataManager.taskInfo[i4] = new short[sArr[i4].length + 3];
                System.arraycopy(sArr[i4], 0, CWADataManager.taskInfo[i4], 3, sArr[i4].length);
            }
            for (int i5 = 0; i5 < CWADataManager.taskStr.length; i5++) {
                CWADataManager.taskStr[i5][0] = dataInputStream.readUTF();
                CWADataManager.taskStr[i5][1] = dataInputStream.readUTF();
            }
            int i6 = 0;
            for (int i7 = 0; i7 < CWADataManager.taskInfo.length; i7++) {
                if (CWADataManager.taskInfo[i7][11] == 2) {
                    i6++;
                }
            }
            CWADataManager.taskComTime = (long[][]) Array.newInstance((Class<?>) Long.TYPE, i6, 2);
            int i8 = 0;
            for (int i9 = 0; i9 < CWADataManager.taskInfo.length; i9++) {
                if (CWADataManager.taskInfo[i9][11] == 2) {
                    CWADataManager.taskComTime[i8][0] = i9;
                    CWADataManager.taskComTime[i8][1] = -1;
                    i8++;
                }
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadTrackerData(int i, int i2) {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/t/" + i + "/" + i2 + ".cwa"));
            trackerXY = new short[dataInputStream.readInt()][];
            for (int i3 = 0; i3 < trackerXY.length; i3++) {
                trackerXY[i3] = new short[dataInputStream.readInt()];
                for (int i4 = 0; i4 < trackerXY[i3].length; i4++) {
                    trackerXY[i3][i4] = dataInputStream.readShort();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadWorldActorSprite() {
        for (int i = 0; i < CWADataManager.worldSprite.length; i++) {
            CWADataManager.spriteSort[i] = i;
            switch (CWADataManager.roomActor[i][0]) {
                case 0:
                    CWADataManager.worldSprite[i] = new SpriteNpc();
                    break;
                case 1:
                    CWADataManager.worldSprite[i] = new SpriteDoor();
                    break;
                case 2:
                    CWADataManager.worldSprite[i] = new SpriteEnemy();
                    break;
                case 3:
                    CWADataManager.worldSprite[i] = new SpriteProp();
                    break;
                case 4:
                    CWADataManager.worldSprite[i] = new SpriteHero();
                    break;
                case 5:
                    CWADataManager.worldSprite[i] = new SpriteBiuld();
                    break;
                case 6:
                    CWADataManager.worldSprite[i] = new SpriteTrigger();
                    break;
            }
            CWADataManager.worldSprite[i].initSprite(CWADataManager.roomActor[i][1], false);
            CWADataManager.worldSprite[i].initActorPro(i, CWADataManager.roomActor[i]);
            if (CWADataManager.roomActor[i][0] == 3) {
                if (SpriteProp.isBoxOpen(((SpriteProp) CWADataManager.worldSprite[i]).boxID) && CWADataManager.worldSprite[i].isVisible()) {
                    CWADataManager.worldSprite[i].setVisible(true);
                } else {
                    CWADataManager.worldSprite[i].setVisible(false);
                }
            }
        }
        if (GameManager.doorID != -1) {
            CWADataManager.worldSprite[HeroControl.followID[0]].setPosition(CWADataManager.worldSprite[GameManager.doorID].getActorX(), CWADataManager.worldSprite[GameManager.doorID].getActorY());
            GameManager.doorID = -1;
        }
        if (GameManager.nextSceneX == -1 && GameManager.nextSceneY == -1) {
            return;
        }
        CWADataManager.worldSprite[HeroControl.followID[0]].setPosition(GameManager.nextSceneX, GameManager.nextSceneY);
        GameManager.nextSceneX = -1;
        GameManager.nextSceneY = -1;
    }

    public static void loadXingXiuData() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/d/XingXiu.cwa"));
            int i = dataInputStream.readShort();
            CWADataManager.XingXiuPro = new short[i][];
            CWADataManager.XingXiuName = new String[i];
            SpriteXingXiu.xingXiuBuffInfo = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, i, 4);
            SpriteXingXiu.xingXiuAP = new short[i];
            for (int i2 = 0; i2 < i; i2++) {
                SpriteXingXiu.xingXiuAP[i2] = 100;
            }
            short[][] sArr = new short[i][];
            for (int i3 = 0; i3 < CWADataManager.XingXiuName.length; i3++) {
                CWADataManager.XingXiuName[i3] = dataInputStream.readUTF();
            }
            for (int i4 = 0; i4 < sArr.length; i4++) {
                sArr[i4] = new short[dataInputStream.readShort()];
                for (int i5 = 0; i5 < sArr[i4].length; i5++) {
                    sArr[i4][i5] = dataInputStream.readShort();
                }
            }
            for (int i6 = 0; i6 < CWADataManager.XingXiuPro.length; i6++) {
                CWADataManager.XingXiuPro[i6] = new short[sArr[i6].length + 3];
                System.arraycopy(sArr[i6], 0, CWADataManager.XingXiuPro[i6], 3, sArr[i6].length);
                SpriteXingXiu.initPro(i6);
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void openShutter(int i) {
        setScreenDark(-1);
        gotoState = i;
    }

    public static void setScreenDark(int i) {
        screenDarkArg[0] = 20;
        tileWidth = CWACommon.getWidth() / screenDarkArg[0];
        screenDarkArg[1] = ((CWACommon.getHeight() - 1) / screenDarkArg[0]) + 1;
        screenDarkArg[2] = i;
        screenDarkArg[3] = CWATools.getRandom(0, 7);
        screenDarkArg[4] = 0;
        isScreenDark = true;
    }
}
