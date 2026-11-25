package com.ios;

import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.typedarrays.Uint8Array;
import org.teavm.jso.typedarrays.Uint8ClampedArray;

public final class JsBridge {

    @JSFunctor
    public interface JsObjCallback extends JSObject {
        void call(JSObject obj);
    }

    @JSFunctor
    public interface JsPointerHandler extends JSObject {
        void onPointer(int kind, int x, int y);
    }

    @JSFunctor
    public interface JsKeyHandler extends JSObject {
        void onKey(int isDown, int keyCode);
    }

    @JSFunctor
    public interface JsVoidHandler extends JSObject {
        void run();
    }

    @JSFunctor
    public interface JsSafeAreaHandler extends JSObject {
        void onUpdate(int fullW, int fullH, int safeL, int safeT, int safeR, int safeB);
    }

    private JsBridge() {
    }

    @JSBody(params = { "path" }, script = "return window.__xcjReadAssetBytes ? window.__xcjReadAssetBytes(path) : null;")
    public static native Uint8Array readAssetUint8(String path);

    @JSBody(params = { "path" }, script = "return window.__xcjReadTextAsset ? window.__xcjReadTextAsset(path) : null;")
    public static native String readTextAsset(String path);

    @Async
    public static native JSObject loadImageSync(String path);

    private static void loadImageSync(final String path, final AsyncCallback<JSObject> callback) {
        loadImageJS(path, new JsObjCallback() {
            @Override
            public void call(JSObject img) {
                if (img == null) {
                    callback.error(new java.io.IOException("Missing image asset: " + path));
                } else {
                    callback.complete(img);
                }
            }
        });
    }

    @JSBody(params = { "path", "cb" }, script =
        "if (window.__xcjLoadImage) { window.__xcjLoadImage(path, cb); } else { cb(null); }")
    private static native void loadImageJS(String path, JsObjCallback cb);

    @JSBody(params = { "el" }, script = "return (el && (el.naturalWidth || el.width)) || 0;")
    public static native int getImageWidth(JSObject el);

    @JSBody(params = { "el" }, script = "return (el && (el.naturalHeight || el.height)) || 0;")
    public static native int getImageHeight(JSObject el);

    @JSBody(params = { "w", "h" }, script =
        "var c = document.createElement('canvas'); c.width = w; c.height = h; return c;")
    public static native JSObject createCanvas(int w, int h);

    @JSBody(params = { "el" }, script =
        "var ctx = el.getContext('2d'); ctx.imageSmoothingEnabled = true; ctx.imageSmoothingQuality = 'high'; return ctx;")
    public static native JSObject getCanvasContext2D(JSObject el);

    @JSBody(params = { "ctx", "w", "h" }, script = "return ctx.createImageData(w, h);")
    public static native JSObject createImageData(JSObject ctx, int w, int h);

    @JSBody(params = { "imgData" }, script = "return imgData.data;")
    public static native Uint8ClampedArray getImageDataBytes(JSObject imgData);

    @JSBody(params = { "ctx", "imgData", "dx", "dy" }, script = "ctx.putImageData(imgData, dx, dy);")
    public static native void putImageData(JSObject ctx, JSObject imgData, int dx, int dy);

    @JSBody(params = { "el", "x", "y", "w", "h" }, script =
        "var src = el; if (!el.getContext) { src = document.createElement('canvas'); src.width = el.naturalWidth || el.width; src.height = el.naturalHeight || el.height; src.getContext('2d').drawImage(el, 0, 0); } return src.getContext('2d').getImageData(x, y, w, h).data;")
    public static native Uint8ClampedArray readPixelsRGBA(JSObject el, int x, int y, int w, int h);

    @JSBody(params = { "src", "sx", "sy", "sw", "sh", "dx", "dy", "dw", "dh", "ctx" }, script =
        "ctx.drawImage(src, sx, sy, sw, sh, dx, dy, dw, dh);")
    public static native void ctxDrawImage9(JSObject src, float sx, float sy, float sw, float sh,
            float dx, float dy, float dw, float dh, JSObject ctx);

    @JSBody(params = { "src", "dx", "dy", "dw", "dh", "ctx" }, script =
        "ctx.drawImage(src, dx, dy, dw, dh);")
    public static native void ctxDrawImage5(JSObject src, float dx, float dy, float dw, float dh, JSObject ctx);

    @JSBody(params = { "ctx" }, script = "ctx.save();")
    public static native void ctxSave(JSObject ctx);

