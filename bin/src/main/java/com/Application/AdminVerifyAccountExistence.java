package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.awt.*;
import java.util.Optional;

public class AdminVerifyAccountExistence {
    @FXML
    private Button btnBack, btnProcees;
    @FXML
    private TextField tfAccountID;

    public void goBack() {
        btnBack.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
                    Toolkit.getDefaultToolkit().beep();
                    Optional<ButtonType> result = alert.showAndWait();

                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        alert.close();
                    } else {
                        event.consume();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }
}
