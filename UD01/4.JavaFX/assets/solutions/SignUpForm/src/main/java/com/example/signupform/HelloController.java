package com.example.signupform;

import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class HelloController {

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtEmail;

    @FXML
    private CheckBox chkTerms;

    @FXML
    private Button btnSignUp;

    @FXML
    private Label lblGreeting;

    @FXML
    private Label lblEmailLength;

    @FXML
    private void initialize() {
        // 1. Greeting
        lblGreeting.textProperty().bind(Bindings.concat("Hello, ", txtName.textProperty(), "!"));

        // 2. Length of the e-mail
        lblEmailLength.textProperty().bind(txtEmail.textProperty().length().asString("%d characters"));

        // 3. Disabled while any field is empty or the terms are not accepted
        btnSignUp.disableProperty().bind(
                txtName.textProperty().isEmpty()
                        .or(txtEmail.textProperty().isEmpty())
                        .or(chkTerms.selectedProperty().not()));
    }

    @FXML
    private void signUp(ActionEvent event) {
        // 4. The button can only be clicked when the form is complete
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText("Welcome!");
        alert.setContentText(txtName.getText() + " (" + txtEmail.getText() + ") has signed up.");
        alert.showAndWait();
    }
}