    @JSBody(params = { "ctx" }, script = "ctx.restore();")
    public static native void ctxRestore(JSObject ctx);

    @JSBody(params = { "ctx", "x", "y" }, script = "ctx.translate(x, y);")
    public static native void ctxTranslate(JSObject ctx, float x, float y);

    @JSBody(params = { "ctx", "sx", "sy" }, script = "ctx.scale(sx, sy);")
    public static native void ctxScale(JSObject ctx, float sx, float sy);

    @JSBody(params = { "ctx", "rad" }, script = "ctx.rotate(rad);")
    public static native void ctxRotate(JSObject ctx, float rad);

    @JSBody(params = { "ctx", "x", "y", "w", "h" }, script = "ctx.beginPath(); ctx.rect(x, y, w, h); ctx.clip();")
    public static native void ctxClipRect(JSObject ctx, float x, float y, float w, float h);

    @JSBody(params = { "ctx", "cssColor" }, script = "ctx.fillStyle = cssColor; ctx.strokeStyle = cssColor;")
    public static native void ctxSetColor(JSObject ctx, String cssColor);

    @JSBody(params = { "ctx", "dotted" }, script = "ctx.setLineDash(dotted ? [5, 5] : []);")
    public static native void ctxSetDash(JSObject ctx, boolean dotted);

    @JSBody(params = { "ctx", "x", "y", "w", "h" }, script = "ctx.fillRect(x, y, w, h);")
    public static native void ctxFillRect(JSObject ctx, float x, float y, float w, float h);

    @JSBody(params = { "ctx", "x", "y", "w", "h" }, script = "ctx.lineWidth = 1; ctx.strokeRect(x + 0.5, y + 0.5, w, h);")
    public static native void ctxStrokeRect(JSObject ctx, float x, float y, float w, float h);

    @JSBody(params = { "ctx", "x", "y", "w", "h", "rx", "ry", "fill" }, script =
        "ctx.beginPath(); if (ctx.roundRect) { ctx.roundRect(x, y, w, h, Math.min(rx, ry)); } else { ctx.rect(x, y, w, h); } if (fill) ctx.fill(); else { ctx.lineWidth = 1; ctx.stroke(); }")
    public static native void ctxRoundRect(JSObject ctx, float x, float y, float w, float h, float rx, float ry, boolean fill);

    @JSBody(params = { "ctx", "x1", "y1", "x2", "y2" }, script =
        "ctx.lineWidth = 1; ctx.beginPath(); ctx.moveTo(x1 + 0.5, y1 + 0.5); ctx.lineTo(x2 + 0.5, y2 + 0.5); ctx.stroke();")
    public static native void ctxDrawLine(JSObject ctx, float x1, float y1, float x2, float y2);

    @JSBody(params = { "ctx", "x1", "y1", "x2", "y2", "x3", "y3" }, script =
        "ctx.beginPath(); ctx.moveTo(x1, y1); ctx.lineTo(x2, y2); ctx.lineTo(x3, y3); ctx.closePath(); ctx.fill();")
    public static native void ctxFillTriangle(JSObject ctx, float x1, float y1, float x2, float y2, float x3, float y3);

    @JSBody(params = { "ctx", "x", "y", "w", "h", "startDeg", "sweepDeg", "fill" }, script =
        "var cx = x + w * 0.5, cy = y + h * 0.5, rx = w * 0.5, ry = h * 0.5;" +
        "var a0 = -startDeg * Math.PI / 180.0, a1 = -(startDeg + sweepDeg) * Math.PI / 180.0;" +
        "ctx.beginPath(); if (fill) ctx.moveTo(cx, cy); ctx.ellipse(cx, cy, Math.max(0.5, rx), Math.max(0.5, ry), 0, a0, a1, sweepDeg > 0);" +
        "if (fill) { ctx.closePath(); ctx.fill(); } else { ctx.lineWidth = 1; ctx.stroke(); }")
    public static native void ctxArc(JSObject ctx, float x, float y, float w, float h, float startDeg, float sweepDeg, boolean fill);

    @JSBody(params = { "ctx", "cssFont", "text", "x", "y", "align", "baseline" }, script =
        "ctx.font = cssFont; ctx.textAlign = align; ctx.textBaseline = baseline; ctx.fillText(text, x, y);")
    public static native void ctxDrawText(JSObject ctx, String cssFont, String text, float x, float y, String align, String baseline);

