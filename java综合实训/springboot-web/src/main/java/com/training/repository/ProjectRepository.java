package com.training.repository;

import com.training.model.ProjectTitle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class ProjectRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProjectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ProjectTitle> projectRowMapper = new RowMapper<>() {
        @Override
        public ProjectTitle mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new ProjectTitle(
                    rs.getInt("proj_id"),
                    rs.getString("proj_name"),
                    rs.getString("content"),
                    rs.getString("tea_id"),
                    rs.getInt("status"),
                    rs.getString("file_path")
            );
        }
    };

    public boolean createProject(String projName, String content, String teaId) {
        String sql = "INSERT INTO Project_Title (proj_name, content, tea_id, [status]) VALUES (?, ?, ?, 1)";
        int rows = jdbcTemplate.update(sql, projName, content, teaId);
        return rows > 0;
    }

    public boolean createProjectWithFile(String projName, String content, String teaId, String filePath) {
        String sql = "INSERT INTO Project_Title (proj_name, content, tea_id, [status], file_path) VALUES (?, ?, ?, 1, ?)";
        int rows = jdbcTemplate.update(sql, projName, content, teaId, filePath);
        return rows > 0;
    }

    public List<ProjectTitle> getAllProjects() {
        String sql = "SELECT proj_id, proj_name, content, tea_id, [status], file_path FROM Project_Title";
        return jdbcTemplate.query(sql, projectRowMapper);
    }

    public ProjectTitle getProjectById(int projId) {
        String sql = "SELECT proj_id, proj_name, content, tea_id, [status], file_path FROM Project_Title WHERE proj_id = ?";
        return jdbcTemplate.queryForObject(sql, projectRowMapper, projId);
    }

    public boolean updateProjectStatus(int projId, int status) {
        String sql = "UPDATE Project_Title SET [status] = ? WHERE proj_id = ?";
        int rows = jdbcTemplate.update(sql, status, projId);
        return rows > 0;
    }

    public boolean deleteProject(int projId) {
        String updateTeamSql = "UPDATE Team SET proj_id = NULL WHERE proj_id = ?";
        jdbcTemplate.update(updateTeamSql, projId);
        
        String deleteSql = "DELETE FROM Project_Title WHERE proj_id = ?";
        int rows = jdbcTemplate.update(deleteSql, projId);
        return rows > 0;
    }
}