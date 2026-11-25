package javax.microedition.io;

import java.io.IOException;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface StreamConnectionNotifier extends Connection {
    StreamConnection acceptAndOpen() throws IOException;
}
