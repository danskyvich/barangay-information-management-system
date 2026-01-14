package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.scene.control.CheckBox;
import javafx.stage.Stage;
import javafx.scene.control.TextField;

import java.awt.*;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

public class UpdateRegister implements Initializable {
    @FXML
    private TextField tfFirstName, tfMidName, tfLastName, tfBlock, tfLot, tfJob, tfSuffix, tfAge;
    @FXML
    private RadioButton rbMale, rbFemale, rbYesLGBTQ, rbNoLGBTQ, rbYesSenior, rbNoSenior, rbYesVoter, rbNoVoter, rbYesEmployed, rbNoEmployed, rbYesStudent, rbNoStudent;
    @FXML
    private CheckBox checkbNoMidName, checkbSoloParent;
    @FXML
    private ComboBox<String> cbPurok, cbEducationalAttainment, cbCivilStatus;
    @FXML
    private Button btnUpload, btnClear, btnBack, btnSaveForm;
    @FXML
    private DatePicker datePicker;
    @FXML
    private ImageView profPic;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst;
    ResultSet rs;

    public UpdateRegister() throws SQLException {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        try {
            pst = conn.prepareStatement("SELECT * FROM resident_info WHERE ResidentID=?");
            pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
            rs = pst.executeQuery();

            if (rs.next()) {
                tfFirstName.setText(rs.getString("FirstName"));
                if (rs.getString("MiddleName").equals("") || rs.getString("MiddleName").isEmpty() || rs.getString("MiddleName").isBlank()) {
                    checkbNoMidName.setSelected(true);
                    tfMidName.setDisable(true);
                } else {
                    checkbNoMidName.setSelected(false);
                    tfMidName.setDisable(false);
                    tfMidName.setText(rs.getString("MiddleName"));
                }
                tfLastName.setText(rs.getString("LastName"));
                tfBlock.setText(rs.getString("Block"));
                tfLot.setText(rs.getString("Lot"));
                tfSuffix.setText(rs.getString("Suffix"));
                if (rs.getString("Sex").equals("Male")) {
                    rbMale.setSelected(true);
                    rbFemale.setSelected(false);
                } else {
                    rbFemale.setSelected(true);
                    rbMale.setSelected(false);
                }
                if (rs.getString("Lgbtq").equals("Yes")) {
                    rbYesLGBTQ.setSelected(true);
                    rbNoLGBTQ.setSelected(false);
                } else {
                    rbNoLGBTQ.setSelected(true);
                    rbYesLGBTQ.setSelected(false);
                }
                if (rs.getString("Employed").equals("Yes")) {
                    rbYesEmployed.setSelected(true);
                    rbNoEmployed.setSelected(false);
                    tfJob.setText(rs.getString("Job"));
                } else {
                    rbNoEmployed.setSelected(true);
                    rbYesEmployed.setSelected(false);
                    tfJob.setDisable(true);
                }
                if (rs.getString("Student").equals("Yes")) {
                    rbYesStudent.setSelected(true);
                    rbNoStudent.setSelected(false);
                } else {
                    rbNoStudent.setSelected(true);
                    rbYesStudent.setSelected(false);
                }
                cbEducationalAttainment.setValue(rs.getString("EducAttainment"));
                cbCivilStatus.setValue(rs.getString("CivilStatus"));
                cbPurok.setValue(rs.getString("Purok"));
                if (rs.getString("SeniorCitizen").equals("Yes")) {
                    rbYesSenior.setSelected(true);
                    rbNoSenior.setSelected(false);
                } else {
                    rbNoSenior.setSelected(true);
                    rbYesSenior.setSelected(false);
                }
                if (rs.getString("SoloParent").equals("Yes")) {
                    checkbSoloParent.setSelected(true);
                } else {
                    checkbSoloParent.setSelected(false);
                }
                tfAge.setText(rs.getString("Age"));
                String initial = rs.getString("BirthDate");
                LocalDate birthDate = LocalDate.parse(initial);
                String date = birthDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                datePicker.setValue(birthDate);
                if (rs.getString("Voter").equals("Yes")) {
                    rbYesVoter.setSelected(true);
                    rbNoVoter.setSelected(false);
                } else {
                    rbNoVoter.setSelected(true);
                    rbYesVoter.setSelected(false);
                }
                profPic.setImage(new Image(rs.getString("ProfilePicPath")));

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        tfJob.setDisable(true);
        try {
            pst = conn.prepareStatement("SELECT * FROM lookup_barangay_purok");
            rs = pst.executeQuery();

            while (rs.next()) {
                cbPurok.getItems().addAll(Arrays.asList(rs.getString("Purok")));
            }

            cbEducationalAttainment.getItems().addAll("Preschool", "Elementary Level", "Elementary Graduate", "High School Level", "High School Graduate", "College Undergraduate", "College Graduate", "Postgraduate", "Vocational", "Homeschooled", "Didnt attend formal education");
            cbCivilStatus.getItems().setAll("Single", "Married", "Annulled", "Widowed");

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void calculateAge() {
        datePicker.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                LocalDate start = datePicker.getValue();
                LocalDate today = LocalDate.now( ZoneId.of( "America/Montreal" ) ) ;
                long ageInDays = ChronoUnit.YEARS.between( start , today ) ;
                if (start.isAfter(today)) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Please choose a date in the past");
                    alert.setTitle("Input Error");
                    alert.show();
                } else {
                    tfAge.setText(String.valueOf(ageInDays));
                }
            }
        });
    }

