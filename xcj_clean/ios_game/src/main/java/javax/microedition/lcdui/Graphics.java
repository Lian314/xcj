package javax.microedition.lcdui;

import com.ios.JsBridge;
import org.teavm.jso.JSObject;

public final class Graphics {
    public static final int BASELINE = 64;
    public static final int BOTTOM = 32;
    public static final int DOTTED = 1;
    public static final int HCENTER = 1;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int SOLID = 0;
    public static final int TOP = 16;
    public static final int VCENTER = 2;

    private JSObject ctx;
    private Font font = Font.getDefaultFont();
    private int color = 0xFF000000;
    private String cssColor = "#000000";
    private int strokeStyle = SOLID;
    private int translateX = 0;
    private int translateY = 0;
    private int clipx = 0;
    private int clipy = 0;
    private int clipw = 1024;
    private int cliph = 1024;
    private boolean isResetPainter = false;

    private final int[] savedBaseDepth = new int[8];
    private final int[] savedTx = new int[8];
    private final int[] savedTy = new int[8];
    private int saveDepth = 0;
    private int baseDepth = 0;
    private int transformDepth = 0;

    public Graphics(JSObject ctx) {
        setContext(ctx);
    }

    private void pushSave() {
        if (this.ctx != null) {
            JsBridge.ctxSave(this.ctx);
            this.saveDepth++;
        }
    }

    private void restoreBaseSnapshot() {
        if (this.ctx == null) {
            return;
        }
        while (this.saveDepth > this.baseDepth) {
            JsBridge.ctxRestore(this.ctx);
            this.saveDepth--;
        }
        if (this.saveDepth == this.baseDepth && this.baseDepth > 0) {
            JsBridge.ctxRestore(this.ctx);
            JsBridge.ctxSave(this.ctx);
        }
    }

    public void resetContext() {
        if (this.ctx != null) {
            while (this.saveDepth > 0) {
                JsBridge.ctxRestore(this.ctx);
                this.saveDepth--;
            }
            this.ctx = null;
        }
        this.saveDepth = 0;
        this.baseDepth = 0;
        this.transformDepth = 0;
        this.translateX = 0;
        this.translateY = 0;
    }

    public void setContext(JSObject ctx) {
        resetContext();
        this.ctx = ctx;
        this.clipx = 0;
        this.clipy = 0;
        this.clipw = 1024;
        this.cliph = 1024;
        if (ctx != null) {
            pushSave();
            this.baseDepth = this.saveDepth;
            applyStyleState();
        }
    }

    private void applyStyleState() {
        if (this.ctx == null) {
            return;
        }
        JsBridge.ctxSetColor(this.ctx, this.cssColor);
        JsBridge.ctxSetDash(this.ctx, this.strokeStyle == DOTTED);
    }

    public static void applyTransform(JSObject ctx, int transform) {
        float halfPi = (float) (Math.PI * 0.5);
        switch (transform) {
            case 0:
                break;
            case 1:
                JsBridge.ctxScale(ctx, 1.0f, -1.0f);
                break;
            case 2:
                JsBridge.ctxScale(ctx, -1.0f, 1.0f);
                break;
            case 3:
                JsBridge.ctxRotate(ctx, (float) Math.PI);
                break;
            case 4:
                JsBridge.ctxScale(ctx, -1.0f, 1.0f);
                JsBridge.ctxRotate(ctx, -3.0f * halfPi);
                break;
            case 5:
                JsBridge.ctxRotate(ctx, halfPi);
                break;
            case 6:
                JsBridge.ctxRotate(ctx, 3.0f * halfPi);
                break;
            case 7:
                JsBridge.ctxScale(ctx, -1.0f, 1.0f);
                JsBridge.ctxRotate(ctx, -halfPi);
                break;
            default:
                throw new IllegalArgumentException("Bad transform: " + transform);
        }
    }

    public void clipRect(int x, int y, int w, int h) {
        this.clipx = x;
        this.clipy = y;
        this.clipw = w;
        this.cliph = h;
        if (this.ctx != null && w >= 0 && h >= 0) {
            JsBridge.ctxClipRect(this.ctx, x, y, w, h);
        }
    }

    public void copyArea(int xSrc, int ySrc, int w, int h, int xDst, int yDst, int anchor) {
    }

    public void drawArc(int x, int y, int w, int h, int startAngle, int arcAngle) {
        JsBridge.ctxArc(this.ctx, x, y, w, h, startAngle, arcAngle, false);
    }

    public void drawChar(char ch, int x, int y, int anchor) {
        drawString(String.valueOf(ch), x, y, anchor);
    }

    public void drawChars(char[] data, int offset, int length, int x, int y, int anchor) {
        drawString(new String(data, offset, length), x, y, anchor);
    }

