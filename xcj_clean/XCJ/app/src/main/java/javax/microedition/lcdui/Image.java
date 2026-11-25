package javax.microedition.lcdui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Paint;
import com.android.Util.AndroidUtil;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class Image {
    private Graphics img_g;
    private Bitmap mBitmap;
    private int assetScale = 1;

    private Image() {
    }

    public int getAssetScale() {
        return this.assetScale;
    }

    public static Image createImage(int i, int i2) {
        Image image = new Image();
        image.mBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        return image;
    }

    public static Image createImage(int i, int i2, int i3) {
        Image image = new Image();
        image.mBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        return image;
    }

    public static Image createImage(String str) throws IOException {
        Image image = new Image();
        image.mBitmap = BitmapFactory.decodeStream(AndroidUtil.getResourceAsStream(str));
        if (image.mBitmap == null) {
            throw new IOException();
        }
        if (str != null && (str.contains("/data/img/") || str.contains("/data/logo/") || str.startsWith("data/img/") || str.startsWith("data/logo/"))) {
            image.assetScale = AndroidUtil.ASSET_SCALE;
        }
        return image;
    }

    public static Image createImage(String str, int i) throws IOException {
        Image image = new Image();
        InputStream resourceAsStream = AndroidUtil.getResourceAsStream(str);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inInputShareable = true;
        options.inSampleSize = i;
        image.mBitmap = BitmapFactory.decodeStream(resourceAsStream, null, options);
        if (image.mBitmap == null) {
            throw new IOException();
        }
        if (str != null && (str.contains("/data/img/") || str.contains("/data/logo/") || str.startsWith("data/img/") || str.startsWith("data/logo/"))) {
            image.assetScale = AndroidUtil.ASSET_SCALE;
        }
        return image;
    }

    public static Image createImage(Image image, int i, int i2, int i3, int i4, int i5) {
        Image image2 = new Image();
        if (image == null) {
            throw new NullPointerException();
        }
        if (i + i3 > image.getWidth() || i2 + i4 > image.getHeight() || i3 <= 0 || i4 <= 0 || i < 0 || i2 < 0) {
            throw new IllegalArgumentException("Area out of Image");
        }
        int s = image.assetScale;
        Bitmap bitMapInpackage = image.getBitMapInpackage();
        Matrix matrix = new Matrix();
        matrix.setTranslate(i * s, i2 * s);
        switch (i5) {
            case 0:
                break;
            case 1:
                matrix.preScale(-1.0f, 1.0f);
                matrix.preRotate(-180.0f);
                break;
            case 2:
                matrix.preScale(-1.0f, 1.0f);
                break;
            case 3:
                matrix.preRotate(180.0f);
                break;
            case 4:
                matrix.preScale(-1.0f, 1.0f);
                matrix.preRotate(-270.0f);
                break;
            case 5:
                matrix.preRotate(90.0f);
                break;
            case 6:
                matrix.preRotate(270.0f);
                break;
            case 7:
                matrix.preScale(-1.0f, 1.0f);
                matrix.preRotate(-90.0f);
                break;
            default:
                throw new IllegalArgumentException("Bad transform");
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitMapInpackage, i * s, i2 * s, i3 * s, i4 * s, matrix, true);
        if (bitmapCreateBitmap == null) {
            throw new NullPointerException();
        }
        image2.mBitmap = bitmapCreateBitmap;
        image2.assetScale = s;
        return image2;
    }

    public static Image createImage(byte[] bArr, int i, int i2) {
        Image image = new Image();
        image.mBitmap = BitmapFactory.decodeByteArray(bArr, i, i2);
        System.out.println("image 宽=" + image.getWidth());
        return image;
    }

    public static Image createRGBImage(int[] iArr, int i, int i2, boolean z) {
        Image image = new Image();
        image.mBitmap = Bitmap.createBitmap(iArr, i, i2, Bitmap.Config.ARGB_8888);
        return image;
    }

    public Bitmap getBitMap() {
        return this.mBitmap;
    }

    Bitmap getBitMapInpackage() {
        return this.mBitmap;
    }

    public Graphics getGraphics() {
        if (!this.mBitmap.isMutable()) {
            throw new IllegalStateException();
        }
        if (this.img_g == null) {
            this.img_g = new Graphics(new android.graphics.Canvas(this.mBitmap), new Paint(), this.mBitmap);
        }
        return this.img_g;
    }

    public int getHeight() {
        return this.mBitmap.getHeight() / this.assetScale;
    }

    public void getRGB(int[] iArr, int i, int i2, int i3, int i4, int i5, int i6) {
        this.mBitmap.getPixels(iArr, i, i2, i3, i4, i5, i6);
    }

    public int getWidth() {
        return this.mBitmap.getWidth() / this.assetScale;
    }

    public boolean isMutable() {
        return this.mBitmap.isMutable();
    }
}
