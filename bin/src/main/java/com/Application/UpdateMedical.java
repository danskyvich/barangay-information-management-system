package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.awt.*;
import java.net.URL;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;


public class UpdateMedical implements Initializable {
    @FXML
    private Label lblName, lblDate;
    @FXML
    private TextField tfSessionType, tfDuration, tfProv, tfModCode, tfInsuranceID, tfSpecify, tfHeightCm, tfWeightKg;
    @FXML
    private TextArea taObj, taSubj, taAss, taAdditionalNotes, taMedications, taPlan, taVaccineList;
    @FXML
    private RadioButton rbYesPWD, rbNoPWD, rbYesVaccinated, rbNoVaccinated;
    @FXML
    private ComboBox<String> cbBloodType;
    @FXML
    private Button btnBack, btnSave;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public UpdateMedical() throws SQLException {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cbBloodType.getItems().addAll("A-", "A+", "B-", "B+", "AB-", "AB+", "O-", "O+");
        taVaccineList.setDisable(true);
        tfSpecify.setDisable(true);
        //initialize past values
        try {
            pst = conn.prepareStatement("SELECT * FROM resident_medical_info WHERE ResidentID=?");
            pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
            rs = pst.executeQuery();

            if (rs.next()) {
                tfModCode.setText(rs.getString("ModalityCode"));
                tfSessionType.setText(rs.getString("SessionType"));
                tfDuration.setText(rs.getString("Duration"));
                tfProv.setText(rs.getString("Provider"));
                tfHeightCm.setText(rs.getString("HeightCm"));
                tfWeightKg.setText(rs.getString("WeightKg"));
                taSubj.setText(rs.getString("Subjective"));
                taObj.setText(rs.getString("Objective"));
                taAss.setText(rs.getString("Assessment"));
                taAdditionalNotes.setText(rs.getString("AdditionalNotes"));
                taPlan.setText(rs.getString("TreatmentPlan"));
                if (rs.getString("Vaccinated").equals("Yes")) {
                    rbYesVaccinated.setSelected(true);
                    taVaccineList.setDisable(false);
                    taVaccineList.setText(rs.getString("Vaccines"));
                } else {
                    rbNoVaccinated.setSelected(true);
                    taVaccineList.clear();
                    taVaccineList.setDisable(true);
                }
                if (rs.getString("Pwd").equals("Yes")) {
                    rbYesPWD.setSelected(true);
                    tfSpecify.setDisable(false);
                    tfSpecify.setText(rs.getString("PwdDisability"));
                } else {
                    rbNoPWD.setSelected(true);
                    tfSpecify.clear();
                    tfSpecify.setDisable(true);
                }
                taMedications.setText(rs.getString("Medications"));
                tfInsuranceID.setText(rs.getString("InsuranceID"));
                cbBloodType.setValue(rs.getString("BloodType"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            pst = conn.prepareStatement("SELECT FirstName, MiddleName, LastName, Suffix FROM resident_info WHERE ResidentID=?");
            pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
            rs = pst.executeQuery();

            if (rs.next()) {
                lblName.setText((rs.getString("FirstName") + " " + rs.getString("MiddleName") + " " + rs.getString("LastName") + " " + rs.getString("Suffix")).trim());
                DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                lblDate.setText(String.valueOf(LocalDateTime.now().format(format)));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String pwd() {
        if (rbYesPWD.isSelected()) {
            rbNoPWD.setSelected(false);
            tfSpecify.setDisable(false);
            return "Yes";
        } else {
            rbYesPWD.setSelected(false);
            tfSpecify.setDisable(true);
            return "No";
        }
    }

    public String vaccinated() {
        if (rbYesVaccinated.isSelected()) {
            rbNoVaccinated.setSelected(false);
            taVaccineList.setDisable(false);
            return "Yes";
        } else {
            rbYesVaccinated.setSelected(false);
            taVaccineList.setDisable(true);
            return "No";
        }
    }

    public void goBack() {
        btnBack.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to go back? Any unsaved data will be lost.");
                Toolkit.getDefaultToolkit().beep();
                Optional<ButtonType> result = alert.showAndWait();

                if (result.isPresent() && result.get() == ButtonType.OK) {
                    ((Node)event.getSource()).getScene().getWindow().hide();
                } else {
                    event.consume();
                }
            }
        });
    }

    public void saveForm() {
        btnSave.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (verifyData()) {
                    try {
                        StoreToDatabase p = new StoreToDatabase();

                        String weight = tfWeightKg.getText();
                        String height = tfHeightCm.getText();
                        String pwd = pwd();
                        String vaccinated = vaccinated();
                        String bloodType = cbBloodType.getSelectionModel().getSelectedItem();
                        String prov = tfProv.getText();
                        String plan = taPlan.getText();
                        String subj = taSubj.getText();
                        String obj = taObj.getText();
                        String ass = taAss.getText();
                        String session = tfSessionType.getText();
                        String duration = tfDuration.getText();
                        String medRegDate = lblDate.getText();
                        String name = lblName.getText();
                        String notes = taAdditionalNotes.getText();
                        String med = taMedications.getText();
                        String vaccines = taVaccineList.getText();
                        String pwdDisability = tfSpecify.getText();
                        String insurance = tfInsuranceID.getText();
                        String modCode = tfModCode.getText();

                        p.updateMedical(weight, height, pwd, vaccinated, bloodType, prov, plan, subj, obj, ass, session, duration, medRegDate,name, notes, med, vaccines, pwdDisability, insurance, modCode);

                        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Medical record saved successfully!");
                        alert.setTitle("Medical record saved");
                        Toolkit.getDefaultToolkit().beep();
                        Optional<ButtonType> result = alert.showAndWait();

                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            ((Node)event.getSource()).getScene().getWindow().hide();
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }

    boolean verifyData() {
        if (tfSessionType.getText().isEmpty()) {
            alertError("Your session type input is empty.", "Input Error");
        } else {
            if (tfDuration.getText().isEmpty()) {
                alertError("Your duration input is empty.", "Input Error");
            } else {
                if (taSubj.getText().isEmpty()) {
                    alertError("Your subject input is empty.", "Input Error");
                } else {
                    if (taObj.getText().isEmpty()) {
                        alertError("Your objective input is empty.", "Input Error");
                    } else {
                        if (taPlan.getText().isEmpty()) {
                            alertError("Your treatment plan input is empty.", "Input Error");
                        } else {
                            if (taMedications.getText().isEmpty()) {
                                alertError("Your medication input is empty.", "Input Error");
                            } else {
                                if (taAss.getText().isEmpty()) {
                                    alertError("Your assessment input is empty.", "Input Error");
                                } else {
                                    if (taAdditionalNotes.getText().isEmpty()) {
                                        alertError("Your additional notes input is empty.", "Input Error");
                                    } else {
                                        if (tfModCode.getText().isEmpty()) {
                                            alertError("Your modality code input is empty.", "Input Error");
                                        } else {
                                            if (tfInsuranceID.getText().isEmpty()) {
                                                alertError("Your insurance input is empty.", "Input Error");
                                            } else {
                                                if (tfProv.getText().isEmpty()) {
                                                    alertError("Your healthcare provider input is empty.", "Input Error");
                                                } else {
                                                    if (tfHeightCm.getText().isEmpty() && tfWeightKg.getText().isEmpty()) {
                                                        alertError("Your height and weight input is empty.", "Input Error");
                                                    } else {
                                                        if (tfHeightCm.getText().isEmpty() || tfWeightKg.getText().isEmpty()) {
                                                            alertError("Either your height and weight input is empty.", "Input Error");
                                                        } else if (!(tfHeightCm.getText().isEmpty()) && !(tfWeightKg.getText().isEmpty())) {
                                                            if (isNumeric(tfHeightCm.getText())) {
                                                                if (isNumeric(tfWeightKg.getText())) {
                                                                    if (cbBloodType.getSelectionModel().getSelectedIndex() == -1) {
                                                                        alertError("Your blood type selection is empty.", "Input Error");
                                                                    } else {
                                                                        if (!(rbYesPWD.isSelected() || rbNoPWD.isSelected())) {
                                                                            alertError("your pwd input is empty.", "Input Error");
                                                                        } else {
                                                                            if (rbYesPWD.isSelected()) {
                                                                                if (tfSpecify.getText().isEmpty()) {
                                                                                    alertError("Your specify disability input is empty.", "Input Error");
                                                                                } else {
                                                                                    if (!(rbYesVaccinated.isSelected() || rbNoVaccinated.isSelected())) {
                                                                                        alertError("your vaccinated input is empty.", "Input Error");
                                                                                    } else if (rbYesVaccinated.isSelected()) {
                                                                                        if (taVaccineList.getText().isEmpty()) {
                                                                                            alertError("Your Vaccine list input is empty.", "Input Error");
                                                                                        } else {
                                                                                            return true;
                                                                                        }
                                                                                    } else if (rbNoVaccinated.isSelected()) {
                                                                                        return true;
                                                                                    }
                                                                                }
                                                                            } else if (rbNoPWD.isSelected()) {
                                                                                if (!(rbYesVaccinated.isSelected() || rbNoVaccinated.isSelected())) {
                                                                                    alertError("your vaccinated input is empty.", "Input Error");
                                                                                } else if (rbYesVaccinated.isSelected()) {
                                                                                    if (taVaccineList.getText().isEmpty()) {
                                                                                        alertError("Your Vaccine list input is empty.", "Input Error");
                                                                                    } else {
                                                                                        return true;
                                                                                    }
                                                                                } else if (rbNoVaccinated.isSelected()) {
                                                                                    return true;
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                } else {
                                                                    alertError("Your weight input only accepts numerical digits.", "Input Error");
                                                                }
                                                            } else {
                                                                alertError("Your height input only allows numerical digits.", "Input Error");
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    boolean alertError(String message, String error) {
        Alert alert	= new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle(error);
        alert.show();
        return false;
    }

    boolean isNumeric(String value) {
        try {
            Long.parseLong(value);
            return true;
        } catch (NumberFormatException r) {
            return false;
        }
    }
}