package javax.wireless.messaging;

import java.io.IOException;
import javax.microedition.io.Connection;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public interface MessageConnection extends Connection {
    public static final String BINARY_MESSAGE = "binary";
    public static final String TEXT_MESSAGE = "text";

    Message newMessage(String str);

    Message newMessage(String str, String str2);

    int numberOfSegments(Message message);

    Message receive() throws IOException;

    void send(Message message) throws IOException;

    void setMessageListener(MessageListener messageListener) throws IOException;
}
