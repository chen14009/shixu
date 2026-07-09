package com.training.model;

import java.util.Date;

public class DevLogHistory {
    private int logId;
    private String stuId;
    private Date submitTime;
    private String devLog;
    private String filePath;

    public DevLogHistory() {}

    public DevLogHistory(int logId, String stuId, Date submitTime, String devLog, String filePath) {
        this.logId = logId;
        this.stuId = stuId;
        this.submitTime = submitTime;
        this.devLog = devLog;
        this.filePath = filePath;
    }

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }
    public String getStuId() { return stuId; }
    public void setStuId(String stuId) { this.stuId = stuId; }
    public Date getSubmitTime() { return submitTime; }
    public void setSubmitTime(Date submitTime) { this.submitTime = submitTime; }
    public String getDevLog() { return devLog; }
    public void setDevLog(String devLog) { this.devLog = devLog; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}