    @JSBody(params = { "ctx", "cssFont", "text" }, script =
        "ctx.font = cssFont; return Math.ceil(ctx.measureText(text).width);")
    public static native int ctxMeasureTextWidth(JSObject ctx, String cssFont, String text);

    @JSBody(params = { "ctx", "x", "y", "w", "h", "rgbaCss" }, script =
        "ctx.save(); ctx.fillStyle = rgbaCss; ctx.fillRect(x, y, w, h); ctx.restore();")
    public static native void ctxFillARGB(JSObject ctx, float x, float y, float w, float h, String rgbaCss);

    // Backbuffer / Display viewport presentation
    @JSBody(params = { "lw", "lh", "renderScale" }, script =
        "return window.__xcjInitBackBuffer ? window.__xcjInitBackBuffer(lw, lh, renderScale) : null;")
    public static native JSObject initBackBuffer(int lw, int lh, int renderScale);

    @JSBody(script = "if (window.__xcjPresentBackBuffer) window.__xcjPresentBackBuffer();")
    public static native void presentBackBuffer();

    @JSBody(params = { "pHandler", "kHandler", "hideHandler", "showHandler", "safeHandler" }, script =
        "if (window.__xcjRegisterHandlers) window.__xcjRegisterHandlers(pHandler, kHandler, hideHandler, showHandler, safeHandler);")
    public static native void registerHandlers(JsPointerHandler pHandler, JsKeyHandler kHandler,
            JsVoidHandler hideHandler, JsVoidHandler showHandler, JsSafeAreaHandler safeHandler);

    @JSBody(script = "return window.__xcjGetInitialMetrics ? window.__xcjGetInitialMetrics() : [780, 360, 22, 8, 22, 10, 2340, 1080];")
    public static native Uint8Array unusedMetricsStub();

    @JSBody(params = { "idx" }, script =
        "var m = window.__xcjGetMetrics ? window.__xcjGetMetrics() : [780, 360, 22, 8, 22, 10, 2340, 1080]; return m[idx] | 0;")
    public static native int getInitialMetric(int idx);

    // Audio bridge (backed by AVAudioPlayer on iOS and HTMLAudioElement in desktop browser)
    @JSBody(params = { "id", "path" }, script = "if (window.__xcjAudio) window.__xcjAudio.prepareBgm(id, path);")
    public static native void audioPrepareBgm(int id, String path);

    @JSBody(params = { "id", "loopCount", "fromStart" }, script = "if (window.__xcjAudio) window.__xcjAudio.playBgm(id, loopCount, fromStart);")
    public static native void audioPlayBgm(int id, int loopCount, boolean fromStart);

    @JSBody(params = { "id" }, script = "if (window.__xcjAudio) window.__xcjAudio.stopBgm(id);")
    public static native void audioStopBgm(int id);

    @JSBody(params = { "id" }, script = "if (window.__xcjAudio) window.__xcjAudio.closeBgm(id);")
    public static native void audioCloseBgm(int id);

    @JSBody(params = { "vol01" }, script = "if (window.__xcjAudio) window.__xcjAudio.setBgmVolume(vol01);")
    public static native void audioSetBgmVolume(float vol01);

    @JSBody(params = { "sfxId" }, script = "if (window.__xcjAudio) window.__xcjAudio.initSfx(sfxId);")
    public static native void audioInitSfx(int sfxId);

    @JSBody(params = { "sfxId", "vol01" }, script = "if (window.__xcjAudio) window.__xcjAudio.playSfx(sfxId, vol01);")
    public static native void audioPlaySfx(int sfxId, float vol01);

    @JSBody(script = "if (window.__xcjAudio) window.__xcjAudio.releaseSfx();")
    public static native void audioReleaseSfx();

    // Persistent RMS Save bridge (Documents/xcj_rms on iOS + localStorage mirror)
    @JSBody(params = { "name" }, script = "return window.__xcjRms ? window.__xcjRms.loadStoreJson(name) : null;")
    public static native String rmsLoadStoreJson(String name);

    @JSBody(params = { "name", "json" }, script = "if (window.__xcjRms) window.__xcjRms.saveStoreJson(name, json);")
    public static native void rmsSaveStoreJson(String name, String json);

    @JSBody(params = { "name" }, script = "if (window.__xcjRms) window.__xcjRms.deleteStore(name);")
    public static native void rmsDeleteStore(String name);

    @JSBody(params = { "msg" }, script = "console.log('[XCJ]', msg);")
    public static native void log(String msg);
}
