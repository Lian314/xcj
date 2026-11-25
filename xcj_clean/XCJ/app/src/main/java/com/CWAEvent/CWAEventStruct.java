package com.CWAEvent;

import java.io.DataInputStream;
import java.io.IOException;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class CWAEventStruct {
    public short[] _para;
    public short _type;
    public String[] _words;

    public short[] getPara() {
        return this._para;
    }

    public short getType() {
        return this._type;
    }

    public void init(DataInputStream dataInputStream, String[] strArr) throws IOException {
        try {
            this._type = dataInputStream.readShort();
            byte b = dataInputStream.readByte();
            int i = dataInputStream.readByte();
            this._para = new short[i];
            for (int i2 = 0; i2 < i; i2++) {
                this._para[i2] = dataInputStream.readShort();
            }
            if (strArr != null) {
                this._words = new String[b - i];
                for (int i3 = 0; i3 < this._words.length; i3++) {
                    this._words[i3] = strArr[dataInputStream.readShort()];
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void release() {
        if (this._para != null) {
            this._para = null;
        }
        if (this._words != null) {
            this._words = null;
        }
    }
}
