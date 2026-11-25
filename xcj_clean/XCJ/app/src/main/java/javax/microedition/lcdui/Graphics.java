package javax.microedition.lcdui;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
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
    private static final DashPathEffect dashPathEffect = new DashPathEffect(new float[]{5.0f, 5.0f}, 0.0f);
    private static final StringBuffer sb = new StringBuffer();
    private Bitmap area;
    private android.graphics.Canvas canvas;
    private int cliph;
    private int clipw;
    private int clipx;
    private int clipy;
    private Bitmap graphicbitmap;
    private int[] rgb;
    private Font font = Font.getDefaultFont();
    private int strokeStyle = 0;
    private int translateX = 0;
    private int translateY = 0;
    private boolean isResetPainter = false;
    private Matrix tmpMatrix = new Matrix();
    private int baseSaveCount = -1;
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint argbPaint = new Paint();
    private final Rect tmpDstRect = new Rect();
    private final int[] savedCanvasState = new int[8];
    private final int[] savedBaseCount = new int[8];
    private final int[] savedTranslateX = new int[8];
    private final int[] savedTranslateY = new int[8];
    private int transformDepth = 0;

    public Graphics() {
        initPaint();
    }

    public Graphics(android.graphics.Canvas canvas) {
        this.canvas = canvas;
        this.baseSaveCount = canvas != null ? canvas.save() : -1;
        initPaint();
    }

    Graphics(android.graphics.Canvas canvas, Paint paint, Bitmap bitmap) {
        this.canvas = canvas;
        this.baseSaveCount = canvas != null ? canvas.save() : -1;
        this.graphicbitmap = bitmap;
        this.font.tmpPaint = paint;
        initPaint();
    }

    private void initPaint() {
        this.font.tmpPaint.setAntiAlias(true);
        this.font.tmpPaint.setSubpixelText(true);
    }

    public void clipRect(int i, int i2, int i3, int i4) {
        this.canvas.clipRect(i, i2, i + i3, i2 + i4);
        Rect clipBounds = this.canvas.getClipBounds();
        this.clipx = clipBounds.left;
        this.clipy = clipBounds.top;
        this.clipw = clipBounds.right - clipBounds.left;
        this.cliph = clipBounds.bottom - clipBounds.top;
    }

    public void copyArea(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        if (this.graphicbitmap != null) {
            if (i7 == 0) {
                i7 = 20;
            }
            boolean z = (i7 & 64) != 0;
            if ((i7 & 16) != 0) {
                if ((i7 & 34) != 0) {
                    z = true;
                }
            } else if ((i7 & 32) != 0) {
                if ((i7 & 2) != 0) {
                    z = true;
                } else {
                    i6 -= i4 - 1;
                }
            } else if ((i7 & 2) != 0) {
                i6 -= (i4 - 1) >>> 1;
            } else {
                z = true;
            }
            if ((i7 & 4) != 0) {
                if ((i7 & 9) != 0) {
                    z = true;
                }
            } else if ((i7 & 8) != 0) {
                if ((i7 & 1) != 0) {
                    z = true;
                } else {
                    i5 -= i3 - 1;
                }
            } else if ((i7 & 1) != 0) {
                i5 -= (i3 - 1) >>> 1;
            } else {
                z = true;
            }
            if (z) {
                throw new IllegalArgumentException("anchor error");
            }
            if (this.area != null && this.area.getWidth() == i3 && this.area.getHeight() == i4) {
                if (this.rgb == null || (this.rgb != null && this.rgb.length != i3 * i4)) {
                    this.rgb = new int[i3 * i4];
                }
                this.graphicbitmap.getPixels(this.rgb, 0, i3, i, i2, i3, i4);
                this.area.setPixels(this.rgb, 0, i3, 0, 0, i3, i4);
            } else {
                this.area = Bitmap.createBitmap(this.graphicbitmap, i, i2, i3, i4);
            }
            this.font.tmpPaint.setStyle(Paint.Style.STROKE);
            this.canvas.drawBitmap(this.area, i5, i6, this.font.tmpPaint);
            this.font.tmpPaint.setStyle(Paint.Style.FILL);
        }
    }

    public void drawArc(int i, int i2, int i3, int i4, int i5, int i6) {
        this.font.tmpPaint.setStyle(Paint.Style.STROKE);
        this.canvas.drawArc(new RectF(i, i2, i + i3, i2 + i4), i5, i6, false, this.font.tmpPaint);
        this.font.tmpPaint.setStyle(Paint.Style.FILL);
    }

    public void drawChar(char c, int i, int i2, int i3) {
        sb.delete(0, sb.length());
        sb.append(c);
        drawString(sb.toString(), i, i2, i3);
    }

    public void drawChars(char[] cArr, int i, int i2, int i3, int i4, int i5) {
        sb.delete(0, sb.length());
        sb.append(cArr, i, i2);
        drawString(sb.toString(), i3, i4, i5);
    }

    public void drawImage(Image image, int i, int i2, int i3) {
        int w = image.getWidth();
        int h = image.getHeight();
        if ((i3 & 8) != 0) {
            i -= w;
        } else if ((i3 & 1) != 0) {
            i -= w / 2;
        }
        if ((i3 & 32) != 0) {
            i2 -= h;
        } else if ((i3 & 2) != 0) {
            i2 -= h / 2;
        }
        Bitmap bmp = image.getBitMapInpackage();
        if (image.getAssetScale() <= 1) {
            this.canvas.drawBitmap(bmp, i, i2, this.bitmapPaint);
        } else {
            this.tmpDstRect.set(i, i2, i + w, i2 + h);
            this.canvas.drawBitmap(bmp, (Rect) null, this.tmpDstRect, this.bitmapPaint);
        }
    }

    public void drawImageScaled(Image image, int x, int y, int w, int h) {
        if (image == null) {
            return;
        }
        this.tmpDstRect.set(x, y, x + w, y + h);
        this.canvas.drawBitmap(image.getBitMapInpackage(), (Rect) null, this.tmpDstRect, this.bitmapPaint);
    }

    public void drawLine(int i, int i2, int i3, int i4) {
        this.canvas.drawLine(i, i2, i3, i4, this.font.tmpPaint);
    }

    public void drawRGB(int[] iArr, int i, int i2, int i3, int i4, int i5, int i6, boolean z) {
        if (iArr == null) {
            throw new NullPointerException();
        }
        if (i5 <= 0 || i6 <= 0) {
            return;
        }
        int length = iArr.length;
        if (i5 < 0 || i6 < 0 || i < 0 || i >= length || ((i2 < 0 && (i6 - 1) * i2 < 0) || (i2 >= 0 && (((i6 - 1) * i2) + i5) - 1 >= length))) {
            throw new ArrayIndexOutOfBoundsException();
        }
        int i7 = iArr[0];
        int i8 = iArr[length / 2];
        int i9 = iArr[length / 3];
        int i10 = iArr[length / 4];
        int i11 = iArr[(length * 5) / 8];
        int i12 = iArr[(length * 4) / 5];
        if (i7 == i8 && i8 == i9 && i9 == i10 && i10 == i11 && i11 == i12) {
            this.font.tmpPaint.setColor(i7);
            fillRect(i3, i4, i5, i6);
            return;
        }
        if (i2 < i5) {
            i2 = i5;
        }
        this.font.tmpPaint.setStyle(Paint.Style.STROKE);
        this.canvas.drawBitmap(iArr, i, i2, i3, i4, i5, i6, z, this.font.tmpPaint);
        this.font.tmpPaint.setStyle(Paint.Style.FILL);
    }

    public void drawRect(int i, int i2, int i3, int i4) {
        this.font.tmpPaint.setStyle(Paint.Style.STROKE);
        this.canvas.drawRect(i, i2, i + i3, i2 + i4, this.font.tmpPaint);
        this.font.tmpPaint.setStyle(Paint.Style.FILL);
    }

    public void drawRegion(Image image, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        int i9;
        int i10;
        if (i3 <= 0 || i4 <= 0) {
            return;
        }
        if (image == null) {
            throw new NullPointerException();
        }
        if (i < 0 || i2 < 0) {
            throw new IllegalArgumentException("Area out of Image: x" + i + " y:" + i2);
        }
        if (image.isMutable() && image.getGraphics() == this) {
            throw new IllegalArgumentException("Image is source and target");
        }
        Bitmap bitMapInpackage = image.getBitMapInpackage();
        this.tmpMatrix.reset();
        int i11 = i3;
        int i12 = i4;
        switch (i5) {
            case 0:
                i9 = -i;
                i10 = -i2;
                break;
            case 1:
                this.tmpMatrix.preScale(-1.0f, 1.0f);
                this.tmpMatrix.preRotate(-180.0f);
                i9 = -i;
                i10 = i12 + i2;
                break;
            case 2:
                this.tmpMatrix.preScale(-1.0f, 1.0f);
                i9 = i11 + i;
                i10 = -i2;
                break;
            case 3:
                this.tmpMatrix.preRotate(180.0f);
                i9 = i11 + i;
                i10 = i12 + i2;
                break;
            case 4:
                this.tmpMatrix.preScale(-1.0f, 1.0f);
                this.tmpMatrix.preRotate(-270.0f);
                i11 = i4;
                i12 = i3;
                i9 = -i2;
                i10 = -i;
                break;
            case 5:
                this.tmpMatrix.preRotate(90.0f);
                i11 = i4;
                i12 = i3;
                i9 = i11 + i2;
                i10 = -i;
                break;
            case 6:
                this.tmpMatrix.preRotate(270.0f);
                i11 = i4;
                i12 = i3;
                i9 = -i2;
                i10 = i12 + i;
                break;
            case 7:
                this.tmpMatrix.preScale(-1.0f, 1.0f);
                this.tmpMatrix.preRotate(-90.0f);
                i11 = i4;
                i12 = i3;
                i9 = i11 + i2;
                i10 = i12 + i;
                break;
            default:
                throw new IllegalArgumentException("Bad transform");
        }
        if (i8 == 0) {
            i8 = 20;
        }
        boolean z = (i8 & 64) != 0;
        if ((i8 & 16) != 0) {
            if ((i8 & 34) != 0) {
                z = true;
            }
        } else if ((i8 & 32) != 0) {
            if ((i8 & 2) != 0) {
                z = true;
            } else {
                i7 -= i12;
            }
        } else if ((i8 & 2) != 0) {
            i7 -= (i12 - 1) >>> 1;
        } else {
            z = true;
        }
        if ((i8 & 4) != 0) {
            if ((i8 & 9) != 0) {
                z = true;
            }
        } else if ((i8 & 8) != 0) {
            if ((i8 & 1) != 0) {
                z = true;
            } else {
                i6 -= i11;
            }
        } else if ((i8 & 1) != 0) {
            i6 -= (i11 - 1) >>> 1;
        } else {
            z = true;
        }
        if (z) {
            throw new IllegalArgumentException("Bad Anchor");
        }
        int assetScale = image.getAssetScale();
        if (assetScale > 1) {
            float inv = 1.0f / assetScale;
            this.tmpMatrix.preScale(inv, inv);
        }
        this.canvas.save();
        this.canvas.clipRect(i6, i7, i6 + i11, i7 + i12);
        this.canvas.translate(i6 + i9, i7 + i10);
        this.canvas.drawBitmap(bitMapInpackage, this.tmpMatrix, this.bitmapPaint);
        this.canvas.restore();
    }

    public void drawRoundRect(int i, int i2, int i3, int i4, int i5, int i6) {
        this.font.tmpPaint.setStyle(Paint.Style.STROKE);
        this.canvas.drawRoundRect(new RectF(i, i2, i + i3, i2 + i4), i5, i6, this.font.tmpPaint);
        this.font.tmpPaint.setStyle(Paint.Style.FILL);
    }

    public void drawString(String str, int i, int i2, int i3) {
        if (i3 == 0) {
            i3 = 20;
        }
        if ((i3 & 16) != 0) {
            i2 -= this.font.getMetricsInt().top;
        } else if ((i3 & 32) != 0) {
            i2 -= this.font.getMetricsInt().bottom;
        } else if ((i3 & 2) != 0) {
            i2 += ((this.font.getMetricsInt().descent - this.font.getMetricsInt().ascent) / 2) - this.font.getMetricsInt().descent;
        }
        if ((i3 & 1) != 0) {
            this.font.tmpPaint.setTextAlign(Paint.Align.CENTER);
        } else if ((i3 & 8) != 0) {
            this.font.tmpPaint.setTextAlign(Paint.Align.RIGHT);
        } else if ((i3 & 4) != 0) {
            this.font.tmpPaint.setTextAlign(Paint.Align.LEFT);
        }
        this.font.tmpPaint.setAntiAlias(true);
        this.canvas.drawText(str, i, i2, this.font.tmpPaint);
    }

    public void drawSubstring(String str, int i, int i2, int i3, int i4, int i5) {
        if (i5 == 0) {
            i5 = 20;
        }
        if ((i5 & 16) != 0) {
            i4 -= this.font.getMetricsInt().top;
        } else if ((i5 & 32) != 0) {
            i4 -= this.font.getMetricsInt().bottom;
        } else if ((i5 & 2) != 0) {
            i4 += ((this.font.getMetricsInt().descent - this.font.getMetricsInt().ascent) / 2) - this.font.getMetricsInt().descent;
        }
        if ((i5 & 1) != 0) {
            this.font.tmpPaint.setTextAlign(Paint.Align.CENTER);
        } else if ((i5 & 8) != 0) {
            this.font.tmpPaint.setTextAlign(Paint.Align.RIGHT);
        } else if ((i5 & 4) != 0) {
            this.font.tmpPaint.setTextAlign(Paint.Align.LEFT);
        }
        this.font.tmpPaint.setAntiAlias(true);
        this.canvas.drawText(str, i, i2 + i, i3, i4, this.font.tmpPaint);
    }

    public void fillArc(int i, int i2, int i3, int i4, int i5, int i6) {
        this.canvas.drawArc(new RectF(i, i2, i + i3, i2 + i4), i5, i6, false, this.font.tmpPaint);
    }

    public void fillRect(int i, int i2, int i3, int i4) {
        this.canvas.drawRect(i, i2, i + i3, i2 + i4, this.font.tmpPaint);
    }

    public void fillRoundRect(int i, int i2, int i3, int i4, int i5, int i6) {
        this.canvas.drawRoundRect(new RectF(i, i2, i + i3, i2 + i4), i5, i6, this.font.tmpPaint);
    }

    public void fillTriangle(int i, int i2, int i3, int i4, int i5, int i6) {
        Path path = new Path();
        path.moveTo(i, i2);
        path.lineTo(i3, i4);
        path.lineTo(i5, i6);
        path.lineTo(i, i2);
        this.canvas.drawPath(path, this.font.tmpPaint);
    }

    public int getBlueComponent() {
        return this.font.tmpPaint.getColor() & 255;
    }

    public android.graphics.Canvas getCanvas() throws NullPointerException {
        if (this.canvas == null) {
            throw new NullPointerException();
        }
        return this.canvas;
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
        return this.font.tmpPaint.getColor();
    }

    public int getDisplayColor(int i) {
        return i;
    }

    public Font getFont() {
        return this.font;
    }

    public int getGrayScale() {
        return ((getRedComponent() + getGreenComponent()) + getBlueComponent()) / 3;
    }

    public int getGreenComponent() {
        return (this.font.tmpPaint.getColor() >> 8) & 255;
    }

    public int getRedComponent() {
        return (this.font.tmpPaint.getColor() >> 16) & 255;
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
        this.font.tmpPaint.reset();
    }

    public void setCanvas(android.graphics.Canvas canvas) {
        this.canvas = canvas;
        this.translateX = 0;
        this.translateY = 0;
        this.baseSaveCount = canvas != null ? canvas.save() : -1;
        initPaint();
    }

    public void setClip(int i, int i2, int i3, int i4) {
        this.clipx = i;
        this.clipy = i2;
        this.clipw = i3;
        this.cliph = i4;
        if (i3 < 0 || i4 < 0) {
            return;
        }
        if (this.baseSaveCount != -1) {
            this.canvas.restoreToCount(this.baseSaveCount);
            this.baseSaveCount = this.canvas.save();
            if (this.translateX != 0 || this.translateY != 0) {
                this.canvas.translate(this.translateX, this.translateY);
            }
        }
        this.canvas.clipRect(i, i2, i + i3, i2 + i4);
    }

    public void setColor(int i) {
        if ((i & (-16777216)) != 0) {
            this.font.tmpPaint.setColor(i);
        } else {
            this.font.tmpPaint.setColor((-16777216) | i);
        }
    }

    public void setColor(int i, int i2, int i3) {
        setColor(Color.rgb(i, i2, i3));
    }

    public void setFont(Font font) {
        this.font = font;
    }

    public void setGrayScale(int i) {
        if (i < 0 || i > 255) {
            throw new IllegalArgumentException();
        }
        setColor(i, i, i);
    }

    public void setStrokeStyle(int i) {
        if (i != 0 && i != 1) {
            throw new IllegalArgumentException();
        }
        this.strokeStyle = i;
        if (i == 0) {
            this.font.tmpPaint.setPathEffect(null);
        } else if (i == 1) {
            this.font.tmpPaint.setPathEffect(dashPathEffect);
        }
    }

    public int pushTransform() {
        int idx = this.transformDepth;
        if (idx >= this.savedCanvasState.length) {
            return -1;
        }
        this.transformDepth++;
        this.savedCanvasState[idx] = this.canvas.save();
        this.savedBaseCount[idx] = this.baseSaveCount;
        this.savedTranslateX[idx] = this.translateX;
        this.savedTranslateY[idx] = this.translateY;
        this.translateX = 0;
        this.translateY = 0;
        this.baseSaveCount = this.canvas.save();
        return idx;
    }

    public void translateTransform(int dx, int dy) {
        this.canvas.translate(dx, dy);
        this.baseSaveCount = this.canvas.save();
    }

    public int pushMirroredClip(int clipX, int clipY, int clipW, int clipH, float mirrorAnchorX) {
        int h = pushTransform();
        this.canvas.clipRect(clipX, clipY, clipX + clipW, clipY + clipH);
        this.canvas.scale(-1.0f, 1.0f, mirrorAnchorX, 0.0f);
        this.baseSaveCount = this.canvas.save();
        return h;
    }

    public void popTransform(int handle) {
        if (handle < 0 || handle >= this.savedCanvasState.length) {
            return;
        }
        this.canvas.restoreToCount(this.savedCanvasState[handle]);
        this.baseSaveCount = this.savedBaseCount[handle];
        this.translateX = this.savedTranslateX[handle];
        this.translateY = this.savedTranslateY[handle];
        this.transformDepth = handle;
    }

    public void fillRectARGB(int x, int y, int w, int h, int rgb, int alpha) {
        this.argbPaint.setStyle(Paint.Style.FILL);
        this.argbPaint.setColor(((alpha & 255) << 24) | (rgb & 16777215));
        this.canvas.drawRect(x, y, x + w, y + h, this.argbPaint);
    }

    public void translate(int i, int i2) {
        this.canvas.translate(i, i2);
        this.translateX += i;
        this.translateY += i2;
        this.clipx -= i;
        this.clipy -= i2;
    }
}
