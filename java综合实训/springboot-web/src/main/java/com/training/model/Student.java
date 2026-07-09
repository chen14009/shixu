package com.training.model;

public class Student {
    private String stuId;
    private String stuName;
    private String college;
    private String major;
    private String password;
    private Integer teamId;
    private String isLeader;

    public Student() {}

    public Student(String stuId, String stuName, String college, String major, String password, Integer teamId, String isLeader) {
        this.stuId = stuId;
        this.stuName = stuName;
        this.college = college;
        this.major = major;
        this.password = password;
        this.teamId = teamId;
        this.isLeader = isLeader;
    }

    public String getStuId() { return stuId; }
    public void setStuId(String stuId) { this.stuId = stuId; }
    public String getStuName() { return stuName; }
    public void setStuName(String stuName) { this.stuName = stuName; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Integer getTeamId() { return teamId; }
    public void setTeamId(Integer teamId) { this.teamId = teamId; }
    public String getIsLeader() { return isLeader; }
    public void setIsLeader(String isLeader) { this.isLeader = isLeader; }

    public String getIsLeaderText() {
        return "1".equals(isLeader) ? "是" : "否";
    }
}