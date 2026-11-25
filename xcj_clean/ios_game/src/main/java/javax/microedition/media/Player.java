package javax.microedition.media;

import com.ios.JsBridge;
import java.util.Vector;
import javax.microedition.media.control.ToneControl;
import javax.microedition.media.control.VolumeControl;

public class Player {
    public static final int CLOSED = 0;
    public static final int PREFETCHED = 300;
    public static final int REALIZED = 200;
    public static final int STARTED = 400;
    public static final long TIME_UNKNOWN = -1;
    public static final int UNREALIZED = 100;

    private static int nextPlayerId = 1;
    private final int id = nextPlayerId++;
    private String dateSource;
    private int loopCount = 1;
    private boolean seekToStart = false;
    private String type;
    private int state = UNREALIZED;
    private final Vector<PlayerListener> playerListeners = new Vector<>();

    public Player() {
    }

    private void onEvent(String event, Object data) {
        for (int i = 0; i < this.playerListeners.size(); i++) {
            this.playerListeners.get(i).playerUpdate(this, event, data);
        }
    }

    public void addPlayerListener(PlayerListener playerListener) {
        if (!this.playerListeners.contains(playerListener)) {
            this.playerListeners.add(playerListener);
        }
    }

    public void close() {
        if (this.state == STARTED) {
            onEvent("stopped", null);
        }
        JsBridge.audioCloseBgm(this.id);
        onEvent("closed", null);
        this.state = CLOSED;
    }

    public void deallocate() {
    }

    public String getContentType() {
        return this.type;
    }

    public Control getControl(String str) {
        if (str != null && str.indexOf("VolumeControl") != -1) {
            return new VolumeControl();
        }
        if (str != null && str.indexOf("ToneControl") != -1) {
            return new ToneControl();
        }
        return null;
    }

    public long getDuration() {
        return -1L;
    }

    public long getMediaTime() {
        return 0L;
    }

    public int getState() {
        return this.state;
    }

    public void prefetch() throws MediaException {
        if (this.state >= PREFETCHED) {
            return;
        }
        if (this.state < REALIZED) {
            realize();
        }
        this.state = PREFETCHED;
    }

    public void realize() throws MediaException {
        if (this.state >= REALIZED) {
            return;
        }
        if (this.dateSource != null) {
            JsBridge.audioPrepareBgm(this.id, this.dateSource);
        }
        this.state = REALIZED;
    }

    public void removePlayerListener(PlayerListener playerListener) {
        this.playerListeners.remove(playerListener);
    }

    public void setDatasource(String str) {
        this.dateSource = str;
    }

    public void setLoopCount(int loop) {
        this.loopCount = loop;
    }

    public long setMediaTime(long t) {
        if (t <= 0) {
            this.seekToStart = true;
        }
        return 0L;
    }

    public void setType(String str) {
        this.type = str;
    }

    public void start() throws MediaException {
        if (this.state < PREFETCHED) {
            prefetch();
        }
        JsBridge.audioPlayBgm(this.id, this.loopCount, this.seekToStart);
        this.seekToStart = false;
        this.state = STARTED;
        onEvent("started", null);
    }

    public void stop() throws MediaException {
        if (this.state < STARTED) {
            return;
        }
        JsBridge.audioStopBgm(this.id);
        this.state = PREFETCHED;
        onEvent("stopped", null);
    }
}
