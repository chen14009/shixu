package com.training.service;

import com.training.model.Student;
import com.training.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public boolean saveOrUpdateStudent(String stuId, String stuName, String password) {
        return studentRepository.saveOrUpdateStudent(stuId, stuName, password);
    }

    public boolean updateStudentInfo(String stuId, String stuName, String college, String major) {
        return studentRepository.updateStudentInfo(stuId, stuName, college, major);
    }

    public List<Student> getAllStudents() {
        return studentRepository.getAllStudents();
    }

    public Student getStudentById(String stuId) {
        return studentRepository.getStudentById(stuId);
    }

    public boolean existsStudent(String stuId) {
        return studentRepository.existsStudent(stuId);
    }

    public boolean authenticate(String stuId, String password) {
        return studentRepository.authenticate(stuId, password);
    }

    public List<Student> getStudentsByTeamId(int teamId) {
        return studentRepository.getStudentsByTeamId(teamId);
    }
}