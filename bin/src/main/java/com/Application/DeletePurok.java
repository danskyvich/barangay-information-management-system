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

public class DeletePurok {
    @FXML
    private TextField tfPurok;
    @FXML
    private Button btnDelete;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public DeletePurok() throws SQLException {
    }

    public void delete() {
        btnDelete.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    pst = conn.prepareStatement("SELECT * FROM lookup_barangay_purok WHERE Purok=?");
                    pst.setString(1, tfPurok.getText());
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        pst = conn.prepareStatement("SELECT ResidentID FROM resident_info WHERE Purok=?");
                        pst.setString(1, tfPurok.getText());
                        rs = pst.executeQuery();

                        if (rs.next()) {
                            pst = conn.prepareStatement("SELECT * FROM resident_medical_info WHERE ResidentID=?");
                            pst.setString(1, rs.getString("AccountID"));
                            rs = pst.executeQuery();

                            if (rs.next()) {
                                pst = conn.prepareStatement("DELETE FROM resident_medical_info WHERE ResidentID=?");
                                pst.setString(1, rs.getString("ResidentID"));
                                pst.executeUpdate();
                            } else {
                                pst = conn.prepareStatement("DELETE FROM resident_info WHERE Purok=?");
                                pst.setString(1, tfPurok.getText());
                                pst.executeUpdate();

                                pst = conn.prepareStatement("DELETE FROM barangay_purok WHERE Purok=?");
                                pst.setString(1, tfPurok.getText());
                                pst.executeUpdate();

                                pst = conn.prepareStatement("DELETE FROM lookup_barangay_purok WHERE Purok=?");
                                pst.setString(1, tfPurok.getText());
                                pst.executeUpdate();
                            }
                        }
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Location deleted.");
                        Toolkit.getDefaultToolkit().beep();
                        Optional<ButtonType> result = alert.showAndWait();

                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            alert.close();
                        }
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "The location does not exist.");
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
