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

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class Records implements Initializable {
    @FXML
    private TableView<RecordsInfo> tbleAll;
    @FXML
    private TableColumn<RecordsInfo, String> colID, colName, colSex, colAge, colBirth, colAddress, colStudent, colEduc, colLGBTQ, colEmployed, colVoter, colCivil, colSolo;
    @FXML
    private Button btnUp, btnDel, btnCheck;
    @FXML
    private TextField tfSearch, tfResidentID;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    URLGetRoot t = new URLGetRoot();

    public Records() throws SQLException {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            ObservableList<RecordsInfo> genInfo = FXCollections.observableArrayList();
            pst = conn.prepareStatement("SELECT * FROM resident_info");
            rs = pst.executeQuery();

            while (rs.next()) {
                String id = rs.getString("ResidentID");
                String name = (rs.getString("FirstName") + " " + rs.getString("MiddleName") + " " + rs.getString("LastName") + " " + rs.getString("Suffix")).trim();
                String sex = rs.getString("Sex");
                String age = rs.getString("Age");
                String birth = rs.getString("BirthDate");
                String address = ("Block. " + rs.getString("Block") + ", Lot. " + rs.getString("Lot") + ", " + rs.getString("Purok") + ", Malainen Bago, Naic.").trim();
                String student = rs.getString("Student");
                String educ = rs.getString("EducAttainment");
                String lgbtq = rs.getString("Lgbtq");
                String employed = rs.getString("Employed");
                String voter = rs.getString("Voter");
                String civil = rs.getString("CivilStatus");
                String solo = rs.getString("SoloParent");


                genInfo.add(new RecordsInfo(id, name, sex, age, birth, address, student, educ, lgbtq, employed, voter, civil, solo));

            }

            colID.setCellValueFactory(new PropertyValueFactory<>("Id"));
            colName.setCellValueFactory(new PropertyValueFactory<>("Name"));
            colSex.setCellValueFactory(new PropertyValueFactory<>("Sex"));
            colAge.setCellValueFactory(new PropertyValueFactory<>("Age"));
            colBirth.setCellValueFactory(new PropertyValueFactory<>("Birth"));
            colAddress.setCellValueFactory(new PropertyValueFactory<>("Address"));
            colStudent.setCellValueFactory(new PropertyValueFactory<>("Student"));
            colEduc.setCellValueFactory(new PropertyValueFactory<>("Educ"));
            colLGBTQ.setCellValueFactory(new PropertyValueFactory<>("Lgbtq"));
            colEmployed.setCellValueFactory(new PropertyValueFactory<>("Employed"));
            colVoter.setCellValueFactory(new PropertyValueFactory<>("Voter"));
            colCivil.setCellValueFactory(new PropertyValueFactory<>("Civil"));
            colSolo.setCellValueFactory(new PropertyValueFactory<>("Solo"));

            tbleAll.setItems(genInfo);

            FilteredList<RecordsInfo> filteredAll = new FilteredList<>(genInfo, b -> true);
            tfSearch.textProperty().addListener((observable, oldValue, newValue) -> {
                filteredAll.setPredicate(info -> {
                    if (newValue == null || newValue.isEmpty() || newValue.isBlank()) {
                        return true;
                    }
                    String keywords = newValue.toLowerCase();

                    if (info.getId().toLowerCase().contains(keywords)) {
                        return true;
                    } else  if (info.getName().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getAge().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getSex().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getBirth().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getAddress().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getCivil().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getEduc().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getEmployed().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getStudent().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getSolo().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getVoter().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (info.getLgbtq().toLowerCase().contains(keywords)) {
                        return true;
                    } else {
                        return false;
                    }
                });
            });

            SortedList<RecordsInfo> sortedRecords = new SortedList<>(filteredAll);
            sortedRecords.comparatorProperty().bind(tbleAll.comparatorProperty());
            tbleAll.setItems(sortedRecords);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void check() {
        btnCheck.setOnMouseClicked(new EventHandler<MouseEvent>() {

            @Override
            public void handle(MouseEvent event) {
                try {
                    pst = conn.prepareStatement("SELECT * FROM resident_info WHERE ResidentID=?");
                    pst.setString(1, tfResidentID.getText());
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        ResidentIDToken.getInstance().setResidentID(Integer.parseInt(tfResidentID.getText()));
                        try {
                            Parent root = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/DisplayResidentSummary.fxml"));
                            Stage stage = new Stage();
                            Scene scene = new Scene(root);
                            stage.setScene(scene);
                            stage.setTitle("Resident Summary");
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
                        alert.setTitle("Input Error");
                        alert.show();
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    public void delete() {
        btnDel.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    Parent root = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/InputResidentIDDelete.fxml"));
                    Stage stage = new Stage();
                    Scene scene = new Scene(root);
                    stage.setScene(scene);
                    stage.setTitle("Dashboard");
                    stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                    stage.setResizable(false);
                    stage.setOnCloseRequest(new EventHandler<WindowEvent>() {

                        @Override
                        public void handle(WindowEvent event) {
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
                            Toolkit.getDefaultToolkit().beep();
                            Optional<ButtonType> result = alert.showAndWait();

                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                ((Stage)event.getSource()).getScene().getWindow().hide();
                            } else {
                                event.consume();
                            }
                        }
                    });
                    stage.show();
                } catch (IOException el) {
                    throw new RuntimeException(el);
                }
            }
        });
    }

    public void update() {
        btnUp.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    Parent root = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/InputResidentIDUpdate.fxml"));
                    Stage stage = new Stage();
                    Scene scene = new Scene(root);
                    stage.setScene(scene);
                    stage.setTitle("Input Resident ID");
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
            }
        });
    }
}
