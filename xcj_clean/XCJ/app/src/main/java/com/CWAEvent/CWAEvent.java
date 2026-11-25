package com.CWAEvent;

import java.io.DataInputStream;
import java.io.IOException;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class CWAEvent {
    public int _eid;
    public CWAEventStruct[] eventItem;

    public void init(DataInputStream dataInputStream, int i, String[] strArr) throws IOException {
        this._eid = i;
        int i2 = dataInputStream.readShort();
        this.eventItem = new CWAEventStruct[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            this.eventItem[i3] = new CWAEventStruct();
            this.eventItem[i3].init(dataInputStream, strArr);
        }
    }

    public void release() {
        if (this.eventItem != null) {
            for (int i = 0; i < this.eventItem.length; i++) {
                this.eventItem[i].release();
                this.eventItem[i] = null;
            }
            this.eventItem = null;
        }
        this._eid = 0;
    }
}
