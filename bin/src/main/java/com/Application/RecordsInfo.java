package com.Application;

public class RecordsInfo {
    String id;
    String name;
    String sex;
    String birth;
    String age;
    String address;
    String student;
    String educ;
    String lgbtq;
    String employed;
    String voter;
    String civil;
    String solo;

    public RecordsInfo(String id, String name, String sex, String age, String birth, String address, String student, String educ, String lgbtq, String employed, String voter, String civil, String solo) {
        this.id = id;
        this.name = name;
        this.sex = sex;
        this.birth = birth;
        this.age = age;
        this.address = address;
        this.student = student;
        this.educ = educ;
        this.lgbtq = lgbtq;
        this.employed = employed;
        this.voter = voter;
        this.civil = civil;
        this.solo = solo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getBirth() {
        return birth;
    }

    public void setBirth(String birth) {
        this.birth = birth;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getStudent() {
        return student;
    }

    public void setStudent(String student) {
        this.student = student;
    }

    public String getEduc() {
        return educ;
    }

    public void setEduc(String educ) {
        this.educ = educ;
    }

    public String getLgbtq() {
        return lgbtq;
    }

    public void setLgbtq(String lgbtq) {
        this.lgbtq = lgbtq;
    }

    public String getEmployed() {
        return employed;
    }

    public void setEmployed(String employed) {
        this.employed = employed;
    }

    public String getVoter() {
        return voter;
    }

    public void setVoter(String voter) {
        this.voter = voter;
    }

    public String getCivil() {
        return civil;
    }

    public void setCivil(String civil) {
        this.civil = civil;
    }

    public String getSolo() {
        return solo;
    }

    public void setSolo(String solo) {
        this.solo = solo;
    }
}
