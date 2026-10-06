package com.example.growingbutton;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.util.Duration;

public class HelloController {

    private static final double INITIAL_WIDTH = 100;
    private static final double INITIAL_HEIGHT = 50;
    private static final double FINAL_WIDTH = 300;
    private static final double FINAL_HEIGHT = 250;

    /** 2 seconds / 20 milliseconds = 100 steps */
    private static final int STEPS = 100;

    @FXML
    private Button btnGrow;

    private Timeline growing;

    @FXML
    private void initialize() {
        double widthStep = (FINAL_WIDTH - INITIAL_WIDTH) / STEPS;    // 2 px per step
        double heightStep = (FINAL_HEIGHT - INITIAL_HEIGHT) / STEPS; // 2 px per step

        KeyFrame keyFrame = new KeyFrame(Duration.millis(20), e -> {
            btnGrow.setPrefWidth(btnGrow.getPrefWidth() + widthStep);
            btnGrow.setPrefHeight(btnGrow.getPrefHeight() + heightStep);
        });

        growing = new Timeline(keyFrame);
        growing.setCycleCount(STEPS);
    }

    @FXML
    private void grow() {
        growing.playFromStart();
    }

    @FXML
    private void shrink() {
        growing.stop();
        btnGrow.setPrefWidth(INITIAL_WIDTH);
        btnGrow.setPrefHeight(INITIAL_HEIGHT);
    }
}
