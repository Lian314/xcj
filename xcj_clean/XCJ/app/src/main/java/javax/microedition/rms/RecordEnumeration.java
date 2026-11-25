package javax.microedition.rms;

import android.database.Cursor;
import javax.microedition.lcdui.CwaActivity;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class RecordEnumeration {
    public Cursor cursor = null;
    public Cursor old_cursor = null;

    public void checkDestroy() {
        if (this.cursor == null) {
            throw new IllegalStateException("");
        }
    }

    public void destroy() {
        checkDestroy();
        this.cursor = null;
    }

    public int nextRecordId() {
        CwaActivity.getInstance().startManagingCursor(this.cursor);
        if (this.cursor.moveToNext()) {
            return this.cursor.getInt(0) + 1;
        }
        return 0;
    }

    public void reset() {
        CwaActivity.getInstance().startManagingCursor(this.cursor);
        CwaActivity.getInstance().startManagingCursor(this.old_cursor);
        checkDestroy();
        if (this.old_cursor == null) {
            throw new IllegalStateException();
        }
        this.cursor = this.old_cursor;
    }
}
