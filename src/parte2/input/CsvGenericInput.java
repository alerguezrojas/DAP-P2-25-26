package parte2.input;

import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Lector CSV genérico configurable:
 *  - dateKey: nombre de la columna fecha (e.g., Date, date, Year...)
 *  - valueKey: nombre de la columna valor numérico (e.g., Confirmed, value, price...)
 *  - categoryKey: nombre de la columna de categoría/serie (opcional; si es null/"" => 1 única serie)
 *
 * Soporta separadores ',', ';' o tab, BOM UTF-8, y varios formatos de fecha:
 *   yyyy-MM-dd, yyyy/MM/dd, dd/MM/yyyy, yyyy-MM.
 */
public class CsvGenericInput implements FileInputStrategy {

    private final String dateKey;
    private final String valueKey;
    private final String categoryKey; // opcional

    private String[] headers;
    private List<String[]> rows;
    private int iDate, iValue, iCat;
    private final Set<String> categories = new TreeSet<>();
    private char sep;

    public CsvGenericInput(String dateKey, String valueKey, String categoryKey) {
        this.dateKey = dateKey;
        this.valueKey = valueKey;
        this.categoryKey = (categoryKey == null || categoryKey.isBlank()) ? null : categoryKey;
    }

    @Override
    public void prepare(String rawData) {
        // Elimina BOM si existiera
        rawData = rawData.replace("\uFEFF", "");
        String[] lines = rawData.replace("\r\n", "\n").split("\n");
        if (lines.length == 0) throw new IllegalArgumentException("CSV vacío");

        sep = autoSep(lines[0]);
        headers = split(lines[0], sep);

        iDate  = find(headers, dateKey);
        iValue = find(headers, valueKey);
        iCat   = (categoryKey == null) ? -1 : find(headers, categoryKey);

        if (iDate < 0 || iValue < 0)
            throw new IllegalStateException("No encuentro columnas '" + dateKey + "' / '" + valueKey + "'");

        rows = new ArrayList<>();
        categories.clear();

        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            String[] r = split(lines[i], sep);
            rows.add(r);
            if (iCat >= 0 && iCat < r.length && !r[iCat].isBlank()) {
                categories.add(r[iCat].trim());
            }
        }
        if (categories.isEmpty()) categories.add("Serie");
    }

    @Override
    public List<String> getRegions() {
        return new ArrayList<>(categories);
    }

    @Override
    public TimeSeriesCollection getDataForRegion(String region) {
        String serieName = (categoryKey == null) ? "Serie" : region;
        TimeSeries ts = new TimeSeries(serieName);

        DateTimeFormatter[] fmts = new DateTimeFormatter[] {
                DateTimeFormatter.ISO_LOCAL_DATE,          // 2020-01-01
                DateTimeFormatter.ofPattern("yyyy/MM/dd"), // 2020/01/01
                DateTimeFormatter.ofPattern("dd/MM/yyyy"), // 01/01/2020
                DateTimeFormatter.ofPattern("yyyy-MM")     // 2020-01 (toma día 1)
        };

        for (String[] r : rows) {
            if (iCat >= 0) {
                if (iCat >= r.length) continue;
                String cat = r[iCat].trim();
                if (!cat.equalsIgnoreCase(region.trim())) continue;
            }

            String dateStr = safe(r, iDate).replace("\"", "").trim();
            LocalDate d = parseDate(dateStr, fmts);
            Double v = parseDouble(safe(r, iValue));
            if (d != null && v != null) {
                try {
                    // ✅ Si el año es anterior a 1900, se omite (no compatible con JFreeChart.Day)
                    if (d.getYear() < 1900) continue;

                    Day day = new Day(d.getDayOfMonth(), d.getMonthValue(), d.getYear());
                    if (ts.getTimePeriods().contains(day)) {
                        ts.update(day, v);
                    } else {
                        ts.add(day, v);
                    }
                } catch (org.jfree.data.general.SeriesException e) {
                    // ya existe el valor → actualizar
                    ts.update(new Day(d.getDayOfMonth(), d.getMonthValue(), d.getYear()), v);
                } catch (Exception ignore) {
                    // si algo raro pasa con la fecha, la saltamos
                }
            }
        }

        return new TimeSeriesCollection(ts);
    }

    @Override public String getYAxisLabel() { return "Valor"; }
    @Override public String getName() { return "CSV genérico (" + valueKey + ")"; }

    // ---------- helpers ----------
    private static String safe(String[] r, int i) { return (i>=0 && i<r.length) ? r[i].trim() : ""; }

    private static LocalDate parseDate(String s, DateTimeFormatter[] fmts) {
        s = s.trim();
        // ✅ Caso especial: sólo contiene el año (p.ej. "1850")
        if (s.matches("\\d{4}")) {
            int year = Integer.parseInt(s);
            return LocalDate.of(year, 1, 1);
        }

        for (DateTimeFormatter f : fmts) {
            try {
                LocalDate d = LocalDate.parse(s, f);
                // Si es formato "yyyy-MM" (sin día), colócalo al 1
                return (f == DateTimeFormatter.ofPattern("yyyy-MM"))
                        ? LocalDate.of(d.getYear(), d.getMonthValue(), 1)
                        : d;
            } catch (DateTimeParseException ignore) {}
        }
        return null;
    }


    private static Double parseDouble(String s) {
        if (s == null || s.isBlank()) return null;
        // normaliza separador decimal
        String n = s.trim().replace(",", ".");
        try { return Double.parseDouble(n); } catch (Exception e) { return null; }
    }

    private static int find(String[] headers, String key) {
        for (int i=0; i<headers.length; i++) {
            String clean = headers[i].trim().replace("\uFEFF", "");
            if (clean.equalsIgnoreCase(key)) return i;
        }
        return -1;
    }

    private static char autoSep(String header) {
        int c = count(header, ','), s = count(header, ';'), t = count(header, '\t');
        if (s >= c && s >= t) return ';';
        if (c >= s && c >= t) return ',';
        return '\t';
    }

    private static int count(String s, char ch) { int k=0; for (char x: s.toCharArray()) if (x==ch) k++; return k; }

    private static String[] split(String line, char sep) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean q = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (q && i+1 < line.length() && line.charAt(i+1) == '"') { cur.append('"'); i++; }
                else q = !q;
            } else if (ch == sep && !q) { out.add(cur.toString().trim()); cur.setLength(0); }
            else cur.append(ch);
        }
        out.add(cur.toString().trim());
        return out.toArray(new String[0]);
    }
}
