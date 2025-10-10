package parte2.chart;

import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.time.TimeSeriesCollection;

public interface ChartStrategy {
    String getName();

    // Compatibilidad declarativa
    default boolean supportsTimeSeries() { return true; }
    default boolean supportsCategories() { return false; }

    // Serie temporal (lo usan LineChartStrategy y BarChartStrategy)
    default JFreeChart createChart(TimeSeriesCollection dataset, String title, String yLabel) {
        throw new UnsupportedOperationException("Esta estrategia no soporta series temporales.");
    }

    // Categórico (lo usa la nueva CategoryBarChartStrategy)
    default JFreeChart createChart(DefaultCategoryDataset dataset, String title, String xLabel, String yLabel) {
        throw new UnsupportedOperationException("Esta estrategia no soporta datasets categóricos.");
    }



}
