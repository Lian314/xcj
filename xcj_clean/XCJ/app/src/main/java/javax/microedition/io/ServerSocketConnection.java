package javax.microedition.io;

import java.io.IOException;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface ServerSocketConnection extends StreamConnectionNotifier {
    String getLocalAddress() throws IOException;

    int getLocalPort() throws IOException;
}
