package parte2.chart;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

public class CategoryBarChartStrategy implements ChartStrategy {

    @Override
    public String getName() { return "Barras por categoría"; }

    @Override
    public boolean supportsTimeSeries() { return false; }

    @Override
    public boolean supportsCategories() { return true; }

    @Override
    public JFreeChart createChart(DefaultCategoryDataset dataset, String title, String xLabel, String yLabel) {
        return ChartFactory.createBarChart(
                title, xLabel, yLabel,
                dataset, PlotOrientation.VERTICAL, true, true, false
        );
    }
}
