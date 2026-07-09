package com.training.service;

import com.training.model.ProjectTitle;
import com.training.model.Student;
import com.training.model.Team;
import com.training.repository.ProjectRepository;
import com.training.repository.StudentRepository;
import com.training.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final StudentRepository studentRepository;
    private final ProjectRepository projectRepository;

    public TeamService(TeamRepository teamRepository, StudentRepository studentRepository,
                       ProjectRepository projectRepository) {
        this.teamRepository = teamRepository;
        this.studentRepository = studentRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public int createTeam(String teamName, String leaderStuId) {
        if (teamRepository.existsTeamName(teamName)) {
            throw new IllegalArgumentException("队名已存在");
        }
        if (!studentRepository.existsStudent(leaderStuId)) {
            throw new IllegalArgumentException("学号不存在");
        }
        Student leader = studentRepository.getStudentById(leaderStuId);
        if (leader.getTeamId() != null) {
            throw new IllegalArgumentException("该学生已加入其他队伍，不能创建新队伍");
        }
        int teamId = teamRepository.createTeam(teamName);
        studentRepository.updateStudentTeam(leaderStuId, teamId, "1");
        return teamId;
    }

    @Transactional
    public void joinTeam(int teamId, String stuId) {
        if (!studentRepository.existsStudent(stuId)) {
            throw new IllegalArgumentException("学号不存在");
        }
        Team team = teamRepository.getTeamById(teamId);
        if (team == null) {
            throw new IllegalArgumentException("队伍不存在");
        }
        Student student = studentRepository.getStudentById(stuId);
        if (student.getTeamId() != null) {
            throw new IllegalArgumentException("该学生已加入其他队伍");
        }
        studentRepository.updateStudentTeam(stuId, teamId, "0");
    }

    public boolean isTeamLeader(String stuId, int teamId) {
        try {
            Student student = studentRepository.getStudentById(stuId);
            return student != null && "1".equals(student.getIsLeader())
                    && student.getTeamId() != null && student.getTeamId() == teamId;
        } catch (Exception e) {
            return false;
        }
    }

    @Transactional
    public boolean selectProject(int teamId, int projId) {
        Team team = teamRepository.getTeamById(teamId);
        if (team == null) {
            throw new IllegalArgumentException("团队不存在");
        }
        if (team.getProjId() != null) {
            throw new IllegalArgumentException("该团队已选择课题");
        }
        teamRepository.updateTeamProject(teamId, projId);
        return true;
    }

    public List<Team> getAllTeams() {
        return teamRepository.getAllTeams();
    }

    public Team getTeamById(int teamId) {
        return teamRepository.getTeamById(teamId);
    }

    public List<Student> getTeamMembers(int teamId) {
        return studentRepository.getStudentsByTeamId(teamId);
    }

    @Transactional
    public void leaveTeam(String stuId) {
        Student student = studentRepository.getStudentById(stuId);
        if (student == null || student.getTeamId() == null) {
            throw new IllegalArgumentException("该学生未加入任何队伍");
        }
        
        int teamId = student.getTeamId();
        boolean isLeader = "1".equals(student.getIsLeader());
        
        studentRepository.leaveTeam(stuId);
        
        if (isLeader) {
            List<Student> remainingMembers = studentRepository.getStudentsByTeamId(teamId);
            if (remainingMembers.isEmpty()) {
                Team team = teamRepository.getTeamById(teamId);
                if (team != null && team.getProjId() != null) {
                    projectRepository.updateProjectStatus(team.getProjId(), 1);
                }
                teamRepository.deleteTeam(teamId);
            } else {
                Student newLeader = remainingMembers.get(0);
                studentRepository.updateStudentTeam(newLeader.getStuId(), teamId, "1");
            }
        }
    }

    public ProjectTitle getTeamProject(Integer projId) {
        if (projId == null) return null;
        try {
            return projectRepository.getProjectById(projId);
        } catch (Exception e) {
            return null;
        }
    }
}