package javax.microedition.media;

import android.media.AudioManager;
import android.media.SoundPool;
import com.android.Util.AndroidUtil;
import java.util.HashMap;
import javax.microedition.lcdui.CwaActivity;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class SoundP {
    private AudioManager audioManager;
    private int maxVolume;
    private float percent;
    private SoundPool sp;
    private HashMap<Integer, Integer> spMap;

    public SoundP(int i) {
        initVolume();
        this.sp = new SoundPool(i, 3, 0);
        this.spMap = new HashMap<>();
    }

    private void initVolume() {
        this.audioManager = (AudioManager) CwaActivity.getContextInstance().getSystemService("audio");
        this.maxVolume = this.audioManager.getStreamMaxVolume(3);
        this.percent = 100 / this.maxVolume;
    }

    private int setSoundPoolLevel(int i) {
        if (i < 0) {
            i = 0;
        } else if (i > 100) {
            i = 100;
        }
        return (int) ((i / this.percent) / (this.maxVolume / 7));
    }

    public void initSoundPools(String str, int i) {
        try {
            if (str.indexOf(47) == 0) {
                this.spMap.put(Integer.valueOf(i), Integer.valueOf(this.sp.load(AndroidUtil.am.openFd(str.substring(1, str.length())), 1)));
            } else {
                this.spMap.put(Integer.valueOf(i), Integer.valueOf(this.sp.load(AndroidUtil.am.openFd(str), 1)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playSoundPools(int i, int i2) {
        this.sp.play(this.spMap.get(Integer.valueOf(i)).intValue(), setSoundPoolLevel(i2), setSoundPoolLevel(i2), 1, 0, 1.0f);
    }
}
