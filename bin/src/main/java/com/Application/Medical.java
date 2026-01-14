package com.Application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.IOException;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class Medical implements Initializable {

    @FXML
    private TableView<MedicalInfo> tbleMedicalRecords;
    @FXML
    private TableColumn<MedicalInfo, String> colMedicalRegDate, colResidentID, colBloodType, colVaccinated, colPWD, colProvider, colName;
    @FXML
    private TextField tfSearch, tfResidentID;
    @FXML
    private Button btnSummary;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;
    public Medical() throws SQLException {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            ObservableList<MedicalInfo> med = FXCollections.observableArrayList();
            pst = conn.prepareStatement("SELECT * FROM resident_medical_info");
            rs = pst.executeQuery();

            while (rs.next()) {
                String residentID = rs.getString("ResidentID");
                String regDate = rs.getString("MedicalRegDate");
                String bloodType = rs.getString("BloodType");
                String vaccinated = rs.getString("Vaccinated");
                String pwd = rs.getString("Pwd");
                String provider = rs.getString("Provider");
                String name = rs.getString("Name");

                med.add(new MedicalInfo(residentID, regDate, bloodType, vaccinated, pwd, provider, name));
            }
            colBloodType.setCellValueFactory(new PropertyValueFactory<>("bloodType"));
            colProvider.setCellValueFactory(new PropertyValueFactory<>("Provider"));
            colPWD.setCellValueFactory(new PropertyValueFactory<>("Pwd"));
            colMedicalRegDate.setCellValueFactory(new PropertyValueFactory<>("RegDate"));
            colResidentID.setCellValueFactory(new PropertyValueFactory<>("ResidentID"));
            colVaccinated.setCellValueFactory(new PropertyValueFactory<>("Vaccinated"));
            colName.setCellValueFactory(new PropertyValueFactory<>("Name"));
            tbleMedicalRecords.setItems(med);

            FilteredList<MedicalInfo> filtermed = new FilteredList<>(med, b -> true);
            tfSearch.textProperty().addListener((observable, oldValue, newValue) -> {
                filtermed.setPredicate(medInfo -> {
                    if (newValue == null || newValue.isEmpty() || newValue.isBlank()) {
                        return true;
                    }
                    String keywords = newValue.toLowerCase();

                    if (medInfo.getRegDate().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (medInfo.getBloodType().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (medInfo.getProvider().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (medInfo.getPwd().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (medInfo.getResidentID().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (medInfo.getVaccinated().toLowerCase().contains(keywords)) {
                        return true;
                    } else {
                        return false;
                    }
                });
            });

            SortedList<MedicalInfo> sortedList = new SortedList<>(med);
            sortedList.comparatorProperty().bind(tbleMedicalRecords.comparatorProperty());
            tbleMedicalRecords.setItems(sortedList);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void summary() {
        btnSummary.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (tfResidentID.getText().isEmpty()) {
                    alertError("Your resident id input is null", "Input Error");
                } else {
                    try {
                        pst = conn.prepareStatement("SELECT * FROM resident_medical_info WHERE ResidentID=?");
                        pst.setString(1, tfResidentID.getText());
                        rs = pst.executeQuery();

                        if (rs.next()) {
                            ResidentIDToken.getInstance().setResidentID(Integer.parseInt(tfResidentID.getText()));
                            try {
                                com.Application.URLGetRoot t = new URLGetRoot();
                                Parent root = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/DisplayMedicalSummary.fxml"));
                                Stage stage = new Stage();
                                Scene scene = new Scene(root);
                                stage.setScene(scene);
                                stage.setTitle(rs.getString("Name") + "'s Medical Record");
                                stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                                stage.setResizable(false);
                                stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                                    @Override
                                    public void handle(WindowEvent event) {
                                        ((Stage)event.getSource()).getScene().getWindow().hide();
                                    }
                                });
                                stage.show();
                            } catch (IOException el) {
                                throw new RuntimeException(el);
                            }
                        } else {
                            alertError("Resident medical record does not exist", "Input Error");
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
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