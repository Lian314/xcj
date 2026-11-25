package com.CWA2DAPI.cwabase2d;

import com.CWA2DAPI.cwaEX.CWASprActor;
import com.CWAEvent.CWAEvent;
import com.android.Util.AndroidUtil;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class CWADataManager {
    public static String[] BOSSName;
    public static int[] BOSSPro;
    public static short[][][] DataBase;
    public static String[] NPCName;
    public static String[] XingXiuName;
    public static short[][] XingXiuPro;
    public static String[][] buffName;
    public static short[][] buffPro;
    public static String[][] debuffName;
    public static short[][] debuffPro;
    public static short[][] effectData;
    public static short[] enemyID;
    public static String[] enemyName;
    public static short[][] enemyPro;
    public static short[][][] gameItem;
    public static String[][][] itemName;
    public static short[][] modImageIndex;
    public static short[][] objectSpriteIndex;
    public static short[][] roomActor;
    public static CWAEvent[] roomEvent;
    public static String roomName;
    public static int[][][] roomStructure;
    public static int[][] sceneStructure;
    public static short[][] shopItem;
    public static short shopItemIndex = 0;
    public static short[][] skill;
    public static String[][] skillName;
    public static int[] spriteSort;
    public static int spriteSortCount;
    public static long[][] taskComTime;
    public static short[][] taskInfo;
    public static String[][] taskStr;
    public static int[][] texData;
    public static short[] tzsx;
    public static CWAEvent[] worldEvent;
    public static CWASprActor[] worldSprite;
    private short[] _roomLength;

    public static void _loadModImage() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/mod/modInfo.mid"));
            int i = dataInputStream.readByte();
            modImageIndex = new short[i][];
            for (int i2 = 0; i2 < i; i2++) {
                int i3 = dataInputStream.readByte();
                modImageIndex[i2] = new short[i3];
                for (int i4 = 0; i4 < i3; i4++) {
                    modImageIndex[i2][i4] = dataInputStream.readShort();
                }
            }
            dataInputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void init() {
        loadObjectSpriteIndex();
    }

    private static void loadGameStructure(String str) {
        try {
            InputStream resourceAsStream = AndroidUtil.getResourceAsStream(str);
            DataInputStream dataInputStream = new DataInputStream(resourceAsStream);
            int i = dataInputStream.readShort();
            sceneStructure = new int[i][];
            roomStructure = new int[i][][];
            for (int i2 = 0; i2 < i; i2++) {
                sceneStructure[i2] = new int[6];
                sceneStructure[i2][0] = dataInputStream.readShort();
                sceneStructure[i2][1] = dataInputStream.readShort();
                sceneStructure[i2][2] = dataInputStream.readByte();
                sceneStructure[i2][3] = dataInputStream.readByte();
                sceneStructure[i2][4] = dataInputStream.readInt();
                sceneStructure[i2][5] = dataInputStream.readInt();
                int i3 = dataInputStream.readByte();
                roomStructure[i2] = new int[i3][];
                for (int i4 = 0; i4 < i3; i4++) {
                    roomStructure[i2][i4] = new int[6];
                    roomStructure[i2][i4][0] = dataInputStream.readShort();
                    roomStructure[i2][i4][1] = dataInputStream.readShort();
                    roomStructure[i2][i4][2] = dataInputStream.readByte();
                    roomStructure[i2][i4][3] = dataInputStream.readByte();
                    roomStructure[i2][i4][4] = dataInputStream.readInt();
                    roomStructure[i2][i4][5] = dataInputStream.readInt();
                }
            }
            dataInputStream.close();
            resourceAsStream.close();
        } catch (Exception e) {
        }
    }

    public static void loadObjectSpriteIndex() {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/world/actimage.mid"));
            objectSpriteIndex = new short[dataInputStream.readShort()][];
            for (int i = 0; i < objectSpriteIndex.length; i++) {
                objectSpriteIndex[i] = new short[dataInputStream.readShort() + 1];
                for (int i2 = 0; i2 < objectSpriteIndex[i].length; i2++) {
                    if (i2 == 0) {
                        objectSpriteIndex[i][i2] = (short) i;
                    } else {
                        objectSpriteIndex[i][i2] = dataInputStream.readShort();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadRoomEvent(int i, int i2, String str) {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream(String.valueOf(str) + "scene_" + i + ".mid"));
            short[] sArr = new short[dataInputStream.readShort()];
            for (int i3 = 0; i3 < sArr.length; i3++) {
                sArr[i3] = dataInputStream.readShort();
            }
            int i4 = 0;
            for (int i5 = 0; i5 < i2; i5++) {
                i4 += sArr[i5];
            }
            dataInputStream.skipBytes(i4);
            int i6 = dataInputStream.readShort();
            String[] strArr = new String[i6];
            for (int i7 = 0; i7 < i6; i7++) {
                short s = dataInputStream.readShort();
                StringBuffer stringBuffer = new StringBuffer();
                for (int i8 = 0; i8 < s; i8++) {
                    stringBuffer.append((char) dataInputStream.readShort());
                }
                strArr[i7] = stringBuffer.toString();
            }
            byte b = dataInputStream.readByte();
            StringBuffer stringBuffer2 = new StringBuffer();
            for (int i9 = 0; i9 < b; i9++) {
                stringBuffer2.append((char) dataInputStream.readShort());
            }
            roomName = stringBuffer2.toString();
            CWAMap.getInstance().initMap(dataInputStream.readShort());
            dataInputStream.readShort();
            int i10 = dataInputStream.readShort();
            roomActor = new short[i10][];
            worldSprite = new CWASprActor[i10];
            spriteSort = new int[i10];
            for (int i11 = 0; i11 < i10; i11++) {
                roomActor[i11] = new short[dataInputStream.readShort()];
                roomActor[i11][0] = dataInputStream.readByte();
                roomActor[i11][1] = dataInputStream.readShort();
                roomActor[i11][2] = dataInputStream.readShort();
                roomActor[i11][3] = dataInputStream.readShort();
                roomActor[i11][4] = dataInputStream.readShort();
                roomActor[i11][5] = dataInputStream.readByte();
                roomActor[i11][6] = dataInputStream.readByte();
                switch (roomActor[i11][0]) {
                    case 0:
                        roomActor[i11][7] = dataInputStream.readByte();
                        roomActor[i11][8] = dataInputStream.readByte();
                        roomActor[i11][9] = dataInputStream.readByte();
                        roomActor[i11][10] = dataInputStream.readByte();
                        roomActor[i11][11] = dataInputStream.readShort();
                        roomActor[i11][12] = dataInputStream.readShort();
                        break;
                    case 1:
                        roomActor[i11][7] = dataInputStream.readByte();
                        roomActor[i11][8] = dataInputStream.readShort();
                        roomActor[i11][9] = dataInputStream.readShort();
                        roomActor[i11][10] = dataInputStream.readShort();
                        break;
                    case 2:
                        roomActor[i11][7] = dataInputStream.readByte();
                        if (roomActor[i11][7] == 1) {
                            roomActor[i11][8] = dataInputStream.readByte();
                            roomActor[i11][9] = dataInputStream.readByte();
                            roomActor[i11][10] = dataInputStream.readByte();
                            roomActor[i11][11] = dataInputStream.readByte();
                            roomActor[i11][12] = dataInputStream.readByte();
                        }
                        break;
                    case 3:
                        roomActor[i11][7] = dataInputStream.readByte();
                        roomActor[i11][8] = dataInputStream.readByte();
                        roomActor[i11][9] = dataInputStream.readByte();
                        roomActor[i11][10] = dataInputStream.readShort();
                        roomActor[i11][11] = dataInputStream.readShort();
                        break;
                    case 4:
                        roomActor[i11][7] = dataInputStream.readByte();
                        roomActor[i11][8] = dataInputStream.readByte();
                        break;
                    case 5:
                        roomActor[i11][7] = dataInputStream.readByte();
                        roomActor[i11][8] = dataInputStream.readByte();
                        break;
                    case 6:
                        roomActor[i11][7] = dataInputStream.readShort();
                        roomActor[i11][8] = dataInputStream.readShort();
                        roomActor[i11][9] = dataInputStream.readShort();
                        break;
                }
            }
            int i12 = dataInputStream.readShort();
            NPCName = new String[i12];
            for (int i13 = 0; i13 < i12; i13++) {
                StringBuffer stringBuffer3 = new StringBuffer();
                byte b2 = dataInputStream.readByte();
                for (int i14 = 0; i14 < b2; i14++) {
                    stringBuffer3.append((char) (((dataInputStream.readByte() & 255) << 8) | (dataInputStream.readByte() & 255)));
                }
                NPCName[i13] = stringBuffer3.toString();
            }
            int i15 = dataInputStream.readShort();
            roomEvent = new CWAEvent[i15];
            for (int i16 = 0; i16 < i15; i16++) {
                roomEvent[i16] = new CWAEvent();
                roomEvent[i16].init(dataInputStream, i16, strArr);
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadWorldEvent(String str) {
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream(str));
            int i = dataInputStream.readShort();
            String[] strArr = new String[i];
            for (int i2 = 0; i2 < i; i2++) {
                byte b = dataInputStream.readByte();
                StringBuffer stringBuffer = new StringBuffer();
                for (int i3 = 0; i3 < b; i3++) {
                    stringBuffer.append((char) ((dataInputStream.read() << 8) | dataInputStream.read()));
                }
                strArr[i2] = stringBuffer.toString();
            }
            int i4 = dataInputStream.readShort();
            worldEvent = new CWAEvent[i4];
            for (int i5 = 0; i5 < i4; i5++) {
                worldEvent[i5] = new CWAEvent();
                worldEvent[i5].init(dataInputStream, i5, strArr);
            }
            dataInputStream.close();
        } catch (Exception e) {
        }
    }
}
