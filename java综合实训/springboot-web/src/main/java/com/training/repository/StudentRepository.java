package com.training.repository;

import com.training.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    public StudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Student> studentRowMapper = new RowMapper<>() {
        @Override
        public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Student(
                    rs.getString("stu_id"),
                    rs.getString("stu_name"),
                    rs.getString("college"),
                    rs.getString("major"),
                    rs.getString("password"),
                    rs.getInt("team_id") == 0 ? null : rs.getInt("team_id"),
                    rs.getString("is_leader")
            );
        }
    };

    public boolean saveOrUpdateStudent(String stuId, String stuName, String password) {
        String sql = "MERGE INTO Student AS target " +
                "USING (SELECT ? AS stu_id) AS source " +
                "ON (target.stu_id = source.stu_id) " +
                "WHEN MATCHED THEN " +
                "    UPDATE SET stu_name = ?, [password] = ? " +
                "WHEN NOT MATCHED THEN " +
                "    INSERT (stu_id, stu_name, [password]) VALUES (source.stu_id, ?, ?);";
        int rows = jdbcTemplate.update(sql, stuId, stuName, password, stuName, password);
        return rows > 0;
    }

    public boolean updateStudentInfo(String stuId, String stuName, String college, String major) {
        String sql = "UPDATE Student SET stu_name = ?, college = ?, major = ? WHERE stu_id = ?";
        int rows = jdbcTemplate.update(sql, stuName, college, major, stuId);
        return rows > 0;
    }

    public boolean updateStudentTeam(String stuId, int teamId, String isLeader) {
        String sql = "UPDATE Student SET team_id = ?, is_leader = ? WHERE stu_id = ?";
        int rows = jdbcTemplate.update(sql, teamId, isLeader, stuId);
        return rows > 0;
    }

    public boolean leaveTeam(String stuId) {
        String sql = "UPDATE Student SET team_id = NULL, is_leader = '0' WHERE stu_id = ?";
        int rows = jdbcTemplate.update(sql, stuId);
        return rows > 0;
    }

    public List<Student> getAllStudents() {
        String sql = "SELECT stu_id, stu_name, college, major, [password], team_id, is_leader FROM Student";
        return jdbcTemplate.query(sql, studentRowMapper);
    }

    public Student getStudentById(String stuId) {
        String sql = "SELECT stu_id, stu_name, college, major, [password], team_id, is_leader FROM Student WHERE stu_id = ?";
        return jdbcTemplate.queryForObject(sql, studentRowMapper, stuId);
    }

    public boolean existsStudent(String stuId) {
        String sql = "SELECT COUNT(*) FROM Student WHERE stu_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, stuId);
        return count != null && count > 0;
    }

    public boolean authenticate(String stuId, String password) {
        String sql = "SELECT COUNT(*) FROM Student WHERE stu_id = ? AND [password] = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, stuId, password);
        return count != null && count > 0;
    }

    public List<Student> getStudentsByTeamId(int teamId) {
        String sql = "SELECT stu_id, stu_name, college, major, [password], team_id, is_leader FROM Student WHERE team_id = ? ORDER BY is_leader DESC, stu_id";
        return jdbcTemplate.query(sql, studentRowMapper, teamId);
    }
}