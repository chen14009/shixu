package com.training.model;

import java.util.Date;

public class AttendanceRecord {
    private int logId;
    private String stuId;
    private Date recordDate;
    private String signStatus;
    private String devLog;
    private String filePath;

    public AttendanceRecord() {}

    public AttendanceRecord(int logId, String stuId, Date recordDate, String signStatus, String devLog, String filePath) {
        this.logId = logId;
        this.stuId = stuId;
        this.recordDate = recordDate;
        this.signStatus = signStatus;
        this.devLog = devLog;
        this.filePath = filePath;
    }

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }
    public String getStuId() { return stuId; }
    public void setStuId(String stuId) { this.stuId = stuId; }
    public Date getRecordDate() { return recordDate; }
    public void setRecordDate(Date recordDate) { this.recordDate = recordDate; }
    public String getSignStatus() { return signStatus; }
    public void setSignStatus(String signStatus) { this.signStatus = signStatus; }
    public String getDevLog() { return devLog; }
    public void setDevLog(String devLog) { this.devLog = devLog; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getSignStatusText() {
        return "1".equals(signStatus) ? "已签到" : "未签到";
    }

    public String getRecordDateText() {
        if (recordDate == null) return "-";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(recordDate);
    }
}