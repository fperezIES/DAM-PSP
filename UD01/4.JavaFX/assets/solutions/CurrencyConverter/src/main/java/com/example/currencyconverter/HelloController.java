package com.example.currencyconverter;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

import java.util.Map;

public class HelloController {

    /** Exchange rate for each option of the menu. The inverse options use 1 / rate. */
    private static final Map<String, Double> RATES = Map.of(
            "EUR>USD", 1.10,
            "EUR>GBP", 0.8,
            "USD>GBP", 0.7,
            "USD>EUR", 1 / 1.10,
            "GBP>EUR", 1 / 0.8,
            "GBP>USD", 1 / 0.7);

    @FXML
    private ToggleGroup currencies;

    @FXML
    private TextField txtAmount;

    @FXML
    private Label lblResult;

    @FXML
    private void initialize() {
        // Convert every time the text changes
        txtAmount.textProperty().addListener((observable, oldValue, newValue) -> convert());
    }

    @FXML
    private void changeCurrencies(ActionEvent event) {
        txtAmount.clear();
        lblResult.setText("");
    }

    private void convert() {
        String text = txtAmount.getText().trim().replace(',', '.');
        if (text.isEmpty()) {
            lblResult.setText("");
            return;
        }

        // The text of the selected item, for example "EUR>GBP", tells us the currencies
        String option = ((RadioMenuItem) currencies.getSelectedToggle()).getText();
        String[] codes = option.split(">");

        try {
            double amount = Double.parseDouble(text);
            double result = amount * RATES.get(option);
            lblResult.setText(String.format("%.2f %s = %.2f %s", amount, codes[0], result, codes[1]));
        } catch (NumberFormatException e) {
            lblResult.setText("Invalid amount");
        }
    }
}
