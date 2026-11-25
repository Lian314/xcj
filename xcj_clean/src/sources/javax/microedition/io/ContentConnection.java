package javax.microedition.io;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface ContentConnection extends StreamConnection {
    String getEncoding();

    long getLength();

    String getType();
}
