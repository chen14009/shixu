package com.training.model;

import java.util.Date;

public class Team {
    private int teamId;
    private String teamName;
    private Integer projId;
    private Date createTime;

    public Team() {}

    public Team(int teamId, String teamName, Integer projId, Date createTime) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.projId = projId;
        this.createTime = createTime;
    }

    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public Integer getProjId() { return projId; }
    public void setProjId(Integer projId) { this.projId = projId; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}