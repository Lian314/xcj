package javax.microedition.lcdui;

import javax.microedition.midlet.MIDlet;

public class Display {
    private static Canvas canvas;

    private Display() {
    }

    public static Canvas getCanvas() {
        return canvas;
    }

    public static Display getDisplay(MIDlet mIDlet) {
        return new Display();
    }

    public Canvas getCurrent() {
        return canvas;
    }

    public void setCurrent(Canvas canvas2) {
        canvas = canvas2;
    }
}
