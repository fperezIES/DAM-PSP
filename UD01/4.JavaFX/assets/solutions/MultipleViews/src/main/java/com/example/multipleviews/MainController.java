package com.example.multipleviews;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import java.io.IOException;

public class MainController {

    @FXML
    private void goToView1(ActionEvent event) throws IOException {
        SceneLoader.loadScreen("view1.fxml", SceneLoader.getStage(event));
    }

    @FXML
    private void goToView2(ActionEvent event) throws IOException {
        SceneLoader.loadScreen("view2.fxml", SceneLoader.getStage(event));
    }
}
