package javax.microedition.io;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface Datagram extends DataInput, DataOutput {
    String getAddress();

    byte[] getData();

    int getLength();

    int getOffset();

    void reset();

    void setAddress(String str) throws IOException;

    void setAddress(Datagram datagram);

    void setData(byte[] bArr, int i, int i2);

    void setLength(int i);
}
