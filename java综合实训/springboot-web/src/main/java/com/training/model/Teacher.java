package com.training.model;

public class Teacher {
    private String teaId;
    private String teaName;
    private String title;
    private String college;
    private String major;
    private String password;

    public Teacher() {}

    public Teacher(String teaId, String teaName, String title, String college, String major, String password) {
        this.teaId = teaId;
        this.teaName = teaName;
        this.title = title;
        this.college = college;
        this.major = major;
        this.password = password;
    }

    public String getTeaId() { return teaId; }
    public void setTeaId(String teaId) { this.teaId = teaId; }
    public String getTeaName() { return teaName; }
    public void setTeaName(String teaName) { this.teaName = teaName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}