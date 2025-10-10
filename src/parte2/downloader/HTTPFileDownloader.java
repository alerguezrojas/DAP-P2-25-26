package parte2.downloader;

import javax.net.ssl.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.cert.X509Certificate;

/**
 * Versión robusta del downloader que:
 * - Sigue redirecciones (HTTP 3xx)
 * - Acepta todos los certificados SSL (solo para prácticas académicas)
 * - Devuelve el contenido como texto UTF-8
 */
public class HTTPFileDownloader {

    static {
        // ⚠️ Ignora verificación SSL (solo desarrollo)
        try {
            TrustManager[] trustAll = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkClientTrusted(X509Certificate[] c, String a) {}
                        public void checkServerTrusted(X509Certificate[] c, String a) {}
                    }
            };
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAll, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((h, s) -> true);
        } catch (Exception ignored) {}
    }

    public static String downloadFromURL(String link) throws Exception {
        return downloadFollowingRedirects(link, 5); // hasta 5 redirecciones
    }

    private static String downloadFollowingRedirects(String link, int maxRedirects) throws Exception {
        if (maxRedirects <= 0)
            throw new RuntimeException("Demasiadas redirecciones.");

        URL url = new URL(link);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(false); // control manual
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Java)");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);

        int code = conn.getResponseCode();

        // Si hay redirección (302, 301, 307...)
        if (code >= 300 && code < 400) {
            String newLocation = conn.getHeaderField("Location");
            conn.disconnect();
            if (newLocation == null)
                throw new RuntimeException("Redirección sin Location");
            return downloadFollowingRedirects(newLocation, maxRedirects - 1);
        }

        if (code != HttpURLConnection.HTTP_OK)
            throw new RuntimeException("Error HTTP " + code + " (" + conn.getResponseMessage() + ")");

        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = in.readLine()) != null)
                sb.append(line).append('\n');
        }
        conn.disconnect();
        return sb.toString();
    }
}
