package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.util.ResourceBundle;

public class ShowResidentID implements Initializable {
    @FXML
    private Button btnProceed;
    @FXML
    private Label lblResidentID;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        lblResidentID.setText(String.valueOf(ResidentIDToken.getInstance().getResidentID()));
    }

    public void closeShowResidentID() {
        btnProceed.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                ((Node)event.getSource()).getScene().getWindow().hide();
            }
        });
    }
}
