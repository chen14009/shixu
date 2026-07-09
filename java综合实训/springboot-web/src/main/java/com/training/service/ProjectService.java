package com.training.service;

import com.training.model.ProjectTitle;
import com.training.repository.ProjectRepository;
import com.training.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TeacherRepository teacherRepository;

    public ProjectService(ProjectRepository projectRepository, TeacherRepository teacherRepository) {
        this.projectRepository = projectRepository;
        this.teacherRepository = teacherRepository;
    }

    public boolean createProject(String projName, String content, String teaId) {
        if (!teacherRepository.existsTeacher(teaId)) {
            throw new IllegalArgumentException("教师工号不存在");
        }
        return projectRepository.createProject(projName, content, teaId);
    }

    public boolean createProjectWithFile(String projName, String content, String teaId, MultipartFile file) throws IOException {
        if (!teacherRepository.existsTeacher(teaId)) {
            throw new IllegalArgumentException("教师工号不存在");
        }
        
        String filePath = null;
        if (file != null && !file.isEmpty()) {
            filePath = saveProjectFile(file);
        }
        
        return projectRepository.createProjectWithFile(projName, content, teaId, filePath);
    }

    private String saveProjectFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = "proj_" + UUID.randomUUID().toString() + extension;
        
        Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads");
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        Path filePath = uploadDir.resolve(newFilename);
        file.transferTo(filePath.toFile());
        
        return "/files/" + newFilename;
    }

    public List<ProjectTitle> getAllProjects() {
        return projectRepository.getAllProjects();
    }

    public ProjectTitle getProjectById(int projId) {
        return projectRepository.getProjectById(projId);
    }

    public boolean isProjectAvailable(int projId) {
        try {
            ProjectTitle project = getProjectById(projId);
            return project != null && project.getStatus() == 1;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean updateProjectStatus(int projId, int status) {
        return projectRepository.updateProjectStatus(projId, status);
    }

    public boolean deleteProject(int projId) {
        return projectRepository.deleteProject(projId);
    }
}