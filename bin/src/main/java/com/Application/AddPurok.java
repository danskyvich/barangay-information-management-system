package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.awt.*;
import java.sql.*;
import java.util.Optional;

public class AddPurok {
    @FXML
    private TextField tfPurok;
    @FXML
    private Button btnAdd;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public AddPurok() throws SQLException {
    }

    public void add() {
        btnAdd.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    pst = conn.prepareStatement("SELECT * FROM lookup_barangay_purok WHERE Purok=?");
                    pst.setString(1, tfPurok.getText());
                    rs = pst.executeQuery();

                    if (!rs.next()) {
                        pst = conn.prepareStatement("INSERT INTO lookup_barangay_purok (Purok) VALUES (?)");
                        pst.setString(1, tfPurok.getText());
                        pst.executeUpdate();

                        Alert alert = new Alert(Alert.AlertType.ERROR, "Location added.");
                        Toolkit.getDefaultToolkit().beep();
                        Optional<ButtonType> result = alert.showAndWait();

                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            ((Button)event.getSource()).getScene().getWindow().hide();
                        }
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "The location already exist.");
                        alert.setTitle("Input Error");
                        alert.show();
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }
}
