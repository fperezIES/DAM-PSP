package com.example.animationcredits;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class HelloController {

    private static final double WINDOW_WIDTH = 600; // prefWidth of the BorderPane

    @FXML
    private FlowPane flowPane;

    @FXML
    private Label lblName;

    @FXML
    private void initialize() {
        // Hide the parts of the label that are outside the FlowPane
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(flowPane.widthProperty());
        clip.heightProperty().bind(flowPane.heightProperty());
        flowPane.setClip(clip);

        TranslateTransition ticker = new TranslateTransition(Duration.seconds(5), lblName);
        ticker.setFromX(-200);              // starts hidden at the left
        ticker.setToX(WINDOW_WIDTH);        // ends hidden at the right
        ticker.setInterpolator(Interpolator.LINEAR); // always at the same speed
        ticker.setCycleCount(TranslateTransition.INDEFINITE);
        ticker.play();
    }
}
