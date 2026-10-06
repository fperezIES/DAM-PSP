package com.example.multipleviews;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Replaces the scene of the window with the view stored in an FXML file. */
public class SceneLoader {

    public static void loadScreen(String viewPath, Stage stage) throws IOException {
        Parent root = FXMLLoader.load(HelloApplication.class.getResource(viewPath));
        Scene viewScene = new Scene(root);
        stage.setScene(viewScene);
        stage.show();
    }

    /** Gets the window (stage) that contains the control that generated the event. */
    public static Stage getStage(ActionEvent event) {
        return (Stage) ((Node) event.getSource()).getScene().getWindow();
    }
}
