package parte2.input;

import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.time.TimeSeriesCollection;

import java.util.*;

/**
 * Parser para: https://datos.canarias.es/api/estadisticas/structural-resources/v1.0/codelists/ISTAC/CL_CNAE_2009/01.001/codes.csv?fields=+description
 * El CSV es una codelista (no temporal). Construimos un dataset CATEGÓRICO:
 * número de códigos por "sección/división". La clave se extrae así:
 *  - Si el código empieza por letra (A..Z) => usamos esa letra como sección.
 *  - En otro caso => usamos los dos primeros dígitos (división '01', '02', ...).
 */
public class CsvIstacCnaeInput implements FileInputStrategy {

    private List<String[]> rows;
    private int idxCode = -1;
    private char sep = ',';

    @Override
    public void prepare(String rawData) {
        // limpia BOM y normaliza saltos de línea
        rawData = rawData.replace("\uFEFF", "");
        String[] lines = rawData.replace("\r\n", "\n").replace('\r','\n').split("\n");
        if (lines.length == 0) throw new IllegalArgumentException("CSV vacío");

        // detecta separador simple
        sep = detectSep(lines[0]);

        String[] headers = split(lines[0], sep);
        idxCode = find(headers, "code");
        if (idxCode < 0) idxCode = find(headers, "Code");
        if (idxCode < 0) throw new IllegalStateException("No encuentro columna 'code' en el CSV ISTAC.");

        rows = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            rows.add(split(lines[i], sep));
        }
    }

    @Override
    public List<String> getRegions() {
        // No hay "regiones" que seleccionar; devolvemos una única opción
        return Collections.singletonList("CNAE 2009");
    }

    @Override
    public TimeSeriesCollection getDataForRegion(String regionCode) {
        // No aplica (dataset categórico)
        return new TimeSeriesCollection();
    }

    @Override
    public String getYAxisLabel() {
        return "Número de códigos";
    }

    @Override
    public String getName() {
        return "CNAE 2009 – distribución de códigos";
    }

    // --- NUEVO: declaramos que es categórico y devolvemos el dataset ---
    @Override
    public boolean isCategorical() { return true; }

    @Override
    public DefaultCategoryDataset getCategoryDataset(String ignored) {
        Map<String,Integer> counts = new TreeMap<>();

        for (String[] r : rows) {
            if (idxCode >= r.length) continue;
            String code = r[idxCode].trim();
            if (code.isEmpty()) continue;

            String bucket = bucketFromCode(code);
            counts.put(bucket, counts.getOrDefault(bucket, 0) + 1);
        }

        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        for (Map.Entry<String,Integer> e : counts.entrySet()) {
            ds.addValue(e.getValue(), "Códigos", e.getKey());
        }
        return ds;
    }

    @Override
    public String getCategoryXAxisLabel() { return "Sección/División"; }

    // ---- helpers ----
    private static String bucketFromCode(String code) {
        char c0 = code.charAt(0);
        if (Character.isLetter(c0)) {
            return String.valueOf(Character.toUpperCase(c0)); // sección A..U
        }
        // si viene con puntos/guiones, nos quedamos con dígitos
        String digits = code.replaceAll("\\D", "");
        if (digits.length() >= 2) return digits.substring(0,2);
        if (digits.length() == 1) return "0" + digits;
        return code;
    }

    private static int find(String[] headers, String key) {
        for (int i = 0; i < headers.length; i++)
            if (headers[i].trim().equalsIgnoreCase(key)) return i;
        return -1;
    }

    private static char detectSep(String header) {
        int c = count(header, ','), s = count(header, ';'), t = count(header, '\t');
        if (s >= c && s >= t) return ';';
        if (c >= s && c >= t) return ',';
        return '\t';
    }

    private static int count(String s, char ch) {
        int k=0; for (char x : s.toCharArray()) if (x==ch) k++; return k;
    }

    private static String[] split(String line, char sep) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean q=false;
        for (int i=0;i<line.length();i++) {
            char ch=line.charAt(i);
            if (ch=='"') {
                if (q && i+1<line.length() && line.charAt(i+1)=='"') { cur.append('"'); i++; }
                else q=!q;
            } else if (ch==sep && !q) { out.add(cur.toString()); cur.setLength(0); }
            else cur.append(ch);
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}
