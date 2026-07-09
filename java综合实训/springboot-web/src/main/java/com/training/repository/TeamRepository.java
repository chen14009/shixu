package com.training.repository;

import com.training.model.Team;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class TeamRepository {

    private final JdbcTemplate jdbcTemplate;

    public TeamRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Team> teamRowMapper = new RowMapper<>() {
        @Override
        public Team mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Team(
                    rs.getInt("team_id"),
                    rs.getString("team_name"),
                    rs.getInt("proj_id") == 0 ? null : rs.getInt("proj_id"),
                    rs.getDate("create_time")
            );
        }
    };

    public int createTeam(String teamName) {
        String sql = "INSERT INTO Team (team_name, create_time) VALUES (?, GETDATE())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, teamName);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new RuntimeException("创建团队失败，无法获取团队ID");
        }
        return key.intValue();
    }

    public boolean updateTeamProject(int teamId, int projId) {
        String sql = "UPDATE Team SET proj_id = ? WHERE team_id = ?";
        int rows = jdbcTemplate.update(sql, projId, teamId);
        return rows > 0;
    }

    public List<Team> getAllTeams() {
        String sql = "SELECT team_id, team_name, proj_id, create_time FROM Team";
        return jdbcTemplate.query(sql, teamRowMapper);
    }

    public Team getTeamById(int teamId) {
        String sql = "SELECT team_id, team_name, proj_id, create_time FROM Team WHERE team_id = ?";
        return jdbcTemplate.queryForObject(sql, teamRowMapper, teamId);
    }

    public boolean existsTeamName(String teamName) {
        String sql = "SELECT COUNT(*) FROM Team WHERE team_name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, teamName);
        return count != null && count > 0;
    }

    public void deleteTeam(int teamId) {
        String sql = "DELETE FROM Team WHERE team_id = ?";
        jdbcTemplate.update(sql, teamId);
    }
}