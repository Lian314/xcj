package com.CWA2DAPI.cwabase2d;

import com.CWA2DAPI.CWACommon;
import com.CWA2DAPI.CWAGlobal;
import com.CWA2DAPI.CWATools;
import com.android.Util.AndroidUtil;
import java.io.DataInputStream;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class CWAMap implements CWAGlobal {
    private static CWAMap _map;
    private static final int[] transforms = {0, 5, 3, 6, 2, 4, 1, 7};
    private int _screenH;
    private int _screenW;
    private byte layerCount;
    public int leftTopX;
    public int leftTopY;
    protected short[][][] mapData;
    public int mapH;
    public int mapOffX;
    public int mapOffY;
    public int mapW;
    private short[][] modData;
    protected int numX;
    protected int numY;
    protected int startX;
    protected int startY;
    public byte type;
    private short _mapWidth = -1;
    private short _mapHeight = -1;
    private short _tileWidth = -1;
    private short _tileHeight = -1;
    public int _mapId = -1;
    private int _preMapId = -1;
    public byte _modId = -1;
    private byte _preModId = -1;
    private Image[] _mapImg = null;
    protected byte[] mapLayerType = null;

    public CWAMap() {
        this._screenW = -1;
        this._screenH = -1;
        this._screenH = (int) (AndroidUtil.J2ME_SCREEN_Y > 0.0f ? AndroidUtil.J2ME_SCREEN_Y : CWACommon.getHeight());
        this._screenW = (int) (AndroidUtil.FULL_SCREEN_X > 0.0f ? AndroidUtil.FULL_SCREEN_X : CWACommon.getWidth());
    }

    private void _loadMap() {
        this._screenH = (int) (AndroidUtil.J2ME_SCREEN_Y > 0.0f ? AndroidUtil.J2ME_SCREEN_Y : CWACommon.getHeight());
        this._screenW = (int) (AndroidUtil.FULL_SCREEN_X > 0.0f ? AndroidUtil.FULL_SCREEN_X : CWACommon.getWidth());
        short s;
        short s2;
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/map/map_" + this._mapId + ".mid"));
            byte b = dataInputStream.readByte();
            this._preModId = this._modId;
            this._modId = dataInputStream.readByte();
            _loadMod();
            if (b == 1) {
                this._mapWidth = dataInputStream.readByte();
            } else {
                this._mapWidth = dataInputStream.readShort();
            }
            if (b == 1) {
                this._mapHeight = dataInputStream.readByte();
            } else {
                this._mapHeight = dataInputStream.readShort();
            }
            this._tileWidth = dataInputStream.readByte();
            this._tileHeight = this._tileWidth;
            this.mapW = this._mapWidth * this._tileWidth;
            this.mapH = this._mapHeight * this._tileHeight;
            this.mapOffX = this.mapW < this._screenW ? (this._screenW - this.mapW) >> 1 : 0;
            this.mapOffY = this.mapH < this._screenH ? (this._screenH - this.mapH) >> 1 : 0;
            this.layerCount = dataInputStream.readByte();
            this.mapLayerType = new byte[this.layerCount];
            this.mapData = new short[this.layerCount][][];
            for (int i = 0; i < this.layerCount; i++) {
                byte b2 = dataInputStream.readByte();
                this.mapLayerType[i] = dataInputStream.readByte();
                int i2 = dataInputStream.readShort();
                if (this.mapLayerType[b2] == 1) {
                    this.mapData[b2] = new short[this._mapWidth][this._mapHeight];
                    for (int i3 = 0; i3 < this._mapWidth; i3++) {
                        for (int i4 = 0; i4 < this._mapHeight; i4++) {
                            this.mapData[b2][i3][i4] = -1;
                        }
                    }
                } else {
                    this.mapData[b2] = new short[i2][4];
                }
                for (int i5 = 0; i5 < i2; i5++) {
                    if (b == 1) {
                        s = dataInputStream.readByte();
                        s2 = dataInputStream.readByte();
                    } else {
                        s = dataInputStream.readShort();
                        s2 = dataInputStream.readShort();
                    }
                    short s3 = dataInputStream.readShort();
                    if (this.mapLayerType[b2] == 1) {
                        this.mapData[i][s][s2] = (short) (s3 & 4095);
                    } else {
                        this.mapData[i][i5][1] = s;
                        this.mapData[i][i5][2] = s2;
                        this.mapData[i][i5][0] = (short) (s3 & 4095);
                        this.mapData[i][i5][3] = (short) ((s3 & 28672) >> 12);
                    }
                }
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void _loadMod() {
        releaseMapImg(this._preModId);
        this._mapImg = new Image[CWADataManager.modImageIndex[this._modId].length];
        for (int i = 1; i < this._mapImg.length; i++) {
            this._mapImg[i] = CWAImageManager.getImg(CWADataManager.modImageIndex[this._modId][i]);
        }
        try {
            DataInputStream dataInputStream = new DataInputStream(AndroidUtil.getResourceAsStream("/data/mod/mod_" + ((int) this._modId) + ".mid"));
            int i2 = dataInputStream.readShort();
            this.modData = new short[i2][5];
            for (int i3 = 0; i3 < i2; i3++) {
                this.modData[i3][0] = dataInputStream.readByte();
                this.modData[i3][1] = dataInputStream.readShort();
                this.modData[i3][2] = dataInputStream.readShort();
                this.modData[i3][3] = dataInputStream.readShort();
                this.modData[i3][4] = dataInputStream.readShort();
            }
            dataInputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static CWAMap getInstance() {
        if (_map == null) {
            _map = new CWAMap();
        }
        return _map;
    }

    public void clear() {
        for (int i = 0; i < this._mapImg.length; i++) {
            this._mapImg[i] = null;
        }
        this._mapImg = null;
        for (int i2 = 0; i2 < CWADataManager.modImageIndex[this._modId].length; i2++) {
            CWAImageManager.releaseImg(CWADataManager.modImageIndex[this._modId][i2]);
        }
        release();
    }

    public void drawLayerColl(Graphics graphics, int i) {
        for (int i2 = 0; i2 <= this.numX; i2++) {
            for (int i3 = 0; i3 <= this.numY; i3++) {
                short s = this.mapData[i][this.startX + i2][this.startY + i3];
                if (s != -1) {
                    if (this.modData[s][1] != 0 || this.modData[s][2] != 0) {
                        graphics.drawRegion(this._mapImg[0], 0, 0, this.modData[s][3], this.modData[s][4], 0, (this.mapOffX + (this._tileWidth * i2)) - (this.leftTopX % this._tileWidth), (this.mapOffY + (this._tileHeight * i3)) - (this.leftTopY % this._tileHeight), 20);
                    }
                    graphics.drawRegion(this._mapImg[0], this.modData[s][1], this.modData[s][2], this.modData[s][3], this.modData[s][4], 0, (this.mapOffX + (this._tileWidth * i2)) - (this.leftTopX % this._tileWidth), (this.mapOffY + (this._tileHeight * i3)) - (this.leftTopY % this._tileHeight), 20);
                }
            }
        }
    }

    public void drawLayerGrid(Graphics graphics, int i) {
        for (int i2 = 0; i2 <= this.numX; i2++) {
            for (int i3 = 0; i3 <= this.numY; i3++) {
                short s = this.mapData[i][this.startX + i2][this.startY + i3];
                if (s != -1) {
                    short s2 = (short) (s & 4095);
                    graphics.drawRegion(this._mapImg[this.modData[s2][0]], this.modData[s2][1], this.modData[s2][2], this.modData[s2][3], this.modData[s2][4], (short) transforms[(s & 28672) >> 12], (this.mapOffX + (this._tileWidth * i2)) - (this.leftTopX % this._tileWidth), (this.mapOffY + (this._tileHeight * i3)) - (this.leftTopY % this._tileHeight), 20);
                }
            }
        }
    }

    public void drawLayerTile(Graphics graphics, int i) {
        for (int i2 = 0; i2 < this.mapData[i].length; i2++) {
            if (this.mapData[i][i2][2] >= 0 && CWATools.isCollide(this.mapData[i][i2][1], this.mapData[i][i2][2], this.modData[this.mapData[i][i2][0]][3], this.modData[this.mapData[i][i2][0]][4], this.startX, this.startY, this.numX, this.numY, this.mapData[i][i2][3]) && this._mapImg[this.modData[this.mapData[i][i2][0]][0]] != null) {
                graphics.drawRegion(this._mapImg[this.modData[this.mapData[i][i2][0]][0]], this.modData[this.mapData[i][i2][0]][1], this.modData[this.mapData[i][i2][0]][2], this.modData[this.mapData[i][i2][0]][3], this.modData[this.mapData[i][i2][0]][4], transforms[this.mapData[i][i2][3]], (this.mapOffX + ((this.mapData[i][i2][1] - this.startX) * this._tileWidth)) - (this.leftTopX % this._tileWidth), (this.mapOffY + ((this.mapData[i][i2][2] - this.startY) * this._tileHeight)) - (this.leftTopY % this._tileHeight), 20);
            }
        }
    }

    public void drawMap(Graphics graphics) {
        graphics.setColor(this.mapOffX > 0 ? 0x161210 : 0);
        graphics.fillRect(0, 0, this._screenW, this._screenH);
        for (int i = 0; i < this.mapLayerType.length; i++) {
            if (this.mapLayerType[i] != 1) {
                drawMap(graphics, this.mapLayerType[i]);
            }
        }
        if (this.mapOffX > 0) {
            graphics.setColor(0x6E5634);
            graphics.drawLine(this.mapOffX - 1, 0, this.mapOffX - 1, this._screenH);
            graphics.drawLine(this.mapOffX + this.mapW, 0, this.mapOffX + this.mapW, this._screenH);
        }
    }

    public void drawMap(Graphics graphics, int i) {
        switch (this.mapLayerType[i]) {
            case 0:
                drawLayerTile(graphics, i);
                break;
            default:
                drawLayerTile(graphics, i);
                break;
        }
    }

    public short[][] getLayerData(int i) {
        return this.mapData[i];
    }

    public short getMapColData(int i, int i2) {
        if (i < 0 || i2 < 1 || i >= this._mapWidth || i2 >= this._mapHeight) {
            return (short) -2;
        }
        return this.mapData[1][i][i2];
    }

    public byte getMapTile(int i, int i2, int i3) {
        if (isMapBorder(i2, i3)) {
            return (byte) -2;
        }
        int i4 = i2 / this._tileWidth;
        int i5 = i3 / this._tileHeight;
        if (i5 < 0) {
            i5 = 0;
        }
        if (i4 < 0) {
            i4 = 0;
        }
        if (i4 > this._mapWidth) {
            i4 = this._mapWidth;
        }
        if (i5 > this._mapHeight) {
            i5 = this._mapHeight;
        }
        return (byte) this.mapData[i][i4][i5];
    }

    public int getTileHeight() {
        return this._tileHeight;
    }

    public int getTileWidth() {
        return this._tileWidth;
    }

    public void initMap(int i) {
        this._preMapId = this._mapId;
        this._mapId = i;
        _loadMap();
        CWACommon.setBackColor(13626111);
    }

    public boolean isMapBorder(int i, int i2) {
        return i <= 0 || i >= this.mapW || i2 <= 0 || i2 >= this.mapH;
    }

    public void release() {
        this.mapData = null;
        this.mapLayerType = null;
        this.modData = null;
    }

    public void releaseMapImg(int i) {
        if (this._mapImg != null) {
            for (int i2 = 0; i2 < this._mapImg.length; i2++) {
                if (this._mapImg[i2] != null && i > -1) {
                    CWAImageManager.releaseImg(CWADataManager.modImageIndex[i][i2]);
                    this._mapImg[i2] = null;
                }
            }
            this._mapImg = null;
        }
    }

    public void setMapColData(int i, int i2, short s) {
        if (i < 0 || i2 < 1 || i >= this._mapWidth || i2 >= this._mapHeight) {
            return;
        }
        this.mapData[1][i][i2] = s;
    }

    public final void setScreen(int i, int i2) {
        this.leftTopX = i - (this._screenW / 2);
        this.leftTopY = i2 - (this._screenH / 2);
        if (this.leftTopX + this._screenW >= this._mapWidth * this._tileWidth) {
            this.leftTopX = (this._mapWidth * this._tileWidth) - this._screenW;
        }
        if (this.leftTopX <= 0) {
            this.leftTopX = 0;
        }
        if (this.leftTopY + this._screenH >= this._mapHeight * this._tileHeight) {
            this.leftTopY = (this._mapHeight * this._tileHeight) - this._screenH;
        }
        if (this.leftTopY <= 0) {
            this.leftTopY = 0;
        }
    }

    public void update() {
        this.startY = this.leftTopY / this._tileHeight;
        this.startX = this.leftTopX / this._tileWidth;
        this.numY = (this._screenH / this._tileHeight) + 1;
        this.numX = (this._screenW / this._tileWidth) + 1;
        if (this.startY + this.numY >= this._mapHeight) {
            this.numY = (this._mapHeight - 1) - this.startY;
        }
        if (this.numX + this.startX >= this._mapWidth) {
            this.numX = (this._mapWidth - 1) - this.startX;
        }
    }
}
