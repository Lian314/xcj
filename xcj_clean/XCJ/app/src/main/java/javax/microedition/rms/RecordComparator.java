package javax.microedition.rms;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface RecordComparator {
    public static final int EQUIVALENT = 0;
    public static final int FOLLOWS = 1;
    public static final int PRECEDES = -1;

    int compare(byte[] bArr, byte[] bArr2);
}
