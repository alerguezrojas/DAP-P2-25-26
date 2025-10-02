package parte1;

import java.io.BufferedInputStream;
import java.net.URL;

public class HTTPFileDownloader {
    private static final int BUFFER_SIZE = 4096;

    private HTTPFileDownloader() {} // evitar instanciación

    public static String downloadFromURL(String link) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedInputStream in = new BufferedInputStream(new URL(link).openStream())) {
            byte[] buf = new byte[BUFFER_SIZE];
            int n;
            while ((n = in.read(buf)) != -1) {
                sb.append(new String(buf, 0, n));
            }
        }
        return sb.toString();
    }
}
