package com.CWA2DAPI.cwabase2d;

import com.CWA2DAPI.CWAGlobal;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class CWACamera extends CWAActor implements CWAGlobal {
    private static final byte TRACK_DELTA = 5;
    private static final byte TRACK_H = 4;
    private static final byte TRACK_SPEED = 2;
    private static final byte TRACK_W = 3;
    private static final byte TRACK_X = 0;
    private static final byte TRACK_Y = 1;
    private static CWACamera _camera;
    public int cameraH;
    public int cameraW;
    private int count;
    private int delay;
    private boolean isArrive;
    private int speed;
    private int[][] track;
    int tmp = 0;
    public byte type = 0;

    public static CWACamera getInstance() {
        if (_camera == null) {
            _camera = new CWACamera();
        }
        return _camera;
    }

    public void initCommonCamera(int i, int i2, int i3, int i4, boolean z) {
        this.type = (byte) 0;
        this.cameraW = i3;
        this.cameraH = i4;
        this.isArrive = z;
        if (!this.isArrive) {
            setTarget(i, i2);
        } else {
            this.actorX = i;
            this.actorY = i2;
        }
    }

    public boolean isArrive() {
        return this.isArrive;
    }

    public void release() {
        if (this.track != null) {
            this.track = null;
        }
    }

    public void setSpeed(int i) {
        this.speed = i;
    }

    public void setTargetCamera(CWAActor cWAActor, int i, int i2, boolean z) {
        this.type = (byte) 1;
        setTarget(cWAActor);
        this.cameraW = i;
        this.cameraH = i2;
        this.isArrive = z;
        if (this.isArrive) {
            this.actorX = this.target.actorX;
            this.actorY = this.target.actorY;
        }
    }

    public void setTrackCamera(int[][] iArr) {
        this.type = (byte) 2;
        this.track = iArr;
        this.count = 0;
        this.cameraW = iArr[this.count][3];
        this.cameraH = iArr[this.count][4];
        this.delay = iArr[this.count][5];
        this.isArrive = false;
    }

    public void start() {
        this.isAction = true;
    }

    public void update() {
        switch (this.type) {
            case 0:
                if (!this.isArrive && movePoint(this.speed, this.targetX, this.targetY)) {
                    this.isArrive = true;
                    break;
                }
                break;
            case 1:
                if (this.isArrive) {
                    this.actorX = this.target.actorX;
                    this.actorY = this.target.actorY;
                } else if (movePoint(this.speed, this.target.actorX, this.target.actorY)) {
                    this.isArrive = true;
                }
                break;
            case 2:
                if (!this.isArrive) {
                    if (this.delay > 0) {
                        this.delay--;
                    } else if (this.actorX != this.track[this.count][0] || this.actorY != this.track[this.count][1]) {
                        movePoint(this.track[this.count][2], this.track[this.count][0], this.track[this.count][1]);
                    } else if (this.count >= this.track.length) {
                        this.isArrive = true;
                    } else {
                        this.count++;
                        this.delay = this.track[this.count][5];
                        this.cameraW = this.track[this.count][3];
                        this.cameraH = this.track[this.count][4];
                    }
                }
                break;
        }
    }
}
