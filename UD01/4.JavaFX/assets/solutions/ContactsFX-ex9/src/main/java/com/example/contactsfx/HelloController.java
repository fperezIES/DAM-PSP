package com.example.contactsfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class HelloController {

    private static final Path CONTACTS_FILE = Path.of("contacts.txt");

    @FXML
    private ListView<Contact> lstContacts;

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtPhone;

    private final ObservableList<Contact> contacts = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // 1. Load the contacts from the file (if it exists)
        if (Files.exists(CONTACTS_FILE)) {
            try {
                Files.readAllLines(CONTACTS_FILE).stream()
                        .filter(line -> !line.isBlank())
                        .map(Contact::fromLine)
                        .forEach(contacts::add);
            } catch (IOException e) {
                System.err.println("Cannot read " + CONTACTS_FILE + ": " + e.getMessage());
            }
        }
        lstContacts.setItems(contacts);

        // 2. Show the selected contact in the text fields
        lstContacts.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        txtName.setText(newValue.getName());
                        txtEmail.setText(newValue.getEmail());
                        txtPhone.setText(newValue.getPhone());
                    }
                });
    }

    @FXML
    private void addContact(ActionEvent event) {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error adding contact", "No field can be empty.");
            return;
        }

        contacts.add(new Contact(name, email, phone));
        saveContacts();
        showAlert(Alert.AlertType.INFORMATION, "Contact added", name + " has been added to the list.");
    }

    @FXML
    private void removeContact(ActionEvent event) {
        Contact selected = lstContacts.getSelectionModel().getSelectedItem();
        if (selected != null) {
            contacts.remove(selected);
            saveContacts();
        }
    }

    /** Saves the whole list in the file, replacing its previous content. */
    private void saveContacts() {
        List<String> lines = contacts.stream()
                .map(Contact::toLine)
                .toList();
        try {
            Files.write(CONTACTS_FILE, lines);
        } catch (IOException e) {
            System.err.println("Cannot save " + CONTACTS_FILE + ": " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String header, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("ContactsFX");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
