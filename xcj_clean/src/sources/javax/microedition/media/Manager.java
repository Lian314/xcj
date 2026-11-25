package javax.microedition.media;

import java.io.IOException;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class Manager {
    private static boolean islocator = false;
    private static final String[] supportedContentTypes = {"audio/x-wav", "audio/basic", "audio/mpeg", "audio/midi", "audio/x-tone-seq", "audio/amr"};
    private static final String[] supportedProtocols = {"http://", "rtsp://"};

    public static Player createPlayer(String str) throws IOException, MediaException {
        islocator = true;
        String str2 = "";
        if (str.endsWith(".mid") || str.endsWith(".midi")) {
            str2 = "audio/midi";
        } else if (str.endsWith(".wav")) {
            str2 = "audio/x-wav";
        } else if (str.endsWith(".mpeg") || str.endsWith(".mp3")) {
            str2 = "audio/mpeg";
        } else if (str.endsWith(".amr")) {
            str2 = "audio/amr";
        }
        Player player = new Player();
        player.setDatasource(str);
        player.setType(str2);
        return player;
    }

    public static Player createPlayer(String str, String str2) throws IOException, MediaException {
        islocator = false;
        String str3 = "";
        if (str2.indexOf("mid") != -1) {
            str3 = ".mid";
        } else if (str2.indexOf("midi") != -1) {
            str3 = ".midi";
        } else if (str2.indexOf("mpeg") != -1) {
            str3 = ".mp3";
        } else if (str2.indexOf("amr") != -1) {
            str3 = ".amr";
        }
        Player player = new Player();
        if (str.indexOf(47) == 0) {
            player.setDatasource(str.substring(1, str.length()));
        } else {
            player.setDatasource(str);
        }
        player.setType(str3);
        return player;
    }

    public static boolean getIsLocator() {
        return islocator;
    }

    public static String[] getSupportedContentTypes(String str) {
        return supportedContentTypes;
    }

    public static String[] getSupportedProtocols(String str) {
        return supportedProtocols;
    }
}
