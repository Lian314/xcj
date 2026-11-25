package javax.microedition.lcdui;

import android.graphics.Rect;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import com.android.Util.AndroidUtil;
import com.android.Util.SpecialKey;
import javax.microedition.midlet.MIDletManager;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public abstract class Canvas {
    public static final int DOWN = 6;
    public static final int FIRE = 8;
    public static final int GAME_A = 9;
    public static final int GAME_B = 10;
    public static final int GAME_C = 11;
    public static final int GAME_D = 12;
    public static final int KEY_NUM0 = 48;
    public static final int KEY_NUM1 = 49;
    public static final int KEY_NUM2 = 50;
    public static final int KEY_NUM3 = 51;
    public static final int KEY_NUM4 = 52;
    public static final int KEY_NUM5 = 53;
    public static final int KEY_NUM6 = 54;
    public static final int KEY_NUM7 = 55;
    public static final int KEY_NUM8 = 56;
    public static final int KEY_NUM9 = 57;
    public static final int KEY_POUND = 35;
    public static final int KEY_STAR = 42;
    public static final int LEFT = 2;
    public static final int RIGHT = 5;
    public static final int UP = 1;
    private MainView mainView;

    class KeyListener implements View.OnKeyListener, SpecialKey {
        KeyListener() {
        }

        @Override // android.view.View.OnKeyListener
        public boolean onKey(View view, int i, KeyEvent keyEvent) {
            if (i != 4) {
                if (i != 24 && i != 25) {
                    int iTransNativeKeyCode = transNativeKeyCode(keyEvent.getKeyCode());
                    switch (keyEvent.getAction()) {
                        case 0:
                            Canvas.this.keyPressed(iTransNativeKeyCode);
                            return true;
                        case 1:
                            Canvas.this.keyReleased(iTransNativeKeyCode);
                            return true;
                        default:
                            Log.e("Canvas", "not this key");
                            break;
                    }
                } else {
                    Canvas.this.setMusic();
                    return false;
                }
            } else if (keyEvent.getAction() == 0) {
                if (keyEvent.getRepeatCount() != 0 || !AndroidUtil.showExit) {
                    return true;
                }
                MIDletManager.getInstance().notifyPaused();
                CwaActivity.getInstance().showExitDialog();
                return true;
            }
            return false;
        }

        public int transNativeKeyCode(int i) {
            switch (i) {
                case 7:
                    return 48;
                case 8:
                    return 49;
                case 9:
                    return 50;
                case 10:
                    return 51;
                case 11:
                    return 52;
                case 13:
                    return 54;
                case 14:
                    return 55;
                case 15:
                    return 56;
                case 16:
                    return 57;
                case 17:
                    return 42;
                case 18:
                    return 35;
                case 19:
                    return KEY_NAME_AND_CODE.get(NAME_KEYS[0]).intValue();
                case 20:
                    return KEY_NAME_AND_CODE.get(NAME_KEYS[1]).intValue();
                case 21:
                    return KEY_NAME_AND_CODE.get(NAME_KEYS[2]).intValue();
                case 22:
                    return KEY_NAME_AND_CODE.get(NAME_KEYS[3]).intValue();
                case 23:
                    return KEY_NAME_AND_CODE.get(NAME_KEYS[4]).intValue();
                case 97:
                    return KEY_NAME_AND_CODE.get(NAME_KEYS[10]).intValue();
                case 99:
                    return KEY_NAME_AND_CODE.get(NAME_KEYS[9]).intValue();
                case 100:
                    return 53;
                default:
                    return 0;
            }
        }
    }

    class TouchListener implements View.OnTouchListener {
        TouchListener() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            float scale = Canvas.this.mainView.getDisplayScale();
            if (scale <= 0.0f) {
                scale = AndroidUtil.DM_X / AndroidUtil.J2ME_SCREEN_X;
            }
            int x = (int) ((motionEvent.getX() - Canvas.this.mainView.getDstLeft()) / scale);
            int y = (int) ((motionEvent.getY() - Canvas.this.mainView.getDstTop()) / scale);
            switch (motionEvent.getAction()) {
                case 0:
                    Canvas.this.pointerPressed(x, y);
                    return true;
                case 1:
                    Canvas.this.pointerReleased(x, y);
                    return true;
                case 2:
                    Canvas.this.pointerDragged(x, y);
                    return true;
                default:
                    return false;
            }
        }
    }

    protected Canvas() {
        this.mainView = null;
        this.mainView = new MainView(CwaActivity.getContextInstance(), this);
        CwaActivity.relativeLayout.removeAllViews();
        CwaActivity.relativeLayout.addView(this.mainView);
        KeyListener keyListener = new KeyListener();
        TouchListener touchListener = new TouchListener();
        this.mainView.setOnKeyListener(keyListener);
        this.mainView.setOnTouchListener(touchListener);
    }

    public int getHeight() {
        return AndroidUtil.J2ME_SCREEN_Y > 0.0f ? (int) AndroidUtil.J2ME_SCREEN_Y : (int) AndroidUtil.DM_Y;
    }

    public View getView() {
        return CwaActivity.relativeLayout;
    }

    public int getWidth() {
        return AndroidUtil.J2ME_SCREEN_X > 0.0f ? (int) AndroidUtil.J2ME_SCREEN_X : (int) AndroidUtil.DM_X;
    }

    public void hideNotify() {
    }

    protected void keyPressed(int i) {
    }

    protected void keyReleased(int i) {
    }

    protected void keyRepeated(int i) {
    }

    protected abstract void paint(Graphics graphics);

    protected void pointerDragged(int i, int i2) {
    }

    protected void pointerPressed(int i, int i2) {
    }

    protected void pointerReleased(int i, int i2) {
    }

    public final void repaint() {
        if (this.mainView != null) {
            this.mainView.updateView(null);
        }
    }

    public final void repaint(int i, int i2, int i3, int i4) {
        if (this.mainView != null) {
            this.mainView.updateView(new Rect(i, i2, i + i3, i2 + i4));
        }
    }

    public final void serviceRepaints() {
    }

    public void setFullScreenMode(boolean z) {
    }

    public void setMusic() {
    }

    public void setScale(float f, float f2) {
        AndroidUtil.Scale_x = f;
        AndroidUtil.Scale_y = f2;
    }

    public void showNotify() {
    }
}
