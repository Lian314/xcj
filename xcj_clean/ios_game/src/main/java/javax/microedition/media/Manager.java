package javax.microedition.media;

import java.io.IOException;

public class Manager {
    private static boolean islocator = false;
    private static final String[] supportedContentTypes = {"audio/x-wav", "audio/basic", "audio/mpeg", "audio/midi", "audio/x-tone-seq", "audio/amr"};
    private static final String[] supportedProtocols = {"http://", "rtsp://"};

    public static Player createPlayer(String str) throws IOException, MediaException {
        islocator = true;
        Player player = new Player();
        player.setDatasource(str);
        player.setType("audio/mpeg");
        return player;
    }

    public static Player createPlayer(String str, String str2) throws IOException, MediaException {
        islocator = false;
        Player player = new Player();
        String norm = (str != null && str.startsWith("/")) ? str.substring(1) : str;
        player.setDatasource(norm);
        player.setType(str2 != null ? str2 : "audio/mp3");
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
