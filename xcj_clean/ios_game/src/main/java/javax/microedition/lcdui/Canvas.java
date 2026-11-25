package javax.microedition.lcdui;

import com.android.Util.AndroidUtil;
import com.ios.JsBridge;
import org.teavm.jso.JSObject;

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

    private JSObject backBufferCtx;
    private Graphics g;

    protected Canvas() {
        int lw = getWidth();
        int lh = getHeight();
        this.backBufferCtx = JsBridge.initBackBuffer(lw, lh, AndroidUtil.RENDER_SCALE);
        this.g = new Graphics(null);
    }

    public int getHeight() {
        return AndroidUtil.J2ME_SCREEN_Y > 0.0f ? (int) AndroidUtil.J2ME_SCREEN_Y : 360;
    }

    public int getWidth() {
        return AndroidUtil.J2ME_SCREEN_X > 0.0f ? (int) AndroidUtil.J2ME_SCREEN_X : 780;
    }

    public void dispatchPointer(int kind, int x, int y) {
        switch (kind) {
            case 0:
                pointerPressed(x, y);
                break;
            case 1:
                pointerReleased(x, y);
                break;
            case 2:
                pointerDragged(x, y);
                break;
        }
    }

    public void dispatchNativeKey(boolean isDown, int keyCode) {
        if (isDown) {
            keyPressed(keyCode);
        } else {
            keyReleased(keyCode);
        }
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
        if (this.backBufferCtx == null) {
            return;
        }
        JsBridge.ctxSave(this.backBufferCtx);
        JsBridge.ctxSetColor(this.backBufferCtx, "#000000");
        JsBridge.ctxFillRect(this.backBufferCtx, 0, 0, getWidth(), getHeight());
        JsBridge.ctxRestore(this.backBufferCtx);
        JsBridge.ctxSave(this.backBufferCtx);
        this.g.setContext(this.backBufferCtx);
        paint(this.g);
        this.g.resetContext();
        JsBridge.ctxRestore(this.backBufferCtx);
        JsBridge.presentBackBuffer();
    }

    public final void repaint(int x, int y, int w, int h) {
        repaint();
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