    public void midName() {
        if (checkbNoMidName.isSelected()) {
            tfMidName.setDisable(true);
        } else {
            tfMidName.setDisable(false);
        }
    }

    public String solo() {
        if (checkbSoloParent.isSelected()) {
            return "Yes";
        } else {
            return "No";
        }
    }

    public String lgbtq() {
        if (rbYesLGBTQ.isSelected()) {
            rbNoLGBTQ.setSelected(false);
            return "Yes";
        } else {
            rbYesLGBTQ.setSelected(false);
            return "No";
        }
    }

    public String seniorCitizen() {
        if (rbYesSenior.isSelected()) {
            rbNoSenior.setSelected(false);
            return "Yes";
        } else {
            rbYesSenior.setSelected(false);
            return "No";
        }
    }

    public String sex() {
        if (rbMale.isSelected()) {
            rbFemale.setSelected(false);
            return "Male";
        } else {
            rbMale.setSelected(false);
            return "Female";
        }
    }

    public String voters() {
        if (rbYesVoter.isSelected()) {
            rbNoVoter.setSelected(false);
            return "Yes";
        } else {
            rbYesVoter.setSelected(false);
            return "No";
        }
    }

    public String employed() {
        if (rbYesEmployed.isSelected()) {
            rbNoEmployed.setSelected(false);
            tfJob.setDisable(false);
            return "Yes";
        } else {
            rbYesEmployed.setSelected(false);
            tfJob.setDisable(true);
            return "No";
        }
    }

    public String student() {
        if (rbYesStudent.isSelected()) {
            rbNoStudent.setSelected(false);
            return "Yes";
        } else {
            rbYesStudent.setSelected(false);
            return "No";
        }
    }

