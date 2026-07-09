package com.training.repository;

import com.training.model.Teacher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class TeacherRepository {

    private final JdbcTemplate jdbcTemplate;

    public TeacherRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Teacher> teacherRowMapper = new RowMapper<>() {
        @Override
        public Teacher mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Teacher(
                    rs.getString("tea_id"),
                    rs.getString("tea_name"),
                    rs.getString("title"),
                    rs.getString("college"),
                    rs.getString("major"),
                    rs.getString("password")
            );
        }
    };

    public Teacher getTeacherById(String teaId) {
        String sql = "SELECT tea_id, tea_name, title, college, major, [password] FROM Teacher WHERE tea_id = ?";
        return jdbcTemplate.queryForObject(sql, teacherRowMapper, teaId);
    }

    public boolean existsTeacher(String teaId) {
        String sql = "SELECT COUNT(*) FROM Teacher WHERE tea_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, teaId);
        return count != null && count > 0;
    }

    public boolean authenticate(String teaId, String password) {
        String sql = "SELECT COUNT(*) FROM Teacher WHERE tea_id = ? AND [password] = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, teaId, password);
        return count != null && count > 0;
    }

    public List<Teacher> getAllTeachers() {
        String sql = "SELECT tea_id, tea_name, title, college, major, [password] FROM Teacher";
        return jdbcTemplate.query(sql, teacherRowMapper);
    }

    public boolean saveOrUpdateTeacher(String teaId, String teaName, String title, String password) {
        String sql = "MERGE INTO Teacher AS target " +
                "USING (SELECT ? AS tea_id) AS source " +
                "ON (target.tea_id = source.tea_id) " +
                "WHEN MATCHED THEN " +
                "    UPDATE SET tea_name = ?, title = ?, [password] = ? " +
                "WHEN NOT MATCHED THEN " +
                "    INSERT (tea_id, tea_name, title, [password]) VALUES (source.tea_id, ?, ?, ?);";
        int rows = jdbcTemplate.update(sql, teaId, teaName, title, password, teaName, title, password);
        return rows > 0;
    }

    public boolean updateTeacherInfo(String teaId, String teaName, String title, String college, String major) {
        String sql = "UPDATE Teacher SET tea_name = ?, title = ?, college = ?, major = ? WHERE tea_id = ?";
        int rows = jdbcTemplate.update(sql, teaName, title, college, major, teaId);
        return rows > 0;
    }
}