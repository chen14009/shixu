package com.training.model;

import java.util.Date;

public class Announcement {
    private int annoId;
    private String title;
    private String content;
    private String teaId;
    private String teaName;
    private Date publishTime;
    private int targetType;
    private String targetDesc;
    private int receiverCount;
    private int readCount;

    public Announcement() {}

    public Announcement(int annoId, String title, String content, String teaId,
                        Date publishTime, int targetType, String targetDesc) {
        this.annoId = annoId;
        this.title = title;
        this.content = content;
        this.teaId = teaId;
        this.publishTime = publishTime;
        this.targetType = targetType;
        this.targetDesc = targetDesc;
    }

    public int getAnnoId() { return annoId; }
    public void setAnnoId(int annoId) { this.annoId = annoId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getTeaId() { return teaId; }
    public void setTeaId(String teaId) { this.teaId = teaId; }
    public String getTeaName() { return teaName; }
    public void setTeaName(String teaName) { this.teaName = teaName; }
    public Date getPublishTime() { return publishTime; }
    public void setPublishTime(Date publishTime) { this.publishTime = publishTime; }
    public int getTargetType() { return targetType; }
    public void setTargetType(int targetType) { this.targetType = targetType; }
    public String getTargetDesc() { return targetDesc; }
    public void setTargetDesc(String targetDesc) { this.targetDesc = targetDesc; }
    public int getReceiverCount() { return receiverCount; }
    public void setReceiverCount(int receiverCount) { this.receiverCount = receiverCount; }
    public int getReadCount() { return readCount; }
    public void setReadCount(int readCount) { this.readCount = readCount; }

    public String getTargetTypeText() {
        return switch (targetType) {
            case 1 -> "全体学生";
            case 2 -> "我负责的所有团队";
            case 3 -> "指定团队学生";
            default -> "未知";
        };
    }
}
