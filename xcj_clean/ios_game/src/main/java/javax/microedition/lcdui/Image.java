package javax.microedition.lcdui;

import com.android.Util.AndroidUtil;
import com.ios.JsBridge;
import java.io.IOException;
import org.teavm.jso.JSObject;
import org.teavm.jso.typedarrays.Uint8ClampedArray;

public class Image {
    private Graphics img_g;
    private JSObject element;
    private int rawWidth;
    private int rawHeight;
    private boolean mutable;
    private int assetScale = 1;

    private Image() {
    }

    public int getAssetScale() {
        return this.assetScale;
    }

    public JSObject getElement() {
        return this.element;
    }

    public int getRawWidth() {
        return this.rawWidth;
    }

    public int getRawHeight() {
        return this.rawHeight;
    }

    public static Image createImage(int w, int h) {
        Image image = new Image();
        image.rawWidth = Math.max(1, w);
        image.rawHeight = Math.max(1, h);
        image.element = JsBridge.createCanvas(image.rawWidth, image.rawHeight);
        image.mutable = true;
        return image;
    }

    public static Image createImage(int w, int h, int argbColor) {
        return createImage(w, h);
    }

    public static Image createImage(String str) throws IOException {
        if (str == null) {
            throw new IOException("null path");
        }
        String norm = str.startsWith("/") ? str.substring(1) : str;
        JSObject el = JsBridge.loadImageSync(norm);
        if (el == null) {
            throw new IOException("Failed to load image: " + norm);
        }
        Image image = new Image();
        image.element = el;
        image.rawWidth = JsBridge.getImageWidth(el);
        image.rawHeight = JsBridge.getImageHeight(el);
        image.mutable = false;
        if (norm.contains("data/img/") || norm.contains("data/logo/")) {
            image.assetScale = AndroidUtil.ASSET_SCALE;
        }
        return image;
    }

    public static Image createImage(String str, int sampleSize) throws IOException {
        return createImage(str);
    }

    public static Image createImage(Image src, int x, int y, int w, int h, int transform) {
        if (src == null) {
            throw new NullPointerException();
        }
        if (x + w > src.getWidth() || y + h > src.getHeight() || w <= 0 || h <= 0 || x < 0 || y < 0) {
            throw new IllegalArgumentException("Area out of Image");
        }
        int s = src.assetScale;
        int sw = w * s;
        int sh = h * s;
        boolean transposed = transform >= 4;
        int outW = transposed ? sh : sw;
        int outH = transposed ? sw : sh;
        JSObject canvas = JsBridge.createCanvas(outW, outH);
        JSObject ctx = JsBridge.getCanvasContext2D(canvas);
        JsBridge.ctxSave(ctx);
        JsBridge.ctxTranslate(ctx, outW * 0.5f, outH * 0.5f);
        Graphics.applyTransform(ctx, transform);
        JsBridge.ctxDrawImage9(src.element, x * s, y * s, sw, sh, -sw * 0.5f, -sh * 0.5f, sw, sh, ctx);
        JsBridge.ctxRestore(ctx);

        Image out = new Image();
        out.element = canvas;
        out.rawWidth = outW;
        out.rawHeight = outH;
        out.assetScale = s;
        out.mutable = false;
        return out;
    }

    public static Image createImage(byte[] bytes, int offset, int len) {
        throw new UnsupportedOperationException("createImage(byte[]) unused or unsupported");
    }

    public static Image createRGBImage(int[] rgb, int w, int h, boolean processAlpha) {
        JSObject canvas = JsBridge.createCanvas(Math.max(1, w), Math.max(1, h));
        JSObject ctx = JsBridge.getCanvasContext2D(canvas);
        JSObject imgData = JsBridge.createImageData(ctx, w, h);
        Uint8ClampedArray dst = JsBridge.getImageDataBytes(imgData);
        int total = w * h;
        for (int i = 0; i < total; i++) {
            int p = rgb[i];
            int idx = i << 2;
            dst.set(idx, (short) ((p >> 16) & 0xFF));
            dst.set(idx + 1, (short) ((p >> 8) & 0xFF));
            dst.set(idx + 2, (short) (p & 0xFF));
            dst.set(idx + 3, (short) (processAlpha ? ((p >>> 24) & 0xFF) : 255));
        }
        JsBridge.putImageData(ctx, imgData, 0, 0);
        Image out = new Image();
        out.element = canvas;
        out.rawWidth = w;
        out.rawHeight = h;
        out.mutable = false;
        return out;
    }

    public Graphics getGraphics() {
        if (!this.mutable) {
            throw new IllegalStateException();
        }
        if (this.img_g == null) {
            this.img_g = new Graphics(JsBridge.getCanvasContext2D(this.element));
        }
        return this.img_g;
    }

    public int getHeight() {
        return this.rawHeight / this.assetScale;
    }

    public void getRGB(int[] rgbData, int offset, int scanlength, int x, int y, int w, int h) {
        Uint8ClampedArray src = JsBridge.readPixelsRGBA(this.element, x, y, w, h);
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                int sIdx = ((r * w) + c) << 2;
                int red = src.get(sIdx) & 0xFF;
                int green = src.get(sIdx + 1) & 0xFF;
                int blue = src.get(sIdx + 2) & 0xFF;
                int alpha = src.get(sIdx + 3) & 0xFF;
                rgbData[offset + (r * scanlength) + c] = (alpha << 24) | (red << 16) | (green << 8) | blue;
            }
        }
    }

    public int getWidth() {
        return this.rawWidth / this.assetScale;
    }

    public boolean isMutable() {
        return this.mutable;
    }
}
