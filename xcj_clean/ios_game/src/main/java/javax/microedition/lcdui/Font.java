package javax.microedition.lcdui;

import com.android.Util.AndroidUtil;
import com.ios.JsBridge;
import org.teavm.jso.JSObject;

public final class Font {
    public static final int FACE_MONOSPACE = 32;
    public static final int FACE_PROPORTIONAL = 64;
    public static final int FACE_SYSTEM = 0;
    public static final int FONT_INPUT_TEXT = 1;
    public static final int FONT_STATIC_TEXT = 0;
    public static final int SIZE_LARGE = 16;
    public static final int SIZE_MEDIUM = 0;
    public static final int SIZE_SMALL = 8;
    public static final int STYLE_BOLD = 1;
    public static final int STYLE_ITALIC = 2;
    public static final int STYLE_PLAIN = 0;
    public static final int STYLE_UNDERLINED = 4;

    private static final JSObject measureCtx = JsBridge.getCanvasContext2D(JsBridge.createCanvas(16, 16));
    private int nowSize;
    private int size;
    private String cssFont;

    private Font() {
    }

    public static Font getDefaultFont() {
        return getFont(0, 0, SIZE_SMALL);
    }

    public static Font getFont(int face, int style, int size) {
        Font font = new Font();
        font.size = size;
        int[] fontSizes = AndroidUtil.FONT_SIZE;
        switch (size) {
            case SIZE_MEDIUM:
                font.nowSize = fontSizes[1];
                break;
            case SIZE_LARGE:
                font.nowSize = fontSizes[2];
                break;
            case SIZE_SMALL:
            default:
                font.nowSize = fontSizes[0];
                break;
        }
        String weight = (style & STYLE_BOLD) != 0 ? "bold " : "";
        String italic = (style & STYLE_ITALIC) != 0 ? "italic " : "";
        String family = face == FACE_MONOSPACE
            ? "Menlo, monospace"
            : "-apple-system, 'PingFang SC', 'Helvetica Neue', sans-serif";
        font.cssFont = italic + weight + font.nowSize + "px " + family;
        return font;
    }

    public String getCssFont() {
        return this.cssFont;
    }

    public int charWidth(char c) {
        return JsBridge.ctxMeasureTextWidth(measureCtx, this.cssFont, String.valueOf(c));
    }

    public int getHeight() {
        return this.nowSize + 4;
    }

    public int getSize() {
        return this.size;
    }

    public int stringWidth(String str) {
        if (str == null || str.length() == 0) {
            return 0;
        }
        return JsBridge.ctxMeasureTextWidth(measureCtx, this.cssFont, str);
    }

    public int substringWidth(String str, int offset, int len) {
        if (str == null || len <= 0) {
            return 0;
        }
        return stringWidth(str.substring(offset, offset + len));
    }
}
