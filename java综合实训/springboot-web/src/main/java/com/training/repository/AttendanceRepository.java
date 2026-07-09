package com.training.repository;

import com.training.model.AttendanceRecord;
import com.training.model.DevLogHistory;   // 必须导入
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class AttendanceRepository {

    private final JdbcTemplate jdbcTemplate;

    public AttendanceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ---- RowMapper for AttendanceRecord ----
    private final RowMapper<AttendanceRecord> attendanceRowMapper = new RowMapper<>() {
        @Override
        public AttendanceRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new AttendanceRecord(
                    rs.getInt("log_id"),
                    rs.getString("stu_id"),
                    rs.getDate("record_date"),
                    rs.getString("sign_status"),
                    rs.getString("dev_log"),
                    rs.getString("file_path")
            );
        }
    };

    // ---- RowMapper for DevLogHistory ----
    private final RowMapper<DevLogHistory> devLogHistoryRowMapper = new RowMapper<>() {
        @Override
        public DevLogHistory mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new DevLogHistory(
                    rs.getInt("log_id"),
                    rs.getString("stu_id"),
                    rs.getTimestamp("submit_time"),
                    rs.getString("dev_log"),
                    rs.getString("file_path")
            );
        }
    };

    // ---- 原有签到方法（每天只保留一条） ----
    public boolean studentSignIn(String stuId) {
        String sql = "MERGE INTO Attendance_Log AS target " +
                "USING (SELECT ? AS stu_id, CAST(GETDATE() AS DATE) AS r_date) AS source " +
                "ON (target.stu_id = source.stu_id AND target.record_date = source.r_date) " +
                "WHEN NOT MATCHED THEN " +
                "    INSERT (stu_id, record_date, sign_status) " +
                "    VALUES (source.stu_id, source.r_date, '1');";
        jdbcTemplate.update(sql, stuId);
        return true;
    }

    // ---- 原有提交文档方法（覆盖当天记录） ----
    // 如果其他地方仍调用此方法，保留兼容；我们新增的方法将使用 insertDevLogHistory
    public boolean submitProjectDocument(String stuId, String devLog, String filePath) {
        String sql = "MERGE INTO Attendance_Log AS target " +
                "USING (SELECT ? AS stu_id, CAST(GETDATE() AS DATE) AS r_date) AS source " +
                "ON (target.stu_id = source.stu_id AND target.record_date = source.r_date) " +
                "WHEN MATCHED THEN " +
                "    UPDATE SET dev_log = ?, file_path = ?, sign_status = '1' " +
                "WHEN NOT MATCHED THEN " +
                "    INSERT (stu_id, record_date, sign_status, dev_log, file_path) " +
                "    VALUES (source.stu_id, source.r_date, '1', ?, ?);";
        int rows = jdbcTemplate.update(sql, stuId, devLog, filePath, devLog, filePath);
        return rows > 0;
    }

    // ---- 新方法：确保当天已签到（未签到则补签） ----
    public void signInIfNotExists(String stuId) {
        String sql = "MERGE INTO Attendance_Log AS target " +
                "USING (SELECT ? AS stu_id, CAST(GETDATE() AS DATE) AS r_date) AS source " +
                "ON (target.stu_id = source.stu_id AND target.record_date = source.r_date) " +
                "WHEN NOT MATCHED THEN " +
                "    INSERT (stu_id, record_date, sign_status) VALUES (source.stu_id, source.r_date, '1');";
        jdbcTemplate.update(sql, stuId);
    }

    // ---- 新方法：插入日志历史（每次提交新增一条） ----
    public void insertDevLogHistory(String stuId, String devLog, String filePath) {
        String sql = "INSERT INTO DevLog_History (stu_id, dev_log, file_path) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, stuId, devLog, filePath);
    }

    // ---- 查询单个学生的考勤记录 ----
    public List<AttendanceRecord> getAttendanceByStudent(String stuId) {
        String sql = "SELECT log_id, stu_id, record_date, sign_status, dev_log, file_path " +
                "FROM Attendance_Log WHERE stu_id = ? ORDER BY record_date DESC";
        return jdbcTemplate.query(sql, attendanceRowMapper, stuId);
    }

    // ---- 查询全部考勤记录 ----
    public List<AttendanceRecord> getAllAttendance() {
        String sql = "SELECT log_id, stu_id, record_date, sign_status, dev_log, file_path " +
                "FROM Attendance_Log ORDER BY record_date DESC";
        return jdbcTemplate.query(sql, attendanceRowMapper);
    }

    // ---- 查询单个学生的日志历史（按提交时间降序） ----
    public List<DevLogHistory> getDevLogHistoryByStudent(String stuId) {
        String sql = "SELECT log_id, stu_id, submit_time, dev_log, file_path FROM DevLog_History WHERE stu_id = ? ORDER BY submit_time DESC";
        return jdbcTemplate.query(sql, devLogHistoryRowMapper, stuId);
    }
}