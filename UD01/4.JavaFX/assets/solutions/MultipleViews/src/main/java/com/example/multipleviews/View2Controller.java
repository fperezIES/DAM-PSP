package com.example.multipleviews;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import java.io.IOException;

public class View2Controller {

    @FXML
    private void backToMain(ActionEvent event) throws IOException {
        SceneLoader.loadScreen("main.fxml", SceneLoader.getStage(event));
    }
}
