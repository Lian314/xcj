package javax.microedition.io;

import android.util.Log;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.wireless.messaging.util.AndroidHttpConnection;
import javax.wireless.messaging.util.AndroidMessageConnection;
import javax.wireless.messaging.util.AndroidSocketConnection;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class Connector {
    public static final int READ = 1;
    public static final int READ_WRITE = 3;
    public static final int WRITE = 2;

    public static Connection open(String str) throws IOException {
        return open(str, 3, true);
    }

    public static Connection open(String str, int i) throws IOException {
        return open(str, i, true);
    }

    public static Connection open(String str, int i, boolean z) throws IOException {
        String strTrim = str.trim();
        if (strTrim.startsWith("http://")) {
            return new AndroidHttpConnection(strTrim, i, z);
        }
        if (strTrim.startsWith("sms:")) {
            return new AndroidMessageConnection(strTrim);
        }
        if (strTrim.startsWith("socket://")) {
            return new AndroidSocketConnection(strTrim, i, z);
        }
        if (!strTrim.startsWith("file:")) {
            throw new IOException("Unkown protocol: " + strTrim);
        }
        Log.e("Connector", "not support file:");
        return null;
    }

    public static DataInputStream openDataInputStream(String str) throws IOException {
        return ((InputConnection) open(str)).openDataInputStream();
    }

    public static DataOutputStream openDataOutputStream(String str) throws IOException {
        return ((OutputConnection) open(str)).openDataOutputStream();
    }

    public static InputStream openInputStream(String str) throws IOException {
        return ((InputConnection) open(str)).openInputStream();
    }

    public static OutputStream openOutputStream(String str) throws IOException {
        return ((OutputConnection) open(str)).openOutputStream();
    }
}
