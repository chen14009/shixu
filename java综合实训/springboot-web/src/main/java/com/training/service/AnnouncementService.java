package com.training.service;

import com.training.model.*;
import com.training.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final StudentRepository studentRepository;
    private final TeamRepository teamRepository;
    private final ProjectRepository projectRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository,
                               StudentRepository studentRepository,
                               TeamRepository teamRepository,
                               ProjectRepository projectRepository) {
        this.announcementRepository = announcementRepository;
        this.studentRepository = studentRepository;
        this.teamRepository = teamRepository;
        this.projectRepository = projectRepository;
    }

    public int publishToAllStudents(String title, String content, String teaId) {
        List<Student> allStudents = studentRepository.getAllStudents();
        List<String> stuIds = allStudents.stream()
                .map(Student::getStuId)
                .collect(Collectors.toList());

        int annoId = announcementRepository.createAnnouncement(title, content, teaId, 1, "全体学生");
        if (!stuIds.isEmpty()) {
            announcementRepository.addReceivers(annoId, stuIds);
        }
        return annoId;
    }

    public int publishToMyTeams(String title, String content, String teaId) {
        List<ProjectTitle> myProjects = projectRepository.getAllProjects().stream()
                .filter(p -> teaId.equals(p.getTeaId()))
                .collect(Collectors.toList());

        Set<Integer> myTeamIds = new HashSet<>();
        List<Team> allTeams = teamRepository.getAllTeams();
        for (ProjectTitle proj : myProjects) {
            for (Team team : allTeams) {
                if (team.getProjId() != null && team.getProjId() == proj.getProjId()) {
                    myTeamIds.add(team.getTeamId());
                }
            }
        }

        Set<String> stuIds = new HashSet<>();
        for (Integer teamId : myTeamIds) {
            List<Student> members = studentRepository.getStudentsByTeamId(teamId);
            for (Student s : members) {
                stuIds.add(s.getStuId());
            }
        }

        int annoId = announcementRepository.createAnnouncement(title, content, teaId, 2,
                "我负责的所有团队（共" + myTeamIds.size() + "个团队）");
        if (!stuIds.isEmpty()) {
            announcementRepository.addReceivers(annoId, new ArrayList<>(stuIds));
        }
        return annoId;
    }

    public int publishToTeamStudents(String title, String content, String teaId, int teamId, List<String> selectedStuIds) {
        Team team = teamRepository.getTeamById(teamId);
        String teamName = team != null ? team.getTeamName() : "未知团队";

        int annoId = announcementRepository.createAnnouncement(title, content, teaId, 3,
                teamName + "（" + selectedStuIds.size() + "名学生）");
        if (!selectedStuIds.isEmpty()) {
            announcementRepository.addReceivers(annoId, selectedStuIds);
        }
        return annoId;
    }

    public List<Announcement> getTeacherAnnouncements(String teaId) {
        return announcementRepository.getAnnouncementsByTeacher(teaId);
    }

    public List<Announcement> getStudentAnnouncements(String stuId) {
        return announcementRepository.getAnnouncementsByStudent(stuId);
    }

    public Announcement getAnnouncementById(int annoId) {
        return announcementRepository.getAnnouncementById(annoId);
    }

    public boolean markAsRead(int annoId, String stuId) {
        return announcementRepository.markAsRead(annoId, stuId);
    }

    public int getUnreadCount(String stuId) {
        return announcementRepository.getUnreadCount(stuId);
    }

    public List<Team> getTeacherTeams(String teaId) {
        List<ProjectTitle> myProjects = projectRepository.getAllProjects().stream()
                .filter(p -> teaId.equals(p.getTeaId()))
                .collect(Collectors.toList());

        Set<Integer> myTeamIds = new HashSet<>();
        List<Team> allTeams = teamRepository.getAllTeams();
        for (ProjectTitle proj : myProjects) {
            for (Team team : allTeams) {
                if (team.getProjId() != null && team.getProjId() == proj.getProjId()) {
                    myTeamIds.add(team.getTeamId());
                }
            }
        }

        return allTeams.stream()
                .filter(t -> myTeamIds.contains(t.getTeamId()))
                .collect(Collectors.toList());
    }

    public List<Student> getTeamStudents(int teamId) {
        return studentRepository.getStudentsByTeamId(teamId);
    }
}
