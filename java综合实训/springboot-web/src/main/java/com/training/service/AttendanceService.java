package com.training.service;

import com.training.model.AttendanceRecord;
import com.training.model.DevLogHistory;
import com.training.repository.AttendanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceService(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    public boolean studentSignIn(String stuId) {
        return attendanceRepository.studentSignIn(stuId);
    }

    @Transactional
    public boolean submitProjectDocument(String stuId, String devLog, MultipartFile file) throws IOException {
        // 1. 确保当天签到（若未签到则自动签到）
        attendanceRepository.signInIfNotExists(stuId);
        // 2. 保存文件到服务器，生成文件访问路径
        String filePath = saveUploadedFile(file);
        // 3. 插入日志历史
        attendanceRepository.insertDevLogHistory(stuId, devLog, filePath);
        return true;
    }

    private String saveUploadedFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + extension;
        // 使用工作目录下的 uploads 文件夹（绝对路径）
        Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads");
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        Path filePath = uploadDir.resolve(newFilename);
        file.transferTo(filePath.toFile());
        return "/files/" + newFilename;
    }

    public List<AttendanceRecord> getAttendanceByStudent(String stuId) {
        return attendanceRepository.getAttendanceByStudent(stuId);
    }

    public List<AttendanceRecord> getAllAttendance() {
        return attendanceRepository.getAllAttendance();
    }

    public List<DevLogHistory> getDevLogHistoryByStudent(String stuId) {
        return attendanceRepository.getDevLogHistoryByStudent(stuId);
    }
}