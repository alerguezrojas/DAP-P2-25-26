package parte2.ui;

import parte2.downloader.HTTPFileDownloader;
import parte2.input.*;
import parte2.chart.*;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

public class MainFrame extends JFrame {

    // ---- Controles superiores ----
    private JComboBox<String> cbDataset;       // 0: CNE | 1: JHU | 2: Genérico
    private JTextField txtUrl;
    private JButton btnDescargar;

    // ---- Config para CSV genérico ----
    private JPanel pnlCsvGeneric;
    private JTextField txtDateKey, txtValueKey, txtCategoryKey;

    // ---- Gráfico ----
    private ChartPanel chartPanel;

    // ---- Controles inferiores ----
    private JComboBox<String> cbRegion;
    private JComboBox<ChartStrategy> cbChartType;
    private JButton btnGraficar;

    // ---- Estado ----
    private FileInputStrategy inputStrategy;
    private String rawData;

    public MainFrame() {
        super("Parte 2 – Multi-dataset (Strategy Entrada + Gráfico)");
        buildUI();
        bindEvents();
        setSize(1120, 740);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        // ---------- fila superior: dataset + url + descargar ----------
        cbDataset = new JComboBox<>(new String[]{
                "COVID-19 (CSV CNE)",
                "COVID-19 mundial (CSV JHU)",
                "CSV genérico (fecha/valor/categoría)"
        });
        txtUrl = new JTextField();
        btnDescargar = new JButton("Descargar");
        presetUrl(); // URL por defecto según dataset

        JPanel topRow = new JPanel(new BorderLayout(6,6));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.add(new JLabel("Dataset:"));
        left.add(cbDataset);
        topRow.add(left, BorderLayout.WEST);
        topRow.add(txtUrl, BorderLayout.CENTER);
        topRow.add(btnDescargar, BorderLayout.EAST);

        // ---------- panel de configuración (solo CSV genérico) ----------
        pnlCsvGeneric = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtDateKey = new JTextField("Date", 10);
        txtValueKey = new JTextField("Confirmed", 10);
        txtCategoryKey = new JTextField("Country", 10);
        pnlCsvGeneric.add(new JLabel("fecha:"));
        pnlCsvGeneric.add(txtDateKey);
        pnlCsvGeneric.add(new JLabel("valor:"));
        pnlCsvGeneric.add(txtValueKey);
        pnlCsvGeneric.add(new JLabel("categoría:"));
        pnlCsvGeneric.add(txtCategoryKey);

        // Apilamos topRow + pnlCsvGeneric en cabecera
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(topRow);
        header.add(pnlCsvGeneric);

        // ---------- centro: gráfico ----------
        chartPanel = new ChartPanel(null);

        // ---------- parte inferior: serie + tipo de gráfico + botón ----------
        cbRegion = new JComboBox<>();
        cbChartType = new JComboBox<>();
        btnGraficar = new JButton("Graficar");

        List<ChartStrategy> chartStrategies = Arrays.asList(
                new LineChartStrategy(),
                new BarChartStrategy()
        );
        for (ChartStrategy cs : chartStrategies) cbChartType.addItem(cs);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("Serie/CCAA/País:"));
        bottom.add(cbRegion);
        bottom.add(new JLabel("Gráfico:"));
        bottom.add(cbChartType);
        bottom.add(btnGraficar);

        // ---------- layout raíz ----------
        setLayout(new BorderLayout(6,6));
        add(header, BorderLayout.NORTH);
        add(chartPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        updateCsvGenericVisibility();
    }

    private void bindEvents() {
        cbDataset.addActionListener(e -> {
            presetUrl();
            updateCsvGenericVisibility();
        });

        btnDescargar.addActionListener(e -> {
            try {
                rawData = HTTPFileDownloader.downloadFromURL(txtUrl.getText().trim());
                inputStrategy = createInputStrategy();   // estrategia según dataset elegido
                inputStrategy.prepare(rawData);

                cbRegion.removeAllItems();
                for (String r : inputStrategy.getRegions()) cbRegion.addItem(r);
                if (cbRegion.getItemCount() > 0) cbRegion.setSelectedIndex(0);

                JOptionPane.showMessageDialog(this, "Datos cargados con éxito.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error al descargar o procesar los datos:\n" + ex.getMessage(),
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

    private void updateCsvGenericVisibility() {
        // solo visible cuando eliges "CSV genérico"
        boolean generic = (cbDataset.getSelectedIndex() == 2);
        pnlCsvGeneric.setVisible(generic);
        revalidate();
        repaint();
    }

    private void presetUrl() {
        int idx = cbDataset.getSelectedIndex();
        if (idx == 0) {
            // COVID – CCAA España (CNE)
            txtUrl.setText("https://cnecovid.isciii.es/covid19/resources/casos_tecnica_ccaa.csv");
        } else if (idx == 1) {
            // COVID mundial (JHU) – países
            txtUrl.setText("https://raw.githubusercontent.com/datasets/covid-19/main/data/countries-aggregated.csv");
        } else {
            // CSV genérico – ejemplo: Anomalías temperatura media global en Celsius del siglo XX
            txtUrl.setText("https://raw.githubusercontent.com/datasets/global-temp/main/data/annual.csv");
            txtDateKey.setText("Year");
            txtValueKey.setText("Mean");
            txtCategoryKey.setText("Source");
        }
    }

    private FileInputStrategy createInputStrategy() {
        int idx = cbDataset.getSelectedIndex();
        if (idx == 0) {
            return new CsvCovidInput();         // CCAA España (CNE)
        } else if (idx == 1) {
            return new CsvJhuCountriesInput();  // Países (JHU)
        } else {
            return new CsvGenericInput(
                    txtDateKey.getText().trim(),
                    txtValueKey.getText().trim(),
                    txtCategoryKey.getText().trim()
            );
        }
    }
}
