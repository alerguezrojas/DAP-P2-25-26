package parte2.ui;

import parte2.downloader.HTTPFileDownloader;
import parte2.input.FileInputStrategy;
import parte2.input.CsvCovidInput;
import parte2.chart.ChartStrategy;
import parte2.chart.LineChartStrategy;
import parte2.chart.BarChartStrategy;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

public class MainFrame extends JFrame {

    private JTextField txtUrl;
    private JButton btnDescargar;
    private JComboBox<String> cbRegion;
    private JComboBox<ChartStrategy> cbChartType;
    private JButton btnGraficar;
    private ChartPanel chartPanel;

    private FileInputStrategy inputStrategy;
    private String csv;

    public MainFrame() {
        super("Parte 2 – GUI con Estrategias");
        buildUI();
        bindEvents();
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        txtUrl = new JTextField("https://cnecovid.isciii.es/covid19/resources/casos_tecnica_ccaa.csv");
        btnDescargar = new JButton("Descargar");
        cbRegion = new JComboBox<>();
        cbChartType = new JComboBox<>();
        btnGraficar = new JButton("Graficar");
        chartPanel = new ChartPanel(null);

        // cargar estrategias de gráficos
        List<ChartStrategy> chartStrategies = Arrays.asList(
                new LineChartStrategy(),
                new BarChartStrategy()
        );
        for (ChartStrategy cs : chartStrategies) cbChartType.addItem(cs);

        JPanel north = new JPanel(new BorderLayout(5,5));
        north.add(new JLabel("URL:"), BorderLayout.WEST);
        north.add(txtUrl, BorderLayout.CENTER);
        north.add(btnDescargar, BorderLayout.EAST);

        JPanel south = new JPanel(new FlowLayout());
        south.add(new JLabel("Región:"));
        south.add(cbRegion);
        south.add(new JLabel("Tipo gráfico:"));
        south.add(cbChartType);
        south.add(btnGraficar);

        setLayout(new BorderLayout());
        add(north, BorderLayout.NORTH);
        add(chartPanel, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    private void bindEvents() {
        btnDescargar.addActionListener(e -> {
            try {
                csv = HTTPFileDownloader.downloadFromURL(txtUrl.getText().trim());
                inputStrategy = new CsvCovidInput();
                inputStrategy.prepare(csv);

                cbRegion.removeAllItems();
                for (String r : inputStrategy.getRegions()) cbRegion.addItem(r);
                if (cbRegion.getItemCount() > 0) cbRegion.setSelectedIndex(0);

                JOptionPane.showMessageDialog(this, "Datos cargados con éxito.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                        "Fallo", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnGraficar.addActionListener(e -> {
            if (inputStrategy == null) {
                JOptionPane.showMessageDialog(this, "Descarga primero los datos.");
                return;
            }
            String region = (String) cbRegion.getSelectedItem();
            TimeSeriesCollection ds = inputStrategy.getDataForRegion(region);
            String title = inputStrategy.getName() + " – " + region;

            ChartStrategy chartStrategy = (ChartStrategy) cbChartType.getSelectedItem();
            JFreeChart chart = chartStrategy.createChart(ds, title, inputStrategy.getYAxisLabel());
            chartPanel.setChart(chart);
        });
    }
}
