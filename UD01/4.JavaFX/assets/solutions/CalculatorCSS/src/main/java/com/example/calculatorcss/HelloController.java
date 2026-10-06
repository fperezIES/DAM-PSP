package com.example.calculatorcss;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;

public class HelloController {

    @FXML
    private TextField txtNumber1;

    @FXML
    private TextField txtNumber2;

    @FXML
    private ChoiceBox<String> choiceOperation;

    @FXML
    private TextField txtResult;

    @FXML
    private void initialize() {
        choiceOperation.setItems(FXCollections.observableArrayList("+", "-", "*", "/"));
        choiceOperation.getSelectionModel().selectFirst();
    }

    @FXML
    private void calculate(ActionEvent event) {
        try {
            double number1 = Double.parseDouble(txtNumber1.getText());
            double number2 = Double.parseDouble(txtNumber2.getText());

            double result = switch (choiceOperation.getValue()) {
                case "+" -> number1 + number2;
                case "-" -> number1 - number2;
                case "*" -> number1 * number2;
                default -> number1 / number2;
            };

            txtResult.setText(Double.isFinite(result) ? String.valueOf(result) : "Division by zero");
        } catch (NumberFormatException e) {
            txtResult.setText("Invalid number");
        }
    }
}
