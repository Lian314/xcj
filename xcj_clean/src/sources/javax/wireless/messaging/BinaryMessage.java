package javax.wireless.messaging;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface BinaryMessage extends Message {
    byte[] getPayloadData();

    void setPayloadData(byte[] bArr);
}
