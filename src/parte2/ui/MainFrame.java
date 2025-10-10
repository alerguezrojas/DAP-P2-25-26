package parte2.ui;

import parte2.downloader.HTTPFileDownloader;
import parte2.input.*;
import parte2.chart.*;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private JComboBox<String> cbDataset;
    private JTextField txtUrl;
    private JButton btnDescargar;

    // Config genérico (solo CSV genérico)
    private JPanel pnlCsvGeneric;
    private JTextField txtDateKey, txtValueKey, txtCategoryKey;

    private JComboBox<String> cbRegion;
    private JComboBox<ChartStrategy> cbChartType;
    private JButton btnGraficar;
    private ChartPanel chartPanel;

    private FileInputStrategy inputStrategy;
    private String rawData;

    // Todas las estrategias disponibles
    private final List<ChartStrategy> allStrategies = List.of(
            new LineChartStrategy(),
            new BarChartStrategy(),
            new CategoryBarChartStrategy()  // NUEVA
    );

    public MainFrame() {
        super("Parte 2 – Multi-dataset (Strategy Entrada + Gráfico)");
        buildUI();
        bindEvents();
        setSize(1120, 740);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        cbDataset = new JComboBox<>(new String[]{
                "COVID-19 (CSV CNE)",
                "COVID-19 Global (JHU)",
                "CSV genérico (fecha/valor/categoría)",
                "ISTAC – CNAE 2009 (códigos)"
        });

        txtUrl = new JTextField();
        btnDescargar = new JButton("Descargar");
        presetUrl();

        JPanel topRow = new JPanel(new BorderLayout(6,6));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.add(new JLabel("Dataset:"));
        left.add(cbDataset);
        topRow.add(left, BorderLayout.WEST);
        topRow.add(txtUrl, BorderLayout.CENTER);
        topRow.add(btnDescargar, BorderLayout.EAST);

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

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(topRow);
        header.add(pnlCsvGeneric);

        chartPanel = new ChartPanel(null);

        cbRegion = new JComboBox<>();
        cbChartType = new JComboBox<>();
        btnGraficar = new JButton("Graficar");

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("Serie/Región/Categoría:"));
        bottom.add(cbRegion);
        bottom.add(new JLabel("Gráfico:"));
        bottom.add(cbChartType);
        bottom.add(btnGraficar);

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
                inputStrategy = createInputStrategy();
                inputStrategy.prepare(rawData);

                // Rellenar combo de "región"
                cbRegion.removeAllItems();
                for (String r : inputStrategy.getRegions()) cbRegion.addItem(r);
                if (cbRegion.getItemCount() > 0) cbRegion.setSelectedIndex(0);

                // Rellenar combo de gráficos compatibles
                cbChartType.removeAllItems();
                for (ChartStrategy cs : allStrategies) {
                    if (inputStrategy.isCategorical() && cs.supportsCategories()) cbChartType.addItem(cs);
                    if (!inputStrategy.isCategorical() && cs.supportsTimeSeries()) cbChartType.addItem(cs);
                }
                if (cbChartType.getItemCount() > 0) cbChartType.setSelectedIndex(0);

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
            String key = (String) cbRegion.getSelectedItem();
            ChartStrategy chartStrategy = (ChartStrategy) cbChartType.getSelectedItem();
            String title = inputStrategy.getName() + (key != null ? " – " + key : "");

            JFreeChart chart;
            if (inputStrategy.isCategorical()) {
                DefaultCategoryDataset cats = inputStrategy.getCategoryDataset(key);
                chart = chartStrategy.createChart(cats, title, inputStrategy.getCategoryXAxisLabel(), inputStrategy.getYAxisLabel());
            } else {
                TimeSeriesCollection ts = inputStrategy.getDataForRegion(key);
                chart = chartStrategy.createChart(ts, title, inputStrategy.getYAxisLabel());
            }
            chartPanel.setChart(chart);
        });
    }

    private void updateCsvGenericVisibility() {
        boolean generic = (cbDataset.getSelectedIndex() == 2);
        pnlCsvGeneric.setVisible(generic);
        revalidate();
        repaint();
    }

    private void presetUrl() {
        int idx = cbDataset.getSelectedIndex();
        if (idx == 0) {
            txtUrl.setText("https://cnecovid.isciii.es/covid19/resources/casos_tecnica_ccaa.csv");
        } else if (idx == 1) {
            txtUrl.setText("https://raw.githubusercontent.com/datasets/covid-19/main/data/countries-aggregated.csv");
        } else if (idx == 2) {
            txtUrl.setText("https://raw.githubusercontent.com/datasets/global-temp/main/data/annual.csv");
            txtDateKey.setText("Year");
            txtValueKey.setText("Mean");
            txtCategoryKey.setText("Source");
        } else if (idx == 3) {
            // TU ENLACE ISTAC CNAE 2009
            txtUrl.setText("https://datos.canarias.es/api/estadisticas/structural-resources/v1.0/codelists/ISTAC/CL_CNAE_2009/01.001/codes.csv?fields=+description");
        }
    }

    private FileInputStrategy createInputStrategy() {
        int idx = cbDataset.getSelectedIndex();
        if (idx == 0) return new CsvCovidInput();
        if (idx == 1) return new CsvJhuCountriesInput();
        if (idx == 2) return new CsvGenericInput(
                txtDateKey.getText().trim(),
                txtValueKey.getText().trim(),
                txtCategoryKey.getText().trim()
        );
        if (idx == 3) return new CsvIstacCnaeInput();
        return null;
    }
}
