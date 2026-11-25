package com;

import com.CWA2DAPI.CWACommon;
import com.CWA2DAPI.KInputListener;
import com.CWA2DAPI.cwabase2d.CWADataManager;
import com.android.Util.AndroidUtil;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class MainCanvas extends Canvas implements Runnable {
    private static KInputListener _listener;
    private static GameMIDLet _midlet;
    private static Thread _thread;
    private GameManager _mgr;
    public static long fps = 0;
    private static MainCanvas _c3d = null;
    public static int gameCount = 0;
    public static boolean superMode = false;

    private MainCanvas(GameMIDLet gameMIDLet) {
        setFullScreenMode(true);
        _midlet = gameMIDLet;
        CWACommon.setFPS(60);
        CWACommon.setScreen((short) getWidth(), (short) getHeight());
        this._mgr = GameManager.getInstance();
        this._mgr.start();
        setListener(this._mgr);
        _thread = new Thread(this);
    }

    public static MainCanvas getCanvas3D(GameMIDLet gameMIDLet) {
        if (_c3d == null) {
            _c3d = new MainCanvas(gameMIDLet);
            _thread.start();
        }
        return _c3d;
    }

    public static MainCanvas getInstance() {
        return _c3d;
    }

    public static void setListener(KInputListener kInputListener) {
        if (_listener != null) {
            _listener.onListen(false);
            _listener = null;
        }
        if (kInputListener != null) {
            kInputListener.onListen(true);
            _listener = kInputListener;
        }
    }

    public GameMIDLet getMIDlet() {
        return _midlet;
    }

    @Override // javax.microedition.lcdui.Canvas
    public void hideNotify() {
        this._mgr.pause();
        GameManager.getMusic().soundHideNoify();
    }

    @Override // javax.microedition.lcdui.Canvas
    protected void keyPressed(int i) {
        if (_listener != null) {
            _listener.keyPressed(i);
        }
    }

    @Override // javax.microedition.lcdui.Canvas
    protected void keyReleased(int i) {
        if (_listener != null) {
            _listener.keyReleased(i);
        }
    }

    private int adjustTouchX(int x) {
        if (this._mgr != null && this._mgr.isCentered640State()) {
            int padX = ((int) AndroidUtil.FULL_SCREEN_X - (int) AndroidUtil.BASE_SCREEN_X) >> 1;
            if (padX > 0) {
                return x - padX;
            }
        }
        return x;
    }

    @Override // javax.microedition.lcdui.Canvas
    protected void paint(Graphics graphics) {
        if (this._mgr.getState() > 1) {
            int fullW = (int) (AndroidUtil.FULL_SCREEN_X > 0.0f ? AndroidUtil.FULL_SCREEN_X : getWidth());
            int baseW = (int) (AndroidUtil.BASE_SCREEN_X > 0.0f ? AndroidUtil.BASE_SCREEN_X : 640);
            int padX = (fullW - baseW) >> 1;
            if (padX > 0 && this._mgr.isCentered640State()) {
                CWACommon.setScreen((short) fullW, (short) getHeight());
                this._mgr.renderWidescreenBackdrop(graphics, fullW, getHeight());
                CWACommon.setScreen((short) baseW, (short) getHeight());
                int saved = graphics.pushTransform();
                graphics.translateTransform(padX, 0);
                graphics.setClip(0, 0, baseW, getHeight());
                this._mgr.render(graphics);
                graphics.popTransform(saved);
                CWACommon.setScreen((short) fullW, (short) getHeight());
            } else {
                CWACommon.setScreen((short) fullW, (short) getHeight());
                this._mgr.render(graphics);
            }
        }
    }

    @Override // javax.microedition.lcdui.Canvas
    protected void pointerDragged(int i, int i2) {
        if (_listener != null) {
            _listener.pointerDragged(adjustTouchX(i), i2);
        }
    }

    @Override // javax.microedition.lcdui.Canvas
    protected void pointerPressed(int i, int i2) {
        if (_listener != null) {
            _listener.pointerPressed(adjustTouchX(i), i2);
        }
    }

    @Override // javax.microedition.lcdui.Canvas
    protected void pointerReleased(int i, int i2) {
        if (_listener != null) {
            _listener.pointerReleased(adjustTouchX(i), i2);
        }
    }

    @Override // java.lang.Runnable
    public void run() {
        while (this._mgr.getState() > 1) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            gameCount++;
            int fullW = (int) (AndroidUtil.FULL_SCREEN_X > 0.0f ? AndroidUtil.FULL_SCREEN_X : getWidth());
            int baseW = (int) (AndroidUtil.BASE_SCREEN_X > 0.0f ? AndroidUtil.BASE_SCREEN_X : 640);
            CWACommon.setScreen((short) (this._mgr.isCentered640State() ? baseW : fullW), (short) getHeight());
            this._mgr.update();
            repaint();
            serviceRepaints();
            long jCurrentTimeMillis2 = System.currentTimeMillis();
            long elapsed = jCurrentTimeMillis2 - jCurrentTimeMillis;
            if (elapsed >= CWACommon.getFPS() || superMode) {
                fps = elapsed;
                try {
                    Thread.sleep(superMode ? 4L : 1L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    Thread.sleep(((long) CWACommon.getFPS()) - elapsed);
                    fps = CWACommon.getFPS();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            if (jCurrentTimeMillis2 - jCurrentTimeMillis <= CWACommon.getFPS()) {
                MenuUI.stoveUpdate(CWACommon.getFPS());
            } else {
                MenuUI.stoveUpdate((int) (jCurrentTimeMillis2 - jCurrentTimeMillis));
            }
            if (CWADataManager.taskComTime != null) {
                for (int i = 0; i < CWADataManager.taskComTime.length; i++) {
                    if (CWADataManager.taskInfo[(short) CWADataManager.taskComTime[i][0]][0] == 3 && CWADataManager.taskInfo[(short) CWADataManager.taskComTime[i][0]][2] != 1 && ((long) (CWADataManager.taskInfo[(short) CWADataManager.taskComTime[i][0]][6] * 1000)) + CWADataManager.taskComTime[i][1] <= System.currentTimeMillis()) {
                        HeroControl.updateTaskState((short) CWADataManager.taskComTime[i][0], 0);
                        CWADataManager.taskInfo[(short) CWADataManager.taskComTime[i][0]][2] = 0;
                    }
                }
            }
        }
        _midlet.destroyApp(true);
    }

    @Override // javax.microedition.lcdui.Canvas
    public void setMusic() {
        byte currentMusic = (byte) AndroidUtil.getCurrentMusic(0);
        GameManager.getMusic().setVolumeValuse((byte) 1, currentMusic);
        GameManager.getMusic().setVolumeValuse((byte) 0, currentMusic);
    }

    @Override // javax.microedition.lcdui.Canvas
    public void showNotify() {
    }
}
