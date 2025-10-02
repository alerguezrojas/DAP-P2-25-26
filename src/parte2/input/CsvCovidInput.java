package parte2.input;

import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class CsvCovidInput implements FileInputStrategy {

    private String[] headers;
    private List<String[]> records;
    private int idxRegion, idxFecha, idxCasos;
    private Set<String> regiones = new TreeSet<>();

    @Override
    public void prepare(String rawData) {
        String[] lines = rawData.replace("\r\n","\n").replace('\r','\n').split("\n");
        headers = split(lines[0]);
        records = new ArrayList<>();

        idxRegion = find(headers, "ccaa_iso");
        idxFecha  = find(headers, "fecha");
        idxCasos  = find(headers, "num_casos");

        for (int i = 1; i < lines.length; i++) {
            String[] row = split(lines[i]);
            if (row.length > Math.max(idxCasos, Math.max(idxRegion, idxFecha))) {
                records.add(row);
                regiones.add(row[idxRegion]);
            }
        }
    }

    @Override
    public List<String> getRegions() {
        return new ArrayList<>(regiones);
    }

    @Override
    public TimeSeriesCollection getDataForRegion(String regionCode) {
        TimeSeries ts = new TimeSeries("Casos diarios");
        for (String[] row : records) {
            if (!row[idxRegion].equalsIgnoreCase(regionCode)) continue;
            LocalDate d = parseDate(row[idxFecha]);
            Double v = parseNumber(row[idxCasos]);
            if (d != null && v != null) {
                ts.add(new Day(d.getDayOfMonth(), d.getMonthValue(), d.getYear()), v);
            }
        }
        return new TimeSeriesCollection(ts);
    }

    @Override
    public String getYAxisLabel() {
        return "Casos diarios";
    }

    @Override
    public String getName() {
        return "CSV COVID – Casos diarios";
    }

    // --- helpers ---
    private static String[] split(String line) {
        return line.split(",", -1);
    }

    private static int find(String[] headers, String candidate) {
        for (int i = 0; i < headers.length; i++)
            if (headers[i].equalsIgnoreCase(candidate)) return i;
        return -1;
    }

    private static LocalDate parseDate(String s) {
        try { return LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE); }
        catch (DateTimeParseException e) { return null; }
    }

    private static Double parseNumber(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return null; }
    }
}