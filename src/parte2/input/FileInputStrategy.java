package parte2.input;

import org.jfree.data.time.TimeSeriesCollection;

import java.util.List;

public interface FileInputStrategy {
    void prepare(String rawData);                // carga datos brutos
    List<String> getRegions();                   // lista de CCAA
    TimeSeriesCollection getDataForRegion(String regionCode); // datos en formato para JFreeChart
    String getYAxisLabel();
    String getName();
}