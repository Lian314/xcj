package javax.microedition.io;

import java.io.IOException;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface HttpsConnection extends HttpConnection {
    @Override // javax.microedition.io.HttpConnection
    int getPort();

    SecurityInfo getSecurityInfo() throws IOException;
}
