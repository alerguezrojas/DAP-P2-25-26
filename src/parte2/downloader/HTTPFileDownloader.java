package parte2.downloader;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Downloader HTTPS con cabeceras y follow-redirects. */
public class HTTPFileDownloader {
    public static String downloadFromURL(String link) throws Exception {
        URL url = new URL(link);
        HttpURLConnection.setFollowRedirects(true);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Java)");
        conn.setRequestProperty("Accept", "text/csv, */*");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);

        int code = conn.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK) {
            String msg = "Error HTTP " + code + " (" + conn.getResponseMessage() + ")";
            conn.disconnect();
            throw new RuntimeException(msg);
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = in.readLine()) != null) sb.append(line).append('\n');
        }
        conn.disconnect();
        return sb.toString();
    }
}
