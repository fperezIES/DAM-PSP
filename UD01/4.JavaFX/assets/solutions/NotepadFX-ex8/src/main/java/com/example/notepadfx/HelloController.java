package com.example.notepadfx;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class HelloController {

    @FXML
    private TextArea textArea;

    @FXML
    private Label lblStatus;

    /** Creates a file chooser that shows text files first. */
    private FileChooser createFileChooser(String title) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Text files", "*.txt"),
                new FileChooser.ExtensionFilter("All files", "*.*"));
        return fileChooser;
    }

    /** The window that contains the text area. Dialogs need it as their owner. */
    private Window getWindow() {
        return textArea.getScene().getWindow();
    }

    @FXML
    private void openFile(ActionEvent event) {
        File file = createFileChooser("Open file").showOpenDialog(getWindow());
        if (file == null) {
            return; // the user cancelled the dialog
        }

        try {
            List<String> lines = Files.readAllLines(file.toPath());
            textArea.setText(String.join("\n", lines));
            lblStatus.setText(lines.size() + " lines read from " + file.getName());
        } catch (IOException e) {
            lblStatus.setText("Error reading " + file.getName() + ": " + e.getMessage());
        }
    }

    @FXML
    private void saveFile(ActionEvent event) {
        File file = createFileChooser("Save file").showSaveDialog(getWindow());
        if (file == null) {
            return;
        }

        try {
            Files.writeString(file.toPath(), textArea.getText());
            lblStatus.setText("File " + file.getName() + " saved successfully");
        } catch (IOException e) {
            lblStatus.setText("Error saving " + file.getName() + ": " + e.getMessage());
        }
    }

    @FXML
    private void exit(ActionEvent event) {
        Platform.exit();
    }
}
