package javax.microedition.media.control;

import com.ios.JsBridge;
import javax.microedition.media.Control;

public class VolumeControl implements Control {
    private boolean mute = false;
    private int currentVolume = 80;

    public int getLevel() {
        return this.mute ? 0 : this.currentVolume;
    }

    public boolean isMuted() {
        return this.mute || this.currentVolume == 0;
    }

    public int setLevel(int i) {
        if (i < 0) {
            i = 0;
        } else if (i > 100) {
            i = 100;
        }
        this.currentVolume = i;
        if (!this.mute) {
            JsBridge.audioSetBgmVolume(i / 100.0f);
        }
        return i;
    }

    public void setMute(boolean z) {
        this.mute = z;
        JsBridge.audioSetBgmVolume(z ? 0.0f : this.currentVolume / 100.0f);
    }
}
