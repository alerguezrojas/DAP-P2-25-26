package parte2.input;

import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Lector específico para:
 * https://raw.githubusercontent.com/datasets/covid-19/main/data/countries-aggregated.csv
 * Columnas: Date,Country,Confirmed,Recovered,Deaths
 */
public class CsvJhuCountriesInput implements FileInputStrategy {

    private String[] headers;
    private List<String[]> rows;
    private int iDate, iCountry, iConfirmed;
    private final Set<String> countries = new TreeSet<>();
    private char sep;

    @Override
    public void prepare(String rawData) {
        // quita BOM si existiera
        rawData = rawData.replace("\uFEFF", "");
        String[] lines = rawData.replace("\r\n","\n").split("\n");
        if (lines.length == 0) throw new IllegalArgumentException("CSV vacío");

        sep = autoSep(lines[0]);
        headers = split(lines[0], sep);

        iDate      = find(headers, "Date");
        iCountry   = find(headers, "Country");
        iConfirmed = find(headers, "Confirmed");
        if (iDate < 0 || iCountry < 0 || iConfirmed < 0)
            throw new IllegalStateException("No encuentro Date/Country/Confirmed en el CSV");

        rows = new ArrayList<>();
        countries.clear();

        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            String[] r = split(lines[i], sep);
            rows.add(r);
            if (iCountry < r.length && !r[iCountry].isBlank()) {
                countries.add(r[iCountry].trim());
            }
        }
    }

    @Override
    public List<String> getRegions() {
        return new ArrayList<>(countries);
    }

    @Override
    public TimeSeriesCollection getDataForRegion(String country) {
        TimeSeries ts = new TimeSeries("Confirmed");

        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (String[] r : rows) {
            if (iCountry >= r.length || !r[iCountry].trim().equalsIgnoreCase(country)) continue;
            try {
                LocalDate d = LocalDate.parse(r[iDate].trim(), fmt);
                double v = Double.parseDouble(r[iConfirmed].trim());
                Day day = new Day(d.getDayOfMonth(), d.getMonthValue(), d.getYear());
                if (ts.getTimePeriods().contains(day)) ts.update(day, v); else ts.add(day, v);
            } catch (Exception ignore) { /* fila inválida */ }
        }
        return new TimeSeriesCollection(ts);
    }

    @Override public String getYAxisLabel() { return "Casos confirmados"; }
    @Override public String getName() { return "COVID mundial (JHU) – Confirmed"; }

    // Helpers (copiados de tus CSV)
    private static int find(String[] headers, String key) {
        for (int i = 0; i < headers.length; i++)
            if (headers[i].trim().equalsIgnoreCase(key)) return i;
        return -1;
    }
    private static char autoSep(String header) {
        int c=count(header,','), s=count(header,';'), t=count(header,'\t');
        if (s>=c && s>=t) return ';'; if (c>=s && c>=t) return ','; return '\t';
    }
    private static int count(String s,char ch){int k=0; for(char x: s.toCharArray()) if(x==ch) k++; return k;}
    private static String[] split(String line, char sep) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean q=false;
        for (int i=0;i<line.length();i++){
            char ch=line.charAt(i);
            if (ch=='"') { if (q && i+1<line.length() && line.charAt(i+1)=='"'){cur.append('"'); i++;} else q=!q; }
            else if (ch==sep && !q){ out.add(cur.toString().trim()); cur.setLength(0); }
            else cur.append(ch);
        }
        out.add(cur.toString().trim());
        return out.toArray(new String[0]);
    }
}