    public void drawImage(Image img, int x, int y, int anchor) {
        if (img == null) {
            return;
        }
        int w = img.getWidth();
        int h = img.getHeight();
        if ((anchor & RIGHT) != 0) {
            x -= w;
        } else if ((anchor & HCENTER) != 0) {
            x -= w / 2;
        }
        if ((anchor & BOTTOM) != 0) {
            y -= h;
        } else if ((anchor & VCENTER) != 0) {
            y -= h / 2;
        }
        JsBridge.ctxDrawImage5(img.getElement(), x, y, w, h, this.ctx);
    }

    public void drawImageScaled(Image img, int x, int y, int w, int h) {
        if (img == null) {
            return;
        }
        JsBridge.ctxDrawImage5(img.getElement(), x, y, w, h, this.ctx);
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        JsBridge.ctxDrawLine(this.ctx, x1, y1, x2, y2);
    }

    public void drawRGB(int[] rgbData, int offset, int scanlength, int x, int y, int w, int h, boolean processAlpha) {
        if (rgbData == null || w <= 0 || h <= 0) {
            return;
        }
        Image tmp = Image.createRGBImage(rgbData, w, h, processAlpha);
        JsBridge.ctxDrawImage5(tmp.getElement(), x, y, w, h, this.ctx);
    }

    public void drawRect(int x, int y, int w, int h) {
        JsBridge.ctxStrokeRect(this.ctx, x, y, w, h);
    }

    public void drawRegion(Image src, int xSrc, int ySrc, int w, int h, int transform, int xDst, int yDst, int anchor) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if (src == null) {
            throw new NullPointerException();
        }
        if (anchor == 0) {
            anchor = TOP | LEFT;
        }
        int outW = (transform >= 4) ? h : w;
        int outH = (transform >= 4) ? w : h;

        float dx = xDst;
        float dy = yDst;
        if ((anchor & RIGHT) != 0) {
            dx -= outW;
        } else if ((anchor & HCENTER) != 0) {
            dx -= outW * 0.5f;
        }
        if ((anchor & BOTTOM) != 0) {
            dy -= outH;
        } else if ((anchor & VCENTER) != 0) {
            dy -= outH * 0.5f;
        }

