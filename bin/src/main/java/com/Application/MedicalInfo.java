package com.Application;

public class MedicalInfo {
    String residentID;
    String regDate;
    String bloodType;
    String pwd;
    String vaccinated;
    String provider;
    String name;

    public MedicalInfo(String residentID, String regDate, String bloodType, String pwd, String vaccinated, String provider, String name) {
        this.bloodType = bloodType;
        this.pwd = pwd;
        this.vaccinated = vaccinated;
        this.regDate = regDate;
        this.residentID = residentID;
        this.provider = provider;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getResidentID() {
        return residentID;
    }

    public void setResidentID(String residentID) {
        this.residentID = residentID;
    }

    public String getRegDate() {
        return regDate;
    }

    public void setRegDate(String regDate) {
        this.regDate = regDate;
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public String getPwd() {
        return pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }

    public String getVaccinated() {
        return vaccinated;
    }

    public void setVaccinated(String vaccinated) {
        this.vaccinated = vaccinated;
    }
}
