package javax.microedition.rms;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface RecordListener {
    void recordAdded(RecordStore recordStore, int i);

    void recordChanged(RecordStore recordStore, int i);

    void recordDeleted(RecordStore recordStore, int i);
}
