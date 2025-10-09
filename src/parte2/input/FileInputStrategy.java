package parte2.input;

import org.jfree.data.time.TimeSeriesCollection;

import java.util.List;

public interface FileInputStrategy {
    void prepare(String rawData);
    List<String> getRegions();
    TimeSeriesCollection getDataForRegion(String regionCode);
    String getYAxisLabel();
    String getName();
}
