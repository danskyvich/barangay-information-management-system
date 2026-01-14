package com.Application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ResourceBundle;
import java.sql.Connection;
import java.sql.DriverManager;

public class MainPane implements Initializable {
    @FXML
    private Label lblPopulation, lblVoters, lblLGBTQ, lblLGBTQPercent, lblEmployed, lblEmployedPercent, lblStudent, lblStudentPercent, lblPreschool, lblHSLevel, lblHSGraduate, lblElemLevel, lblElemGraduate, lblUndergraduate, lblGraduate, lblVocational, lblAttend, lblHomeschooled, lblPostgraduate;
    @FXML
    private Label lblSeniorPercent, lblSenior, lblVaccinated, lblVaccinatedPercent, lblUnvaccinated, lblUnvaccinatedPercent, lblPWD, lblPWDPercent, lblSolo, lblSoloPercent, lblMale, lblFemale, lblMalePercent, lblFemalePercent, usernameHere, topDate, timezoneLabel, lblClock, lblRole;
    @FXML
    private TableView<StreetInfo> tblePurok;
    @FXML
    private TableColumn<StreetInfo, String> colPop, colPurok;
    @FXML
    private TextField tfSearch;
    @FXML
    private ImageView dynamicIcon;
    @FXML
    private Label welcomeDashboard;

    BigDecimal hundred = new BigDecimal(100);

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public MainPane() throws SQLException {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //greetings thru time and dynamic icon changes
        int hour = LocalDateTime.now().getHour();
        if (hour >= 0 && hour < 12) {
            welcomeDashboard.setText("Good Morning,");
            Image sun = new Image(getClass().getResourceAsStream("/images/sun.png"));
            dynamicIcon.setImage(sun);
        } else if (hour >= 12 && hour < 18) {
            welcomeDashboard.setText("Good Afternoon,");
            Image afternoon = new Image(getClass().getResourceAsStream("/images/afternoon.png"));
            dynamicIcon.setImage(afternoon);
        } else if (hour >= 18 && hour <= 23) {
            welcomeDashboard.setText("Good Evening,");
            Image evening = new Image(getClass().getResourceAsStream("/images/moon.png"));
            dynamicIcon.setImage(evening);
        }

        try {
            pst = conn.prepareStatement("SELECT Count(*) FROM resident_info");
            rs = pst.executeQuery();

            if (rs.next()) {
                lblPopulation.setText(rs.getString(1));
                BigDecimal pop = rs.getBigDecimal(1);

                if (Integer.parseInt(pop.toString()) > 0) {
                    pst = conn.prepareStatement("SELECT Count(Voter) FROM resident_info WHERE Voter='Yes'");
                    rs = pst.executeQuery();
                    if (rs.next()) {
                        lblVoters.setText(rs.getString(1));
                    }

                    pst = conn.prepareStatement("SELECT Count(Lgbtq) FROM resident_info WHERE Lgbtq='Yes'");
                    rs = pst.executeQuery();
                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblLGBTQ, lblLGBTQPercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(Employed) FROM resident_info WHERE Employed='Yes'");
                    rs = pst.executeQuery();
                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblEmployed, lblEmployedPercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(Student) FROM resident_info WHERE Student='Yes'");
                    rs = pst.executeQuery();
                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblStudent, lblStudentPercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(Vaccinated) FROM resident_medical_info WHERE Vaccinated='Yes'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblVaccinated, lblVaccinatedPercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(Vaccinated) FROM resident_medical_info WHERE Vaccinated='No'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblUnvaccinated, lblUnvaccinatedPercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(SeniorCitizen) FROM resident_info WHERE SeniorCitizen='Yes'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblSenior, lblSeniorPercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(Pwd) FROM resident_medical_info WHERE Pwd='Yes'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblPWD, lblPWDPercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(SoloParent) FROM resident_info WHERE SoloParent='Yes'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblSolo, lblSoloPercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(Sex) FROM resident_info WHERE Sex='Male'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblMale, lblMalePercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(Sex) FROM resident_info WHERE Sex='Female'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        setValueAndPercentagesTandem(lblFemale, lblFemalePercent, rs.getInt(1),pop);
                    }

                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='Preschool'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblPreschool.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='Homeschooled'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblHomeschooled.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='Vocational'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblVocational.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='Elementary Level'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblElemLevel.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='Elementary Graduate'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblElemGraduate.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='High School Level'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblHSLevel.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='High School Graduate'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblHSGraduate.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='College Undergraduate'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblUndergraduate.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='College Graduate'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblGraduate.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='Postgraduate'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblPostgraduate.setText(rs.getString(1));
                    }
                    pst = conn.prepareStatement("SELECT Count(EducAttainment) FROM resident_info WHERE EducAttainment='Didnt attend formal education'");
                    rs = pst.executeQuery();

                    if (rs.next()) {
                        lblAttend.setText(rs.getString(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        try {
            ObservableList<StreetInfo> streets = FXCollections.observableArrayList();
            pst = conn.prepareStatement("SELECT * FROM barangay_purok");
            rs = pst.executeQuery();

            while (rs.next()) {
                String purok = rs.getString(1);
                String pop = rs.getString(2);

                streets.add(new StreetInfo(purok, pop));
            }

            colPurok.setCellValueFactory(new PropertyValueFactory<>("Purok"));
            colPop.setCellValueFactory(new PropertyValueFactory<>("Population"));
            tblePurok.setItems(streets);

            FilteredList<StreetInfo> filterStreets = new FilteredList<>(streets, b -> true);
            tfSearch.textProperty().addListener((observable, oldValue, newValue) -> {
                filterStreets.setPredicate(streetInf -> {
                    if (newValue.isEmpty() || newValue.isBlank()) {
                        return true;
                    }
                    String keyword = newValue.toLowerCase();

                    if (streetInf.getPopulation().contains(keyword)) {
                        return true;
                    } else if (streetInf.getPopulation().contains(keyword.toLowerCase())) {
                        return true;
                    } else {
                        return false;
                    }
                });
            });

            SortedList<StreetInfo> sortedList = new SortedList<>(streets);
            sortedList.comparatorProperty().bind(tblePurok.comparatorProperty());
            tblePurok.setItems(sortedList);

            tblePurok.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void setValueAndPercentagesTandem(Label nonPercentage, Label withPercentage, int value, BigDecimal whole) {
        nonPercentage.setText(String.valueOf(value));
        withPercentage.setText((calculatePercentages(convertIntToBigDecimal(value), whole)) + "%");
    }

    public BigDecimal calculatePercentages(BigDecimal part, BigDecimal whole) {
        return part.divide(whole, 2, RoundingMode.HALF_UP).multiply(hundred);
    }

    public BigDecimal convertIntToBigDecimal(int value) {
        return BigDecimal.valueOf(value);
    }
}
