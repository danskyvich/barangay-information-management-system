package com.Application;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class DisplayMedicalSummary implements Initializable {
    @FXML
    private Label lblName, lblBloodType, lblPwd, lblVaccinated, lblProv, lblHeight, lblWeight, lblReg, lblInsuranceID, lblModality;
    @FXML
    private TextArea taAss,taObj, taSubj, taPlan, taMed, taVacc, taDis, taNotes;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public DisplayMedicalSummary() throws SQLException {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            pst = conn.prepareStatement("SELECT * FROM resident_medical_info WHERE ResidentID=?");
            pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
            rs = pst.executeQuery();
            if (rs.next()) {
                lblName.setText(rs.getString("Name"));
                lblBloodType.setText(rs.getString("BloodType"));
                lblPwd.setText(rs.getString("Pwd"));
                lblVaccinated.setText(rs.getString("Vaccinated"));
                lblProv.setText(rs.getString("provider"));
                lblHeight.setText(rs.getString("HeightCm"));
                lblWeight.setText(rs.getString("WeightKg"));
                lblReg.setText(rs.getString("MedicalRegDate"));
                lblInsuranceID.setText(rs.getString("InsuranceID"));
                lblModality.setText(rs.getString("ModalityCode"));
                taAss.setText(rs.getString("Assessment"));
                taObj.setText(rs.getString("Objective"));
                taSubj.setText(rs.getString("Subjective"));
                taPlan.setText(rs.getString("TreatmentPlan"));
                taMed.setText(rs.getString("Medications"));
                taVacc.setText(rs.getString("Vaccines"));
                taNotes.setText(rs.getString("AdditionalNotes"));
                taDis.setText(rs.getString("PwdDisability"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
