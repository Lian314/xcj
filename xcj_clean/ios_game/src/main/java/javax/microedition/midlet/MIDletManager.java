package javax.microedition.midlet;

import com.GameMIDLet;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;

public class MIDletManager {
    private static MIDletManager jam;
    private MIDlet currentMidlet;
    private boolean paused = false;
    private boolean destroyed = true;
    private final Map<String, String> jad = new LinkedHashMap<>();

    private MIDletManager() {
    }

    public static final MIDletManager getInstance() {
        if (jam == null) {
            jam = new MIDletManager();
        }
        return jam;
    }

    public final String getAppProperty(MIDlet mIDlet, String str) {
        return this.jad.get(str);
    }

    public MIDlet getCurrenMIDlet() {
        return this.currentMidlet;
    }

    public final void notifyDestroyed() {
        if (this.currentMidlet != null && !this.destroyed) {
            this.destroyed = true;
            try {
                this.currentMidlet.destroyApp(true);
            } catch (MIDletStateChangeException e) {
                e.printStackTrace();
            }
        }
        this.jad.clear();
    }

    public final void notifyExit() {
    }

    public final void notifyPaused() {
        if (this.currentMidlet == null || this.paused) {
            return;
        }
        this.paused = true;
        Canvas c = Display.getCanvas();
        if (c != null) {
            c.hideNotify();
        }
    }

    public final void notifyResumed() {
        if (this.currentMidlet == null || !this.paused) {
            return;
        }
        this.paused = false;
        Canvas c = Display.getCanvas();
        if (c != null) {
            c.showNotify();
        }
    }

    public void requestMIDletLauncher() {
        try {
            GameMIDLet midlet = new GameMIDLet();
            this.currentMidlet = midlet;
            this.destroyed = false;
            midlet.startApp();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setMIDlet(MIDlet mIDlet) {
        this.currentMidlet = mIDlet;
    }
}
