package parte2.chart;

import org.jfree.chart.JFreeChart;
import org.jfree.data.time.TimeSeriesCollection;

public interface ChartStrategy {
    String getName();
    JFreeChart createChart(TimeSeriesCollection dataset, String title, String yLabel);
}
