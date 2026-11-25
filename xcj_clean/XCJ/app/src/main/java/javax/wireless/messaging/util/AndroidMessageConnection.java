package javax.wireless.messaging.util;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsMessage;
import android.util.Log;
import java.io.IOException;
import javax.microedition.midlet.MIDletManager;
import javax.wireless.messaging.Message;
import javax.wireless.messaging.MessageConnection;
import javax.wireless.messaging.MessageListener;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class AndroidMessageConnection extends BroadcastReceiver implements MessageConnection, SMSReceiverListener {
    private static final String LOG_TAG = "AndroidMessageConnection";
    private static final int NOT_SENT = 0;
    private static final int SENT_FAIL = 2;
    private static final int SENT_OK = 1;
    private String address;
    private MessageListener ml;
    private PendingIntent sendPending;
    private int send_state = 0;
    private SmsMessage smsMessage;

    public AndroidMessageConnection(String str) {
        MIDletManager.getInstance().setSmsReceiveListener(this);
        this.address = str;
    }

    private void sendBinaryMsg(String str, short s, byte[] bArr, PendingIntent pendingIntent) {
        this.send_state = 1;
        Log.d("AndroidMessageConnection", "offline stub: skip binary SMS to " + str);
    }

    private void sendTextMsg(String str, String str2, PendingIntent pendingIntent) {
        this.send_state = 1;
        Log.d("AndroidMessageConnection", "offline stub: skip text SMS to " + str);
    }

    @Override // javax.microedition.io.Connection
    public void close() throws IOException {
    }

    @Override // javax.wireless.messaging.MessageConnection
    public Message newMessage(String str) {
        return newMessage(str, null);
    }

    @Override // javax.wireless.messaging.MessageConnection
    public Message newMessage(String str, String str2) {
        Message androidBinaryMessage;
        if (str.equals("text")) {
            androidBinaryMessage = new AndroidTextMessage();
        } else {
            if (!str.equals("binary")) {
                throw new IllegalArgumentException(str);
            }
            androidBinaryMessage = new AndroidBinaryMessage();
        }
        if (str2 != null) {
            androidBinaryMessage.setAddress(str2);
        }
        if (this.address != null) {
            androidBinaryMessage.setAddress(this.address);
        }
        return androidBinaryMessage;
    }

    @Override // javax.wireless.messaging.MessageConnection
    public int numberOfSegments(Message message) {
        return 1;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("SMS_SENT")) {
            if (getResultCode() == -1) {
                this.send_state = 1;
            } else {
                this.send_state = 2;
            }
        }
    }

    @Override // javax.wireless.messaging.MessageConnection
    public Message receive() throws IOException {
        if (this.smsMessage == null) {
            return null;
        }
        AndroidTextMessage androidTextMessage = new AndroidTextMessage();
        androidTextMessage.setAddress(this.smsMessage.getDisplayOriginatingAddress());
        androidTextMessage.setPayloadText(this.smsMessage.getDisplayMessageBody());
        return androidTextMessage;
    }

    @Override // javax.wireless.messaging.util.SMSReceiverListener
    public void recv(SmsMessage smsMessage) {
        if (this.ml != null) {
            this.ml.notifyIncomingMessage(this);
        }
        this.smsMessage = smsMessage;
    }

    @Override // javax.wireless.messaging.MessageConnection
    public void send(Message message) throws IOException {
        this.send_state = 1;
    }

    @Override // javax.wireless.messaging.MessageConnection
    public void setMessageListener(MessageListener messageListener) throws IOException {
        this.ml = messageListener;
    }
}
