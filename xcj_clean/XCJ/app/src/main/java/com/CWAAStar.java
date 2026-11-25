package com;

import com.CWA2DAPI.CWAGlobal;
import com.CWA2DAPI.cwaEX.CWASprActor;
import com.CWA2DAPI.cwabase2d.CWAMap;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class CWAAStar implements CWAGlobal {
    private static final int CURSE_NODE = 0;
    private static final int MAP_UNREACH = 0;
    private static final int NODE_F = 2;
    private static final int NODE_G = 3;
    private static final int NODE_H = 4;
    private static final int PARERT_NODE = 1;
    private static CWAAStar aStar;
    private int[][] closeList;
    public CWASprActor[] destination;
    private int endIndex;
    public CWASprActor face;
    public CWASprActor hand;
    private CWASprActor heroSpr;
    private int mapColCount;
    private int mapOff_X;
    private int mapOff_Y;
    private int mapRowCount;
    private int[][] openList;
    private int[] path;
    public Image pathImg;
    private int pathIndex;
    private int pathMax;
    private short[] phyMap;
    private int startIndex;
    private int tile_h;
    private int tile_w;
    private int[] tempOpenList = new int[5];
    private int openListMax = 0;
    private int closeListMax = 0;
    private int father = 0;
    private int OpenListIndex = 0;
    private boolean isFind = false;
    private int fatherNoteIndex = 0;
    private int autoColCount = 0;
    int moveOffX = 0;
    int moveOffY = 0;
    private boolean[] inClose;
    private int[] openPos;
    private int[] parentMap;
    private byte[] cellState;
    private int[] cellSafeX;
    private int[] cellSafeY;
    private int[] wpX;
    private int[] wpY;
    private int wpCount = 0;
    private int wpIdx = 0;
    private int colOffX = -8;
    private int colOffY = -8;
    private int colBoxW = 16;
    private int colBoxH = 16;
    private boolean hasColBox = false;
    private int anchorX = -1;
    private int anchorY = -1;
    private int anchorFrames = 0;
    private boolean repathAttempted = false;

    private void addCloseList(int[] iArr) {
        if (this.closeListMax >= this.closeList.length) {
            return;
        }
        System.arraycopy(iArr, 0, this.closeList[this.closeListMax], 0, iArr.length);
        this.closeListMax++;
        int node = iArr[0];
        if (node >= 0 && node < this.inClose.length) {
            this.inClose[node] = true;
            this.parentMap[node] = iArr[1];
        }
    }

    private void initColliderEnvelope() {
        int rawW = this.heroSpr.getColW();
        int rawH = this.heroSpr.getColH();
        if (rawW <= 0 || rawH <= 0) {
            this.hasColBox = false;
            return;
        }
        this.hasColBox = true;
        int hx = this.heroSpr.getActorX();
        int hy = this.heroSpr.getActorY();
        int minOffX = this.heroSpr.getColX() - hx;
        int minOffY = this.heroSpr.getColY() - hy;
        int maxRight = minOffX + rawW;
        int maxBottom = minOffY + rawH;
        // Take tight envelope across stand/walk directions (actions 0..7) so turning never clips walls
        if (this.heroSpr.sprite != null && this.heroSpr.sprite.sprData != null
                && this.heroSpr.sprite.sprData.actions != null && this.heroSpr.sprite.sprData.beattData != null) {
            short[][] actions = this.heroSpr.sprite.sprData.actions;
            short[][] beatt = this.heroSpr.sprite.sprData.beattData;
            int limit = Math.min(8, actions.length);
            for (int a = 0; a < limit; a++) {
                if (actions[a] != null && actions[a].length >= 2) {
                    int bIdx = actions[a][1];
                    if (bIdx >= 0 && bIdx < beatt.length && beatt[bIdx] != null && beatt[bIdx].length >= 4) {
                        int bx = beatt[bIdx][0];
                        int by = beatt[bIdx][1];
                        int bw = beatt[bIdx][2];
                        int bh = beatt[bIdx][3];
                        if (bw > 0 && bh > 0 && bw <= 40 && bh <= 40) {
                            if (bx < minOffX) minOffX = bx;
                            if (by < minOffY) minOffY = by;
                            if (bx + bw > maxRight) maxRight = bx + bw;
                            if (by + bh > maxBottom) maxBottom = by + bh;
                        }
                    }
                }
            }
        }
        this.colOffX = minOffX;
        this.colOffY = minOffY;
        this.colBoxW = maxRight - minOffX;
        this.colBoxH = maxBottom - minOffY;
    }

    private boolean isPosMapClear(int actorX, int actorY) {
        CWAMap map = CWAMap.getInstance();
        int tileW = map.getTileWidth();
        if (tileW <= 0) {
            return true;
        }
        if (!this.hasColBox) {
            int col = actorX / this.tile_w;
            int row = actorY / this.tile_h;
            if (col < 0 || col >= this.mapRowCount || row < 0 || row >= this.mapColCount) {
                return false;
            }
            return HeroControl.isHeroFly || this.phyMap[col + (row * this.mapRowCount)] != 0;
        }
        int cx = actorX + this.colOffX;
        int cy = actorY + this.colOffY;
        int cw = this.colBoxW;
        int ch = this.colBoxH;
        if (cx <= 0 || cx + cw > map.mapW || cy <= 0 || cy + ch > map.mapH) {
            return false;
        }
        int tx1 = cx / tileW;
        int tx2 = (cx + cw) / tileW;
        int ty1 = cy / tileW;
        int ty2 = (cy + ch) / tileW;
        int q1 = tileW >> 2;
        int q3 = q1 * 3;
        for (int tx = tx1; tx <= tx2; tx++) {
            for (int ty = ty1; ty <= ty2; ty++) {
                short colData = map.getMapColData(tx, ty);
                if (HeroControl.isHeroFly) {
                    if (colData == -2) {
                        return false;
                    }
                    continue;
                }
                switch (colData) {
                    case -2:
                    case 0:
                        return false;
                    case 1:
                        if (cy < q1 + (tileW * ty)) return false;
                        break;
                    case 2:
                        if (cx < q1 + (tileW * tx)) return false;
                        break;
                    case 3:
                        if (cy + ch > (tileW * ty) + q3) return false;
                        break;
                    case 4:
                        if (cx + cw > (tileW * tx) + q3) return false;
                        break;
                    case 5:
                        if (cx < q1 + (tileW * tx) || cy < q1 + (tileW * ty)) return false;
                        break;
                    case 6:
                        if (cx < q1 + (tileW * tx) || cy + ch > (tileW * ty) + q3) return false;
                        break;
                    case 7:
                        if (cy + ch > (tileW * ty) + q3 || cx + cw > (tileW * tx) + q3) return false;
                        break;
                    case 8:
                        if (cx + cw > (tileW * tx) + q3 || cy < q1 + (tileW * ty)) return false;
                        break;
                }
            }
        }
        return true;
    }

    private boolean isCellPassable(int idx) {
        if (idx < 0 || idx >= this.phyMap.length) {
            return false;
        }
        byte state = this.cellState[idx];
        if (state != 0) {
            return state == 1;
        }
        int c = idx % this.mapRowCount;
        int r = idx / this.mapRowCount;
        int cx = (c * this.tile_w) + (this.tile_w >> 1);
        int cy = (r * this.tile_h) + (this.tile_h >> 1);
        if (!HeroControl.isHeroFly && this.phyMap[idx] == 0) {
            this.cellState[idx] = 2;
            return false;
        }
        if (isPosMapClear(cx, cy)) {
            this.cellSafeX[idx] = cx;
            this.cellSafeY[idx] = cy;
            this.cellState[idx] = 1;
            return true;
        }
        if (!HeroControl.isHeroFly && this.hasColBox) {
            int halfW = Math.max(4, this.tile_w >> 1);
            int[] ox = {5, -5, 0, 0, halfW, -halfW, 0, 0, 5, -5, 5, -5};
            int[] oy = {0, 0, 5, -5, 0, 0, halfW, -halfW, 5, 5, -5, -5};
            for (int k = 0; k < ox.length; k++) {
                int sx = cx + ox[k];
                int sy = cy + oy[k];
                if (isPosMapClear(sx, sy)) {
                    this.cellSafeX[idx] = sx;
                    this.cellSafeY[idx] = sy;
                    this.cellState[idx] = 1;
                    return true;
                }
            }
        }
        this.cellState[idx] = 2;
        return false;
    }

    private boolean hasLineOfSight(int x1, int y1, int x2, int y2) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int maxD = Math.max(Math.abs(dx), Math.abs(dy));
        if (maxD <= 2) {
            return isPosMapClear(x2, y2);
        }
        int steps = (maxD + 2) / 3;
        for (int k = 1; k <= steps; k++) {
            int sx = x1 + ((dx * k) / steps);
            int sy = y1 + ((dy * k) / steps);
            if (!isPosMapClear(sx, sy)) {
                return false;
            }
        }
        return true;
    }

    private void addOpen(int i, int i2, int stepCost) {
        if (i < 0 || i >= this.phyMap.length) {
            return;
        }
        if (!isInCloseList(i) && isCellPassable(i)) {
            int newG = this.closeList[i2][3] + stepCost;
            if (!isInOpenList(i)) {
                int nodeH = getNodeH(i);
                addOpenList(new int[]{i, this.closeList[i2][0], newG + nodeH, newG, nodeH});
            } else if (this.openList[this.OpenListIndex][3] > newG) {
                this.openList[this.OpenListIndex][1] = this.closeList[i2][0];
                this.openList[this.OpenListIndex][3] = newG;
                this.openList[this.OpenListIndex][2] = newG + this.openList[this.OpenListIndex][4];
                bubleUpHeap(this.OpenListIndex);
            }
        }
    }

    private void addOpenList(int i, int i2, int i3, int i4) {
        this.tempOpenList[0] = i;
        this.tempOpenList[1] = i2;
        this.tempOpenList[3] = i3;
        this.tempOpenList[4] = i4;
        this.tempOpenList[2] = i3 + i4;
        addOpenList(this.tempOpenList);
    }

    private void addOpenList(int[] iArr) {
        if (this.openListMax >= this.openList.length) {
            return;
        }
        int insertIdx = this.openListMax;
        System.arraycopy(iArr, 0, this.openList[insertIdx], 0, iArr.length);
        if (iArr[0] >= 0 && iArr[0] < this.openPos.length) {
            this.openPos[iArr[0]] = insertIdx;
        }
        this.openListMax++;
        bubleUpHeap(insertIdx);
    }

    private void addOpenListAround(int i) {
        int col = i % this.mapRowCount;
        int row = i / this.mapRowCount;
        int closeIdx = this.closeListMax - 1;
        boolean upOk = row > 0 && isCellPassable(i - this.mapRowCount);
        boolean downOk = row < this.mapColCount - 1 && isCellPassable(i + this.mapRowCount);
        boolean leftOk = col > 0 && isCellPassable(i - 1);
        boolean rightOk = col < this.mapRowCount - 1 && isCellPassable(i + 1);

        if (upOk) {
            addOpen(i - this.mapRowCount, closeIdx, 10);
        }
        if (downOk) {
            addOpen(i + this.mapRowCount, closeIdx, 10);
        }
        if (leftOk) {
            addOpen(i - 1, closeIdx, 10);
        }
        if (rightOk) {
            addOpen(i + 1, closeIdx, 10);
        }
        // 8-directional diagonals allowed only when both orthogonal neighbors are clear (no corner clipping)
        if (upOk && leftOk) {
            addOpen((i - this.mapRowCount) - 1, closeIdx, 14);
        }
        if (upOk && rightOk) {
            addOpen((i - this.mapRowCount) + 1, closeIdx, 14);
        }
        if (downOk && leftOk) {
            addOpen((i + this.mapRowCount) - 1, closeIdx, 14);
        }
        if (downOk && rightOk) {
            addOpen((i + this.mapRowCount) + 1, closeIdx, 14);
        }
    }

    private byte getDire(int i, int i2, int i3, int i4) {
        if ((i4 < i2 && i == i3) || (i4 < i2 && i < i3)) {
            return (byte) 0;
        }
        if ((i4 > i2 && i == i3) || (i4 > i2 && i > i3)) {
            return (byte) 1;
        }
        if ((i4 != i2 || i <= i3) && (i4 >= i2 || i <= i3)) {
            return ((i4 != i2 || i >= i3) && (i4 <= i2 || i >= i3)) ? (byte) -1 : (byte) 3;
        }
        return (byte) 2;
    }

    public static CWAAStar getInstance() {
        if (aStar == null) {
            aStar = new CWAAStar();
        }
        return aStar;
    }

    private int getNodeH(int i) {
        int adx = Math.abs((this.endIndex % this.mapRowCount) - (i % this.mapRowCount));
        int ady = Math.abs((this.endIndex / this.mapRowCount) - (i / this.mapRowCount));
        int minD = adx < ady ? adx : ady;
        int maxD = adx > ady ? adx : ady;
        return (minD * 14) + ((maxD - minD) * 10);
    }

    private int getOpenList(int i) {
        if (i >= 0 && i < this.parentMap.length) {
            return this.parentMap[i];
        }
        return -1;
    }

    private boolean isInCloseList(int i) {
        return i >= 0 && i < this.inClose.length && this.inClose[i];
    }

    private boolean isInOpenList(int i) {
        if (this.openListMax <= 0 || i < 0 || i >= this.openPos.length || this.openPos[i] < 0) {
            return false;
        }
        this.OpenListIndex = this.openPos[i];
        return true;
    }

    private void swapOpen(int a, int b) {
        if (a == b) {
            return;
        }
        int[] tmp = this.openList[a];
        this.openList[a] = this.openList[b];
        this.openList[b] = tmp;
        if (this.openList[a][0] >= 0 && this.openList[a][0] < this.openPos.length) {
            this.openPos[this.openList[a][0]] = a;
        }
        if (this.openList[b][0] >= 0 && this.openList[b][0] < this.openPos.length) {
            this.openPos[this.openList[b][0]] = b;
        }
    }

    private void siftDownHeap(int i) {
        while (true) {
            int left = (i << 1) + 1;
            if (left >= this.openListMax) {
                break;
            }
            int smallest = left;
            int right = left + 1;
            if (right < this.openListMax && this.openList[right][2] < this.openList[left][2]) {
                smallest = right;
            }
            if (this.openList[i][2] <= this.openList[smallest][2]) {
                break;
            }
            swapOpen(i, smallest);
            i = smallest;
        }
    }

    private void removeOpenList() {
        if (this.openListMax <= 0) {
            return;
        }
        int poppedNode = this.openList[0][0];
        if (poppedNode >= 0 && poppedNode < this.openPos.length) {
            this.openPos[poppedNode] = -1;
        }
        addCloseList(this.openList[0]);
        this.openListMax--;
        if (this.openListMax > 0) {
            System.arraycopy(this.openList[this.openListMax], 0, this.openList[0], 0, 5);
            if (this.openList[0][0] >= 0 && this.openList[0][0] < this.openPos.length) {
                this.openPos[this.openList[0][0]] = 0;
            }
            siftDownHeap(0);
        }
    }

    private void buildSmoothedPath(int heroX, int heroY, int finalX, int finalY) {
        int rawN = this.pathMax;
        int[] rawX = new int[rawN + 1];
        int[] rawY = new int[rawN + 1];
        int outN = 0;
        rawX[outN] = heroX;
        rawY[outN] = heroY;
        outN++;
        // Path was recorded backward from endIndex (0) to startIndex (pathMax - 1)
        for (int k = rawN - 2; k >= 1; k--) {
            int node = this.path[k];
            int sx = this.cellSafeX[node];
            int sy = this.cellSafeY[node];
            if (sx != rawX[outN - 1] || sy != rawY[outN - 1]) {
                rawX[outN] = sx;
                rawY[outN] = sy;
                outN++;
            }
        }
        if (finalX != rawX[outN - 1] || finalY != rawY[outN - 1]) {
            rawX[outN] = finalX;
            rawY[outN] = finalY;
            outN++;
        }

        // Collapse colinear intermediate grid points first so string-pulling stays fast
        int[] colX = new int[outN];
        int[] colY = new int[outN];
        int colN = 0;
        colX[colN] = rawX[0];
        colY[colN] = rawY[0];
        colN++;
        for (int k = 1; k < outN - 1; k++) {
            int dx1 = rawX[k] - colX[colN - 1];
            int dy1 = rawY[k] - colY[colN - 1];
            int dx2 = rawX[k + 1] - rawX[k];
            int dy2 = rawY[k + 1] - rawY[k];
            if ((dx1 * dy2) != (dy1 * dx2)) {
                colX[colN] = rawX[k];
                colY[colN] = rawY[k];
                colN++;
            }
        }
        if (outN > 1) {
            colX[colN] = rawX[outN - 1];
            colY[colN] = rawY[outN - 1];
            colN++;
        }

        this.wpX = new int[colN];
        this.wpY = new int[colN];
        this.wpX[0] = colX[0];
        this.wpY[0] = colY[0];
        this.wpCount = 1;
        int anchor = 0;
        while (anchor < colN - 1) {
            int next = anchor + 1;
            if (anchor > 0 || isPosMapClear(colX[0], colY[0])) {
                for (int cand = colN - 1; cand > anchor + 1; cand--) {
                    if (hasLineOfSight(colX[anchor], colY[anchor], colX[cand], colY[cand])) {
                        next = cand;
                        break;
                    }
                }
            }
            this.wpX[this.wpCount] = colX[next];
            this.wpY[this.wpCount] = colY[next];
            this.wpCount++;
            anchor = next;
        }
        this.wpIdx = this.wpCount > 1 ? 1 : 0;
    }

    private void clearSearchScratch() {
        this.closeList = null;
        this.openList = null;
        this.inClose = null;
        this.openPos = null;
        this.parentMap = null;
        this.cellState = null;
        this.cellSafeX = null;
        this.cellSafeY = null;
    }

    private void searchLine(int heroX, int heroY, int finalX, int finalY) {
        while (this.openListMax > 0) {
            int cur = this.openList[0][0];
            removeOpenList();
            if (cur == this.endIndex) {
                this.isFind = true;
                this.fatherNoteIndex = getOpenList(cur);
                this.path[this.pathMax] = cur;
                this.pathMax++;
                break;
            }
            addOpenListAround(cur);
        }
        if (!this.isFind) {
            this.wpCount = 0;
            this.wpIdx = 0;
            this.pathIndex = -1;
            this.pathMax = 0;
            clearSearchScratch();
            if (this.destination != null && this.destination[0] != null) {
                this.destination[0].setVisible(false);
            }
            return;
        }
        while (this.fatherNoteIndex != this.startIndex && this.fatherNoteIndex >= 0 && this.pathMax < this.path.length - 1) {
            this.path[this.pathMax] = this.fatherNoteIndex;
            this.fatherNoteIndex = getOpenList(this.fatherNoteIndex);
            this.pathMax++;
        }
        this.path[this.pathMax] = this.startIndex;
        this.pathMax++;
        buildSmoothedPath(heroX, heroY, finalX, finalY);
        this.path = null;
        clearSearchScratch();
        this.pathIndex = this.wpCount - 2;
        if (this.destination != null && this.destination[0] != null && this.wpCount > 0) {
            int destX = this.wpX[this.wpCount - 1];
            int destY = this.wpY[this.wpCount - 1];
            this.destination[0].setVisible(true);
            for (int i3 = 0; i3 < 2; i3++) {
                this.destination[i3].setPosition(destX, destY);
            }
            CWACollision.collidesWithMapItem(this.destination[0], false);
        }
    }

    private int clampStep(int delta, int maxStep) {
        if (delta > maxStep) {
            return maxStep;
        }
        if (delta < -maxStep) {
            return -maxStep;
        }
        return delta;
    }

    private boolean trySlideAxis(boolean moveX, int delta) {
        if (delta == 0) {
            return true;
        }
        int orig = moveX ? this.heroSpr.getActorX() : this.heroSpr.getActorY();
        boolean wasColliding = CWACollision.collidesWithMap(this.heroSpr);
        int sign = delta > 0 ? 1 : -1;
        int absDelta = Math.abs(delta);
        for (int step = absDelta; step >= 1; step--) {
            int pos = orig + (sign * step);
            if (moveX) {
                this.heroSpr.setPositionX(pos);
            } else {
                this.heroSpr.setPositionY(pos);
            }
            if (!CWACollision.collidesWithMap(this.heroSpr)) {
                return true;
            }
            if (wasColliding) {
                break;
            }
        }
        if (moveX) {
            this.heroSpr.setPositionX(orig);
        } else {
            this.heroSpr.setPositionY(orig);
        }
        return false;
    }

    private boolean tryCornerBypass(boolean primaryX, int primaryDelta, int perpHint) {
        if (primaryDelta == 0) {
            return false;
        }
        int origX = this.heroSpr.getActorX();
        int origY = this.heroSpr.getActorY();
        int prefSign = perpHint < 0 ? -1 : 1;
        int[] mags = {2, 4, 6};
        int stepPrimary = primaryDelta > 0 ? Math.min(primaryDelta, 3) : Math.max(primaryDelta, -3);
        for (int m = 0; m < mags.length; m++) {
            for (int s = 0; s < 2; s++) {
                int off = (s == 0 ? prefSign : -prefSign) * mags[m];
                if (primaryX) {
                    this.heroSpr.setPositionX(origX);
                    this.heroSpr.setPositionY(origY + off);
                    if (!CWACollision.collidesWithMap(this.heroSpr)) {
                        this.heroSpr.setPositionX(origX + stepPrimary);
                        if (!CWACollision.collidesWithMap(this.heroSpr)) {
                            return true;
                        }
                    }
                } else {
                    this.heroSpr.setPositionY(origY);
                    this.heroSpr.setPositionX(origX + off);
                    if (!CWACollision.collidesWithMap(this.heroSpr)) {
                        this.heroSpr.setPositionY(origY + stepPrimary);
                        if (!CWACollision.collidesWithMap(this.heroSpr)) {
                            return true;
                        }
                    }
                }
            }
        }
        this.heroSpr.setPositionX(origX);
        this.heroSpr.setPositionY(origY);
        return false;
    }

    private void finishAutoWalk(boolean reachedDestination) {
        initPathFind();
        if (CWAEventScript.getInstance().continueScript) {
            CWAEventScript.getInstance().runScript();
        }
        HeroControl.getInstance().walk(1, this.heroSpr, 0);
        HeroControl.heroFollow();
        HeroControl.getInstance().setHeroStand();
        if (reachedDestination && this.destination != null && this.destination[1] != null) {
            CWACollision.collidesWithMapItem(this.destination[1], false);
        }
        if (this.destination != null && this.destination[0] != null) {
            this.destination[0].setVisible(false);
        }
        if (this.face != null) {
            this.face.setVisible(false);
        }
        if (this.hand != null) {
            this.hand.setVisible(false);
        }
    }

    private int findNearestWalkable(int col, int row, int refX, int refY, int radius) {
        int bestIdx = -1;
        int bestDist = Integer.MAX_VALUE;
        for (int dy = -radius; dy <= radius; dy++) {
            int r = row + dy;
            if (r < 0 || r >= this.mapColCount) {
                continue;
            }
            for (int dx = -radius; dx <= radius; dx++) {
                int c = col + dx;
                if (c < 0 || c >= this.mapRowCount) {
                    continue;
                }
                int idx = c + (r * this.mapRowCount);
                if (isCellPassable(idx)) {
                    int sx = this.cellSafeX[idx];
                    int sy = this.cellSafeY[idx];
                    int dist = ((sx - refX) * (sx - refX)) + ((sy - refY) * (sy - refY));
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestIdx = idx;
                    }
                }
            }
        }
        return bestIdx;
    }

    public void bubleUpHeap(int i) {
        while (i > 0) {
            this.father = (i - 1) >> 1;
            if (this.openList[i][2] >= this.openList[this.father][2]) {
                break;
            }
            swapOpen(i, this.father);
            i = this.father;
        }
    }

    public boolean checkEnd() {
        return !this.isFind || this.wpIdx >= this.wpCount;
    }

    public boolean checkPathFind() {
        return this.isFind;
    }

    public void drawAutoWalk(Graphics graphics) {
        if (!this.isFind || this.wpCount <= 0 || this.wpIdx >= this.wpCount) {
            return;
        }
        if (this.destination != null && this.destination[0] != null) {
            this.destination[0].updateAction();
            this.destination[0].drawSprite(graphics);
        }
        int camX = CWAMap.getInstance().leftTopX - this.mapOff_X;
        int camY = CWAMap.getInstance().leftTopY - this.mapOff_Y;
        graphics.setColor(10416632);
        int px = this.heroSpr != null ? this.heroSpr.getActorX() : this.wpX[this.wpIdx];
        int py = this.heroSpr != null ? this.heroSpr.getActorY() : this.wpY[this.wpIdx];
        for (int i = this.wpIdx; i < this.wpCount; i++) {
            int tx = this.wpX[i];
            int ty = this.wpY[i];
            int dx = tx - px;
            int dy = ty - py;
            int dist = (int) Math.hypot(dx, dy);
            for (int d = 20; d < dist; d += 20) {
                int dotX = px + ((dx * d) / dist);
                int dotY = py + ((dy * d) / dist);
                graphics.fillArc((dotX - camX) - 5, (dotY - camY) - 3, 10, 6, 0, 360);
            }
            if (i < this.wpCount - 1) {
                graphics.fillArc((tx - camX) - 5, (ty - camY) - 3, 10, 6, 0, 360);
            }
            px = tx;
            py = ty;
        }
    }

    public boolean heroAutoWalk(int i) {
        if (!this.isFind || this.wpIdx >= this.wpCount || this.heroSpr == null || this.wpX == null) {
            return false;
        }
        int curX = this.heroSpr.getActorX();
        int curY = this.heroSpr.getActorY();
        int step = Math.max(1, i);

        while (this.wpIdx < this.wpCount - 1) {
            int wdx = this.wpX[this.wpIdx] - curX;
            int wdy = this.wpY[this.wpIdx] - curY;
            if (((wdx * wdx) + (wdy * wdy)) <= Math.max(9, step * step)) {
                this.wpIdx++;
                this.anchorFrames = 0;
                this.anchorX = curX;
                this.anchorY = curY;
            } else if (hasLineOfSight(curX, curY, this.wpX[this.wpIdx + 1], this.wpY[this.wpIdx + 1])) {
                this.wpIdx++;
                this.anchorFrames = 0;
                this.anchorX = curX;
                this.anchorY = curY;
            } else {
                break;
            }
        }

        int tx = this.wpX[this.wpIdx];
        int ty = this.wpY[this.wpIdx];
        int dx = tx - curX;
        int dy = ty - curY;
        int distSq = (dx * dx) + (dy * dy);

        if (this.wpIdx == this.wpCount - 1 && distSq <= 4) {
            this.heroSpr.setPosition(tx, ty);
            if (CWACollision.collidesWithMap(this.heroSpr)) {
                this.heroSpr.setPosition(curX, curY);
            }
            finishAutoWalk(true);
            return true;
        }

        int adx = Math.abs(dx);
        int ady = Math.abs(dy);
        int curDir = this.heroSpr.getActorDir();
        byte dir;
        if (adx * 4 > ady * 5 || (adx >= ady && (curDir == 2 || curDir == 3))) {
            dir = (byte) (dx >= 0 ? 3 : 2);
        } else if (ady * 4 > adx * 5 || (ady > adx && (curDir == 0 || curDir == 1))) {
            dir = (byte) (dy >= 0 ? 1 : 0);
        } else {
            dir = adx >= ady ? (byte) (dx >= 0 ? 3 : 2) : (byte) (dy >= 0 ? 1 : 0);
        }
        HeroControl.setDirect(this.heroSpr, dir);

        double dist = Math.sqrt(distSq);
        int vx;
        int vy;
        if (dist <= step) {
            vx = dx;
            vy = dy;
        } else {
            vx = (int) Math.round((dx * step) / dist);
            vy = (int) Math.round((dy * step) / dist);
            if (vx == 0 && vy == 0) {
                if (adx >= ady) {
                    vx = dx > 0 ? 1 : -1;
                } else {
                    vy = dy > 0 ? 1 : -1;
                }
            }
        }

        boolean wasColliding = CWACollision.collidesWithMap(this.heroSpr);
        this.heroSpr.setPosition(curX + vx, curY + vy);
        if (!wasColliding && CWACollision.collidesWithMap(this.heroSpr)) {
            this.heroSpr.setPosition(curX, curY);
            boolean moved = false;
            if (adx >= ady) {
                if (vx != 0 && trySlideAxis(true, clampStep(dx, step))) {
                    moved = true;
                }
                if (vy != 0 && trySlideAxis(false, clampStep(dy, step))) {
                    moved = true;
                }
            } else {
                if (vy != 0 && trySlideAxis(false, clampStep(dy, step))) {
                    moved = true;
                }
                if (vx != 0 && trySlideAxis(true, clampStep(dx, step))) {
                    moved = true;
                }
            }
            if (!moved) {
                if (adx >= ady) {
                    tryCornerBypass(true, clampStep(dx, step), dy);
                } else {
                    tryCornerBypass(false, clampStep(dy, step), dx);
                }
            }
        }

        int newX = this.heroSpr.getActorX();
        int newY = this.heroSpr.getActorY();

        CWACollision.collidesWithMapItem(this.heroSpr, true);

        int ndx = tx - newX;
        int ndy = ty - newY;
        if (this.wpIdx == this.wpCount - 1 && ((ndx * ndx) + (ndy * ndy)) <= 4) {
            finishAutoWalk(true);
            return true;
        }

        HeroControl.heroFollow();

        int mdx = newX - this.anchorX;
        int mdy = newY - this.anchorY;
        if (((mdx * mdx) + (mdy * mdy)) >= 144) {
            this.anchorX = newX;
            this.anchorY = newY;
            this.anchorFrames = 0;
        } else {
            this.anchorFrames += (newX == curX && newY == curY) ? 2 : 1;
        }

        if (this.anchorFrames >= 10) {
            if (this.wpIdx == this.wpCount - 1 && Math.hypot(ndx, ndy) <= this.tile_w) {
                finishAutoWalk(true);
                return true;
            }
            if (!this.repathAttempted && this.wpCount > 0) {
                int goalX = this.wpX[this.wpCount - 1];
                int goalY = this.wpY[this.wpCount - 1];
                this.repathAttempted = true;
                if (planPathWorld(goalX, goalY)) {
                    return true;
                }
            }
            finishAutoWalk(false);
            return false;
        }
        return true;
    }

    private boolean planPathWorld(int worldX, int worldY) {
        if (this.phyMap == null || this.heroSpr == null || this.mapRowCount <= 0 || this.mapColCount <= 0 || this.tile_w <= 0 || this.tile_h <= 0) {
            return false;
        }
        int maxWorldX = (this.mapRowCount * this.tile_w) - 1;
        int maxWorldY = (this.mapColCount * this.tile_h) - 1;
        if (CWAMap.getInstance().mapW > 0 && CWAMap.getInstance().mapW - 1 < maxWorldX) {
            maxWorldX = CWAMap.getInstance().mapW - 1;
        }
        if (CWAMap.getInstance().mapH > 0 && CWAMap.getInstance().mapH - 1 < maxWorldY) {
            maxWorldY = CWAMap.getInstance().mapH - 1;
        }
        if (worldX < 0) worldX = 0;
        if (worldX > maxWorldX) worldX = maxWorldX;
        if (worldY < 0) worldY = 0;
        if (worldY > maxWorldY) worldY = maxWorldY;

        int heroX = this.heroSpr.getActorX();
        int heroY = this.heroSpr.getActorY();
        if (heroX < 0) heroX = 0;
        if (heroX > maxWorldX) heroX = maxWorldX;
        if (heroY < 0) heroY = 0;
        if (heroY > maxWorldY) heroY = maxWorldY;
        this.heroSpr.setPosition(heroX, heroY);

        initColliderEnvelope();

        // Fast path: direct clear straight line-of-sight skips full grid A*
        if (hasLineOfSight(heroX, heroY, worldX, worldY)) {
            if (((worldX - heroX) * (worldX - heroX)) + ((worldY - heroY) * (worldY - heroY)) <= 16) {
                return false;
            }
            this.wpX = new int[]{heroX, worldX};
            this.wpY = new int[]{heroY, worldY};
            this.wpCount = 2;
            this.wpIdx = 1;
            this.isFind = true;
            this.pathIndex = 0;
            this.anchorX = heroX;
            this.anchorY = heroY;
            this.anchorFrames = 0;
            if (this.destination != null && this.destination[0] != null) {
                this.destination[0].setVisible(true);
                for (int i3 = 0; i3 < 2; i3++) {
                    this.destination[i3].setPosition(worldX, worldY);
                }
                CWACollision.collidesWithMapItem(this.destination[0], false);
            }
            return true;
        }

        int len = this.phyMap.length;
        this.openList = new int[len][5];
        this.closeList = new int[len][5];
        this.path = new int[len];
        this.inClose = new boolean[len];
        this.openPos = new int[len];
        this.parentMap = new int[len];
        this.cellState = new byte[len];
        this.cellSafeX = new int[len];
        this.cellSafeY = new int[len];
        for (int k = 0; k < len; k++) {
            this.openPos[k] = -1;
            this.parentMap[k] = -1;
        }

        this.isFind = false;
        this.closeListMax = 0;
        this.openListMax = 0;
        this.pathIndex = 0;
        this.pathMax = 0;
        this.wpCount = 0;
        this.wpIdx = 0;
        this.anchorX = heroX;
        this.anchorY = heroY;
        this.anchorFrames = 0;

        int startCol = heroX / this.tile_w;
        int startRow = heroY / this.tile_h;
        if (startCol < 0) startCol = 0;
        if (startCol >= this.mapRowCount) startCol = this.mapRowCount - 1;
        if (startRow < 0) startRow = 0;
        if (startRow >= this.mapColCount) startRow = this.mapColCount - 1;
        this.startIndex = startCol + (startRow * this.mapRowCount);
        this.cellState[this.startIndex] = 1;
        this.cellSafeX[this.startIndex] = heroX;
        this.cellSafeY[this.startIndex] = heroY;

        int endCol = worldX / this.tile_w;
        int endRow = worldY / this.tile_h;
        if (endCol < 0) endCol = 0;
        if (endCol >= this.mapRowCount) endCol = this.mapRowCount - 1;
        if (endRow < 0) endRow = 0;
        if (endRow >= this.mapColCount) endRow = this.mapColCount - 1;
        this.endIndex = endCol + (endRow * this.mapRowCount);

        if (!isCellPassable(this.endIndex)) {
            int nearest = findNearestWalkable(endCol, endRow, worldX, worldY, 2);
            if (nearest == -1) {
                clearSearchScratch();
                this.path = null;
                return false;
            }
            this.endIndex = nearest;
        }

        int finalX = this.cellSafeX[this.endIndex];
        int finalY = this.cellSafeY[this.endIndex];
        if (isPosMapClear(worldX, worldY) && hasLineOfSight(finalX, finalY, worldX, worldY)) {
            finalX = worldX;
            finalY = worldY;
        }

        if (this.startIndex == this.endIndex) {
            if (((finalX - heroX) * (finalX - heroX)) + ((finalY - heroY) * (finalY - heroY)) > 16
                    && hasLineOfSight(heroX, heroY, finalX, finalY)) {
                this.wpX = new int[]{heroX, finalX};
                this.wpY = new int[]{heroY, finalY};
                this.wpCount = 2;
                this.wpIdx = 1;
                this.isFind = true;
                this.pathIndex = 0;
                clearSearchScratch();
                this.path = null;
                if (this.destination != null && this.destination[0] != null) {
                    this.destination[0].setVisible(true);
                    for (int i3 = 0; i3 < 2; i3++) {
                        this.destination[i3].setPosition(finalX, finalY);
                    }
                    CWACollision.collidesWithMapItem(this.destination[0], false);
                }
                return true;
            }
            clearSearchScratch();
            this.path = null;
            return false;
        }

        addOpenList(this.startIndex, -1, 0, getNodeH(this.startIndex));
        searchLine(heroX, heroY, finalX, finalY);
        return this.isFind;
    }

    public void initAStar(int i, int i2) {
        if (this.phyMap == null || this.heroSpr == null || this.mapRowCount <= 0 || this.mapColCount <= 0 || this.tile_w <= 0 || this.tile_h <= 0) {
            return;
        }
        if (this.hand != null && this.face != null && this.destination != null && this.destination[0] != null) {
            this.hand.setVisible(false);
            this.face.setVisible(false);
            this.destination[0].setVisible(false);
        }
        int worldX = (i - this.mapOff_X) + CWAMap.getInstance().leftTopX;
        int worldY = (i2 - this.mapOff_Y) + CWAMap.getInstance().leftTopY;
        this.repathAttempted = false;
        planPathWorld(worldX, worldY);
    }

    public void initPathFind() {
        this.isFind = false;
        this.pathIndex = -1;
        this.wpCount = 0;
        this.wpIdx = 0;
        this.anchorFrames = 0;
        HeroControl.getInstance().setHeroStand();
        if (this.destination != null && this.destination[0] != null) {
            this.destination[0].setVisible(false);
        }
        if (this.face != null) {
            this.face.setVisible(false);
        }
        if (this.hand != null) {
            this.hand.setVisible(false);
        }
    }

    public void setMap(short[][] sArr, int i, int i2, int i3, int i4, CWASprActor cWASprActor) {
        this.mapRowCount = sArr.length << 1;
        this.mapColCount = sArr[0].length << 1;
        this.phyMap = new short[this.mapRowCount * this.mapColCount];
        for (int i5 = 0; i5 < sArr[0].length; i5++) {
            for (int i6 = 0; i6 < sArr.length; i6++) {
                int i7 = ((this.mapRowCount * i5) + i6) << 1;
                switch (sArr[i6][i5]) {
                    case -1:
                        this.phyMap[i7] = -1;
                        this.phyMap[i7 + 1] = -1;
                        this.phyMap[this.mapRowCount + i7] = -1;
                        this.phyMap[i7 + 1 + this.mapRowCount] = -1;
                        break;
                    case 1:
                        this.phyMap[i7] = 0;
                        this.phyMap[i7 + 1] = 0;
                        this.phyMap[this.mapRowCount + i7] = -1;
                        this.phyMap[i7 + 1 + this.mapRowCount] = -1;
                        break;
                    case 2:
                        this.phyMap[i7] = 0;
                        this.phyMap[i7 + 1] = -1;
                        this.phyMap[this.mapRowCount + i7] = 0;
                        this.phyMap[i7 + 1 + this.mapRowCount] = -1;
                        break;
                    case 3:
                        this.phyMap[i7] = -1;
                        this.phyMap[i7 + 1] = -1;
                        this.phyMap[this.mapRowCount + i7] = 0;
                        this.phyMap[i7 + 1 + this.mapRowCount] = 0;
                        break;
                    case 4:
                        this.phyMap[i7] = -1;
                        this.phyMap[i7 + 1] = 0;
                        this.phyMap[this.mapRowCount + i7] = -1;
                        this.phyMap[i7 + 1 + this.mapRowCount] = 0;
                        break;
                    case 5:
                        this.phyMap[i7] = 0;
                        this.phyMap[i7 + 1] = 0;
                        this.phyMap[this.mapRowCount + i7] = 0;
                        this.phyMap[i7 + 1 + this.mapRowCount] = -1;
                        break;
                    case 6:
                        this.phyMap[i7] = 0;
                        this.phyMap[i7 + 1] = -1;
                        this.phyMap[this.mapRowCount + i7] = 0;
                        this.phyMap[i7 + 1 + this.mapRowCount] = 0;
                        break;
                    case 7:
                        this.phyMap[i7] = -1;
                        this.phyMap[i7 + 1] = 0;
                        this.phyMap[this.mapRowCount + i7] = 0;
                        this.phyMap[i7 + 1 + this.mapRowCount] = 0;
                        break;
                    case 8:
                        this.phyMap[i7] = 0;
                        this.phyMap[i7 + 1] = 0;
                        this.phyMap[this.mapRowCount + i7] = -1;
                        this.phyMap[i7 + 1 + this.mapRowCount] = 0;
                        break;
                }
            }
        }
        this.heroSpr = cWASprActor;
        this.tile_w = i >> 1;
        this.tile_h = i2 >> 1;
        this.mapOff_X = i3;
        this.mapOff_Y = i4;
    }

    public void setTargetSpr(CWASprActor cWASprActor) {
        this.heroSpr = cWASprActor;
    }

    public void updatePathIndex(CWASprActor cWASprActor, int i, int i2) {
        switch (cWASprActor.getActorDir()) {
            case 0:
                if ((cWASprActor.getActorY() / (this.tile_h >> 3)) * (this.tile_h >> 3) <= i2) {
                    this.pathIndex--;
                }
                break;
            case 1:
                if ((cWASprActor.getActorY() / (this.tile_h >> 3)) * (this.tile_h >> 3) >= i2) {
                    this.pathIndex--;
                }
                break;
            case 2:
                if ((cWASprActor.getActorX() / (this.tile_h >> 3)) * (this.tile_h >> 3) <= i) {
                    this.pathIndex--;
                }
                break;
            case 3:
                if ((cWASprActor.getActorX() / (this.tile_h >> 3)) * (this.tile_h >> 3) >= i) {
                    this.pathIndex--;
                }
                break;
        }
    }
}
