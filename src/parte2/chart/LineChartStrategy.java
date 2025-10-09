package parte2.chart;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.TimeSeriesCollection;

public class LineChartStrategy implements ChartStrategy {
    @Override
    public String getName() {
        return "Serie temporal";
    }

    @Override
    public JFreeChart createChart(TimeSeriesCollection dataset, String title, String yLabel) {
        return ChartFactory.createTimeSeriesChart(
                title, "Fecha", yLabel, dataset,
                true, true, false
        );
    }

    @Override public String toString() { return getName(); }

}
