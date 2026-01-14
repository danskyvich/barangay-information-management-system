package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;

import java.awt.*;
import java.sql.*;
import java.util.Optional;

public class ValidateDelete {
    @FXML
    private Button btnCheck;
    @FXML
    private TextField tfResidentID;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public ValidateDelete() throws SQLException {
    }

    public void check() {
        btnCheck.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (!tfResidentID.getText().isEmpty()) {
                    try {
                        pst = conn.prepareStatement("SELECT * FROM resident_info WHERE ResidentID=?");
                        pst.setString(1, tfResidentID.getText());
                        rs = pst.executeQuery();

                        if (rs.next()) {
                            pst = conn.prepareStatement("SELECT * FROM resident_medical_info WHERE ResidentID=?");
                            pst.setString(1, tfResidentID.getText());
                            rs = pst.executeQuery();

                            if (rs.next()) {
                                pst = conn.prepareStatement("DELETE FROM resident_medical_info WHERE ResidentID=?");
                                pst.setString(1, tfResidentID.getText());
                                pst.executeUpdate();
                            }
                            pst = conn.prepareStatement("SELECT Purok FROM resident_info WHERE ResidentID=?");
                            pst.setString(1, tfResidentID.getText());
                            rs = pst.executeQuery();

                            if (rs.next()) {
                                PurokToken.getInstance().setPurok(rs.getString("Purok"));
                                pst = conn.prepareStatement("SELECT Population FROM barangay_purok WHERE Purok=?");
                                pst.setString(1, PurokToken.getInstance().getPurok());
                                rs = pst.executeQuery();

                                if (rs.next()) {
                                    int pop = rs.getInt("Population");
                                    if (pop >= 2) {
                                        pst = conn.prepareStatement("UPDATE barangay_purok SET Population=Population-1 WHERE Purok=?");
                                        pst.setString(1, PurokToken.getInstance().getPurok());
                                        pst.executeUpdate();
                                    } else if (pop == 1) {
                                        pst = conn.prepareStatement("DELETE FROM barangay_purok WHERE Purok=?");
                                        pst.setString(1, PurokToken.getInstance().getPurok());
                                        pst.executeUpdate();
                                    }
                                }
                            }

                            pst = conn.prepareStatement("DELETE FROM resident_info WHERE ResidentID=?");
                            pst.setString(1, tfResidentID.getText());
                            pst.executeUpdate();

                            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Resident record successfully deleted");
                            Toolkit.getDefaultToolkit().beep();
                            Optional<ButtonType> result = alert.showAndWait();

                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                if (result.isPresent() && result.get() == ButtonType.OK) {
                                    ((Node)event.getSource()).getScene().getWindow().hide();
                                } else {
                                    event.consume();
                                }
                            } else {
                                event.consume();
                            }
                        } else {
                            alertError("Resident does not exist.", "Database Error");
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    alertError("Your resident id field is empty.", "Input Error");
                }
            }
        });
    }

    boolean alertError(String message, String error) {
        Alert alert	= new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle(error);
        alert.show();
        return false;
    }
}
