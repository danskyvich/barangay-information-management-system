package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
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
import javafx.scene.control.TextField;

import java.awt.*;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class RosterModifyPositions implements Initializable {

    @FXML
    private Button btnBack, btnAddPosition, btnDeletePosition;
    @FXML
    private TextField tfAddPosition, tfDeletePosition;
    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }

    public void addPosition() {
        btnAddPosition.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (tfAddPosition.getText().isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.WARNING, "The text field cannot be empty.");
                    alert.setTitle("Input Error");
                    alert.show();
                } else {
                    try {
                        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
                        PreparedStatement ost = conn.prepareStatement("SELECT * FROM lookup_barangay_positions WHERE Positions = ?");
                        ost.setString(1, tfAddPosition.getText());
                        ResultSet rs = ost.executeQuery();

                       if (!rs.next()) {
                           PreparedStatement irst = conn.prepareStatement("INSERT INTO lookup_barangay_positions (Positions) VALUES (?)");
                           irst.setString(1, tfAddPosition.getText());
                           irst.executeUpdate();

                           Alert alert = new Alert(Alert.AlertType.INFORMATION, "Your position has been added successfully.");
                           alert.setTitle("Success");
                           alert.show();
                       } else {
                            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Position already exists.");
                            alert.setTitle("Database Error");
                            alert.show();
                            tfAddPosition.clear();
                       }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }

    public void deletePosition() {
        btnDeletePosition.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (tfDeletePosition.getText().isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.WARNING, "The text field cannot be empty.");
                    alert.setTitle("Input Error");
                    alert.show();
                } else {
                    try {
                        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
                        PreparedStatement prt = conn.prepareStatement("SELECT * FROM lookup_barangay_positions");
                        ResultSet or = prt.executeQuery();

                        if (!or.next()) {
                            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Position doesn't exist.");
                            alert.setTitle("Database Error");
                            alert.show();
                        } else {
                            try {
                                PreparedStatement lp = conn.prepareStatement("DELETE FROM lookup_barangay_positions WHERE Positions = ?");
                                lp.setString(1, tfDeletePosition.getText());
                                lp.executeUpdate();
                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            }

                            try {
                                PreparedStatement lpp = conn.prepareStatement("DELETE FROM barangay_officials WHERE Positions = ?");
                                lpp.setString(1, tfDeletePosition.getText());
                                lpp.executeUpdate();
                            } catch (SQLException r) {
                                throw new RuntimeException(r);
                            }

                            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Your position has been deleted successfully.");
                            alert.setTitle("Success");
                            alert.show();

                            tfDeletePosition.clear();
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                }
            }
        });
    }

    public void goBack() {
        btnBack.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
                Toolkit.getDefaultToolkit().beep();
                Optional<ButtonType> result = alert.showAndWait();

                if (result.isPresent() && result.get() == ButtonType.OK) {
                    try {
                        URLGetRoot t = new URLGetRoot();
                        Parent root = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/Roster.fxml"));
                        ((Node) event.getSource()).getScene().getWindow().hide();
                        Scene scene = new Scene(root);
                        Stage stage = new Stage();
                        stage.setScene(scene);
                        stage.setResizable(false);
                        stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                        stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                            @Override
                            public void handle(WindowEvent event) {
                                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to leave? Any input will be lost.");
                                Toolkit.getDefaultToolkit().beep();
                                Optional<ButtonType> result = alert.showAndWait();

                                if (result.isPresent() && result.get() == ButtonType.OK) {
                                    ((Node) event.getSource()).getScene().getWindow().hide();
                                } else {
                                    event.consume();
                                }
                            }
                        });
                        stage.setTitle("Barangay Roster");
                        stage.show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    event.consume();
                }
            }
        });
    }
}

