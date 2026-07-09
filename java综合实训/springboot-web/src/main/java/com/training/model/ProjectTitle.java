package com.training.model;

public class ProjectTitle {
    private int projId;
    private String projName;
    private String content;
    private String teaId;
    private int status;
    private String filePath;

    public ProjectTitle() {}

    public ProjectTitle(int projId, String projName, String content, String teaId, int status) {
        this.projId = projId;
        this.projName = projName;
        this.content = content;
        this.teaId = teaId;
        this.status = status;
    }

    public ProjectTitle(int projId, String projName, String content, String teaId, int status, String filePath) {
        this.projId = projId;
        this.projName = projName;
        this.content = content;
        this.teaId = teaId;
        this.status = status;
        this.filePath = filePath;
    }

    public int getProjId() { return projId; }
    public void setProjId(int projId) { this.projId = projId; }
    public String getProjName() { return projName; }
    public void setProjName(String projName) { this.projName = projName; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getTeaId() { return teaId; }
    public void setTeaId(String teaId) { this.teaId = teaId; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getStatusText() {
        return switch (this.status) {
            case 0 -> "待审核";
            case 1 -> "审核通过(可选)";
            case 2 -> "已被选";
            default -> "未知";
        };
    }
}