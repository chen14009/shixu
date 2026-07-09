package com.training.model;

import java.util.Date;

public class AnnouncementReceiver {
    private int id;
    private int annoId;
    private String stuId;
    private String stuName;
    private String isRead;
    private Date readTime;

    public AnnouncementReceiver() {}

    public AnnouncementReceiver(int id, int annoId, String stuId, String isRead, Date readTime) {
        this.id = id;
        this.annoId = annoId;
        this.stuId = stuId;
        this.isRead = isRead;
        this.readTime = readTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAnnoId() { return annoId; }
    public void setAnnoId(int annoId) { this.annoId = annoId; }
    public String getStuId() { return stuId; }
    public void setStuId(String stuId) { this.stuId = stuId; }
    public String getStuName() { return stuName; }
    public void setStuName(String stuName) { this.stuName = stuName; }
    public String getIsRead() { return isRead; }
    public void setIsRead(String isRead) { this.isRead = isRead; }
    public Date getReadTime() { return readTime; }
    public void setReadTime(Date readTime) { this.readTime = readTime; }
}
