package com.example.notepadfx;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class HelloController {

    private static final Path NOTES_FILE = Path.of("notes.txt");

    @FXML
    private TextArea textArea;

    @FXML
    private Label lblStatus;

    @FXML
    private void openFile(ActionEvent event) {
        try {
            List<String> lines = Files.readAllLines(NOTES_FILE);
            textArea.setText(String.join("\n", lines));
            lblStatus.setText(lines.size() + " lines read");
        } catch (IOException e) {
            lblStatus.setText("Error reading " + NOTES_FILE + ": " + e.getMessage());
        }
    }

    @FXML
    private void saveFile(ActionEvent event) {
        try {
            // writeString() creates the file or replaces its previous content
            Files.writeString(NOTES_FILE, textArea.getText());
            lblStatus.setText("File saved successfully");
        } catch (IOException e) {
            lblStatus.setText("Error saving " + NOTES_FILE + ": " + e.getMessage());
        }
    }

    @FXML
    private void exit(ActionEvent event) {
        Platform.exit();
    }
}
