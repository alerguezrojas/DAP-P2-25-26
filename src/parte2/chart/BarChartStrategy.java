package parte2.chart;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.time.Day;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.TreeMap;

public class BarChartStrategy implements ChartStrategy {
    @Override
    public String getName() {
        return "Barras mensuales";
    }

    @Override
    public JFreeChart createChart(TimeSeriesCollection dataset, String title, String yLabel) {
        DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
        Map<YearMonth, Double> aggregated = new TreeMap<>();

        for (int s = 0; s < dataset.getSeriesCount(); s++) {
            TimeSeries series = dataset.getSeries(s);
            for (int i = 0; i < series.getItemCount(); i++) {
                Day period = (Day) series.getTimePeriod(i);
                Date utilDate = period.getStart();
                LocalDate date = utilDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

                YearMonth ym = YearMonth.from(date);
                double value = series.getValue(i).doubleValue();
                aggregated.put(ym, aggregated.getOrDefault(ym, 0.0) + value);
            }
        }

        aggregated.forEach((ym, val) -> barDataset.addValue(val, yLabel, ym.toString()));

        return ChartFactory.createBarChart(
                title, "Mes", yLabel,
                barDataset, PlotOrientation.VERTICAL, true, true, false
        );
    }

    @Override public String toString() { return getName(); }

}
