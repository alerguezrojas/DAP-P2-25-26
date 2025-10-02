package parte1;

import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class CovidCsvParser {

    public TimeSeriesCollection parseCsv(String csv, String regionIso) {
        String[] lines = csv.replace("\r\n", "\n").replace('\r', '\n').split("\n");
        if (lines.length < 2) throw new IllegalArgumentException("CSV vacío");

        String[] headers = splitCsvLine(lines[0]);
        int iRegion = findCol(headers, "ccaa_iso");
        int iFecha  = findCol(headers, "fecha");
        int iCasos  = findCol(headers, "num_casos");

        if (iRegion < 0 || iFecha < 0 || iCasos < 0)
            throw new IllegalStateException("No encuentro columnas ccaa/fecha/num_casos");

        TimeSeries ts = new TimeSeries("Casos diarios");
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            String[] row = splitCsvLine(line);
            if (row.length <= Math.max(iCasos, Math.max(iFecha, iRegion))) continue;
            if (!row[iRegion].equalsIgnoreCase(regionIso)) continue;

            LocalDate date = parseDate(row[iFecha]);
            Double value = parseNumber(row[iCasos]);
            if (date != null && value != null) {
                ts.add(new Day(date.getDayOfMonth(), date.getMonthValue(), date.getYear()), value);
            }
        }
        return new TimeSeriesCollection(ts);
    }

    private static String[] splitCsvLine(String line) {
        char sep = line.contains(";") && !line.contains(",") ? ';' : ',';
        StringBuilder cell = new StringBuilder();
        java.util.List<String> out = new java.util.ArrayList<>();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cell.append('"'); i++;
                } else inQuotes = !inQuotes;
            } else if (ch == sep && !inQuotes) {
                out.add(cell.toString().trim()); cell.setLength(0);
            } else {
                cell.append(ch);
            }
        }
        out.add(cell.toString().trim());
        return out.toArray(new String[0]);
    }

    private static int findCol(String[] headers, String... candidates) {
        for (int i = 0; i < headers.length; i++) {
            String h = headers[i].trim().toLowerCase();
            for (String c : candidates)
                if (h.equals(c.toLowerCase())) return i;
        }
        return -1;
    }

    private static LocalDate parseDate(String s) {
        String[] fmts = {"yyyy-MM-dd", "dd/MM/yyyy", "yyyy/MM/dd"};
        for (String f : fmts) {
            try { return LocalDate.parse(s.trim(), DateTimeFormatter.ofPattern(f)); }
            catch (DateTimeParseException ignore) {}
        }
        return null;
    }

    private static Double parseNumber(String s) {
        if (s == null || s.isBlank()) return null;
        String norm = s.replace(".", "").replace(",", ".");
        try { return Double.parseDouble(norm); } catch (NumberFormatException e) { return null; }
    }
}