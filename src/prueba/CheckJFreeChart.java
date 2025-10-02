package prueba;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

public class CheckJFreeChart {
    public static void main(String[] args) {
        TimeSeries ts = new TimeSeries("Demo");
        ts.add(new Day(1, 1, 2024), 5);
        TimeSeriesCollection ds = new TimeSeriesCollection(ts);
        JFreeChart chart = ChartFactory.createTimeSeriesChart("Demo", "X", "Y", ds);
        System.out.println("OK JFreeChart: " + chart.getTitle().getText());
    }
}
