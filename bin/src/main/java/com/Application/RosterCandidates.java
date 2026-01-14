package com.Application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class RosterCandidates implements Initializable {

    @FXML
    private TextField tfInsertName, tfDeleteName;
    @FXML
    private ComboBox<String> cbPositions;
    @FXML
    private ObservableList<String> positions = FXCollections.observableArrayList();
    @FXML
    private Button btnInsert, btnDelete, btnBack;

    URLGetRoot t = new URLGetRoot();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9")) {
            PreparedStatement ps = conn.prepareStatement("select * from lookup_barangay_positions");
            ResultSet rs = ps.executeQuery();

            positions.clear();
            while (rs.next()) {
                positions.add(rs.getString("Positions"));
            }
            cbPositions.setItems(positions);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public String capitalizeName(String value) {
        return value.toUpperCase();
    }

    public void insertOfficial() {
        btnInsert.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (tfInsertName.getText().isEmpty() && cbPositions.getSelectionModel().getSelectedItem() == null) {
                    Alert alert = new Alert(Alert.AlertType.WARNING, "Empty fields.");
                    alert.setTitle("Input Error");
                    alert.show();
                } else if (tfInsertName.getText().isEmpty() || cbPositions.getSelectionModel().getSelectedItem() == null) {
                    Alert alert = new Alert(Alert.AlertType.WARNING, "Either the official name or the position is empty. Please input or select a position or name.");
                    alert.setTitle("Input Error");
                    alert.show();
                } else {
                    try {
                        String fullName = capitalizeName(tfInsertName.getText());
                        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
                        PreparedStatement kil = conn.prepareStatement("SELECT Name, Positions FROM barangay_officials WHERE Name=? AND Positions=?");
                        kil.setString(1, fullName);
                        kil.setString(2, cbPositions.getSelectionModel().getSelectedItem());
                        ResultSet rs = kil.executeQuery();

                        //both should be true
                        if (rs.next()) {
                            Alert alert = new Alert(Alert.AlertType.ERROR, "Official already exist");
                            alert.setTitle("Database Error");
                            alert.show();
                            //both is false
                        } else {
                            try {
                                PreparedStatement pos = conn.prepareStatement("SELECT * FROM barangay_officials WHERE Name IS NULL AND Positions IS NOT NULL");
                                ResultSet rs2 = pos.executeQuery();

                                if (rs2.next()) {
                                    try {
                                        PreparedStatement arm = conn.prepareStatement("UPDATE barangay_officials SET Name=? WHERE Positions=?");
                                        arm.setString(1, fullName);
                                        arm.setString(2, cbPositions.getSelectionModel().getSelectedItem());
                                        arm.executeUpdate();
                                    } catch (SQLException e) {
                                        throw new RuntimeException(e);
                                    }

                                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Official updated successfully.");
                                    alert.setTitle("Official Updated");
                                    alert.show();
                                    tfInsertName.clear();
                                    cbPositions.getSelectionModel().clearSelection();
                                } else {
                                    try {
                                        PreparedStatement tre = conn.prepareStatement("INSERT INTO barangay_officials (Name, Positions) VALUES (?,?)");
                                        tre.setString(1, fullName);
                                        tre.setString(2, cbPositions.getSelectionModel().getSelectedItem());
                                        tre.executeUpdate();
                                    } catch (SQLException e) {
                                        throw new RuntimeException(e);
                                    }

                                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Official added successfully.");
                                    alert.setTitle("Official Updated");
                                    alert.show();
                                    tfInsertName.clear();
                                    cbPositions.getSelectionModel().clearSelection();
                                }

                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                }
            }
        });
    }

    public void deleteOfficial() {
        btnDelete.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (tfDeleteName.getText().isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.WARNING, "Empty Fields");
                    alert.setTitle("Input Error");
                    alert.show();
                } else {
                    String fullName = capitalizeName(tfDeleteName.getText());
                    try {
                        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
                        PreparedStatement ps = conn.prepareStatement("SELECT Name FROM barangay_officials WHERE Name=?");
                        ps.setString(1, fullName);
                        ResultSet rs = ps.executeQuery();

                        if (!rs.next()) {
                            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Official does not exist in its presumed position.");
                            alert.setTitle("Database Error");
                            alert.show();
                        } else {
                            try {
                                PreparedStatement ll = conn.prepareStatement("UPDATE barangay_officials SET Name=NULL WHERE Name=?");
                                ll.setString(1, fullName);
                                ll.executeUpdate();
                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            }
                            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Official deleted successfully.");
                            alert.setTitle("Success");
                            alert.show();
                            tfDeleteName.clear();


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
                        Parent root = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/Roster.fxml"));
                        ((Node)event.getSource()).getScene().getWindow().hide();
                        Scene scene = new Scene(root);
                        Stage stage = new Stage();
                        stage.setScene(scene);
                        stage.setResizable(false);
                        stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                        stage.setTitle("Barangay Roster");
                        stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                            @Override
                            public void handle(WindowEvent event) {
                                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
                                Toolkit.getDefaultToolkit().beep();
                                Optional<ButtonType> result = alert.showAndWait();

                                if (result.isPresent() && result.get() == ButtonType.OK) {
                                    ((Button)event.getSource()).getScene().getWindow().hide();
                                } else {
                                    event.consume();
                                }
                            }
                        });
                        stage.show();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                } else {
                    event.consume();
                }
            }
        });
    }
}