        int s = src.getAssetScale();
        JsBridge.ctxSave(this.ctx);
        JsBridge.ctxClipRect(this.ctx, dx, dy, outW, outH);
        JsBridge.ctxTranslate(this.ctx, dx + (outW * 0.5f), dy + (outH * 0.5f));
        applyTransform(this.ctx, transform);
        JsBridge.ctxDrawImage9(src.getElement(), xSrc * s, ySrc * s, w * s, h * s, -w * 0.5f, -h * 0.5f, w, h, this.ctx);
        JsBridge.ctxRestore(this.ctx);
    }

    public void drawRoundRect(int x, int y, int w, int h, int arcWidth, int arcHeight) {
        JsBridge.ctxRoundRect(this.ctx, x, y, w, h, arcWidth, arcHeight, false);
    }

    public void drawString(String str, int x, int y, int anchor) {
        if (str == null || str.length() == 0) {
            return;
        }
        if (anchor == 0) {
            anchor = TOP | LEFT;
        }
        String align = (anchor & HCENTER) != 0 ? "center" : ((anchor & RIGHT) != 0 ? "right" : "left");
        String baseline = (anchor & TOP) != 0 ? "top" : ((anchor & BOTTOM) != 0 ? "bottom" : ((anchor & VCENTER) != 0 ? "middle" : "alphabetic"));
        JsBridge.ctxDrawText(this.ctx, this.font.getCssFont(), str, x, y, align, baseline);
    }

    public void drawSubstring(String str, int offset, int len, int x, int y, int anchor) {
        if (str == null || len <= 0) {
            return;
        }
        drawString(str.substring(offset, offset + len), x, y, anchor);
    }

    public void fillArc(int x, int y, int w, int h, int startAngle, int arcAngle) {
        JsBridge.ctxArc(this.ctx, x, y, w, h, startAngle, arcAngle, true);
    }

    public void fillRect(int x, int y, int w, int h) {
        JsBridge.ctxFillRect(this.ctx, x, y, w, h);
    }

    public void fillRectARGB(int x, int y, int w, int h, int rgb, int alpha) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        float a = (alpha & 0xFF) / 255.0f;
        String rgba = "rgba(" + r + "," + g + "," + b + "," + a + ")";
        JsBridge.ctxFillARGB(this.ctx, x, y, w, h, rgba);
    }

    public void fillRoundRect(int x, int y, int w, int h, int arcWidth, int arcHeight) {
        JsBridge.ctxRoundRect(this.ctx, x, y, w, h, arcWidth, arcHeight, true);
    }

    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        JsBridge.ctxFillTriangle(this.ctx, x1, y1, x2, y2, x3, y3);
    }

    public int getBlueComponent() {
        return this.color & 0xFF;
    }

    public int getClipHeight() {
        return this.cliph;
    }

    public int getClipWidth() {
        return this.clipw;
    }

    public int getClipX() {
        return this.clipx;
    }

    public int getClipY() {
        return this.clipy;
    }

    public int getColor() {
        return this.color;
    }

    public int getDisplayColor(int c) {
        return c;
    }

    public Font getFont() {
        return this.font;
    }

    public int getGrayScale() {
        return (getRedComponent() + getGreenComponent() + getBlueComponent()) / 3;
    }

    public int getGreenComponent() {
        return (this.color >> 8) & 0xFF;
    }

    public int getRedComponent() {
        return (this.color >> 16) & 0xFF;
    }

    public int getStrokeStyle() {
        return this.strokeStyle;
    }

    public int getTranslateX() {
        return this.translateX;
    }

    public int getTranslateY() {
        return this.translateY;
    }

    public boolean isAutoResetPainter() {
        return this.isResetPainter;
    }

    public void painterAutoReset(boolean z) {
        this.isResetPainter = z;
    }

    public void painterReset() {
        setColor(0);
    }

    public void setClip(int x, int y, int w, int h) {
        this.clipx = x;
        this.clipy = y;
        this.clipw = w;
        this.cliph = h;
        if (this.ctx == null || w < 0 || h < 0) {
            return;
        }
        restoreBaseSnapshot();
        if (this.translateX != 0 || this.translateY != 0) {
            JsBridge.ctxTranslate(this.ctx, this.translateX, this.translateY);
        }
        JsBridge.ctxClipRect(this.ctx, x, y, w, h);
        applyStyleState();
    }

    public void setColor(int rgb) {
        this.color = rgb;
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        this.cssColor = "rgb(" + r + "," + g + "," + b + ")";
        if (this.ctx != null) {
            JsBridge.ctxSetColor(this.ctx, this.cssColor);
        }
    }

    public void setColor(int r, int g, int b) {
        setColor((r << 16) | (g << 8) | b);
    }

    public void setFont(Font font) {
        if (font != null) {
            this.font = font;
        }
    }

    public void setGrayScale(int value) {
        setColor(value, value, value);
    }

    public void setStrokeStyle(int style) {
        this.strokeStyle = style;
        if (this.ctx != null) {
            JsBridge.ctxSetDash(this.ctx, style == DOTTED);
        }
    }

    public int pushTransform() {
        int idx = this.transformDepth;
        if (idx >= this.savedTx.length || this.ctx == null) {
            return -1;
        }
        this.transformDepth++;
        this.savedBaseDepth[idx] = this.baseDepth;
        this.savedTx[idx] = this.translateX;
        this.savedTy[idx] = this.translateY;
        restoreBaseSnapshot();
        this.translateX = 0;
        this.translateY = 0;
        pushSave();
        this.baseDepth = this.saveDepth;
        applyStyleState();
        return idx;
    }

    public void translateTransform(int dx, int dy) {
        if (this.ctx == null) {
            return;
        }
        while (this.saveDepth > this.baseDepth) {
            JsBridge.ctxRestore(this.ctx);
            this.saveDepth--;
        }
        if (this.saveDepth == this.baseDepth && this.baseDepth > 0) {
            JsBridge.ctxRestore(this.ctx);
            JsBridge.ctxTranslate(this.ctx, dx, dy);
            JsBridge.ctxSave(this.ctx);
        }
        applyStyleState();
    }

    public int pushMirroredClip(int clipX, int clipY, int clipW, int clipH, float mirrorAnchorX) {
        int h = pushTransform();
        if (h < 0 || this.ctx == null) {
            return -1;
        }
        JsBridge.ctxRestore(this.ctx);
        JsBridge.ctxClipRect(this.ctx, clipX, clipY, clipW, clipH);
        JsBridge.ctxTranslate(this.ctx, mirrorAnchorX, 0.0f);
        JsBridge.ctxScale(this.ctx, -1.0f, 1.0f);
        JsBridge.ctxTranslate(this.ctx, -mirrorAnchorX, 0.0f);
        JsBridge.ctxSave(this.ctx);
        applyStyleState();
        return h;
    }

    public void popTransform(int handle) {
        if (handle < 0 || handle >= this.savedTx.length || this.ctx == null) {
            return;
        }
        this.baseDepth = this.savedBaseDepth[handle];
        restoreBaseSnapshot();
        this.translateX = this.savedTx[handle];
        this.translateY = this.savedTy[handle];
        if (this.translateX != 0 || this.translateY != 0) {
            JsBridge.ctxTranslate(this.ctx, this.translateX, this.translateY);
        }
        this.transformDepth = handle;
        applyStyleState();
    }

    public void translate(int dx, int dy) {
        JsBridge.ctxTranslate(this.ctx, dx, dy);
        this.translateX += dx;
        this.translateY += dy;
        this.clipx -= dx;
        this.clipy -= dy;
    }
}
