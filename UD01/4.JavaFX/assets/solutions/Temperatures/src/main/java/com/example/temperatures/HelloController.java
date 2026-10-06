package com.example.temperatures;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;

public class HelloController {

    private static final String[] MONTHS =
            {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    private static final int[] TEMPERATURES = {9, 8, 14, 17, 21, 24, 28, 30, 26, 21, 16, 11};

    @FXML
    private BarChart<String, Number> chart;

    @FXML
    private void initialize() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("2017");

        for (int i = 0; i < MONTHS.length; i++) {
            series.getData().add(new XYChart.Data<>(MONTHS[i], TEMPERATURES[i]));
        }

        chart.getData().add(series);
    }
}
