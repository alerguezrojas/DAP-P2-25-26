package parte1;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.*;
import java.awt.*;

public class MainParte1 {

    private static final String CSV_URL =
            "https://cnecovid.isciii.es/covid19/resources/casos_tecnica_ccaa.csv";
    private static final String REGION = "CN"; // Canarias

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Descargar
                String csv = HTTPFileDownloader.downloadFromURL(CSV_URL);

                // Parsear
                CovidCsvParser parser = new CovidCsvParser();
                var dataset = parser.parseCsv(csv, REGION);

                // Crear gráfico
                ChartBuilder chartBuilder = new ChartBuilder();
                JFreeChart chart = chartBuilder.buildTimeSeriesChart(dataset, REGION);

                // Mostrar GUI simple
                JFrame frame = new JFrame("Parte 1 – Gráfico");
                frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
                frame.setLayout(new BorderLayout());
                frame.add(new ChartPanel(chart), BorderLayout.CENTER);
                frame.setSize(1000, 600);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(),
                        "Fallo", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}