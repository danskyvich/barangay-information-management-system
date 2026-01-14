package com.Application;

import java.sql.*;

public class StoreToDatabase {

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public StoreToDatabase() throws SQLException {
    }

    public void register(String firstName, String middleName, String lastName, String suffix, String birthDate, String age, String sex, String lgbtq, String senior, String solo, String block, String lot, String Purok, String employed, String job, String student, String educAttainment, String profPic, String civilStatus, String voter) throws SQLException {
        pst = conn.prepareStatement("INSERT INTO resident_info (FirstName, MiddleName, LastName, Suffix, BirthDate, Age,Sex, Lgbtq, SeniorCitizen, SoloParent, Block, Lot, Purok, Employed, Job, Student, EducAttainment, ProfilePicPath, CivilStatus, Voter) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
        pst.setString(1, firstName);
        pst.setString(2, middleName);
        pst.setString(3, lastName);
        pst.setString(4, suffix);
        pst.setString(5, birthDate);
        pst.setString(6, age);
        pst.setString(7, sex);
        pst.setString(8, lgbtq);
        pst.setString(9, senior);
        pst.setString(10, solo);
        pst.setString(11, block);
        pst.setString(12, lot);
        pst.setString(13, Purok);
        pst.setString(14, employed);
        pst.setString(15, job);
        pst.setString(16, student);
        pst.setString(17, educAttainment);
        pst.setString(18, profPic);
        pst.setString(19, civilStatus);
        pst.setString(20, voter);
        pst.executeUpdate();
        rs = pst.getGeneratedKeys();

        if (rs.next()) {
            int resID = rs.getInt(1);
            int newID = resID + 100;

            pst = conn.prepareStatement("UPDATE resident_info SET ResidentID=? WHERE ID=?");
            pst.setInt(1, newID);
            pst.setInt(2, resID);
            pst.executeUpdate();

            ResidentIDToken.getInstance().setResidentID(newID);
        }

        pst = conn.prepareStatement("SELECT Purok FROM resident_info WHERE ResidentID=?");
        pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
        rs = pst.executeQuery();

        if (rs.next()) {
            PurokToken.getInstance().setPurok(rs.getString("Purok"));
            pst = conn.prepareStatement("SELECT Purok FROM barangay_purok WHERE Purok=?");
            pst.setString(1, Purok);
            rs = pst.executeQuery();

            if (rs.next()) {
                pst = conn.prepareStatement("UPDATE barangay_purok SET Population=Population+1 WHERE Purok=?");
                pst.setString(1, PurokToken.getInstance().getPurok());
                pst.executeUpdate();
            } else {
                pst = conn.prepareStatement("INSERT INTO barangay_purok (Purok, Population) VALUES (?,?)");
                pst.setString(1, Purok);
                pst.setInt(2, 1);
                pst.executeUpdate();
            }
        }
    }

    public void medical(String weight, String height, String pwd, String vacc, String blood, String prov, String plan, String subj, String obj, String ass, String session, String duration, String regDate, String name, String notes, String med, String vaccines, String disability, String insurance, String mod) throws SQLException {
        pst = conn.prepareStatement("INSERT INTO resident_medical_info (ResidentID, WeightKg, HeightCm, Pwd, Vaccinated, BloodType, Provider, TreatmentPlan, Subjective, Objective, Assessment, SessionType, Duration, MedicalRegDate, Name, AdditionalNotes, Medications, Vaccines, PwdDisability, InsuranceID, ModalityCode) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
        pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
        pst.setString(2, weight);
        pst.setString(3, height);
        pst.setString(4, pwd);
        pst.setString(5, vacc);
        pst.setString(6, blood);
        pst.setString(7, prov);
        pst.setString(8, plan);
        pst.setString(9, subj);
        pst.setString(10, obj);
        pst.setString(11, ass);
        pst.setString(12, session);
        pst.setString(13, duration);
        pst.setString(14, regDate);
        pst.setString(15, name);
        pst.setString(16, notes);
        pst.setString(17, med);
        pst.setString(18, vaccines);
        pst.setString(19, disability);
        pst.setString(20, insurance);
        pst.setString(21, mod);
        pst.executeUpdate();
    }

    public void updateRegister(String firstName, String middleName, String lastName, String suffix, String birthDate, String age, String sex, String lgbtq, String senior, String solo, String block, String lot, String Purok, String employed, String job, String student, String educAttainment, String profPic, String civilStatus, String voter) throws SQLException {
        pst = conn.prepareStatement("UPDATE resident_info SET FirstName=?, MiddleName=?, LastName=?, Suffix=?, BirthDate=?, Age=?,Sex=?, Lgbtq=?, SeniorCitizen=?, SoloParent=?, Block=?, Lot=?, Purok=?, Employed=?, Job=?, Student=?, EducAttainment=?, ProfilePicPath=?, CivilStatus=?, Voter=? WHERE ResidentID=?");
        pst.setString(1, firstName);
        pst.setString(2, middleName);
        pst.setString(3, lastName);
        pst.setString(4, suffix);
        pst.setString(5, birthDate);
        pst.setString(6, age);
        pst.setString(7, sex);
        pst.setString(8, lgbtq);
        pst.setString(9, senior);
        pst.setString(10, solo);
        pst.setString(11, block);
        pst.setString(12, lot);
        pst.setString(13, Purok);
        pst.setString(14, employed);
        pst.setString(15, job);
        pst.setString(16, student);
        pst.setString(17, educAttainment);
        pst.setString(18, profPic);
        pst.setString(19, civilStatus);
        pst.setString(20, voter);
        pst.setInt(21, ResidentIDToken.getInstance().getResidentID());
        pst.executeUpdate();

        pst = conn.prepareStatement("SELECT Purok FROM resident_info WHERE ResidentID=?");
        pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
        rs = pst.executeQuery();

        if (rs.next()) {
            PurokToken.getInstance().setPurok(rs.getString("Purok"));
            pst = conn.prepareStatement("SELECT Purok FROM barangay_purok WHERE Purok=?");
            pst.setString(1, PurokToken.getInstance().getPurok());
            rs = pst.executeQuery();

            if (rs.next()) {
                pst = conn.prepareStatement("UPDATE barangay_purok SET Population=Population+1 WHERE Purok=?");
                pst.setString(1, PurokToken.getInstance().getPurok());
                pst.executeUpdate();


            } else {
                pst = conn.prepareStatement("INSERT INTO barangay_purok (Purok, Population) VALUES (?,?)");
                pst.setString(1, Purok);
                pst.setInt(2, 1);
                pst.executeUpdate();
            }
        }
        pst = conn.prepareStatement("SELECT FirstName, MiddleName, LastName, Suffix FROM resident_info WHERE ResidentID=?");
        pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
        rs = pst.executeQuery();

        if (rs.next()) {
            String name = (rs.getString("FirstName") + " " + rs.getString("MiddleName") + " " + rs.getString("LastName") + " " + rs.getString("Suffix")).trim();
            pst = conn.prepareStatement("UPDATE resident_medical_info SET Name=? WHERE ResidentID=?");
            pst.setString(1, name);
            pst.setInt(2, ResidentIDToken.getInstance().getResidentID());
            pst.executeUpdate();
        }

    }

    public void updateMedical(String weight, String height, String pwd, String vacc, String blood, String prov, String plan, String subj, String obj, String ass, String session, String duration, String regDate, String name, String notes, String med, String vaccines, String disability, String insurance, String mod) throws SQLException {
        pst = conn.prepareStatement("UPDATE resident_medical_info SET ResidentID=?, WeightKg=?, HeightCm=?, Pwd=?, Vaccinated=?, BloodType=?, Provider=?, TreatmentPlan=?, Subjective=?, Objective=?, Assessment=?, SessionType=?, Duration=?, MedicalRegDate=?, Name=?, AdditionalNotes=?, Medications=?, Vaccines=?, PwdDisability=?, InsuranceID=?, ModalityCode=? WHERE ResidentID=?");
        pst.setInt(1, ResidentIDToken.getInstance().getResidentID());
        pst.setString(2, weight);
        pst.setString(3, height);
        pst.setString(4, pwd);
        pst.setString(5, vacc);
        pst.setString(6, blood);
        pst.setString(7, prov);
        pst.setString(8, plan);
        pst.setString(9, subj);
        pst.setString(10, obj);
        pst.setString(11, ass);
        pst.setString(12, session);
        pst.setString(13, duration);
        pst.setString(14, regDate);
        pst.setString(15, name);
        pst.setString(16, notes);
        pst.setString(17, med);
        pst.setString(18, vaccines);
        pst.setString(19, disability);
        pst.setString(20, insurance);
        pst.setString(21, mod);
        pst.setInt(22, ResidentIDToken.getInstance().getResidentID());
        pst.executeUpdate();
    }
}