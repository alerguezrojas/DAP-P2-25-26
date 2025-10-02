package parte1;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.TimeSeriesCollection;

public class ChartBuilder {

    public JFreeChart buildTimeSeriesChart(TimeSeriesCollection dataset, String regionIso) {
        return ChartFactory.createTimeSeriesChart(
                "COVID-19 – Casos diarios (" + regionIso + ")",
                "Fecha",
                "Casos diarios",
                dataset,
                true, true, false
        );
    }
}