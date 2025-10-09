package parte2.input;

import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CsvCovidInput implements FileInputStrategy {

    private String[] headers;
    private List<String[]> records;
    private int idxRegion, idxFecha, idxCasos;
    private final Set<String> regiones = new TreeSet<>();

    @Override
    public void prepare(String rawData) {
        String[] lines = rawData.replace("\r\n", "\n").split("\n");
        if (lines.length == 0) throw new IllegalArgumentException("CSV vacío");

        char sep = autoSep(lines[0]);
        headers = split(lines[0], sep);
        records = new ArrayList<>();

        idxRegion = find(headers, "ccaa_iso");
        idxFecha  = find(headers, "fecha");
        idxCasos  = find(headers, "num_casos");

        if (idxRegion < 0 || idxFecha < 0 || idxCasos < 0)
            throw new IllegalStateException("No encuentro ccaa_iso/fecha/num_casos en el CSV");

        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            String[] row = split(lines[i], sep);
            if (row.length > Math.max(idxCasos, Math.max(idxRegion, idxFecha))) {
                records.add(row);
                regiones.add(row[idxRegion].trim());
            }
        }
    }

    @Override
    public List<String> getRegions() { return new ArrayList<>(regiones); }

    @Override
    public TimeSeriesCollection getDataForRegion(String regionCode) {
        TimeSeries ts = new TimeSeries("Casos diarios");
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;

        for (String[] row : records) {
            if (!row[idxRegion].trim().equalsIgnoreCase(regionCode)) continue;
            try {
                LocalDate d = LocalDate.parse(row[idxFecha].trim(), fmt);
                double v = Double.parseDouble(row[idxCasos].trim());
                ts.add(new Day(d.getDayOfMonth(), d.getMonthValue(), d.getYear()), v);
            } catch (Exception ignore) { /* fila inválida */ }
        }
        return new TimeSeriesCollection(ts);
    }

    @Override public String getYAxisLabel() { return "Casos diarios"; }
    @Override public String getName() { return "CSV COVID – Casos diarios"; }

    // helpers
    private static int find(String[] headers, String key) {
        for (int i = 0; i < headers.length; i++)
            if (headers[i].trim().equalsIgnoreCase(key)) return i;
        return -1;
    }
    private static String[] split(String line, char sep) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean q = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch=='"') {
                if (q && i+1<line.length() && line.charAt(i+1)=='"') { cur.append('"'); i++; }
                else q = !q;
            } else if (ch == sep && !q) { out.add(cur.toString().trim()); cur.setLength(0); }
            else cur.append(ch);
        }
        out.add(cur.toString().trim());
        return out.toArray(new String[0]);
    }
    private static char autoSep(String header) {
        int c = count(header, ','), s = count(header, ';'), t = count(header, '\t');
        if (s >= c && s >= t) return ';'; if (c >= s && c >= t) return ','; return '\t';
    }
    private static int count(String s, char ch) { int k=0; for (char x: s.toCharArray()) if (x==ch) k++; return k; }
}
