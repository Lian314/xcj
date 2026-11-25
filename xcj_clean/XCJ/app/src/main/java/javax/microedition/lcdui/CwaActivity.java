package javax.microedition.lcdui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.RelativeLayout;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import com.android.Util.AndroidUtil;
import com.android.Util.SpecialKey;
import java.util.Properties;
import javax.microedition.midlet.MIDlet;
import javax.microedition.midlet.MIDletManager;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class CwaActivity extends Activity implements SpecialKey {
    private static final String LOG_TAG = "CwaActivity";
    private static boolean add_Ad = false;
    private static Context context;
    private static View curCanvas;
    private static CwaActivity cwaActivity;
    public static RelativeLayout relativeLayout;
    private DisplayMetrics dm;
    private RelativeLayout rl_ad;
    private MIDletManager jam = MIDletManager.getInstance();
    private boolean isFullWindow = false;
    private OnBackInvokedCallback backInvokedCallback;

    protected CwaActivity() {
        if (cwaActivity == null) {
            cwaActivity = this;
        }
    }

    public static Context getContextInstance() {
        if (context == null) {
            context = cwaActivity.getApplicationContext();
        }
        return context;
    }

    public static CwaActivity getInstance() {
        return cwaActivity;
    }

    private void initActivity() {
        getWindow().setFlags(128, 128);
    }

    private void initDevice(Properties properties) {
        try {
            if (properties.containsKey("screen.fullscreen")) {
                setFullWindow(Boolean.parseBoolean(properties.getProperty("screen.fullscreen")));
            } else {
                setFullWindow(false);
            }
            if (properties.containsKey("screen.width")) {
                AndroidUtil.J2ME_SCREEN_X = Integer.parseInt(properties.getProperty("screen.width"));
            } else {
                Log.e("CwaActivity", "j2me game width not found");
            }
            if (properties.containsKey("screen.height")) {
                AndroidUtil.J2ME_SCREEN_Y = Integer.parseInt(properties.getProperty("screen.height"));
            } else {
                Log.e("CwaActivity", "j2me game height not found");
            }
            if (properties.containsKey("font.size.small")) {
                AndroidUtil.FONT_SIZE[0] = Integer.parseInt(properties.getProperty("font.size.small"));
            } else {
                Log.e("CwaActivity", "font.small is not found");
            }
            if (properties.containsKey("font.size.medium")) {
                AndroidUtil.FONT_SIZE[1] = Integer.parseInt(properties.getProperty("font.size.medium"));
            } else {
                Log.e("CwaActivity", "font.medium is not found");
            }
            if (properties.containsKey("font.size.large")) {
                AndroidUtil.FONT_SIZE[2] = Integer.parseInt(properties.getProperty("font.size.large"));
            } else {
                Log.e("CwaActivity", "font.large is not found");
            }
            for (Object obj : properties.keySet()) {
                System.setProperty((String) obj, properties.getProperty((String) obj));
            }
            for (int i = 0; i < 10; i++) {
                if (properties.containsKey("key." + i)) {
                    KEY_NAME_AND_CODE.put("NUM_" + i, Integer.valueOf(Integer.parseInt(properties.getProperty("key." + i).trim())));
                }
            }
            for (int i2 = 0; i2 < NAME_KEYS.length; i2++) {
                if (properties.containsKey("key." + NAME_KEYS[i2])) {
                    KEY_NAME_AND_CODE.put(NAME_KEYS[i2], Integer.valueOf(Integer.parseInt(properties.getProperty("key." + NAME_KEYS[i2]).trim())));
                }
            }
            for (int i3 = 0; i3 < SPECIAL_KEYS.length; i3++) {
                if (properties.containsKey("key." + SPECIAL_KEYS[i3])) {
                    KEY_NAME_AND_CODE.put(SPECIAL_KEYS[i3], Integer.valueOf(Integer.parseInt(properties.getProperty("key." + SPECIAL_KEYS[i3]).trim())));
                }
            }
        } catch (Exception e) {
            Log.e("CwaActivity", "read device error: " + e.toString());
        }
    }

    private void initLayout() {
        relativeLayout = new RelativeLayout(this);
        relativeLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
    }

    private void applyImmersiveMode() {
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
            );
        }
    }

    private static final Properties loadProperties() {
        Properties properties = new Properties();
        try {
            properties.load(AndroidUtil.getResourceAsStream("device.properties"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return properties;
    }

    public static void setAd(boolean z) {
        add_Ad = z;
    }

    private void setFullScreen() {
        applyImmersiveMode();
    }

    private void setFullWindow(boolean z) {
        this.isFullWindow = z;
    }

    public View getCanvas() {
        return curCanvas;
    }

    public ConnectivityManager getConnectivityManager() {
        return (ConnectivityManager) getSystemService("connectivity");
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (this.isFullWindow) {
            applyImmersiveMode();
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        initLayout();
        initActivity();
        initDevice(loadProperties());
        this.dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(this.dm);
        int realW = Math.max(this.dm.widthPixels, this.dm.heightPixels);
        int realH = Math.min(this.dm.widthPixels, this.dm.heightPixels);
        AndroidUtil.DM_X = realW;
        AndroidUtil.DM_Y = realH;
        int baseW = AndroidUtil.J2ME_SCREEN_X > 0.0f ? (int) AndroidUtil.J2ME_SCREEN_X : 640;
        int baseH = AndroidUtil.J2ME_SCREEN_Y > 0.0f ? (int) AndroidUtil.J2ME_SCREEN_Y : 360;
        AndroidUtil.BASE_SCREEN_X = baseW;
        int wideW = baseW;
        if (realH > 0 && baseH > 0) {
            wideW = (Math.round(((float) baseH * realW) / realH) + 1) & ~1;
            if (wideW < baseW) {
                wideW = baseW;
            }
        }
        AndroidUtil.FULL_SCREEN_X = wideW;
        AndroidUtil.J2ME_SCREEN_X = wideW;
        AndroidUtil.J2ME_SCREEN_Y = baseH;
        if (this.isFullWindow) {
            setFullScreen();
        }
        if (this.jam.getCurrenMIDlet() == null) {
            this.jam.requestMIDletLauncher();
        }
        if (add_Ad) {
            relativeLayout.addView(this.rl_ad);
        }
        setContentView(Display.getCanvas().getView());
        if (this.isFullWindow) {
            applyImmersiveMode();
        }
        if (Build.VERSION.SDK_INT >= 33) {
            this.backInvokedCallback = new OnBackInvokedCallback() {
                @Override
                public void onBackInvoked() {
                    if (AndroidUtil.showExit) {
                        CwaActivity.this.jam.notifyPaused();
                        CwaActivity.this.showExitDialog();
                    }
                }
            };
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                this.backInvokedCallback
            );
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (AndroidUtil.showExit) {
            this.jam.notifyPaused();
            showExitDialog();
        } else {
            super.onBackPressed();
        }
    }

    @Override // android.app.Activity
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && this.isFullWindow) {
            applyImmersiveMode();
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (Build.VERSION.SDK_INT >= 33 && this.backInvokedCallback != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(this.backInvokedCallback);
            this.backInvokedCallback = null;
        }
        this.jam.notifyDestroyed();
        super.onDestroy();
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onLowMemory() {
        super.onLowMemory();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.jam.notifyPaused();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.isFullWindow) {
            applyImmersiveMode();
        }
        this.jam.notifyResumed();
    }

    public void setCanvas(Canvas canvas) {
        curCanvas = canvas.getView();
    }

    public void setContentView() {
        if (curCanvas != null) {
            getInstance().setContentView(curCanvas);
        } else {
            Log.e("CwaActivity", "current canvas is null");
        }
    }

    public void setLayout(RelativeLayout relativeLayout2) {
        this.rl_ad = relativeLayout2;
    }

    protected void setMIDlet(MIDlet mIDlet) {
        this.jam.setMIDlet(mIDlet);
    }

    public void showExitDialog() {
        new AlertDialog.Builder(this).setMessage("确认要退出游戏吗？").setPositiveButton("是", new DialogInterface.OnClickListener() { // from class: javax.microedition.lcdui.CwaActivity.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (i == -1) {
                    CwaActivity.this.jam.notifyDestroyed();
                    CwaActivity.this.jam.notifyExit();
                }
            }
        }).setNegativeButton("否", new DialogInterface.OnClickListener() { // from class: javax.microedition.lcdui.CwaActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
                CwaActivity.this.jam.notifyResumed();
            }
        }).show();
    }
}