    public void uploadImage() {
        btnUpload.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                FileChooser file = new FileChooser();
                file.setTitle("Choose Image");
                Stage stage = new Stage();
                File image = file.showOpenDialog(stage);

                if (image == null) {
                    alertError("No image set.", "Input Error");
                } else {
                    try {
                        URL imagePath = image.toURI().toURL();
                        profPic.setImage(new Image(imagePath.toExternalForm()));
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }

    public void clearImage() {
        btnClear.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
               profPic.setImage(null);
            }
        });
    }

    public void saveForm() {
        btnSaveForm.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (verifyData()) {
                    try {
                        if (verifyDataTwo()) {
                            try {
                                pst = conn.prepareStatement("SELECT Purok FROM resident_info WHERE ResidentID=?");
                                pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
                                rs = pst.executeQuery();

                                if (rs.next()) {
                                    pst = conn.prepareStatement("SELECT * FROM barangay_purok WHERE Purok=?");
                                    pst.setString(1, rs.getString("Purok"));
                                    rs = pst.executeQuery();

                                    if (rs.next()) {
                                        String purok = rs.getString("Purok");
                                        if (rs.getInt("Population") == 1) {
                                            pst = conn.prepareStatement("DELETE FROM barangay_purok WHERE Purok=?");
                                            pst.setString(1, purok);
                                            pst.executeUpdate();
                                        } else {
                                            pst = conn.prepareStatement("UPDATE barangay_purok SET Population=Population-1 WHERE Purok=?");
                                            pst.setString(1, purok);
                                            pst.executeUpdate();
                                        }
                                    }
                                }
                                StoreToDatabase db = new StoreToDatabase();
                                try {
                                    String firstName = tfFirstName.getText();
                                    String lastName = tfLastName.getText();
                                    String midName = tfMidName.getText();
                                    String birthDate = datePicker.getValue().toString();
                                    String suffix = tfSuffix.getText();
                                    String age = tfAge.getText();
                                    String sex = sex();
                                    String civilStatus = cbCivilStatus.getSelectionModel().getSelectedItem();
                                    String employed = employed();
                                    String student = student();
                                    String lgbtq = lgbtq();
                                    String voters =voters();
                                    String solo = solo();
                                    String senior = seniorCitizen();
                                    String educ = cbEducationalAttainment.getSelectionModel().getSelectedItem();
                                    String profPicPath = profPic.getImage().getUrl();
                                    String job = tfJob.getText();
                                    String purok = cbPurok.getSelectionModel().getSelectedItem();
                                    String block = tfBlock.getText();
                                    String lot = tfLot.getText();

                                    db.updateRegister(firstName, midName, lastName, suffix, birthDate, age, sex, lgbtq, senior, solo, block, lot, purok, employed, job, student, educ, profPicPath, civilStatus, voters);

                                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Register record successfully updated.");
                                    alert.setTitle("Success");
                                    Toolkit.getDefaultToolkit().beep();
                                    Optional<ButtonType> result = alert.showAndWait();

                                    if (result.isPresent() && result.get() == ButtonType.OK) {
                                        ((Button)event.getSource()).getScene().getWindow().hide();
                                    }
                                } catch (SQLException e) {
                                    throw new RuntimeException(e);
                                }
                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }

    boolean verifyData() {
        if (tfFirstName.getText().isEmpty() && tfMidName.getText().isEmpty() && tfLastName.getText().isEmpty() && tfSuffix.getText().isEmpty()) {
            alertError("Your name fields are empty", "Input Error");
        } else if (!(tfFirstName.getText().isEmpty() && tfMidName.getText().isEmpty() && tfLastName.getText().isEmpty() && tfSuffix.getText().isEmpty())) {
            if (!(checkbNoMidName.isSelected())) {
                if (tfMidName.getText().isEmpty()) {
                    alertError("Your middle name is required", "Input Error");
                } else {
                    if(isNumeric(tfFirstName.getText())) {
                        alertError("Your first name only allows alphabetical letters", "Input Error");
                    } else {
                        if (isNumeric(tfMidName.getText())) {
                            alertError("Your middle name only allows alphabetical letters", "Input Error");
                        } else {
                            if (isNumeric(tfLastName.getText())) {
                                alertError("Your last name only allows alphabetical letters", "Input Error");
                            } else {
                                if (!(tfSuffix.getText().isEmpty())) {
                                    if (isNumeric(tfSuffix.getText())) {
                                        alertError("Your suffix only allows alphabetical letters", "Input Error");
                                    } else {
                                        return true;
                                    }
                                } else {
                                    return true;
                                }
                            }
                        }
                    }
                }
            } else if (checkbNoMidName.isSelected()) {
                if(isNumeric(tfFirstName.getText())) {
                    alertError("Your first name only allows alphabetical letters", "Input Error");
                } else {
                    if (isNumeric(tfMidName.getText())) {
                        alertError("Your middle name only allows alphabetical letters", "Input Error");
                    } else {
                        if (isNumeric(tfLastName.getText())) {
                            alertError("Your last name only allows alphabetical letters", "Input Error");
                        } else {
                            if (!(tfSuffix.getText().isEmpty())) {
                                if (isNumeric(tfSuffix.getText())) {
                                    alertError("Your suffix only allows alphabetical letters", "Input Error");
                                } else {
                                    return true;
                                }
                            } else {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    boolean verifyDataTwo() throws MalformedURLException {
        if (datePicker.getValue() == null) {
            alertError("Your birth date is empty.", "Input Error");
        } else {
            if (tfAge.getText().isEmpty()) {
                alertError("Your age is empty", "Input Error");
            } else {
                if (cbCivilStatus.getSelectionModel().isSelected(-1)) {
                    alertError("Your civil status input is null", "Input Error");
                } else {
                    if (!(rbMale.isSelected() || rbFemale.isSelected())) {
                        alertError("Your sex selection is empty", "Input Error");
                    } else {
                        if (!(rbNoLGBTQ.isSelected() || rbYesLGBTQ.isSelected())) {
                            alertError("Your lgbtq selection is empty", "Input Error");
                        } else {
                            if (!(rbYesSenior.isSelected() || rbNoSenior.isSelected())) {
                                alertError("Your senior selection is empty", "Input Error");
                            } else {
                                if (tfBlock.getText().isEmpty() && tfBlock.getText().isEmpty() && cbPurok.getSelectionModel().isSelected(-1)) {
                                    alertError("Your block, lot, and purok is empty", "Input Error");
                                } else if ((tfBlock.getText().isEmpty() || tfLot.getText().isEmpty()) && cbPurok.getSelectionModel().isSelected(-1))  {
                                    alertError("Either your block or lot is empty", "Input Error");
                                } else if (!(tfBlock.getText().isEmpty() && tfLot.getText().isEmpty()) && cbPurok.getSelectionModel().isSelected(-1)) {
                                    alertError("Your purok is empty", "Input Error");
                                } else if (!(tfBlock.getText().isEmpty() && tfLot.getText().isEmpty() && cbPurok.getSelectionModel().getSelectedItem() != null)) {
                                    if (!(rbYesVoter.isSelected() || rbNoVoter.isSelected())) {
                                        alertError("Your voter selection is empty", "Input Error");
                                    } else {
                                        if (!(rbYesEmployed.isSelected() || rbNoEmployed.isSelected())) {
                                            alertError("Your employed selection is empty", "Input Error");
                                        } else {
                                            if (rbYesEmployed.isSelected()) {
                                                if (tfJob.getText().isEmpty()) {
                                                    alertError("Your job is empty", "Input Error");
                                                } else {
                                                    if (!(rbYesStudent.isSelected() || rbNoStudent.isSelected())) {
                                                        alertError("Your student selection is empty", "Input Error");
                                                    } else {
                                                        if (cbEducationalAttainment.getSelectionModel().isSelected(-1)) {
                                                            alertError("Your educational attainment selection is empty", "Input Error");
                                                        } else {
                                                            URLGetRoot t = new URLGetRoot();
                                                            if (Objects.equals(profPic.getImage(), new Image(t.transfer("src/main/resources/images/emptyuserprofile.png").toExternalForm()))) {
                                                                alertError("Your image is required.", "Input Error");
                                                            } else {
                                                                return true;
                                                            }
                                                        }
                                                    }
                                                }
                                            } else if (rbNoEmployed.isSelected()){
                                                if (!(rbYesStudent.isSelected() || rbNoStudent.isSelected())) {
                                                    alertError("Your student selection is empty", "Input Error");
                                                } else {
                                                    if (cbEducationalAttainment.getSelectionModel().isSelected(-1)) {
                                                        alertError("Your educational attainment selection is empty", "Input Error");
                                                    } else {
                                                        URLGetRoot t = new URLGetRoot();
                                                        if (Objects.equals(profPic.getImage(), new Image(t.transfer("src/main/resources/images/emptyuserprofile.png").toExternalForm()))) {
                                                            alertError("Your image is required.", "Input Error");
                                                        } else {
                                                            return true;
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


    public void goBack() {
        btnBack.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to go back? Any unsaved data will be lost.");
                Toolkit.getDefaultToolkit().beep();
                Optional<ButtonType> result = alert.showAndWait();

                if (result.isPresent() && result.get() == ButtonType.OK) {
                    ((Button)event.getSource()).getScene().getWindow().hide();
                } else {
                    event.consume();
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

    boolean isNumeric(String value) {
        try {
            Long.parseLong(value);
            return true;
        } catch (NumberFormatException r) {
            return false;
        }
    }
}