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
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.awt.*;
import java.io.IOException;
import java.sql.*;
import java.util.Optional;

public class ChooseUpdate {
    @FXML
    private Button btnRegister, btnMedical;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    com.Application.URLGetRoot t = new URLGetRoot();

    public ChooseUpdate() throws SQLException {
    }

    public void res() {
        btnRegister.setOnMouseClicked(new javafx.event.EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    pst = conn.prepareStatement("SELECT * FROM resident_info WHERE ResidentID=?");
                    pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        try {
                            Parent root = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/UpdateRegister.fxml"));
                            ((Node)event.getSource()).getScene().getWindow().hide();
                            Stage stage = new Stage();
                            Scene scene = new Scene(root);
                            stage.setScene(scene);
                            stage.setTitle("Update Resident Information");
                            stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                            stage.setResizable(false);
                            stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                                @Override
                                public void handle(WindowEvent event) {
                                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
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
                        } catch (IOException el) {
                            throw new RuntimeException(el);
                        }
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Resident does not exist.");
                        alert.setTitle("Database Error");
                        alert.show();
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    public void med() {
        btnMedical.setOnMouseClicked(new javafx.event.EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    pst = conn.prepareStatement("SELECT * FROM resident_info WHERE ResidentID=?");
                    pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        pst = conn.prepareStatement("SELECT * FROM resident_medical_info WHERE ResidentID=?");
                        pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
                        rs = pst.executeQuery();

                        if (rs.next()) {
                            try {
                                Parent root = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/UpdateMedicalInformation.fxml"));
                                ((Node)event.getSource()).getScene().getWindow().hide();
                                Stage stage = new Stage();
                                Scene scene = new Scene(root);
                                stage.setScene(scene);
                                stage.setTitle("Update Resident Medical Information");
                                stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                                stage.setResizable(false);
                                stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                                    @Override
                                    public void handle(WindowEvent event) {
                                        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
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
                            } catch (IOException el) {
                                throw new RuntimeException(el);
                            }
                        } else {
                            Alert alert = new Alert(Alert.AlertType.ERROR, "Resident's medical record does not exist.");
                            alert.setTitle("Database Error");
                            alert.show();
                        }
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Resident does not exist.");
                        alert.setTitle("Database Error");
                        alert.show();
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }
}
