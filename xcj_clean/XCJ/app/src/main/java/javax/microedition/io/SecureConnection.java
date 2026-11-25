package javax.microedition.io;

import java.io.IOException;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface SecureConnection extends SocketConnection {
    SecurityInfo getSecurityInfo() throws IOException;
}
