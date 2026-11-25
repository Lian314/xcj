package javax.microedition.rms;

import java.util.ArrayList;

public class RecordEnumeration {
    private final ArrayList<Integer> ids;
    private int cursor = 0;

    public RecordEnumeration(ArrayList<Integer> ids) {
        this.ids = ids;
    }

    public void destroy() {
    }

    public int nextRecordId() {
        if (this.cursor < this.ids.size()) {
            return this.ids.get(this.cursor++).intValue();
        }
        return 0;
    }

    public void reset() {
        this.cursor = 0;
    }
}
