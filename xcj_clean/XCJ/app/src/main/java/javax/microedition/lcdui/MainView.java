package javax.microedition.lcdui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.RoundedCorner;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowInsets;
import com.android.Util.AndroidUtil;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class MainView extends SurfaceView implements SurfaceHolder.Callback {
    private Bitmap bitmap_buffer;
    private android.graphics.Canvas c;
    private Canvas canvas_j2me;
    private Graphics g;
    private boolean isAttached;
    private Paint paint;
    private android.graphics.Canvas surfaceCanvas;
    private boolean surfaceCreated;
    private SurfaceHolder surfaceHolder;
    private final Rect dstRect = new Rect();
    private volatile float displayScale = 1.0f;
    private volatile float dstLeft = 0.0f;
    private volatile float dstTop = 0.0f;

    public MainView(Context context, Canvas canvas) {
        super(context);
        this.bitmap_buffer = null;
        this.paint = new Paint();
        this.c = null;
        this.canvas_j2me = null;
        this.surfaceCanvas = null;
        this.surfaceHolder = getHolder();
        this.canvas_j2me = canvas;
        setFocusable(true);
        setFocusableInTouchMode(true);
        setLongClickable(true);
        int lw = AndroidUtil.J2ME_SCREEN_X > 0.0f ? (int) AndroidUtil.J2ME_SCREEN_X : 640;
        int lh = AndroidUtil.J2ME_SCREEN_Y > 0.0f ? (int) AndroidUtil.J2ME_SCREEN_Y : 360;
        this.bitmap_buffer = Bitmap.createBitmap(
            lw * AndroidUtil.RENDER_SCALE,
            lh * AndroidUtil.RENDER_SCALE,
            Bitmap.Config.ARGB_8888
        );
        this.c = new android.graphics.Canvas(this.bitmap_buffer);
        this.paint.setAntiAlias(true);
        this.paint.setFilterBitmap(true);
        updateDisplayBounds((int) AndroidUtil.DM_X, (int) AndroidUtil.DM_Y);
    }

    private void updateDisplayBounds(int viewW, int viewH) {
        if (viewW <= 0 || viewH <= 0) {
            return;
        }
        float lw = AndroidUtil.J2ME_SCREEN_X > 0.0f ? AndroidUtil.J2ME_SCREEN_X : 640.0f;
        float lh = AndroidUtil.J2ME_SCREEN_Y > 0.0f ? AndroidUtil.J2ME_SCREEN_Y : 360.0f;
        float scale = Math.min(viewW / lw, viewH / lh);
        int drawW = Math.round(lw * scale);
        int drawH = Math.round(lh * scale);
        int left = (viewW - drawW) / 2;
        int top = (viewH - drawH) / 2;
        this.displayScale = scale;
        this.dstLeft = left;
        this.dstTop = top;
        this.dstRect.set(left, top, left + drawW, top + drawH);
    }

    public float getDisplayScale() {
        return this.displayScale;
    }

    public float getDstLeft() {
        return this.dstLeft;
    }

    public float getDstTop() {
        return this.dstTop;
    }

    public SurfaceHolder getSurfaceHolder() {
        return this.surfaceHolder;
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.surfaceHolder.addCallback(this);
        this.isAttached = true;
        requestApplyInsets();
        updateView(null);
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        updateSafeInsetsFromWindow(insets);
        return super.onApplyWindowInsets(insets);
    }

    private void updateSafeInsetsFromWindow(WindowInsets insets) {
        if (insets == null) {
            return;
        }
        float scale = this.displayScale > 0.0f ? this.displayScale : 1.0f;
        int cutL = 0;
        int cutT = 0;
        int cutR = 0;
        int cutB = 0;
        if (Build.VERSION.SDK_INT >= 28) {
            DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                cutL = (int) Math.ceil(cutout.getSafeInsetLeft() / scale);
                cutT = (int) Math.ceil(cutout.getSafeInsetTop() / scale);
                cutR = (int) Math.ceil(cutout.getSafeInsetRight() / scale);
                cutB = (int) Math.ceil(cutout.getSafeInsetBottom() / scale);
            }
        }
        int cornerX = 0;
        int cornerY = 0;
        if (Build.VERSION.SDK_INT >= 31) {
            int maxR = 0;
            int[] positions = {
                RoundedCorner.POSITION_TOP_LEFT,
                RoundedCorner.POSITION_TOP_RIGHT,
                RoundedCorner.POSITION_BOTTOM_LEFT,
                RoundedCorner.POSITION_BOTTOM_RIGHT
            };
            for (int pos : positions) {
                RoundedCorner rc = insets.getRoundedCorner(pos);
                if (rc != null && rc.getRadius() > maxR) {
                    maxR = rc.getRadius();
                }
            }
            if (maxR > 0) {
                cornerX = (int) Math.ceil((maxR * 0.55f) / scale);
                cornerY = (int) Math.ceil((maxR * 0.30f) / scale);
            }
        }
        AndroidUtil.updateSafeInsets(cutL, cutT, cutR, cutB, cornerX, cornerY);
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.surfaceHolder.removeCallback(this);
        this.isAttached = false;
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateDisplayBounds(w, h);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
        updateDisplayBounds(i2, i3);
        updateView(null);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        this.surfaceCreated = true;
        updateDisplayBounds(getWidth(), getHeight());
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        this.surfaceCreated = false;
    }

    public void updateView(Rect rect) {
        if (this.surfaceCreated && this.isAttached && this.surfaceHolder.getSurface() != null && this.surfaceHolder.getSurface().isValid()) {
            synchronized (this.surfaceHolder) {
                int viewW = getWidth();
                int viewH = getHeight();
                if (viewW > 0 && viewH > 0) {
                    updateDisplayBounds(viewW, viewH);
                }
                this.surfaceCanvas = this.surfaceHolder.lockCanvas(null);
                if (this.surfaceCanvas != null) {
                    try {
                        int frameSave = this.c.save();
                        this.c.scale(AndroidUtil.RENDER_SCALE, AndroidUtil.RENDER_SCALE);
                        if (this.g == null) {
                            this.g = new Graphics(this.c);
                        } else {
                            this.g.setCanvas(this.c);
                        }
                        if (this.g.isAutoResetPainter()) {
                            this.g.painterReset();
                        }
                        this.canvas_j2me.paint(this.g);
                        this.c.restoreToCount(frameSave);
                        this.surfaceCanvas.drawColor(Color.BLACK);
                        this.surfaceCanvas.drawBitmap(this.bitmap_buffer, (Rect) null, this.dstRect, this.paint);
                    } finally {
                        this.surfaceHolder.unlockCanvasAndPost(this.surfaceCanvas);
                    }
                }
            }
        }
    }
}
