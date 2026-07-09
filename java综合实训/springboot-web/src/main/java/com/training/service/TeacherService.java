package com.training.service;

import com.training.model.Teacher;
import com.training.repository.TeacherRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;

    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    public Teacher getTeacherById(String teaId) {
        return teacherRepository.getTeacherById(teaId);
    }

    public boolean existsTeacher(String teaId) {
        return teacherRepository.existsTeacher(teaId);
    }

    public boolean authenticate(String teaId, String password) {
        return teacherRepository.authenticate(teaId, password);
    }

    public List<Teacher> getAllTeachers() {
        return teacherRepository.getAllTeachers();
    }

    public boolean saveOrUpdateTeacher(String teaId, String teaName, String title, String password) {
        return teacherRepository.saveOrUpdateTeacher(teaId, teaName, title, password);
    }

    public boolean updateTeacherInfo(String teaId, String teaName, String title, String college, String major) {
        return teacherRepository.updateTeacherInfo(teaId, teaName, title, college, major);
    }
}