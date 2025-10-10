package parte2.input;

import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.time.TimeSeriesCollection;

import java.util.List;

public interface FileInputStrategy {
    void prepare(String rawData);
    List<String> getRegions();
    TimeSeriesCollection getDataForRegion(String regionCode);
    String getYAxisLabel();
    String getName();

    // --- NUEVO: soporte opcional para datasets categóricos ---
    default boolean isCategorical() { return false; }

    /** Si es categórico, devolver el dataset para la "región" seleccionada (o ignorarla si no aplica). */
    default DefaultCategoryDataset getCategoryDataset(String key) { return null; }

    /** Etiqueta del eje X para el caso categórico. */
    default String getCategoryXAxisLabel() { return "Categoría"; }
}
