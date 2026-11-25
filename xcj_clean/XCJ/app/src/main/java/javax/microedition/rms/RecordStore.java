package javax.microedition.rms;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import javax.microedition.lcdui.CwaActivity;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class RecordStore {
    public static final int AUTHMODE_ANY = 1;
    public static final int AUTHMODE_PRIVATE = 0;
    private static final long INT_MAX = 2147483647L;
    private SQLiteDatabase db;
    private String table_name;

    private RecordStore() {
    }

    public static void deleteRecordStore(String str) throws RecordStoreException {
        CwaActivity.getContextInstance().deleteDatabase(str);
    }

    public static RecordStore openRecordStore(String str, boolean z) throws RecordStoreException {
        RecordStore recordStore = new RecordStore();
        recordStore.table_name = str;
        recordStore.db = CwaActivity.getContextInstance().openOrCreateDatabase(str, 0, null);
        try {
            recordStore.db.query(str, null, null, null, null, null, null);
        } catch (Exception e) {
            if (!z) {
                if (recordStore.db.isOpen()) {
                    recordStore.db.close();
                }
                throw new RecordStoreException();
            }
            Log.d("RMS", "no table and create table");
            recordStore.db.execSQL("create table " + str + "(_id integer primary key autoincrement,content text not null);");
        }
        return recordStore;
    }

    public int addRecord(byte[] bArr, int i, int i2) throws RecordStoreException {
        byte[] bArr2 = new byte[i2];
        int i3 = i;
        int i4 = 0;
        while (i3 < i2 + i) {
            bArr2[i4] = bArr[i3];
            i3++;
            i4++;
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("content", bArr2);
        return (int) this.db.insert(this.table_name, null, contentValues);
    }

    public void closeRecordStore() throws RecordStoreException {
        if (this.db == null || !this.db.isOpen()) {
            new RecordStoreNotOpenException("RecordStore is not open");
        } else {
            this.db.close();
        }
    }

    public void deleteRecord(int i) throws RecordStoreException {
        this.db.execSQL("delete from " + this.table_name + " where _ID=" + i);
    }

    public RecordEnumeration enumerateRecords(RecordFilter recordFilter, RecordComparator recordComparator, boolean z) throws RecordStoreNotOpenException {
        RecordEnumeration recordEnumeration = new RecordEnumeration();
        Cursor cursorQuery = this.db.query(this.table_name, null, null, null, null, null, null);
        CwaActivity.getInstance().startManagingCursor(cursorQuery);
        recordEnumeration.cursor = cursorQuery;
        recordEnumeration.old_cursor = cursorQuery;
        return recordEnumeration;
    }

    public String getName() throws RecordStoreNotOpenException {
        return this.table_name;
    }

    public int getNextRecordID() throws RecordStoreException {
        Cursor cursorQuery = this.db.query(this.table_name, null, null, null, null, null, null);
        try {
            if (cursorQuery.moveToLast()) {
                return cursorQuery.getInt(0) + 1;
            }
            return -1;
        } finally {
            cursorQuery.close();
        }
    }

    public int getNumRecords() throws RecordStoreNotOpenException {
        Cursor cursorQuery = this.db.query(this.table_name, null, null, null, null, null, null);
        try {
            return cursorQuery.getCount();
        } finally {
            cursorQuery.close();
        }
    }

    public int getRecord(int i, byte[] bArr, int i2) throws RecordStoreException {
        Cursor cursorQuery = this.db.query(this.table_name, null, "_id=" + i, null, null, null, null);
        try {
            if (!cursorQuery.moveToNext()) {
                return -1;
            }
            byte[] blob = cursorQuery.getBlob(1);
            if (blob == null) {
                return -1;
            }
            int i3 = i2;
            int i4 = 0;
            while (i3 < blob.length) {
                bArr[i4] = blob[i3];
                i3++;
                i4++;
            }
            return i;
        } finally {
            cursorQuery.close();
        }
    }

    public byte[] getRecord(int i) throws RecordStoreException {
        Cursor cursorQuery = this.db.query(this.table_name, null, "_id=" + i, null, null, null, null);
        try {
            if (cursorQuery.moveToNext()) {
                return cursorQuery.getBlob(1);
            }
            return null;
        } finally {
            cursorQuery.close();
        }
    }

    public int getRecordSize(int i) throws RecordStoreException {
        Cursor cursorQuery = this.db.query(this.table_name, null, "_id=" + i, null, null, null, null);
        try {
            if (cursorQuery.moveToNext()) {
                return cursorQuery.getBlob(1).length;
            }
            return -1;
        } finally {
            cursorQuery.close();
        }
    }

    public int getSizeAvailable() throws RecordStoreNotOpenException {
        long maximumSize = this.db.getMaximumSize();
        if (maximumSize > 2147483647L) {
            return Integer.MAX_VALUE;
        }
        return (int) maximumSize;
    }

    public void setRecord(int i, byte[] bArr, int i2, int i3) throws RecordStoreException {
        if (getRecord(i) == null) {
            throw new InvalidRecordIDException("recordId is invalid");
        }
        byte[] bArr2 = new byte[i3];
        int i4 = i2;
        int i5 = 0;
        while (i4 < i3 + i2) {
            bArr2[i5] = bArr[i4];
            i4++;
            i5++;
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("content", bArr2);
        this.db.update(this.table_name, contentValues, " _ID=" + i, null);
    }
}
