package javax.microedition.rms;

import com.ios.JsBridge;
import java.util.ArrayList;
import java.util.HashMap;

public class RecordStore {
    public static final int AUTHMODE_ANY = 1;
    public static final int AUTHMODE_PRIVATE = 0;

    private static final char[] B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray();
    private static final HashMap<String, RecordStore> openStores = new HashMap<>();

    private String storeName;
    private final ArrayList<byte[]> records = new ArrayList<>();

    private RecordStore(String name) {
        this.storeName = name;
    }

    private static String encodeBase64(byte[] data) {
        if (data == null || data.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(((data.length + 2) / 3) * 4);
        for (int i = 0; i < data.length; i += 3) {
            int b0 = data[i] & 0xFF;
            int b1 = (i + 1 < data.length) ? (data[i + 1] & 0xFF) : 0;
            int b2 = (i + 2 < data.length) ? (data[i + 2] & 0xFF) : 0;
            int triple = (b0 << 16) | (b1 << 8) | b2;
            sb.append(B64[(triple >> 18) & 0x3F]);
            sb.append(B64[(triple >> 12) & 0x3F]);
            sb.append(i + 1 < data.length ? B64[(triple >> 6) & 0x3F] : '=');
            sb.append(i + 2 < data.length ? B64[triple & 0x3F] : '=');
        }
        return sb.toString();
    }

    private static int b64Val(char c) {
        if (c >= 'A' && c <= 'Z') return c - 'A';
        if (c >= 'a' && c <= 'z') return c - 'a' + 26;
        if (c >= '0' && c <= '9') return c - '0' + 52;
        if (c == '+') return 62;
        if (c == '/') return 63;
        return -1;
    }

    private static byte[] decodeBase64(String s) {
        if (s == null || s.length() == 0) {
            return new byte[0];
        }
        int len = s.length();
        int pad = 0;
        if (len >= 1 && s.charAt(len - 1) == '=') pad++;
        if (len >= 2 && s.charAt(len - 2) == '=') pad++;
        byte[] out = new byte[((len / 4) * 3) - pad];
        int outIdx = 0;
        for (int i = 0; i + 3 < len; i += 4) {
            int v0 = b64Val(s.charAt(i));
            int v1 = b64Val(s.charAt(i + 1));
            int v2 = s.charAt(i + 2) == '=' ? 0 : b64Val(s.charAt(i + 2));
            int v3 = s.charAt(i + 3) == '=' ? 0 : b64Val(s.charAt(i + 3));
            if (v0 < 0 || v1 < 0 || v2 < 0 || v3 < 0) break;
            int triple = (v0 << 18) | (v1 << 12) | (v2 << 6) | v3;
            if (outIdx < out.length) out[outIdx++] = (byte) ((triple >> 16) & 0xFF);
            if (outIdx < out.length) out[outIdx++] = (byte) ((triple >> 8) & 0xFF);
            if (outIdx < out.length) out[outIdx++] = (byte) (triple & 0xFF);
        }
        return out;
    }

    private void loadFromStorage() {
        this.records.clear();
        String raw = JsBridge.rmsLoadStoreJson(this.storeName);
        if (raw == null || !raw.startsWith("XCJRMS:")) {
            return;
        }
        String body = raw.substring(7);
        if (body.length() == 0) {
            return;
        }
        int start = 0;
        for (int i = 0; i <= body.length(); i++) {
            if (i == body.length() || body.charAt(i) == '|') {
                String token = body.substring(start, i);
                if (token.equals("NULL")) {
                    this.records.add(null);
                } else {
                    this.records.add(decodeBase64(token));
                }
                start = i + 1;
            }
        }
    }

    private void saveToStorage() {
        StringBuilder sb = new StringBuilder("XCJRMS:");
        for (int i = 0; i < this.records.size(); i++) {
            if (i > 0) {
                sb.append('|');
            }
            byte[] rec = this.records.get(i);
            if (rec == null) {
                sb.append("NULL");
            } else {
                sb.append(encodeBase64(rec));
            }
        }
        JsBridge.rmsSaveStoreJson(this.storeName, sb.toString());
    }

    public static void deleteRecordStore(String name) throws RecordStoreException {
        openStores.remove(name);
        JsBridge.rmsDeleteStore(name);
    }

    public static RecordStore openRecordStore(String name, boolean createIfNecessary) throws RecordStoreException {
        RecordStore rs = openStores.get(name);
        if (rs == null) {
            String raw = JsBridge.rmsLoadStoreJson(name);
            if (raw == null && !createIfNecessary) {
                throw new RecordStoreNotFoundException(name);
            }
            rs = new RecordStore(name);
            rs.loadFromStorage();
            openStores.put(name, rs);
        }
        return rs;
    }

    public int addRecord(byte[] data, int offset, int numBytes) throws RecordStoreException {
        byte[] copy = new byte[numBytes];
        if (numBytes > 0 && data != null) {
            System.arraycopy(data, offset, copy, 0, numBytes);
        }
        this.records.add(copy);
        saveToStorage();
        return this.records.size();
    }

    public void closeRecordStore() throws RecordStoreException {
    }

    public void deleteRecord(int recordId) throws RecordStoreException {
        int idx = recordId - 1;
        if (idx < 0 || idx >= this.records.size()) {
            throw new InvalidRecordIDException();
        }
        this.records.set(idx, null);
        saveToStorage();
    }

    public RecordEnumeration enumerateRecords(RecordFilter filter, RecordComparator comparator, boolean keepUpdated) throws RecordStoreNotOpenException {
        ArrayList<Integer> ids = new ArrayList<>();
        for (int i = 0; i < this.records.size(); i++) {
            if (this.records.get(i) != null) {
                ids.add(Integer.valueOf(i + 1));
            }
        }
        return new RecordEnumeration(ids);
    }

    public String getName() throws RecordStoreNotOpenException {
        return this.storeName;
    }

    public int getNextRecordID() throws RecordStoreException {
        return this.records.size() + 1;
    }

    public int getNumRecords() throws RecordStoreNotOpenException {
        int count = 0;
        for (int i = 0; i < this.records.size(); i++) {
            if (this.records.get(i) != null) {
                count++;
            }
        }
        return count;
    }

    public int getRecord(int recordId, byte[] buffer, int offset) throws RecordStoreException {
        byte[] data = getRecord(recordId);
        if (data == null) {
            return -1;
        }
        System.arraycopy(data, 0, buffer, offset, data.length);
        return data.length;
    }

    public byte[] getRecord(int recordId) throws RecordStoreException {
        int idx = recordId - 1;
        if (idx < 0 || idx >= this.records.size()) {
            return null;
        }
        byte[] rec = this.records.get(idx);
        if (rec == null) {
            return null;
        }
        byte[] copy = new byte[rec.length];
        System.arraycopy(rec, 0, copy, 0, rec.length);
        return copy;
    }

    public int getRecordSize(int recordId) throws RecordStoreException {
        byte[] rec = getRecord(recordId);
        return rec != null ? rec.length : -1;
    }

    public int getSizeAvailable() throws RecordStoreNotOpenException {
        return Integer.MAX_VALUE;
    }

    public void setRecord(int recordId, byte[] data, int offset, int numBytes) throws RecordStoreException {
        int idx = recordId - 1;
        if (idx < 0 || idx >= this.records.size() || this.records.get(idx) == null) {
            throw new InvalidRecordIDException("recordId is invalid");
        }
        byte[] copy = new byte[numBytes];
        if (numBytes > 0 && data != null) {
            System.arraycopy(data, offset, copy, 0, numBytes);
        }
        this.records.set(idx, copy);
        saveToStorage();
    }
}
