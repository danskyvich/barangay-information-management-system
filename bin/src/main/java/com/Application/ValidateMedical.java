package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.awt.*;
import java.sql.*;
import java.util.Optional;

public class ValidateMedical {
    @FXML
    private Button btnCheck;
    @FXML
    private TextField tfResidentID;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public ValidateMedical() throws SQLException {
    }

    public void check() {
        btnCheck.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (tfResidentID.getText().isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "The text field is empty.");
                    alert.setTitle("Input Error");
                    alert.show();
                } else {
                    try {
                        pst = conn.prepareStatement("SELECT * FROM resident_info WHERE ResidentID=?");
                        pst.setString(1, tfResidentID.getText());
                        rs = pst.executeQuery();

                        if (rs.next()) {
                            pst = conn.prepareStatement("SELECT * FROM resident_medical_info WHERE ResidentID=?");
                            pst.setString(1, tfResidentID.getText());
                            rs = pst.executeQuery();

                            if (!rs.next()) {
                                URLGetRoot t = new URLGetRoot();
                                ResidentIDToken.getInstance().setResidentID(Integer.parseInt(tfResidentID.getText()));
                                try {
                                    Parent med = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/MedicalInformation.fxml"));
                                    ((Node) event.getSource()).getScene().getWindow().hide();
                                    Scene scene = new Scene(med);
                                    Stage stage = new Stage();
                                    stage.setScene(scene);
                                    stage.setTitle("Register Resident Medical Record");
                                    stage.setResizable(false);
                                    stage.getIcons().add(new Image(t.transfer("src/main/resources/images/addresident.png").toExternalForm()));
                                    stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                                        @Override
                                        public void handle(WindowEvent event) {
                                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit? Any unsaved data will be lost.");
                                            Toolkit.getDefaultToolkit().beep();
                                            Optional<ButtonType> result = alert.showAndWait();

                                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                                alert.close();
                                            } else {
                                                event.consume();
                                            }
                                        }
                                    });
                                    stage.show();
                                } catch (Exception el) {
                                    el.printStackTrace();
                                }
                            } else {
                                Alert alert = new Alert(Alert.AlertType.ERROR, "The resident's medical record already exist.");
                                alert.setTitle("Input Error");
                                alert.show();
                            }
                        } else {
                            Alert alert = new Alert(Alert.AlertType.ERROR, "The resident does not exist.");
                            alert.setTitle("Input Error");
                            alert.show();
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }
}
