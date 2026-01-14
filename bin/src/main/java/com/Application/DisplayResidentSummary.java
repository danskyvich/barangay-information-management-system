package com.Application;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.sql.*;
import java.util.Objects;
import java.util.ResourceBundle;

public class DisplayResidentSummary implements Initializable {
    @FXML
    private ImageView profPic;
    @FXML
    private Label lblName, lblAge, lblSex, lblBirthday, lblJob, lblEmployed, lblVoter, lblStudent, lblSolo, lblAddress, lblEducationalAttainment, lblLGBTQ, lblCivil;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public DisplayResidentSummary() throws SQLException {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            pst = conn.prepareStatement("SELECT * FROM resident_info WHERE ResidentID=?");
            pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
            rs = pst.executeQuery();

            if (rs.next()) {
                lblName.setText((rs.getString("FirstName") + " " + rs.getString("MiddleName") + " " + rs.getString("LastName") + " " + rs.getString("Suffix")).trim());
                lblAge.setText(rs.getString("Age"));
                lblSex.setText(rs.getString("Sex"));
                lblBirthday.setText(rs.getString("BirthDate"));
                if (Objects.equals(rs.getString("Employed"), "No")) {
                    lblJob.setText("Not employed");
                } else {
                    lblJob.setText(rs.getString("Job"));
                }
                lblEmployed.setText(rs.getString("Employed"));
                lblVoter.setText(rs.getString("Voter"));
                lblStudent.setText(rs.getString("Student"));
                lblSolo.setText(rs.getString("SoloParent"));
                lblAddress.setText("Block. " + rs.getString("Block") + ", Lot. " + rs.getString("Lot") + ", " + rs.getString("Purok"));
                lblEducationalAttainment.setText(rs.getString("EducAttainment"));
                lblLGBTQ.setText(rs.getString("Lgbtq"));
                lblCivil.setText(rs.getString("CivilStatus"));
                URL path = rs.getURL("ProfilePicPath");
                profPic.setImage(new Image(path.toExternalForm()));

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
}
